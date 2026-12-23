// Moteur paramétrique Studio CAO (maquette) — construction en 3 étapes :
//   1. chaton (pierre centrale de n'importe quelle taille, serti, galerie, halo)
//   2. corps (12 styles × 6 profils, raccordé au chaton)
//   3. pierres de décoration (halo, épaules : grains, rail, barrettes)
// Chaque pièce est rangée dans `parts` ; checkLinks() vérifie ensuite sur les maillages réels
// que tout se touche. Unités mm. Axe du doigt = Z, sommet de la bague = +Y.
import * as THREE from 'three';
import { buildBracelet } from './bracelet.js';
import { buildDrop } from './drop.js';
import { MeshBVH } from 'three-mesh-bvh';
import { cutById, gemGeometry, byAngle, supportPoint, centered } from './cuts.js';
import { gemById, gemMaterial, gemObject } from './gems.js';
import { motifParts, placeMotif, signet, signetOf, MOTIF_DEFAULTS } from './motifs.js';
import { isEngraving, engraveSolid, carve, engraveReady, solidOf, free } from './engrave.js';
import { bandLoop, dropLoop, heartLoop } from './bail.js';
import { drawingMeshes, wireMesh } from './draw.js';
import { buildNecklace } from './necklace.js';
import { buildEar } from './piercing.js';
import { buildHoop, hoopCharm } from './hoop.js';
import { rowsOf, rowThick, planRows, buildRows } from './rows.js';
import { buildClimb } from './climb.js';
import { mergeGeometries } from 'three/examples/jsm/utils/BufferGeometryUtils.js';
import { csg as engraveCSG } from './engrave.js';
// réunion de solides manifold, chaque intermédiaire libéré (mémoire WASM)
const CSGunion = list => list.reduce((a, b) => { const u = a.add(b); free(a, b); return u; });
import { profilePt, profileMix, sweep, rod, ball, tube, wall, offsetRing, along, smooth, solidify, loft, orient, beads } from './geom.js';

export const METALS = {
  jaune: { color: 0xf1c467, rough: 0.12, density: 15.5, label: 'Or jaune 18 ct' },
  gris: { color: 0xe4e5e8, rough: 0.08, density: 15.9, label: 'Or gris 18 ct rhodié' },
  rose: { color: 0xeeb29a, rough: 0.12, density: 15.2, label: 'Or rose 18 ct' },
  platine: { color: 0xd9dad8, rough: 0.10, density: 21.4, label: 'Platine 950' },
  palladium: { color: 0xcfcfcb, rough: 0.11, density: 12.0, label: 'Palladium 950' },
  vert: { color: 0xe2d48c, rough: 0.12, density: 15.9, label: 'Or vert 18 ct' },
  jaune14: { color: 0xeec46f, rough: 0.12, density: 13.1, label: 'Or jaune 14 ct' },
  jaune9: { color: 0xe6c27a, rough: 0.13, density: 11.2, label: 'Or jaune 9 ct' },
  argent: { color: 0xf3f1ec, rough: 0.09, density: 10.4, label: 'Argent 925' },
};

export const SHANKS = [
  ['droit', 'Droit'], ['effile', 'Effilé'], ['inverse', 'Effilé inversé'], ['cathedrale', 'Cathédrale'],
  ['fendu', 'Fendu'], ['croise', 'Croisé (bypass)'], ['torsade', 'Torsadé'], ['vague', 'Vague'],
  ['double', 'Double anneau'], ['tension', 'Tension'], ['chevaliere', 'Chevalière'], ['eternite', 'Alliance éternité'],
  ['toi-et-moi', 'Toi et moi'], ['epaule', 'Épaulé à degrés'],
  // lot 4 (d'après Drakon) : corps bombé, tressé, infini, criss-cross, facetté
  ['bombe', 'Bombé (dôme)'], ['tresse', 'Tressé (3 brins)'], ['infini', 'Infini'], ['criss-cross', 'Criss-cross'], ['facette', 'Facetté'],
  // 22/12/2026 : alliances en V et creusées pour épouser une bague de fiançailles, anneau en spirale
  ['chevron', 'Chevron (V)'], ['contour', 'Contour (épouse une bague)'], ['spirale', 'Spirale'],
  ['ouvert', 'Ouvert (deux bouts)'],                    // bague libre (22/12/2026) : bouts face à face ou qui se croisent (cfg.open)
];
export const PROFILES = [['demi-jonc', 'Demi-jonc'], ['confort', 'Confort'], ['plat', 'Plat'], ['couteau', 'Couteau'], ['carre', 'Carré'], ['rond', 'Rond']];
export const SETTINGS = [
  ['griffes', 'Griffes rondes'], ['griffes-doubles', 'Griffes doubles'], ['griffes-v', 'Griffes en V'], ['griffe-aigle', 'Griffes d’aigle'],
  ['couronne', 'Couronne'], ['clos', 'Serti clos'], ['demi-clos', 'Demi-clos'], ['clos-ras', 'Clos ras (massé)'], ['tension', 'Tension'],
  ['invisible', 'Serti invisible'], ['illusion', 'Serti illusion'], ['tulipe', 'Serti tulipe'],
];
export const ACCENTS = [['grains', 'Grains partagés'], ['rail', 'Rail (canal)'], ['barrette', 'Barrettes'], ['micro', 'Micro-pavé 2 rangs'], ['etoile', 'Serti étoilé']];
export const ACCENT_CUTS = [['rond', 'Rond'], ['princesse', 'Princesse'], ['baguette', 'Baguette']];

export const DEFAULT = {
  stage: 3, size: 54, metal: 'jaune', shankStyle: 'fendu', profile: 'confort',
  gem: 'diamant', cut: 'rond', center: 6.5, setting: 'griffes', prongs: 4, halo: 1, haloStone: 1.3,
  accentGem: 'diamant', accentCut: 'rond', pave: true, paveStone: 1.2, accent: 'grains', bottomW: 2.2, topW: 1.7, bottomT: 1.8, topT: 1.5,
};
export const STAGES = ['Chaton', 'Corps', 'Pierres de décoration'];
export const PAV = 0.431;
export { profilePt };



// Réglages d'édition (tous facultatifs) : thick, follow, shankBend, head { off, top, bottom, prongR, len, bend, stoneOff, prong },
// sides [{ th, d, cut, gem, prongs, setting, off, … }], select (préfixes surlignés), noHead.
// Rotation libre (degrés autour de X, Y, Z du monde), réglée à la souris ou au doigt par les anneaux du gizmo.
export const rotQ = r => new THREE.Quaternion().setFromEuler(new THREE.Euler(...(r || [0, 0, 0]).map(d => d * Math.PI / 180), 'XYZ'));
// calques de gravure déjà calculés (clé : la gravure et l'empreinte de sa surface) ; géométries partagées, jamais libérées à la reconstruction
const calqueCache = new Map();
const surfPrint = (f, profile) => [profile, ...Array.from({ length: 16 }, (_, i) => { const p = f(i / 16 * Math.PI * 2); return [p.r, p.a, p.b, p.z, p.dx || 0, p.dy || 0].map(x => +(+x).toFixed(4)); })];
const geoCache = new Map(), roundGeo = d => { if (!geoCache.has(d)) geoCache.set(d, gemGeometry(cutById('rond'), d)); return geoCache.get(d); };
const styleOf = cfg => {
  const out = { ...cfg, topT: cfg.shankStyle === 'chevaliere' ? 2.4 : cfg.topT };
  if (cfg.mode === 'chevaliere') {
    // chevalière : les épaules s'élargissent jusqu'au plateau. Corps plein (monobloc, anglaise, tank,
    // ceinturon) : le corps prend toute la longueur du plateau et monte jusque sous son bord arrondi,
    // la tête est dans la masse (a : demi-largeur le long du doigt, b : demi-épaisseur, spread : angle des épaules).
    const S = signetOf(cfg), body = cfg.shankStyle === 'chevaliere' ? S.body : 'pose';
    const bev = Math.min(S.bevel, S.h * 0.8, Math.min(S.w, S.l) / 2 * 0.4), A = S.l / 2 - 0.04;
    // corps plein : sous tout le plateau, le dessus du corps monte jusque sous le bord arrondi (yEdge),
    // y compris aux coins de la largeur (angle te) : plus de flanc de plateau qui dépasse, la tête est dans la masse
    const yEdge = cfg.size / Math.PI / 2 + 2.4 + (cfg.thick || 0) + S.h - bev - 0.1, te = Math.atan2(S.w / 2, yEdge);
    const flush = { yEdge, te };
    out.chev = {
      pose: { a: 0.42 * S.l, b: 1.2, spread: 0.9 },
      monobloc: { a: A, spread: 1.3, ...flush },
      anglaise: { a: A, spread: 1.85, minA: 2.3, minB: 1.1, ...flush },
      tank: { a: A, spread: 1.25, steps: true, ...flush },
      ceinturon: { a: A, spread: 1.0, minA: Math.min(A, 0.38 * S.l), minB: 1.0, ...flush },
    }[body] || { a: 0.42 * S.l, b: 1.2, spread: 0.9 };
    out.chevA = out.chev.a;
  }
  return out;
};
// Étape d'affichage de chaque famille de pièces selon le mode du projet :
//  bague : 1 chaton, 2 corps, 3 pierres de décoration ;
//  chevalière : 1 plateau, 2 corps, 3 gravure et décor ;
//  création libre : 1 corps, 2 éléments (chatons, motifs), 3 pierres de décoration.
export function stagesOf(mode) {
  if (mode === 'libre') return { head: 1, shank: 1, side: 2, motif: 2, decor: 3 };
  if (mode === 'chevaliere') return { head: 1, shank: 2, side: 3, motif: 3, decor: 3 };
  return { head: 1, shank: 2, side: 2, motif: 3, decor: 3 };   // chatons ajoutés : avec le corps qui les porte
}

function stoneInfo(cutId, w) {
  const cut = cutById(cutId === 'briolette' ? 'poire' : cutId);     // la briolette se monte en pendentif, pas en bague
  const geo = gemGeometry(cut, w), { crown, pav, poly, L } = geo.userData;
  return { cut, geo, crown, pav: cut.style === 'pearl' ? w * 0.5 : pav, poly, w, L };
}

/** Contour d'un rang de halo : le contour simplifié rogne les coins (baguette, trillion), on garde donc `delta` avec le vrai rondiste. */
function haloRing(outline, S, delta, y) { const keep = haloClear(S, delta); return offsetRing(outline, delta, y).map(keep); }
/** Écarte un point du vrai rondiste s'il en est à moins de `delta`. */
function haloClear(S, delta) {
  const Q = S.poly.map(p => [p[0] * S.w / 2, p[1] * S.L / 2]);
  return p => {
    let b = 1e9, c = null; for (let i = 0; i < Q.length; i++) { const [ax, az] = Q[i], [bx, bz] = Q[(i + 1) % Q.length], ex = bx - ax, ez = bz - az, t = Math.max(0, Math.min(1, ((p.x - ax) * ex + (p.z - az) * ez) / (ex * ex + ez * ez || 1))), x = ax + ex * t, z = az + ez * t, d = Math.hypot(p.x - x, p.z - z); if (d < b) { b = d; c = [x, z]; } }
    if (b >= delta - 1e-6 || b < 1e-6) return p; const k = delta / b; return new THREE.Vector3(c[0] + (p.x - c[0]) * k, p.y, c[1] + (p.z - c[1]) * k);
  };
}
export function geometryOf(cfg0) {
  const cfg = styleOf(cfg0), t = cfg.thick || 0, H = cfg.head || {};
  // taille FR = tour de doigt (mm) ; jonc, créole : diamètre intérieur donné directement (lot 4)
  const rin = cfg.innerD ? cfg.innerD / 2 : cfg.size / Math.PI / 2;
  const inv = cfg.setting === 'invisible', S = stoneInfo(inv ? 'princesse' : cfg.cut, cfg.center), pd = inv ? S.pav / 3 : S.pav, d = (S.w + S.L) / 2;
  const top = rin + cfg.topT + t;                     // dessus du corps sous la tête
  const flat = pd < 0.15 * d && S.cut.style !== 'pearl';   // dos plat (cabochon, rose) : rail au-delà du bord, sous la pierre — son siège ne tranche plus le rail
  const headY = top + pd + (flat ? 1.2 : 0.35);       // rondiste ; colette 0,35 mm au-dessus du corps
  const lowY = top - 0.2, lowR = Math.min(1.5, 0.3 * Math.min(S.w, S.L)) * (H.bottom || 1);
  const railY = headY - (flat ? Math.max(0.75, pd + 0.1) : 0.45 * pd);
  const outline = byAngle(S.poly, 64).map(p => new THREE.Vector3(p[0] * S.w / 2, 0, p[1] * S.L / 2));
  const bezel = ['clos', 'clos-ras', 'invisible'].includes(cfg.setting), e = Math.max(0.45, 0.06 * d) * (cfg.setting === 'clos-ras' ? 1.6 : 1);
  const haloD = cfg.haloStone, haloTube = 0.45 * haloD + t / 2, halos = [];
  for (let h = 0; h < (cfg.noHead || ['libre', 'chevaliere'].includes(cfg.mode) || ['eternite', 'toi-et-moi', 'ouvert'].includes(cfg.shankStyle) || (cfg.jewel === 'pendentif' && cfg.medal?.on) ? 0 : cfg.halo); h++) {   // médaille : pas de pierre centrale, donc pas de halo (il flottait)
    const delta = (bezel ? e : 0) + 0.12 + haloD / 2 + 0.05 + h * (haloD + 0.1), stoneY = headY - 0.3 - h * 0.25;
    halos.push({ ring: haloRing(outline, S, delta, stoneY), clear: haloClear(S, delta), stoneY, frameY: stoneY - 0.35 * haloD });
  }
  const last = halos.length ? halos[halos.length - 1].ring : offsetRing(outline, bezel ? e : 0.6, 0);
  const outerR = Math.max(...last.map(p => Math.hypot(p.x, p.z))) + (halos.length ? haloTube : 0);
  const off = new THREE.Vector3(...(H.off || [0, 0, 0]));
  return { cfg, flat, rin, S, pd, d, top, headY, lowY, lowR, railY, outline, bezel, e, halos, haloTube, outerR, off, t };
}

// Pétale du serti tulipe : ruban épais le long de la griffe, étroit au pied, large au milieu, arrondi en tête.
function petal(pts, side, r, W, mat) {
  const curve = new THREE.CatmullRomCurve3(pts), N = 28, M = 16, rings = [];
  for (let i = 0; i <= N; i++) {
    const u = i / N, c = curve.getPointAt(u), T = curve.getTangentAt(u), n = T.clone().cross(side).normalize();
    const w = r + (W / 2 - r) * Math.sin(Math.PI * Math.min(1, u * 1.15)) ** 0.7 * (u > 0.88 ? Math.sqrt(Math.max(0, 1 - ((u - 0.88) / 0.12) ** 2)) : 1);
    const th = r * (u > 0.94 ? Math.max(0.25, 1 - (u - 0.94) / 0.06 * 0.75) : 1) * 0.85;
    rings.push(Array.from({ length: M }, (_, k) => { const a = k / M * 2 * Math.PI; return c.clone().addScaledVector(side, Math.cos(a) * Math.max(0.05, w)).addScaledVector(n, Math.sin(a) * th); }));
  }
  return loft(rings, mat);
}

// Nombre de griffes possible pour une taille et un serti : l'interface ne propose que ceux-là
// et le moteur pose exactement le nombre retenu (jamais un autre en silence).
//  - formes à coins (princesse, émeraude, baguette…) : une griffe par coin, nombre fixe ;
//  - serti couronne : 6, 8 ou 10 griffes ;
//  - sinon 3 à 8, et jamais moins que le nombre de pointes à protéger (poire, marquise, cœur, trillion).
export function prongPlan(cutId, setting, n) {
  const cut = cutById(cutId), poly = centered(cut.outline());   // même contour que la pierre posée (centrée)
  let choices;
  if (cut.corners && poly.length <= 8) choices = [4];
  else {
    // formes à pointes : seulement les nombres qui donnent une griffe en face de chaque griffe (symétrie gauche/droite)
    const pts = cut.points || [];
    choices = (setting === 'couronne' ? [6, 8, 10] : [3, 4, 5, 6, 8]).filter(k => k >= Math.max(3, pts.length) && (!pts.length || mirrored(pointedSpots(poly, pts, k))));
  }
  const count = choices.includes(n) ? n : choices.reduce((best, k) => Math.abs(k - n) < Math.abs(best - n) ? k : best, choices[0]);
  return { count, choices, fixed: choices.length === 1 };
}

// Formes à pointes (marquise, poire, cœur, trillion) : une griffe en V sur chaque pointe, puis les autres
// réparties à intervalles réguliers entre deux pointes, proportionnellement à la place disponible.
function pointedSpots(poly, points, n) {
  const ang = p => Math.atan2(p[1], p[0]), at = a => byAngle(poly, 1, a + Math.PI / 2)[0];
  const tips = points.map(q => supportPoint(poly, q[0], q[1])).sort((p, q) => ang(p) - ang(q));
  const A = tips.map(ang), gaps = A.map((a, i) => (i + 1 < A.length ? A[i + 1] : A[0] + 2 * Math.PI) - a);
  const m = Math.max(0, n - tips.length), share = gaps.map(g => g / (2 * Math.PI) * m), k = share.map(Math.floor);
  // reste au plus grand reliquat ; à égalité, le premier (les nombres non symétriques sont écartés par prongPlan)
  for (let left = m - k.reduce((x, y) => x + y, 0); left > 0; left--) {
    let best = 0; share.forEach((v, i) => { if (v - k[i] > share[best] - k[best] + 1e-9) best = i; }); k[best]++; share[best] = k[best];
  }
  const out = tips.map(p => ({ p, v: true, tip: true }));
  A.forEach((a, i) => { for (let j = 1; j <= k[i]; j++) out.push({ p: at(a + gaps[i] * j / (k[i] + 1)), v: false }); });
  return out;
}
const mirrored = spots => spots.every(s => spots.some(o => Math.abs(o.p[0] + s.p[0]) < 0.02 && Math.abs(o.p[1] - s.p[1]) < 0.02));

// Coin d'une forme à pans coupés (octogone) : deux sommets à égalité → la griffe au milieu du pan, pareil des deux côtés.
function cornerPoint(poly, dx, dy) {
  const d = p => p[0] * dx + p[1] * dy, best = Math.max(...poly.map(d)), tie = poly.filter(p => d(p) > best - 1e-6 * (Math.abs(best) + 1));
  return [tie.reduce((a, p) => a + p[0], 0) / tie.length, tie.reduce((a, p) => a + p[1], 0) / tie.length];
}

// Pour les tests : les points d'appui des griffes d'une taille (contour normalisé).
export const prongLayout = (cutId, n, setting = 'griffes') => { const cut = cutById(cutId); return prongSpots({ poly: centered(cut.outline()), cut, w: 1, L: 1 }, n, setting).map(s => s.p); };

// Où poser les griffes : n griffes réparties sur le contour ; les formes à pointes ont une griffe en V
// sur chaque pointe et les autres réparties entre elles ; les formes à coins ont une griffe par coin.
function prongSpots(S, n, setting) {
  const poly = S.poly;
  if (S.cut.corners && poly.length <= 8) {
    return [[1, 1], [-1, 1], [1, -1], [-1, -1]].map(([dx, dz]) =>
      ({ p: cornerPoint(poly, dx * S.w, dz * S.L), v: poly.length <= 4 || setting === 'griffes-v' }));
  }
  if ((S.cut.points || []).length) return pointedSpots(poly, S.cut.points, n).map(s => ({ ...s, v: s.v || setting === 'griffes-v' }));
  return byAngle(poly, n, Math.PI / n).map(p => ({ p, v: setting === 'griffes-v' }));
}

// Chaton complet en coordonnées locales. P : { id, label, S, gem, setting, prongs, girdleY, lowY, lowR, railY, halos, haloTube, t, H, top, e }
function chaton(P, mats, add) {
  const { metal } = mats, H = P.H || {}, t = P.t || 0, S = P.S, set = P.setting;
  const so = new THREE.Vector3(...(H.stoneOff || [0, 0, 0]));
  const gem = gemById(P.gem), pearl = S.cut.style === 'pearl';
  const placed = [];
  if (set === 'invisible') {                           // 3 × 3 princesses jointives, tenues par un treillis sous le rondiste
    const s3 = S.w / 3, g3 = gemGeometry(cutById('princesse'), s3), pv = g3.userData.pav;
    for (let i = -1; i <= 1; i++) for (let j = -1; j <= 1; j++) {
      const st = mats.stone(g3, gem, s3); st.position.set(i * s3, P.girdleY, j * s3).add(so);
      add(st, P.stage || 1, 'gem', P.label + ' · pierre', `stone:${P.id}`); placed.push(s3);
    }
    const yb = P.girdleY - 0.1 * pv - 0.05, half = S.w / 2;
    for (const k of [-0.5, 0.5]) {
      add(rod(new THREE.Vector3(k * s3, yb, -half), new THREE.Vector3(k * s3, yb, half), 0.18, metal), P.stage || 1, 'metal', P.label + ' · treillis', `top:${P.id}`);
      add(rod(new THREE.Vector3(-half, yb, k * s3), new THREE.Vector3(half, yb, k * s3), 0.18, metal), P.stage || 1, 'metal', P.label + ' · treillis', `top:${P.id}`);
    }
  } else {
    const stone = mats.stone(S.geo, gem, S.w); stone.position.set(0, P.girdleY, 0).add(so); if (H.stoneRot) stone.quaternion.copy(rotQ(H.stoneRot));
    add(stone, P.stage || 1, 'gem', P.label + ' · pierre', `stone:${P.id}`); placed.push(S.w);
  }
  const ring = (k, y) => P.outline.map(p => new THREE.Vector3(p.x * k, y, p.z * k));
  const dir = p => new THREE.Vector3(p[0] * S.w / 2, 0, p[1] * S.L / 2);
  const railK = 0.82 * (H.top || 1), r0 = (H.prongR || 0.36) + t / 2;
  let bezelY = null;                                   // hauteur du muret de serti clos (les ponts du halo y partent)
  if (pearl) {                                         // perle : coupelle + tige
    // coupelle galbée qui épouse le bas de la perle (la perle n'est pas creusée : elle est percée et collée sur la tige)
    const R = S.w / 2, sit = Math.asin(Math.min(0.75, Math.max(0.42, 1.5 / R))), wl = 0.42 + t / 2, pts = [];
    for (let i = 0; i <= 16; i++) { const a = sit * i / 16; pts.push(new THREE.Vector2(i ? Math.sin(a) * (R + 0.03 + wl) : 0, -Math.cos(a) * (R + 0.03 + wl))); }
    for (let i = 1; i < 6; i++) { const b = i / 6 * Math.PI, m = R + 0.03 + wl / 2; pts.push(new THREE.Vector2(Math.sin(sit) * (m + Math.cos(b) * wl / 2) + Math.cos(sit) * Math.sin(b) * wl / 2, -Math.cos(sit) * (m + Math.cos(b) * wl / 2) + Math.sin(sit) * Math.sin(b) * wl / 2)); }   // bord arrondi
    for (let i = 16; i >= 0; i--) { const a = sit * i / 16; pts.push(new THREE.Vector2(i ? Math.sin(a) * (R + 0.03) : 0, -Math.cos(a) * (R + 0.03))); }
    add(new THREE.Mesh(orient(new THREE.LatheGeometry(pts, 48)).scale(1, 1, S.L / S.w).translate(0, P.girdleY, 0), metal), P.stage || 1, 'metal', P.label + ' · coupelle', `top:${P.id}`);
    const y0 = P.lowY - 0.6, y1 = P.girdleY - R - wl / 2, peg = Math.min(0.45, R * 0.2);
    add(new THREE.Mesh(new THREE.CylinderGeometry(0.75 + t / 2, 0.85 + t / 2, y1 - y0, 28).translate(0, (y1 + y0) / 2, 0), metal), P.stage || 1, 'metal', P.label + ' · pied', `top:${P.id}`);
    add(new THREE.Mesh(new THREE.CylinderGeometry(peg, peg, R * 0.9 + wl, 20).translate(0, y1 + (R * 0.9 + wl) / 2, 0), metal), P.stage || 1, 'metal', P.label + ' · tige', `top:${P.id}`);
    return placed;
  }
  if (set === 'tension') return placed;                // tenue par les bouts du corps
  const lowRail = () => add(new THREE.Mesh(new THREE.TorusGeometry(P.lowR, (H.lowRailR || 0.32) + t / 2, 14, 64), metal).rotateX(Math.PI / 2).translateZ(-P.lowY), P.stage || 1, 'metal', P.label + ' · rail bas', `low:${P.id}`);
  // montant : du rail bas jusqu'à un point du chaton (collerette, muret ou rail haut)
  const post = (to, tag) => { const ou = to.clone().setY(0).normalize(), p0 = ou.clone().multiplyScalar(P.lowR).setY(P.lowY);
    add(tube([p0, p0.clone().lerp(to, 0.5).addScaledVector(ou, 0.15), to], r0, metal).add(ball(p0, r0, metal), ball(to, r0, metal)), P.stage || 1, 'metal', P.label + ' · montant', tag); };
  const low = !pearl && S.pav < 0.15 * (S.w + S.L) / 2;   // dos plat (cabochon, rose)
  if (set === 'illusion') {
    // plaque miroir facettée autour d'une petite pierre : elle paraît plus grande
    const R = S.w / 2, g = P.girdleY, lat = new THREE.LatheGeometry([new THREE.Vector2(R * 0.55, g - 0.1), new THREE.Vector2(R * 1.75, g - 0.3), new THREE.Vector2(R * 1.75, g - 0.75),
      new THREE.Vector2(R * 0.5, g - 0.95), new THREE.Vector2(R * 0.55, g - 0.1)], 12);
    lat.scale(1, 1, S.L / S.w);                        // plaque étirée comme la pierre (ovale, marquise, émeraude…)
    add(new THREE.Mesh(orient(lat), mats.facetMetal), P.stage || 1, 'metal', P.label + ' · plaque miroir', `top:${P.id}`);
    // grains sur le contour réel, posés sur la pente de la plaque (audit du 19/12/2026 : à hauteur fixe, un grain fin restait
    // au-dessus de la plaque en coin de baguette ou de taille ancienne, et flottait)
    for (let k = 0; k < 4; k++) {
      const q = P.outline[k * 16 + 8], rg = Math.max(0.12, 0.25 + t / 2), at = q.clone().addScaledVector(q.clone().normalize(), 0.05);
      const rho = Math.hypot(at.x, at.z * S.w / S.L), yPlate = g - 0.1 - 0.2 * Math.min(1, Math.max(0, (rho - R * 0.55) / (R * 1.2)));
      add(ball(at.setY(yPlate + rg * 0.5), rg, metal), P.stage || 1, 'metal', P.label + ' · grain', `prong:${P.id}`);
    }
    lowRail();
    for (let k = 0; k < 4; k++) { const a = k * Math.PI / 2; post(new THREE.Vector3(Math.cos(a) * R * 1.2, g - 0.6, Math.sin(a) * R * 1.2), `prong:${P.id}`); }
  } else if (set === 'clos' || set === 'clos-ras' || set === 'invisible') {
    // collerette courte qui entoure le rondiste, portée par 4 montants sur le rail bas
    const crown = set === 'invisible' ? S.crown / 3 : S.crown, pv = set === 'invisible' ? S.pav / 3 : S.pav;
    const y1 = P.girdleY + Math.min(low ? (set === 'clos-ras' ? 0.6 : 1.0) : 9, crown * (set === 'clos-ras' ? 0.15 : 0.35)), y0 = P.girdleY - (low ? pv + 0.3 : Math.min(1.2, 0.4 * pv)) - (set === 'invisible' ? 0.3 : 0);   // dos plat : le muret descend sous la pierre, les montants n'y entrent plus
    bezelY = [y0, y1];
    add(wall(P.outline.map(p => p.clone().add(so.clone().setY(0))), P.e + t / 2, y0, y1, metal, 0, 1, 0.3), P.stage || 1, 'metal', P.label + ' · serti clos', `top:${P.id}`);
    // perlage (millegrain) au sommet du muret : une rangée de billes sur le bord, à la mode ancienne
    if (H.millegrain) { const r = Math.max(0.1, Math.min(0.2, (P.e + t / 2) * 0.32)); add(beads(offsetRing(P.outline.map(p => p.clone().add(so.clone().setY(0))), (P.e + t / 2) / 2, y1 - r * 0.25), r, metal), P.stage || 1, 'metal', P.label + ' · perlage', `top:${P.id}`); }
    lowRail();
    for (const sp of prongSpots(S, 4, 'griffes')) post(dir(sp.p).addScaledVector(dir(sp.p).normalize(), P.e / 2).setY(y0 + 0.1), `prong:${P.id}`);
  } else {
    lowRail();
    const spots = prongSpots(S, prongPlan(S.cut.id, set, P.prongs).count, set);
    // rail haut : suit la forme ; en couronne, il ondule et monte vers chaque griffe
    let railPts = ring(railK, P.railY), crownHi = null, crownOut = railK;
    if (set === 'couronne') {
      const peaks = spots.map(s => Math.atan2(s.p[1] * S.L, s.p[0] * S.w)); crownHi = P.girdleY - 0.35; const hi = crownHi; crownOut = Math.max(railK, 1 + ((H.railR || 0.3) + t / 2 + 0.05) / (Math.min(S.w, S.L) / 2));   // les sommets sortent du contour : sur une grande pierre ils passaient dans le pavillon
      railPts = railPts.map(p => { const a = Math.atan2(p.z, p.x); const w = Math.max(...peaks.map(pk => { let da = Math.abs(a - pk); da = Math.min(da, 2 * Math.PI - da); return Math.exp(-((da / 0.32) ** 2)); })); const k = 1 + (crownOut / railK - 1) * w; return new THREE.Vector3(p.x * k, P.railY + (hi - P.railY) * w, p.z * k); });
    }
    add(tube(railPts, (H.railR || 0.3) + t / 2, metal, true), P.stage || 1, 'metal', P.label + ' · rail haut', `top:${P.id}`);
    // point du rail haut dans une direction (x, z) : la bélière, l'attache d'une boucle et les rayons d'un cadre s'y soudent
    // (en couronne, le rail monte vers les griffes : une attache posée à la hauteur moyenne du rail passait à côté)
    P.railAt = (x, z) => { const a = Math.atan2(z, x); return railPts.reduce((b, q) => { let d = Math.abs(Math.atan2(q.z, q.x) - a); d = Math.min(d, 2 * Math.PI - d); return d < b.d ? { d, q } : b; }, { d: 9, q: railPts[0] }).q.clone(); };
    P.railR = (H.railR || 0.3) + t / 2;
    if (set === 'demi-clos') {
      const y1 = P.girdleY + Math.min(low ? 1.0 : 9, S.crown * 0.35);   // dôme : le métal serre le bas, sans vide plus haut
      for (const [a, b] of [[0.15, 0.35], [0.65, 0.85]]) add(wall(P.outline, P.e * 0.8 + t / 2, P.railY - 0.3, y1, metal, a, b, 0.3), P.stage || 1, 'metal', P.label + ' · demi-clos', `top:${P.id}`);
      for (const i of [16, 48]) post(P.outline[i].clone().addScaledVector(P.outline[i].clone().normalize(), P.e * 0.4).setY(P.railY - 0.2), `prong:${P.id}`);
      for (const i of [0, 32]) post(P.outline[i].clone().multiplyScalar(railK).setY(P.railY), `prong:${P.id}`);
    } else {
      spots.forEach((sp, i) => {
        const o = (H.prong || {})[i + 1] || {}, len = o.len || H.len || 1, bend = o.bend ?? H.bend ?? 0;
        const r = (o.r || 0) + (o.r ? t / 2 : r0) * (sp.v ? 1.2 : 1);
        const base = dir(sp.p), out = base.clone().normalize(), tg = new THREE.Vector3(-out.z, 0, out.x);
        const offsets = set === 'griffes-doubles' ? [-0.45, 0.45] : [0];
        for (const dt of offsets) {
          const b = base.clone().addScaledVector(tg, dt), ou = b.clone().normalize();
          const p0 = ou.clone().multiplyScalar(P.lowR).setY(P.lowY);
          const po = new THREE.Vector3(...(o.off || [0, 0, 0]));          // griffe déplacée seule : le pied reste sur le rail bas
          const p1 = b.clone().multiplyScalar(crownOut).setY(crownHi ?? P.railY).addScaledVector(po, 0.5);   // en couronne : la griffe passe par le sommet du rail
          const tipIn = 0.3 * (len - 1);
          const p2 = b.clone().addScaledVector(ou, 0.08 - tipIn).setY(P.girdleY + 0.22 + 0.25 * (len - 1)).add(so).add(po);
          const under = low && crownHi !== null ? b.clone().multiplyScalar(crownOut).setY(P.railY) : null;   // couronne et dos plat : la griffe contourne le fond de la pierre
          const pts = [p0, p0.clone().lerp(under || p1, 0.5).addScaledVector(ou, bend), ...(under ? [under] : []), p1, p1.clone().lerp(p2, 0.5).addScaledVector(ou, bend * 0.7), p2];
          const g = new THREE.Group();
          if (set === 'tulipe') {                       // serti tulipe : chaque griffe est un pétale large et galbé
            const nb = spots.length, Wp = Math.min(2.2, Math.max(0.8, 2 * Math.PI * Math.hypot(b.x, b.z) / nb * 0.5)) + t / 2;
            const tb = (bend || 0.35), tp = [p0, p0.clone().lerp(p1, 0.5).addScaledVector(ou, tb), p1, p1.clone().lerp(p2, 0.5).addScaledVector(ou, low ? 0.1 : tb * 0.9), low ? p2.clone().addScaledVector(ou, -0.22) : p2];   // dos plat : le pétale se rabat sur le bas du dôme
            g.add(petal(tp, tg, r, Wp, metal), ball(p0, r, metal));
            add(g, P.stage || 1, 'metal', `${P.label} · pétale ${i + 1}`, `prong:${P.id}:${i + 1}`);
            continue;
          }
          g.add(tube(pts, r, metal), ball(p0, r, metal));
          if (set === 'griffe-aigle') {                 // pointe effilée qui mord sur la couronne
            const tip = p2.clone().addScaledVector(ou, -0.7).setY(p2.y + 0.12), cone = new THREE.Mesh(new THREE.ConeGeometry(r, p2.distanceTo(tip), 12), metal);
            cone.position.copy(p2).lerp(tip, 0.5); cone.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), tip.clone().sub(p2).normalize());
            g.add(ball(p2, r, metal), cone);
          } else if (sp.v) {                            // griffe en V : protège la pointe
            g.add(ball(p2.clone().addScaledVector(tg, 0.28), r + 0.04, metal), ball(p2.clone().addScaledVector(tg, -0.28), r + 0.04, metal), ball(p2, r + 0.02, metal));
          } else g.add(ball(p2, r + 0.06, metal));
          add(g, P.stage || 1, 'metal', `${P.label} · griffe ${i + 1}`, `prong:${P.id}:${i + 1}`);
        }
      });
    }
  }
  if (P.halos && P.halos.length) {
    for (const h of P.halos) add(tube(h.ring.map(p => p.clone().setY(h.frameY)), P.haloTube, metal, true), P.stage || 1, 'metal', P.label + ' · siège de halo', `halo:${P.id}`);
    const last = P.halos[P.halos.length - 1], nb = Math.max(4, P.prongs);
    for (let k = 0; k < nb; k++) {                    // ponts galerie → sièges de halo, entre deux griffes
      const i = Math.round((k + 0.5) / nb * 64 + 8) % 64, from = bezelY ? P.outline[i].clone().addScaledVector(P.outline[i].clone().normalize(), P.e / 2).setY(Math.min(Math.max(last.frameY, bezelY[0] + 0.15), bezelY[1] - 0.1)) : P.outline[i].clone().multiplyScalar(railK * 0.95).setY(P.railY);
      // le pont passe par chaque rang de halo (audit du 19/12/2026 : en ligne droite vers le dernier rang, il frôlait le
      // rang intérieur à 0,01 mm sans s'y souder, et ce rang sortait en pièce séparée dans le fichier de fonte)
      let a = from;
      for (const h of P.halos) { const b = h.ring[i].clone().setY(h.frameY); add(rod(a, b, 0.34 + t / 2, metal), P.stage || 1, 'metal', P.label + ' · pont de halo', `halo:${P.id}`); a = b; }
    }
  }
  return placed;
}

/**
 * Chaton complet hors bague (19/12/2026, refonte des boucles d'oreilles demandée par Sébastien : un seul serti dans toute
 * l'app, celui de la bague — vraie poire, griffes posées sur le contour réel, serti clos qui épouse la pierre).
 * Repère local : y vers le haut (hors de la peau), axe long de la pierre selon z, dessous du chaton en y = 0.
 * o : { cut, gem, w, setting, prongs, t, H, halo, haloStone, haloGem } — renvoie { group, stones, top, outer, girdleY, railAt }.
 */
export function headGroup(o, mats) {
  const t = o.t || 0, setting = o.setting || 'griffes', inv = setting === 'invisible';
  const S = stoneInfo(inv ? 'princesse' : (o.cut || 'rond'), o.w || 3), pd = inv ? S.pav / 3 : S.pav, d = (S.w + S.L) / 2;
  const lowRr = 0.32 + t / 2, lowY = lowRr, flat = pd < 0.15 * d && S.cut.style !== 'pearl', girdleY = lowY + pd + (flat ? 1.2 : 0.15);   // fond plat (cabochon) : les griffes montent dehors, jamais à travers la pierre
  const outline = byAngle(S.poly, 64).map(p => new THREE.Vector3(p[0] * S.w / 2, 0, p[1] * S.L / 2));
  const bezel = ['clos', 'clos-ras', 'invisible'].includes(setting), e = Math.max(0.4, 0.06 * d) * (setting === 'clos-ras' ? 1.6 : 1);
  const hd = o.haloStone || Math.max(0.8, Math.min(1.6, d * 0.22)), haloTube = 0.45 * hd + t / 2, halos = [];
  for (let h = 0; h < (S.cut.style === 'pearl' ? 0 : o.halo || 0); h++) {   // perle : sur coupelle, pas de halo
    const delta = (bezel ? e : 0) + 0.12 + hd / 2 + 0.05 + h * (hd + 0.1), stoneY = girdleY - 0.3 - h * 0.25;
    halos.push({ ring: haloRing(outline, S, delta, stoneY), clear: haloClear(S, delta), stoneY, frameY: stoneY - 0.35 * hd });
  }
  const group = new THREE.Group(), stones = [];
  const add = (obj, stage, kind, name, tag) => { obj.traverse(m => { if (m.isMesh) { m.userData.kind = kind; m.userData.name = name; m.userData.tag = tag; } }); group.add(obj); };
  const P = { id: o.id || 'el', stage: 1, label: o.label || 'Chaton', S, gem: o.gem || 'diamant', setting, prongs: o.prongs || 4, girdleY, lowY,
    lowR: Math.max(0.35, Math.min(S.w, S.L) * (flat ? 0.42 : 0.22) * ((o.H || {}).bottom || 1)), railY: girdleY - (flat ? Math.max(0.75, pd + 0.1) : 0.45 * pd), outline, halos, haloTube, t, H: flat ? { ...(o.H || {}), top: 1.24 * ((o.H || {}).top || 1) } : o.H || {}, top: 0, e };
  stones.push(...chaton(P, mats, add));
  // halo : petites pierres sur chaque siège, grain entre deux pierres (comme sur la bague)
  if (halos.length) {
    const hcut = cutById('rond'), hgeo = gemGeometry(hcut, hd), done = [];
    for (const h of halos) {
      const pts = [];
      for (const p of along(h.ring, hd + 0.14).map(h.clear)) if (pts.every(q => q.distanceTo(p) >= hd + 0.1) && done.every(q => q.distanceTo(p) >= hd + 0.1)) pts.push(p);
      done.push(...pts);
      pts.forEach((p, i) => {
        const hs = mats.stone(hgeo, gemById(o.haloGem || 'diamant'), hd); hs.position.copy(p); add(hs, 1, 'gem', 'Pierre de halo', `halostone:${i}`); stones.push(hd);
        const q = pts[(i + 1) % pts.length], mid = p.clone().lerp(q, 0.5), on = h.ring.reduce((b, r) => (r.distanceToSquared(mid.clone().setY(r.y)) < b.distanceToSquared(mid.clone().setY(b.y)) ? r : b), h.ring[0]);
        add(ball(on.clone().setY(h.stoneY + 0.1), 0.22, mats.metal), 1, 'metal', 'Grain de halo', 'halograin');
      });
    }
  }
  const box = new THREE.Box3().setFromObject(group);
  const last = halos.length ? halos[halos.length - 1].ring : offsetRing(outline, bezel ? e : 0.3, 0);
  const outer = Math.max(...last.map(p => Math.hypot(p.x, p.z))) + (halos.length ? haloTube : 0);
  return { group, stones, top: box.max.y, outer, girdleY, lowY, lowR: P.lowR, railY: P.railY, railAt: P.railAt, S, halos, bezel };
}

export function buildRing(cfg0, mats) {
  if (cfg0.jewel === 'collier') return buildNecklace(cfg0, mats, geometryOf(cfg0));   // collier monté (necklace.js)
  if (cfg0.jewel === 'oreille') return buildEar(cfg0, mats, geometryOf(cfg0), checkLinks);   // oreille composée, un bijou par trou (piercing.js)
  const G = geometryOf(cfg0), cfg = G.cfg, group = new THREE.Group(), parts = [], t = G.t;
  const sel = cfg.select || [], style = cfg.shankStyle;
  let target = group;
  const add = (obj, stage, kind, name, tag = '') => {
    if (stage > cfg.stage) return;
    const picked = sel.some(s => tag === s || tag.startsWith(s + ':'));   // « prong:main:1 » ne sélectionne pas « prong:main:10 »
    const mk = kind === 'metal' ? (metalOfTag(tag) || cfg.metal || 'jaune') : null;
    obj.traverse(o => {
      if (!o.isMesh) return; if (o.userData.overlay) { o.userData.tag = tag; if (picked) o.visible = false; return; }
      parts.push({ mesh: o, stage, kind, name, tag, picked, metal: mk });
      if (picked) o.material = kind === 'gem' ? mats.selGem : mats.sel;
      else if (mk && mats.metalOf && (o.material === mats.metal || o.material === mats.facetMetal)) o.material = mats.metalOf(mk, o.material === mats.facetMetal);
    });
    target.add(obj);
  };
  // métal propre à une partie (chaton central, chaton ajouté, élément) ; sinon celui de la bague
  const metalOfTag = tag => {
    const id = tag.split(':')[1] || '';
    const k = tag.startsWith('elem:') ? cfg.elements?.[+id - 1]?.metal : id === 'main' ? cfg.head?.metal : id.startsWith('side') ? cfg.sides?.[+id.slice(4) - 1]?.metal : null;
    return METALS[k] ? k : null;
  };
  const { metal } = mats, stones = [];
  const accent = gemById(cfg.accentGem);
  const mode = cfg.mode || 'bague', ST = stagesOf(mode);
  const medal = cfg.jewel === 'pendentif' && cfg.medal?.on;   // médaille sans pierre (phase 5)
  const noHead = cfg.noHead || medal || mode !== 'bague' || ['eternite', 'toi-et-moi', 'ouvert'].includes(style);
  let headR = G.outerR;                                  // le pavé commence au-delà de la tête (chaton ou plateau)

  // ---------- 1. Chaton central ----------
  const head = new THREE.Group(); head.position.copy(G.off); group.add(head);
  if (cfg.head?.rot) {                                   // chaton (ou plateau) tourné autour de son centre
    const q = rotQ(cfg.head.rot), P = new THREE.Vector3(0, G.headY, 0);
    head.quaternion.copy(q); head.position.add(P.clone().sub(P.clone().applyQuaternion(q)));
  }
  const setting = style === 'tension' ? 'tension' : cfg.setting;
  let mainP = null;                                     // réglages du chaton central (son rail : railAt)
  if (!noHead) {
    target = head;
    stones.push(...chaton(mainP = { id: 'main', stage: ST.head, label: 'Chaton central', S: G.S, gem: cfg.gem, setting, prongs: cfg.prongs, girdleY: G.headY, lowY: G.lowY, lowR: G.lowR,
      railY: G.railY, outline: G.outline, halos: G.halos, haloTube: G.haloTube, t, H: G.flat ? { ...(cfg.head || {}), top: 1.24 * (cfg.head?.top || 1) } : cfg.head, top: G.top, e: G.e }, mats, add)); target = group;
  }

  // ---------- 2. Corps ----------
  const follow = cfg.follow !== false, bendS = (cfg.shankBend || 0) + (style === 'croise' ? 2.4 : style === 'toi-et-moi' ? 1.4 : 0);
  const cuffW = cfg.jewel === 'jonc' && cfg.bracelet?.type === 'manchette' ? Math.max(6, cfg.bracelet.width ?? 22) : 0;   // manchette : bande large
  const W = cuffW ? [cuffW, cuffW, Math.max(1.2, cfg.bottomT * 0.7), Math.max(1.2, cfg.topT * 0.7)] : { droit: [2.0, 2.0, 1.7, 1.7], inverse: [1.8, 2.6, 1.8, 1.6],
    bombe: [Math.max(3.2, cfg.bottomW * 1.5), Math.max(6, cfg.topW * 3.2), cfg.bottomT, Math.max(2.6, cfg.topT * 1.6)] }[style] || [cfg.bottomW, cfg.topW, cfg.bottomT, cfg.topT];
  const branches = { fendu: [-1, 1], torsade: [-1, 1], double: [-1, 1], tresse: [-1, 0, 1], infini: [-1, 1], 'criss-cross': [-1, 1] }[style] || [0];
  // tension : le corps s'ouvre et ses deux bouts montent pincer la pierre au rondiste
  const tens = style === 'tension' ? (() => { const hw = Math.min(G.outline[16].x, -G.outline[48].x) - 0.1; return { th: Math.atan2(hw, G.headY), rEnd: Math.hypot(G.headY, hw) }; })() : null;
  const rows = rowsOf(cfg), rowT = rows.length ? rowThick(rows) : 0; let plan = null;   // rangs de pierres réglables (rows.js)
  const coils = style === 'spirale' ? Math.max(2, Math.min(5, Math.round(cfg.coils || 3))) : 1, wave = cfg.wave ?? 3;
  const coilA = style === 'spirale' ? Math.max(W[0], W[1], ...rows.map(r => 2 * Math.abs(r.off || 0) + Math.max(r.d || 1.5, r.d2 || 0) * Math.max(1, r.turn ? cutById(r.cut || 'rond').ratio || 1 : 1) + (r.set === 'rail' ? 1 : 0.8))) + t : 0;   // largeur d'une spire, pierres comprises
  const shank = [], pendant = cfg.jewel === 'pendentif', drawn = cfg.jewel === 'dessin', D = cfg.drawing || {}, earring = cfg.jewel === 'boucle';
  // Bracelets (phase 4, 01/12/2026) : jonc fermé, jonc ouvert à têtes (ouverture en haut), manchette (ouverture dessous),
  // tennis (rang de pierres en maillons), gourmette (mailles + plaque gravable)
  const Bc = cfg.bracelet || {}, bType = cfg.jewel === 'jonc' ? (Bc.type || 'jonc') : null;
  const openJ = bType === 'ouvert' || bType === 'manchette' ? (() => {
    const half = Math.min(1.2, Math.max(0.12, (Bc.gap ?? 25) / 2 / (G.rin + cfg.topT)));
    return bType === 'ouvert' ? { th0: half, th1: 2 * Math.PI - half } : { th0: -Math.PI + half, th1: Math.PI - half };
  })() : null;
  // Bague ouverte (22/12/2026) : `gap` mm entre les deux bouts (négatif : ils se croisent côte à côte), `cross` = décalage le long du doigt,
  // `ends` bille / pointe / arrondi ; un chaton ajouté avec `end` 0 ou 1 est posé au ras d'un bout.
  const O = cfg.open || {}, openR = style === 'ouvert' && !openJ ? (() => {
    const R = G.rin + cfg.topT, S = [0, 1].map(e => (cfg.sides || []).find(x => x.end === e)), w = S.map(x => x ? stoneInfo(x.cut || 'rond', x.d) : null);
    const inset = w.map(q => q ? Math.min(q.w, q.L) * 0.22 + 0.5 : 0), wide = Math.max(W[0], W[1]) + t;
    let gap = Math.max(-14, Math.min(16, O.gap ?? 3)), cross = Math.max(-9, Math.min(9, O.cross ?? 0));
    if (gap < 0.5) { const m = wide + 0.5; if (Math.abs(cross) < m) cross = m * (cross < 0 ? -1 : 1); }
    if (w[0] && w[1] && Math.abs(cross) < (w[0].L + w[1].L) / 2 + 0.5) gap = Math.max(gap, (w[0].w + w[1].w) / 2 + 0.5 - inset[0] - inset[1]);   // les deux pierres ne se touchent jamais
    const half = gap / 2 / R; return { half, cross, gap, th0: half, th1: 2 * Math.PI - half, ins: inset.map(x => x / R), at: th => { let q = th; if (q < half) q += 2 * Math.PI; return q > 2 * Math.PI - half ? (q - 2 * Math.PI + half < half - (q - 2 * Math.PI) ? 2 * Math.PI - half : half) : q; } };
  })() : null;
  const hooped = cfg.jewel === 'creole' && cfg.hoop;    // vraie créole (hoop.js) ; sans cfg.hoop : l'anneau fermé d'avant
  for (const sgn of hooped || pendant || drawn || earring || bType === 'tennis' || bType === 'gourmette' ? [] : branches) {   // dessin à plat : le métal vient des tracés (plus bas)   // pendentif : pas de corps, une bélière à la place (plus bas)
    const bi = shank.length, f0 = (th0) => {
      const th = style === 'spirale' ? Math.max(-Math.PI, Math.min(Math.PI, th0)) : Math.atan2(Math.sin(th0), Math.cos(th0));   // angle ramené dans ]-π, π] (corps ouvert en tension)
      const u = 1 - Math.abs(th) / Math.PI, at = Math.abs(th);
      let a = (W[0] + (W[1] - W[0]) * u + t) / 2, b = (W[2] + (W[3] - W[2]) * u + t) / 2;
      if (style === 'chevaliere') {
        const C = cfg.chev || { a: cfg.chevA || 4.6, b: 1.2, spread: 0.9 };
        if (C.minA) a = Math.max(a, C.minA); if (C.minB) b = Math.max(b, C.minB);
        const stepped = k => C.steps ? 0.3 * k + 0.7 * [0.22, 0.5, 0.78].reduce((m, s0) => m + smooth((k - s0) / 0.05 + 0.5), 0) / 3 : k;   // tank : trois gradins par épaule
        const k = stepped(smooth(1 - at / C.spread));
        a += (C.a - a) * k;
        if (C.yEdge) {                                   // dessus du corps au ras du bord du plateau, puis épaules qui redescendent
          const Rt = C.yEdge / Math.cos(Math.min(at, C.te)), kb = at <= C.te ? 1 : stepped(smooth(1 - (at - C.te) / (C.spread - C.te * 0.4)));
          b += ((Rt - G.rin) / 2 - b) * kb;
        } else b += (C.b - b) * k;
      }
      if (style === 'torsade' || style === 'double') { a = 0.72 + t / 2; b = 0.72 + t / 2; }
      if (style === 'tresse') { a = 0.58 + t / 2; b = 0.58 + t / 2; }
      if (style === 'infini' || style === 'criss-cross') { a = 0.7 + t / 2; b = 0.7 + t / 2; }
      if (style === 'epaule') { const inc = [0.32, 0.5, 0.68].reduce((m, s0) => m + smooth((s0 - at) / 0.035 + 0.5), 0); a += 0.16 * inc; b += 0.11 * inc; }   // trois marches de chaque côté
      if (rowT) b = Math.max(b, rowT / 2 * (style === 'fendu' ? smooth((at - 0.35) / 0.3) : 1));              // même épaisseur tout le tour : les pierres gardent 0,45 mm de métal sous leur pointe
      const w = follow ? smooth(1 - at / 1.2) : 0;
      // courbure en S : nulle au sommet et sous le doigt, maximale vers 60°, sans aucun angle vif
      // (fonction périodique lisse : sa pente est continue tout le tour, y compris sur les flancs)
      const zS = bendS * Math.sin(th) * (1 + Math.cos(th)) / 1.299;
      const p = { a, b, dx: G.off.x * w, dy: G.off.y * w, z: G.off.z * w + zS, r: G.rin + b };
      if (style === 'vague') p.z += 0.9 * Math.sin(6 * th) * (1 - smooth(1 - at / 0.6));
      if (style === 'chevron') p.z += wave * (Math.log1p(Math.exp(10 * (1 - Math.sqrt(at * at + 0.0036) / 0.95))) / 10 - 1);   // V à la pointe adoucie, au sommet
      if (style === 'contour') p.z += wave * (smooth(1 - at / 0.85) - 1);
      if (openR) {                                        // deux bouts libres, décalés le long du doigt, arrondis ou effilés
        const q = openR.at(th0), first = q < Math.PI, end = (first ? q - openR.half : 2 * Math.PI - openR.half - q) * (G.rin + b);
        p.z += (first ? 1 : -1) * openR.cross / 2 * (1 - smooth((end - 2 - Math.max(0, -openR.gap)) / (G.rin * 1.15)));
        const L = O.ends === 'pointe' ? 9 : 0, k = L && end < L ? 0.35 + 0.65 * smooth(end / L) : 1, round = e => end < e ? Math.sqrt(Math.max(0.03, 1 - (1 - end / e) ** 2)) : 1;
        p.tip = round(p.a * k); p.a *= k; p.r = G.rin + b * k; p.b *= k * Math.max(0.45, round(p.b * k));   // bout en demi-lune vu de dessus
      }
      if (style === 'spirale') {                          // spires côte à côte, bouts affinés et arrondis
        p.z += (coilA + (cfg.coilGap ?? 0.5)) * th0 / (2 * Math.PI);
        const end = (coils * Math.PI - Math.abs(th0)) * (G.rin + b), k = end < 6 ? 0.55 + 0.45 * smooth(end / 6) : 1, tip = end < 0.7 ? Math.sqrt(Math.max(0.09, 1 - (1 - end / 0.7) ** 2)) : 1;
        p.a *= k * tip; p.r = G.rin + b * k; p.b *= k * tip;   // l'axe reste droit jusqu'au bout
      }
      if (style === 'cathedrale') {
        p.r += smooth(1 - at / 0.75) * (G.railY - G.rin - b);
        // sous la pierre, l'arche reste à 0,3 mm sous le pavillon (19/12/2026) : avant, elle passait à travers la colette
        // et le siège tranchait le corps dans le fichier de fonte ; creux arrondi sous la colette, pas en V
        const hw = Math.min(G.S.w, G.S.L) / 2, sa = Math.sin(at), e = 0.9, den = Math.cos(at) - G.pd * (Math.sqrt(sa * sa + e * e) - e) / hw, Yc = G.headY - G.pd - 0.3 - G.off.y * w;
        if (den > 1e-3) {                                 // minimum adouci (1,2 mm) : pas de cassure là où la limite prend le relais
          const cap = Yc / den - b, k = 1.2, m = Math.min(p.r, cap);
          p.r = Math.max(G.rin + b, m - k * Math.log(Math.exp(-(p.r - m) / k) + Math.exp(-(cap - m) / k)));
        }
      }
      if (style === 'fendu') {                            // chaque branche rejoint le rail à son vrai point (tailles asymétriques comprises), son bord contre lui, hors du pavillon
        const k = 1 - smooth(at / 1.25), pearl = G.S.cut.style === 'pearl', o = noHead || pearl || !G.bezel ? null : G.outline.reduce((m, u) => u.z * sgn > 0 && (!m || Math.abs(u.x) < Math.abs(m.x)) ? u : m, null);   // serti clos : bas du mur, à l'aplomb du corps
        const cup = pearl && !noHead ? (R => { const s = Math.asin(Math.min(0.75, Math.max(0.42, 1.5 / R))) * 0.7, m = R + 0.24 + t / 2; return new THREE.Vector3(0, G.headY - Math.cos(s) * m, sgn * (Math.sin(s) * m - 0.1)); })(G.S.w / 2) : null;   // perle : contre le flanc de la coupelle
        const q = cup || (pearl ? null : mainP?.railAt ? mainP.railAt(0, sgn) : o ? new THREE.Vector3(0, G.headY - Math.min(1.2, 0.4 * G.pd) + 0.35, o.z + sgn * G.e * 0.45) : null), zT = q ? Math.abs(q.z) + a + (setting === 'couronne' ? 0.15 : 0) : G.outline.reduce((m, u) => Math.max(m, Math.abs(u.z)), 0) * 0.82;
        p.r += smooth(1 - at / 0.6) * ((q ? q.y - Math.max(setting === 'couronne' ? 0.5 : 0, b - 0.3) : G.railY) - G.rin - b); p.z += sgn * k * zT;
      }
      if (style === 'torsade') { const A = 0.5, ph = 7 * th; p.z += sgn * A * Math.cos(ph); p.r += sgn * A * 0.7 * Math.sin(ph); }
      // double anneau sans chaton (création libre, jonc…) : rien ne reliait les deux anneaux, ils se rejoignent au sommet
      if (style === 'double') { const off = Math.min(1.3, G.lowR * 0.9), j = noHead ? smooth(1 - at / 0.55) : 0; p.z += sgn * (off - (off - a * 0.5) * j); }
      // tresse à trois brins : chaque brin passe dessus puis dessous les deux autres (phases décalées d'un tiers)
      if (style === 'tresse') { const ph = 6 * th + (sgn + 1) * 2 * Math.PI / 3; p.z += 0.95 * Math.sin(ph); p.r += 0.42 * Math.sin(2 * ph); }
      // infini : deux brins qui se croisent au sommet et forment deux boucles sur le dessus (∞), réunis en dessous
      if (style === 'infini') { const c = Math.max(-Math.PI / 2, Math.min(Math.PI / 2, th)); p.z += sgn * (1.5 * Math.sin(2 * c) * (1 - smooth((at - 1.3) / 0.4)) + 0.32); p.r += sgn * 0.32 * Math.cos(2 * c) * (1 - smooth((at - 1.3) / 0.4)); }
      // criss-cross : deux brins en X qui se croisent sur le dessus et dessous, l'un passant sur l'autre
      if (style === 'criss-cross') { p.z += sgn * 1.35 * Math.sin(th); p.r += sgn * 0.34 * Math.cos(th); }
      if (tens) { const k = smooth(1 - (at - tens.th) / 0.8); p.r += k * (tens.rEnd - G.rin - b); }
      return p;
    };
    const f = th => { const p = f0(th); if (plan && (style !== 'spirale' || Math.abs(th) <= Math.PI + 0.3)) Object.assign(p, plan.widen(bi, th, p.a, p.r + p.b)); if (p.tip) p.a *= p.tip; return p; };
    shank.push(f);
  }
  if (rows.length && shank.length && cfg.stage >= ST.decor) {
    const mmR = G.rin + cfg.topT, block = [...(style === 'toi-et-moi' && !(cfg.sides || []).length ? [{ th: -0.3, d: cfg.center * 0.8, cut: cfg.cut }, { th: 0.3, d: cfg.center * 0.8, cut: cfg.cut2 || cfg.cut }] : cfg.sides || []).map(s => ({ th: openR ? s.end === 0 ? openR.th0 : s.end === 1 ? openR.th1 : openR.at(s.th || 0) : s.th || 0, h: (s.d || 3) * Math.max(1, cutById(s.cut || 'rond').ratio || 1) / 2 + 0.5 })),
      ...(cfg.elements || []).filter(E => !isEngraving(E.type)).map(E => ({ th: E.th || 0, h: ({ ...(MOTIF_DEFAULTS[E.type] || {}), ...E }.size || 3) / 2 }))];
    plan = planRows(cfg, shank, { block, head: noHead ? null : { x: G.off.x, z: G.off.z, r: G.outerR }, lim: bType === 'manchette' ? openJ.th1 - 2 / mmR : Math.PI, first: openR ? Math.abs(openR.half) + 1.4 / mmR : bType === 'ouvert' ? openJ.th0 + 2.2 / mmR : style === 'fendu' ? 0.68 : 0 });
  }
  shank.forEach((f, bi) => {
    // facetté : profil à six pans et peu de pas le long du tour, chaque pas devient une facette plane
    const geo = tens ? sweep(f, cfg.profile, { th0: tens.th, th1: 2 * Math.PI - tens.th, closed: false }) : openJ ? sweep(f, cfg.profile, { ...openJ, closed: false }) : openR ? sweep(f, cfg.profile, { th0: openR.th0, th1: openR.th1, closed: false, N: 520 }) : style === 'facette' ? sweep(f, 'facette', { N: 30, M: 6 }) : style === 'spirale' ? sweep(f, cfg.profile, { th0: -coils * Math.PI, th1: coils * Math.PI, closed: false, N: 220 * coils }) : sweep(f, cfg.profile, plan ? { N: 520 } : {});
    add(new THREE.Mesh(geo, style === 'facette' ? mats.facetMetal : metal), ST.shank, 'metal', branches.length > 1 ? `Branche ${bi + 1} du corps` : 'Corps', `shank:${bi + 1}`);
  });
  if (plan) buildRows(cfg, plan, shank, mats, { add, stage: ST.decor, metal, stones });
  if (openR && (O.ends || 'bille') === 'bille' && cfg.stage >= ST.shank) for (const e of [0, 1]) {   // billes aux deux bouts (sauf là où un chaton est posé)
    if ((cfg.sides || []).some(x => x.end === e)) continue;
    const th = e ? openR.th1 : openR.th0, p = shank[0](th), q = shank[0](e ? th - 0.1 : th + 0.1), rB = Math.max((O.endD ?? 3.4) / 2, Math.max(q.a, q.b) + 0.2);
    add(ball(new THREE.Vector3(Math.sin(th), Math.cos(th), 0).multiplyScalar(Math.max(p.r, G.rin + rB)).add(new THREE.Vector3(p.dx || 0, p.dy || 0, p.z)), rB, metal), ST.shank, 'metal', 'Bille du bout', 'shank:bout');
  }
  // ---------- Pendentif (lot 4) : bélière au-dessus du chaton, reliée à son cadre (halo, serti clos ou rail haut) ----------
  if (openJ && shank.length && cfg.stage >= ST.shank) {   // têtes du jonc ouvert / de la manchette : bille, pierre ou rien
    const endT = Bc.ends || (bType === 'ouvert' ? 'bille' : 'aucun'), f = shank[0];
    for (const th of [openJ.th0, openJ.th1]) {
      if (endT === 'aucun') break;
      const p = f(th), n = new THREE.Vector3(Math.sin(th), Math.cos(th), 0), c = n.clone().multiplyScalar(p.r).add(new THREE.Vector3(p.dx || 0, p.dy || 0, p.z));
      const size = Math.max(Bc.endD ?? Math.max(p.a, p.b) * 2.6, Math.max(p.a, p.b) * 2 + 0.4);
      if (endT === 'bille') add(ball(c, size / 2, metal), ST.shank, 'metal', 'Tête du jonc', 'shank:tete');
      else {                                             // pierre en serti clos, face vers l'extérieur
        const cup = new THREE.Mesh(new THREE.CylinderGeometry(size / 2 + 0.4, size / 2 * 0.6, size * 0.7, 32), metal);
        cup.position.copy(c).addScaledVector(n, Math.max(p.b, 0.5)); cup.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), n);
        add(cup, ST.shank, 'metal', 'Serti de la tête', 'shank:tete');
        const st = mats.stone(roundGeo(size), gemById(Bc.endGem || 'diamant'), size); st.position.copy(c).addScaledVector(n, Math.max(p.b, 0.5) + size * 0.3); st.quaternion.copy(cup.quaternion);
        add(st, ST.shank, 'gem', 'Pierre de la tête', 'endstone'); stones.push(size);
      }
    }
  }
  const hoopCtx = { add, ST, metal, stones, chaton, stoneInfo, t, group, parts, setTarget: x => { target = x || group; } };
  const hoop = hooped ? buildHoop(cfg, mats, hoopCtx) : null; if (hoop) shank.push(hoop.f);
  // métal de plusieurs pièces fondu en une seule géométrie (rang tennis : des centaines de paniers et de griffes)
  const merged = objs => {
    const gs = [];
    for (const o of objs) { o.updateMatrixWorld(true); o.traverse(m => { if (m.isMesh) { const g = m.geometry.clone().applyMatrix4(m.matrixWorld); for (const k of Object.keys(g.attributes)) if (k !== 'position') g.deleteAttribute(k); gs.push(g.index ? g : g); } }); }
    const all = gs.every(g => g.index) ? gs : gs.map(g => g.index ? g.toNonIndexed() : g);
    const g = mergeGeometries(all, false); g.computeVertexNormals(); return g;
  };
  // rivière articulée et bracelets chaîne (bracelet.js, 22/12/2026)
  const linked = (bType === 'tennis' || bType === 'gourmette') && cfg.stage >= ST.shank ? buildBracelet(cfg, mats, { ...hoopCtx, G }) : null;
  // ---------- Dessin à plat (mode Dessin) : fils et plaques d'après les tracés, puis l'attache choisie ----------
  let drawTop = null, drawBox = null, drawShift = 0;
  if (drawn) {
    const r = drawingMeshes(D, engraveCSG(), metal);
    // pendentif : le point le plus haut du tracé est ramené à l'aplomb de la bélière (x = 0)
    drawShift = D.use === 'pendentif' && r.top && !D.mirror ? -r.top.x : 0;
    target = head;
    r.meshes.forEach(m => { m.position.sub(G.off); m.position.x += drawShift; add(m, ST.shank, 'metal', 'Dessin', 'shank:dessin'); });
    target = group;
    drawTop = r.top && r.top.clone().setX(r.top.x + drawShift); drawBox = r.box && r.box.clone().translate(new THREE.Vector3(drawShift, 0, 0));
    if (drawBox && !drawBox.isEmpty() && cfg.stage >= ST.side) attachFinding(D.use);
  }
  function attachFinding(use) {
    if (use !== 'puce' && use !== 'broche') return;
    const pts = []; for (const s of (D.strokes || [])) for (const p of s.pts || []) { pts.push([p[0] + drawShift, p[1]]); if (D.mirror) pts.push([-p[0] + drawShift, p[1]]); }
    const T = Math.max(0.5, D.thick || 1), back = -(D.profile === 'plat' ? T / 2 : Math.min(...(D.strokes || [{ w: 1 }]).map(s => s.w || 1)) * 0.3);
    const near = (x, z) => pts.reduce((b, p) => Math.hypot(p[0] - x, p[1] - z) < Math.hypot(b[0] - x, b[1] - z) ? p : b, pts[0]);
    const c = drawBox.getCenter(new THREE.Vector3());
    target = head;
    if (use === 'puce') {                              // tige de puce Ø 0,8 × 11 mm sur une pastille soudée au dos (poussette du commerce)
      const p = near(c.x, drawBox.min.z + (drawBox.max.z - drawBox.min.z) * 0.35);
      const pad = new THREE.Mesh(new THREE.CylinderGeometry(1.1, 1.1, 0.5, 24), metal); pad.position.set(p[0], back - 0.1, p[1]).sub(G.off);
      add(pad, ST.side, 'metal', 'Pastille de la tige', 'shank:attache');
      add(rod(new THREE.Vector3(p[0], back - 0.2, p[1]).sub(G.off), new THREE.Vector3(p[0], back - 11, p[1]).sub(G.off), 0.4, metal), ST.side, 'metal', 'Tige de puce', 'shank:attache');
    } else {                                           // barrette de broche : deux pastilles et l'épingle au dos
      const a = near(drawBox.min.x + (drawBox.max.x - drawBox.min.x) * 0.2, c.z), b = near(drawBox.max.x - (drawBox.max.x - drawBox.min.x) * 0.2, c.z);
      for (const p of [a, b]) { const pad = new THREE.Mesh(new THREE.CylinderGeometry(1.2, 1.2, 0.8, 24), metal); pad.position.set(p[0], back - 0.3, p[1]).sub(G.off); add(pad, ST.side, 'metal', 'Pastille de broche', 'shank:attache'); }
      add(rod(new THREE.Vector3(a[0], back - 0.6, a[1]).sub(G.off), new THREE.Vector3(b[0], back - 0.6, b[1]).sub(G.off), 0.45, metal), ST.side, 'metal', 'Épingle de broche', 'shank:attache');
    }
    target = group;
  }
  // ---------- Pendentif (phase 5, 01/12/2026) : médaille sans pierre, cadre de forme libre autour de la pierre ----------
  const shape2D = (shape, W2, L2, n = 96) => {           // contour fermé (x, z), haut vers −z, centré en 0
    const pts = [];
    for (let i = 0; i < n; i++) {
      const t = i / n * Math.PI * 2;
      if (shape === 'coeur') { const x = 16 * Math.sin(t) ** 3, y = 13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t); pts.push([x / 16 * W2, -(y + 2.5) / 15 * L2]); }
      else if (shape === 'etoile') { const r = 0.72 + 0.28 * Math.cos(5 * t); pts.push([Math.sin(t) * r * W2, -Math.cos(t) * r * L2]); }   // étoile à 5 branches (creux à 44 %)
      else if (shape === 'goutte') { pts.push([Math.sin(t) * Math.abs(Math.sin(t / 2)) ** 1.2 * W2 * 1.15, (Math.cos(t) * -1) * L2]); }
      else if (shape === 'losange') { const c = Math.cos(t), sn = Math.sin(t), q = Math.abs(c) + Math.abs(sn); pts.push([sn / q * W2, -c / q * L2]); }
      else if (shape === 'carre') { const c = Math.cos(t), sn = Math.sin(t), q = Math.max(Math.abs(c), Math.abs(sn)) ** 0.9 * (Math.abs(c) ** 8 + Math.abs(sn) ** 8) ** (0.1 / 8); pts.push([sn / q * W2, -c / q * L2]); }
      else if (shape === 'ecusson') { const sn = Math.sin(t), c = Math.cos(t); pts.push([sn * W2 * (c < 0 ? 1 : 1 - 0.55 * c * c), -c * L2 * (c > 0 ? 1.15 : 0.85)]); }
      else pts.push([Math.sin(t) * W2, -Math.cos(t) * L2]);      // rond, ovale
    }
    return pts;
  };
  // médaille en cœur : le creux du haut est une pointe rentrante très aiguë où le chanfrein de la médaille se replie sur lui-même
  // (petit éclat de métal séparé dans le STL, audit du 19/12/2026) — il devient une encoche à fond plat de 18 % de la largeur
  const medalShape = (shape, W2, L2, n = 96) => {
    const pts = shape2D(shape, W2, L2, n);
    if (shape !== 'coeur') return pts;
    const band = pts.filter(p => p[1] < 0 && Math.abs(p[0]) < 0.09 * W2), flat = band.length ? Math.min(...band.map(p => p[1])) : 0;
    return pts.map(p => p[1] < 0 && Math.abs(p[0]) < 0.09 * W2 ? [p[0], Math.min(p[1], flat)] : p);
  };
  // haut du contour sur l'axe (le creux d'un cœur, la pointe d'une goutte) : là où se soude la bélière
  // (le point du haut le plus près de l'axe, pas le plus haut d'une bande de 8 % : sur un grand cœur, ce dernier tombait sur
  // le départ d'un lobe, au-dessus du creux, et la bélière flottait — audit du 19/12/2026)
  const axisTop = (pts, W2) => pts.filter(p => p[1] < 0).reduce((b, p) => Math.abs(p[0]) < Math.abs(b[0]) - 1e-6 * W2 || (Math.abs(Math.abs(p[0]) - Math.abs(b[0])) <= 1e-6 * W2 && p[1] < b[1]) ? p : b, [Infinity, 0])[1];
  let pendTop = null, pendContour = null, pendPlaneY = G.railY;   // pendContour : contour de la médaille ou du cadre (bras d'une bélière en V)              // point haut (bélière) et plan des motifs posés à plat
  if (medal && cfg.stage >= ST.head) {                    // médaille : plaque bombée aux bords arrondis, face vers +Y, gravable
    const M = cfg.medal, W2 = Math.max(4, M.w ?? 16) / 2, L2 = (['rond', 'carre'].includes(M.shape || 'rond') ? Math.max(4, M.w ?? 16) : Math.max(4, M.l ?? 20)) / 2, T = Math.max(0.6, M.t ?? 1.2);
    const sh = new THREE.Shape(medalShape(M.shape || 'rond', W2, L2).map(([x, z]) => new THREE.Vector2(x, -z)));
    const bev = Math.min(0.45, T * 0.35);
    const g = new THREE.ExtrudeGeometry(sh, { depth: T - 2 * bev, bevelEnabled: true, bevelThickness: bev, bevelSize: bev, bevelSegments: 4, curveSegments: 64 }).rotateX(-Math.PI / 2);
    g.translate(G.off.x, G.headY - T + bev, G.off.z);
    add(new THREE.Mesh(g, metal), ST.head, 'metal', 'Médaille', 'shank:medaille');
    if (M.rim) {                                         // rebord en relief (fil) tout autour de la face
      const rim = medalShape(M.shape || 'rond', W2 - bev - 0.35, L2 - bev - 0.35, 128).map(([x, z]) => new THREE.Vector3(G.off.x + x, G.headY + bev * 0.2, G.off.z + z));
      add(tube(rim, 0.38, metal, true), ST.head, 'metal', 'Rebord de la médaille', 'shank:medaille');
    }
    pendTop = new THREE.Vector3(G.off.x, G.headY - T / 2, G.off.z + axisTop(medalShape(M.shape || 'rond', W2, L2, 720), W2));
    pendContour = medalShape(M.shape || 'rond', W2 - 0.5, L2 - 0.5, 128).map(([x, z]) => new THREE.Vector3(G.off.x + x, 0, G.off.z + z));
    pendPlaneY = G.headY + bev * 0.2;
  }
  if (pendant && !medal && cfg.frame?.shape && cfg.frame.shape !== 'aucun' && cfg.stage >= ST.shank) {   // cadre de forme libre autour de la pierre
    const F = cfg.frame, wr = Math.max(0.35, (F.wire ?? 1) / 2), base = Math.max(...G.outline.map(p => Math.hypot(p.x, p.z))) + (G.halos.length ? G.halos.length * (cfg.haloStone + 0.4) : 0);
    // le cadre reste autour de la pierre : son creux le plus proche (étoile 44 %, cœur, losange 71 %) dépasse le halo de 0,8 mm
    const inK = { etoile: 0.44, losange: 0.71, coeur: 0.6 }[F.shape] || 1;
    // double cadre : le cadre intérieur (80 %) doit lui aussi passer au-delà du halo, sinon il flottait entre la pierre et le
    // cadre sans toucher les rayons (audit du 19/12/2026) — le cadre s'agrandit d'autant
    const minHalf = (base + 0.8 + (F.double ? 2 * wr + 0.4 : 0)) / inK / (F.double ? 0.8 : 1);
    const sz = Math.max(minHalf * 2, F.size ?? base * 2 + 5), W2 = sz / 2, L2 = sz / 2 * (F.shape === 'ovale' || F.shape === 'goutte' ? 1.3 : 1);
    const y = G.railY - 0.1, rings = F.double ? [1, 0.8] : [1];
    for (const k of rings) {
      const pts = shape2D(F.shape, W2 * k, L2 * k, 160).map(([x, z]) => new THREE.Vector3(G.off.x + x, y, G.off.z + z));
      add(tube(pts, wr, metal, true), ST.shank, 'metal', k === 1 ? 'Cadre' : 'Cadre intérieur', 'shank:cadre');
    }
    // rayons : du cadre jusqu'au rail (ou au halo) de la pierre, répartis tout autour
    // Chaque rayon part du chaton dans sa direction (audit du 19/12/2026) : avant, tous partaient à 85 % du plus grand rayon de
    // la pierre, si bien que sur une pierre allongée (ovale, baguette) les rayons du petit côté s'arrêtaient dans le vide (cadre
    // flottant) et ceux du grand côté passaient sous la pierre en la touchant. Ils s'arrêtent maintenant sur le rail (griffes),
    // contre la paroi (serti clos) ou sur le halo, et passent sous le rail plutôt qu'à travers le pavillon.
    const nS = Math.max(2, F.spokes ?? 4), rS = wr * 0.8, Oxz = new THREE.Vector3(G.off.x, 0, G.off.z);
    const alongOutline = (ring, dir) => ring.reduce((b, q) => { const d = new THREE.Vector3(q.x, 0, q.z).normalize().dot(dir); return d > b.d ? { d, q } : b; }, { d: -2, q: ring[0] }).q;
    for (let i = 0; i < nS; i++) {
      const th = (i + 0.5) / nS * Math.PI * 2, dir = new THREE.Vector3(Math.sin(th), 0, -Math.cos(th));
      let from, ys = y;
      if (G.halos.length) { const h = G.halos[G.halos.length - 1], q = alongOutline(h.ring, dir); from = new THREE.Vector3(q.x, 0, q.z); ys = h.frameY; }
      else if (G.bezel) { const q = alongOutline(G.outline, dir); from = new THREE.Vector3(q.x, 0, q.z).addScaledVector(dir, Math.max(G.e * 0.5, rS + 0.05)); ys = G.headY - 0.25; }
      else { const q = mainP?.railAt?.(dir.x, dir.z) || alongOutline(G.outline, dir).clone().multiplyScalar(0.82); from = new THREE.Vector3(q.x, 0, q.z).addScaledVector(dir, Math.min(rS, mainP?.railR ?? 0.3) * 0.6); ys = (q.y || G.railY) - rS - Math.min(0.15, (mainP?.railR ?? 0.3) - 0.12); }   // dessus du rayon au milieu du rail : soudé au rail, loin du pavillon (taille rose, cabochon : pavillon plat)
      const outer = shape2D(F.shape, W2, L2, 360).reduce((b, p) => { const v = new THREE.Vector3(p[0], 0, p[1]); return v.clone().normalize().dot(dir) > b.d ? { d: v.clone().normalize().dot(dir), v } : b; }, { d: -2, v: dir }).v;
      const a = from.add(Oxz).setY(ys), b = outer.clone().add(Oxz).setY(y);
      // le rayon reste à plat sous la pierre jusqu'à dépasser son rondiste, puis remonte au cadre : en montant tout de suite,
      // un rayon épais touchait le bord d'un cabochon (audit du 19/12/2026)
      const ring0 = G.halos.length ? G.halos[G.halos.length - 1].ring : G.outline, qo = alongOutline(ring0, dir);
      // sortie réelle du contour le long du rayon (pierre en demi-lune, trillion : un coin dépasse le point le plus aligné)
      const rOut = Math.max(Math.hypot(qo.x, qo.z), ...ring0.filter(q => Math.abs(q.x * dir.z - q.z * dir.x) < rS + 0.4).map(q => q.x * dir.x + q.z * dir.z)) + rS + 0.3;
      if (rOut > from.clone().sub(Oxz).setY(0).length() && rOut < outer.length() - wr) {   // vers le haut comme vers le bas (rail d'une couronne)
        const m = Oxz.clone().addScaledVector(dir, rOut).setY(ys);
        add(rod(a, m, rS, metal), ST.shank, 'metal', 'Rayon du cadre', 'shank:cadre'); add(rod(m, b, rS, metal), ST.shank, 'metal', 'Rayon du cadre', 'shank:cadre');
      } else add(rod(a, b, rS, metal), ST.shank, 'metal', 'Rayon du cadre', 'shank:cadre');
    }
    pendTop = new THREE.Vector3(G.off.x, y, G.off.z + axisTop(shape2D(F.shape, W2, L2, 720), W2));
    pendContour = shape2D(F.shape, W2, L2, 160).map(([x, z]) => new THREE.Vector3(G.off.x + x, 0, G.off.z + z));
  }
  if ((pendant && cfg.stage >= ST.shank) || (drawn && drawTop && D.use === 'pendentif' && cfg.stage >= ST.side)) {
    const B = cfg.bail || {}, R = (B.size || 4.4) / 2, rb = Math.max(0.35, (B.thick || 1.2) / 2) + t / 2;
    let zA, yA;
    if (drawn) { zA = drawTop.z + 0.3 - G.off.z; yA = -G.off.y; }   // dessin : la bélière se soude au point le plus haut du tracé
    else if (pendTop) { zA = pendTop.z + 0.3 - G.off.z; yA = pendTop.y - G.off.y; }   // médaille ou cadre : la bélière se soude en haut
    else if (G.halos.length) { const h = G.halos[G.halos.length - 1]; zA = Math.min(...h.ring.map(p => p.z)) - G.haloTube * 0.4; yA = h.frameY; }
    else if (G.bezel) { zA = Math.min(...G.outline.map(p => p.z)) - G.e * 0.5; yA = G.headY - 0.25; }
    else { zA = Math.min(...G.outline.map(p => p.z)) * 0.82 * (cfg.head?.top || 1); yA = G.railY; }
    // l'attache ne doit pas entrer dans la pierre (audit du 19/12/2026 : une attache plus grosse que le rail dépassait au-dessus
    // du rail et touchait le pavillon, la paroi d'un serti clos était trop fine pour elle) : sur griffes, son dessus reste au ras
    // du dessus du rail ; sur serti clos, elle s'appuie contre la paroi, du côté extérieur
    const attR = Math.max(0.45, rb * 0.8), railR = (cfg.head?.railR || 0.3) + t / 2;
    if (!drawn && !pendTop && !G.halos.length) {
      if (G.bezel) zA = Math.min(...G.outline.map(p => p.z)) - Math.max(G.e * 0.5, attR + 0.05);
      else { const q = mainP?.railAt?.(0, -1), rr = mainP?.railR ?? railR; if (q) { zA = q.z; yA = q.y; } yA -= Math.max(0, Math.min(attR - rr + 0.35, attR + rr - 0.12)); }   // dessus 0,35 mm sous le dessus du rail : un cabochon (dessous plat) repose sur le rail
    }
    const A = new THREE.Vector3(0, yA, zA).add(G.off), cz = A.z - 0.9 - R - rb * 0.3, C = new THREE.Vector3(0, A.y, cz);
    target = head;
    const L = v => v.clone().sub(G.off), bail = (mesh, name = 'Bélière') => add(mesh, ST.shank, 'metal', name, 'shank:bail');
    const gap = Math.max(0.3, Math.min(3, B.gap ?? 0.9));          // hauteur entre le cadre et la bélière
    const attach = z => bail(rod(L(A), L(new THREE.Vector3(0, A.y, Math.min(z, A.z - 0.1))), attR, metal), 'Attache de la bélière');   // jamais de longueur nulle (cylindre plat, STL refusé)
    const torusX = (Rr, r, cz2) => new THREE.Mesh(new THREE.TorusGeometry(Rr, r, 16, 56).rotateY(Math.PI / 2).translate(0, A.y - G.off.y, cz2 - G.off.z), metal);
    const ringC = A.z - gap - R - rb * 0.3;                         // centre d'un anneau posé à « gap » du cadre
    // bande (ruban, coulissante) : couronne d'épaisseur 2·rb, largeur W le long de la chaîne (axe X)
    const band = (Rm, W, cz2) => {
      const sh = new THREE.Shape(); sh.absarc(0, 0, Rm + rb * 0.75, 0, Math.PI * 2, false);
      const hole = new THREE.Path(); hole.absarc(0, 0, Math.max(0.6, Rm - rb * 0.75), 0, Math.PI * 2, true); sh.holes.push(hole);
      const g = new THREE.ExtrudeGeometry(sh, { depth: W, bevelEnabled: false, curveSegments: 48 }).translate(0, 0, -W / 2).rotateY(Math.PI / 2);
      return new THREE.Mesh(g.translate(0, A.y - G.off.y, cz2 - G.off.z), metal);
    };
    // boucle balayée (fil ou bande effilée) dont la pointe se soude au cadre
    const loopAt = (pts, opt) => { const tip = A.z - gap * 0.4; pts.forEach(p => { p.y += A.y - G.off.y; p.z += tip - G.off.z; }); attach(tip + 0.2); return { tip, opt }; };
    const W = Math.max(1.2, Math.min(6, B.width ?? R * 1.1)), taper = Math.max(0.25, Math.min(1, B.taper ?? 0.45)), H = 2.4 * R;
    const bandType = (flutes, label, dome = 0.3, minThick = 0.8) => {
      const pts = dropLoop(R * 0.95, H, 0.55), thick = Math.max(minThick, (B.thick || 1.2)), { tip } = loopAt(pts);
      const g = bandLoop(pts, { width: t => W * (taper + (1 - taper) * (1 - Math.cos(2 * Math.PI * t)) / 2), thick, flutes, dome });
      bail(new THREE.Mesh(g, metal), label);
      return { g, thick, tip, dome };
    };
    switch (drawn && B.type === 'v' ? 'anneau' : (B.type || 'anneau')) {
      case 'double': {                                   // anneau de jonction à plat + bélière en travers, soudés
        const rj = Math.max(1.1, R * 0.55);
        let cj = A.z - rj + Math.min(rj * 0.45, rb * 1.2);   // soudé au cadre sans entrer dans la pierre
        // serti clos : le bord de l'anneau s'arrête au milieu de la paroi (il passait au-dessus du rondiste, audit du 19/12/2026)
        if (G.bezel && !drawn && !pendTop && !G.halos.length) cj = Math.min(cj, G.off.z + Math.min(...G.outline.map(p => p.z)) - G.e * 0.45 - rj - rb * 0.85);
        bail(new THREE.Mesh(new THREE.TorusGeometry(rj, rb * 0.85, 14, 40).rotateX(Math.PI / 2).translate(0, A.y - G.off.y, cj - G.off.z), metal), 'Anneau de jonction');
        bail(torusX(R, rb, cj - rj - R + rb * 0.6));
        break;
      }
      case 'ruban': { attach(ringC + R); bail(band(R, Math.max(2, B.width ?? R * 0.8), ringC), 'Bélière ruban'); break; }
      case 'coulissante': { const Rt = R * 0.8, c = A.z - Math.min(gap, 0.6) - Rt; attach(c + Rt); bail(band(Rt, Math.max(4, B.width ?? R * 2.2), c), 'Bélière coulissante'); break; }
      case 'goutte': { const pts = dropLoop(R * 1.05, 2.3 * R); loopAt(pts); bail(tube(pts, rb, metal, true), 'Bélière goutte'); break; }
      case 'coeur': {                                    // cœur de face (dans le plan du pendentif), anneau en travers au creux du cœur
        const pts = heartLoop(R * 1.1).map(p => new THREE.Vector3(p.y, 0, p.z)), tip = A.z - gap * 0.4;
        pts.forEach(p => { p.y += A.y - G.off.y; p.z += tip - G.off.z; }); attach(tip + 0.2);
        bail(tube(pts, Math.min(rb, R * 0.32), metal, true), 'Cœur de la bélière');   // fil épais sur un petit cœur : le tube se recoupait au creux (miette séparée dans le STL)
        const top = Math.min(...pts.map(p => p.z)) + G.off.z, cleft = pts.filter(p => Math.abs(p.x) < R * 0.08).reduce((m, p) => Math.min(m, p.z + G.off.z), Infinity);
        const rr = Math.max(1.2, R * 0.7); bail(torusX(rr, rb * 0.9, Math.min(cleft, top + R * 0.5) - rr + rb * 0.5));
        break;
      }
      case 'perlee': {                                   // anneau classique sous trois grains
        attach(ringC + R); bail(torusX(R, rb, ringC));
        for (const a of [-0.55, 0, 0.55]) bail(ball(L(new THREE.Vector3(0, A.y + Math.sin(a) * R, ringC - Math.cos(a) * R)), rb * 1.45, metal), 'Grain de bélière');
        break;
      }
      case 'v': {                                        // bélière en V : deux bras saisissent la pointe (poire, marquise), anneau au sommet
        // médaille ou cadre : les bras saisissent leur bord (avant : le contour de la pierre, absente ou plus large — bras dans le
        // vide, audit du 19/12/2026) ; dessin : les bras se rejoignent sur le point d'attache
        const onEdge = !!pendContour || drawn;
        const ring0 = pendContour ? pendContour.map(p => p.clone().setY(A.y)) : drawn ? [A.clone().setX(A.x - 0.6), A.clone().setX(A.x + 0.6)] : G.halos.length ? G.halos[G.halos.length - 1].ring.map(p => p.clone().add(G.off).setY(A.y)) : G.outline.map(p => new THREE.Vector3(p.x * (G.bezel ? 1 : 0.82 * (cfg.head?.top || 1)), A.y, p.z * (G.bezel ? 1 : 0.82 * (cfg.head?.top || 1))).add(new THREE.Vector3(G.off.x, 0, G.off.z)));
        const zArm = A.z + Math.min(2.2, 0.9 + R * 0.35), apex = new THREE.Vector3(G.off.x, A.y, A.z - gap - 0.4);
        for (const sgn of [-1, 1]) {
          const cand = ring0.filter(p => Math.sign(p.x - G.off.x) === sgn); if (!cand.length) continue;
          let foot = cand.reduce((b, p) => Math.abs(p.z - zArm) < Math.abs(b.z - zArm) ? p : b, cand[0]);
          if (G.bezel && !onEdge) { const d = foot.clone().sub(new THREE.Vector3(G.off.x, A.y, G.off.z)), n = d.length() || 1; foot = foot.clone().addScaledVector(d, (G.e * 0.5 + Math.max(0.4, rb * 0.75) * 0.6) / n); }   // serti clos : bras sur la paroi, pas sur la pierre
          bail(rod(L(foot), L(apex), Math.max(0.4, rb * 0.75), metal), 'Bras de la bélière');
        }
        bail(torusX(R, rb, apex.z - R + rb * 0.4));
        break;
      }
      case 'effilee': bandType(0, 'Bélière effilée'); break;
      case 'cannelee': bandType(Math.max(3, Math.round(W / 0.8)), 'Bélière cannelée', 0.15, 1.1); break;
      case 'pavee': {                                    // bande effilée, rang de diamants sur la face avant (côté +Y)
        const { g, thick, dome } = bandType(0, 'Bélière pavée', 0.08, 1.4), d = Math.max(0.8, Math.min(2, B.stone ?? 1.1));
        const geo = gemGeometry(cutById('rond'), d), gem = gemById(cfg.accentGem), fr = g.userData.frames;
        const placed = []; let k = 0;
        // pierres déjà posées (pierre centrale, halo) : une grande bélière se penche au-dessus, ses diamants ne doivent pas les toucher
        head.updateMatrixWorld(true);
        const others = parts.filter(p => p.kind === 'gem').map(p => { p.mesh.geometry.computeBoundingSphere(); const bs = p.mesh.geometry.boundingSphere.clone(); bs.applyMatrix4(p.mesh.matrixWorld); return bs; });
        for (const f of fr) {
          if (f.t < 0.06 || f.t > 0.46 || f.n.y < 0.25) continue;                 // face avant seulement, sans la pointe soudée
          const w = W * (taper + (1 - taper) * (1 - Math.cos(2 * Math.PI * f.t)) / 2);
          if (w < d + 0.45) continue;                                             // un bord de métal de chaque côté
          const at = f.P.clone().addScaledVector(f.n, thick / 2 * (1 + dome) - 0.12 * d);   // table juste au-dessus du métal
          if (placed.some(q => q.distanceTo(at) < d + 0.28)) continue;
          const wAt = at.clone().applyMatrix4(head.matrixWorld);
          if (others.some(bs => bs.center.distanceTo(wAt) < bs.radius + d / 2 + 0.2)) continue;   // la bande est courbe : les tables s'inclinent l'une vers l'autre
          placed.push(at);
          const s = mats.stone(geo, gem, d); s.position.copy(at); s.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), f.n);
          add(s, ST.shank, 'gem', 'Diamant de bélière', `bailstone:${k}`); stones.push(d);
          for (const sx of [-1, 1]) bail(ball(at.clone().addScaledVector(f.n, 0.12 * d + 0.02).add(new THREE.Vector3(sx * (d / 2 + 0.05), 0, 0)), 0.2, metal), 'Grain de bélière');
          k++;
        }
        break;
      }
      default: { attach(ringC + R); bail(torusX(R, rb, ringC)); }   // anneau classique en travers
    }
    target = group;
  }
  // ---------- Boucles d'oreilles (phase 3, 01/12/2026 : puces, dormeuses, pendantes ; créole ornée plus bas) ----------
  // Repère du pendentif : face vers +Y, haut vers −Z. Le chaton (pierre au choix) est la pièce principale ; l'attache se soude
  // au cadre (rail bas pour la tige d'une puce, haut du cadre pour un crochet ou une pendante). Une paire : quantité 2.
  const dropped = earring && (cfg.drop || cfg.climb) && cfg.stage >= ST.shank ? (cfg.climb ? buildClimb : buildDrop)(cfg, mats, hoopCtx) : null;   // pendante à étages articulés (drop.js)
  if (earring && !cfg.drop && !cfg.climb && cfg.stage >= ST.shank) {
    const Eo = cfg.earring || {}, type = Eo.type || 'puce', wr = Math.max(0.35, (Eo.wire || 0.8) / 2);
    target = head;
    const L = v => v.clone().sub(G.off), fit = (mesh, name) => add(mesh, ST.shank, 'metal', name, 'shank:attache');
    // haut du cadre (comme la bélière d'un pendentif)
    let zA, yA;
    if (G.halos.length) { const h = G.halos[G.halos.length - 1]; zA = Math.min(...h.ring.map(p => p.z)) - G.haloTube * 0.4; yA = h.frameY; }
    else if (G.bezel) { zA = Math.min(...G.outline.map(p => p.z)) - G.e * 0.5; yA = G.headY - 0.25; }
    else { zA = Math.min(...G.outline.map(p => p.z)) * 0.82 * (cfg.head?.top || 1); yA = G.railY; }
    // comme la bélière (audit du 19/12/2026) : crochet ou liaison soudés au rail sans toucher la pierre, contre la paroi du serti clos
    const attR = Math.max(0.45, wr);
    if (!G.halos.length) {
      if (G.bezel) zA = Math.min(...G.outline.map(p => p.z)) - Math.max(G.e * 0.5, attR + 0.05);
      else { const q = mainP?.railAt?.(0, -1), rr = mainP?.railR ?? 0.3 + t / 2; if (q) { zA = q.z; yA = q.y; } yA -= Math.max(0, Math.min(attR - rr + 0.35, attR + rr - 0.12)); }
    }
    const A = new THREE.Vector3(0, yA, zA).add(G.off);
    const studPost = (cx, cz, yTop, label, padR = Math.max(1, G.lowR + 0.45)) => {   // tige Ø 0,8 × 11 mm sur une pastille soudée (poussette du commerce)
      const pad = new THREE.Mesh(new THREE.CylinderGeometry(padR, padR, 0.5, 32), metal); pad.position.set(cx, yTop - 0.15, cz); fit(pad, 'Pastille de la tige');
      fit(rod(new THREE.Vector3(cx, yTop - 0.3, cz), new THREE.Vector3(cx, yTop - 11, cz), 0.4, metal), label || 'Tige de puce');
    };
    if (type === 'puce') studPost(0, 0, G.lowY, 'Tige de puce');
    else if (type === 'dormeuse') {                      // crochet (dormeuse) : monte au-dessus de la pierre, passe derrière l'oreille, redescend
      const h = Math.max(6, Eo.hook || 12), pts = [];
      for (let i = 0; i <= 40; i++) {
        const u = i / 40;
        const yz = u < 0.35 ? [0, -h * 0.6 * (u / 0.35)] : u < 0.7 ? (() => { const a = (u - 0.35) / 0.35 * Math.PI; return [-(1 - Math.cos(a)) * 3, -h * 0.6 - Math.sin(a) * 3]; })() : [-6, -h * 0.6 + (u - 0.7) / 0.3 * h * 0.9];
        pts.push(L(new THREE.Vector3(0, A.y + yz[0], A.z + 0.3 + yz[1])));
      }
      fit(tube(pts, wr, metal), 'Crochet de dormeuse');
      if (Eo.lever) fit(rod(pts[40], pts[24], wr * 0.8, metal), 'Fermoir de dormeuse');
    } else if (type === 'pendante') {                    // tête (bille ou petite pierre en serti clos) + liaison + pierre principale suspendue
      const len = Math.max(2, Eo.len ?? 8), topD = Math.max(2, Eo.topD ?? 3.5), zTop = A.z - len - topD / 2;
      const Tc = new THREE.Vector3(0, A.y, zTop);
      if ((Eo.top || 'pierre') === 'bille') fit(ball(L(Tc), topD / 2, metal), 'Bille');
      else {                                             // petite pierre en serti clos, face vers +Y
        const cup = new THREE.Mesh(new THREE.CylinderGeometry(topD / 2 + 0.35, topD / 2 * 0.7, topD * 0.55, 32), metal); cup.position.copy(L(Tc)).add(new THREE.Vector3(0, -topD * 0.2, 0)); fit(cup, 'Serti clos de la tête');
        const st = mats.stone(roundGeo(topD), gemById(Eo.topGem || cfg.gem), topD); st.position.copy(L(Tc)).add(new THREE.Vector3(0, topD * 0.1, 0));
        add(st, ST.shank, 'gem', 'Pierre de la tête', 'topstone'); stones.push(topD);
      }
      fit(rod(L(new THREE.Vector3(0, A.y, zTop + topD / 2 - 0.2)), L(A), Math.max(0.45, wr), metal), 'Liaison');
      studPost(0, zTop - G.off.z, A.y - topD * 0.45, 'Tige de puce', Math.max(0.8, topD * 0.3));
    }
    target = group;
  }
  // créole ornée : breloque suspendue en bas de la créole (anneau + petite pierre en serti clos)
  if (hoop && cfg.charm?.on && cfg.stage >= ST.motif) hoopCharm(cfg, mats, hoopCtx, hoop);
  else if (cfg.jewel === 'creole' && cfg.charm?.on && shank.length && cfg.stage >= ST.motif) {
    const C = cfg.charm, d = Math.max(2, C.d ?? 4), f = shank[0], p = f(Math.PI), yb = (p.dy || 0) - (p.r + p.b), rj = Math.max(1, d * 0.35);
    const jc = new THREE.Vector3(0, yb - rj + 0.2, p.z);
    add(new THREE.Mesh(new THREE.TorusGeometry(rj, 0.35, 12, 36).translate(jc.x, jc.y, jc.z), metal), ST.motif, 'metal', 'Anneau de la breloque', 'charm');
    const c = new THREE.Vector3(0, jc.y - rj - d / 2 - 0.1, p.z);
    const cup = new THREE.Mesh(new THREE.CylinderGeometry(d / 2 + 0.35, d / 2 * 0.7, d * 0.55, 32).rotateX(Math.PI / 2), metal); cup.position.copy(c).add(new THREE.Vector3(0, 0, -d * 0.2)); add(cup, ST.motif, 'metal', 'Serti de la breloque', 'charm');
    const st = mats.stone(roundGeo(d), gemById(C.gem || cfg.gem), d); st.position.copy(c).add(new THREE.Vector3(0, 0, d * 0.1)); st.rotation.x = Math.PI / 2;
    add(st, ST.motif, 'gem', 'Pierre de la breloque', 'charmstone'); stones.push(d);
  }
  // corps facetté (audit du 19/12/2026) : le dessus est un pan plat de l'hexagone (0,87 × la demi-hauteur) et le tour est fait
  // de 30 facettes planes (corde plus basse que le cercle entre deux arêtes) ; avec le cercle nominal, pierres, grains et
  // barrettes du pavé restaient au-dessus du métal (flottants, ou fichier de fonte en plusieurs morceaux)
  const facetK = th => { if (style !== 'facette') return 1; const st = 2 * Math.PI / 30, k = Math.floor((th + Math.PI) / st), mid = -Math.PI + (k + 0.5) * st; return Math.cos(st / 2) / Math.cos(th - mid); };
  const topB = p => style === 'facette' ? p.b * Math.sin(Math.PI / 3) : p.b;
  const surf = (f, th) => { if (f.at) { const q = f.at(th); return { p: f(th), n: q.n, top: q.top }; } const p = f(th), n = new THREE.Vector3(Math.sin(th), Math.cos(th), 0); return { p, n, top: n.clone().multiplyScalar((p.r + topB(p)) * facetK(th)).add(new THREE.Vector3(p.dx, p.dy, p.z)) }; };
  // point du dessus du corps décalé de z sur la largeur : sur un profil bombé (demi-jonc, couteau, rond) le métal
  // retombe vers les bords, un grain ou une pierre posés « à plat » à côté du milieu resteraient en l'air
  const topV = (p, z) => {                            // hauteur du dessus du profil au décalage z (bornée à la largeur)
    const prof = style === 'facette' ? 'facette' : cfg.profile, zc = Math.max(-p.a * 0.9, Math.min(p.a * 0.9, z));
    let best = null; for (let i = 0; i <= 96; i++) { const [u, v] = profileMix(prof, i / 96 * Math.PI, p.a, p.b, p.flat); if (!best || Math.abs(u - zc) < Math.abs(best[0] - zc)) best = [u, v]; }
    return [zc, best[1]];
  };
  const surfAt = (f, th, z) => {
    const { p, n, top } = surf(f, th), [zc, v] = topV(p, z);
    if (f.at) return top.clone().addScaledVector(n, v - p.b).add(new THREE.Vector3(0, 0, zc));
    return n.clone().multiplyScalar((p.r + v) * facetK(th)).add(new THREE.Vector3(p.dx, p.dy, p.z + zc));
  };

  // ---------- Chatons ajoutés sur le corps (posés sur le corps simple) ----------
  // toi et moi : deux chatons sur les extrémités croisées du corps
  const sides = !shank.length ? (pendant && !medal ? (cfg.sides || []) : []) : style === 'toi-et-moi' && !(cfg.sides || []).length
    ? [{ th: -0.3, d: cfg.center * 0.8, cut: cfg.cut, gem: cfg.gem, label: 'Chaton 1' }, { th: 0.3, d: cfg.center * 0.8, cut: cfg.cut2 || cfg.cut, gem: cfg.gem2 || cfg.gem, label: 'Chaton 2' }]
    : !openR ? (cfg.sides || []) : (cfg.sides || []).map(x => ({ ...x, th: x.end === 0 ? openR.th0 + openR.ins[0] : x.end === 1 ? openR.th1 - openR.ins[1] : openR.at(x.th || 0) }));
  sides.forEach((Sd, k) => {
    if (!shank.length) {                                 // pendentif (phase 5) : pierres libres autour de la pierre, à plat, reliées au cadre
      const S = stoneInfo(Sd.cut || 'rond', Sd.d), pd = S.pav, rMain = Math.max(...G.outline.map(p => Math.hypot(p.x, p.z))) + (G.halos.length ? G.halos.length * (cfg.haloStone + 0.4) : 0);
      const th = Sd.th || 0, rr = rMain + Math.max(S.w, S.L) / 2 + 0.5, dir = new THREE.Vector3(Math.sin(th), 0, -Math.cos(th));
      const g = new THREE.Group(); g.quaternion.copy(rotQ(Sd.rot));
      g.position.copy(dir.clone().multiplyScalar(rr)).add(new THREE.Vector3(G.off.x, G.railY - 0.35 - pd, G.off.z)).add(new THREE.Vector3(...(Sd.off || [0, 0, 0]))); group.add(g); target = g;
      const flat = pd < 0.15 * (S.w + S.L) / 2 && S.cut.style !== 'pearl', railD = flat ? Math.max(0.75, pd + 0.1) : 0.45 * pd, girdleY = pd + (flat ? 1.2 : 0.35) + t, outline = byAngle(S.poly, 64).map(p => new THREE.Vector3(p[0] * S.w / 2, 0, p[1] * S.L / 2));
      chaton({ id: 'side' + (k + 1), stage: ST.side, label: Sd.label || `Pierre ${k + 2}`, S, gem: Sd.gem || cfg.gem, setting: Sd.setting || 'griffes', prongs: Sd.prongs || 4, girdleY,
        lowY: -0.2, lowR: Math.min(S.w, S.L) * 0.22 * (Sd.bottom || 1), railY: girdleY - railD, outline, t, H: flat ? { ...Sd, top: 1.24 * (Sd.top || 1) } : Sd, top: 0, e: Math.max(0.4, 0.06 * S.w) }, mats, add);
      target = group;
      // barrette jusqu'au rail (ou au halo) de la pierre principale
      g.updateMatrixWorld(true);
      const from = new THREE.Vector3(0, girdleY - railD, 0).applyMatrix4(g.matrixWorld), to = dir.clone().multiplyScalar(rMain * 0.86).add(new THREE.Vector3(G.off.x, G.railY, G.off.z));
      add(rod(from, to, 0.42 + t / 2, metal), ST.side, 'metal', (Sd.label || `Pierre ${k + 2}`) + ' · barrette', `side${k + 1}:barrette`);
      stones.push(Sd.d); return;
    }
    // sur un corps à deux branches, le chaton se pose à cheval sur les deux
    const tops = shank.map(f => surf(f, Sd.th)), n = tops[0].n, top = tops.reduce((m, q) => m.add(q.top), new THREE.Vector3()).multiplyScalar(1 / tops.length);
    const span = tops.length > 1 ? tops[0].top.distanceTo(tops[1].top) / 2 + 0.25 : 0;
    const S = stoneInfo(Sd.cut || 'rond', Sd.d), pd = S.pav;
    const g = new THREE.Group(); g.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), n).premultiply(rotQ(Sd.rot));
    g.position.copy(top).add(new THREE.Vector3(...(Sd.off || [0, 0, 0]))); group.add(g); target = g;
    // dos plat (cabochon, rose) : rail au-delà du bord et sous la pierre, sinon son siège tranche le rail et le chaton sort en plusieurs morceaux
    const flat = pd < 0.15 * (S.w + S.L) / 2 && S.cut.style !== 'pearl', girdleY = pd + (flat ? 1.2 : 0.35) + t, outline = byAngle(S.poly, 64).map(p => new THREE.Vector3(p[0] * S.w / 2, 0, p[1] * S.L / 2));
    chaton({ id: 'side' + (k + 1), stage: ST.side, label: Sd.label || `Chaton ${k + 2}`, S, gem: Sd.gem || cfg.gem, setting: Sd.setting || 'griffes', prongs: Sd.prongs || 4, girdleY,
      lowY: -0.2, lowR: Math.max(span, Math.min(S.w, S.L) * 0.22 * (Sd.bottom || 1)), railY: girdleY - (flat ? Math.max(0.75, pd + 0.1) : 0.45 * pd), outline, t, H: flat ? { ...Sd, top: 1.24 * (Sd.top || 1) } : Sd, top: 0, e: Math.max(0.4, 0.06 * S.w) }, mats, add);
    stones.push(Sd.d); target = group;
  });

  // ---------- Chevalière : plateau posé sur le corps (suit les déplacements de la tête) ----------
  let sg = null;
  if (mode === 'chevaliere') {
    target = head; sg = signet(cfg, G, mats, add, ST); target = group;
    stones.push(...sg.stones); headR = sg.outerR;
  }
  head.updateMatrixWorld(true);
  const engr = [];                                       // gravures : traitées à la fin, une fois tout le métal en place

  // ---------- Motifs et éléments ajoutés (feuilles, fleurs, volutes…) ----------
  // jonc décoré partout (phase 4) : E.repeat = n copies réparties sur tout le tour (même réglages, même sélection)
  const doElem = (E, k) => {
    if (openR && !isEngraving(E.type)) { const D = { ...(MOTIF_DEFAULTS[E.type] || {}), ...E }, i = Math.max(D.size || 3, D.width || 0, D.length || 0, D.sizeRing ? (D.size || 2) + 2 * D.sizeRing + 1 : 0, (D.size || 1.4) * (D.count && !D.sizeRing ? D.count : 1) + 0.6) / 2 / G.rin + 0.9 / G.rin, q = openR.at(E.th || 0); E = { ...E, th: Math.max(openR.th0 + i, Math.min(openR.th1 - i, q)) }; }   // rien ne se pose dans l'ouverture
    if (ST.motif > cfg.stage) return;
    if (isEngraving(E.type)) { engr.push([E, k]); return; }
    if (E.type === 'fil') {                              // fil dessiné au doigt sur la bague (mode Dessin, sur la bague 3D)
      const m = wireMesh(E, metal); if (!m) return;
      const o = E.off || [0, 0, 0]; m.geometry.computeBoundingBox(); const c = m.geometry.boundingBox.getCenter(new THREE.Vector3());
      if (E.rot3) { m.geometry.translate(-c.x, -c.y, -c.z); m.geometry.applyQuaternion(rotQ(E.rot3)); m.geometry.translate(c.x, c.y, c.z); }
      m.position.set(o[0], o[1], o[2]);
      add(m, ST.motif, 'metal', E.label || 'Fil dessiné', `elem:${k + 1}`);
      return;
    }
    // pendentif (phase 5) : motif posé à plat autour de la pierre (ou sur la médaille), au point (px, pz) du plan du pendentif
    const onPend = !shank.length && pendant && E.on !== 'plateau';
    if (!shank.length && !(E.on === 'plateau' && sg) && !onPend) return;
    // posé sur le plateau de la chevalière (pierres au détail, motifs) : à plat sur le dessus du plateau,
    // au point (px, z) ; un cylindre de rayon immense enroule le motif sans le courber
    const onPlate = E.on === 'plateau' && sg;
    let tops = onPlate || onPend ? [] : shank.map(f => surf(f, E.th || 0));
    // pierre d'ornement sur un corps à plusieurs branches : sertie dans le métal d'une seule branche (côté choisi
    // par le décalage le long du doigt), sans pont jusqu'à l'autre — un pavé est fondu dans le métal, une tige ne sert à rien
    const stoneOnly = /^pierre-|^rang-pierres$/.test(E.type || '');
    // (double anneau : ses deux joncs ne tiennent que par ce pont, il reste)
    if (stoneOnly && tops.length > 1 && style !== 'double') { const byZ = [...tops].sort((p, q) => p.top.z - q.top.z); tops = [(E.z || 0) < 0 ? byZ[0] : byZ[byZ.length - 1]]; }
    let pp = null;
    if (onPend) {                                         // position par défaut : autour de la pierre, à l'angle th (0 = en haut)
      const rMain = medal ? 0 : Math.max(...G.outline.map(p => Math.hypot(p.x, p.z))) + (G.halos.length ? G.halos.length * (cfg.haloStone + 0.4) : 0);
      const rr = medal ? 0 : rMain + ({ ...(MOTIF_DEFAULTS[E.type] || {}), ...E }.size || 4) / 2 * 0.8, th = E.th || 0;
      pp = [E.px ?? Math.sin(th) * rr, E.pz ?? -Math.cos(th) * rr];
    }
    const top = onPlate ? new THREE.Vector3(E.px || 0, sg.yTop, 0).applyMatrix4(head.matrixWorld) : onPend ? new THREE.Vector3(G.off.x + pp[0], pendPlaneY, G.off.z + pp[1]) : tops.reduce((m, q) => m.add(q.top), new THREE.Vector3()).multiplyScalar(1 / tops.length);
    const p0 = shank.length ? shank[0](E.th || 0) : { dx: 0, dy: 0 }, c = new THREE.Vector3(p0.dx || 0, p0.dy || 0, 0);
    const at = onPlate ? { R: 1e4, phi: 0, dx: E.px || 0, dy: sg.yTop - 1e4, z0: 0 } : onPend ? { R: 1e4, phi: 0, dx: top.x, dy: pendPlaneY - 1e4, z0: top.z } : hoop ? (q => ({ R: q.R, phi: q.phi, dx: q.c.x, dy: q.c.y, z0: top.z }))(hoop.f.at(E.th || 0)) : { R: Math.hypot(top.x - c.x, top.y - c.y), phi: E.th || 0, dx: c.x, dy: c.y, z0: top.z };
    const name = E.label || `Élément ${k + 1}`;
    // déplacement et rotation libres (flèches X, Y, Z et anneaux du gizmo), autour du point de pose
    const pivot = top.clone().add(new THREE.Vector3(0, 0, E.z || 0));
    const free = new THREE.Matrix4().makeTranslation(...pivot.clone().add(new THREE.Vector3(...(E.off || [0, 0, 0]))).toArray())
      .multiply(new THREE.Matrix4().makeRotationFromQuaternion(rotQ(E.rot3))).multiply(new THREE.Matrix4().makeTranslation(...pivot.clone().negate().toArray()));
    for (const p of placeMotif(motifParts(E, mats), E, at)) {
      if (onPlate) p.obj.applyMatrix4(head.matrixWorld);
      p.obj.applyMatrix4(free);
      add(p.obj, ST.motif, p.kind, `${name} · ${p.name.split(' · ').pop()}`, `elem:${k + 1}`);
      if (p.stone) stones.push(p.stone);
    }
    // corps à plusieurs branches : un pont sous le motif les relie, le motif ne tombe pas dans l'écart
    if (tops.length > 1) {
      const sink = q => q.top.clone().addScaledVector(q.n, -0.2).add(new THREE.Vector3(0, 0, Math.sign(q.top.z - top.z) * 0.2));   // dépasse de 0,25 mm : le motif s'y soude
      add(rod(sink(tops[0]), sink(tops[1]), 0.45 + t / 2, metal), ST.motif, 'metal', `${name} · pont`, `elem:${k + 1}`);
    }
  };
  (cfg.elements || []).forEach((E, k) => {
    doElem(E, k);
    const n = Math.min(36, E.repeat | 0);
    if (n > 1 && !isEngraving(E.type) && E.type !== 'fil') for (let j = 1; j < n; j++) doElem({ ...E, th: (E.th || 0) + j * 2 * Math.PI / n, label: (E.label || '') + ` (${j + 1}/${n})` }, k);
  });

  // ---------- 3. Pierres de décoration ----------
  const acCut = cutById(cfg.accentCut || 'rond');
  const accentGeo = d => { const k = acCut.id + d; if (!geoCache.has(k)) geoCache.set(k, gemGeometry(acCut, d)); return geoCache.get(k); };
  const accentObj = d => mats.stone(accentGeo(d), accent, d);
  const haloDone = [];                                 // pierres des halos déjà posées (un 2e halo ne touche pas le 1er)
  for (const h of G.halos) {
    // anti-collision : à la pointe d'une poire ou d'une marquise, le contour du halo se resserre ; une pierre qui en
    // toucherait une autre déjà posée n'est pas posée
    const d = cfg.haloStone, pts = [];
    for (const p of along(h.ring, d + 0.14).map(h.clear)) if (pts.every(q => q.distanceTo(p) >= d + 0.1) && haloDone.every(q => q.distanceTo(p) >= d + 0.1)) pts.push(p);
    haloDone.push(...pts);
    target = head;
    pts.forEach((p, i) => {
      const hs = accentObj(d); hs.position.copy(p);
      const q0 = pts[(i + 1) % pts.length]; hs.rotation.y = -Math.atan2(q0.z - p.z, q0.x - p.x);   // princesses / baguettes alignées sur le halo
      add(hs, 3, 'gem', 'Pierre de halo', `halostone:${i}`); stones.push(d);
      const q = pts[(i + 1) % pts.length];
      // grain entre deux pierres, ramené sur le contour du halo (une pierre retirée dans un coin éloigne les voisines)
      const mid = p.clone().lerp(q, 0.5), on = h.ring.reduce((b, r) => (r.distanceToSquared(mid.clone().setY(r.y)) < b.distanceToSquared(mid.clone().setY(b.y)) ? r : b), h.ring[0]);
      add(ball(on.clone().setY(h.stoneY + 0.1), 0.22, metal), 3, 'metal', 'Grain de halo', 'halograin');
    });
    target = group;
  }
  const paved = [];                                   // centres des pierres de pavé déjà posées
  const full = style === 'eternite';                  // alliance : tout le tour
  if ((cfg.pave || full) && !hooped && !rows.length) {                // créole : ses rangs de pierres sont posés par hoop.js
    const micro = cfg.accent === 'micro', star = cfg.accent === 'etoile', d = micro ? 0.8 : acCut.id === 'baguette' ? cfg.paveStone * 0.6 : cfg.paveStone;
    const step = d + (acCut.id === 'rond' ? 0.1 : 0.02), arc = step / (G.rin + cfg.topT + t);
    const rows = micro ? [-0.42, 0.42] : [0];
    for (const f of shank.slice(0, style === 'torsade' || style === 'tresse' ? 1 : shank.length)) for (const side of full ? [1] : [-1, 1]) {
      let th = full ? -Math.PI + 0.001 : 0.05;
      if (tens) th = Math.max(th, tens.th + 0.12);
      if (!full) while (th < 1.2) { const q = surf(f, side * th).top; if (Math.hypot(q.x - G.off.x, q.z - G.off.z) - d / 2 > headR + 0.25) break; th += 0.01; }
      const end = full ? Math.PI - arc / 2 : 1.05;
      const free = x => sides.every(Sd => Math.abs(x - Sd.th) * (G.rin + cfg.topT) > Sd.d / 2 + d / 2 + 0.6)
        && (cfg.elements || []).every(E => Math.abs(x - (E.th || 0)) * (G.rin + cfg.topT) > ({ ...(MOTIF_DEFAULTS[E.type] || {}), ...E }.size || 3) / 2 + d / 2 + 0.4)
        && (!openR || Math.abs(x) > openR.half + 2 / G.rin);
      const list = []; for (; th < end; th += arc) if (free(side * th)) list.push(side * th);
      list.forEach((th, i) => {
        const { n, top } = surf(f, th);
        for (const zr of rows) {
          // anti-collision (Drakon « Gems Collisions ») : une pierre qui toucherait une pierre déjà posée
          // (branches d'un corps fendu qui se rejoignent, deux rangs du micro-pavé) n'est pas posée
          const at = (micro ? surfAt(f, th, zr) : top.clone()).addScaledVector(n, star ? -accentGeo(d).userData.crown - 0.02 : -0.12 * d);
          if (paved.some(q => q.distanceTo(at) < d + 0.08)) continue;
          paved.push(at);
          const s = accentObj(d);
          // serti étoilé : pierre affleurante, table au niveau du métal
          s.position.copy(at); s.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), n);
          add(s, 3, 'gem', 'Pierre d’accompagnement', `pavestone:${stones.length}`); stones.push(d);
          if (star) {                                     // métal rabattu autour de la pierre + 6 rayons gravés
            const S0 = surf(f, th), half = S0.p.a;        // demi-largeur du corps ici : les rayons restent dans le métal
            const drop = u => 0.06 + 0.5 * (Math.min(1, Math.abs(u) / half)) ** 2.2;   // le dessus bombé descend vers les bords
            const ringM = new THREE.Mesh(new THREE.TorusGeometry(d / 2 + 0.02, 0.09, 8, 32), metal); ringM.position.copy(top).addScaledVector(n, -0.06); ringM.quaternion.setFromUnitVectors(new THREE.Vector3(0, 0, 1), n);
            add(ringM, 3, 'metal', 'Serti étoilé', 'grain');
            const t1 = new THREE.Vector3(Math.cos(th), -Math.sin(th), 0), t2 = new THREE.Vector3(0, 0, 1);
            for (let k = 0; k < 6; k++) {
              const a = k * Math.PI / 3, dr = t1.clone().multiplyScalar(Math.cos(a)).addScaledVector(t2, Math.sin(a));
              const dist = Math.min(d / 2 + 0.25, Math.abs(Math.sin(a)) > 0.1 ? (half - 0.2) / Math.abs(Math.sin(a)) : 9), len = Math.max(0.2, Math.min(0.5, 2 * (dist - d / 2)));
              const ray = new THREE.Mesh(new THREE.BoxGeometry(len, 0.1, 0.08), mats.facetMetal);
              // rayon gravé, affleurant dans le métal : il suit la surface du corps dans le sens du tour (avant, il partait tout
              // droit dans le plan tangent et décollait du métal là où le corps se courbe fort — cathédrale, torsade ; audit du 19/12/2026)
              const S2 = surf(f, th + Math.cos(a) * dist / Math.max(1, S0.p.r + topB(S0.p)));
              ray.position.copy(S2.top).addScaledVector(t2, Math.sin(a) * dist).addScaledVector(S2.n, -drop(Math.sin(a) * dist));
              ray.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(dr, n, dr.clone().cross(n)));
              add(ray, 3, 'metal', 'Serti étoilé', 'grain');
            }
          }
        }
        const mids = [th - side * arc / 2]; if (i === list.length - 1 && !full) mids.push(th + side * arc / 2);
        for (const mth of mids) {
          const q = surf(f, mth).top;
          if (cfg.accent === 'barrette') add(rod(q.clone().add(new THREE.Vector3(0, 0, -d / 2 - 0.1)), q.clone().add(new THREE.Vector3(0, 0, d / 2 + 0.1)), 0.16, metal), 3, 'metal', 'Barrette', 'grain');
          else if (cfg.accent !== 'rail' && !star) for (const zz of micro ? [-0.84, 0, 0.84] : [-0.38, 0.38]) add(ball(surfAt(f, mth, zz), micro ? 0.2 : 0.25, metal), 3, 'metal', 'Grain', 'grain');
        }
      });
      if (cfg.accent === 'rail' && list.length) {     // deux murets le long des pierres
        const a0 = Math.min(list[0], list[list.length - 1]) - arc / 2, a1 = Math.max(list[0], list[list.length - 1]) + arc / 2;
        for (const zz of [-1, 1]) {
          const fr = th => { const p = f(th), [zc, v] = topV(p, zz * (d / 2 + 0.12)); return { ...p, a: 0.16 + t / 4, b: 0.3, r: p.r + Math.min(p.b, v + 0.12) + 0.05, z: p.z + zc }; };   // muret posé sur le métal, même bombé
          add(new THREE.Mesh(sweep(fr, 'confort', full ? {} : { th0: a0, th1: a1, closed: false, N: 80, M: 16 }), metal), 3, 'metal', 'Rail', 'grain');
        }
      }
    }
  }
  // ---------- Évidement intérieur (Drakon « Hollow Ring ») : moins de métal, parois d'épaisseur choisie ----------
  // Un canal ouvert côté doigt est creusé dans le corps (et sous le plateau d'une chevalière), en gardant la paroi
  // e sur le dessus et les côtés ; pas sous le chaton d'une bague (il y prend appui), seulement là où le corps est assez épais.
  let hollowed = 0;
  if (cfg.hollow?.on && engraveReady() && cfg.stage >= ST.shank) {
    const e = Math.max(0.5, cfg.hollow.wall || 0.8), lim = mode === 'chevaliere' ? 0.04 : 0.55;
    group.updateMatrixWorld(true);
    shank.forEach((f, bi) => {
      const ok = th => { const p = f(th); return p.b - e >= 0.25 && p.a - e >= 0.25; };
      // toutes les plages d'angles où le corps est assez épais et large (dessous d'une bague, épaules d'une chevalière…)
      const segs = []; let cur = null;
      for (let th = lim; th <= 2 * Math.PI - lim + 1e-9; th += 0.02) {
        if (ok(th)) { if (!cur) cur = [th, th]; else cur[1] = th; } else if (cur) { segs.push(cur); cur = null; }
      }
      if (cur) segs.push(cur);
      const ranges = segs.filter(([x, y]) => y - x >= 0.3);
      if (!ranges.length) return;
      // chambre : le profil du corps rentré de e partout (parois égales), puis une fente qui l'ouvre côté doigt
      // (assez étroite pour garder e de métal là où le profil s'arrondit vers l'intérieur)
      const eTop = th => e + (mode === 'chevaliere' ? Math.max(0, 1.3 - e) * smooth(1 - Math.abs(Math.atan2(Math.sin(th), Math.cos(th))) / 0.7) : 0);   // dessus du plateau plus épais (gravure)
      const room = th => { const p = f(th); return { ...p, a: p.a - e, b: Math.max(0.1, p.b - eTop(th)) }; };
      const slot = th => { const p = f(th), inner = p.r - p.b - 0.6; return { ...p, a: Math.max(0.12, 0.45 * (p.a - e)), b: (p.r - inner) / 2, r: (p.r + inner) / 2 }; };
      try {
        // tout le tour possible (chevalière massive) : chambre fermée sur elle-même, sans cloison sous le plateau
        const full = mode === 'chevaliere' && ranges.length === 1 && ranges[0][0] <= lim + 0.03 && ranges[0][1] >= 2 * Math.PI - lim - 0.03;
        const opts = full ? [{ N: 200, M: 24 }] : ranges.map(([x, y]) => ({ th0: x, th1: y, closed: false, N: Math.max(24, Math.round((y - x) * 45)), M: 24 }));
        const cutter = CSGunion(opts.flatMap(opt => [solidOf(sweep(room, cfg.profile, opt)), solidOf(sweep(slot, 'carre', opt))])), key = 'hollow' + JSON.stringify([e, ranges, bi]);
        for (const p of parts) {
          if (p.kind !== 'metal' || !(p.tag === `shank:${bi + 1}` || p.tag === 'plateau')) continue;
          p.mesh.updateWorldMatrix(true, false);
          const mw = p.mesh.matrixWorld.clone(), out = carve(p.mesh.geometry.clone().applyMatrix4(mw), cutter, key);
          if (out) { p.mesh.geometry = out.applyMatrix4(mw.invert()); hollowed++; }
        }
        free(cutter);
      } catch (err) { /* évidement impossible ici : la bague reste pleine */ }
    });
  }

  // ---------- Gravures : calque d'aperçu, puis incrustation réelle (« Graver ») ----------
  // Réactivité (demande de Sébastien, 01/12/2026 : « l'app devient super lente avec les calques ») :
  //  - un calque déjà calculé est repris de la mémoire (même dessin, même surface → même maillage, à pleine finesse) ;
  //  - cfg.preview = k : la gravure k, même gravée, est montrée en calque (pendant qu'on la fait glisser au gizmo),
  //    le métal n'est creusé qu'au lâcher ;
  //  - ring.redoCalque(E, k) : refait ce seul calque sans reconstruire la bague.
  // ---- « Posé partout » (demande de Sébastien, 01/12/2026 : graver où il veut, flancs, côtés, épaules…) ----
  // Le calque est un projecteur : un plan orienté au gizmo (flèches X/Y/Z, trois anneaux), projeté le long de sa normale
  // sur le métal (corps, plateau, bélière) qu'il épouse. Point de départ : le plateau, ou le dessus de l'anneau à E.th.
  let metalBVH = null, metalSig = null;
  const metalKey = () => metalSig || (metalSig = JSON.stringify({ ...cfg, select: 0, preview: 0, elements: (cfg.elements || []).filter(x => x.engraved && isEngraving(x.type)) }));
  const metalHitter = () => {
    if (metalBVH) return metalBVH;
    const pos = [];
    for (const p of parts) {
      if (p.kind !== 'metal' || !(p.tag === 'plateau' || p.tag.startsWith('shank:') || p.tag.endsWith(':main') || p.tag === 'head')) continue;
      p.mesh.updateWorldMatrix(true, false);
      const g = p.mesh.geometry.index ? p.mesh.geometry.toNonIndexed() : p.mesh.geometry, a = g.attributes.position, v = new THREE.Vector3();
      for (let i = 0; i < a.count; i++) { v.fromBufferAttribute(a, i).applyMatrix4(p.mesh.matrixWorld); pos.push(v.x, v.y, v.z); }
    }
    if (!pos.length) return (metalBVH = { hit: () => null });
    const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3));
    const bvh = new MeshBVH(g), ray = new THREE.Ray();
    return (metalBVH = { hit: (o, N) => {
      ray.origin.copy(o).addScaledVector(N, 12); ray.direction.copy(N).negate();
      const h = bvh.raycastFirst(ray, THREE.DoubleSide); if (!h || h.distance > 30) return null;
      const n = h.face.normal.clone(); if (n.dot(N) < 0) n.negate();
      return { p: h.point.clone(), n, d: h.distance - 12 };
    } });
  };
  const libreSurf = E => {
    const B = new THREE.Vector3(), Q0 = new THREE.Quaternion();
    if (E.th == null && sg) { B.set(0, sg.yTop, 0).applyMatrix4(head.matrixWorld); Q0.setFromRotationMatrix(new THREE.Matrix4().extractRotation(head.matrixWorld)); }
    else if (shank.length) { const th = E.th || 0, p = shank[0](th); B.set((p.dx || 0) + Math.sin(th) * (p.r + p.b), (p.dy || 0) + Math.cos(th) * (p.r + p.b), p.z + (E.z || 0)); Q0.setFromAxisAngle(new THREE.Vector3(0, 0, 1), -th); }
    else {                                             // pendentif, dessin, tennis, gourmette : au-dessus du métal (la plaque d'une gourmette)
      const b = new THREE.Box3(); parts.forEach(p => { if (p.kind === 'metal') b.expandByObject(p.mesh); });
      if (b.isEmpty()) b.setFromObject(head);
      B.set((b.min.x + b.max.x) / 2, b.max.y, (b.min.z + b.max.z) / 2);
    }
    const o = E.off || [0, 0, 0], Q = rotQ(E.rot3).multiply(Q0);
    const P = B.add(new THREE.Vector3(o[0], o[1], o[2])), N = new THREE.Vector3(0, 1, 0).applyQuaternion(Q);
    // seule la face tournée vers le calque compte : un rayon qui passe à côté du métal ne va pas se poser de l'autre côté de l'anneau
    const H = metalHitter(), c = H.hit(P, N), d0 = c ? c.d : 0, hit = q => { const h = H.hit(q, N); return h && Math.abs(h.d - d0) < 2.5 ? h : null; };
    return { kind: 'libre', P, N, U: new THREE.Vector3(1, 0, 0).applyQuaternion(Q), W: new THREE.Vector3(0, 0, 1).applyQuaternion(Q), hit, d0 };
  };
  const engrave1 = (E, k) => {
    let on = E.on || (sg ? 'plateau' : 'anneau');
    const tag = `elem:${k + 1}`, name = E.label || (E.type === 'texte' ? 'Texte gravé' : 'Gravure');
    // Plateau → corps de la bague (demande de Sébastien) : l'anneau bleu (rotation autour du doigt) ou la flèche verte
    // tirée vers le bas fait descendre le calque du plateau sur le corps, où il continue de glisser sur le métal.
    const r3 = E.rot3 || [0, 0, 0], o3 = E.off || [0, 0, 0];
    if (on === 'plateau' && sg && shank.length && (Math.abs(r3[2]) >= 1 || o3[1] < -0.5)) {
      const R = shank[0](0).r + shank[0](0).b, x = (E.px || 0) + o3[0], down = Math.max(0, -o3[1]);
      const th = -r3[2] * Math.PI / 180 + (down ? (x < 0 ? -1 : 1) * down / R : 0);
      E = { ...E, on: 'anneau', th, px: 0, off: [0, 0, o3[2]], rot3: [r3[0], r3[1], 0] }; on = 'anneau';
    }
    if (!shank.length && on !== 'plateau' && on !== 'libre') return;
    const S0 = on === 'libre' ? libreSurf(E) : on === 'plateau' && sg ? { kind: 'plateau', y: sg.yTop, M: head.matrixWorld, fit: [2 * (sg.W2 - sg.bev) * 0.9, 2 * (sg.L2 - sg.bev) * 0.9] } : { kind: on === 'interieur' ? 'interieur' : 'anneau', f: shank[0], profile: cfg.profile };
    const frame = S0.kind === 'plateau' ? sg.frameOutline : null, picked = sel.some(s => tag === s || tag.startsWith(s + ':'));
    const calque = () => {
      if (!S0) return;
      const key = JSON.stringify([E, S0.kind, S0.kind === 'libre' ? metalKey() : S0.kind === 'plateau' ? [S0.y, Array.from(S0.M.elements, x => +x.toFixed(4)), S0.fit, cfg.signet] : surfPrint(S0.f, cfg.profile)]);
      let geo = calqueCache.get(key);
      if (!geo) {
        const c = engraveSolid(E, S0, 'calque', frame); if (!c) return;
        geo = c.geo(); geo.userData.keep = true; free(c.man);
        calqueCache.set(key, geo); if (calqueCache.size > 48) calqueCache.delete(calqueCache.keys().next().value);
      } else { calqueCache.delete(key); calqueCache.set(key, geo); }      // le plus récent reste en mémoire
      add(new THREE.Mesh(geo, mats.calque || mats.sel), ST.motif, 'calque', name, tag);
    };
    try {
      if (!E.engraved || cfg.preview === k) { calque(); return; }
      if (E.relief) { const r = engraveSolid(E, S0, 'relief', frame); if (r) { add(new THREE.Mesh(r.geo(), metal), ST.motif, 'metal', name, tag); free(r.man); } return; }
      const cut = engraveSolid(E, S0, 'creux', frame); if (!cut) return;
      const bb = cut.man.boundingBox(), box = new THREE.Box3(new THREE.Vector3(...bb.min), new THREE.Vector3(...bb.max));
      let done = 0;
      for (const p of parts) {
        if (p.kind !== 'metal' || !(p.tag === 'plateau' || p.tag.startsWith('shank:') || (on === 'libre' && (p.tag.endsWith(':main') || p.tag === 'head')))) continue;
        p.mesh.updateWorldMatrix(true, false);
        const mw = p.mesh.matrixWorld.clone(), g = p.mesh.geometry.clone().applyMatrix4(mw); g.computeBoundingBox();
        if (!g.boundingBox.intersectsBox(box)) continue;
        const out = carve(g, cut.man, JSON.stringify([E, S0.y, S0.M && S0.M.elements, cfg.profile])); if (out) { p.mesh.geometry = out.applyMatrix4(mw.invert()); done++; }
      }
      free(cut.man);
      if (!done || picked) calque();                    // rien à creuser ici (gravure hors du métal) ou gravure sélectionnée : on la montre
    } catch (e) { calque(); }
  };
  group.updateMatrixWorld(true);
  for (const [E, k] of engr) {
    if (!engraveReady()) break;                         // moteur booléen pas encore chargé : la vue sera reconstruite
    engrave1(E, k);
  }
  // refait le seul calque de la gravure k (déplacement au gizmo, curseur de taille, texte…) ; false si impossible
  const redoCalque = (E, k) => {
    if (!engraveReady() || (E.engraved && cfg.preview !== k)) return false;
    const tag = `elem:${k + 1}`;
    for (let i = parts.length - 1; i >= 0; i--) if (parts[i].tag === tag && parts[i].kind === 'calque') { parts[i].mesh.removeFromParent(); parts.splice(i, 1); }
    cfg.elements = (cfg.elements || []).map((x, i) => i === k ? E : x);
    target = group; engrave1(E, k); group.updateMatrixWorld(true);
    return true;
  };
  group.updateMatrixWorld(true);
  return { group, parts, stones, G, head, headR, mode, hollowed, redoCalque, hoop: hoop && hoop.info, rows: plan && plan.info, bracelet: linked && linked.info, castPieces: linked ? linked.castPieces : hoop ? () => hoop.castPieces(parts) : dropped ? dropped.castPieces : null, drop: dropped && dropped.info, climb: !!(dropped && cfg.climb), dropUnits: dropped && dropped.units, splitGap: style === 'fendu' ? 2 * G.outline.reduce((m, q) => Math.max(m, Math.abs(q.z)), 0) * 0.82 : 0 };
}
// ---------- Contrôle des liaisons (sur les maillages réels) ----------
function worldBVH(mesh) {
  mesh.updateWorldMatrix(true, false);
  // positions seules (audit du 19/12/2026) : avec les normales, three-mesh-bvh interpole la normale au point touché et
  // plante (« normal est null ») sur un triangle aplati, ce qui arrive au sommet d'un cabochon : le contrôle des liaisons
  // s'arrêtait et l'atelier restait sur « contrôle en cours ». Les normales ne servent à rien ici (face.normal suffit).
  const M = mesh.matrixWorld.clone(), src = mesh.geometry, L = localBVH(src); let w = null;
  // repère du bijou (contrôle des sièges, épaisseurs) : préparé seulement si on le demande
  const world = () => { if (!w) { const g = bare(src); g.applyMatrix4(M); g.computeBoundingBox(); w = { g, bvh: new MeshBVH(g) }; } return w; };
  const e = M.elements, len = k => Math.hypot(e[k], e[k + 1], e[k + 2]), rigid = [0, 4, 8].every(k => Math.abs(len(k) - 1) < 1e-4);
  return { M, L, rigid, id: src.id, box: worldBox(L.g, M), get g() { return world().g; }, get bvh() { return world().bvh; } };
}
const bare = src => { const g = new THREE.BufferGeometry(); g.setAttribute('position', src.attributes.position.clone()); if (src.index) g.setIndex(src.index.clone()); else { const n = g.attributes.position.count; g.setIndex([...Array(n).keys()]); } return g; };
// Arbre de recherche de chaque géométrie, dans son propre repère : une rivière de 55 chatons identiques n'en demande qu'un (23/12/2026)
const LOCAL = new WeakMap();
function localBVH(src) { let L = LOCAL.get(src); if (!L || L.pos !== src.attributes.position || L.v !== src.attributes.position.version) { const g = bare(src); g.computeBoundingBox(); L = { g, bvh: null, pos: src.attributes.position, v: src.attributes.position.version, get tree() { if (!this.bvh) { this.bvh = new MeshBVH(g); g.boundsTree = this.bvh; } return this.bvh; } }; LOCAL.set(src, L); } return L; }
const worldBox = (g, M) => { const b = new THREE.Box3(), p = g.attributes.position, v = new THREE.Vector3(); for (let i = 0; i < p.count; i++) b.expandByPoint(v.fromBufferAttribute(p, i).applyMatrix4(M)); return b; };
const RAY_DIR = new THREE.Vector3(0.317, 0.837, 0.446).normalize(), IDENT = new THREE.Matrix4();
function inside(bvh, p) {
  const hits = bvh.raycast(new THREE.Ray(p, RAY_DIR), THREE.DoubleSide);
  return hits.length % 2 === 1;
}
/** Un sommet de A (au plus `max`, pris là où les deux pièces se côtoient) touche-t-il B ou s'y trouve-t-il ? */
function touches(A, B, eps, max = 600) {
  const rigid = B.rigid, G = rigid ? B.L.g : B.g, bvh = rigid ? B.L.tree : B.bvh, M = rigid ? B.M.clone().invert().multiply(A.M) : A.M;
  const pa = A.L.g.attributes.position, box = G.boundingBox.clone().expandByScalar(eps), v = new THREE.Vector3(), near = [], hit = {};
  for (let i = 0; i < pa.count; i++) if (box.containsPoint(v.fromBufferAttribute(pa, i).applyMatrix4(M))) near.push(v.x, v.y, v.z);
  const n = near.length / 3, step = Math.max(1, Math.ceil(n / max));
  for (let i = 0; i < n; i += step) if (bvh.closestPointToPoint(v.fromArray(near, 3 * i), hit, 0, eps * 1.001) && hit.distance <= eps) return true;
  for (let i = 0; i < n; i += step) if (inside(bvh, v.fromArray(near, 3 * i))) return true;
  return false;
}
/** Vraie intersection de triangles, dans le repère de l'une des deux pièces. */
function crosses(A, B) {
  if (A.rigid && B.rigid) return !!A.L.tree && B.L.tree.intersectsGeometry(A.L.g, B.M.clone().invert().multiply(A.M));
  return A.g.index.count < B.g.index.count ? B.bvh.intersectsGeometry(A.g, IDENT) : A.bvh.intersectsGeometry(B.g, IDENT);
}
// Deux pièces déjà comparées dans la même position l'une par rapport à l'autre (maillons d'une rivière) : réponse gardée
const PAIRS = new Map();
function contact(A, B, eps, deep) {
  let k = null;
  if (A.rigid && B.rigid) { k = `${A.id}|${B.id}|${eps}|${deep}|` + B.M.clone().invert().multiply(A.M).elements.map(x => Math.round(x * 1e4)).join(','); if (PAIRS.has(k)) return PAIRS.get(k); if (PAIRS.size > 8000) PAIRS.clear(); }
  const r = deep ? touches(A, B, eps, 5000) || touches(B, A, eps, 5000) || crosses(A, B) : touches(A, B, eps) || touches(B, A, eps);
  if (k) PAIRS.set(k, r); return r;
}
export function checkLinks(parts, eps = 0.02) {
  // Le métal doit former un seul bloc par lui-même ; une pierre ne soude rien : elle doit seulement
  // toucher ce bloc. (Avant, deux pièces qui ne se touchaient que par une pierre passaient pour reliées.)
  parts = parts.filter(p => p.kind !== 'calque');      // calque de gravure : aperçu, pas une pièce
  const W = parts.map(p => worldBVH(p.mesh)), isMetal = i => parts[i].kind === 'metal';
  const parent = parts.map((_, i) => i), find = i => parent[i] === i ? i : (parent[i] = find(parent[i]));
  const near = (i, j) => W[i].box.clone().expandByScalar(eps).intersectsBox(W[j].box);
  const metal = parts.map((_, i) => i).filter(isMetal), others = parts.map((_, i) => i).filter(i => !isMetal(i));
  for (let a = 0; a < metal.length; a++) for (let b = a + 1; b < metal.length; b++) {
    const i = metal[a], j = metal[b];
    if (find(i) === find(j) || !near(i, j)) continue;
    if (contact(W[i], W[j], eps, false)) parent[find(i)] = find(j);
  }
  // 2e passe, pour les seules pièces encore isolées : vraie intersection de triangles. Deux faces
  // planes qui se croisent sans qu'aucun sommet de l'une soit dans l'autre (feuille posée sur un
  // pont) échappent au test des sommets ; ce test-ci est plus lent, d'où la 2e passe.
  const mainOf = () => { const c = {}; metal.forEach(i => { const r = find(i); c[r] = (c[r] || 0) + 1; }); return +(Object.entries(c).sort((x, y) => y[1] - x[1])[0] || [metal[0]])[0]; };
  for (let pass = 0; pass < 3 && metal.length; pass++) {
    const main = mainOf(); let joined = false;
    for (const i of metal) {
      if (find(i) === find(main)) continue;
      for (const j of metal) if (find(i) !== find(j) && near(i, j) && contact(W[i], W[j], eps, true)) { parent[find(i)] = find(j); joined = true; }
    }
    if (!joined) break;
  }
  const main = metal.length ? find(mainOf()) : -1;
  // pierre tenue : d'abord le test rapide (sommets) contre tout le métal proche, puis seulement le test des triangles
  // (audit vitesse du 19/12/2026 : le test lent passait sur chaque pièce voisine avant d'arriver à celle qui tient la pierre)
  const held = new Set(others.filter(g => { const ms = metal.filter(i => find(i) === main && near(g, i)); return ms.some(i => contact(W[g], W[i], eps, false)) || ms.some(i => contact(W[g], W[i], eps, true)); }));
  const floating = parts.map((p, i) => ({ ...p, i })).filter(p => isMetal(p.i) ? find(p.i) !== main : !held.has(p.i));
  const blocks = new Set(metal.map(find)).size;
  return { total: parts.length, blocks, floating, W };
}

// Volume du métal par échantillonnage : un point compte s'il est dans au moins une pièce de métal
// (les chevauchements ne sont donc comptés qu'une fois).
export function metalVolume(parts, W, n = 160000) {
  const idx = parts.map((p, i) => i).filter(i => parts[i].kind === 'metal');
  const box = new THREE.Box3(); idx.forEach(i => box.union(W[i].box));
  const size = box.getSize(new THREE.Vector3()), v = new THREE.Vector3();
  let seed = 12345; const rnd = () => (seed = (seed * 1103515245 + 12345) % 2147483648) / 2147483648;
  let hit = 0;
  for (let k = 0; k < n; k++) {
    v.set(box.min.x + rnd() * size.x, box.min.y + rnd() * size.y, box.min.z + rnd() * size.z);
    for (const i of idx) if (W[i].box.containsPoint(v) && inside(W[i].bvh, v)) { hit++; break; }
  }
  const boxV = size.x * size.y * size.z, p = hit / n;
  return { volume: boxV * p, err: boxV * Math.sqrt(p * (1 - p) / n) };
}


// ---------- Rendu : un seul moteur WebGL partagé, studio photo (boîtes à lumière) ----------
function studioEnvironment() {
  const env = new THREE.Scene();
  env.add(new THREE.Mesh(new THREE.BoxGeometry(60, 60, 60), new THREE.MeshBasicMaterial({ color: 0x3a3a3e, side: THREE.BackSide })));
  const panel = (w, h, x, y, z, k) => {
    const m = new THREE.Mesh(new THREE.PlaneGeometry(w, h), new THREE.MeshBasicMaterial({ color: new THREE.Color(1, 1, 1).multiplyScalar(k), side: THREE.DoubleSide }));
    m.position.set(x, y, z); m.lookAt(0, 0, 0); env.add(m);
  };
  // couronne de boîtes à lumière autour du zénith, zénith sombre (reflet de l'appareil photo) : contraste des tables
  for (let i = 0; i < 12; i++) { const a = i / 12 * Math.PI * 2; panel(3.5, 3.5, 13 * Math.cos(a), 25, 13 * Math.sin(a), i % 3 ? 2.2 : 5); }
  panel(6, 26, -28, 6, 10, 3.5); panel(6, 26, 28, 6, -6, 2.8);
  panel(20, 4, 0, 2, 29, 2); panel(5, 5, 18, 18, 18, 8); panel(4, 4, -16, 20, -16, 7);
  let seed = 7; const rnd = () => (seed = (seed * 16807) % 2147483647) / 2147483647;
  for (let i = 0; i < 140; i++) {                     // petites lampes : étincelles dans les pierres
    const th = rnd() * Math.PI * 2, ph = 0.15 + rnd() * 1.25, r = 27, k = rnd() < 0.5 ? 0.05 : 2 + rnd() * 9, sz = 2 + rnd() * 4;
    panel(sz, sz, r * Math.sin(ph) * Math.cos(th), r * Math.cos(ph), r * Math.sin(ph) * Math.sin(th), k);
  }
  const floor = new THREE.Mesh(new THREE.PlaneGeometry(60, 60), new THREE.MeshBasicMaterial({ color: 0x9a9a9a }));
  floor.rotation.x = -Math.PI / 2; floor.position.y = -29; env.add(floor);
  return env;
}
let shared = null;
function renderer() {
  if (shared) return shared;
  const r = new THREE.WebGLRenderer({ antialias: true, alpha: true, preserveDrawingBuffer: true });
  // rendu logiciel (émulateur Android des captures, SwiftShader) : pas de transmission sur les perles de collier,
  // qui fait tomber l'émulateur — sur un vrai téléphone ou une tablette, rien ne change
  try { const gl = r.getContext(), dbg = gl.getExtension('WEBGL_debug_renderer_info'); const name = String(gl.getParameter(dbg ? dbg.UNMASKED_RENDERER_WEBGL : gl.RENDERER));
    globalThis.__softGL = /swiftshader|llvmpipe|softpipe|emulator|translator/i.test(name); } catch (e) { globalThis.__softGL = false; }
  r.setPixelRatio(2); r.toneMapping = THREE.ACESFilmicToneMapping; r.toneMappingExposure = 1.0; r.outputColorSpace = THREE.SRGBColorSpace;
  const studio = studioEnvironment();
  const pm = new THREE.PMREMGenerator(r), env = pm.fromScene(studio, 0.02, 0.1, 100, { size: 512 }).texture; pm.dispose();
  const cubeRT = new THREE.WebGLCubeRenderTarget(512, { type: THREE.HalfFloatType }); new THREE.CubeCamera(0.1, 100, cubeRT).update(r, studio);
  return (shared = { r, env, cube: cubeRT.texture });
}
// canvas : <canvas> 2D visible ; draw(camera) rend dans le moteur partagé puis recopie l'image.
export function makeView(canvas, w, h, { metal = 'jaune', bg = null } = {}) {
  const { r, env, cube } = renderer();
  canvas.width = w * 2; canvas.height = h * 2;
  const scene = new THREE.Scene(); scene.environment = env;
  if (bg) scene.background = new THREE.Color(bg);
  const key = new THREE.DirectionalLight(0xffffff, 1.2); key.position.set(-6, 14, 10); scene.add(key);
  const fill = new THREE.DirectionalLight(0xfff4e6, 0.5); fill.position.set(8, 4, -6); scene.add(fill);
  const M = METALS[metal] || METALS.jaune;
  const mats = {
    metal: new THREE.MeshPhysicalMaterial({ color: M.color, metalness: 1, roughness: M.rough, clearcoat: 0.35, clearcoatRoughness: 0.06, envMapIntensity: 1.15 }),
    gem: gemMaterial(gemById('diamant'), 1.3),
    stone: (geo, gem, size) => gemObject(geo, gem, size, cube),
    facetMetal: null,
    float: new THREE.MeshStandardMaterial({ color: 0xff3b3b, emissive: 0x801010, roughness: 0.4 }),
    engrave: new THREE.MeshStandardMaterial({ color: 0x2b2620, metalness: 0.5, roughness: 0.7 }),   // aperçu de gravure (sans moteur booléen)
    // calque de gravure (avant « Graver ») : film translucide bleu nuit qui épouse la surface
    calque: new THREE.MeshBasicMaterial({ color: 0x1d3f8a, transparent: true, opacity: 0.78, depthWrite: false, polygonOffset: true, polygonOffsetFactor: -4, polygonOffsetUnits: -4 }),
    sel: new THREE.MeshPhysicalMaterial({ color: 0x8cc4ff, emissive: 0x16406e, metalness: 0.7, roughness: 0.25, envMapIntensity: 1 }),
    selGem: new THREE.MeshPhysicalMaterial({ color: 0xa9d2ff, emissive: 0x1d4f85, metalness: 0.8, roughness: 0.05, flatShading: true }),
  };
  mats.facetMetal = mats.metal.clone(); mats.facetMetal.flatShading = true;   // plaque miroir, rayons gravés
  // une matière par métal (métal choisi élément par élément), créée à la demande
  const cache = {};
  mats.metalOf = (key, facet = false) => {
    const id = key + (facet ? ':f' : '');
    if (!cache[id]) {
      const N = METALS[key] || M;
      cache[id] = mats.metal.clone(); cache[id].color.setHex(N.color); cache[id].roughness = N.rough; cache[id].flatShading = facet;
    }
    return cache[id];
  };
  const draw = camera => {
    r.setSize(w, h, false); r.setClearColor(0x000000, 0); r.render(scene, camera);
    const ctx = canvas.getContext('2d'); ctx.clearRect(0, 0, canvas.width, canvas.height); ctx.drawImage(r.domElement, 0, 0, canvas.width, canvas.height);
  };
  return { r, scene, mats, w, h, draw };
}
