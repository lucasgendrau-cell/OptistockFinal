// Exporte chaque bloc ```mermaid des chapitres en PNG (documentation/diagrammes/<chapitre>-<n>.png)
const fs = require('fs'); const path = require('path'); const { chromium } = require('playwright');
const DOC = path.resolve(__dirname, '..'); const OUT = path.join(DOC, 'diagrammes');
const MERMAID = process.env.MERMAID_JS || require.resolve('mermaid/dist/mermaid.min.js');
(async () => {
  const b = await chromium.launch(); const p = await b.newPage({ deviceScaleFactor: 3, viewport: { width: 1400, height: 900 } });
  await p.setContent('<html><body style="margin:0;background:#fff"><div id="d"></div></body></html>');
  await p.addScriptTag({ path: MERMAID });
  await p.evaluate(() => mermaid.initialize({ startOnLoad: false, theme: 'neutral', fontFamily: 'Arial', flowchart: { htmlLabels: true } }));
  for (const f of fs.readdirSync(path.join(DOC, 'dossier-projet')).sort()) {
    const s = fs.readFileSync(path.join(DOC, 'dossier-projet', f), 'utf8');
    const blocks = [...s.matchAll(/```mermaid\n([\s\S]*?)```/g)].map(m => m[1]);
    for (const [i, code] of blocks.entries()) {
      await p.evaluate(async (c) => { const { svg } = await mermaid.render('g' + Date.now(), c); document.getElementById('d').innerHTML = svg;
        const el = document.querySelector('#d svg'); const vb = el.viewBox.baseVal;
        el.style.maxWidth = 'none'; el.setAttribute('width', vb.width); el.setAttribute('height', vb.height); }, code);
      const el = await p.$('#d svg'); const name = `${f.replace('.md', '')}-${i + 1}.png`;
      await el.screenshot({ path: path.join(OUT, name), omitBackground: false }); console.log(name);
    }
  }
  await b.close();
})();
