// Le vrai chaton de la bague, préparé une fois et recopié (rivières, bracelets, colliers) : métal réuni en une géométrie qui garde
// ses volumes à part pour la fonte (`shells`), pierres refaites dans leur matière à chaque pose.
import * as THREE from 'three';
import { mergeGeometries } from 'three/examples/jsm/utils/BufferGeometryUtils.js';
import { gemById } from './gems.js';
import { headGroup } from './ring.js';

const flat = g => { const h = g.clone(); if (!h.index) { const n = h.attributes.position.count, I = new Uint32Array(n); for (let i = 0; i < n; i++) I[i] = i; h.setIndex(new THREE.BufferAttribute(I, 1)); } for (const k of Object.keys(h.attributes)) if (k !== 'position' && k !== 'normal') h.deleteAttribute(k); return h; };
/** Réunit un objet (groupe de maillages) en une seule géométrie, pour l'affichage ; `shells` garde chaque volume, que la fonte réunit pour de bon. */
export function fuse(objs) { const L = [], S = []; for (const o of objs) { o.updateMatrixWorld(true); o.traverse(m => { if (!m.isMesh) return; L.push(flat(m.geometry).applyMatrix4(m.matrixWorld)); for (const q of m.geometry.userData.shells || [m.geometry]) S.push({ g: q.g || q, M: q.M ? m.matrixWorld.clone().multiply(q.M) : m.matrixWorld.clone() }); }); } const g = mergeGeometries(L); g.userData.shells = S; return g; }


/** Chaton { cut, d, gem, setting, prongs, halo, haloGem, turn } → { geo, gems, hx, hz, top, lowY, lowR, girdleY, stones }. */
const KITS = new Map(), KITS_MAX = 160;   // gardés d'une construction à l'autre, même quand le métal change ; le moins récent s'en va
export function headKit(S, label, mats) {
  const k = JSON.stringify([S.cut, S.d, S.setting, S.prongs, S.halo, S.haloGem, S.gem, S.turn, label]);
  const old = KITS.get(k); if (old) { KITS.delete(k); KITS.set(k, old); return old.use(mats); }
  const g = headGroup({ id: 'X', label, cut: S.cut, w: S.d, gem: S.gem, setting: S.setting, prongs: S.prongs, halo: S.halo || 0, haloGem: S.haloGem, H: { prongR: Math.max(0.2, Math.min(0.36, 0.07 * S.d + 0.06)), lowRailR: 0.26, railR: 0.26 } }, mats);
  const M = [], J = []; g.group.updateMatrixWorld(true); g.group.traverse(m => { if (!m.isMesh) return; (m.userData.kind === 'gem' ? J : M).push(m); });
  if (S.turn) g.group.rotation.y = Math.PI / 2; g.group.updateMatrixWorld(true);
  const geo = fuse(M), bb = new THREE.Box3().setFromBufferAttribute(geo.attributes.position); for (const m of J) bb.expandByObject(m);
  const gems = J.map(m => { const main = !/halo/.test(m.userData.tag), g1 = gemById(main ? S.gem : S.haloGem || 'diamant'); return { mesh: m, M: m.matrixWorld.clone(), main, of: mt => mt.stone(m.geometry, g1, m.geometry.userData.w) }; });
  const o = { geo, gems, hx: Math.max(bb.max.x, -bb.min.x), hz: Math.max(bb.max.z, -bb.min.z), top: bb.max.y, lowY: g.lowY, lowR: g.lowR, girdleY: g.girdleY, stones: g.stones, under: new Map() };
  o.use = mt => ({ ...o, gems: gems.map(q => ({ ...q, make: () => q.of(mt) })) });
  KITS.set(k, o); if (KITS.size > KITS_MAX) KITS.delete(KITS.keys().next().value); return o.use(mats);
}
