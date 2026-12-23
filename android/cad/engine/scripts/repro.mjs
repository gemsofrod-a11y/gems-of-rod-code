// Reproduit un cas du banc d'essai : node scripts/repro.mjs '<cfg JSON>'
import * as THREE from 'three';
import Module from 'manifold-3d';
import { buildRing, checkLinks, DEFAULT } from '../src/ring.js';
import { setCSG } from '../src/motifs.js';
import { gemIntrusions, intrusionExempt, confirmCuts } from '../src/fab.js';
const wasm = await Module(); wasm.setup(); setCSG(wasm);
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const cfg = { ...DEFAULT, ...JSON.parse(process.argv[2]) };
const ring = buildRing(cfg, mats), L = checkLinks(ring.parts);
console.log('flottant :', [...new Set(L.floating.map(p => p.name))].join(', ') || 'aucun');
function solid(parts) { const list = []; for (const p of parts) if (p.kind === 'metal') { p.mesh.updateWorldMatrix(true, false); const g = p.mesh.geometry.clone().applyMatrix4(p.mesh.matrixWorld), q = g.attributes.position;
  const m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) }); m.merge(); const x = new wasm.Manifold(m); list.push([p, x]); }
  return list; }
const L2 = solid(ring.parts); const u = wasm.Manifold.union(L2.map(x => x[1])); const ps = u.decompose().filter(x => x.volume() > 0.01);
console.log('morceaux :', ps.length, ps.map(x => x.volume().toFixed(2)).join(' '));
if (ps.length > 1) for (const [p, x] of L2) { const b = x.boundingBox(); for (let k = 1; k < ps.length; k++) { const i = ps[k].intersect(x); if (i.volume() > 0.001) console.log('  morceau', k, '⊃', p.name, p.tag); } }
const P = ring.parts.filter(p => p.kind !== 'calque');
const I = gemIntrusions(P, p => L.W[P.indexOf(p)], 0.3, intrusionExempt(cfg));
console.log('intrusions :', I.map(x => `${x.gem} → ${x.into} (${x.left.toFixed(2)})`).join(', ') || 'aucune');
const C = confirmCuts(wasm, I, ps => wasm.Manifold.union(solid(ps).map(x => x[1])));
console.log('coupes :', C.map(x => `${x.gem} → ${x.into}`).join(', ') || 'aucune');
