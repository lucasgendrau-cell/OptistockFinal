# Gestion de projet

## Méthode

Le projet a été conduit seul, selon une démarche **agile inspirée de Scrum
et de Kanban** adaptée à un développeur unique :

- un backlog de user stories priorisées (méthode MoSCoW) ;
- des itérations courtes (une à deux semaines), chacune livrant un
  incrément utilisable et démontrable ;
- un tableau Kanban (À faire / En cours / En test / Terminé) ;
- une revue en fin d'itération : démonstration, puis liste claire de ce
  qui est terminé, testé, ou seulement écrit ;
- une rétrospective courte qui a, par exemple, conduit à adopter la règle
  « aucune fonctionnalité n'est terminée tant qu'elle n'a pas été exécutée
  de bout en bout ».

Le principe directeur a été d'auditer avant de construire : la première
itération a consisté à analyser le squelette initial des neuf modules
(générés par Spring Initializr) pour repérer ce qui manquait réellement
(annotations `@EnableEurekaServer`/`@EnableConfigServer` absentes, aucune
sécurité, dépendances JPA manquantes, champ d'état mal placé dans `Product`).

## Priorisation MoSCoW

| Priorité | User stories |
|---|---|
| **Must** (indispensable) | Connexion par rôle · CRUD produits et référentiels · entrées/sorties avec contrôle de stock · historique des mouvements · sécurité JWT et droits |
| **Should** (important) | Commandes fournisseurs et cycle de vie · tableau de bord et alertes · gestion des comptes par l'administrateur · transferts et inventaires |
| **Could** (souhaitable) | Portail fournisseur · messagerie interne · journal d'audit consultable · demandes de réapprovisionnement |
| **Won't** (pas dans cette version) | Code-barres · multi-sites · application mobile · prévision de la demande |

## Planning des itérations

::: paysage
```mermaid
%%{init: {'gantt': {'barHeight': 26, 'fontSize': 15, 'sectionFontSize': 15, 'leftPadding': 230, 'barGap': 6}}}%%
gantt
    title Itérations du projet OptiStock
    dateFormat  YYYY-MM-DD
    axisFormat  %d/%m
    section Cadrage
    Cahier des charges, maquettes, Merise      :a1, 2026-06-01, 10d
    Audit du squelette, environnement          :a2, after a1, 4d
    section Fondations
    Config Server, Eureka, Gateway             :b1, after a2, 6d
    Authentification JWT, comptes              :b2, after b1, 7d
    section Métier
    Catalogue et stock                         :c1, after b2, 10d
    Commandes et Feign                         :c2, after c1, 7d
    Messagerie et audit                        :c3, after c2, 6d
    section Interface
    Web-app Thymeleaf                          :d1, after c3, 10d
    Portail fournisseur, administration        :d2, after d1, 6d
    section Qualité et livraison
    Tests unitaires, sécurité, E2E             :e1, after d2, 7d
    Docker, CI, configuration centralisée      :e2, after e1, 5d
    Recette, corrections, documentation        :e3, after e2, 10d
```
:::

## Outils

| Besoin | Outil | Usage |
|---|---|---|
| Développement | IntelliJ IDEA | Lancement des 9 services en parallèle, débogage |
| Langage / build | JDK 17, Maven Wrapper | Build reproductible sans Maven installé |
| Versionnement | Git, GitHub | Branches de fonctionnalité, historique, CI |
| Bases de données | PostgreSQL 16 + pgAdmin, MongoDB 7 + Compass | Développement et vérification des données |
| API | Postman | Tests manuels des 56 points d'accès |
| Conteneurs | Docker, Docker Compose | Environnement complet reproductible |
| Intégration continue | GitHub Actions | Build, tests, images, E2E |
| Qualité | SonarCloud (préparé) | Analyse statique, dette technique |
| Modélisation | Mermaid, draw.io | Diagrammes UML et Merise |
| Tests navigateur | Playwright | Parcours fonctionnel automatisé |

## Gestion des versions

- Branche principale stable ; développement sur des branches dédiées ;
- messages de commit explicites décrivant le pourquoi de la modification ;
- un commit par lot cohérent (par exemple : « Configuration centralisée,
  Docker Compose et CI vérifiés ») ;
- fins de ligne CRLF conservées pour les fichiers sources (projet développé
  sous Windows), bit exécutable explicitement positionné sur les `mvnw`
  pour l'intégration continue sous Linux (voir chapitre 14).

## Gestion des risques

| Risque | Probabilité | Impact | Mesure |
|---|---|---|---|
| Complexité de l'architecture microservices pour un développeur seul | Forte | Fort | Socle commun répliqué (sécurité, gestion d'erreurs), ordre de démarrage documenté, Docker Compose |
| Versions très récentes (Spring Boot 4, Spring Cloud 2025.1) peu documentées | Forte | Moyen | Veille sur les notes de version officielles (en anglais), tests systématiques |
| Incohérence entre bases (pas de clé étrangère inter-services) | Moyenne | Fort | Vérification par appel Feign avant écriture, références logiques documentées |
| Fuite de données entre fournisseurs | Faible | Très fort | Identifiant fournisseur tiré du JWT, jamais du paramètre ; tests dédiés |
| Perte de travail | Faible | Fort | Commits et poussées réguliers sur GitHub |
| Dérive du périmètre | Moyenne | Moyen | MoSCoW, liste « Won't » explicite |
