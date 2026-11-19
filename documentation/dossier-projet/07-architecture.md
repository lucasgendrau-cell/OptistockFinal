# Architecture logicielle

## Pourquoi des microservices

| Critère | Monolithe en couches | Monolithe modulaire | Microservices (retenu) |
|----------------------------------------|:-----------:|:-----------:|:--------------------------:|
| Simplicité de développement | +++ | ++ | + |
| Simplicité de déploiement | +++ | +++ | + (Docker Compose compense) |
| Isolation des données | + | ++ | +++ |
| Cloisonnement du fournisseur externe | + | ++ | +++ |
| Une panne locale n'arrête pas tout | + | + | ++ |
| Coût d'infrastructure | +++ | +++ | + |

Pour le volume d'une PME, un monolithe modulaire aurait suffi, je le dis
clairement. J'ai choisi les microservices pour trois raisons concrètes :
des fournisseurs extérieurs accèdent à l'application et chaque service
revérifie leurs droits ; si la messagerie ou l'audit tombe, le stock
continue de fonctionner ; et ce type d'architecture (découverte de services,
configuration centralisée, passerelle) est celui qu'on rencontre en
entreprise. Le prix à payer est une mise en route plus lourde, une
configuration de sécurité répétée dans chaque service et l'absence de clé
étrangère entre les bases. Je l'ai compensé par la configuration
centralisée, Docker Compose et des vérifications entre services.

::: paysage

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

:::

## Les neuf modules

| Module | Port | Rôle |
|---|---|---|
| config-server | 8888 | Fournit la configuration de tous les services depuis le dépôt Git `OptiStockConfig` (SSH), ou un dossier local (profil `native`) |
| discovery | 8761 | Annuaire Eureka : chaque instance s'y inscrit, les clients y trouvent les adresses |
| gateway | 8222 | Point d'entrée unique, vérifie le jeton, route vers le bon service |
| auth-service | 8081 | Comptes, connexion, émission des jetons, annuaire |
| stock-service | 8082 | Catalogue, référentiels, stock, mouvements, portail fournisseur |
| order-service | 8083 | Commandes et leur cycle de vie |
| messaging-service | 8084 | Conversations et règles de contact |
| audit-service | 8085 | Journal d'audit dans MongoDB |
| web-app | 8080 | Interface rendue par le serveur |

Chaque module est un projet Maven indépendant, avec son `pom.xml` et son
`mvnw` : on peut le construire, le tester et le déployer seul. À
l'intérieur, chaque service suit les mêmes couches : un contrôleur
(HTTP, validation `@Valid`, droits `@PreAuthorize`), un service (règles
métier, transactions), un repository Spring Data, des DTO pour les
échanges, et un `@RestControllerAdvice` qui transforme les exceptions en
réponses JSON homogènes.

## Communication entre services

Les services s'appellent par HTTP avec OpenFeign. Un appel se déclare comme
une interface Java ; le nom logique est résolu par Eureka :

```java
@FeignClient(name = "STOCK-SERVICE")
public interface StockServiceClient {
    @GetMapping("/api/products/{id}")
    ProductSummary getProduct(@PathVariable("id") Long id);
}
```

Le jeton de l'utilisateur est transmis à chaque appel par un
`RequestInterceptor`. Le service appelé applique donc ses propres règles à
l'utilisateur réel, et non à un compte technique qui aurait tous les droits.

```mermaid
flowchart TB
    O[order-service] -->|le produit existe ?<br/>quel fournisseur ?| S[stock-service]
    S -->|compte du fournisseur| A[auth-service]
    S -->|message de réappro| M[messaging-service]
    M -->|rôle, annuaire| A
    A & S & O -.->|événements, sans bloquer| AU[audit-service]
```

Comme chaque service a sa base, une commande ne peut pas avoir de clé
étrangère vers un produit. La cohérence est donc vérifiée au moment de
l'écriture : order-service demande à stock-service si le produit existe et
récupère son fournisseur avant d'enregistrer. L'audit, lui, est envoyé sans
bloquer l'action : si audit-service ne répond pas, l'action est quand même
faite et un avertissement est journalisé.

## Configuration centralisée

Chaque service ne connaît localement que son nom et l'adresse du
config-server :

```yaml
spring:
  application:
    name: stock-service
  config:
    import: configserver:${CONFIG_SERVER_URL:http://localhost:8888}
```

Au démarrage, il reçoit `application.yml` (Eureka, secret JWT, partagés) et
`stock-service.yml` (port, base, données de démonstration). Les valeurs
sensibles s'écrivent `${VARIABLE:valeur_par_défaut}` : la même configuration
sert en local, sous Docker et en CI, seules les variables d'environnement
changent.

| Technologie | Version | Pourquoi |
|---|---|---|
| Java | 17 | Version imposée, support long terme, records |
| Spring Boot / Spring Cloud | 4.0.8 / 2025.1.3 | Versions actuelles et compatibles entre elles |
| Gateway Server WebMVC | 2025.1 | Même modèle servlet que le reste, pas de programmation réactive en plus |
| JJWT | 0.12.6 | Signature et vérification des jetons |
| PostgreSQL / MongoDB | 16 / 7 | Transactions pour le métier, documents souples pour l'audit |
