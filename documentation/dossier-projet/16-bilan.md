# Bilan et perspectives

## Bilan fonctionnel

| Objectif | Atteint | Preuve |
|---|---|---|
| O1 Stock réel par emplacement | ✔ | Écran Stock, mise à jour transactionnelle à chaque opération |
| O2 Traçabilité | ✔ | Mouvement créé pour 100 % des opérations ; journal d'audit |
| O3 Anticipation des ruptures | ✔ | Alertes du tableau de bord + raccourci « Commander » |
| O4 Cycle de commande fiable | ✔ | Machine à états, retards signalés |
| O5 Implication des fournisseurs | ✔ | Portail, mise à jour de l'expédition, demandes de réapprovisionnement |
| O6 Sécurité | ✔ | JWT, rôles, IDOR testés ; OWASP Top 10 analysé |

## Bilan technique

- 9 services, 56 points d'accès REST, 17 écrans ;
- 75 tests automatisés et 72 vérifications E2E, **tous réussis** ;
- exécution vérifiée en local, en configuration centralisée et sous Docker
  Compose ;
- configuration externalisée, déploiement conteneurisé, pipeline CI.

## Regard critique

| Point | Analyse |
|---|---|
| Architecture microservices | Formatrice et adaptée au cloisonnement des fournisseurs, mais surdimensionnée pour ce volume : un monolithe modulaire aurait réduit le coût d'exploitation. Je saurais aujourd'hui l'argumenter dans les deux sens. |
| Duplication de la configuration de sécurité | Chaque service répète ~60 lignes ; une bibliothèque interne partagée (« starter » maison) les factoriserait. |
| Cohérence inter-bases | Les références logiques sont vérifiées à l'écriture, pas ensuite : supprimer un fournisseur ne prévient pas order-service. Un bus d'événements (« fournisseur supprimé ») résoudrait ce point. |
| Schéma géré par Hibernate (`ddl-auto: update`) | Pratique en développement, inadapté en production : migrations versionnées (Flyway) à mettre en place. |
| Audit « best-effort » | Des événements peuvent être perdus si audit-service est en panne. |

## Perspectives

1. **Flyway** pour versionner les schémas ; `ddl-auto: validate`.
2. **Signature RS256 / Keycloak** : seul l'émetteur possède la clé privée ;
   jetons de rafraîchissement.
3. **Bus d'événements** (RabbitMQ ou Kafka) pour l'audit et la cohérence
   inter-services (pattern *outbox*).
4. **Résilience** : disjoncteurs Resilience4j (dépendance déjà présente)
   sur les appels Feign, avec repli.
5. **Réception de commande** : la livraison d'une commande génère
   automatiquement une entrée de stock.
6. **Observabilité** : Prometheus, Grafana, traces OpenTelemetry.
7. **Fonctions métier** : code-barres, export CSV/Excel, statistiques de
   consommation et proposition automatique de commande.
8. **Déploiement continu** : publication des images sur un registre et
   déploiement automatisé après validation.

## Bilan personnel

Ce projet m'a fait passer du développement d'une application à la
conception d'un **système** : il ne suffit plus qu'un service fonctionne, il
faut que neuf processus se trouvent, se fassent confiance et se configurent
de façon cohérente. Les difficultés les plus formatrices n'étaient pas
algorithmiques mais **transverses** : sécurité distribuée, migration de
version majeure, différences Windows/Linux, ordre de démarrage.

J'en retiens une méthode : diagnostiquer avant de corriger (lire les
journaux du service *appelé*, isoler l'appel avec Postman), ne déclarer
terminé que ce qui a été exécuté et testé, et documenter chaque décision
pour pouvoir la défendre.
