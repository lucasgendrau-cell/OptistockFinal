# Contexte et cahier des charges

## L'entreprise cliente

Le client est une PME industrielle de mécanique de précision implantée en
Nouvelle-Aquitaine : environ 50 salariés, un atelier de production, deux
zones de stockage (magasin principal et zone de réception) et un stock « bord
de ligne » dans l'atelier. Elle référence quelques centaines de pièces et
consommables (visserie, roulements, courroies, joints, fluides) achetés à une
vingtaine de fournisseurs.

| Acteur | Effectif | Usage actuel |
|---|---|---|
| Magasiniers / opérateurs | ~10 | Notent les sorties sur papier, ressaisies le soir dans un tableur |
| Responsable des achats et du magasin | 2 | Tableur partagé, commandes par courriel |
| Direction / informatique | 1 à 2 | Aucun outil de pilotage |
| Fournisseurs | ~20 | Reçoivent les commandes par courriel, relances téléphoniques |

## Problèmes constatés

1. **Ruptures de stock découvertes trop tard** : aucun seuil d'alerte, le
   besoin n'est visible que lorsque l'atelier s'arrête.
2. **Aucune traçabilité** : impossible de savoir qui a sorti une pièce,
   quand et pourquoi ; les écarts d'inventaire ne s'expliquent pas.
3. **Données dispersées et incohérentes** : plusieurs versions du tableur,
   ressaisies, erreurs de quantités.
4. **Suivi des commandes fournisseurs opaque** : statut connu uniquement par
   relance téléphonique, retards non anticipés.
5. **Communication éclatée** entre atelier, achats et fournisseurs
   (courriels, téléphone, post-it).

## Objectifs du projet

| N° | Objectif | Indicateur de réussite |
|---|---|---|
| O1 | Connaître le stock réel par emplacement en temps réel | Stock consultable à tout instant, mis à jour à chaque opération |
| O2 | Tracer chaque mouvement | 100 % des opérations historisées avec auteur, date, motif |
| O3 | Anticiper les ruptures | Alerte automatique sous le seuil minimum |
| O4 | Fiabiliser le cycle de commande | Statut de chaque commande visible, retards signalés |
| O5 | Impliquer les fournisseurs | Portail fournisseur : ils mettent à jour eux-mêmes l'expédition |
| O6 | Sécuriser l'accès | Droits par rôle, aucune fuite de données entre fournisseurs |

## Périmètre fonctionnel

**Dans le périmètre :**

- authentification et gestion des comptes (quatre rôles) ;
- référentiels : produits, catégories, fournisseurs, emplacements ;
- opérations de stock : entrée, sortie, transfert, inventaire ;
- historique des mouvements ;
- tableau de bord et alertes de seuil ;
- commandes fournisseurs et leur cycle de vie ;
- portail fournisseur ;
- messagerie interne ;
- journal d'audit consultable par l'administrateur.

**Hors périmètre (évolutions identifiées) :** facturation et comptabilité,
code-barres / douchette, multi-sites, application mobile native, prévision
statistique de la demande.

## Exigences non fonctionnelles

| Domaine | Exigence |
|---|---|
| Sécurité | Authentification obligatoire ; mots de passe hachés (BCrypt) ; droits vérifiés côté serveur ; cloisonnement des fournisseurs ; protection CSRF ; journal d'audit |
| Disponibilité | Une panne du service de messagerie ou d'audit ne doit pas bloquer la gestion du stock |
| Intégrité | Une sortie ne peut jamais rendre un stock négatif ; un mouvement n'est jamais modifié ni supprimé |
| Ergonomie | Interface en français, utilisable sans formation longue ; messages d'erreur explicites |
| Accessibilité | Respect des critères essentiels du RGAA (contrastes, navigation clavier, lien d'évitement, libellés) |
| Maintenabilité | Code organisé en couches, tests automatisés, documentation, configuration externalisée |
| Portabilité | Déploiement reproductible par conteneurs Docker |
| Performance | Affichage d'une page en moins de 2 s pour quelques centaines de produits |

## Contraintes

| Type | Contrainte |
|---|---|
| Technique imposée | Java 17, Spring Boot, Maven, PostgreSQL, MongoDB pour l'audit, Thymeleaf + HTML/CSS/JavaScript natif (pas de framework front), Spring Cloud, JWT, Docker, GitHub Actions |
| Architecture | Microservices (choix pédagogique assumé, discuté au chapitre 7) |
| Rôles | Énumération (pas de table de rôles) |
| Réglementaire | RGPD : données personnelles minimales (identifiant, email professionnel) ; RGAA pour l'accessibilité |
| Organisation | Développeur unique, délai d'une session de formation |

## Livrables attendus

- le code source versionné (dépôt Git) ;
- les scripts de déploiement (Dockerfiles, Docker Compose, pipeline CI) ;
- la configuration centralisée (dépôt `OptiStockConfig`) ;
- la documentation technique et utilisateur ;
- le présent dossier de projet et le support de présentation.
