// Créoles (22/12/2026) : chaque fermoir × forme × serti, tailles de pierre, dégradés, dedans-dehors, breloques, motifs posés.
// Contrôles : tout relié, pierres qui ne se touchent jamais, un seul bloc une fois montée, et à la fonte exactement les
// pièces attendues (charnière démontée), chacune en un seul morceau après le creusage des sièges.
import * as THREE from 'three';
import Module from 'manifold-3d';
import { buildRing, checkLinks, DEFAULT } from '../src/ring.js';
import { setCSG } from '../src/motifs.js';
import { gemSeats, gemGaps, cutSeats } from '../src/fab.js';
import { castSolids } from '../src/cast.js';
import { HOOP_TYPES, HOOP_SHAPES, HOOP_SETS } from '../src/hoop.js';
const wasm = await Module(); wasm.setup(); setCSG(wasm);
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const [pi, pn] = (process.env.PART || '0/1').split('/').map(Number), ONLY = process.env.ONLY, bad = []; let n = 0, seen = 0;
const row = o => ({ face: 'dehors', from: 25, to: 200, d: 1.5, d2: 1.5, cut: 'rond', gem: 'diamant', set: 'grains', gap: 0.12, ...o });
const pieces = u => { const ps = u.decompose(), k = ps.filter(x => x.volume() > 0.01).length; ps.forEach(x => x.delete()); return k; };
export function solidOf(parts) {
  const list = parts.filter(p => p.kind === 'metal').map(p => {
    p.mesh.updateWorldMatrix(true, false); const g = p.mesh.geometry.clone().applyMatrix4(p.mesh.matrixWorld), q = g.attributes.position;
    const m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) }); m.merge();
    const s = new wasm.Manifold(m); if (s.volume() <= 0) throw new Error(`« ${p.name} » retourné`); return s;
  });
  const u = wasm.Manifold.union(list); list.forEach(x => x.delete()); return u;
}
function run(label, hoop, extra = {}, want) {
  if (seen++ % pn !== pi || (ONLY && !label.includes(ONLY))) return; n++;
  try {
    const cfg = { ...DEFAULT, mode: 'libre', jewel: 'creole', noHead: true, halo: 0, pave: false, innerD: 12, shankStyle: 'droit', profile: 'confort', hoop, ...extra };
    const ring = buildRing(cfg, mats), L = checkLinks(ring.parts), I = ring.hoop, fail = m => bad.push(`${label} : ${m}`);
    if (process.env.V) console.log(label, JSON.stringify(I));
    if (L.floating.length) fail('flottant : ' + [...new Set(L.floating.map(p => p.name))].join(', '));
    const G = gemGaps(gemSeats(ring.parts), 0.04); if (G.pairs.length) fail(`${G.pairs.length} pierres trop proches (${G.min.toFixed(3)} mm)`);
    I.rows.forEach((r, i) => { if (!r.n) fail(`rang ${i + 1} vide`); });
    const u = solidOf(ring.parts), k = pieces(u); u.delete(); if (k !== 1) fail(`${k} morceaux montée`);
    const exp = want || ({ huggie: 2, dormeuse: 2 }[hoop.type] || 1) + (extra.charm?.on ? 1 : 0), C = castSolids(wasm, ring, solidOf, (u, ps) => cutSeats(wasm, u, gemSeats(ring.parts), pred => { const q = ps.filter(p => p.kind === 'metal' && pred(p.tag)); return q.length ? solidOf(q) : null; }));
    if (C.length !== exp) fail(`${C.length} pièces à couler au lieu de ${exp}`);
    for (const c of C) { const m = pieces(c.solid); if (m !== 1) fail(`${c.name} en ${m} morceaux à la fonte`); }
    // les pièces démontées ne se touchent plus : la charnière peut vraiment tourner
    for (let i = 0; i < C.length; i++) for (let j = i + 1; j < C.length; j++) if (C[i].id !== 'breloque' && C[j].id !== 'breloque') { const x = C[i].solid.intersect(C[j].solid), v = x.volume(); x.delete(); if (v > 0.003) fail(`${C[i].name} et ${C[j].name} se recoupent (${v.toFixed(3)} mm³)`); }
    C.forEach(c => c.solid.delete());
  } catch (e) { bad.push(`${label} : ${e.stack.split('\n').slice(0, 3).join(' | ')}`); }
}
const T = HOOP_TYPES.map(x => x[0]), S = HOOP_SHAPES.map(x => x[0]), P = HOOP_SETS.map(x => x[0]);
for (const type of T) for (const shape of S) { run(`${type} ${shape} nue`, { type, shape, width: 2.4, thick: 1.6, rows: [] }); for (const set of P) run(`${type} ${shape} ${set}`, { type, shape, width: 2.4, thick: 1.7, rows: [row({ set })] }); }
for (const type of T) for (const innerD of [8, 10, 20, 40, 60]) run(`${type} Ø ${innerD}`, { type, shape: 'rond', width: 2, thick: 1.5, rows: [row({ d: innerD > 15 ? 2.2 : 1.2, d2: innerD > 15 ? 2.2 : 1.2 })] }, { innerD });
for (const cut of ['ovale', 'princesse', 'emeraude', 'baguette', 'marquise', 'poire', 'coussin', 'trillion', 'coeur', 'cabochon-ovale']) for (const set of P) for (const turn of [false, true]) run(`${cut} ${set}${turn ? ' en travers' : ''}`, { type: 'huggie', shape: 'rond', width: 2, thick: 1.7, rows: [row({ cut, set, turn, d: 1.8, d2: 1.8 })] }, { innerD: 16 });
for (const grade of ['milieu', 'bout']) for (const set of P) run(`dégradé ${grade} ${set}`, { type: 'tige', shape: 'goutte', width: 1.6, thick: 1.6, taper: 0.7, rows: [row({ set, grade, d: 3.2, d2: 1.1, from: 30, to: 230 })] }, { innerD: 18 });
for (const type of T) for (const set of P) run(`dedans-dehors ${type} ${set}`, { type, shape: 'ovale', width: 2.2, thick: 1.6, rows: [row({ set, to: 185 }), row({ set, face: 'dedans', from: 200, to: 320 })] }, { innerD: 22 });
run('dos à dos', { type: 'infinie', shape: 'rond', width: 2, thick: 1.5, rows: [row({ to: 300 }), row({ face: 'dedans', to: 300 })] }, { innerD: 20 });
for (const d of [1, 2.5, 4]) for (const type of T) run(`grosses pierres ${d} ${type}`, { type, shape: 'rond', width: 2, thick: 1.5, rows: [row({ d, d2: d, set: 'griffes' })] }, { innerD: 14 });
for (const count of [1, 3, 5, 99]) run(`nombre ${count}`, { type: 'huggie', shape: 'rond', width: 2.4, thick: 1.7, rows: [row({ count, gem2: 'saphir' })] });
for (const profile of ['demi-jonc', 'confort', 'plat', 'couteau', 'carre', 'rond']) for (const type of ['huggie', 'tige']) run(`profil ${profile} ${type}`, { type, shape: 'rond', width: 3, thick: 1.8, rows: [row({})] }, { profile });
for (const type of T) for (const width of [1.2, 6, 12]) run(`largeur ${width} ${type}`, { type, shape: 'rond', width, thick: 1.4, rows: [row({ d: 1.2, d2: 1.2 })] }, { innerD: 14 });
for (const type of T) for (const [lb, c] of [['pierre', { gem: 'emeraude', cut: 'poire', d: 5 }], ['griffes', { gem: 'saphir', cut: 'ovale', d: 6, setting: 'griffes' }], ['petite', { d: 2 }], ['perle', { type: 'perle', d: 6 }], ['étoile', { type: 'motif', motif: 'etoile', d: 5 }], ['lune', { type: 'motif', motif: 'lune', d: 5 }], ['coeur', { type: 'motif', motif: 'coeur', d: 5 }]]) run(`breloque ${lb} ${type}`, { type, shape: 'rond', width: 2.2, thick: 1.6, rows: [row({ to: 150 })] }, { charm: { on: true, ...c } });
for (const shape of S) for (const type of ['huggie', 'dormeuse']) {
  run(`sertie devant ${shape} ${type}`, { type, shape, width: 2.4, thick: 1.6, rows: [] }, { innerD: 14, sides: [{ th: 1.9, d: 5, cut: 'ovale', gem: 'saphir', label: 'Pierre' }] });
  run(`motif ${shape} ${type}`, { type, shape, width: 2.4, thick: 1.6, rows: [] }, { innerD: 18, elements: [{ type: 'feuille', th: 1.6 }, { type: 'fleur', th: 2.4 }] });
}
for (const set of P) for (const type of T) run(`trois rangs ${set} ${type}`, { type, shape: 'rond', width: 4, thick: 1.6, rows: [-1.6, 0, 1.6].map(off => row({ set, off, d: 1.2, d2: 1.2 })) }, { innerD: 14 });
for (const open of [2, 4, 7]) for (const innerD of [8, 11, 15]) run(`manchette Ø ${innerD} ouverte ${open}`, { type: 'manchette', shape: 'rond', open, width: 5, thick: 1.4, rows: [] }, { innerD });
// pierres d'ornement et gravures posées sur la créole
for (const type of T) for (const el of ['pierre-grains', 'pierre-clos', 'pierre-griffes', 'pierre-etoile', 'pierre-rang-onde', 'pierre-cluster', 'etoile', 'coeur', 'papillon', 'volute']) run(`ornement ${el} ${type}`, { type, shape: 'ovale', width: 3.4, thick: 2.2, rows: [] }, { innerD: 18, elements: [{ type: el, th: 1.7 }] });
console.log(bad.map(b => '✗ ' + b).join('\n')); console.log(`${n} créoles testées, ${bad.length} anomalie(s)`);
if (bad.length) process.exitCode = 1;
