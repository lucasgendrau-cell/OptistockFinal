# Résumé du projet

Le client suit son stock dans des tableurs partagés. Résultat : les ruptures
se voient quand l'atelier s'arrête, personne ne sait qui a sorti quelle
pièce, et les commandes fournisseurs se suivent par courriel et par
téléphone.

OptiStock remplace ces tableurs par une seule application, utilisée par
quatre profils : l'employé de magasin, le responsable, l'administrateur et
le fournisseur. L'employé enregistre les entrées et les sorties ; chaque
opération crée un mouvement daté que personne ne peut modifier. Le
responsable gère le catalogue, déplace du stock entre emplacements, fait
les inventaires et passe les commandes, dont les étapes (commandée,
expédiée, en livraison, livrée) ne peuvent pas être sautées. Le tableau de
bord signale les produits sous leur seuil et permet de les commander en un
clic. Le fournisseur dispose d'un portail où il ne voit que ses produits et
ses commandes. Une messagerie relie les utilisateurs selon leur rôle et un
journal d'audit garde la trace des actions sensibles.

Côté technique, l'application est découpée en neuf projets Spring Boot 4
(Java 17) : un serveur de configuration, un annuaire Eureka, une passerelle
d'API, cinq services métier et une interface web Thymeleaf. Les données sont
réparties entre quatre bases PostgreSQL et une base MongoDB. Chaque requête
porte un jeton JWT signé, vérifié par la passerelle puis par le service
appelé. L'ensemble se lance avec Docker Compose et chaque modification est
testée par une chaîne d'intégration continue.

| Indicateur | Valeur |
|---|---|
| Projets Maven indépendants | 9 |
| Routes de l'API REST | 56 |
| Écrans | 17 |
| Bases de données | 4 PostgreSQL + 1 MongoDB (10 tables) |
| Tests automatisés JUnit | 75, tous réussis |
| Vérifications dans un vrai navigateur (Playwright) | 72, toutes réussies |
