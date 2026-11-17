# Tests de bout en bout (E2E) — OptiStock

Script Playwright qui pilote un vrai navigateur Chromium sur la web-app et
vérifie **72 comportements** : connexion, toutes les pages de chaque rôle,
CRUD des référentiels/produits/comptes, entrées/sorties/transferts/inventaire,
cycle de vie des commandes, messagerie, portail fournisseur, cloisonnement
(IDOR), refus d'accès par rôle, déconnexion et cookie falsifié.

Il produit aussi les captures d'écran de `documentation/captures/`.

## Pré-requis
- toute la pile démarrée (config-server facultatif) avec les **données de démo**
  (`optistock.seed.demo-data=true` et `optistock.seed.demo-users=true`, valeurs par défaut) ;
- Node.js 18+.

## Lancer
```bash
cd e2e-tests
npm install
npx playwright install chromium
OPTISTOCK_URL=http://localhost:8080 npm test
```

Le script crée des données (produit `JT-12`, fournisseur `Hydro Sud`, compte
`f.hydro`…) : sur une base déjà utilisée, supprimer ces données avant de le
relancer, ou repartir de bases vides.
