# Sécurité

## Démarche

La sécurité a été traitée selon trois principes :

1. **Défense en profondeur** : le gateway valide le jeton, **puis** chaque
   service le revalide et applique ses propres règles ; la web-app vérifie
   aussi les rôles. Contourner une couche ne suffit pas.
2. **Moindre privilège** : chaque rôle n'a accès qu'au strict nécessaire ;
   tout est fermé par défaut (`anyRequest().authenticated()`).
3. **Ne jamais faire confiance au client** : identité, rôle et identifiant
   fournisseur viennent du jeton signé, jamais d'un paramètre.

## Authentification par JWT

```mermaid
sequenceDiagram
    actor U as Utilisateur
    participant W as web-app
    participant G as gateway
    participant A as auth-service
    participant S as stock-service
    U->>W: POST /login (identifiant, mot de passe)
    W->>G: POST /api/auth/login (route publique)
    G->>A: transfert
    A->>A: BCrypt.matches(mot de passe, empreinte)
    A-->>W: {token: JWT signé HS256, rôle}
    W-->>U: Set-Cookie optistock_token (HttpOnly) → redirection
    U->>W: GET /stock (cookie)
    W->>G: GET /api/stocks  Bearer JWT
    G->>G: signature + expiration OK
    G->>S: transfert
    S->>S: revalide le JWT, @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
    S-->>U: données
```

| Élément | Choix | Justification |
|---|---|---|
| Algorithme | HS256 (HMAC-SHA256), clé de 256 bits | Simple à déployer (secret partagé) ; une seule autorité émettrice |
| Contenu | `sub` (identifiant), `role`, `supplierId` (fournisseurs uniquement), `iat`, `exp` | Le minimum nécessaire aux décisions d'accès ; aucune donnée sensible |
| Durée | 60 minutes | Compromis sécurité / confort ; le cookie expire en même temps |
| Stockage navigateur | Cookie `HttpOnly`, `SameSite` par défaut du navigateur, `Secure` en HTTPS | Inaccessible au JavaScript |
| Validation | `NimbusJwtDecoder` dans chaque service (Spring Security Resource Server) | Signature, expiration, format vérifiés par une bibliothèque éprouvée |
| Secret | Variable d'environnement `JWT_SECRET`, défaut réservé au développement | Jamais en dur en production |

Configuration commune d'un service (resource server) :

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity                       // active @PreAuthorize
public class StockSecurityConfig {
    @Bean
    public JwtDecoder jwtDecoder(@Value("${optistock.jwt.secret}") String base64Secret) {
        SecretKeySpec key = new SecretKeySpec(Base64.getDecoder().decode(base64Secret), "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).build();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)                       // pas de cookie : pas de CSRF
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/actuator/health/**", "/error").permitAll()
                    .anyRequest().authenticated())
            .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(jwtAuthenticationConverter)));
        return http.build();
    }
    // + convertisseur : claim "role" = "MANAGER"  ->  autorité "ROLE_MANAGER"
}
```

## Autorisations

- **Par rôle**, au niveau des méthodes (`@PreAuthorize`), dans chaque service
  et dans la web-app (matrice du chapitre 5) ;
- **Par donnée** (contrôle d'accès horizontal) : un fournisseur ne voit que
  ses données. L'identifiant fournisseur provient du jeton :

```java
@Component
public class SupplierAccessGuard {
    public boolean canAccessSupplier(Long supplierId, Jwt jwt) {
        String role = jwt.getClaimAsString("role");
        if (!"FOURNISSEUR".equals(role)) {
            return true;                                  // personnel interne
        }
        Number claimedSupplierId = jwt.getClaim("supplierId");
        return claimedSupplierId != null && supplierId.equals(claimedSupplierId.longValue());
    }
}
```

Le fournisseur n°1 qui appelle `/api/suppliers/2/products` ou
`/api/orders/supplier/2` reçoit **403** — vérifié par des tests unitaires et
par le parcours E2E (modification d'URL dans le navigateur). Le même
principe protège les conversations : seul un participant peut lire une
conversation (sinon 403), même en devinant son identifiant.

## Analyse au regard de l'OWASP Top 10 (2021)

| Risque OWASP | Exposition dans OptiStock | Mesures |
|---|---|---|
| **A01 Contrôle d'accès défaillant** | IDOR fournisseur, élévation de rôle | `@PreAuthorize` partout, `SupplierAccessGuard`/`OrderAccessGuard`, participants de conversation, identité tirée du JWT, interdiction de supprimer/désactiver son propre compte, tests dédiés |
| **A02 Défaillances cryptographiques** | Mots de passe, jetons | BCrypt (sel intégré, coût 10) ; JWT HS256 clé 256 bits ; secret externalisé ; HTTPS prévu en production (cookie `Secure`) |
| **A03 Injection** | SQL, HTML | Spring Data / JPA : requêtes paramétrées ; Thymeleaf échappe les sorties ; validation Bean Validation des entrées |
| **A04 Conception non sécurisée** | Règles métier contournables, accès concurrents | Règles côté serveur (stock non négatif, machine à états, matrice de contacts) ; verrouillage optimiste du stock ; le front ne fait qu'afficher |
| **A05 Mauvaise configuration** | Endpoints techniques, erreurs bavardes | Tout fermé par défaut, actuator limité à `health`/`info`, erreurs JSON sans trace de pile, services métier non exposés en Docker |
| **A06 Composants vulnérables** | Dépendances Maven | Versions récentes gérées par les BOM Spring ; analyse SonarCloud et Dependabot prévues dans la CI |
| **A07 Identification et authentification** | Force brute, énumération | Message d'erreur unique, comptes désactivables, expiration du jeton ; limitation du nombre d'essais identifiée comme évolution |
| **A08 Intégrité des données** | Modification de l'historique | Mouvements et audit non modifiables (aucune route PUT/DELETE), JWT signé |
| **A09 Journalisation et surveillance** | Actions non tracées | Journal d'audit MongoDB (connexions, CRUD, statuts, stock) consultable par l'ADMIN ; avertissements applicatifs journalisés |
| **A10 SSRF** | Appels sortants | Les seuls appels sortants visent des services internes résolus par Eureka ; aucune URL fournie par l'utilisateur |

## Protection des données personnelles (RGPD)

- **Minimisation** : identifiant, email professionnel, rôle ; aucune donnée
  sensible au sens du RGPD ;
- les mots de passe ne sont **jamais** stockés en clair ni renvoyés par
  l'API (le DTO `UserView` n'a pas de champ mot de passe — test dédié) ;
- les journaux d'audit contiennent l'identifiant de l'auteur : leur durée de
  conservation devra être fixée (proposition : 1 an) et documentée dans le
  registre des traitements de l'entreprise ;
- droit à l'effacement : un compte peut être supprimé par l'administrateur ;
  les mouvements gardent l'identifiant comme trace historique (intérêt
  légitime de traçabilité), ce point est à valider avec le DPO.

## Sécurité de l'infrastructure

| Mesure | Mise en œuvre |
|---|---|
| Surface d'exposition | En Docker, seuls web-app, gateway (et en développement discovery/config-server) publient un port ; les services métier ne sont joignables que par le réseau interne |
| Utilisateur non root | Les images Docker exécutent l'application sous un utilisateur `spring` dédié |
| Secrets | Fichier `.env` (non versionné), variables d'environnement, secrets GitHub pour la CI |
| Configuration | Dépôt `OptiStockConfig` privé, accès SSH par clé de déploiement en **lecture seule** |
| Santé | Endpoints `actuator/health` utilisés par les healthchecks Docker |

## Limites connues et améliorations

- Secret JWT **symétrique partagé** : un service compromis pourrait forger
  des jetons. Évolution : signature asymétrique RS256 (auth-service seul
  détient la clé privée, les autres ne reçoivent que la clé publique via un
  point JWKS) ou serveur d'autorisation OAuth2 (Keycloak).
- Pas de jeton de rafraîchissement : reconnexion après 60 minutes.
- Pas de limitation de débit sur la connexion (à ajouter au gateway).
- HTTPS à mettre en place par un reverse proxy (Nginx, Traefik) en production.
