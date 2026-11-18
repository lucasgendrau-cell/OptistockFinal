// Captures d'ecran de reference pour la documentation (pile demarree, donnees de demo).
// 1280 x 780, densite x2 : le texte reste lisible (>= 7 pt) sur une page A4 paysage.
const { chromium } = require('playwright');
const path = require('path');
const BASE = process.env.OPTISTOCK_URL || 'http://localhost:8080';
const OUT = process.env.SHOTS_DIR || path.join(__dirname, '..', 'documentation', 'captures');
const plan = {
  admin: ['changeit', [['/dashboard', 'admin-dashboard'], ['/products', 'admin-produits'], ['/stock', 'admin-stock'],
    ['/movements', 'admin-mouvements'], ['/referentiels', 'admin-referentiels'], ['/orders', 'admin-commandes'],
    ['/admin/users', 'admin-comptes'], ['/admin/audit', 'admin-audit'], ['/portail/1', 'admin-portail-fournisseur'],
    ['/products/1/edit', 'admin-edition-produit'], ['/admin/users/2/edit', 'admin-edition-compte']]],
  employe: ['employe123', [['/dashboard', 'employe-dashboard'], ['/stock', 'employe-stock'], ['/messages', 'employe-messagerie']]],
  fournisseur: ['fournisseur123', [['/portail', 'fournisseur-portail'], ['/orders', 'fournisseur-commandes'], ['/messages', 'fournisseur-messagerie']]],
};
(async () => {
  const b = await chromium.launch();
  const anon = await b.newPage({ viewport: { width: 1280, height: 780 }, deviceScaleFactor: 2 });
  await anon.goto(BASE + '/login'); await anon.screenshot({ path: `${OUT}/login.png` });
  for (const [user, [pwd, pages]] of Object.entries(plan)) {
    const ctx = await b.newContext({ viewport: { width: 1280, height: 780 }, deviceScaleFactor: 2 });
    const p = await ctx.newPage();
    await p.goto(BASE + '/login'); await p.fill('#username', user); await p.fill('#password', pwd);
    await Promise.all([p.waitForNavigation(), p.click('button[type=submit]')]);
    for (const [url, name] of pages) {
      await p.goto(BASE + url);
      if (url === '/messages') { const c = p.locator('.chat-item').first(); if (await c.count()) { await Promise.all([p.waitForNavigation(), c.click()]); } }
      await p.screenshot({ path: `${OUT}/${name}.png` }); // ecran visible : lisible une fois imprime
    }
    if (user === 'employe') {
      const m = await b.newContext({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 2 });
      await m.addCookies(await ctx.cookies());
      const mp = await m.newPage(); await mp.goto(BASE + '/dashboard'); await mp.screenshot({ path: `${OUT}/mobile-dashboard.png` });
      await m.close();
    }
    await ctx.close();
  }
  await b.close(); console.log('captures ok');
})();
