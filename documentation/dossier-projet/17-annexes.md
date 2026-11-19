# Annexes {-}

## Annexe A : référence de l'API REST {-}

Toutes les routes passent par la passerelle `http://localhost:8222`. Sauf la
connexion, chaque appel exige l'en-tête `Authorization: Bearer <jeton>`. Les
contrôles par donnée (fournisseur, conversation) s'ajoutent aux rôles.

| Service | Méthode et route | Rôles |
|---|---|---|
| auth | `POST /api/auth/login` | public |
| auth | `GET /api/auth/users/directory`, `GET /api/auth/users/{username}`, `GET /api/auth/users/by-supplier/{id}` | authentifié |
| auth | `GET POST /api/auth/users`, `GET /api/auth/users/id/{id}`, `PUT DELETE /api/auth/users/{id}`, `PUT /api/auth/users/{id}/enabled` | ADMIN |
| stock | `GET /api/products`, `/api/categories`, `/api/suppliers`, `/api/locations` (liste et `/{id}`) | EMPLOYE, MANAGER, ADMIN |
| stock | `POST`, `PUT /{id}`, `DELETE /{id}` sur ces quatre ressources | MANAGER, ADMIN |
| stock | `GET /api/stocks`, `GET /api/stocks/{productId}`, `POST /api/stocks/entries`, `POST /api/stocks/exits` | EMPLOYE, MANAGER, ADMIN |
| stock | `POST /api/stocks/transfers`, `POST /api/stocks/adjustments` | MANAGER, ADMIN |
| stock | `GET /api/movements`, `GET /api/movements/{productId}` | EMPLOYE, MANAGER, ADMIN |
| stock | `GET /api/suppliers/{id}/products`, `GET /api/suppliers/{id}/movements` | interne, ou le fournisseur concerné |
| stock | `POST /api/suppliers/{id}/restock-request` | MANAGER, ADMIN |
| order | `GET POST /api/orders`, `PUT DELETE /api/orders/{id}` (modification et annulation à COMMANDEE) | MANAGER, ADMIN |
| order | `GET /api/orders/{id}`, `GET /api/orders/supplier/{id}`, `PUT /api/orders/{id}/status` | MANAGER, ADMIN, FOURNISSEUR concerné |
| messaging | `POST /api/messages`, `GET /api/messages/conversations`, `GET /api/messages/conversations/{id}`, `GET /api/messages/contacts` | authentifié (participants seulement) |
| audit | `POST /api/audit` | authentifié |
| audit | `GET /api/audit`, `GET /api/audit/user/{username}`, `GET /api/audit/entity/{entity}/{id}` | ADMIN |

Au total, 56 routes. Format des erreurs :

```json
{ "timestamp": "2026-11-17T19:16:46Z", "status": 400, "error": "Bad Request",
  "message": "Stock insuffisant pour VM8-042 : disponible 160, demande 999" }
```

## Annexe B : organisation du dépôt {-}

```
OptistockFinal/
├── config-server/  discovery/  gateway/          infrastructure
├── auth-service/  stock-service/  order-service/
├── messaging-service/  audit-service/            services métier
├── web-app/                                      interface Thymeleaf
├── config-repo/            contenu du dépôt OptiStockConfig
├── infra/postgres/         création des bases, schéma complet de référence
├── e2e-tests/              parcours Playwright
├── documentation/          dossier, maquettage (wireframes, maquettes, prototype), captures
├── .github/workflows/      intégration continue
└── docker-compose.yml      pile complète (11 conteneurs)
```

Chaque service suit la même organisation : `controller/`, `service/`,
`repository/`, `model/`, `dto/`, `exception/`, `security/`, `client/` et
`config/`. Les 8 wireframes, les 5 planches de maquettes, le prototype et
les 19 captures d'écran sont dans `documentation/`.

## Annexe C : glossaire {-}

| Terme | Définition |
|---|---|
| BCrypt | Algorithme de hachage des mots de passe, lent et salé |
| Config-server | Service qui fournit leur configuration aux autres services au démarrage |
| CSRF | Attaque où un autre site fait envoyer une requête avec la session de la victime |
| DTO | Objet d'échange, distinct de l'entité enregistrée |
| Eureka | Annuaire où chaque service s'inscrit et trouve les autres |
| Feign | Client HTTP déclaré sous forme d'interface Java |
| Gateway | Passerelle : point d'entrée unique de l'API |
| IDOR | Accès aux données d'autrui en changeant un identifiant dans la requête |
| JPA, Hibernate | Norme et outil de correspondance entre objets Java et tables |
| JWT | Jeton signé qui porte l'identité et le rôle de l'utilisateur |
| Merise | Méthode de conception (MCD, MLD, MPD) |
| Microservice | Partie autonome de l'application, avec sa propre base |
| RGAA | Référentiel français d'accessibilité numérique |
| Transaction | Ensemble d'opérations faites entièrement ou pas du tout |
| Verrouillage optimiste | Refus d'une écriture si la donnée a changé depuis sa lecture |
