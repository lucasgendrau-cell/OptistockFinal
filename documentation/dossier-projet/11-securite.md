# Sécurité

## Principes

J'ai appliqué trois principes. La défense en profondeur : la passerelle
vérifie le jeton, puis chaque service le revérifie et applique ses propres
règles. Le moindre privilège : tout est fermé par défaut
(`anyRequest().authenticated()`) et chaque rôle n'a que ce dont il a besoin.
Et ne jamais faire confiance au client : l'identité, le rôle et
l'identifiant fournisseur viennent du jeton signé, jamais d'un paramètre.

::: paysage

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
    A->>A: vérifie le mot de passe (BCrypt)
    A-->>W: JWT signé HS256 + rôle
    W-->>U: cookie HttpOnly + redirection
    U->>W: GET /stock (cookie)
    W->>G: GET /api/stocks (Bearer)
    G->>G: signature et expiration vérifiées
    G->>S: transfert
    S->>S: revalide le JWT + @PreAuthorize
    S-->>U: données
```

:::

Chaque service est configuré en « resource server » Spring Security : un
`NimbusJwtDecoder` vérifie la signature et l'expiration, et un convertisseur
transforme le claim `role` (par exemple `MANAGER`) en autorité
`ROLE_MANAGER`, utilisée par `@PreAuthorize`.

## Accès aux données d'un autre fournisseur (IDOR)

Le contrôle par rôle ne suffit pas : un fournisseur a le droit de voir des
commandes, mais seulement les siennes. L'identifiant autorisé vient du
jeton :

```java
public boolean canAccessSupplier(Long supplierId, Jwt jwt) {
    if (!"FOURNISSEUR".equals(jwt.getClaimAsString("role"))) {
        return true;                                       // personnel interne
    }
    Number claimedSupplierId = jwt.getClaim("supplierId");
    return claimedSupplierId != null && supplierId.equals(claimedSupplierId.longValue());
}
```

Le fournisseur n°1 qui demande `/api/orders/supplier/2` ou ouvre
`/portail/2` reçoit un 403. C'est vérifié par des tests unitaires et dans le
navigateur. Le même principe protège les conversations : seuls leurs deux
participants peuvent les lire.

## OWASP Top 10 (2021)

| Risque | Mesures dans OptiStock |
|---|---|
| A01 Contrôle d'accès | `@PreAuthorize` partout, contrôle par donnée (fournisseur, conversation), identité tirée du jeton, impossibilité de supprimer son propre compte |
| A02 Cryptographie | BCrypt pour les mots de passe, JWT HS256 avec une clé de 256 bits fournie par variable d'environnement, HTTPS prévu en production |
| A03 Injection | Requêtes paramétrées (Spring Data), échappement Thymeleaf, validation des entrées |
| A04 Conception | Règles métier côté serveur : stock jamais négatif, cycle de commande, contacts, verrouillage optimiste |
| A05 Configuration | Tout fermé par défaut, actuator limité à `health` et `info`, erreurs sans trace technique, services métier non exposés sous Docker |
| A07 Authentification | Message d'erreur unique, comptes désactivables, jeton limité à 60 minutes |
| A08 Intégrité | Mouvements et audit non modifiables, jeton signé |
| A09 Journalisation | Journal d'audit MongoDB consultable par l'administrateur |

## Données personnelles

Seuls l'identifiant, le courriel professionnel et le rôle sont stockés. Les
mots de passe ne sont jamais renvoyés par l'API (un test le vérifie). Le
journal d'audit contient l'identifiant de l'auteur : il faudra fixer sa
durée de conservation (je propose un an) et l'inscrire au registre des
traitements de l'entreprise.

## Limites connues

Le secret du jeton est partagé par tous les services : un service compromis
pourrait fabriquer des jetons. La suite logique serait une signature
asymétrique RS256, ou un serveur d'autorisation comme Keycloak, avec des
jetons de rafraîchissement. Il manque aussi une limitation du nombre
d'essais de connexion et la mise en place du HTTPS derrière un proxy.
