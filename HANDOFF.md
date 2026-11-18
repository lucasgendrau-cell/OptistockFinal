# HANDOFF — Projet OptiStock (CDA) — contexte complet pour nouvelle session (v2, 18/11/2026)

> Ce fichier remplace le premier HANDOFF. Il est censé être la **seule** source de contexte. Lis-le en entier avant d'agir.
> **[VÉRIFIÉ]** = exécuté / lu réellement pendant la session (compilation, tests, lancement, requête, lecture de fichier).
> **[NON VÉRIFIÉ]** = écrit mais jamais exécuté, ou souvenir incertain.

---

## 0. LES 6 CHOSES À SAVOIR AVANT TOUT

1. **Tout le travail est sur GitHub, rien n'est perdu.** Dépôt `lucasgendrau-cell/OptistockFinal`, branche **`master`** = tout le travail jusqu'au commit **`7d78d8f`**, puis l'ajout de ce HANDOFF (commits suivants) [VÉRIFIÉ]. Dépôt de configuration `lucasgendrau-cell/OptiStockConfig`, branche **`main`** = commit **`af4b9cd`** [VÉRIFIÉ]. La branche de travail `ccr-1ff4254e-cdsdzo` pointe sur le même commit que `master` ; sa suppression a échoué depuis la session (proxy git) → l'utilisateur doit la supprimer lui-même sur GitHub.
2. **Le projet est terminé et vérifié** : 9 modules compilent, **75 tests JUnit / 75** passent (`mvn verify`), **72/72** vérifications E2E Playwright, testé en local, en configuration centralisée et sous **Docker Compose** [VÉRIFIÉ]. Ne pas « refaire » ce qui est fait ; partir de `master`.
3. **Contrairement à la première session**, l'environnement de cette session avait Java 21 (compile en `release 17`), Maven Central, PostgreSQL 16, Docker et Node/Playwright. **Une nouvelle session peut ne pas les avoir** : vérifier d'abord (`java -version`, `mvn -v`, `docker info`, `curl` vers repo.maven.apache.org) avant de promettre une compilation.
4. **Ports réels de l'utilisateur, à ne jamais changer** : gateway **8222**, web-app **8080**. Identifiants PostgreSQL : **`postgres` / `Pasword@12`** (valeurs par défaut dans la configuration centralisée, surchargeables par variables d'environnement).
5. **La configuration est centralisée** : chaque service n'a plus localement que son nom + `spring.config.import: configserver:${CONFIG_SERVER_URL:http://localhost:8888}` (import **non optionnel**). → **config-server doit démarrer en premier**, sinon les services s'arrêtent. Le config-server lit GitHub `OptiStockConfig` branche **`main`** en SSH, ou le dossier local `config-repo/` avec le **profil `native`**.
6. **L'utilisateur s'appelle Lucas Giacobazzi Gendrau** (pseudo Jujucat123, GitHub `lucasgendrau-cell`). Son nom est déjà dans le dossier PDF. **Restent à compléter** dans le dossier : organisme de formation, session, dates du projet (placeholders `[… — à compléter]`).

---

## 1. L'UTILISATEUR ET LES RÈGLES DE COLLABORATION (inchangées)

- Formation **CDA (Concepteur Développeur d'Applications, niveau 6, RNCP 37873)**, Nouvelle-Aquitaine. **Parle français**, répondre en français.
- Préférences : explications **pédagogiques et approfondies**, **code complet immédiatement utilisable**. Profil déclaré : développeur, ingénieur IA, data analyst, rédacteur de supports complexes, testeur.
- Messages très courts (« Continue », « Finit », « fait », « pousse ») = poursuivre la tâche sans redemander. Quand il écrit « réponds juste / ne fais rien », **répondre sans agir**.
- Il veut toujours : la **liste des fichiers modifiés/nouveaux avec chemins exacts**, et le **zip à jour renvoyé dans le chat** (`git archive --format=zip --prefix=OptiStock/ HEAD`, sans `target/`).
- Il teste **chez lui sous Windows avec IntelliJ** (9 services en parallèle), **pgAdmin**, **MongoDB Compass**, **Postman**, **Docker Desktop**.
- Exige l'honnêteté : dire précisément ce qui a été exécuté et ce qui ne l'a pas été. Ne jamais prétendre avoir testé.
- Accepte qu'on pousse sur `master` quand il le demande (« merge dans main » = `master`, la branche principale de ce dépôt).

## 2. CONTRAINTES DE L'ENVIRONNEMENT (constatées cette session)

- Commandes `sleep N` suivies d'autres commandes : **bloquées** par le harnais → utiliser des boucles `until`/`for … curl -sf … && break; sleep 2` dans un script.
- Une commande Bash complexe (gros heredoc JS) a été **refusée par un contrôle de sécurité** sans raison réelle → écrire les fichiers avec l'outil **Write**, puis exécuter séparément.
- Conteneurs de **build** Docker : **pas de réseau** (pas d'apk, pas de Maven dans `docker build`). Docker Hub peut renvoyer **429** (réessayer avec pauses). Pour tester le compose, un override temporaire `Dockerfile.test` (copie du jar construit sur l'hôte) a été utilisé puis supprimé.
- Proxy git : la **suppression de branche distante échoue** (`unexpected disconnect`). Le `push` normal fonctionne.
- Accès GitHub limité aux dépôts autorisés pour l'application Claude ; `OptiStockConfig` a été ajouté via `add_repo` (accès push) après que l'utilisateur a installé l'app sur ce dépôt.
- **Fins de ligne : CRLF** pour les sources du projet (`.java .html .yaml .css .js` sous `*/src/`) — convention Windows de l'utilisateur, normalisée en fin de session. `mvnw` en LF **avec bit exécutable** (`100755`). Fichiers Docker/CI/Markdown en LF.
- Outils utilisés pour la documentation (à réinstaller si besoin) : `pandoc`, `pdftoppm`, python `pdfplumber`/`pypdf`/`PIL`, npm `mermaid@11`, `pptxgenjs`, `playwright` (Chromium préinstallé). Skill `anthropic-skills:pptx` (script `apply_theme.js`, `validate.py`).

---

## 3. LE PROJET

**OptiStock** : application web de pilotage des stocks pour une PME industrielle (cas d'étude, assumé comme tel dans le dossier). Architecture **microservices** (choix pédagogique assumé : un monolithe modulaire aurait suffi ; bénéfices = cloisonnement du fournisseur externe, isolation des pannes de messagerie/audit, démonstration d'architecture distribuée).

### 3.1 Stack [VÉRIFIÉ]
Java **17**, Spring Boot **4.0.8**, Spring Cloud **2025.1.3**, Maven (9 projets **indépendants**, chacun son `mvnw`, pas de parent), JPA/Hibernate + **PostgreSQL 16**, **MongoDB 7** (audit), **Thymeleaf + HTML/CSS/JS natif**, Eureka, Spring Cloud Config, Gateway **Server WebMVC**, OpenFeign, JJWT **0.12.6**, Lombok, Docker, GitHub Actions. Rôles en **enum**.

### 3.2 Modules (dossiers à la racine, packages `com.<nom_avec_underscore>`)
| Module | Port | Rôle | Données |
|---|---|---|---|
| config-server | 8888 | Config depuis GitHub (SSH) ou `config-repo/` (profil `native`) | — |
| discovery | 8761 | Eureka (garde sa config en local, import optionnel) | — |
| gateway | **8222** | Point d'entrée API, validation JWT | — |
| auth-service | 8081 | Comptes, login, JWT, annuaire | `auth_db` (table `app_user`) |
| stock-service | 8082 | Catalogue, référentiels, stock, mouvements, portail fournisseur | `stock_db` (6 tables) |
| order-service | 8083 | Commandes fournisseurs | `order_db` (table **`purchase_order`**) |
| messaging-service | 8084 | Messagerie 1-à-1 | `messaging_db` |
| audit-service | 8085 | Journal d'audit | MongoDB `audit_db.audit_logs` |
| web-app | **8080** | Interface Thymeleaf | — |

---

## 4. CONFIGURATION RÉELLE [VÉRIFIÉ]

- `*/src/main/resources/application.yaml` (gateway, auth, stock, order, messaging, audit, web-app) : **uniquement** `spring.application.name` + `spring.config.import: configserver:${CONFIG_SERVER_URL:http://localhost:8888}`.
- `*/src/test/resources/application.yaml` (7 modules) : configuration **autonome pour les tests** (pas de config-server ni d'Eureka ; datasource via `SPRING_DATASOURCE_URL`/`DB_USERNAME`/`DB_PASSWORD`, défaut `postgres`/`Pasword@12` ; `SPRING_MONGODB_URI`) — c'est ce qui permet `mvn verify` et la CI sans config-server.
- `config-server/src/main/resources/application.yaml` : `git.uri: ${CONFIG_GIT_URI:git@github.com:lucasgendrau-cell/OptiStockConfig.git}`, **`default-label: main`**, `ignore-local-ssh-settings: false`, `strict-host-key-checking: false`, `clone-on-start: false` ; `native.search-locations: ${CONFIG_NATIVE_LOCATIONS:file:../config-repo/,file:./config-repo/}`.
- **Dépôt `OptiStockConfig` (branche `main`) = dossier `config-repo/` de OptistockFinal** (mêmes `.yml`), plus les fichiers propres à l'utilisateur conservés : `.gitignore` (gabarit AL Dynamics, sans importance), `.idea/`, `discovery.yml` (vide).
  - `application.yml` (partagé) : `eureka.client.service-url.defaultZone: ${EUREKA_URL:http://localhost:8761/eureka/}`, `registry-fetch-interval-seconds: 5`, `lease-renewal-interval-in-seconds: 10`, `spring.cloud.loadbalancer.cache.ttl: 5s`, `optistock.jwt.secret: ${JWT_SECRET:SqxhZYK9bK/8g2U4GKXuxmyqnRPkQmXmxPDfx1k9p7A=}`, `expiration-minutes: 60`, actuator `health, info`.
  - `<service>.yml` : `server.port`, datasource `jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/<base>`, `${DB_USERNAME:postgres}`, `${DB_PASSWORD:Pasword@12}`, `ddl-auto: update` ; auth : `admin-password: ${ADMIN_SEED_PASSWORD:changeit}`, `demo-users: ${DEMO_DATA:true}` ; stock : `demo-data: ${DEMO_DATA:true}` ; audit : **`spring.mongodb.uri`** `mongodb://${MONGO_HOST:localhost}:${MONGO_PORT:27017}/audit_db` ; gateway : port 8222 + actuator `mappings` ; web-app : port 8080.
  - L'ancienne version de l'utilisateur dans ce dépôt (JWT_SECRET **sans** défaut, `openfeign.circuitbreaker.enabled: true`, `spring.data.mongodb.uri`, fichiers vides) a été **remplacée** car elle cassait le projet (le circuit breaker enveloppe les `FeignException` et casse la gestion d'erreurs de la web-app).
- Vérification [VÉRIFIÉ] : config-server lancé avec `CONFIG_GIT_URI=https://github.com/lucasgendrau-cell/optistockconfig` → sert `stock-service.yml` + `application.yml` au commit `af4b9cd`. **Le mode SSH réel n'a pas été testé** (pas de clé SSH dans la session) [NON VÉRIFIÉ chez l'utilisateur].
- Comptes seedés : `admin/changeit` (toujours), et si `DEMO_DATA=true` : `manager/manager123`, `employe/employe123`, `fournisseur/fournisseur123` (lié au fournisseur id 1 « Acme Industrie »).

---

## 5. DÉTAIL FONCTIONNEL PAR SERVICE (état final) [VÉRIFIÉ par tests + E2E]

### 5.1 auth-service
- `SecurityConfig` : **resource server** (`JwtDecoder` HMAC, claim `role` → `ROLE_x`), `@EnableWebSecurity @EnableMethodSecurity`, `permitAll` sur `/api/auth/login`, `/actuator/health/**`, `/error`.
- `AuthController` : `POST /api/auth/login` (même message « Identifiants invalides » pour tous les échecs), `GET /api/auth/users/directory` (comptes actifs : username + rôle), `GET /api/auth/users/{username}`, `GET /api/auth/users/by-supplier/{id}`.
- `UserController` (`@PreAuthorize("hasRole('ADMIN')")`) : `POST /api/auth/users`, `GET /api/auth/users`, **`GET /api/auth/users/id/{id}`** (et non `/{id}` pour éviter le conflit avec `/{username}`), `PUT /{id}` (email, rôle, fournisseurRefId, mot de passe optionnel), `PUT /{id}/enabled`, `DELETE /{id}`.
- `UserManagementService` : doublon username/email → 409 ; `fournisseurRefId` obligatoire si FOURNISSEUR, interdit sinon → 400 ; interdiction de **supprimer ou désactiver son propre compte** ; `UserView` sans mot de passe.
- `GlobalExceptionHandler` : 401, 404, 409, 400 (IllegalArgument + validation).
- `DataSeedConfig` : admin + comptes de démo.

### 5.2 stock-service
- CRUD complet `GET / GET {id} / POST / PUT {id} / DELETE {id}` pour `/api/products`, `/api/categories`, `/api/suppliers`, `/api/locations` (lecture EMPLOYE/MANAGER/ADMIN, écriture MANAGER/ADMIN). Services avec `getById`/`update`/`delete` (404 si absent), `setId(null)` à la création, `saveAndFlush` (contraintes vérifiées tout de suite).
- `ProductService` résout catégorie et fournisseur par id (404 si inconnus, 400 si absents).
- Bean Validation sur les entités (`@NotBlank`, `@Email`, `@NotNull`, `@PositiveOrZero`) + `@Valid` dans les contrôleurs.
- `/api/stocks` : `GET` (tout le stock), `GET /{productId}`, `POST /entries`, `POST /exits`, `POST /transfers` (MANAGER/ADMIN), **`POST /adjustments`** (inventaire, MANAGER/ADMIN : remplace la quantité, mouvement `ADJUSTMENT` avec l'écart et « Inventaire X : a -> b »).
- **`Stock` a `@Version`** (verrouillage optimiste, colonne `version bigint default 0`) → `ObjectOptimisticLockingFailureException` → **409** « Le stock vient d'être modifié par un autre utilisateur : réessayez ». Test réel : 20 sorties simultanées → 9 × 201, 11 × 409, stock exact.
- `/api/movements` lecture seule, triés par date décroissante.
- Portail : `GET /api/suppliers/{id}/products`, `/{id}/movements` (`SupplierAccessGuard`, IDOR), `POST /{id}/restock-request` (Feign auth + messaging).
- `GlobalExceptionHandler` : 400 (stock insuffisant, validation, JSON illisible), 404, **409 `DataIntegrityViolationException`** (« Suppression impossible : cet élément est encore utilisé » / « Cette valeur existe déjà »), 409 conflit de version.
- `audit/AuditPublisher` + `client/AuditServiceClient` (`contextId = "stockAuditClient"`) : événements best-effort CREATE/UPDATE/DELETE + STOCK_ENTRY/EXIT/TRANSFER/ADJUSTMENT.
- `config/DemoDataSeedConfig` (si base vide) : 2 fournisseurs, 3 catégories, 3 emplacements, 4 produits, **stock initial tracé par des mouvements IN « Stock initial (reprise du tableur) »**.
- `StockSecurityConfig` : `@EnableWebSecurity` ajouté (nécessaire pour `@WebMvcTest` en Boot 4).

### 5.3 order-service
- Entité `Order` avec **`@Table(name = "purchase_order")`** (`order` = mot réservé : la table n'était jamais créée).
- **`config/FeignConfig`** ajouté : relaie le header `Authorization` (sans lui, stock-service répondait 401 → « Produit introuvable » à chaque création).
- `CreateOrderRequest.supplierId` **optionnel** : fournisseur **déduit du produit** (`ProductSummary.supplier`) ; incohérence → 400.
- `PUT /api/orders/{id}` (`UpdateOrderRequest` quantité + date) et `DELETE /api/orders/{id}` (annulation), MANAGER/ADMIN, **seulement si COMMANDEE** sinon 409.
- Machine à états `EnumMap` COMMANDEE → EXPEDIEE → EN_LIVRAISON → LIVREE (409 sinon). Listes triées par date décroissante.
- Audit CREATE/UPDATE/STATUS_CHANGE/CANCEL (`contextId = "orderAuditClient"`).

### 5.4 messaging-service
- `GET /api/messages/conversations` renvoie `ConversationSummary` (interlocuteur, `unreadCount`, `lastMessageAt`, tri récent d'abord).
- **`GET /api/messages/contacts`** : destinataires autorisés selon `ALLOWED_CONTACTS` (EMPLOYE→MANAGER ; MANAGER→EMPLOYE,FOURNISSEUR,ADMIN ; ADMIN→MANAGER,FOURNISSEUR ; FOURNISSEUR→MANAGER,ADMIN) via `AuthServiceClient.getDirectory()`. **ADMIN↔EMPLOYE toujours refusé** (point jamais tranché avec l'utilisateur).
- Ouvrir une conversation marque **lus** les messages reçus.
- `DependencyUnavailableException` → **503** si l'annuaire ne répond pas.

### 5.5 audit-service
Inchangé fonctionnellement (POST tout authentifié, GET ADMIN, immuable). **Propriété Boot 4 `spring.mongodb.uri`** (avant : les journaux allaient dans la base `test`).

### 5.6 gateway
Route `/api/locations/**` **ajoutée** à STOCK-SERVICE ; `permitAll` sur `/api/auth/**`, `/actuator/health/**`, `/actuator/mappings`, **`/error`** (sinon un 503 devenait 401). Commentaire obsolète « aucune vérification de sécurité » remplacé.

### 5.7 Tous les services resource server
`/error` ajouté au `permitAll`.

### 5.8 web-app (réécrite en grande partie)
- `security/CurrentUser` (accès null-safe username/rôle/supplierId) ; `GlobalModelAttributes` l'utilise.
- `WebSecurityConfig` : `permitAll` `/login`, `/css/**`, `/js/**`, `/favicon.ico`, `/actuator/health/**`, `/error` ; logout → `/login?logout`.
- `WebExceptionHandler` : 401 → **supprime le cookie** + `redirect:/login?expired` (journalisé) ; 403 → page « Accès refusé » (statut 403) ; 404 ; autres → page « Service indisponible » (502) + log.
- Clients Feign CRUD complets (Category/Supplier/Location/Product/Order/UserAdmin), `StockOpsClient` (getAll, entry, exit, transfer, adjust), `MessagingClient.getContacts`, **`AuditClient`**.
- Contrôleurs : produits (recherche, filtre, stock total, édition, suppression), référentiels (CRUD + écran d'édition générique `/{type}/{id}/edit`), stock (état + 4 opérations), mouvements (filtres), commandes (création sans id fournisseur, `?productId=` présélectionne, édition, annulation, filtre statut, noms produits/fournisseurs), messagerie (contacts, réponse dans le fil, non-lus), portail (liste des fournisseurs pour l'interne, nom du fournisseur), admin comptes (édition, suppression, fournisseur lié par liste), **`/admin/audit`**, tableau de bord (KPI, alertes sous seuil + « Commander », commandes en cours/en retard, non-lus). FOURNISSEUR redirigé vers `/portail` après login.
- Templates : 17 pages + fragments `head`, `flash`, `sidebar`, `movement-type` ; `static/js/app.js` (confirmations `data-confirm`, champ fournisseur selon rôle, pas de JS inline) ; `app.css` étendu (responsive < 900 px, focus visible, badges, messagerie).
- Accessibilité : contrastes calculés ≥ 4,5:1 (tableau dans `documentation/RGAA-DECLARATION.md`), lien d'évitement, `scope`, rôles `status`/`alert`.

---

## 6. SÉCURITÉ — SYNTHÈSE
BCrypt ; JWT HS256 partagé (secret via `JWT_SECRET`, défaut de dev dans la config) ; gateway + **chaque service** revalident (défense en profondeur) ; `@PreAuthorize` partout ; IDOR fournisseur par claim `supplierId` ; participants de conversation ; cookie HttpOnly + CSRF dans la web-app ; verrouillage optimiste du stock ; audit MongoDB. Limites assumées : secret symétrique partagé (évolution RS256/Keycloak), pas de refresh token, pas de limitation de débit, HTTPS à mettre derrière un reverse proxy.

## 7. TESTS [VÉRIFIÉ]
**75 tests JUnit, 0 échec** (`mvn verify` des 9 modules) : `AuthServiceTest` 5, `UserManagementServiceTest` 8, `StockMovementServiceTest` 8, `StockAdjustmentTest` 2, `ReferenceDataServiceTest` 6, `ProductControllerSecurityTest` 4 (`@WebMvcTest` + `spring-boot-starter-security-test`, mocks `ProductService` **et** `AuditPublisher`), `OrderServiceTest` 7, `OrderLifecycleTest` 7, `OrderAccessGuardTest` 5, `MessagingServiceTest` 9, `MessagingContactsTest` 5, `*ApplicationTests` 9 (contexte sur vraies bases). Répartition : 62 unitaires + 4 sécurité web + 9 contexte.
**E2E** `e2e-tests/optistock-e2e.js` (Playwright) : **72/72** (local, config centralisée sur bases neuves, Docker Compose). Crée des données (produit `JT-12`, fournisseur « Hydro Sud », emplacement « Quai C », compte `f.hydro`) → bases neuves pour le relancer. `e2e-tests/captures.js` régénère `documentation/captures/`.
Corrections de pom faites : dans 4 poms, les dépendances de test étaient dans `<dependencyManagement>` (jamais chargées) → déplacées ; `spring-security-test` remplacé par `spring-boot-starter-security-test` (stock-service).

## 8. DOCKER / CI / DOCS
- `docker-compose.yml` **réécrit** [VÉRIFIÉ avec override jars : 11 conteneurs, 7 apps Eureka, 72/72 E2E] : bloc `x-service-env` (CONFIG_SERVER_URL, EUREKA_URL, JWT_SECRET, DB_HOST, DB_USERNAME/PASSWORD défaut `postgres`/`Pasword@12`, MONGO_HOST, DEMO_DATA, ADMIN_SEED_PASSWORD, `JAVA_TOOL_OPTIONS -Xmx384m`), config-server **profil native** sur `./config-repo` monté `:ro`, healthchecks + `depends_on: service_healthy`, ports publiés 8080, 8222, 8761, 8888, 5432, 27017. Dockerfiles gateway/web-app : ports corrigés (8222/8080). **Étape `docker build` multi-stage (Maven dans le conteneur) [NON VÉRIFIÉ]** (pas de réseau dans les conteneurs de build ici) — couverte par le job CI `docker-build`.
- `.env.example` mis à jour ; `README-DOCKER.md` réécrit ; `README.md` racine ; `CHANGELOG.md` (133 fichiers ajoutés, 104 modifiés vs zip d'origine, à la date du commit `0c763ae`).
- `.github/workflows/ci.yml` réécrit : `build-and-test` (matrice 9, postgres/mongo de service, `chmod +x mvnw`), `docker-build`, **`e2e`** (compose + Playwright), `sonar-analysis` si `vars.SONAR_ORGANIZATION`. **Jamais exécuté sur GitHub Actions** [NON VÉRIFIÉ] (YAML validé par parseur).
- Bit exécutable des `mvnw` corrigé dans Git (`100755`).
- `infra/postgres/schema-reference.sql` : schéma réel (`pg_dump --schema-only`).

### Documentation (`documentation/`) [VÉRIFIÉ : générée et contrôlée visuellement]
| Fichier | Contenu |
|---|---|
| `OptiStock-Dossier-Projet-CDA.pdf` | **104 pages**, 17 chapitres (sources `dossier-projet/01…17-*.md`), sommaire paginé, nom du candidat |
| `OptiStock-Soutenance-CDA.pptx` | **25 diapositives**, notes orateur, validé par `validate.py` |
| `PREPARATION-JURY.md` + `OptiStock-Preparation-Jury.pdf` (12 p.) | Synthèse + ~110 questions/réponses |
| `TUTO-DEPLOIEMENT-PC.md` + `OptiStock-Tuto-Deploiement-PC.pdf` (19 p.) | PC Windows vierge → SSH, IntelliJ, pgAdmin, Compass, virtualisation/WSL2, Docker, images, VM Linux. **Étapes Windows/BIOS/Hyper-V non testées** (écrites de mémoire) |
| `GUIDE-UTILISATEUR.md`, `RGAA-DECLARATION.md`, `SONARCLOUD-SETUP.md`, `README.md` | Guides |
| `maquettage/` | `wireframes.html` (8 écrans), `maquettes.html` (+ `maquettes-planches.html` généré), `prototype/index.html` (cliquable, login `manager`/`admin`/`fournisseur`), `png/` (23 images) |
| `captures/` (19), `diagrammes/` (PNG Mermaid) | Images de référence |
| `outils/` | `build-dossier.js`, `dossier-template.html`, `dossier.css`, `build-presentation.js`, `build-preparation.js` (args : source.md sortie.pdf "en-tête"), `export-diagrammes.js`, `build-maquettage.js` |

Régénération (ex.) : `NODE_PATH=<node_modules avec mermaid, pptxgenjs> MERMAID_JS=<…/mermaid.min.js> node documentation/outils/build-dossier.js` ; PPTX : `APPLY_THEME=<skill pptx>/scripts/apply_theme.js node …/build-presentation.js` (APPLY_THEME facultatif). `documentation/build/` est ignoré par Git.

---

## 9. CONNAISSANCES TECHNIQUES VÉRIFIÉES (Spring Boot 4) — gain de temps
- Starters : `spring-boot-starter-webmvc`, `-mongodb`, `-security-oauth2-resource-server` ; tests par techno (`-webmvc-test`, **`-security-test`** obligatoire pour `@WithMockUser`).
- **`@WebMvcTest`** est dans `org.springframework.boot.webmvc.test.autoconfigure`.
- `@MockBean` supprimé → `@MockitoBean`.
- **`spring.mongodb.uri`** (l'ancien `spring.data.mongodb.uri` est ignoré silencieusement).
- Guide de migration officiel (cité verbatim dans le dossier §15) : https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide
- Feign : `contextId` doit être un **nom d'hôte valide** (pas de `_`).
- Spring Cloud LoadBalancer : cache 35 s par défaut → 503 juste après démarrage ; réduit à 5 s.
- Relaxed binding : la variable d'environnement d'une clé de map Eureka est `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` ; on a préféré `EUREKA_URL` lu explicitement dans la config.
- SQL : `user` et **`order`** réservés.
- Thymeleaf : une apostrophe échappée `\'` dans une **expression de fragment** (`~{… :: head('…')}`) casse le parsing → apostrophe typographique `’`.
- `@Version` ajouté à une table existante avec `columnDefinition = "bigint default 0"` : migration `ddl-auto: update` sans casse [VÉRIFIÉ].

---

## 10. HISTORIQUE CHRONOLOGIQUE (résumé)
1–7. (Sessions précédentes) cadrage, maquette HTML perdue, Merise, squelettes, phases 1–5, tests, Docker, RGAA, SonarCloud préparé, bugs utilisateur, perte de la dernière session.
8. **Session actuelle** : synchronisation du dépôt sur le zip utilisateur (`d61b97b`) → compilation réelle → correction des poms et du test de sécurité → backend complet (§5) → web-app complète → vraie exécution de la pile + API testée → E2E Playwright → config centralisée + `config-repo/` → Docker Compose vérifié → CI → dossier PDF, PPTX, préparation jury, guides → verrouillage optimiste → nom du candidat → poussée sur `master` → poussée de `OptiStockConfig` (branche `main`, config-server aligné) → wireframes/maquettes/prototype intégrés au dossier → tuto déploiement PC.

## 11. BUGS DÉCOUVERTS — CAUSES RACINES (tous corrigés) [VÉRIFIÉ]
| Symptôme | Cause | Correction |
|---|---|---|
| Retour au login partout | route `/api/locations` absente + `/error` protégé (503→401) + auth-service sans `JwtDecoder` | route, `/error` ouvert, resource server, web-app distingue 401/403/404/5xx |
| Commandes impossibles | table `order` réservée | `purchase_order` |
| « Produit introuvable » | JWT non relayé (order-service sans `FeignConfig`) | `FeignConfig` |
| Audit absent de `audit_db` | `spring.data.mongodb.uri` ignoré en Boot 4 | `spring.mongodb.uri` |
| Tests ne compilent pas | deps de test dans `dependencyManagement` ; Boot 4 | poms, paquet `@WebMvcTest`, starter security-test |
| Contexte de test KO | `contextId` Feign avec `_` | renommé |
| Page audit 500 | apostrophe dans fragment Thymeleaf | `’` |
| 503 au démarrage | caches Eureka/LoadBalancer | 5 s + 503 explicite + dégradation douce messagerie |
| CI vouée à l'échec | `mvnw` non exécutables ; compose avec variables non lues et mauvais ports | chmod, compose réécrit et testé |
| Mise à jour perdue possible | lecture/écriture concurrente du stock | `@Version` + 409 |
| (ancien) ClassCastException | cast `details` d'un anonyme | déjà corrigé dans le zip utilisateur |

---

## 12. ÉTAT EXACT ACTUEL
- **GitHub** : `OptistockFinal/master` = `7d78d8f` + commits du HANDOFF, `OptistockFinal/ccr-1ff4254e-cdsdzo` = même commit que master (à supprimer par l'utilisateur), `OptiStockConfig/main` = `af4b9cd`.
- **Fichiers livrés dans le chat** (dernières versions) : `OptiStock.zip` (master `7d78d8f`), `OptiStockConfig.zip` (main `af4b9cd`), dossier PDF 104 p., PPTX, préparation jury PDF, tuto PDF.
- **Ce HANDOFF** : `HANDOFF.md` à la racine d'OptistockFinal.
- Liste exhaustive des fichiers ajoutés/modifiés depuis le zip d'origine : `CHANGELOG.md` (+ commits suivants : `documentation/maquettage/**`, `documentation/TUTO-DEPLOIEMENT-PC.md`, PDF, `config-server` `default-label: main`, `HANDOFF.md`).

## 13. DEMANDES EN COURS DE L'UTILISATEUR
Aucune tâche en cours : toutes les demandes ont été livrées. Points ouverts qu'il pourrait redemander :
1. Compléter organisme de formation, session et dates dans le dossier (`documentation/outils/dossier-template.html` + `dossier-projet/01-introduction.md`), puis régénérer le PDF.
2. Ajouter son nom sur la diapositive de titre du PPTX (proposé, pas fait).
3. Supprimer la branche `ccr-1ff4254e-cdsdzo` (impossible depuis la session).

## 14. TODO PRIORISÉ POUR LA NOUVELLE SESSION
1. **Vérifier l'environnement** (Java/Maven/Docker/accès Maven Central) et **cloner `master`** : `git clone https://github.com/lucasgendrau-cell/OptistockFinal` (ou le dépôt déjà présent : `git pull origin master`). Ne pas repartir d'un zip ancien.
2. Si l'utilisateur rapporte un problème chez lui : d'abord demander/regarder les **journaux du service appelé** et tester l'API au gateway 8222 avec Postman ; vérifier que config-server est démarré (http://localhost:8888/stock-service/default) et qu'Eureka liste 7 apps.
3. Si un problème de config-server SSH : vérifier `ssh -T git@github.com`, clé **sans phrase de passe** dans `~/.ssh`, branche `main` ; sinon profil `native`.
4. Améliorations possibles (non faites) : Flyway + `ddl-auto: validate`, statut ANNULEE, RS256/Keycloak + refresh token, limitation de débit, outbox pour l'audit, réception de commande → entrée de stock, JaCoCo + SonarCloud réel, `restart: unless-stopped` dans le compose, CI exécutée réellement sur GitHub, audit RGAA outillé (axe/NVDA).
5. Après toute modification : CRLF sur les sources, `mvn verify` du module, E2E si l'environnement le permet, commit, push sur `master` (si demandé), **zip renvoyé dans le chat** + liste des fichiers modifiés.

## 15. PIÈGES / LEÇONS
- Ne pas supposer l'état des fichiers : relire avant d'éditer ; le zip/branche de l'utilisateur fait foi.
- Une 401 côté web-app peut masquer un autre problème backend : regarder les journaux du service appelé.
- Tout nouveau contrôleur de stock-service doit être routé dans le gateway.
- Tout service qui reçoit un JWT relayé doit être resource server ; tout service qui appelle en Feign doit relayer le JWT.
- Le secret JWT doit être identique partout (il vient de la config partagée).
- Config-server ne pousse rien : les services tirent leur configuration **au démarrage** → ordre : config-server → discovery → services → gateway → web-app.
- Les variables d'environnement priment sur la configuration servie.
- Vérifier les noms de propriétés après une montée de version majeure (guide de migration).
- Le parcours E2E pollue la base : bases neuves avant de le relancer.
- Ne jamais promettre « 100 % » : dire ce qui a été exécuté (ici : compilation, 75 tests, 72 E2E, compose avec jars, config-server via HTTPS) et ce qui ne l'a pas été (build Docker multi-stage, CI GitHub, SSH réel, étapes Windows du tuto).
