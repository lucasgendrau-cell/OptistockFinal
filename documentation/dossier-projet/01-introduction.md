# Introduction

## Objet du dossier

Ce dossier présente OptiStock, le projet que j'ai réalisé pour le titre
professionnel Concepteur Développeur d'Applications (niveau 6, RNCP 37873).
Il suit le projet dans l'ordre où je l'ai mené : le besoin, la conception,
la réalisation, la sécurité, les tests, le déploiement, puis le retour
d'expérience. Pour chaque choix j'explique pourquoi je l'ai fait, et pour
chaque problème réel rencontré, sa cause et la façon dont je l'ai résolu.

OptiStock est une application web de pilotage des stocks pour une PME
industrielle : catalogue de pièces, stock par emplacement, historique des
mouvements, commandes fournisseurs, portail réservé aux fournisseurs,
messagerie interne et journal d'audit.

> L'entreprise décrite au chapitre 3 est un cas d'étude construit pour le
> projet. Les données visibles sur les captures sont des données de
> démonstration.

| | |
|---|---|
| Candidat | Lucas Giacobazzi Gendrau |
| Organisme de formation | La Plateforme |
| Session | 2026 |
| Code source | GitHub : `lucasgendrau-cell/OptistockFinal` |

## Compétences du référentiel

| Activité type | Compétence | Où je la mets en œuvre | Chap. |
|---|---|---|---|
| **AT1** Développer une application sécurisée | C1 Installer et configurer son environnement | IntelliJ, JDK 17, Maven Wrapper, PostgreSQL, MongoDB, Docker, Git, Postman | 4, 13 |
| | C2 Développer des interfaces utilisateur | 17 écrans Thymeleaf, CSS et JavaScript natifs, accessibilité | 6, 10 |
| | C3 Développer des composants métier | Mouvements de stock transactionnels, cycle de vie des commandes, matrice de contacts | 9 |
| | C4 Contribuer à la gestion d'un projet | Itérations, Kanban, MoSCoW, Git, suivi des risques | 4 |
| **AT2** Concevoir une application organisée en couches | C5 Analyser les besoins et maquetter | Cahier des charges, user stories, wireframes, maquettes, prototype | 3, 5, 6 |
| | C6 Définir l'architecture logicielle | 9 microservices, gateway, Eureka, config-server, Feign, couches | 7 |
| | C7 Concevoir une base de données relationnelle | Merise (MCD, MLD, MPD), 4 bases PostgreSQL | 8 |
| | C8 Développer l'accès aux données SQL et NoSQL | Spring Data JPA, Spring Data MongoDB | 8, 9 |
| **AT3** Préparer le déploiement | C9 Préparer et exécuter les plans de tests | 75 tests JUnit, 72 vérifications Playwright, jeux d'essai | 12 |
| | C10 Préparer et documenter le déploiement | Dockerfiles, Docker Compose, configuration centralisée | 13 |
| | C11 Contribuer à la mise en production (DevOps) | Pipeline GitHub Actions | 13 |
