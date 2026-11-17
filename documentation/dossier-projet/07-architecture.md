# Architecture logicielle

## Choix de l'architecture : microservices

### Les options étudiées

| Critère | Monolithe en couches | Monolithe modulaire | **Microservices (retenu)** |
|---|---|---|---|
| Simplicité de développement | +++ | ++ | + |
| Simplicité de déploiement | +++ | +++ | + (compensée par Docker Compose) |
| Isolation des données | + (une base) | ++ (schémas) | +++ (une base par service) |
| Cloisonnement d'un acteur externe (fournisseur) | + | ++ | +++ (passerelle + revalidation par service) |
| Résilience (une panne locale ne bloque pas tout) | + | + | ++ (audit, messagerie « best-effort ») |
| Évolutivité par fonction | + | ++ | +++ |
| Coût d'infrastructure | +++ | +++ | + |

### Justification honnête

Pour le volume de données d'une PME (quelques centaines de produits, une
dizaine d'utilisateurs simultanés), **un monolithe modulaire aurait suffi**
fonctionnellement. Le choix des microservices est un **choix pédagogique
assumé** et défendable sur trois points :

1. il démontre la maîtrise d'une architecture distribuée moderne (découverte
   de services, configuration centralisée, passerelle, communication
   inter-services, sécurité de bout en bout) attendue en entreprise ;
2. il apporte un **cloisonnement fort** utile ici : des fournisseurs
   externes accèdent à l'application, et chaque service revalide lui-même
   les droits (défense en profondeur) ;
3. il isole les fonctions secondaires : si la messagerie ou l'audit tombe,
   la gestion du stock continue (l'audit est envoyé en « best-effort »).

Le coût de ce choix — complexité de démarrage, duplication de la
configuration de sécurité, cohérence entre bases — a été traité
explicitement (configuration centralisée, Docker Compose, références logiques
vérifiées par appel distant) et est discuté au chapitre 16.

## Vue d'ensemble

```mermaid
flowchart LR
    U[Navigateur] -->|cookie HttpOnly<br/>+ jeton CSRF| W[web-app :8080<br/>Thymeleaf]
    P[Postman] -->|Bearer JWT| G
    W -->|Feign, Bearer JWT| G[gateway :8222<br/>validation JWT]
    G --> A[auth-service :8081]
    G --> S[stock-service :8082]
    G --> O[order-service :8083]
    G --> M[messaging-service :8084]
    G --> AU[audit-service :8085]
    A --- DBA[(auth_db)]
    S --- DBS[(stock_db)]
    O --- DBO[(order_db)]
    M --- DBM[(messaging_db)]
    AU --- DBAU[(MongoDB<br/>audit_db)]
```

Appels **entre services** (OpenFeign, jeton de l'utilisateur relayé) :

```mermaid
flowchart TB
    O[order-service] -->|le produit existe ?<br/>quel fournisseur ?| S[stock-service]
    S -->|compte du fournisseur| A[auth-service]
    S -->|message de réappro| M[messaging-service]
    M -->|rôle / annuaire| A
    A & S & O -.->|événements best-effort| AU[audit-service]
```

Services d'**infrastructure**, utilisés par tous les autres : le
**config-server** (:8888) fournit la configuration au démarrage depuis le
dépôt GitHub `OptiStockConfig` ; **discovery** (:8761, Eureka) tient
l'annuaire dans lequel chaque instance s'enregistre et où le gateway et les
clients Feign résolvent les noms logiques (`lb://STOCK-SERVICE`).

## Les neuf modules

| Module | Port | Responsabilité | Données | Dépendances clés |
|---|---|---|---|---|
| config-server | 8888 | Sert la configuration de tous les services depuis le dépôt Git `OptiStockConfig` (SSH) ou un dossier local (profil `native`) | — | spring-cloud-config-server |
| discovery | 8761 | Annuaire de services : chaque instance s'y enregistre, les clients y résolvent les noms logiques | — | eureka-server |
| gateway | 8222 | Point d'entrée unique de l'API ; valide le JWT ; route par nom logique avec répartition de charge | — | gateway-server-webmvc, oauth2-resource-server |
| auth-service | 8081 | Authentification, émission des JWT, gestion des comptes, annuaire | auth_db | JJWT 0.12, Spring Security, JPA |
| stock-service | 8082 | Catalogue, référentiels, stock par emplacement, mouvements, portail fournisseur | stock_db | JPA, Feign |
| order-service | 8083 | Commandes fournisseurs et machine à états | order_db | JPA, Feign |
| messaging-service | 8084 | Conversations 1-à-1 et matrice de contacts | messaging_db | JPA, Feign |
| audit-service | 8085 | Journal d'audit immuable | MongoDB | Spring Data MongoDB |
| web-app | 8080 | Interface utilisateur rendue côté serveur | — | Thymeleaf, Feign, JJWT |

Chaque module est un **projet Maven indépendant** (son propre `pom.xml` et
son `mvnw`), sans projet parent agrégateur : chaque service peut être
construit, testé, versionné et déployé seul, ce qui est l'intérêt même des
microservices.

## Architecture interne d'un service : les couches

```mermaid
flowchart LR
    C["Controller<br/>@RestController<br/>HTTP, validation @Valid,<br/>@PreAuthorize"] --> S["Service<br/>@Service<br/>règles métier,<br/>@Transactional"]
    S --> R["Repository<br/>Spring Data JPA / Mongo<br/>accès aux données"]
    R --> DB[(Base)]
    S --> F["Client Feign<br/>appel d'un autre service"]
    C -.-> E["GlobalExceptionHandler<br/>@RestControllerAdvice<br/>exception → code HTTP + JSON"]
    C -.-> DTO["DTO / records<br/>contrats d'entrée-sortie"]
```

| Couche | Rôle | Exemple |
|---|---|---|
| Contrôleur | Traduit HTTP ↔ Java, valide l'entrée, vérifie le rôle | `OrderController.update()` : `@PreAuthorize("hasAnyRole('MANAGER','ADMIN')")`, `@Valid UpdateOrderRequest` |
| Service | Porte les règles de gestion, délimite les transactions | `OrderService.ensureStillModifiable()` applique RG08 |
| Repository | Accès aux données par requêtes dérivées | `findByProduct_Supplier_IdOrderByMovementDateDesc()` |
| Modèle | Entités JPA / documents Mongo | `Stock` avec contrainte d'unicité (produit, emplacement) |
| DTO | Contrats d'API, jamais d'entité sensible exposée | `UserView` : n'expose jamais le mot de passe |
| Gestion d'erreurs | Réponses JSON homogènes `{timestamp, status, error, message}` | 409 « Suppression impossible : cet élément est encore utilisé » |

## Communication entre services

### Synchrone, par OpenFeign

Les appels inter-services sont déclarés comme des interfaces Java ; Feign
génère le client HTTP et Spring Cloud LoadBalancer résout le nom logique via
Eureka :

```java
@FeignClient(name = "STOCK-SERVICE")
public interface StockServiceClient {
    @GetMapping("/api/products/{id}")
    ProductSummary getProduct(@PathVariable("id") Long id);
}
```

Le **jeton de l'utilisateur est relayé** automatiquement par un
`RequestInterceptor` : le service appelé applique ainsi ses propres règles de
droits à l'utilisateur d'origine (et non à un compte technique tout-puissant).

### Cohérence des données sans clé étrangère inter-bases

Chaque service possède sa base : une commande ne peut pas avoir de clé
étrangère physique vers un produit de `stock_db`. La cohérence est assurée
**à l'écriture** : order-service vérifie par Feign que le produit existe et
récupère son fournisseur avant d'enregistrer la commande. Les références
inter-services sont des colonnes simples (`product_id`, `supplier_id`,
`fournisseur_ref_id`, `username`), documentées comme **références logiques**.

### Asynchrone « best-effort » : l'audit

Les événements d'audit sont envoyés après l'action métier ; en cas d'échec,
un avertissement est journalisé mais l'action n'est pas annulée. C'est un
compromis assumé : la disponibilité du métier prime. L'évolution naturelle
est une file de messages (RabbitMQ, Kafka) garantissant la livraison.

## Séquence complète : création d'une commande

```mermaid
sequenceDiagram
    autonumber
    actor M as Manager (navigateur)
    participant W as web-app
    participant G as gateway
    participant O as order-service
    participant S as stock-service
    participant AU as audit-service
    M->>W: POST /orders (productId, quantité) + cookie JWT + jeton CSRF
    W->>W: CookieJwtAuthenticationFilter : vérifie la signature, rôle MANAGER
    W->>G: POST /api/orders  Authorization: Bearer JWT
    G->>G: valide le JWT (HS256, expiration)
    G->>O: route lb://ORDER-SERVICE
    O->>O: revalide le JWT + @PreAuthorize MANAGER/ADMIN
    O->>S: GET /api/products/{id} (JWT relayé)
    S-->>O: 200 produit + fournisseur
    O->>O: déduit supplierId, statut COMMANDEE, enregistre
    O-)AU: POST /api/audit (CREATE ORDER) best-effort
    O-->>G: 201 Created
    G-->>W: 201
    W-->>M: redirection /orders + « Commande n°X créée »
```

## Configuration centralisée

Au démarrage, chaque service ne connaît que **son nom** et l'adresse du
config-server :

```yaml
spring:
  application:
    name: stock-service
  config:
    import: configserver:${CONFIG_SERVER_URL:http://localhost:8888}
```

Le config-server lui renvoie `application.yml` (partagé : Eureka, secret JWT,
actuator) et `stock-service.yml` (port, base, données de démo). Les valeurs
sensibles sont des expressions `${VARIABLE:défaut}` résolues côté service :
la même configuration fonctionne en local, en Docker et en CI, la variable
d'environnement remplaçant la valeur par défaut.

## Choix techniques et versions

| Technologie | Version | Justification |
|---|---|---|
| Java | 17 (LTS) | Version imposée, LTS supportée, records et `switch` modernes |
| Spring Boot | 4.0.8 | Version courante (Spring Framework 7, Jakarta EE 11) |
| Spring Cloud | 2025.1.3 | Train compatible avec Boot 4 |
| Spring Cloud Gateway | variante **Server WebMVC** | Modèle servlet homogène avec le reste du projet (pas de programmation réactive à maîtriser en plus) |
| JJWT | 0.12.6 | API moderne de signature/vérification des JWT |
| PostgreSQL | 16 | SGBD relationnel libre, robuste, transactions ACID |
| MongoDB | 7 | Documents d'audit au schéma souple (champ `details` libre), écriture en ajout seul |
| Thymeleaf | 3.1 | Rendu serveur : pas de jeton accessible au JavaScript, SEO et accessibilité simples |
| Lombok | — | Réduit le code répétitif des entités (`@Getter`, `@Setter`) |
| Docker / Compose | — | Environnement reproductible |
