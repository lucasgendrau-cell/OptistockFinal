# Visite guidée du code et exercices en direct

<style>pre, pre code { font-size: 7.4pt !important; line-height: 1.4; } pre > code.sourceCode, pre > code.sourceCode > span { white-space: pre !important; } pre > code.sourceCode > span { display: inline !important; text-indent: 0 !important; padding-left: 0 !important; margin-left: 0 !important; } pre.sourceCode, div.sourceCode pre { padding-left: 3mm !important; margin-left: 0 !important; overflow: hidden; }</style>

Pendant l'entretien technique, le jury dit souvent : « Montrez-moi où c'est
fait dans le code », ou « Modifiez ceci devant nous ». Ce document te prépare
aux deux.

- **Partie 1** : naviguer vite dans IntelliJ.
- **Partie 2** : le fil rouge, une sortie de stock suivie fichier par fichier,
  du clic jusqu'à la base.
- **Partie 3** : les 14 endroits du code à savoir ouvrir les yeux fermés, avec
  ce qu'il faut dire et les questions probables.
- **Partie 4** : 6 exercices de modification en direct. Le code de chacun a
  été testé : il compile et ses tests passent.
- **Partie 5** : la méthode face à une demande imprévue.

**Le bon réflexe.** Quand tu montres du code, ne lis pas toutes les lignes.
Dis **ce que fait le bloc** et **pourquoi il est là**, puis pointe une ou deux
lignes importantes. Le jury veut voir que tu comprends, pas que tu sais lire.

## Partie 1 : naviguer dans IntelliJ

### Les raccourcis à connaître (Windows)

| Raccourci | Ce qu'il fait | Quand l'utiliser |
|---|---|---|
| **Maj, Maj** (deux fois) | Chercher partout (fichier, classe, action) | Le jury te dit un nom, tu le trouves en 2 secondes |
| **Ctrl + N** | Ouvrir une classe par son nom | « Montrez-moi `StockMovementService` » |
| **Ctrl + Maj + N** | Ouvrir un fichier par son nom | `docker-compose.yml`, `stock-service.yml` |
| **Ctrl + Maj + F** | Chercher un texte dans tout le projet | « Où est géré le 409 ? » : chercher `CONFLICT` |
| **Ctrl + B** ou Ctrl + clic | Aller à la définition | Suivre un appel de méthode |
| **Ctrl + Alt + B** | Aller à l'implémentation | D'une interface vers la classe réelle |
| **Alt + F7** | Trouver tous les usages | « Qui appelle cette méthode ? » |
| **Ctrl + F12** | Plan du fichier (liste des méthodes) | Sauter à une méthode dans un long fichier |
| **Ctrl + E** | Fichiers récents | Revenir au fichier d'avant |
| **Ctrl + Alt + flèche gauche** | Revenir à l'endroit précédent | Après un Ctrl + B |
| **Ctrl + Alt + L** | Reformater le code | Après une modification en direct |
| **Ctrl + /** | Commenter ou décommenter une ligne | Neutraliser une ligne pour tester |
| **Alt + Entrée** | Correction proposée (import manquant...) | Une ligne rouge après une modification |
| **Ctrl + Maj + F10** | Lancer le test ou la classe sous le curseur | Lancer un test devant le jury |
| **Ctrl + Maj + T** | Passer d'une classe à son test | Montrer qu'une règle est testée |

### Préparer IntelliJ avant l'épreuve

- Ouvrir le dossier racine `OptistockFinal`. Si les modules ne sont pas
  reconnus, clic droit sur chaque `pom.xml`, puis « Add as Maven Project ».
- **Augmenter la taille de la police** pour le vidéoprojecteur : Paramètres,
  Editor, Font, taille **18** au minimum. Ou activer le mode présentation :
  menu View, Appearance, Enter Presentation Mode.
- Fermer tous les onglets, puis ouvrir à l'avance les 5 fichiers que tu
  montreras le plus : `StockMovementService`, `SupplierAccessGuard`,
  `StockSecurityConfig`, `GlobalExceptionHandler`, `OrderService`.
- Lancer une fois chaque test depuis IntelliJ la veille, pour que la
  configuration de lancement existe déjà.

## Partie 2 : le fil rouge, une sortie de stock de bout en bout

C'est **la** question à préparer : « Que se passe-t-il quand l'employé clique
sur Valider la sortie ? ». Si tu sais suivre ce chemin dans le code, tu sais
répondre à la moitié des questions techniques.

| Étape | Où | Ce qui se passe |
|---:|---|---|
| 1 | `web-app/.../templates/stock.html` | Le formulaire envoie `POST /stock/exits` avec un jeton CSRF caché. |
| 2 | `web-app/.../security/CookieJwtAuthenticationFilter.java` | Le filtre lit le cookie `optistock_token`, vérifie la signature du JWT et place l'utilisateur dans le `SecurityContext`. |
| 3 | `web-app/.../security/WebSecurityConfig.java` | Spring Security vérifie le jeton CSRF et que l'utilisateur est connecté. |
| 4 | Contrôleur web de la page Stock (web-app) | Il appelle le client Feign de stock. |
| 5 | `web-app/.../config/FeignConfig.java` | L'intercepteur ajoute `Authorization: Bearer <jeton>` à l'appel. |
| 6 | `gateway/.../routes/GatewayRoutesConfig.java` | La gateway vérifie le jeton et envoie `/api/stocks/**` vers `lb("STOCK-SERVICE")`, adresse trouvée dans Eureka. |
| 7 | `stock-service/.../security/StockSecurityConfig.java` | stock-service revérifie la signature et transforme le claim `role` en `ROLE_EMPLOYE`. |
| 8 | `stock-service/.../controller/StockMovementController.java` | `@PreAuthorize` vérifie le rôle, `@Valid` vérifie la quantité positive. |
| 9 | `stock-service/.../service/StockMovementService.java` | `recordExit` : transaction, contrôle du stock, mise à jour, création du mouvement. |
| 10 | `stock-service/.../model/Stock.java` | `@Version` : si quelqu'un a modifié la ligne entre-temps, l'écriture est refusée. |
| 11 | PostgreSQL `stock_db` | `UPDATE stock` et `INSERT INTO movement`, validés ensemble. |
| 12 | `stock-service/.../audit/AuditPublisher.java` | Un événement `STOCK_EXIT` part vers audit-service (MongoDB), sans bloquer. |
| 13 | Retour | 201 avec le mouvement, ou une erreur JSON produite par `GlobalExceptionHandler`. La web-app affiche le message. |

**Entraînement.** Fais ce chemin dans IntelliJ avec Ctrl + N, en disant chaque
étape à voix haute, jusqu'à le faire en moins de 3 minutes.

## Partie 3 : les 14 endroits à connaître

Les chemins sont donnés à partir de la racine du projet. Le dossier
`src/main/java/com/<service>` est abrégé en `...`.

### 1. La connexion : `auth-service/.../service/AuthService.java`

```java
public LoginResponse login(LoginRequest request) {
    User user = userRepository.findByUsername(request.username())
            .orElseThrow(() -> new BadCredentialsException("Identifiants invalides"));
    if (!user.isEnabled()) {
        throw new BadCredentialsException("Identifiants invalides");
    }
    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
        throw new BadCredentialsException("Identifiants invalides");
    }
    String token = jwtService.generateToken(user.getUsername(), user.getRole(),
            user.getFournisseurRefId());
    ...
}
```

**Ce que tu dis.** « Trois vérifications : le compte existe, il est actif, le
mot de passe correspond. Les trois erreurs donnent **le même message**, pour
qu'un attaquant ne puisse pas deviner quels identifiants existent. Le mot de
passe est comparé avec `matches` de BCrypt : je ne déchiffre jamais rien,
c'est impossible avec un hachage. »

**Questions probables.**

- *Pourquoi ne pas dire « compte inconnu » ?* Pour éviter l'énumération de
  comptes.
- *Et contre les essais en masse (force brute) ?* BCrypt est volontairement
  lent, ce qui freine les essais. La suite serait de bloquer temporairement un
  compte après plusieurs échecs, ou de limiter le nombre de requêtes.

### 2. Le jeton : `auth-service/.../security/JwtService.java`

```java
public String generateToken(String username, Role role, Long supplierId) {
    ...
    io.jsonwebtoken.JwtBuilder builder = Jwts.builder()
            .subject(username)
            .claim("role", role.name())
            .issuedAt(now)
            .expiration(expiry);
    if (supplierId != null) {
        builder.claim("supplierId", supplierId);
    }
    return builder.signWith(signingKey, Jwts.SIG.HS256).compact();
}
```

**Ce que tu dis.** « Le jeton contient le nom d'utilisateur, le rôle, les dates
d'émission et d'expiration (60 minutes), et pour un fournisseur son
identifiant fournisseur. Il est signé en HS256 avec une clé secrète partagée,
fournie par la configuration centralisée. C'est un exemple du pattern
**Builder**. »

**Questions probables.**

- *Le contenu du jeton est-il secret ?* Non, il est seulement encodé en
  Base64, n'importe qui peut le lire. C'est la signature qui empêche de le
  modifier. Donc aucune donnée sensible dedans.
- *Comment déconnecter quelqu'un avant l'expiration ?* Avec un JWT pur, on ne
  peut pas l'annuler. La déconnexion supprime le cookie côté navigateur. Pour
  aller plus loin : une liste de jetons révoqués, ou des jetons courts avec un
  jeton de rafraîchissement.
- *Pourquoi HS256 et pas RS256 ?* HS256 utilise une seule clé partagée, plus
  simple dans un système fermé. RS256 utilise une clé privée pour signer et
  une clé publique pour vérifier : c'est mieux quand des services extérieurs
  doivent vérifier, et c'est ce que ferait Keycloak.

### 3. Le cookie : `web-app/.../controller/AuthWebController.java`

```java
Cookie cookie = new Cookie(CookieJwtAuthenticationFilter.COOKIE_NAME, loginResponse.token());
cookie.setHttpOnly(true);
cookie.setPath("/");
cookie.setMaxAge(60 * 60);
// cookie.setSecure(true); // a activer des que l'appli tourne en HTTPS
response.addCookie(cookie);
```

**Ce que tu dis.** « Après la connexion, le jeton est rangé dans un cookie
**HttpOnly** : le JavaScript de la page ne peut pas le lire, donc une faille
XSS ne permettrait pas de le voler. `Secure` est prêt mais commenté, parce
qu'en local je suis en HTTP ; en production il faut l'activer. »

### 4. La sécurité de l'interface : `web-app/.../security/WebSecurityConfig.java`

```java
.csrf(csrf -> csrf
        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
.authorizeHttpRequests(auth -> auth
        .requestMatchers("/login", "/css/**", "/js/**", "/favicon.ico",
                "/actuator/health/**", "/error").permitAll()
        .anyRequest().authenticated())
.addFilterBefore(cookieJwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
```

**Ce que tu dis.** « Tout est fermé par défaut, sauf la page de connexion et
les fichiers statiques. Mon filtre qui lit le cookie passe avant celui de
Spring. Et la protection **CSRF** est active : comme le jeton est dans un
cookie envoyé automatiquement, il faut empêcher un autre site de déclencher
une action à ma place. Thymeleaf ajoute un champ caché `_csrf` dans chaque
formulaire. »

**Piège.** *Pourquoi le cookie CSRF n'est-il pas HttpOnly ?* C'est voulu
(`withHttpOnlyFalse`) : le jeton CSRF n'est pas secret vis-à-vis de la page
elle-même, il doit seulement être inconnu d'un **autre** site. Un autre site
ne peut pas lire les cookies de mon domaine.

### 5. Le relais du jeton : `order-service/.../config/FeignConfig.java`

```java
@Bean
public RequestInterceptor forwardAuthorizationHeader() {
    return template -> {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            String authorization = attributes.getRequest().getHeader("Authorization");
            if (authorization != null) {
                template.header("Authorization", authorization);
            }
        }
    };
}
```

**Ce que tu dis.** « Quand order-service appelle stock-service, il recopie le
jeton de l'utilisateur dans l'appel. Le service appelé applique ses règles à
**l'utilisateur réel**, pas à un compte technique. C'est ce qui a corrigé le
bug « Produit introuvable » : sans le jeton, stock-service refusait l'appel. »

**Question probable.** *Pourquoi pas un compte technique de service à
service ?* Ce serait un compte avec beaucoup de droits, utilisable pour tout :
si une faille permettait de l'utiliser, elle donnerait trop de pouvoir. Avec
le relais, chaque appel garde les droits limités de l'utilisateur (moindre
privilège).

### 6. La gateway : `gateway/.../routes/GatewayRoutesConfig.java`

```java
return route("stock-service")
        .route(path("/api/products/**")
                .or(path("/api/categories/**"))
                .or(path("/api/suppliers/**"))
                .or(path("/api/locations/**"))
                .or(path("/api/stocks/**"))
                .or(path("/api/movements/**")), http())
        .filter(lb("STOCK-SERVICE"))
        .build();
```

**Ce que tu dis.** « La gateway associe des préfixes d'adresse à un service.
`lb("STOCK-SERVICE")` veut dire : demande à Eureka où se trouve stock-service,
et répartis si plusieurs exemplaires tournent. Aucune adresse n'est écrite en
dur. » Et dans `GatewaySecurityConfig` : « seuls `/api/auth/**` et les
contrôles de santé sont ouverts, tout le reste demande un jeton valide. »

**Anecdote à raconter.** J'avais oublié `/api/locations/**` dans les routes :
la page des référentiels tombait en erreur. Depuis, le commentaire de la
classe le rappelle.

### 7. Un service qui se protège seul : `stock-service/.../security/StockSecurityConfig.java`

```java
converter.setJwtGrantedAuthoritiesConverter(jwt -> {
    String role = jwt.getClaimAsString("role");
    if (role == null) {
        return List.of();
    }
    return List.of(new SimpleGrantedAuthority("ROLE_" + role));
});
...
.csrf(AbstractHttpConfigurer::disable)
.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
.authorizeHttpRequests(auth -> auth
        .requestMatchers("/actuator/health/**", "/error").permitAll()
        .anyRequest().authenticated())
.oauth2ResourceServer(oauth2 -> oauth2.jwt(...))
```

**Ce que tu dis.** « Chaque service est un **resource server** : il vérifie
lui-même la signature du jeton. Je transforme le claim `role` en autorité
Spring `ROLE_EMPLOYE`, que `@PreAuthorize` sait lire. Le service est **sans
état** : aucune session côté serveur. »

**Questions probables.**

- *Pourquoi désactiver CSRF ici alors que tu l'actives dans la web-app ?* Ces
  services ne reçoivent pas de cookie : le jeton arrive dans l'en-tête
  `Authorization`, qu'un site piégé ne peut pas ajouter tout seul. L'attaque
  CSRF ne s'applique donc pas.
- *Cette configuration est recopiée dans chaque service, ce n'est pas de la
  duplication ?* Si, c'est un choix assumé pour garder les services
  indépendants. Avec plus de services, je la mettrais dans une bibliothèque
  partagée.

### 8. L'entrée de l'API : `stock-service/.../controller/StockMovementController.java`

```java
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
@PostMapping("/exits")
public ResponseEntity<Movement> exit(@Valid @RequestBody StockExitRequest request,
                                     @AuthenticationPrincipal Jwt jwt) {
    Movement movement = stockMovementService.recordExit(request, jwt.getSubject());
    auditPublisher.publish("STOCK_EXIT", "STOCK", request.productId(),
            java.util.Map.of("quantity", movement.getQuantity()));
    return ResponseEntity.status(201).body(movement);
}
```

Et le DTO `stock-service/.../dto/StockExitRequest.java` :

```java
public record StockExitRequest(
        @NotNull(message = "productId est obligatoire") Long productId,
        @NotNull(message = "locationId est obligatoire") Long locationId,
        @NotNull @Positive(message = "quantity doit etre positif") Integer quantity,
        String reason
) { }
```

**Ce que tu dis.** « Le contrôleur ne contient aucune règle métier. Il vérifie
le rôle avec `@PreAuthorize`, la forme de la requête avec `@Valid`, récupère
l'utilisateur **depuis le jeton** et pas depuis le formulaire, appelle le
service, publie l'audit et répond 201 Created. »

**Question probable.** *Pourquoi prendre le nom depuis le jeton ?* Si on le
prenait dans le corps de la requête, n'importe qui pourrait enregistrer un
mouvement au nom d'un autre. Le jeton, lui, est signé.

### 9. La règle métier : `stock-service/.../service/StockMovementService.java`

```java
@Transactional
public Movement recordExit(StockExitRequest request, String username) {
    Product product = getProduct(request.productId());
    Location location = getLocation(request.locationId());

    Stock stock = stockRepository.findByProductIdAndLocationId(product.getId(), location.getId())
            .orElseThrow(() -> new InsufficientStockException(
                    "Aucun stock enregistre pour " + product.getReference() + " a cet emplacement"));

    ensureSufficient(stock, request.quantity(), product.getReference());

    stock.setQuantity(stock.getQuantity() - request.quantity());
    stockRepository.save(stock);

    return saveMovement(MovementType.OUT, request.quantity(), request.reason(), product, username);
}
```

**Ce que tu dis.** « C'est le cœur du métier. La méthode est
**transactionnelle** : la mise à jour du stock et la création du mouvement sont
validées ensemble ou pas du tout. On vérifie que le produit et l'emplacement
existent (sinon 404), qu'il y a assez de stock (sinon 400 avec la quantité
disponible), puis on diminue le stock et on crée le mouvement OUT à mon nom.
**Aucune modification de stock ne se fait ailleurs** : c'est ce qui garantit
que l'historique est complet. »

Montre ensuite `recordTransfer` : « Le transfert retire d'un côté et ajoute de
l'autre dans la même transaction : on ne perd jamais de pièces entre deux
emplacements. »

**Questions probables.**

- *Que se passe-t-il si une exception arrive après le `save` ?* La transaction
  est annulée (rollback) : Spring annule par défaut sur une
  `RuntimeException`, et mes exceptions métier en sont.
- *Pourquoi le contrôle n'est-il pas seulement dans le formulaire ?* Le
  formulaire peut être contourné (Postman, outils du navigateur). La règle doit
  être côté serveur. Le contrôle dans l'écran est seulement du confort.

### 10. Les accès simultanés : `stock-service/.../model/Stock.java`

```java
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "location_id"}))
public class Stock {
    ...
    @Version
    @Column(nullable = false, columnDefinition = "bigint default 0")
    private Long version = 0L;
}
```

**Ce que tu dis.** « Deux protections. La contrainte d'unicité garantit une
seule ligne par produit et par emplacement. `@Version` fait du **verrouillage
optimiste** : Hibernate ajoute `WHERE version = ?` à la mise à jour ; si un
autre utilisateur a modifié la ligne entre-temps, aucune ligne n'est mise à
jour, une exception est levée et l'utilisateur reçoit un 409 « réessayez ». Je
l'ai vérifié avec 20 sorties lancées en même temps. »

**Question probable.** *Pourquoi optimiste et pas pessimiste ?* Le pessimiste
bloque la ligne dès la lecture et fait attendre les autres. Les conflits sont
rares dans une PME, donc on laisse tout le monde travailler et on traite le
conflit quand il arrive.

### 11. Les erreurs propres : `stock-service/.../exception/GlobalExceptionHandler.java`

```java
@ExceptionHandler(InsufficientStockException.class)
public ResponseEntity<Map<String, Object>> handleInsufficientStock(InsufficientStockException ex) {
    return body(HttpStatus.BAD_REQUEST, ex.getMessage());
}

@ExceptionHandler(DataIntegrityViolationException.class)
public ResponseEntity<Map<String, Object>> handleIntegrity(DataIntegrityViolationException ex) {
    ... // cle etrangere -> "Suppression impossible : cet element est encore utilise"
    return body(HttpStatus.CONFLICT, message);
}

@ExceptionHandler(ObjectOptimisticLockingFailureException.class)
public ResponseEntity<Map<String, Object>> handleConcurrentUpdate(...) {
    return body(HttpStatus.CONFLICT, "Le stock vient d'etre modifie par un autre utilisateur : reessayez");
}
```

**Ce que tu dis.** « Toutes les exceptions passent par cette classe, qui les
transforme en réponses JSON au même format : `timestamp`, `status`, `error`,
`message`. La web-app affiche directement le champ `message`. C'est ce qui
donne le message lisible quand on supprime une catégorie utilisée : la base
refuse à cause de la clé étrangère, et je traduis ce refus en 409. »

**Question probable.** *Pourquoi ne pas renvoyer le message technique de la
base ?* Il serait incompréhensible pour l'utilisateur et il donnerait des
informations sur la structure de la base à un attaquant.

### 12. L'IDOR : `stock-service/.../security/SupplierAccessGuard.java`

```java
public boolean canAccessSupplier(Long supplierId, Jwt jwt) {
    String role = jwt.getClaimAsString("role");
    if (!"FOURNISSEUR".equals(role)) {
        return true;
    }
    Number claimedSupplierId = jwt.getClaim("supplierId");
    return claimedSupplierId != null && supplierId.equals(claimedSupplierId.longValue());
}
```

Utilisé dans `SupplierPortalController` :

```java
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN','FOURNISSEUR')")
@GetMapping("/{id}/products")
public ResponseEntity<List<Product>> getProducts(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
    if (!accessGuard.canAccessSupplier(id, jwt)) {
        return ResponseEntity.status(403).build();
    }
    return ResponseEntity.ok(productRepository.findBySupplierId(id));
}
```

**Ce que tu dis.** « `@PreAuthorize` vérifie le **rôle**, mais ça ne suffit
pas : un fournisseur a le bon rôle pour appeler cette adresse avec n'importe
quel identifiant. Le garde vérifie que **la donnée lui appartient**, en
comparant l'identifiant demandé avec le `supplierId` de son jeton, que lui ne
peut pas modifier puisque le jeton est signé. J'ai mis ce contrôle dans une
classe à part pour pouvoir le tester seul. Le même garde existe dans
order-service. »

**Question probable.** *Pourquoi répondre 403 et pas 404 ?* Les deux se
défendent. 404 cacherait même l'existence de la ressource. J'ai choisi 403
parce que c'est plus clair pour le débogage et que les identifiants de
fournisseurs ne sont pas des informations sensibles. Si le jury préfère 404,
c'est une modification d'une ligne.

### 13. La machine à états : `order-service/.../service/OrderService.java`

```java
private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS =
        new EnumMap<>(OrderStatus.class);
static {
    ALLOWED_TRANSITIONS.put(OrderStatus.COMMANDEE, EnumSet.of(OrderStatus.EXPEDIEE));
    ALLOWED_TRANSITIONS.put(OrderStatus.EXPEDIEE, EnumSet.of(OrderStatus.EN_LIVRAISON));
    ALLOWED_TRANSITIONS.put(OrderStatus.EN_LIVRAISON, EnumSet.of(OrderStatus.LIVREE));
    ALLOWED_TRANSITIONS.put(OrderStatus.LIVREE, EnumSet.noneOf(OrderStatus.class));
}

@Transactional
public Order updateStatus(Long orderId, OrderStatus newStatus) {
    ...
    Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.get(order.getStatus());
    if (!allowed.contains(newStatus)) {
        throw new InvalidStatusTransitionException(
                "Transition refusee : " + order.getStatus() + " -> " + newStatus);
    }
    ...
}
```

**Ce que tu dis.** « Les transitions autorisées sont décrites comme des
**données**, dans une table, et pas dans une suite de `if`. Ajouter un statut,
c'est ajouter une ligne. Toute transition absente de la table est refusée avec
un 409. »

**Question probable.** *Pourquoi `EnumMap` ?* C'est une `Map` optimisée quand
les clés sont une énumération : plus rapide et plus lisible.

### 14. Les tests

**Test unitaire :** `stock-service/src/test/.../service/StockMovementServiceTest.java`

```java
@ExtendWith(MockitoExtension.class)
class StockMovementServiceTest {
    @Mock private StockRepository stockRepository;
    ...
    @InjectMocks private StockMovementService stockMovementService;

    @Test
    void exit_rejected_whenStockInsufficient() {
        Stock existing = new Stock();
        existing.setQuantity(4);
        ...
        when(stockRepository.findByProductIdAndLocationId(1L, 10L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> stockMovementService.recordExit(
                new StockExitRequest(1L, 10L, 10, "Commande client"), "e.martin"))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("insuffisant");

        assertThat(existing.getQuantity()).isEqualTo(4);
    }
}
```

**Ce que tu dis.** « Les repositories sont remplacés par des **mocks** Mockito
: le test est rapide et ne dépend d'aucune base. Je prépare la situation
(4 pièces en stock), j'agis (je demande 10), je vérifie : l'exception est levée
et le stock n'a pas bougé. C'est le schéma préparer, agir, vérifier. »

**Test de sécurité :** `stock-service/src/test/.../controller/ProductControllerSecurityTest.java`

```java
@WebMvcTest(ProductController.class)
@Import(StockSecurityConfig.class)
class ProductControllerSecurityTest {
    @Test
    @WithMockUser(roles = "EMPLOYE")
    void employe_cannotCreateProduct() throws Exception {
        mockMvc.perform(post("/api/products") ...)
                .andExpect(status().isForbidden());
    }
}
```

**Ce que tu dis.** « Ce test charge le vrai contrôleur et la vraie
configuration de sécurité, sans base de données. Il prouve que
`@PreAuthorize` est réellement appliqué : un employé reçoit 403. »

**Démonstration possible.** Ouvre le test, Ctrl + Maj + F10 pour le lancer, et
montre la barre verte. Puis, pour prouver que le test sert à quelque chose :
retire `'MANAGER',` de l'annotation dans `ProductController`, relance, le test
`manager_canCreateProduct` devient rouge. Remets la ligne. C'est très
convaincant et ça prend 30 secondes.

### Bonus : la configuration

- `config-repo/stock-service.yml` : « le port, la base avec
  `${DB_HOST:localhost}` (la variable d'environnement si elle existe, sinon la
  valeur par défaut), `ddl-auto: update` avec un commentaire qui explique ce
  qu'on ferait en production. »
- `docker-compose.yml` : « chaque service attend que PostgreSQL soit en bonne
  santé (`condition: service_healthy`) avant de démarrer. »

## Partie 4 : les exercices de modification en direct

Pour chaque exercice : la demande du jury, ce qu'il veut vérifier, les étapes,
le code, comment prouver que ça marche, et la phrase à dire.

Tout le code ci-dessous a été appliqué sur une copie du projet, compilé, et
les tests ajoutés ont été lancés : **ils passent tous**.

**La règle d'or :** annonce ton plan **avant** de taper. « Je vais modifier le
service, puis ajouter un test, puis le lancer. » Le jury évalue ta démarche
autant que le résultat.

### Exercice 1 : changer une règle métier (niveau facile)

**Demande.** « Le client veut interdire toute sortie de plus de 100 pièces en
une seule fois. »

**Ce que le jury vérifie.** Que tu sais **où** placer une règle métier (dans le
service, pas dans le contrôleur ni seulement dans l'écran) et que tu penses au
test.

**Étapes.**

1. Ctrl + N, `StockMovementService`.
2. Ajouter une constante en haut de la classe, juste après
   `public class StockMovementService {` :

```java
private static final int MAX_EXIT_QUANTITY = 100;
```

3. Au début de `recordExit`, avant toute autre ligne :

```java
if (request.quantity() > MAX_EXIT_QUANTITY) {
    throw new IllegalArgumentException(
            "Une sortie ne peut pas depasser " + MAX_EXIT_QUANTITY + " unites en une fois");
}
```

4. Dire : « Je lève une `IllegalArgumentException`, que le
   `GlobalExceptionHandler` transforme déjà en 400. Je n'ai rien à ajouter
   pour que l'utilisateur voie le message. »

5. Ajouter le test dans `StockMovementServiceTest` (Ctrl + Maj + T depuis le
   service) :

```java
@Test
void exit_rejected_whenQuantityAbove100() {
    assertThatThrownBy(() -> stockMovementService.recordExit(
            new StockExitRequest(1L, 10L, 101, "Gros chantier"), "e.martin"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("100");

    verify(stockRepository, never()).save(any());
}
```

Ajouter l'import manquant avec Alt + Entrée sur `never` (c'est
`org.mockito.Mockito.never`).

6. Lancer le test : vert.

**Phrase à dire.** « J'ai placé le contrôle **avant** toute lecture en base :
on refuse au plus tôt, sans travail inutile. Et le test vérifie que le stock
n'est jamais enregistré. »

**Amélioration à proposer.** « Dans un vrai projet, je mettrais 100 dans la
configuration (`stock-service.yml`) avec `@Value`, pour que le client puisse le
changer sans recompiler. »

### Exercice 2 : changer un droit d'accès (niveau facile)

**Demande.** « Les employés doivent maintenant pouvoir faire des transferts. »

**Ce que le jury vérifie.** Que tu sais où sont les droits, que tu penses aux
**deux côtés** (API et écran), et que tu le prouves par un test.

**Étapes.**

1. Ctrl + N, `StockMovementController`, méthode `transfer`.
2. Remplacer :

```java
@PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
@PostMapping("/transfers")
```

par :

```java
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
@PostMapping("/transfers")
```

3. **Côté écran**, deux endroits dans web-app :
   - `templates/stock.html` : en haut, `canManage` vaut vrai pour MANAGER et
     ADMIN, et sert à afficher le transfert **et** l'inventaire. Ne pas le
     modifier (l'inventaire doit rester réservé). Changer seulement la section
     du transfert :
     `<section class="panel" th:if="${canManage}" aria-labelledby="tr-title">`
     devient
     `<section class="panel" th:if="${currentRole == 'EMPLOYE' or canManage}" aria-labelledby="tr-title">`.
   - `controller/StockWebController.java`, méthode du `@PostMapping("/transfers")` :
     passer son `@PreAuthorize` à `hasAnyRole('EMPLOYE','MANAGER','ADMIN')`.

4. Dire : « Il faut modifier les deux. Si je ne change que l'écran, l'API
   refuse avec 403. Si je ne change que l'API, l'employé n'a pas le bouton. La
   règle qui protège vraiment, c'est celle de l'API. »

5. Test : créer `StockMovementControllerSecurityTest` dans
   `stock-service/src/test/java/com/stock_service/controller/` :

```java
@WebMvcTest(StockMovementController.class)
@Import(StockSecurityConfig.class)
class StockMovementControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StockMovementService stockMovementService;

    @MockitoBean
    private AuditPublisher auditPublisher;

    private static final String TRANSFER_JSON =
            "{\"productId\":1,\"fromLocationId\":10,\"toLocationId\":20,\"quantity\":5}";

    @Test
    void employe_canTransfer() throws Exception {
        Movement movement = new Movement();
        movement.setQuantity(5);
        when(stockMovementService.recordTransfer(any(), anyString())).thenReturn(movement);

        mockMvc.perform(post("/api/stocks/transfers")
                        .with(jwt()
                                .jwt(j -> j.subject("employe").claim("role", "EMPLOYE"))
                                .authorities(new SimpleGrantedAuthority(
                                        "ROLE_EMPLOYE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRANSFER_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void fournisseur_cannotTransfer() throws Exception {
        mockMvc.perform(post("/api/stocks/transfers")
                        .with(jwt()
                                .jwt(j -> j.subject("fournisseur").claim("role", "FOURNISSEUR"))
                                .authorities(new SimpleGrantedAuthority(
                                        "ROLE_FOURNISSEUR")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRANSFER_JSON))
                .andExpect(status().isForbidden());
    }
}
```

Les imports sont proposés par Alt + Entrée. Les deux moins évidents :
`SecurityMockMvcRequestPostProcessors.jwt` (dans `spring-security-test`) et
`SimpleGrantedAuthority`.

**Pourquoi `jwt()` ici et pas `@WithMockUser` ?** Parce que le contrôleur lit
`jwt.getSubject()` grâce à `@AuthenticationPrincipal Jwt` : il faut un vrai
objet `Jwt` dans le contexte de sécurité. `@WithMockUser` suffit quand le
contrôleur ne lit pas le jeton, comme dans `ProductControllerSecurityTest`.
Si tu sais expliquer cette nuance, tu marques des points.

**Phrase à dire.** « J'ai testé le cas autorisé **et** un cas refusé : un test
de droits qui ne vérifie que le succès ne prouve pas grand-chose. »

### Exercice 3 : écrire un test sur une règle de sécurité (niveau moyen)

**Demande.** « Écrivez un test qui prouve qu'un fournisseur ne peut pas voir
les données d'un autre fournisseur dans stock-service. »

**Ce que le jury vérifie.** Que tu sais écrire un test unitaire simple et
choisir les bons cas.

**Étapes.** Créer `SupplierAccessGuardTest` dans
`stock-service/src/test/java/com/stock_service/security/` :

```java
package com.stock_service.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.assertj.core.api.Assertions.assertThat;

class SupplierAccessGuardTest {

    private final SupplierAccessGuard guard = new SupplierAccessGuard();

    private Jwt jwt(String role, Long supplierId) {
        Jwt.Builder builder = Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .subject("test")
                .claim("role", role);
        if (supplierId != null) {
            builder.claim("supplierId", supplierId);
        }
        return builder.build();
    }

    @Test
    void manager_canAccessAnySupplier() {
        assertThat(guard.canAccessSupplier(2L, jwt("MANAGER", null))).isTrue();
    }

    @Test
    void supplier_canAccessOwnData() {
        assertThat(guard.canAccessSupplier(1L, jwt("FOURNISSEUR", 1L))).isTrue();
    }

    @Test
    void supplier_cannotAccessAnotherSupplier() {
        assertThat(guard.canAccessSupplier(2L, jwt("FOURNISSEUR", 1L))).isFalse();
    }

    @Test
    void supplier_withoutClaim_isRefused() {
        assertThat(guard.canAccessSupplier(1L, jwt("FOURNISSEUR", null))).isFalse();
    }
}
```

**Phrase à dire.** « Pas besoin de Spring ni de mock : le garde est une classe
simple, je l'instancie avec `new`. C'est justement pour ça que je l'ai sorti du
contrôleur. Je teste quatre cas : un manager, le fournisseur sur ses données,
le fournisseur sur les données d'un autre, et un jeton fournisseur mal formé
sans identifiant. Ce dernier cas vérifie qu'en cas de doute, on **refuse**. »

### Exercice 4 : ajouter une route d'API (niveau moyen)

**Demande.** « Ajoutez une route qui renvoie les produits d'une catégorie. »

**Ce que le jury vérifie.** Que tu respectes les couches (contrôleur, service,
repository) et que tu connais Spring Data.

**Étapes.**

1. **Repository** (`ProductRepository`) : une seule ligne, Spring Data écrit
   la requête à partir du nom.

```java
List<Product> findByCategoryId(Long categoryId);
```

2. **Service** (`ProductService`) :

```java
public List<Product> getProductsByCategory(Long categoryId) {
    return productRepository.findByCategoryId(categoryId);
}
```

3. **Contrôleur** (`ProductController`), à placer avant la méthode
   `getAllProducts` :

```java
@GetMapping("/category/{categoryId}")
public ResponseEntity<List<Product>> getByCategory(@PathVariable Long categoryId) {
    return ResponseEntity.ok(productService.getProductsByCategory(categoryId));
}
```

4. Dire : « Pas besoin d'ajouter `@PreAuthorize` : il est déjà sur la classe,
   donc la lecture est ouverte aux employés, managers et admins. Pas besoin non
   plus de toucher la gateway : `/api/products/**` est déjà routé vers
   stock-service. »

5. Prouver : redémarrer stock-service, puis dans Postman `GET
   http://localhost:8222/api/products/category/1` avec l'en-tête
   `Authorization: Bearer <jeton>` (jeton obtenu par `POST /api/auth/login`).
   Sans jeton : 401.

**Question piège possible.** *Comment Spring sait-il écrire la requête ?* Il
découpe le nom de la méthode : `findBy` + `Category` (l'attribut `category`
de `Product`) + `Id` (son attribut `id`). Il génère l'équivalent de
`SELECT p FROM Product p WHERE p.category.id = ?1`.

### Exercice 5 : ajouter un champ de bout en bout (niveau difficile)

**Demande.** « Ajoutez une unité au produit (pièce, kg, mètre), visible dans la
liste et modifiable dans le formulaire. »

**Ce que le jury vérifie.** Que tu connais **toutes** les couches touchées par
une donnée, d'un bout à l'autre de l'application.

**Étapes côté stock-service.**

1. `model/Product.java`, après `description` :

```java
@Column(length = 20)
private String unit = "piece";
```

2. `service/ProductService.java`, dans `updateProduct`, après
   `setDescription` (sinon la modification ne serait jamais enregistrée) :

```java
existing.setUnit(changes.getUnit());
```

3. **Le piège.** À la compilation, une erreur apparaît dans
   `config/DemoDataSeedConfig.java` :

```
no suitable constructor found for Product(<nulltype>, String, String, String,
BigDecimal, int, Category, Supplier)
```

**Pourquoi.** `Product` a l'annotation Lombok `@AllArgsConstructor`, qui
génère un constructeur avec **tous** les champs. J'ai ajouté un champ, donc le
constructeur a maintenant un paramètre de plus, et les 4 appels du jeu de
données de démonstration ne correspondent plus.

**Correction.** Dans `DemoDataSeedConfig`, ajouter `"piece"` après la
description dans chacun des 4 `new Product(...)`, par exemple :

```java
new Product(null, "VM8-042", "Vis M8 x 40 inox",
        "Boite de 100", "piece", new BigDecimal("12.50"), 50, visserie, visto)
```

**Si ça t'arrive devant le jury, c'est une chance.** Lis l'erreur à voix
haute, explique la cause (Lombok et le constructeur généré), corrige. Le jury
voit exactement ce qu'il veut voir : quelqu'un qui lit une erreur et en trouve
la cause au lieu de paniquer.

4. Base de données : rien à faire en développement. `ddl-auto: update` ajoute
   la colonne `unit` au démarrage. Dire : « En production, j'écrirais un
   script Flyway `ALTER TABLE product ADD COLUMN unit VARCHAR(20) DEFAULT
   'piece'`, parce que le schéma ne doit pas évoluer tout seul. »

**Étapes côté web-app.**

5. Les deux records `client/dto/CreateProductRequest.java` et
   `client/dto/ProductView.java` : ajouter `String unit,` après
   `String description,`.

6. `controller/ProductWebController.java`, dans `create` **et** `update` :
   ajouter le paramètre

```java
@RequestParam(defaultValue = "piece") String unit,
```

et le passer au constructeur : `new CreateProductRequest(reference, name,
description, unit, price, ...)`.

7. `templates/product-edit.html`, après le champ Description :

```html
<label>Unité<input type="text" name="unit" maxlength="20" th:value="${product.unit()}"/></label>
```

8. `templates/products.html` : ajouter `<th scope="col">Unité</th>` dans
   l'en-tête, `<td th:text="${p.unit()}">-</td>` dans la ligne, le même champ
   dans le formulaire de création, et passer le `colspan` de la ligne « Aucun
   produit » de 8/7 à 9/8.

9. Relancer stock-service et web-app, créer un produit, vérifier la colonne.

**Phrase à dire.** « Une donnée traverse quatre couches : l'entité et la base,
le service qui recopie les champs, le DTO échangé entre les services, et
l'écran. Oublier une seule couche donne un champ qui ne s'enregistre pas ou ne
s'affiche pas. »

**Variante à proposer.** « Comme la liste des unités est fermée, une
énumération `Unit { PIECE, KG, METRE }` avec `@Enumerated(EnumType.STRING)`
serait plus sûre qu'un texte libre, et l'écran afficherait une liste
déroulante. »

### Exercice 6 : diagnostiquer une panne (niveau difficile)

**Demande.** « La page des commandes affiche une erreur. Trouvez pourquoi. »
(Le jury peut aussi arrêter un conteneur pour voir ta réaction.)

**Ce que le jury vérifie.** Ta **méthode**, pas la réponse.

**La démarche à dire et à faire, dans l'ordre :**

1. **Reproduire** : « Je refais l'action pour voir l'erreur exacte. »
2. **Lire le message** affiché. Un code 401, 403, 404, 409 ou 503 indique
   déjà la piste (voir le tableau du lexique).
3. **Remonter le chemin de la requête** (partie 2) : web-app, gateway, service.
4. **Lire les journaux du service appelé**, pas seulement de celui qui
   affiche l'erreur :

```
docker compose ps                      # quels conteneurs tournent ?
docker compose logs --tail=50 order-service
docker compose logs --tail=50 gateway
```

5. **Vérifier Eureka** sur `http://localhost:8761` : le service est-il inscrit ?
6. **Isoler l'appel** avec Postman directement sur la gateway, pour savoir si
   le problème vient de l'API ou de l'écran.
7. **Corriger la cause**, pas le symptôme, puis **ajouter un test** pour que ça
   ne revienne pas.

**Les pannes probables et leur cause :**

| Symptôme | Cause probable | Vérification |
|---|---|---|
| 503 juste après le démarrage | Service pas encore inscrit dans Eureka | Attendre 30 s, regarder la page Eureka |
| 503 qui dure | Conteneur arrêté ou en échec | `docker compose ps`, puis les logs |
| Retour à la page de connexion | Jeton expiré ou refusé | Se reconnecter ; si ça recommence, logs du service |
| 401 entre deux services | Jeton non relayé par Feign | Présence de `FeignConfig` dans le service appelant |
| 500 | Exception non prévue | Logs du service : la trace indique la ligne |
| Erreur de connexion à la base | PostgreSQL arrêté ou mauvais mot de passe | `docker compose logs postgres`, variables `DB_*` |

**Phrase à dire.** « Je ne devine pas, je remonte le chemin de la requête et je
lis les journaux du service qui a vraiment échoué. C'est comme ça que j'ai
trouvé le jeton non relayé : l'erreur s'affichait dans order-service, mais le
refus venait de stock-service. »

## Partie 5 : la méthode face à une demande imprévue

Le jury peut demander une modification qui n'est pas dans cette liste. Voici
la méthode, applicable à tout :

1. **Reformuler** la demande : « Si je comprends bien, vous voulez que... ».
   Ça te donne du temps et ça évite de partir dans la mauvaise direction.
2. **Situer** la modification : quelle couche ? quel service ? « C'est une
   règle métier, donc dans le service. » « C'est un droit, donc
   `@PreAuthorize`. » « C'est une donnée, donc entité, DTO et écran. »
3. **Annoncer le plan** en une phrase avant de taper.
4. **Faire le plus petit changement** qui répond à la demande.
5. **Prouver** : un test, un appel Postman ou l'écran.
6. **Dire ce que tu ferais de plus** avec plus de temps (configuration,
   migration Flyway, test supplémentaire).

**Si tu bloques :** dis où tu en es et ce que tu chercherais. « Je ne me
souviens pas de la syntaxe exacte, je la chercherais dans la documentation de
Spring Data. Le principe, c'est... ». Le jury préfère un raisonnement juste
avec une syntaxe approximative à une syntaxe juste sans raisonnement.

**Ce qu'il ne faut jamais faire :**

- Taper en silence pendant deux minutes.
- Copier du code sans pouvoir l'expliquer.
- Dire « normalement ça marche » sans le prouver.
- Paniquer devant une ligne rouge : c'est le compilateur qui t'aide.

## Plan d'entraînement

| Jour | À faire | Objectif |
|---|---|---|
| J-10 | Partie 1 : les raccourcis, puis le fil rouge de la partie 2 | Le chemin en moins de 3 minutes |
| J-9 | Partie 3, fichiers 1 à 7 : ouvrir, expliquer à voix haute | Sans lire la fiche |
| J-8 | Partie 3, fichiers 8 à 14 | Sans lire la fiche |
| J-7 | Exercices 1 et 2 | Moins de 5 minutes chacun |
| J-6 | Exercices 3 et 4 | Moins de 8 minutes chacun |
| J-5 | Exercice 5 | Moins de 15 minutes, piège compris |
| J-4 | Exercice 6 : arrêter un conteneur au hasard et trouver lequel | Méthode dite à voix haute |
| J-3 | Tous les exercices à la suite, chronométrés | Fluidité |
| J-2 | Faire faire les exercices devant quelqu'un | Parler en tapant |
| J-1 | **Annuler toutes les modifications** (voir ci-dessous) et relancer les tests | Projet propre pour l'épreuve |

**Important : travaille sur une branche à part.** Avant de t'entraîner :

```
git checkout -b entrainement
```

Après chaque séance : `git checkout master`, puis `git branch -D
entrainement`. Ton projet de soutenance reste intact. Ne pousse jamais la
branche d'entraînement sur GitHub.
