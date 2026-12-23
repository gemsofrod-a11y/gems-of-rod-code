// Rangs de pierres d'une bague (22/12/2026) : chaque corps × profil, sertis, tailles, dégradés, plages, rangs côte à côte, tour complet.
// Contrôles : tout relié, pierres qui ne se touchent jamais, métal en un seul morceau une fois les sièges creusés, jamais tranché.
import * as THREE from 'three';
import Module from 'manifold-3d';
import { buildRing, checkLinks, DEFAULT, SHANKS, PROFILES } from '../src/ring.js';
import { setCSG } from '../src/motifs.js';
import { gemSeats, gemGaps, cutSeats, gemIntrusions, confirmCuts, intrusionExempt } from '../src/fab.js';
import { NO_ROWS } from '../src/rows.js';
import { HOOP_SETS, hoopCut } from '../src/hoop.js';
import { CUTS } from '../src/cuts.js';
const wasm = await Module(); wasm.setup(); setCSG(wasm);
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const [pi, pn] = (process.env.PART || '0/1').split('/').map(Number), ONLY = process.env.ONLY, bad = []; let n = 0, seen = 0;
const row = o => ({ side: 'deux', from: 25, to: 90, d: 1.5, d2: 1.5, cut: 'rond', gem: 'diamant', set: 'grains', gap: 0.12, ...o });
function solid(parts) {
  const list = parts.filter(p => p.kind === 'metal').map(p => {
    p.mesh.updateWorldMatrix(true, false); const g = p.mesh.geometry.clone().applyMatrix4(p.mesh.matrixWorld), q = g.attributes.position;
    const m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) }); m.merge();
    const s = new wasm.Manifold(m); if (s.volume() <= 0) throw new Error(`« ${p.name} » retourné`); return s;
  });
  const u = wasm.Manifold.union(list); list.forEach(x => x.delete()); return u;
}
function run(label, rows, extra = {}, min = 1) {
  if (seen++ % pn !== pi || (ONLY && !label.includes(ONLY))) return; n++;
  const fail = m => bad.push(`${label} : ${m}`);
  try {
    const cfg = { ...DEFAULT, halo: 0, pave: false, cut: 'rond', center: 5, setting: 'griffes', shankStyle: 'effile', stage: 3, rows, ...extra };
    const ring = buildRing(cfg, mats), L = checkLinks(ring.parts); if (process.env.V) console.log(label, JSON.stringify(ring.rows));
    if (!ring.rows) return fail('aucun rang construit');
    if (L.floating.length) fail('flottant : ' + [...new Set(L.floating.map(p => p.name))].join(', '));
    if (ring.rows.reduce((m, r) => m + r.n, 0) < min) fail(`${ring.rows.map(r => r.n)} pierre(s), ${min} au moins attendues`);
    const seats = gemSeats(ring.parts), gaps = gemGaps(seats); if (gaps.pairs.length) fail(`${gaps.pairs.length} pierre(s) qui se touchent`);
    const u = solid(ring.parts), v = cutSeats(wasm, u, seats, pred => { const q = ring.parts.filter(p => p.kind === 'metal' && pred(p.tag)); return q.length ? solid(q) : null; }), ps = v.decompose(), k = ps.filter(x => x.volume() > 0.01).length; [...ps, v].forEach(x => x.delete());
    if (k !== 1) fail(`${k} morceaux à la fonte`);
    const I = confirmCuts(wasm, gemIntrusions(ring.parts, p => L.W[ring.parts.indexOf(p)], 0.3, intrusionExempt(cfg)), solid); if (I.length) fail(`métal tranché par ${I.length} pierre(s)`);
  } catch (e) { fail('plantage : ' + (e.stack || e).toString().split('\n').slice(0, 3).join(' ')); }
}
const free = { mode: 'libre', noHead: true };
const SH = SHANKS.map(s => s[0]).filter(s => !NO_ROWS.includes(s));
for (const shankStyle of SH) for (const [profile] of PROFILES) { run(`${shankStyle} ${profile} chaton`, [row()], { shankStyle, profile }, shankStyle === 'fendu' || shankStyle === 'double' ? 0 : 1); run(`${shankStyle} ${profile} alliance`, [row({ from: 0, to: 180 })], { ...free, shankStyle, profile }, shankStyle === 'fendu' ? 0 : 1); }
for (const [set] of HOOP_SETS) for (const d of [0.8, 1.3, 2, 3.2, 5]) for (const [from, to] of [[0, 180], [0, 90], [30, 120]]) run(`${set} ${d} ${from}-${to}`, [row({ set, d, d2: d, from, to })], free);
for (const [set] of HOOP_SETS) for (const c of CUTS) if (hoopCut(c.id).id === c.id) for (const turn of [false, true]) run(`taille ${c.id} ${set} ${turn ? 'travers' : 'long'}`, [row({ set, cut: c.id, d: 2.2, d2: 2.2, from: 0, to: 100, turn })], free);
for (const grade of ['haut', 'milieu', 'bas']) for (const side of ['deux', 'droite', 'gauche']) for (const [set] of HOOP_SETS) run(`dégradé ${grade} ${side} ${set}`, [row({ grade, side, set, d: 2.8, d2: 1.1, from: 10, to: 140, gem2: 'saphir' })], {});
for (const shankStyle of ['droit', 'chevron', 'contour', 'spirale', 'vague', 'croise']) for (const [set] of HOOP_SETS) { run(`trois rangs ${shankStyle} ${set}`, [-1, 0, 1].map(k => row({ from: 0, to: 80, d: 1.2, d2: 1.2, off: k * (set === 'rail' ? 2 : set === 'clos' ? 2.1 : 1.6), set })), { ...free, shankStyle }); run(`compte ${shankStyle} ${set}`, [row({ from: 0, to: 60, count: 7, d: 1.6, d2: 1.6, set })], { ...free, shankStyle }); }
for (const wave of [1, 6]) for (const shankStyle of ['chevron', 'contour']) run(`creux ${shankStyle} ${wave}`, [row({ from: 0, to: 60 })], { ...free, shankStyle, wave });
for (const coils of [2, 5]) run(`spires ${coils}`, [row({ from: 0, to: 150 })], { ...free, shankStyle: 'spirale', coils });
run('chatons sur le corps', [row({ from: 0, to: 180 })], { sides: [{ th: 0.6, d: 3, cut: 'rond', gem: 'saphir' }, { th: -0.6, d: 3, cut: 'poire', gem: 'saphir' }] });
run('motif sur le corps', [row({ from: 0, to: 120 })], { ...free, elements: [{ type: 'feuille', th: 0.5, size: 4 }] });
run('toi et moi', [row({ from: 0, to: 100 })], { shankStyle: 'toi-et-moi' }); run('halo', [row({ from: 0, to: 100 })], { halo: 2 });
for (const type of ['jonc', 'ouvert', 'manchette']) for (const d of [1.5, 4]) run(`jonc ${type} ${d}`, [row({ from: 0, to: 180, d, d2: d })], { ...free, jewel: 'jonc', innerD: 60, shankStyle: 'droit', bracelet: { type } });
bad.forEach(b => console.log('✗ ' + b)); console.log(`${n} bagues à rangs testées, ${bad.length} anomalie(s)`); process.exit(bad.length ? 1 : 0);
