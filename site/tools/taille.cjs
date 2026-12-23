// Images de secours de l'accueil (ordinateur sans carte graphique) : node tools/taille.cjs <dossier> <reste> <modulo> [largeur]
// 240 images de la pierre (du brut à la plongée) puis 60 de la bague, calculées par gem.js et home.js eux-mêmes ; reprend où il s'est arrêté.
const { chromium } = require('playwright'), http = require('http'), fs = require('fs'), path = require('path');
const [, , OUT, R = 0, M = 1] = process.argv, D = path.join(__dirname, '../dist'), T = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.webp': 'image/webp', '.svg': 'image/svg+xml', '.woff2': 'font/woff2' };
const s = http.createServer((q, r) => { let f = path.join(D, decodeURIComponent(q.url.split('?')[0])); if (f.endsWith('/')) f += 'index.html'; fs.readFile(f, (e, d) => {
  if (f.endsWith('home.js')) d = String(d).replace('const idle = () => Math.sin(performance.now() / 2600) * .22', 'const idle = () => 0').replace(/\nrequestAnimationFrame\(frame\);/, '\nwindow.T = { stone, ring, heroT, gem: () => gem };');
  if (f.endsWith('gem.js')) d = String(d).replace('-.5)*.016', '-.5)*.0');
  r.writeHead(e ? 404 : 200, { 'content-type': T[path.extname(f)] || 'x/x' }); r.end(e ? '' : d); }); }).listen(0, async () => {
  const b = await chromium.launch({ args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'] }), p = await b.newPage({ viewport: { width: 1600, height: 900 } });
  p.on('pageerror', e => console.log('ERR', e.message)); await p.goto('http://127.0.0.1:' + s.address().port + '/?3d'); await p.waitForFunction('window.T && T.gem()', null, { timeout: 60000 }); await p.waitForTimeout(3000);
  await p.evaluate(() => T.gem().size(1280, 720)); let k = 0; const z = Date.now();
  for (let i = 0; i < 300; i++) { const f = path.join(OUT, String(i).padStart(3, '0')); if (i % M != R || fs.existsSync(f + '.json')) continue;
    const r = await p.evaluate(i => { const s = i < 240 ? T.stone(T.heroT(i / 239 * 5), 99) : T.ring((i - 240) / 59); s.time = 1; s.fade = 1; const n = T.gem().render(s); return { n: [n.done, n.ang], d: document.getElementById('gGl').toDataURL('image/webp', .97) }; }, i);
    fs.writeFileSync(f + '.webp', Buffer.from(r.d.split(',')[1], 'base64')); fs.writeFileSync(f + '.json', JSON.stringify(r.n)); if (++k % 10 === 0) console.log(k, (Date.now() - z) / k | 0); }
  console.log('fini', k); await b.close(); s.close(); });
