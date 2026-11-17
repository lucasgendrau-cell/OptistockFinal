# Annexes

## Annexe A — Référence complète de l'API REST

Toutes les routes sont accessibles par le gateway `http://localhost:8222`. Sauf la connexion, chaque appel exige l'en-tête `Authorization: Bearer <JWT>`. Tableau généré automatiquement à partir des annotations des contrôleurs.


### auth-service

| Méthode | Route | Description | Rôles autorisés |
|---|---|---|---|
| `POST` | `/api/auth/login` | Connexion, renvoie le JWT | public |
| `GET` | `/api/auth/users` | Liste | ADMIN |
| `POST` | `/api/auth/users` | Création | ADMIN |
| `GET` | `/api/auth/users/by-supplier/{supplierId}` | Compte lié à un fournisseur | authentifié |
| `GET` | `/api/auth/users/directory` | Annuaire des comptes actifs (username, rôle) | authentifié |
| `GET` | `/api/auth/users/id/{id}` | Détail | ADMIN |
| `PUT` | `/api/auth/users/{id}` | Modification | ADMIN |
| `DELETE` | `/api/auth/users/{id}` | Suppression | ADMIN |
| `PUT` | `/api/auth/users/{id}/enabled` | Activer / désactiver | ADMIN |
| `GET` | `/api/auth/users/{username}` | Résumé d'un compte | authentifié |

### stock-service

| Méthode | Route | Description | Rôles autorisés |
|---|---|---|---|
| `GET` | `/api/categories` | Liste | EMPLOYE, MANAGER, ADMIN |
| `POST` | `/api/categories` | Création | MANAGER, ADMIN |
| `GET` | `/api/categories/{id}` | Détail | EMPLOYE, MANAGER, ADMIN |
| `PUT` | `/api/categories/{id}` | Modification | MANAGER, ADMIN |
| `DELETE` | `/api/categories/{id}` | Suppression | MANAGER, ADMIN |
| `GET` | `/api/locations` | Liste | EMPLOYE, MANAGER, ADMIN |
| `POST` | `/api/locations` | Création | MANAGER, ADMIN |
| `GET` | `/api/locations/{id}` | Détail | EMPLOYE, MANAGER, ADMIN |
| `PUT` | `/api/locations/{id}` | Modification | MANAGER, ADMIN |
| `DELETE` | `/api/locations/{id}` | Suppression | MANAGER, ADMIN |
| `GET` | `/api/movements` | Liste | EMPLOYE, MANAGER, ADMIN |
| `GET` | `/api/movements/{productId}` | Mouvements d'un produit | EMPLOYE, MANAGER, ADMIN |
| `GET` | `/api/products` | Liste des produits | EMPLOYE, MANAGER, ADMIN |
| `POST` | `/api/products` | Création | MANAGER, ADMIN |
| `GET` | `/api/products/{id}` | Détail produit | EMPLOYE, MANAGER, ADMIN |
| `PUT` | `/api/products/{id}` | Modification | MANAGER, ADMIN |
| `DELETE` | `/api/products/{id}` | Suppression | MANAGER, ADMIN |
| `GET` | `/api/stocks` | État complet du stock | EMPLOYE, MANAGER, ADMIN |
| `POST` | `/api/stocks/adjustments` | Inventaire (correction) | MANAGER, ADMIN |
| `POST` | `/api/stocks/entries` | Entrée de stock | EMPLOYE, MANAGER, ADMIN |
| `POST` | `/api/stocks/exits` | Sortie de stock (contrôle de disponibilité) | EMPLOYE, MANAGER, ADMIN |
| `POST` | `/api/stocks/transfers` | Transfert entre emplacements | MANAGER, ADMIN |
| `GET` | `/api/stocks/{productId}` | Stock d'un produit par emplacement | EMPLOYE, MANAGER, ADMIN |
| `GET` | `/api/suppliers` | Liste | EMPLOYE, MANAGER, ADMIN |
| `POST` | `/api/suppliers` | Création | MANAGER, ADMIN |
| `GET` | `/api/suppliers/{id}` | Détail | EMPLOYE, MANAGER, ADMIN |
| `PUT` | `/api/suppliers/{id}` | Modification | MANAGER, ADMIN |
| `DELETE` | `/api/suppliers/{id}` | Suppression | MANAGER, ADMIN |
| `GET` | `/api/suppliers/{id}/movements` | Mouvements d'un fournisseur (IDOR contrôlé) | EMPLOYE, MANAGER, ADMIN, FOURNISSEUR |
| `GET` | `/api/suppliers/{id}/products` | Produits d'un fournisseur (IDOR contrôlé) | EMPLOYE, MANAGER, ADMIN, FOURNISSEUR |
| `POST` | `/api/suppliers/{id}/restock-request` | Demande de réappro (message au fournisseur) | MANAGER, ADMIN |

### order-service

| Méthode | Route | Description | Rôles autorisés |
|---|---|---|---|
| `GET` | `/api/orders` | Liste | MANAGER, ADMIN |
| `POST` | `/api/orders` | Création | MANAGER, ADMIN |
| `GET` | `/api/orders/supplier/{supplierId}` | Commandes d'un fournisseur | MANAGER, ADMIN, FOURNISSEUR |
| `GET` | `/api/orders/{id}` | Détail | MANAGER, ADMIN, FOURNISSEUR |
| `PUT` | `/api/orders/{id}` | Modification | MANAGER, ADMIN |
| `DELETE` | `/api/orders/{id}` | Annulation (COMMANDEE seulement) | MANAGER, ADMIN |
| `PUT` | `/api/orders/{id}/status` | Étape suivante du cycle | MANAGER, ADMIN, FOURNISSEUR |

### messaging-service

| Méthode | Route | Description | Rôles autorisés |
|---|---|---|---|
| `POST` | `/api/messages` | Envoyer un message | authentifié |
| `GET` | `/api/messages/contacts` | Destinataires autorisés | authentifié |
| `GET` | `/api/messages/conversations` | Mes conversations (non-lus) | authentifié |
| `GET` | `/api/messages/conversations/{id}` | Messages d'une conversation (marque lus) | authentifié |

### audit-service

| Méthode | Route | Description | Rôles autorisés |
|---|---|---|---|
| `GET` | `/api/audit` | Liste | ADMIN |
| `POST` | `/api/audit` | Enregistrer un événement | authentifié |
| `GET` | `/api/audit/entity/{entity}/{entityId}` | Événements d'une entité | ADMIN |
| `GET` | `/api/audit/user/{username}` | Événements d'un utilisateur | ADMIN |

**Total : 56 routes.** Les règles par donnée (fournisseur limité à ses propres données, lecture d'une conversation réservée à ses participants) s'ajoutent aux rôles.

### Format des erreurs

```json
{
  "timestamp": "2026-11-17T19:16:46.079Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Stock insuffisant pour VM8-042 : disponible 160, demande 999"
}
```

### Exemple : connexion puis appel

```bash
TOKEN=$(curl -s -X POST http://localhost:8222/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"manager","password":"manager123"}' | jq -r .token)

curl http://localhost:8222/api/products -H "Authorization: Bearer $TOKEN"
```

## Annexe B — Schéma physique complet (PostgreSQL)

Extrait de la base réelle par `pg_dump --schema-only`.

```sql
-- Schema PHYSIQUE reel (pg_dump --schema-only) genere par Hibernate a partir
-- des entites JPA. Reference pour le MPD ; en production il serait gere par Flyway.

-- ===================== auth_db =====================
CREATE TABLE app_user (
    id bigint NOT NULL,
    email character varying(255) NOT NULL,
    enabled boolean NOT NULL,
    fournisseur_ref_id bigint,
    password character varying(255) NOT NULL,
    role character varying(255) NOT NULL,
    username character varying(255) NOT NULL,
    CONSTRAINT app_user_role_check CHECK (((role)::text = ANY ((ARRAY['EMPLOYE'::character varying, 'MANAGER'::character varying, 'ADMIN'::character varying, 'FOURNISSEUR'::character varying])::text[])))
);
ALTER TABLE app_user ADD CONSTRAINT app_user_pkey PRIMARY KEY (id);
ALTER TABLE app_user ADD CONSTRAINT uk1j9d9a06i600gd43uu3km82jw UNIQUE (email);
ALTER TABLE app_user ADD CONSTRAINT uk3k4cplvh82srueuttfkwnylq0 UNIQUE (username);

-- ===================== stock_db =====================
CREATE TABLE category (
    id bigint NOT NULL,
    name character varying(255) NOT NULL
);
CREATE TABLE location (
    id bigint NOT NULL,
    description character varying(255),
    name character varying(255) NOT NULL
);
CREATE TABLE movement (
    id bigint NOT NULL,
    movement_date timestamp(6) without time zone NOT NULL,
    quantity integer NOT NULL,
    reason character varying(255),
    type character varying(255) NOT NULL,
    username character varying(255) NOT NULL,
    product_id bigint NOT NULL,
    CONSTRAINT movement_type_check CHECK (((type)::text = ANY ((ARRAY['IN'::character varying, 'OUT'::character varying, 'TRANSFER'::character varying, 'ADJUSTMENT'::character varying])::text[])))
);
CREATE TABLE product (
    id bigint NOT NULL,
    description character varying(255),
    minimum_quantity integer NOT NULL,
    name character varying(255) NOT NULL,
    price numeric(38,2) NOT NULL,
    reference character varying(255) NOT NULL,
    category_id bigint NOT NULL,
    supplier_id bigint NOT NULL
);
CREATE TABLE stock (
    id bigint NOT NULL,
    quantity integer NOT NULL,
    location_id bigint NOT NULL,
    product_id bigint NOT NULL
);
CREATE TABLE supplier (
    id bigint NOT NULL,
    address character varying(255),
    email character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    phone character varying(255)
);
ALTER TABLE category ADD CONSTRAINT category_pkey PRIMARY KEY (id);
ALTER TABLE location ADD CONSTRAINT location_pkey PRIMARY KEY (id);
ALTER TABLE movement ADD CONSTRAINT movement_pkey PRIMARY KEY (id);
ALTER TABLE product ADD CONSTRAINT product_pkey PRIMARY KEY (id);
ALTER TABLE stock ADD CONSTRAINT stock_pkey PRIMARY KEY (id);
ALTER TABLE supplier ADD CONSTRAINT supplier_pkey PRIMARY KEY (id);
ALTER TABLE category ADD CONSTRAINT uk46ccwnsi9409t36lurvtyljak UNIQUE (name);
ALTER TABLE stock ADD CONSTRAINT uk5tiya6qp7m6ipwtof6ijnjtqw UNIQUE (product_id, location_id);
ALTER TABLE product ADD CONSTRAINT uk8e1qnovtpadb8tkvvco48qox1 UNIQUE (reference);
ALTER TABLE supplier ADD CONSTRAINT ukg7qiwwu4vpciysmeeyme9gg1d UNIQUE (email);
ALTER TABLE product ADD CONSTRAINT fk1mtsbur82frn64de7balymq9s FOREIGN KEY (category_id) REFERENCES category(id);
ALTER TABLE product ADD CONSTRAINT fk2kxvbr72tmtscjvyp9yqb12by FOREIGN KEY (supplier_id) REFERENCES supplier(id);
ALTER TABLE movement ADD CONSTRAINT fk3s6v0sledslv28calvywr9m2o FOREIGN KEY (product_id) REFERENCES product(id);
ALTER TABLE stock ADD CONSTRAINT fk6t3m0kaf6fubuus331gf7xmn8 FOREIGN KEY (location_id) REFERENCES location(id);
ALTER TABLE stock ADD CONSTRAINT fkjghkvw2snnsr5gpct0of7xfcf FOREIGN KEY (product_id) REFERENCES product(id);

-- ===================== order_db =====================
CREATE TABLE purchase_order (
    id bigint NOT NULL,
    actual_delivery_date timestamp(6) without time zone,
    expected_delivery_date date,
    order_date timestamp(6) without time zone NOT NULL,
    product_id bigint NOT NULL,
    quantity integer NOT NULL,
    shipped_date timestamp(6) without time zone,
    status character varying(255) NOT NULL,
    supplier_id bigint NOT NULL,
    CONSTRAINT purchase_order_status_check CHECK (((status)::text = ANY ((ARRAY['COMMANDEE'::character varying, 'EXPEDIEE'::character varying, 'EN_LIVRAISON'::character varying, 'LIVREE'::character varying])::text[])))
);
ALTER TABLE purchase_order ADD CONSTRAINT purchase_order_pkey PRIMARY KEY (id);

-- ===================== messaging_db =====================
CREATE TABLE conversation (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    user1_username character varying(255) NOT NULL,
    user2_username character varying(255) NOT NULL
);
CREATE TABLE message (
    id bigint NOT NULL,
    content character varying(2000) NOT NULL,
    read boolean NOT NULL,
    sender_username character varying(255) NOT NULL,
    sent_at timestamp(6) without time zone NOT NULL,
    conversation_id bigint NOT NULL
);
ALTER TABLE conversation ADD CONSTRAINT conversation_pkey PRIMARY KEY (id);
ALTER TABLE message ADD CONSTRAINT message_pkey PRIMARY KEY (id);
ALTER TABLE conversation ADD CONSTRAINT uknjlp1q8uy2ceee6hh2up59spo UNIQUE (user1_username, user2_username);
ALTER TABLE message ADD CONSTRAINT fk6yskk3hxw5sklwgi25y6d5u1l FOREIGN KEY (conversation_id) REFERENCES conversation(id);
```

## Annexe C — Arborescence du dépôt

```
OptistockFinal/
├── config-server/        Spring Cloud Config (Git SSH ou profil native)
├── discovery/            Eureka
├── gateway/              API Gateway (WebMVC) + validation JWT
├── auth-service/         comptes, JWT
├── stock-service/        catalogue, stock, mouvements, portail fournisseur
├── order-service/        commandes fournisseurs
├── messaging-service/    messagerie interne
├── audit-service/        journal d'audit (MongoDB)
├── web-app/              interface Thymeleaf
├── config-repo/          contenu du dépôt OptiStockConfig
├── infra/postgres/       script de création des bases, schéma de référence
├── e2e-tests/            parcours Playwright (72 vérifications), captures
├── documentation/        dossier de projet, présentation, guides
├── .github/workflows/    pipeline CI
├── docker-compose.yml    pile complète (11 conteneurs)
└── .env.example         variables à renseigner
```

Chaque service suit la même organisation : `controller/`, `service/`, `repository/`, `model/`, `dto/`, `exception/`, `security/`, `client/` (Feign), `config/`.

## Annexe D — Configuration centralisée (extrait)

```yaml
# =====================================================================
# Configuration PARTAGEE par tous les services clients du config-server.
# Chaque service recoit : application.yml (ce fichier) + <son-nom>.yml
# (le fichier specifique l'emporte en cas de doublon).
#
# Les ${VARIABLE:defaut} sont resolus COTE SERVICE au demarrage : la valeur
# par defaut sert en local (IntelliJ), la variable d'environnement la
# remplace en Docker/CI/production sans modifier ce depot.
# =====================================================================

eureka:
  client:
    service-url:
      defaultZone: ${EUREKA_URL:http://localhost:8761/eureka/}
    # Rafraichissement rapide du registre local (defaut 30 s) : un service qui
    # vient de demarrer est joignable en quelques secondes.
    registry-fetch-interval-seconds: 5
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10

spring:
  cloud:
    loadbalancer:
      cache:
        # Cache des instances cote client (defaut 35 s) : reduit pour eviter des
        # "503 No servers available" juste apres le demarrage d'un service.
        ttl: 5s

optistock:
  jwt:
    # Cle HS256 (32 octets, base64) : UNE SEULE valeur pour tout le systeme
    # (auth-service signe, tous les autres verifient). En production : ne
    # jamais laisser la valeur par defaut, fournir JWT_SECRET.
    secret: ${JWT_SECRET:SqxhZYK9bK/8g2U4GKXuxmyqnRPkQmXmxPDfx1k9p7A=}
    expiration-minutes: 60

management:
  endpoints:
    web:
      exposure:
        include: health, info

# ---- stock-service.yml ----
# Configuration specifique de stock-service (complete application.yml).
server:
  port: 8082

spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/stock_db
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:Pasword@12}
  jpa:
    hibernate:
      # "update" pour le developpement. En production : Flyway/Liquibase +
      # ddl-auto: validate (le schema ne doit jamais evoluer "tout seul").
      ddl-auto: update
    open-in-view: false

optistock:
  seed:
    # Catalogue de demonstration insere si la base est vide : false en production.
    demo-data: ${DEMO_DATA:true}
```

## Annexe E — Glossaire

| Terme | Définition |
|---|---|
| API | Interface de programmation ; ici, ensemble des routes HTTP/JSON exposées par les services. |
| BCrypt | Algorithme de hachage de mots de passe, lent et salé, résistant à la force brute. |
| Config Server | Service Spring Cloud qui fournit la configuration aux autres services au démarrage. |
| CSRF | Cross-Site Request Forgery : un site tiers déclenche une action avec la session de la victime. |
| DTO | Data Transfer Object : objet d'échange, distinct de l'entité stockée. |
| E2E | End-to-end : test d'un parcours complet à travers toutes les couches. |
| Eureka | Annuaire de services : chaque instance s'y enregistre, les clients y résolvent les noms. |
| Feign (OpenFeign) | Client HTTP déclaratif : une interface Java annotée devient un appel REST. |
| Gateway | Point d'entrée unique de l'API, qui route les requêtes vers les services. |
| IDOR | Insecure Direct Object Reference : accès aux données d'autrui en modifiant un identifiant. |
| JPA / Hibernate | Norme et implémentation du mapping objet-relationnel Java. |
| JWT | JSON Web Token : jeton signé contenant l'identité et le rôle de l'utilisateur. |
| Merise | Méthode française d'analyse et de conception (MCD, MLD, MPD). |
| Microservice | Application découpée en services autonomes, chacun avec sa base, communiquant par le réseau. |
| Resource server | Service qui protège ses routes en validant un jeton d'accès. |
| RGAA | Référentiel général d'amélioration de l'accessibilité (déclinaison française des WCAG). |
| Thymeleaf | Moteur de gabarits HTML côté serveur intégré à Spring MVC. |
| Transaction | Ensemble d'opérations exécutées entièrement ou pas du tout. |
