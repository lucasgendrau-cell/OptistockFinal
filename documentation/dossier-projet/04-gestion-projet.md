# Gestion de projet

## Méthode

J'ai travaillé seul, avec une méthode agile adaptée : un backlog de user
stories priorisées avec MoSCoW, des itérations d'une à deux semaines qui
livrent chacune quelque chose de démontrable, un tableau Kanban (à faire,
en cours, en test, terminé) et une courte rétrospective à la fin de chaque
itération. Une de ces rétrospectives a fixé la règle que j'ai gardée
jusqu'au bout : une fonctionnalité n'est terminée que lorsqu'elle a été
exécutée et testée de bout en bout, pas seulement écrite.

J'ai commencé par auditer le squelette des neuf modules généré avec Spring
Initializr. Il manquait l'essentiel : aucune sécurité, les annotations
`@EnableEurekaServer` et `@EnableConfigServer` absentes, des dépendances JPA
oubliées.

| Priorité MoSCoW | Contenu |
|---|---|
| **Must** (indispensable) | Connexion par rôle, CRUD produits et référentiels, entrées et sorties contrôlées, historique, sécurité JWT |
| **Should** (important) | Commandes et leur cycle de vie, tableau de bord, gestion des comptes, transferts, inventaires |
| **Could** (souhaitable) | Portail fournisseur, messagerie, journal d'audit consultable |
| **Won't** (pas cette version) | Code-barres, multi-sites, application mobile |

## Itérations

| Itération | Contenu | Livrable |
|---|---|---|
| 1. Cadrage | Cahier des charges, wireframes, maquettes, Merise | Dossier de conception |
| 2. Fondations | Config-server, Eureka, gateway, authentification JWT | Connexion de bout en bout |
| 3. Métier | Catalogue, stock, mouvements, commandes (Feign) | API complète testée avec Postman |
| 4. Échanges | Messagerie, audit MongoDB, portail fournisseur | Services secondaires |
| 5. Interface | Web-app Thymeleaf, administration | Application utilisable |
| 6. Qualité | Tests unitaires, sécurité, Playwright | 75 tests et 72 vérifications au vert |
| 7. Livraison | Docker, CI, configuration centralisée, recette | Pile lancée par une commande |

## Outils et versions

| Besoin | Outil |
|---|---|
| Développement | IntelliJ IDEA, JDK 17, Maven Wrapper (un par module) |
| Versions | Git et GitHub, branches de travail, messages de commit qui expliquent le pourquoi |
| Données | PostgreSQL 16 avec pgAdmin, MongoDB 7 avec Compass |
| API | Postman |
| Conteneurs et CI | Docker, Docker Compose, GitHub Actions |
| Tests navigateur | Playwright |

## Risques

| Risque | Mesure prise |
|---|---|
| Architecture distribuée lourde pour un développeur seul | Même socle dans chaque service, ordre de démarrage documenté, Docker Compose |
| Versions très récentes (Spring Boot 4) peu documentées | Lecture du guide de migration officiel, tests systématiques |
| Incohérence entre bases séparées | Vérification par appel Feign avant chaque écriture |
| Fuite de données entre fournisseurs | Identifiant fournisseur tiré du jeton signé, tests dédiés |
| Dérive du périmètre | Liste « Won't » explicite |
