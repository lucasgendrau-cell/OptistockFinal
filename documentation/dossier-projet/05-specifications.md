# Spécifications fonctionnelles

## Acteurs et cas d'utilisation

Quatre rôles, codés comme une énumération `Role` : la liste est fixe et liée
à des règles du code, une table de rôles n'aurait rien apporté. Le manager a
tous les droits de l'employé, l'administrateur tous ceux du manager.

```mermaid
flowchart LR
    E([Employé]) --> E1[Se connecter] & E2[Consulter stock] & E3[Entrée / sortie] & E4[Messagerie]
    M([Manager]) --> M1[Gérer le catalogue] & M2[Transfert / inventaire] & M3[Gérer les commandes] & M4[Demander un réappro]
    A([Administrateur]) --> A1[Gérer les comptes] & A2[Journal d'audit]
    F([Fournisseur]) --> F1[Consulter son portail] & F2[Avancer ses commandes]
    M -. hérite .-> E
    A -. hérite .-> M
```

## User stories principales

| ID | En tant que… je veux… | Critères d'acceptation |
|---|---|---|
| US01 | utilisateur, me connecter | Même message d'erreur pour un identifiant inconnu, un mot de passe faux ou un compte désactivé |
| US02 | employé, enregistrer une sortie | Refusée si la quantité dépasse le stock, avec un message clair ; un mouvement OUT est créé à mon nom |
| US03 | manager, gérer un produit | Référence unique ; suppression refusée si le produit a du stock ou un historique |
| US04 | manager, faire un inventaire | La quantité est remplacée et l'écart est tracé |
| US05 | manager, voir les produits sous le seuil | Liste triée, bouton « Commander » qui prépare la commande |
| US06 | manager, passer une commande | Produit vérifié par stock-service, fournisseur déduit du produit |
| US07 | manager, modifier ou annuler une commande | Seulement au statut COMMANDEE, sinon refus (409) |
| US08 | fournisseur, voir mes commandes | Les données d'un autre fournisseur sont refusées (403), même en changeant l'URL |
| US09 | utilisateur, écrire à un collègue | Seuls les destinataires autorisés pour mon rôle sont proposés |
| US10 | administrateur, gérer les comptes | Un compte fournisseur doit être lié à un fournisseur ; je ne peux pas me supprimer |

## Règles de gestion

| Code | Règle |
|---|---|
| RG01 | Un produit a une catégorie et un fournisseur ; sa référence est unique. |
| RG02 | Le stock est tenu par couple (produit, emplacement) et ne devient jamais négatif. |
| RG03 | Toute opération de stock crée un mouvement (IN, OUT, TRANSFER, ADJUSTMENT) avec auteur, date et motif ; un mouvement ne se modifie pas. |
| RG04 | Un produit est en alerte quand son stock total est inférieur à son seuil. |
| RG05 | Une commande passe par COMMANDEE, EXPEDIEE, EN_LIVRAISON puis LIVREE, sans saut ni retour. Elle ne se modifie qu'au statut COMMANDEE. |
| RG06 | Le fournisseur d'une commande est celui du produit. |
| RG07 | Un fournisseur n'accède qu'aux données de son identifiant fournisseur, lu dans son jeton. |
| RG08 | Messagerie : employé vers manager ; manager vers employé, fournisseur, admin ; admin vers manager, fournisseur ; fournisseur vers manager, admin. |
| RG09 | Un administrateur ne peut ni supprimer ni désactiver son propre compte. |
| RG10 | Un élément de référentiel encore utilisé ne peut pas être supprimé. |

## Matrice des droits

| Fonction | Employé | Manager | Admin | Fournisseur |
|----------------------------------------------|:-------:|:-------:|:-------:|:-----------:|
| Tableau de bord, catalogue, stock, mouvements | ✔ | ✔ | ✔ | - |
| Entrée et sortie de stock | ✔ | ✔ | ✔ | - |
| Transfert, inventaire, CRUD des référentiels | - | ✔ | ✔ | - |
| Toutes les commandes (création, modification, annulation) | - | ✔ | ✔ | - |
| Ses commandes et l'avancement du statut | - | ✔ | ✔ | ✔ |
| Portail fournisseur | lecture | ✔ | ✔ | le sien |
| Gestion des comptes, journal d'audit | - | - | ✔ | - |

## Cycle de vie d'une commande

```mermaid
stateDiagram-v2
    direction LR
    [*] --> COMMANDEE : création (manager)
    COMMANDEE --> EXPEDIEE : expédition
    EXPEDIEE --> EN_LIVRAISON
    EN_LIVRAISON --> LIVREE
    COMMANDEE --> [*] : annulation
    LIVREE --> [*]
```

Toute autre transition, par exemple EXPEDIEE vers LIVREE, est refusée avec
le code 409 et le message « Transition refusée : EXPEDIEE -> LIVREE ».
