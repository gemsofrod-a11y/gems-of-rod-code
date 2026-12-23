// Boucle libre (23/12/2026) : chaque attache, élément, cadre et liaison ; rien d'enfoncé dans la peau, une boucle soudée est d'un
// seul bloc de métal (à la fonte aussi), une pièce sans liaison est signalée. Lancer par parts.mjs.
import * as THREE from 'three'; import Module from 'manifold-3d';
import { buildRing, DEFAULT } from '../src/ring.js'; import { setCSG } from '../src/motifs.js'; import { gemSeats, cutSeats } from '../src/fab.js'; import { shellsOf } from '../src/cast.js';
import { FREE_BACKS, FREE_KINDS, FRAME_SHAPES } from '../src/piercing.js'; import { CUTS } from '../src/cuts.js';
const W = await Module(); W.setup(); setCSG(W);
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const solid = l => { const ms = []; for (const p of l) for (const g of shellsOf(p.mesh)) { const q = g.attributes.position, tv = g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i);
  if (p.mesh.matrixWorld.determinant() < 0) for (let i = 0; i < tv.length; i += 3) [tv[i + 1], tv[i + 2]] = [tv[i + 2], tv[i + 1]];
  const m = new W.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: tv }); m.merge(); ms.push(new W.Manifold(m)); } const u = W.Manifold.union(ms); ms.forEach(x => x.delete()); return u; };
const pieces = u => { const d = u.decompose(), n = d.map(x => x.volume()).filter(v => v > 0.01).map(v => +v.toFixed(2)); d.forEach(x => x.delete()); return n; };
const bad = [], [pi, pn] = (process.env.PART || '0/1').split('/').map(Number); let N = 0, done = 0;
const EL = { pierre: { cut: 'ovale', gem: 'saphir', size: 3.5 }, bille: { size: 2 }, perle: { bead: 'perle', size: 5 }, motif: { motif: 'feuille', size: 7 }, barrette: { len: 9, size: 1.2, n: 4 }, pampille: { size: 1.8, len: 14, end: 'perle', endSize: 3 }, cadre: { shape: 'rond', size: 12 } };
const el = (kind, o = {}) => ({ kind, ...EL[kind], ...o });
function free(label, E, { loose = 0, cast = true } = {}) {
  if (process.env.ONLY && !label.includes(process.env.ONLY)) return;
  if (N++ % pn !== pi) return; done++;
  let r; try { r = buildRing({ ...DEFAULT, jewel: 'oreille', stage: 3, ear: { side: 'droite', free: true, chains: [], ...E } }, mats); } catch (e) { bad.push(`${label} : ${e.message}`); return; }
  r.group.updateMatrixWorld(true);
  if (r.parts.some(p => !p.mesh.matrixWorld.elements.every(Number.isFinite) || [...p.mesh.geometry.attributes.position.array.slice(0, 60)].some(v => !Number.isFinite(v)))) return bad.push(`${label} : position non finie`);
  const A = r.assembly(); try { r.report(); } catch (e) { bad.push(`${label} : rapport ${e.message}`); }
  if (loose ? !A.loose.length : A.floating.length) return bad.push(`${label} : ${loose ? 'pièce libre non signalée' : [...new Set(A.floating.map(f => f.name))].join(', ')}`);
  if (loose || !cast) return;
  const src = r.parts.filter(p => p.cast && p.kind === 'metal'); if (!src.length) return;
  const u = solid(src), a = pieces(u), w = cutSeats(W, u, gemSeats(r.parts), pr => { const ps = src.filter(q => pr(q.tag)); return ps.length ? solid(ps) : null; }), b = pieces(w); w.delete();
  if (a.length !== 1 || b.length !== 1) bad.push(`${label} : ${a.length} morceau(x) de métal, ${b.length} une fois les sièges creusés (${b})`);
}
const J = (back, els, o = {}) => ({ holes: [{ at: 'lobe1', type: 'libre', back, off: [0, 0], rot: 0, els, ...o }] });
// départs : attache seule, écran vide
for (const [b] of FREE_BACKS) for (const at of ['lobe1', 'lobe2', 'lobe3', 'helix']) for (const side of ['droite', 'gauche']) free(`départ ${b} ${at} ${side}`, { side, ...J(b, [], { at }) });
free('vide, masquée', { hide: true, ...J('sans', []) });
// chaque élément sur le trou, sous le lobe, à côté, au-dessus d'un autre ; avec chaque attache
for (const [b] of FREE_BACKS) for (const [k] of FREE_KINDS) for (const [x, y] of [[0, 0], [0, -14], [9, -9], [-10, -4], [0, 5]]) for (const rot of [0, 40]) {
  const lone = b === 'sans' || (x === 0 && y === 0) ? [el(k, { x, y, rot })] : [el('bille', { x: 0, y: b === 'crochet' || b === 'dormeuse' ? -11 : 0 }), el(k, { x, y: y < 0 ? y - 5 : y, rot })];
  free(`${b} ${k} ${x},${y} ${rot}°`, J(b, lone));
}
for (const [s] of FRAME_SHAPES) for (const size of [6, 14, 22]) for (const rot of [0, 90, 180]) free(`cadre ${s} ${size} ${rot}°`, J('papillon', [el('bille', { x: 0, y: 0 }), el('cadre', { shape: s, size, x: 0, y: -size * 0.8 - 3, rot }), el('pierre', { x: 0, y: -size * 0.8 - 3, size: Math.min(4, size / 4) })]));
CUTS.forEach((c, i) => free(`pierre ${c.id}`, { side: i % 2 ? 'gauche' : 'droite', ...J(FREE_BACKS[i % 3][0], [el('pierre', { cut: c.id, x: 0, y: 0, size: 3 }), el('pierre', { cut: c.id, size: 5, x: 2, y: -12, rot: 30 * i, halo: i % 2, set: ['griffes', 'clos'][i % 2] })]) }));
// liaisons : sans fil → signalé ; choisie ; empilé ; miroir
free('sans liaison', J('papillon', [el('bille', { x: 0, y: 0 }), el('bille', { x: 0, y: -12, link: 'sans' })]), { loose: 1 });
free('vers le 1er', J('papillon', [el('bille', { x: 0, y: 0 }), el('bille', { x: 5, y: -8 }), el('perle', { x: -5, y: -10, to: 0 }), el('motif', { x: 0, y: -18, to: 1, flip: true })]));
free('vers l’attache', J('crochet', [el('bille', { x: 0, y: -9 }), el('bille', { x: 5, y: -12, to: 'attache' })]));
for (const z of [1, 3, 6]) free(`empilé ${z}`, J('papillon', [el('motif', { x: 0, y: 0 }), el('pierre', { x: 1.5, y: 1.5, z })]));
for (const flip of [false, true]) for (const motif of ['feuille', 'papillon', 'lune', 'plume', 'etoile']) free(`motif ${motif} ${flip}`, J('disque', [el('motif', { motif, flip, x: 0, y: 0 }), el('motif', { motif, flip: !flip, x: 7, y: -10 })]));
// chaînes entre éléments, hors de l'oreille aussi
for (const [b] of FREE_BACKS) if (b !== 'sans') free(`chaîne ${b}`, { ...J(b, [el('bille', { x: -4, y: -11 }), el('bille', { x: 6, y: -11 })]), chains: [{ a: { hole: 'lobe1', el: 0 }, b: { hole: 'lobe1', el: 1 }, chain: 'fine', drop: 6, items: [{ kind: 'pampille', t: 0.5, len: 8, end: 'perle', endSize: 3 }] }, { a: { hole: 'lobe1', el: 1 }, chain: 'fine', len: 20 }] });
console.log(`${done} boucles libres testées, ${bad.length} anomalie(s)`); bad.slice(0, 40).forEach(b => console.log('  ✗ ' + b)); process.exit(bad.length ? 1 : 0);
