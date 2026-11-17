# Guide utilisateur — OptiStock

## Se connecter
Ouvrir l'application (http://localhost:8080 en démonstration), saisir son
identifiant et son mot de passe. La session dure une heure ; au-delà,
l'application demande de se reconnecter. **Déconnexion** : en bas de la
barre latérale.

## Employé
| Je veux… | Où | Comment |
|---|---|---|
| Voir les alertes et l'activité | Tableau de bord | Produits sous le seuil, derniers mouvements |
| Trouver un produit | Produits | Recherche par référence ou nom, filtre par catégorie ; colonne « Stock » |
| Enregistrer une réception | Stock > Entrée de stock | Produit, emplacement, quantité, motif |
| Enregistrer une consommation | Stock > Sortie de stock | Refusée si la quantité dépasse le stock de l'emplacement |
| Retrouver qui a fait quoi | Mouvements | Filtre par produit et par type |
| Contacter un responsable | Messagerie | « Nouveau message », destinataire dans la liste |

## Manager (en plus)
| Je veux… | Où | Comment |
|---|---|---|
| Créer / modifier / supprimer un produit | Produits | « Ajouter un produit », boutons Modifier / Supprimer (refusé si le produit a du stock ou un historique) |
| Gérer catégories, fournisseurs, emplacements | Référentiels | Ajouter, Modifier, Supprimer |
| Déplacer du stock | Stock > Transfert | Emplacements source et destination différents |
| Corriger après comptage | Stock > Inventaire | Saisir la quantité comptée : l'écart est tracé |
| Commander | Commandes, ou bouton « Commander » d'une alerte | Le fournisseur est déterminé automatiquement |
| Suivre / corriger une commande | Commandes | « Marquer expédiée… », Modifier / Annuler tant qu'elle est « Commandée » |
| Relancer un fournisseur | Portail fournisseurs > fournisseur > « Demander un réapprovisionnement » | Le message arrive dans sa messagerie |

## Administrateur (en plus)
| Je veux… | Où |
|---|---|
| Créer un compte (et lier un compte Fournisseur à son fournisseur) | Administration > Comptes |
| Modifier un rôle, un email, réinitialiser un mot de passe | Comptes > Modifier |
| Désactiver / supprimer un compte | Comptes (impossible sur son propre compte) |
| Contrôler les actions sensibles | Administration > Journal d'audit |

## Fournisseur
| Je veux… | Où |
|---|---|
| Voir mes produits et leurs mouvements | Mon portail |
| Suivre mes commandes et signaler l'expédition | Commandes > « Marquer expédiée », puis « en livraison », « livrée » |
| Échanger avec mon client | Messagerie (managers et administrateurs) |

## Messages d'erreur fréquents
| Message | Signification |
|---|---|
| Stock insuffisant pour … | La sortie dépasse le stock de cet emplacement |
| Suppression impossible : cet élément est encore utilisé | Des produits, stocks ou mouvements y font référence |
| Cette valeur existe déjà | Référence, nom de catégorie ou email déjà utilisé |
| Transition refusée | Les étapes d'une commande ne se sautent pas |
| Le stock vient d'être modifié par un autre utilisateur | Opération simultanée : recommencer |
| Votre session a expiré | Se reconnecter |
