/* Film de l'accueil sur ordinateur : décode les images en avance (WebCodecs) et les dessine hors du fil de la page.
   Faire sauter une <video> d'un instant à l'autre peut vider le décodeur de la carte graphique à chaque pas : c'est ce qui
   saccade sous Windows. Ici, une image complète sur 4 (GOP), lue dans l'ordre, sans aucun saut. */
'use strict';
const GOP = 4, AHEAD = 52, BACK = 10, clamp = (v, a, b) => Math.min(b, Math.max(a, v)), id = (i, k) => i * 1000 + k;
let V, cv, cx, dec = null, clips = [], fr = new Map(), asked = new Set(), want = null, busy = false, ci = -1, pa = 0, pos = 0, dir = 1, drawn = '', shown = false, slow = 0, lite = 0, last = 0;
/* distance en images entre une image gardée et la position courante, d'un plan à l'autre compris */
const gap = n => { const j = n / 1000 | 0, k = n % 1000; return j === ci ? Math.abs(k - pa) : j === ci + 1 && clips[ci] ? clips[ci].length - pa + k : j === ci - 1 && clips[j] ? pa + clips[j].length - k : 1e4; };
const fail = e => { if (V.test) console.error("film", e && e.message); if (dec && dec.state !== 'closed') dec.close(); dec = null; postMessage({ fail: 1 }); };
function clear() { fr.forEach(f => f.close()); fr.clear(); asked.clear(); drawn = ''; }
function open() { const d = new VideoDecoder({ output: f => { const n = f.timestamp; asked.delete(n - n % 1000 % GOP); if (d !== dec || fr.has(n) || gap(n) > AHEAD + 3 * GOP) f.close(); else { fr.set(n, f); if (gap(n) < 2) go(); } },
    error: e => { if (d !== dec) return; clear(); if (e.name === 'QuotaExceededError') { open(); go(); } else fail(e); } });
  d.configure(V.conf); dec = d; }
async function load(i) { try { const r = await fetch(V.src[i]); if (!r.ok) throw 0; const b = await r.arrayBuffer(), n = new Uint32Array(b, 0, 1)[0]; let o = 4 + 4 * n;
    clips[i] = [...new Uint32Array(b, 4, n)].map(l => { const u = new Uint8Array(b, o, l); o += l; return u; }); postMessage({ ready: i }); go(); } catch (e) { fail(e); } }
function ask(i, g) { const c = clips[i]; if (!c || g < 0 || g >= c.length) return; g -= g % GOP; const e = Math.min(g + GOP, c.length); if (asked.has(id(i, g))) return;
  let miss = false; for (let k = g; k < e; k++) if (!fr.has(id(i, k))) miss = true; if (!miss) return;
  asked.add(id(i, g)); for (let k = g; k < e; k++) dec.decode(new EncodedVideoChunk({ type: k === g ? 'key' : 'delta', timestamp: id(i, k), data: c[k] })); }
function paint() { busy = false; if (!want || !dec) return; const { i, u, rest } = want, c = clips[i]; if (!c) return;
  const n = c.length, r = V.remap[i], q = u * (r.length - 1), h = Math.min(r.length - 2, q | 0), f = (r[h] + (r[h + 1] - r[h]) * (q - h)) * (n - 1);
  /* position continue pendant le mouvement, arrêt toujours sur une image entière (nette) */
  pos = rest && i === ci ? pos + (Math.round(f) - pos) * .2 : f;
  let a = clamp(Math.floor(pos), 0, n - 1), m = pos - a; if (m > .97) { a = Math.min(a + 1, n - 1); m = 0; } if (m < .03 || a + 1 >= n) m = 0; if (lite && m) { if (m > .5) a++; m = 0; }
  if (i !== ci) dir = i > ci ? 1 : -1; else if (a !== pa) dir = a > pa ? 1 : -1; ci = i; pa = a;
  ask(i, a); if (m) ask(i, a + 1);
  for (let k = GOP; k <= AHEAD && dec.decodeQueueSize < 24; k += GOP) { const x = a + k * dir; if (x >= n) ask(i + 1, x - n); else if (x < 0) { if (clips[i - 1]) ask(i - 1, clips[i - 1].length + x); } else ask(i, x); if (k <= BACK) ask(i, a - k * dir); }
  fr.forEach((v, k) => { if (gap(k) > AHEAD + 3 * GOP) { v.close(); fr.delete(k); } });
  let A = fr.get(id(i, a)), B = m && fr.get(id(i, a + 1)); if (!A) { let e = 13; fr.forEach((v, k) => { if (gap(k) < e) { e = gap(k); A = v; } }); B = null; } if (!A) return;
  const key = A.timestamp + (B ? '+' + m.toFixed(2) : ''); if (key === drawn) return; drawn = key; const t = performance.now();
  cx.globalAlpha = 1; cx.drawImage(A, 0, 0, cv.width, cv.height); if (B) { cx.globalAlpha = m; cx.drawImage(B, 0, 0, cv.width, cv.height); }
  if (V.test) postMessage({ d: A.timestamp + (B ? m : 0) }); if (!shown) { shown = true; postMessage({ shown: 1 }); }
  /* appareil lent : sans fondu, puis image plus petite */
  slow += (performance.now() - t - slow) * .08; if (slow > 11 && lite < 2 && t - last > 1200) { last = t; slow = 0; if (++lite === 2) { cv.width = 960; cv.height = 540; drawn = ''; } } }
/* une seule image en attente : la dernière position demandée */
const go = () => { if (!busy) { busy = true; setTimeout(paint, 0); } };
onmessage = async ({ data: d }) => {
  if (d.init) { V = d.init; cv = d.cv; try { cx = cv.getContext('2d', { alpha: false }); if (!cx || !(await VideoDecoder.isConfigSupported(V.conf)).supported) throw 0; open(); postMessage({ ok: 1 }); } catch (e) { fail(e); } }
  else if (d.load !== undefined) load(d.load); else { want = d; go(); } };
