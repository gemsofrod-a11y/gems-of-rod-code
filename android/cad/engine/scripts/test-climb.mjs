// Contours d'oreille (22/12/2026) : grimpeurs et ear jackets, nombre × courbure × tailles × sertis × dégradés, pièces posées à la main.
// Contrôles : tout relié, pierres qui ne se touchent pas, chaque pièce à couler d'un seul morceau après le creusage des
// sièges, aucune pierre qui coupe le métal.
import * as THREE from 'three';
import Module from 'manifold-3d';
import { buildRing, checkLinks, DEFAULT } from '../src/ring.js';
import { setCSG, MOTIFS } from '../src/motifs.js';
import { CHARM_EXCLUDE } from '../src/necklace.js';
import { gemSeats, gemGaps, cutSeats, gemIntrusions, confirmCuts, intrusionExempt } from '../src/fab.js';
import { castSolids } from '../src/cast.js';
import { DROP_SETS } from '../src/drop.js';
import { CLIMB_KINDS, CLIMB_GRADES } from '../src/climb.js';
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
function run(label, drop, extra = {}) {
  if (seen++ % pn !== pi || (ONLY && !label.includes(ONLY))) return; n++;
  try {
    const cfg = { ...DEFAULT, mode: 'libre', jewel: 'boucle', noHead: true, halo: 0, pave: false, ...extra }, ring = buildRing(cfg, mats), fail = m => bad.push(`${label} : ${m}`);
    if (process.env.V) console.log(label, JSON.stringify(ring.drop));
    const L = checkLinks(ring.parts); if (L.floating.length) fail('flottant : ' + [...new Set(L.floating.map(p => p.name + ' ' + p.tag))].slice(0, 4).join(', '));
    const seats = gemSeats(ring.parts), G = gemGaps(seats, 0.04); if (G.pairs.length) fail(`${G.pairs.length} pierres trop proches (${G.min.toFixed(3)} mm)`);
    ring.drop.tiers.forEach((t, i) => { if (t.gap !== null && t.gap < 0.1) fail(`étage ${i + 1} : pendants à ${t.gap.toFixed(2)} mm`); });
    const C = castSolids(wasm, ring, solidOf, (u, ps) => cutSeats(wasm, u, seats, pred => { const q = ps.filter(p => p.kind === 'metal' && pred(p.tag)); return q.length ? solidOf(q) : null; }));
    for (const c of C) { const m = pieces(c.solid); if (m !== 1) fail(`${c.name} (${c.id}) en ${m} morceaux à la fonte`); }
    for (let i = 0; i < C.length; i++) for (let j = i + 1; j < C.length; j++) { const a = C[i].solid.boundingBox(), b = C[j].solid.boundingBox(); if ([0, 1, 2].some(k => a.min[k] > b.max[k] || b.min[k] > a.max[k])) continue; const x = C[i].solid.intersect(C[j].solid), v = x.volume(); x.delete(); if (v > 0.01) fail(`${C[i].id} et ${C[j].id} se recoupent (${v.toFixed(2)} mm³)`); }
    C.forEach(c => c.solid.delete());
    const Q = ring.parts, X = confirmCuts(wasm, gemIntrusions(Q, p => L.W[Q.indexOf(p)], 0.3, intrusionExempt(cfg)), solidOf); if (X.length) fail('pierre qui coupe : ' + [...new Set(X.map(f => `${f.part.tag} → ${f.host.name}`))].slice(0, 3).join(', '));
  } catch (e) { bad.push(`${label} : ${e.stack.split('\n').slice(0, 4).join(' | ')}`); }
}
const CHARMS = MOTIFS.filter(([id, , f]) => ['Feuillages', 'Fleurs', 'Animaux', 'Ornements'].includes(f) && !CHARM_EXCLUDE.includes(id)).map(m => m[0]);
const L = (o, x) => run(`${o.kind} ${x || JSON.stringify(o)}`, null, { climb: { n: 5, d: 3, d2: 2, ...o } });
const CUTS = ['rond', 'ovale', 'poire', 'marquise', 'coeur', 'emeraude', 'princesse', 'coussin', 'trillion', 'baguette', 'radiant', 'asscher', 'cabochon-ovale', 'cabochon-rond', 'cabochon-poire'];
for (const kind of CLIMB_KINDS.map(k => k[0])) {
  for (const n of [1, 2, 3, 5, 8, 15]) for (const bend of [-150, -40, 0, 45, 120, 200]) L({ kind, n, bend });
  for (const cut of CUTS) for (const setting of DROP_SETS) for (const turn of [false, true]) L({ kind, n: 3, cut, setting, turn });
  for (const [grade] of CLIMB_GRADES) for (const d of [1.2, 4, 8]) for (const gap of [0, 0.5, 3]) L({ kind, grade, d, d2: Math.max(1.2, d / 2), gap });
  for (const type of ['perle', 'bille', 'motif']) for (const d of [2.5, 4, 8]) L({ kind, items: { 0: { type, d }, 2: { type, d }, 3: { type, d, motif: 'etoile' } } });
  for (const m of CHARMS) L({ kind, n: 3, items: { 1: { type: 'motif', motif: m, d: 6 } } });
  L({ kind, items: { 2: { type: 'pierre', d: 5, halo: 1, cut: 'poire', gem: 'saphir' } } });
}
for (const cut of CUTS) for (const kind of ['grimpeur', 'jacket']) for (const d of [3, 8]) L({ kind, n: 1, cut, d });
for (const post of [0, 2, 4]) for (const hook of [true, false]) for (const lean of [-60, 0, 60]) L({ kind: 'grimpeur', post, hook, lean });
for (const len of [3, 9, 25]) for (const lobe of [3, 5, 9]) for (const front of [{ d: 2.5 }, { d: 5, halo: 2 }, { d: 9, cut: 'poire', setting: 'clos' }, { type: 'perle', d: 7 }]) L({ kind: 'jacket', len, lobe, front });
console.log(bad.map(b => '✗ ' + b).join('\n')); console.log(`${n} contours testés, ${bad.length} anomalie(s)`);
if (bad.length) process.exitCode = 1;
