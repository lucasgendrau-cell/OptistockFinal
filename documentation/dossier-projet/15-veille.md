# Veille technologique et sécurité

## Organisation de la veille

| Source | Type | Fréquence |
|---|---|---|
| Blog et notes de version Spring (spring.io, wiki GitHub Spring Boot) | Technologique, en anglais | Hebdomadaire |
| CERT-FR (ANSSI) — avis et alertes | Sécurité | Flux RSS quotidien |
| OWASP (Top 10, Cheat Sheet Series) | Sécurité applicative | À chaque conception d'une fonction sensible |
| Base CVE / GitHub Security Advisories (Dependabot) | Vulnérabilités des dépendances | Automatique |
| Baeldung, InfoQ, conférences Devoxx (YouTube) | Technologique | Hebdomadaire |
| Référentiel RGAA 4.1 (numerique.gouv.fr) | Accessibilité | À la conception des écrans |

## Veille technologique : Spring Boot 4 et Spring Cloud 2025.1

Le projet utilise des versions publiées récemment (Spring Boot 4.0, novembre
2025). Peu de tutoriels existaient ; la veille s'est donc appuyée sur la
documentation officielle. Changements qui ont eu un impact direct :

| Changement | Impact sur OptiStock |
|---|---|
| Starters modulaires renommés (`spring-boot-starter-webmvc`, `spring-boot-starter-mongodb`, `spring-boot-starter-security-oauth2-resource-server`) | Choix des bonnes dépendances dans chaque `pom.xml` |
| Starters de test par technologie (`…-webmvc-test`, `…-security-test`) | Correction des tests de sécurité |
| Suppression de `@MockBean` au profit de `@MockitoBean` (Spring Framework) | Tests écrits directement avec `@MockitoBean` |
| Propriétés `spring.data.mongodb.*` → `spring.mongodb.*` | Bug de l'audit (chapitre 14) |
| Jackson 3 (`tools.jackson`) | Sérialisation des dates sans configuration particulière |
| Spring Cloud Gateway « Server WebMVC » et propriétés `spring.cloud.gateway.server.webmvc.*` | Routes écrites en Java fonctionnel (`RouterFunction`) |
| JJWT 0.12 (`Jwts.SIG.HS256`, `verifyWith`, `parseSignedClaims`) | API moderne de signature/vérification |

## Veille sécurité

| Sujet | Constat | Action dans le projet |
|---|---|---|
| OWASP Top 10 2021, A01 en tête | Le contrôle d'accès défaillant est la première cause de failles | Double contrôle (rôle + donnée), tests IDOR |
| Stockage des JWT côté navigateur | `localStorage` est lisible par tout script (XSS) | Cookie `HttpOnly` + protection CSRF |
| Recommandations ANSSI sur les mots de passe | Hachage adaptatif salé obligatoire | BCrypt |
| Algorithme `none` et confusion d'algorithmes JWT | Attaques connues sur des bibliothèques mal configurées | Décodeur configuré avec une clé HMAC explicite : un jeton non signé ou signé autrement est rejeté |
| Dépendances vulnérables (ex. Log4Shell, 2021) | Une bibliothèque peut compromettre toute l'application | BOM Spring à jour, Dependabot / SonarCloud prévus en CI |

## Situation de travail ayant nécessité une recherche en anglais

**Contexte.** Lors de la vérification du journal d'audit, aucun document
n'apparaissait dans la base `audit_db`. Par ailleurs, les tests de sécurité
ne compilaient plus. La documentation francophone ne couvrait pas encore
Spring Boot 4 : la recherche a été menée directement dans le **guide de
migration officiel**, en anglais (*Spring Boot 4.0 Migration Guide*, wiki du
dépôt GitHub `spring-projects/spring-boot`).

**Démarche.** Recherche des mots-clés `mongodb`, `MockBean` et
`security-test` dans le guide, lecture des sections *Upgrading Data
Features*, *Upgrading Testing Features* et *Module Dependencies*, puis
application et vérification.

**Extraits (citation exacte) :**

> *“Many properties whose names previously began with `spring.data.mongodb` now begin with `spring.mongodb`.”*

> *“Spring Boot's `@MockBean` and `@SpyBean` support has been removed in this release.”*

> *“`@WithMockUser` and `@WithUserDetails` from `spring-security-test` now requires `spring-boot-starter-security-test`.”*

> *“If you are using a technology that defines its own test infrastructure, you should swap it to the `spring-boot-starter-<technology>-test` equivalent.”*

**Traduction :**

> « De nombreuses propriétés dont le nom commençait auparavant par
> `spring.data.mongodb` commencent désormais par `spring.mongodb`. »

> « La prise en charge de `@MockBean` et `@SpyBean` par Spring Boot a été
> supprimée dans cette version. »

> « `@WithMockUser` et `@WithUserDetails` de `spring-security-test`
> nécessitent désormais `spring-boot-starter-security-test`. »

> « Si vous utilisez une technologie qui définit sa propre infrastructure de
> test, vous devez la remplacer par l'équivalent
> `spring-boot-starter-<technologie>-test`. »

**Résultat.** Ces trois phrases expliquaient trois anomalies à la fois :
l'audit écrit dans la base `test` (propriété ignorée), l'impossibilité
d'utiliser `@MockBean` et l'annotation `@WithMockUser` sans effet (tests en
401 au lieu de 403/201). Après correction : journaux dans `audit_db`,
4 tests de sécurité au vert.
