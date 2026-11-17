# Spécifications fonctionnelles

## Acteurs

| Acteur | Description | Rôle technique |
|---|---|---|
| Employé de magasin | Réceptionne et distribue les pièces, consulte le stock | `EMPLOYE` |
| Responsable (manager) | Gère le catalogue, les inventaires et les commandes fournisseurs | `MANAGER` |
| Administrateur | Gère les comptes, consulte le journal d'audit, dispose de tous les droits du manager | `ADMIN` |
| Fournisseur | Partenaire externe : consulte ses produits et ses commandes, met à jour l'expédition | `FOURNISSEUR` |

Les rôles sont une **énumération** (`Role`) portée par le compte utilisateur :
la liste est fixe, connue à la compilation et liée à des règles codées ; une
table de rôles n'aurait apporté que de la complexité.

## Diagramme de cas d'utilisation

```mermaid
flowchart LR
    E([Employé])
    M([Manager])
    A([Administrateur])
    F([Fournisseur])
    subgraph OptiStock
      UC1[Se connecter / se déconnecter]
      UC2[Consulter catalogue et stock]
      UC3[Enregistrer entrée / sortie]
      UC4[Consulter les mouvements]
      UC5[Gérer produits et référentiels]
      UC6[Transférer / faire un inventaire]
      UC7[Gérer les commandes fournisseurs]
      UC8[Suivre l'état d'une commande]
      UC9[Demander un réapprovisionnement]
      UC10[Consulter son portail]
      UC11[Échanger des messages]
      UC12[Gérer les comptes]
      UC13[Consulter le journal d'audit]
      UC14[Consulter le tableau de bord]
    end
    E --- UC1 & UC2 & UC3 & UC4 & UC11 & UC14
    M --- UC1 & UC5 & UC6 & UC7 & UC9 & UC11 & UC14
    A --- UC12 & UC13
    F --- UC1 & UC8 & UC10 & UC11
    M -. hérite .-> E
    A -. hérite .-> M
```

Le manager dispose de tous les droits de l'employé ; l'administrateur de tous
ceux du manager, plus la gestion des comptes et l'audit.

## User stories

Chaque story est accompagnée de ses critères d'acceptation, vérifiés par les
tests automatisés (chapitre 12).

| ID | En tant que… | je veux… | afin de… | Critères d'acceptation |
|---|---|---|---|---|
| US01 | utilisateur | me connecter avec identifiant et mot de passe | accéder aux fonctions de mon rôle | Mauvais identifiant ou mot de passe : même message « Identifiant ou mot de passe incorrect » ; compte désactivé refusé ; redirection selon le rôle |
| US02 | employé | enregistrer une entrée de stock | refléter une réception | Quantité > 0 ; stock de l'emplacement augmenté ; mouvement IN créé avec mon nom |
| US03 | employé | enregistrer une sortie | refléter une consommation | Sortie refusée si quantité > stock disponible, avec message explicite ; mouvement OUT créé |
| US04 | manager | créer, modifier, supprimer un produit | tenir le catalogue à jour | Référence unique ; catégorie et fournisseur existants ; suppression refusée si le produit a du stock ou des mouvements |
| US05 | manager | transférer du stock entre emplacements | réorganiser le magasin | Source ≠ destination ; stock source suffisant ; un mouvement TRANSFER |
| US06 | manager | saisir un inventaire | corriger un écart constaté | Quantité remplacée ; écart tracé dans un mouvement ADJUSTMENT |
| US07 | manager | voir les produits sous leur seuil | anticiper les ruptures | Liste triée par quantité ; bouton « Commander » pré-remplissant la commande |
| US08 | manager | passer une commande fournisseur | réapprovisionner | Produit vérifié auprès du service stock ; fournisseur déduit du produit ; statut COMMANDEE |
| US09 | manager | modifier ou annuler une commande | corriger une erreur | Possible uniquement au statut COMMANDEE, sinon refus explicite (409) |
| US10 | fournisseur | voir uniquement mes commandes et produits | suivre mon activité | Accès à un autre fournisseur refusé (403), même en modifiant l'URL |
| US11 | fournisseur | indiquer qu'une commande est expédiée | informer mon client | Seule l'étape suivante est possible ; date d'expédition enregistrée |
| US12 | utilisateur | envoyer un message à un collègue autorisé | me coordonner | Seuls les destinataires autorisés par mon rôle sont proposés ; les autres sont refusés côté serveur |
| US13 | administrateur | créer, modifier, désactiver, supprimer un compte | gérer les accès | Identifiant unique ; un compte fournisseur doit être lié à un fournisseur ; impossible de supprimer ou désactiver son propre compte |
| US14 | administrateur | consulter le journal d'audit | contrôler les actions sensibles | Connexions, créations, modifications, suppressions, changements de statut, opérations de stock |

## Règles de gestion

| Code | Règle |
|---|---|
| RG01 | Un produit appartient à une et une seule catégorie et a un et un seul fournisseur. |
| RG02 | La référence d'un produit est unique ; le nom d'une catégorie est unique ; l'email d'un fournisseur est unique. |
| RG03 | Le stock est tenu **par couple (produit, emplacement)** ; le stock total d'un produit est la somme de ses emplacements. |
| RG04 | Une quantité de stock ne peut jamais devenir négative. |
| RG05 | Toute opération de stock crée un **mouvement** (IN, OUT, TRANSFER, ADJUSTMENT) portant l'auteur, la date et le motif ; un mouvement n'est jamais modifié ni supprimé. |
| RG06 | Un produit est « en alerte » lorsque son stock total est strictement inférieur à son seuil minimum. |
| RG07 | Une commande suit strictement : COMMANDEE → EXPEDIEE → EN_LIVRAISON → LIVREE ; aucun saut ni retour arrière. |
| RG08 | Une commande n'est modifiable ou annulable qu'au statut COMMANDEE. |
| RG09 | Le fournisseur d'une commande est celui du produit commandé. |
| RG10 | Un fournisseur n'accède qu'aux données liées à **son** identifiant fournisseur, lu dans son jeton. |
| RG11 | Matrice de messagerie : Employé → Manager ; Manager → Employé, Fournisseur, Admin ; Admin → Manager, Fournisseur ; Fournisseur → Manager, Admin. |
| RG12 | Une conversation relie exactement deux utilisateurs et est unique pour ce couple. |
| RG13 | Seul un compte au rôle FOURNISSEUR peut — et doit — être lié à un fournisseur. |
| RG14 | Un administrateur ne peut ni supprimer ni désactiver son propre compte. |
| RG15 | Un élément de référentiel encore utilisé ne peut pas être supprimé. |

## Matrice des droits

| Fonction | Employé | Manager | Admin | Fournisseur |
|---|:---:|:---:|:---:|:---:|
| Tableau de bord | ✔ | ✔ | ✔ | — |
| Consulter produits, stock, référentiels | ✔ | ✔ | ✔ | — |
| Entrée / sortie de stock | ✔ | ✔ | ✔ | — |
| Transfert / inventaire | — | ✔ | ✔ | — |
| Créer / modifier / supprimer produits et référentiels | — | ✔ | ✔ | — |
| Historique des mouvements | ✔ | ✔ | ✔ | ses produits |
| Commandes : liste complète, création, modification, annulation | — | ✔ | ✔ | — |
| Commandes : les siennes, avancement du statut | — | ✔ | ✔ | ✔ |
| Portail fournisseur | lecture | ✔ + demande | ✔ + demande | le sien |
| Messagerie | selon RG11 | selon RG11 | selon RG11 | selon RG11 |
| Gestion des comptes | — | — | ✔ | — |
| Journal d'audit | — | — | ✔ | — |

## Cycle de vie d'une commande

```mermaid
stateDiagram-v2
    [*] --> COMMANDEE : création (manager)
    COMMANDEE --> EXPEDIEE : expédition (fournisseur ou manager)\ndate d'expédition enregistrée
    EXPEDIEE --> EN_LIVRAISON
    EN_LIVRAISON --> LIVREE : date de livraison enregistrée
    COMMANDEE --> [*] : annulation (manager)
    LIVREE --> [*]
    note right of COMMANDEE
      seul statut où la commande
      est modifiable / annulable
    end note
```

Toute autre transition (par exemple EXPEDIEE → LIVREE) est refusée avec le
code HTTP **409 Conflict** et le message « Transition refusée : EXPEDIEE → LIVREE ».
