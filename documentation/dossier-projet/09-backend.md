# Développement back-end

Ce chapitre présente les composants métier les plus représentatifs. Les
extraits sont tirés du code réel (parfois allégés de leurs commentaires).

## Structure d'un service

```
stock-service/src/main/java/com/stock_service/
├── StockServiceApplication.java      @SpringBootApplication @EnableFeignClients
├── audit/AuditPublisher.java         envoi best-effort vers audit-service
├── client/                           clients Feign (auth, messaging, audit)
├── config/                           FeignConfig (relais JWT), données de démo
├── controller/                       7 contrôleurs REST
├── dto/                              records d'entrée (StockEntryRequest…)
├── exception/                        exceptions métier + GlobalExceptionHandler
├── model/                            entités JPA
├── repository/                       interfaces Spring Data
├── security/                         StockSecurityConfig, SupplierAccessGuard
└── service/                          règles métier transactionnelles
```

## Composant 1 — Mouvements de stock transactionnels

La règle « un stock ne devient jamais négatif » (RG04) et « toute opération
crée un mouvement » (RG05) sont garanties dans un service transactionnel :

```java
@Transactional
public Movement recordExit(StockExitRequest request, String username) {
    Product product = getProduct(request.productId());      // 404 si inconnu
    Location location = getLocation(request.locationId());
    Stock stock = stockRepository
            .findByProductIdAndLocationId(product.getId(), location.getId())
            .orElseThrow(() -> new InsufficientStockException(
                    "Aucun stock enregistré pour " + product.getReference() + " à cet emplacement"));
    ensureSufficient(stock, request.quantity(), product.getReference());   // RG04 -> 400
    stock.setQuantity(stock.getQuantity() - request.quantity());
    stockRepository.save(stock);
    return saveMovement(MovementType.OUT, request.quantity(), request.reason(), product, username);
}

@Transactional
public Movement recordTransfer(StockTransferRequest request, String username) {
    if (request.fromLocationId().equals(request.toLocationId())) {
        throw new IllegalArgumentException("L'emplacement source et la destination doivent être différents");
    }
    // ... débit de la source (contrôle RG04), crédit de la destination
    // (ligne créée si absente), un seul mouvement TRANSFER : tout ou rien.
}
```

Points de conception :

- l'**auteur** du mouvement (`username`) vient du jeton (`jwt.getSubject()`),
  jamais du corps de la requête : impossible d'attribuer une sortie à
  quelqu'un d'autre ;
- `@Transactional` garantit l'atomicité : si l'écriture du mouvement échoue,
  la modification de quantité est annulée ;
- **accès concurrents** : deux employés qui sortent le même produit au même
  instant liraient la même quantité et la seconde écriture écraserait la
  première (*mise à jour perdue*). La ligne `Stock` porte donc une colonne
  `@Version` (**verrouillage optimiste**) : Hibernate ajoute
  `WHERE version = ?` à la mise à jour ; si la ligne a changé entre-temps,
  la transaction échoue, rien n'est écrit, et l'utilisateur reçoit un 409
  « Le stock vient d'être modifié par un autre utilisateur : réessayez » ;
- l'**inventaire** (`recordAdjustment`) remplace la quantité et trace l'écart
  (`Inventaire Entrepôt A : 120 -> 100 (comptage)`), au lieu de modifier un
  mouvement existant — l'historique reste intègre.

## Composant 2 — Machine à états des commandes

```java
private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);
static {
    ALLOWED_TRANSITIONS.put(OrderStatus.COMMANDEE,    EnumSet.of(OrderStatus.EXPEDIEE));
    ALLOWED_TRANSITIONS.put(OrderStatus.EXPEDIEE,     EnumSet.of(OrderStatus.EN_LIVRAISON));
    ALLOWED_TRANSITIONS.put(OrderStatus.EN_LIVRAISON, EnumSet.of(OrderStatus.LIVREE));
    ALLOWED_TRANSITIONS.put(OrderStatus.LIVREE,       EnumSet.noneOf(OrderStatus.class));
}

@Transactional
public Order updateStatus(Long orderId, OrderStatus newStatus) {
    Order order = getById(orderId);
    Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.get(order.getStatus());
    if (allowed == null || !allowed.contains(newStatus)) {
        throw new InvalidStatusTransitionException(
                "Transition refusée : " + order.getStatus() + " -> " + newStatus);   // -> 409
    }
    order.setStatus(newStatus);
    if (newStatus == OrderStatus.EXPEDIEE) order.setShippedDate(LocalDateTime.now());
    else if (newStatus == OrderStatus.LIVREE) order.setActualDeliveryDate(LocalDateTime.now());
    return orderRepository.save(order);
}

private void ensureStillModifiable(Order order) {          // RG08
    if (order.getStatus() != OrderStatus.COMMANDEE) {
        throw new InvalidStatusTransitionException("Commande " + order.getId() + " déjà "
                + order.getStatus() + " : seule une commande COMMANDEE peut être modifiée ou annulée");
    }
}
```

La table des transitions est **déclarative** : ajouter un statut (par exemple
« ANNULEE ») se fait en une ligne, et la règle est testée unitairement
(transition valide, saut refusé, retour arrière refusé).

## Composant 3 — Vérification inter-services à la création d'une commande

```java
@Transactional
public Order create(CreateOrderRequest request) {
    ProductSummary product;
    try {
        product = stockServiceClient.getProduct(request.productId());   // Feign, JWT relayé
    } catch (RuntimeException ex) {
        throw new ResourceNotFoundException("Produit introuvable dans stock-service : " + request.productId());
    }
    if (product == null) { throw new ResourceNotFoundException("Produit introuvable ..."); }
    Order order = new Order();
    order.setStatus(OrderStatus.COMMANDEE);
    order.setQuantity(request.quantity());
    order.setProductId(request.productId());
    order.setSupplierId(resolveSupplierId(request, product));        // RG09
    return orderRepository.save(order);
}

private Long resolveSupplierId(CreateOrderRequest request, ProductSummary product) {
    Long productSupplierId = product.supplier() != null ? product.supplier().id() : null;
    if (productSupplierId == null) { /* supplierId obligatoire dans la requête */ }
    if (request.supplierId() != null && !request.supplierId().equals(productSupplierId)) {
        throw new IllegalArgumentException("Le fournisseur indiqué ne correspond pas au fournisseur du produit");
    }
    return productSupplierId;
}
```

On ne fait **jamais confiance** à un identifiant transmis par le client : le
produit est vérifié dans le service qui en est propriétaire, et le
fournisseur en est déduit. Le jeton de l'utilisateur est relayé par :

```java
@Bean
public RequestInterceptor forwardAuthorizationHeader() {
    return template -> {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            String authorization = attributes.getRequest().getHeader("Authorization");
            if (authorization != null) { template.header("Authorization", authorization); }
        }
    };
}
```

## Composant 4 — Authentification et émission du JWT

```java
public LoginResponse login(LoginRequest request) {
    // Même message que le compte n'existe pas, soit désactivé ou que le
    // mot de passe soit faux : aucune énumération des comptes possible.
    User user = userRepository.findByUsername(request.username())
            .orElseThrow(() -> new BadCredentialsException("Identifiants invalides"));
    if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPassword())) {
        throw new BadCredentialsException("Identifiants invalides");
    }
    String token = jwtService.generateToken(user.getUsername(), user.getRole(), user.getFournisseurRefId());
    recordLoginAudit(user, token);                                   // best-effort
    return new LoginResponse(token, user.getUsername(), user.getRole().name());
}
```

```java
public String generateToken(String username, Role role, Long supplierId) {
    Date now = new Date();
    JwtBuilder builder = Jwts.builder()
            .subject(username)
            .claim("role", role.name())
            .issuedAt(now)
            .expiration(new Date(now.getTime() + expirationMillis));      // 60 min
    if (supplierId != null) {
        builder.claim("supplierId", supplierId);                      // uniquement pour un FOURNISSEUR
    }
    return builder.signWith(signingKey, Jwts.SIG.HS256).compact();
}
```

## Composant 5 — Gestion des comptes (administration)

Service séparé d'`AuthService` (principe de responsabilité unique) :

```java
@Transactional
public UserView createUser(CreateUserRequest request) {
    if (userRepository.findByUsername(request.username()).isPresent()) {
        throw new UserAlreadyExistsException("Identifiant déjà utilisé : " + request.username());   // 409
    }
    checkSupplierLink(request.role(), request.fournisseurRefId());                                  // RG13
    User user = new User();
    user.setUsername(request.username());
    user.setEmail(request.email());
    user.setPassword(passwordEncoder.encode(request.password()));        // BCrypt
    user.setRole(request.role());
    user.setFournisseurRefId(request.role() == Role.FOURNISSEUR ? request.fournisseurRefId() : null);
    return UserView.from(userRepository.save(user));                    // vue SANS mot de passe
}

@Transactional
public void deleteUser(Long id, String callerUsername) {
    User user = find(id);
    if (user.getUsername().equals(callerUsername)) {                      // RG14
        throw new IllegalArgumentException("Vous ne pouvez pas supprimer votre propre compte");
    }
    userRepository.delete(user);
}
```

## Composant 6 — Matrice de contacts de la messagerie

```java
private static final Map<Role, Set<Role>> ALLOWED_CONTACTS = new EnumMap<>(Role.class);
static {
    ALLOWED_CONTACTS.put(Role.EMPLOYE,     EnumSet.of(Role.MANAGER));
    ALLOWED_CONTACTS.put(Role.MANAGER,     EnumSet.of(Role.EMPLOYE, Role.FOURNISSEUR, Role.ADMIN));
    ALLOWED_CONTACTS.put(Role.ADMIN,       EnumSet.of(Role.MANAGER, Role.FOURNISSEUR));
    ALLOWED_CONTACTS.put(Role.FOURNISSEUR, EnumSet.of(Role.MANAGER, Role.ADMIN));
}

public Message sendMessage(String senderUsername, Role senderRole, SendMessageRequest request) {
    Role recipientRole = resolveRole(request.recipientUsername());     // Feign -> auth-service
    if (!isContactAllowed(senderRole, recipientRole)) {
        throw new ForbiddenContactException(
                "Un compte " + senderRole + " ne peut pas contacter un compte " + recipientRole);   // 403
    }
    Conversation conversation = findOrCreateConversation(senderUsername, request.recipientUsername());
    // ...
}
```

Le rôle de l'expéditeur vient de **son** jeton, celui du destinataire est
résolu auprès d'auth-service : un utilisateur ne peut pas mentir sur l'un ou
l'autre. La même matrice sert à proposer la liste des destinataires
(`GET /api/messages/contacts`), si bien que le front n'a pas à connaître les
règles. Les participants d'une conversation sont stockés **triés
alphabétiquement**, ce qui rend la conversation A↔B unique (contrainte
d'unicité sur le couple).

## Composant 7 — Gestion homogène des erreurs

Chaque service traduit ses exceptions en réponses JSON uniformes, lues par
la web-app pour afficher un message compréhensible :

```java
@ExceptionHandler(DataIntegrityViolationException.class)
public ResponseEntity<Map<String, Object>> handleIntegrity(DataIntegrityViolationException ex) {
    String detail = String.valueOf(ex.getMostSpecificCause().getMessage()).toLowerCase();
    String message = detail.contains("foreign key")
            ? "Suppression impossible : cet élément est encore utilisé (produits, stocks ou mouvements associés)"
            : "Cette valeur existe déjà (référence, nom ou email en double)";
    return body(HttpStatus.CONFLICT, message);
}
```

| Exception | Code HTTP | Exemple de message |
|---|---|---|
| `MethodArgumentNotValidException` | 400 | « Le nom de la catégorie est obligatoire » |
| `InsufficientStockException` | 400 | « Stock insuffisant pour VM8-042 : disponible 120, demandé 999 » |
| `BadCredentialsException` | 401 | « Identifiants invalides » |
| `AccessDeniedException` (`@PreAuthorize`) | 403 | — |
| `ForbiddenContactException` | 403 | « Un compte EMPLOYE ne peut pas contacter un compte FOURNISSEUR » |
| `ResourceNotFoundException` | 404 | « Produit introuvable : 42 » |
| `InvalidStatusTransitionException` | 409 | « Transition refusée : EXPEDIEE -> LIVREE » |
| `DataIntegrityViolationException` | 409 | « Suppression impossible : cet élément est encore utilisé » |
| `DependencyUnavailableException` | 503 | « Annuaire des utilisateurs momentanément indisponible » |

## Composant 8 — Audit « best-effort »

```java
public void publish(String action, String entity, Object entityId, Map<String, Object> details) {
    Map<String, Object> event = new HashMap<>();
    event.put("action", action);
    event.put("entity", entity);
    event.put("entityId", entityId == null ? null : String.valueOf(entityId));
    event.put("details", details == null ? Map.of() : details);
    event.put("success", true);
    try {
        auditServiceClient.log(event);           // le JWT relayé indique QUI a agi
    } catch (RuntimeException ex) {
        LOG.warn("Audit non enregistré ({} {} {}) : {}", action, entity, entityId, ex.getMessage());
    }
}
```

## Données de démonstration

Pour qu'une installation neuve soit immédiatement testable, deux
`CommandLineRunner` créent, **uniquement si la base est vide** et si la
propriété `optistock.seed.demo-data` / `demo-users` vaut `true` :
un catalogue (2 fournisseurs, 3 catégories, 3 emplacements, 4 produits),
un stock initial tracé par des mouvements « Stock initial (reprise du
tableur) », et un compte par rôle. En production, `DEMO_DATA=false`.
