// Exporte les logos des technologies (paquet npm simple-icons) en PNG 256 px, couleur officielle,
// pour la diapositive « Stack technique » de la presentation. Usage : node export-logos.js
const path = require('path'); const fs = require('fs');
const si = require('simple-icons'); const { chromium } = require('playwright');
const OUT = path.join(__dirname, 'logos');
const SLUGS = ['openjdk', 'springboot', 'spring', 'springsecurity', 'jsonwebtokens', 'hibernate', 'apachemaven',
  'thymeleaf', 'html5', 'css3', 'javascript', 'postgresql', 'mongodb', 'junit5', 'sonarcloud',
  'docker', 'githubactions', 'git', 'github', 'intellijidea', 'postman'];
(async () => {
  fs.mkdirSync(OUT, { recursive: true });
  const b = await chromium.launch(); const p = await b.newPage({ viewport: { width: 256, height: 256 } });
  for (const slug of SLUGS) {
    const icon = si['si' + slug.charAt(0).toUpperCase() + slug.slice(1)];
    await p.setContent(`<html><body style="margin:0;background:transparent"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="256" height="256"><path fill="#${icon.hex}" d="${icon.path}"/></svg></body></html>`);
    await p.screenshot({ path: path.join(OUT, slug + '.png'), omitBackground: true, clip: { x: 0, y: 0, width: 256, height: 256 } });
    console.log(slug, icon.title, '#' + icon.hex);
  }
  await b.close();
})();
