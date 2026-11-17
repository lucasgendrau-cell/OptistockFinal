# OptiStock — Lancement avec Docker Compose

## Démarrage

```bash
cp .env.example .env          # adapter JWT_SECRET, DB_PASSWORD... (facultatif en démo)
docker compose up -d --build  # premier build : plusieurs minutes (9 images Maven)
```

Ouvrir **http://localhost:8080** — comptes de démonstration :

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `admin` | `changeit` | ADMIN |
| `manager` | `manager123` | MANAGER |
| `employe` | `employe123` | EMPLOYE |
| `fournisseur` | `fournisseur123` | FOURNISSEUR (fournisseur n°1 « Acme Industrie ») |

## Ce que fait le compose

| Conteneur | Port hôte | Rôle |
|---|---|---|
| postgres | 5432 | 4 bases (`infra/postgres/init-databases.sql`) |
| mongodb | 27017 | base `audit_db` |
| config-server | 8888 | profil **native** : lit `./config-repo` monté en lecture seule |
| discovery | 8761 | annuaire Eureka (console : http://localhost:8761) |
| gateway | 8222 | API REST (Postman : `POST http://localhost:8222/api/auth/login`) |
| web-app | 8080 | interface Thymeleaf |
| auth / stock / order / messaging / audit | — | non publiés : joignables uniquement via le gateway |

Ordre garanti par les `healthcheck` + `depends_on` : bases → config-server →
discovery → services métier et gateway → web-app.

## Vérifier

```bash
docker compose ps                                   # config-server, discovery, gateway : healthy
curl http://localhost:8888/stock-service/default    # configuration servie
curl http://localhost:8761/eureka/apps              # 7 applications enregistrées
docker compose logs -f stock-service                # journaux d'un service
```

Parcours fonctionnel automatique (72 vérifications) : voir `e2e-tests/README.md`.

## Dépannage

| Symptôme | Cause probable | Solution |
|---|---|---|
| Un service redémarre en boucle | config-server pas prêt | attendre ; vérifier `docker compose logs config-server` |
| `503` juste après le démarrage | cache Eureka (≤ 10 s) | réessayer quelques secondes plus tard |
| Erreur d'authentification PostgreSQL | volume créé avec un autre mot de passe | `docker compose down -v` puis relancer |
| Port déjà utilisé | PostgreSQL/Mongo local déjà lancé | arrêter le service local ou changer le port publié |

## Arrêter

```bash
docker compose down        # conserve les données
docker compose down -v     # supprime aussi les volumes (bases remises à zéro)
```

## Vérification effectuée
Le câblage complet du compose (variables, configuration `native`, réseau
interne, script SQL, ordre de démarrage, ports) a été exécuté sur des bases
vides : 11 conteneurs démarrés, 7 services enregistrés dans Eureka et
**72/72 vérifications E2E réussies**. L'étape « build Maven dans le
conteneur » des Dockerfile n'a pas pu être exécutée dans l'environnement de
vérification (pas de réseau dans les conteneurs de build) : elle l'est par le
job `docker-build` de la CI GitHub Actions.
