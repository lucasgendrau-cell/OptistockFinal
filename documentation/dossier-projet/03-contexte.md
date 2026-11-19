# Contexte et cahier des charges

## Le client et son problème

Le client est une PME de mécanique de précision d'une cinquantaine de
salariés en Nouvelle-Aquitaine : un atelier, un magasin principal, une zone
de réception et un stock au pied des machines. Elle gère quelques centaines
de références (visserie, roulements, courroies, joints) achetées à une
vingtaine de fournisseurs.

| Constat | Conséquence |
|---|---|
| Pas de seuil d'alerte | Les ruptures se découvrent quand la production s'arrête |
| Sorties notées sur papier puis ressaisies | Erreurs de quantité, écarts d'inventaire inexpliqués |
| Plusieurs versions du tableur | Personne n'a le chiffre juste |
| Commandes suivies par courriel | Retards découverts trop tard, relances téléphoniques |
| Échanges éclatés (courriel, téléphone, post-it) | Information perdue entre l'atelier, les achats et les fournisseurs |

## Objectifs

| N° | Objectif | Comment on le vérifie |
|---|---|---|
| O1 | Connaître le stock réel par emplacement | Mis à jour à chaque opération |
| O2 | Tracer chaque mouvement | Auteur, date et motif sur 100 % des opérations |
| O3 | Anticiper les ruptures | Alerte sous le seuil minimum |
| O4 | Fiabiliser les commandes | Statut visible, retards signalés |
| O5 | Impliquer les fournisseurs | Ils signalent eux-mêmes l'expédition |
| O6 | Sécuriser l'accès | Droits par rôle, aucun fournisseur ne voit les données d'un autre |

## Périmètre et exigences

Dans le périmètre : comptes et rôles, référentiels (produits, catégories,
fournisseurs, emplacements), entrées, sorties, transferts et inventaires,
historique, tableau de bord, commandes, portail fournisseur, messagerie,
journal d'audit. Hors périmètre pour cette version : facturation,
code-barres, multi-sites, application mobile.

| Exigence | Ce qui est attendu |
|---|---|
| Sécurité | Connexion obligatoire, mots de passe hachés, droits vérifiés par le serveur, protection CSRF |
| Intégrité | Un stock ne devient jamais négatif ; un mouvement ne se modifie pas |
| Disponibilité | Une panne de la messagerie ou de l'audit ne bloque pas le stock |
| Ergonomie et accessibilité | Interface en français, messages d'erreur clairs, critères essentiels du RGAA |
| Maintenabilité | Code en couches, tests automatisés, configuration externalisée |
| Déploiement | Reproductible avec Docker |

Contraintes imposées : Java 17, Spring Boot, Maven, PostgreSQL, MongoDB pour
l'audit, Thymeleaf avec HTML, CSS et JavaScript sans framework, Spring Cloud,
JWT, Docker et GitHub Actions. Les rôles sont une énumération. Le RGPD
impose de limiter les données personnelles (identifiant, courriel
professionnel).
