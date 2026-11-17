# OptiStock

Application web de **pilotage des stocks** pour une PME industrielle —
projet du titre professionnel **Concepteur Développeur d'Applications** (RNCP niveau 6).

Architecture **microservices** Spring Boot 4 / Spring Cloud 2025.1, Java 17,
PostgreSQL + MongoDB, front Thymeleaf, sécurité JWT, Docker, CI GitHub Actions.

```
 navigateur ──► web-app :8080 (Thymeleaf, cookie HttpOnly + CSRF)
                    │ Feign (nom logique "GATEWAY")
                    ▼
               gateway :8222 (valide le JWT, route via Eureka)
     ┌──────────┬──────────┼──────────────┬──────────────┐
 auth :8081  stock :8082  order :8083  messaging :8084  audit :8085
 auth_db     stock_db     order_db     messaging_db     MongoDB audit_db
     └──────── config-server :8888 (OptiStockConfig) · discovery :8761 (Eureka)
```

## Fonctionnalités
- **Comptes et rôles** (EMPLOYE, MANAGER, ADMIN, FOURNISSEUR) — panel d'administration CRUD.
- **Catalogue** produits, catégories, fournisseurs, emplacements — CRUD complet, recherche, filtres.
- **Stock** par emplacement : entrées, sorties (contrôle de disponibilité), transferts, inventaires.
- **Traçabilité** : chaque opération crée un mouvement non modifiable ; journal d'audit MongoDB.
- **Tableau de bord** : indicateurs, alertes sous le seuil minimum avec raccourci « Commander ».
- **Commandes fournisseurs** : workflow COMMANDEE → EXPEDIEE → EN_LIVRAISON → LIVREE, modification/annulation tant que non expédiée.
- **Portail fournisseur** cloisonné (protection IDOR par claim JWT) et demande de réapprovisionnement.
- **Messagerie interne** 1-à-1 avec matrice de contacts par rôle et messages non lus.

## Démarrer
### Avec Docker (le plus simple)
```bash
docker compose up -d --build     # puis http://localhost:8080
```
Détails : [README-DOCKER.md](README-DOCKER.md).

### En local (IntelliJ) — ordre de démarrage
1. PostgreSQL (bases `auth_db`, `stock_db`, `order_db`, `messaging_db`) et MongoDB.
2. **config-server** — dépôt GitHub `OptiStockConfig` en SSH, ou profil `native`
   (lit `config-repo/`) : voir [config-repo/README.md](config-repo/README.md).
3. **discovery** (http://localhost:8761).
4. auth-service, stock-service, order-service, messaging-service, audit-service.
5. **gateway** (8222) puis **web-app** (8080).

### Comptes de démonstration
`admin/changeit` · `manager/manager123` · `employe/employe123` · `fournisseur/fournisseur123`
(désactivables : `DEMO_DATA=false`).

## Tests
| Niveau | Outil | Volume |
|---|---|---|
| Unitaires (services, règles métier, sécurité) | JUnit 5, Mockito, AssertJ | 66 |
| Sécurité web (`@PreAuthorize` réellement appliqué) | `@WebMvcTest` + spring-security-test | 4 |
| Chargement du contexte Spring sur vraies bases | `@SpringBootTest` | 9 |
| Fonctionnels de bout en bout (navigateur) | Playwright | 72 vérifications |

```bash
cd stock-service && ./mvnw verify        # par module
cd e2e-tests && npm install && npm test  # pile démarrée
```

## Documentation
Le dossier [`documentation/`](documentation/) contient le dossier de projet
pour le jury (PDF), la présentation (PPTX), la préparation aux questions,
le cahier des charges, la modélisation Merise, l'API, la sécurité, la
déclaration RGAA et le guide SonarCloud.
