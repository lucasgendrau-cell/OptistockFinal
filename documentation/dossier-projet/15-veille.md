# Veille technologique et sécurité

## Sources suivies

| Source | Sujet | Fréquence |
|---|---|---|
| Notes de version et guides Spring (spring.io, wiki GitHub de Spring Boot) | Technologie | Chaque semaine |
| CERT-FR (ANSSI) | Alertes de sécurité | Flux RSS quotidien |
| OWASP (Top 10, Cheat Sheets) | Sécurité applicative | À chaque fonction sensible |
| Alertes de dépendances (GitHub, Dependabot) | Failles des bibliothèques | Automatique |
| RGAA 4.1 (numerique.gouv.fr) | Accessibilité | À la conception des écrans |

Les changements de Spring Boot 4 qui ont touché le projet : starters
renommés (`spring-boot-starter-webmvc`, `spring-boot-starter-mongodb`),
starters de test séparés par technologie, `@MockBean` remplacé par
`@MockitoBean`, propriétés MongoDB renommées. Côté sécurité, ma veille m'a
conforté dans trois choix : le contrôle d'accès est la première cause de
failles selon l'OWASP (d'où les tests IDOR), un jeton dans le `localStorage`
peut être volé par n'importe quel script (d'où le cookie `HttpOnly`), et une
bibliothèque vulnérable peut compromettre toute l'application (d'où le suivi
des dépendances).

## Une recherche menée en anglais

**Contexte.** Le journal d'audit restait vide dans `audit_db` et les tests de
sécurité ne compilaient plus. Il n'existait pas encore de documentation en
français sur Spring Boot 4 : j'ai cherché directement dans le guide de
migration officiel, *Spring Boot 4.0 Migration Guide*, sur le wiki GitHub du
projet `spring-projects/spring-boot`. J'ai cherché les mots `mongodb`,
`MockBean` et `security-test`, lu les sections concernées, appliqué les
changements puis vérifié le résultat.

**Extraits du guide :**

> *“Many properties whose names previously began with `spring.data.mongodb` now begin with `spring.mongodb`.”*

> *“Spring Boot's `@MockBean` and `@SpyBean` support has been removed in this release.”*

> *“`@WithMockUser` and `@WithUserDetails` from `spring-security-test` now requires `spring-boot-starter-security-test`.”*

**Ma traduction :**

> « De nombreuses propriétés dont le nom commençait par `spring.data.mongodb`
> commencent désormais par `spring.mongodb`. »

> « La prise en charge de `@MockBean` et `@SpyBean` par Spring Boot a été
> supprimée dans cette version. »

> « `@WithMockUser` et `@WithUserDetails`, fournis par `spring-security-test`,
> nécessitent désormais `spring-boot-starter-security-test`. »

**Résultat.** Ces trois phrases expliquaient trois problèmes : l'audit
écrit dans la base `test` (propriété ignorée), `@MockBean` inutilisable, et
`@WithMockUser` sans effet (des 401 au lieu des 403 attendus). Après
correction, les journaux arrivent dans `audit_db` et les quatre tests de
sécurité passent.
