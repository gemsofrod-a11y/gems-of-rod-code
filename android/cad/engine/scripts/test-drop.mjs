// Boucles pendantes (22/12/2026) : attaches × étages × sertis × liaisons, lustres et barrettes jusqu'à 9 pendants, cadres.
// Contrôles : tout relié, pierres qui ne se touchent pas, chaque pièce à couler d'un seul morceau après le
// creusage des sièges, aucune pierre qui coupe le métal, et la boucle secouée revient exactement à sa place.
import * as THREE from 'three';
import Module from 'manifold-3d';
import { buildRing, checkLinks, DEFAULT } from '../src/ring.js';
import { setCSG, MOTIFS } from '../src/motifs.js';
import { CHARM_EXCLUDE } from '../src/necklace.js';
import { gemSeats, gemGaps, cutSeats, gemIntrusions, confirmCuts, intrusionExempt } from '../src/fab.js';
import { castSolids } from '../src/cast.js';
import { swayWorld } from '../src/sway.js';
import { DROP_BACKS, DROP_SHAPES, DROP_LINKS, DROP_SETS } from '../src/drop.js';
const wasm = await Module(); wasm.setup(); setCSG(wasm);
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const [pi, pn] = (process.env.PART || '0/1').split('/').map(Number), ONLY = process.env.ONLY, bad = []; let n = 0, seen = 0;
const pieces = u => { const ps = u.decompose(), k = ps.filter(x => x.volume() > 0.01).length; ps.forEach(x => x.delete()); return k; };
function solidOf(parts) {
  const list = parts.filter(p => p.kind === 'metal').map(p => {
    p.mesh.updateWorldMatrix(true, false); const g = p.mesh.geometry.clone().applyMatrix4(p.mesh.matrixWorld), q = g.attributes.position;
    const m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) }); m.merge();
    const s = new wasm.Manifold(m); if (s.volume() <= 0) throw new Error(`« ${p.name} » retourné`); return s;
  });
  const u = wasm.Manifold.union(list); list.forEach(x => x.delete()); return u;
}
export function run(label, drop, extra = {}) {
  if (seen++ % pn !== pi || (ONLY && !label.includes(ONLY))) return; n++;
  try {
    const cfg = { ...DEFAULT, mode: 'libre', jewel: 'boucle', noHead: true, halo: 0, pave: false, drop, ...extra }, ring = buildRing(cfg, mats), fail = m => bad.push(`${label} : ${m}`);
    if (process.env.V) console.log(label, JSON.stringify(ring.drop));
    const L = checkLinks(ring.parts); if (L.floating.length) fail('flottant : ' + [...new Set(L.floating.map(p => p.name + ' ' + p.tag))].slice(0, 4).join(', '));
    const seats = gemSeats(ring.parts), G = gemGaps(seats, 0.04); if (G.pairs.length) fail(`${G.pairs.length} pierres trop proches (${G.min.toFixed(3)} mm)`);
    ring.drop.tiers.forEach((t, i) => { if (t.gap !== null && t.gap < 0.1) fail(`étage ${i + 1} : pendants à ${t.gap.toFixed(2)} mm`); });
    const C = castSolids(wasm, ring, solidOf, (u, ps) => cutSeats(wasm, u, seats, pred => { const q = ps.filter(p => p.kind === 'metal' && pred(p.tag)); return q.length ? solidOf(q) : null; }));
    for (const c of C) { const m = pieces(c.solid); if (m !== 1) fail(`${c.name} (${c.id}) en ${m} morceaux à la fonte`); }
    for (let i = 0; i < C.length; i++) for (let j = i + 1; j < C.length; j++) { const a = C[i].solid.boundingBox(), b = C[j].solid.boundingBox(); if ([0, 1, 2].some(k => a.min[k] > b.max[k] || b.min[k] > a.max[k])) continue; const x = C[i].solid.intersect(C[j].solid), v = x.volume(); x.delete(); if (v > 0.01) fail(`${C[i].id} et ${C[j].id} se recoupent (${v.toFixed(2)} mm³)`); }
    C.forEach(c => c.solid.delete());
    const Q = ring.parts, X = confirmCuts(wasm, gemIntrusions(Q, p => L.W[Q.indexOf(p)], 0.3, intrusionExempt(cfg)), solidOf); if (X.length) fail('pierre qui coupe : ' + [...new Set(X.map(f => `${f.part.tag} → ${f.host.name}`))].slice(0, 3).join(', '));
    const W = swayWorld(ring, cfg);
    if (W) { const pos = () => ring.parts.map(p => { p.mesh.updateWorldMatrix(true, false); return new THREE.Vector3().setFromMatrixPosition(p.mesh.matrixWorld); }), a = pos(); let far = 0; W.kick(new THREE.Vector3(1, 1, 1), W.centre, 0.8); for (let f = 0; f < 840 && W.step(1 / 60); f++) if (f === 20) { W.pose(); far = Math.max(...pos().map((p, i) => p.distanceTo(a[i]))); }
      if (!(far > 0.05)) fail(`ne bouge pas (${far})`); if (W.awake) fail('ne s’arrête pas'); W.settle(); const e = Math.max(...pos().map((p, i) => p.distanceTo(a[i]))); if (!(e < 0.01)) fail(`revient à ${e} mm`); }
  } catch (e) { bad.push(`${label} : ${e.stack.split('\n').slice(0, 4).join(' | ')}`); }
}
const P = (o = {}) => ({ type: 'pierre', d: 5, cut: 'rond', gem: 'diamant', setting: 'griffes', ...o }), B = DROP_BACKS.map(x => x[0]), K = DROP_LINKS.map(x => x[0]);
const small = P({ d: 3 }), CUTS = ['rond', 'ovale', 'poire', 'marquise', 'coeur', 'emeraude', 'princesse', 'coussin', 'trillion', 'baguette', 'radiant', 'asscher', 'cabochon-ovale', 'cabochon-rond', 'cabochon-poire'];
for (const back of B) { run(`${back} seule`, { back, tiers: [P()] }); for (const link of K) for (const len of [0, 6, 25]) run(`${back} ${link} ${len}`, { back, tiers: [small, P({ cut: 'poire', d: 6, link, len })] }); }
for (const cut of CUTS) for (const setting of DROP_SETS) for (const halo of [0, 1]) run(`${cut} ${setting} halo ${halo}`, { back: 'crochet', tiers: [P({ cut, setting, halo, d: 5 }), P({ cut, setting, d: 3.5 })] });
for (const d of [1.5, 2.5, 8, 14]) for (const setting of ['griffes', 'clos']) run(`Ø ${d} ${setting}`, { back: 'puce', tiers: [P({ d, setting }), P({ d, setting })] });
for (const type of ['perle', 'bille', 'motif', 'cadre']) for (const back of B) for (const d of [4, 9]) run(`${type} ${d} ${back}`, { back, tiers: [{ type, d }, { type, d, link: 'chaine', len: 5 }, { type, d }] });
for (const [shape] of DROP_SHAPES) for (const inner of [0, 3, 6]) for (const cut of ['rond', 'poire']) run(`cadre ${shape} ${inner} ${cut}`, { back: 'crochet', tiers: [{ type: 'cadre', shape, d: 12, inner, cut, gem: 'saphir', setting: 'clos' }, small] });
for (const type of ['barrette', 'lustre']) for (const k of [1, 2, 3, 5, 9]) for (const pattern of ['egal', 'v', 'v-inverse', 'degrade']) run(`${type} ${k} ${pattern}`, { back: k % 2 ? 'puce' : 'crochet', tiers: [small, { type, n: k, w: 14, node: k % 3 ? 2 : 0 }, P({ d: 4, cut: 'poire', pattern, step: 3 }), { type: 'perle', d: 3.5 }] });
for (const type of ['barrette', 'lustre']) for (const back of B) { run(`${type} en tête ${back}`, { back, tiers: [{ type, n: 3, w: 12 }, P({ d: 6, link: 'chaine', len: 8 })] }); run(`${type} au bout ${back}`, { back, tiers: [small, { type, n: 3, w: 12 }] }); }
for (const motif of MOTIFS.filter(([id, , f]) => ['Feuillages', 'Fleurs', 'Animaux', 'Ornements'].includes(f) && !CHARM_EXCLUDE.includes(id)).map(m => m[0]).concat('hexagone', 'triangle', 'barre')) run(`motif ${motif}`, { back: 'puce', tiers: [{ type: 'motif', motif, d: 6 }, { type: 'motif', motif, d: 8 }, small] });
run('sept étages', { back: 'dormeuse', tiers: Array.from({ length: 7 }, (_, i) => P({ d: 2 + i * 0.5 })) }); run('un étage libre', { back: 'puce', tiers: [] });
console.log(bad.map(b => '✗ ' + b).join('\n')); console.log(`${n} pendantes testées, ${bad.length} anomalie(s)`);
if (bad.length) process.exitCode = 1;
