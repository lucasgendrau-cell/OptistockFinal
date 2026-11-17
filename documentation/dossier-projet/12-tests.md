# Tests

## Stratégie

La stratégie suit la **pyramide des tests** : beaucoup de tests unitaires
rapides sur les règles métier, des tests ciblés sur la sécurité web, quelques
tests d'intégration (chargement du contexte sur de vraies bases), et un
parcours de bout en bout dans un vrai navigateur.

```mermaid
flowchart TB
    E2E["<b>Bout en bout</b> — Playwright<br/>1 parcours, 72 vérifications<br/>(4 rôles, toute la pile, vrai navigateur)"]
    INT["<b>Intégration</b> — @SpringBootTest<br/>9 tests : contexte Spring complet sur PostgreSQL / MongoDB réels"]
    SEC["<b>Sécurité web</b> — @WebMvcTest + spring-security-test<br/>4 tests : @PreAuthorize réellement appliqué"]
    UNIT["<b>Unitaires</b> — JUnit 5 + Mockito + AssertJ<br/>62 tests : règles de gestion, cas d'erreur, IDOR"]
    E2E --- INT --- SEC --- UNIT
    style E2E fill:#FEF3C7,stroke:#92400E
    style INT fill:#DBEAFE,stroke:#1E40AF
    style SEC fill:#E0E7FF,stroke:#3730A3
    style UNIT fill:#DCFCE7,stroke:#166534
```

| Niveau | Objectif | Outils | Exécution |
|---|---|---|---|
| Unitaire | Vérifier chaque règle de gestion isolément, y compris les cas d'erreur | JUnit 5, Mockito (dépôts et clients Feign simulés), AssertJ | `./mvnw test` — quelques secondes |
| Sécurité web | Prouver que les annotations de sécurité sont effectivement appliquées par Spring | `@WebMvcTest`, `@WithMockUser`, `@MockitoBean` | `./mvnw test` |
| Intégration | Vérifier que chaque service démarre avec sa configuration et sa base | `@SpringBootTest` | `./mvnw verify` (CI : conteneurs PostgreSQL et MongoDB) |
| Bout en bout | Valider les parcours utilisateurs réels, toutes couches confondues | Playwright (Chromium) | `npm test` sur la pile démarrée |
| Manuel / exploratoire | Tester l'API point par point | Postman | Pendant le développement |

## Inventaire des tests automatisés

| Module | Classe de test | Tests | Ce qui est vérifié |
|---|---|---:|---|
| auth-service | `AuthServiceTest` | 5 | Connexion réussie ; refus identifiant inconnu, mot de passe faux, compte désactivé ; connexion maintenue si l'audit est injoignable |
| auth-service | `UserManagementServiceTest` | 8 | Hachage et non-exposition du mot de passe ; doublon refusé ; lien fournisseur obligatoire/interdit (RG13) ; mot de passe inchangé si vide ; interdiction de se supprimer/désactiver (RG14) ; 404 |
| stock-service | `StockMovementServiceTest` | 8 | Entrées (création et cumul), sorties (succès, stock insuffisant, aucune ligne), produit inconnu, transfert, source = destination |
| stock-service | `StockAdjustmentTest` | 2 | Inventaire : remplacement de la quantité et écart tracé ; création d'une ligne absente |
| stock-service | `ReferenceDataServiceTest` | 6 | Résolution catégorie/fournisseur, id client ignoré, références inconnues ou manquantes, modification et suppression de catégorie |
| stock-service | `ProductControllerSecurityTest` | 4 | Employé lit mais ne crée pas (403) ; manager crée (201) ; anonyme refusé (401) |
| order-service | `OrderServiceTest` | 7 | Création avec vérification Feign ; produit inconnu ; service stock en panne ; transitions valides et invalides ; dates |
| order-service | `OrderLifecycleTest` | 7 | Fournisseur déduit du produit ; incohérence refusée ; modification/annulation à COMMANDEE seulement (RG08) |
| order-service | `OrderAccessGuardTest` | 5 | Accès interne ; fournisseur à ses données ; refus des données d'un autre (IDOR) ; jeton sans `supplierId` |
| messaging-service | `MessagingServiceTest` | 9 | Matrice de contacts (RG11) ; message à soi-même refusé ; conversation unique quel que soit l'initiateur ; lecture réservée aux participants |
| messaging-service | `MessagingContactsTest` | 5 | Contacts proposés par rôle ; exclusion de soi ; marquage « lu » des seuls messages reçus |
| 9 modules | `*ApplicationTests` | 9 | Démarrage du contexte Spring complet |
| **Total** | | **75** | **75 réussis, 0 échec** (exécution `./mvnw verify` des 9 modules) |

## Exemple de test unitaire

```java
@ExtendWith(MockitoExtension.class)
class OrderLifecycleTest {
    @Mock private OrderRepository orderRepository;
    @Mock private StockServiceClient stockServiceClient;
    @InjectMocks private OrderService orderService;

    @Test
    void update_rejected_onceShipped() {
        when(orderRepository.findById(7L)).thenReturn(Optional.of(order(OrderStatus.EXPEDIEE)));

        assertThatThrownBy(() -> orderService.update(7L, 25, null))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void create_rejected_whenSupplierDoesNotMatchProduct() {
        when(stockServiceClient.getProduct(1L)).thenReturn(
                new ProductSummary(1L, "CB-042", "Courroie", new ProductSummary.SupplierRef(3L, "Acme")));

        assertThatThrownBy(() -> orderService.create(new CreateOrderRequest(1L, 9L, 5, null)))
                .isInstanceOf(IllegalArgumentException.class);
        verify(orderRepository, never()).save(any());       // rien n'est écrit
    }
}
```

Structure **Arrange – Act – Assert**, un comportement par test, noms
explicites (`methode_resultat_condition`). Les dépendances (base, appels
Feign) sont simulées par Mockito : le test vérifie la règle, pas
l'infrastructure.

## Exemple de test de sécurité

```java
@WebMvcTest(ProductController.class)
@Import(StockSecurityConfig.class)
class ProductControllerSecurityTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private ProductService productService;
    @MockitoBean private AuditPublisher auditPublisher;

    @Test
    @WithMockUser(roles = "EMPLOYE")
    void employe_cannotCreateProduct() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(PRODUCT_JSON))
               .andExpect(status().isForbidden());
    }
}
```

Ce test prouve que l'annotation `@PreAuthorize` n'est pas seulement
présente dans le code, mais **effectivement appliquée** par Spring Security.

## Jeu d'essai — fonctionnalité représentative : la sortie de stock

Contexte initial : produit **VM8-042** (« Vis M8 x 40 inox », seuil 50),
stock de 180 unités à l'emplacement **Entrepôt A** (n°1), aucune ligne à
l'**Entrepôt B** (n°2). Requêtes envoyées au gateway
(`http://localhost:8222`) ; résultats **réellement obtenus** lors de
l'exécution du 17/11/2026.

| N° | Utilisateur | Donnée en entrée | Résultat attendu | Résultat obtenu | Statut |
|---|---|---|---|---|---|
| 1 | employe | `POST /api/stocks/exits` produit 1, emplacement 1, quantité 20, motif « Atelier » | 201 ; stock 180 → 160 ; mouvement OUT de 20 par `employe` | 201 ; stock 160 ; mouvement n°10 `OUT`, 20, motif « Atelier » | ✔ |
| 2 | employe | quantité **999** | 400 « Stock insuffisant » ; stock inchangé | 400 « Stock insuffisant pour VM8-042 : disponible 160, demande 999 » ; stock inchangé (160) | ✔ |
| 3 | employe | emplacement **2** (aucune ligne de stock) | 400 « Aucun stock enregistré… » | 400 « Aucun stock enregistre pour VM8-042 a cet emplacement » | ✔ |
| 4 | employe | produit **999** inexistant | 404 « Produit introuvable » | 404 « Produit introuvable : 999 » | ✔ |
| 5 | employe | quantité **0** | 400 (validation `@Positive`) | 400 « quantity doit etre positif » | ✔ |
| 6 | anonyme | sans jeton | 401 | 401 | ✔ |
| 7 | fournisseur | jeton FOURNISSEUR | 403 (rôle non autorisé) | 403 ; stock final inchangé (160) | ✔ |
| 8 | employe (interface) | formulaire « Sortie » quantité 500 sur JT-12 (stock 150) | message d'erreur rouge, pas de mouvement | « Stock insuffisant pour JT-12… » affiché | ✔ |

Test de **concurrence** (même jour) : 20 sorties d'une unité envoyées
simultanément sur la ligne « EC-M8 / Entrepôt A » (stock 12).

| Attendu | Obtenu | Statut |
|---|---|---|
| Aucune mise à jour perdue : stock final = 12 − nombre de sorties acceptées ; un mouvement par sortie acceptée ; les autres refusées proprement | 9 réponses 201, 11 réponses 409 ; stock final **3** (= 12 − 9) ; **9** mouvements enregistrés | ✔ |

Jeu d'essai complémentaire — **cycle de vie d'une commande** :

| N° | Action | Attendu | Obtenu | Statut |
|---|---|---|---|---|
| 1 | Manager crée une commande de 30 « CB-042 » sans préciser de fournisseur | 201, statut COMMANDEE, fournisseur = 1 (Acme, déduit) | 201, `"status":"COMMANDEE"`, `"supplierId":1` | ✔ |
| 2 | Manager modifie la quantité à 40 | 200, quantité 40 | 200, `"quantity":40` | ✔ |
| 3 | Fournisseur n°1 passe la commande à EXPEDIEE | 200, date d'expédition renseignée | 200, `"shippedDate":"2026-11-17T18:32:47…"` | ✔ |
| 4 | Manager tente EXPEDIEE → LIVREE | 409 « Transition refusée » | 409 « Transition refusee : EXPEDIEE -> LIVREE » | ✔ |
| 5 | Manager tente de modifier la commande expédiée | 409 | 409 « Commande 1 deja EXPEDIEE : seule une commande au statut COMMANDEE peut etre modifiee ou annulee » | ✔ |
| 6 | Fournisseur n°1 lit les commandes du fournisseur n°2 | 403 | 403 | ✔ |
| 7 | Manager annule une commande COMMANDEE | 204, commande supprimée | 204 | ✔ |
| 8 | Journal d'audit (admin) | Événements CREATE, UPDATE, STATUS_CHANGE, CANCEL présents | 14 événements dont `CREATE`, `UPDATE`, `STATUS_CHANGE`, `CANCEL` | ✔ |

## Tests de bout en bout (Playwright)

Le script `e2e-tests/optistock-e2e.js` pilote Chromium et rejoue les
parcours de chaque rôle :

| Bloc | Vérifications (extrait) |
|---|---|
| Connexion | Redirection vers la connexion si non connecté ; message en cas de mauvais mot de passe |
| Administrateur | Les 10 pages répondent 200 ; CRUD catégorie, emplacement, fournisseur ; suppression d'une catégorie utilisée refusée avec message ; CRUD produit, référence en double refusée ; recherche ; entrée, sortie refusée puis acceptée, transfert, inventaire ; filtre des mouvements ; création, modification et avancement d'une commande ; création d'un compte fournisseur lié, modification, désactivation, suppression ; pas de bouton de suppression sur son propre compte ; journal d'audit alimenté ; demande de réapprovisionnement |
| Manager | Pages autorisées ; `/admin/users` refusé (403) ; envoi d'un message |
| Employé | Pas de lien « Commandes », `/orders` refusé (403) ; pas de création de produit ni de transfert ; destinataires limités aux managers ; badge de message non lu ; réponse dans le fil |
| Fournisseur | Arrivée sur son portail ; ses produits seulement ; portail d'un autre fournisseur refusé ; catalogue refusé (403) ; ses commandes ; pas de création ; réception de la demande de réapprovisionnement |
| Sécurité de session | Cookie falsifié → connexion ; déconnexion effective |

**Résultat : 72 / 72 vérifications réussies**, obtenu dans trois
configurations : pile lancée localement, pile lancée sur bases vides en
configuration centralisée, et pile complète lancée par **Docker Compose**.

## Anomalies détectées par les tests

Les tests ont joué leur rôle : ils ont révélé de vrais défauts, corrigés
avant livraison (détails au chapitre 14).

| Détecté par | Anomalie | Correction |
|---|---|---|
| `mvn verify` | Dépendances de test déclarées dans `<dependencyManagement>` (donc absentes) | Déplacées dans `<dependencies>` |
| Test de sécurité | `@WebMvcTest` déplacé de paquet et intégration MockMvc/Security séparée en Spring Boot 4 | Nouveau paquet + `spring-boot-starter-security-test` |
| Test de sécurité | `contextId` Feign avec « _ » refusé (nom d'hôte invalide) | Renommage |
| Essai API | Création de commande toujours en échec (JWT non relayé par order-service) | `FeignConfig` ajouté |
| Essai API | Table `order` impossible à créer | `@Table(name = "purchase_order")` |
| E2E | Page d'audit en erreur 500 (apostrophe dans une expression Thymeleaf) | Apostrophe typographique |
| E2E | 503 au démarrage (cache de découverte de 35 s) | Cache réduit à 5 s, erreur 503 explicite |
| Vérification MongoDB | Audit écrit dans la base `test` | Propriété Boot 4 `spring.mongodb.uri` |
| Revue « et si deux utilisateurs… » | Mise à jour perdue possible sur sorties simultanées | Verrouillage optimiste `@Version`, 409 explicite, test de charge concurrente |
