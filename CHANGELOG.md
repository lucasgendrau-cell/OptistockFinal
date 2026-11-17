# Journal des modifications

Base de départ : la version de travail du zip `OptiStock.zip` (commit `d61b97b`).
Aucun port (gateway 8222, web-app 8080) ni identifiant PostgreSQL n'a été changé.

## Corrections de bugs bloquants
- **gateway** : route `/api/locations/**` manquante (pages Stock/Référentiels en erreur) ; `/error` ouvert (un 503 devenait 401).
- **auth-service** : configuré en *resource server* (toute route protégée répondait 401 → panel admin et messagerie inopérants).
- **order-service** : table `order` (mot réservé SQL) → `purchase_order` ; JWT non relayé vers stock-service (création de commande impossible).
- **audit-service** : `spring.mongodb.uri` (Boot 4) — les journaux partaient dans la base `test`.
- **poms** : dépendances de test placées dans `<dependencyManagement>` ; test de sécurité adapté à Boot 4.
- **CI** : `mvnw` sans droit d'exécution ; **docker-compose** : variables et ports faux.
- **stock-service** : mise à jour perdue possible sur sorties simultanées → verrouillage optimiste.

## Fonctionnalités ajoutées
- CRUD complet (API + écrans) : produits, catégories, fournisseurs, emplacements, comptes ; commandes modifiables/annulables tant que « Commandée ».
- Transferts et inventaires dans l'interface ; état du stock par emplacement ; recherche et filtres.
- Tableau de bord : alertes sous le seuil + bouton « Commander », commandes en cours/en retard, messages non lus.
- Fournisseur déduit du produit à la commande (plus de saisie d'id).
- Messagerie : destinataires autorisés proposés, non-lus, réponse dans le fil.
- Journal d'audit métier (CRUD, statuts, stock) + écran Administration > Journal d'audit.
- Données et comptes de démonstration (désactivables : `DEMO_DATA=false`).
- Pages d'erreur claires, session expirée gérée, accessibilité renforcée, responsive.

## Configuration, déploiement, tests
- `config-repo/` = contenu du dépôt **OptiStockConfig** ; `application.yaml` locaux réduits au nom + import du config-server ; profil `native` de secours.
- `docker-compose.yml` réécrit et **testé** ; CI avec job E2E.
- 75 tests JUnit, parcours E2E Playwright (72 vérifications).

## Fichiers ajoutés (133)

**README.md/** (1)

- `README.md`

**audit-service/** (1)

- `audit-service/src/test/resources/application.yaml`

**auth-service/** (9)

- `auth-service/src/main/java/com/auth_service/controller/UserController.java`
- `auth-service/src/main/java/com/auth_service/dto/CreateUserRequest.java`
- `auth-service/src/main/java/com/auth_service/dto/UpdateEnabledRequest.java`
- `auth-service/src/main/java/com/auth_service/dto/UpdateUserRequest.java`
- `auth-service/src/main/java/com/auth_service/dto/UserView.java`
- `auth-service/src/main/java/com/auth_service/exception/UserAlreadyExistsException.java`
- `auth-service/src/main/java/com/auth_service/service/UserManagementService.java`
- `auth-service/src/test/java/com/auth_service/service/UserManagementServiceTest.java`
- `auth-service/src/test/resources/application.yaml`

**config-repo/** (9)

- `config-repo/README.md`
- `config-repo/application.yml`
- `config-repo/audit-service.yml`
- `config-repo/auth-service.yml`
- `config-repo/gateway.yml`
- `config-repo/messaging-service.yml`
- `config-repo/order-service.yml`
- `config-repo/stock-service.yml`
- `config-repo/web-app.yml`

**dnspython-2.9.2-py3-none-any.whl/** (1)

- `dnspython-2.9.2-py3-none-any.whl`

**documentation/** (67)

- `documentation/.gitignore`
- `documentation/GUIDE-UTILISATEUR.md`
- `documentation/OptiStock-Dossier-Projet-CDA.pdf`
- `documentation/OptiStock-Preparation-Jury.pdf`
- `documentation/OptiStock-Soutenance-CDA.pptx`
- `documentation/PREPARATION-JURY.md`
- `documentation/README.md`
- `documentation/RGAA-DECLARATION.md`
- `documentation/SONARCLOUD-SETUP.md`
- `documentation/captures/admin-audit.png`
- `documentation/captures/admin-commandes.png`
- `documentation/captures/admin-comptes.png`
- `documentation/captures/admin-dashboard.png`
- `documentation/captures/admin-edition-compte.png`
- `documentation/captures/admin-edition-produit.png`
- `documentation/captures/admin-mouvements.png`
- `documentation/captures/admin-portail-fournisseur.png`
- `documentation/captures/admin-produits.png`
- `documentation/captures/admin-referentiels.png`
- `documentation/captures/admin-stock.png`
- `documentation/captures/employe-dashboard.png`
- `documentation/captures/employe-messagerie.png`
- `documentation/captures/employe-stock.png`
- `documentation/captures/fournisseur-commandes.png`
- `documentation/captures/fournisseur-messagerie.png`
- `documentation/captures/fournisseur-portail.png`
- `documentation/captures/login.png`
- `documentation/captures/mobile-dashboard.png`
- `documentation/diagrammes/04-gestion-projet-1.png`
- `documentation/diagrammes/05-specifications-1.png`
- `documentation/diagrammes/05-specifications-2.png`
- `documentation/diagrammes/06-maquettage-1.png`
- `documentation/diagrammes/07-architecture-1.png`
- `documentation/diagrammes/07-architecture-2.png`
- `documentation/diagrammes/07-architecture-3.png`
- `documentation/diagrammes/07-architecture-4.png`
- `documentation/diagrammes/08-donnees-1.png`
- `documentation/diagrammes/08-donnees-2.png`
- `documentation/diagrammes/08-donnees-3.png`
- `documentation/diagrammes/10-frontend-1.png`
- `documentation/diagrammes/11-securite-1.png`
- `documentation/diagrammes/12-tests-1.png`
- `documentation/diagrammes/13-deploiement-1.png`
- `documentation/diagrammes/13-deploiement-2.png`
- `documentation/dossier-projet/01-introduction.md`
- `documentation/dossier-projet/02-resume.md`
- `documentation/dossier-projet/03-contexte.md`
- `documentation/dossier-projet/04-gestion-projet.md`
- `documentation/dossier-projet/05-specifications.md`
- `documentation/dossier-projet/06-maquettage.md`
- `documentation/dossier-projet/07-architecture.md`
- `documentation/dossier-projet/08-donnees.md`
- `documentation/dossier-projet/09-backend.md`
- `documentation/dossier-projet/10-frontend.md`
- `documentation/dossier-projet/11-securite.md`
- `documentation/dossier-projet/12-tests.md`
- `documentation/dossier-projet/13-deploiement.md`
- `documentation/dossier-projet/14-difficultes.md`
- `documentation/dossier-projet/15-veille.md`
- `documentation/dossier-projet/16-bilan.md`
- `documentation/dossier-projet/17-annexes.md`
- `documentation/outils/build-dossier.js`
- `documentation/outils/build-preparation.js`
- `documentation/outils/build-presentation.js`
- `documentation/outils/dossier-template.html`
- `documentation/outils/dossier.css`
- `documentation/outils/export-diagrammes.js`

**e2e-tests/** (4)

- `e2e-tests/README.md`
- `e2e-tests/captures.js`
- `e2e-tests/optistock-e2e.js`
- `e2e-tests/package.json`

**gateway/** (1)

- `gateway/src/test/resources/application.yaml`

**infra/** (1)

- `infra/postgres/schema-reference.sql`

**messaging-service/** (4)

- `messaging-service/src/main/java/com/messaging_service/dto/ConversationSummary.java`
- `messaging-service/src/main/java/com/messaging_service/exception/DependencyUnavailableException.java`
- `messaging-service/src/test/java/com/messaging_service/service/MessagingContactsTest.java`
- `messaging-service/src/test/resources/application.yaml`

**order-service/** (6)

- `order-service/src/main/java/com/order_service/audit/AuditPublisher.java`
- `order-service/src/main/java/com/order_service/client/AuditServiceClient.java`
- `order-service/src/main/java/com/order_service/config/FeignConfig.java`
- `order-service/src/main/java/com/order_service/dto/UpdateOrderRequest.java`
- `order-service/src/test/java/com/order_service/service/OrderLifecycleTest.java`
- `order-service/src/test/resources/application.yaml`

**pymongo-4.20.0-cp313-cp313-manylinux2014_x86_64.manylinux_2_17_x86_64.manylinux_2_28_x86_64.whl/** (1)

- `pymongo-4.20.0-cp313-cp313-manylinux2014_x86_64.manylinux_2_17_x86_64.manylinux_2_28_x86_64.whl`

**stock-service/** (7)

- `stock-service/src/main/java/com/stock_service/audit/AuditPublisher.java`
- `stock-service/src/main/java/com/stock_service/client/AuditServiceClient.java`
- `stock-service/src/main/java/com/stock_service/config/DemoDataSeedConfig.java`
- `stock-service/src/main/java/com/stock_service/dto/StockAdjustmentRequest.java`
- `stock-service/src/test/java/com/stock_service/service/ReferenceDataServiceTest.java`
- `stock-service/src/test/java/com/stock_service/service/StockAdjustmentTest.java`
- `stock-service/src/test/resources/application.yaml`

**web-app/** (21)

- `web-app/src/main/java/com/web_app/client/AuditClient.java`
- `web-app/src/main/java/com/web_app/client/dto/AuditLogView.java`
- `web-app/src/main/java/com/web_app/client/dto/ContactView.java`
- `web-app/src/main/java/com/web_app/client/dto/StockAdjustmentRequest.java`
- `web-app/src/main/java/com/web_app/client/dto/StockTransferRequest.java`
- `web-app/src/main/java/com/web_app/client/dto/StockView.java`
- `web-app/src/main/java/com/web_app/client/dto/UpdateOrderRequest.java`
- `web-app/src/main/java/com/web_app/client/dto/UpdateUserRequest.java`
- `web-app/src/main/java/com/web_app/controller/AuditWebController.java`
- `web-app/src/main/java/com/web_app/security/CurrentUser.java`
- `web-app/src/main/resources/static/js/app.js`
- `web-app/src/main/resources/templates/admin-user-edit.html`
- `web-app/src/main/resources/templates/audit.html`
- `web-app/src/main/resources/templates/error.html`
- `web-app/src/main/resources/templates/fragments/flash.html`
- `web-app/src/main/resources/templates/fragments/head.html`
- `web-app/src/main/resources/templates/fragments/movement-type.html`
- `web-app/src/main/resources/templates/order-edit.html`
- `web-app/src/main/resources/templates/product-edit.html`
- `web-app/src/main/resources/templates/referentiel-edit.html`
- `web-app/src/test/resources/application.yaml`

## Fichiers modifiés (104)

**.env.example/** (1)

- `.env.example`

**.github/** (1)

- `.github/workflows/ci.yml`

**README-DOCKER.md/** (1)

- `README-DOCKER.md`

**audit-service/** (2)

- `audit-service/src/main/java/com/audit_service/security/AuditSecurityConfig.java`
- `audit-service/src/main/resources/application.yaml`

**auth-service/** (8)

- `auth-service/pom.xml`
- `auth-service/src/main/java/com/auth_service/config/DataSeedConfig.java`
- `auth-service/src/main/java/com/auth_service/controller/AuthController.java`
- `auth-service/src/main/java/com/auth_service/exception/GlobalExceptionHandler.java`
- `auth-service/src/main/java/com/auth_service/repository/UserRepository.java`
- `auth-service/src/main/java/com/auth_service/security/SecurityConfig.java`
- `auth-service/src/main/java/com/auth_service/service/AuthService.java`
- `auth-service/src/main/resources/application.yaml`

**config-server/** (1)

- `config-server/src/main/resources/application.yaml`

**discovery/** (1)

- `discovery/src/main/resources/application.yaml`

**docker-compose.yml/** (1)

- `docker-compose.yml`

**gateway/** (4)

- `gateway/Dockerfile`
- `gateway/src/main/java/com/gateway/routes/GatewayRoutesConfig.java`
- `gateway/src/main/java/com/gateway/security/GatewaySecurityConfig.java`
- `gateway/src/main/resources/application.yaml`

**messaging-service/** (8)

- `messaging-service/pom.xml`
- `messaging-service/src/main/java/com/messaging_service/client/AuthServiceClient.java`
- `messaging-service/src/main/java/com/messaging_service/controller/MessagingController.java`
- `messaging-service/src/main/java/com/messaging_service/exception/GlobalExceptionHandler.java`
- `messaging-service/src/main/java/com/messaging_service/repository/MessageRepository.java`
- `messaging-service/src/main/java/com/messaging_service/security/MessagingSecurityConfig.java`
- `messaging-service/src/main/java/com/messaging_service/service/MessagingService.java`
- `messaging-service/src/main/resources/application.yaml`

**order-service/** (10)

- `order-service/pom.xml`
- `order-service/src/main/java/com/order_service/client/dto/ProductSummary.java`
- `order-service/src/main/java/com/order_service/controller/OrderController.java`
- `order-service/src/main/java/com/order_service/dto/CreateOrderRequest.java`
- `order-service/src/main/java/com/order_service/exception/GlobalExceptionHandler.java`
- `order-service/src/main/java/com/order_service/model/Order.java`
- `order-service/src/main/java/com/order_service/repository/OrderRepository.java`
- `order-service/src/main/java/com/order_service/security/OrderSecurityConfig.java`
- `order-service/src/main/java/com/order_service/service/OrderService.java`
- `order-service/src/main/resources/application.yaml`

**stock-service/** (28)

- `stock-service/pom.xml`
- `stock-service/src/main/java/com/stock_service/client/AuthServiceClient.java`
- `stock-service/src/main/java/com/stock_service/client/MessagingServiceClient.java`
- `stock-service/src/main/java/com/stock_service/client/dto/UserSummary.java`
- `stock-service/src/main/java/com/stock_service/config/FeignConfig.java`
- `stock-service/src/main/java/com/stock_service/controller/CategoryController.java`
- `stock-service/src/main/java/com/stock_service/controller/LocationController.java`
- `stock-service/src/main/java/com/stock_service/controller/ProductController.java`
- `stock-service/src/main/java/com/stock_service/controller/StockMovementController.java`
- `stock-service/src/main/java/com/stock_service/controller/SupplierController.java`
- `stock-service/src/main/java/com/stock_service/controller/SupplierPortalController.java`
- `stock-service/src/main/java/com/stock_service/dto/RestockRequest.java`
- `stock-service/src/main/java/com/stock_service/exception/GlobalExceptionHandler.java`
- `stock-service/src/main/java/com/stock_service/model/Category.java`
- `stock-service/src/main/java/com/stock_service/model/Location.java`
- `stock-service/src/main/java/com/stock_service/model/Product.java`
- `stock-service/src/main/java/com/stock_service/model/Stock.java`
- `stock-service/src/main/java/com/stock_service/model/Supplier.java`
- `stock-service/src/main/java/com/stock_service/repository/MovementRepository.java`
- `stock-service/src/main/java/com/stock_service/security/StockSecurityConfig.java`
- `stock-service/src/main/java/com/stock_service/security/SupplierAccessGuard.java`
- `stock-service/src/main/java/com/stock_service/service/CategoryService.java`
- `stock-service/src/main/java/com/stock_service/service/LocationService.java`
- `stock-service/src/main/java/com/stock_service/service/ProductService.java`
- `stock-service/src/main/java/com/stock_service/service/StockMovementService.java`
- `stock-service/src/main/java/com/stock_service/service/SupplierService.java`
- `stock-service/src/main/resources/application.yaml`
- `stock-service/src/test/java/com/stock_service/controller/ProductControllerSecurityTest.java`

**web-app/** (38)

- `web-app/Dockerfile`
- `web-app/src/main/java/com/web_app/client/CategoryClient.java`
- `web-app/src/main/java/com/web_app/client/LocationClient.java`
- `web-app/src/main/java/com/web_app/client/MessagingClient.java`
- `web-app/src/main/java/com/web_app/client/OrderClient.java`
- `web-app/src/main/java/com/web_app/client/ProductClient.java`
- `web-app/src/main/java/com/web_app/client/StockOpsClient.java`
- `web-app/src/main/java/com/web_app/client/SupplierClient.java`
- `web-app/src/main/java/com/web_app/client/UserAdminClient.java`
- `web-app/src/main/java/com/web_app/client/dto/ConversationView.java`
- `web-app/src/main/java/com/web_app/client/dto/MessageView.java`
- `web-app/src/main/java/com/web_app/config/GlobalModelAttributes.java`
- `web-app/src/main/java/com/web_app/controller/AdminUserWebController.java`
- `web-app/src/main/java/com/web_app/controller/AuthWebController.java`
- `web-app/src/main/java/com/web_app/controller/DashboardController.java`
- `web-app/src/main/java/com/web_app/controller/MessagingWebController.java`
- `web-app/src/main/java/com/web_app/controller/MovementWebController.java`
- `web-app/src/main/java/com/web_app/controller/OrderWebController.java`
- `web-app/src/main/java/com/web_app/controller/ProductWebController.java`
- `web-app/src/main/java/com/web_app/controller/ReferenceDataWebController.java`
- `web-app/src/main/java/com/web_app/controller/StockWebController.java`
- `web-app/src/main/java/com/web_app/controller/SupplierPortalWebController.java`
- `web-app/src/main/java/com/web_app/controller/WebExceptionHandler.java`
- `web-app/src/main/java/com/web_app/security/WebSecurityConfig.java`
- `web-app/src/main/resources/application.yaml`
- `web-app/src/main/resources/static/css/app.css`
- `web-app/src/main/resources/templates/admin-users.html`
- `web-app/src/main/resources/templates/dashboard.html`
- `web-app/src/main/resources/templates/error-generic.html`
- `web-app/src/main/resources/templates/fragments/sidebar.html`
- `web-app/src/main/resources/templates/login.html`
- `web-app/src/main/resources/templates/messages.html`
- `web-app/src/main/resources/templates/movements.html`
- `web-app/src/main/resources/templates/orders.html`
- `web-app/src/main/resources/templates/portail.html`
- `web-app/src/main/resources/templates/products.html`
- `web-app/src/main/resources/templates/referentiels.html`
- `web-app/src/main/resources/templates/stock.html`
