// Bracelets articulés (22/12/2026) : rivières à charnières, demi-rivières, chaînes à mailles entrelacées, plaques, pierres, motifs.
// Contrôles : chaque pièce accrochée à la suivante, aucune ne se pénètre (il n'y a qu'un appui), pierres qui ne se touchent pas,
// chaque pièce d'un seul morceau une fois les sièges creusés, rien qui entre dans le poignet, le compte juste.
import * as THREE from 'three';
import Module from 'manifold-3d';
import { buildRing, checkLinks, DEFAULT } from '../src/ring.js';
import { setCSG } from '../src/motifs.js';
import { gemSeats, gemGaps, cutSeats } from '../src/fab.js';
import { castSolids, shellsOf } from '../src/cast.js';
import { BRACE_CHAINS, BRACE_SETS, BRACE_PLATES } from '../src/bracelet.js';
import { CHARM_EXCLUDE } from '../src/necklace.js';
import { MOTIFS } from '../src/catalogue.js';
import { CUTS } from '../src/cuts.js';
const wasm = await Module(); wasm.setup(); setCSG(wasm);
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const [pi, pn] = (process.env.PART || '0/1').split('/').map(Number), EACH = process.env.FULL ? 1 : 4, ONLY = process.env.ONLY, bad = []; let n = 0, seen = 0, all = 0;   // FULL=1 : les 777 bracelets (à lancer après toute modification de bracelet.js) ; sinon un sur quatre, réparti sur toutes les familles
function solid(parts) {
  const list = parts.filter(p => p.kind === 'metal').flatMap(p => shellsOf(p.mesh).map(g => ({ g, name: p.name }))).map(p => {
    const g = p.g, q = g.attributes.position;
    const m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) }); m.merge();
    const s = new wasm.Manifold(m); if (s.volume() <= 0) throw new Error(`« ${p.name} » retourné`); return s;
  });
  const u = wasm.Manifold.union(list); list.forEach(x => x.delete()); return u;
}

function run(label, bracelet, extra = {}) {
  if (all++ % EACH || seen++ % pn !== pi || (ONLY && !label.includes(ONLY))) return; n++;
  const fail = m => bad.push(`${label} : ${m}`);
  try {
    const cfg = { ...DEFAULT, jewel: 'jonc', mode: 'libre', noHead: true, innerD: 58, halo: 0, pave: false, stage: 3, bracelet, ...extra }, r = buildRing(cfg, mats), I = r.bracelet;
    const L = checkLinks(r.parts); if (L.floating.length) fail('décroché : ' + [...new Set(L.floating.map(p => p.name))].slice(0, 5).join(', '));
    if (I.ok === false) fail('la chaîne ne tombe pas juste');
    const g = gemGaps(gemSeats(r.parts), 0.04); if (g.pairs.length) fail(`${g.pairs.length} pierres qui se touchent`);
    // rien dans le poignet : tout le métal reste au-delà du rayon intérieur
    let rmin = 1e9; const v = new THREE.Vector3(); for (const p of r.parts) { const A = p.mesh.geometry.attributes.position; p.mesh.updateWorldMatrix(true, false); for (let i = 0; i < A.count; i++) { v.fromBufferAttribute(A, i).applyMatrix4(p.mesh.matrixWorld); rmin = Math.min(rmin, Math.hypot(v.x, v.y)); } }
    if (rmin < cfg.innerD / 2 - 0.75) fail(`entre de ${(cfg.innerD / 2 - rmin).toFixed(2)} mm dans le poignet`);
    // deux pièces voisines : une seule fois par couple de modèles (une rivière répète le même maillon)
    const C = r.castPieces(), sol = new Map(), sOf = i => { if (!sol.has(i)) sol.set(i, solid(C[i].parts)); return sol.get(i); }, done = new Map(); let worst = 0, wn = '';
    const B = C.map(c => { const b = new THREE.Box3(); c.parts.forEach(p => b.expandByObject(p.mesh)); return b; });
    for (let i = 0; i < C.length; i++) for (let j = i + 1; j < C.length; j++) {
      if (!B[i].intersectsBox(B[j])) continue; const k = `${C[i].key || C[i].id}|${C[j].key || C[j].id}`; done.set(k, (done.get(k) || 0) + 1); if (done.get(k) > 2) continue;
      const x = sOf(i).intersect(sOf(j)), q = x.volume(); x.delete(); if (q > worst) { worst = q; wn = C[i].name + ' / ' + C[j].name; }
    }
    const w = bracelet.wire || 1.2, lim = 0.03 + 0.03 * w ** 3; if (worst > lim) fail(`${wn} se pénètrent de ${worst.toFixed(3)} mm³`);
    const K = castSolids(wasm, r, solid, (u, ps, gems) => cutSeats(wasm, u, gemSeats(gems || r.parts), () => null)); let split = 0; for (const c of K) { const d = c.solid.decompose(), k = d.filter(x => x.volume() > 0.01).length; if (k !== 1) split++; d.forEach(x => x.delete()); }
    if (split) fail(`${split} pièce(s) coupée(s) au siège`); if (process.env.V) console.log(label, JSON.stringify(I), K.length, 'pièces', worst.toFixed(4), wn, rmin.toFixed(2));
    K.forEach(c => c.solid.delete()); sol.forEach(s => s.delete());
  } catch (e) { fail('plantage : ' + (e.stack || e).toString().split('\n').slice(0, 3).join(' ')); }
}
const cuts = CUTS.filter(c => c.style !== 'pearl' && c.id !== 'briolette').map(c => c.id), T = o => ({ type: 'tennis', ...o }), C = o => ({ type: 'gourmette', ...o }), st = (cut, d, turn) => ({ cut, d, gem: 'diamant', turn });
for (const d of [1.3, 1.8, 2.5, 3.5, 5, 8]) for (const setting of BRACE_SETS) run(`rivière rond ${d} ${setting}`, T({ stones: [st('rond', d)], setting }));
for (const cut of cuts) for (const turn of [false, true]) for (const d of [2, 4]) run(`rivière ${cut} ${d}${turn ? ' tournée' : ''}`, T({ stones: [st(cut, d, turn)], setting: d > 3 ? 'clos' : 'griffes' }));
for (const innerD of [50, 66, 75]) run(`rivière Ø ${innerD}`, T({ stone: 3 }), { innerD });
run('rivière alternée', T({ stones: [st('ovale', 4), st('rond', 2.5)] })); run('rivière alternée 4', T({ stones: [st('marquise', 3, true), st('rond', 2), st('poire', 3.5), st('princesse', 2.5)] }));
for (const grad of [0.2, 0.5, 0.65]) for (const span of [360, 150]) run(`rivière dégradée ${grad} ${span}`, T({ stone: 5, grad, span })); for (const gap of [1, 3, 6]) run(`rivière espacée ${gap}`, T({ stone: 3, gap }));
run('rivière halo', T({ stones: [{ ...st('ovale', 4), halo: 1 }] }));
for (const [chain] of BRACE_CHAINS) {
  for (const span of [60, 120, 200, 280]) for (const wire of [0.7, 1.4]) run(`demi-rivière ${span} ${chain} ${wire}`, T({ stone: 3, span, chain, wire }));
  for (const wire of [0.5, 0.8, 1.2, 1.8, 2.4, 3]) { run(`${chain} seule ${wire}`, C({ chain, wire, mid: 'aucun' })); for (const [plateS] of BRACE_PLATES) run(`${chain} plaque ${plateS} ${wire}`, C({ chain, wire, mid: 'plaque', plateS })); }
  for (const count of [1, 2, 3, 5, 7, 9]) for (const wire of [0.6, 1.2, 1.8]) { run(`${chain} ${count} pierres ${wire}`, C({ chain, wire, mid: 'pierre', count, d: 4 })); run(`${chain} ${count} motifs ${wire}`, C({ chain, wire, mid: 'motif', count, motif: 'etoile', size: 8 })); }
  for (const innerD of [50, 66, 75]) run(`${chain} Ø ${innerD}`, C({ chain }), { innerD }); for (const [plateL, plateW] of [[8, 3], [15, 20], [60, 12]]) run(`${chain} plaque ${plateL} × ${plateW}`, C({ chain, plateL, plateW }));
}
for (const cut of cuts) for (const d of [3, 7, 14]) for (const setting of ['griffes', 'clos']) run(`chaîne ${cut} ${d} ${setting}`, C({ chain: 'forcat', wire: 0.9, mid: 'pierre', cut, d, setting, turn: d === 7, halo: d === 7 ? 1 : 0 }));
for (const [id, , fam] of MOTIFS) if (['Feuillages', 'Fleurs', 'Animaux', 'Ornements'].includes(fam) && !CHARM_EXCLUDE.includes(id)) run(`chaîne motif ${id}`, C({ chain: 'forcat', wire: 0.9, mid: 'motif', motif: id, size: 10 }));
bad.forEach(b => console.log('✗', b)); console.log(`${n} bracelets testés, ${bad.length} anomalie(s)`); process.exit(bad.length ? 1 : 0);
