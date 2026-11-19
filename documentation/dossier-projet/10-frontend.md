# Développement front-end

## Rendu côté serveur avec Thymeleaf

L'interface est produite par le serveur avec Spring MVC et Thymeleaf, en
HTML, CSS et JavaScript sans framework. Ce choix imposé a de vrais
avantages ici : le jeton reste dans un cookie que le JavaScript ne peut pas
lire, il n'y a pas de seconde application à maintenir, et le HTML servi est
directement accessible.

| Élément | Rôle |
|---|---|
| 12 clients Feign | Appellent l'API par le nom logique `GATEWAY` |
| 11 contrôleurs web | Un par écran : prépare les données, traite les formulaires |
| `CookieJwtAuthenticationFilter` | Lit le cookie, vérifie la signature et remplit le contexte de sécurité |
| `FeignConfig` | Ajoute `Authorization: Bearer <jeton>` à chaque appel |
| `WebExceptionHandler` | Transforme les erreurs du backend en pages et messages clairs |
| 17 gabarits et 4 fragments | Écrans, barre latérale, messages, en-tête commun |

## Connexion et protection CSRF

À la connexion, le jeton renvoyé par auth-service est placé dans un cookie
`HttpOnly`, d'une durée d'une heure comme le jeton. Une authentification par
cookie expose aux attaques CSRF : un autre site pourrait faire envoyer un
formulaire par le navigateur de l'utilisateur. La protection CSRF de Spring
Security est donc active dans la web-app. Thymeleaf ajoute de lui-même le
champ caché `_csrf` à chaque formulaire déclaré avec `th:action`, je n'ai
rien eu à écrire dans les gabarits. Les services REST, eux, reçoivent le
jeton dans un en-tête et n'ont pas besoin de cette protection.

## Affichage selon le rôle

```html
<td th:if="${canEdit}">
  <a class="btn-secondary btn-small" th:href="@{'/products/' + ${p.id()} + '/edit'}">Modifier</a>
  <form th:action="@{'/products/' + ${p.id()} + '/delete'}" method="post"
        th:attr="data-confirm='Supprimer le produit ' + ${p.reference()} + ' ?'">
    <button type="submit" class="btn-danger">Supprimer</button>
  </form>
</td>
```

Cacher un bouton n'est qu'un confort : chaque action est aussi protégée par
`@PreAuthorize` dans la web-app et dans le service. Un employé qui
fabriquerait la requête à la main serait refusé, c'est testé. Thymeleaf
échappe tout ce qu'il affiche avec `th:text`, ce qui protège des failles
XSS. Le seul JavaScript, dans un fichier séparé, ajoute les confirmations
de suppression ; sans lui, tout fonctionne.

## Gestion des erreurs

| Situation | Ce que voit l'utilisateur |
|---|---|
| Erreur métier (400, 409) | Retour sur la page avec le message du serveur |
| Session expirée (401) | Cookie supprimé, retour à la connexion avec « Votre session a expiré » |
| Accès interdit (403) | Page « Accès refusé » |
| Service indisponible | Page « Service indisponible, réessayez », erreur journalisée |

Au début du projet, toute erreur 401 venant d'un service renvoyait sans
explication vers la page de connexion. Cela cachait de vrais bugs (chapitre
14) ; les erreurs sont maintenant distinguées et journalisées.
