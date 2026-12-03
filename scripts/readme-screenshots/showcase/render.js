// Builds the framed README images in docs/showcase from docs/screenshots.
// Run from the repo root after the README Screenshots workflow:
//   npm i playwright && node scripts/readme-screenshots/showcase/render.js
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');

const root = process.cwd();
const tpl = fs.readFileSync(path.join(__dirname, 'card.html'), 'utf8');
const cards = [
  ['home', 'Every link, one tap away', 'Save web links and app deep links, then open them instantly.', ''],
  ['grid', 'Rich link previews', 'Switch to a grid and see each page at a glance.', ''],
  ['add-menu', 'Add links your way', 'Type one in, paste from the clipboard or scan a QR code.', ''],
  ['add-link', 'Names, notes and tags', 'Fetch the title and image automatically, then add your own details.', ''],
  ['settings', 'Backups and themes', 'Export to CSV or HTML, sync to a file, pick a theme and language.', ''],
  ['home-dark', 'Made for the dark too', 'Material 3 Expressive, in light and dark.', 'dark'],
];

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 600, height: 1000 }, deviceScaleFactor: 2 });
  fs.mkdirSync(path.join(root, 'docs/showcase'), { recursive: true });
  for (const [name, title, sub, cls] of cards) {
    const img = 'file://' + path.join(root, 'docs/screenshots', `${name}.png`);
    const html = tpl.replace('__CLASS__', cls).replace('__TITLE__', title).replace('__SUB__', sub).replace('__IMG__', img);
    const tmp = path.join(require('os').tmpdir(), `deepr-card-${name}.html`);
    fs.writeFileSync(tmp, html);
    await page.goto('file://' + tmp);
    await page.waitForTimeout(800);
    await page.screenshot({ path: path.join(root, 'docs/showcase', `${name}.png`) });
  }
  await browser.close();
})();
