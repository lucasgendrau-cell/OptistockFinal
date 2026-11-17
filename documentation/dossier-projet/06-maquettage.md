# Maquettage et expérience utilisateur

## Démarche

La conception de l'interface a suivi trois niveaux de fidélité :

1. **Wireframes** (fil de fer) : zones fonctionnelles en niveaux de gris,
   sans style, pour valider la structure de chaque écran et la navigation
   avec le futur utilisateur (responsable du magasin) ;
2. **Maquettes** : application de la charte (couleurs, typographie,
   composants) sur les écrans validés ;
3. **Prototype** : enchaînement cliquable des écrans principaux (connexion →
   tableau de bord → produits → stock → commandes) pour tester les parcours
   avant le développement.

Le principe retenu est **une page par grande fonction**, avec une barre de
navigation latérale dont le contenu dépend du rôle : un fournisseur ne voit
que « Commandes », « Mon portail » et « Messagerie ».

## Wireframe de référence (tableau de bord)

```mermaid
flowchart TB
  subgraph Ecran["Écran « Tableau de bord » — wireframe"]
    direction TB
    subgraph Nav["Barre latérale (selon le rôle)"]
      N1[Logo] --- N2[Tableau de bord] --- N3[Produits] --- N4[Stock] --- N5[Mouvements] --- N6[Commandes] --- N7[Messagerie] --- N8[Utilisateur + déconnexion]
    end
    subgraph Main["Zone principale"]
      T[Titre + salutation]
      subgraph KPI["Indicateurs"]
        K1[Produits] --- K2[Unités] --- K3[Sous le seuil] --- K4[Mouvements du jour] --- K5[Commandes en cours] --- K6[Non lus]
      end
      subgraph Bas[" "]
        A[Alertes de stock<br/>produit · stock · seuil · bouton Commander] --- M[Derniers mouvements<br/>date · produit · type · qté · auteur]
      end
    end
  end
```

## Charte graphique

| Élément | Choix | Justification |
|---|---|---|
| Couleur de structure | Bleu nuit `#0F172A` | Barre latérale sobre, contraste élevé avec le texte clair |
| Couleur d'action | Bleu `#2563EB` | Boutons principaux, liens |
| Sémantique | Vert `#16A34A` (OK), orange `#F59E0B` (attention), rouge `#DC2626` (alerte) | Code couleur universel des états de stock et de commande |
| Typographie | Police système (`system-ui`) + police à chasse fixe pour les références et quantités | Lisibilité, alignement des chiffres, aucun téléchargement de police |
| Densité | Tableaux compacts | Usage métier : beaucoup de lignes à parcourir |

Les couleurs ne portent **jamais seules** l'information : chaque pastille de
couleur est accompagnée d'un texte (« Entrée », « Sortie », « En retard »…),
conformément au critère RGAA 3.1.

## Écrans réalisés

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
| 8.3 / 8.5 / 8.6 | Langue `lang="fr"`, titre de page unique par écran (« OptiStock — Produits ») |
| 10.7 Focus visible | Contour orange de 3 px sur `:focus-visible` |
| 11.1 / 11.2 Formulaires | Chaque champ a une étiquette `<label>` explicite ; `autocomplete` sur la connexion |
| 12.6 / 12.7 Navigation | Landmarks (`<main>`, `<nav aria-label>`), **lien d'évitement** « Aller au contenu principal » |
| 12.8 Ordre de tabulation | Ordre du DOM respecté, aucun `tabindex` positif |
| 7.5 Messages de statut | Messages de succès `role="status"`, erreurs `role="alert"` (lus par les lecteurs d'écran) |
| 13.9 Contenu consultable | Mise en page fluide jusqu'à 390 px de large |

Cette revue est une **auto-évaluation outillée** et non un audit RGAA
certifié ; la déclaration détaillée figure dans `documentation/RGAA-DECLARATION.md`.
