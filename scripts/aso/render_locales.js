// Render every locale's 8 frames + feature graphic from locales.json into frames/<locale>/.
// Auto-shrinks copy so it never collides with the phone.
//   NODE_PATH=/opt/homebrew/lib/node_modules node scripts/aso/render_locales.js  (playwright or puppeteer) scripts/aso/locales.json [locale,...]
const fs = require('fs'); const path = require('path');
// Playwright if present, otherwise the globally installed puppeteer (same calls for what we need).
let chromium;
try { chromium = require('playwright').chromium; }
catch (e) {
  const pp = require('puppeteer');
  chromium = { launch: async () => { const b = await pp.launch({ headless: true }); return {
    newPage: async ({ viewport }) => { const p = await b.newPage(); await p.setViewport({ width: viewport.width, height: viewport.height, deviceScaleFactor: 1 }); return p; },
    close: () => b.close() }; } };
}
const sleep = ms => new Promise(r => setTimeout(r, ms));
// slot -> cleaned capture (see crop.py); slot 1 is a collage of four real template pages (frame_grid.html)
const SLOT_IMG = { 1:'clean/preview.png', 2:'clean/preview.png', 3:'clean/editor.png', 4:'clean/export.png',
                   5:'clean/letters_a.png', 6:'clean/customize.png', 7:'clean/signature.png', 8:'clean/languages.png' };
const SLOT_NAME = { 1:'01_templates', 2:'02_preview', 3:'03_editor', 4:'04_pdf_export',
                    5:'05_cover_letters', 6:'06_customize', 7:'07_signature', 8:'08_languages' };
const FEATURE_IMG = 'clean/preview.png';
const CJK = new Set(['ja-JP', 'ko-KR', 'zh-TW', 'zh-CN', 'th']);
const fill = (tpl, vars) => Object.entries(vars).reduce((h, [k, v]) => h.split(`{{${k}}}`).join(String(v)), tpl);
const b64 = f => 'data:image/png;base64,' + fs.readFileSync(path.join(__dirname, 'caps', f)).toString('base64');
(async () => {
  const L = JSON.parse(fs.readFileSync(process.argv[2], 'utf8'));
  const only = process.argv[3] ? process.argv[3].split(',') : Object.keys(L);
  const frameTpl = fs.readFileSync(__dirname + '/frame.html', 'utf8'), gridTpl = fs.readFileSync(__dirname + '/frame_grid.html', 'utf8'), featTpl = fs.readFileSync(__dirname + '/feature.html', 'utf8');
  const b = await chromium.launch({ headless: true });
  for (const loc of only) {
    const d = L[loc]; if (!d) { console.error('no spec for', loc); continue; }
    const out = `${__dirname}/frames/${loc}`; fs.mkdirSync(out, { recursive: true });
    const cls = [d.rtl ? 'rtl' : '', CJK.has(loc) ? 'cjk' : ''].join(' ').trim();
    const page = await b.newPage({ viewport: { width: 1080, height: 1920 }, deviceScaleFactor: 1 });
    for (const [n, s] of Object.entries(d.slots)) {
      const html = n === '1'
        ? fill(gridTpl, { cls, img1: b64('clean/page_page1.png'), img2: b64('clean/page_page2.png'), img3: b64('clean/page_page3.png'), img4: b64('clean/page_page5.png'), kicker: s[0], headline: s[1], sub: s[2] })
        : fill(frameTpl, { cls, img: b64(SLOT_IMG[n]), kicker: s[0], headline: s[1], sub: s[2] });
      await page.setContent(html, { waitUntil: 'load' });
      await page.evaluate(() => { // shrink until the copy block clears the phone at 600px
        const r = document.documentElement.style; let h1 = 96, sub = 40, copy = document.querySelector('.copy');
        while (copy.getBoundingClientRect().bottom > 560 && h1 > 56) { h1 -= 4; sub = Math.max(30, sub - 1); r.setProperty('--h1', h1 + 'px'); r.setProperty('--sub', sub + 'px'); }
      });
      await sleep(80);
      await page.screenshot({ path: `${out}/${SLOT_NAME[n]}.png`, type: 'png' });
    }
    await page.close();
    const fp = await b.newPage({ viewport: { width: 1024, height: 500 }, deviceScaleFactor: 1 });
    const f = d.feature;
    await fp.setContent(fill(featTpl, { cls, img: b64(FEATURE_IMG), h1: f[0], sub: f[1], p1: f[2], p2: f[3], p3: f[4] }), { waitUntil: 'load' });
    await fp.evaluate(() => { const r = document.documentElement.style; let h1 = 66, sub = 25, copy = document.querySelector('.copy');
      while (copy.getBoundingClientRect().bottom > 470 && h1 > 38) { h1 -= 3; sub = Math.max(19, sub - 0.5); r.setProperty('--h1', h1 + 'px'); r.setProperty('--sub', sub + 'px'); } });
    await sleep(80);
    await fp.screenshot({ path: `${out}/featureGraphic.png`, type: 'png' }); await fp.close();
    console.log('rendered', loc);
  }
  await b.close();
})().catch(e => { console.error('ERR', e.message); process.exit(1); });
