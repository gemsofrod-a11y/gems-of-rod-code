// Corps fendu (22/12/2026) : ses branches doivent rejoindre le chaton et passer hors de la pierre, pour chaque taille × serti × grandeur.
// (elles visaient un point moyen : à côté du rail d'une taille asymétrique, ou dans la pierre en serti clos)
import * as THREE from 'three';
import { buildRing, checkLinks, DEFAULT } from '../src/ring.js';
import { CUTS } from '../src/cuts.js';
import { gemIntrusions, intrusionExempt } from '../src/fab.js';
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const [pi, pn] = (process.env.PART || '0/1').split('/').map(Number), bad = []; let n = 0, seen = 0;
for (const c of CUTS) for (const setting of ['griffes', 'clos', 'griffes-v', 'couronne', 'demi-clos']) for (const center of [4, 6.5, 10]) for (const [profile, topT] of [['confort', 1.5], ['carre', 1.5], ['plat', 2.2]]) {
  if (seen++ % pn !== pi) continue; n++;
  const cfg = { ...DEFAULT, shankStyle: 'fendu', halo: 0, pave: false, cut: c.id, center, setting, profile, topT, stage: 3 }, r = buildRing(cfg, mats), L = checkLinks(r.parts), at = `${c.id} ${setting} ${center} ${profile}`;
  if (L.floating.length) bad.push(`${at} : flottant (${[...new Set(L.floating.map(p => p.name))].join(', ')})`);
  const I = gemIntrusions(r.parts, p => L.W[r.parts.indexOf(p)], 0.25, intrusionExempt(cfg)); if (I.length) bad.push(`${at} : pierre dans le corps, ${I[0].left.toFixed(2)} mm de métal dessous`);
}
bad.forEach(b => console.log('✗ ' + b)); console.log(`${n} corps fendus testés, ${bad.length} anomalie(s)`); process.exit(bad.length ? 1 : 0);
