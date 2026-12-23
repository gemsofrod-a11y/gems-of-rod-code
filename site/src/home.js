/* Accueil (refonte du 23/12/2026, validée par Sébastien sur la vidéo « Projet de refonte ») :
   le défilement taille la pierre facette par facette, on y entre, les photos des pièces se
   retournent facette par facette, la boutique se range par couleur, la bague se forme.
   Tout le contenu est déjà dans la page (build.py) ; ce script ne fait que l'animer.
   Ordinateur sans carte graphique utilisable, ou trop lente : la même pierre en images calculées d'avance (classe g-lite,
   tools/taille.cjs). Moins d'animations demandées, ou téléphone sans WebGL : images fixes (classe g-still). */
{
const $ = id => document.getElementById(id), root = document.documentElement;
const calm = matchMedia('(prefers-reduced-motion: reduce)').matches;
const cl = x => x < 0 ? 0 : x > 1 ? 1 : x, sm = x => { x = cl(x); return x * x * x * (x * (6 * x - 15) + 10); }, out = x => 1 - Math.pow(1 - cl(x), 4);
const seg = (t, a, b) => sm((t - a) / (b - a)), lin = (t, a, b) => cl((t - a) / (b - a));
const mix = (a, b, k) => Array.isArray(a) ? a.map((v, i) => v + (b[i] - v) * k) : a + (b - a) * k;
const K = (t, ks) => { if (t <= ks[0][0]) return ks[0][1]; for (let i = 1; i < ks.length; i++) if (t <= ks[i][0]) return mix(ks[i - 1][1], ks[i][1], seg(t, ks[i - 1][0], ks[i][0])); return ks[ks.length - 1][1]; };
const vh = () => innerHeight;

/* ---- titres : les mots arrivent un par un, les lettres passent de rondes à taillées (axe SHRP) ---- */
const words = el => { if (!el) return []; const t = el.textContent.trim(), cut = /\s/.test(t) ? t.split(/\s+/) : [...t];
  el.setAttribute('aria-label', t); const sp = /\s/.test(t) ? ' ' : ''; el.textContent = '';
  return cut.map((w, i) => { const s = document.createElement('span'); s.className = 'g-w'; s.setAttribute('aria-hidden', 'true'); s.textContent = w; if (i && sp) el.append(sp); el.append(s); return s; }); };
const play = (ws, a, b) => ws.forEach((w, i) => { const x = out(a * (1 + ws.length * .08) - i * .08), q = cl(b);
  w.style.opacity = x * (1 - q); w.style.transform = x < 1 || q ? `translateY(${((1 - x) * 34 - q * 14).toFixed(1)}px)` : 'none'; w.style.fontVariationSettings = `'SHRP' ${(100 * sm(a * 1.6 - .3 - i * .05)).toFixed(0)}`; });

const hero = $('gHero'), pieces = $('gPieces'), ringS = $('sur-mesure');
const t1 = calm ? [] : words($('gT1')), t3 = calm ? [] : words($('gT3')), t7 = calm ? [] : words($('gT7'));
const born = performance.now();
let gem = null, still = calm, q = 1, seen = {}, drag = { v: 0, a: 0, on: false }, sHero = 0, sRing = -.6, last = 0, slow = 0, frames = 0, was = 0, lock = false;
if (still) root.classList.add('g-still');

/* ---- état de la pierre : t suit la chronologie de la vidéo ---- */
const STEPS = [[0, 2.6], [.55, 5.2], [2.95, 14.2], [3.75, 17.4], [5, 21.1]];        // écrans défilés → instant
const heroT = p => { for (let i = 1; i < STEPS.length; i++) if (p <= STEPS[i][0]) return STEPS[i - 1][1] + (p - STEPS[i - 1][0]) / (STEPS[i][0] - STEPS[i - 1][0]) * (STEPS[i][1] - STEPS[i - 1][1]); return STEPS[STEPS.length - 1][1]; };
const BORD = [.095, .012, .034], NOIR = [.010, .0018, .0055];
const idle = () => Math.sin(performance.now() / 2600) * .22;
const fit = () => { const a = innerWidth / vh(); return { wide: a > 1 ? cl((a - 1) / .4) : 0, k: Math.min(1, a / .5625) }; };
function stone(t, intro) {
  const { wide, k } = fit(), s = { time: performance.now() / 1000 % 60, gx: 0, camZ: 5, ring: 0, z: 0, tint: 1 };
  s.cut = t < 5.2 ? 0 : t < 7 ? sm((t - 5.2) / 1.8) : t < 10.4 ? 1 + (t - 7) / 3.4 : t < 13.3 ? 2 + (t - 10.4) / 2.9 : t < 14.1 ? 3 + (t - 13.3) / .8 : 4;
  const free = 1 - seg(t, 17.2, 18.2);
  s.ry = (t > 14.4 ? K(t, [[14.4, 6.05], [15.7, 6.35], [16.5, 6.7], [17.6, 6.32], [19, 6.2832], [23, 6.9]]) : .35 + t * .20 + seg(t, 5.2, 14.4) * 3.0) + (idle() + drag.a) * free;
  s.rx = K(t, [[0, .15], [5.4, .32], [7.3, -.62], [10.0, -.72], [11.4, .62], [13.4, .80], [15.0, 1.02], [15.7, 1.02], [16.4, .80], [17.4, 1.22], [18.8, 1.5]]);
  s.rz = K(t, [[0, .18], [6, .05], [14, 0]]);
  const dive = seg(t, 17.6, 19.4), big = K(t, [[0, .70], [5.2, .76], [7.2, .80], [13.6, .98], [15.2, 1.02]]);
  s.s = big * mix(mix(k, 1.22, wide), 1, dive); s.y = mix(K(t, [[0, .42], [5.2, .36], [14, .34], [15.6, .30], [17.8, .28]]), 0, Math.max(wide, seg(t, 17.8, 19.2)));
  s.x = wide * .95 * (1 - dive) * Math.min(1.25, innerWidth / vh() / 1.5);
  if (t > 17.6) s.camZ = 5 - 5.15 * Math.pow(cl((t - 17.6) / 2.6), 2.1) - cl((t - 20.2) / 2) * .2;
  s.line = K(t, [[5.2, 0], [6, .8], [13.8, .8], [15.0, 0]]); s.photo = seg(t, 19.2, 20.3); s.fade = seg(intro, 0, 1.6);
  s.glow = K(t, [[2.6, .35], [14, .3], [15.5, .6], [18, .4], [21, .1]]) * cl(.2 + intro / 2); s.gy = mix(.25, 0, wide); s.gx = s.x * .5;
  s.sigA = [.42, 1.15, .28]; s.sigB = [.08, .42, 1.25];
  s.bgA = K(t, [[3, BORD], [14, BORD], [18, [.12, .02, .06]], [20, [.05, .008, .03]]]); s.bgB = NOIR; return s;
}
function ring(u) {                                                                  // u : 0 à l'arrivée, 1 bague formée
  const { wide, k } = fit(), t = 39.4 + 3.8 * u, s = { time: performance.now() / 1000 % 60, cut: 4, camZ: 5, z: 0, tint: 1, line: 0, photo: 0, rz: 0 };
  const own = seg(t, 42.2, 43.2);
  s.ry = K(t, [[39.4, -1.5], [42.2, .55], [43.2, .62]]) + (idle() * 1.6 + drag.a) * own; s.rx = K(t, [[39.4, 1.35], [41.2, 1.1], [42.8, .40]]);
  s.s = K(t, [[39.4, .5], [41, .92], [42.6, .49]]) * mix(Math.max(.86, k), 1.3, wide); s.y = K(t, [[39.4, .2], [41, .30], [42.6, mix(1.12, 1.02, wide)]]);
  s.x = wide * .95 * Math.min(1.25, innerWidth / vh() / 1.5); s.ring = t < 41.25 ? 0 : Math.max(.002, seg(t, 41.2, 42.9)); s.fade = seg(t, 39.2, 40);
  s.glow = .4; s.gy = mix(.3, 0, wide); s.gx = s.x * .5; s.sigA = [.42, 1.15, .28]; s.sigB = [.08, .42, 1.25]; s.bgA = BORD; s.bgB = NOIR; return s;
}

/* ---- canevas de la pierre ---- */
let cv = $('gGl'), lite = false; let cw = 0, ch = 0;
function resize(force) { if (lite) return; const w = cv.offsetWidth, h = cv.offsetHeight; if (!force && w === cw && Math.abs(h - ch) < 2) return; cw = w; ch = h;
  const d = Math.min(devicePixelRatio || 1, 2) * q; gem.size(Math.max(2, Math.round(w * d)), Math.max(2, Math.round(h * d))); }
const stills = () => { still = true; lite = false; gem = null; root.classList.remove('g-on', 'g-lite'); root.classList.add('g-still'); };
/* images calculées d'avance : une sur 4 d'abord (1 Mo), le reste ensuite ; la plus proche déjà prête est affichée */
const LITE = '5082f705';
async function images() {
  const base = (root.dataset.root || '') + 'img/taille/', pack = async n => { const r = await fetch(base + n + '.bin?v=' + LITE); if (!r.ok) throw 0; const b = await r.arrayBuffer(), l = new Uint32Array(b, 0, 1)[0], h = JSON.parse(new TextDecoder().decode(new Uint8Array(b, 4, l))); let o = 4 + l;
    h.i.forEach((i, k) => { src[i] = new Blob([new Uint8Array(b, o, h.z[k])], { type: 'image/webp' }); info[i] = h.n[k]; o += h.z[k]; }); };
  const src = [], info = [], ready = new Map(), wait = new Set(), c = document.createElement('canvas'); c.id = 'gGl'; c.width = 1280; c.height = 720; c.setAttribute('aria-hidden', 'true'); const x = c.getContext('2d', { alpha: false });
  await pack('a'); pack('b').catch(() => {}); cv.replaceWith(c); cv = c; let shown = -1, at = 0, dir = 1;
  const get = i => { if (!src[i] || ready.has(i) || wait.has(i) || wait.size > 5) return; wait.add(i); createImageBitmap(src[i]).then(b => { if (Math.abs(i - at) > 30) b.close(); else ready.set(i, b); }, () => {}).finally(() => wait.delete(i)); };
  return { size() {}, atlas() {}, render(s) { const i = Math.round(s.n), lo = s.n < 240 && i < 240 ? 0 : 240, hi = lo ? 299 : 239; if (i !== at) dir = i > at ? 1 : -1; at = i;
    for (let k = 0; k < 14; k++) for (const j of k < 5 ? [i + k * dir, i - k * dir] : [i + k * dir]) if (j >= lo && j <= hi) get(j);
    ready.forEach((b, j) => { if (Math.abs(j - i) > 24 || j < lo || j > hi) { b.close(); ready.delete(j); } });
    let n = -1; ready.forEach((b, j) => { if (n < 0 || Math.abs(j - i) < Math.abs(n - i)) n = j; }); if (n >= 0 && n !== shown) { x.drawImage(ready.get(n), 0, 0); shown = n; }
    c.style.opacity = n < 0 && shown < 0 ? 0 : s.fade.toFixed(3); const f = info[i] || info[n] || [0, null]; return { done: f[0], ang: f[1] }; } };
}
async function giveUp() { gem = null; if (still || lite) return stills(); if (innerWidth / vh() < 1.25 || !window.createImageBitmap) return stills();
  lite = true; root.classList.add('g-on', 'g-lite'); try { gem = await images(); frames = 0; slow = 16; } catch (e) { stills(); } }
if (!still) (async () => {
  let g = null; try { g = window.Gem && await window.Gem(cv); } catch (e) {}
  if (!g) return giveUp(); gem = g; resize(true); root.classList.add('g-on');
  cv.addEventListener('webglcontextlost', () => { if (!lite) giveUp(); });
  /* photos des pièces reflétées dans les facettes : les mêmes que celles de la section suivante */
  const ims = [...document.querySelectorAll('#gFrame img')].slice(0, 6), at = document.createElement('canvas'); at.width = 1920; at.height = 1280; const a = at.getContext('2d'); a.fillStyle = '#3c1428'; a.fillRect(0, 0, 1920, 1280);
  ims.forEach(i => { i.loading = 'eager'; }); await Promise.all(ims.map(i => i.decode().catch(() => {})));
  for (let i = 0; i < 6 && ims.length; i++) { const im = ims[i % ims.length], z = Math.min(im.naturalWidth, im.naturalHeight) * .85; if (z) a.drawImage(im, (im.naturalWidth - z) / 2, (im.naturalHeight - z) / 2, z, z, (i % 3) * 640, Math.floor(i / 3) * 640, 640, 640); }
  if (gem) gem.atlas(at);
})();
/* la pierre et la bague tournent sous le doigt ou la souris */
for (const el of [hero, ringS]) if (el && !calm) { let x0 = null;
  el.addEventListener('pointerdown', e => { if (e.target.closest('a,button')) return; x0 = e.clientX; drag.on = true; });
  addEventListener('pointermove', e => { if (x0 === null || lite) return; const d = (e.clientX - x0) / Math.min(innerWidth, 700) * 4.2; x0 = e.clientX; drag.a += d; drag.v = d; });
  for (const ev of ['pointerup', 'pointercancel']) addEventListener(ev, () => { x0 = null; drag.on = false; }); }

/* ---- pièces : la photo se retourne facette par facette ---- */
const slides = [...document.querySelectorAll('#gFrame .g-sl')], pc = $('gFacets'), c2 = pc && pc.getContext('2d');
let PW = 0, PH = 0, PR = 1, tiles = [], cur = 0, prev = 0, tFlip = -9, dirty = true, wasFly = -1;
const cutPath = (c, w, h, k) => { c.beginPath(); [[k, 0], [w - k, 0], [w, k], [w, h - k], [w - k, h], [k, h], [0, h - k], [0, k]].forEach((p, i) => i ? c.lineTo(...p) : c.moveTo(...p)); c.closePath(); };
function layoutPieces() {
  const f = $('gFrame'); if (!f || !pc) return; PW = f.offsetWidth; PH = f.offsetHeight; PR = Math.min(devicePixelRatio || 1, 3); dirty = true;
  pc.width = pieces.offsetWidth * PR; pc.height = pc.offsetHeight * PR;
  const k = PW * .1, B = [[k, 0], [PW - k, 0], [PW, k], [PW, PH - k], [PW - k, PH], [k, PH], [0, PH - k], [0, k]], C = [PW / 2, PH / 2];
  const mid = (a, b) => [(a[0] + b[0]) / 2, (a[1] + b[1]) / 2], sc = (p, z) => [C[0] + (p[0] - C[0]) * z, C[1] + (p[1] - C[1]) * z], G = []; B.forEach((p, i) => G.push(p, mid(p, B[(i + 1) % 8])));
  const S = G.filter((_, i) => i % 2).map(p => sc(p, .70)), T = G.filter((_, i) => i % 2 === 0).map(p => sc(p, .50)), o = [];
  for (let i = 0; i < 8; i++) { const j = (i + 1) % 8, h = (i + 7) % 8; o.push([T[i], T[j], S[i]], [T[i], S[i], G[2 * i], S[h]], [S[i], G[2 * i], G[2 * i + 1]], [S[i], G[2 * i + 1], G[(2 * i + 2) % 16]]); }
  for (let i = 0; i < 8; i += 2) o.push([C, T[i], T[i + 1], T[(i + 2) % 8]]);
  tiles = o.map(p => ({ p, c: p.reduce((a, z) => [a[0] + z[0] / p.length, a[1] + z[1] / p.length], [0, 0]) }));
}
const cover = im => { if (!im.naturalWidth) return; const r = Math.max(PW / im.naturalWidth, PH / im.naturalHeight), w = im.naturalWidth * r, h = im.naturalHeight * r; c2.drawImage(im, (PW - w) / 2, (PH - h) / 2, w, h); };
function facets(join, now) {                                                         // join : 0 éclaté → 1 photo formée
  const f = $('gFrame').getBoundingClientRect(), o = pc.getBoundingClientRect(), ox = f.left - o.left, oy = f.top - o.top, u = (now - tFlip) / 1000, flip = u < 1.6 && prev !== cur;
  const img = i => slides[i].firstElementChild, key = join; if (!flip && join >= 1 && !dirty && wasFly >= 1) return; dirty = !img(cur).complete; wasFly = key;
  const base = () => c2.setTransform(PR, 0, 0, PR, ox * PR, oy * PR); c2.setTransform(1, 0, 0, 1, 0, 0); c2.clearRect(0, 0, pc.width, pc.height); if (join <= 0) return;
  if (!flip && join >= 1) { prev = cur; base(); c2.save(); cutPath(c2, PW, PH, PW * .1); c2.clip(); cover(img(cur)); c2.restore(); return; }
  for (const f of tiles) {
    const dl = Math.hypot(f.c[0] / PW - .8, f.c[1] / PH - .85) * .55; let k = flip ? sm((u - dl) / .75) : 1, fly = 0, light = 0;
    if (join < 1) { const j = sm(join * 1.7 - dl * .8); if (j <= 0) continue; fly = 1 - j; }
    base(); c2.save(); c2.translate(f.c[0], f.c[1]);
    if (fly) { const dx = f.c[0] - PW / 2, dy = f.c[1] - PH / 2; c2.translate(dx * fly * 1.7, dy * fly * 1.7); c2.rotate(fly * (dx > 0 ? .9 : -.9)); c2.scale(1 - fly * .5, Math.cos(fly * 1.4)); c2.globalAlpha = cl((1 - fly) * 1.6); light = fly * .35; }
    else if (k > 0 && k < 1) { const an = k * Math.PI, ax = Math.atan2(f.c[1] - PH / 2, f.c[0] - PW / 2); c2.rotate(ax); c2.scale(Math.max(.02, Math.abs(Math.cos(an))), 1); c2.rotate(-ax); light = Math.sin(an) * .55; }
    c2.beginPath(); f.p.forEach((z, i) => { const x = z[0] - f.c[0], y = z[1] - f.c[1], l = Math.hypot(x, y) || 1, X = x + x / l * .9, Y = y + y / l * .9; i ? c2.lineTo(X, Y) : c2.moveTo(X, Y); }); c2.closePath(); c2.clip();
    c2.translate(-f.c[0], -f.c[1]); cover(img(flip && k < .5 ? prev : cur)); if (light > .004) { c2.fillStyle = `rgba(255,238,226,${light * .7})`; c2.fillRect(-9, -9, PW + 18, PH + 18); }
    c2.restore();
  }
}
let txT;
function setPiece(i, now) {
  if (i === cur || !slides[i]) return; prev = cur; cur = i; tFlip = calm ? -9e9 : now; dirty = true; const d = slides[i].dataset, x = $('gInfo'); x.classList.add('g-out'); pieces.style.setProperty('--tint', d.tint);
  clearTimeout(txT); txT = setTimeout(() => { $('xName').textContent = d.name; $('xMeta').textContent = d.meta; $('xPrice').textContent = d.price; $('xLink').href = d.href; x.classList.remove('g-out'); }, calm ? 0 : 300);
}
if (pieces && slides.length) { pieces.style.setProperty('--tint', slides[0].dataset.tint); layoutPieces(); slides.forEach(s => s.firstElementChild.addEventListener('load', () => { dirty = true; })); }

/* ---- par la couleur : la boutique disposée comme une pierre taillée ---- */
const wheel = $('gWheel'), sts = wheel ? [...wheel.querySelectorAll('.g-st')].map(e => ({ e, cols: e.dataset.col.split(' '), x: 0, y: 0, s: 0, o: 0, cap: 0 })) : [];
let pick = '', ww = 0, wcols = 0, wOpen = 0, wLive = false, wBorn = 0;
function wheelLayout() {
  if (!wheel) return; ww = wheel.offsetWidth; const phone = ww < 640, heart = sts.find(c => c.e.dataset.heart !== undefined) || sts[0], rest = sts.filter(c => c !== heart);
  const isIn = i => i % 8 === 1 || i % 8 === 4 || i % 8 === 6, cnt = [0, 0]; rest.forEach((c, i) => { c.q = isIn(i) ? 1 : 0; c.n = cnt[c.q]++; }); heart.q = 2;
  const cell = phone ? (ww - 18) / 2 : (ww - 22 * 4) / 5; wcols = phone ? 2 : 5; wheel.style.setProperty('--cell', '200px');
  wheel._ = { phone, cnt, heart, cell, gap: phone ? 18 : 22, H: phone ? ww * 1.32 : 720, chip: phone ? ww * .135 : 80, big: phone ? ww * .28 : 190, R: phone ? [[ww * .425, ww * .575], [ww * .25, ww * .345]] : [[Math.min(520, ww * .45), 312], [Math.min(310, ww * .27), 172]] };
  heightFor();
}
function heightFor() { const g = wheel._, n = sts.filter(c => !pick || c.cols.includes(pick)).length; wheel.style.height = (pick ? Math.ceil(n / wcols) * (g.cell + 84) : g.H) + 'px'; }
function wheelStep(now, dt) {
  const g = wheel._, b = wheel.getBoundingClientRect(); if (b.top > vh() || b.bottom < 0) return; if (!wBorn && b.top < vh() * .75) wBorn = now;
  const age = wBorn ? (now - wBorn) / 1000 : 0, rot = calm ? 0 : -(b.top - vh() * .2) / vh() * .5, H = g.H, ease = calm ? 1 : 1 - Math.exp(-dt * 6.5); let n = 0;
  sts.forEach((c, i) => {
    const on = !pick || c.cols.includes(pick); let x, y, s, o = on ? 1 : 0, cap = 0;
    if (pick && on) { const k = n++; x = (k % wcols) * (g.cell + g.gap) + g.cell / 2; y = Math.floor(k / wcols) * (g.cell + 84) + g.cell / 2; s = g.cell; cap = 1; }
    else if (c === g.heart) { x = ww / 2; y = H / 2; s = g.big; }
    else { const a = (c.n + (c.q ? .4 : 0)) / g.cnt[c.q] * 6.28318 - 1.57 + rot, z = 1 / Math.pow(Math.pow(Math.abs(Math.cos(a)), 4) + Math.pow(Math.abs(Math.sin(a)), 4), .25); x = ww / 2 + Math.cos(a) * g.R[c.q][0] * z; y = H / 2 + Math.sin(a) * g.R[c.q][1] * z; s = g.chip; }
    if (pick && !on) s = g.chip * .5;
    if (!calm && age < .05 + i * .022) { o = 0; if (!c.go) { c.x = ww / 2; c.y = H / 2; c.s = g.chip * .3; } } else c.go = true;
    const lag = c.go ? ease : 0; c.x += (x - c.x) * lag; c.y += (y - c.y) * lag; c.s += (s - c.s) * lag; c.o += (o - c.o) * (calm ? 1 : Math.min(1, ease * 1.3)); c.cap += (cap - c.cap) * (cap ? ease * .7 : ease * 2 > 1 ? 1 : ease * 2);
    const st = c.e.style; st.transform = `translate(${(c.x - c.s / 2).toFixed(2)}px,${(c.y - c.s / 2).toFixed(2)}px)`; st.width = c.s.toFixed(2) + 'px'; st.setProperty('--s', c.s.toFixed(2) + 'px'); st.opacity = c.o.toFixed(3); st.setProperty('--cap', c.cap.toFixed(3)); st.visibility = c.o < .02 ? 'hidden' : 'visible'; st.zIndex = on ? 2 : 1;
  });
}
if (wheel) {
  wheel.classList.add('g-live'); wheelLayout(); const sec = $('gCol');
  $('gHues').addEventListener('click', e => { const b = e.target.closest('button'); if (!b) return; pick = b.dataset.c; [...$('gHues').children].forEach(x => x.setAttribute('aria-pressed', x === b)); sts.forEach(c => { const on = !pick || c.cols.includes(pick); c.e.tabIndex = on ? 0 : -1; c.e.toggleAttribute('aria-hidden', !on); if (!on) c.e.setAttribute('aria-hidden', 'true'); }); sec.style.setProperty('--tint', b.dataset.tint); heightFor(); });
}

/* ---- boucle ---- */
const shotIn = el => { const b = el.getBoundingClientRect(); return b.bottom > 0 && b.top < vh(); };
function frame(now) {
  requestAnimationFrame(frame); const dt = Math.min(.5, (now - last) / 1000 || .016); const raw = now - last; last = now; if (document.hidden) return;
  const y = scrollY, soft = 1 - Math.exp(-dt * 9);
  if (!drag.on) { drag.a += drag.v; drag.v *= Math.exp(-dt * 3); if (Math.abs(drag.v) < 1e-4) drag.v = 0; drag.a *= Math.exp(-dt * .35); } else drag.v *= Math.exp(-dt * 8);
  let draw = null;
  if (!still && hero) {
    const target = (y - hero.offsetTop) / vh(); sHero += (target - sHero) * soft; const t = heroT(cl(sHero / 5) * 5), intro = (now - born) / 1000, vis = shotIn(hero) || (pieces && y < pieces.offsetTop + vh() * .5);
    if (vis) {
      play(t1, cl((intro - .5) / 1.6), lin(t, 4.2, 4.9)); $('gS1').style.opacity = 1 - lin(t, 4.4, 5.1); $('gS1').style.visibility = t > 5.1 ? 'hidden' : 'visible';
      const h = Math.min(lin(t, 5.4, 6), 1 - lin(t, 14.2, 14.7)); $('gHud').style.opacity = h; $('gHud').style.visibility = h <= 0 ? 'hidden' : 'visible';
      play(t3, lin(t, 14.7, 15.9), lin(t, 17.5, 18.1)); $('gS3').style.visibility = t < 14.6 || t > 18.2 ? 'hidden' : 'visible'; draw = stone(t, intro); draw.n = cl(sHero / 5) * 239;
      if (pieces) { const jn = (y - pieces.offsetTop) / vh(); draw.fade = Math.min(draw.fade, 1 - cl(jn * 3)); }
    }
  }
  if (pieces && slides.length) { const b = pieces.getBoundingClientRect();
    if (b.top < vh() && b.bottom > 0) { const p = -b.top / vh(), lead = still ? 0 : .7, n = slides.length; pieces.style.setProperty('--on', still ? 1 : sm(p * 2.6).toFixed(3)); pieces.classList.toggle('g-ready', still || p > .42);
      setPiece(Math.max(0, Math.min(n - 1, Math.floor((p - lead) / .8))), now); facets(still ? 1 : cl(p / .62), now); } }
  if (wheel) wheelStep(now, dt);
  if (!still && ringS) { const b = ringS.getBoundingClientRect(); if (b.top < vh() && b.bottom > 0) { const u = (vh() * .55 - b.top) / (vh() * 1.35); sRing += (u - sRing) * soft; draw = ring(cl(sRing)); draw.n = 240 + cl(sRing) * 59; play(t7, lin(sRing, .8, 1.12), 0); $('gRingT').classList.toggle('g-in', sRing > .98); } }
  cv.style.visibility = draw && gem ? 'visible' : 'hidden';
  if (draw && gem) {
    resize(); const info = gem.render(draw);
    if (!seen.f || seen.f !== info.done) { $('gFn').textContent = seen.f = info.done; } const an = info.ang === null ? '' : info.ang.toLocaleString(root.lang || 'fr', { minimumFractionDigits: 1, maximumFractionDigits: 1 }) + '°'; if (an !== seen.a) $('gAng').textContent = seen.a = an;
    const st = Math.min(3, Math.floor(draw.cut)); if (st !== seen.s) { seen.s = st; [...$('gStages').children].forEach((e, i) => e.classList.toggle('on', i <= st)); }
    /* qualité ajustée au téléphone : on baisse la finesse si l'image saccade, puis on passe aux images fixes */
    if (!lite && ++frames > 20 && raw < 1000) { slow = slow * .9 + raw * .1; if (slow > 70 && !/[?&]3d/.test(location.search) && innerWidth / vh() >= 1.25) giveUp(); else if (slow > (lock ? 45 : 26) && frames > 45) { frames = 20;
      if (!lock && was && slow < 38 && slow > was * .9) { lock = true; q = Math.min(1, q / .8); resize(true); }        // 30 images/s imposées (économie d'énergie) : inutile de baisser la finesse
      else if (q > .45) { q *= .8; was = slow; slow = 16; resize(true); } else if (slow > (innerWidth / vh() >= 1.25 ? 34 : 60) && !/[?&]3d/.test(location.search)) giveUp(); } }
  }
}
requestAnimationFrame(frame);
let rw = innerWidth; addEventListener('resize', () => { if (innerWidth !== rw) { rw = innerWidth; wheelLayout(); } layoutPieces(); });

/* ---- suite de la page : atelier, portrait, chiffres, étapes, univers ---- */
const sh = $('xShot'), pic = $('xPic'), rows = [...document.querySelectorAll('.x-cats a.x-c')], peeks = [...document.querySelectorAll('#xPeek img')]; let mouse = false, curC = -1;
const setCat = i => { if (i === curC) return; curC = i; rows.forEach((r, k) => r.classList.toggle('x-on', k === i)); peeks.forEach((p, k) => p.classList.toggle('x-on', k === i)); $('xPeek').classList.toggle('x-on', i >= 0); };
function onScroll() {
  const h = vh();
  for (const [el, cutc] of [[sh, 26], [pic, 34]]) if (el && !calm) { const k = sm((h * .98 - el.getBoundingClientRect().top) / (h * .75)), m = (1 - k) * 14; el.style.clipPath = `polygon(${m}% calc(${m}% + ${cutc}px),calc(${m}% + ${cutc}px) ${m}%,calc(${100 - m}% - ${cutc}px) ${m}%,${100 - m}% calc(${m}% + ${cutc}px),${100 - m}% calc(${100 - m}% - ${cutc}px),calc(${100 - m}% - ${cutc}px) ${100 - m}%,calc(${m}% + ${cutc}px) ${100 - m}%,${m}% calc(${100 - m}% - ${cutc}px))`; el.firstElementChild.style.transform = `scale(${1.18 - k * .18})`; }
  if (!mouse && rows.length) { let best = -1, bd = h * .3; rows.forEach((r, k) => { const b = r.getBoundingClientRect(), d = Math.abs(b.top + b.height / 2 - h * .5); if (d < bd) { bd = d; best = k; } }); setCat(best);
    if (best >= 0) { const b = rows[best].getBoundingClientRect(), p = $('xPeek'); p.style.left = (innerWidth < 760 ? innerWidth - p.offsetWidth / 2 - 10 : innerWidth * .75) + 'px'; p.style.top = (b.top + b.height / 2) + 'px'; } }
}
let ask = false; const req = () => { if (!ask) { ask = true; requestAnimationFrame(() => { ask = false; onScroll(); }); } }; addEventListener('scroll', req, { passive: true }); addEventListener('resize', req); onScroll();
if (matchMedia('(hover: hover)').matches && $('xCats')) {
  rows.forEach((r, k) => { r.addEventListener('mouseenter', () => { mouse = true; setCat(k); }); r.addEventListener('mouseleave', () => setCat(-1)); });
  $('xCats').addEventListener('mousemove', e => { $('xPeek').style.left = e.clientX + 'px'; $('xPeek').style.top = e.clientY + 'px'; }); $('xCats').addEventListener('mouseleave', () => { mouse = false; req(); });
}
const count = el => { const to = +el.dataset.n, d = +el.dataset.d, sfx = el.querySelector('small').outerHTML, t0 = performance.now(), fmt = v => v.toLocaleString(root.lang || 'fr', { minimumFractionDigits: d, maximumFractionDigits: d });
  const step = now => { const t = cl((now - t0) / 1600); el.innerHTML = fmt(to * (1 - Math.pow(1 - t, 4))) + sfx; if (t < 1) requestAnimationFrame(step); }; if (calm) el.innerHTML = fmt(to) + sfx; else requestAnimationFrame(step); };
const show = el => { el.classList.add('x-shown'); const b = el.querySelector('b[data-n]'); if (b) count(b); }, targets = document.querySelectorAll('.x-rv,#xSteps');
if ('IntersectionObserver' in window) { const io = new IntersectionObserver(es => es.forEach(e => { if (e.isIntersecting) { show(e.target); io.unobserve(e.target); } }), { threshold: .2 }); targets.forEach(el => io.observe(el)); } else targets.forEach(show);
}
