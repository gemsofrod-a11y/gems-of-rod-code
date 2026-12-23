// Bibliothèque des motifs décoratifs de Studio CAO : feuillages, fleurs, animaux, ornements,
// géométrie — les familles classiques de la bijouterie et de la joaillerie (motifs génériques,
// aucun modèle de maison reproduit). Chaque motif est construit en coordonnées locales :
// x le long du corps, z le long du doigt, y vers l'extérieur, posé en y = 0 et centré sur
// son point de pose. Tous les maillages sont fermés (fusion manifold du STL de fonte).
import * as THREE from 'three';
import { cutById, gemGeometry, byAngle } from './cuts.js';
import { gemById } from './gems.js';
import { ball, rod, tube, wall, solidify, smooth } from './geom.js';

// [id, nom, famille, réglages par défaut { size: dimension principale mm, thick: épaisseur mm, … }]
const LIB = [
  // ---- Feuillages ----
  ['feuille', 'Feuille', 'Feuillages', { size: 6, thick: 0.7 }],
  ['feuille-ronde', 'Feuille ronde', 'Feuillages', { size: 5.5, thick: 0.7 }],
  ['saule', 'Feuille de saule', 'Feuillages', { size: 7, thick: 0.6 }],
  ['feuille-dentelee', 'Feuille dentelée', 'Feuillages', { size: 6.5, thick: 0.7 }],
  ['chene', 'Feuille de chêne', 'Feuillages', { size: 7, thick: 0.7 }],
  ['tilleul', 'Feuille en cœur', 'Feuillages', { size: 6, thick: 0.7 }],
  ['lierre', 'Lierre', 'Feuillages', { size: 6.5, thick: 0.7 }],
  ['vigne', 'Feuille de vigne', 'Feuillages', { size: 7, thick: 0.7 }],
  ['ginkgo', 'Ginkgo', 'Feuillages', { size: 6.5, thick: 0.7 }],
  ['trefle', 'Trèfle', 'Feuillages', { size: 6, thick: 0.7 }],
  ['quatre-feuilles', 'Trèfle à quatre feuilles', 'Feuillages', { size: 6, thick: 0.8 }],
  ['fougere', 'Fougère', 'Feuillages', { size: 10, thick: 0.5 }],
  ['branche', 'Branche feuillue', 'Feuillages', { size: 10, thick: 0.6 }],
  ['laurier', 'Laurier', 'Feuillages', { size: 10, thick: 0.55 }],
  ['olivier', 'Rameau d’olivier', 'Feuillages', { size: 10, thick: 0.55 }],
  ['epi', 'Épi de blé', 'Feuillages', { size: 9, thick: 0.6 }],
  ['baies', 'Baies', 'Feuillages', { size: 7, thick: 0.6 }],
  // ---- Fleurs ----
  ['fleur', 'Fleur sertie', 'Fleurs', { size: 6.5, thick: 0.6, petals: 5, stoneD: 2 }],
  ['marguerite', 'Marguerite', 'Fleurs', { size: 6.5, thick: 0.5, petals: 12 }],
  ['rose', 'Rose', 'Fleurs', { size: 6, thick: 0.55 }],
  ['myosotis', 'Myosotis', 'Fleurs', { size: 4.5, thick: 0.55, petals: 5 }],
  ['cerisier', 'Fleur de cerisier', 'Fleurs', { size: 6.5, thick: 0.55, petals: 5 }],
  ['lotus', 'Lotus', 'Fleurs', { size: 7, thick: 0.5 }],
  ['lys', 'Lys', 'Fleurs', { size: 7.5, thick: 0.5, petals: 6 }],
  ['tulipe', 'Tulipe', 'Fleurs', { size: 6, thick: 0.5 }],
  ['coquelicot', 'Coquelicot', 'Fleurs', { size: 7, thick: 0.5, petals: 4 }],
  ['camelia', 'Camélia', 'Fleurs', { size: 7, thick: 0.5 }],
  ['pivoine', 'Pivoine', 'Fleurs', { size: 7.5, thick: 0.45 }],
  ['jasmin', 'Jasmin', 'Fleurs', { size: 6, thick: 0.55, petals: 5, stoneD: 1.6 }],
  ['tournesol', 'Tournesol', 'Fleurs', { size: 7.5, thick: 0.45, petals: 16 }],
  ['hortensia', 'Hortensia', 'Fleurs', { size: 7, thick: 0.45 }],
  ['fleur-pavee', 'Fleur pavée', 'Fleurs', { size: 7, thick: 0.8, petals: 5, stoneD: 2.2 }],
  ['fleur-de-lys', 'Fleur de lys', 'Fleurs', { size: 6.5, thick: 0.8 }],
  // ---- Animaux ----
  ['papillon', 'Papillon', 'Animaux', { size: 8, thick: 0.6 }],
  ['libellule', 'Libellule', 'Animaux', { size: 9, thick: 0.45 }],
  ['abeille', 'Abeille', 'Animaux', { size: 5.5, thick: 0.45 }],
  ['coccinelle', 'Coccinelle', 'Animaux', { size: 4, thick: 0.6 }],
  ['serpent', 'Serpent', 'Animaux', { size: 10, thick: 0.9 }],
  // ---- Ornements ----
  ['volute', 'Volute', 'Ornements', { size: 5, thick: 0.8 }],
  ['arabesque', 'Arabesque', 'Ornements', { size: 8, thick: 0.7 }],
  ['noeud', 'Nœud', 'Ornements', { size: 7, thick: 0.7 }],
  ['coeur', 'Cœur', 'Ornements', { size: 5, thick: 0.9 }],
  ['coeur-ajoure', 'Cœur ajouré', 'Ornements', { size: 5.5, thick: 0.7 }],
  ['etoile', 'Étoile', 'Ornements', { size: 5, thick: 0.8 }],
  ['etoile-ajouree', 'Étoile ajourée', 'Ornements', { size: 5.5, thick: 0.6 }],
  ['lune', 'Croissant de lune', 'Ornements', { size: 5.5, thick: 0.8 }],
  ['soleil', 'Soleil', 'Ornements', { size: 6, thick: 0.7 }],
  ['croix', 'Croix', 'Ornements', { size: 5.5, thick: 0.8 }],
  ['infini', 'Infini', 'Ornements', { size: 7, thick: 0.7 }],
  ['goutte', 'Goutte', 'Ornements', { size: 5, thick: 0.9 }],
  ['boule', 'Boule', 'Ornements', { size: 1.6 }],
  ['granulation', 'Granulation', 'Ornements', { size: 3, thick: 0.6 }],
  ['perle', 'Perle', 'Ornements', { size: 5, thick: 0.5 }],
  ['torsade', 'Torsade', 'Ornements', { size: 8, thick: 0.8 }],
  ['couronne', 'Couronne', 'Ornements', { size: 6.5, thick: 0.7 }],
  ['grecque', 'Grecque', 'Ornements', { size: 9, thick: 0.6 }],
  ['eclair', 'Éclair', 'Ornements', { size: 6, thick: 0.8 }],
  // ---- Pierres d'ornement : chacune posée à la main, comme un motif (size = largeur de la pierre) ----
  ['pierre-grains', 'Pierre sertie à grains', 'Pierres', { size: 1.6, thick: 0.5, cut: 'rond' }],
  ['pierre-clos', 'Pierre en serti clos', 'Pierres', { size: 2, thick: 0.5, cut: 'rond' }],
  ['pierre-griffes', 'Pierre à griffes', 'Pierres', { size: 2.5, thick: 0.5, cut: 'rond' }],
  ['pierre-etoile', 'Pierre en serti étoilé', 'Pierres', { size: 1.6, thick: 0.5, cut: 'rond' }],
  ['rang-pierres', 'Rang de pierres', 'Pierres', { size: 1.4, thick: 0.5, cut: 'rond', count: 5 }],
  // lot 3 (d'après Drakon « Gems by Curve », « Pave », « Micro Cluster », « Millgrain ») :
  ['pierre-rang-onde', 'Rang ondulé ou dégradé', 'Pierres', { size: 1.4, thick: 0.5, cut: 'rond', count: 9, sizeEnd: 1.4, wave: 0.8, waves: 1 }],
  ['pierre-pave', 'Pavé de surface', 'Pierres', { size: 1.1, thick: 0.5, cut: 'rond', width: 6, length: 6, shape: 'ovale' }],
  ['pierre-cluster', 'Micro-cluster', 'Pierres', { size: 2.2, thick: 0.5, cut: 'rond', count: 8, sizeRing: 1.0 }],
  ['millegrain', 'Perlage (millegrain)', 'Ornements', { size: 8, thick: 0.3 }],
  // ---- Géométrie ----
  ['anneau', 'Anneau', 'Géométrie', { size: 4, thick: 0.7 }],
  ['losange', 'Losange', 'Géométrie', { size: 4.5, thick: 0.8 }],
  ['hexagone', 'Hexagone', 'Géométrie', { size: 4.5, thick: 0.8 }],
  ['triangle', 'Triangle', 'Géométrie', { size: 4.5, thick: 0.8 }],
  ['chevron', 'Chevron', 'Géométrie', { size: 5, thick: 0.8 }],
  ['barre', 'Barrette', 'Géométrie', { size: 7, thick: 0.9 }],
];
export const MOTIFS = LIB.map(([id, label, family]) => [id, label, family]);
export const MOTIF_DEFAULTS = Object.fromEntries(LIB.map(([id, , , d]) => [id, d]));
export const MOTIF_FAMILIES = [...new Set(LIB.map(x => x[2]))];

// ---------- Briques 2D → 3D ----------
// Contour [x, z] posé à plat, épaisseur vers le haut (y de 0 à thick), bords arrondis.
export function flat(pts, thick, bevel = 0.15) {
  const shape = new THREE.Shape(pts.map(([x, z]) => new THREE.Vector2(x, -z)));
  const b = Math.min(bevel, thick * 0.35);
  const g = new THREE.ExtrudeGeometry(shape, { depth: Math.max(0.05, thick - 2 * b), bevelEnabled: b > 0, bevelThickness: b, bevelSize: b, bevelSegments: 2, curveSegments: 8 });
  g.rotateX(-Math.PI / 2); g.translate(0, b, 0);
  return solidify(g);
}
export function deform(g, fn) {
  const p = g.attributes.position, v = new THREE.Vector3();
  for (let i = 0; i < p.count; i++) { v.fromBufferAttribute(p, i); fn(v); p.setXYZ(i, v.x, v.y, v.z); }
  p.needsUpdate = true; g.computeVertexNormals(); return g;
}
const mesh = (g, m) => new THREE.Mesh(g, m);
const ellipse = (cx, cz, a, b, rot = 0, n = 40) => Array.from({ length: n }, (_, i) => {
  const t = i / n * 2 * Math.PI, x = Math.cos(t) * a, z = Math.sin(t) * b;
  return [cx + x * Math.cos(rot) - z * Math.sin(rot), cz + x * Math.sin(rot) + z * Math.cos(rot)];
});
const rotPts = (pts, a, dx = 0, dz = 0) => pts.map(([x, z]) => [dx + x * Math.cos(a) - z * Math.sin(a), dz + x * Math.sin(a) + z * Math.cos(a)]);
const scalePts = (pts, k, kz = k) => pts.map(([x, z]) => [x * k, z * kz]);
const star = (n = 5, k = 0.45) => Array.from({ length: 2 * n }, (_, i) => { const a = -Math.PI / 2 + i * Math.PI / n, r = i % 2 ? k : 1; return [Math.cos(a) * r, Math.sin(a) * r]; });
const pillow = (g, R, h) => deform(g, v => { const r = Math.hypot(v.x, v.z) / R; if (v.y > 0.05) v.y += h * Math.max(0, 1 - r * r); });
const V = (x, y, z) => new THREE.Vector3(x, y, z);

// ---------- Feuilles ----------
// Contour d'une feuille de la base (0, 0) à la pointe (L, 0). kind : forme du limbe.
function leafPts(L, W, kind = 'pointue') {
  const N = 40, up = [], dn = [];
  for (let i = 1; i < N; i++) {
    const t = i / N;
    let w = W / 2 * Math.sin(Math.PI * t) ** 0.85 * (1 - 0.25 * t);
    if (kind === 'ronde') w = W / 2 * Math.sin(Math.PI * t) ** 0.55 * (1 - 0.15 * t);
    if (kind === 'coeur') w = W / 2 * Math.sin(Math.PI * t ** 0.62) ** 0.7;
    if (kind === 'dentelee') w *= 1 + 0.12 * (1 - Math.abs(((t * 14) % 1) * 2 - 1));
    if (kind === 'chene') w *= 0.72 + 0.28 * Math.abs(Math.sin(t * Math.PI * 4.5));
    up.push([t * L, w]); dn.push([t * L, -w]);
  }
  return [[0, 0], ...up, [L, 0], ...dn.reverse()];
}
// Feuille en volume : limbe creusé, pointe cambrée, nervure centrale. Base en (0, 0), vers +x.
function leaf(L, W, thick, m, { curl = 0.25, kind = 'pointue', vein = true } = {}) {
  const yAt = (x, z) => curl * (x / L) ** 2 * L * 0.22 + 0.16 * W * (z / (W / 2)) ** 2;
  const g = deform(flat(leafPts(L, W, kind), thick), v => { v.y += yAt(v.x, v.z); });
  const out = [mesh(g, m)];
  if (vein) { const pts = []; for (let i = 0; i <= 8; i++) { const x = (0.06 + 0.8 * i / 8) * L; pts.push(V(x, thick + yAt(x, 0) - 0.04, 0)); } out.push(tube(pts, Math.max(0.09, thick * 0.16), m)); }
  return out;
}
const turnY = (objs, a, dx = 0, dz = 0, dy = 0) => objs.map(o => { o.geometry.rotateY(-a); o.geometry.translate(dx, dy, dz); return o; });

// ---------- Pétales et fleurs ----------
// Pétale de la base (0, 0) vers +x. shape : rond, pointu, echancre (cerisier), onde (coquelicot).
function petalPts(P, W, shape = 'rond') {
  if (shape === 'pointu') return leafPts(P, W);
  const N = 40, out = [];
  for (let i = 0; i < N; i++) {
    const a = i / N * 2 * Math.PI; let r = 1;
    if (shape === 'echancre') r = 1 - 0.28 * Math.exp(-((a / 0.28) ** 2)) - 0.28 * Math.exp(-(((a - 2 * Math.PI) / 0.28) ** 2));
    if (shape === 'onde') r = 1 + 0.06 * Math.sin(9 * a);
    out.push([P / 2 + Math.cos(a) * P * 0.55 * r, Math.sin(a) * W / 2 * r]);
  }
  return out;
}
// Un rang de n pétales, inclinés de tilt° vers le haut, recourbés (curl) ou creusés.
function petalRing(m, { n, P, W, shape = 'rond', tilt = 15, phase = 0, lift = 0, thick = 0.5, curl = 0 }) {
  const out = [];
  for (let k = 0; k < n; k++) {
    const g = flat(petalPts(P, W, shape), thick, 0.12);
    deform(g, v => { v.y += 0.12 * W * (v.z / (W / 2)) ** 2 - curl * Math.max(0, v.x / P - 0.55) ** 2 * P; });
    g.rotateZ(tilt * Math.PI / 180); g.rotateY(phase + k / n * 2 * Math.PI); g.translate(0, lift, 0);
    out.push(mesh(g, m));
  }
  return out;
}
const disc = (r, h, m, y = 0) => mesh(new THREE.CylinderGeometry(r, r, h, 32).translate(0, y + h / 2, 0), m);
const dome = (r, ky, m, y = 0) => mesh(new THREE.SphereGeometry(r, 24, 16).scale(1, ky, 1).translate(0, y, 0), m);

/**
 * Pièces d'un motif en coordonnées locales : [{ obj, kind, name, stone? }].
 * E : { type, size, thick, petals, stoneD, gem, cut }.
 */
export function motifParts(E, mats) {
  const D = { ...(MOTIF_DEFAULTS[E.type] || {}), ...E }, m = mats.metal, s = D.size, t = D.thick ?? 0.7, out = [];
  const label = (LIB.find(x => x[0] === D.type) || [0, 'Motif'])[1];
  const metal = (obj, name = label) => { (Array.isArray(obj) ? obj : [obj]).forEach(o => out.push({ obj: o, kind: 'metal', name })); };
  // pierre dans une petite collerette (serti clos) ; pos : centre de la pierre au rondiste
  const setStone = (d, pos, gemId = D.gem || 'diamant', cutId = D.cut || 'rond') => {
    const cut = cutById(cutId), geo = gemGeometry(cut, d), { crown, pav } = geo.userData, pearl = cut.style === 'pearl';
    const yG = pos.y + (pearl ? d * 0.42 : pav * 0.55), st = mats.stone(geo, gemById(gemId), d); st.position.set(pos.x, yG, pos.z);
    out.push({ obj: st, kind: 'gem', name: label + ' · pierre', stone: d });
    const ring = byAngle(cut.outline(), 48).map(([x, z]) => V(pos.x + x * d / 2 * (pearl ? 0.62 : 1), 0, pos.z + z * d / 2 * cut.ratio * (pearl ? 0.62 : 1)));
    metal(wall(ring, 0.35, pos.y - 0.1, pearl ? pos.y + 0.35 : yG + crown * 0.3, m, 0, 1, pearl ? 0 : 0.25), label + ' · serti');
  };
  // pierre seule à la position (x, z), rondiste à la hauteur yG
  const gemAt = (d, x, yG, z, cutId = D.cut || 'rond', gemId = D.gem || 'diamant') => {
    const cut = cutById(cutId), geo = gemGeometry(cut, d), st = mats.stone(geo, gemById(gemId), d); st.position.set(x, yG, z);
    out.push({ obj: st, kind: 'gem', name: label + ' · pierre', stone: d }); return { cut, ...geo.userData };
  };
  const center = (kind, R, y) => {
    if (kind === 'pierre' && D.stoneD > 0) { metal(disc(Math.max(R, D.stoneD / 2 + 0.35), y + 0.3, m), label + ' · cœur'); setStone(D.stoneD, V(0, y + 0.3, 0)); }
    else if (kind === 'pistils') {
      metal(disc(R, y + 0.25, m), label + ' · cœur');
      for (let k = 0; k < 7; k++) { const a = k / 7 * 2 * Math.PI, tip = V(Math.cos(a) * R * 1.3, y + 0.9, Math.sin(a) * R * 1.3); metal([tube([V(0, y + 0.1, 0), tip.clone().multiplyScalar(0.5).setY(y + 0.6), tip], 0.08, m), ball(tip, 0.18, m)], label + ' · pistil'); }
    } else if (kind === 'granules') {
      metal(disc(R, y + 0.2, m), label + ' · cœur'); metal(dome(R * 0.95, 0.65, m, y + 0.2), label + ' · cœur');
      for (let k = 0; k < 10; k++) { const a = k / 10 * 2 * Math.PI; metal(ball(V(Math.cos(a) * R * 0.95, y + 0.25, Math.sin(a) * R * 0.95), Math.max(0.16, R * 0.18), m), label + ' · grain'); }
    } else { metal(disc(R, y + 0.25, m), label + ' · cœur'); metal(ball(V(0, y + 0.25, 0), R * 0.85, m), label + ' · bouton'); }
  };
  switch (D.type) {
    // ---------------- Feuillages ----------------
    case 'feuille': case 'feuille-ronde': case 'saule': case 'feuille-dentelee': case 'chene': case 'tilleul': {
      const kind = { feuille: 'pointue', 'feuille-ronde': 'ronde', saule: 'pointue', 'feuille-dentelee': 'dentelee', chene: 'chene', tilleul: 'coeur' }[D.type];
      const W = s * { feuille: 0.45, 'feuille-ronde': 0.7, saule: 0.18, 'feuille-dentelee': 0.48, chene: 0.55, tilleul: 0.75 }[D.type];
      metal(turnY(leaf(s, W, t, m, { curl: 0.3, kind }), 0, -s / 2));
      break;
    }
    case 'lierre': case 'vigne': {
      const lobes = D.type === 'lierre' ? [[0, 1], [0.95, 0.72], [-0.95, 0.72]] : [[0, 1], [0.75, 0.85], [-0.75, 0.85], [1.55, 0.6], [-1.55, 0.6]];
      const L = s * 0.62, x0 = -s * 0.35;
      for (const [a, k] of lobes) metal(turnY(leaf(L * k, L * k * (D.type === 'vigne' ? 0.62 : 0.5), t, m, { curl: 0.15, kind: D.type === 'vigne' ? 'dentelee' : 'pointue' }), a, x0));
      metal(disc(L * 0.22, t, m).translateX(x0), label + ' · base');
      break;
    }
    case 'ginkgo': {
      // éventail large et échancré au milieu, bord ondulé, pétiole à la pointe
      const R = s * 0.72, pts = [[0, 0]];
      for (let i = 0; i <= 48; i++) { const a = -1.2 + 2.4 * i / 48, notch = 1 - 0.3 * Math.exp(-((a / 0.07) ** 2)), wave = 1 + 0.03 * Math.sin(a * 34); pts.push([Math.cos(a) * R * notch * wave, Math.sin(a) * R * notch * wave]); }
      const g = deform(flat(pts, t, 0.15), v => { const r = Math.hypot(v.x, v.z) / R; v.y += 0.12 * R * r * r; });
      g.translate(-R * 0.5, 0, 0); metal(mesh(g, m));
      for (const a of [-0.8, -0.4, 0.4, 0.8]) metal(tube([V(-R * 0.45, t * 0.9, 0), V(-R * 0.5 + Math.cos(a) * R * 0.85, t * 0.9 + 0.1 * R * 0.7, Math.sin(a) * R * 0.85)], 0.07, m), label + ' · nervure');
      metal(tube([V(-R * 0.48, t * 0.6, 0), V(-R * 0.85, t * 0.5, 0)], t * 0.35, m), label + ' · tige');
      break;
    }
    case 'trefle': case 'quatre-feuilles': {
      const n = D.type === 'trefle' ? 3 : 4, r = s * (n === 3 ? 0.3 : 0.27), heart = cutById('coeur').outline();
      for (let k = 0; k < n; k++) {
        const a = k / n * 2 * Math.PI + (n === 3 ? Math.PI / 2 : Math.PI / 4);
        // un lobe en cœur dont la pointe est au centre du trèfle
        const pts = heart.map(([x, z]) => [x * r, (z - 0.82) * r]).map(([x, z]) => [-z, x]);
        metal(mesh(pillow(flat(rotPts(pts, a), t, 0.22), s / 2, t * 0.3), m), label + ' · feuille');
      }
      metal(dome(r * 0.35, 0.6, m, t * 0.5), label + ' · cœur');
      if (n === 3) metal(tube([V(0, t * 0.4, 0), V(0, t * 0.4, s * 0.25), V(-s * 0.05, t * 0.4, s * 0.48)], t * 0.25, m), label + ' · tige');
      break;
    }
    case 'fougere': case 'branche': case 'laurier': case 'olivier': {
      const stem = [], N = 12, r = t * 0.5, wavy = D.type === 'branche' ? 0.45 : D.type === 'fougere' ? 0.25 : 0;
      for (let i = 0; i <= N; i++) { const u = i / N; stem.push(V((u - 0.5) * s, r - 0.05, wavy * Math.sin(u * Math.PI * 1.6))); }
      metal(tube(stem, r, m), label + ' · tige');
      const at = u => stem[Math.round(u * N)];
      let spots, Lk, Wk, ang;
      if (D.type === 'fougere') { spots = Array.from({ length: 9 }, (_, i) => 0.06 + i * 0.1).flatMap(u => [[u, 1], [u, -1]]); Lk = u => 0.28 * (1 - u * 0.75); Wk = 0.3; ang = 1.1; }
      else if (D.type === 'branche') { spots = [[0.22, 1], [0.42, -1], [0.62, 1], [0.8, -1]]; Lk = () => 0.34; Wk = 0.48; ang = 0.9; }
      else { spots = [0.12, 0.32, 0.52, 0.72].flatMap(u => [[u, 1], [u, -1]]); Lk = () => D.type === 'olivier' ? 0.32 : 0.3; Wk = D.type === 'olivier' ? 0.24 : 0.38; ang = 0.75; }
      for (const [u, side] of spots) { const p = at(u), L = s * Lk(u); metal(turnY(leaf(L, L * Wk, t * 0.8, m, { curl: 0.15, vein: D.type !== 'fougere' }), side * ang, p.x, p.z), label + ' · feuille'); }
      if (D.type !== 'fougere') metal(turnY(leaf(s * 0.3, s * 0.11, t * 0.8, m, { curl: 0.15 }), 0, stem[N].x - 0.2, stem[N].z), label + ' · feuille');
      if (D.type === 'olivier') for (const [u, side] of [[0.25, 1], [0.6, -1]]) { const p = at(u); metal(mesh(new THREE.SphereGeometry(s * 0.07, 20, 14).scale(1.4, 1, 1).translate(p.x, s * 0.06, p.z + side * s * 0.14), m), label + ' · olive'); }
      break;
    }
    case 'epi': {
      const r = t * 0.45; metal(tube([V(-s / 2, r - 0.05, 0), V(s / 2, r - 0.05, 0)], r, m), label + ' · tige');
      for (let i = 0; i < 7; i++) for (const side of [1, -1]) {
        const x = -s * 0.25 + i * s * 0.1, g = new THREE.SphereGeometry(s * 0.065, 18, 12).scale(1.9, 0.9, 1);
        g.rotateY(side * 0.55); g.translate(x + s * 0.04, s * 0.04, side * s * 0.045); metal(mesh(g, m), label + ' · grain');   // chaque grain mord dans la tige
      }
      metal(mesh(new THREE.SphereGeometry(s * 0.06, 18, 12).scale(2, 0.9, 1).translate(s * 0.47, s * 0.05, 0), m), label + ' · grain');
      break;
    }
    case 'baies': {
      metal(turnY(leaf(s * 0.45, s * 0.2, t * 0.8, m, { curl: 0.15 }), 0.5, -s * 0.05), label + ' · feuille');
      metal(turnY(leaf(s * 0.4, s * 0.18, t * 0.8, m, { curl: 0.15 }), -2.4, -s * 0.05), label + ' · feuille');
      const R = s * 0.1;
      for (const [x, z] of [[0, 0], [R * 1.9, 0.4 * R], [R * 0.6, R * 1.8], [-R * 1.3, R * 1.2], [R * 1.4, -R * 1.5], [-R * 0.5, -R * 1.7]]) metal(ball(V(x - s * 0.05, R * 0.75, z), R, m), label + ' · baie');
      break;
    }
    // ---------------- Fleurs ----------------
    case 'fleur': { const P = s / 2, n = D.petals || 5; metal(petalRing(m, { n, P, W: P * (n <= 5 ? 0.85 : 0.62), tilt: 16, thick: t }), label + ' · pétale'); center('pierre', 0.6, t); break; }
    case 'marguerite': { const P = s / 2; metal(petalRing(m, { n: D.petals || 12, P, W: P * 0.3, tilt: 8, thick: t }), label + ' · pétale'); center('granules', P * 0.32, t * 0.4); break; }
    case 'rose': {
      const P = s / 2;
      metal(petalRing(m, { n: 5, P, W: P * 0.9, tilt: 22, thick: t }), label + ' · pétale');
      metal(petalRing(m, { n: 5, P: P * 0.68, W: P * 0.75, tilt: 42, phase: Math.PI / 5, lift: 0.25, thick: t }), label + ' · pétale');
      metal(petalRing(m, { n: 4, P: P * 0.42, W: P * 0.55, tilt: 62, phase: 0.3, lift: 0.45, thick: t }), label + ' · pétale');
      metal(disc(P * 0.3, 0.6, m), label + ' · cœur'); metal(ball(V(0, 0.8, 0), P * 0.2, m), label + ' · bouton');
      break;
    }
    case 'myosotis': { const P = s / 2; metal(petalRing(m, { n: D.petals || 5, P, W: P * 0.95, tilt: 6, thick: t }), label + ' · pétale'); center('bouton', P * 0.28, t * 0.6); break; }
    case 'cerisier': { const P = s / 2; metal(petalRing(m, { n: D.petals || 5, P, W: P * 0.85, shape: 'echancre', tilt: 14, thick: t }), label + ' · pétale'); center('pistils', P * 0.22, t * 0.6); break; }
    case 'lotus': {
      const P = s / 2;
      metal(petalRing(m, { n: 8, P, W: P * 0.42, shape: 'pointu', tilt: 12, thick: t }), label + ' · pétale');
      metal(petalRing(m, { n: 8, P: P * 0.8, W: P * 0.38, shape: 'pointu', tilt: 38, phase: Math.PI / 8, lift: 0.2, thick: t }), label + ' · pétale');
      metal(petalRing(m, { n: 6, P: P * 0.55, W: P * 0.34, shape: 'pointu', tilt: 62, lift: 0.4, thick: t }), label + ' · pétale');
      center('granules', P * 0.22, 0.5);
      break;
    }
    case 'lys': {
      const P = s / 2, n = D.petals || 6;
      metal(petalRing(m, { n, P, W: P * 0.34, shape: 'pointu', tilt: 32, thick: t, curl: 0.35 }), label + ' · pétale');
      metal(disc(P * 0.18, t + 0.2, m), label + ' · cœur');
      for (let k = 0; k < n; k++) { const a = (k + 0.5) / n * 2 * Math.PI, tip = V(Math.cos(a) * P * 0.55, P * 0.75, Math.sin(a) * P * 0.55); metal([tube([V(0, t, 0), tip.clone().multiplyScalar(0.45).setY(P * 0.45), tip], 0.08, m), mesh(new THREE.SphereGeometry(0.22, 14, 10).scale(1.8, 0.7, 0.7).translate(tip.x, tip.y, tip.z), m)], label + ' · étamine'); }
      break;
    }
    case 'tulipe': {
      const P = s * 0.62;
      metal(petalRing(m, { n: 3, P, W: P * 0.62, tilt: 68, thick: t }), label + ' · pétale');
      metal(petalRing(m, { n: 3, P: P * 0.95, W: P * 0.6, tilt: 74, phase: Math.PI / 3, thick: t }), label + ' · pétale');
      metal(disc(P * 0.3, t + 0.2, m), label + ' · base');
      break;
    }
    case 'coquelicot': { const P = s / 2; metal(petalRing(m, { n: D.petals || 4, P, W: P * 1.15, shape: 'onde', tilt: 18, thick: t }), label + ' · pétale'); center('pistils', P * 0.26, t * 0.6); break; }
    case 'camelia': {
      const P = s / 2;
      metal(petalRing(m, { n: 7, P, W: P * 0.85, tilt: 8, thick: t }), label + ' · pétale');
      metal(petalRing(m, { n: 6, P: P * 0.72, W: P * 0.75, tilt: 28, phase: 0.4, lift: 0.2, thick: t }), label + ' · pétale');
      metal(petalRing(m, { n: 5, P: P * 0.45, W: P * 0.6, tilt: 52, phase: 0.9, lift: 0.4, thick: t }), label + ' · pétale');
      metal(dome(P * 0.18, 0.8, m, 0.6), label + ' · cœur');
      break;
    }
    case 'pivoine': {
      const P = s / 2;
      [[9, 1, 0.8, 6, 0], [8, 0.82, 0.72, 24, 0.2], [7, 0.64, 0.66, 42, 0.38], [6, 0.46, 0.6, 58, 0.55], [5, 0.3, 0.55, 70, 0.7]].forEach(([n, k, w, tilt, lift], i) =>
        metal(petalRing(m, { n, P: P * k, W: P * w, shape: 'onde', tilt, lift, phase: i * 0.37, thick: t }), label + ' · pétale'));
      metal(dome(P * 0.28, 1.6, m, 0.2), label + ' · cœur');   // cœur plein : soude les cinq rangs de pétales entre eux
      break;
    }
    case 'jasmin': { const P = s / 2; metal(petalRing(m, { n: D.petals || 5, P, W: P * 0.42, shape: 'pointu', tilt: 6, thick: t }), label + ' · pétale'); center('pierre', 0.5, t); break; }
    case 'tournesol': {
      const P = s / 2, n = D.petals || 16;
      metal(petalRing(m, { n, P, W: P * 0.24, shape: 'pointu', tilt: 6, thick: t }), label + ' · pétale');
      metal(petalRing(m, { n, P: P * 0.8, W: P * 0.22, shape: 'pointu', tilt: 14, phase: Math.PI / n, lift: 0.15, thick: t }), label + ' · pétale');
      center('granules', P * 0.42, t * 0.5);
      break;
    }
    case 'hortensia': {
      const R = s / 2;
      metal(dome(R * 0.7, 0.45, m, 0), label + ' · cœur');
      [[0, 0, 0.55], ...Array.from({ length: 6 }, (_, k) => { const a = k / 6 * 2 * Math.PI; return [Math.cos(a) * R * 0.58, Math.sin(a) * R * 0.58, 0.2]; })].forEach(([x, z, y]) => {
        const f = petalRing(m, { n: 4, P: R * 0.42, W: R * 0.36, tilt: 10, phase: x + z, thick: t }); f.forEach(o => o.geometry.translate(x, y, z));
        metal(f, label + ' · fleurette'); metal(ball(V(x, y + t, z), 0.18, m), label + ' · grain');
      });
      break;
    }
    case 'fleur-pavee': {
      const P = s / 2, n = D.petals || 5;
      metal(petalRing(m, { n, P, W: P * 0.85, tilt: 10, thick: t }), label + ' · pétale');
      center('pierre', 0.6, t);
      const d = Math.min(1.3, P * 0.32), lean = Math.sin(10 * Math.PI / 180);
      for (let k = 0; k < n; k++) { const a = k / n * 2 * Math.PI, rr = P * 0.62; setStone(d, V(Math.cos(a) * rr, t * 0.75 + rr * lean, -Math.sin(a) * rr), D.accentGem || 'diamant', 'rond'); }
      break;
    }
    case 'fleur-de-lys': {
      // silhouette héraldique d'un seul contour (demi-contour droit [z, x], x vers la pointe), bombée, avec sa bague en relief
      const h = s, half = [[0, 1], [0.1, 0.8], [0.15, 0.55], [0.12, 0.3], [0.1, 0.13], [0.22, 0.2], [0.38, 0.36], [0.55, 0.42], [0.68, 0.34], [0.72, 0.18], [0.66, 0.04],
        [0.56, -0.02], [0.5, 0.08], [0.4, 0.12], [0.26, 0.04], [0.26, -0.03], [0.26, -0.14], [0.14, -0.14], [0.2, -0.3], [0.3, -0.44], [0.22, -0.5], [0.08, -0.33], [0, -0.37]];
      const pts = [...half, ...half.slice(1, -1).reverse().map(([z, x]) => [-z, x])].map(([z, x]) => [(x - 0.25) * h * 0.95, z * h * 0.95]);
      const smooth = new THREE.SplineCurve([...pts, pts[0]].map(([x, z]) => new THREE.Vector2(x, z))).getSpacedPoints(160).slice(0, -1).map(p => [p.x, p.y]);   // contour lissé
      metal(mesh(pillow(flat(smooth, t, 0.2), h / 2, t * 0.45), m), label);
      metal(mesh(new THREE.CapsuleGeometry(t * 0.45, h * 0.42, 6, 12).rotateX(Math.PI / 2).translate(-0.33 * h * 0.95, t * 0.95, 0), m), label + ' · bague');
      break;
    }
    // ---------------- Animaux ----------------
    case 'papillon': {
      const S = s / 2;
      for (const side of [1, -1]) {
        const up = flat(ellipse(S * 0.15, side * S * 0.5, S * 0.55, S * 0.36, side * 0.45), t, 0.15), lo = flat(ellipse(-S * 0.3, side * S * 0.38, S * 0.36, S * 0.26, -side * 0.6), t, 0.15);
        for (const g of [up, lo]) { deform(g, v => { v.y += Math.abs(v.z) * 0.16; }); metal(mesh(g, m), label + ' · aile'); }
      }
      metal(mesh(new THREE.CapsuleGeometry(S * 0.1, S * 0.9, 8, 16).rotateZ(Math.PI / 2).translate(0, t * 0.9, 0), m), label + ' · corps');
      metal(ball(V(S * 0.62, t * 0.9, 0), S * 0.12, m), label + ' · tête');
      for (const side of [1, -1]) { const tip = V(S * 1.15, t + S * 0.18, side * S * 0.35); metal([tube([V(S * 0.65, t, side * 0.05), V(S * 0.9, t + S * 0.15, side * S * 0.12), tip], 0.07, m), ball(tip, 0.16, m)], label + ' · antenne'); }
      break;
    }
    case 'libellule': {
      const S = s / 2;
      for (const [a, len] of [[1.25, 0.95], [-1.25, 0.95], [1.85, 0.85], [-1.85, 0.85]]) {
        const g = flat(ellipse(S * len * 0.5, 0, S * len * 0.5, S * 0.12), t, 0.1); g.rotateY(-a); g.translate(S * 0.25, t * 0.3, 0); metal(mesh(g, m), label + ' · aile');
      }
      for (let i = 0; i < 11; i++) metal(ball(V(S * 0.15 - i * S * 0.105, t * 0.8, 0), S * (0.085 - i * 0.0025), m), label + ' · corps');   // perles jointives jusqu'au bout de la queue
      metal(mesh(new THREE.SphereGeometry(S * 0.14, 20, 14).scale(1.3, 1, 1).translate(S * 0.33, t * 0.9, 0), m), label + ' · thorax');
      metal(ball(V(S * 0.52, t * 0.95, 0), S * 0.12, m), label + ' · tête');
      break;
    }
    case 'abeille': {
      const S = s / 2;
      metal(mesh(new THREE.SphereGeometry(S * 0.42, 24, 16).scale(1.45, 0.85, 0.95).translate(-S * 0.15, S * 0.32, 0), m), label + ' · corps');
      for (const x of [-0.42, -0.15, 0.12]) metal(mesh(new THREE.TorusGeometry(S * 0.36 * (1 - Math.abs(x + 0.15) * 0.9), 0.1, 10, 32).scale(1, 0.85, 0.95).rotateY(Math.PI / 2).translate(x * S, S * 0.32, 0), m), label + ' · rayure');
      metal(ball(V(S * 0.55, S * 0.32, 0), S * 0.24, m), label + ' · tête');
      for (const side of [1, -1]) { const g = flat(ellipse(-S * 0.05, side * S * 0.42, S * 0.3, S * 0.16, side * 0.6), t, 0.1); g.translate(0, S * 0.55, 0); metal(mesh(g, m), label + ' · aile'); }
      break;
    }
    case 'coccinelle': {
      const S = s / 2;
      metal(dome(S * 0.8, 0.6, m, 0), label + ' · élytres');
      metal(mesh(new THREE.SphereGeometry(S * 0.38, 20, 14).scale(1, 0.6, 1).translate(S * 0.78, 0, 0), m), label + ' · tête');
      const groove = []; for (let i = 0; i <= 24; i++) { const x = (-0.78 + 1.5 * i / 24) * S; groove.push(V(x, 0.6 * Math.sqrt(Math.max(0, (S * 0.8) ** 2 - x * x)) + 0.02, 0)); }
      metal(tube(groove, 0.07, m), label + ' · sillon');      // fil fermé (un demi-tore ouvert ne serait pas étanche)
      for (const [x, z] of [[0.1, 0.38], [0.1, -0.38], [-0.35, 0.3], [-0.35, -0.3]]) metal(ball(V(x * S, S * 0.42, z * S), S * 0.12, m), label + ' · point');
      break;
    }
    case 'serpent': {                                    // corps ondulant qui s'affine vers la queue, tête en losange doux, deux yeux (22/12/2026)
      const r = t * 0.55, pts = [], N = 72, M = 14;
      for (let i = 0; i <= N; i++) { const u = i / N; pts.push(V((u - 0.5) * s, r * 0.8, 0.085 * s * Math.sin(u * Math.PI * 4) * smooth(u / 0.12) * smooth((1 - u) / 0.12))); }
      const pos = [], idx = [], rad = u => r * (0.3 + 0.7 * smooth(u / 0.55)) * (1 - 0.22 * smooth((u - 0.86) / 0.14));
      for (let i = 0; i <= N; i++) {
        const T = pts[Math.min(N, i + 1)].clone().sub(pts[Math.max(0, i - 1)]).normalize(), B = V(-T.z, 0, T.x), q = rad(i / N);
        for (let j = 0; j < M; j++) { const a = j / M * 2 * Math.PI, y = Math.sin(a) * q; pos.push(pts[i].x + B.x * Math.cos(a) * q, pts[i].y - r + q + y, pts[i].z + B.z * Math.cos(a) * q); }
      }
      for (let i = 0; i < N; i++) for (let j = 0; j < M; j++) { const a = i * M + j, b = a + M, c = (i + 1) * M + (j + 1) % M, d = i * M + (j + 1) % M; idx.push(a, c, d, a, b, c); }
      for (const [row, flip] of [[0, true], [N, false]]) { const k = pos.length / 3; let x = 0, y = 0, z = 0; for (let j = 0; j < M; j++) { x += pos[(row * M + j) * 3]; y += pos[(row * M + j) * 3 + 1]; z += pos[(row * M + j) * 3 + 2]; } pos.push(x / M, y / M, z / M); for (let j = 0; j < M; j++) { const a = row * M + j, b = row * M + (j + 1) % M; flip ? idx.push(k, a, b) : idx.push(k, b, a); } }
      const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3)); g.setIndex(idx); g.computeVertexNormals();
      metal(mesh(g, m), label + ' · corps');
      const hx = s / 2 + r * 0.7, hd = new THREE.SphereGeometry(1, 28, 18), hp = hd.attributes.position;
      for (let i = 0; i < hp.count; i++) { const x = hp.getX(i), w = x > 0 ? 1 - 0.45 * x * x : 1 - 0.3 * x * x; hp.setXYZ(i, hx + x * r * 2.1, r * 0.95 + hp.getY(i) * r * 0.95, hp.getZ(i) * w * r * 1.5); }
      hd.computeVertexNormals(); metal(mesh(hd, m), label + ' · tête');
      for (const z of [-1, 1]) metal(ball(V(hx + r * 0.5, r * 1.55, z * r * 0.85), r * 0.3, m), label + ' · œil');
      break;
    }
    // ---------------- Ornements ----------------
    case 'volute': {
      const R = s / 2, r = t / 2, pts = [], turns = 1.75;
      for (let i = 0; i <= 90; i++) { const u = i / 90, a = u * turns * 2 * Math.PI, rr = R * (1 - 0.8 * u); pts.push(V(Math.cos(a) * rr, r - 0.1, Math.sin(a) * rr)); }
      metal(tube(pts, r, m)); break;
    }
    case 'arabesque': {
      const R = s * 0.27, r = t / 2, pts = [];
      for (let i = 0; i <= 60; i++) { const u = i / 60, a = u * 1.6 * 2 * Math.PI, rr = R * (0.2 + 0.8 * u); pts.push(V(-R - Math.cos(a) * rr + R, r - 0.1, Math.sin(a) * rr)); }
      const half = pts.map(p => p.clone().add(V(-R * 0.98, 0, 0)));
      const other = half.map(p => V(-p.x, p.y, -p.z)).reverse();
      metal(tube([...half, ...other.slice(1)], r, m)); break;
    }
    case 'noeud': {
      const S = s / 2, r = t / 2;
      for (const side of [1, -1]) {
        const loop = []; for (let i = 0; i <= 30; i++) { const a = i / 30 * 2 * Math.PI; loop.push(V(side * (S * 0.5 - Math.cos(a) * S * 0.48), r - 0.1, Math.sin(a) * S * 0.3)); }
        metal(tube(loop, r, m), label + ' · boucle');
        metal(tube([V(0, r - 0.1, 0), V(side * S * 0.3, r - 0.1, S * 0.5), V(side * S * 0.42, r - 0.1, S * 0.9)], r, m), label + ' · pan');
      }
      metal(ball(V(0, r, 0), r * 2, m), label + ' · nœud'); break;
    }
    case 'coeur': metal(mesh(pillow(flat(scalePts(cutById('coeur').outline(), s / 2), t, 0.25), s / 2, t * 0.35), m)); break;
    case 'goutte': metal(mesh(pillow(flat(scalePts(cutById('poire').outline(), s / 2 * 0.66, s / 2), t, 0.25), s / 2, t * 0.35), m)); break;
    case 'etoile': metal(mesh(pillow(flat(scalePts(star(), s / 2), t, 0.2), s / 2, t * 0.4), m)); break;
    case 'coeur-ajoure': case 'etoile-ajouree': {
      const src = D.type === 'coeur-ajoure' ? byAngle(cutById('coeur').outline(), 64) : star();
      const pts = scalePts(src, s / 2 - t / 2).map(([x, z]) => V(x, t / 2 - 0.1, z));
      metal(tube(pts, t / 2, m, true)); break;
    }
    case 'lune': {
      // croissant : grand disque moins un disque décalé (r = 0,8 R à 0,45 R du centre), contours raccordés aux intersections
      const R = s / 2, c = 0.45 * R, r = 0.8 * R, xi = (R * R - r * r + c * c) / (2 * c), zi = Math.sqrt(R * R - xi * xi);
      const ao = Math.atan2(zi, xi), ai = Math.atan2(zi, xi - c), pts = [];
      for (let i = 0; i <= 40; i++) { const a = ao + (2 * Math.PI - 2 * ao) * i / 40; pts.push([Math.cos(a) * R, Math.sin(a) * R]); }
      for (let i = 1; i < 40; i++) { const a = -ai - (2 * Math.PI - 2 * ai) * i / 40; pts.push([c + Math.cos(a) * r, Math.sin(a) * r]); }
      metal(mesh(pillow(flat(pts, t, 0.2), R, t * 0.3), m)); break;
    }
    case 'soleil': {
      const R = s / 2;
      metal(mesh(pillow(flat(scalePts(star(12, 0.62), R), t * 0.7, 0.12), R, 0.05), m), label + ' · rayons');
      metal(dome(R * 0.45, 0.55, m, t * 0.6), label + ' · disque'); break;
    }
    case 'croix': {
      const a = s / 2, b = s * 0.11;
      metal(mesh(pillow(flat([[-b, -a], [b, -a], [b, -b], [a * 0.75, -b], [a * 0.75, b], [b, b], [b, a], [-b, a], [-b, b], [-a * 0.75, b], [-a * 0.75, -b], [-b, -b]], t, 0.2), a, t * 0.2), m)); break;
    }
    case 'infini': {
      const A = s / 2, pts = [];
      for (let i = 0; i < 80; i++) { const u = i / 80 * 2 * Math.PI, d = 1 + Math.sin(u) ** 2; pts.push(V(A * Math.cos(u) / d, t / 2 - 0.1 + 0.18 * Math.sin(u) * Math.cos(u), A * Math.sin(u) * Math.cos(u) / d)); }
      metal(tube(pts, t / 2, m, true)); break;
    }
    case 'granulation': {
      const r = s / 6;
      for (const [x, z] of [[-2, -1.15], [0, -1.15], [2, -1.15], [-1, 0.58], [1, 0.58], [0, 2.3]]) metal(ball(V(x * r * 0.95, r * 0.8, (z - 0.4) * r * 0.95), r, m), label + ' · grain');
      for (const [x, z] of [[-1, -0.58], [1, -0.58], [0, 1.15]]) metal(ball(V(x * r * 0.95, r * 2.2, (z - 0.4) * r * 0.95), r, m), label + ' · grain');
      metal(ball(V(0, r * 3.5, 0), r, m), label + ' · grain'); break;
    }
    case 'perle': {
      metal(disc(s * 0.18, 0.5, m), label + ' · coupelle');
      setStone(s, V(0, 0.25, 0), D.gem || 'perle-akoya', 'perle'); break;
    }
    case 'torsade': {
      const r = t * 0.42, R = t * 0.4;
      for (const ph of [0, Math.PI]) { const pts = []; for (let i = 0; i <= 80; i++) { const u = i / 80, a = u * 6 * 2 * Math.PI + ph; pts.push(V((u - 0.5) * s, R + r - 0.1 + Math.sin(a) * R, Math.cos(a) * R)); } metal(tube(pts, r, m), label + ' · fil'); }
      break;
    }
    case 'couronne': {
      // bandeau et cinq fleurons perlés, la couronne pointe le long du corps (+x)
      const W = s / 2, H = s * 0.62, pts = [[-H / 2, -W]];
      for (let k = 0; k <= 4; k++) { pts.push([H / 2, -W + k * W / 2]); if (k < 4) pts.push([-H / 2 + H * 0.5, -W + k * W / 2 + W / 4]); }   // 5 pointes, 4 creux
      pts.push([-H / 2, W]);
      metal(mesh(pillow(flat(pts, t, 0.2), Math.max(W, H), t * 0.25), m), label + ' · bandeau');
      for (let k = 0; k <= 4; k++) metal(ball(V(H / 2 + t * 0.2, t * 0.8, -W + k * W / 2), t * 0.62, m), label + ' · perle');
      for (const z of [-W * 0.5, 0, W * 0.5]) metal(ball(V(-H / 2 + H * 0.16, t * 1.05, z), t * 0.38, m), label + ' · perle');
      break;
    }
    case 'grecque': {
      const u = s / 8, pts = [];
      const step = [[0, 0], [0, 2], [2, 2], [2, 1], [1, 1], [1, 0], [3, 0]];
      const corners = []; for (let k = 0; k < 3; k++) for (const [x, z] of step) corners.push(V(-s / 2 + (x + k * 3) * u, t / 2 - 0.1, (z - 1) * u));
      // segments droits soudés aux angles (un tube lissé se recouperait dans les angles droits)
      for (let i = 0; i < corners.length - 1; i++) if (corners[i].distanceTo(corners[i + 1]) > 1e-6) metal(rod(corners[i], corners[i + 1], t / 2, m));
      break;
    }
    case 'eclair': {
      const a = s / 2, pts = [[-a, 0.18 * a], [0.05 * a, 0.3 * a], [-0.05 * a, 0.05 * a], [a, -0.18 * a], [-0.05 * a, -0.3 * a], [0.05 * a, -0.05 * a]];
      metal(mesh(flat(pts, t, 0.15), m)); break;
    }
    // ---------------- Pierres d'ornement ----------------
    case 'pierre-grains': {
      // embase sous la pierre, quatre grains rabattus sur le rondiste
      const d = s, info = gemGeometry(cutById(D.cut || 'rond'), d).userData, g = Math.max(0.5, info.pav * 0.55), L = d * (cutById(D.cut || 'rond').ratio || 1);
      metal(mesh(new THREE.CylinderGeometry(d / 2 + 0.2, d / 2 + 0.2, g - 0.1, 32).scale(1, 1, L / d).translate(0, (g - 0.1) / 2, 0), m), label + ' · embase');
      gemAt(d, 0, g, 0);
      const rg = Math.max(0.18, 0.12 * d);
      for (let k = 0; k < 4; k++) { const a = Math.PI / 4 + k * Math.PI / 2; metal(ball(V(Math.cos(a) * (d / 2 + 0.05), g, Math.sin(a) * (L / 2 + 0.05)), rg, m), label + ' · grain'); }
      break;
    }
    case 'pierre-clos': { const d = s, L = d * (cutById(D.cut || 'rond').ratio || 1); metal(mesh(new THREE.CylinderGeometry(d / 2 + 0.3, d / 2 + 0.3, 0.4, 32).scale(1, 1, L / d).translate(0, 0.2, 0), m), label + ' · embase'); setStone(d, V(0, 0.3, 0)); break; }
    case 'pierre-griffes': {
      const d = s, info = gemGeometry(cutById(D.cut || 'rond'), d).userData, g = info.pav + 0.45, L = d * (cutById(D.cut || 'rond').ratio || 1), r = Math.max(0.2, 0.09 * d);
      metal(disc(d * 0.32, Math.max(0.3, g - info.pav), m), label + ' · pied');
      gemAt(d, 0, g, 0);
      for (let k = 0; k < 4; k++) { const a = Math.PI / 4 + k * Math.PI / 2, c = Math.cos(a), sn = Math.sin(a); metal(rod(V(c * d * 0.28, 0.15, sn * d * 0.28), V(c * (d / 2 + 0.05), g + 0.22, sn * (L / 2 + 0.05)), r, m), label + ' · griffe'); }
      break;
    }
    case 'pierre-etoile': {
      // pierre affleurante dans une plaque, six rayons gravés autour
      const d = s, info = gemGeometry(cutById(D.cut || 'rond'), d).userData, top = Math.max(0.6, info.pav * 0.75), R = Math.max(info.w, info.L) / 2 + 0.55;   // une poire ou une marquise plus longue que large reste dans la plaque
      // plaque ouverte au-dessus du rondiste (19/12/2026) : pleine, elle recouvrait la couronne et le siège devenait une
      // bulle fermée dans le fichier de fonte ; l'ouverture suit le contour de la pierre, le rabattu tient le rondiste
      const yg = top - info.crown - 0.02, ol = info.poly;
      metal(disc(R, yg, m), label + ' · plaque');
      const ring = new THREE.Shape(Array.from({ length: 48 }, (_, i) => new THREE.Vector2(Math.cos(i / 48 * 2 * Math.PI) * R, Math.sin(i / 48 * 2 * Math.PI) * R)));
      const hole = (ol && ol.length > 2 ? ol : Array.from({ length: 32 }, (_, i) => [Math.cos(i / 32 * 2 * Math.PI), Math.sin(i / 32 * 2 * Math.PI)])).map(([x, z]) => new THREE.Vector2(x * (info.w / 2 + 0.02), -z * (info.L / 2 + 0.02)));
      ring.holes.push(new THREE.Path(hole));
      const up = new THREE.ExtrudeGeometry(ring, { depth: top - yg + 0.01, bevelEnabled: false, curveSegments: 1 }); up.rotateX(-Math.PI / 2); up.translate(0, yg - 0.01, 0);
      metal(mesh(solidify(up), m), label + ' · plaque');
      gemAt(d, 0, yg, 0);
      metal(tube(hole.map(q => V(q.x, top - 0.02, -q.y)), 0.08, m, true), label + ' · rabattu');   // rabattu sur le contour réel de la pierre (poire, marquise…)
      for (let k = 0; k < 6; k++) { const a = k * Math.PI / 3, b = new THREE.BoxGeometry(0.42, 0.1, 0.08); b.rotateY(-a); b.translate(Math.cos(a) * (R - 0.25), top - 0.03, Math.sin(a) * (R - 0.25)); metal(mesh(b, mats.facetMetal || m), label + ' · rayon'); }
      break;
    }
    case 'rang-pierres': {
      // n pierres côte à côte sur un rail, grains partagés entre elles
      const d = s, n = Math.max(1, Math.min(15, Math.round(D.count || 5))), p = d + 0.15, len = (n - 1) * p, info = gemGeometry(cutById(D.cut || 'rond'), d).userData, g = Math.max(0.5, info.pav * 0.55);
      metal(mesh(new THREE.BoxGeometry(len + d + 0.3, g - 0.1, d + 0.3, Math.max(8, n * 6), 1, 2).translate(0, (g - 0.1) / 2, 0), m), label + ' · rail');   // subdivisé : il épouse l'arrondi du corps
      const rg = Math.max(0.16, 0.13 * d);
      for (let i = 0; i < n; i++) gemAt(d, -len / 2 + i * p, g, 0);
      for (let i = 0; i <= n; i++) for (const zz of [-1, 1]) metal(ball(V(-len / 2 - p / 2 + i * p, g, zz * d * 0.38), rg, m), label + ' · grain');
      break;
    }
    case 'pierre-rang-onde': {
      // pierres posées sur un tracé qui ondule le long du doigt, tailles dégradées de la première à la dernière
      const n = Math.max(2, Math.min(25, Math.round(D.count || 9))), d0 = s, d1 = D.sizeEnd || s, amp = D.wave ?? 0.8, waves = D.waves ?? 1;
      const ds = Array.from({ length: n }, (_, i) => d0 + (d1 - d0) * i / (n - 1)), xs = [0];
      for (let i = 1; i < n; i++) xs.push(xs[i - 1] + (ds[i - 1] + ds[i]) / 2 + 0.14);
      const span = xs[n - 1], zAt = x => amp * Math.sin(2 * Math.PI * waves * x / (span || 1)), cut = cutById(D.cut || 'rond');
      const P = xs.map((x, i) => ({ x: x - span / 2, z: zAt(x), d: ds[i], g: Math.max(0.5, gemGeometry(cut, ds[i]).userData.pav * 0.55) }));
      P.forEach(q => {
        metal(mesh(new THREE.CylinderGeometry(q.d / 2 + 0.16, q.d / 2 + 0.16, q.g - 0.1, 28).scale(1, 1, cut.ratio || 1).translate(q.x, (q.g - 0.1) / 2, q.z), m), label + ' · embase');
        gemAt(q.d, q.x, q.g, q.z);
      });
      for (let i = 0; i + 1 < n; i++) {                 // deux grains partagés entre chaque paire de pierres, de part et d'autre du tracé
        const a = P[i], b = P[i + 1], mx = (a.x + b.x) / 2, mz = (a.z + b.z) / 2, dx = b.x - a.x, dz = b.z - a.z, l = Math.hypot(dx, dz) || 1, dd = (a.d + b.d) / 2;
        for (const sg of [-1, 1]) metal(ball(V(mx - dz / l * sg * dd * 0.38, Math.max(a.g, b.g), mz + dx / l * sg * dd * 0.38), Math.max(0.15, 0.13 * dd), m), label + ' · grain');
      }
      break;
    }
    case 'pierre-pave': {
      // pavé couvrant une surface (plateau de chevalière, épaule large) : pierres en quinconce, affleurantes,
      // un grain au centre de chaque triangle de trois pierres voisines
      const d = s, step = d + 0.12, W = D.width || 6, L = D.length || 6, rect = D.shape === 'rectangle', info = gemGeometry(cutById(D.cut || 'rond'), d).userData;
      const inside = (x, z) => rect ? Math.abs(x) <= W / 2 - d / 2 && Math.abs(z) <= L / 2 - d / 2 : (x / Math.max(0.01, W / 2 - d / 2)) ** 2 + (z / Math.max(0.01, L / 2 - d / 2)) ** 2 <= 1.0001;
      const dz = step * Math.sqrt(3) / 2, rows = Math.floor((L - d) / 2 / dz), pts = [];
      for (let r = -rows; r <= rows; r++) { const off = Math.abs(r) % 2 ? step / 2 : 0, cols = Math.ceil(W / step) + 1; for (let c = -cols; c <= cols; c++) { const x = c * step + off, z = r * dz; if (inside(x, z)) pts.push([x, z]); } }
      if (!pts.length) pts.push([0, 0]);
      const yG = 0.3 - info.crown * 0.1;                  // rondiste au ras du métal (le motif est posé 0,3 mm dans le corps), tenu par les grains
      // embase sous tout le pavé (19/12/2026, rapport de Sébastien « le métal se coupe en 20 morceaux une fois les
      // sièges creusés ») : un pavé plus large que le corps n'avait que l'air sous ses pierres du bord, et leurs grains
      // ne tenaient plus à rien une fois les sièges creusés. Plaque assez épaisse pour garder du métal sous les pavillons,
      // découpée finement pour épouser l'arrondi du corps (les trous de dégagement la percent comme il se doit).
      // Grille de carré à ~0,3 mm ; l'ovale vient du carré par la correspondance carré → disque (les bords du carré
      // deviennent l'ellipse), ce qui garde un solide fermé sans couture.
      const tp = Math.max(0.6, info.pav + 0.2), ax = W / 2 + 0.3, az = L / 2 + 0.3;
      const plate = new THREE.BoxGeometry(2, tp, 2, Math.ceil(2 * ax / 0.3), 1, Math.ceil(2 * az / 0.3));
      deform(plate, v => { const u = v.x, w = v.z, k = rect ? [1, 1] : [Math.sqrt(Math.max(0, 1 - w * w / 2)), Math.sqrt(Math.max(0, 1 - u * u / 2))];
        v.set(u * k[0] * ax, v.y + 0.3 - tp / 2, w * k[1] * az); });
      metal(mesh(solidify(plate), m), label + ' · embase');
      pts.forEach(([x, z]) => gemAt(d, x, yG, z));
      const has = (x, z) => pts.some(([a, b]) => Math.abs(a - x) < 1e-6 && Math.abs(b - z) < 1e-6), rg = Math.max(0.14, 0.15 * d);
      for (const [x, z] of pts) for (const [ax, az, bx, bz] of [[step, 0, step / 2, dz], [step / 2, dz, -step / 2, dz]]) {
        if (has(x + ax, z + az) && has(x + bx, z + bz)) metal(ball(V(x + (ax + bx) / 3, 0.3 + rg * 0.3, z + (az + bz) / 3), rg, m), label + ' · grain');
      }
      if (pts.length === 1) for (let k = 0; k < 4; k++) { const a = Math.PI / 4 + k * Math.PI / 2; metal(ball(V(Math.cos(a) * (d / 2 + 0.05), 0.3, Math.sin(a) * (d / 2 + 0.05)), rg, m), label + ' · grain'); }
      break;
    }
    case 'pierre-cluster': {
      // pierre centrale entourée d'une couronne de petites pierres, sur une embase bombée ; grains entre les pierres
      const d0 = s, d1 = D.sizeRing || s * 0.45, n = Math.max(5, Math.min(16, Math.round(D.count || 8))), R = d0 / 2 + d1 / 2 + 0.14, cut = cutById('rond');
      const g0 = Math.max(0.55, gemGeometry(cut, d0).userData.pav * 0.6), g1 = Math.max(0.45, gemGeometry(cut, d1).userData.pav * 0.55);
      metal(mesh(new THREE.CylinderGeometry(R + d1 / 2 + 0.18, R + d1 / 2 + 0.05, g1 - 0.05, 40).translate(0, (g1 - 0.05) / 2, 0), m), label + ' · embase');
      metal(disc(d0 / 2 + 0.1, g0 - 0.1, m), label + ' · cœur');
      gemAt(d0, 0, g0, 0, 'rond');
      // la couronne : autant de pierres que le tour le permet sans se toucher
      const fit = Math.max(5, Math.min(n, Math.floor(2 * Math.PI * R / (d1 + 0.12))));
      for (let k = 0; k < fit; k++) { const a = k / fit * 2 * Math.PI; gemAt(d1, Math.cos(a) * R, g1, Math.sin(a) * R, 'rond'); }
      const rg = Math.max(0.15, 0.13 * d1);
      for (let k = 0; k < fit; k++) { const a = (k + 0.5) / fit * 2 * Math.PI; metal(ball(V(Math.cos(a) * (R + d1 * 0.28), g1, Math.sin(a) * (R + d1 * 0.28)), rg, m), label + ' · grain'); metal(ball(V(Math.cos(a) * (d0 / 2 + 0.08), Math.max(g0, g1), Math.sin(a) * (d0 / 2 + 0.08)), rg, m), label + ' · grain'); }
      break;
    }
    case 'millegrain': {
      // rang de petites billes (perlage) : bordure classique de la joaillerie ancienne
      const r = Math.max(0.12, t / 2), n = Math.max(2, Math.floor(s / (r * 2.3)));
      for (let i = 0; i < n; i++) metal(ball(V(-s / 2 + r + i * (s - 2 * r) / Math.max(1, n - 1), r * 0.7, 0), r, m), label + ' · grain');
      break;
    }
    // ---------------- Géométrie ----------------
    case 'anneau': metal(mesh(new THREE.TorusGeometry(s / 2 - t / 2, t / 2, 16, 64).rotateX(Math.PI / 2).translate(0, t / 2 - 0.1, 0), m)); break;
    case 'losange': metal(mesh(pillow(flat(scalePts([[0, -1], [0.62, 0], [0, 1], [-0.62, 0]], s / 2), t, 0.2), s / 2, 0.1), m)); break;
    case 'hexagone': metal(mesh(pillow(flat(scalePts(Array.from({ length: 6 }, (_, i) => [Math.cos(i * Math.PI / 3), Math.sin(i * Math.PI / 3)]), s / 2), t, 0.2), s / 2, 0.1), m)); break;
    case 'triangle': metal(mesh(pillow(flat(scalePts([[1, 0], [-0.5, 0.866], [-0.5, -0.866]], s / 2), t, 0.25), s / 2, 0.1), m)); break;
    case 'chevron': { const a = s / 2, w = s * 0.13; metal(mesh(flat([[-a, -a * 0.8], [-a + w * 1.3, -a * 0.8], [a * 0.4, 0], [-a + w * 1.3, a * 0.8], [-a, a * 0.8], [a * 0.4 - w * 1.3, 0]].map(([x, z]) => [x + a * 0.3, z]), t, 0.2), m)); break; }
    case 'barre': metal(mesh(new THREE.CapsuleGeometry(t * 0.6, s - t * 1.2, 8, 16).rotateZ(Math.PI / 2).scale(1, 0.75, 1).translate(0, t * 0.35, 0), m)); break;
    default: metal(ball(V(0, s / 2 - 0.25 * s / 2, 0), s / 2, m));      // boule
  }
  return out;
}
