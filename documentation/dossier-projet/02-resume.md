# Résumé du projet

## Résumé

OptiStock est une application web de gestion et de pilotage des stocks conçue
pour une PME industrielle d'une cinquantaine de salariés. Avant le projet,
l'entreprise suivait ses stocks dans des tableurs partagés : ruptures
découvertes trop tard, commandes fournisseurs suivies par courriel, aucune
traçabilité de qui avait sorti quoi.

L'application permet à quatre profils d'utilisateurs (employé de magasin,
responsable, administrateur et fournisseur externe) de travailler sur un
référentiel unique. Les employés enregistrent les entrées et sorties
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

Techniquement, OptiStock repose sur une architecture microservices :
neuf projets Spring Boot 4 en Java 17 : un serveur de configuration
centralisée, un annuaire Eureka, une passerelle API et cinq services métier,
plus une application web Thymeleaf. Les données sont réparties dans quatre
bases PostgreSQL et une base MongoDB. La sécurité s'appuie sur des jetons JWT
signés, validés à la passerelle puis par chaque service, sur des contrôles de
rôles au niveau des méthodes et sur une protection contre l'accès aux données
d'autrui (IDOR). L'ensemble est conteneurisé avec Docker, testé par 75 tests
automatisés et un parcours fonctionnel de 72 vérifications dans un vrai
navigateur, et intégré par un pipeline GitHub Actions.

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
