# Résumé du projet

## Résumé

OptiStock est une application web de gestion et de pilotage des stocks conçue
pour une PME industrielle d'une cinquantaine de salariés. Avant le projet,
l'entreprise suivait ses stocks dans des tableurs partagés : ruptures
découvertes trop tard, commandes fournisseurs suivies par courriel, aucune
traçabilité de qui avait sorti quoi.

L'application permet à quatre profils d'utilisateurs — employé de magasin,
responsable (manager), administrateur et fournisseur externe — de travailler
sur un référentiel unique. Les employés enregistrent les entrées et sorties
de stock, chaque opération créant un mouvement horodaté et non modifiable.
Les responsables gèrent le catalogue, transfèrent du stock entre
emplacements, réalisent les inventaires et passent les commandes
fournisseurs, dont le cycle de vie (commandée, expédiée, en livraison, livrée)
est contrôlé par une machine à états. Le tableau de bord signale les produits
passés sous leur seuil minimum et propose de les commander en un clic. Les
fournisseurs disposent d'un portail cloisonné où ils ne voient que leurs
produits et leurs commandes. Une messagerie interne relie les acteurs selon
des règles de contact par rôle, et un journal d'audit conserve les actions
sensibles.

Techniquement, OptiStock repose sur une architecture **microservices** :
neuf projets Spring Boot 4 en Java 17 — un serveur de configuration
centralisée, un annuaire Eureka, une passerelle API et cinq services métier,
plus une application web Thymeleaf. Les données sont réparties dans quatre
bases PostgreSQL et une base MongoDB. La sécurité s'appuie sur des jetons JWT
signés, validés à la passerelle puis par chaque service, sur des contrôles de
rôles au niveau des méthodes et sur une protection contre l'accès aux données
d'autrui (IDOR). L'ensemble est conteneurisé avec Docker, testé par 75 tests
automatisés et un parcours fonctionnel de 72 vérifications dans un vrai
navigateur, et intégré par un pipeline GitHub Actions.

## Summary

OptiStock is a web application for managing and monitoring stock levels,
designed for an industrial SME of about fifty employees. Before the project,
the company tracked its inventory in shared spreadsheets: stock-outs were
discovered too late, supplier orders were followed up by e-mail, and nobody
could tell who had taken what out of the warehouse.

The application lets four user profiles — warehouse employee, manager,
administrator and external supplier — work on a single source of truth.
Employees record stock receipts and issues, and every operation creates a
time-stamped, immutable movement. Managers maintain the product catalogue,
transfer stock between locations, run inventory counts and place supplier
orders, whose life cycle (ordered, shipped, in delivery, delivered) is
enforced by a state machine. The dashboard highlights products that have
fallen below their minimum level and lets the manager reorder them in one
click. Suppliers get an isolated portal where they can only see their own
products and orders. An internal messaging module connects users according
to role-based contact rules, and an audit log keeps track of sensitive
actions.

From a technical standpoint, OptiStock is built on a **microservice
architecture**: nine Spring Boot 4 projects written in Java 17 — a
centralised configuration server, a Eureka service registry, an API gateway
and five business services, plus a Thymeleaf web front end. Data is split
across four PostgreSQL databases and one MongoDB database. Security relies on
signed JWT tokens, checked by the gateway and again by every service,
method-level role checks and protection against insecure direct object
references (IDOR). The whole system is containerised with Docker, covered by
75 automated tests and a 72-check end-to-end scenario run in a real browser,
and integrated through a GitHub Actions pipeline.

## Chiffres clés

| Indicateur | Valeur |
|---|---|
| Modules Maven indépendants | 9 |
| Points d'accès REST (API) | 56 |
| Écrans de l'application web | 17 |
| Bases de données | 4 PostgreSQL + 1 MongoDB |
| Tables relationnelles | 10 |
| Tests automatisés JUnit (dont 9 de contexte Spring) | 75 |
| Vérifications fonctionnelles E2E (Playwright) | 72 |
| Rôles applicatifs | 4 |
