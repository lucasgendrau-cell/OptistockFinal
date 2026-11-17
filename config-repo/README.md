# OptiStockConfig — configuration centralisée d'OptiStock

Ce dossier est le **contenu du dépôt Git `OptiStockConfig`** lu par le
`config-server` (Spring Cloud Config). Au démarrage, chaque microservice
appelle `http://localhost:8888/<nom-du-service>/default` et reçoit
`application.yml` + `<nom-du-service>.yml`.

| Fichier | Service | Contenu |
|---|---|---|
| `application.yml` | tous | Eureka, secret JWT, actuator |
| `auth-service.yml` | auth-service | port 8081, base `auth_db`, comptes seed |
| `stock-service.yml` | stock-service | port 8082, base `stock_db`, données de démo |
| `order-service.yml` | order-service | port 8083, base `order_db` |
| `messaging-service.yml` | messaging-service | port 8084, base `messaging_db` |
| `audit-service.yml` | audit-service | port 8085, MongoDB `audit_db` |
| `gateway.yml` | gateway | port **8222**, actuator mappings |
| `web-app.yml` | web-app | port **8080** |

`config-server` et `discovery` gardent leur configuration en local (ce sont
eux qui démarrent en premier).

## Publier ce dossier sur GitHub (SSH)

```bash
# 1. Clé SSH dédiée (une seule fois)
ssh-keygen -t ed25519 -C "optistock-config" -f ~/.ssh/id_ed25519
# 2. GitHub > dépôt OptiStockConfig > Settings > Deploy keys > Add deploy key
#    coller ~/.ssh/id_ed25519.pub (lecture seule suffit pour config-server)
# 3. Vérifier
ssh -T git@github.com        # -> "Hi ...! You've successfully authenticated"
# 4. Publier (branche master, celle lue par config-server)
cd config-repo
git init -b master
git add . && git commit -m "Configuration OptiStock"
git remote add origin git@github.com:lucasgendrau-cell/OptiStockConfig.git
git push -u origin master
```

## Vérifier
```bash
curl http://localhost:8888/stock-service/default   # JSON des propriétés servies
```

## Sans GitHub (secours, Docker, CI)
Le config-server sait aussi lire **ce dossier local** avec le profil `native` :
```bash
cd config-server
./mvnw spring-boot:run -Dspring-boot.run.profiles=native
# IntelliJ : Run configuration > Active profiles : native
```

## Valeurs surchargeables par variables d'environnement
`EUREKA_URL`, `JWT_SECRET`, `DB_HOST`, `DB_PORT`, `DB_USERNAME`, `DB_PASSWORD`,
`MONGO_HOST`, `MONGO_PORT`, `ADMIN_SEED_PASSWORD`, `DEMO_DATA` (true/false).
