// Rejoue une liste de cas (une ligne « étiquette<TAB>cfg JSON ») et dit ce qui reste en défaut.
import * as THREE from 'three';
import Module from 'manifold-3d';
import { readFileSync } from 'fs';
import { buildRing, checkLinks, DEFAULT } from '../src/ring.js';
import { setCSG } from '../src/motifs.js';
import { gemIntrusions, intrusionExempt, confirmCuts } from '../src/fab.js';
const wasm = await Module(); wasm.setup(); setCSG(wasm);
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
function solid(parts) { const list = []; for (const p of parts) if (p.kind === 'metal') { p.mesh.updateWorldMatrix(true, false); const g = p.mesh.geometry.clone().applyMatrix4(p.mesh.matrixWorld), q = g.attributes.position;
  const m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) }); m.merge(); list.push(new wasm.Manifold(m)); }
  const u = wasm.Manifold.union(list); list.forEach(x => x.delete()); return u; }
const only = process.argv[3];
for (const line of readFileSync(process.argv[2], 'utf8').split('\n').filter(Boolean)) {
  const [label, json] = line.split('\t'); if (only && !label.includes(only)) continue;
  const c = JSON.parse(json), cfg = { ...DEFAULT, ...c }; const out = [];
  try {
    const ring = buildRing(cfg, mats), L = checkLinks(ring.parts);
    if (L.floating.length) out.push('flottant : ' + [...new Set(L.floating.map(p => p.name))].join(', '));
    else {
      const u = solid(ring.parts), ps = u.decompose(), k = ps.filter(x => x.volume() > 0.01).length; ps.forEach(x => x.delete()); u.delete(); if (k !== 1) out.push(`STL ${k} morceaux`);
      const P = ring.parts.filter(p => p.kind !== 'calque'), I = confirmCuts(wasm, gemIntrusions(P, p => L.W[P.indexOf(p)], 0.3, intrusionExempt(cfg)), ps => solid(ps));
      if (I.length) out.push('coupe : ' + I.map(x => `${x.gem} → ${x.into} (${x.left.toFixed(2)})`).join(', '));
    }
  } catch (e) { out.push('plantage : ' + e.message); }
  console.log(out.length ? '✗' : '✓', label, out.join(' ; '), out.length ? json : '');
}
