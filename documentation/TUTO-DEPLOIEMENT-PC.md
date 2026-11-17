# Tuto déploiement PC — OptiStock de A à Z

Ce guide part d'un PC Windows 10/11 **vierge** et va jusqu'à :

1. récupérer le projet depuis GitHub avec une **clé SSH** ;
2. le lancer et le développer dans **IntelliJ IDEA** ;
3. explorer les données avec **pgAdmin** (PostgreSQL) et **MongoDB Compass** ;
4. activer la **virtualisation** et lancer toute l'application dans **Docker** ;
5. construire, publier et déployer les **images Docker**, jusque dans une
   machine virtuelle Linux.

> Les commandes sont écrites pour **PowerShell** (clic droit sur le menu
> Démarrer > *Terminal* ou *Windows PowerShell*). Quand une commande doit
> être lancée « en administrateur », c'est indiqué.

---

## Sommaire

0. Vue d'ensemble et matériel
1. Installer les outils
2. Activer la virtualisation (BIOS, WSL 2)
3. Configurer Git et créer la clé SSH
4. Récupérer les projets
5. Préparer les bases : PostgreSQL / pgAdmin et MongoDB / Compass
6. Ouvrir et configurer le projet dans IntelliJ
7. Lancer OptiStock depuis IntelliJ
8. Utiliser l'application, l'API (Postman) et les tests
9. Explorer les données avec pgAdmin et Compass
10. Docker : lancer toute la pile en conteneurs
11. Construire, publier et déployer les images
12. Déployer dans une machine virtuelle Linux
13. Dépannage
14. Check-list finale

---

## 0. Vue d'ensemble et matériel

### Ce que l'on va faire tourner

| Composant | Port | Rôle |
|---|---|---|
| config-server | 8888 | Fournit la configuration (dépôt GitHub **OptiStockConfig**) |
| discovery (Eureka) | 8761 | Annuaire des services |
| auth-service | 8081 | Comptes, connexion, JWT |
| stock-service | 8082 | Produits, stock, mouvements |
| order-service | 8083 | Commandes fournisseurs |
| messaging-service | 8084 | Messagerie |
| audit-service | 8085 | Journal d'audit (MongoDB) |
| gateway | **8222** | Point d'entrée de l'API (Postman) |
| web-app | **8080** | Interface : http://localhost:8080 |
| PostgreSQL | 5432 | 4 bases : `auth_db`, `stock_db`, `order_db`, `messaging_db` |
| MongoDB | 27017 | Base `audit_db` |

### Matériel conseillé

| Élément | Minimum | Confortable |
|---|---|---|
| Mémoire vive | 8 Go (lancement en local seulement) | **16 Go** (Docker + IntelliJ) |
| Disque libre | 15 Go | 30 Go |
| Processeur | 4 cœurs avec virtualisation (Intel VT-x / AMD-V) | 6 cœurs ou plus |

Les 9 services Java consomment chacun 250 à 400 Mo : en tout, compter
environ 3,5 Go pour l'application, plus IntelliJ et Docker.

---

## 1. Installer les outils

Installer dans cet ordre. Pour chaque outil, accepter les options par défaut
sauf indication contraire.

### 1.1 Git for Windows

1. Télécharger : https://git-scm.com/download/win (64-bit).
2. Pendant l'installation :
   - éditeur par défaut : *Use Visual Studio Code* ou *Notepad* (au choix) ;
   - *Adjusting the name of the initial branch* : laisser Git décider ;
   - **PATH** : *Git from the command line and also from 3rd-party software* ;
   - **SSH executable** : *Use bundled OpenSSH* ;
   - **Line endings** : *Checkout Windows-style, commit Unix-style* (choix par défaut) ;
   - le reste par défaut.
3. Vérifier dans un **nouveau** PowerShell :
   ```powershell
   git --version
   ```

### 1.2 JDK 17 (Java)

1. Télécharger **Eclipse Temurin 17 (LTS)**, format `.msi`, Windows x64 :
   https://adoptium.net/temurin/releases/?version=17
2. Dans l'installateur, activer **Set JAVA_HOME variable** et
   **Add to PATH** (cliquer sur l'icône et choisir *Will be installed on
   local hard drive*).
3. Vérifier :
   ```powershell
   java -version      # doit afficher 17.x
   echo $env:JAVA_HOME
   ```

> Maven n'a **pas** besoin d'être installé : chaque module contient son
> *Maven Wrapper* (`mvnw` / `mvnw.cmd`) qui télécharge la bonne version.

### 1.3 IntelliJ IDEA

1. Télécharger : https://www.jetbrains.com/idea/download/ — l'édition
   **Ultimate** (gratuite avec la licence étudiante JetBrains) affiche le
   tableau de bord Spring ; la **Community** suffit aussi.
2. Options d'installation : cocher *Add "bin" folder to the PATH*, *.java*
   et *Add "Open Folder as Project"*.

### 1.4 PostgreSQL 16 + pgAdmin 4

1. Télécharger l'installateur EDB : https://www.postgresql.org/download/windows/
   (version **16**).
2. Composants : *PostgreSQL Server*, **pgAdmin 4**, *Command Line Tools*
   (Stack Builder inutile).
3. **Mot de passe du superutilisateur `postgres`** : `Pasword@12`
   (c'est la valeur attendue par défaut par OptiStock ; si vous en choisissez
   un autre, voir §6.6).
4. Port : **5432**. Locale : *Default*.
5. Vérifier : menu Démarrer > *pgAdmin 4* s'ouvre et se connecte au serveur
   « PostgreSQL 16 » avec ce mot de passe.

### 1.5 MongoDB Community Server + Compass

1. Télécharger **MongoDB Community Server** (`.msi`) :
   https://www.mongodb.com/try/download/community (version 7.x).
2. Choisir *Complete*, cocher **Install MongoD as a Service** (démarrage
   automatique) et **Install MongoDB Compass**.
3. Vérifier : ouvrir *MongoDB Compass* > *Add new connection* >
   `mongodb://localhost:27017` > *Connect*.

### 1.6 Docker Desktop

À installer **après** avoir activé la virtualisation (chapitre 2).
Téléchargement : https://www.docker.com/products/docker-desktop/

### 1.7 Outils facultatifs

| Outil | Pourquoi | Lien |
|---|---|---|
| Postman | Tester l'API | https://www.postman.com/downloads/ |
| Node.js 20 LTS | Lancer les tests E2E Playwright | https://nodejs.org |
| VirtualBox | Chapitre 12 (VM Linux) si Hyper-V n'est pas disponible | https://www.virtualbox.org |

---

## 2. Activer la virtualisation (BIOS, WSL 2)

Docker Desktop fait tourner des conteneurs Linux dans une petite machine
virtuelle (WSL 2). Il faut donc que la **virtualisation matérielle** soit
active.

### 2.1 Vérifier si elle est déjà active

1. `Ctrl + Maj + Échap` (Gestionnaire des tâches) > onglet **Performances**
   > **Processeur**.
2. En bas à droite : **Virtualisation : Activé** → passer au §2.3.
   Si « Désactivé » → §2.2.

### 2.2 L'activer dans le BIOS / UEFI

1. Redémarrer le PC et appuyer sur la touche du BIOS pendant le démarrage :
   `F2`, `Suppr`, `F10`, `F12` ou `Échap` selon la marque (Asus : F2/Suppr ;
   Lenovo : F1/F2 ; HP : Échap puis F10 ; Dell : F2 ; MSI : Suppr).
   Alternative sans touche : *Paramètres* > *Système* > *Récupération* >
   *Démarrage avancé* > *Redémarrer maintenant* > *Dépannage* > *Options
   avancées* > *Paramètres du microprogramme UEFI*.
2. Chercher l'option (souvent dans *Advanced*, *CPU Configuration* ou
   *Security*) :
   - processeur Intel : **Intel Virtualization Technology (VT-x)** ;
   - processeur AMD : **SVM Mode** (ou *AMD-V*).
3. La passer à **Enabled**, puis **Save & Exit** (souvent `F10`).
4. Revérifier dans le Gestionnaire des tâches.

### 2.3 Installer WSL 2

Dans un PowerShell **en administrateur** :

```powershell
wsl --install            # active WSL et la plateforme de machine virtuelle, installe Ubuntu
```

Redémarrer le PC. Au redémarrage, une fenêtre Ubuntu demande un nom
d'utilisateur et un mot de passe Linux (à retenir). Puis :

```powershell
wsl --update
wsl --set-default-version 2
wsl -l -v                # Ubuntu doit apparaître avec VERSION 2
```

Si `wsl --install` n'est pas reconnu (ancien Windows 10), activer à la main
dans *Panneau de configuration* > *Programmes* > *Activer ou désactiver des
fonctionnalités Windows* : **Sous-système Windows pour Linux** et
**Plateforme de machine virtuelle**, puis redémarrer et lancer
`wsl --update`.

### 2.4 Installer Docker Desktop

1. Lancer l'installateur, cocher **Use WSL 2 instead of Hyper-V**.
2. Redémarrer si demandé, ouvrir Docker Desktop, accepter les conditions.
3. *Settings* (roue dentée) :
   - *General* : **Use the WSL 2 based engine** coché ;
   - *Resources > WSL integration* : activer l'intégration avec Ubuntu ;
   - (facultatif) limiter la mémoire de WSL : créer le fichier
     `C:\Users\<vous>\.wslconfig` :
     ```ini
     [wsl2]
     memory=8GB
     processors=4
     ```
     puis `wsl --shutdown` et relancer Docker Desktop.
4. Vérifier :
   ```powershell
   docker version
   docker run --rm hello-world     # affiche "Hello from Docker!"
   ```

---

## 3. Configurer Git et créer la clé SSH

### 3.1 Identité Git (une fois)

```powershell
git config --global user.name "Lucas Giacobazzi Gendrau"
git config --global user.email "votre-email-github@exemple.com"
git config --global init.defaultBranch main
git config --global core.autocrlf true
```

### 3.2 Pourquoi une clé SSH ?

Deux usages dans ce projet :

- **vous**, pour cloner et pousser les dépôts sans taper de mot de passe ;
- le **config-server**, qui lit le dépôt privé `OptiStockConfig` en SSH
  (`git@github.com:lucasgendrau-cell/OptiStockConfig.git`) avec la clé
  présente dans `C:\Users\<vous>\.ssh\`.

### 3.3 Générer la clé

```powershell
ssh-keygen -t ed25519 -C "optistock-pc"
```

- Emplacement : appuyer sur **Entrée** (fichier
  `C:\Users\<vous>\.ssh\id_ed25519`).
- **Phrase de passe** : laisser **vide** (deux fois Entrée).
  Raison : le config-server lit la clé lui-même et ne peut pas saisir de
  phrase de passe. C'est acceptable sur un poste de développement personnel ;
  en entreprise on utiliserait une clé dédiée au serveur (§3.6).

Deux fichiers sont créés : `id_ed25519` (**privée, ne jamais la
partager**) et `id_ed25519.pub` (publique, à donner à GitHub).

### 3.4 Démarrer l'agent SSH (PowerShell administrateur)

```powershell
Get-Service ssh-agent | Set-Service -StartupType Automatic
Start-Service ssh-agent
ssh-add $env:USERPROFILE\.ssh\id_ed25519
```

### 3.5 Déclarer la clé sur GitHub

1. Copier la clé publique :
   ```powershell
   Get-Content $env:USERPROFILE\.ssh\id_ed25519.pub | Set-Clipboard
   ```
2. GitHub > photo de profil > **Settings** > **SSH and GPG keys** >
   **New SSH key** ; *Title* : `PC OptiStock` ; *Key type* :
   *Authentication Key* ; coller ; **Add SSH key**.
3. Tester (répondre `yes` à la première question) :
   ```powershell
   ssh -T git@github.com
   # Hi lucasgendrau-cell! You've successfully authenticated, but GitHub does not provide shell access.
   ```

Cette clé, liée à **votre compte**, donne accès à tous vos dépôts, dont
`OptistockFinal` et `OptiStockConfig`.

### 3.6 (Option) Clé de déploiement dédiée au config-server

Plus propre en production : une clé qui ne peut **que lire**
`OptiStockConfig`.

1. `ssh-keygen -t ed25519 -C "config-server" -f $env:USERPROFILE\.ssh\optistock_config`
   (sans phrase de passe).
2. GitHub > dépôt **OptiStockConfig** > *Settings* > **Deploy keys** >
   *Add deploy key* > coller `optistock_config.pub`, **ne pas** cocher
   *Allow write access*.
3. Créer `C:\Users\<vous>\.ssh\config` (fichier sans extension) :
   ```text
   Host github.com
       HostName github.com
       User git
       IdentityFile ~/.ssh/id_ed25519
       IdentityFile ~/.ssh/optistock_config
   ```
   Le config-server (`ignore-local-ssh-settings: false`) lit ce fichier.

---

## 4. Récupérer les projets

```powershell
mkdir C:\dev ; cd C:\dev
git clone git@github.com:lucasgendrau-cell/OptistockFinal.git OptiStock
git clone git@github.com:lucasgendrau-cell/OptiStockConfig.git
cd OptiStock
git checkout master
git log --oneline -5
```

> Évitez les chemins avec espaces ou accents (`C:\dev` est idéal) et les
> dossiers synchronisés par OneDrive.

Contenu de `C:\dev\OptiStock` : 9 modules (`config-server`, `discovery`,
`gateway`, `auth-service`, `stock-service`, `order-service`,
`messaging-service`, `audit-service`, `web-app`), `config-repo/` (copie de
la configuration), `documentation/`, `docker-compose.yml`, `e2e-tests/`.

Pour mettre à jour plus tard : `git pull` dans chaque dossier.

---

## 5. Préparer les bases de données

### 5.1 PostgreSQL : créer les 4 bases avec pgAdmin

1. Ouvrir **pgAdmin 4**, saisir le mot de passe principal de pgAdmin si
   demandé (c'est celui de pgAdmin, pas de PostgreSQL).
2. Panneau de gauche : *Servers* > *PostgreSQL 16* (mot de passe
   `Pasword@12`).
3. Clic droit sur **Databases** > **Create** > **Database…** ;
   *Database* : `auth_db` ; *Owner* : `postgres` ; **Save**.
4. Recommencer pour `stock_db`, `order_db` et `messaging_db`.

Ou en une fois : clic droit sur la base `postgres` > **Query Tool**, coller
puis exécuter (`F5`) :

```sql
CREATE DATABASE auth_db;
CREATE DATABASE stock_db;
CREATE DATABASE order_db;
CREATE DATABASE messaging_db;
```

Les **tables** n'ont pas à être créées : Hibernate les crée au premier
démarrage de chaque service, et les données de démonstration sont insérées
automatiquement.

### 5.2 MongoDB

Rien à créer : la base `audit_db` et la collection `audit_logs` apparaissent
au premier événement d'audit (la première connexion à l'application).
Vérifier seulement que le service tourne : `Win + R` > `services.msc` >
**MongoDB Server** : *En cours d'exécution*.

---

## 6. Ouvrir et configurer le projet dans IntelliJ

### 6.1 Ouvrir

*File* > **Open…** > sélectionner le dossier `C:\dev\OptiStock` > *OK* >
**Trust Project**.

### 6.2 Importer les 9 modules Maven

Chaque service est un projet Maven **indépendant** (pas de `pom.xml` à la
racine). IntelliJ en détecte souvent certains automatiquement (fenêtre
*Maven build scripts found* > *Load*). Pour être sûr de les avoir tous :

1. Ouvrir la fenêtre **Maven** (barre de droite, icône « m »).
2. Bouton **+** (*Add Maven Projects*) > sélectionner les 9 fichiers
   `pom.xml` (un par dossier de service ; `Ctrl` + clic pour en prendre
   plusieurs, ou les ajouter un par un).
3. Les 9 projets apparaissent dans la fenêtre Maven. Cliquer sur
   **Reload All Maven Projects** (flèches circulaires) : IntelliJ télécharge
   les dépendances (plusieurs minutes la première fois).

### 6.3 Choisir le JDK 17

*File* > **Project Structure** (`Ctrl + Alt + Maj + S`) :

- *Project* > **SDK** : `temurin-17` (sinon *Add SDK* > *JDK* > dossier
  `C:\Program Files\Eclipse Adoptium\jdk-17…`) ;
- *Language level* : **17**.

*Settings* (`Ctrl + Alt + S`) > *Build, Execution, Deployment* > *Build
Tools* > **Maven** > *Runner* > **JRE** : *Use Project JDK*.

### 6.4 Lombok

1. *Settings* > **Plugins** : vérifier que **Lombok** est installé et activé
   (fourni par défaut dans les versions récentes).
2. *Settings* > *Build, Execution, Deployment* > *Compiler* > **Annotation
   Processors** : cocher **Enable annotation processing**.

### 6.5 Encodage et fins de ligne

*Settings* > *Editor* > **File Encodings** : *Global* et *Project* en
**UTF-8**. Les sources sont en fins de ligne CRLF (Windows), c'est voulu.

### 6.6 Si votre mot de passe PostgreSQL n'est pas `Pasword@12`

La configuration attend `postgres` / `Pasword@12` par défaut mais lit des
variables d'environnement. Deux possibilités :

- **variables d'environnement** dans chaque configuration de lancement
  (§7.2) : `DB_USERNAME=postgres;DB_PASSWORD=votre_mot_de_passe` ;
- ou modifier la valeur par défaut dans `OptiStockConfig/*.yml`
  (`${DB_PASSWORD:Pasword@12}`), puis *commit* et *push*.

### 6.7 Compiler une première fois

Fenêtre Maven > pour chaque projet : *Lifecycle* > double-clic sur
**package** (ou, plus rapide, dans le terminal intégré `Alt + F12`) :

```powershell
cd C:\dev\OptiStock
foreach ($m in "config-server","discovery","gateway","auth-service","stock-service","order-service","messaging-service","audit-service","web-app") {
  Push-Location $m; .\mvnw.cmd -q -DskipTests package; Pop-Location
}
```

---

## 7. Lancer OptiStock depuis IntelliJ

### 7.1 L'ordre de démarrage (important)

```
1. PostgreSQL + MongoDB (services Windows, déjà démarrés)
2. config-server            → attendre "Started ConfigServerApplication"
3. discovery                → http://localhost:8761 s'affiche
4. auth, stock, order, messaging, audit (en parallèle)
5. gateway
6. web-app                  → http://localhost:8080
```

Les services **ne démarrent pas** si le config-server ne répond pas : ils
n'ont localement que leur nom (`spring.application.name`) et l'adresse du
config-server.

### 7.2 Créer les configurations de lancement

Pour chaque module, ouvrir sa classe `…Application.java`
(ex. `stock-service/src/main/java/com/stock_service/StockServiceApplication.java`)
et cliquer sur la flèche verte ▶ à côté de `main` > *Run*. IntelliJ crée
une configuration par service.

**config-server — choisir son mode :**

| Mode | Quand | Réglage |
|---|---|---|
| **GitHub (SSH)** | Normal : la configuration vient du dépôt `OptiStockConfig`, branche `main` | Aucun réglage (clé SSH du chapitre 3) |
| **native** | Pas d'internet, problème de clé : lit le dossier local `config-repo/` | *Run* > *Edit Configurations…* > `ConfigServerApplication` > **Active profiles** : `native` |

Vérifier le config-server dans le navigateur :
http://localhost:8888/stock-service/default → un JSON contenant
`"server.port": 8082`.

### 7.3 Tout lancer en un clic : configuration composée

1. *Run* > **Edit Configurations…** > **+** > **Compound**.
2. Nom : `OptiStock - tout`.
3. Ajouter dans l'ordre : `ConfigServerApplication`, `DiscoveryApplication`,
   `AuthServiceApplication`, `StockServiceApplication`,
   `OrderServiceApplication`, `MessagingServiceApplication`,
   `AuditServiceApplication`, `GatewayApplication`, `WebAppApplication`.
4. *OK*. La configuration composée lance tout en même temps : les services
   qui démarrent avant que le config-server soit prêt s'arrêtent en erreur
   (*Connection refused 8888*). Il suffit de les **relancer** une fois le
   config-server démarré.

Méthode la plus fiable : lancer **config-server** et **discovery** à la
main, attendre 15 secondes, puis lancer le reste.

### 7.4 Le tableau de bord « Services »

`Alt + 8` (*View* > *Tool Windows* > **Services**) > *Add service* >
*Run Configuration Type* > *Spring Boot* (Ultimate) ou *Application*
(Community) : tous les services apparaissent dans une seule fenêtre, avec
leurs journaux, et se démarrent / s'arrêtent en un clic.

### 7.5 Vérifier que tout est démarré

1. http://localhost:8761 (Eureka) > *Instances currently registered* :
   **AUDIT-SERVICE, AUTH-SERVICE, GATEWAY, MESSAGING-SERVICE, ORDER-SERVICE,
   STOCK-SERVICE, WEB-APP** (7 lignes).
2. http://localhost:8080 → page de connexion.

> Juste après le démarrage, attendre 10 à 20 secondes avant de naviguer :
> les services doivent se découvrir mutuellement. Un « Service
> indisponible » à ce moment est normal et disparaît tout seul.

---

## 8. Utiliser l'application, l'API et les tests

### 8.1 Comptes de démonstration

| Identifiant | Mot de passe | Rôle | À tester |
|---|---|---|---|
| `admin` | `changeit` | ADMIN | Comptes, journal d'audit, tout le reste |
| `manager` | `manager123` | MANAGER | Produits, transferts, inventaires, commandes |
| `employe` | `employe123` | EMPLOYE | Entrées / sorties, messagerie vers le manager |
| `fournisseur` | `fournisseur123` | FOURNISSEUR | Portail d'« Acme Industrie », expédition des commandes |

**Changer le mot de passe `admin`** dès la première connexion en dehors d'une
démonstration : *Comptes* > `admin` > *Modifier* > nouveau mot de passe.

### 8.2 Parcours de démonstration conseillé

1. `admin` : *Tableau de bord* → alertes ; *Produits* → modifier un produit ;
   *Référentiels* → tenter de supprimer « Visserie » (refus expliqué).
2. `employe` : *Stock* → sortie de 999 unités (refusée) puis de 5 (acceptée) ;
   *Mouvements* → la sortie apparaît avec son nom.
3. `manager` : *Tableau de bord* → **Commander** sur une alerte ; la commande
   est créée avec le bon fournisseur.
4. `fournisseur` : *Mon portail* ; *Commandes* → **Marquer expédiée** ;
   essayer `http://localhost:8080/portail/2` → refusé.
5. `admin` : *Journal d'audit* → toutes ces actions sont tracées.

### 8.3 Tester l'API avec Postman

1. **Connexion** : `POST http://localhost:8222/api/auth/login`, onglet
   *Body* > *raw* > *JSON* :
   ```json
   { "username": "manager", "password": "manager123" }
   ```
   → copier la valeur de `token` dans la réponse.
2. **Appels protégés** : onglet *Authorization* > *Type* : **Bearer Token**
   > coller le jeton. Exemples :
   - `GET http://localhost:8222/api/products`
   - `GET http://localhost:8222/api/stocks`
   - `POST http://localhost:8222/api/stocks/exits` avec
     `{"productId":1,"locationId":1,"quantity":2,"reason":"test Postman"}`
3. Astuce : créer une *Collection* « OptiStock » avec une variable `token`,
   et dans le *Tests* de la requête de connexion :
   `pm.collectionVariables.set("token", pm.response.json().token);` puis
   utiliser `{{token}}` dans *Authorization*.

Sans jeton : **401** ; avec un rôle insuffisant : **403** — c'est normal.

### 8.4 Lancer les tests

Dans le terminal IntelliJ, par module :

```powershell
cd C:\dev\OptiStock\stock-service
.\mvnw.cmd verify          # compile + tests (PostgreSQL et MongoDB doivent tourner)
```

Ou dans IntelliJ : clic droit sur le dossier `src/test/java` > **Run 'All
Tests'** (barre verte = réussi). Total attendu sur les 9 modules :
**75 tests, 0 échec**.

Tests de bout en bout (application démarrée, Node.js installé) :

```powershell
cd C:\dev\OptiStock\e2e-tests
npm install
npx playwright install chromium
npm test                    # RESULTAT : 72/72 verifications OK
```

> Le parcours E2E crée des données (produit `JT-12`, fournisseur
> « Hydro Sud », compte `f.hydro`). Pour le relancer, repartir de bases
> vides (§9.4).

---

## 9. Explorer les données avec pgAdmin et Compass

### 9.1 pgAdmin : voir les tables

*Servers* > *PostgreSQL 16* > *Databases* > `stock_db` > *Schemas* >
*public* > **Tables** : `category`, `location`, `movement`, `product`,
`stock`, `supplier`. Clic droit sur une table > **View/Edit Data** > *All
Rows*.

### 9.2 Requêtes utiles (Query Tool sur `stock_db`)

```sql
-- Stock total par produit et alerte de seuil
SELECT p.reference, p.name, COALESCE(SUM(s.quantity), 0) AS total, p.minimum_quantity,
       COALESCE(SUM(s.quantity), 0) < p.minimum_quantity AS en_alerte
FROM product p LEFT JOIN stock s ON s.product_id = p.id
GROUP BY p.id ORDER BY en_alerte DESC, p.reference;

-- Les 20 derniers mouvements avec leur auteur
SELECT m.movement_date, p.reference, m.type, m.quantity, m.reason, m.username
FROM movement m JOIN product p ON p.id = m.product_id
ORDER BY m.movement_date DESC LIMIT 20;

-- Stock par emplacement (avec la colonne de verrouillage optimiste)
SELECT p.reference, l.name AS emplacement, s.quantity, s.version
FROM stock s JOIN product p ON p.id = s.product_id JOIN location l ON l.id = s.location_id;
```

Sur `auth_db` :

```sql
SELECT id, username, email, role, enabled, fournisseur_ref_id FROM app_user;
-- la colonne password contient une empreinte BCrypt ($2a$10$...), jamais le mot de passe
```

Sur `order_db` : `SELECT * FROM purchase_order ORDER BY order_date DESC;`

### 9.3 Voir le schéma (ERD)

Clic droit sur `stock_db` > **ERD For Database** : pgAdmin dessine les
tables et leurs clés étrangères (c'est le MLD/MPD du dossier).

### 9.4 Repartir de bases vides

Arrêter tous les services, puis dans le Query Tool de la base `postgres` :

```sql
DROP DATABASE auth_db;  CREATE DATABASE auth_db;
DROP DATABASE stock_db; CREATE DATABASE stock_db;
DROP DATABASE order_db; CREATE DATABASE order_db;
DROP DATABASE messaging_db; CREATE DATABASE messaging_db;
```

et dans Compass : base `audit_db` > icône corbeille (*Drop database*).
Au redémarrage, les données de démonstration sont recréées.

### 9.5 Sauvegarder / restaurer avec pgAdmin

- **Sauvegarde** : clic droit sur `stock_db` > **Backup…** > *Format* :
  *Custom* > fichier `stock_db.backup` > *Backup*.
- **Restauration** : clic droit sur une base vide > **Restore…** >
  choisir le fichier.

### 9.6 MongoDB Compass : le journal d'audit

1. Connexion `mongodb://localhost:27017` > base **audit_db** > collection
   **audit_logs**.
2. Onglet *Documents* : un document par action (connexion, création,
   modification, changement de statut, opération de stock).
3. Barre **Filter** (syntaxe JSON), puis *Find* :
   ```json
   { "username": "manager" }
   { "action": "STATUS_CHANGE" }
   { "entity": "PRODUCT", "action": "DELETE" }
   ```
   *Sort* : `{ "timestamp": -1 }` pour les plus récents en premier.
4. Onglet **Aggregations** — nombre d'actions par utilisateur :
   ```json
   [ { "$group": { "_id": "$username", "actions": { "$sum": 1 } } },
     { "$sort": { "actions": -1 } } ]
   ```
5. Onglet **Schema** > *Analyze* : montre la structure variable du champ
   `details` (c'est l'argument du choix NoSQL).

---

## 10. Docker : lancer toute la pile en conteneurs

Docker Compose démarre **11 conteneurs** : PostgreSQL, MongoDB,
config-server (mode `native`, lit `config-repo/`), discovery, les 5 services,
le gateway et la web-app. Rien d'autre à installer que Docker Desktop.

### 10.1 Libérer les ports

Les conteneurs PostgreSQL et MongoDB publient les ports **5432** et
**27017**, déjà utilisés par les installations Windows. Avant de lancer
Docker, arrêter les services locaux (PowerShell **administrateur**) :

```powershell
Stop-Service postgresql-x64-16
Stop-Service MongoDB
# pour les relancer plus tard : Start-Service postgresql-x64-16 ; Start-Service MongoDB
```

Arrêter aussi tous les services lancés depuis IntelliJ (ports 8080, 8222…).

### 10.2 Préparer le fichier `.env`

```powershell
cd C:\dev\OptiStock
Copy-Item .env.example .env
notepad .env
```

Valeurs à vérifier : `DB_PASSWORD` (mot de passe du PostgreSQL **du
conteneur**, libre), `JWT_SECRET`, `ADMIN_SEED_PASSWORD`, `DEMO_DATA=true`
pour la démonstration. Générer un secret JWT neuf :

```powershell
[Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 }))
```

### 10.3 Construire et démarrer

```powershell
docker compose up -d --build
```

- `--build` construit les 9 images (chaque Dockerfile compile son module
  avec Maven **dans** un conteneur) : **10 à 20 minutes** la première fois,
  quelques secondes ensuite grâce au cache.
- `-d` rend la main (les conteneurs tournent en arrière-plan).

Suivre l'avancement :

```powershell
docker compose ps                    # état ; config-server, discovery, gateway doivent être "healthy"
docker compose logs -f stock-service # journaux d'un service (Ctrl+C pour quitter)
```

Dans **Docker Desktop** > *Containers* > `optistock…` : chaque conteneur,
ses journaux (*Logs*), son terminal (*Exec*) et ses statistiques.

Quand Eureka (http://localhost:8761) liste 7 applications :
http://localhost:8080 — mêmes comptes que §8.1. L'API reste sur
http://localhost:8222.

### 10.4 Se connecter aux bases des conteneurs

- **pgAdmin** : clic droit *Servers* > *Register* > *Server…* ; *Name* :
  `OptiStock Docker` ; onglet *Connection* : *Host* `localhost`, *Port*
  `5432`, *Username* `postgres`, *Password* = `DB_PASSWORD` du `.env`.
- **Compass** : `mongodb://localhost:27017` (le local étant arrêté, c'est
  celui du conteneur).

### 10.5 Commandes du quotidien

| Besoin | Commande |
|---|---|
| Arrêter (garde les données) | `docker compose down` |
| Arrêter et **effacer les bases** | `docker compose down -v` |
| Redémarrer un service | `docker compose restart stock-service` |
| Reconstruire après une modification du code | `docker compose up -d --build stock-service` |
| Ouvrir un terminal dans un conteneur | `docker compose exec stock-service sh` |
| Lancer psql dans le conteneur | `docker compose exec postgres psql -U postgres -d stock_db` |
| Voir la consommation | `docker stats` |
| Faire le ménage (images inutilisées) | `docker system prune` |

### 10.6 Changer la configuration

En Docker, le config-server lit `C:\dev\OptiStock\config-repo` (monté en
lecture seule). Modifier un fichier `.yml` puis
`docker compose restart <service>`. Les variables du `.env` restent
prioritaires.

---

## 11. Construire, publier et déployer les images

### 11.1 Construire une image seule

```powershell
cd C:\dev\OptiStock
docker build -t optistock/stock-service:1.0 ./stock-service
docker images optistock/*
```

Le Dockerfile est **multi-étapes** : une étape `eclipse-temurin:17-jdk`
compile, l'image finale `eclipse-temurin:17-jre-alpine` ne contient que le
JRE et le `.jar`, exécuté par un utilisateur non administrateur.

### 11.2 Lancer une image seule (pour comprendre)

Un service seul a besoin du config-server et des bases : la façon simple est
de le brancher sur le réseau de la pile Compose déjà démarrée.

```powershell
docker network ls                       # repérer optistock_default (nom du dossier + _default)
docker run --rm -p 9082:8082 --network optistock_default `
  -e CONFIG_SERVER_URL=http://config-server:8888 `
  -e EUREKA_URL=http://discovery:8761/eureka/ `
  -e DB_HOST=postgres -e DB_PASSWORD=<DB_PASSWORD du .env> `
  -e MONGO_HOST=mongodb `
  optistock/stock-service:1.0
```

Une seconde instance de stock-service démarre, s'enregistre dans Eureka
(deux lignes STOCK-SERVICE) et le gateway répartit les appels entre les deux :
c'est la **mise à l'échelle horizontale**. `Ctrl + C` l'arrête.

### 11.3 Publier les images sur un registre

**Option A — Docker Hub** (compte gratuit sur https://hub.docker.com) :

```powershell
docker login
foreach ($m in "config-server","discovery","gateway","auth-service","stock-service","order-service","messaging-service","audit-service","web-app") {
  docker build -t <votre-pseudo-dockerhub>/optistock-${m}:1.0 ./$m
  docker push <votre-pseudo-dockerhub>/optistock-${m}:1.0
}
```

**Option B — GitHub Container Registry** (images à côté du code) :

1. GitHub > *Settings* > *Developer settings* > *Personal access tokens* >
   *Tokens (classic)* > *Generate* avec les droits `write:packages`.
2. Puis :
   ```powershell
   $env:CR_PAT = "<le jeton>"
   $env:CR_PAT | docker login ghcr.io -u lucasgendrau-cell --password-stdin
   docker tag optistock/stock-service:1.0 ghcr.io/lucasgendrau-cell/optistock-stock-service:1.0
   docker push ghcr.io/lucasgendrau-cell/optistock-stock-service:1.0
   ```
3. Les images apparaissent dans l'onglet **Packages** du profil GitHub.

### 11.4 Déployer avec les images publiées

Sur la machine cible, on n'a plus besoin du code : dans une copie de
`docker-compose.yml`, remplacer chaque `build: ./xxx` par
`image: <registre>/optistock-xxx:1.0`, puis :

```powershell
docker compose pull
docker compose up -d
```

---

## 12. Déployer dans une machine virtuelle Linux

Objectif : simuler un **serveur de production** sur votre PC, puis accéder à
OptiStock depuis Windows comme depuis un autre poste.

### 12.1 Virtualisation : VM ou conteneur ?

| | Machine virtuelle | Conteneur Docker |
|---|---|---|
| Contient | Un système complet (noyau + OS) | Une application et ses dépendances |
| Démarrage | Minutes | Secondes |
| Isolation | Forte (matérielle) | Processus (noyau partagé) |
| Usage ici | Simuler le serveur | Empaqueter chaque service |

En production, on combine souvent les deux : des conteneurs **dans** une VM
(serveur cloud).

### 12.2 Créer la VM

**Avec Hyper-V** (Windows Pro / Éducation / Entreprise) :

1. *Activer ou désactiver des fonctionnalités Windows* > cocher
   **Hyper-V** > redémarrer.
2. **Gestionnaire Hyper-V** > *Création rapide…* > **Ubuntu 22.04 LTS** >
   *Créer une machine virtuelle* > *Se connecter* > *Démarrer*.
3. *Paramètres* de la VM : **8 Go** de mémoire, **4** processeurs virtuels,
   commutateur réseau *Default Switch*.

**Avec VirtualBox** (toutes éditions de Windows) :

1. Télécharger l'ISO **Ubuntu Server 22.04 LTS** (https://ubuntu.com/download/server).
2. VirtualBox > *Nouvelle* : nom `optistock-srv`, type Linux / Ubuntu 64-bit,
   **8192 Mo**, **4 CPU**, disque **30 Go** ; lier l'ISO, démarrer et
   installer (cocher *Install OpenSSH server*).
3. *Configuration* > *Réseau* > *Carte 1* : **Accès par pont** (la VM obtient
   une adresse sur votre réseau), ou *NAT* avec redirection des ports
   8080 et 8222.

### 12.3 Installer Docker dans la VM

Dans le terminal de la VM (ou en SSH depuis Windows :
`ssh <utilisateur>@<ip-de-la-vm>` ; l'adresse s'obtient avec `ip a` dans la
VM) :

```bash
sudo apt update && sudo apt -y upgrade
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER && newgrp docker
docker run --rm hello-world
sudo apt -y install git
```

### 12.4 Récupérer et lancer OptiStock dans la VM

```bash
ssh-keygen -t ed25519 -C "optistock-vm"     # puis déclarer ~/.ssh/id_ed25519.pub sur GitHub (§3.5)
ssh -T git@github.com
git clone git@github.com:lucasgendrau-cell/OptistockFinal.git optistock
cd optistock
cp .env.example .env && nano .env            # mots de passe et secret de production, DEMO_DATA=false
docker compose up -d --build
docker compose ps
```

Depuis Windows : http://<ip-de-la-vm>:8080 (et l'API sur `:8222`).

### 12.5 Durcir comme un vrai serveur

```bash
# pare-feu : n'ouvrir que SSH et le web
sudo ufw allow OpenSSH
sudo ufw allow 8080/tcp
sudo ufw enable
# redemarrage automatique des conteneurs : ajouter "restart: unless-stopped"
# a chaque service du docker-compose.yml, puis : docker compose up -d
```

Pour aller plus loin (serveur exposé sur internet) : un nom de domaine, un
reverse proxy **HTTPS** (Caddy ou Nginx + Let's Encrypt) devant le port
8080, ne plus publier 5432, 27017, 8761 et 8888, une sauvegarde
quotidienne (`docker compose exec postgres pg_dumpall -U postgres > sauvegarde.sql`).

---

## 13. Dépannage

| Symptôme | Cause probable | Solution |
|---|---|---|
| `Permission denied (publickey)` | Clé non déclarée sur GitHub ou agent arrêté | §3.4 et §3.5, puis `ssh -T git@github.com` |
| Un service s'arrête : *Could not locate PropertySource* / *Connection refused 8888* | config-server pas démarré ou en erreur | Démarrer config-server d'abord ; tester http://localhost:8888/stock-service/default |
| config-server : *Auth fail* / *Cannot clone or checkout repository* | Clé SSH absente, protégée par une phrase de passe ou sans accès au dépôt | Clé sans phrase de passe (§3.3) ; `ssh -T git@github.com` ; sinon profil **native** (§7.2) |
| config-server : *No such label: main* | Branche du dépôt de configuration différente | Le dépôt `OptiStockConfig` doit avoir une branche `main` |
| *password authentication failed for user "postgres"* | Mot de passe différent de `Pasword@12` | §6.6 |
| *database "stock_db" does not exist* | Bases non créées | §5.1 |
| Lombok : *cannot find symbol getXxx()* | Traitement des annotations désactivé | §6.4, puis *Build* > *Rebuild Project* |
| *Port 8080 was already in use* | Une instance tourne déjà (IntelliJ ou Docker) | Arrêter l'autre instance ; `netstat -ano \| findstr :8080` puis `taskkill /PID <pid> /F` |
| Page « Service indisponible » juste après le démarrage | Les services ne se sont pas encore découverts | Attendre 10 à 20 s, recharger |
| Retour constant à la page de connexion | Session expirée (1 h) ou secret JWT différent entre services | Se reconnecter ; un seul `JWT_SECRET` partout |
| Docker : *WSL 2 installation is incomplete* | WSL non installé ou pas à jour | `wsl --install` / `wsl --update` (§2.3) |
| Docker : *Virtualization support not detected* | VT-x / SVM désactivé | §2.2 |
| `docker compose up` : *port is already allocated* (5432/27017) | PostgreSQL ou MongoDB Windows en marche | §10.1 |
| Conteneur PostgreSQL : *password authentication failed* après changement du `.env` | Le volume garde l'ancien mot de passe | `docker compose down -v` (efface les données) puis relancer |
| Build Docker très lent / *no space left on device* | Cache plein | `docker system prune -a` ; augmenter le disque dans *Settings > Resources* |
| Mémoire saturée | Trop de services + IntelliJ + Docker | Fichier `.wslconfig` (§2.4), fermer ce qui ne sert pas |

---

## 14. Check-list finale

- [ ] Virtualisation **Activé** dans le Gestionnaire des tâches
- [ ] `git --version`, `java -version` (17), `docker version` répondent
- [ ] `ssh -T git@github.com` → *Hi lucasgendrau-cell!*
- [ ] `C:\dev\OptiStock` et `C:\dev\OptiStockConfig` clonés
- [ ] 4 bases créées dans pgAdmin ; MongoDB démarré
- [ ] 9 projets Maven chargés dans IntelliJ, JDK 17, Lombok activé
- [ ] http://localhost:8888/stock-service/default renvoie la configuration
- [ ] http://localhost:8761 liste 7 applications
- [ ] Connexion `admin` sur http://localhost:8080
- [ ] Postman : login puis `GET /api/products` avec le jeton
- [ ] Données visibles dans pgAdmin (`stock_db`) et Compass (`audit_db.audit_logs`)
- [ ] `mvnw verify` : 75 tests au vert
- [ ] `docker compose up -d --build` : 11 conteneurs, application sur 8080
- [ ] (Option) image publiée sur un registre, VM Linux opérationnelle
