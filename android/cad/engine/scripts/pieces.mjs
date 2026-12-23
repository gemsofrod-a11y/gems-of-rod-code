// Morceaux du métal fusionné (STL) : quelles pièces forment chaque morceau, et l'écart entre eux. node scripts/pieces.mjs '<cfg JSON>'
import * as THREE from 'three';
import Module from 'manifold-3d';
import { buildRing, DEFAULT } from '../src/ring.js';
import { setCSG } from '../src/motifs.js';
const wasm = await Module(); wasm.setup(); setCSG(wasm);
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const ring = buildRing({ ...DEFAULT, ...JSON.parse(process.argv[2]) }, mats);
const L = []; for (const p of ring.parts) if (p.kind === 'metal') { p.mesh.updateWorldMatrix(true, false); const g = p.mesh.geometry.clone().applyMatrix4(p.mesh.matrixWorld), q = g.attributes.position;
  const m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) }); m.merge(); L.push([p, new wasm.Manifold(m)]); }
const u = wasm.Manifold.union(L.map(x => x[1])), ps = u.decompose().filter(x => x.volume() > 0.01).sort((a, b) => b.volume() - a.volume());
const of = x => ps.findIndex(P => P.intersect(x).volume() > 1e-4);
const byPiece = {}; for (const [p, x] of L) { const k = of(x); (byPiece[k] = byPiece[k] || new Set()).add(p.name); }
for (const k in byPiece) console.log('morceau', k, ps[k]?.volume().toFixed(2), [...byPiece[k]].join(' | '));
// pièces du petit morceau proches du grand : distance minimale
const small = L.filter(([p, x]) => of(x) > 0), big = L.filter(([p, x]) => of(x) === 0);
for (const [p, x] of small.slice(0, 6)) { let best = [9, '']; for (const [q, y] of big) { const d = x.minGap(y, 1); if (d < best[0]) best = [d, q.name]; } console.log(' ', p.name, '→ plus proche', best[1], best[0].toFixed(3)); }
