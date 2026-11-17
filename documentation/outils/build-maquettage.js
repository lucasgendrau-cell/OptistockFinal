// Genere les PNG de documentation/maquettage/png : wireframes, ecrans du prototype, planches de maquettes
const path = require('path');
const fs = require('fs');
const { chromium } = require('playwright');

const DIR = path.resolve(__dirname, '..', 'maquettage');
const PNG = path.join(DIR, 'png');
fs.mkdirSync(PNG, { recursive: true });

// callouts des maquettes : [x %, y %, texte]
const MOCKS = [
  ['mq-02-tableau-de-bord', 'Tableau de bord — maquette annotée', 'manager', 'dashboard', [
    [13, 15, 'Navigation latérale : seules les entrées autorisées pour le rôle sont affichées'],
    [31, 10, 'Indicateurs clés ; couleur du liseré = état (vert OK, rouge alerte, ambre attention)'],
    [39.5, 33, 'Pastille de stock : couleur + nombre (jamais la couleur seule)'],
    [55.5, 41, 'Raccourci « Commander » : ouvre la commande pré-remplie'],
    [72, 33, 'Type de mouvement : pastille + libellé'],
    [12, 92, 'Utilisateur, rôle et déconnexion toujours visibles']]],
  ['mq-03-produits', 'Produits — maquette annotée', 'manager', 'produits', [
    [20, 12, 'Formulaire de création repliable (manager / admin)'],
    [23.5, 21, 'Recherche et filtre par catégorie'],
    [70.5, 27, 'Stock total coloré selon le seuil'],
    [84, 27, 'Actions de ligne : modifier, supprimer (confirmation)']]],
  ['mq-04-commandes', 'Commandes — maquette annotée', 'manager', 'commandes', [
    [30, 11, 'Création : le fournisseur est déduit du produit'],
    [52.5, 40, 'Statut sous forme de badge'],
    [71.5, 52, 'Retard signalé en rouge'],
    [86, 40, 'Une seule action d\'avancement : l\'étape suivante']]],
  ['mq-05-portail-fournisseur', 'Portail fournisseur — maquette annotée', 'fournisseur', 'portail', [
    [14, 13, 'Menu réduit à trois entrées pour le fournisseur'],
    [80, 12, 'Rappel du cloisonnement des données'],
    [60, 30, 'Uniquement les produits de ce fournisseur']]],
];

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 1300, height: 900 }, deviceScaleFactor: 1.5 });

  // 1. Wireframes
  await page.goto('file://' + path.join(DIR, 'wireframes.html'));
  for (const el of await page.$$('.screen')) {
    const id = await el.getAttribute('id');
    await el.screenshot({ path: path.join(PNG, id + '.png') });
    console.log(id);
  }

  // 2. Ecrans du prototype, par role
  const proto = 'file://' + path.join(DIR, 'prototype', 'index.html');
  const loginPage = await browser.newPage({ viewport: { width: 1366, height: 860 }, deviceScaleFactor: 1.5 });
  await loginPage.goto(proto + '#login');
  await loginPage.screenshot({ path: path.join(PNG, 'proto-login.png') });
  const shots = {
    manager: ['dashboard', 'produits', 'produit-edit', 'stock', 'commandes', 'messagerie'],
    admin: ['admin'],
    fournisseur: ['portail', 'commandes'],
  };
  for (const [role, list] of Object.entries(shots)) {
    const q = await browser.newPage({ viewport: { width: 1366, height: 860 }, deviceScaleFactor: 1.5 });
    await q.goto(proto + '#login');
    await q.fill('#u', role);
    await q.click('#proto-login button');
    await q.addStyleTag({ content: '.proto-banner{display:none!important}' });
    for (const s of list) {
      await q.evaluate((h) => { location.hash = h; }, '#' + s);
      await q.waitForTimeout(150);
      await q.screenshot({ path: path.join(PNG, `proto-${role}-${s}.png`) });
      console.log('proto', role, s);
    }
  }

  // 3. Planches de maquettes (charte + ecrans annotes)
  let mocks = '';
  for (const [id, title, role, screen, cos] of MOCKS) {
    mocks += `<section class="mock" id="${id}"><h2>${title}</h2><div style="position:relative">`
      + `<img src="png/proto-${role}-${screen}.png">`
      + cos.map((c, i) => `<span class="co" style="left:calc(${c[0]}% - 15px);top:calc(${c[1]}% - 15px)">${i + 1}</span>`).join('')
      + `</div><ol class="legend">${cos.map((c, i) => `<li><b>${i + 1}</b>${c[2]}</li>`).join('')}</ol></section>\n`;
  }
  const tpl = fs.readFileSync(path.join(DIR, 'maquettes.html'), 'utf8');
  const built = path.join(DIR, 'maquettes-planches.html');
  fs.writeFileSync(built, tpl.replace('__MOCKS__', mocks));
  await page.goto('file://' + built);
  await page.waitForTimeout(300);
  for (const el of await page.$$('.board, .mock')) {
    const id = await el.getAttribute('id');
    await el.screenshot({ path: path.join(PNG, id + '.png') });
    console.log(id);
  }
  await browser.close();
})();
