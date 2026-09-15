# OptiStock — Lancement avec Docker Compose

## Prealable important

Ce `docker-compose.yml` et ces `Dockerfile` ont ete ecrits sans acces a un
demon Docker ni a Maven Central (environnement de generation restreint en
reseau). Rien n'a ete construit ni execute reellement avant de te les
livrer. **A verifier chez toi en premier**, avant tout autre travail sur le
projet.

## Demarrage

```bash
cp .env.example .env      # puis modifier au moins JWT_SECRET pour autre chose qu'une demo locale
docker compose up -d --build
```

Le tout premier build va reconstruire les 9 images (chacune compile son
propre `pom.xml` via le Maven wrapper `./mvnw` a l'interieur du conteneur) :
compter plusieurs minutes selon la machine et la connexion.

## Verifier que tout tourne

```bash
docker compose ps
```

Tous les services doivent finir en `healthy` (config-server et discovery en
premier, les autres suivent). En cas de blocage, regarder les logs d'un
service precis :

```bash
docker compose logs -f auth-service
```

## Points d'entree

- Eureka (liste des services enregistres) : http://localhost:8761
- API (via le gateway) : http://localhost:8080/api/...
- Application web : http://localhost:8090

Seuls `config-server`, `discovery`, `gateway` et `web-app` publient un port
sur la machine hote. Les 5 microservices metier (auth/stock/order/messaging/
audit) ne sont volontairement PAS exposes a l'exterieur : ils ne sont
joignables que depuis les autres conteneurs, via le reseau Docker interne
(coherent avec "un seul point d'entree, le gateway"). Pour deboguer l'un
d'eux directement depuis ta machine, decommenter sa ligne `ports:` dans
`docker-compose.yml`.

## Tester le flux complet

```bash
# 1. Login (le compte admin est cree automatiquement par auth-service au
#    premier demarrage)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"changeit"}'

# 2. Recuperer le token de la reponse, puis :
curl http://localhost:8080/api/products \
  -H "Authorization: Bearer <TOKEN>"
```

Ou plus simplement : ouvrir http://localhost:8090/login dans un navigateur.

## Base de donnees

Une seule instance PostgreSQL heberge 4 bases distinctes (`auth_db`,
`stock_db`, `order_db`, `messaging_db`), creees automatiquement au tout
premier demarrage via `infra/postgres/init-databases.sql`. C'est une
simplification assumee pour la demo : chaque service ne se connecte qu'a
"sa" base et aucune FK physique ne traverse les bases (cf.
`optistock-mcd-mld-mpd.md`), mais il s'agit d'une seule instance/un seul
serveur Postgres plutot que quatre isoles. Une vraie isolation
infrastructure (un serveur par service) serait l'etape suivante en
production.

## Tout arreter / repartir de zero

```bash
docker compose down          # arrete les conteneurs, garde les donnees
docker compose down -v       # arrete ET supprime les volumes (repart a zero)
```

## Ce que ce compose ne fait PAS (encore)

- Pas de reverse-proxy / TLS devant `web-app`/`gateway`
- Pas de limites memoire/CPU par conteneur
- Pas d'orchestration multi-machines (c'est du docker-compose, pas du
  Kubernetes) — largement suffisant pour une soutenance CDA, pas pour de la
  prod
