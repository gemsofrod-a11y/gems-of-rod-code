// Pesanteur et mouvement (22/12/2026) : secoue des bijoux qui pendent et contrôle, image après image, que les chaînes gardent
// leur longueur, n'entrent pas dans la peau, ne s'emballent pas, se calment, et que tout revient à sa place de repos.
import * as THREE from 'three';
import { buildRing, DEFAULT } from '../src/ring.js';
import { swayWorld } from '../src/sway.js';
import { earField } from '../src/ear.js';
import { EAR_CHAINS } from '../src/chains.js';
const M = new THREE.MeshBasicMaterial(), mk = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const bad = []; let n = 0, seen = 0; const [pi, pn] = (process.env.PART || '0/1').split('/').map(Number);
const vec = (a, b, c) => new THREE.Vector3(a, b, c), box = r => { r.group.updateMatrixWorld(true); const b = new THREE.Box3(); r.parts.forEach(p => b.expandByObject(p.mesh)); return [...b.min.toArray(), ...b.max.toArray()]; };
function shake(label, cfg) {
  if (seen++ % pn !== pi) return; n++; const c = { ...DEFAULT, stage: 3, ...cfg }, r = buildRing(c, mk), W = swayWorld(r, c); if (!W || W.empty) { bad.push(`${label} : rien ne bouge`); return; }
  const b0 = box(r), C = W.centre || vec(0, 10, -70); let stretch = 0, deep = 0, moved = 0, t = 0; const start = W.bodies.map(B => [...B.c]);
  for (let f = 0; f < 60 * 14; f++) {
    if (f < 90) { const s = Math.floor(f / 15) % 2 ? -1 : 1; W.kick(vec(0.12 * s, 0.75 * s, 0.05), C, 0.8); }
    if (f === 40) W.poke(vec(...W.bodies[0]?.c || [0, -30, 5]), vec(0.7, 0.2, 0.7), 200);
    if (!W.step(1 / 60)) break; t = f / 60;
    W.bodies.forEach((B, i) => { moved = Math.max(moved, Math.hypot(B.c[0] - start[i][0], B.c[1] - start[i][1], B.c[2] - start[i][2])); if (!B.c.every(Number.isFinite)) moved = NaN; });
    for (const R of W.ropes) { let L = 0; for (let i = 1; i < R.n; i++) { const q = 3 * i, d = Math.hypot(R.x[q] - R.x[q - 3], R.x[q + 1] - R.x[q - 2], R.x[q + 2] - R.x[q - 1]); L += d; const s = earField(R.x[q], R.x[q + 1]); if (i > 2 && i < R.n - 3 && s.inside) deep = Math.max(deep, Math.min(s.front - R.x[q + 2], R.x[q + 2] - s.back)); } stretch = Math.max(stretch, L / R.L - 1); }
  }
  if (!Number.isFinite(moved)) bad.push(`${label} : positions perdues`); if (W.bodies.length && moved < 0.3) bad.push(`${label} : ne bouge pas (${moved.toFixed(2)} mm)`);
  if (stretch > 0.06) bad.push(`${label} : chaîne étirée de ${(stretch * 100).toFixed(1)} %`);
  if (deep > 0.35) bad.push(`${label} : chaîne enfoncée de ${deep.toFixed(2)} mm dans la peau pendant le mouvement`);
  if (W.awake) bad.push(`${label} : ne s'arrête pas en 14 s`);
  W.wake(); W.settle(); const b1 = box(r), gap = Math.max(...b0.map((x, i) => Math.abs(x - b1[i]))); if (gap > (0.01)) bad.push(`${label} : revient à ${gap.toFixed(2)} mm de sa place`);
  const s = W.state(); if (!W.knows(s)) bad.push(`${label} : reprise impossible`); W.restore(s);
  if (process.env.V) console.log(label, { t: +t.toFixed(1), moved: +moved.toFixed(1), stretch: +stretch.toFixed(3), deep: +deep.toFixed(2), gap: +gap.toFixed(2) });
}
const P = (at, o = {}) => ({ at, type: 'puce', gem: 'diamant', size: 3, back: 'papillon', ...o }), ear = (holes, chains = []) => ({ jewel: 'oreille', ear: { side: 'droite', holes, chains } });
for (const [id] of EAR_CHAINS) for (const ck of [0.7, 1.6]) shake(`chaîne ${id} ×${ck}`, ear([P('lobe1'), P('helix', { back: 'disque' })], [{ a: { hole: 'lobe1' }, b: { hole: 'helix' }, chain: id, ck, drop: 9, items: [{ kind: 'breloque', motif: 'etoile', t: 0.4, size: 5 }] }, { a: { hole: 'lobe1' }, chain: id, ck, len: 28, end: 'goutte', endSize: 4 }]));
// chaîne tendue seule (23/12/2026) : l'attache part de côté, la breloque frôle la peau — elle ne doit ni rebondir ni trembler
for (const [id] of EAR_CHAINS) for (const ck of [0.7, 1.6]) shake(`chaîne tendue ${id} ×${ck}`, ear([P('lobe1'), P('helix', { back: 'disque' })], [{ a: { hole: 'lobe1' }, b: { hole: 'helix' }, chain: id, ck, drop: 9, items: [{ kind: 'breloque', motif: 'etoile', t: 0.4, size: 5 }] }]));
for (const style of ['barre', 'gland', 'eventail']) for (const k of [3, 7]) shake(`cascade ${style} ${k}`, ear([{ at: 'lobe1', type: 'cascade', style, n: k, len: 22, step: 3, chain: 'fine', end: 'bille', size: 3 }]));
shake('chaîne sous le lobe', ear([P('lobe1')], [{ a: { hole: 'lobe1' }, b: { hole: 'lobe1', back: true }, chain: 'corde', drop: 12, strands: 2 }]));
for (const kind of ['gland', 'medaille', 'cadenas', 'cabochon', 'grappe', 'pampille']) shake(`pièce ${kind}`, ear([P('lobe1'), P('helix', { back: 'disque' })], [{ a: { hole: 'lobe1' }, b: { hole: 'helix' }, chain: 'fine', drop: 9, items: [{ kind, t: 0.4, size: 4, len: 5 }] }]));
shake('pierre pendante', ear([{ at: 'lobe1', type: 'pendant', gem: 'saphir', cut: 'poire', size: 5 }]));
shake('pendentif', { jewel: 'pendentif' }); shake('boucle pendante', { jewel: 'boucle', earring: { type: 'pendante' } }); shake('dormeuse', { jewel: 'boucle', earring: { type: 'dormeuse' } });
shake('créole à breloque', { jewel: 'creole', noHead: true, innerD: 16, shankStyle: 'droit', profile: 'rond', charm: { on: true, d: 4 } });
const drop = (back, ...tiers) => ({ mode: 'libre', jewel: 'boucle', noHead: true, drop: { back, tiers } });
for (const back of ['puce', 'crochet', 'dormeuse']) shake(`pendante ${back} trois pierres`, drop(back, { type: 'pierre', d: 4 }, { type: 'pierre', d: 5 }, { type: 'pierre', d: 7, cut: 'poire', link: 'chaine', len: 8 }));
shake('pendante lustre', drop('puce', { type: 'pierre', d: 5 }, { type: 'lustre', n: 5, w: 18, node: 2 }, { type: 'pierre', d: 4, cut: 'poire', link: 'chaine', len: 4, pattern: 'v', step: 3 }));
shake('pendante cadre', drop('dormeuse', { type: 'cadre', shape: 'goutte', d: 20, w: 0.7, inner: 5, cut: 'poire' }, { type: 'perle', d: 7, link: 'tige', len: 9 }));
shake('collier', { jewel: 'collier', necklace: { dangles: { count: 5 }, swags: {}, items: [{ type: 'medaille', row: 0, s: 20, len: 0 }, { type: 'gland', row: 0, s: 40, len: 5 }] } });
bad.forEach(b => console.log('✗', b)); console.log(`${n} bijoux secoués, ${bad.length} anomalie(s)`); process.exit(bad.length ? 1 : 0);
