# Conception de la base de données

## Démarche et découpage

J'ai suivi la méthode Merise : dictionnaire de données, modèle conceptuel
(MCD), modèle logique (MLD), puis modèle physique (MPD). L'architecture
impose une base par service. Le modèle est donc découpé en quatre bases
PostgreSQL et une base MongoDB, et les liens entre bases sont des
références logiques, sans clé étrangère.

| Base | Service | Tables ou collection |
|---|---|---|
| `auth_db` | auth-service | `app_user` |
| `stock_db` | stock-service | `category`, `supplier`, `location`, `product`, `stock`, `movement` |
| `order_db` | order-service | `purchase_order` |
| `messaging_db` | messaging-service | `conversation`, `message` |
| `audit_db` (MongoDB) | audit-service | `audit_logs` |

Extrait du dictionnaire de données :

| Donnée | Type | Contrainte |
|---|---|---|
| reference (produit) | texte | obligatoire, unique |
| price (produit) | décimal (38,2) | obligatoire, positif ou nul |
| minimum_quantity (produit) | entier | seuil d'alerte, positif ou nul |
| quantity (stock) | entier | jamais négatif |
| type (mouvement) | énumération IN, OUT, TRANSFER, ADJUSTMENT | obligatoire |
| status (commande) | énumération COMMANDEE, EXPEDIEE, EN_LIVRAISON, LIVREE | obligatoire |
| password (utilisateur) | empreinte BCrypt | jamais renvoyée par l'API |

## MCD de stock_db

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

Un produit appartient à une seule catégorie et vient d'un seul fournisseur.
Un produit peut être stocké dans plusieurs emplacements et un emplacement
contient plusieurs produits : l'association STOCKER porte la quantité. Un
mouvement concerne un seul produit.

Les autres bases sont simples : `app_user` (identifiant et email uniques,
rôle, référence logique au fournisseur), `purchase_order` (statut, dates,
références logiques au produit et au fournisseur), `conversation` et
`message` (un message appartient à une conversation, une conversation relie
deux utilisateurs).

## MLD

- `category` (**id**, name UNIQUE)
- `supplier` (**id**, name, email UNIQUE, phone, address)
- `location` (**id**, name, description)
- `product` (**id**, reference UNIQUE, name, description, price, minimum_quantity, #category_id, #supplier_id)
- `stock` (**id**, quantity, version, #product_id, #location_id), UNIQUE (product_id, location_id)
- `movement` (**id**, type, quantity, movement_date, reason, username, #product_id)
- `app_user` (**id**, username UNIQUE, email UNIQUE, password, enabled, role, fournisseur_ref_id)
- `purchase_order` (**id**, status, quantity, order_date, shipped_date, expected_delivery_date, actual_delivery_date, product_id, supplier_id)
- `conversation` (**id**, user1_username, user2_username, created_at), UNIQUE (user1_username, user2_username)
- `message` (**id**, content, sent_at, read, sender_username, #conversation_id)

L'association STOCKER devient la table `stock`. Je lui ai donné une clé
technique `id` plutôt qu'une clé composée, avec une contrainte d'unicité sur
le couple (produit, emplacement) : la règle est la même et le mapping JPA
est plus simple.

## MPD

Le schéma est généré par Hibernate à partir des entités, puis extrait de la
base réelle avec `pg_dump --schema-only` (fichier complet :
`infra/postgres/schema-reference.sql`). Extrait :

```sql
CREATE TABLE stock (
    id bigint NOT NULL,
    quantity integer NOT NULL,
    version bigint DEFAULT 0 NOT NULL,       -- verrouillage optimiste
    location_id bigint NOT NULL,
    product_id bigint NOT NULL
);
CREATE TABLE movement (
    id bigint NOT NULL,
    movement_date timestamp(6) NOT NULL,
    quantity integer NOT NULL,
    reason character varying(255),
    type character varying(255) NOT NULL,
    username character varying(255) NOT NULL,
    product_id bigint NOT NULL,
    CONSTRAINT movement_type_check CHECK (type IN ('IN','OUT','TRANSFER','ADJUSTMENT'))
);
ALTER TABLE stock ADD CONSTRAINT uk_stock UNIQUE (product_id, location_id);
ALTER TABLE stock ADD CONSTRAINT fk_stock_product FOREIGN KEY (product_id) REFERENCES product(id);
```

| Choix | Raison |
|---|---|
| Tables `app_user` et `purchase_order` | `USER` et `ORDER` sont des mots réservés SQL : la table `order` faisait échouer le démarrage |
| Énumérations en texte (`EnumType.STRING`) | Lisible en base, et ajouter une valeur ne décale pas les anciennes |
| `numeric(38,2)` pour le prix | Pas d'erreur d'arrondi sur des montants |
| Clés étrangères à l'intérieur d'une base | La base refuse la suppression d'un élément utilisé ; l'API la traduit en message clair (409) |

## Accès aux données

Les repositories Spring Data sont des interfaces ; la requête est déduite du
nom de la méthode et toujours paramétrée, ce qui exclut l'injection SQL :

```java
public interface MovementRepository extends JpaRepository<Movement, Long> {
    // Mouvement -> Produit -> Fournisseur : utilisé par le portail fournisseur
    List<Movement> findByProduct_Supplier_IdOrderByMovementDateDesc(Long supplierId);
}
```

Les opérations qui touchent plusieurs lignes sont annotées
`@Transactional` : un transfert débite la source, crédite la destination et
crée le mouvement en une seule transaction.

## MongoDB pour l'audit

L'audit s'écrit uniquement en ajout, son contenu varie selon l'action et son
volume grossit : une base documentaire convient mieux qu'une table.

```json
{ "timestamp": "2026-11-17T19:11:24Z", "username": "admin", "role": "ADMIN",
  "action": "STATUS_CHANGE", "entity": "ORDER", "entityId": "1",
  "details": { "status": "EXPEDIEE" }, "success": true }
```

L'API d'audit n'a aucune route de modification ni de suppression : le
journal est immuable par conception.
