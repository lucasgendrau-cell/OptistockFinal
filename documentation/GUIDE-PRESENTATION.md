# Guide de présentation devant le jury

Ce guide sert à une seule chose : te permettre de dérouler la présentation
d'OptiStock sans stress, dans le temps, en montrant ce que le jury veut voir.
Il suit les 39 diapositives du fichier `OptiStock-Soutenance-CDA.pptx`, dans
l'ordre. Pour chaque diapositive tu trouves le temps à viser, ce qu'il faut
dire (en mots simples, à adapter à ta façon de parler), ce qu'il faut montrer,
et le piège à éviter.

Les questions du jury sont traitées à part, dans `PREPARATION-JURY.md`. Ici on
parle uniquement de la présentation et de la démonstration.

## 1. Le cadre de l'épreuve

### Ce qu'il faut savoir

- La présentation du projet dure **40 minutes au maximum**, démonstration
  comprise. Vérifie la durée exacte sur ta convocation, c'est elle qui fait foi.
- Elle est suivie d'un entretien technique, puis d'un entretien final. Ce que
  tu dis pendant la présentation sert de point de départ aux questions : chaque
  phrase est une porte que tu ouvres. N'ouvre que celles que tu sais refermer.
- Le jury a lu (ou survolé) ton dossier. Il ne veut pas l'entendre récité. Il
  veut voir que **tu as compris ce que tu as fait** et que **tu sais pourquoi tu
  l'as fait**.

### L'objectif de temps

Vise **35 minutes**. Les 5 minutes restantes sont ta marge pour un imprévu
(démo lente, question en cours de route, trou de mémoire). Un candidat qui finit
à 35 minutes donne une impression de maîtrise. Un candidat coupé à 40 minutes
au milieu de son bilan donne l'impression inverse.

| Partie | Diapositives | Temps visé | Cumul |
|---|---|:---:|:---:|
| Ouverture et stack technique | 1 à 3 | 2 min 30 | 2 min 30 |
| Le besoin | 4 à 6 | 3 min 30 | 6 min |
| Conception | 7 à 13 | 7 min | 13 min |
| Démonstration | 14 et 15 | 6 min 30 | 19 min 30 |
| L'application écran par écran | 16 à 26 | 2 min 30 | 22 min |
| Composants métier et sécurité | 27 à 30 | 6 min | 28 min |
| Qualité et DevOps | 31 à 34 | 4 min | 32 min |
| Retour d'expérience et bilan | 35 à 39 | 3 min | 35 min |

**Pourquoi 39 diapositives tiennent en 35 minutes.** Les onze diapositives
« écran par écran » (16 à 26) reprennent ce que tu viens de montrer dans la
démonstration. Si la démo s'est bien passée, tu les passes très vite, 15
secondes chacune, juste pour souligner un point. Si la démo a échoué, elles
deviennent ton plan B et remplacent la démo, dans le même temps (voir la
partie « Diapositives 16 à 26 » de la section 3).

Note les cumuls sur une petite fiche posée à côté de ton ordinateur. Si à la
diapositive 14 tu es à 17 minutes au lieu de 13, tu sais que tu dois
raccourcir (voir la section 6).

## 2. Préparation avant le jour J

### Une semaine avant (J-7)

- [ ] Relire le dossier de projet en entier une fois, crayon en main. Noter
  toute phrase que tu ne saurais pas expliquer.
- [ ] Répéter la présentation **à voix haute, debout, chronomètre lancé**, au
  moins trois fois dans la semaine. Lire dans sa tête ne compte pas : à voix
  haute on parle toujours plus lentement que prévu.
- [ ] Faire une répétition devant quelqu'un (ami, famille, autre apprenant) et
  lui demander : « qu'est-ce que tu n'as pas compris ? ». Ce qu'une personne
  non technique ne comprend pas, un jury fatigué ne le retiendra pas non plus.
- [ ] Faire la démonstration complète **cinq fois**, jusqu'à pouvoir la faire
  sans réfléchir. La démo est la partie qui rate le plus souvent par manque
  d'entraînement, pas par bug.
- [ ] S'enregistrer une fois en vidéo (téléphone). Regarder seulement les
  mains, la voix et les tics de langage (« euh », « du coup », « en fait »).
- [ ] Vérifier que le projet démarre depuis un poste propre en suivant
  `TUTO-DEPLOIEMENT-PC.md`.

### La veille (J-1)

- [ ] Charger l'ordinateur et préparer le chargeur.
- [ ] Lancer `docker compose up -d --build` une dernière fois pour vérifier que
  tout démarre, puis arrêter avec `docker compose stop` (pas `down -v`, qui
  effacerait les données de démonstration).
- [ ] Copier sur une **clé USB** : le PPTX, le PDF de la présentation exporté
  depuis PowerPoint, le dossier de projet PDF, le résumé d'une page et le
  dossier `documentation/captures/`. Si ton ordinateur tombe en panne, tu
  présentes depuis un autre poste avec les captures.
- [ ] Désactiver les mises à jour automatiques de Windows pour le lendemain
  (Paramètres, Windows Update, Suspendre les mises à jour).
- [ ] Préparer sa tenue, son trajet, sa pièce d'identité et sa convocation.
- [ ] Dormir. Une répétition de plus à minuit fait plus de mal que de bien.

### Le matin (Jour J)

- [ ] Arriver **30 minutes en avance**.
- [ ] Allumer l'ordinateur, le brancher sur secteur.
- [ ] Lancer Docker Desktop, puis `docker compose up -d` dans le dossier du
  projet. Compter 2 à 3 minutes pour que tout soit prêt.
- [ ] Vérifier dans le navigateur que `http://localhost:8080` affiche la page
  de connexion, et se connecter une fois avec chaque compte.
- [ ] Préparer les onglets (voir la section 4).
- [ ] Activer le mode « Ne pas déranger » de Windows, couper le son des
  notifications, fermer la messagerie, Discord, Teams, le client mail.
- [ ] Couper le téléphone (pas seulement en silencieux).
- [ ] Mettre le PowerPoint en mode présentateur : tu vois les notes et le
  chronomètre, le jury ne voit que la diapositive.
- [ ] Avoir un verre ou une bouteille d'eau à portée de main.

## 3. La présentation diapositive par diapositive

Les textes ci-dessous sont des **exemples de formulation**. Ne les apprends pas
par cœur mot à mot : un texte récité s'entend tout de suite et la moindre
coupure te fait perdre le fil. Retiens les idées et les mots clés en gras, et
dis-les avec tes mots.

Seules exceptions, à connaître par cœur : **ta première phrase** et **ta
dernière phrase**. Ce sont les deux moments où le stress est le plus fort, et
avoir une phrase prête évite le blanc.

### Diapositive 1 : OptiStock (titre) - 1 min

**Ce que tu fais.** Tu te lèves (si on te le permet), tu regardes le jury,
tu attends deux secondes que le silence se fasse, puis tu commences.

**Ce que tu dis.**

> « Bonjour, je suis Lucas Giacobazzi Gendrau. Je vais vous présenter
> OptiStock, une application web de pilotage des stocks pour une PME
> industrielle, que j'ai conçue et développée pour le titre Concepteur
> Développeur d'Applications. »

Puis une phrase pour accrocher :

> « Le point de départ est simple : chez ce client, on découvrait une rupture
> de stock quand l'atelier s'arrêtait. »

**Piège.** Ne commence pas par « Alors... euh... donc je vais vous présenter ».
Les premières secondes fixent l'impression du jury.

### Diapositive 2 : Stack technique - 1 min

**Ce que tu montres.** Les logos, de gauche à droite, sans tous les lire.

**Ce que tu dis.** Regroupe par famille plutôt que de faire une liste :

> « Côté serveur : **Java 17 et Spring Boot 4**, avec **Spring Cloud** pour
> faire travailler les services ensemble. Côté données : **PostgreSQL** pour
> le métier et **MongoDB** pour le journal d'audit. L'interface est rendue
> par le serveur avec **Thymeleaf**, en HTML, CSS et JavaScript sans
> framework. Pour la qualité : **JUnit, Mockito** et **Playwright**. Et pour
> le déploiement : **Docker, Docker Compose et GitHub Actions**. Je reviendrai
> sur chacun de ces choix au moment où il intervient. »

**Piège.** Ne pas justifier chaque technologie ici, sinon tu perds 5 minutes.
La phrase « je reviendrai sur ces choix » te protège.

### Diapositive 3 : Déroulé de la présentation - 30 s

> « Je vais suivre l'ordre du projet : le besoin, la conception, la
> réalisation avec une démonstration, la qualité et le déploiement, et pour
> finir un bilan honnête de ce qui a marché et de ce qui reste à faire. »

**Astuce.** Le mot « honnête » prépare le jury à entendre aussi tes limites.
C'est un atout, pas une faiblesse.

### Diapositive 4 : Le besoin (section) - 10 s

Diapositive de transition. Ne la commente pas, dis juste « Commençons par le
besoin » et passe à la suivante.

### Diapositive 5 : Cinq problèmes constatés chez le client - 1 min 30

**Ce que tu dis.** Raconte, ne lis pas. Imagine que tu décris la situation à
quelqu'un qui n'a jamais mis les pieds dans l'entreprise.

> « C'est une PME de mécanique d'une cinquantaine de personnes. Le stock est
> suivi dans des **tableurs partagés**. Résultat : les **ruptures** se
> découvrent trop tard, personne ne sait **qui a sorti quelle pièce**, deux
> personnes modifient le même fichier en même temps, les **commandes
> fournisseurs** se suivent par mail et par téléphone, et les fournisseurs
> n'ont aucune visibilité. »

Puis la phrase qui fait le lien avec la suite :

> « Chacun de ces problèmes correspond à une fonctionnalité de l'application,
> et vous allez les retrouver dans la démonstration. »

**Si on te demande si l'entreprise existe.** Réponds franchement : c'est un cas
d'étude construit pour le projet, c'est écrit dans le dossier. Ne jamais
inventer un vrai client.

### Diapositive 6 : Quatre acteurs, quatre périmètres - 1 min 30

> « Il y a quatre rôles. L'**employé** fait les entrées et sorties. Le
> **manager** gère le catalogue, les inventaires et les commandes.
> L'**administrateur** gère les comptes et consulte l'audit. Et le
> **fournisseur**, qui est une personne **extérieure à l'entreprise**, n'a
> accès qu'à ses propres produits et commandes. »

Insiste sur le fournisseur : c'est lui qui justifie une bonne partie de tes
choix de sécurité et d'architecture. Dis-le :

> « Ce dernier point est important : faire entrer quelqu'un d'extérieur dans
> l'application a guidé beaucoup de mes choix de sécurité. »

### Diapositive 7 : Conception (section) - 10 s

« Passons à la conception. »

### Diapositive 8 : Du wireframe à l'écran final - 1 min

**Ce que tu montres.** Avec la main ou le pointeur, va de gauche (wireframe)
à droite (écran final).

> « J'ai commencé par des **wireframes**, en noir et blanc, pour valider
> l'organisation des écrans sans parler de couleurs. Ensuite des
> **maquettes**, avec la charte graphique. Puis un **prototype cliquable**
> pour tester le parcours. L'écran final, à droite, reste très proche de ce
> qui avait été validé. »

Ajoute un mot sur l'accessibilité :

> « Dès les maquettes, j'ai fait attention aux contrastes et à la navigation au
> clavier, en suivant le RGAA. »

### Diapositive 9 : Wireframes, la structure avant le style - 30 s

Ne commente pas les quatre images une par une. Montre seulement le portail
fournisseur :

> « Dès le wireframe, j'avais prévu ce bandeau qui rappelle au fournisseur
> qu'il ne voit que ses propres données. La sécurité a été pensée dès la
> conception, pas ajoutée à la fin. »

### Diapositive 10 : Maquettes et prototype cliquable - 30 s

> « La maquette applique la charte graphique. Le prototype, lui, est cliquable :
> il m'a permis de vérifier l'enchaînement des écrans de chaque rôle avant
> d'écrire la moindre ligne de code. »

Si le jury veut le voir, il est dans `documentation/maquettage/prototype/index.html`.
Propose-le plutôt pendant les questions.

### Diapositive 11 : Architecture : 9 microservices - 2 min

C'est une diapositive clé. Prends ton temps.

**Ce que tu montres.** Suis le chemin d'une requête avec le doigt ou le
pointeur, de gauche à droite.

> « Je vais suivre une requête. Le navigateur parle à la **web-app**, qui
> affiche les pages. La web-app appelle la **gateway**, le point d'entrée
> unique, qui **vérifie le jeton** de l'utilisateur. La gateway envoie la
> requête au bon service : authentification, stock, commandes, messagerie ou
> audit. **Chaque service a sa propre base de données.** Autour, deux
> services techniques : **Eureka**, l'annuaire où chaque service s'inscrit,
> et le **config-server**, qui distribue la configuration depuis un dépôt Git. »

**Piège.** Ne pas réciter les numéros de port. Si on te les demande, tu les
connais (8080, 8222, 8081 à 8085, 8761, 8888), mais ils n'apportent rien à
l'explication.

### Diapositive 12 : Pourquoi des microservices - 1 min 30

C'est la question que le jury posera presque sûrement. Autant y répondre toi-même,
avant qu'il la pose.

> « Je sais que pour une PME, un **monolithe modulaire aurait suffi**. J'ai
> choisi les microservices pour trois raisons concrètes. Un : des
> **fournisseurs extérieurs** accèdent à l'application, et chaque service
> revérifie leurs droits. Deux : si la messagerie ou l'audit tombe, **le stock
> continue de fonctionner**. Trois : c'est l'architecture qu'on rencontre en
> entreprise, et je voulais la maîtriser. Le prix à payer, c'est une mise en
> route plus lourde et pas de clé étrangère entre les bases, que j'ai compensé
> par Docker Compose et des vérifications entre services. »

**Pourquoi ça marche.** Tu montres que tu connais l'alternative, que ton choix
est argumenté et que tu en connais le coût. Le jury ne cherche pas le « bon »
choix, il cherche un choix réfléchi.

### Diapositive 13 : Données : Merise et une base par service - 1 min 30

> « Pour les données, j'ai suivi **Merise** : le **MCD** pour les concepts
> métier, le **MLD** pour les tables, le **MPD** pour le script PostgreSQL. Il y
> a **quatre bases PostgreSQL**, une par service métier, et **MongoDB** pour
> l'audit, parce qu'un journal d'événements n'a pas une structure fixe et
> n'a pas besoin de jointures. »

Un exemple concret aide beaucoup :

> « Par exemple, le stock est tenu par couple produit et emplacement, avec une
> contrainte d'unicité, et la quantité ne peut jamais être négative. »

### Diapositive 14 : Réalisation (section) - 10 s

> « Je vous propose maintenant de voir l'application en fonctionnement. »

Et tu bascules sur le navigateur.

### Diapositive 15 : Démonstration : parcours en 4 rôles - 6 min 30

Voir la **section 4** pour le déroulé détaillé, clic par clic.

**Phrase d'introduction de la démo :**

> « Je vais faire un parcours qui passe par les quatre rôles, dans l'ordre où
> les choses se passeraient dans l'entreprise. »

**Phrase de sortie de la démo :**

> « Voilà le parcours complet. Je reviens sur la présentation : je repasse
> rapidement sur chaque écran pour souligner un point, puis je vous montre ce
> qui se passe dans le code derrière deux de ces actions. »

### Diapositives 16 à 26 : l'application écran par écran - 2 min 30 au total

Ces onze diapositives montrent chacune une capture de l'application. Elles ont
**deux usages** :

- **La démo s'est bien passée** : tu les fais défiler à bon rythme, environ
  15 secondes chacune, en disant **une seule phrase** par écran (colonne
  ci-dessous). Le jury a déjà vu l'application, ne la lui remontre pas en
  détail.
- **La démo a échoué** : elles deviennent ta démonstration. Prends alors 30 à
  40 secondes par écran et raconte le parcours comme si tu cliquais (voir la
  section 7).

| Diapo | Écran | La phrase à dire |
|:--:|:-------------|:----------------------------------------------|
| 16 | Connexion et menu adapté au rôle | « Un seul message d'erreur, et chacun ne voit que les menus de son rôle ; la vraie protection reste côté serveur. » |
| 17 | Tableau de bord | « Les alertes sont en haut : c'est la réponse au premier problème, la rupture découverte trop tard. » |
| 18 | Catalogue | « La validation est faite deux fois : dans le formulaire pour le confort, dans l'API pour la sécurité. » |
| 19 | Référentiels | « C'est la clé étrangère de la base qui refuse la suppression ; je traduis ce refus en message clair. » |
| 20 | Opérations de stock | « L'employé ne voit que l'entrée et la sortie ; transfert et inventaire sont réservés au manager. » |
| 21 | Historique des mouvements | « Un mouvement ne se modifie jamais, et son auteur vient du jeton signé. » |
| 22 | Commandes | « Le fournisseur est déduit du produit, et seule l'étape suivante du statut est proposée. » |
| 23 | Portail fournisseur | « À gauche ce que voit le fournisseur, à droite le manager : même écran, données filtrées par le jeton. » |
| 24 | Messagerie | « Les destinataires proposés dépendent du rôle, et c'est vérifié côté serveur. » |
| 25 | Comptes et audit | « Un compte fournisseur est lié à son fournisseur, c'est ce lien qui alimente le jeton ; l'audit garde la trace. » |
| 26 | Accessibilité et mobile | « Navigation au clavier, contrastes vérifiés, couleurs toujours doublées d'un texte, et affichage adapté au mobile. » |

**Piège.** Ne te laisse pas embarquer à tout réexpliquer. Si tu sens que tu
passes plus de 30 secondes sur un écran alors que la démo a marché, enchaîne :
« Je passe vite, vous l'avez vu en démonstration. »

### Diapositive 27 : Composant métier : le mouvement de stock - 1 min 30

Tu viens de faire une sortie de stock dans la démo, c'est le moment de montrer
le code derrière.

> « Quand l'employé fait une sortie, voici ce qui se passe. La méthode est
> **transactionnelle** : soit tout est enregistré, soit rien. On vérifie que la
> quantité est disponible, sinon on lève une exception métier, que le
> `@RestControllerAdvice` transforme en message lisible. Puis on met à jour le
> stock et on crée le **mouvement** avec l'auteur, la date et le motif. Un
> mouvement ne se modifie jamais : c'est l'historique. »

Ajoute le point qui impressionne souvent :

> « J'ai aussi ajouté un **verrouillage optimiste** avec `@Version` : si deux
> personnes sortent la même pièce au même moment, aucune des deux sorties n'est
> perdue. Je l'ai testé avec vingt sorties simultanées. »

### Diapositive 28 : Composant métier : le cycle de vie d'une commande - 1 min 30

> « Une commande passe par quatre statuts : commandée, expédiée, en livraison,
> livrée. **Pas de saut, pas de retour en arrière.** Si on tente de passer
> directement d'expédiée à livrée, le service répond **409** avec un message
> clair. Et une commande ne se modifie ou ne s'annule qu'au statut commandée. »

Puis le lien entre services :

> « À la création, order-service demande à stock-service si le produit existe
> et quel est son fournisseur. C'est comme ça que je garde la cohérence sans clé
> étrangère entre les bases. »

### Diapositive 29 : Sécurité : défense en profondeur - 1 min 30

> « La sécurité est en plusieurs couches. Les mots de passe sont **hachés avec
> BCrypt**. À la connexion, l'utilisateur reçoit un **jeton JWT signé**. Côté
> navigateur, ce jeton est dans un **cookie HttpOnly**, donc inaccessible au
> JavaScript, avec une **protection CSRF**. La **gateway vérifie le jeton**,
> puis **chaque service le revérifie** et contrôle le rôle sur chaque route
> avec `@PreAuthorize`. Si quelqu'un contourne la gateway, il est quand même
> bloqué. »

**Image qui aide.** « C'est comme un bâtiment : un badge à l'entrée, mais aussi
un contrôle à la porte de chaque bureau. »

### Diapositive 30 : Sécurité : IDOR et OWASP Top 10 - 1 min 30

> « Le risque le plus concret dans mon application, c'est l'**IDOR** : un
> fournisseur qui change le numéro dans l'adresse pour voir les commandes d'un
> concurrent. Vérifier son rôle ne suffit pas, il faut vérifier **que la donnée
> lui appartient**. L'identifiant fournisseur est dans son jeton, et chaque
> service le compare à la donnée demandée. Vous l'avez vu dans la démo : refus
> immédiat. J'ai passé l'application en revue avec l'**OWASP Top 10**. »

### Diapositive 31 : Qualité et DevOps (section) - 10 s

« Comment je me suis assuré que tout ça fonctionne. »

### Diapositive 32 : Tests : 75 automatisés + 72 vérifications E2E - 1 min 30

> « Il y a **75 tests automatisés** avec JUnit et Mockito : des tests unitaires
> sur les règles métier, et des tests de contrôleurs qui vérifient les droits
> et les codes d'erreur. Et **72 vérifications de bout en bout** avec
> Playwright, dans un vrai navigateur, qui rejouent les parcours des quatre
> rôles. Ils n'étaient pas au vert du premier coup : ils m'ont fait trouver de
> vrais bugs, que j'ai corrigés un par un. »

**Piège.** Ne dis jamais « couverture de 100 % » ou « zéro bug ». Parle plutôt
de ce que les tests ont apporté (les bugs trouvés) et de ce qu'ils ne couvrent
pas encore : la charge (performance), et une exécution de la CI sur GitHub que
tu dois encore confirmer. Si le jury demande si tout passe aujourd'hui, réponds
simplement oui, et propose de lancer un test devant lui.

### Diapositive 33 : Jeu d'essai : la sortie de stock - 1 min

> « Voici un jeu d'essai sur la sortie de stock. Pour chaque cas : la donnée en
> entrée, le résultat attendu et le résultat **réellement obtenu**. Une sortie
> valide, un stock insuffisant, un produit inconnu, une quantité nulle, un
> appel sans jeton et un appel avec le rôle fournisseur. Chaque ligne teste une
> règle différente, et tous les cas sont conformes. »

Montre une ligne du tableau avec le pointeur, pas toutes.

### Diapositive 34 : Docker, configuration centralisée et CI - 1 min 30

> « Pour le déploiement, chaque service a son **Dockerfile**, et **Docker
> Compose** lance les onze conteneurs, bases comprises, **en une seule
> commande**. La configuration de tous les services est dans un **dépôt Git
> séparé**, lu par le config-server : on change une valeur sans recompiler. Et à
> chaque envoi sur GitHub, **GitHub Actions** compile, lance les tests et
> construit les images. »

Sois honnête si on creuse : la CI est configurée et prête, mais dis seulement ce
que tu as réellement vu tourner.

### Diapositive 35 : Retour d'expérience (section) - 10 s

« Pour finir, ce que ce projet m'a appris. »

### Diapositive 36 : Difficultés réelles, causes racines - 1 min 15

Choisis **deux** difficultés et raconte-les comme des petites enquêtes :
symptôme, cause, solution.

> « Un exemple : les commandes ne s'enregistraient pas. L'erreur SQL était peu
> claire. La cause : ma table s'appelait `order`, qui est un **mot réservé** en
> SQL. Je l'ai renommée `purchase_order`. »

> « Autre exemple : à la création d'une commande, on obtenait « Produit
> introuvable » alors que le produit existait. La cause : order-service
> appelait stock-service avec Feign **sans transmettre le jeton**, donc
> l'appel était refusé. J'ai ajouté un intercepteur qui relaie le jeton. »

Ma méthode, à dire en une phrase : « je lis les journaux du service
**appelé**, pas seulement de celui qui affiche l'erreur, et j'isole l'appel
avec Postman. »

**Pourquoi c'est fort.** Le jury évalue ta capacité à résoudre des problèmes.
Une difficulté bien racontée vaut plus qu'une fonctionnalité de plus.

### Diapositive 37 : Veille et recherche en anglais - 45 s

> « Spring Boot 4 est récent, et certaines propriétés ont changé. Par exemple,
> l'adresse MongoDB était ignorée : j'ai trouvé dans la **documentation
> officielle en anglais** que la propriété avait été renommée en
> `spring.mongodb.uri`. Je fais ma veille sur la documentation Spring, le blog
> Spring et l'OWASP. »

C'est la compétence « anglais technique » du référentiel : ne la saute pas.

### Diapositive 38 : Bilan et perspectives - 45 s

> « Les besoins principaux du client sont couverts, et l'application se
> déploie en une commande. Ce que je ferais ensuite : **Flyway** pour versionner les schémas
> de base, **Keycloak** pour la gestion des identités, et une **file de
> messages** pour l'audit, qui aujourd'hui est envoyé au mieux et peut être
> perdu si le service est arrêté. »

Dire toi-même la limite de l'audit montre que tu connais ton projet mieux que
quiconque.

### Diapositive 39 : Merci - 15 s

Ta dernière phrase, à connaître par cœur :

> « Merci de votre attention. Je suis prêt à répondre à vos questions, et je peux
> vous remontrer n'importe quelle partie de l'application ou du code. »

Puis **tu te tais** et tu attends. Ne remplis pas le silence.

## 4. La démonstration clic par clic

La démonstration est le moment qui marque le plus le jury. Elle doit être
**courte, fluide et parlante**. Tu ne montres pas toute l'application : tu
racontes une histoire en quatre rôles.

### Préparation des onglets

Avant d'entrer dans la salle, ouvre le navigateur avec :

1. Un onglet sur `http://localhost:8080` (page de connexion).
2. Une **fenêtre de navigation privée** pour pouvoir te connecter avec un
   deuxième compte sans te déconnecter du premier. Ce n'est pas obligatoire,
   mais ça fait gagner du temps.
3. Le zoom du navigateur à **125 %** (Ctrl et +) pour que le jury lise depuis
   le fond de la salle.

Ferme tous les autres onglets, en particulier ceux qui affichent des choses
personnelles.

### Les comptes

| Rôle | Identifiant | Mot de passe |
|---|---|---|
| Administrateur | `admin` | `changeit` |
| Manager | `manager` | `manager123` |
| Employé | `employe` | `employe123` |
| Fournisseur | `fournisseur` | `fournisseur123` |

Écris-les sur ta fiche. Sous le stress, on oublie même un mot de passe qu'on a
tapé cent fois.

### Étape 1 : l'administrateur découvre la situation (1 min 30)

1. Se connecter avec `admin`.
2. Sur le **tableau de bord**, montrer les **alertes** : « Voici les produits
   qui sont passés sous leur seuil. C'est la réponse au premier problème : on
   voit la rupture avant qu'elle arrive. »
3. Aller sur **Produits**, taper quelques lettres dans la recherche, ouvrir un
   produit en modification puis annuler : « Le catalogue se gère ici. »
4. Aller sur **Référentiels**, essayer de **supprimer une catégorie utilisée**
   par des produits : le message d'erreur s'affiche. « La suppression est
   refusée, parce que des produits utilisent cette catégorie. Le service
   répond 409, et l'interface affiche un message compréhensible. »
5. Se déconnecter.

### Étape 2 : l'employé fait une sortie de stock (1 min 30)

1. Se connecter avec `employe`.
2. Aller sur les **opérations de stock**, choisir une **sortie**.
3. Saisir une quantité énorme, par exemple **999**, valider : refus avec
   message. « Je ne peux pas sortir plus que ce qu'il y a : le stock ne devient
   jamais négatif. »
4. Saisir **5**, valider : succès.
5. Montrer l'**historique des mouvements** : la ligne apparaît avec le nom de
   l'employé, la date et le motif. « On sait maintenant qui a sorti quoi, et
   quand. C'est le deuxième problème. »
6. Se déconnecter.

### Étape 3 : le manager commande (1 min 30)

1. Se connecter avec `manager`.
2. Sur le tableau de bord, cliquer sur **Commander** à côté d'un produit en
   alerte.
3. Montrer que le formulaire est pré-rempli et que le **fournisseur est déduit
   du produit**. Valider.
4. Montrer la commande dans la liste, au statut **COMMANDEE**. « La commande
   ne passe plus par mail : elle est dans l'application, avec son statut. »
5. Se déconnecter.

### Étape 4 : le fournisseur traite sa commande (1 min 30)

1. Se connecter avec `fournisseur`.
2. Montrer le **portail** : « Le fournisseur ne voit que ses produits et ses
   commandes, rien d'autre. »
3. Sur la commande créée, cliquer sur **Marquer expédiée** : le statut change.
4. Le moment fort : dans la barre d'adresse, remplacer la fin de l'adresse par
   **`/portail/2`** (le portail d'un autre fournisseur), valider : **refus**.
   « J'essaie de voir les données d'un concurrent en changeant l'adresse.
   C'est refusé, parce que le service vérifie que la donnée m'appartient. »
5. Se déconnecter.

Fais une petite pause après le refus. Laisse le jury regarder l'écran deux
secondes. C'est la preuve visible de tout ce que tu vas dire sur la sécurité.

### Étape 5 : l'administrateur vérifie l'audit (1 min)

1. Se reconnecter avec `admin`.
2. Ouvrir le **journal d'audit** : les actions que tu viens de faire y sont,
   avec l'auteur et l'heure. « Toutes les actions sensibles sont tracées
   dans MongoDB. L'administrateur peut savoir ce qui s'est passé. »

### Règles d'or de la démo

- **Parle pendant que tu cliques**, mais lentement. Dis ce que tu vas faire
  avant de le faire : « je vais maintenant essayer de sortir 999 pièces ».
- **Ne t'excuse pas** si une page met une seconde à charger. Continue de
  parler.
- **Ne t'aventure pas** hors du scénario, même si le jury te demande « et si
  vous cliquez là ? » pendant la démo. Réponds : « Bonne question, je vous le
  montre juste après la présentation si vous voulez », et note-le.
- **Garde la souris immobile** quand tu expliques. Un curseur qui tourne en
  rond fatigue les yeux.

## 5. La posture et la voix

### Le corps

- **Debout** si c'est possible, à côté de l'écran, pas devant. Tourné vers le
  jury, pas vers l'écran.
- Les **mains** visibles, au-dessus de la ceinture. Tu peux tenir un stylo ou
  la télécommande pour éviter de jouer avec tes doigts. Pas les mains dans les
  poches, pas les bras croisés.
- Le **regard** : balaie les membres du jury tour à tour, pas seulement celui
  qui sourit. Quand un membre pose une question, regarde-le en écoutant, puis
  regarde tout le jury en répondant.
- Les **pieds** bien posés. Évite de te balancer d'un pied sur l'autre. Si tu
  bouges, fais-le pour aller vers l'écran montrer quelque chose, puis reviens.

### La voix

- **Parle plus lentement que ce qui te semble naturel.** Le stress accélère
  toujours le débit. Si tu as l'impression de parler un peu trop lentement, tu
  es probablement à la bonne vitesse.
- **Fais des pauses.** Après une idée importante (le refus IDOR, le choix des
  microservices), arrête-toi une seconde. Le silence donne du poids.
- **Remplace les mots de remplissage** par une pause. « Euh », « du coup »,
  « en fait », « voilà » : enregistre-toi pour savoir lequel est le tien.
- Dis « **j'ai choisi** », « **j'ai décidé** », « **j'ai constaté** ». Pas
  « on a fait ». Le jury évalue ce que **toi** tu as fait.

### Les transitions

Une bonne transition annonce ce qui vient et le relie à ce qui précède.
Quelques formules prêtes à l'emploi :

- « Maintenant que le besoin est posé, voyons comment je l'ai traduit en
  architecture. »
- « Vous avez vu la sortie de stock dans la démo, voici ce qui se passe dans le
  code. »
- « Tout ça doit être fiable : voyons comment je l'ai testé. »
- « Pour finir, ce que ce projet m'a appris. »

## 6. Gérer le temps

### Si tu es en retard

Vérifie ton chronomètre à la diapositive 14 (juste avant la démo). Cible : 13 minutes.

| Retard à la diapositive 14 | Ce que tu coupes |
|---|---|
| 2 minutes | Diapositives 16 à 26 en 1 minute au total (« vous l'avez vu en démonstration »), diapositive 33 (jeu d'essai) en une phrase. |
| 4 minutes | En plus : démo étape 5 (audit) en 20 secondes, diapositive 37 (veille) en une phrase. |
| 6 minutes ou plus | En plus : diapositives 9 et 10 passées sans commentaire, diapositives 29 et 30 regroupées en 1 minute, une seule difficulté sur la 36. |

**Ce que tu ne coupes jamais** : la démonstration (étapes 1 à 4), le
« pourquoi des microservices » (diapositive 12) et le bilan (diapositive 38). Ce sont les trois moments que le
jury attend.

### Si tu es en avance

Ne remplis pas. Finir à 32 minutes est très bien. Le jury aura plus de temps
pour les questions, et c'est là que tu marques des points.

## 7. Que faire si un problème arrive

Le jury ne te juge pas sur l'absence de problème, mais sur **ta réaction** au
problème. Un incident bien géré peut même devenir un bon moment.

### La démo ne démarre pas (Docker, page blanche, erreur 503)

1. **Reste calme** et dis-le simplement : « Le démarrage prend un peu plus de
   temps que prévu. »
2. Si c'est une **erreur 503** juste après le lancement : c'est normal, les
   services sont en train de s'inscrire dans Eureka. Attends 20 à 30 secondes
   et recharge la page. Tu peux l'expliquer au jury, ça montre que tu connais
   ton architecture.
3. Si au bout d'une minute rien ne marche : passe au **plan B**. Reviens sur la
   présentation et fais la démo **avec les diapositives 16 à 26**, une capture
   par écran, en racontant le même parcours. « Pour ne pas perdre de temps, je
   vous montre le parcours sur ces captures, et je pourrai relancer
   l'application pendant les questions. » Prends 30 à 40 secondes par écran :
   tu restes dans le temps prévu pour la démo.
4. Pendant que tu continues la présentation, ne touche plus au terminal.
   Relance tout calmement au moment des questions.

### Un service tombe pendant la démo

Montre ce qui se passe et tourne-le à ton avantage : si c'est la messagerie ou
l'audit, le stock continue de fonctionner. « Vous voyez justement l'intérêt de
séparer les services : l'audit ne répond plus, mais la sortie de stock
fonctionne quand même. »

### Tu oublies un mot de passe

Ta fiche est à côté de toi. Regarde-la sans t'excuser.

### Le vidéoprojecteur ne marche pas

Présente directement sur l'écran de ton ordinateur, tourné vers le jury, ou
propose d'utiliser la clé USB sur le poste de la salle. Demande simplement :
« Préférez-vous que je présente sur mon écran ? »

### Un trou de mémoire

1. Regarde tes notes du mode présentateur, c'est fait pour.
2. Si ça ne revient pas, **résume ce que tu viens de dire** : « Donc, ce que je
   viens de montrer, c'est que... ». En général la suite revient en le disant.
3. Si vraiment rien ne revient : passe à la diapositive suivante. Le jury ne
   connaît pas ton texte, il ne saura pas ce que tu as sauté.

### Le jury t'interrompt avec une question

1. Écoute la question jusqu'au bout sans couper.
2. Si la réponse est courte : réponds en 30 secondes et reprends : « Je
   reprends là où j'en étais. »
3. Si la réponse est longue ou arrive plus tard dans la présentation : « J'y
   arrive dans deux diapositives, est-ce que je peux vous répondre à ce
   moment-là ? ». C'est poli et ça protège ton temps.

### Tu ne connais pas la réponse

Ne jamais inventer. Le jury s'en rend compte, et ça coûte plus cher qu'un « je
ne sais pas ». Dis plutôt :

> « Je ne l'ai pas mis en place dans ce projet, mais voici comment je m'y
> prendrais : ... »

ou

> « Je ne suis pas sûr de la réponse exacte. Je sais que ..., et je vérifierais
> dans la documentation de Spring. »

### Tu fais une erreur et tu t'en rends compte

Corrige-toi tout de suite, simplement : « Pardon, je me corrige : c'est le port
8222, pas 8022. » Ça montre de la rigueur.

## 8. Les phrases qui font la différence

Quelques réflexes de langage qui donnent une image professionnelle :

| Au lieu de dire | Dis plutôt |
|---|---|
| « J'ai utilisé Spring parce que c'est bien. » | « J'ai choisi Spring Boot parce que c'est le standard en entreprise pour Java et qu'il apporte la sécurité et l'accès aux données. » |
| « Ça marche. » | « Les 75 tests et les 72 vérifications de bout en bout passent. » |
| « J'ai eu un bug. » | « J'ai rencontré un problème, j'en ai cherché la cause, et voici comment je l'ai corrigé. » |
| « Je n'ai pas eu le temps. » | « J'ai priorisé avec la méthode MoSCoW, et ceci fait partie des suites prévues. » |
| « C'est sécurisé. » | « J'ai traité les risques de l'OWASP Top 10 qui concernent mon application, en particulier l'IDOR. » |
| « On a fait... » | « J'ai fait... » |

<div style="page-break-before:always"></div>

## 9. La fiche à imprimer

Imprime cette dernière page et garde-la à côté de ton ordinateur pendant
l'épreuve.

**Première phrase** : « Bonjour, je suis Lucas Giacobazzi Gendrau. Je vais vous
présenter OptiStock, une application web de pilotage des stocks pour une PME
industrielle. »

**Repères de temps** : diapo 4 à 2 min 30, diapo 7 à 6 min, diapo 14 à 13 min,
diapo 16 à 19 min 30, diapo 27 à 22 min, diapo 31 à 28 min, diapo 35 à 32 min,
fin à 35 min.

**Comptes** : `admin` / `changeit`, `manager` / `manager123`, `employe` /
`employe123`, `fournisseur` / `fournisseur123`.

**Démo** : admin (alertes, produits, catégorie refusée) → employe (999 refusé,
5 accepté, historique) → manager (Commander depuis l'alerte) → fournisseur
(portail, Marquer expédiée, `/portail/2` refusé) → admin (audit).

**Si 503** : attendre 30 secondes, recharger. **Si rien ne marche après 1 min** :
plan B avec les diapositives 16 à 26.

**Les trois messages à faire passer** :

1. J'ai compris un vrai besoin et je l'ai traduit en fonctionnalités.
2. Chaque choix technique est argumenté, y compris ses limites.
3. Ce que je montre a été exécuté et testé, et je connais ce qui reste à faire.

**Dernière phrase** : « Merci de votre attention. Je suis prêt à répondre à vos
questions. »

Respire. Tu connais ce projet mieux que personne dans la salle.
