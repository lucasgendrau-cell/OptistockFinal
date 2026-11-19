# Développement back-end

Les extraits ci-dessous viennent du code réel, allégés de leurs commentaires.

## Mouvements de stock

Deux règles sont garanties par le service, dans une transaction : le stock
ne devient jamais négatif, et chaque opération crée un mouvement.

```java
@Transactional
public Movement recordExit(StockExitRequest request, String username) {
    Product product = getProduct(request.productId());          // 404 si inconnu
    Location location = getLocation(request.locationId());
    Stock stock = stockRepository.findByProductIdAndLocationId(product.getId(), location.getId())
            .orElseThrow(() -> new InsufficientStockException("Aucun stock enregistré ..."));
    ensureSufficient(stock, request.quantity(), product.getReference());   // sinon 400
    stock.setQuantity(stock.getQuantity() - request.quantity());
    stockRepository.save(stock);
    return saveMovement(MovementType.OUT, request.quantity(), request.reason(), product, username);
}
```

- L'auteur du mouvement vient du jeton (`jwt.getSubject()`), jamais du corps
  de la requête : on ne peut pas attribuer une sortie à quelqu'un d'autre.
- L'inventaire ne corrige pas un ancien mouvement : il remplace la quantité
  et crée un mouvement ADJUSTMENT qui note l'écart (« Inventaire Entrepôt A :
  120 -> 100 »). L'historique reste intact.
- Deux employés qui sortent le même produit au même instant pourraient
  écraser mutuellement leur mise à jour. La table `stock` porte donc une
  colonne `@Version` : si la ligne a changé entre la lecture et l'écriture,
  la transaction échoue et l'utilisateur reçoit un 409 qui lui demande de
  réessayer.

## Cycle de vie d'une commande

Les transitions autorisées sont décrites dans une table, ce qui rend la
règle lisible et facile à faire évoluer :

```java
private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);
static {
    ALLOWED_TRANSITIONS.put(OrderStatus.COMMANDEE,    EnumSet.of(OrderStatus.EXPEDIEE));
    ALLOWED_TRANSITIONS.put(OrderStatus.EXPEDIEE,     EnumSet.of(OrderStatus.EN_LIVRAISON));
    ALLOWED_TRANSITIONS.put(OrderStatus.EN_LIVRAISON, EnumSet.of(OrderStatus.LIVREE));
    ALLOWED_TRANSITIONS.put(OrderStatus.LIVREE,       EnumSet.noneOf(OrderStatus.class));
}

public Order updateStatus(Long orderId, OrderStatus newStatus) {
    Order order = getById(orderId);
    Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.get(order.getStatus());
    if (allowed == null || !allowed.contains(newStatus)) {
        throw new InvalidStatusTransitionException(
                "Transition refusée : " + order.getStatus() + " -> " + newStatus);   // 409
    }
    // ... date d'expédition ou de livraison renseignée, puis enregistrement
}
```

À la création, order-service ne fait pas confiance à l'identifiant envoyé :
il demande le produit à stock-service par Feign, avec le jeton de
l'utilisateur, et prend le fournisseur du produit. Si le client indique un
autre fournisseur, la commande est refusée.

## Connexion et jeton

```java
public LoginResponse login(LoginRequest request) {
    User user = userRepository.findByUsername(request.username())
            .orElseThrow(() -> new BadCredentialsException("Identifiants invalides"));
    if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPassword())) {
        throw new BadCredentialsException("Identifiants invalides");    // même message dans tous les cas
    }
    String token = jwtService.generateToken(user.getUsername(), user.getRole(), user.getFournisseurRefId());
    return new LoginResponse(token, user.getUsername(), user.getRole().name());
}
```

Le jeton contient l'identifiant, le rôle, l'identifiant fournisseur (pour un
fournisseur seulement) et une expiration à 60 minutes. Il est signé en
HS256. La gestion des comptes est dans un service séparé
(`UserManagementService`) : mot de passe haché avec BCrypt, vue renvoyée
sans mot de passe, compte fournisseur obligatoirement lié à un fournisseur,
interdiction de supprimer ou désactiver son propre compte.

## Règles de la messagerie

```java
ALLOWED_CONTACTS.put(Role.EMPLOYE,     EnumSet.of(Role.MANAGER));
ALLOWED_CONTACTS.put(Role.MANAGER,     EnumSet.of(Role.EMPLOYE, Role.FOURNISSEUR, Role.ADMIN));
ALLOWED_CONTACTS.put(Role.ADMIN,       EnumSet.of(Role.MANAGER, Role.FOURNISSEUR));
ALLOWED_CONTACTS.put(Role.FOURNISSEUR, EnumSet.of(Role.MANAGER, Role.ADMIN));
```

Le rôle de l'expéditeur vient de son jeton, celui du destinataire est
demandé à auth-service : personne ne peut tricher sur l'un ou l'autre. La
même table sert à proposer la liste des destinataires, donc l'interface
n'a pas besoin de connaître les règles.

## Erreurs

Chaque service transforme ses exceptions en une réponse JSON identique
(`timestamp`, `status`, `error`, `message`) ; la web-app affiche le champ
`message` à l'utilisateur.

| Exception | Code | Exemple de message |
|---|---|---|
| `MethodArgumentNotValidException` | 400 | Le nom de la catégorie est obligatoire |
| `InsufficientStockException` | 400 | Stock insuffisant pour VM8-042 : disponible 160, demande 999 |
| `BadCredentialsException` | 401 | Identifiants invalides |
| `AccessDeniedException` (`@PreAuthorize`) | 403 | - |
| `ResourceNotFoundException` | 404 | Produit introuvable : 999 |
| `InvalidStatusTransitionException` | 409 | Transition refusée : EXPEDIEE -> LIVREE |
| `DataIntegrityViolationException` | 409 | Suppression impossible : cet élément est encore utilisé |
| `ObjectOptimisticLockingFailureException` | 409 | Le stock vient d'être modifié par un autre utilisateur : réessayez |

Au premier démarrage sur une base vide, des données de démonstration sont
créées (catalogue, stock initial tracé par des mouvements, un compte par
rôle). Elles se désactivent avec `DEMO_DATA=false`.
