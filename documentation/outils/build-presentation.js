// Genere documentation/OptiStock-Soutenance-CDA.pptx (pptxgenjs, deck structure + notes orateur)
const fs = require('fs'); const path = require('path');
const pptxgen = require('pptxgenjs');
const applyTheme = process.env.APPLY_THEME ? require(process.env.APPLY_THEME).applyTheme : null; // facultatif
const DOC = path.resolve(__dirname, '..');
const OUT = path.join(DOC, 'OptiStock-Soutenance-CDA.pptx');
const img = (p) => path.join(DOC, p);
function pngSize(file) { const b = fs.readFileSync(file); return { w: b.readUInt32BE(16), h: b.readUInt32BE(20) }; }
function fit(file, x, y, w, h) { const s = pngSize(file); const r = Math.min(w / s.w, h / s.h); const W = s.w * r, H = s.h * r;
  return { path: file, x: x + (w - W) / 2, y: y + (h - H) / 2, w: W, h: H }; }

const THEME = { name: 'OptiStock', headFontFace: 'Calibri', bodyFontFace: 'Calibri',
  colors: { dk1: '0F172A', lt1: 'FFFFFF', dk2: '1E293B', lt2: 'F1F5F9', accent1: '2563EB', accent2: 'F59E0B',
    accent3: '16A34A', accent4: 'DC2626', accent5: '64748B', accent6: '7C3AED', hlink: '2563EB', folHlink: '7C3AED' } };
const HEX = THEME.colors;
const pres = new pptxgen();
pres.layout = 'LAYOUT_WIDE';
pres.title = 'OptiStock - Soutenance CDA'; pres.subject = 'Titre professionnel Concepteur Développeur d\'Applications';
pres.theme = { headFontFace: THEME.headFontFace, bodyFontFace: THEME.bodyFontFace };
const C = pres.SchemeColor;

pres.defineSlideMaster({ title: 'TITRE', background: { color: C.text1 }, objects: [
  { placeholder: { options: { name: 'title', type: 'title', x: 0.8, y: 2.0, w: 11.7, h: 1.6, fontSize: 60, bold: true, color: C.background1, valign: 'bottom', align: 'left' }, text: '' } },
  { placeholder: { options: { name: 'body', type: 'body', x: 0.8, y: 3.75, w: 11.7, h: 1.6, fontSize: 22, color: C.background2, valign: 'top' }, text: '' } } ] });
pres.defineSlideMaster({ title: 'SECTION', background: { color: C.text1 }, objects: [
  { placeholder: { options: { name: 'title', type: 'title', x: 2.4, y: 2.6, w: 10.1, h: 1.3, fontSize: 40, bold: true, color: C.background1, valign: 'middle', align: 'left' }, text: '' } },
  { placeholder: { options: { name: 'body', type: 'body', x: 2.4, y: 3.9, w: 10.1, h: 1.0, fontSize: 18, color: C.background2, valign: 'top' }, text: '' } } ],
  slideNumber: { x: 12.3, y: 7.0, w: 0.6, h: 0.3, fontSize: 10, color: C.background2 } });
pres.defineSlideMaster({ title: 'CONTENU', background: { color: C.background1 }, margin: [0.5, 0.6, 0.6, 0.6], objects: [
  { placeholder: { options: { name: 'title', type: 'title', x: 0.6, y: 0.35, w: 12.1, h: 0.85, fontSize: 32, bold: true, color: C.text1, valign: 'middle', align: 'left' }, text: '' } },
  { text: { text: 'OptiStock - Soutenance CDA', options: { x: 0.6, y: 7.0, w: 6, h: 0.3, fontSize: 10, color: C.accent5 } } } ],
  slideNumber: { x: 12.3, y: 7.0, w: 0.6, h: 0.3, fontSize: 10, color: C.accent5 } });

let current = '';
function slide(master, title, notes) { const s = pres.addSlide({ masterName: master, sectionTitle: current });
  if (title) s.addText(title, { placeholder: 'title' }); if (notes) s.addNotes(notes); return s; }
function section(n, title, sub, notes) { current = title; pres.addSection({ title });
  const s = slide('SECTION', title, notes); s.addText(sub, { placeholder: 'body' });
  s.addShape(pres.shapes.OVAL, { x: 0.9, y: 2.75, w: 1.1, h: 1.1, fill: { color: C.accent2 }, line: { type: 'none' }, objectName: 'numero' });
  s.addText(String(n), { x: 0.9, y: 2.75, w: 1.1, h: 1.1, fontSize: 36, bold: true, color: C.text1, align: 'center', valign: 'middle', isTextBox: true, margin: 0 });
  return s; }
function badge(s, n, x, y, color) { s.addShape(pres.shapes.OVAL, { x, y, w: 0.5, h: 0.5, fill: { color: color || C.accent2 }, line: { type: 'none' } });
  s.addText(String(n), { x, y, w: 0.5, h: 0.5, fontSize: 16, bold: true, color: C.text1, align: 'center', valign: 'middle', isTextBox: true, margin: 0 }); }
function card(s, x, y, w, h, head, body, opts = {}) {
  s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x, y, w, h, rectRadius: 0.08, fill: { color: opts.fill || C.background2 }, line: { type: 'none' },
    shadow: { type: 'outer', blur: 4, offset: 1, angle: 90, color: '0F172A', opacity: 0.12 } });
  s.addText(head, { x: x + 0.2, y: y + 0.15, w: w - 0.4, h: 0.5, fontSize: opts.headSize || 18, bold: true, color: opts.headColor || C.text1, isTextBox: true, margin: 0, valign: 'top' });
  s.addText(body, { x: x + 0.2, y: y + 0.7, w: w - 0.4, h: h - 0.85, fontSize: opts.bodySize || 14, color: C.text2, isTextBox: true, margin: 0, valign: 'top' }); }
function bullets(items, o = {}) { return items.map((t, i) => ({ text: t, options: { bullet: true, breakLine: i < items.length - 1, paraSpaceAfter: 6 } })); }
function stat(s, x, y, w, value, label, color) {
  s.addText(value, { x, y, w, h: 1.0, fontSize: 54, bold: true, color: color || C.accent1, isTextBox: true, margin: 0, valign: 'bottom' });
  s.addText(label, { x, y: y + 1.05, w, h: 0.6, fontSize: 14, color: C.text2, isTextBox: true, margin: 0, valign: 'top' }); }

// Diapositive "capture + explications" : grande capture a gauche, carte a droite
function shotSlide(title, file, head, items, notes, caption) {
  const sl = slide('CONTENU', title, notes);
  sl.addImage({ ...fit(img(file), 0.6, 1.35, 8.3, 5.1), altText: title });
  sl.addShape(pres.shapes.RECTANGLE, { ...fit(img(file), 0.6, 1.35, 8.3, 5.1), fill: { type: 'none' }, line: { color: 'CBD5E1', width: 0.75 } });
  if (caption) sl.addText(caption, { x: 0.6, y: 6.5, w: 8.3, h: 0.35, fontSize: 12, color: C.accent5, align: 'center', isTextBox: true, margin: 0 });
  card(sl, 9.2, 1.35, 3.5, 5.45, head, '', {});
  sl.addText(bullets(items), { x: 9.35, y: 2.0, w: 3.25, h: 4.7, fontSize: 14, color: C.text1, valign: 'top', isTextBox: true });
  return sl; }
// Diapositive "deux captures" cote a cote, avec legendes et une phrase de synthese
function twoShots(title, a, la, b, lb, message, notes) {
  const sl = slide('CONTENU', title, notes);
  [[a, la], [b, lb]].forEach(([f, l], i) => { const x = 0.6 + i * 6.15; const r = fit(img(f), x, 1.35, 5.95, 3.9);
    sl.addImage({ ...r, altText: l });
    sl.addShape(pres.shapes.RECTANGLE, { ...r, fill: { type: 'none' }, line: { color: 'CBD5E1', width: 0.75 } });
    sl.addText(l, { x, y: 5.3, w: 5.95, h: 0.35, fontSize: 13, bold: true, color: C.text1, align: 'center', isTextBox: true, margin: 0 }); });
  sl.addShape(pres.shapes.ROUNDED_RECTANGLE, { x: 0.6, y: 5.85, w: 12.1, h: 0.85, rectRadius: 0.08, fill: { color: C.background2 }, line: { type: 'none' } });
  sl.addText(message, { x: 0.8, y: 5.85, w: 11.7, h: 0.85, fontSize: 15, color: C.text1, valign: 'middle', isTextBox: true, margin: 0 });
  return sl; }
// Grille 2 x 2 (maquettage) : image a gauche, legende a droite dans chaque case
function grid4(title, items, message, notes) {
  const sl = slide('CONTENU', title, notes);
  items.forEach(([f, l, d], i) => { const x = 0.6 + (i % 2) * 6.15, y = 1.35 + Math.floor(i / 2) * 2.5;
    const r = fit(img(f), x, y, 3.85, 2.35); r.x = x; sl.addImage({ ...r, altText: l });
    sl.addShape(pres.shapes.RECTANGLE, { ...r, fill: { type: 'none' }, line: { color: 'CBD5E1', width: 0.75 } });
    sl.addText([{ text: l, options: { bold: true, breakLine: true, fontSize: 15, color: HEX.dk1 } }, { text: d || '', options: { fontSize: 13, color: HEX.dk2 } }],
      { x: x + r.w + 0.15, y, w: 5.95 - r.w - 0.15, h: r.h, valign: 'middle', isTextBox: true, margin: 0 }); });
  sl.addText(message, { x: 0.6, y: 6.3, w: 12.1, h: 0.5, fontSize: 14, italic: true, color: C.text1, valign: 'middle', isTextBox: true, margin: 0 });
  return sl; }

// ---------------- 1. Titre
current = 'Ouverture'; pres.addSection({ title: current });
let s = slide('TITRE', 'OptiStock', `Bonjour. Je vais vous présenter OptiStock, l'application de pilotage des stocks que j'ai conçue et développée pour mon titre de Concepteur Développeur d'Applications.
Durée visée : environ 35 minutes de présentation, avec une démonstration, puis les questions.
Phrase d'accroche : « Une PME qui découvre ses ruptures de stock quand l'atelier s'arrête : c'est le problème que j'ai voulu résoudre. »`);
s.addText([{ text: 'Pilotage des stocks pour une PME industrielle', options: { breakLine: true } },
  { text: 'Lucas Giacobazzi Gendrau', options: { fontSize: 20, bold: true, color: HEX.lt1, breakLine: true } },
  { text: 'Titre professionnel Concepteur Développeur d\'Applications - La Plateforme - Session 2026', options: { fontSize: 16, color: HEX.accent2 } }], { placeholder: 'body' });

// ---------------- 1 bis. Stack technique (la presentation commence par la stack, consigne de soutenance)
s = slide('CONTENU', 'Stack technique', `Je commence par la stack technique, pour que vous ayez tout de suite le cadre.
Back-end : Java 17 et Spring Boot 4. Spring Cloud apporte la passerelle (Gateway), l'annuaire (Eureka), la configuration centralisée (Config Server) et les appels entre services (OpenFeign). Spring Security et les jetons JWT pour la sécurité, Hibernate / JPA pour l'accès aux données, Maven pour construire chaque module.
Front-end : Thymeleaf avec du HTML, du CSS et du JavaScript sans framework, comme demandé.
Données : PostgreSQL pour le métier (4 bases, une par service), MongoDB pour le journal d'audit.
Tests : JUnit 5 et Mockito (75 tests), Playwright pour les 72 vérifications dans un vrai navigateur, SonarCloud prêt dans la CI.
DevOps et outils : Docker et Docker Compose, GitHub Actions pour l'intégration continue, Git et GitHub, IntelliJ IDEA, Postman.`);
const STACK = [
  ['Back-end', [['openjdk', 'Java 17'], ['springboot', 'Spring Boot 4'], ['spring', 'Spring Cloud'], ['springsecurity', 'Spring Security'],
    ['jsonwebtokens', 'JWT'], ['hibernate', 'Hibernate / JPA'], ['apachemaven', 'Maven']]],
  ['Front-end', [['thymeleaf', 'Thymeleaf'], ['html5', 'HTML5'], ['css3', 'CSS3'], ['javascript', 'JavaScript']]],
  ['Données', [['postgresql', 'PostgreSQL'], ['mongodb', 'MongoDB']]],
  ['Tests et qualité', [['junit5', 'JUnit 5'], [null, 'Mockito'], [null, 'Playwright'], ['sonarcloud', 'SonarCloud']]],
  ['DevOps et outils', [['docker', 'Docker'], ['githubactions', 'GitHub Actions'], ['git', 'Git'], ['github', 'GitHub'],
    ['intellijidea', 'IntelliJ IDEA'], ['postman', 'Postman']]],
];
STACK.forEach(([cat, items], r) => {
  const y = 1.32 + r * 1.1;
  s.addText(cat, { x: 0.6, y, w: 2.0, h: 0.95, fontSize: 16, bold: true, color: C.text1, valign: 'middle', isTextBox: true, margin: 0 });
  items.forEach(([logo, label], k) => {
    const x = 2.7 + k * 1.44;
    s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x, y, w: 1.32, h: 0.95, rectRadius: 0.08, fill: { color: C.background2 }, line: { type: 'none' }, objectName: 'tuile ' + label });
    if (logo) {
      s.addImage({ path: path.join(__dirname, 'logos', logo + '.png'), x: x + 0.46, y: y + 0.08, w: 0.4, h: 0.4, altText: 'Logo ' + label });
      s.addText(label, { x: x + 0.04, y: y + 0.52, w: 1.24, h: 0.38, fontSize: 11, color: C.text1, align: 'center', valign: 'middle', isTextBox: true, margin: 0 });
    } else {
      s.addText(label, { x: x + 0.04, y: y + 0.1, w: 1.24, h: 0.75, fontSize: 13, bold: true, color: C.text2, align: 'center', valign: 'middle', isTextBox: true, margin: 0 });
    }
  });
});

// ---------------- 2. Déroulé
s = slide('CONTENU', 'Déroulé de la présentation', `Annoncer le plan : je suivrai le cycle de vie du projet, du besoin jusqu'à la mise en production, en m'arrêtant sur les choix et les difficultés réelles.
Préciser que la démonstration intervient au milieu, après l'architecture.`);
const steps = [['Stack technique', 'Les technologies utilisées'], ['Le besoin', 'Contexte, objectifs, acteurs'], ['Conception', 'Maquettes, architecture, données'], ['Réalisation', 'Démonstration, code métier, sécurité'],
  ['Qualité et DevOps', 'Tests, Docker, intégration continue'], ['Bilan', 'Difficultés, veille, retour d\'expérience']];
steps.forEach(([h, b], i) => { const x = 0.6 + i * 2.05; badge(s, i + 1, x, 1.7);
  s.addText(h, { x, y: 2.4, w: 1.95, h: 0.5, fontSize: 17, bold: true, color: C.text1, isTextBox: true, margin: 0 });
  s.addText(b, { x, y: 2.95, w: 1.9, h: 1.0, fontSize: 14, color: C.text2, isTextBox: true, margin: 0, valign: 'top' }); });
s.addImage(fit(img('captures/admin-dashboard.png'), 3.2, 4.15, 6.9, 2.75));

// ---------------- Section 1
section(1, 'Le besoin', 'Une PME industrielle qui pilote son stock dans des tableurs', `Je commence par le besoin, parce que toute l'application en découle.`);

s = slide('CONTENU', 'Cinq problèmes constatés chez le client', `Cas d'étude : PME de mécanique de précision, ~50 salariés, 3 zones de stockage, une vingtaine de fournisseurs.
Insister sur l'impact métier : arrêt d'atelier, écarts d'inventaire inexplicables, relances téléphoniques.
Transition : chacun de ces problèmes correspond à un objectif mesurable.`);
const pb = [['Ruptures découvertes trop tard', 'Aucun seuil d\'alerte : on s\'en aperçoit quand l\'atelier s\'arrête'],
  ['Aucune traçabilité', 'Impossible de savoir qui a sorti une pièce, quand et pourquoi'],
  ['Données dispersées', 'Plusieurs versions du tableur, ressaisies, erreurs'],
  ['Commandes opaques', 'Statut connu par relance téléphonique, retards non anticipés'],
  ['Communication éclatée', 'Courriels, téléphone, post-it entre atelier, achats et fournisseurs']];
pb.forEach(([h, b], i) => { const y = 1.45 + i * 1.08; badge(s, i + 1, 0.6, y + 0.05, C.accent4);
  s.addText(h, { x: 1.3, y, w: 5.2, h: 0.45, fontSize: 18, bold: true, color: C.text1, isTextBox: true, margin: 0 });
  s.addText(b, { x: 1.3, y: y + 0.45, w: 5.4, h: 0.5, fontSize: 14, color: C.text2, isTextBox: true, margin: 0 }); });
card(s, 7.3, 1.45, 5.4, 5.25, 'Objectifs du projet', '', { fill: C.background2 });
s.addText(bullets(['O1 : Stock réel par emplacement, en temps réel', 'O2 : 100 % des opérations tracées', 'O3 : Alerte automatique sous le seuil',
  'O4 : Cycle de commande fiable, retards visibles', 'O5 : Fournisseurs impliqués via un portail', 'O6 : Droits par rôle, aucune fuite entre fournisseurs']),
  { x: 7.5, y: 2.15, w: 5.0, h: 4.4, fontSize: 16, color: C.text1, valign: 'top', isTextBox: true });

s = slide('CONTENU', 'Quatre acteurs, quatre périmètres', `Les rôles sont une énumération Java : liste fixe, liée à des règles codées : une table de rôles n'apporterait que de la complexité.
Le manager hérite des droits de l'employé, l'admin de ceux du manager.
Point clé pour la suite : le fournisseur est un acteur EXTERNE, c'est ce qui justifie le cloisonnement fort.`);
const roles = [['Employé', 'Entrées et sorties de stock, consultation du catalogue, des mouvements et du tableau de bord', C.accent1],
  ['Manager', 'Catalogue, transferts, inventaires, commandes fournisseurs, demandes de réapprovisionnement', C.accent3],
  ['Administrateur', 'Tout le périmètre manager + gestion des comptes et journal d\'audit', C.accent6],
  ['Fournisseur', 'Externe : uniquement SES produits et SES commandes, met à jour l\'expédition', C.accent2]];
roles.forEach(([h, b, col], i) => { const x = 0.6 + i * 3.1;
  s.addShape(pres.shapes.OVAL, { x: x + 1.05, y: 1.5, w: 0.75, h: 0.75, fill: { color: col }, line: { type: 'none' } });
  card(s, x, 2.45, 2.9, 2.6, h, b, { bodySize: 14 }); });
s.addText('Règles de gestion clés : stock jamais négatif · mouvements non modifiables · cycle de commande strict · fournisseur limité à ses données · matrice de messagerie par rôle',
  { x: 0.6, y: 5.45, w: 12.1, h: 1.0, fontSize: 16, color: C.text1, italic: true, isTextBox: true, valign: 'top' });

// ---------------- Section 2
section(2, 'Conception', 'Du wireframe à l\'architecture et aux données', `Deuxième partie : comment j'ai conçu la solution.`);

s = slide('CONTENU', 'Du wireframe à l\'écran final', `Trois niveaux de fidélité, tous dans documentation/maquettage : 8 wireframes annotés (structure), planche de charte + 4 maquettes annotées, prototype HTML cliquable par rôle (ouvrir prototype/index.html pendant l'oral si le jury veut le voir).
Charte : bleu nuit pour la structure, bleu pour l'action, vert/orange/rouge pour les états : toujours doublés d'un texte (RGAA 3.1).
Accessibilité : contrastes calculés ≥ 4,5:1, lien d'évitement, focus visible, libellés, rôles ARIA pour les messages.`);
s.addImage(fit(img('maquettage/png/wf-02-tableau-de-bord.png'), 0.6, 1.4, 3.9, 4.6));
s.addText('1. Wireframe', { x: 0.6, y: 6.1, w: 3.9, h: 0.4, fontSize: 12, color: C.accent5, align: 'center', isTextBox: true });
s.addImage(fit(img('maquettage/png/mq-01-charte.png'), 4.7, 1.4, 3.9, 4.6));
s.addText('2. Maquette : charte et composants', { x: 4.7, y: 6.1, w: 3.9, h: 0.4, fontSize: 12, color: C.accent5, align: 'center', isTextBox: true });
s.addImage(fit(img('maquettage/png/proto-manager-dashboard.png'), 8.8, 1.4, 3.9, 4.6));
s.addText('3. Prototype cliquable', { x: 8.8, y: 6.1, w: 3.9, h: 0.4, fontSize: 12, color: C.accent5, align: 'center', isTextBox: true });


grid4('Wireframes : la structure avant le style', [
  ['maquettage/png/wf-01-connexion.png', 'Connexion', 'Deux champs, un message d\'erreur unique'], ['maquettage/png/wf-04-stock.png', 'Opérations de stock', 'Entrée, sortie, transfert, inventaire'],
  ['maquettage/png/wf-05-commandes.png', 'Commandes', 'Création et suivi des statuts'], ['maquettage/png/wf-07-portail-fournisseur.png', 'Portail fournisseur', 'Bandeau : seules ses données sont visibles']],
  'Huit wireframes annotés : on valide l\'organisation et le parcours avant de parler de couleurs.',
  `Les wireframes servent à valider QUOI est sur l'écran et OÙ, avant de parler de couleurs.
Montrer le portail fournisseur : dès ce stade, j'avais prévu le bandeau qui rappelle que seules ses données sont visibles.
Ne pas s'attarder : 30 secondes.`);

grid4('Maquettes et prototype cliquable', [
  ['maquettage/png/mq-02-tableau-de-bord.png', 'Maquette : tableau de bord', 'Indicateurs et alertes en couleur'], ['maquettage/png/mq-03-produits.png', 'Maquette : produits', 'États du stock doublés d\'un chiffre'],
  ['maquettage/png/proto-manager-produits.png', 'Prototype : produits', 'Parcours du manager, cliquable'], ['maquettage/png/proto-fournisseur-portail.png', 'Prototype : portail', 'Parcours du fournisseur, cliquable']],
  'La maquette applique la charte ; le prototype fait cliquer le parcours de chaque rôle avant d\'écrire le code.',
  `Maquettes : la charte appliquée aux écrans principaux, avec les couleurs d'état toujours accompagnées d'un texte (accessibilité).
Prototype : HTML cliquable, un parcours par rôle. Il m'a permis de corriger l'enchaînement des écrans avant de coder.
Si le jury veut le voir : documentation/maquettage/prototype/index.html.`);

s = slide('CONTENU', 'Architecture : 9 microservices', `Parcours d'une requête : le navigateur parle à la web-app (cookie HttpOnly), la web-app appelle le gateway via Feign avec le JWT, le gateway valide le jeton et route vers le service par son nom logique Eureka.
Chaque service a SA base (database per service).
Infrastructure : config-server (configuration depuis GitHub OptiStockConfig) et discovery (Eureka).`);
s.addImage(fit(img('diagrammes/07-architecture-1.png'), 0.6, 1.35, 8.4, 5.4));
card(s, 9.3, 1.35, 3.4, 5.4, 'Infrastructure', '', {});
s.addText(bullets(['config-server : configuration centralisée (Git SSH)', 'discovery : annuaire Eureka', 'gateway : point d\'entrée, validation JWT',
  'web-app : interface Thymeleaf', 'Feign : appels entre services, JWT relayé']), { x: 9.45, y: 2.05, w: 3.15, h: 4.5, fontSize: 14, color: C.text1, valign: 'top', isTextBox: true });

s = slide('CONTENU', 'Pourquoi des microservices', `Pour le volume d'une PME, un monolithe modulaire aurait suffi : je le dis au jury avant qu'il ne me le demande, et je sais défendre les deux options.
J'ai choisi les microservices pour trois raisons concrètes : des fournisseurs extérieurs utilisent l'application et chaque service revérifie leurs droits ; si la messagerie ou l'audit tombe, le stock continue de fonctionner ; et c'est le type d'architecture qu'on rencontre en entreprise.
Coûts traités : configuration centralisée, Docker Compose, références logiques vérifiées par Feign.`);
const cols = [['Ce que j\'y gagne', ['Cloisonnement fort du fournisseur externe', 'Panne locale ≠ panne globale (audit, messagerie)', 'Une base par service, évolutions indépendantes', 'Compétences d\'architecture distribuée'], C.accent3],
  ['Ce que ça coûte', ['Démarrage et configuration plus complexes', 'Sécurité dupliquée dans chaque service', 'Pas de clé étrangère entre bases', 'Infrastructure plus lourde'], C.accent4],
  ['Comment je l\'ai compensé', ['Config Server + dépôt OptiStockConfig', 'Docker Compose : 1 commande, 11 conteneurs', 'Vérification inter-service par Feign', 'Tests E2E sur la pile complète'], C.accent1]];
cols.forEach(([h, items, col], i) => { const x = 0.6 + i * 4.1;
  s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x, y: 1.45, w: 3.85, h: 5.2, rectRadius: 0.08, fill: { color: C.background2 }, line: { type: 'none' } });
  s.addShape(pres.shapes.OVAL, { x: x + 0.25, y: 1.7, w: 0.45, h: 0.45, fill: { color: col }, line: { type: 'none' } });
  s.addText(h, { x: x + 0.85, y: 1.68, w: 2.9, h: 0.5, fontSize: 18, bold: true, color: C.text1, isTextBox: true, margin: 0, valign: 'middle' });
  s.addText(bullets(items), { x: x + 0.25, y: 2.45, w: 3.4, h: 4.0, fontSize: 15, color: C.text1, valign: 'top', isTextBox: true }); });

s = slide('CONTENU', 'Données : Merise et une base par service', `Méthode Merise : dictionnaire, MCD, MLD, MPD : le MPD est le schéma réel extrait par pg_dump.
Association STOCKER (N,N porteuse de la quantité) devenue table stock avec contrainte d'unicité (produit, emplacement).
Pièges SQL évités : USER et ORDER sont réservés -> app_user, purchase_order.
MongoDB pour l'audit : ajout seul, structure variable (details), aucune route de modification.`);
s.addImage(fit(img('diagrammes/08-donnees-1.png'), 0.6, 1.35, 7.8, 4.0));
s.addText('MCD de stock_db (cœur métier)', { x: 0.6, y: 5.35, w: 7.8, h: 0.35, fontSize: 12, color: C.accent5, align: 'center', isTextBox: true });
const bases = [['auth_db', 'comptes'], ['stock_db', '6 tables'], ['order_db', 'commandes'], ['messaging_db', 'conversations'], ['MongoDB', 'audit_logs']];
bases.forEach(([h, b], i) => { const y = 1.4 + i * 1.03;
  s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x: 8.9, y, w: 3.8, h: 0.85, rectRadius: 0.08, fill: { color: i === 4 ? C.accent3 : C.accent1 }, line: { type: 'none' } });
  s.addText([{ text: h, options: { bold: true, breakLine: true } }, { text: b, options: { fontSize: 12 } }], { x: 9.05, y, w: 3.5, h: 0.85, fontSize: 16, color: C.background1, valign: 'middle', isTextBox: true, margin: 0 }); });
s.addText('Liens entre bases = références logiques, vérifiées par appel Feign avant écriture', { x: 0.6, y: 5.85, w: 7.8, h: 0.8, fontSize: 15, italic: true, color: C.text1, isTextBox: true });

// ---------------- Section 3
section(3, 'Réalisation', 'Démonstration, composants métier et sécurité', `Troisième partie : la réalisation. Je commence par une démonstration.`);

s = slide('CONTENU', 'Démonstration : parcours en 4 rôles', `DÉMO (6–8 min), avec docker compose déjà lancé et les comptes de démo :
1. admin : tableau de bord (alertes) → produits (recherche, modification) → référentiels (suppression refusée d'une catégorie utilisée : message 409 lisible).
2. employe : sortie de stock trop grande refusée, puis sortie valide → mouvement créé.
3. manager : bouton « Commander » depuis une alerte → commande créée, fournisseur déduit.
4. fournisseur : portail limité à ses produits, avancement « Marquer expédiée », tentative d'URL /portail/2 refusée.
5. admin : journal d'audit qui montre toutes ces actions.
Plan B si la démo échoue : les diapositives « écran par écran » qui suivent.`);
const shots = [['captures/admin-produits.png', 'Catalogue'], ['captures/admin-stock.png', 'Opérations de stock'], ['captures/fournisseur-portail.png', 'Portail fournisseur'], ['captures/admin-audit.png', 'Journal d\'audit']];
shots.forEach(([f, l], i) => { const x = 0.6 + (i % 2) * 6.15, y = 1.35 + Math.floor(i / 2) * 2.85;
  s.addImage(fit(img(f), x, y, 5.95, 2.4)); s.addText(l, { x, y: y + 2.4, w: 5.95, h: 0.35, fontSize: 12, color: C.accent5, align: 'center', isTextBox: true }); });


twoShots('Connexion et menu adapté au rôle', 'captures/login.png', 'Page de connexion', 'captures/employe-dashboard.png', 'Tableau de bord vu par l\'employé',
  'Un seul message d\'erreur pour un compte inconnu ou un mauvais mot de passe. Après connexion, chacun ne voit que les menus de son rôle : pas de Commandes ni d\'Administration pour l\'employé.',
  `Écran par écran : ces diapositives suivent la démonstration. Si la démo s'est bien passée, 15 à 20 secondes par diapositive. Si la démo a échoué, c'est le plan B : je raconte le parcours sur ces captures.
Connexion : le jeton est rangé dans un cookie HttpOnly. Le fournisseur est redirigé directement vers son portail.
Le menu masque ce que le rôle ne peut pas faire, mais la vraie protection est côté serveur (@PreAuthorize) : masquer un bouton ne suffit pas.`);

shotSlide('Tableau de bord : les alertes d\'abord', 'captures/admin-dashboard.png', 'Ce qu\'on voit tout de suite', [
  '5 indicateurs : produits, unités, produits sous le seuil, mouvements du jour, commandes en cours',
  'Alertes de stock triées, avec le bouton « Commander »',
  'Les derniers mouvements avec leur auteur',
  'Réponse au problème n°1 : la rupture se voit avant l\'arrêt de l\'atelier'],
  `Le tableau de bord répond au premier problème du client : découvrir les ruptures trop tard.
Les alertes comparent le stock total (tous emplacements) au seuil minimum du produit.
Le bouton Commander prépare la commande avec le bon produit : le fournisseur est déduit automatiquement.`, 'Tableau de bord, compte administrateur');

twoShots('Catalogue : rechercher, créer, modifier', 'captures/admin-produits.png', 'Liste avec recherche et filtre par catégorie', 'captures/admin-edition-produit.png', 'Modification d\'un produit',
  'Référence unique, prix et seuil validés côté serveur. Le stock est coloré selon le seuil (vert, orange, rouge) et toujours accompagné du chiffre.',
  `CRUD complet réservé au manager et à l'administrateur ; l'employé a la liste en lecture seule.
Validation double : dans le formulaire pour le confort, et dans l'API (@Valid, @NotBlank, @PositiveOrZero) pour la sécurité.
Une référence en double donne un 409 avec un message lisible.`);

shotSlide('Référentiels : une suppression protégée', 'captures/admin-referentiels.png', 'Trois référentiels', [
  'Création, modification et suppression sur un seul écran',
  'Supprimer un élément encore utilisé est refusé (409)',
  'Le message explique pourquoi, au lieu d\'une erreur technique',
  'C\'est la clé étrangère de la base qui garantit la règle'],
  `Règle RG10 : un élément de référentiel encore utilisé ne peut pas être supprimé.
Je ne recode pas la vérification : la contrainte de clé étrangère de PostgreSQL refuse, et le GlobalExceptionHandler transforme ce refus en 409 avec un message en français.`, 'Référentiels, compte administrateur');

shotSlide('Opérations de stock', 'captures/admin-stock.png', 'Quatre opérations', [
  'Entrée et sortie : employé, manager, administrateur',
  'Transfert et inventaire : manager et administrateur',
  'Sortie supérieure au stock refusée avec la quantité disponible',
  'Chaque opération crée un mouvement daté, à mon nom'],
  `L'écran regroupe les quatre opérations. L'employé ne voit que l'entrée et la sortie.
Toutes passent par StockMovementService, dans une transaction : jamais de mise à jour directe du stock.
L'inventaire remplace la quantité par celle comptée et trace l'écart (mouvement ADJUSTMENT).`, 'Opérations de stock, compte administrateur');

shotSlide('Historique des mouvements', 'captures/admin-mouvements.png', 'La traçabilité demandée', [
  'Date, produit, type, quantité, motif et utilisateur',
  'Filtre par produit et par type',
  'Aucun mouvement ne se modifie ni ne se supprime',
  'Réponse au problème n°2 : on sait qui a sorti quoi, et quand'],
  `Le mouvement est l'historique officiel : il n'existe aucune route pour le modifier ou le supprimer.
L'auteur vient du jeton signé, pas d'un champ du formulaire : impossible d'enregistrer une opération au nom d'un autre.`, 'Historique des mouvements');

shotSlide('Commandes fournisseurs', 'captures/admin-commandes.png', 'Un cycle de vie contrôlé', [
  'Création : le fournisseur est déduit du produit',
  'Statuts : commandée, expédiée, en livraison, livrée',
  'Modification et annulation seulement au statut « commandée »',
  'Fin des relances par téléphone : le statut est visible'],
  `order-service vérifie le produit auprès de stock-service par Feign avant d'enregistrer, et récupère son fournisseur.
Le bouton d'action ne propose que l'étape suivante autorisée ; si quelqu'un force une autre transition par l'API, la réponse est 409.`, 'Commandes fournisseurs, compte administrateur');

twoShots('Portail fournisseur cloisonné', 'captures/fournisseur-portail.png', 'Vu par le fournisseur', 'captures/admin-portail-fournisseur.png', 'Vu par le manager, avec la demande de réapprovisionnement',
  'Le fournisseur ne voit que ses produits et ses mouvements. S\'il change le numéro dans l\'adresse, la réponse est 403 : son identifiant vient du jeton signé.',
  `C'est la diapositive qui illustre l'IDOR.
À gauche, le fournisseur connecté : seulement ses produits. À droite, le manager voit le portail de n'importe quel fournisseur et peut lui envoyer une demande de réapprovisionnement, qui arrive dans sa messagerie.
Le contrôle est fait dans stock-service ET dans order-service, par SupplierAccessGuard et OrderAccessGuard.`);

twoShots('Messagerie interne selon le rôle', 'captures/employe-messagerie.png', 'Côté employé', 'captures/fournisseur-messagerie.png', 'Côté fournisseur',
  'Les destinataires proposés dépendent du rôle : l\'employé écrit au manager, le fournisseur au manager et à l\'administrateur. Une conversation n\'est lisible que par ses deux participants.',
  `Réponse au problème n°5 : la communication éclatée entre courriels, téléphone et post-it.
La matrice des contacts (RG08) est appliquée côté serveur dans messaging-service, qui interroge auth-service pour connaître le rôle du destinataire.
Le compteur de messages non lus apparaît sur le tableau de bord.`);

twoShots('Administration : comptes et journal d\'audit', 'captures/admin-comptes.png', 'Gestion des comptes', 'captures/admin-audit.png', 'Journal d\'audit (MongoDB)',
  'L\'administrateur crée, modifie, désactive ou supprime les comptes, mais jamais le sien. Les actions sensibles sont tracées dans MongoDB : connexions, créations, changements de statut, mouvements.',
  `Un compte fournisseur doit être lié à un fournisseur : c'est ce lien qui alimente le claim supplierId du jeton.
Le journal d'audit est en lecture seule, filtrable par utilisateur et par action.
Limite assumée : l'audit est envoyé sans bloquer l'action ; si audit-service est arrêté, l'événement est perdu. Solution prévue : une file de messages.`);

s2 = slide('CONTENU', 'Accessibilité et affichage mobile', `L'interface s'adapte aux petits écrans : le menu passe en haut de l'écran et les indicateurs se réorganisent sur deux colonnes.
Accessibilité (RGAA) : contrastes vérifiés, navigation complète au clavier avec focus visible, lien d'évitement, libellé sur chaque champ, couleurs d'état toujours accompagnées d'un texte, messages annoncés aux lecteurs d'écran.
La déclaration est dans documentation/RGAA-DECLARATION.md.`);
{ const r = fit(img('captures/mobile-dashboard.png'), 0.6, 1.35, 3.2, 5.4); s2.addImage({ ...r, altText: 'Tableau de bord sur mobile' });
  s2.addShape(pres.shapes.RECTANGLE, { ...r, fill: { type: 'none' }, line: { color: 'CBD5E1', width: 0.75 } }); }
const ac = [['Contrastes', 'Texte et fond vérifiés, au moins 4,5 pour 1'], ['Clavier', 'Tout est utilisable sans souris, focus visible, lien d\'évitement'],
  ['Formulaires', 'Un libellé par champ, messages d\'erreur explicites'], ['États', 'Vert, orange, rouge toujours doublés d\'un texte ou d\'un chiffre'],
  ['Mobile', 'Menu en haut, indicateurs sur deux colonnes']];
ac.forEach(([h, b], i) => { const y = 1.35 + i * 1.08;
  s2.addShape(pres.shapes.ROUNDED_RECTANGLE, { x: 4.4, y, w: 8.3, h: 0.92, rectRadius: 0.08, fill: { color: C.background2 }, line: { type: 'none' } });
  s2.addText([{ text: h, options: { bold: true, breakLine: true, color: HEX.accent1 } }, { text: b, options: { fontSize: 14 } }], { x: 4.6, y, w: 7.9, h: 0.92, fontSize: 16, color: C.text1, valign: 'middle', isTextBox: true, margin: 0 }); });

s = slide('CONTENU', 'Composant métier : le mouvement de stock', `Montrer que la règle « stock jamais négatif » et « toute opération crée un mouvement » sont garanties côté serveur, dans une transaction.
L'auteur vient du JWT (jwt.getSubject()), jamais du corps de la requête.
L'inventaire ne modifie pas l'historique : il crée un mouvement ADJUSTMENT qui trace l'écart.`);
s.addText([
  { text: '@Transactional', options: { color: HEX.accent6, breakLine: true } },
  { text: 'public Movement recordExit(StockExitRequest req, String user) {', options: { breakLine: true } },
  { text: '  Product product = getProduct(req.productId());', options: { breakLine: true } },
  { text: '  Location location = getLocation(req.locationId());', options: { breakLine: true } },
  { text: '  Stock stock = stockRepository', options: { breakLine: true } },
  { text: '      .findByProductIdAndLocationId(...)', options: { breakLine: true } },
  { text: '      .orElseThrow(InsufficientStockException::new);', options: { breakLine: true } },
  { text: '  ensureSufficient(stock, req.quantity()); // RG04', options: { color: HEX.accent3, breakLine: true } },
  { text: '  stock.setQuantity(stock.getQuantity() - req.quantity());', options: { breakLine: true } },
  { text: '  stockRepository.save(stock);', options: { breakLine: true } },
  { text: '  return saveMovement(OUT, req, user);      // RG05', options: { color: HEX.accent3, breakLine: true } },
  { text: '}' }], { x: 0.6, y: 1.4, w: 7.4, h: 4.6, fontFace: 'Courier New', fontSize: 13, color: C.background1, fill: { color: C.text1 }, valign: 'top', isTextBox: true, margin: 0.2 });
card(s, 8.3, 1.4, 4.4, 4.6, 'Garanties', '', {});
s.addText(bullets(['Tout ou rien : @Transactional', 'Stock négatif impossible (400 explicite)', 'Auteur = sujet du JWT', 'Inventaire = nouveau mouvement, historique intact', 'Testé : 10 tests unitaires']),
  { x: 8.45, y: 2.1, w: 4.1, h: 3.8, fontSize: 15, color: C.text1, valign: 'top', isTextBox: true });
s.addText('« Stock insuffisant pour VM8-042 : disponible 160, demande 999 » : 400', { x: 0.6, y: 6.2, w: 12.1, h: 0.5, fontSize: 14, italic: true, color: C.accent4, isTextBox: true });

s = slide('CONTENU', 'Composant métier : le cycle de vie d\'une commande', `Machine à états déclarative : une EnumMap des transitions autorisées. Toute autre transition → 409 Conflict.
Modification/annulation uniquement à COMMANDEE (le fournisseur ne s'est pas encore engagé).
Création : le produit est vérifié dans stock-service par Feign et le fournisseur en est DÉDUIT : on ne fait jamais confiance à un identifiant envoyé par le client.`);
s.addImage(fit(img('diagrammes/05-specifications-2.png'), 0.6, 1.35, 5.4, 5.4));
card(s, 6.4, 1.35, 6.3, 2.55, 'Machine à états', '', {});
s.addText(bullets(['Transitions autorisées : EnumMap déclarative', 'Saut ou retour arrière : 409 « Transition refusée »', 'Modifiable / annulable seulement à COMMANDEE']),
  { x: 6.55, y: 2.0, w: 6.0, h: 1.8, fontSize: 15, color: C.text1, valign: 'top', isTextBox: true });
card(s, 6.4, 4.15, 6.3, 2.55, 'Création vérifiée entre services', '', {});
s.addText(bullets(['order-service interroge stock-service par Feign', 'Le JWT de l\'utilisateur est relayé', 'Fournisseur déduit du produit, jamais du client', 'Chaque étape auditée dans MongoDB']),
  { x: 6.55, y: 4.8, w: 6.0, h: 1.8, fontSize: 15, color: C.text1, valign: 'top', isTextBox: true });

s = slide('CONTENU', 'Sécurité : défense en profondeur', `Flux : connexion → auth-service vérifie le mot de passe BCrypt, émet un JWT HS256 (sub, role, supplierId, exp 60 min) → cookie HttpOnly côté web-app.
Le gateway valide le jeton, PUIS chaque service le revalide (resource server) et applique @PreAuthorize.
CSRF actif dans la web-app (authentification par cookie), désactivé dans les API (jeton en en-tête).`);
s.addImage(fit(img('diagrammes/11-securite-1.png'), 0.6, 1.35, 7.6, 5.3));
const layers = [['Navigateur', 'Cookie HttpOnly · CSRF · échappement Thymeleaf'], ['web-app', '@PreAuthorize sur chaque écran'], ['gateway', 'Validation du JWT (signature, expiration)'],
  ['Chaque service', 'Revalidation JWT + @PreAuthorize + contrôle par donnée'], ['Base', 'Contraintes, requêtes paramétrées, BCrypt']];
layers.forEach(([h, b], i) => { const y = 1.35 + i * 1.07;
  s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x: 8.5, y, w: 4.2, h: 0.92, rectRadius: 0.08, fill: { color: C.background2 }, line: { type: 'none' } });
  s.addText([{ text: h, options: { bold: true, breakLine: true, color: HEX.accent1 } }, { text: b, options: { fontSize: 12 } }], { x: 8.65, y, w: 3.95, h: 0.92, fontSize: 15, color: C.text1, valign: 'middle', isTextBox: true, margin: 0 }); });

s = slide('CONTENU', 'Sécurité : IDOR et OWASP Top 10', `IDOR : le fournisseur n°1 qui tape /portail/2 ou appelle /api/orders/supplier/2 reçoit 403. L'identifiant vient du claim supplierId du JWT signé, jamais d'un paramètre.
Même principe : une conversation n'est lisible que par ses deux participants.
OWASP : citer A01 (contrôle d'accès, n°1 du classement), A02 (BCrypt, HS256), A03 (requêtes paramétrées, échappement), A09 (journal d'audit).`);
s.addText([
  { text: 'boolean canAccessSupplier(Long id, Jwt jwt) {', options: { breakLine: true } },
  { text: '  if (!"FOURNISSEUR".equals(jwt.getClaimAsString("role")))', options: { breakLine: true } },
  { text: '    return true;                   // personnel interne', options: { breakLine: true, color: HEX.accent5 } },
  { text: '  Number claimed = jwt.getClaim("supplierId");', options: { breakLine: true, color: HEX.accent2 } },
  { text: '  return claimed != null', options: { breakLine: true } },
  { text: '      && id.equals(claimed.longValue());', options: { breakLine: true } },
  { text: '}' }], { x: 0.6, y: 1.4, w: 7.2, h: 2.7, fontFace: 'Courier New', fontSize: 14, color: C.background1, fill: { color: C.text1 }, valign: 'top', isTextBox: true, margin: 0.2 });
const ow = [['A01', 'Contrôle d\'accès', 'Rôles + données, testés'], ['A02', 'Cryptographie', 'BCrypt, JWT HS256 256 bits'], ['A03', 'Injection', 'JPA paramétré, échappement'], ['A05', 'Configuration', 'Tout fermé par défaut'], ['A08', 'Intégrité', 'Mouvements/audit immuables'], ['A09', 'Journalisation', 'Audit MongoDB']];
ow.forEach(([c, h, b], i) => { const x = 0.6 + (i % 3) * 4.1, y = 4.35 + Math.floor(i / 3) * 1.2;
  s.addShape(pres.shapes.OVAL, { x, y: y + 0.12, w: 0.75, h: 0.75, fill: { color: C.accent1 }, line: { type: 'none' } });
  s.addText(c, { x, y: y + 0.12, w: 0.75, h: 0.75, fontSize: 13, bold: true, color: C.background1, align: 'center', valign: 'middle', isTextBox: true, margin: 0 });
  s.addText([{ text: h, options: { bold: true, breakLine: true } }, { text: b, options: { fontSize: 13, color: HEX.dk2 } }], { x: x + 0.9, y, w: 3.0, h: 1.0, fontSize: 15, color: C.text1, valign: 'middle', isTextBox: true, margin: 0 }); });
card(s, 8.1, 1.4, 4.6, 2.7, 'Vérifié', 'Fournisseur n°1 → données du fournisseur n°2 : 403 (test unitaire + parcours navigateur)', { bodySize: 15 });

// ---------------- Section 4
section(4, 'Qualité et DevOps', 'Tests, conteneurs et intégration continue', `Quatrième partie : comment je garantis que tout cela fonctionne, et comment on le déploie.`);

s = slide('CONTENU', 'Tests : 75 automatisés + 72 vérifications E2E', `Pyramide : 62 unitaires (règles de gestion, cas d'erreur, IDOR), 4 tests de sécurité @WebMvcTest qui prouvent que @PreAuthorize est réellement appliqué, 9 tests de contexte sur vraies bases, et le parcours Playwright.
Les chiffres sont réels. Ils n'étaient pas au vert du premier coup : les tests ont trouvé de vrais bugs (contextId Feign invalide, page d'audit en 500, jeton non relayé), que j'ai corrigés un par un.
Ce que les tests ne couvrent pas encore : la charge (performance) et une vraie exécution de la CI sur GitHub, à confirmer.`);
s.addChart(pres.charts.BAR, [{ name: 'Tests', labels: ['auth', 'stock', 'order', 'messaging', 'audit', 'gateway', 'web-app', 'config', 'discovery'], values: [14, 21, 20, 15, 1, 1, 1, 1, 1] }],
  { x: 0.6, y: 1.35, w: 7.2, h: 5.3, barDir: 'bar', showTitle: true, title: 'Tests JUnit par module (75 au total)', titleFontSize: 14, titleColor: HEX.dk1, titleFontFace: '+mn-lt',
    chartColors: [HEX.accent1], showValue: true, dataLabelPosition: 'outEnd', dataLabelFontSize: 12, dataLabelColor: HEX.dk1, dataLabelFontFace: '+mn-lt',
    catAxisLabelColor: HEX.accent5, catAxisLabelFontFace: '+mn-lt', catAxisLabelFontSize: 12, valAxisHidden: true, valGridLine: { style: 'none' }, catGridLine: { style: 'none' }, showLegend: false, catAxisOrientation: 'maxMin' });
stat(s, 8.3, 1.35, 4.4, '75', 'tests JUnit : unitaires, sécurité, contexte', C.accent3);
stat(s, 8.3, 3.15, 4.4, '72', 'vérifications E2E dans un vrai navigateur', C.accent1);
stat(s, 8.3, 4.95, 4.4, '3', 'environnements validés : local, config centralisée, Docker', C.accent2);

s = slide('CONTENU', 'Jeu d\'essai : la sortie de stock', `Jeu d'essai sur la fonctionnalité la plus représentative, résultats RÉELLEMENT obtenus le 17/11/2026 (pas des résultats attendus recopiés).
Chaque ligne teste une règle : quantité, existence, validation, authentification, rôle.`);
const rows = [['Cas', 'Entrée', 'Attendu', 'Obtenu'],
  ['Sortie valide', '20 unités, stock 180', '201, stock 160, mouvement OUT', '201 · 160 · mouvement n°10'],
  ['Stock insuffisant', '999 unités', '400, stock inchangé', '400 « disponible 160, demande 999 »'],
  ['Aucune ligne de stock', 'emplacement 2', '400', '400 « Aucun stock enregistré… »'],
  ['Produit inconnu', 'produit 999', '404', '404 « Produit introuvable : 999 »'],
  ['Quantité nulle', '0', '400 (validation)', '400 « quantity doit être positif »'],
  ['Sans jeton', '-', '401', '401'], ['Rôle fournisseur', 'jeton FOURNISSEUR', '403', '403, stock inchangé']];
s.addTable(rows.map((r, i) => r.map(c => ({ text: c, options: i === 0 ? { bold: true, color: HEX.lt1, fill: { color: HEX.dk1 } } : { color: HEX.dk1, fill: { color: i % 2 ? HEX.lt1 : HEX.lt2 } } }))),
  { x: 0.6, y: 1.4, w: 12.1, colW: [2.6, 2.6, 3.2, 3.7], fontSize: 14, fontFace: 'Calibri', border: { type: 'solid', pt: 0.5, color: 'E2E8F0' }, rowH: 0.55, valign: 'middle' });
s.addText('Tous les cas conformes ✔', { x: 0.6, y: 6.15, w: 12.1, h: 0.5, fontSize: 16, bold: true, color: C.accent3, isTextBox: true });

s = slide('CONTENU', 'Docker, configuration centralisée et CI', `Configuration : chaque service ne connaît que son nom ; config-server lui sert sa configuration depuis le dépôt GitHub OptiStockConfig (SSH) : ou le dossier local en profil native (Docker, CI, secours).
Docker : Dockerfiles multi-étapes, utilisateur non root, healthchecks ; Compose démarre 11 conteneurs dans l'ordre (healthchecks + depends_on).
CI GitHub Actions : 9 modules en parallèle (build + 75 tests sur vraies bases), construction des images, E2E sur la pile complète, SonarCloud optionnel.`);
s.addImage(fit(img('diagrammes/13-deploiement-2.png'), 0.6, 1.35, 12.1, 2.9));
const dv = [['docker compose up', '11 conteneurs, ordre garanti par healthchecks'], ['OptiStockConfig', 'Une seule source de configuration, variables d\'environnement'], ['Images sûres', 'Multi-étapes, JRE seul, utilisateur non root']];
dv.forEach(([h, b], i) => card(s, 0.6 + i * 4.1, 4.5, 3.85, 2.15, h, b, {}));

// ---------------- Section 5
section(5, 'Retour d\'expérience', 'Difficultés, veille et bilan', `Dernière partie : ce que j'ai appris, notamment de mes erreurs.`);

s = slide('CONTENU', 'Difficultés réelles, causes racines', `Le plus formateur : un même symptôme (« ça me renvoie au login ») cachait trois causes. Méthode : lire les journaux du service APPELÉ, isoler l'appel avec Postman.
Raconter 2 histoires maximum à l'oral : la table ORDER et le JWT non relayé, puis la propriété MongoDB renommée en Spring Boot 4.`);
const df = [['« Retour au login » partout', 'Route manquante + /error protégé + auth-service non resource server', 'Erreurs distinguées et journalisées'],
  ['Commandes impossibles', 'Table « order » : mot réservé SQL', '@Table(name = "purchase_order")'],
  ['« Produit introuvable »', 'JWT non relayé par Feign dans order-service', 'RequestInterceptor de relais'],
  ['Audit dans la base « test »', 'Spring Boot 4 : spring.mongodb.uri', 'Propriété renommée, vérifiée en base'],
  ['CI vouée à l\'échec', 'mvnw non exécutables (Windows), variables compose fausses', 'chmod +x, compose testé réellement']];
s.addTable([['Symptôme', 'Cause racine', 'Solution'], ...df].map((r, i) => r.map(c => ({ text: c, options: i === 0 ? { bold: true, color: HEX.lt1, fill: { color: HEX.dk1 } } : { color: HEX.dk1, fill: { color: i % 2 ? HEX.lt1 : HEX.lt2 } } }))),
  { x: 0.6, y: 1.4, w: 12.1, colW: [3.4, 5.0, 3.7], fontSize: 14, fontFace: 'Calibri', border: { type: 'solid', pt: 0.5, color: 'E2E8F0' }, rowH: 0.75, valign: 'middle' });
s.addText('Leçon : ne déclarer terminé que ce qui a été exécuté et testé', { x: 0.6, y: 6.2, w: 12.1, h: 0.5, fontSize: 16, bold: true, italic: true, color: C.accent1, isTextBox: true });

s = slide('CONTENU', 'Veille et recherche en anglais', `Situation : journaux d'audit absents de audit_db et tests de sécurité cassés. Pas de documentation francophone sur Spring Boot 4 → guide de migration officiel en anglais.
Lire la citation, puis la traduire : « De nombreuses propriétés dont le nom commençait par spring.data.mongodb commencent désormais par spring.mongodb. »
Trois phrases du guide ont expliqué trois anomalies.
Veille sécurité : CERT-FR, OWASP, Dependabot.`);
card(s, 0.6, 1.4, 7.2, 3.6, 'Spring Boot 4.0 Migration Guide (extraits)', '', { fill: C.background2 });
s.addText([{ text: '“Many properties whose names previously began with spring.data.mongodb now begin with spring.mongodb.”', options: { breakLine: true, paraSpaceAfter: 10 } },
  { text: '“@WithMockUser and @WithUserDetails from spring-security-test now requires spring-boot-starter-security-test.”', options: { breakLine: true, paraSpaceAfter: 10 } },
  { text: '“Spring Boot\'s @MockBean and @SpyBean support has been removed in this release.”' }],
  { x: 0.8, y: 2.05, w: 6.8, h: 2.85, fontSize: 15, italic: true, color: C.text1, valign: 'top', isTextBox: true });
const src = [['Spring', 'Notes de version, guides de migration'], ['CERT-FR / ANSSI', 'Alertes et avis de sécurité'], ['OWASP', 'Top 10, Cheat Sheets'], ['Dependabot', 'Vulnérabilités des dépendances']];
src.forEach(([h, b], i) => { const y = 1.4 + i * 0.92; s.addShape(pres.shapes.OVAL, { x: 8.2, y: y + 0.1, w: 0.5, h: 0.5, fill: { color: C.accent2 }, line: { type: 'none' } });
  s.addText([{ text: h, options: { bold: true, breakLine: true } }, { text: b, options: { fontSize: 13 } }], { x: 8.85, y, w: 3.9, h: 0.8, fontSize: 15, color: C.text1, valign: 'middle', isTextBox: true, margin: 0 }); });
s.addText('Résultat : 3 anomalies expliquées par 3 phrases → audit dans audit_db, 4 tests de sécurité au vert', { x: 0.6, y: 5.3, w: 12.1, h: 0.9, fontSize: 16, bold: true, color: C.accent3, isTextBox: true });

s = slide('CONTENU', 'Bilan et perspectives', `Bilan : les besoins principaux du client sont couverts, et je connais précisément ce qui reste à faire (voir le regard critique).
Regard critique : microservices surdimensionnés pour ce volume, sécurité dupliquée, ddl-auto update à remplacer par Flyway, audit envoyé au mieux (un événement peut se perdre).
Perspectives prioritaires : Flyway, RS256/Keycloak + refresh token, bus d'événements (outbox), réception de commande → entrée de stock automatique, observabilité.
Bilan personnel : passer du développement d'une application à la conception d'un système.`);
stat(s, 0.6, 1.35, 2.9, '4', 'rôles aux droits distincts', C.accent3);
stat(s, 3.6, 1.35, 2.9, '56', 'routes REST', C.accent1);
stat(s, 6.6, 1.35, 2.9, '17', 'écrans', C.accent1);
stat(s, 9.6, 1.35, 3.1, '9', 'services conteneurisés', C.accent1);
card(s, 0.6, 3.5, 5.9, 3.15, 'Regard critique', '', {});
s.addText(bullets(['Microservices surdimensionnés pour ce volume', 'Configuration de sécurité dupliquée', 'Schéma géré par Hibernate (ddl-auto)', 'Audit envoyé au mieux : perte possible']), { x: 0.75, y: 4.15, w: 5.6, h: 2.4, fontSize: 15, color: C.text1, valign: 'top', isTextBox: true });
card(s, 6.8, 3.5, 5.9, 3.15, 'Perspectives', '', {});
s.addText(bullets(['Flyway, ddl-auto validate', 'RS256 / Keycloak, jeton de rafraîchissement', 'Bus d\'événements (outbox) pour l\'audit', 'Livraison → entrée de stock automatique', 'Prometheus, Grafana, OpenTelemetry']), { x: 6.95, y: 4.15, w: 5.6, h: 2.4, fontSize: 15, color: C.text1, valign: 'top', isTextBox: true });

// ---------------- Fin
current = 'Clôture'; pres.addSection({ title: current });
s = slide('TITRE', 'Merci', `Remercier le jury. Proposer : « Je peux revenir sur la démonstration ou ouvrir le code sur un point précis si vous le souhaitez. »
Avoir prêts : IntelliJ ouvert sur OrderService et SupplierAccessGuard, Postman avec la collection, docker compose lancé, la console Eureka.`);
s.addText([{ text: 'Questions et échanges', options: { breakLine: true } }, { text: 'Comptes de démonstration : admin · manager · employe · fournisseur', options: { fontSize: 16, color: HEX.accent2 } }], { placeholder: 'body' });

(async () => { await pres.writeFile({ fileName: OUT }); if (applyTheme) await applyTheme(OUT, THEME); console.log('PPTX : ' + OUT); })();
