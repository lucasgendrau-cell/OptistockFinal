# Déclaration d'accessibilité (auto-évaluation) — OptiStock

**Référentiel :** RGAA 4.1 · **Nature :** auto-évaluation outillée par le
développeur (ce n'est **pas** un audit de conformité réalisé par un tiers).
**Périmètre :** les 17 écrans de la web-app.

## Contrastes (calculés selon la formule WCAG 2.x)

| Texte / élément | Couleurs | Ratio | Seuil | Résultat |
|---|---|---:|---:|---|
| Texte courant | `#334155` sur `#FFFFFF` | 10,35:1 | 4,5:1 | Conforme |
| Texte secondaire | `#64748B` sur `#FFFFFF` | 4,76:1 | 4,5:1 | Conforme |
| Texte secondaire sur fond de page | `#64748B` sur `#F8FAFC` | 4,55:1 | 4,5:1 | Conforme |
| Titres | `#0F172A` sur `#F8FAFC` | 17,06:1 | 4,5:1 | Conforme |
| Bouton principal | `#FFFFFF` sur `#2563EB` | 5,17:1 | 4,5:1 | Conforme |
| Navigation | `#94A3B8` sur `#0F172A` | 6,96:1 | 4,5:1 | Conforme |
| Pied de barre latérale | `#CBD5E1` sur `#0F172A` | 12,02:1 | 4,5:1 | Conforme |
| Message d'erreur | `#991B1B` sur `#FEF2F2` | 7,60:1 | 4,5:1 | Conforme |
| Message de succès | `#166534` sur `#F0FDF4` | 6,81:1 | 4,5:1 | Conforme |
| Bouton de suppression | `#B91C1C` sur `#FFFFFF` | 6,47:1 | 4,5:1 | Conforme |
| Pastille orange | `#92400E` sur `#FEF3C7` | 6,37:1 | 4,5:1 | Conforme |
| Pastille bleue | `#1E40AF` sur `#DBEAFE` | 7,15:1 | 4,5:1 | Conforme |
| Bordure des champs | `#64748B` sur `#FFFFFF` | 4,76:1 | 3:1 | Conforme |

## Critères vérifiés

| Thématique | Mise en œuvre |
|---|---|
| Images (1.x) | Pastilles décoratives `aria-hidden="true"` ; captures absentes de l'application |
| Couleurs (3.1) | Aucun état transmis par la seule couleur (texte « Entrée », « En retard »…) |
| Tableaux (5.x) | `<th scope="col">`, légende masquée sur les tableaux de données complexes |
| Liens (6.1) | Intitulés explicites (« Modifier », « Ouvrir le portail ») |
| Scripts (7.x) | Application utilisable sans JavaScript ; messages `role="status"` / `role="alert"` |
| Éléments obligatoires (8.x) | `lang="fr"`, titre de page unique par écran, doctype |
| Structure (9.x) | Titres hiérarchisés, landmarks `<main>`, `<nav aria-label>`, `<aside>` |
| Présentation (10.x) | Focus visible (contour orange 3 px), contenu lisible à 200 %, responsive jusqu'à 390 px |
| Formulaires (11.x) | `<label>` sur chaque champ, `autocomplete`, champs obligatoires `required` |
| Navigation (12.x) | Lien d'évitement « Aller au contenu principal », ordre de tabulation naturel |

## Non vérifié / à faire
- Restitution complète avec lecteurs d'écran (NVDA, VoiceOver).
- Audit automatique outillé (axe, Lighthouse) sur chaque écran.
- Indication textuelle « champ obligatoire » en plus de l'attribut `required`.
- Messages d'erreur reliés au champ concerné (`aria-describedby`).
