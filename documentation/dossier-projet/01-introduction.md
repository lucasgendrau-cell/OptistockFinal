# Introduction

## Objet du document

Ce dossier présente le projet **OptiStock**, réalisé dans le cadre du titre
professionnel **Concepteur Développeur d'Applications** (CDA, niveau 6,
RNCP 37873). Il retrace l'ensemble de la démarche : analyse du besoin,
conception, architecture, réalisation, sécurisation, tests, déploiement et
retour d'expérience. Chaque choix y est justifié, chaque difficulté réelle
rencontrée est décrite avec sa cause et sa solution.

Le projet est une application web de **pilotage des stocks** destinée à une
PME industrielle : catalogue de pièces, stock par emplacement, traçabilité des
mouvements, commandes fournisseurs, portail fournisseur cloisonné, messagerie
interne et journal d'audit.

> **Cas d'étude.** L'entreprise cliente décrite au chapitre 3 est un cas
> d'étude construit pour le projet, représentatif des PME industrielles de la
> région Nouvelle-Aquitaine. Les données présentes dans les captures sont des
> données de démonstration.

## Présentation du candidat

| | |
|---|---|
| Candidat | *[Prénom NOM — à compléter]* |
| Formation | Titre professionnel Concepteur Développeur d'Applications |
| Organisme | *[Centre de formation — à compléter]*, Nouvelle-Aquitaine |
| Période du projet | *[dates — à compléter]* |
| Dépôt du code | GitHub — `lucasgendrau-cell/OptistockFinal` |

## Compétences du référentiel couvertes

Le référentiel CDA est organisé en trois activités types et onze compétences.
Le tableau ci-dessous indique, pour chacune, où elle est démontrée dans le
projet et dans ce dossier.

| Activité type | Compétence | Mise en œuvre dans OptiStock | Chapitre |
|---|---|---|---|
| **AT1** Développer une application sécurisée | C1 — Installer et configurer son environnement de travail | IntelliJ IDEA, JDK 17, Maven Wrapper ×9, PostgreSQL, MongoDB, Docker, Git/GitHub, Postman | 4, 13 |
| | C2 — Développer des interfaces utilisateur | 17 écrans Thymeleaf, CSS maison, JavaScript progressif, accessibilité RGAA | 6, 10 |
| | C3 — Développer des composants métier | Services Spring : mouvements de stock transactionnels, machine à états des commandes, matrice de contacts, gestion des comptes | 9 |
| | C4 — Contribuer à la gestion d'un projet informatique | Découpage en itérations, tableau Kanban, gestion des versions Git, suivi des risques | 4 |
| **AT2** Concevoir et développer une application sécurisée organisée en couches | C5 — Analyser les besoins et maquetter une application | Cahier des charges, cas d'utilisation, user stories, wireframes, maquettes, prototype | 3, 5, 6 |
| | C6 — Définir l'architecture logicielle | Architecture microservices (9 modules), API Gateway, Eureka, Config Server, OpenFeign, couches controller/service/repository | 7 |
| | C7 — Concevoir et mettre en place une base de données relationnelle | Méthode Merise (MCD, MLD, MPD) pour 4 bases PostgreSQL, contraintes d'intégrité | 8 |
| | C8 — Développer des composants d'accès aux données SQL et NoSQL | Spring Data JPA (requêtes dérivées, transactions), Spring Data MongoDB pour l'audit | 8, 9 |
| **AT3** Préparer le déploiement d'une application sécurisée | C9 — Préparer et exécuter les plans de tests | 75 tests JUnit/Mockito, tests de sécurité `@WebMvcTest`, 72 vérifications E2E Playwright, jeu d'essai | 12 |
| | C10 — Préparer et documenter le déploiement | Dockerfiles multi-étapes, Docker Compose, configuration centralisée, procédures écrites | 13 |
| | C11 — Contribuer à la mise en production dans une démarche DevOps | Pipeline GitHub Actions (build, tests, images, E2E, analyse SonarCloud) | 13 |

## Organisation du dossier

1. **Introduction** — objet, compétences couvertes.
2. **Résumé du projet** — en français et en anglais.
3. **Contexte et cahier des charges** — l'entreprise, le besoin, les contraintes.
4. **Gestion de projet** — méthode, planning, outils, risques.
5. **Spécifications fonctionnelles** — acteurs, cas d'utilisation, règles de gestion.
6. **Maquettage et expérience utilisateur** — du wireframe à l'écran final.
7. **Architecture logicielle** — choix, justification, composants.
8. **Conception de la base de données** — Merise, SQL et NoSQL.
9. **Développement back-end** — composants métier commentés.
10. **Développement front-end** — interfaces, sécurité côté navigateur.
11. **Sécurité** — analyse de risques et mesures, référentiel OWASP.
12. **Tests** — stratégie, jeux d'essai, résultats.
13. **Déploiement et DevOps** — conteneurs, configuration, intégration continue.
14. **Difficultés rencontrées** — causes racines et solutions.
15. **Veille technologique et sécurité** — dont une recherche anglophone.
16. **Bilan et perspectives.**
17. **Annexes** — API complète, schéma SQL, glossaire.
