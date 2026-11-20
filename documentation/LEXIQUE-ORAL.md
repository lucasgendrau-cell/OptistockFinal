# Lexique oral du développeur

Ce lexique est fait pour **parler**, pas pour lire. Chaque mot est expliqué de
la même façon :

- **En une phrase** : la définition à dire au jury, courte et juste.
- **Image** : une comparaison de la vie courante, pour comprendre (et parfois
  pour l'expliquer si le jury te demande de vulgariser).
- **Dans OptiStock** : l'endroit précis où le mot s'applique à ton projet.
  C'est cette ligne qui fait la différence : un mot relié à ton code prouve que
  tu ne récites pas.

Les mots sont rangés par thème, du plus fondamental au plus spécialisé. À la
fin, tu trouves les paires de mots à ne pas confondre, les sigles, et un
auto-test pour vérifier que tu les maîtrises.

**Comment l'apprendre.** Un thème par jour. Cache les lignes « En une phrase »
avec une feuille, lis le mot, dis la définition à voix haute, puis vérifie. Le
lendemain, refais le thème de la veille avant d'attaquer le suivant.

## 1. Java et la programmation objet

### Classe et objet

**En une phrase :** une classe est un modèle qui décrit des données et des
comportements ; un objet est un exemplaire concret créé à partir de ce modèle.

**Image :** la classe est le plan d'une maison, l'objet est une maison
construite d'après ce plan.

**Dans OptiStock :** `Product` est une classe ; la vis M8 référence VM8-042
est un objet de cette classe.

### Encapsulation

**En une phrase :** on cache les données d'un objet (attributs `private`) et
on ne les rend accessibles que par des méthodes contrôlées.

**Image :** un distributeur de billets : tu n'ouvres pas le coffre, tu passes
par l'écran.

**Dans OptiStock :** les attributs des entités sont `private`, et on y accède
par des getters et setters générés par Lombok (`@Getter`, `@Setter`).

### Héritage

**En une phrase :** une classe fille reprend les attributs et méthodes d'une
classe mère et peut les compléter.

**Image :** un camion est un véhicule : il a tout ce qu'a un véhicule, plus une
benne.

**Dans OptiStock :** `CookieJwtAuthenticationFilter` hérite de
`OncePerRequestFilter` de Spring, qui garantit qu'il s'exécute une seule fois
par requête.

### Polymorphisme

**En une phrase :** un même appel de méthode produit un comportement différent
selon l'objet réel qui le reçoit.

**Image :** « démarre » ne veut pas dire la même chose pour une voiture
électrique et pour une voiture à essence, mais tu dis le même mot.

**Dans OptiStock :** je déclare un `PasswordEncoder` ; l'objet réel est un
`BCryptPasswordEncoder`. Si demain je change d'algorithme, le code qui appelle
`matches()` ne change pas.

### Interface

**En une phrase :** un contrat qui liste des méthodes sans dire comment elles
sont faites ; les classes qui l'implémentent fournissent le comment.

**Image :** une prise électrique : n'importe quel appareil qui respecte la
forme de la prise peut s'y brancher.

**Dans OptiStock :** les repositories (`ProductRepository extends
JpaRepository`) et les clients Feign (`StockServiceClient`) sont des
interfaces : Spring écrit lui-même l'implémentation.

### Classe abstraite

**En une phrase :** une classe qu'on ne peut pas instancier directement, qui
peut contenir du code commun et des méthodes à compléter par ses filles.

**Image :** « Instrument de musique » : tu n'en achètes jamais un tout court,
tu achètes une guitare ou un piano.

**Dans OptiStock :** `OncePerRequestFilter` (Spring) est une classe abstraite :
j'ai complété sa méthode `doFilterInternal`.

### Exception

**En une phrase :** un objet qui signale qu'une situation anormale empêche la
suite normale du traitement.

**Image :** l'alarme incendie : elle interrompt tout et quelqu'un doit la
traiter.

**Dans OptiStock :** `InsufficientStockException` est levée quand on veut
sortir plus que le stock ; elle devient une réponse 400 avec un message clair.

### Exception vérifiée et non vérifiée

**En une phrase :** une exception vérifiée (checked) doit être déclarée ou
attrapée, le compilateur l'impose ; une exception non vérifiée (unchecked,
héritée de `RuntimeException`) n'impose rien.

**Dans OptiStock :** mes exceptions métier héritent de `RuntimeException` :
elles remontent jusqu'au `@RestControllerAdvice` sans encombrer chaque méthode,
et elles annulent la transaction (Spring annule par défaut sur une
`RuntimeException`).

### Record

**En une phrase :** depuis Java 16, une façon courte de déclarer une classe
qui ne fait que transporter des données non modifiables.

**Dans OptiStock :** tous les DTO de requête sont des records, par exemple
`StockExitRequest(Long productId, Long locationId, Integer quantity, String
reason)`.

### Enum (énumération)

**En une phrase :** un type qui n'accepte qu'une liste fixe de valeurs.

**Dans OptiStock :** `Role` (EMPLOYE, MANAGER, ADMIN, FOURNISSEUR),
`OrderStatus`, `MovementType` (IN, OUT, TRANSFER, ADJUSTMENT).

### Annotation

**En une phrase :** une étiquette posée sur une classe, une méthode ou un
champ, que le framework lit pour ajouter un comportement.

**Image :** une étiquette « fragile » sur un colis : le colis ne change pas,
mais le transporteur le manipule autrement.

**Dans OptiStock :** `@Transactional`, `@PreAuthorize`, `@Entity`, `@Valid`,
`@Version`...

### Optional

**En une phrase :** une boîte qui contient peut-être une valeur, pour éviter
les `NullPointerException`.

**Dans OptiStock :** `findByReference(...)` renvoie un `Optional<Product>`, et
j'écris `.orElseThrow(...)` pour lever une erreur 404 claire si le produit
n'existe pas.

### Stream et lambda

**En une phrase :** une lambda est une petite fonction écrite sur place ; un
stream permet d'enchaîner des traitements sur une collection (filtrer,
transformer, trier).

**Dans OptiStock :** l'annuaire des utilisateurs :
`findAll().stream().filter(User::isEnabled).map(...).sorted(...)`.

## 2. Spring et Spring Boot

### Framework

**En une phrase :** un ensemble d'outils qui impose une structure et fait une
partie du travail à ta place ; c'est lui qui appelle ton code.

**Image :** une cuisine équipée : tu cuisines, mais tu n'as pas fabriqué le
four.

**Dans OptiStock :** Spring Boot 4.

### Spring Boot

**En une phrase :** la version « prête à l'emploi » de Spring : configuration
automatique, serveur web intégré, démarrage par une simple méthode `main`.

**Dans OptiStock :** chaque service a sa classe `...Application` avec
`@SpringBootApplication` ; un `java -jar` suffit à le lancer.

### Starter

**En une phrase :** une dépendance Maven qui regroupe tout ce qu'il faut pour
une fonctionnalité.

**Dans OptiStock :** `spring-boot-starter-data-jpa`,
`spring-boot-starter-security`, `spring-boot-starter-thymeleaf`...

### Inversion de contrôle (IoC)

**En une phrase :** ce n'est plus mon code qui crée et organise les objets,
c'est le framework.

**Image :** au restaurant, tu ne vas pas en cuisine chercher ton plat : on te
l'apporte.

**Dans OptiStock :** je n'écris jamais `new StockMovementService(...)` :
Spring le crée et le fournit à qui en a besoin.

### Injection de dépendances

**En une phrase :** Spring fournit à une classe les objets dont elle a besoin,
en général par son constructeur.

**Dans OptiStock :** `StockMovementService` reçoit ses quatre repositories par
son constructeur. Avantage concret : dans les tests, je lui donne des faux
repositories (des mocks) à la place.

### Bean

**En une phrase :** un objet créé et géré par Spring.

**Dans OptiStock :** les classes annotées `@Service`, `@Component`,
`@RestController`, et les méthodes `@Bean` comme `jwtDecoder()` dans
`StockSecurityConfig`. Par défaut un bean est unique (singleton).

### Contexte Spring (ApplicationContext)

**En une phrase :** le « conteneur » qui crée tous les beans au démarrage et
les relie entre eux.

**Dans OptiStock :** les tests `...ApplicationTests` vérifient que le contexte
démarre sans erreur.

### Contrôleur (Controller)

**En une phrase :** la classe qui reçoit les requêtes HTTP, vérifie l'entrée
et renvoie la réponse ; elle ne contient pas de règle métier.

**Dans OptiStock :** `StockMovementController` reçoit `POST
/api/stocks/exits` et délègue à `StockMovementService`.

### Service

**En une phrase :** la couche qui contient les règles métier et les
transactions.

**Dans OptiStock :** `StockMovementService.recordExit()` vérifie le stock,
le diminue et crée le mouvement.

### Repository

**En une phrase :** la couche qui parle à la base de données.

**Dans OptiStock :** `StockRepository`, avec la méthode
`findByProductIdAndLocationId(...)` : Spring Data génère la requête SQL à
partir du nom de la méthode.

### Architecture en couches

**En une phrase :** on sépare le code en couches qui ont chacune une seule
responsabilité : contrôleur, service, repository.

**Image :** au restaurant : le serveur (contrôleur) prend la commande, le
cuisinier (service) prépare, le magasinier (repository) va chercher les
ingrédients.

**Dans OptiStock :** les mêmes couches dans chaque service.

### @Transactional

**En une phrase :** toutes les écritures de la méthode sont validées ensemble,
ou annulées ensemble en cas d'erreur.

**Dans OptiStock :** dans `recordTransfer`, je retire le stock à un endroit et
je l'ajoute à un autre : si la deuxième étape échoue, la première est annulée.
On ne perd jamais de pièces « entre deux emplacements ».

### @Valid et Bean Validation

**En une phrase :** on déclare les règles sur les champs (`@NotNull`,
`@Positive`...) et Spring refuse automatiquement une requête qui ne les
respecte pas.

**Dans OptiStock :** `StockExitRequest` impose une quantité positive ; une
quantité de 0 donne une réponse 400 « quantity doit etre positif ».

### @RestControllerAdvice

**En une phrase :** une classe qui attrape les exceptions de tous les
contrôleurs et les transforme en réponses HTTP propres.

**Dans OptiStock :** `GlobalExceptionHandler` transforme
`InsufficientStockException` en 400, `ResourceNotFoundException` en 404, une
violation de clé étrangère en 409, toujours au même format JSON.

### Profil Spring

**En une phrase :** un jeu de configuration activé selon l'environnement.

**Dans OptiStock :** le profil `native` du config-server lit la configuration
dans un dossier local au lieu du dépôt Git.

### Actuator

**En une phrase :** un module qui expose des informations techniques sur
l'application, comme son état de santé.

**Dans OptiStock :** `/actuator/health` est laissé public pour que Docker ou un
outil de supervision sache si le service est vivant.

### Lombok

**En une phrase :** une bibliothèque qui génère à la compilation le code
répétitif (getters, setters, constructeurs).

**Dans OptiStock :** `@Getter @Setter @NoArgsConstructor` sur les entités.

## 3. Données et bases de données

### Base relationnelle et SGBD

**En une phrase :** une base qui range les données en tables liées entre elles
par des clés ; le SGBD est le logiciel qui la gère.

**Dans OptiStock :** PostgreSQL 16, quatre bases : `auth_db`, `stock_db`,
`order_db`, `messaging_db`.

### NoSQL

**En une phrase :** une base qui ne range pas les données en tables fixes ; ici
des documents JSON souples.

**Dans OptiStock :** MongoDB pour le journal d'audit : chaque événement a des
détails différents et on n'a jamais besoin de jointure.

### Clé primaire et clé étrangère

**En une phrase :** la clé primaire identifie une ligne de façon unique ; la
clé étrangère est une colonne qui pointe vers la clé primaire d'une autre
table.

**Dans OptiStock :** `stock.product_id` est une clé étrangère vers
`product.id`. C'est elle qui empêche de supprimer un produit qui a du stock.

### Contrainte d'unicité

**En une phrase :** la base refuse deux lignes avec la même valeur sur une
colonne ou un groupe de colonnes.

**Dans OptiStock :** la référence produit est unique, et le couple (produit,
emplacement) est unique dans la table `stock`.

### Merise : MCD, MLD, MPD

**En une phrase :** une méthode française de conception en trois niveaux : le
**MCD** décrit les concepts et leurs relations, le **MLD** les traduit en
tables, le **MPD** est le script réel pour un SGBD précis.

**Image :** l'idée d'une maison (MCD), le plan de l'architecte (MLD), le
chantier avec les vrais matériaux (MPD).

**Dans OptiStock :** chapitre 8 du dossier ; le MPD est
`infra/postgres/schema-reference.sql`.

### Cardinalité

**En une phrase :** le nombre minimum et maximum de fois qu'un élément participe
à une relation (0,1 / 1,1 / 0,n / 1,n).

**Dans OptiStock :** un produit a exactement une catégorie (1,1) ; une
catégorie a zéro ou plusieurs produits (0,n).

### Normalisation (formes normales)

**En une phrase :** des règles pour éviter les données en double et les
incohérences. 1FN : une seule valeur par case. 2FN : chaque colonne dépend de
toute la clé. 3FN : une colonne ne dépend pas d'une autre colonne non-clé.

**Dans OptiStock :** le nom du fournisseur n'est pas recopié dans chaque
produit : le produit garde seulement `supplier_id`.

### Jointure (JOIN)

**En une phrase :** une requête qui combine les lignes de plusieurs tables
grâce à leurs clés. `INNER JOIN` garde seulement les lignes liées, `LEFT JOIN`
garde aussi celles de gauche sans correspondance.

**Dans OptiStock :** pour lister les produits avec le nom de leur catégorie.

### Index

**En une phrase :** une structure qui accélère la recherche sur une colonne, au
prix d'écritures un peu plus lentes.

**Image :** l'index à la fin d'un livre.

**Dans OptiStock :** PostgreSQL crée automatiquement un index pour chaque clé
primaire et chaque contrainte d'unicité, donc sur la référence produit.

### Transaction et ACID

**En une phrase :** une transaction est un groupe d'opérations traité comme un
tout. ACID : **A**tomicité (tout ou rien), **C**ohérence (les règles restent
vraies), **I**solation (les transactions ne se gênent pas), **D**urabilité (ce
qui est validé est conservé).

**Dans OptiStock :** le transfert de stock entre deux emplacements.

### ORM, JPA, Hibernate

**En une phrase :** un ORM fait la correspondance entre les objets Java et les
tables ; JPA est la norme Java qui définit comment ; Hibernate est l'outil qui
la réalise.

**Dans OptiStock :** `@Entity` sur `Product`, Hibernate génère les requêtes
SQL.

### Entité

**En une phrase :** une classe Java qui correspond à une table.

**Dans OptiStock :** `Product`, `Stock`, `Movement`, `User`, `Order`.

### Spring Data

**En une phrase :** il génère l'implémentation d'un repository à partir d'une
simple interface, y compris des requêtes déduites du nom des méthodes.

**Dans OptiStock :** `findBySupplierId(Long supplierId)` sans une ligne de SQL.

### Injection SQL

**En une phrase :** une attaque où on glisse du code SQL dans un champ de
saisie pour qu'il soit exécuté par la base.

**Dans OptiStock :** impossible par construction : je n'assemble jamais de SQL
avec du texte saisi ; JPA utilise des requêtes paramétrées.

### Verrouillage optimiste

**En une phrase :** chaque ligne a un numéro de version ; si deux personnes la
modifient en même temps, la seconde écriture est refusée au lieu d'écraser la
première.

**Image :** deux personnes qui éditent le même document : la seconde reçoit
« le document a changé depuis que vous l'avez ouvert ».

**Dans OptiStock :** `@Version` sur `Stock` ; le refus devient un 409 « le
stock vient d'etre modifie par un autre utilisateur : reessayez ».

### Mise à jour perdue (lost update)

**En une phrase :** deux opérations lisent la même valeur, la modifient chacune
de leur côté, et la seconde efface la première sans le savoir.

**Dans OptiStock :** le problème que `@Version` résout ; testé avec 20 sorties
simultanées.

### ddl-auto

**En une phrase :** le réglage qui dit à Hibernate s'il doit créer ou modifier
lui-même les tables au démarrage.

**Dans OptiStock :** `update` pour le développement. En production on mettrait
`validate` et on gérerait le schéma avec Flyway : c'est dans les perspectives.

### Migration de schéma (Flyway, Liquibase)

**En une phrase :** des scripts SQL numérotés et versionnés qui font évoluer la
base de façon contrôlée.

**Dans OptiStock :** pas encore en place, c'est la première amélioration que
j'ajouterais.

## 4. Le web et les API

### Client et serveur

**En une phrase :** le client demande, le serveur répond.

**Dans OptiStock :** le navigateur est client de la web-app ; la web-app est
elle-même client de la gateway.

### HTTP

**En une phrase :** le protocole de communication du web : une requête (verbe,
adresse, en-têtes, corps) et une réponse (code, en-têtes, corps).

### Les verbes HTTP

**En une phrase :** **GET** lire, **POST** créer, **PUT** remplacer,
**PATCH** modifier en partie, **DELETE** supprimer.

**Dans OptiStock :** `GET /api/products`, `POST /api/stocks/exits`,
`PUT /api/products/{id}`, `PUT /api/orders/{id}/status` pour le statut d'une
commande, `DELETE /api/categories/{id}`. Je n'utilise pas PATCH : si le jury
le remarque, PATCH aurait été plus juste pour le changement de statut, qui ne
modifie qu'un champ.

### Codes de statut HTTP

**En une phrase :** 2xx succès, 4xx erreur du client, 5xx erreur du serveur.

Ceux à connaître par cœur :

| Code | Sens | Dans OptiStock |
|---|---|---|
| 200 | OK | Lecture réussie |
| 201 | Créé | Sortie de stock enregistrée |
| 202 | Accepté (traité plus tard) | Demande de réapprovisionnement |
| 204 | Pas de contenu | Suppression réussie |
| 400 | Requête invalide | Quantité nulle, stock insuffisant |
| 401 | Non authentifié | Pas de jeton ou jeton expiré |
| 403 | Interdit | Employé qui crée un produit, fournisseur sur les données d'un autre |
| 404 | Introuvable | Produit 999 |
| 409 | Conflit | Catégorie encore utilisée, transition de commande refusée, modification simultanée |
| 500 | Erreur interne | Bug non prévu |
| 503 | Service indisponible | Service pas encore inscrit dans Eureka au démarrage |

### API REST

**En une phrase :** une façon d'organiser une API autour de ressources
identifiées par des adresses, manipulées avec les verbes HTTP, sans état côté
serveur.

**Dans OptiStock :** 56 routes, décrites en annexe A du dossier.

### Endpoint (point de terminaison)

**En une phrase :** une adresse précise de l'API associée à un verbe.

**Dans OptiStock :** `POST /api/stocks/exits`.

### JSON

**En une phrase :** un format texte pour échanger des données structurées.

**Dans OptiStock :** tous les échanges entre services, et le format des
erreurs `{timestamp, status, error, message}`.

### DTO (Data Transfer Object)

**En une phrase :** un objet qui sert uniquement à transporter des données
entre deux couches ou deux applications.

**Pourquoi :** on n'expose pas directement l'entité. On choisit exactement ce
qui entre et ce qui sort (jamais le mot de passe haché, par exemple).

**Dans OptiStock :** `StockExitRequest`, `LoginResponse`, `UserView`.

### Sans état (stateless)

**En une phrase :** le serveur ne garde aucune mémoire de l'utilisateur entre
deux requêtes ; chaque requête apporte tout ce qu'il faut (ici le jeton).

**Dans OptiStock :** `SessionCreationPolicy.STATELESS` dans chaque service :
c'est ce qui permettrait de lancer plusieurs exemplaires d'un service sans
partage de session.

### Idempotent

**En une phrase :** une opération qu'on peut répéter plusieurs fois avec le
même résultat qu'une seule fois.

**Dans OptiStock :** `GET` et `PUT` sont idempotents. Une sortie de stock
(`POST`) ne l'est pas : la rejouer sort deux fois les pièces.

### Rendu côté serveur (SSR)

**En une phrase :** le serveur fabrique la page HTML complète et l'envoie au
navigateur.

**Dans OptiStock :** Thymeleaf dans la web-app. Avantage : pas de jeton à
gérer en JavaScript, page lisible même sans JavaScript.

### Thymeleaf

**En une phrase :** un moteur de templates qui remplit des pages HTML avec des
données Java.

**Dans OptiStock :** 17 écrans dans `web-app/src/main/resources/templates`.

### Swagger / OpenAPI

**En une phrase :** une norme pour décrire une API, avec une page web générée
pour la tester.

**Dans OptiStock :** pas en place ; l'API est décrite en annexe A. Ce serait
une amélioration simple avec la bibliothèque springdoc.

## 5. Microservices et Spring Cloud

### Monolithe

**En une phrase :** toute l'application dans un seul programme déployé d'un
bloc.

### Monolithe modulaire

**En une phrase :** un seul programme, mais découpé en modules bien séparés à
l'intérieur.

**À dire :** « Pour une PME, ça aurait suffi, je le reconnais ; j'ai choisi les
microservices pour le cloisonnement du fournisseur et l'isolation des pannes. »

### Microservices

**En une phrase :** l'application est découpée en petits services
indépendants, chacun avec sa responsabilité et sa base, qui communiquent par
le réseau.

**Dans OptiStock :** 9 modules, dont 5 services métier.

### Couplage et cohésion

**En une phrase :** le couplage mesure à quel point deux parties dépendent
l'une de l'autre (on le veut faible) ; la cohésion mesure à quel point le
contenu d'une partie va ensemble (on la veut forte).

**Dans OptiStock :** chaque service a sa base : couplage faible. Tout ce qui
concerne le stock est dans stock-service : cohésion forte.

### API Gateway (passerelle)

**En une phrase :** le point d'entrée unique qui reçoit toutes les requêtes et
les envoie au bon service.

**Image :** l'accueil d'un grand bâtiment : on ne monte pas directement dans
les bureaux.

**Dans OptiStock :** `gateway` sur le port 8222, qui vérifie aussi le jeton.

### Service discovery (découverte de services) et Eureka

**En une phrase :** un annuaire où chaque service s'inscrit avec son adresse ;
les autres le trouvent par son nom.

**Image :** les pages jaunes : tu cherches « plombier », pas un numéro.

**Dans OptiStock :** `discovery` (Eureka) sur 8761 ; la gateway appelle
`lb("STOCK-SERVICE")`, jamais une adresse en dur.

### Répartition de charge (load balancing)

**En une phrase :** répartir les requêtes entre plusieurs exemplaires d'un même
service.

**Dans OptiStock :** le `lb` de la gateway ; avec un seul exemplaire par
service, il choisit toujours le même, mais on pourrait en lancer plusieurs.

### Configuration centralisée

**En une phrase :** la configuration de tous les services est rangée à un seul
endroit et distribuée au démarrage.

**Dans OptiStock :** `config-server` sur 8888, qui lit le dépôt Git
`OptiStockConfig`.

### OpenFeign

**En une phrase :** on déclare un appel HTTP vers un autre service comme une
simple interface Java, et Feign fait l'appel.

**Dans OptiStock :** `StockServiceClient` dans order-service.

### Intercepteur (RequestInterceptor)

**En une phrase :** un morceau de code exécuté automatiquement avant chaque
appel sortant, pour le compléter.

**Dans OptiStock :** `FeignConfig` recopie l'en-tête `Authorization` dans
chaque appel Feign, pour que le service appelé connaisse l'utilisateur réel.

### Cohérence à terme (eventual consistency)

**En une phrase :** entre plusieurs bases, les données ne sont pas forcément
cohérentes à la milliseconde, mais elles finissent par l'être.

**Dans OptiStock :** l'audit est envoyé après l'action ; il peut arriver un
instant après, ou être perdu si audit-service est arrêté.

### Résilience

**En une phrase :** la capacité d'un système à continuer de fonctionner quand
une partie tombe.

**Dans OptiStock :** si audit-service ou messaging-service est arrêté, le stock
fonctionne toujours. Pour aller plus loin : un disjoncteur (circuit breaker)
avec Resilience4j.

### Disjoncteur (circuit breaker)

**En une phrase :** après plusieurs échecs vers un service, on arrête de
l'appeler pendant un moment pour ne pas tout ralentir.

**Image :** le disjoncteur électrique de ta maison.

**Dans OptiStock :** pas en place ; c'est une perspective.

### File de messages (message broker)

**En une phrase :** un intermédiaire qui stocke des messages pour qu'un autre
service les traite plus tard, même s'il est arrêté au moment de l'envoi.

**Image :** une boîte aux lettres.

**Dans OptiStock :** pas en place. Ce serait la solution pour ne plus perdre
d'événements d'audit (RabbitMQ ou Kafka).

### Scalabilité

**En une phrase :** la capacité à supporter plus de charge, en général en
lançant plus d'exemplaires d'un service (scalabilité horizontale).

**Dans OptiStock :** possible parce que les services sont sans état.

## 6. Sécurité

### Authentification et autorisation

**En une phrase :** l'authentification vérifie **qui tu es** ; l'autorisation
vérifie **ce que tu as le droit de faire**.

**Image :** montrer ta carte d'identité (authentification), puis avoir ou non
la clé d'une pièce (autorisation).

**Dans OptiStock :** connexion par identifiant et mot de passe, puis
`@PreAuthorize("hasAnyRole('MANAGER','ADMIN')")` sur les routes.

### JWT (JSON Web Token)

**En une phrase :** un jeton en trois parties (en-tête, contenu, signature) qui
transporte l'identité de l'utilisateur et que le serveur peut vérifier sans
base de données.

**Image :** un bracelet de festival : il dit qui tu es et où tu peux aller, et
il est infalsifiable.

**Dans OptiStock :** émis par `JwtService` d'auth-service, valable 60 minutes.

### Claim

**En une phrase :** une information contenue dans le jeton.

**Dans OptiStock :** `sub` (le nom d'utilisateur), `role`, `supplierId` (pour
un fournisseur), `iat` et `exp` (dates d'émission et d'expiration).

### Signature HS256

**En une phrase :** une signature calculée avec une clé secrète partagée ; si
quelqu'un modifie le contenu du jeton, la signature ne correspond plus.

**Attention :** le contenu d'un JWT est **lisible** par n'importe qui (il est
seulement encodé en Base64), il n'est pas chiffré. On n'y met donc jamais de
mot de passe.

**Dans OptiStock :** clé partagée par tous les services, fournie par la
configuration centralisée.

### Resource server

**En une phrase :** un service qui protège ses routes en vérifiant lui-même le
jeton reçu.

**Dans OptiStock :** chaque service métier, avec `oauth2ResourceServer` dans
sa configuration de sécurité.

### Défense en profondeur

**En une phrase :** plusieurs couches de sécurité indépendantes, pour qu'une
faille dans l'une ne suffise pas.

**Dans OptiStock :** cookie protégé, CSRF, gateway, revérification dans chaque
service, rôles, contrôle de propriété des données.

### Hachage

**En une phrase :** une transformation à sens unique : on ne peut pas
retrouver le mot de passe à partir du résultat, on peut seulement comparer.

**Dans OptiStock :** BCrypt ; à la connexion, `passwordEncoder.matches(saisi,
haché)`.

### Sel (salt)

**En une phrase :** une valeur aléatoire ajoutée au mot de passe avant
hachage, pour que deux mots de passe identiques donnent deux résultats
différents.

**Dans OptiStock :** BCrypt intègre automatiquement un sel différent pour
chaque mot de passe.

### Chiffrement

**En une phrase :** une transformation réversible avec une clé : on peut
retrouver la donnée d'origine.

**Dans OptiStock :** HTTPS chiffre les échanges en production ; les mots de
passe, eux, sont hachés et non chiffrés.

### HTTPS et TLS

**En une phrase :** HTTP chiffré par le protocole TLS, pour que personne ne
puisse lire ou modifier les échanges.

**Dans OptiStock :** pas encore activé en local ; le code prévoit
`cookie.setSecure(true)` dès que l'application tourne en HTTPS.

### Cookie HttpOnly

**En une phrase :** un cookie que le JavaScript de la page ne peut pas lire.

**Dans OptiStock :** le jeton est stocké dans le cookie `optistock_token`
HttpOnly : même si un script malveillant s'exécutait, il ne pourrait pas voler
le jeton.

### XSS (Cross-Site Scripting)

**En une phrase :** une attaque où on injecte du JavaScript dans une page vue
par d'autres utilisateurs.

**Dans OptiStock :** Thymeleaf échappe automatiquement le texte affiché avec
`th:text`, et le cookie HttpOnly protège le jeton.

### CSRF (Cross-Site Request Forgery)

**En une phrase :** une attaque où un site piégé fait envoyer, à ton insu, une
requête vers un site où tu es connecté.

**Dans OptiStock :** chaque formulaire de la web-app contient un jeton CSRF
caché que le site piégé ne peut pas connaître.

### CORS

**En une phrase :** une règle des navigateurs qui contrôle quel site a le droit
d'appeler une API située sur un autre domaine.

**Dans OptiStock :** pas nécessaire, parce que le navigateur ne parle qu'à la
web-app : c'est la web-app (le serveur) qui appelle l'API.

### IDOR (Insecure Direct Object Reference)

**En une phrase :** accéder aux données d'un autre en changeant simplement un
identifiant dans l'adresse.

**Dans OptiStock :** `SupplierAccessGuard` et `OrderAccessGuard` comparent
l'identifiant demandé au `supplierId` du jeton.

### Énumération de comptes

**En une phrase :** deviner quels identifiants existent grâce à des messages
d'erreur différents.

**Dans OptiStock :** « Identifiants invalides » dans tous les cas : compte
inconnu, mot de passe faux ou compte désactivé.

### OWASP Top 10

**En une phrase :** la liste de référence des dix catégories de risques les
plus fréquents dans les applications web.

Version 2021 à connaître en une ligne chacune :

| N° | Risque | Ma réponse dans OptiStock |
|---|---|---|
| A01 | Contrôle d'accès défaillant | Rôles sur chaque route, contrôle IDOR |
| A02 | Défaillances cryptographiques | BCrypt, JWT signé, HTTPS prévu |
| A03 | Injection (SQL, XSS) | Requêtes paramétrées JPA, échappement Thymeleaf |
| A04 | Conception non sécurisée | Règles métier côté serveur, jamais seulement dans l'écran |
| A05 | Mauvaise configuration de sécurité | Tout fermé par défaut, seuls login et health ouverts |
| A06 | Composants vulnérables | Versions récentes, analyse SonarCloud prévue |
| A07 | Identification et authentification | Message unique, expiration du jeton |
| A08 | Intégrité des données et du logiciel | Jeton signé, CI qui reconstruit tout |
| A09 | Journalisation et surveillance | Journal d'audit MongoDB |
| A10 | Requêtes forgées côté serveur (SSRF) | Les adresses appelées viennent d'Eureka, jamais de l'utilisateur |

### Principe du moindre privilège

**En une phrase :** chacun reçoit uniquement les droits nécessaires à son
travail.

**Dans OptiStock :** l'employé ne peut pas faire de transfert, le fournisseur
ne voit que ses données, et le jeton de l'utilisateur est relayé entre
services au lieu d'un compte technique tout-puissant.

### RGPD

**En une phrase :** le règlement européen qui encadre les données personnelles
: ne collecter que le nécessaire, informer, sécuriser, permettre la
suppression.

**Dans OptiStock :** données personnelles limitées (nom d'utilisateur, email,
rôle, messages, traces d'audit) ; l'administrateur peut supprimer un compte.
Il faudrait encore fixer une durée de conservation de l'audit.

## 7. Tests et qualité

### Test unitaire

**En une phrase :** un test qui vérifie une seule classe isolée, en remplaçant
ses dépendances par des faux objets.

**Dans OptiStock :** `StockMovementServiceTest`.

### Mock

**En une phrase :** un faux objet programmé pour répondre ce qu'on veut, afin
de tester une classe sans base de données ni réseau.

**Image :** un mannequin de crash-test.

**Dans OptiStock :** `@Mock StockRepository` avec Mockito,
`when(...).thenReturn(...)`.

### Test d'intégration

**En une phrase :** un test qui vérifie que plusieurs parties fonctionnent
ensemble.

**Dans OptiStock :** `ProductControllerSecurityTest` charge le contrôleur et la
vraie configuration de sécurité, et vérifie qu'un employé reçoit 403 en créant
un produit.

### Test de bout en bout (E2E)

**En une phrase :** un test qui pilote un vrai navigateur sur l'application
complète, comme un utilisateur.

**Dans OptiStock :** 72 vérifications Playwright.

### Pyramide des tests

**En une phrase :** beaucoup de tests unitaires rapides à la base, moins de
tests d'intégration, encore moins de tests de bout en bout au sommet.

### Assertion

**En une phrase :** la ligne du test qui vérifie le résultat.

**Dans OptiStock :** `assertThat(movement.getType()).isEqualTo(MovementType.IN)`.

### Given / When / Then (Arrange / Act / Assert)

**En une phrase :** la structure d'un test : je prépare la situation, j'exécute
l'action, je vérifie le résultat.

### Jeu d'essai

**En une phrase :** un tableau de cas de test avec les données d'entrée, le
résultat attendu et le résultat réellement obtenu.

**Dans OptiStock :** la sortie de stock, diapositive 20 et chapitre 12.

### Régression

**En une phrase :** une fonctionnalité qui marchait et qui ne marche plus
après une modification.

**Dans OptiStock :** les tests automatisés relancés à chaque envoi par la CI
servent à la détecter.

### Couverture de code

**En une phrase :** le pourcentage de lignes exécutées par les tests. Une
couverture élevée ne garantit pas que les tests vérifient les bonnes choses.

### Refactoring

**En une phrase :** améliorer la structure du code sans changer son
comportement, les tests prouvant que rien n'est cassé.

### Dette technique

**En une phrase :** les raccourcis pris aujourd'hui qu'il faudra corriger plus
tard, comme un emprunt avec des intérêts.

**Dans OptiStock :** la configuration de sécurité recopiée dans chaque
service, `ddl-auto: update` au lieu de Flyway.

### Code smell

**En une phrase :** un signe dans le code qui laisse penser qu'il y a un
problème de conception (méthode trop longue, duplication...).

### SonarCloud / analyse statique

**En une phrase :** un outil qui analyse le code sans l'exécuter pour trouver
bugs, failles et duplications.

**Dans OptiStock :** étape prévue dans la CI, documentée dans
`SONARCLOUD-SETUP.md`.

### SOLID

**En une phrase :** cinq principes de conception objet.

| Lettre | Principe | Dans OptiStock |
|---|---|---|
| S | Une classe, une seule responsabilité | Contrôleur, service et repository séparés ; `SupplierAccessGuard` ne fait que le contrôle d'accès |
| O | Ouvert à l'extension, fermé à la modification | Ajouter une exception = ajouter un `@ExceptionHandler`, sans toucher aux contrôleurs |
| L | Une classe fille doit pouvoir remplacer sa mère | `BCryptPasswordEncoder` utilisé là où on attend un `PasswordEncoder` |
| I | Plusieurs petites interfaces plutôt qu'une grosse | Un client Feign par service appelé |
| D | Dépendre d'abstractions, pas d'implémentations | Le service dépend de l'interface `StockRepository`, pas d'une classe concrète |

### Design pattern (patron de conception)

**En une phrase :** une solution reconnue à un problème de conception qui
revient souvent.

Ceux présents dans OptiStock sans qu'on les voie :

| Pattern | Où |
|---|---|
| Repository | `ProductRepository` |
| DTO | `StockExitRequest`, `LoginResponse` |
| Singleton | Chaque bean Spring est unique par défaut |
| Injection de dépendances | Constructeurs des services |
| Proxy | Feign (l'interface est remplacée par un objet qui fait l'appel HTTP) et `@Transactional` |
| Builder | `Jwts.builder()...compact()` dans `JwtService` |
| Chaîne de responsabilité | La chaîne de filtres de Spring Security |
| Machine à états | `ALLOWED_TRANSITIONS` dans `OrderService` |
| Façade | La gateway, qui présente une seule entrée devant plusieurs services |

## 8. DevOps et déploiement

### Docker, image et conteneur

**En une phrase :** Docker emballe une application avec tout ce dont elle a
besoin. L'**image** est le modèle figé, le **conteneur** est une image en
train de tourner.

**Image :** l'image est la recette, le conteneur est le plat cuisiné.

**Dans OptiStock :** un Dockerfile par service, 11 conteneurs au total.

### Dockerfile multi-étapes (multi-stage)

**En une phrase :** une première étape compile avec Maven, une seconde ne
garde que le `.jar` sur une image légère avec seulement Java.

**Dans OptiStock :** les Dockerfiles des services : image finale plus petite
et sans outils de compilation.

### Docker Compose

**En une phrase :** un fichier qui décrit plusieurs conteneurs, leurs réseaux,
volumes et variables, et les lance ensemble.

**Dans OptiStock :** `docker compose up -d --build` lance tout.

### Volume

**En une phrase :** un espace de stockage qui survit à la suppression du
conteneur.

**Dans OptiStock :** les données PostgreSQL et MongoDB. Attention :
`docker compose down -v` supprime aussi les volumes.

### Variable d'environnement

**En une phrase :** une valeur fournie au programme par le système au
lancement, sans modifier le code.

**Dans OptiStock :** `${CONFIG_SERVER_URL:http://localhost:8888}` : la valeur
de la variable si elle existe, sinon la valeur par défaut.

### Virtualisation et conteneurisation

**En une phrase :** une machine virtuelle simule un ordinateur complet avec son
propre système ; un conteneur partage le noyau du système hôte, il est donc
beaucoup plus léger.

**Dans OptiStock :** sous Windows, Docker Desktop utilise WSL 2, qui repose sur
la virtualisation.

### Intégration continue (CI)

**En une phrase :** à chaque envoi de code, un serveur compile et lance les
tests automatiquement.

**Dans OptiStock :** GitHub Actions, fichier `.github/workflows`.

### Déploiement continu (CD)

**En une phrase :** après la CI, la mise en production est automatique (ou à un
clic).

**Dans OptiStock :** la CI construit les images Docker ; la mise en production
automatique serait l'étape suivante.

### Pipeline

**En une phrase :** l'enchaînement automatique des étapes : compilation,
tests, analyse, construction des images.

**Dans OptiStock :** les jobs `build-and-test`, `docker-build`, `e2e` et
`sonar-analysis` du fichier `.github/workflows/ci.yml`.

### Maven et Maven Wrapper

**En une phrase :** Maven compile, gère les dépendances et lance les tests ; le
Wrapper (`mvnw`) télécharge la bonne version de Maven automatiquement.

**Dans OptiStock :** chaque module a son `pom.xml` et son `mvnw`.

### Dépendance

**En une phrase :** une bibliothèque externe dont le projet a besoin, déclarée
dans le `pom.xml`.

### Environnements (dev, recette, production)

**En une phrase :** les différents endroits où tourne l'application : chez le
développeur, pour les tests du client, et en réel.

**Dans OptiStock :** même code partout, seules les variables d'environnement
changent.

### Supervision (monitoring) et logs

**En une phrase :** surveiller l'état et les journaux de l'application en
production pour réagir vite.

**Dans OptiStock :** Actuator health et les logs de chaque service ;
perspective : centraliser les logs.

## 9. Git et gestion de projet

### Git, commit, branche

**En une phrase :** Git garde l'historique du code ; un commit est une étape
enregistrée ; une branche est une ligne de travail parallèle.

### Merge et rebase

**En une phrase :** le merge réunit deux branches en créant un commit de
fusion ; le rebase rejoue mes commits par-dessus l'autre branche pour un
historique linéaire, mais réécrit l'historique.

**Règle :** on ne rebase jamais une branche déjà partagée avec d'autres.

### Pull request

**En une phrase :** une demande de fusion d'une branche, qui permet la relecture
du code et le passage de la CI avant d'intégrer.

### Conflit

**En une phrase :** deux modifications du même endroit d'un fichier que Git ne
sait pas fusionner seul ; on choisit à la main.

### .gitignore

**En une phrase :** la liste des fichiers que Git doit ignorer (compilation,
secrets, fichiers de l'IDE).

### Méthode agile

**En une phrase :** avancer par petites itérations livrables, avec des retours
réguliers, plutôt que tout planifier au départ.

### Scrum et Kanban

**En une phrase :** Scrum organise le travail en sprints de durée fixe avec des
rôles et des cérémonies ; Kanban est un tableau de colonnes (à faire, en cours,
fait) avec une limite du travail en cours.

**Dans OptiStock :** j'ai travaillé en itérations courtes avec un tableau
Kanban.

### User story

**En une phrase :** un besoin écrit du point de vue de l'utilisateur : « En
tant que..., je veux..., afin de... », avec des critères d'acceptation.

**Dans OptiStock :** US01 à US10, chapitre 5 du dossier.

### Critère d'acceptation

**En une phrase :** la condition vérifiable qui dit qu'une user story est
terminée.

### Backlog

**En une phrase :** la liste priorisée de tout ce qui reste à faire.

### MoSCoW

**En une phrase :** une méthode de priorisation : **M**ust (indispensable),
**S**hould (important), **C**ould (si on a le temps), **W**on't (pas cette
fois).

### Definition of Done

**En une phrase :** la liste des conditions pour dire qu'une tâche est
vraiment terminée.

**Dans OptiStock :** « exécuté et testé », pas seulement « écrit ».

### Cahier des charges

**En une phrase :** le document qui décrit le besoin, le périmètre et les
contraintes du projet.

## 10. Interface et accessibilité

### Wireframe, maquette, prototype

**En une phrase :** le wireframe est un schéma sans style de l'organisation de
l'écran ; la maquette ajoute le visuel ; le prototype est cliquable pour tester
le parcours.

**Dans OptiStock :** dossier `documentation/maquettage`.

### UX et UI

**En une phrase :** l'UX (expérience utilisateur) concerne la facilité et le
confort d'usage ; l'UI (interface utilisateur) concerne l'aspect visuel.

### Responsive

**En une phrase :** une interface qui s'adapte à la taille de l'écran.

### Accessibilité, RGAA, WCAG

**En une phrase :** rendre l'application utilisable par les personnes en
situation de handicap. Le RGAA est le référentiel français, basé sur la norme
internationale WCAG.

**Dans OptiStock :** contrastes, navigation au clavier, `label` sur chaque
champ, `aria-labelledby` sur les sections ; déclaration dans
`RGAA-DECLARATION.md`.

### Charte graphique

**En une phrase :** les règles visuelles (couleurs, polices, logo) appliquées
partout.

## 11. Les paires à ne pas confondre

Le jury adore ces questions. Une réponse nette en deux phrases fait très bonne
impression.

| Paire | La différence en une phrase |
|---|---|
| Authentification / autorisation | Qui tu es / ce que tu as le droit de faire. |
| 401 / 403 | Je ne sais pas qui tu es / je sais qui tu es, mais c'est interdit. |
| Hachage / chiffrement | Sens unique, on compare / réversible avec une clé. |
| Encodage / chiffrement | Base64 se décode sans clé, ce n'est pas une protection. |
| Image / conteneur | Le modèle figé / le modèle en train de tourner. |
| Machine virtuelle / conteneur | Un ordinateur simulé complet / un processus isolé qui partage le noyau. |
| PUT / PATCH | Remplace toute la ressource / modifie une partie. |
| POST / PUT | Crée (non idempotent) / remplace (idempotent). |
| Entité / DTO | Correspond à une table / transporte des données entre couches. |
| Classe abstraite / interface | Peut contenir de l'état et du code commun / un contrat, héritage multiple possible. |
| Test unitaire / d'intégration | Une classe isolée avec des mocks / plusieurs parties réelles ensemble. |
| MCD / MLD / MPD | Concepts / tables / script pour un SGBD précis. |
| SQL / NoSQL | Tables et schéma fixe / documents souples. |
| Merge / rebase | Commit de fusion / réécriture linéaire de l'historique. |
| Monolithe / microservices | Un seul programme / plusieurs services indépendants. |
| Gateway / Eureka | Le point d'entrée qui route / l'annuaire qui donne les adresses. |
| CI / CD | Compiler et tester à chaque envoi / livrer automatiquement. |
| Verrouillage optimiste / pessimiste | On vérifie la version à l'écriture / on bloque la ligne dès la lecture. |
| Session / jeton | L'état est gardé sur le serveur / l'état voyage avec chaque requête. |
| Validation / vérification | Fait-on le bon produit (le besoin) / le fait-on bien (sans erreur). |
| Cookie / localStorage | Envoyé automatiquement, peut être HttpOnly / lisible par tout JavaScript de la page. |

## 12. Les sigles

| Sigle | Signification |
|---|---|
| API | Application Programming Interface : ce qu'un programme expose aux autres |
| REST | Representational State Transfer |
| HTTP(S) | HyperText Transfer Protocol (Secure) |
| JSON | JavaScript Object Notation |
| JWT | JSON Web Token |
| HS256 | HMAC avec SHA-256 : signature par clé secrète partagée |
| DTO | Data Transfer Object |
| ORM | Object-Relational Mapping |
| JPA | Jakarta Persistence API |
| SQL | Structured Query Language |
| SGBD | Système de Gestion de Base de Données |
| CRUD | Create, Read, Update, Delete |
| ACID | Atomicité, Cohérence, Isolation, Durabilité |
| MCD, MLD, MPD | Modèle Conceptuel, Logique, Physique de Données |
| IoC | Inversion of Control |
| IDE | Integrated Development Environment (IntelliJ) |
| JDK / JRE / JVM | Kit de développement / environnement d'exécution / machine virtuelle Java |
| SSR | Server-Side Rendering |
| CSRF | Cross-Site Request Forgery |
| XSS | Cross-Site Scripting |
| CORS | Cross-Origin Resource Sharing |
| IDOR | Insecure Direct Object Reference |
| OWASP | Open Worldwide Application Security Project |
| TLS | Transport Layer Security |
| RGPD | Règlement Général sur la Protection des Données |
| RGAA | Référentiel Général d'Amélioration de l'Accessibilité |
| WCAG | Web Content Accessibility Guidelines |
| CI / CD | Continuous Integration / Continuous Delivery |
| E2E | End to End (de bout en bout) |
| UX / UI | User Experience / User Interface |
| SSH | Secure Shell : connexion sécurisée par clé, utilisée pour GitHub |
| YAML | Format de fichier de configuration (`.yml`) |
| MoSCoW | Must, Should, Could, Won't |
| SOLID | Les cinq principes de conception objet |
| CDA | Concepteur Développeur d'Applications |
| RNCP | Répertoire National des Certifications Professionnelles |

## 13. Les phrases toutes faites

À utiliser quand tu cherches tes mots :

- **Pour expliquer un choix :** « J'avais deux options, A et B. J'ai choisi A
  parce que..., en acceptant que... »
- **Pour parler d'une limite :** « C'est une limite connue de mon projet. La
  solution serait..., je ne l'ai pas mise en place parce que... »
- **Quand tu ne connais pas le terme :** « Je ne connais pas ce terme exact.
  Est-ce que vous parlez de... ? » Reformuler avec tes mots vaut mieux qu'un
  silence.
- **Quand tu ne sais pas :** « Je ne l'ai pas utilisé dans ce projet, mais je
  sais que..., et je commencerais par la documentation officielle. »
- **Pour prouver :** « Je peux vous le montrer dans le code » ou « c'est
  couvert par le test ... ».
- **Pour te reprendre :** « Pardon, je me corrige : ... »

## 14. Auto-test

Réponds à voix haute, sans regarder. Si tu bloques, relis la fiche du mot. Le
jour où tu réponds à tout sans hésiter, tu es prêt.

**Niveau 1, les bases**

1. Quelle est la différence entre une classe et un objet ?
2. Qu'est-ce qu'un bean Spring ?
3. Que fait `@Transactional` ? Donne un exemple dans OptiStock.
4. Quelle est la différence entre 401 et 403 ?
5. À quoi sert un DTO ?
6. Que veut dire CRUD ?
7. Qu'est-ce qu'une clé étrangère ? Laquelle empêche de supprimer un produit ?
8. Qu'est-ce qu'un JWT ? Que contient le tien ?
9. Pourquoi hacher les mots de passe plutôt que les chiffrer ?
10. Quelle est la différence entre une image et un conteneur Docker ?

**Niveau 2, le projet**

11. Explique le chemin d'une requête du navigateur jusqu'à la base.
12. À quoi sert Eureka ? Et le config-server ?
13. Pourquoi le jeton est-il revérifié dans chaque service alors que la
    gateway le vérifie déjà ?
14. Comment empêches-tu un fournisseur de voir les commandes d'un autre ?
15. Que se passe-t-il si deux employés sortent la même pièce au même moment ?
16. Pourquoi MongoDB pour l'audit ?
17. Comment garantis-tu la cohérence entre une commande et un produit sans clé
    étrangère ?
18. Pourquoi l'interface utilise-t-elle un cookie HttpOnly et pas le
    localStorage ?
19. Qu'est-ce que le relais du jeton dans Feign, et quel bug a-t-il corrigé ?
20. Que se passe-t-il si audit-service est arrêté ?

**Niveau 3, la culture générale**

21. Cite les cinq principes SOLID avec un exemple chacun.
22. Cite trois design patterns présents dans ton projet.
23. Cite cinq risques de l'OWASP Top 10 et ta réponse à chacun.
24. Explique ACID.
25. Quelle est la différence entre merge et rebase ?
26. Qu'est-ce que l'injection de dépendances, et pourquoi est-ce utile pour les
    tests ?
27. Qu'est-ce que l'idempotence ? Une sortie de stock est-elle idempotente ?
28. Que ferais-tu pour qu'aucun événement d'audit ne soit perdu ?
29. Quelle est la différence entre une machine virtuelle et un conteneur ?
30. Quelle est la différence entre un monolithe modulaire et des microservices,
    et pourquoi as-tu choisi les microservices ?
