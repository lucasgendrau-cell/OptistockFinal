# Difficultés rencontrées et solutions

Ce chapitre rassemble les problèmes réels rencontrés. Pour chacun : le
symptôme observé, la démarche de diagnostic, la cause racine et la solution.
C'est sans doute la partie du projet où l'apprentissage a été le plus fort.

## 1. « Toutes les pages renvoient vers la connexion »

- **Symptôme** : après connexion, les pages Stock, Référentiels et
  Commandes renvoyaient vers l'écran de connexion alors que le cookie était
  valide.
- **Diagnostic** : la web-app transformait *toute* réponse 401 d'un
  service en redirection vers `/login`. En appelant l'API directement avec
  Postman et en lisant les journaux du gateway, trois causes distinctes sont
  apparues derrière ce même symptôme.
- **Causes racines** :
  1. la route `/api/locations/**` n'existait pas dans le gateway ;
  2. les erreurs du gateway étaient renvoyées vers la page `/error`, elle-même
     protégée : une erreur 503 devenait donc… une 401 ;
  3. auth-service n'était pas configuré en *resource server* : il ne savait
     pas valider un jeton et répondait 401 à toute route protégée.
- **Solutions** : route ajoutée ; `/error` ouvert dans toutes les chaînes de
  sécurité ; auth-service doté d'un `JwtDecoder` ; la web-app distingue
  désormais 401 (session expirée, cookie supprimé, message), 403, 404 et 5xx
  et **journalise** l'URL en erreur.
- **Leçon** : un mécanisme de gestion d'erreur trop « gentil » masque les
  bugs. Une erreur doit être visible pour le développeur.

## 2. La page Commandes ne fonctionnait jamais

- **Symptôme** : impossible de créer ou de lister des commandes.
- **Diagnostic** : journal d'order-service au démarrage — échec de
  `create table order (...)`.
- **Cause** : l'entité s'appelle `Order` ; sans annotation, Hibernate crée
  une table `order`, **mot réservé SQL** (`ORDER BY`). Le même piège avait
  été évité pour `User` (table `app_user`), mais pas ici.
- **Solution** : `@Table(name = "purchase_order")`.

## 3. Création de commande : « Produit introuvable » alors qu'il existe

- **Diagnostic** : stock-service répondait 401 à order-service.
- **Cause** : order-service appelait stock-service par Feign **sans relayer
  le jeton** de l'utilisateur (aucun `RequestInterceptor`, contrairement aux
  autres services).
- **Solution** : `FeignConfig` qui recopie l'en-tête `Authorization`. Le
  message d'erreur générique (« introuvable ») masquait la vraie cause : il a
  fallu tester l'appel interne isolément.

## 4. Le journal d'audit écrivait dans la mauvaise base

- **Symptôme** : aucun document dans `audit_db`, alors que la page d'audit
  affichait des données.
- **Diagnostic** : liste des bases MongoDB → une base `test` inattendue
  contenait les journaux.
- **Cause** : en Spring Boot 4, la propriété `spring.data.mongodb.uri` a été
  renommée `spring.mongodb.uri` ; l'ancienne était ignorée silencieusement
  et le client utilisait la base par défaut `test`.
- **Solution** : propriété renommée, vérification par requête directe
  (`db.audit_logs.countDocuments()` dans `audit_db`).

## 5. Tests qui ne compilaient plus

- **Symptôme** : `package org.springframework.boot.test.autoconfigure.web.servlet does not exist`.
- **Causes** : (a) dans plusieurs `pom.xml`, les dépendances de test
  avaient été collées dans `<dependencyManagement>` — qui ne fait que
  *déclarer des versions* — au lieu de `<dependencies>` : elles n'étaient
  donc jamais ajoutées ; (b) Spring Boot 4 a déplacé `@WebMvcTest` et
  sorti l'intégration MockMvc/Spring Security dans un starter dédié.
- **Solution** : correction des poms, nouveau paquet
  `org.springframework.boot.webmvc.test.autoconfigure`, ajout de
  `spring-boot-starter-security-test`, `@EnableWebSecurity` explicite.

## 6. Un nom de client Feign refusé

- **Symptôme** : `Service id not legal hostname (stock_serviceAuditClient)`.
- **Cause** : le `contextId` d'un client Feign doit être un nom d'hôte
  valide ; le caractère « _ » est interdit.
- **Solution** : `contextId = "stockAuditClient"`. Erreur détectée par le
  test de sécurité, avant tout déploiement.

## 7. Erreurs 503 juste après le démarrage

- **Cause** : chaque client garde en cache la liste des instances (35 s par
  défaut pour Spring Cloud LoadBalancer, 30 s de rafraîchissement Eureka) :
  un service fraîchement démarré est « invisible » quelques dizaines de
  secondes.
- **Solution** : rafraîchissement à 5 s en configuration partagée, erreur
  503 explicite (« annuaire momentanément indisponible ») et dégradation
  douce dans la messagerie.

## 8. Pipeline CI voué à l'échec

- **Constats à la relecture** : les scripts `mvnw` étaient enregistrés dans
  Git sans droit d'exécution (projet créé sous Windows) → « Permission
  denied » sous Linux ; le `docker-compose.yml` utilisait des variables
  (`DB_USERNAME`) lues par aucun fichier et une variable Eureka mal formée
  pour le *relaxed binding* de Spring.
- **Solutions** : `git update-index --chmod=+x */mvnw` ; compose réécrit
  autour de variables explicitement lues par la configuration centralisée ;
  vérification réelle par lancement complet.

## 9. Le cast qui faisait planter toutes les pages

- **Symptôme** : erreur sur toutes les pages, même la connexion.
- **Cause** : `GlobalModelAttributes` convertissait `authentication.getDetails()`
  en `Long` ; pour un visiteur non connecté, Spring Security fournit une
  authentification *anonyme* dont les « details » sont d'un autre type →
  `ClassCastException`.
- **Solution** : authentification anonyme désactivée dans la web-app et
  test de type (`details instanceof Long id`) avant conversion.

## Synthèse

| Catégorie | Nombre | Enseignement |
|---|---:|---|
| Configuration de la sécurité distribuée | 3 | Tout service qui reçoit un jeton relayé doit savoir le valider |
| Migration Spring Boot 4 | 3 | Lire le guide de migration officiel avant de supposer qu'une propriété fonctionne |
| Base de données | 1 | Vérifier les mots réservés SQL pour tout nom d'entité |
| Infrastructure / CI | 2 | Ne déclarer « fonctionnel » que ce qui a été exécuté |
