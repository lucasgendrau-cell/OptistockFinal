// Genere documentation/OptiStock-Dossier-Projet-CDA.pdf a partir de documentation/dossier-projet/*.md
// Prerequis : pandoc, node + playwright (chromium), python3 + pdfplumber, mermaid.min.js (npm i mermaid)
// Usage : node build-dossier.js
const { execFileSync } = require('child_process');
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');

const DOC = path.resolve(__dirname, '..');
const BUILD = path.join(DOC, 'build');
const OUT = path.join(DOC, 'OptiStock-Dossier-Projet-CDA.pdf');
fs.mkdirSync(BUILD, { recursive: true });

const mermaidSrc = process.env.MERMAID_JS || require.resolve('mermaid/dist/mermaid.min.js');
fs.copyFileSync(mermaidSrc, path.join(BUILD, 'mermaid.min.js'));
fs.copyFileSync(path.join(__dirname, 'dossier.css'), path.join(BUILD, 'dossier.css'));

const chapters = fs.readdirSync(path.join(DOC, 'dossier-projet')).filter(f => f.endsWith('.md')).sort()
  .map(f => path.join(DOC, 'dossier-projet', f));
const html = path.join(BUILD, 'dossier.html');
execFileSync('pandoc', [...chapters, '-f', 'markdown+pipe_tables+link_attributes', '-t', 'html5', '-s',
  '--number-sections', '--metadata', 'title=OptiStock - Dossier de projet CDA', '--highlight-style=tango', '--template', path.join(__dirname, 'dossier-template.html'),
  '--resource-path', path.join(DOC, 'dossier-projet'), '-o', html]);
let source = fs.readFileSync(html, 'utf8');
// liens d'images relatifs aux chapitres -> relatifs au dossier build
source = source.replace(/src="\.\.\/captures\//g, 'src="../captures/');

function tocHtml(pages) {
  const re = /<h([12])[^>]*?\sid="([^"]+)"[^>]*>(?:<span class="header-section-number">([^<]*)<\/span>\s*)?([\s\S]*?)<\/h\1>/g;
  let m, out = '<ul>', level = 1;
  while ((m = re.exec(source))) {
    const lv = Number(m[1]); const id = m[2]; const num = m[3] || ''; const title = m[4].replace(/<[^>]+>/g, '');
    if (lv > level) out += '<ul>'; if (lv < level) out += '</ul>'; level = lv;
    const pg = pages && pages[id] ? pages[id] : '';
    out += `<li><a href="#${id}"><span class="t">${num ? num + ' ' : ''}${title}</span><span class="pg">${pg}</span></a></li>`;
  }
  return out + (level === 2 ? '</ul>' : '') + '</ul>';
}

async function render(pages) {
  fs.writeFileSync(html, source.replace('__TOC__', tocHtml(pages)));
  const browser = await chromium.launch();
  const page = await browser.newPage();
  await page.goto('file://' + html, { waitUntil: 'load' });
  await page.waitForFunction(() => window.__mermaidDone === true, null, { timeout: 120000 });
  const err = await page.evaluate(() => window.__mermaidError);
  if (err) console.warn('Mermaid :', err);
  // ancres de titres -> marqueur texte invisible pour retrouver la page de chaque titre
  const ids = await page.evaluate(() => Array.from(document.querySelectorAll('main h1[id], main h2[id]')).map((h, i) => {
    const s = document.createElement('span'); s.textContent = 'QZ' + i + 'QZ ';
    s.style.cssText = 'font-size:2px;color:#fff;'; h.prepend(s); return h.id; }));
  fs.writeFileSync(path.join(BUILD, 'heading-ids.json'), JSON.stringify(ids));
  await page.pdf({ path: OUT, format: 'A4', preferCSSPageSize: true, printBackground: true, displayHeaderFooter: true,
    margin: { top: '18mm', bottom: '18mm', left: '17mm', right: '17mm' },
    headerTemplate: '<div style="width:100%;font-size:7.5px;color:#64748B;padding:0 17mm;display:flex;justify-content:space-between;font-family:Helvetica"><span>OptiStock - Dossier de projet</span><span>Titre professionnel CDA</span></div>',
    footerTemplate: '<div style="width:100%;font-size:8px;color:#64748B;padding:0 17mm;text-align:right;font-family:Helvetica"><span class="pageNumber"></span> / <span class="totalPages"></span></div>' });
  await browser.close();
}

(async () => {
  await render(null);
  const found = JSON.parse(execFileSync('python3', ['-c', `
import pdfplumber,re,json,sys
res={}
with pdfplumber.open(sys.argv[1]) as pdf:
    for i,p in enumerate(pdf.pages):
        for m in re.finditer(r'QZ(\\d+)QZ',(p.extract_text() or '')):
            res.setdefault(int(m.group(1)),i+1)
ids=json.load(open(sys.argv[2]))
print(json.dumps({ids[k]:v for k,v in res.items() if k < len(ids)}))`, OUT, path.join(BUILD, 'heading-ids.json')]).toString());
  await render(found);
  const n = execFileSync('python3', ['-c', 'import pypdf,sys;print(len(pypdf.PdfReader(sys.argv[1]).pages))', OUT]).toString().trim();
  console.log(`PDF genere : ${OUT} (${n} pages, ${Object.keys(found).length} titres pagines)`);
})();
