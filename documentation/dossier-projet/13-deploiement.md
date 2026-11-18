# Déploiement et démarche DevOps

## Environnements

| Environnement | Lancement | Configuration |
|---|---|---|
| Développement | IntelliJ, 9 configurations de lancement | config-server sur le dépôt GitHub `OptiStockConfig` (SSH) ou profil `native` |
| Intégration continue | GitHub Actions | Tests autonomes (`src/test/resources/application.yaml`), conteneurs PostgreSQL/MongoDB de service |
| Démonstration / recette | `docker compose up -d --build` | config-server en profil `native` sur `./config-repo` monté en lecture seule, secrets dans `.env` |
| Production (cible) | Mêmes images derrière un reverse proxy HTTPS | Variables d'environnement / gestionnaire de secrets, `DEMO_DATA=false` |

## Configuration centralisée

```mermaid
flowchart LR
    subgraph GitHub
      R[(OptiStockConfig<br/>branche main<br/>application.yml + 7 fichiers)]
    end
    CS[config-server :8888] -->|SSH, clé de déploiement<br/>lecture seule| R
    CS -. profil native .-> L[(dossier config-repo/)]
    S1[stock-service] -->|GET /stock-service/default| CS
    S2[gateway] -->|GET /gateway/default| CS
    S3[...] --> CS
```

Le config-server ne « pousse » rien : chaque service tire sa
configuration au démarrage. Le dépôt contient les ports, les URL de base,
l'adresse d'Eureka et le secret JWT sous forme d'expressions
`${VARIABLE:valeur_par_défaut}`. Avantages :

- une seule source de vérité (fini les secrets dupliqués dans 7 fichiers) ;
- un changement de configuration ne nécessite pas de recompiler ;
- historique Git de chaque modification de configuration ;
- la même configuration sert en local, en Docker et en CI, seules les
  variables d'environnement changent.

## Conteneurisation

### Dockerfile multi-étapes (exemple : auth-service)

```dockerfile
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline || true   # couche de dépendances en cache
COPY src ./src
RUN ./mvnw -q -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine                                  # image finale légère (JRE seul)
RUN apk add --no-cache curl && addgroup -S spring && adduser -S spring -G spring
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN chown spring:spring app.jar
USER spring:spring                                                  # pas d'exécution en root
EXPOSE 8081
HEALTHCHECK --interval=15s --timeout=5s --start-period=40s --retries=8 \
    CMD curl -f http://localhost:8081/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

| Bonne pratique | Application |
|---|---|
| Multi-étapes | Le JDK et Maven ne sont pas dans l'image finale (taille, surface d'attaque) |
| Cache de couches | Les dépendances sont téléchargées avant la copie des sources |
| Utilisateur non privilégié | `USER spring` |
| Sonde de santé | `HEALTHCHECK` sur `actuator/health`, utilisée par Compose |
| Image de base officielle et minimale | `eclipse-temurin:17-jre-alpine` |

### Docker Compose

Le fichier `docker-compose.yml` décrit 11 conteneurs : PostgreSQL (4 bases
créées par `infra/postgres/init-databases.sql`), MongoDB, config-server,
discovery, les 5 services métier, le gateway et la web-app. L'ordre de
démarrage est garanti par `depends_on: condition: service_healthy` : bases →
config-server → discovery → services → gateway → web-app.

```yaml
x-service-env: &service-env              # bloc partagé par tous les services
  CONFIG_SERVER_URL: http://config-server:8888
  EUREKA_URL: http://discovery:8761/eureka/
  JWT_SECRET: ${JWT_SECRET:-…}
  DB_HOST: postgres
  DB_USERNAME: ${DB_USERNAME:-postgres}
  DB_PASSWORD: ${DB_PASSWORD:-…}
  MONGO_HOST: mongodb

services:
  config-server:
    build: ./config-server
    environment:
      SPRING_PROFILES_ACTIVE: native
      CONFIG_NATIVE_LOCATIONS: file:/config-repo/
    volumes:
      - ./config-repo:/config-repo:ro
  stock-service:
    build: ./stock-service
    environment: *service-env
    depends_on:
      config-server: { condition: service_healthy }
      discovery:     { condition: service_healthy }
      postgres:      { condition: service_healthy }
```

Seuls la web-app (8080), le gateway (8222), Eureka (8761) et le
config-server (8888) publient un port : les services métier ne sont
accessibles que par le réseau interne Docker.

**Vérification réalisée :** la pile complète a été lancée par Compose sur
des bases vides : 11 conteneurs démarrés, 7 applications enregistrées dans
Eureka, 72/72 vérifications E2E réussies.

## Intégration continue (GitHub Actions)

::: paysage
```mermaid
flowchart LR
    P[push / pull request] --> B
    subgraph B[build-and-test × 9 modules en parallèle]
      B1[JDK 17 + cache Maven] --> B2[./mvnw verify<br/>compilation + 75 tests<br/>PostgreSQL & MongoDB de service] --> B3[rapports Surefire]
    end
    B --> D[docker-build × 9<br/>chaque image doit se construire]
    D --> E[e2e<br/>docker compose up --build<br/>attente des healthchecks<br/>Playwright 72 vérifications<br/>captures en artefact]
    B --> S[sonar-analysis × 9<br/>si SONAR_ORGANIZATION défini]
```
:::

| Job | Rôle | Échec si… |
|---|---|---|
| build-and-test | Matrice des 9 modules : compile et exécute les tests sur de vraies bases | un test échoue ou ne compile pas |
| docker-build | Construit chaque image | un Dockerfile est cassé |
| e2e | Lance toute la pile et rejoue le parcours utilisateur | une fonctionnalité est régressée |
| sonar-analysis | Analyse statique (qualité, sécurité, couverture) | le seuil de qualité SonarCloud (quality gate) n'est pas atteint |

Cette chaîne matérialise la démarche DevOps : **chaque modification est
automatiquement compilée, testée, empaquetée et validée fonctionnellement**
avant d'être fusionnée. L'étape suivante (déploiement continu) consisterait
à pousser les images dans un registre (GitHub Container Registry) puis à les
déployer sur un serveur après validation.

## Procédure de déploiement

1. Cloner le dépôt ; `cp .env.example .env` ; renseigner un `JWT_SECRET`
   généré (`openssl rand -base64 32`), un mot de passe de base solide,
   `DEMO_DATA=false`, et changer `ADMIN_SEED_PASSWORD`.
2. Pour le mode GitHub : publier `config-repo/` dans `OptiStockConfig`,
   ajouter une clé de déploiement en lecture seule, monter la clé dans le
   conteneur config-server et retirer le profil `native`.
3. `docker compose up -d --build`, puis `docker compose ps` jusqu'à l'état
   `healthy`.
4. Vérifier `http://<hôte>:8761` (7 applications), se connecter en `admin`,
   **changer immédiatement son mot de passe**, créer les comptes réels.
5. Placer un reverse proxy HTTPS devant la web-app (et le gateway si l'API
   est exposée), activer `cookie.setSecure(true)`.
6. Sauvegardes : `pg_dump` quotidien des 4 bases, `mongodump` de `audit_db`,
   rotation et test de restauration.

## Supervision

- `actuator/health` sur chaque service (utilisé par Docker) ;
- console Eureka : services enregistrés et état ;
- journaux applicatifs (`docker compose logs`) : erreurs de backend
  journalisées par la web-app avec l'URL appelée ;
- évolution : Micrometer + Prometheus + Grafana, traçage distribué
  (OpenTelemetry) pour suivre une requête à travers les services.
