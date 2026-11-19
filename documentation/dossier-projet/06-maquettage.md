# Maquettage et expérience utilisateur

## Démarche

J'ai conçu l'interface en trois étapes, en validant chacune avant de passer
à la suivante. Tous les fichiers sont dans `documentation/maquettage/` du
dépôt.

| Étape | But | Livrable |
|---|---|---|
| Wireframes | Valider la structure et le contenu de chaque écran, sans style | 8 écrans annotés (`wireframes.html`) |
| Maquettes | Fixer la charte et justifier les choix d'ergonomie | Planche de charte et 4 écrans annotés (`maquettes.html`) |
| Prototype | Tester les parcours en cliquant, selon le rôle | Prototype HTML navigable (`prototype/index.html`) |

Dès les wireframes, j'ai retenu trois principes : une page par grande
fonction, une barre de navigation dont le contenu dépend du rôle, et des
boutons d'écriture visibles seulement pour les rôles qui ont le droit de
les utiliser. Les post-it jaunes des wireframes notent les règles de
gestion qui changent l'affichage.

::: paysage

![Wireframe du tableau de bord : six indicateurs, alertes de stock avec le raccourci « Commander », derniers mouvements](../maquettage/png/wf-02-tableau-de-bord.png)

![Planche de charte : couleurs, typographie, composants et règles, reprise ensuite telle quelle dans la feuille de style](../maquettage/png/mq-01-charte.png)

![Maquette annotée du tableau de bord : chaque repère justifie un choix d'ergonomie](../maquettage/png/mq-02-tableau-de-bord.png)

![Écran réalisé : tableau de bord d'un administrateur](../captures/admin-dashboard.png)

:::

## Charte graphique

| Élément | Choix | Raison |
|---|---|---|
| Structure | Bleu nuit `#0F172A` | Barre latérale sobre, très contrastée |
| Action | Bleu `#2563EB` | Boutons principaux et liens |
| États | Vert (normal), orange (attention), rouge (alerte) | Code couleur connu de tous, toujours doublé d'un texte |
| Police | Police système, chasse fixe pour les références et les quantités | Lisible, chiffres alignés, rien à télécharger |

## Prototype

Le prototype est un fichier HTML autonome qui reprend la charte avec des
données fictives. À la connexion, on choisit `manager`, `admin` ou
`fournisseur` et le menu s'adapte au rôle : le fournisseur arrive sur son
portail et ne voit que ses commandes. Les boutons sont actifs et les
enregistrements sont simulés. Il m'a servi à valider trois parcours avant
de coder : alerte puis commande, produit puis modification, fournisseur
puis expédition.

Le développement a repris sa structure. Les écarts sont des améliorations
décidées en cours de route : confirmation avant chaque suppression, liste
des seuls contacts autorisés dans la messagerie, messages d'erreur venus du
serveur, recherche et filtres réellement fonctionnels, et huit écrans de
plus (mouvements, référentiels, audit, formulaires de modification).

## Accessibilité (RGAA 4.1)

| Critère | Mise en œuvre |
|---|---|
| 3.1 et 3.2 Couleurs | Information jamais portée par la seule couleur ; contrastes calculés, tous au-dessus de 4,5:1 (texte courant 10,35:1) |
| 5.6 et 5.7 Tableaux | En-têtes `<th scope="col">` |
| 7.1 et 7.5 Scripts et messages | Tout fonctionne sans JavaScript ; succès en `role="status"`, erreurs en `role="alert"` |
| 8.3 et 8.6 Page | `lang="fr"`, titre unique par écran |
| 10.7 Focus | Contour orange de 3 px au clavier |
| 11.1 Formulaires | Un `<label>` pour chaque champ |
| 12.7 Navigation | Lien d'évitement « Aller au contenu principal », zones `<main>` et `<nav>` |
| 13.9 Petits écrans | Mise en page adaptée jusqu'à 390 px de large |

C'est une auto-évaluation, pas un audit certifié : il resterait à tester
avec un lecteur d'écran comme NVDA.
