# Difficultés rencontrées

Ce sont les problèmes qui m'ont le plus appris. Ma méthode a été la même à
chaque fois : partir du symptôme, lire les journaux du service appelé (et
pas seulement de celui qui affiche l'erreur), isoler l'appel avec Postman,
puis corriger la cause et non le symptôme.

**« Toutes les pages me renvoient à la connexion. »** Un seul symptôme
cachait trois causes : la route `/api/locations` manquait dans la
passerelle ; la page `/error` était protégée, si bien qu'une erreur 503
devenait une 401 ; et auth-service ne savait pas vérifier un jeton, donc
répondait 401 à toute route protégée. Pour couronner le tout, la web-app
transformait toute 401 en simple retour à la connexion, ce qui masquait le
reste. J'ai corrigé les trois causes et la web-app distingue maintenant 401,
403, 404 et 5xx en journalisant l'adresse en erreur. Leçon : une gestion
d'erreur trop discrète cache les bugs.

**Les commandes ne s'enregistraient jamais.** Le journal d'order-service
montrait l'échec de `create table order`. L'entité s'appelait `Order` :
sans annotation, Hibernate crée une table `order`, mot réservé du SQL.
Correction : `@Table(name = "purchase_order")`. Une fois la table créée, la
création échouait encore avec « Produit introuvable » : order-service
appelait stock-service sans lui transmettre le jeton, et recevait 401. J'ai
ajouté l'intercepteur Feign qui recopie l'en-tête `Authorization`.

**Le journal d'audit était vide.** Les événements arrivaient bien, mais
dans une base MongoDB nommée `test`. Spring Boot 4 a renommé la propriété
`spring.data.mongodb.uri` en `spring.mongodb.uri`, et l'ancienne était
ignorée sans avertissement. C'est le guide de migration en anglais qui m'a
donné la réponse (chapitre 15).

**Des tests qui ne compilaient plus.** Dans quatre `pom.xml`, les
dépendances de test avaient été collées dans `<dependencyManagement>`, qui
ne fait que déclarer des versions : elles n'étaient jamais chargées. Spring
Boot 4 avait aussi déplacé `@WebMvcTest`. J'ai corrigé les fichiers et
ajouté `spring-boot-starter-security-test`.

**Une intégration continue qui aurait échoué.** À la relecture, les scripts
`mvnw` étaient enregistrés dans Git sans droit d'exécution (projet créé sous
Windows) et le `docker-compose.yml` utilisait des variables que rien ne
lisait. J'ai rendu les scripts exécutables, réécrit le compose et je l'ai
réellement lancé avant de le déclarer fonctionnel.

| Domaine | Ce que j'en retiens |
|---|---|
| Sécurité distribuée | Tout service qui reçoit un jeton doit savoir le vérifier, tout service qui en appelle un autre doit le transmettre |
| Montée de version | Lire le guide de migration avant de supposer qu'une propriété fonctionne encore |
| Base de données | Vérifier les mots réservés pour chaque nom d'entité |
| Méthode | Ne déclarer terminé que ce qui a été exécuté |
