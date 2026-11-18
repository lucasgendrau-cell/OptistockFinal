# Maquettage et expérience utilisateur

## Démarche

La conception de l'interface a suivi trois niveaux de fidélité croissante,
chacun validé avant de passer au suivant. Tous les livrables sont versionnés
dans `documentation/maquettage/` :

| Étape | Objectif | Livrable | Fichier |
|---|---|---|---|
| 1. Wireframes | Valider la structure de chaque écran et le contenu, sans style : zones, champs, actions, règles d'affichage | 8 écrans annotés en niveaux de gris | `maquettage/wireframes.html` |
| 2. Maquettes | Appliquer la charte (couleurs, typographie, composants) et justifier chaque choix d'ergonomie | Planche de charte + 4 écrans annotés | `maquettage/maquettes.html` |
| 3. Prototype | Tester les parcours en cliquant, selon le rôle, avant de développer | Prototype HTML navigable (données fictives, aucune installation) | `maquettage/prototype/index.html` |

Le principe retenu dès les wireframes : une page par grande fonction, une
barre de navigation latérale dont le contenu dépend du rôle, les actions
d'écriture visibles uniquement pour les rôles autorisés.

## Wireframes

Les wireframes sont volontairement « bruts » (police manuscrite, gris,
croix pour les zones) : ils servent à discuter du contenu et de la
disposition sans se laisser distraire par l'esthétique. Les post-it jaunes
notent les règles de gestion qui conditionnent l'affichage.

::: paysage

![Wireframe : connexion](../maquettage/png/wf-01-connexion.png)

![Wireframe : tableau de bord : six indicateurs, alertes de stock avec raccourci « Commander », derniers mouvements](../maquettage/png/wf-02-tableau-de-bord.png)

![Wireframe : produits : création repliable, recherche, filtre, tableau avec actions](../maquettage/png/wf-03-produits.png)

![Wireframe : stock : quatre opérations et état par emplacement](../maquettage/png/wf-04-stock.png)

![Wireframe : commandes : création, filtre par statut, actions selon le statut](../maquettage/png/wf-05-commandes.png)

![Wireframe : messagerie : conversations, fil, réponse, nouveau message](../maquettage/png/wf-06-messagerie.png)

![Wireframe : portail fournisseur : menu réduit, données cloisonnées](../maquettage/png/wf-07-portail-fournisseur.png)

![Wireframe : administration des comptes](../maquettage/png/wf-08-administration-comptes.png)

:::

## Maquettes

La planche de charte fixe les couleurs, la typographie et les composants
réutilisables ; elle a ensuite été transcrite telle quelle dans la feuille de
style `app.css`. Les maquettes annotées justifient les choix d'ergonomie
écran par écran.

::: paysage

![Planche de charte graphique : couleurs, typographie, composants, règles](../maquettage/png/mq-01-charte.png)

![Maquette annotée : tableau de bord](../maquettage/png/mq-02-tableau-de-bord.png)

![Maquette annotée : produits](../maquettage/png/mq-03-produits.png)

![Maquette annotée : commandes](../maquettage/png/mq-04-commandes.png)

![Maquette annotée : portail fournisseur](../maquettage/png/mq-05-portail-fournisseur.png)

:::

## Prototype

Le prototype est un fichier HTML autonome (`maquettage/prototype/index.html`,
s'ouvre par double-clic) qui reprend la charte et enchaîne les écrans avec
des données fictives :

- la connexion avec `manager`, `admin` ou `fournisseur` adapte le menu et
  les actions au rôle (le fournisseur arrive sur son portail et ne voit que
  ses commandes) ;
- tous les liens de navigation, les boutons « Commander », « Modifier »,
  « Marquer expédiée »… sont actifs ; les enregistrements sont simulés par un
  message de confirmation ;
- il a servi à valider les parcours principaux avant d'écrire le code :
  *alerte → commande*, *produit → modification*, *fournisseur → expédition*.

::: paysage
```mermaid
flowchart LR
    L[Connexion] -->|manager / admin| D[Tableau de bord]
    L -->|fournisseur| PF[Mon portail]
    D -->|Commander| C[Commandes]
    D --> P[Produits] -->|Modifier| PE[Modifier un produit] -->|Enregistrer| P
    D --> S[Stock]
    D --> M[Messagerie]
    D -->|admin| A[Comptes]
    PF --> CF[Mes commandes] -->|Marquer expédiée| CF
```
:::

::: paysage

![Prototype : écran de connexion (choix du rôle)](../maquettage/png/proto-login.png)

![Prototype : commandes vues par le fournisseur : ses commandes seulement, sans création ni annulation](../maquettage/png/proto-fournisseur-commandes.png)

:::

### Du prototype à l'application

Le développement a repris la structure et les composants du prototype. Les
écarts sont des améliorations décidées pendant la réalisation :

| Prototype | Application réalisée | Raison |
|---|---|---|
| 9 écrans (connexion, tableau de bord, produits, modification, stock, commandes, messagerie, portail, comptes) | 17 écrans : ajout de Mouvements, Référentiels, Journal d'audit et des formulaires de modification | Couvrir le CRUD complet et la traçabilité |
| Suppression immédiate | Confirmation avant toute suppression (`data-confirm`) | Éviter les suppressions accidentelles |
| Messagerie : réponse dans le fil seulement | Ajout de « Nouveau message » avec la liste des seuls contacts autorisés | Règle RG11 visible dans l'interface |
| Actions toujours « réussies » | Messages d'erreur renvoyés par le serveur (« Stock insuffisant… », « Transition refusée… ») | Retour clair à l'utilisateur |
| Recherche et filtres décoratifs | Recherche et filtres fonctionnels (produits, mouvements, commandes, audit) | Usage réel avec des centaines de lignes |

## Charte graphique retenue

| Élément | Choix | Justification |
|---|---|---|
| Couleur de structure | Bleu nuit `#0F172A` | Barre latérale sobre, contraste élevé avec le texte clair |
| Couleur d'action | Bleu `#2563EB` | Boutons principaux, liens |
| Sémantique | Vert `#16A34A` (OK), orange `#F59E0B` (attention), rouge `#DC2626` (alerte) | Code couleur universel des états de stock et de commande |
| Typographie | Police système (`system-ui`) + police à chasse fixe pour les références et quantités | Lisibilité, alignement des chiffres, aucun téléchargement de police |
| Densité | Tableaux compacts | Usage métier : beaucoup de lignes à parcourir |

Les couleurs ne portent jamais seules l'information : chaque pastille de
couleur est accompagnée d'un texte (« Entrée », « Sortie », « En retard »…),
conformément au critère RGAA 3.1.

## Écrans réalisés

::: paysage

![Écran de connexion](../captures/login.png)

L'écran de connexion est le seul accessible sans authentification. Le message
d'erreur est volontairement identique pour un identifiant inconnu, un mot de
passe faux ou un compte désactivé (pas d'indice pour un attaquant).

![Tableau de bord d'un administrateur : indicateurs, alertes sous le seuil avec bouton « Commander », derniers mouvements](../captures/admin-dashboard.png)

![Catalogue produits : recherche, filtre par catégorie, stock total coloré selon le seuil, actions de modification et de suppression](../captures/admin-produits.png)

![Écran Stock : entrée, sortie, transfert, inventaire et état par emplacement](../captures/admin-stock.png)

![Historique des mouvements, filtrable par produit et par type](../captures/admin-mouvements.png)

![Référentiels : catégories, fournisseurs (avec accès au portail) et emplacements, CRUD complet](../captures/admin-referentiels.png)

![Formulaire de modification d'un produit](../captures/admin-edition-produit.png)

![Commandes fournisseurs : création (le fournisseur est déduit du produit), avancement du statut, modification et annulation tant que la commande n'est pas expédiée](../captures/admin-commandes.png)

![Messagerie : conversations avec compteur de non-lus, fil de discussion et réponse rapide](../captures/employe-messagerie.png)

![Portail d'un fournisseur vu par un responsable, avec demande de réapprovisionnement](../captures/admin-portail-fournisseur.png)

![Portail du fournisseur connecté : uniquement ses propres produits et mouvements](../captures/fournisseur-portail.png)

![Commandes vues par un fournisseur : seulement les siennes, avec l'action d'avancement du statut](../captures/fournisseur-commandes.png)

![Administration des comptes : création avec fournisseur lié, modification, activation, suppression](../captures/admin-comptes.png)

![Journal d'audit (MongoDB), filtrable par utilisateur et par action](../captures/admin-audit.png)

:::

## Adaptation aux petits écrans

En dessous de 900 pixels de large, la barre latérale devient une barre de
navigation horizontale, les grilles de formulaires passent sur une colonne et
les tableaux larges défilent horizontalement dans leur conteneur.

![Tableau de bord sur un écran de téléphone (390 px)](../captures/mobile-dashboard.png){.mobile}

## Accessibilité (RGAA 4.1)

Mesures mises en œuvre dans les gabarits Thymeleaf et la feuille de style :

| Critère RGAA | Mise en œuvre |
|---|---|
| 1.2 / 1.3 Images | Pastilles décoratives marquées `aria-hidden="true"` |
| 3.1 Information par la couleur | Toujours doublée d'un texte |
| 3.2 Contrastes | Ratios ≥ 4,5:1 pour le texte (ex. texte `#334155` sur blanc : 10,35:1) ; bordures de champs `#64748B` (4,76:1) |
| 5.6 / 5.7 Tableaux | En-têtes `<th scope="col">`, légende masquée `<caption class="sr-only">` |
| 7.1 Scripts | JavaScript non obligatoire : les formulaires fonctionnent sans ; confirmation par `data-confirm` |
| 8.3 / 8.5 / 8.6 | Langue `lang="fr"`, titre de page unique par écran (« OptiStock - Produits ») |
| 10.7 Focus visible | Contour orange de 3 px sur `:focus-visible` |
| 11.1 / 11.2 Formulaires | Chaque champ a une étiquette `<label>` explicite ; `autocomplete` sur la connexion |
| 12.6 / 12.7 Navigation | Landmarks (`<main>`, `<nav aria-label>`), lien d'évitement « Aller au contenu principal » |
| 12.8 Ordre de tabulation | Ordre du DOM respecté, aucun `tabindex` positif |
| 7.5 Messages de statut | Messages de succès `role="status"`, erreurs `role="alert"` (lus par les lecteurs d'écran) |
| 13.9 Contenu consultable | Mise en page fluide jusqu'à 390 px de large |

Cette revue est une auto-évaluation outillée et non un audit RGAA
certifié ; la déclaration détaillée figure dans `documentation/RGAA-DECLARATION.md`.
