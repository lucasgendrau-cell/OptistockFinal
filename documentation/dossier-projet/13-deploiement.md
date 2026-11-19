# Déploiement et démarche DevOps

## Environnements

| Environnement | Lancement | Configuration |
|---|---|---|
| Développement | IntelliJ, un lancement par service | config-server sur le dépôt GitHub `OptiStockConfig` (SSH), ou profil `native` |
| Intégration continue | GitHub Actions | Configuration de test autonome, bases PostgreSQL et MongoDB dans des conteneurs |
| Démonstration | `docker compose up -d --build` | config-server en profil `native` sur `config-repo/`, secrets dans `.env` |
| Production (cible) | Les mêmes images derrière un proxy HTTPS | Variables d'environnement, `DEMO_DATA=false` |

## Conteneurs

Chaque service a un Dockerfile en deux étapes : une image avec le JDK
compile le projet, puis l'image finale ne garde que le JRE et le `.jar`.

```dockerfile
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline || true   # dépendances mises en cache
COPY src ./src
RUN ./mvnw -q -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine
RUN apk add --no-cache curl && addgroup -S spring && adduser -S spring -G spring
COPY --from=build /app/target/*.jar /app/app.jar
USER spring:spring                                                  # pas d'exécution en root
HEALTHCHECK CMD curl -f http://localhost:8081/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

Docker Compose décrit onze conteneurs : PostgreSQL (les quatre bases sont
créées par un script au premier démarrage), MongoDB, config-server,
discovery, les cinq services, la passerelle et la web-app. L'ordre de
démarrage est garanti par les `healthcheck` et `depends_on:
condition: service_healthy`. Seuls la web-app (8080), la passerelle (8222),
Eureka (8761) et le config-server (8888) sont publiés : les services métier
ne sont joignables que par le réseau interne. J'ai lancé la pile complète
sur des bases vides : onze conteneurs démarrés, sept applications inscrites
dans Eureka, et les 72 vérifications Playwright réussies.

## Intégration continue

| Job GitHub Actions | Rôle | Échoue si |
|---|---|---|
| build-and-test | Les neuf modules en parallèle : compilation et 75 tests sur de vraies bases | Un test échoue |
| docker-build | Construit chaque image | Un Dockerfile est cassé |
| e2e | Lance la pile avec Docker Compose et rejoue le parcours Playwright | Une fonctionnalité régresse |
| sonar-analysis | Analyse statique SonarCloud, si la variable `SONAR_ORGANIZATION` existe | Le seuil de qualité n'est pas atteint |

Chaque modification est ainsi compilée, testée, empaquetée et vérifiée
fonctionnellement avant d'être intégrée. L'étape suivante serait le
déploiement continu : publier les images sur un registre puis les déployer
automatiquement.

## Mise en production

1. Copier `.env.example` en `.env`, générer un secret (`openssl rand -base64 32`), choisir des mots de passe solides, mettre `DEMO_DATA=false`.
2. Publier `config-repo/` dans `OptiStockConfig` et donner au config-server une clé SSH en lecture seule.
3. `docker compose up -d --build`, puis attendre l'état `healthy`.
4. Vérifier Eureka (sept applications), se connecter en `admin` et changer son mot de passe.
5. Mettre un proxy HTTPS (Nginx ou Caddy) devant la web-app et activer `cookie.setSecure(true)`.
6. Sauvegarder chaque jour les quatre bases (`pg_dump`) et l'audit (`mongodump`), et tester la restauration.
