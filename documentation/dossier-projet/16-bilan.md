# Bilan et perspectives

## Ce qui est atteint

Les six objectifs du cahier des charges sont atteints : stock par
emplacement mis à jour à chaque opération, mouvements tracés, alertes de
seuil avec commande en un clic, cycle de commande contrôlé, portail
fournisseur, droits par rôle testés. L'application compte 9 services,
56 routes et 17 écrans ; elle passe ses 75 tests et ses 72 vérifications dans
le navigateur, en local comme sous Docker Compose.

## Regard critique

| Point | Mon analyse |
|---|---|
| Microservices | Formateur et utile pour isoler le fournisseur, mais trop lourd pour ce volume ; un monolithe modulaire aurait coûté moins cher à exploiter |
| Sécurité répétée dans chaque service | Une bibliothèque interne partagée éviterait la duplication |
| Cohérence entre bases | Vérifiée à l'écriture seulement : supprimer un fournisseur ne prévient pas order-service |
| Schéma géré par Hibernate | Pratique en développement, à remplacer par Flyway en production |
| Audit envoyé sans garantie | Un événement peut se perdre si audit-service est en panne |

## Suites possibles

1. Flyway pour versionner les schémas, avec `ddl-auto: validate`.
2. Signature RS256 ou Keycloak, avec des jetons de rafraîchissement.
3. Une file de messages (RabbitMQ ou Kafka) pour l'audit et la cohérence entre services.
4. La livraison d'une commande qui crée automatiquement l'entrée de stock.
5. Supervision avec Prometheus et Grafana.

## Bilan personnel

Ce projet m'a fait passer du développement d'une application à la
conception d'un système. Il ne suffit plus qu'un service marche : il faut
que neuf processus se trouvent, se fassent confiance et partagent la même
configuration. Les difficultés les plus formatrices n'étaient pas
algorithmiques mais transverses : la sécurité entre services, une montée de
version majeure, les différences entre Windows et Linux, l'ordre de
démarrage. J'en garde une méthode : chercher la cause avant de corriger, ne
dire « terminé » que pour ce qui a été exécuté, et noter chaque décision
pour pouvoir l'expliquer.
