# OptiStock — Synthèse du projet et préparation au jury

Document de travail personnel : tout ce qu'il faut savoir **par cœur** sur le
projet, puis une banque de questions — classiques, pointues, pièges et
farfelues — avec une réponse courte et argumentée pour chacune.

> Règle d'or devant le jury : **répondre court, puis proposer d'approfondir.**
> « En une phrase : … Je peux vous montrer le code si vous voulez. »
> Ne jamais inventer : « Je ne l'ai pas mis en place ; voici comment je m'y
> prendrais » est une excellente réponse.

---

## Partie 1 — Le projet en une page

**Pitch 30 secondes.** OptiStock est une application web de pilotage des
stocks pour une PME industrielle. Elle remplace des tableurs par un
référentiel unique : stock par emplacement, traçabilité de chaque mouvement,
alertes sous le seuil minimum, commandes fournisseurs avec un cycle de vie
contrôlé, portail fournisseur cloisonné, messagerie interne et journal
d'audit. Techniquement : 9 microservices Spring Boot 4 en Java 17,
PostgreSQL et MongoDB, sécurité JWT, Docker et intégration continue.

**Pitch 2 minutes** — ajouter : les 4 rôles (employé, manager, admin,
fournisseur) ; l'architecture (config-server, Eureka, gateway, 5 services
métier, web-app Thymeleaf) ; la sécurité en profondeur (gateway + chaque
service revalide le JWT, `@PreAuthorize`, contrôle IDOR du fournisseur) ; la
qualité (75 tests JUnit, 72 vérifications E2E Playwright, testé en local, en
configuration centralisée et sous Docker Compose) ; un retour d'expérience
honnête (bugs réels et leurs causes racines).

### Chiffres à connaître

| Élément | Valeur |
|---|---|
| Modules Maven indépendants | 9 (config-server, discovery, gateway, auth, stock, order, messaging, audit, web-app) |
| Ports | config 8888 · Eureka 8761 · gateway **8222** · auth 8081 · stock 8082 · order 8083 · messaging 8084 · audit 8085 · web-app **8080** |
| Routes REST | 56 |
| Écrans | 17 gabarits Thymeleaf + 4 fragments |
| Bases | 4 PostgreSQL (`auth_db`, `stock_db`, `order_db`, `messaging_db`) + MongoDB `audit_db` |
| Tables | 10 (`app_user`, `category`, `supplier`, `location`, `product`, `stock`, `movement`, `purchase_order`, `conversation`, `message`) |
| Tests | 75 JUnit (62 unitaires, 4 sécurité web, 9 contexte) — 72 vérifications E2E |
| Versions | Java 17 · Spring Boot 4.0.8 · Spring Cloud 2025.1.3 · JJWT 0.12.6 · PostgreSQL 16 · MongoDB 7 |
| JWT | HS256, 60 min, claims `sub`, `role`, `supplierId` (fournisseur), `iat`, `exp` |
| Comptes de démo | admin/changeit · manager/manager123 · employe/employe123 · fournisseur/fournisseur123 |

### Le parcours d'une requête (à savoir dessiner au tableau)

Navigateur → **web-app** (cookie HttpOnly + jeton CSRF ; le filtre vérifie le
JWT) → Feign avec `Authorization: Bearer` vers **GATEWAY** (nom Eureka) →
le **gateway** valide le JWT et route `lb://STOCK-SERVICE` → **stock-service**
revalide le JWT, `@PreAuthorize`, règle métier transactionnelle → PostgreSQL
→ réponse JSON → page Thymeleaf.

### Les 15 règles de gestion (résumé)

Produit = 1 catégorie + 1 fournisseur · référence/nom de catégorie/email
fournisseur uniques · stock par (produit, emplacement) · **jamais négatif** ·
toute opération crée un **mouvement non modifiable** · alerte si total <
seuil · commande COMMANDEE → EXPEDIEE → EN_LIVRAISON → LIVREE, **pas de
saut** · modifiable/annulable seulement à COMMANDEE · fournisseur de la
commande = celui du produit · fournisseur limité à **ses** données (claim
JWT) · matrice de messagerie · conversation unique par couple · seul un
compte FOURNISSEUR est lié à un fournisseur · un admin ne peut pas se
supprimer/désactiver · élément utilisé non supprimable.

### Les 5 histoires de bugs à raconter (format STAR)

1. **« Tout me renvoie au login »** : un symptôme, trois causes (route
   `/api/locations` absente du gateway, page `/error` protégée qui
   transformait un 503 en 401, auth-service incapable de valider un JWT).
   Leçon : une gestion d'erreur trop silencieuse masque les bugs.
2. **Table `order`** : mot réservé SQL → `@Table(name = "purchase_order")`.
3. **JWT non relayé** par order-service vers stock-service → « produit
   introuvable » → `RequestInterceptor` Feign.
4. **Audit dans la base `test`** : propriété renommée en Spring Boot 4
   (`spring.mongodb.uri`) — trouvé dans le guide de migration **en anglais**.
5. **Mise à jour perdue** sur sorties simultanées → verrouillage optimiste
   `@Version` ; test réel : 20 sorties simultanées, 9 acceptées, 11 en 409,
   stock exact.

---

## Partie 2 — Déroulé conseillé de l'oral

| Temps | Contenu | Diapos |
|---|---|---|
| 0–3 min | Accroche, contexte, problèmes | 1–4 |
| 3–6 min | Acteurs, règles | 5 |
| 6–14 min | Conception : maquettes, architecture, choix microservices, données | 6–10 |
| 14–22 min | **Démonstration** (admin → employé → manager → fournisseur → audit) | 11–12 |
| 22–28 min | Code métier, sécurité | 13–16 |
| 28–33 min | Tests, jeu d'essai, DevOps | 17–20 |
| 33–38 min | Difficultés, veille anglophone, bilan | 21–24 |

**Avant d'entrer** : `docker compose up -d` lancé et vérifié (console Eureka
à 7 services), navigateur ouvert sur la connexion, IntelliJ ouvert sur
`OrderService`, `StockMovementService`, `SupplierAccessGuard`, Postman prêt
(collection : login + 3 appels), captures en plan B.

---

## Partie 3 — Banque de questions

### A. Projet et besoin

**Pourquoi ce projet ?** — Besoin concret et courant dans les PME
industrielles : ruptures, absence de traçabilité, tableurs. Il couvre tout
le référentiel CDA : interfaces, métier, données SQL et NoSQL, sécurité,
tests, déploiement.

**Qui est le client ?** — Un cas d'étude réaliste (PME de mécanique, ~50
salariés). Je le dis clairement dans le dossier ; les données sont des
données de démonstration.

**Comment avez-vous recueilli le besoin ?** — Analyse de l'existant
(tableur, circuit papier), formalisation en objectifs mesurables, user
stories avec critères d'acceptation, wireframes validés avant
développement.

**Qu'est-ce qui est hors périmètre ?** — Facturation, code-barres,
multi-sites, mobile natif, prévision de la demande. Listés en « Won't » pour
éviter la dérive.

**Quelle est la fonctionnalité la plus importante ?** — La sortie de stock :
elle porte les règles critiques (jamais négatif, traçabilité, droits,
concurrence). C'est celle de mon jeu d'essai.

**Combien de temps y avez-vous passé ?** — *[à adapter]* Itérations d'une à
deux semaines : cadrage, fondations (config, Eureka, gateway, auth), métier,
interface, qualité/livraison, recette.

### B. Gestion de projet

**Quelle méthode ?** — Agile adaptée à un développeur seul : backlog
MoSCoW, itérations courtes livrant un incrément démontrable, Kanban,
rétrospective. Règle issue d'une rétro : « terminé = exécuté et testé ».

**Comment avez-vous priorisé ?** — MoSCoW : Must = connexion, catalogue,
entrées/sorties, mouvements, sécurité ; Should = commandes, tableau de bord,
comptes ; Could = portail, messagerie, audit.

**Comment gérez-vous les versions ?** — Git, branches de fonctionnalité,
commits explicites (le pourquoi), push fréquent, CI sur chaque push.

**Quel a été le plus gros risque ?** — La complexité des microservices pour
un développeur seul. Mitigé par un socle commun, l'ordre de démarrage
documenté et Docker Compose.

**Si vous aviez eu une équipe de 3 ?** — Un par domaine (stock / commandes
+ portail / socle + front), contrats d'API définis d'abord (OpenAPI),
revue de code par pull request, daily courte.

### C. Architecture

**Pourquoi des microservices ?** — Choix pédagogique assumé, avec trois
bénéfices réels : cloisonnement d'un acteur externe, isolation des
fonctions secondaires, démonstration d'une architecture distribuée. Je
reconnais qu'un **monolithe modulaire** aurait suffi pour ce volume.

**Quels sont les inconvénients ?** — Complexité de démarrage, latence
réseau, sécurité dupliquée, pas de transaction ni de clé étrangère entre
services, observabilité plus difficile.

**À quoi sert Eureka ?** — Annuaire : chaque instance s'enregistre ; le
gateway et Feign résolvent un nom logique (`STOCK-SERVICE`) en adresse,
avec répartition de charge. Aucun host:port en dur.

**À quoi sert le gateway ?** — Point d'entrée unique : routage, validation
du JWT, un seul port exposé. Évolutions : limitation de débit, CORS, logs
centralisés.

**Pourquoi Gateway « Server WebMVC » et pas la version réactive ?** —
Modèle servlet homogène avec le reste du projet ; pas besoin de
programmation réactive pour cette charge.

**À quoi sert le config-server ?** — Configuration centralisée dans un dépôt
Git (OptiStockConfig) lu en SSH : une source de vérité, historique, pas de
recompilation. Les services la **tirent** au démarrage.

**Que se passe-t-il si le config-server est en panne ?** — Les services
déjà démarrés continuent ; un nouveau démarrage échoue immédiatement avec
un message clair (choix volontaire : import non optionnel). Secours : profil
`native` qui lit le dossier local.

**Et si Eureka tombe ?** — Les clients gardent leur cache de registre et
continuent à appeler les instances connues ; seules les nouvelles instances
ne sont pas découvertes. En production : plusieurs instances Eureka.

**Comment communiquent les services ?** — HTTP synchrone avec OpenFeign
(interfaces déclaratives), le JWT de l'utilisateur est relayé par un
`RequestInterceptor`. L'audit est en « best-effort ».

**Pourquoi relayer le JWT plutôt qu'un compte technique ?** — Le service
appelé applique ses règles à l'utilisateur réel (un fournisseur reste un
fournisseur). Un compte technique tout-puissant serait une élévation de
privilèges.

**Comment garantissez-vous la cohérence sans clé étrangère entre bases ?**
— Vérification à l'écriture (order-service demande à stock-service si le
produit existe) et références logiques documentées. Limite : pas de
propagation des suppressions → évolution par événements (outbox).

**C'est quoi le pattern Saga / Outbox ?** — Saga : transaction distribuée
découpée en étapes locales avec compensations. Outbox : écrire l'événement
dans la même transaction locale puis le publier de façon fiable. Je ne les
ai pas implémentés ; ce serait la suite logique pour l'audit.

**Pourquoi une base par service ?** — Autonomie : un service possède ses
données, son schéma évolue sans casser les autres. C'est le principe
« database per service ».

**Monolithe, SOA, microservices : différence ?** — Monolithe = un
déployable ; SOA = services souvent partagés via un bus d'entreprise ;
microservices = petits services autonomes, une base chacun, déploiement
indépendant, communication légère (HTTP/événements).

**Qu'est-ce que l'architecture en couches dans un service ?** —
Controller (HTTP, validation, droits) → Service (règles, transactions) →
Repository (données) ; DTO pour les contrats ; gestion d'erreurs centralisée
`@RestControllerAdvice`.

**Pourquoi des records Java pour les DTO ?** — Immuables, concis,
`equals/hashCode/toString` générés : parfaits pour des contrats d'échange.

**Pourquoi Lombok ?** — Réduire le code répétitif des entités JPA
(`@Getter/@Setter`). Pas sur les DTO (records).

### D. Base de données

**Expliquez votre MCD.** — Produit appartient à 1 catégorie (1,1)/(0,N),
fourni par 1 fournisseur ; STOCKER est une association N,N porteuse de la
quantité entre Produit et Emplacement ; un Mouvement concerne 1 produit.

**MCD, MLD, MPD : différences ?** — Conceptuel (entités, associations,
cardinalités, indépendant de la technique) → logique (tables, clés
primaires/étrangères) → physique (script SQL pour un SGBD précis, types,
index, contraintes).

**Comment passe-t-on d'une association N,N au relationnel ?** — Elle devient
une table dont la clé est composée des deux clés étrangères (ici une clé
technique `id` + contrainte d'unicité `(product_id, location_id)`).

**Pourquoi `app_user` et `purchase_order` ?** — `USER` et `ORDER` sont des
mots réservés SQL ; `order` a réellement fait échouer la création de table.

**Pourquoi `EnumType.STRING` ?** — Lisible en base et robuste : avec
l'ordinal, insérer une valeur au milieu de l'énumération corromprait les
données existantes. La base ajoute en plus une contrainte `CHECK`.

**Pourquoi `numeric(38,2)` pour le prix ?** — Pas d'erreur d'arrondi
binaire des `double` ; `BigDecimal` côté Java.

**Pourquoi MongoDB pour l'audit ?** — Écriture en ajout seul, structure
variable (`details`), volume croissant, lecture par filtre. Pas de
jointure nécessaire.

**Qu'est-ce qu'une transaction ? ACID ?** — Ensemble d'opérations tout ou
rien. Atomicité, Cohérence, Isolation, Durabilité. `@Transactional` sur les
services qui modifient plusieurs lignes (transfert).

**Que se passe-t-il si deux employés sortent le même produit en même
temps ?** — Sans protection : mise à jour perdue. J'ai mis un
**verrouillage optimiste** (`@Version`) : la seconde transaction échoue (409,
« réessayez »). Testé : 20 sorties simultanées → 9 acceptées, 11 refusées,
stock exact. Alternative : verrou pessimiste `SELECT … FOR UPDATE`.

**Optimiste ou pessimiste ?** — Optimiste quand les conflits sont rares
(ici) : pas de verrou tenu, meilleur débit. Pessimiste quand les conflits
sont fréquents ou coûteux à rejouer.

**Niveaux d'isolation ?** — READ UNCOMMITTED, READ COMMITTED (défaut
PostgreSQL), REPEATABLE READ, SERIALIZABLE. READ COMMITTED n'empêche pas la
mise à jour perdue d'une lecture-modification-écriture applicative, d'où le
`@Version`.

**Comment évitez-vous l'injection SQL ?** — Requêtes générées par Spring
Data / JPA, toujours paramétrées ; aucune concaténation de SQL.

**Avez-vous des index ?** — Les contraintes d'unicité créent des index
(référence produit, email, couple produit/emplacement). Évolution : index
sur `movement(product_id, movement_date)` si le volume grandit.

**`ddl-auto: update` en production ?** — Non. Migrations versionnées avec
Flyway et `ddl-auto: validate`. C'est dans mes perspectives.

**Qu'est-ce qu'une requête dérivée Spring Data ?** — Méthode dont le nom
décrit la requête : `findByProduct_Supplier_IdOrderByMovementDateDesc`
traverse Mouvement → Produit → Fournisseur.

**Le problème N+1 ?** — Charger une liste puis une requête par élément pour
ses relations. Ici les `@ManyToOne` sont chargés en jointure par défaut ;
pour un gros volume : `JOIN FETCH` ou `@EntityGraph`, et pagination.

**Comment sauvegardez-vous les données ?** — `pg_dump` quotidien des 4
bases, `mongodump` de l'audit, rotation, et surtout **test de restauration**.

### E. Sécurité

**Comment fonctionne l'authentification ?** — Login sur auth-service,
vérification BCrypt, émission d'un JWT HS256 signé (60 min). La web-app le
stocke dans un cookie HttpOnly et le transmet en `Bearer` aux API.

**C'est quoi un JWT ?** — Un jeton en trois parties base64url : en-tête,
contenu (claims), signature. Il est **signé, pas chiffré** : tout le monde
peut le lire, personne ne peut le modifier sans la clé.

**Pourquoi pas de données sensibles dans le JWT ?** — Justement parce qu'il
est lisible : seulement identifiant, rôle, id fournisseur.

**Comment révoquer un JWT ?** — Un JWT est sans état : il reste valide
jusqu'à expiration. Solutions : durée courte + refresh token, liste de
révocation, ou version de jeton par utilisateur. Ici : 60 minutes et compte
désactivable (pas de nouveau jeton).

**HS256 ou RS256 ?** — HS256 : clé partagée, simple, mais tout service
détenant la clé pourrait forger un jeton. RS256 : seul auth-service détient
la clé privée, les autres vérifient avec la clé publique (JWKS). Évolution
prévue.

**Pourquoi un cookie HttpOnly plutôt que le localStorage ?** — Le
localStorage est lisible par n'importe quel script : une XSS volerait le
jeton. HttpOnly l'empêche.

**Qu'est-ce que CSRF et comment vous protégez-vous ?** — Un site tiers fait
envoyer une requête par le navigateur avec le cookie de la victime.
Protection Spring Security activée dans la web-app : jeton CSRF dans chaque
formulaire, inséré automatiquement par Thymeleaf. Les API sans cookie n'en
ont pas besoin.

**Et XSS ?** — Thymeleaf échappe `th:text`/`th:value` ; aucun `th:utext` ;
pas de JavaScript en ligne (compatible CSP).

**C'est quoi une IDOR ?** — Accéder aux données d'autrui en modifiant un
identifiant. Mon fournisseur n°1 qui tape `/portail/2` reçoit 403 : l'id
autorisé vient du **claim signé** `supplierId`, pas de l'URL. Testé
unitairement et dans le navigateur.

**Pourquoi revalider le JWT dans chaque service si le gateway le fait ?** —
Défense en profondeur : un service joignable sans passer par le gateway
(réseau interne compromis, erreur de configuration) reste protégé.

**Que se passe-t-il si je cache un bouton seulement ?** — Ce n'est qu'une
commodité d'interface ; la vraie protection est `@PreAuthorize` côté
serveur. Un employé qui forge la requête reçoit 403 (testé).

**Pourquoi BCrypt ?** — Hachage lent, salé, à coût réglable (10 par défaut) :
résiste aux tables arc-en-ciel et ralentit la force brute. Jamais MD5/SHA-1.

**Quelle différence entre hachage et chiffrement ?** — Hachage : à sens
unique (mots de passe). Chiffrement : réversible avec une clé (données à
relire).

**Pourquoi le même message d'erreur au login ?** — Pour ne pas révéler si un
identifiant existe (énumération de comptes).

**Comment vous protégeriez-vous de la force brute ?** — Limitation de débit
au gateway, verrouillage temporaire après N échecs, captcha, journalisation
des échecs (alerte).

**OWASP Top 10 : citez-en 3.** — A01 Contrôle d'accès défaillant, A02
Défaillances cryptographiques, A03 Injection (+ A09 journalisation).

**Où sont les secrets ?** — Variables d'environnement (`JWT_SECRET`,
`DB_PASSWORD`) via `.env` non versionné ; les valeurs par défaut ne servent
qu'au développement. Dépôt de configuration privé, clé SSH en lecture
seule.

**HTTPS ?** — À terminer par un reverse proxy (Nginx/Traefik + Let's
Encrypt) ; puis cookie `Secure`, HSTS.

**RGPD ?** — Données minimales (identifiant, email pro, rôle), mots de passe
jamais exposés, durée de conservation de l'audit à fixer (1 an proposé),
suppression de compte possible, registre des traitements à tenir par
l'entreprise.

**CORS ?** — Non nécessaire : la web-app appelle l'API côté serveur, le
navigateur ne fait pas d'appel cross-origin. À configurer au gateway si un
front JavaScript séparé apparaissait.

### F. Développement

**Montrez-moi un composant métier.** — `StockMovementService.recordExit` :
transaction, contrôle de disponibilité, mouvement créé, auteur tiré du JWT,
verrouillage optimiste.

**Comment est gérée la machine à états ?** — `EnumMap<OrderStatus,
Set<OrderStatus>>` des transitions autorisées ; sinon
`InvalidStatusTransitionException` → 409.

**Comment gérez-vous les erreurs ?** — Exceptions métier traduites par un
`@RestControllerAdvice` en JSON homogène `{timestamp, status, error,
message}` ; la web-app affiche le `message`.

**Pourquoi 409 et pas 400 ?** — 400 = requête mal formée/invalide ; 409 =
requête valide mais en conflit avec l'état de la ressource (transition
interdite, élément utilisé, conflit de version).

**401 ou 403 ?** — 401 : pas authentifié (pas de jeton ou jeton invalide) ;
403 : authentifié mais pas autorisé.

**Qu'est-ce que l'injection de dépendances ?** — Le conteneur Spring crée
les objets et fournit leurs dépendances (par constructeur ici) : couplage
faible, tests faciles (on injecte des mocks).

**Pourquoi l'injection par constructeur ?** — Dépendances obligatoires et
`final`, objet toujours valide, testable sans Spring.

**Qu'est-ce que Spring Boot apporte par rapport à Spring ?** —
Auto-configuration, starters, serveur embarqué, actuator : on démarre vite
avec des conventions.

**Qu'est-ce que REST ?** — Style d'architecture : ressources identifiées par
des URL, verbes HTTP (GET/POST/PUT/DELETE), sans état, représentations JSON,
codes de statut.

**PUT ou PATCH ?** — PUT remplace la ressource (ce que je fais pour les
référentiels) ; PATCH la modifie partiellement.

**GET est-il idempotent ? POST ?** — GET, PUT, DELETE sont idempotents ; POST
non (deux POST créent deux ressources).

**Pourquoi Thymeleaf et pas React ?** — Imposé, et cohérent : rendu serveur,
jeton inaccessible au JavaScript, accessibilité native, moins de code.
Limite : interactions riches moins fluides.

**Comment le front connaît-il le rôle ?** — Le filtre lit le JWT du cookie
et alimente le contexte de sécurité ; `GlobalModelAttributes` expose le rôle
à tous les gabarits.

**Comment fonctionne Feign ?** — Interface annotée (`@FeignClient`,
`@GetMapping`) ; Spring génère un proxy qui fait l'appel HTTP, résout le nom
via Eureka et (dé)sérialise le JSON.

**Que se passe-t-il si un service appelé est lent ?** — Aujourd'hui :
délai d'attente par défaut. Amélioration : timeouts explicites et
disjoncteur Resilience4j (dépendance déjà présente) avec repli.

**Expliquez Java 17 vs 8.** — Records, `switch` expressions, pattern
matching `instanceof` (j'utilise `details instanceof Long id`), text
blocks, `var`, modules ; LTS.

**Pourquoi Java plutôt que Python/Node ?** — Typage fort, écosystème
Spring très complet pour la sécurité et les microservices, standard en
entreprise, imposé par la formation.

### G. Tests

**Quelle stratégie de tests ?** — Pyramide : 62 unitaires, 4 sécurité web,
9 contexte, parcours E2E de 72 vérifications.

**Unitaire vs intégration vs E2E ?** — Unitaire : une classe isolée, dépendances
simulées. Intégration : plusieurs composants réels (contexte Spring + base).
E2E : l'application complète par l'interface.

**Qu'est-ce qu'un mock ?** — Une doublure qui simule une dépendance (dépôt,
client Feign) pour tester une règle sans infrastructure ; Mockito permet de
programmer ses réponses et de vérifier les appels.

**Comment testez-vous la sécurité ?** — `@WebMvcTest` + `@WithMockUser`
prouvent que `@PreAuthorize` s'applique (employé → 403, manager → 201,
anonyme → 401) ; tests IDOR ; E2E avec changement d'URL.

**Quelle couverture de code ?** — Mesurable avec JaCoCo/SonarCloud (prévu
en CI). Je préfère citer la couverture des **règles** : chaque règle de
gestion a au moins un test positif et un test négatif.

**TDD ?** — Pas strictement ; j'ai écrit certains tests avant la
correction d'un bug (par exemple la modification d'une commande expédiée),
pour reproduire puis corriger.

**Qu'est-ce qu'un jeu d'essai ?** — Données d'entrée, résultat attendu,
résultat obtenu, pour une fonctionnalité. Le mien porte sur la sortie de
stock, avec des résultats réellement obtenus.

**Tests de charge ?** — Non formalisés ; un test de concurrence (20 sorties
simultanées). Outils : Gatling, JMeter, k6.

**Tests de non-régression ?** — La CI rejoue tout à chaque push : les 75
tests et le parcours E2E.

### H. Déploiement et DevOps

**Qu'est-ce que Docker ?** — Conteneurs : l'application et ses dépendances
empaquetées dans une image, exécutée de façon isolée et identique partout.
Plus léger qu'une machine virtuelle (noyau partagé).

**Image vs conteneur ?** — Image : modèle immuable ; conteneur : instance
en cours d'exécution d'une image.

**Pourquoi un Dockerfile multi-étapes ?** — Compiler avec le JDK, livrer
avec le seul JRE : image plus petite, surface d'attaque réduite.

**Pourquoi un utilisateur non root dans l'image ?** — Limiter l'impact d'une
compromission.

**Comment Compose gère-t-il l'ordre ?** — `depends_on` avec `condition:
service_healthy` et des `healthcheck` sur `actuator/health`.

**Que fait votre CI ?** — 9 jobs en parallèle (build + tests sur vraies
bases), construction des images, E2E sur la pile Compose, SonarCloud si
configuré.

**CI vs CD ?** — Intégration continue : chaque modification est construite
et testée. Déploiement continu : elle est livrée automatiquement en
production. J'ai la CI ; le CD serait la publication des images + déploiement.

**Comment déploieriez-vous en production ?** — Serveur (ou cloud), images
publiées sur un registre, Compose ou Kubernetes, reverse proxy HTTPS,
secrets, sauvegardes, supervision.

**Kubernetes ?** — Orchestrateur : redémarrage, mise à l'échelle,
déploiements progressifs. Il remplacerait d'ailleurs Eureka (service DNS)
et en partie le config-server (ConfigMaps/Secrets).

**Comment supervisez-vous ?** — Actuator health, console Eureka, journaux.
Évolution : Prometheus + Grafana, traçage OpenTelemetry.

**Qu'avez-vous réellement vérifié pour Docker ?** — La pile complète sous
Compose (11 conteneurs, 7 services Eureka, 72/72 E2E). L'étape « build Maven
dans le conteneur » est vérifiée par le job CI `docker-build`.

### I. Accessibilité et UX

**Qu'est-ce que le RGAA ?** — Référentiel français d'accessibilité (106
critères, basé sur les WCAG), obligatoire pour certains organismes.

**Qu'avez-vous mis en œuvre ?** — Contrastes ≥ 4,5:1 calculés, lien
d'évitement, focus visible, libellés, tableaux avec `th scope`, couleur
jamais seule porteuse d'information, rôles `status`/`alert`, responsive.

**Est-ce un audit ?** — Non, une auto-évaluation outillée ; un audit réel
demanderait la grille complète et des tests avec lecteurs d'écran (NVDA).

**Comment testeriez-vous ?** — Navigation au clavier seul, NVDA, axe
DevTools, Lighthouse, zoom 200 %.

### J. Veille, anglais, compétences

**Comment faites-vous votre veille ?** — Notes de version Spring, CERT-FR,
OWASP, Dependabot, Baeldung/InfoQ, conférences.

**Donnez un exemple de recherche en anglais.** — Le guide de migration
Spring Boot 4.0 : « Many properties whose names previously began with
spring.data.mongodb now begin with spring.mongodb » — a expliqué l'audit
écrit dans la mauvaise base.

**Une nouveauté de Spring Boot 4 ?** — Starters modulaires, starters de test
par technologie, suppression de `@MockBean` au profit de `@MockitoBean`,
Jackson 3, Spring Framework 7.

**Quelle compétence avez-vous le plus développée ?** — Le diagnostic dans un
système distribué : lire les journaux du service appelé, isoler un appel,
remonter à la cause racine.

**Quel est votre point faible sur ce projet ?** — J'ai initialement déclaré
des éléments fonctionnels sans les avoir exécutés (compose, CI). J'ai
corrigé la méthode : tout ce qui est annoncé a été exécuté.

### K. Questions pièges

**« Votre architecture n'est-elle pas totalement surdimensionnée ? »** — Si,
pour le volume actuel, et je l'assume : c'est un choix pédagogique qui
apporte un vrai cloisonnement du fournisseur. Je saurais proposer un
monolithe modulaire, et la migration inverse serait facile car les
domaines sont déjà séparés.

**« Pourquoi ne pas avoir mis le fournisseur dans une autre application ? »**
— Le portail réutilise les mêmes données et règles ; le cloisonnement est
assuré par le rôle et le claim `supplierId`. Une application séparée
dupliquerait la logique.

**« Un employé peut-il voir les commandes ? »** — Non (403), c'est un choix
métier : les achats relèvent du manager. Il voit en revanche les alertes de
stock.

**« Que se passe-t-il si le fournisseur id 1 est supprimé alors qu'un compte
y est lié ? »** — Le compte garde une référence orpheline (pas de clé
étrangère inter-bases) ; son portail serait vide. Limite connue :
correction par événement « fournisseur supprimé » ou refus de suppression
après vérification auprès d'auth-service.

**« Pourquoi supprimer une commande plutôt que la passer en ANNULEE ? »** —
Choix de simplicité ; l'annulation reste tracée dans l'audit. Un statut
ANNULEE serait plus propre pour l'historique : une ligne à ajouter dans la
table des transitions.

**« Votre secret JWT est dans le dépôt ! »** — C'est une valeur par défaut
de développement, remplacée par la variable `JWT_SECRET` en Docker et
production ; le `.env` n'est pas versionné. En production, je régénère la
clé (`openssl rand -base64 32`).

**« Vos tests de contexte ont besoin d'une base, ce ne sont pas des tests
unitaires. »** — Exact, ce sont des tests d'intégration ; je les compte à
part (9) et la CI fournit les bases en conteneurs.

**« Un JWT de 60 minutes, c'est long. »** — Compromis confort/sécurité pour
un outil interne ; avec un refresh token on descendrait à 5–15 minutes.

**« Qui a écrit ce code ? »** — Moi, avec l'aide d'outils (IDE, documentation,
assistant IA) comme tout développeur aujourd'hui ; je suis capable
d'expliquer et de modifier chaque ligne. *(Être prêt à le prouver en direct.)*

**« Modifiez ceci en direct. »** — Exemple prêt : ajouter le statut ANNULEE
(enum + transition + test) ou changer la durée du JWT dans
`config-repo/application.yml` puis redémarrer auth-service.

### L. Questions farfelues (et comment ne pas se faire déstabiliser)

**« Pourquoi pas un simple fichier Excel partagé ? »** — C'est exactement ce
qu'avait le client : pas de contrôle (stock négatif possible), pas de
traçabilité fiable, pas de droits par rôle, conflits de version. OptiStock
ajoute des règles garanties côté serveur.

**« Et si on a un million de produits ? »** — Pagination côté API (Spring
Data `Pageable`), index, recherche côté base plutôt qu'en mémoire (mes
filtres actuels sont en mémoire dans la web-app : à déplacer), cache,
plusieurs instances des services (déjà possible grâce à Eureka).

**« Et si toute l'usine se connecte en même temps ? »** — Services sans
état → mise à l'échelle horizontale (plusieurs instances derrière le
gateway) ; le goulot serait la base : pool de connexions, réplicas en
lecture.

**« Votre appli survivrait-elle à une coupure de courant ? »** — Les
données validées sont durables (PostgreSQL : journal WAL, propriété D
d'ACID) ; une transaction en cours est annulée, jamais à moitié écrite.
Redémarrage automatique des conteneurs (`restart: unless-stopped` à ajouter)
et sauvegardes hors site.

**« Pourquoi votre logo est bleu ? »** — Le bleu est associé à la fiabilité
dans les outils métier, et le contraste avec le bleu nuit est fort ;
l'orange sert d'accent et d'alerte. Les couleurs ont été vérifiées pour
l'accessibilité.

**« Si un fournisseur est aussi un employé ? »** — Deux comptes distincts :
un rôle par compte, c'est plus sûr et plus lisible pour l'audit.

**« Pourquoi 9 services et pas 12 ou 3 ? »** — Un service par domaine
métier cohérent (comptes, stock, commandes, messagerie, audit) + 3
d'infrastructure + le front. Plus fin, on découperait des données qui
changent ensemble (le stock et ses mouvements doivent rester dans une même
transaction).

**« Pourquoi le stock et les mouvements sont-ils dans le même service ? »**
— Ils doivent être modifiés dans la **même transaction** : les séparer
obligerait à une transaction distribuée.

**« L'IA va-t-elle remplacer les développeurs ? »** — Elle accélère
l'écriture, mais la conception, les compromis, la sécurité et la
responsabilité restent humains ; mon projet le montre : les vrais problèmes
étaient des problèmes de système et de diagnostic.

**« Quelle est la ligne de code dont vous êtes le plus fier ? »** —
`Number claimed = jwt.getClaim("supplierId");` dans `SupplierAccessGuard` :
une ligne qui empêche toute fuite entre fournisseurs, parce que l'identité
vient du jeton signé et jamais de la requête.

**« Si vous deviez tout recommencer ? »** — Monolithe modulaire au départ,
Flyway dès le premier jour, tests E2E écrits plus tôt, et un module de
sécurité partagé.

**« Votre projet en un mot ? »** — Traçabilité.

**« Combien coûterait l'hébergement ? »** — Ordre de grandeur : un VPS de
4 Go à 8 Go de RAM (≈ 10 à 30 € par mois) suffit pour cette PME ; les
services tournent avec ~384 Mo chacun.

**« Pourquoi Eureka si Docker a déjà un DNS ? »** — Bonne remarque : dans
Compose ou Kubernetes, le DNS du réseau suffirait. Eureka apporte
l'indépendance vis-à-vis de l'orchestrateur et la répartition de charge
côté client ; il est surtout pédagogique ici.

**« Pourquoi le gateway en Java et pas Nginx ? »** — Nginx ferait un très
bon reverse proxy ; le gateway Spring s'intègre à Eureka et à Spring
Security (validation JWT) sans configuration externe. En production, on
peut avoir les deux : Nginx pour TLS, gateway pour la logique.

**« Comment êtes-vous sûr que votre démo ne va pas planter ? »** — Pile
lancée et vérifiée avant l'oral (Eureka à 7 services), comptes de démo,
parcours répété, et captures d'écran en plan B. Le parcours est d'ailleurs
automatisé (Playwright).

**« Si je débranche MongoDB pendant la démo ? »** — Le stock continue de
fonctionner : l'audit est en best-effort (un avertissement est journalisé).
Seule la page « Journal d'audit » affichera une erreur. C'est l'un des
intérêts du découpage.

**« Expliquez-moi un JWT comme à un enfant de 8 ans. »** — C'est un bracelet
de festival : il dit qui tu es et où tu as le droit d'aller ; il est
plastifié avec un tampon spécial que personne ne peut imiter, et il expire à
la fin de la journée.

**« Et les microservices comme à un enfant ? »** — Au lieu d'un seul cuisinier
qui fait tout, une brigade : un pour les entrées, un pour les plats, un
pour les desserts ; chacun a son frigo, et un serveur (le gateway) prend les
commandes.

---

## Partie 4 — Vocabulaire à maîtriser

ACID · BCrypt · CI/CD · claim · conteneur · CSRF · DTO · Eureka · Feign ·
gateway · idempotence · IDOR · injection de dépendances · JPA/Hibernate ·
JWT · Merise (MCD/MLD/MPD) · microservice · ORM · OWASP · REST ·
resource server · RGAA · RGPD · transaction · verrouillage optimiste ·
XSS.

## Partie 5 — Check-list la veille

- [ ] Compléter nom, centre, session dans le dossier (page de garde, §1.2) et
      régénérer le PDF (`documentation/outils/build-dossier.js`).
- [ ] Publier `config-repo/` sur GitHub `OptiStockConfig` et tester le
      config-server en mode SSH (`curl localhost:8888/stock-service/default`).
- [ ] `docker compose down -v && docker compose up -d --build` : base propre
      pour la démo.
- [ ] Répéter la démonstration chronométrée (8 minutes max).
- [ ] Relire les notes orateur de la présentation.
- [ ] Préparer : IntelliJ ouvert, Postman, console Eureka, captures en plan B.
