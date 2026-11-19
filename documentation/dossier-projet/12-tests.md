# Tests

## Stratégie

J'ai suivi la pyramide des tests : beaucoup de tests unitaires rapides sur
les règles métier, quelques tests de sécurité et d'intégration, et un
parcours complet dans un vrai navigateur.

| Niveau | Outils | Nombre | Ce qui est vérifié |
|---|---|---:|---|
| Unitaires | JUnit 5, Mockito, AssertJ | 62 | Règles de gestion et cas d'erreur, avec la base et les appels Feign simulés |
| Sécurité web | `@WebMvcTest`, `@WithMockUser` | 4 | `@PreAuthorize` est réellement appliqué |
| Intégration | `@SpringBootTest` | 9 | Chaque service démarre sur de vraies bases PostgreSQL et MongoDB |
| Bout en bout | Playwright (Chromium) | 72 vérifications | Les parcours des quatre rôles, toutes couches comprises |

Les 75 tests JUnit passent (`./mvnw verify` sur les neuf modules) et les 72
vérifications Playwright aussi, dans trois configurations : pile lancée en
local, configuration centralisée sur des bases vides, et pile complète sous
Docker Compose.

| Classe de test | Tests | Contenu |
|---|---:|---|
| `AuthServiceTest`, `UserManagementServiceTest` | 13 | Connexion et ses refus, comptes (doublon, lien fournisseur, suppression de soi interdite) |
| `StockMovementServiceTest`, `StockAdjustmentTest`, `ReferenceDataServiceTest` | 16 | Entrées, sorties, transferts, inventaire, référentiels |
| `ProductControllerSecurityTest` | 4 | Employé en lecture seule, manager autorisé, anonyme refusé |
| `OrderServiceTest`, `OrderLifecycleTest`, `OrderAccessGuardTest` | 19 | Création vérifiée, transitions, modification limitée, accès fournisseur |
| `MessagingServiceTest`, `MessagingContactsTest` | 14 | Règles de contact, conversation unique, messages lus |
| `*ApplicationTests` | 9 | Démarrage du contexte complet |

## Exemple de test unitaire

```java
@Test
void update_rejected_onceShipped() {
    when(orderRepository.findById(7L)).thenReturn(Optional.of(order(OrderStatus.EXPEDIEE)));

    assertThatThrownBy(() -> orderService.update(7L, 25, null))
            .isInstanceOf(InvalidStatusTransitionException.class);
}
```

Chaque test suit le schéma Arrange / Act / Assert (préparer, agir,
vérifier) et ne teste qu'un comportement. Mockito simule la base : on teste
la règle, pas l'infrastructure. Le test de sécurité, lui, envoie une vraie
requête HTTP avec un utilisateur simulé :

```java
@Test
@WithMockUser(roles = "EMPLOYE")
void employe_cannotCreateProduct() throws Exception {
    mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(PRODUCT_JSON))
           .andExpect(status().isForbidden());
}
```

## Jeu d'essai : la sortie de stock

Départ : produit VM8-042, 180 unités à l'Entrepôt A (n°1), rien à
l'Entrepôt B (n°2). Requêtes envoyées à la passerelle ; les résultats
obtenus sont ceux relevés lors de l'exécution du 17/11/2026.

| N° | Entrée | Attendu | Obtenu | |
|---|---|---|---|---|
| 1 | Employé, 20 unités de l'Entrepôt A | 201, stock 160, mouvement OUT | 201, stock 160, mouvement n°10 | ✔ |
| 2 | Employé, 999 unités | 400, stock inchangé | 400 « disponible 160, demande 999 » | ✔ |
| 3 | Employé, Entrepôt B | 400 | 400 « Aucun stock enregistré pour VM8-042 a cet emplacement » | ✔ |
| 4 | Produit 999 | 404 | 404 « Produit introuvable : 999 » | ✔ |
| 5 | Quantité 0 | 400 | 400 « quantity doit etre positif » | ✔ |
| 6 | Sans jeton | 401 | 401 | ✔ |
| 7 | Jeton fournisseur | 403, stock inchangé | 403, stock toujours à 160 | ✔ |

Test de concurrence le même jour : 20 sorties d'une unité envoyées en même
temps sur une ligne de 12 unités. Résultat : 9 acceptées (201), 11 refusées
proprement (409), stock final de 3 (12 moins 9) et exactement 9 mouvements.
Aucune mise à jour n'a été perdue.

Jeu d'essai du cycle de commande : création sans fournisseur indiqué (201,
fournisseur 1 déduit), modification de la quantité (200), expédition par le
fournisseur (200, date renseignée), saut direct à LIVREE refusé (409),
modification d'une commande expédiée refusée (409), lecture des commandes
d'un autre fournisseur refusée (403), annulation d'une commande COMMANDEE
(204). Tous les résultats obtenus sont conformes.

## Ce que les tests ont trouvé

| Détecté par | Défaut | Correction |
|---|---|---|
| `mvn verify` | Dépendances de test placées dans `<dependencyManagement>`, donc jamais chargées | Déplacées dans `<dependencies>` |
| Test de sécurité | Spring Boot 4 a déplacé `@WebMvcTest` et séparé l'intégration avec Spring Security | Nouveau paquet et `spring-boot-starter-security-test` |
| Essai de l'API | Création de commande impossible (jeton non transmis) | `FeignConfig` dans order-service |
| Parcours navigateur | Page d'audit en erreur 500 (apostrophe dans une expression Thymeleaf) | Apostrophe typographique |
| Test de concurrence | Mise à jour perdue possible sur deux sorties simultanées | `@Version` et réponse 409 |
