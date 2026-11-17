# Documentation OptiStock

| Document | Pour qui | Contenu |
|---|---|---|
| [OptiStock-Dossier-Projet-CDA.pdf](OptiStock-Dossier-Projet-CDA.pdf) | Jury | Dossier de projet complet (sources : [`dossier-projet/`](dossier-projet/)) |
| [OptiStock-Soutenance-CDA.pptx](OptiStock-Soutenance-CDA.pptx) | Jury | Support de soutenance, avec notes orateur |
| [PREPARATION-JURY.md](PREPARATION-JURY.md) / [PDF](OptiStock-Preparation-Jury.pdf) | Candidat | Synthèse à connaître + banque de questions-réponses |
| [TUTO-DEPLOIEMENT-PC.md](TUTO-DEPLOIEMENT-PC.md) / [PDF](OptiStock-Tuto-Deploiement-PC.pdf) | Candidat, nouvel arrivant | Du PC vierge au déploiement : clé SSH, IntelliJ, pgAdmin, Compass, virtualisation, Docker, images, VM Linux |
| [GUIDE-UTILISATEUR.md](GUIDE-UTILISATEUR.md) | Utilisateurs | Qui fait quoi, où, et les messages d'erreur |
| [RGAA-DECLARATION.md](RGAA-DECLARATION.md) | Qualité | Auto-évaluation d'accessibilité, contrastes calculés |
| [SONARCLOUD-SETUP.md](SONARCLOUD-SETUP.md) | DevOps | Activer l'analyse statique dans la CI |
| [../README-DOCKER.md](../README-DOCKER.md) | Exploitation | Lancement et dépannage Docker Compose |
| [../config-repo/README.md](../config-repo/README.md) | Exploitation | Configuration centralisée et publication SSH |
| [../e2e-tests/README.md](../e2e-tests/README.md) | Qualité | Parcours de tests de bout en bout |
| [maquettage/](maquettage/) | Tous | 8 wireframes, planche de charte, 4 maquettes annotées, prototype cliquable (`prototype/index.html`) |
| [captures/](captures/) · [diagrammes/](diagrammes/) | Tous | Écrans de référence et diagrammes exportés |

## Regénérer les livrables
```bash
cd documentation/outils
npm install playwright mermaid pptxgenjs     # + pandoc et python3 (pdfplumber, pypdf)
node build-dossier.js                        # PDF du dossier (sommaire paginé)
node export-diagrammes.js                    # PNG des diagrammes
node build-maquettage.js                     # PNG des wireframes, maquettes et prototype
node build-preparation.js TUTO-DEPLOIEMENT-PC.md OptiStock-Tuto-Deploiement-PC.pdf "OptiStock — Tuto déploiement PC"
node build-preparation.js                    # PDF de la préparation jury
node build-presentation.js                   # PPTX (APPLY_THEME = chemin de apply_theme.js du skill pptx, optionnel)
```
