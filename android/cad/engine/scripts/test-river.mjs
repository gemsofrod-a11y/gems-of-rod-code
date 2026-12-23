// Rivières et chatons de joaillerie des colliers (22/12/2026) : pièces accrochées, pierres qui ne se touchent pas, maillons passés l'un
// dans l'autre sans se pénétrer, rien sous la peau, chaque pièce coulée d'un seul morceau sièges creusés. PART=i/n, ONLY=texte, V=1.
import * as THREE from 'three';
import Module from 'manifold-3d';
import { buildRing, DEFAULT } from '../src/ring.js';
import { CUTS } from '../src/cuts.js';
import { setCSG } from '../src/motifs.js';
import { NECK_SETS, axes, surf, surfNormal } from '../src/necklace.js';
import { gemSeats, gemGaps, cutSeats } from '../src/fab.js';
import { shellsOf } from '../src/cast.js';
const wasm = await Module(); wasm.setup(); setCSG(wasm);
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const [pi, pn] = (process.env.PART || '0/1').split('/').map(Number), EACH = process.env.FULL ? 1 : 3, bad = []; let seen = 0, n = 0, all = 0;   // FULL=1 : tous les cas (à lancer après toute modification des colliers)
const solid = list => { const ms = []; for (const p of list) for (const g of shellsOf(p.mesh)) { const q = g.attributes.position, m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) }); m.merge(); ms.push(new wasm.Manifold(m)); } const u = wasm.Manifold.union(ms); ms.forEach(x => x.delete()); return u; };
const count = u => { const p = u.decompose(), k = p.filter(x => x.volume() > 0.01).length; p.forEach(x => x.delete()); return k; };
// profondeur sous la peau : le buste est une pile d'ellipses, on remonte jusqu'à la surface la plus proche le long de la normale
function under(p) { { const [ax, bz, cz] = axes(p.y); if (Math.hypot(p.x / ax, (p.z - cz) / bz) >= 1) return 0; } let best = 1e9, s = 0; for (let y = p.y - 9; y <= p.y + 9; y += 0.5) { const [ax, bz, cz] = axes(y), phi = Math.atan2(p.x / ax, (p.z - cz) / bz), q = surf(phi, y), d = p.clone().sub(q), L = d.length(); if (L < best) { best = L; s = d.dot(surfNormal(phi, y)); } } return s; }
function run(label, N, { river = true, cast = true } = {}) {
  if (all++ % EACH || seen++ % pn !== pi || (process.env.ONLY && !label.includes(process.env.ONLY))) return; n++;
  const fail = m => bad.push(`${label} : ${m}`), t0 = Date.now(); let r;
  try { r = buildRing({ ...DEFAULT, jewel: 'collier', metal: 'jaune', necklace: N }, mats); } catch (e) { fail(e.stack.split('\n').slice(0, 3).join(' ')); return; }
  const ms = Date.now() - t0; r.group.updateMatrixWorld(true);
  const A = r.assembly(); if (A.floating.length) fail(`décroché : ${A.floating.map(f => `${f.name} ${f.d}/${f.tol}`).slice(0, 3)}`);
  const R = r.report(), I = R.rows[0]; if (!(R.metalG > 0) || !R.lines.length) fail('rapport vide');
  const G = gemGaps(gemSeats(r.parts.filter(p => p.cast || p.kind === 'gem' && p.piece)), 0.04); if (process.env.V && G.pairs.length) { const q = gemSeats(r.parts.filter(p => p.cast || p.kind === 'gem' && p.piece)); G.pairs.slice(0, 3).forEach(([i, j, g]) => console.log('   ', q[i].part.piece, q[j].part.piece, g.toFixed(3), q[i].c.distanceTo(q[j].c).toFixed(2), q[i].w, q[i].L)); } if (G.pairs.length) fail(`${G.pairs.length} paire(s) de pierres qui se touchent (${G.min.toFixed(3)})`);
  if (process.env.V) console.log(label, ms + ' ms', I.beads, '/', I.max, 'écart', I.gap?.toFixed(3), 'min', G.min?.toFixed(3), 'couvre', I.cover.toFixed(0), R.metalG.toFixed(1) + ' g');
  if (river && !(I.beads >= 1 && I.gap !== undefined)) fail('pas de rivière');
  const want = N.rows[0].count; if (river && want && I.beads !== Math.min(I.max, 2 * Math.round((want - 1) / 2) + 1)) fail(`${I.beads} maillons pour ${want} (max ${I.max})`);
  const v = new THREE.Vector3(), P = [];
  // tous les points ; un maillon de rivière à 0,12 mm près, une pièce qui pend à 0,25 mm (son attache repose sur la peau)
  for (const link of [true, false]) { let deep = 0; for (const p of r.parts.filter(p => p.piece && /^row:/.test(p.piece) === link)) { const Q = p.mesh.geometry.attributes.position; for (let i = 0; i < Q.count; i++) deep = Math.min(deep, under(v.fromBufferAttribute(Q, i).applyMatrix4(p.mesh.matrixWorld))); } if (deep < (link ? -0.12 : -0.25)) fail(`${(-deep).toFixed(2)} mm sous la peau`); }
  if (!cast || !r.castPieces) { if (river) { if (!r.castPieces) fail('rien à couler'); return; } }
  const pieces = r.castPieces ? r.castPieces() : Object.values(r.parts.filter(p => p.piece).reduce((m, p) => { const q = m[p.piece] = m[p.piece] || { name: p.piece, parts: [], gems: [] }; (p.kind === 'gem' ? q.gems : q.parts).push(p); return m; }, {})), done = new Set();
  for (const c of pieces) {
    if (c.key && done.has(c.key)) continue; if (c.key) done.add(c.key); if (done.size > 6 && c.key) continue; let u;
    try { u = solid(c.parts); const k = count(u); if (k !== 1) fail(`${c.name} en ${k} morceaux`); const w = cutSeats(wasm, u, gemSeats(c.gems), pred => { const ps = c.parts.filter(q => pred(q.tag)); return ps.length ? solid(ps) : null; }), k2 = count(w); if (k2 !== 1 && process.env.V) w.decompose().forEach(x => console.log('   ', x.volume().toFixed(3), JSON.stringify(x.boundingBox()))); if (k2 !== 1) fail(`${c.name} en ${k2} morceaux, sièges creusés`); w.delete(); } catch (e) { fail(`${c.name} : ${e.message}`); }
  }
  // maillons voisins : passés l'un dans l'autre, jamais l'un dans la matière de l'autre
  if (river) { const L = pieces.filter(c => c.id.startsWith('row')).sort((a, b) => +a.id.split(':m')[1] - +b.id.split(':m')[1]); for (const i of [0, Math.floor(L.length / 4), Math.floor(L.length / 2) - 1, Math.floor(L.length / 2), L.length - 2]) { if (i < 0 || i + 1 >= L.length) continue; const a = solid(L[i].parts), b = solid(L[i + 1].parts), x = a.intersect(b), vol = x.volume(); if (vol > 0.004) fail(`maillons ${i}/${i + 1} qui se pénètrent (${vol.toFixed(3)} mm³)`); [a, b, x].forEach(q => q.delete()); } }
}
const st = (cut, d, o = {}) => ({ cut, d, gem: 'diamant', ...o }), row = o => ({ type: 'riviere', length: 420, front: 1, chain: 'forcat', ...o }), N = (o, x = {}) => ({ rows: [row(o)], focal: { type: 'aucun' }, ...x });
for (const d of [1.5, 2.5, 4, 7]) for (const setting of NECK_SETS) run(`rivière rond ${d} ${setting}`, N({ stones: [st('rond', d)], setting }));
for (const c of CUTS.filter(c => !['briolette', 'pearl'].includes(c.style))) { run(`rivière ${c.id}`, N({ stones: [st(c.id, 4)] })); run(`rivière ${c.id} couchée`, N({ stones: [st(c.id, 5, { turn: true })], setting: 'clos' })); }
for (const length of [320, 450, 700]) for (const front of [0.2, 0.6, 1]) run(`rivière ${length} · ${front}`, N({ length, front, stones: [st('rond', 3)] }));
for (const count of [1, 2, 9, 40, 999]) run(`rivière ${count} pierres`, N({ count, stones: [st('ovale', 4)] }));
for (const grad of [0.3, 0.65]) for (const d of [5, 10]) run(`rivière dégradée ${grad} · ${d}`, N({ grad, stones: [st('rond', d)] }));
for (const gap of [0.08, 2, 8]) run(`rivière écart ${gap}`, N({ gap, stones: [st('rond', 3)] }));
for (const halo of [1, 2]) for (const cut of ['rond', 'ovale', 'poire', 'emeraude', 'marquise']) run(`rivière halo ${halo} ${cut}`, N({ front: 0.5, stones: [st(cut, 5, { halo, gem: 'saphir-bleu' })] }));
run('rivière alternée', N({ stones: [st('ovale', 5, { gem: 'saphir-bleu' }), st('rond', 3)] })); run('rivière quatre pierres', N({ stones: [st('emeraude', 5), st('rond', 2.5), st('poire', 4), st('princesse', 3, { turn: true })] }));
run('rivière et pièce centrale', N({ stones: [st('rond', 3)] }, { focal: { type: 'cabochon', frame: 'joaillerie', cut: 'poire', gem: 'emeraude', w: 9, halo: 1 }, dangles: { count: 3, at: 'focal' } }));
run('rivière et éléments', N({ stones: [st('rond', 3)] }, { items: [{ type: 'cabochon', frame: 'joaillerie', cut: 'ovale', w: 6, s: 25, mirror: true }, { type: 'perle', s: 0 }, { type: 'breloque', s: -50, motif: 'coeur', size: 10 }] }));
run('deux rivières', { rows: [row({ stones: [st('rond', 2.5)], length: 400 }), row({ stones: [st('rond', 3.5)], length: 460 })], focal: { type: 'aucun' }, swags: { count: 3 }, dangles: { count: 3 } });
for (const c of CUTS.filter(c => !['briolette', 'pearl'].includes(c.style))) for (const [w, setting, halo, turn] of [[6, 'griffes', 0, 0], [12, 'clos', 1, 180], [22, 'griffes-v', 2, 90]]) run(`chaton ${c.id} ${w} ${setting} halo ${halo}`, { rows: [{ type: 'chaine', length: 450, chain: 'fine' }], focal: { type: 'cabochon', frame: 'joaillerie', cut: c.id, w, setting, halo, turn }, dangles: { count: 3, at: 'focal' } }, { river: false });
for (const setting of NECK_SETS) for (const halo of [0, 1]) run(`station ${setting} halo ${halo}`, { rows: [{ type: 'chaine', length: 450 }], focal: { type: 'aucun' }, items: [{ type: 'station', frame: 'joaillerie', cut: 'ovale', stone: 'rubis', w: 5, setting, halo, s: 20, mirror: true }] }, { river: false });
// cœurs à l'endroit : la partie la plus large au-dessus du milieu, et l'attache soudée jusque dans le creux (23/12/2026)
if (pi === 0) for (const [what, cfg] of [
  ['collier serti clos', { jewel: 'collier', necklace: { rows: [{ type: 'chaine', length: 450 }], focal: { type: 'cabochon', frame: 'clos', cut: 'coeur', gem: 'rubis', w: 12 } } }],
  ['collier joaillerie', { jewel: 'collier', necklace: { rows: [{ type: 'chaine', length: 450 }], focal: { type: 'cabochon', frame: 'joaillerie', cut: 'coeur', gem: 'rubis', w: 12 } } }],
  ['puce', { jewel: 'oreille', ear: { holes: [{ at: 'lobe1', type: 'puce', gem: 'rubis', cut: 'coeur', size: 6 }], chains: [] } }],
  ['pendant', { jewel: 'oreille', ear: { holes: [{ at: 'lobe1', type: 'pendant', gem: 'rubis', cut: 'rond', size: 3, drop: 'coeur', dropSize: 6 }], chains: [] } }],
  ['bout de chaîne', { jewel: 'oreille', ear: { holes: [{ at: 'lobe1', type: 'puce', cut: 'rond', size: 3 }], chains: [{ a: { hole: 'lobe1' }, len: 12, end: 'pierre', endCut: 'coeur', endSize: 6 }] } }],
]) {
  const r = buildRing({ ...DEFAULT, ...cfg }, mats); r.group.updateMatrixWorld(true); let G = null, big = 0; const v = new THREE.Vector3();
  for (const q of r.parts) if (q.kind === 'gem') { const b = new THREE.Box3().setFromObject(q.mesh), h = b.max.x - b.min.x; if (h > big) { big = h; G = { m: q.mesh, b }; } }
  n++; if (!G) { bad.push(`cœur ${what} : pierre introuvable`); continue; }
  const P = G.m.geometry.attributes.position; let w = 0, y = 0; for (let i = 0; i < P.count; i++) { v.fromBufferAttribute(P, i).applyMatrix4(G.m.matrixWorld); const d = Math.abs(v.x - (G.b.min.x + G.b.max.x) / 2); if (d > w) { w = d; y = v.y; } }
  if (y < (G.b.min.y + G.b.max.y) / 2) bad.push(`cœur ${what} : à l'envers`);
}
console.log(`${n} rivières et chatons de collier testés, ${bad.length} anomalie(s)`); bad.forEach(b => console.log('  ✗ ' + b)); process.exit(bad.length ? 1 : 0);
