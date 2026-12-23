// Bague ouverte (22/12/2026) : deux bouts libres, face à face ou croisés, billes, pointes ou chatons aux bouts, rangs, motifs.
// Tout est lié, aucune pierre n'en touche une autre ni n'entame le métal, les deux bouts ne se touchent jamais.
import * as THREE from 'three';
import Module from 'manifold-3d';
import { buildRing, checkLinks, DEFAULT, PROFILES } from '../src/ring.js';
import { CUTS } from '../src/cuts.js';
import { setCSG, MOTIFS } from '../src/motifs.js';
import { gemIntrusions, intrusionExempt, gemGaps, gemSeats, confirmCuts, cutSeats } from '../src/fab.js';
const wasm = await Module(); wasm.setup(); setCSG(wasm);
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const [pi, pn] = (process.env.PART || '0/1').split('/').map(Number), bad = []; let n = 0, seen = 0;
function solid(parts) {
  const list = parts.filter(p => p.kind === 'metal').map(p => {
    p.mesh.updateWorldMatrix(true, false); const g = p.mesh.geometry.clone().applyMatrix4(p.mesh.matrixWorld), q = g.attributes.position;
    const m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) }); m.merge();
    const s = new wasm.Manifold(m); if (s.volume() <= 0) throw new Error(`« ${p.name} » retourné`); return s;
  });
  const u = wasm.Manifold.union(list); list.forEach(x => x.delete()); return u;
}
const run = (at, open, extra = {}) => {
  if (seen++ % pn !== pi) return; n++;
  const cfg = { ...DEFAULT, mode: 'libre', noHead: true, halo: 0, pave: false, shankStyle: 'ouvert', open, stage: 3, ...extra }, r = buildRing(cfg, mats), L = checkLinks(r.parts);
  if (L.floating.length) bad.push(`${at} : flottant (${[...new Set(L.floating.map(p => p.name))].join(', ')})`);
  const I = confirmCuts(wasm, gemIntrusions(r.parts, p => L.W[r.parts.indexOf(p)], 0.3, intrusionExempt(cfg)), solid); if (I.length) bad.push(`${at} : métal tranché par ${I.length} pierre(s)`);
  const u = solid(r.parts), v = cutSeats(wasm, u, gemSeats(r.parts), pred => { const q = r.parts.filter(p => p.kind === 'metal' && pred(p.tag)); return q.length ? solid(q) : null; }), ps = v.decompose(), m1 = ps.filter(x => x.volume() > 0.01).length; [...ps, v].forEach(x => x.delete()); if (m1 !== 1) bad.push(`${at} : ${m1} morceaux à la fonte`);
  const box = new THREE.Box3(); r.parts.filter(p => p.tag === 'shank:1').forEach(p => box.expandByObject(p.mesh)); if (box.max.y > 14 || box.max.z - box.min.z > 22) bad.push(`${at} : corps déformé`);
  // les deux bouts (premiers et derniers anneaux du balayage) ne se touchent pas
  const A = r.parts.find(p => p.tag === 'shank:1').mesh.geometry.attributes.position, K = 32, row = Math.floor(A.count / K), P = (a, b) => { const o = []; for (let i = a * K; i < b * K; i++) o.push(new THREE.Vector3().fromBufferAttribute(A, i)); return o; };
  const a = P(0, Math.round(row * 0.18)), b = P(Math.round(row * 0.82), row); let m = 9; for (let i = 0; i < a.length; i += 3) for (let j = 0; j < b.length; j += 3) m = Math.min(m, a[i].distanceTo(b[j])); if (m < 0.2) bad.push(`${at} : les deux bouts se touchent (${m.toFixed(2)} mm)`);
const g = gemGaps(gemSeats(r.parts), 0.04); if (g.pairs.length) bad.push(`${at} : ${g.pairs.length} pierres trop proches (${g.min.toFixed(3)} mm)`);
};
for (const [pr] of PROFILES) for (const gap of [-12, -6, 0, 2, 6, 14]) for (const cross of [0, 3, -7]) for (const ends of ['bille', 'pointe', 'arrondi']) run(`${pr} ${gap}/${cross} ${ends}`, { gap, cross, ends });
for (const c of CUTS) for (const d of [3, 6]) for (const [gap, cross] of [[1, 0], [-6, 6]]) for (const setting of ['griffes', 'clos']) run(`chatons ${c.id} ${d} ${gap} ${setting}`, { gap, cross }, { sides: [{ end: 0, d, cut: c.id, setting }, { end: 1, d: d * 0.8, cut: 'rond', setting }] });
for (const [gap, cross] of [[3, 0], [-7, 5]]) for (const set of ['grains', 'griffes', 'rail', 'clos']) for (const d of [1.2, 2.5]) for (const to of [60, 180]) run(`rang ${set} ${d} ${gap} ${to}`, { gap, cross }, { rows: [{ side: 'deux', from: 0, to, d, d2: d, cut: 'rond', set }] });
// chaque taille en pierre centrale et en chaton ajouté : un seul morceau à la fonte (couronne des grandes pierres, dos plats, perles)
for (const c of CUTS.map(c => c.id)) for (const d of [4, 6, 8, 12]) for (const setting of ['griffes','clos','griffes-v','couronne']) { run(`cote ${c} ${d} ${setting}`, { gap: 3 }, { shankStyle: 'droit', sides: [{ th: 0.5, d, cut: c, setting }] }); run(`central ${c} ${d} ${setting}`, {}, { mode: 'bague', noHead: false, shankStyle: 'droit', cut: c, center: d, setting }); }
for (const sh of ['droit','ouvert']) { for (const [id] of MOTIFS) run(`${sh} motif ${id}`, { gap: 5 }, { shankStyle: sh, elements: [{ type: id, th: 0 }] }); }
bad.forEach(b => console.log('✗ ' + b)); console.log(`${n} bagues ouvertes testées, ${bad.length} anomalie(s)`); process.exit(bad.length ? 1 : 0);
