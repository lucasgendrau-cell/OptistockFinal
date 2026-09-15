-- Execute automatiquement par l'image officielle postgres au tout premier
-- demarrage (dossier de donnees vide). Une seule instance PostgreSQL,
-- quatre bases distinctes : ownership logique respecte (chaque service ne
-- se connecte qu'a la sienne), sans faire tourner quatre serveurs Postgres
-- separes pour une demo. En production/plus gros projet, on isolerait
-- reellement chaque base sur son propre serveur/instance.
CREATE DATABASE auth_db;
CREATE DATABASE stock_db;
CREATE DATABASE order_db;
CREATE DATABASE messaging_db;
