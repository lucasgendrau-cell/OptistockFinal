// Parcours E2E complet de la web-app OptiStock (http://localhost:8080) par role.
const { chromium } = require('playwright');
const BASE = process.env.OPTISTOCK_URL || 'http://localhost:8080';
const SHOTS = (process.env.SHOTS_DIR || require('path').join(__dirname, '..', 'documentation', 'captures')) + '/';
let failures = 0, checks = 0;
function check(cond, label) { checks++; if (!cond) { failures++; console.log('  ECHEC : ' + label); } else console.log('  ok : ' + label); }

async function login(browser, user, pwd) {
  const ctx = await browser.newContext({ viewport: { width: 1366, height: 860 } });
  const page = await ctx.newPage();
  page.on('dialog', d => d.accept());
  await page.goto(BASE + '/login');
  await page.fill('#username', user); await page.fill('#password', pwd);
  await Promise.all([page.waitForNavigation(), page.click('button[type=submit]')]);
  return page;
}
async function flash(page) {
  const ok = await page.locator('.alert-success').allTextContents();
  const ko = await page.locator('.alert-error').allTextContents();
  return { ok: ok.join(' '), ko: ko.join(' ') };
}
async function visit(page, path, shot) {
  const r = await page.goto(BASE + path);
  const url = page.url();
  if (shot) await page.screenshot({ path: SHOTS + shot + '.png', fullPage: true });
  return { status: r.status(), url };
}

(async () => {
  const browser = await chromium.launch();

  console.log('== Page de login');
  { const ctx = await browser.newContext(); const p = await ctx.newPage();
    await p.goto(BASE + '/dashboard'); check(p.url().includes('/login'), 'non connecte -> redirige vers /login');
    await p.screenshot({ path: SHOTS + '01-login.png' });
    await p.fill('#username', 'admin'); await p.fill('#password', 'faux');
    await Promise.all([p.waitForLoadState(), p.click('button[type=submit]')]);
    check((await flash(p)).ko.includes('incorrect'), 'mauvais mot de passe -> message d\'erreur');
    await ctx.close(); }

  console.log('== ADMIN');
  let p = await login(browser, 'admin', 'changeit');
  check(p.url().endsWith('/dashboard'), 'admin -> dashboard');
  for (const [path, shot] of [['/dashboard','02-dashboard'],['/products','03-produits'],['/stock','04-stock'],['/movements','05-mouvements'],
       ['/referentiels','06-referentiels'],['/orders','07-commandes'],['/messages','08-messagerie'],['/portail','09-portail-liste'],
       ['/admin/users','10-admin-comptes'],['/admin/audit','11-audit']]) {
    const r = await visit(p, path, shot); check(r.status === 200 && r.url.endsWith(path), `GET ${path} -> 200 (${r.status})`);
  }
  // Referentiels CRUD
  await visit(p, '/referentiels');
  await p.fill('form[action="/referentiels/categories"] input[name=name]', 'Hydraulique');
  await Promise.all([p.waitForNavigation(), p.click('form[action="/referentiels/categories"] button')]);
  check((await flash(p)).ok.includes('Catégorie créée'), 'creer categorie');
  let row = p.locator('tr', { hasText: 'Hydraulique' });
  await Promise.all([p.waitForNavigation(), row.locator('a', { hasText: 'Modifier' }).click()]);
  await p.screenshot({ path: SHOTS + '12-edition-referentiel.png' });
  await p.fill('input[name=name]', 'Hydraulique & pneumatique');
  await Promise.all([p.waitForNavigation(), p.click('button[type=submit].btn-primary')]);
  check((await flash(p)).ok.includes('modifiée'), 'modifier categorie');
  row = p.locator('tr', { hasText: 'Hydraulique & pneumatique' });
  await Promise.all([p.waitForNavigation(), row.locator('button', { hasText: 'Supprimer' }).click()]);
  check((await flash(p)).ok.includes('supprimée'), 'supprimer categorie libre');
  row = p.locator('tr', { hasText: 'Visserie' });
  await Promise.all([p.waitForNavigation(), row.locator('button', { hasText: 'Supprimer' }).click()]);
  check((await flash(p)).ko.includes('encore utilise'), 'supprimer categorie utilisee -> 409 explique');
  // emplacement + fournisseur
  await p.fill('form[action="/referentiels/locations"] input[name=name]', 'Quai C');
  await Promise.all([p.waitForNavigation(), p.click('form[action="/referentiels/locations"] button')]);
  check((await flash(p)).ok.includes('Emplacement créé'), 'creer emplacement');
  await p.click('summary:has-text("Ajouter un fournisseur")');
  await p.fill('form[action="/referentiels/suppliers"] input[name=name]', 'Hydro Sud');
  await p.fill('form[action="/referentiels/suppliers"] input[name=email]', 'contact@hydrosud.fr');
  await Promise.all([p.waitForNavigation(), p.click('form[action="/referentiels/suppliers"] button')]);
  check((await flash(p)).ok.includes('Fournisseur créé'), 'creer fournisseur');

  // Produits CRUD
  await visit(p, '/products');
  if (!(await p.locator('details.panel').getAttribute('open'))) await p.click('details.panel summary');
  await p.fill('form[action="/products"] input[name=reference]', 'JT-12');
  await p.fill('form[action="/products"] input[name=name]', 'Joint torique 12mm');
  await p.fill('form[action="/products"] input[name=price]', '0.85');
  await p.fill('form[action="/products"] input[name=minimumQuantity]', '200');
  await p.selectOption('form[action="/products"] select[name=supplierId]', { label: 'Hydro Sud' });
  await Promise.all([p.waitForNavigation(), p.click('form[action="/products"] button')]);
  check((await flash(p)).ok.includes('JT-12'), 'creer produit');
  if (!(await p.locator('details.panel').getAttribute('open'))) await p.click('details.panel summary');
  await p.fill('form[action="/products"] input[name=reference]', 'JT-12');
  await p.fill('form[action="/products"] input[name=name]', 'Doublon');
  await p.fill('form[action="/products"] input[name=price]', '1');
  await Promise.all([p.waitForNavigation(), p.click('form[action="/products"] button')]);
  check((await flash(p)).ko.includes('existe deja'), 'reference produit en double -> 409 explique');
  row = p.locator('tr', { hasText: 'JT-12' });
  await Promise.all([p.waitForNavigation(), row.locator('a', { hasText: 'Modifier' }).click()]);
  await p.screenshot({ path: SHOTS + '13-edition-produit.png', fullPage: true });
  await p.fill('input[name=price]', '0.95');
  await Promise.all([p.waitForNavigation(), p.click('button[type=submit].btn-primary')]);
  check((await flash(p)).ok.includes('modifié'), 'modifier produit');
  await visit(p, '/products?q=joint');
  check(await p.locator('tbody tr', { hasText: 'JT-12' }).count() === 1 && await p.locator('tbody tr', { hasText: 'VM8-042' }).count() === 0, 'recherche produit');

  // Stock : entree, sortie, transfert, inventaire
  await visit(p, '/stock');
  const sel = (form, name, label) => p.selectOption(`form[action="/stock/${form}"] select[name=${name}]`, { label });
  await sel('entries', 'productId', 'JT-12 - Joint torique 12mm'); await p.fill('form[action="/stock/entries"] input[name=quantity]', '150');
  await Promise.all([p.waitForNavigation(), p.click('form[action="/stock/entries"] button')]);
  check((await flash(p)).ok.includes('Entrée'), 'entree de stock');
  await sel('exits', 'productId', 'JT-12 - Joint torique 12mm'); await p.fill('form[action="/stock/exits"] input[name=quantity]', '500');
  await Promise.all([p.waitForNavigation(), p.click('form[action="/stock/exits"] button')]);
  check((await flash(p)).ko.includes('insuffisant'), 'sortie > stock -> refusee');
  await sel('exits', 'productId', 'JT-12 - Joint torique 12mm'); await p.fill('form[action="/stock/exits"] input[name=quantity]', '20');
  await Promise.all([p.waitForNavigation(), p.click('form[action="/stock/exits"] button')]);
  check((await flash(p)).ok.includes('Sortie'), 'sortie de stock');
  await sel('transfers', 'productId', 'JT-12 - Joint torique 12mm'); await p.fill('form[action="/stock/transfers"] input[name=quantity]', '30');
  await Promise.all([p.waitForNavigation(), p.click('form[action="/stock/transfers"] button')]);
  check((await flash(p)).ok.includes('Transfert'), 'transfert');
  await sel('adjustments', 'productId', 'EC-M8 - Ecrou M8 inox'); await p.fill('form[action="/stock/adjustments"] input[name=newQuantity]', '12');
  await Promise.all([p.waitForNavigation(), p.click('form[action="/stock/adjustments"] button')]);
  check((await flash(p)).ok.includes('Inventaire'), 'inventaire');
  await p.screenshot({ path: SHOTS + '04-stock.png', fullPage: true });
  await visit(p, '/movements?type=ADJUSTMENT');
  check(await p.locator('tbody tr', { hasText: 'Inventaire' }).count() >= 1, 'filtre mouvements par type');

  // Commandes
  await visit(p, '/orders?productId=2');
  await p.fill('form[action="/orders"] input[name=quantity]', '100');
  await Promise.all([p.waitForNavigation(), p.click('form[action="/orders"] button')]);
  check((await flash(p)).ok.includes('créée'), 'creer commande (fournisseur deduit)');
  row = p.locator('tbody tr').filter({ hasText: 'EC-M8' }).first();
  await Promise.all([p.waitForNavigation(), row.locator('a', { hasText: 'Modifier' }).click()]);
  await p.fill('input[name=quantity]', '120');
  await Promise.all([p.waitForNavigation(), p.click('button[type=submit].btn-primary')]);
  check((await flash(p)).ok.includes('modifiée'), 'modifier commande');
  row = p.locator('tbody tr').filter({ hasText: 'EC-M8' }).first();
  await Promise.all([p.waitForNavigation(), row.locator('button', { hasText: 'Marquer expédiée' }).click()]);
  check((await flash(p)).ok.includes('Statut'), 'avancer statut commande');
  await p.screenshot({ path: SHOTS + '07-commandes.png', fullPage: true });

  // Comptes
  await visit(p, '/admin/users');
  await p.fill('form[action="/admin/users"] input[name=username]', 'f.hydro');
  await p.fill('form[action="/admin/users"] input[name=email]', 'f.hydro@hydrosud.fr');
  await p.fill('form[action="/admin/users"] input[name=password]', 'hydro123');
  await p.selectOption('form[action="/admin/users"] select[name=role]', 'FOURNISSEUR');
  check(await p.isVisible('#new-supplier-field'), 'champ fournisseur affiche pour role FOURNISSEUR');
  await p.selectOption('form[action="/admin/users"] select[name=fournisseurRefId]', { label: 'Hydro Sud' });
  await Promise.all([p.waitForNavigation(), p.click('form[action="/admin/users"] button')]);
  check((await flash(p)).ok.includes('f.hydro'), 'creer compte fournisseur lie');
  row = p.locator('tr', { hasText: 'f.hydro' });
  await Promise.all([p.waitForNavigation(), row.locator('a', { hasText: 'Modifier' }).click()]);
  await p.screenshot({ path: SHOTS + '14-edition-compte.png', fullPage: true });
  await p.fill('input[name=email]', 'achats@hydrosud.fr');
  await Promise.all([p.waitForNavigation(), p.click('button[type=submit].btn-primary')]);
  check((await flash(p)).ok.includes('modifié'), 'modifier compte');
  row = p.locator('tr', { hasText: 'f.hydro' });
  await Promise.all([p.waitForNavigation(), row.locator('button', { hasText: 'Désactiver' }).click()]);
  check((await flash(p)).ok.includes('désactivé'), 'desactiver compte');
  row = p.locator('tr', { hasText: 'j.dupont' });
  if (await row.count()) { await Promise.all([p.waitForNavigation(), row.locator('button', { hasText: 'Supprimer' }).click()]);
    check((await flash(p)).ok.includes('supprimé'), 'supprimer compte'); }
  check(await p.locator('tr', { hasText: 'admin@optistock.local' }).locator('button', { hasText: 'Supprimer' }).count() === 0, 'pas de bouton supprimer sur son propre compte');
  await p.screenshot({ path: SHOTS + '10-admin-comptes.png', fullPage: true });
  await visit(p, '/admin/audit', '11-audit');
  check(await p.locator('tbody tr').count() > 5, 'journal d\'audit alimente');
  // portail + demande de reappro
  await visit(p, '/portail/1');
  await Promise.all([p.waitForNavigation(), p.click('form[action="/portail/1/restock-request"] button')]);
  check((await flash(p)).ok.includes('Demande envoyée'), 'demande de reappro au fournisseur');
  await p.screenshot({ path: SHOTS + '09-portail-interne.png', fullPage: true });
  await p.context().close();

  console.log('== MANAGER');
  p = await login(browser, 'manager', 'manager123');
  for (const path of ['/dashboard','/products','/stock','/orders','/referentiels','/messages','/movements']) {
    const r = await visit(p, path); check(r.status === 200 && r.url.endsWith(path), `GET ${path} (${r.status})`); }
  let r = await visit(p, '/admin/users'); check(r.status === 403, 'manager -> /admin/users interdit (' + r.status + ')');
  await visit(p, '/messages');
  await p.selectOption('form.form-grid select[name=recipientUsername]', 'employe');
  await p.fill('form.form-grid textarea[name=content]', 'Peux-tu faire l\'inventaire du quai C ?');
  await Promise.all([p.waitForNavigation(), p.click('form.form-grid button')]);
  check(p.url().match(/\/messages\/\d+/) && (await p.locator('.msg.sent').count()) >= 1, 'manager envoie un message');
  await p.screenshot({ path: SHOTS + '08-messagerie.png', fullPage: true });
  await p.context().close();

  console.log('== EMPLOYE');
  p = await login(browser, 'employe', 'employe123');
  for (const path of ['/dashboard','/products','/stock','/movements','/referentiels','/messages']) {
    const r = await visit(p, path); check(r.status === 200, `GET ${path} (${r.status})`); }
  check(await p.locator('a[href="/orders"]').count() === 0, 'employe : pas de lien Commandes');
  r = await visit(p, '/orders'); check(r.status === 403, 'employe -> /orders interdit (' + r.status + ')');
  await visit(p, '/products'); check(await p.locator('text=Ajouter un produit').count() === 0, 'employe : pas de formulaire de creation produit');
  await visit(p, '/stock'); check(await p.locator('form[action="/stock/transfers"]').count() === 0, 'employe : pas de transfert');
  await visit(p, '/messages');
  const opts = await p.locator('select[name=recipientUsername] option').allTextContents();
  check(opts.length >= 1 && opts.every(o => o.includes('MANAGER')), 'employe : contacts = managers uniquement (' + opts.join(',') + ')');
  const conv = p.locator('.chat-item').first();
  check(await conv.locator('.badge').count() === 1, 'badge message non lu');
  await Promise.all([p.waitForNavigation(), conv.click()]);
  await p.fill('#reply', 'OK, je m\'en occupe.');
  await Promise.all([p.waitForNavigation(), p.click('.chat-reply button')]);
  check(await p.locator('.msg.sent', { hasText: 'je m\'en occupe' }).count() >= 1, 'employe repond dans le fil');
  await p.screenshot({ path: SHOTS + '15-dashboard-employe.png', fullPage: true });
  await p.context().close();

  console.log('== FOURNISSEUR');
  p = await login(browser, 'fournisseur', 'fournisseur123');
  check(p.url().endsWith('/portail'), 'fournisseur -> portail (' + p.url() + ')');
  await p.screenshot({ path: SHOTS + '16-portail-fournisseur.png', fullPage: true });
  check(await p.locator('table').first().locator('tbody tr', { hasText: 'CB-042' }).count() === 1, 'fournisseur voit ses produits');
  check(await p.locator('tbody tr', { hasText: 'VM8-042' }).count() === 0, 'fournisseur ne voit pas les produits des autres');
  r = await visit(p, '/portail/2'); check((await flash(p)).ko.length > 0 || r.status === 403, 'IDOR portail autre fournisseur refuse');
  r = await visit(p, '/products'); check(r.status === 403, 'fournisseur -> /products interdit (' + r.status + ')');
  r = await visit(p, '/orders', '17-commandes-fournisseur'); check(r.status === 200, 'fournisseur -> ses commandes');
  check(await p.locator('form[action="/orders"][method=post]').count() === 0, 'fournisseur ne peut pas creer de commande');
  await visit(p, '/messages');
  check(await p.locator('.chat-item').count() >= 1, 'fournisseur a recu la demande de reappro');
  await p.context().close();

  console.log('== Deconnexion / cookie invalide');
  { const ctx = await browser.newContext(); await ctx.addCookies([{ name: 'optistock_token', value: 'abc.def.ghi', url: BASE }]);
    const q = await ctx.newPage(); await q.goto(BASE + '/dashboard'); check(q.url().includes('/login'), 'cookie falsifie -> login'); await ctx.close(); }
  p = await login(browser, 'manager', 'manager123');
  await Promise.all([p.waitForNavigation(), p.click('.link-button')]);
  check(p.url().includes('/login?logout') , 'deconnexion');
  r = await visit(p, '/dashboard'); check(p.url().includes('/login'), 'apres deconnexion -> login');

  await browser.close();
  console.log(`\nRESULTAT : ${checks - failures}/${checks} verifications OK`);
  process.exit(failures ? 1 : 0);
})().catch(e => { console.error(e); process.exit(2); });
