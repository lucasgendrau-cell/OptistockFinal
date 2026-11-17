// Genere documentation/OptiStock-Preparation-Jury.pdf a partir de PREPARATION-JURY.md
const { execFileSync } = require('child_process'); const fs = require('fs'); const path = require('path');
const { chromium } = require('playwright');
const DOC = path.resolve(__dirname, '..'); const BUILD = path.join(DOC, 'build'); fs.mkdirSync(BUILD, { recursive: true });
const html = path.join(BUILD, 'preparation.html');
fs.copyFileSync(path.join(__dirname, 'dossier.css'), path.join(BUILD, 'dossier.css'));
execFileSync('pandoc', [path.join(DOC, 'PREPARATION-JURY.md'), '-s', '-t', 'html5', '--metadata', 'title=OptiStock — Préparation jury',
  '-c', 'dossier.css', '-o', html]);
let s = fs.readFileSync(html, 'utf8').replace('</head>', `<style>
h1{page-break-before:auto;margin-top:8mm} header#title-block-header{display:none}
h3{font-size:12.5pt;margin-top:7mm;color:#0F172A;border-bottom:1px solid #E2E8F0;padding-bottom:1mm}
p strong:first-child{color:#1D4ED8}
.task-list, ul{list-style:none} input[type=checkbox]{margin-right:2mm}</style></head>`);
fs.writeFileSync(html, s);
(async () => { const b = await chromium.launch(); const p = await b.newPage(); await p.goto('file://' + html);
  const out = path.join(DOC, 'OptiStock-Preparation-Jury.pdf');
  await p.pdf({ path: out, format: 'A4', printBackground: true, displayHeaderFooter: true,
    margin: { top: '16mm', bottom: '16mm', left: '16mm', right: '16mm' },
    headerTemplate: '<div style="width:100%;font-size:7.5px;color:#64748B;padding:0 16mm;font-family:Helvetica">OptiStock — Préparation au jury</div>',
    footerTemplate: '<div style="width:100%;font-size:8px;color:#64748B;padding:0 16mm;text-align:right;font-family:Helvetica"><span class="pageNumber"></span> / <span class="totalPages"></span></div>' });
  await b.close(); console.log('PDF : ' + out); })();
