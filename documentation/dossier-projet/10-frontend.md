# Développement front-end

## Choix : rendu côté serveur avec Thymeleaf

L'interface est rendue par le serveur (Spring MVC + Thymeleaf) en HTML, CSS
et JavaScript natif, sans framework front. Ce choix imposé présente des
avantages réels pour ce projet :

- **sécurité** : le jeton JWT reste dans un cookie `HttpOnly`, inaccessible
  au JavaScript (une faille XSS ne permet pas de le voler) ;
- **simplicité** : pas de seconde application à construire, pas de gestion
  d'état côté navigateur ;
- **accessibilité** : HTML sémantique servi directement, fonctionnel sans
  JavaScript ;
- **performance** : pages légères (une feuille de style, un script de
  quelques lignes).

## Organisation de la web-app

| Élément | Rôle |
|---|---|
| `client/*Client` (12 interfaces Feign) | Appels de l'API via le nom logique `GATEWAY` |
| `controller/*WebController` (11) | Un contrôleur par écran ; préparation du modèle, gestion des formulaires |
| `security/CookieJwtAuthenticationFilter` | Lit le cookie, vérifie la signature, alimente le contexte de sécurité |
| `security/CurrentUser` | Accès null-safe à l'utilisateur, à son rôle et à son identifiant fournisseur |
| `config/FeignConfig` | Ajoute `Authorization: Bearer <jeton>` à chaque appel |
| `config/GlobalModelAttributes` | Expose utilisateur et rôle à tous les gabarits |
| `controller/WebExceptionHandler` | Traduit 401/403/404/5xx en pages ou redirections claires |
| `templates/` (17 gabarits + 4 fragments) | Pages et composants réutilisables (en-tête, barre latérale, messages) |
| `static/css/app.css`, `static/js/app.js` | Charte graphique, responsive, confirmations |

## Cycle d'une page

```mermaid
sequenceDiagram
    actor U as Utilisateur
    participant F as CookieJwtAuthenticationFilter
    participant C as ProductWebController
    participant P as ProductClient (Feign)
    participant G as gateway
    U->>F: GET /products (cookie optistock_token)
    F->>F: vérifie la signature HS256 + expiration
    F->>C: contexte de sécurité : username, ROLE_MANAGER, supplierId
    C->>P: getAll()
    P->>G: GET /api/products  Authorization: Bearer …
    G-->>P: 200 JSON
    C->>C: filtre (recherche, catégorie), calcule le stock total par produit
    C-->>U: products.html rendu (Thymeleaf)
```

## Connexion et cookie

```java
@PostMapping("/login")
public String login(@RequestParam String username, @RequestParam String password,
                    HttpServletResponse response, Model model) {
    try {
        LoginResponse loginResponse = authClient.login(new LoginRequest(username, password));
        Cookie cookie = new Cookie(CookieJwtAuthenticationFilter.COOKIE_NAME, loginResponse.token());
        cookie.setHttpOnly(true);        // invisible pour JavaScript
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60);       // aligné sur l'expiration du JWT
        // cookie.setSecure(true);       // activé derrière HTTPS en production
        response.addCookie(cookie);
        return "FOURNISSEUR".equals(loginResponse.role()) ? "redirect:/portail" : "redirect:/dashboard";
    } catch (FeignException.Unauthorized ex) {
        model.addAttribute("error", "Identifiant ou mot de passe incorrect");
        return "login";
    }
}
```

## Protection CSRF

Une authentification par cookie expose aux attaques CSRF (un site tiers
pourrait déclencher une requête POST avec le cookie de l'utilisateur). La
protection CSRF de Spring Security est donc **activée** dans la web-app :

```java
http.csrf(csrf -> csrf
        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
```

Thymeleaf insère automatiquement le champ caché `_csrf` dans chaque
formulaire déclaré avec `th:action` et `method="post"` : aucune page n'a eu à
le gérer à la main. Les services REST derrière le gateway, eux, n'utilisent
pas de cookie (jeton en en-tête) et désactivent logiquement le CSRF.

## Affichage conditionné par le rôle

```html
<main id="main-content" th:with="canEdit=${currentRole == 'MANAGER' or currentRole == 'ADMIN'}">
  ...
  <td th:if="${canEdit}">
    <a class="btn-secondary btn-small" th:href="@{'/products/' + ${p.id()} + '/edit'}">Modifier</a>
    <form th:action="@{'/products/' + ${p.id()} + '/delete'}" method="post"
          th:attr="data-confirm='Supprimer le produit ' + ${p.reference()} + ' ?'">
      <button type="submit" class="btn-danger">Supprimer</button>
    </form>
  </td>
```

Masquer un bouton n'est **qu'une commodité** : chaque action est aussi
protégée par `@PreAuthorize` dans la web-app **et** dans le service métier.
Un employé qui forgerait la requête POST recevrait un refus (testé).

Thymeleaf **échappe** par défaut toutes les valeurs insérées avec `th:text`
et `th:value` : un nom de produit contenant `<script>` s'affiche comme du
texte, sans être exécuté (protection XSS).

## JavaScript progressif, sans code en ligne

```javascript
document.querySelectorAll('form[data-confirm]').forEach(function (form) {
  form.addEventListener('submit', function (event) {
    if (!window.confirm(form.getAttribute('data-confirm'))) { event.preventDefault(); }
  });
});
```

Le script ajoute les confirmations de suppression et l'affichage du champ
« fournisseur lié » lorsque le rôle FOURNISSEUR est choisi. Sans JavaScript,
tout fonctionne (seule la confirmation disparaît). L'absence de JavaScript en
ligne rend possible une politique de sécurité de contenu (CSP) stricte.

## Gestion des erreurs côté interface

| Situation | Comportement |
|---|---|
| Erreur métier (400, 409) sur un formulaire | Retour sur la page, message rouge avec le texte renvoyé par le service |
| Session expirée (401 d'un service) | Suppression du cookie, retour à la connexion avec « Votre session a expiré » |
| Accès interdit (403) | Page « Accès refusé » avec code HTTP 403 |
| Élément introuvable (404) | Page « Élément introuvable » |
| Service indisponible (503, panne) | Page « Service indisponible, réessayez dans quelques secondes », erreur journalisée |
| Annuaire de messagerie indisponible | La messagerie reste consultable ; message d'information |

Cette gestion a remplacé un comportement initial problématique : toute
erreur 401 provenant de n'importe quel service était transformée en une
redirection muette vers la page de connexion, ce qui **masquait de vrais
bugs** (chapitre 14).
