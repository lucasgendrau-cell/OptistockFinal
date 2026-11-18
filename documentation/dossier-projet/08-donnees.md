# Conception de la base de données

## Démarche

La modélisation suit la méthode Merise : dictionnaire de données, puis
**MCD** (modèle conceptuel, indépendant de toute technique), MLD (modèle
logique relationnel) et enfin MPD (modèle physique, le script SQL réel).

L'architecture microservices impose une contrainte forte : **une base par
service** (principe « une base par service », en anglais *database per service*). Le modèle global est donc
découpé en quatre bases PostgreSQL et une base MongoDB, et les liens entre
bases sont des références logiques sans clé étrangère physique.

| Base | Service propriétaire | Tables / collections |
|---|---|---|
| `auth_db` (PostgreSQL) | auth-service | `app_user` |
| `stock_db` (PostgreSQL) | stock-service | `category`, `supplier`, `location`, `product`, `stock`, `movement` |
| `order_db` (PostgreSQL) | order-service | `purchase_order` |
| `messaging_db` (PostgreSQL) | messaging-service | `conversation`, `message` |
| `audit_db` (MongoDB) | audit-service | collection `audit_logs` |

## Dictionnaire de données (extrait)

| Code | Libellé | Type | Taille | Contrainte | Entité |
|---|---|---|---|---|---|
| reference | Référence interne du produit | Alphanumérique | 255 | Obligatoire, unique | Produit |
| name (produit) | Désignation | Alphanumérique | 255 | Obligatoire | Produit |
| price | Prix unitaire HT | Décimal | 38,2 | Obligatoire, ≥ 0 | Produit |
| minimum_quantity | Seuil d'alerte | Entier | - | Obligatoire, ≥ 0 | Produit |
| quantity (stock) | Quantité à un emplacement | Entier | - | Obligatoire, ≥ 0 (RG04) | Stock |
| type | Type de mouvement | Énumération | IN, OUT, TRANSFER, ADJUSTMENT | Obligatoire | Mouvement |
| movement_date | Date et heure du mouvement | Horodatage | - | Obligatoire | Mouvement |
| username | Auteur du mouvement | Alphanumérique | 255 | Obligatoire | Mouvement |
| status | Statut de commande | Énumération | COMMANDEE, EXPEDIEE, EN_LIVRAISON, LIVREE | Obligatoire | Commande |
| email | Adresse de contact | Alphanumérique | 255 | Obligatoire, unique | Utilisateur, Fournisseur |
| password | Empreinte BCrypt du mot de passe | Alphanumérique | 60 utiles | Obligatoire, jamais exposé | Utilisateur |
| role | Rôle applicatif | Énumération | EMPLOYE, MANAGER, ADMIN, FOURNISSEUR | Obligatoire | Utilisateur |
| content | Texte d'un message | Alphanumérique | 2000 | Obligatoire | Message |

## MCD de stock_db (cœur métier)

```mermaid
flowchart LR
    CAT["<b>CATÉGORIE</b><br/>id<br/>nom"]
    FOU["<b>FOURNISSEUR</b><br/>id<br/>nom<br/>email<br/>téléphone<br/>adresse"]
    PRO["<b>PRODUIT</b><br/>id<br/>référence<br/>nom<br/>description<br/>prix<br/>seuil minimum"]
    EMP["<b>EMPLACEMENT</b><br/>id<br/>nom<br/>description"]
    MVT["<b>MOUVEMENT</b><br/>id<br/>type<br/>quantité<br/>date<br/>motif<br/>auteur"]
    APP(("APPARTENIR"))
    FOURNIR(("FOURNIR"))
    STOCKER(("STOCKER<br/>quantité"))
    CONCERNER(("CONCERNER"))
    PRO ---|"1,1"| APP ---|"0,N"| CAT
    PRO ---|"1,1"| FOURNIR ---|"0,N"| FOU
    PRO ---|"0,N"| STOCKER ---|"0,N"| EMP
    MVT ---|"1,1"| CONCERNER ---|"0,N"| PRO
```

Lecture des cardinalités :

- un produit appartient à une et une seule catégorie (1,1) ; une
  catégorie regroupe zéro à plusieurs produits (0,N) ;
- un produit est fourni par un et un seul fournisseur (1,1) ; un
  fournisseur fournit zéro à plusieurs produits (0,N) ;
- un produit est stocké dans zéro à plusieurs emplacements, un
  emplacement stocke zéro à plusieurs produits : association porteuse de la
  donnée quantité (0,N des deux côtés) ;
- un mouvement concerne un et un seul produit ; un produit a zéro à
  plusieurs mouvements.

## MCD des autres bases

```mermaid
flowchart LR
    subgraph auth_db
      U["<b>UTILISATEUR</b><br/>id<br/>identifiant<br/>email<br/>mot de passe<br/>actif<br/>rôle<br/>réf. fournisseur (logique)"]
    end
    subgraph order_db
      C["<b>COMMANDE</b><br/>id<br/>statut<br/>quantité<br/>date commande<br/>date expédition<br/>livraison prévue<br/>livraison réelle<br/>réf. produit (logique)<br/>réf. fournisseur (logique)"]
    end
    subgraph messaging_db
      CO["<b>CONVERSATION</b><br/>id<br/>participant 1<br/>participant 2<br/>date création"]
      ME["<b>MESSAGE</b><br/>id<br/>contenu<br/>date envoi<br/>lu<br/>expéditeur"]
      CONT(("CONTENIR"))
      ME ---|"1,1"| CONT ---|"0,N"| CO
    end
    auth_db ~~~ order_db ~~~ messaging_db
```

## MLD (notation relationnelle)

Clés primaires soulignées dans le texte par `PK`, clés étrangères par `#`.

**stock_db**

- `category` (id PK, name UNIQUE)
- `supplier` (id PK, name, email UNIQUE, phone, address)
- `location` (id PK, name, description)
- `product` (id PK, reference UNIQUE, name, description, price, minimum_quantity, #category_id, #supplier_id)
- `stock` (id PK, quantity, #product_id, #location_id), avec une contrainte UNIQUE (product_id, location_id)
- `movement` (id PK, type, quantity, movement_date, reason, username, #product_id)

**auth_db** : `app_user` (id PK, username UNIQUE, email UNIQUE, password, enabled, role, fournisseur_ref_id)

**order_db** : `purchase_order` (id PK, status, quantity, order_date, shipped_date, expected_delivery_date, actual_delivery_date, product_id, supplier_id)

**messaging_db**

- `conversation` (id PK, user1_username, user2_username, created_at), avec une contrainte UNIQUE (user1_username, user2_username)
- `message` (id PK, content, sent_at, read, sender_username, #conversation_id)

L'association STOCKER (N,N porteuse de données) devient la table `stock` ;
on lui a donné une clé technique `id` plutôt qu'une clé composée, avec une
**contrainte d'unicité** sur le couple (produit, emplacement) qui garantit la
même règle tout en simplifiant le mapping JPA.

```mermaid
erDiagram
    CATEGORY ||--o{ PRODUCT : "category_id"
    SUPPLIER ||--o{ PRODUCT : "supplier_id"
    PRODUCT ||--o{ STOCK : "product_id"
    LOCATION ||--o{ STOCK : "location_id"
    PRODUCT ||--o{ MOVEMENT : "product_id"
    CATEGORY { bigint id PK
      varchar name UK }
    SUPPLIER { bigint id PK
      varchar name
      varchar email UK
      varchar phone
      varchar address }
    LOCATION { bigint id PK
      varchar name
      varchar description }
    PRODUCT { bigint id PK
      varchar reference UK
      varchar name
      numeric price
      int minimum_quantity
      bigint category_id FK
      bigint supplier_id FK }
    STOCK { bigint id PK
      int quantity
      bigint product_id FK
      bigint location_id FK }
    MOVEMENT { bigint id PK
      varchar type
      int quantity
      timestamp movement_date
      varchar reason
      varchar username
      bigint product_id FK }
```

## MPD : script physique

Le schéma physique est généré par Hibernate à partir des entités JPA, puis
extrait de la base réelle par `pg_dump --schema-only` (fichier complet :
`infra/postgres/schema-reference.sql`). Extrait de `stock_db` :

```sql
CREATE TABLE product (
    id bigint NOT NULL,                       -- identité générée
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
CREATE TABLE movement (
    id bigint NOT NULL,
    movement_date timestamp(6) without time zone NOT NULL,
    quantity integer NOT NULL,
    reason character varying(255),
    type character varying(255) NOT NULL,
    username character varying(255) NOT NULL,
    product_id bigint NOT NULL,
    CONSTRAINT movement_type_check CHECK (type IN ('IN','OUT','TRANSFER','ADJUSTMENT'))
);
ALTER TABLE product ADD CONSTRAINT uk_product_reference UNIQUE (reference);
ALTER TABLE stock   ADD CONSTRAINT uk_stock_product_location UNIQUE (product_id, location_id);
ALTER TABLE product ADD CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category(id);
ALTER TABLE product ADD CONSTRAINT fk_product_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id);
ALTER TABLE stock   ADD CONSTRAINT fk_stock_product    FOREIGN KEY (product_id)  REFERENCES product(id);
ALTER TABLE stock   ADD CONSTRAINT fk_stock_location   FOREIGN KEY (location_id) REFERENCES location(id);
ALTER TABLE movement ADD CONSTRAINT fk_movement_product FOREIGN KEY (product_id) REFERENCES product(id);
```

Les noms de contraintes ci-dessus ont été rendus lisibles pour le dossier ;
Hibernate génère des noms techniques (`fk…` suivis d'un hachage). La
contrainte `CHECK` sur le type de mouvement provient du mapping
`@Enumerated(EnumType.STRING)` : la base refuse toute valeur hors de
l'énumération, même en cas d'écriture SQL directe.

### Choix physiques notables

| Choix | Raison |
|---|---|
| Table `app_user` et non `user` | `USER` est un mot réservé SQL/PostgreSQL |
| Table `purchase_order` et non `order` | `ORDER` est réservé (`ORDER BY`) : sans `@Table`, la création de la table échouait (bug réel, chapitre 14) |
| Énumérations stockées en texte (`EnumType.STRING`) | Lisible en base et robuste à l'ajout d'une valeur (contrairement à l'ordinal) |
| `numeric(38,2)` pour le prix | Pas d'erreur d'arrondi des flottants pour des montants |
| Clés `bigint` en identité | Génération par la base, jamais imposée par le client (`setId(null)` à la création) |
| Clés étrangères physiques **dans** une base | Intégrité garantie par le SGBD ; la suppression d'un élément utilisé est refusée puis traduite en 409 lisible |

## Accès aux données SQL : Spring Data JPA

Les repositories sont des interfaces ; Spring Data génère l'implémentation
à partir du nom des méthodes :

```java
public interface MovementRepository extends JpaRepository<Movement, Long> {
    List<Movement> findByProductIdOrderByMovementDateDesc(Long productId);
    // Traverse Movement -> Product -> Supplier : mouvements d'un fournisseur (portail)
    List<Movement> findByProduct_Supplier_IdOrderByMovementDateDesc(Long supplierId);
    List<Movement> findAllByOrderByMovementDateDesc();
}

public interface MessageRepository extends JpaRepository<Message, Long> {
    long countByConversationIdAndReadFalseAndSenderUsernameNot(Long conversationId, String username);
}
```

Les requêtes générées sont paramétrées (requêtes préparées JDBC) : aucune
concaténation de chaînes, donc pas d'injection SQL possible par ces
méthodes.

Les opérations qui modifient plusieurs lignes sont transactionnelles
(`@Transactional`) : un transfert débite l'emplacement source, crédite la
destination et crée le mouvement dans une seule transaction : en cas
d'erreur, tout est annulé.

## Base NoSQL : le journal d'audit (MongoDB)

L'audit a des caractéristiques qui justifient une base documentaire :

- **écriture en ajout seul**, jamais de mise à jour ni de suppression ;
- **structure variable** : le champ `details` diffère selon l'action
  (référence d'un produit, nouveau statut d'une commande, quantité…) ;
- **volume croissant** et lecture surtout par filtre (utilisateur, entité).

Exemple de document réel :

```json
{
  "_id": "6afc9db1394c0e0323510d9e",
  "timestamp": "2026-11-17T19:11:24.010Z",
  "username": "admin",
  "role": "ADMIN",
  "action": "STATUS_CHANGE",
  "entity": "ORDER",
  "entityId": "1",
  "details": { "status": "EXPEDIEE" },
  "success": true
}
```

```java
@Document(collection = "audit_logs")
public class AuditLog { @Id private String id; private Instant timestamp;
    private String username; private String role; private String action;
    private String entity; private String entityId;
    private Map<String, Object> details; private boolean success; }

public interface AuditLogRepository extends MongoRepository<AuditLog, String> {
    List<AuditLog> findByUsernameOrderByTimestampDesc(String username);
    List<AuditLog> findByEntityAndEntityIdOrderByTimestampDesc(String entity, String entityId);
}
```

L'API d'audit n'expose aucune route de modification ni de suppression :
l'immuabilité est garantie par conception.
