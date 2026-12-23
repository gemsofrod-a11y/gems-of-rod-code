// Colliers montés (demande de Sébastien, 05/12/2026, d'après des colliers de créatrice « chapelet & festons ») :
// rangs de perles de pierre montées sur clous à œil (chapelet), chaînes, festons drapés à un ou plusieurs étages,
// pampilles terminées par une perle, cabochon serti au centre (clos, dentelle, perlé, soleil, filigrane) ou breloque
// (tout le catalogue de motifs), petites breloques aux points d'accroche, fermoir mousqueton et chaînette de rallonge.
// Le collier est posé sur un buste de présentation : face vers +Z, haut vers +Y, cou centré en x = 0. Unités mm.
// Un collier est un assemblage articulé (anneaux entrelacés, boucles de clous) : la liaison se vérifie pièce par pièce
// (le point d'accroche de chaque pièce est sur son support), pas par contact de maillages comme une bague coulée.
import * as THREE from 'three';
import { cutById, gemGeometry, byAngle, BRIOLETTE_PROFILE } from './cuts.js';
import { gemById, gemMaterial } from './gems.js';
import { motifParts, MOTIFS } from './catalogue.js';
import { fuse, headKit } from './heads.js';
import { rod } from './geom.js';
import { Font } from 'three/examples/jsm/loaders/FontLoader.js';
import FONTS from './fonts.json' with { type: 'json' };

const V = (x, y, z) => new THREE.Vector3(x, y, z);

// Perles de pierre (catalogue propre aux colliers : les pierres de perlerie courantes).
// look : trans (transparente polie), milky (translucide laiteuse), opaque, banded (rubanée : agate, malachite…),
// speckle (pailletée ou tachetée), pearl, moon, opal, metallic. density : g/cm³.
const B = (id, name, color, look, density, color2) => ({ id, name, color, look, density, color2 });
export const BEADS = [
  B('quartz-rose', 'Quartz rose', 0xf2c2c4, 'milky', 2.65), B('cristal', 'Cristal de roche', 0xffffff, 'trans', 2.65),
  B('citrine', 'Citrine', 0xf0aa32, 'trans', 2.65), B('amethyste', 'Améthyste', 0x9658d0, 'trans', 2.65),
  B('quartz-fume', 'Quartz fumé', 0x7a5a3c, 'trans', 2.65), B('prasiolite', 'Prasiolite', 0xb8e0a0, 'trans', 2.65),
  B('aigue-marine', 'Aigue-marine', 0x9ed6e8, 'milky', 2.72), B('peridot', 'Péridot', 0x98cc22, 'trans', 3.34),
  B('grenat', 'Grenat', 0x7c1020, 'trans', 4.0), B('cornaline', 'Cornaline', 0xc8461c, 'milky', 2.6),
  B('agate', 'Agate rubanée', 0xb27a58, 'banded', 2.6, 0xeee0d0), B('agate-grise', 'Agate grise', 0x8a8c90, 'banded', 2.6, 0xe6e6e2),
  B('aventurine', 'Aventurine verte', 0x4c9e68, 'speckle', 2.65, 0xb8e8c0), B('jade', 'Jade', 0x3fa86a, 'milky', 3.3),
  B('amazonite', 'Amazonite', 0x82d2c2, 'opaque', 2.56), B('chrysoprase', 'Chrysoprase', 0x6ed69a, 'milky', 2.6),
  B('prehnite', 'Préhnite', 0xc6da8a, 'milky', 2.9), B('jaspe-rouge', 'Jaspe rouge', 0x9a3022, 'speckle', 2.6, 0x6a1a12),
  B('jaspe-dalmatien', 'Jaspe dalmatien', 0xeee6d6, 'speckle', 2.6, 0x1a1a1a), B('oeil-de-tigre', 'Œil-de-tigre', 0x9a6a1c, 'banded', 2.65, 0xd8a840),
  B('onyx', 'Onyx', 0x0c0c0e, 'opaque', 2.6), B('obsidienne', 'Obsidienne', 0x16161a, 'trans', 2.4),
  B('hematite', 'Hématite', 0x44464c, 'metallic', 5.2), B('labradorite', 'Labradorite', 0x4a5a62, 'opal', 2.7),
  B('pierre-de-lune', 'Pierre de lune', 0xeef2f8, 'moon', 2.57), B('lapis', 'Lapis-lazuli', 0x1c3098, 'speckle', 2.8, 0xd8c070),
  B('turquoise', 'Turquoise', 0x3cc6be, 'opaque', 2.7), B('malachite', 'Malachite', 0x0f7a4a, 'banded', 3.8, 0x0a3a22),
  B('rhodochrosite', 'Rhodochrosite', 0xe07c92, 'banded', 3.6, 0xf6d0d8), B('rhodonite', 'Rhodonite', 0xd0707a, 'speckle', 3.5, 0x2a2224),
  B('perle', 'Perle d’eau douce', 0xf4ece4, 'pearl', 2.7), B('perle-grise', 'Perle grise', 0x9a9aa2, 'pearl', 2.7),
  B('nacre', 'Nacre', 0xf6f2ec, 'pearl', 2.7), B('corail', 'Corail', 0xe0462c, 'opaque', 2.65),
  B('ambre', 'Ambre', 0xe08a1a, 'trans', 1.08), B('verre-dore', 'Verre doré (rocaille)', 0xd8b060, 'metallic', 2.5),
];
export const beadById = id => BEADS.find(b => b.id === id) || BEADS[0];
export const BEAD_SHAPES = [['ronde', 'Ronde'], ['facettee', 'Facettée'], ['rondelle', 'Rondelle'], ['olive', 'Olive'], ['goutte', 'Goutte'], ['briolette', 'Briolette (goutte facettée)'], ['baroque', 'Baroque']];
export const ROW_TYPES = [['chapelet', 'Chapelet (perles sur clous)'], ['espacees', 'Chaîne et perles espacées'], ['enfile', 'Perles enfilées'], ['chaine', 'Chaîne seule'], ['riviere', 'Rivière de pierres serties']];
export const CHAINS = [['forcat', 'Forçat'], ['fine', 'Forçat fine'], ['gourmette', 'Gourmette'], ['boules', 'Boules'], ['trombone', 'Trombone']];
export const FRAMES = [['clos', 'Serti clos'], ['griffes', 'Serti griffes'], ['dentelle', 'Dentelle'], ['perle', 'Perlé'], ['soleil', 'Soleil'], ['filigrane', 'Filigrane'], ['joaillerie', 'Chaton de joaillerie']];
// Chaton de joaillerie (22/12/2026) : le vrai chaton de la bague (`setting`, `prongs`, `halo` 0 à 2, `haloGem`), pour la pièce centrale,
// les pendentifs, les stations et chaque maillon d'une rivière.
export const NECK_SETS = ['griffes', 'griffes-v', 'clos', 'clos-ras', 'demi-clos', 'couronne'];
const num = (x, d, lo, hi) => Math.max(lo, Math.min(hi, Number.isFinite(+x) && x !== null && x !== '' ? +x : d));
/** Le cœur est dessiné pointe vers le haut : demi-tour, pour qu'il pende pointe en bas, bélière dans le creux (23/12/2026). */
const upCut = c => (cutById(c || '').id === 'coeur' ? 180 : 0);
const haloText = (n, k = 0) => (n === 2 ? ' · halo 2 rangs' : n ? ' · halo 1 rang' : '') + (n && k ? ' · ' + k + ' pierres' : '');
const headSpec = (o, d, turn = false) => ({ cut: ['briolette', 'pearl'].includes(cutById(o.cut || 'rond').style) ? 'rond' : cutById(o.cut || 'rond').id, gem: o.gem || 'diamant', d: Math.round(d * 20) / 20, turn, setting: NECK_SETS.includes(o.setting) ? o.setting : 'griffes', prongs: o.prongs || 4, halo: Math.round(num(o.halo, 0, 0, 2)), haloGem: o.haloGem });
// Métaux des colliers montés : apprêts dorés ou argentés courants en plus des métaux précieux.
// [id, libellé, teinte (métal du moteur), densité g/cm³]
export const NECK_METALS = [['acier-dore', 'Acier inoxydable doré', 'jaune', 7.9], ['laiton-dore', 'Laiton doré à l’or fin', 'jaune', 8.5], ['gold-filled', 'Gold-filled 14 ct', 'jaune14', 13.1],
  ['acier', 'Acier inoxydable', 'gris', 7.9], ['argent', 'Argent 925', 'argent', 10.4], ['argent-dore', 'Argent 925 doré', 'jaune', 10.4],
  ['jaune', 'Or jaune 18 ct', 'jaune', 15.5], ['rose', 'Or rose 18 ct', 'rose', 15.2], ['gris', 'Or gris 18 ct', 'gris', 15.9]];
const neckMetal = id => NECK_METALS.find(m => m[0] === id) || NECK_METALS[0];

export const NECKLACE_DEFAULT = {
  rows: [{ type: 'chapelet', length: 420, front: 0.62, chain: 'forcat', spacer: false, step: 14,
    pattern: [{ gem: 'perle', d: 6, shape: 'ronde' }, { gem: 'agate-grise', d: 6, shape: 'facettee' }] }],
  swags: { count: 0, drop: 14, levels: 2, span: 0.42, style: 'chaine', chain: 'fine', row: 0, beads: 1, gem: 'perle', d: 4 },
  dangles: { count: 0, len: 30, graded: true, at: 'centre', chain: 'fine', gem: 'perle', d: 5, shape: 'goutte' },
  focal: { type: 'cabochon', gem: 'labradorite', cut: 'cabochon-poire', w: 9, frame: 'dentelle', motif: 'libellule', size: 22, flip: false },
  deco: { type: 'aucun', size: 7, at: 'festons' },
  clasp: { ext: 50 }, bust: true, items: [],
};
// Éléments posés un à un (cfg.necklace.items) : accrochés à un rang à l'abscisse s (mm depuis le milieu devant, + à droite),
// ou à un pont (on: numéro du pont, t: 0 → 1 le long du pont), sous une chaîne droite de len mm (0 = directement accroché),
// doublés en miroir si mirror. Rien n'est incliné : la pesanteur tient tout d'aplomb (06/12/2026) ; un pendentif se
// tourne (turn : 0, 90, 180, 270°) pour mettre une goutte ou un cœur pointe en haut ou de côté.
// Pont (type 'pont') : chaîne tendue entre deux points a et b — { row, s } sur un rang ou { item: k } au bout d'une chaîne
// droite —, courbure drop (mm sous la corde, 0 = tendue).
export const ITEM_TYPES = [['chaine', 'Chaîne droite'], ['pont', 'Pont de chaîne'], ['perle', 'Perle sur clou'], ['perle-rang', 'Perle enfilée sur le rang'],
  ['grappe', 'Grappe de perles'], ['gland', 'Gland (pompon de chaînes)'], ['breloque', 'Breloque'], ['cabochon', 'Pendentif serti'],
  ['station', 'Pierre sertie sur la chaîne'], ['medaille', 'Médaille'], ['initiale', 'Initiale'], ['barrette', 'Barrette'], ['cadenas', 'Cadenas']];
export const ITEM_DEFAULT = { row: 0, s: 0, len: 0, mirror: false, chain: 'fine', gem: 'perle', d: 6, shape: 'ronde', beads: 0, end: 'perle',
  motif: 'libellule', size: 14, cut: 'cabochon-ovale', w: 8, frame: 'clos', n: 5, tl: 25, turn: 0, drop: 10, style: 'lisse', letter: 'A', font: 'didot' };
export const ITEM_LEN = { chaine: 40 };
export const MEDAL_STYLES = [['lisse', 'Lisse'], ['rebord', 'À rebord'], ['perle', 'Perlée'], ['pierre', 'Pierre au centre']];
// une pièce qui pend d'une breloque (anneau de jonction) ; les autres prennent la chaîne directement (boucle du clou, bélière)
const RING_TYPES = ['breloque', 'gland', 'medaille', 'initiale', 'cadenas', 'chaine'];
const needRing = (type, len) => len > 0.5 || RING_TYPES.includes(type);
// perles enfilées sur une chaîne droite de len mm : au plus une perle (Ø d) tous les d + 1,5 mm, les deux bouts libres
export const beadsMax = (len, d) => Math.max(0, Math.floor((len - 4) / (Math.max(2, d) + 1.5)));

// ---------- Buste de présentation : coupes horizontales elliptiques (cou → base du cou → poitrine) ----------
const lerp = (a, b, k) => a + (b - a) * k, smoothK = x => { x = Math.min(1, Math.max(0, x)); return x * x * (3 - 2 * x); };
const AN = 40, BN = 34, ZN = -6, A0 = 58, B0 = 46;
export function axes(y) {                                     // demi-axes (largeur, profondeur) et centre z de la coupe à la hauteur y
  if (y >= 14) return [AN, BN, ZN];
  if (y > 0) { const k = smoothK(y / 14); return [lerp(A0, AN, k), lerp(B0, BN, k), lerp(0, ZN, k)]; }
  const d = -y; return [A0 + 58 * (1 - Math.exp(-d / 26)), B0 + 20 * (1 - Math.exp(-d / 34)), 0];   // épaules arrondies, poitrine qui avance
}
export function surf(phi, y) { const [a, b, z] = axes(y); return V(a * Math.sin(phi), y, z + b * Math.cos(phi)); }
/** Profondeur (négative) d'un point sous la peau, 0 s'il est dehors : le buste est une pile d'ellipses, on cherche sa surface la plus proche. */
export function under(p) {
  const [ax, bz, cz] = axes(p.y); if (Math.hypot(p.x / ax, (p.z - cz) / bz) >= 1) return 0;
  let best = 1e9, s = 0; for (let y = p.y - 9; y <= p.y + 9; y += 0.5) { const [a, b, z] = axes(y), phi = Math.atan2(p.x / a, (p.z - z) / b), d = p.clone().sub(surf(phi, y)), L = d.length(); if (L < best) { best = L; s = d.dot(surfNormal(phi, y)); } } return s;
}
export function surfNormal(phi, y) {
  const e = 0.01, dp = surf(phi + e, y).sub(surf(phi - e, y)), dy = surf(phi, y + e).sub(surf(phi, y - e));
  const n = dp.cross(dy).normalize(), [, , z] = axes(y);
  if (n.dot(surf(phi, y).sub(V(0, y, z))) < 0) n.negate();
  return n;
}
// hauteur atteinte en descendant de dist mm le long du buste (distance réelle sur la surface, pas en y)
export function down(phi, y, dist) {
  let yy = y, acc = 0, p = surf(phi, y);
  for (let k = 0; k < 4000; k++) { const q = surf(phi, yy - 0.25), l = q.distanceTo(p); if (acc + l >= dist) return yy - 0.25 * (dist - acc) / (l || 1); acc += l; p = q; yy -= 0.25; }
  return yy;
}
// breloques du catalogue trop simples ou en plusieurs morceaux pour pendre seules (perle isolée, perlage)
export const CHARM_EXCLUDE = ['perle', 'millegrain'];
// repère de pose sur le buste : R (vers la droite), U (vers le haut, le long de la poitrine), N (vers l'extérieur)
function frameAt(phi, y, off = 0) {
  const n = surfNormal(phi, y), e = 0.01;
  const R = surf(phi + e, y).sub(surf(phi - e, y)).normalize(), U = n.clone().cross(R).normalize();
  return { p: surf(phi, y).addScaledVector(n, off), n, R, U };
}

// Tracé d'un rang de longueur L (mm, fermoir compris) : y(φ) = yTop − drop·w(φ), drop ajusté pour la longueur.
const Y_TOP = 9, CLASP = 12, W_EXP = 1.7;
const wOf = phi => ((1 + Math.cos(phi)) / 2) ** W_EXP;
function halfTrack(drop, n = 360) {
  const pts = [], s = [0];
  for (let i = 0; i <= n; i++) { const phi = i / n * Math.PI, y = Y_TOP - drop * wOf(phi); pts.push({ phi, y, p: surf(phi, y) }); if (i) s.push(s[i - 1] + pts[i].p.distanceTo(pts[i - 1].p)); }
  return { pts, s, half: s[n] };
}
const trackCache = new Map();
export function track(L) {
  const key = Math.round(L * 10); if (trackCache.has(key)) return trackCache.get(key);
  const want = Math.max(1, (L - CLASP) / 2); let lo = 0, hi = 420;
  if (halfTrack(0).half >= want) hi = 0;
  for (let k = 0; k < 40 && hi > 0; k++) { const mid = (lo + hi) / 2; if (halfTrack(mid).half < want) lo = mid; else hi = mid; }
  const H = halfTrack(hi);
  // abscisse curviligne depuis le milieu devant (s > 0 à droite) → (φ, y)
  const param = s => {
    const a = Math.min(Math.abs(s), H.half); let i = 1; while (i < H.s.length - 1 && H.s[i] < a) i++;
    const k = (a - H.s[i - 1]) / ((H.s[i] - H.s[i - 1]) || 1), q0 = H.pts[i - 1], q1 = H.pts[i];
    return { phi: Math.sign(s || 1) * lerp(q0.phi, q1.phi, k), y: lerp(q0.y, q1.y, k) };
  };
  const T = { L, drop: hi, half: H.half, param };
  // tangente le long du tracé (sens des s croissants), mesurée sur le tracé lui-même
  T.at = (s, off = 0) => {
    const q = param(s), f = frameAt(q.phi, q.y, off), a = param(s - 0.3), b = param(s + 0.3);
    return { ...q, ...f, t: surf(b.phi, b.y).sub(surf(a.phi, a.y)).normalize() };
  };
  if (trackCache.size > 64) trackCache.clear();
  trackCache.set(key, T); return T;
}

// ---------- Pièces élémentaires (géométries partagées, gardées d'une reconstruction à l'autre) ----------
const geoCache = new Map();
const keep = (k, make) => { if (!geoCache.has(k)) { const g = make(); g.userData.keep = true; geoCache.set(k, g); } return geoCache.get(k); };
// maillon : tore aplati dans son plan XY (grand axe selon X), fil de rayon w
export const linkGeo = (rx, ry, w) => keep(`link|${rx}|${ry}|${w}`, () => { const g = new THREE.TorusGeometry(ry, w, 8, 20); g.scale(rx / ry, 1, 1); return g; });
export const sphereGeo = r => keep(`sph|${r}`, () => new THREE.SphereGeometry(r, 14, 10));
const cylGeo = r => keep(`cyl|${r}`, () => new THREE.CylinderGeometry(r, r, 1, 8, 1));
export const CHAIN_SPEC = {   // demi-longueur et demi-largeur du maillon (fibre neutre), rayon du fil, mm
  forcat: { rx: 1.7, ry: 1.15, w: 0.3 }, fine: { rx: 1.15, ry: 0.78, w: 0.2 }, gourmette: { rx: 1.9, ry: 1.3, w: 0.34, tilt: 0.5 }, trombone: { rx: 3.1, ry: 1.05, w: 0.3 }, boules: { ball: 0.75, pitch: 1.75 },
};
export const pitchOf = c => { const S = CHAIN_SPEC[c] || CHAIN_SPEC.forcat; return S.ball ? S.pitch : 2 * (S.rx - S.w); };
// volume de métal par mm de chaîne (mm³/mm), pour le poids
export function chainVolPerMm(c) {
  const S = CHAIN_SPEC[c] || CHAIN_SPEC.forcat;
  if (S.ball) return (4 / 3 * Math.PI * S.ball ** 3 + 0.4 * Math.PI * 0.15 ** 2) / S.pitch;
  const per = Math.PI * (3 * (S.rx + S.ry) - Math.sqrt((3 * S.rx + S.ry) * (S.rx + 3 * S.ry)));   // périmètre (Ramanujan)
  return per * Math.PI * S.w * S.w / pitchOf(c);
}

// Perles : géométrie (trou selon Y local) et matière par pierre.
export function beadGeo(shape, d, b) {
  const tinted = b.look === 'banded' || b.look === 'speckle';
  return keep(`bead|${shape}|${d.toFixed(2)}|${tinted ? b.id : ''}`, () => {
    const r = d / 2; let g;
    if (shape === 'facettee') g = new THREE.IcosahedronGeometry(r, 1);
    else if (shape === 'rondelle') { g = new THREE.SphereGeometry(r, 26, 16); g.scale(1, 0.62, 1); }
    else if (shape === 'olive') { g = new THREE.SphereGeometry(r, 26, 18); g.scale(1, 1.45, 1); }
    else if (shape === 'baroque') {                    // perle baroque : forme irrégulière douce, un peu allongée
      g = new THREE.SphereGeometry(r, 30, 20); const p = g.attributes.position;
      for (let i = 0; i < p.count; i++) { const x = p.getX(i) / r, y = p.getY(i) / r, z = p.getZ(i) / r;
        const k = 1 + 0.09 * Math.sin(2.3 * x + 1.1) * Math.cos(1.7 * z + 0.4) + 0.07 * Math.sin(3.1 * y + 2.0 * x) + 0.05 * Math.cos(4.3 * z - 1.3 * y);
        p.setXYZ(i, x * r * k, y * r * k * 1.18, z * r * k * 0.94); }
    }
    else if (shape === 'goutte' || shape === 'briolette') {
      // goutte : pointe en haut (trou percé en tête), panse en bas ; longueur 1,6 d
      const n = shape === 'briolette' ? 7 : 22, pts = [];
      for (let i = 0; i <= n; i++) { const t = i / n, yy = -t * 1.6 * d; pts.push(new THREE.Vector2(Math.max(0.001, r * Math.sin(Math.PI * t ** 0.62) * (0.35 + 0.65 * t ** 0.35)), yy)); }
      g = new THREE.LatheGeometry(pts, shape === 'briolette' ? 8 : 24); g.translate(0, 0.8 * d, 0);
      if (shape === 'briolette') g = g.toNonIndexed();
    } else g = new THREE.SphereGeometry(r, 26, 18);
    if (tinted) {                                       // veines et taches dans la masse (même dessin pour toutes les perles de cette pierre)
      const p = g.attributes.position, col = new Float32Array(p.count * 3), A = new THREE.Color(b.color), C2 = new THREE.Color(b.color2 || 0xffffff), c = new THREE.Color();
      for (let i = 0; i < p.count; i++) {
        const x = p.getX(i) / r, y = p.getY(i) / r, z = p.getZ(i) / r;
        let k;
        if (b.look === 'banded') k = 0.5 + 0.5 * Math.sin((x * 2.1 + z * 0.9 + 0.5 * Math.sin(y * 3.1 + x * 1.7)) * 4.2);
        else { const h = Math.sin(x * 47.3 + y * 91.1 + z * 13.7) * 43758.5; k = (h - Math.floor(h)) > 0.86 ? 1 : 0.12 * Math.sin(x * 5 + y * 7) ** 2; }
        c.copy(A).lerp(C2, b.look === 'banded' ? k * 0.75 : k); col[3 * i] = c.r; col[3 * i + 1] = c.g; col[3 * i + 2] = c.b;
      }
      g.setAttribute('color', new THREE.BufferAttribute(col, 3));
    }
    g.computeVertexNormals();
    return g;
  });
}
const matCache = new Map();
export function beadMat(b, faceted) {
  const key = b.id + (faceted ? ':f' : ''); if (matCache.has(key)) return matCache.get(key);
  const col = new THREE.Color(b.color); let m;
  switch (b.look) {
    case 'trans': m = new THREE.MeshPhysicalMaterial({ color: 0xffffff, roughness: 0.03, metalness: 0, transmission: 1, ior: 1.54, thickness: 5, attenuationColor: col.getHSL({}).l > 0.9 ? new THREE.Color(0xffffff) : col,
      attenuationDistance: b.id === 'cristal' ? 1e5 : 2.2, specularIntensity: 1, envMapIntensity: 1.5, flatShading: faceted }); break;
    case 'milky': m = new THREE.MeshPhysicalMaterial({ color: col, roughness: 0.1, transmission: 0.5, thickness: 5, ior: 1.54, attenuationColor: col, attenuationDistance: 2.5, clearcoat: 1, clearcoatRoughness: 0.06, envMapIntensity: 1.2, flatShading: faceted }); break;
    case 'pearl': case 'moon': case 'opal': m = gemMaterial({ look: b.look, color: b.color, ri: 1.54 }, 6); m.flatShading = faceted; break;
    case 'metallic': m = new THREE.MeshPhysicalMaterial({ color: col, metalness: 0.9, roughness: 0.16, clearcoat: 0.5, envMapIntensity: 1.2, flatShading: faceted }); break;
    case 'banded': case 'speckle': m = new THREE.MeshPhysicalMaterial({ color: 0xffffff, vertexColors: true, roughness: 0.22, clearcoat: 1, clearcoatRoughness: 0.08, envMapIntensity: 1.0, flatShading: faceted }); break;
    default: m = new THREE.MeshPhysicalMaterial({ color: col, roughness: 0.24, clearcoat: 1, clearcoatRoughness: 0.08, envMapIntensity: 1.0, flatShading: faceted });
  }
  if (globalThis.__softGL && m.transmission > 0) { m.transmission = 0; m.transparent = true; m.opacity = b.look === 'trans' ? 0.55 : 0.85; if (b.look === 'trans') m.color = col; }
  matCache.set(key, m); return m;
}
export const beadVolume = (shape, d) => { const r = d / 2, k = { rondelle: 0.62, olive: 1.45, goutte: 0.75, briolette: 0.7, facettee: 0.92, baroque: 1.1 }[shape] || 1; return 4 / 3 * Math.PI * r ** 3 * k; };
const beadW = P0 => P0.d;
const isDrop = shape => shape === 'goutte' || shape === 'briolette';
// goutte percée en tête suspendue à un point p de la chaîne (n = normale du buste) : pointe en haut, panse vers le bas,
// légèrement écartée du buste pour ne pas y entrer (géométrie : pointe en +0,8 d, panse en −0,8 d)
function hangDrop(m, p, n, d, t) {
  if (n.y > 0.45) { m.position.copy(p).addScaledVector(n, d / 2 - 0.4); m.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(n, t, n.clone().cross(t))); return; }   // posée sur l'épaule : couchée
  const up = V(0, 1, 0).addScaledVector(n, -n.y).normalize(), al = Math.atan2(d / 2 + 0.6, 0.75 * d);
  const down = up.clone().multiplyScalar(-Math.cos(al)).addScaledVector(n, Math.sin(al)), Y = down.clone().negate(), X = Y.clone().cross(n).normalize(), Z = X.clone().cross(Y);
  const c = p.clone().addScaledVector(down, 0.8 * d), [ax, bx, zc] = axes(c.y), k = (c.x / ax) ** 2 + ((c.z - zc) / bx) ** 2, need = (1 + 0.45 * d / Math.min(ax, bx)) ** 2;
  if (k < need) {   // là où le buste s'élargit (épaules), la goutte s'écarte davantage : jamais dans le buste
    const f = Math.sqrt(need / k); c.x *= f; c.z = zc + (c.z - zc) * f;
    Y.copy(p).sub(c).normalize(); X.copy(Y).cross(n).normalize(); Z.copy(X).cross(Y);
  }
  m.position.copy(c); m.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(X, Y, Z));
}
export const beadLen = (shape, d) => d * ({ rondelle: 0.62, olive: 1.45, goutte: 1.6, briolette: 1.6, baroque: 1.3 }[shape] || 1);
const bustMat = new THREE.MeshStandardMaterial({ color: 0xe9e3d6, roughness: 0.92, metalness: 0 });

/** Buste de présentation (lin ivoire), à la mesure du collier ; pas une pièce du bijou. */
function bustMesh(yLow, aMax) {
  return keep(`bust|${Math.round(yLow)}`, () => {
    const NU = 120, NV = 60, y0 = Math.min(-40, yLow - 30), y1 = 52, pos = [], idx = [];
    for (let j = 0; j <= NV; j++) {
      const y = lerp(y1, y0, j / NV);
      for (let i = 0; i <= NU; i++) { const p = surf(-Math.PI + i / NU * 2 * Math.PI, y); pos.push(p.x, p.y, p.z - 0.15); }
    }
    for (let j = 0; j < NV; j++) for (let i = 0; i < NU; i++) { const a = j * (NU + 1) + i, b = a + 1, c = a + NU + 1, d = c + 1; idx.push(a, c, b, b, c, d); }
    const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3)); g.setIndex(idx); g.computeVertexNormals();
    return g;
  });
}

// ---------- Construction ----------
export function buildNecklace(cfg, mats, G) {
  const N0 = cfg.necklace || {}, NK = { ...NECKLACE_DEFAULT, ...N0 };
  const rows = (N0.rows && N0.rows.length ? N0.rows : NECKLACE_DEFAULT.rows).map(r => ({ ...NECKLACE_DEFAULT.rows[0], ...r }));
  const swags = { ...NECKLACE_DEFAULT.swags, ...(N0.swags || {}) }, dangles = { ...NECKLACE_DEFAULT.dangles, ...(N0.dangles || {}) };
  const focal = { ...NECKLACE_DEFAULT.focal, ...(N0.focal || {}) }, deco = { ...NECKLACE_DEFAULT.deco, ...(N0.deco || {}) }, clasp = { ...NECKLACE_DEFAULT.clasp, ...(N0.clasp || {}) };
  const group = new THREE.Group(), parts = [], sel = cfg.select || [], links = [];
  const NM = neckMetal(cfg.metal), metal = mats.metalOf ? mats.metalOf(NM[2]) : mats.metal;
  const bom = { beads: new Map(), pins: 0, headpins: 0, rings: 0, spacers: 0, chain: new Map(), metalVol: 0, cast: [] };
  const add = (obj, kind, name, tag, extra = {}) => {
    const picked = sel.some(s => tag === s || tag.startsWith(s + ':'));
    obj.traverse(o => { if (!o.isMesh) return; parts.push({ mesh: o, stage: 1, kind, name, tag, picked, metal: kind === 'metal' ? NM[0] : null, ...extra }); if (picked) o.material = kind === 'gem' ? mats.selGem : mats.sel; });
    group.add(obj); return obj;
  };
  // lots de maillons et de petites pièces identiques : un seul maillage instancié par lot
  const batch = () => ({ m: [] });
  const flush = (b, geo, name, tag, mat = metal) => { if (!b.m.length) return; const im = new THREE.InstancedMesh(geo, mat, b.m.length); b.m.forEach((m, i) => im.setMatrixAt(i, m)); im.computeBoundingSphere(); add(im, 'metal', name, tag); };
  // place un objet de repère local (X = tangente, Y = binormale, Z = normale du plan) en p
  const mtx = (p, X, Z, sx = 1, sy = 1, sz = 1) => { const x = X.clone().normalize(), z = Z.clone().sub(x.clone().multiplyScalar(Z.dot(x))).normalize(), y = z.clone().cross(x); return new THREE.Matrix4().makeBasis(x, y, z).scale(V(sx, sy, sz)).setPosition(p); };
  const countBead = (b, shape, d) => { const k = `${b.id}|${shape}|${d}`; const e = bom.beads.get(k) || { b, shape, d, n: 0 }; e.n++; bom.beads.set(k, e); };
  const addChain = (c, mm) => bom.chain.set(c, (bom.chain.get(c) || 0) + mm);

  /** Chaîne le long d'une suite de points 3D (avec normales) : maillons alternés à 90°, ou boules. Renvoie la longueur. */
  function chainAlong(P, Nn, c, bt) {
    const S = CHAIN_SPEC[c] || CHAIN_SPEC.forcat, pitch = pitchOf(c), cum = [0];
    for (let i = 1; i < P.length; i++) cum.push(cum[i - 1] + P[i].distanceTo(P[i - 1]));
    const total = cum[cum.length - 1], n = Math.max(1, Math.round(total / pitch));
    let j = 1;
    for (let k = 0; k < n; k++) {
      const s = (k + 0.5) * total / n; while (j < P.length - 1 && cum[j] < s) j++;
      const kk = (s - cum[j - 1]) / ((cum[j] - cum[j - 1]) || 1), p = P[j - 1].clone().lerp(P[j], kk), t = P[j].clone().sub(P[j - 1]).normalize(), nn = Nn[j].clone();
      if (S.ball) { bt.m.push(new THREE.Matrix4().makeScale(S.ball, S.ball, S.ball).setPosition(p)); continue; }
      const side = nn.clone().cross(t).normalize();
      // forçat : un maillon à plat, le suivant debout ; gourmette : maillons inclinés, tous du même côté (torsadés)
      const plane = S.tilt ? nn.clone().applyAxisAngle(t, k % 2 ? S.tilt : -S.tilt) : (k % 2 ? side : nn);
      bt.m.push(mtx(p, t, plane));
    }
    addChain(c, total); return total;
  }
  const chainGeoOf = c => { const S = CHAIN_SPEC[c] || CHAIN_SPEC.forcat; return S.ball ? sphereGeo(1) : linkGeo(S.rx, S.ry, S.w); };
  // points d'un chemin (φ, y) posé sur le buste
  const onBust = (q, off) => { const P = [], Nn = []; q.forEach(([phi, y]) => { const f = frameAt(phi, y, off); P.push(f.p); Nn.push(f.n); }); return { P, Nn }; };
  // anneau de jonction (Ø 4 mm) en p, dans le plan (t, n)
  const jumpRing = (p, t, n, b) => { b.m.push(mtx(p, t, n.clone().cross(t))); bom.rings++; };

  // ---------- 1. Rangs ----------
  const riverHook = [], rowHalf = [];                                // rivière : anneau soudé sous le maillon du milieu, pierres
  const T = rows.map(r => track(Math.max(300, Math.min(900, r.length || 420))));
  const rowJunctions = [], rowInfo = [];                             // abscisses (s ≥ 0) où l'on peut accrocher (jonctions de clous, maillons)
  const RL = 1.05, RW = 0.3, GAP = 2 * (RL - RW);      // boucle des clous à œil (fibre neutre Ø 2,1, fil 0,6) ; pas entre deux boucles entrelacées
  let yLow = 0, xMax = 0, frontY = [];
  /** Pierres et métal d'un chaton préparé (heads.js) posés dans le groupe `g`, tournés de `ta`, dessous relevé de `y`. */
  function putKit(g, H, y, ta, name) {
    const h = new THREE.Group(); h.position.y = y; h.rotation.y = ta; g.add(h);
    const m = new THREE.Mesh(H.geo, metal); h.add(m); const out = [[m, 'metal', `${name} · chaton`]];
    for (const q of H.gems) { const st = q.make(); q.M.decompose(st.position, st.quaternion, st.scale); h.add(st); out.push([st, 'gem', q.main ? `${name} · pierre` : `${name} · pierre de halo`]); }
    return out;
  }
  const isPicked = tag => sel.some(x => tag === x || tag.startsWith(x + ':'));
  /** Enregistre des maillages déjà placés comme une pièce à couler (`piece`) : sélection, poids, export. */
  function enlist(list, tag, piece, key = null) {
    const picked = isPicked(tag);
    for (const [o, kind, name] of list) o.traverse(x => { if (!x.isMesh) return; parts.push({ mesh: x, stage: 1, kind, name, tag, picked, metal: kind === 'metal' ? NM[0] : null, cast: kind === 'metal', piece, key }); if (picked) x.material = kind === 'gem' ? mats.selGem : mats.sel; });
  }
  /** Contour d'un chaton : ses points les plus écartés, par tranches de hauteur. */
  const hullOf = H => { if (H.under.hull) return H.under.hull; const P = H.geo.attributes.position, best = new Map(), y0 = H.lowY - 0.3, hs = Math.max(0.1, (H.top - y0) / 6); for (let i = 0; i < P.count; i++) { const x = P.getX(i), y = P.getY(i), z = P.getZ(i), b = Math.max(0, Math.min(5, Math.floor((y - y0) / hs))), k = b * 64 + Math.floor((Math.atan2(z, x) / Math.PI + 1) * 15.99), R = x * x + z * z, o = best.get(k), l = best.get(k + 1000); if (!o || R > o.R) best.set(k, { R, x, y, z }); if (!l || y < l.y) best.set(k + 1000, { R, x, y, z }); } return H.under.hull = [...best.values()]; };
  /** Rivière (22/12/2026) : un vrai chaton par maillon, relié au suivant par deux anneaux soudés, l'un à plat, l'autre debout, passés l'un dans l'autre. */
  function layRiver(r, ri, tr, end, F, label, tag, J) {
    const pat = (r.stones && r.stones.length ? r.stones : [{ cut: 'rond', gem: 'diamant', d: 3 }]).slice(0, 4), base = pat.map(o => num(o.d, 3, 1.5, 14)), grad = num(r.grad, 0, 0, 0.65), gap = num(r.gap, 0.15, 0.08, 8);
    const wr = Math.max(0.2, Math.min(0.3, 0.15 + 0.02 * Math.min(...base))), Rl = 2 * wr + 0.14, D = 2 * Rl - 2 * wr - 0.015;
    let lim = end - 6;
    const size = (i, m) => Math.max(1.5, base[Math.abs(i) % pat.length] * (1 - grad * (m ? Math.abs(i) / m : 0)));
    const cell = (i, m, d = size(i, m)) => {
      const k = Math.abs(i) % pat.length, S = headSpec({ setting: r.setting, prongs: r.prongs, ...pat[k] }, d, !!pat[k].turn), H = headKit(S, 'Maillon', mats);
      const L = Math.max(2 * H.hx + gap, 2 * (H.lowR + 0.3 + 2 * wr + 0.15)), x0 = L / 2 - D / 2 - Rl - wr - 0.06;
      if (!H.under) H.under = new Map(); const uk = x0.toFixed(2) + wr; let y = H.under.get(uk);   // dessous du chaton et de la pierre là où passent les anneaux
      if (y === undefined) { y = 1e3; const v = V(0, 0, 0), P0 = H.geo.attributes.position; for (let q = 0; q < P0.count; q++) if (Math.abs(P0.getX(q)) > x0 && Math.abs(P0.getZ(q)) < Rl + wr + 0.1) y = Math.min(y, P0.getY(q)); for (const g of H.gems) { const A = g.mesh.geometry.attributes.position; for (let q = 0; q < A.count; q++) { v.fromBufferAttribute(A, q).applyMatrix4(g.M); if (Math.abs(v.x) > x0 - 0.3 && Math.abs(v.z) < Rl + wr + 0.1) y = Math.min(y, v.y - 0.1); } } H.under.set(uk, y); }
      return { S, H, L, yL: Math.min(H.lowY, y - Rl - wr - 0.08) };
    };
    // recherche du nombre de pierres d'un dégradé : cotes lues entre deux chatons voisins (pas de 0,25 mm), sans bâtir toutes les tailles
    const rough = (i, m) => { const d = size(i, m), a = Math.floor(d * 4) / 4, u = (d - a) * 4; if (!grad || u < 1e-6 || a < 1.5) return cell(i, m); const p = cell(i, m, a), q = cell(i, m, a + 0.25), mix = (x, y) => x + (y - x) * u; return { L: mix(p.L, q.L), yL: mix(p.yL, q.yL), H: { hz: mix(p.H.hz, q.H.hz), girdleY: mix(p.H.girdleY, q.H.girdleY) } }; };
    const lift = Rl + wr + 0.35, bumps = [];        // charnières à cette hauteur au-dessus de la peau, un peu plus au creux du cou et de l'épaule quand un gros chaton y toucherait
    const at = x => { let h = lift; for (const b of bumps) { const u = Math.abs(Math.abs(x) - b.x) / b.w; if (u < 1) h = Math.max(h, lift + b.h * (1 - u * u * (3 - 2 * u))); } return tr.at(x, h).p; };
    const hzMax = Math.max(...pat.map((_, k) => cell(k, 0).H.hz)); rowHalf[ri] = hzMax;
    for (let q = 0; q < ri; q++) {                      // rang plus long sous un autre : les pierres s'arrêtent là où les deux rangs se rejoignent sur la nuque
      const O = T[q], ow = rowHalf[q] ?? 1, near = x => { const p = tr.at(x, 1).p; let b = 1e9; for (let z = Math.max(0, x - 45); z < Math.min(O.half, x + 45); z += 1.5) b = Math.min(b, O.at(z, 1).p.distanceTo(p)); return b; };
      for (let x = 0; x < lim; x += 2) if (near(x) < ow + hzMax + 0.4) { lim = Math.max(12, x - 2); break; }
    }
    /** Abscisses des charnières du côté droit pour m maillons par côté ; `ex[i]` = place en plus demandée par la courbe du cou. */
    const hinge = (m, ex, cell) => {
      const fine = cell === rough ? 13 : 26;          // recherche du compte : au millième ; pose finale : exacte
      const s = [], step = (from, len) => { let a = from, b = from + len * 1.25 + 0.5; const p = at(from); for (let k = 0; k < fine; k++) { const q = (a + b) / 2; at(q).distanceTo(p) < len ? a = q : b = q; } return (a + b) / 2; };
      { const L0 = cell(0, m).L + (ex[0] || 0); let a = 0, b = L0; for (let k = 0; k < fine; k++) { const q = (a + b) / 2; at(q).distanceTo(at(-q)) < L0 ? a = q : b = q; } s.push((a + b) / 2); }
      for (let i = 1; i <= m; i++) { if (s[i - 1] > lim) return null; s.push(step(s[i - 1], cell(i, m).L + (ex[i] || 0))); }
      return s[m] <= lim ? s : null;
    };
    const frames = (s, m) => Array.from({ length: m + 1 }, (_, i) => { const A = i ? at(s[i - 1]) : at(-s[0]), B = at(s[i]), c = tr.at(i ? (s[i - 1] + s[i]) / 2 : 0, 0), x = B.clone().sub(A).normalize(), y = c.n.clone().addScaledVector(x, -c.n.dot(x)).normalize(); return { A, B, x, y, z: x.clone().cross(y) }; });
    const solve = (m, cell) => { let ex = [], s = null; for (let k = 0; k < 4; k++) { s = hinge(m, ex, cell); if (!s) return null; const f = frames(s, m), bend = i => Math.abs(Math.asin(Math.max(-1, Math.min(1, f[i].x.clone().cross(f[i + 1].x).dot(f[i].y))))); if (m === 0) break; const fold = i => Math.max(0, Math.asin(Math.max(-1, Math.min(1, f[i + 1].x.dot(f[i].y))))), hi = c => c.H.girdleY + 0.4 - c.yL;   // creux entre cou et épaule : les dessus se rapprochent
        ex = f.map((_, i) => { const c = cell(i, m), a = Math.max(0, i - 1), b = Math.min(m - 1, i); return Math.max(bend(a), bend(b)) * c.H.hz * 1.03 + Math.max(fold(a), fold(b)) * hi(c) * 1.03; }); } return hinge(m, ex, cell); };
    let max = 0; { let lo = 0, hi = Math.ceil(lim / (Math.min(...pat.map((_, k) => cell(k, 0).L)) * (1 - 0.5 * grad))) + 1; while (hi - lo > 1) { const q = (lo + hi) >> 1; solve(q, rough) ? lo = q : hi = q; } max = lo; }
    const want = Math.max(0, Math.round(r.count || 0)); let m = want ? Math.min(max, Math.round((want - 1) / 2)) : max; if (!want) { let lo = 0, hi = max + 1; while (hi - lo > 1) { const q = (lo + hi) >> 1, s = solve(q, rough); s && s[q] <= F + 0.5 ? lo = q : hi = q; } m = lo; }
    let s = solve(m, cell); while (!s && m > 0) s = solve(--m, cell); if (!s) s = [cell(0, 0).L / 2];
    let fr = frames(s, m);
    for (let k = 0; k < 5; k++) {                        // aucun maillon dans la peau : on mesure son contour, on relève le rang là où il faut, on repose
      const more = []; for (let i = 0; i <= m; i++) { const c = cell(i, m), f = fr[i], o = f.A.clone().add(f.B).multiplyScalar(0.5).addScaledVector(f.y, -c.yL), q = V(0, 0, 0); let d = 0; for (const h of hullOf(c.H)) d = Math.max(d, -under(q.copy(o).addScaledVector(f.x, h.x).addScaledVector(f.y, h.y).addScaledVector(f.z, h.z))); if (d > 0.03) more.push({ i, d, c }); }
      if (!more.length) break;
      for (const { i, d, c } of more) { const x = i ? (s[i - 1] + s[i]) / 2 : 0, o = bumps.find(b => b.i === i); if (o) o.h += d + 0.05; else bumps.push({ i, x, w: 3 * c.L, h: d + 0.05 }); }
      let t = solve(m, cell); while (!t && m > 0) { t = solve(--m, cell); max = Math.min(max, m); } if (!t) break; s = t; fr = frames(s, m);
    }
    const geos = new Map(), half = c => { const u = c.H.gems[0].mesh.geometry.userData; return (c.S.turn ? u.L : u.w) / 2; };
    let gg = 1e9; for (let i = 0; i < m; i++) gg = Math.min(gg, (fr[i].B.distanceTo(fr[i].A) + fr[i + 1].B.distanceTo(fr[i + 1].A)) / 2 - half(cell(i, m)) - half(cell(i + 1, m)));
    for (let i = 0; i <= m; i++) for (const sg of i ? [1, -1] : [1]) {
      const c = cell(i, m), H = c.H, f = fr[i], L = f.B.distanceTo(f.A), xL = L / 2 - D / 2, key = JSON.stringify([c.S.cut, c.S.d, c.S.turn, L.toFixed(3), i === 0]);
      let g = geos.get(key);
      if (!g) {
        const o = [new THREE.Mesh(H.geo, metal)], ring = (x, up) => { const t = new THREE.Mesh(linkGeo(Rl, Rl, wr), metal); t.position.set(x, c.yL, 0); if (!up) t.rotation.x = Math.PI / 2; return t; };
        o.push(ring(xL, false), ring(-xL, true)); const xr = H.lowR, xe = xL - Rl;
        // attaches : du rail bas jusqu'à l'anneau
        for (const q of [-1, 1]) o.push(rod(V(q * xr, H.lowY, 0), V(q * Math.max(xe, 0.2), c.yL, 0), Math.max(0.26, wr), metal));
        if (i === 0) {                                  // anneau soudé sous la pierre du milieu : pièce centrale, pampilles
          const zE = H.hz + 0.55, t = new THREE.Mesh(linkGeo(0.8, 0.8, 0.25), metal); t.position.set(0, H.lowY, zE); t.rotation.y = Math.PI / 2; const hk = [t, rod(V(0, H.lowY, Math.min(H.lowR, H.hz) * 0.9), V(0, H.lowY, zE - 0.75), 0.3, metal)];
          if (riverUsed(ri)) o.push(...hk);
        }
        g = fuse(o); geos.set(key, g);
      }
      // à gauche : le même maillon, tourné comme l'exige le tracé symétrique
      const A = sg > 0 ? f.A : at(-s[i]), B = sg > 0 ? f.B : at(-s[i - 1]), x = B.clone().sub(A).normalize(), cN = tr.at(sg * (i ? (s[i - 1] + s[i]) / 2 : 0), 0).n, y = cN.clone().addScaledVector(x, -cN.dot(x)).normalize(), z = x.clone().cross(y);
      const G1 = new THREE.Group(); G1.matrixAutoUpdate = false; G1.matrix.makeBasis(x, y, z).setPosition(A.clone().add(B).multiplyScalar(0.5).addScaledVector(y, -c.yL));
      const nm = `${label} · maillon`, list = putKit(G1, { ...H, geo: g }, 0, 0, nm); group.add(G1); G1.updateMatrixWorld(true);
      enlist(list, `${tag}:maillon`, `${tag}:m${sg * i}`, key);
      if (i === 0 && riverUsed(ri)) { const p = V(0, H.lowY, H.hz + 0.55).applyMatrix4(G1.matrixWorld); riverHook[ri] = { p, y: p.y }; }
      yLow = Math.min(yLow, A.y - H.hz, B.y - H.hz); xMax = Math.max(xMax, Math.abs(A.x) + H.hz, Math.abs(B.x) + H.hz);
    }
    J.push(0); for (const x of s) J.push(x);
    const pc = new Map(); for (let i = 0; i <= m; i++) { const c = cell(i, m), k = `${c.S.cut}|${c.S.gem}|${c.S.d}`; pc.set(k, { S: c.S, n: ((pc.get(k) || {}).n || 0) + (i ? 2 : 1) }); }
    (bom.river = bom.river || []).push(...pc.values());
    return { placed: 2 * m + 1, max: 2 * max + 1, cur: s[m] + 0.2, gap: gg > 1e8 ? null : gg };
  }
  const riverUsed = ri => (focal.type && focal.type !== 'aucun' && Math.min(rows.length - 1, Math.max(0, focal.row || 0)) === ri && !focal.s) || (dangles.count > 0 && ri === 0) || (N0.items || []).some(it => it && !it.on && (it.row || 0) === ri && Math.abs(it.s || 0) < 3 && it.type !== 'pont');
  rows.forEach((r, ri) => {
    const tr = T[ri], tag = `row:${ri + 1}`, label = `Rang ${ri + 1}`, type = r.type || 'chapelet';
    const pat = (r.pattern && r.pattern.length ? r.pattern : NECKLACE_DEFAULT.rows[0].pattern).map(p => ({ gem: p.gem || 'perle', d: Math.max(2, Math.min(20, p.d || 6)), shape: p.shape || 'ronde' }));
    const sp = r.spacer ? 2.2 : 0, end = tr.L / 2 - CLASP / 2, F = Math.min(end - 4, Math.max(0, (r.front ?? 0.6) * tr.L / 2));
    const links = batch(), loops = batch(), wires = [], balls = batch(), J = [];
    let beadIdx = 0; if (type !== 'riviere') rowHalf[ri] = type === 'chaine' ? 1.2 : Math.max(...pat.map(q => q.d)) / 2 + 0.2;
    const bead = (sC, P0) => {                         // perle P0 centrée en sC (des deux côtés), trou selon la tangente
      const b = beadById(P0.gem);
      for (const sg of sC === 0 ? [1] : [1, -1]) {
        const drop = isDrop(P0.shape), a = tr.at(sg * sC, drop ? RL + 0.1 : beadW(P0) / 2 + 0.2), m = new THREE.Mesh(beadGeo(P0.shape, P0.d, b), beadMat(b, P0.shape === 'facettee' || P0.shape === 'briolette'));
        // l'axe Y local de la perle (le trou) suit la tangente ; chaque perle tournée sur son trou (veines variées)
        // goutte et briolette percées en tête : elles pendent toujours, pointe à la chaîne (07/12/2026)
        if (drop) hangDrop(m, a.p, a.n, P0.d, a.t);
        else { m.position.copy(a.p); m.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(a.n, a.t, a.n.clone().cross(a.t))); m.rotateY(beadIdx * 2.3); }
        add(m, 'gem', `${label} · perle ${b.name.toLowerCase()}`, tag + ':perle'); countBead(b, P0.shape, P0.d); beadIdx++;
        yLow = Math.min(yLow, a.p.y - (drop ? 1.7 * P0.d : P0.d / 2)); xMax = Math.max(xMax, Math.abs(a.p.x) + P0.d / 2);
      }
    };
    // clou à œil (perle + boucles), centré en c (s ≥ 0), boucles dans le plan « à plat » ou « debout » selon k
    const pin = (c, P0, k) => {
      const hl = beadLen(P0.shape, P0.d) / 2 + sp + 0.5 + RL;
      bead(c, P0);
      for (const sg of c === 0 ? [1] : [1, -1]) for (const e of [-1, 1]) {
        const a = tr.at(sg * (c + e * hl), RL + 0.1), side = a.n.clone().cross(a.t);
        loops.m.push(mtx(a.p, a.t, k % 2 ? side : a.n));
      }
      for (const sg of c === 0 ? [1] : [1, -1]) {
        const a = tr.at(sg * c, isDrop(P0.shape) ? RL + 0.1 : P0.d / 2 + 0.2); wires.push([a.p, a.t, 2 * hl - 2 * RL]);
        if (sp) for (const e of [-1, 1]) { const q = tr.at(sg * (c + e * (beadLen(P0.shape, P0.d) / 2 + 1.1)), 1.2); balls.m.push(new THREE.Matrix4().makeScale(1.1, 1.1, 1.1).setPosition(q.p)); bom.spacers++; }
        bom.pins++;
      }
      return hl;
    };
    // Nombre de perles : r.count > 0 = exactement ce nombre (impair : une perle au milieu), dans la limite de la longueur du rang ;
    // 0 = autant que la longueur « devant » (front) en contient. lay(dry) mesure sans dessiner (capacité du rang).
    const want = Math.max(0, Math.round(r.count || 0));
    const lay = (dry, want, odd) => {
      const lim = want ? end - 6 : F, J2 = dry ? [] : J;
      const P_ = (c, P0, k) => dry ? beadLen(P0.shape, P0.d) / 2 + sp + 0.5 + RL : pin(c, P0, k);
      let placed = 0, c = 0, k = 0;
      const full = () => want && placed + 2 > want;
      if (type === 'chapelet') {
        c = -GAP / 2;                                   // jonction au milieu : la boucle « virtuelle » de gauche est en −GAP/2
        if (odd) { const hl = P_(0, pat[0], 0); c = hl; J2.push(c + GAP / 2); k = 1; placed = 1; } else J2.push(0);
        while (!full()) {
          const P0 = pat[k % pat.length], hl = beadLen(P0.shape, P0.d) / 2 + sp + 0.5 + RL;
          if (c + GAP + 2 * hl + RL > lim && (k > 0 || want)) break;
          if (c + GAP + 2 * hl + RL > end - 6) break;
          const center = c + GAP + hl; P_(center, P0, k); c = center + hl; J2.push(c + GAP / 2); k++; placed += 2;
        }
        return { placed, cur: c + RL - RW };            // la chaîne repart de la dernière boucle
      }
      if (type === 'espacees') {
        const step = Math.max(4, r.step || 14);
        if (odd) { const hl = P_(0, pat[0], 0); c = hl; k = 1; placed = 1; }
        while (!full()) {
          const P0 = pat[k % pat.length], hl = beadLen(P0.shape, P0.d) / 2 + sp + 0.5 + RL, seg = k === 0 ? step / 2 : step;
          if (c + seg + 2 * hl > lim && (k > 0 || want)) break;
          if (c + seg + 2 * hl > end - 6) break;
          // chaîne de c à c + seg (les deux côtés), puis un clou
          if (!dry) for (const sg of [1, -1]) { const q = []; for (let u = 0; u <= 8; u++) { const pp = tr.param(sg * (c + seg * u / 8)); q.push([pp.phi, pp.y]); } const { P, Nn } = onBust(q, 0.6); chainAlong(P, Nn, r.chain, links); }
          J2.push(c + seg * 0.5); const center = c + seg + hl; P_(center, P0, k); c = center + hl; k++; placed += 2;
        }
        return { placed, cur: c };
      }
      if (type === 'enfile') {
        if (odd) { const P0 = pat[0], L0 = beadLen(P0.shape, P0.d) + (sp ? 2.2 : 0.4); if (!dry) bead(0, P0); c = L0 / 2; k = 1; placed = 1; }
        J2.push(c);
        while (!full()) {
          const P0 = pat[k % pat.length], L0 = beadLen(P0.shape, P0.d) + (sp ? 2.2 : 0.4);
          if (c + L0 > lim && (k > 0 || want)) break;
          if (c + L0 > end - 6) break;
          if (!dry) { bead(c + L0 / 2, P0); if (sp) for (const sg of [1, -1]) { const q = tr.at(sg * (c + L0 - 1.1), 1.2); balls.m.push(new THREE.Matrix4().makeScale(1.1, 1.1, 1.1).setPosition(q.p)); bom.spacers++; } }
          c += L0; J2.push(c); k++; placed += 2;
        }
        if (!dry) {                                     // fil câblé dans les perles (caché) ; perles à écraser aux deux bouts
          for (const sg of [1, -1]) { const q = tr.at(sg * (c + 1), 1.0); balls.m.push(new THREE.Matrix4().makeScale(1.0, 1.0, 1.0).setPosition(q.p)); }
          bom.wire = (bom.wire || 0) + 2 * c + 40;
        }
        return { placed, cur: c + 2 };
      }
      return { placed: 0, cur: 0 };
    };
    const river = type === 'riviere' ? layRiver(r, ri, tr, end, F, label, tag, J) : null;
    const BIG = 1e6, cap = river ? river.max : type === 'chaine' ? 0 : Math.max(lay(true, BIG, false).placed, lay(true, BIG - 1, true).placed);
    const nb = Math.min(want, cap), done = river || lay(false, nb, nb % 2 === 1), cur = done.cur;
    rowInfo.push({ beads: done.placed, max: cap, cover: type === 'chaine' ? 0 : 2 * cur, ...(river ? { gap: river.gap } : {}) });
    // chaîne jusqu'au fermoir (et toute la longueur pour « chaîne seule »)
    for (const sg of [1, -1]) {
      const q = [], n = Math.max(4, Math.ceil((end - cur) / 2));
      for (let u = 0; u <= n; u++) { const pp = tr.param(sg * (cur + (end - cur) * u / n)); q.push([pp.phi, pp.y]); }
      const { P, Nn } = onBust(q, 0.6); chainAlong(P, Nn, r.chain, links);
    }
    if (type === 'chaine') for (let s = 0; s < F; s += pitchOf(r.chain)) J.push(s);
    rowJunctions.push(J);
    flush(links, chainGeoOf(r.chain), `${label} · chaîne`, tag + ':chaine');
    flush(loops, linkGeo(RL, RL, RW), `${label} · boucles des clous`, tag + ':clous');
    flush(balls, sphereGeo(1), `${label} · perles intercalaires`, tag + ':intercalaires');
    // tiges des clous : cylindre (axe Y) orienté selon la tangente
    const tb = batch(); wires.forEach(([p, t, l]) => { const q = new THREE.Quaternion().setFromUnitVectors(V(0, 1, 0), t); tb.m.push(new THREE.Matrix4().compose(p, q, V(1, Math.max(0.5, l), 1))); bom.metalVol += Math.PI * RW * RW * l; });
    flush(tb, cylGeo(RW * 0.95), `${label} · tiges`, tag + ':clous');
    // fermoir : mousqueton à droite, anneau + chaînette de rallonge à gauche
    {
      const a = tr.at(end + 3), m = new THREE.Mesh(linkGeo(3.2, 1.9, 0.62), metal); m.matrixAutoUpdate = false; m.matrix.copy(mtx(a.p.clone().addScaledVector(a.n, 1), a.t, a.n));
      add(m, 'metal', `${label} · fermoir mousqueton`, tag + ':fermoir'); bom.metalVol += 2 * Math.PI * 2.5 * Math.PI * 0.62 ** 2;
      const b2 = tr.at(-(end + 2)), ring = new THREE.Mesh(linkGeo(2.1, 2.1, 0.45), metal); ring.matrixAutoUpdate = false; ring.matrix.copy(mtx(b2.p.clone().addScaledVector(b2.n, 1), b2.t, b2.n));
      add(ring, 'metal', `${label} · anneau du fermoir`, tag + ':fermoir'); bom.rings++;
      const ext = Math.max(0, Math.min(120, clasp.ext ?? 50));
      if (ext > 0 && ri === 0) {
        const q = []; for (let u = 0; u <= 10; u++) q.push([b2.phi, b2.y - 2 - ext * u / 10]);
        const { P, Nn } = onBust(q, 0.6), eb = batch(); chainAlong(P, Nn, 'fine', eb); flush(eb, chainGeoOf('fine'), 'Chaînette de rallonge', 'clasp:rallonge');
        const P0 = pat[0], bb = beadById(P0.gem), tip = frameAt(b2.phi, b2.y - 3 - ext, 2.6), m2 = new THREE.Mesh(beadGeo('goutte', 3.5, bb), beadMat(bb, false));
        m2.position.copy(tip.p); m2.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(tip.R, tip.U, tip.n)); add(m2, 'gem', 'Rallonge · perle', 'clasp:perle'); countBead(bb, 'goutte', 3.5); bom.headpins++;
      }
    }
    frontY.push(tr.param(0).y);
    yLow = Math.min(yLow, tr.param(0).y - 4); xMax = Math.max(xMax, ...[0.25, 0.5].map(k => Math.abs(tr.at(tr.half * k).p.x)));
  });

  // points d'accroche d'un rang : abscisse demandée ramenée à la jonction la plus proche
  const snap = (ri, s) => { const J = rowJunctions[ri] || [0], a = Math.abs(s); let best = J[0]; for (const j of J) if (Math.abs(j - a) < Math.abs(best - a)) best = j; return Math.sign(s || 1) * best; };
  const ringsB = batch();
  const hang = (ri, s, what, withRing = true) => {    // anneau de jonction sur le rang ri à l'abscisse s ; renvoie (φ, y) sous l'anneau
    const tr = T[ri], hk = Math.abs(s) < 0.6 && riverHook[ri];
    if (hk) {                                          // rivière : sous l'anneau soudé du maillon du milieu
      const y = hk.y - 0.5; if (!withRing) return { phi: 0, y: down(0, y, 0.6), s: 0, ringP: hk.p.clone() };
      const f = frameAt(0, y - 0.7, 1.3); jumpRing(f.p, f.U, f.n, ringsB); links.push({ name: what, child: f.p.clone(), parent: hk.p, tol: 3 });
      return { phi: 0, y: down(0, y - 0.7, 1.6), s: 0, ringP: f.p.clone() };
    }
    if (!withRing) { const a = tr.at(s, 0.6); return { phi: a.phi, y: down(a.phi, a.y, 0.9), s, ringP: a.p.clone() }; }   // pris directement dans le maillon
    const a = tr.at(s, 1.3); jumpRing(a.p, a.t, a.n, ringsB);
    links.push({ name: what, child: a.p.clone(), parent: tr.at(s, 0.6).p, tol: 2.5 });
    return { phi: a.phi, y: down(a.phi, a.y, 1.6), s, ringP: a.p.clone() };
  };

  // abscisse d'accroche sur un rang : n'importe quel maillon d'une chaîne seule, sinon la jonction la plus proche
  const onRow = (ri, s) => { const tr = T[ri], lim = tr.half - CLASP; s = Math.max(-lim, Math.min(lim, s)); return rows[ri].type === 'chaine' ? s : snap(ri, s); };
  // chemin (φ, y) de len mm sur le buste, vers le bas incliné de rot degrés (positif : vers la droite)
  const walk = (phi, y, len, rot) => {
    const q = [[phi, y]], c = Math.cos(rot * Math.PI / 180), sn = Math.sin(rot * Math.PI / 180), e = 0.01; let acc = 0;
    while (acc < len - 1e-6) {
      const st = Math.min(0.5, len - acc), dp = surf(phi + e, y).distanceTo(surf(phi - e, y)) / (2 * e), dy = surf(phi, y + e).distanceTo(surf(phi, y - e)) / (2 * e);
      phi += sn * st / dp; y -= c * st / dy; acc += st; q.push([phi, y]);
    }
    return q;
  };
  /** Pièce suspendue sous l'accroche A (rang ou pont) : chaîne droite de len mm (d'aplomb), puis body(E) au bout. */
  function hangBody(A, len, chain, tag, name, body) {
    let E = A;
    if (len > 0.5) {
      const q = walk(A.phi, A.y, len, 0), { P, Nn } = onBust(q, 0.6), b = batch();
      chainAlong(P, Nn, chain, b); flush(b, chainGeoOf(chain), `${name} · chaîne`, `${tag}:chaine`);
      links.push({ name, child: P[0], parent: A.ringP, tol: 3 });
      const [ph, yy] = q[q.length - 1]; E = { phi: ph, y: down(ph, yy, 0.8), ringP: P[P.length - 1].clone(), P, Nn };
      yLow = Math.min(yLow, yy);
    }
    return body ? body(E) : E;
  }
  // perle au bout d'un clou à tête, suspendue sous E (boucle du clou prise dans l'anneau ou le dernier maillon)
  function dropBead(E, gem, d, shape, tag, name, lat = 0, extra = 0) {
    const bb = beadById(gem), yL0 = down(E.phi, E.y, 0.6), f = frameAt(E.phi, yL0, 0.8), phi = E.phi + lat, yL = down(phi, E.y, 0.6 + extra);   // boucle du clou dans l'anneau, perle écartée de lat
    const lp = new THREE.Mesh(linkGeo(RL, RL, RW), metal); lp.matrixAutoUpdate = false; lp.matrix.copy(mtx(f.p, f.U, f.R)); add(lp, 'metal', `${name} · clou`, tag);
    links.push({ name, child: f.p, parent: E.ringP, tol: 3 });
    const tip = frameAt(phi, down(phi, yL, RL + 0.4), d / 2 + 0.3), m = new THREE.Mesh(beadGeo(shape, d, bb), beadMat(bb, shape === 'facettee' || shape === 'briolette'));
    const top = shape === 'goutte' || shape === 'briolette' ? 0 : beadLen(shape, d) / 2;
    m.position.copy(tip.p).addScaledVector(tip.U, -top); m.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(tip.R, tip.U, tip.n));
    add(m, 'gem', `${name} · perle ${bb.name.toLowerCase()}`, tag + ':perle'); countBead(bb, shape, d); bom.headpins++;
    yLow = Math.min(yLow, tip.p.y - beadLen(shape, d) - 1);
    return m;
  }

  // ---------- 2. Festons ----------
  const swagPts = [];                                  // points bas de chaque feston (dernier étage) pour les pampilles
  const sw = { ...swags, row: Math.min(rows.length - 1, Math.max(0, swags.row || 0)) };
  if (sw.count > 0) {
    const ri = sw.row, tr = T[ri], span = Math.max(0.1, Math.min(0.9, sw.span)) * tr.half * 2, n = Math.round(sw.count);
    const S = []; for (let i = 0; i <= n; i++) S.push(snap(ri, -span / 2 + i * span / n));
    const A = S.map(s => hang(ri, s, 'Feston · accroche'));
    const sb = batch(), loopsS = batch(), levels = Math.max(1, Math.min(3, Math.round(sw.levels || 1)));
    for (let i = 0; i < n; i++) for (let l = 0; l < levels; l++) {
      const a = A[i], b = A[i + 1], sag = Math.max(3, sw.drop) * (1 + 0.7 * l), q = [];
      for (let u = 0; u <= 24; u++) { const t = u / 24; q.push([lerp(a.phi, b.phi, t), lerp(a.y, b.y, t) - sag * 4 * t * (1 - t)]); }
      const { P, Nn } = onBust(q, 0.7 + 0.3 * l);
      links.push({ name: 'Festons', child: P[0], parent: a.ringP, tol: 3 }, { name: 'Festons', child: P[P.length - 1], parent: b.ringP, tol: 3 });
      const bb = beadById(sw.gem), d = Math.max(2, Math.min(12, sw.d || 4));
      if (sw.style === 'perles') {                       // feston tout en perles sur clous
        const cum = [0]; for (let k = 1; k < P.length; k++) cum.push(cum[k - 1] + P[k].distanceTo(P[k - 1]));
        const L = cum[cum.length - 1], pitch = d + 1.0 + 2 * RL + GAP, m = Math.max(1, Math.floor(L / pitch));
        let j = 1;
        for (let k = 0; k < m; k++) {
          const s = (k + 0.5) * L / m; while (j < P.length - 1 && cum[j] < s) j++;
          const kk = (s - cum[j - 1]) / ((cum[j] - cum[j - 1]) || 1), p = P[j - 1].clone().lerp(P[j], kk), t = P[j].clone().sub(P[j - 1]).normalize(), nn = Nn[j];
          const mb = new THREE.Mesh(beadGeo('ronde', d, bb), beadMat(bb, false)); mb.position.copy(p).addScaledVector(nn, d / 2 - 0.5);
          mb.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(nn, t, nn.clone().cross(t))); add(mb, 'gem', `Festons · perle ${bb.name.toLowerCase()}`, 'swag:perle'); countBead(bb, 'ronde', d);
          for (const e of [-1, 1]) loopsS.m.push(mtx(p.clone().addScaledVector(t, e * (d / 2 + 0.5 + RL)), t, k % 2 ? nn.clone().cross(t) : nn)); bom.pins++;
        }
      } else {
        chainAlong(P, Nn, sw.chain, sb);
        const nb = sw.style === 'mixte' || sw.style === 'chaine' ? Math.max(0, Math.min(5, Math.round(sw.beads ?? 1))) : 0;
        for (let k = 0; k < nb; k++) {
          const t = (k + 1) / (nb + 1), idx = Math.round(t * (P.length - 1)), p = P[idx], tt = P[Math.min(P.length - 1, idx + 1)].clone().sub(P[Math.max(0, idx - 1)]).normalize(), nn = Nn[idx];
          const mb = new THREE.Mesh(beadGeo('ronde', d, bb), beadMat(bb, false)); mb.position.copy(p).addScaledVector(nn, d / 2 - 0.4);
          mb.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(nn, tt, nn.clone().cross(tt))); add(mb, 'gem', `Festons · perle ${bb.name.toLowerCase()}`, 'swag:perle'); countBead(bb, 'ronde', d);
        }
      }
      if (l === levels - 1) swagPts.push({ phi: q[12][0], y: down(q[12][0], q[12][1], 0.8), ringP: P[12].clone() });
      yLow = Math.min(yLow, q[12][1] - d);
    }
    flush(sb, chainGeoOf(sw.chain), 'Festons · chaîne', 'swag:chaine');
    flush(loopsS, linkGeo(RL, RL, RW), 'Festons · boucles des clous', 'swag:clous');
    // breloques aux accroches intérieures des festons
    if (deco.type && deco.type !== 'aucun' && deco.at === 'festons') A.slice(1, -1).forEach((a, i) => charm(deco.type, deco.size, a, `Breloque ${i + 1}`, `deco:${i + 1}`, 0.5));
  }
  if (deco.type && deco.type !== 'aucun' && deco.at === 'rang') {
    const tr = T[0], span = 0.5 * tr.half * 2, n = 4;
    for (let i = 0; i <= n; i++) { if (i === n / 2 && focal.type !== 'aucun') continue; const a = hang(0, snap(0, -span / 2 + i * span / n), 'Breloque · accroche'); charm(deco.type, deco.size, a, `Breloque ${i + 1}`, `deco:${i + 1}`, 0.5); }
  }

  // ---------- 3. Pièce centrale (cabochon serti ou breloque) ----------
  let focalBottom = null;
  if (focal.type && focal.type !== 'aucun') {
    const ri = Math.min(rows.length - 1, Math.max(0, focal.row || 0)), fs = focal.s || 0;
    const flen = focal.len || 0, A = hang(ri, fs ? onRow(ri, fs) : 0, 'Pièce centrale · accroche', needRing(focal.type, flen));
    focalBottom = hangBody(A, flen, focal.chain || 'fine', 'focal', 'Pièce centrale',
      E => focal.type === 'breloque' ? charm(focal.motif || 'libellule', Math.max(8, Math.min(45, focal.size || 22)), E, 'Pièce centrale', 'focal', 1.2, focal.turn || 0) : setting(E));
  }
  function setting(A, F = focal, tag = 'focal', name = 'Pièce centrale', lowLoop = dangles.count > 0 && dangles.at === 'focal') {
    const yTop = A.y;
    const cut = cutById(F.cut || 'cabochon-ovale'), w = Math.max(5, Math.min(30, F.w || 10)), geo = gemGeometry(cut, w), { crown, pav } = geo.userData;
    if (cut.style === 'briolette') return briolette(A, F, tag, name, w);
    if (F.frame === 'joaillerie') return jewelHead(A, F, tag, name, w, lowLoop);
    const L = w * cut.ratio, e = 0.45, bezH = Math.max(0.6, Math.min(crown * 0.3, 1.6)), fr = F.frame || 'clos';
    const ext = { clos: 0.9, griffes: 0.9, dentelle: 2.4, perle: 1.7, soleil: 4.8, filigrane: 2.8 }[fr] || 0.9;
    // sens de la pierre : turn = 0 (pointe en bas), 90, 180 (pointe en haut), 270° ; flip (ancien réglage) = 180°
    const turn = (((F.turn ?? (F.flip ? 180 : 0)) + upCut(F.cut)) % 360 + 360) % 360, ta = turn * Math.PI / 180, ca = Math.cos(ta), sa = Math.sin(ta);
    // contour du rondiste de la pierre elle-même (contour recentré comme dans gemGeometry), décalé selon les normales :
    // le serti épouse la forme, pointes et creux compris (07/12/2026)
    const { pts: outline, dir, loc } = rimOf(geo.userData.poly, 96, (x, z) => { const X = x * w / 2, Z = z * L / 2; return V(X * ca + Z * sa, 0, -X * sa + Z * ca); });
    // haut réel du contour sur l'axe (creux d'un cœur compris) : la bélière s'y soude
    const axisZ = sgn => { let best = null; for (const p of outline) if (Math.abs(p.x) < Math.min(w, L) * 0.08 && (best === null || sgn * p.z > sgn * best)) best = p.z; return best ?? sgn * L / 2; };
    const zTop = axisZ(1), zBot = axisZ(-1), G = fr === 'griffes', yG = -pav * 0.4, kG = 0.7, pr = Math.max(0.38, Math.min(0.75, w * 0.045)), yR = G ? yG : -pav * 0.5;
    // bélière à l'arrière du serti, près du buste : une pierre facettée profonde (grand pavillon) ne la décolle plus de
    // l'anneau de la chaîne (06/12/2026 : poire, ovale, marquise ou cœur de plus de 10 mm décrochés) ; soudée au muret
    const yBail = Math.max(-pav + 0.25, Math.min(-pav * 0.5, -pav + 1.0));
    const topZ = G ? zTop * kG + 0.3 + pr * 0.95 : zTop + e + 0.25, bailLocal = V(0, yBail, topZ + 1.6);
    // repère local de la pierre (couronne vers +Y, contour dans XZ, longueur selon Z) → buste : X = −R, Y = N, Z = U
    // la bélière tombe exactement sous l'anneau de jonction (0,7 mm plus bas le long du buste : les deux anneaux s'entrelacent)
    const ph = A.phi || 0, yB = down(ph, yTop, 0.7), target = frameAt(ph, yB, pav + 1.0 + yBail).p;
    let f = frameAt(ph, down(ph, yB, topZ + 1.6), pav + 1.0);
    const g = new THREE.Group(); g.matrixAutoUpdate = false;
    g.matrix.makeBasis(f.R.clone().negate(), f.n, f.U).setPosition(f.p);   // repère direct (X = −R) : pas de pièce retournée
    g.matrix.setPosition(f.p.clone().add(target.clone().sub(bailLocal.clone().applyMatrix4(g.matrix))));
    const st = mats.stone(geo, gemById(F.gem || 'labradorite'), w); st.rotation.y = ta; g.add(st);   // même rotation que le contour du serti
    const mk = []; const push = (m, name) => { m.userData.cast = true; mk.push([m, name]); };
    const perim = outline.reduce((s, p, i) => s + p.distanceTo(outline[(i + 1) % outline.length]), 0);
    const tubeM = (pts, r) => new THREE.Mesh(new THREE.TubeGeometry(new THREE.CatmullRomCurve3(pts, true), Math.max(64, pts.length * 2), r, 8, true), metal);
    const off = (k, y) => outline.map((p, i) => V(p.x + dir[i].x * k, y, p.z + dir[i].z * k));
    if (fr === 'griffes') {
      // serti griffes : galerie (jonc) sous le rondiste, griffes qui montent et se rabattent sur la couronne ; une griffe
      // sur chaque pointe (poire, marquise, cœur, trillion), les autres réparties en miroir
      const gal = outline.map((p, i) => V(p.x * kG + dir[i].x * 0.3, yG, p.z * kG + dir[i].z * 0.3));
      push(tubeM(gal, pr * 0.95), `${name} · galerie`);
      // tenon qui relie la galerie à la bélière, posée à l'arrière près du buste comme sur le serti clos
      rodMeshes(V(0, yG, zTop * kG + 0.3), V(0, yBail, topZ + 0.1), pr * 0.9, metal).forEach(m => push(m, `${name} · bélière`));
      prongIdx(cut, loc, w, L).forEach(i => {
        const p = outline[i], d = dir[i], a0 = gal[i], a1 = V(p.x + d.x * (pr * 0.6), crown * 0.32, p.z + d.z * (pr * 0.6)), a2 = V(p.x - d.x * pr * 0.7, crown * 0.42, p.z - d.z * pr * 0.7);
        rodMeshes(a0, a1, pr, metal).forEach(m => push(m, `${name} · griffe`)); rodMeshes(a1, a2, pr * 0.9, metal).forEach(m => push(m, `${name} · griffe`));
        const tip = new THREE.Mesh(sphereGeo(pr * 1.05), metal); tip.position.copy(a2); push(tip, `${name} · griffe`);
      });
    } else {
      push(wallMesh(outline, e, -pav - 0.3, bezH, metal, dir), `${name} · serti clos`);
      // fond plat sous la pierre
      const sh = new THREE.Shape(outline.map(p => { const k = 1 + e * 0.6 / (Math.hypot(p.x, p.z) || 1); return new THREE.Vector2(p.x * k, p.z * k); }));   // décalage radial : contour en étoile, jamais croisé
      const plate = new THREE.ExtrudeGeometry(sh, { depth: 0.5, bevelEnabled: false, curveSegments: 4 }); plate.rotateX(Math.PI / 2); plate.translate(0, -pav - 0.2, 0);   // recouvre le pied du muret (soudure franche)
      push(new THREE.Mesh(plate, metal), `${name} · fond`);
    }
    const ballsAt = (pts, r, step) => { const out = [], cum = [0]; pts.forEach((p, i) => { if (i) cum.push(cum[i - 1] + p.distanceTo(pts[i - 1])); }); const tot = cum[cum.length - 1] + pts[0].distanceTo(pts[pts.length - 1]); const n = Math.max(6, Math.round(tot / step)); let j = 0; for (let k = 0; k < n; k++) { const s = k * tot / n; while (j < pts.length - 1 && cum[j + 1] < s) j++; out.push(pts[j]); } return out.map(p => { const m = new THREE.Mesh(sphereGeo(r), metal); m.position.copy(p); return m; }); };
    if (fr === 'clos') push(tubeM(off(e + 0.3, yR), 0.42), `${name} · jonc`);
    if (fr === 'perle') { push(tubeM(off(e + 0.2, yR), 0.35), `${name} · jonc`); ballsAt(outline.map((p, i) => { const u = dir[i].clone().normalize(); return V(p.x + dir[i].x * (e + 0.2) + u.x * 0.75, yR, p.z + dir[i].z * (e + 0.2) + u.z * 0.75); }), 0.62, 1.3).forEach(m => push(m, `${name} · perlage`)); }
    if (fr === 'dentelle' || fr === 'filigrane') {
      const nS = Math.max(8, Math.round(perim / 3.2)), scal = ph => outline.map((p, i) => { const th = i / outline.length * Math.PI * 2, k = e + 0.5 + 1.6 * Math.abs(Math.sin(nS * th / 2 + ph)); return V(p.x + dir[i].x * k, yR, p.z + dir[i].z * k); });
      push(tubeM(off(e + 0.25, yR), 0.33), `${name} · jonc`);
      push(tubeM(scal(0), 0.3), `${name} · dentelle`);
      if (fr === 'filigrane') push(tubeM(scal(Math.PI / 2).map(p => p.multiplyScalar(1).setY(yR - 0.25)), 0.24), `${name} · filigrane`);
      outline.forEach((p, i) => { const th = i / outline.length * Math.PI * 2; if (Math.abs(Math.sin(nS * th / 2)) > 0.985 && i % 2 === 0) { const k = e + 2.3, m = new THREE.Mesh(sphereGeo(0.45), metal); m.position.set(p.x + dir[i].x * k, yR, p.z + dir[i].z * k); push(m, `${name} · grains`); } });
    }
    if (fr === 'soleil') {
      push(tubeM(off(e + 0.3, yR), 0.4), `${name} · jonc`);
      const nR = Math.max(16, Math.round(perim / 1.6));
      for (let k = 0; k < nR; k++) {
        const i = Math.round(k / nR * outline.length) % outline.length, p = outline[i], d = dir[i].clone().normalize(), len = k % 2 ? 2.4 : 3.8;
        const a0 = V(p.x + dir[i].x * (e + 0.4), yR, p.z + dir[i].z * (e + 0.4)), a1 = a0.clone().addScaledVector(d, len).setY(yR - 0.3);
        const c = new THREE.Mesh(cylGeo(0.28), metal); c.position.copy(a0).add(a1).multiplyScalar(0.5); c.quaternion.setFromUnitVectors(V(0, 1, 0), a1.clone().sub(a0).normalize()); c.scale.set(1, a0.distanceTo(a1), 1); push(c, `${name} · rayons`);
        const bl = new THREE.Mesh(sphereGeo(k % 2 ? 0.42 : 0.55), metal); bl.position.copy(a1); push(bl, `${name} · rayons`);
      }
    }
    // bélière : boucle en haut du cadre, dans le plan vertical perpendiculaire à la face
    const bail = new THREE.Mesh(linkGeo(1.5, 1.5, 0.45), metal);
    bail.position.copy(bailLocal); bail.rotation.set(0, Math.PI / 2, 0); push(bail, `${name} · bélière`);
    // creux d'un grand cœur : le muret est plus bas dans l'axe qu'à côté, un tenon y descend (23/12/2026)
    if (cut.id === 'coeur' && !G) for (const sg of [1, -1]) { const zc = outline.filter(p => sg * p.z > 0).reduce((b, p) => (Math.abs(p.x) < Math.abs(b.x) ? p : b)).z, zt = sg > 0 ? topZ + 0.1 : zBot - (e + 0.4); if ((sg > 0 || lowLoop) && sg * (zt - zc) > e + 0.3) rodMeshes(V(0, yBail, zc + sg * e * 0.6), V(0, sg > 0 ? yBail : yR, zt), 0.42, metal).forEach(m => push(m, `${name} · ${sg > 0 ? 'bélière' : 'anneau des pampilles'}`)); }
    // anneau du bas, soudé au jonc, pour les pampilles accrochées sous la pièce
    const hasLow = lowLoop, lowZ = G ? zBot * kG - 0.3 - pr * 0.95 - 0.7 : zBot - (e + 0.3 + 1.0);
    if (hasLow) { const lo = new THREE.Mesh(linkGeo(1.0, 1.0, 0.32), metal); lo.position.set(0, yR, lowZ); lo.rotation.set(0, Math.PI / 2, 0); push(lo, `${name} · anneau des pampilles`); }
    const botZ = zBot - ext - 0.3;
    mk.forEach(([m]) => g.add(m));
    group.add(g); g.updateMatrixWorld(true);
    // pièces enregistrées une à une (sélection, poids, export) — la pierre comme pierre, le reste comme métal coulé
    const tagged = (o, kind, name) => o.traverse(x => { if (x.isMesh) parts.push({ mesh: x, stage: 1, kind, name, tag, picked: sel.some(s => tag === s || tag.startsWith(s + ':')), metal: kind === 'metal' ? NM[0] : null, cast: kind === 'metal' }); });
    tagged(st, 'gem', `${name} · ${gemById(F.gem).name.toLowerCase()}`); mk.forEach(([m, name]) => tagged(m, 'metal', name));
    if (sel.some(s => s === tag)) { st.material = mats.selGem; mk.forEach(([m]) => { m.material = mats.sel; }); }
    const bailW = bail.getWorldPosition(new THREE.Vector3());
    links.push({ name, child: bailW, parent: A.ringP, tol: 3.4 });
    const bot = new THREE.Vector3(0, yR, botZ).applyMatrix4(g.matrixWorld);
    yLow = Math.min(yLow, bot.y - 1);
    const info = { gem: gemById(F.gem).name, cut: cut.label, w, L, frame: (FRAMES.find(x => x[0] === fr) || FRAMES[0])[1] };
    if (tag === 'focal') bom.focal = info; else (bom.settings = bom.settings || []).push({ ...info, name });
    const low = new THREE.Vector3(0, yR, lowZ - 1.0).applyMatrix4(g.matrixWorld);       // bas de l'anneau des pampilles
    return { phi: ph, y: bot.y - 1.2, p: low, off: pav + 1.0 + yR, g };
  }
  /** Pierre qui pend, montée sur le vrai chaton de la bague (halo compris), bélière soudée au point haut du chaton. */
  function jewelHead(A, F, tag, name, w, lowLoop) {
    const S = headSpec(F, w), H = headKit(S, 'Chaton', mats), turn = (((F.turn ?? (F.flip ? 180 : 0)) + upCut(F.cut)) % 360 + 360) % 360, ta = turn * Math.PI / 180, ph = A.phi || 0, base = H.lowY - 0.3, v = V(0, 0, 0), up = new THREE.Matrix4().makeRotationY(ta);
    // point du métal le plus haut (sg = 1) ou le plus bas (−1) dans l'axe, sous le rondiste, et encombrement réel dans l'axe
    const tip = sg => {
      let b = null, ext = -1e9; const P0 = H.geo.attributes.position, yM = Math.max(H.girdleY - 0.75, base + 0.45);
      for (let i = 0; i < P0.count; i++) { v.fromBufferAttribute(P0, i).applyMatrix4(up); const z = sg * v.z; if (Math.abs(v.x) < 1.3) ext = Math.max(ext, z); const k = z - 4 * Math.abs(v.x) - 12 * Math.max(0, v.y - yM); if (!b || k > b.k) b = { k, v: v.clone() }; }
      for (const g of H.gems) { const A0 = g.mesh.geometry.attributes.position; for (let i = 0; i < A0.count; i++) { v.fromBufferAttribute(A0, i).applyMatrix4(g.M).applyMatrix4(up); if (Math.abs(v.x) < 1.3) ext = Math.max(ext, sg * v.z); } }
      return { v: b.v, ext };
    };
    const T2 = tip(-1), lowZ = -(T2.ext + 0.35 + 0.95), yLo = Math.min(T2.v.y, base + 1.2);
    const T1 = tip(1), yB0 = Math.min(T1.v.y, base + 1.2), topZ = T1.ext + 0.35, bailL = V(0, yB0, topZ + 1.5), yB = down(ph, A.y, 0.7), h0 = Math.max(0.55, 1.75 - (yB0 - base)), off = y => h0 + y - base;   // la bélière, debout, reste sur la peau
    const f = frameAt(ph, down(ph, yB, bailL.z), 0), target = frameAt(ph, yB, off(yB0)).p, g = new THREE.Group(); g.matrixAutoUpdate = false;
    g.matrix.makeBasis(f.R.clone().negate(), f.n, f.U).setPosition(f.p); g.matrix.setPosition(f.p.clone().add(target.sub(bailL.clone().applyMatrix4(g.matrix))));
    // grande pierre sur une poitrine bombée : elle pivote autour de sa bélière et repose sur la peau, sans y entrer
    { const P0 = H.geo.attributes.position, st = Math.max(1, Math.floor(P0.count / 300)), pts = []; for (let i = 0; i < P0.count; i += st) { v.fromBufferAttribute(P0, i).applyMatrix4(up); if (v.y < H.girdleY) pts.push(v.clone()); } if (lowLoop) pts.push(V(0, yLo - 0.32, lowZ), V(0, yLo - 0.32, lowZ - 1.1));
      for (let k = 0; k < 6; k++) { let need = 0; for (const p0 of pts) { const p = p0.clone().applyMatrix4(g.matrix), arm = bailL.z - p0.z; if (arm < 1) continue; const [ax, bz, cz] = axes(p.y), q = Math.hypot(p.x / ax, (p.z - cz) / bz), dep = (1 - q) * Math.min(ax, bz) + 0.12; need = Math.max(need, dep / arm); }
        if (need <= 0) break; const c0 = bailL.clone().applyMatrix4(g.matrix), ax = new THREE.Vector3().setFromMatrixColumn(g.matrix, 0); g.matrix.premultiply(new THREE.Matrix4().makeTranslation(-c0.x, -c0.y, -c0.z)).premultiply(new THREE.Matrix4().makeRotationAxis(ax, need)).premultiply(new THREE.Matrix4().makeTranslation(c0.x, c0.y, c0.z)); } }
    const list = putKit(g, H, 0, ta, name), more = (o, n) => { g.add(o); list.push([o, 'metal', `${name} · ${n}`]); };
    const bail = new THREE.Mesh(linkGeo(1.5, 1.5, 0.45), metal); bail.position.copy(bailL); bail.rotation.y = Math.PI / 2; more(bail, 'bélière');
    more(rod(V(T1.v.x, T1.v.y, T1.v.z - 0.12), V(0, yB0, topZ + 0.1), 0.42, metal), 'attache de la bélière');
    if (lowLoop) { const lo = new THREE.Mesh(linkGeo(1.0, 1.0, 0.32), metal); lo.position.set(0, yLo, lowZ); lo.rotation.y = Math.PI / 2; more(lo, 'anneau des pampilles'); more(rod(V(T2.v.x, T2.v.y, T2.v.z + 0.12), V(0, yLo, lowZ + 0.95), 0.36, metal), 'attache des pampilles'); }
    group.add(g); g.updateMatrixWorld(true); enlist(list, tag, tag);
    links.push({ name, child: bailL.clone().applyMatrix4(g.matrixWorld), parent: A.ringP, tol: 3.4 });
    const bot = V(0, yLo, -T2.ext - 0.2).applyMatrix4(g.matrixWorld); yLow = Math.min(yLow, bot.y - 1);
    const cut = cutById(S.cut), info = { gem: gemById(S.gem).name, cut: cut.label, w: S.d, L: S.d * cut.ratio, frame: 'Chaton de joaillerie' + haloText(S.halo, H.stones.length - 1) };
    if (tag === 'focal') bom.focal = info; else (bom.settings = bom.settings || []).push({ ...info, name });
    return { phi: ph, y: bot.y - 1.2, p: V(0, yLo, lowZ - 1.0).applyMatrix4(g.matrixWorld), off: off(yLo), g };
  }
  // briolette : pierre pointe en haut, coiffée d'une calotte de métal à pétales, bélière au-dessus — jamais de serti
  // ni de sens réglable, elle pend toujours en goutte (demande de Sébastien, 07/12/2026)
  function briolette(A, F, tag, name, w) {
    const cut = cutById('briolette'), L = w * cut.ratio, geo = gemGeometry(cut, w), gem = gemById(F.gem || 'labradorite');
    const prof = BRIOLETTE_PROFILE;     // profil de gemGeometry (r/w, y/L)
    const rAt = y => { const t = y / L; for (let i = 0; i < prof.length - 1; i++) { const [r0, y0] = prof[i], [r1, y1] = prof[i + 1]; if (t >= y0 && t <= y1) return w * (r0 + (r1 - r0) * (t - y0) / (y1 - y0)); } return 0; };
    const tipY = -1.0, sh = tipY - 0.55 * L, capH = Math.min(0.3 * L, 2.2 + 0.12 * L), th = Math.max(0.35, Math.min(0.55, w * 0.035)), n = 10;
    const outer = [], inner = [];
    for (let k = 0; k <= n; k++) { const ys = 0.55 * L - k / n * capH, r = rAt(ys); outer.push(new THREE.Vector2(r * 1.02 + th, ys + sh)); inner.push(new THREE.Vector2(Math.max(0, r * 0.97), ys + sh)); }
    const pts = [new THREE.Vector2(0, tipY + th + 0.15), ...outer, ...inner.reverse()]; pts[pts.length - 1].x = 0; pts.reverse();   // sens du profil : faces vers l'extérieur
    const capGeo = keep(`cap|${w}`, () => {
      const g = new THREE.LatheGeometry(pts, 48), q = g.attributes.position, yRim = 0.55 * L - capH + sh, band = capH * 0.55;
      for (let i = 0; i < q.count; i++) {   // bord découpé en 6 pétales (pointes vers le bas)
        const y = q.getY(i); if (y > yRim + band) continue;
        const ph = Math.atan2(q.getZ(i), q.getX(i)), kk = 1 - (y - yRim) / band, up = capH * 0.32 * kk * (0.5 + 0.5 * Math.cos(6 * ph));
        const r = Math.hypot(q.getX(i), q.getZ(i)), r2 = r > 1e-6 ? Math.max(r * 0.94, r - up * 0.25) : 0;
        q.setXYZ(i, Math.cos(ph) * r2, y + up, Math.sin(ph) * r2);
      }
      g.computeVertexNormals(); return g;
    });
    const st = mats.stone(geo, gem, w); st.position.y = sh;
    // tige de la calotte, collée dans le haut percé de la pierre, cachée sous la calotte
    const peg = new THREE.Mesh(cylGeo(0.3), metal); peg.position.y = tipY - capH * 0.2 + 0.4; peg.scale.y = capH * 0.4 + 0.8;
    const M = [[new THREE.Mesh(capGeo, metal), 'calotte'], [peg, 'tige'], [st, gem.name.toLowerCase(), 'gem']];
    const top = new THREE.Mesh(cylGeo(0.55), metal); top.position.y = tipY + th - 0.1 + 0.3; top.scale.y = 0.9; M.push([top, 'calotte']);   // col qui reçoit la bélière
    // la goutte pend de sa bélière et s'appuie contre le buste : légère inclinaison autour de la bélière
    const be = -Math.asin(Math.min(0.6, Math.max(0, w / 2 - 0.9) / (2 + 0.73 * L)));
    M.forEach(([m]) => { const r = m.position.y - 1.0; m.position.set(0, 1.0 + r * Math.cos(be), r * Math.sin(be)); m.rotation.x = be; });
    const out = flatPiece(A, M, 1.0 + L * 1.1, 1.6, name, tag);
    const info = { gem: gem.name, cut: cut.label, w, L, frame: 'Calotte et bélière' };
    if (tag === 'focal') bom.focal = info; else (bom.settings = bom.settings || []).push({ ...info, name });
    return out;
  }
  // breloque : motif du catalogue suspendu par un anneau (repère du motif : x → haut, y → extérieur, z → droite)
  function charm(type, size, A, name, tag, thick, turn = 0) {
    const phi = A.phi, yTop = A.y;
    const out = motifParts({ type, size, thick: Math.max(0.5, thick), th: 0 }, { ...mats, metal });
    const g = new THREE.Group(), inner = new THREE.Group(); out.forEach(p => inner.add(p.obj));
    inner.rotation.y = -turn * Math.PI / 180; g.add(inner); g.updateMatrixWorld(true);      // retourné : pointe en haut, de côté…
    const box = new THREE.Box3().setFromObject(g), c = box.getCenter(new THREE.Vector3());
    inner.position.sub(V(box.max.x, 0, c.z));                             // haut du motif (x max) au point d'accroche
    const yC = down(phi, yTop, 2.2), f = frameAt(phi, yC, 0.9), w = new THREE.Group(); w.matrixAutoUpdate = false; w.matrix.makeBasis(f.U, f.n, f.R).setPosition(f.p);
    w.add(g); group.add(w); w.updateMatrixWorld(true);
    const picked = sel.some(s => tag === s || tag.startsWith(s + ':'));
    out.forEach(p => p.obj.traverse(x => { if (!x.isMesh) return; parts.push({ mesh: x, stage: 1, kind: p.kind, name: `${name} · ${p.name}`, tag, picked, metal: p.kind === 'metal' ? NM[0] : null, cast: p.kind === 'metal' }); if (picked) x.material = p.kind === 'gem' ? mats.selGem : mats.sel; }));
    const loop = new THREE.Mesh(linkGeo(1.2, 1.2, 0.4), metal); loop.matrixAutoUpdate = false;
    const top = frameAt(phi, down(phi, yTop, 0.9), 1.1); loop.matrix.copy(mtx(top.p, top.U, top.R)); add(loop, 'metal', `${name} · bélière`, tag);
    links.push({ name, child: top.p, parent: A.ringP, tol: 3.5 });
    bom.charms = bom.charms || []; bom.charms.push({ type, size, name });
    const low = down(phi, yC, box.max.x - box.min.x); yLow = Math.min(yLow, low);
    return { phi, y: low - 0.6, p: frameAt(phi, low, 0.9).p, off: 0.9 };
  }

  // ---------- 4. Pampilles ----------
  if (dangles.count > 0) {
    const n = Math.max(1, Math.min(15, Math.round(dangles.count))), at = dangles.at || 'centre', starts = [];
    if (at === 'festons' && swagPts.length) swagPts.slice(0, n).forEach(p => starts.push(p));
    else if (at === 'focal' && focalBottom) for (let i = 0; i < n; i++) starts.push({ phi: focalBottom.phi + (i - (n - 1) / 2) * 0.045, y: focalBottom.p.y - 0.5, under: true });
    else {
      const tr = T[0], span = at === 'rang' ? 0.5 * tr.half * 2 : (n - 1) * 4.5;
      // au centre avec une pièce centrale : les pampilles l'encadrent au lieu de passer derrière
      const fw = focal.type === 'cabochon' ? Math.max(5, focal.w || 10) / 2 + 4.5 : focal.type === 'breloque' ? Math.max(8, focal.size || 22) * 0.3 + 3 : 0;
      for (let i = 0; i < n; i++) {
        let s = n === 1 ? 0 : -span / 2 + i * span / (n - 1);
        if (at === 'centre' && fw) { const k = i - (n - 1) / 2; s = n === 1 ? 0 : Math.sign(k) * (fw + (Math.abs(k) - (n % 2 ? 1 : 0.5)) * 4.5); if (n % 2 && k === 0) s = 0; }
        const a = hang(0, snap(0, s), 'Pampilles · accroche'); starts.push(a);
      }
    }
    const db = batch(), mid = (starts.length - 1) / 2, bb = beadById(dangles.gem), d = Math.max(2, Math.min(14, dangles.d || 5)), shape = dangles.shape || 'goutte';
    starts.forEach((a, i) => {
      const len = Math.max(4, dangles.len) * (dangles.graded ? 1 - 0.45 * Math.abs(i - mid) / Math.max(1, mid) : 1), q = [];
      let yy = a.y; const P = [], Nn = [];
      for (let u = 0; u <= 10; u++) {                    // descente mesurée le long du buste ; sous la pièce, éventail depuis son anneau
        if (u) yy = down(a.phi, yy, len / 10);
        const k = a.under ? Math.min(1, u / 4) : 1, f = frameAt(a.under ? focalBottom.phi + (a.phi - focalBottom.phi) * Math.min(1, u / 3) : a.phi, yy, a.under ? lerp(focalBottom.off, 0.6, k) : 0.6);
        P.push(f.p); Nn.push(f.n);
      }
      if (a.under) P[0] = focalBottom.p.clone();
      chainAlong(P, Nn, dangles.chain, db);
      links.push({ name: 'Pampilles', child: P[0], parent: a.under ? focalBottom.p : a.ringP, tol: 3 });
      const tip = frameAt(a.phi, down(a.phi, yy, 1.2), d / 2 + 0.3), m = new THREE.Mesh(beadGeo(shape, d, bb), beadMat(bb, shape === 'facettee' || shape === 'briolette'));
      const top = shape === 'goutte' || shape === 'briolette' ? 0 : beadLen(shape, d) / 2;
      m.position.copy(tip.p).addScaledVector(tip.U, -top); m.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(tip.R, tip.U, tip.n));
      add(m, 'gem', `Pampilles · perle ${bb.name.toLowerCase()}`, 'dangle:perle'); countBead(bb, shape, d); bom.headpins++;
      yLow = Math.min(yLow, yy - beadLen(shape, d) - 1.5);
    });
    flush(db, chainGeoOf(dangles.chain), 'Pampilles · chaîne', 'dangle:chaine');
  }
  // ---------- 5. Éléments posés un à un ----------
  const items = Array.isArray(N0.items) ? N0.items : [];
  const ends = new Map(), ponts = new Map();          // bout de chaque chaîne droite, tracé de chaque pont (clé « numéro:côté »)
  const rowOf = r => Math.min(rows.length - 1, Math.max(0, Math.round(r || 0)));
  const cumOf = P => { const c = [0]; for (let k = 1; k < P.length; k++) c.push(c[k - 1] + P[k].distanceTo(P[k - 1])); return c; };
  // point du pont à la fraction t de sa longueur : position, tangente, normale, et (φ, y) pour y suspendre une pièce
  const pontPoint = (pd, t) => {
    const sAt = Math.max(0.03, Math.min(0.97, t)) * pd.L; let j = 1; while (j < pd.P.length - 1 && pd.cum[j] < sAt) j++;
    const kk = (sAt - pd.cum[j - 1]) / ((pd.cum[j] - pd.cum[j - 1]) || 1);
    return { p: pd.P[j - 1].clone().lerp(pd.P[j], kk), t: pd.P[j].clone().sub(pd.P[j - 1]).normalize(), n: pd.Nn[j].clone(),
      phi: lerp(pd.q[j - 1][0], pd.q[j][0], kk), y: lerp(pd.q[j - 1][1], pd.q[j][1], kk) };
  };
  const pontHang = (pd, t, ring) => {
    const a = pontPoint(pd, t);
    if (ring) jumpRing(a.p.clone().addScaledVector(a.n, 0.4), a.t, a.n, ringsB);
    return { phi: a.phi, y: down(a.phi, a.y, ring ? 1.6 : 0.9), ringP: a.p.clone() };
  };
  // extrémité d'un pont : un point d'un rang, ou le bout d'une chaîne droite déjà posée
  const pontEnd = (e, sg, name) => {
    if (e && e.item) {
      const E = ends.get(`${e.item}:${sg}`) || ends.get(`${e.item}:1`);
      if (E) { const f = frameAt(E.phi, E.y, 0.6); jumpRing(f.p, f.U, f.n, ringsB); return { phi: E.phi, y: E.y, ringP: E.ringP.clone() }; }
    }
    const ri = rowOf(e?.row); return hang(ri, onRow(ri, sg * (e?.s ?? 0)), `${name} · accroche`);
  };
  function buildPont(A, B, it, name, tag) {
    const sag = Math.max(0, Math.min(150, it.drop ?? 10)), n = 40, q = [];
    for (let u = 0; u <= n; u++) { const t = u / n; q.push([lerp(A.phi, B.phi, t), lerp(A.y, B.y, t) - sag * 4 * t * (1 - t)]); }
    const { P, Nn } = onBust(q, 0.7), b = batch(), c = it.chain || 'fine';
    chainAlong(P, Nn, c, b); flush(b, chainGeoOf(c), `${name} · chaîne`, `${tag}:chaine`);
    links.push({ name, child: P[0], parent: A.ringP, tol: 3 }, { name, child: P[n], parent: B.ringP, tol: 3 });
    q.forEach(([, y]) => { yLow = Math.min(yLow, y); });
    const cum = cumOf(P), pd = { q, P, Nn, cum, L: cum[cum.length - 1] };
    const d = Math.max(2, Math.min(20, it.d || 6)), nb = Math.min(Math.round(it.beads || 0), beadsMax(pd.L, d));
    if (nb) { const bb = beadById(it.gem); for (let k = 0; k < nb; k++) { const a = pontPoint(pd, (k + 1) / (nb + 1)); threadBead(a.p, a.t, a.n, bb, it.shape, d, tag, name); } }
    return pd;
  }
  function threadBead(p, t, nn, bb, shape, d, tag, name) {   // perle enfilée sur une chaîne (trou selon la chaîne)
    const m = new THREE.Mesh(beadGeo(shape, d, bb), beadMat(bb, shape === 'facettee' || shape === 'briolette'));
    if (isDrop(shape)) hangDrop(m, p, nn, d, t);
    else { m.position.copy(p).addScaledVector(nn, d / 2 - 0.4); m.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(nn, t, nn.clone().cross(t))); }
    add(m, 'gem', `${name} · perle ${bb.name.toLowerCase()}`, tag + ':perle'); countBead(bb, shape, d);
  }
  // pièce plate suspendue (médaille, initiale, barrette, cadenas) : M = [[maillage, nom, nature]] dans un repère local
  // X = droite, Y = haut, Z = face ; haut de la pièce en y = 0, hauteur H, épaisseur th ; bélière au-dessus (en loopX) sauf loop = false
  function flatPiece(E, M, H, th, name, tag, loop = true, loopX = 0) {
    const phi = E.phi, yC = down(phi, E.y, loop ? 2.2 : 1.0), f = frameAt(phi, yC, th / 2 + 0.5), w = new THREE.Group(); w.matrixAutoUpdate = false;
    w.matrix.makeBasis(f.R, f.U, f.n).setPosition(f.p.clone().addScaledVector(f.R, -loopX));   // la bélière tombe sous l'accroche
    if (loop) { const lp = new THREE.Mesh(linkGeo(1.2, 1.2, 0.4), metal); lp.position.set(loopX, 1.0, 0); lp.rotation.set(0, Math.PI / 2, 0); M.push([lp, 'bélière']); }
    M.forEach(([m]) => w.add(m)); group.add(w); w.updateMatrixWorld(true);
    const picked = sel.some(x => tag === x || tag.startsWith(x + ':'));
    M.forEach(([m, nm, kind = 'metal']) => m.traverse(x => { if (!x.isMesh) return;
      parts.push({ mesh: x, stage: 1, kind, name: `${name} · ${nm}`, tag, picked, metal: kind === 'metal' ? NM[0] : null, cast: kind === 'metal' });
      if (picked) x.material = kind === 'gem' ? mats.selGem : mats.sel; }));
    links.push({ name, child: new THREE.Vector3(loopX, loop ? 1.0 : 0, 0).applyMatrix4(w.matrixWorld), parent: E.ringP, tol: 3.5 });
    const lowY = down(phi, yC, H); yLow = Math.min(yLow, lowY - 1);
    return { phi, y: lowY - 0.6, p: frameAt(phi, lowY, 0.9).p, off: 0.9 };
  }
  const plateGeo = (key, shape, depth) => keep(key, () => { const g = new THREE.ExtrudeGeometry(shape, { depth, bevelEnabled: true, bevelThickness: 0.15, bevelSize: 0.15, bevelSegments: 2, curveSegments: 10 }); g.translate(0, 0, -depth / 2); return g; });
  const roundRect = (w, h, r) => { const S = new THREE.Shape(), x = -w / 2, y = -h; r = Math.min(r, w / 2, h / 2);
    S.moveTo(x + r, y); S.lineTo(x + w - r, y); S.quadraticCurveTo(x + w, y, x + w, y + r); S.lineTo(x + w, y + h - r); S.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
    S.lineTo(x + r, y + h); S.quadraticCurveTo(x, y + h, x, y + h - r); S.lineTo(x, y + r); S.quadraticCurveTo(x, y, x + r, y); return S; };
  function medal(E, it, name, tag) {
    const D = Math.max(6, Math.min(30, it.w || 14)), st = it.style || 'lisse', th = st === 'pierre' ? 1.5 : 1.0, M = [];
    const disc = new THREE.Mesh(keep(`med|${D}|${th}`, () => { const g = new THREE.CylinderGeometry(D / 2, D / 2, th, 72); g.rotateX(Math.PI / 2); return g; }), metal);
    disc.position.set(0, -D / 2, 0); M.push([disc, 'médaille']);
    if (st !== 'lisse') { const rim = new THREE.Mesh(keep(`medrim|${D}`, () => new THREE.TorusGeometry(D / 2 - 0.45, 0.45, 10, 80)), metal); rim.position.set(0, -D / 2, th / 2); M.push([rim, 'rebord']); }
    if (st === 'perle') { const rr = D / 2 - 1.6, n = Math.max(12, Math.round(2 * Math.PI * rr / 1.3));
      for (let k = 0; k < n; k++) { const a = 2 * Math.PI * k / n, b = new THREE.Mesh(sphereGeo(0.5), metal); b.position.set(Math.cos(a) * rr, -D / 2 + Math.sin(a) * rr, th / 2); M.push([b, 'perlage']); } }
    if (st === 'pierre') {
      const ws = Math.max(2, Math.min(8, D * 0.24)), geo = gemGeometry(cutById('rond'), ws), sm = mats.stone(geo, gemById(it.stone || 'diamant'), ws);
      sm.rotation.x = Math.PI / 2; sm.position.set(0, -D / 2, th / 2 + 0.05); M.push([sm, gemById(it.stone || 'diamant').name.toLowerCase(), 'gem']);
      const bz = new THREE.Mesh(keep(`medbz|${ws}`, () => new THREE.TorusGeometry(ws / 2 + 0.3, 0.32, 8, 40)), metal); bz.position.set(0, -D / 2, th / 2 + 0.1); M.push([bz, 'serti clos']);
      bom.settings = bom.settings || []; bom.settings.push({ gem: gemById(it.stone || 'diamant').name, cut: 'Rond brillant', w: ws, L: ws, frame: 'Serti clos', name });
    }
    return flatPiece(E, M, D, th, name, tag);
  }
  function initial(E, it, name, tag) {
    const ch = (String(it.letter || 'A').toUpperCase().match(/[A-Z0-9&]/) || ['A'])[0], h = Math.max(6, Math.min(30, it.size || 14)), fk = FONTS[it.font] ? it.font : 'didot';
    const geo = keep(`ini|${fk}|${ch}|${h}`, () => {
      const F = FONTS[fk] || FONTS.serif, shapes = new Font(F).generateShapes(ch, h * 1.35);
      const g = new THREE.ExtrudeGeometry(shapes, { depth: 1.2, bevelEnabled: true, bevelThickness: 0.15, bevelSize: 0.12, bevelSegments: 2, curveSegments: 8 });
      g.computeBoundingBox(); const bb = g.boundingBox; g.translate(-(bb.min.x + bb.max.x) / 2, -bb.max.y, -0.6); g.computeBoundingBox(); return g;
    });
    // bélière sur la matière la plus haute, au plus près du milieu (U, V, Y : sur un jambage)
    const pa = geo.attributes.position, H = geo.boundingBox.max.y - geo.boundingBox.min.y; let lx = 0, best = Infinity;
    for (let i = 0; i < pa.count; i++) if (pa.getY(i) > -H * 0.06 && Math.abs(pa.getX(i)) < best) { best = Math.abs(pa.getX(i)); lx = pa.getX(i); }
    return flatPiece(E, [[new THREE.Mesh(geo, metal), `lettre ${ch}`]], H, 1.2, name, tag, true, lx);
  }
  function barrette(E, it, name, tag, turn) {
    const Lb = Math.max(8, Math.min(45, it.size || 22)), wb = 3.2, horiz = Math.abs(Math.round(turn / 90)) % 2 === 1;
    const sw = horiz ? Lb : wb, sh = horiz ? wb : Lb, geo = plateGeo(`bar|${sw}|${sh}`, roundRect(sw, sh, wb / 2), 1.2);
    return flatPiece(E, [[new THREE.Mesh(geo, metal), 'barrette']], sh, 1.4, name, tag);
  }
  function padlock(E, it, name, tag) {
    const W = Math.max(6, Math.min(20, it.size || 10)), Hb = W * 0.82, T3 = W * 0.3, r = W * 0.28, tube = Math.max(0.45, W * 0.075), M = [];
    // anse : anneau complet dont la moitié basse est prise dans le corps (une seule pièce fermée, étanche)
    const sh = new THREE.Mesh(keep(`padsh|${W}`, () => new THREE.TorusGeometry(r, tube, 10, 44)), metal); sh.position.set(0, -(r + tube), 0); M.push([sh, 'anse']);
    const yb = -(r + tube);
    const body = new THREE.Mesh(plateGeo(`padbd|${W}`, roundRect(W, Hb, W * 0.16), T3), metal); body.position.set(0, yb, 0); M.push([body, 'corps']);
    const hole = new THREE.Mesh(keep(`padkh|${W}`, () => { const g = new THREE.CylinderGeometry(W * 0.06, W * 0.06, 0.3, 16); g.rotateX(Math.PI / 2); return g; }), mats.keyhole || new THREE.MeshStandardMaterial({ color: 0x1a1410, roughness: 0.6 }));
    hole.position.set(0, yb - Hb * 0.45, T3 / 2 + 0.12); M.push([hole, 'serrure']);
    return flatPiece(E, M, (r + tube) + Hb, T3, name, tag, false);
  }
  // pierre sertie clos posée sur la chaîne (chaîne « à stations ») : pierre face au regard, deux boucles le long de la chaîne
  function station(p, t, n, it, name, tag) {
    if (it.frame === 'joaillerie') {
      const S = headSpec({ ...it, gem: it.stone || 'diamant' }, Math.max(2, Math.min(12, it.w || 4)), true), H = headKit(S, 'Station', mats), g = new THREE.Group(), y = H.lowY + 0.1; g.matrixAutoUpdate = false;
      g.matrix.makeBasis(t, n, t.clone().cross(n)).setPosition(p.clone().addScaledVector(n, 0.55 - y)); const list = putKit(g, H, 0, 0, name);
      for (const sx of [-1, 1]) { const x = sx * (H.hx + 0.95), lp = new THREE.Mesh(linkGeo(0.9, 0.9, 0.3), metal); lp.position.set(x, y, 0); g.add(lp); list.push([lp, 'metal', `${name} · boucle`]); const a = rod(V(sx * H.lowR, H.lowY, 0), V(x - sx * 0.85, y, 0), 0.32, metal); g.add(a); list.push([a, 'metal', `${name} · attache`]); }
      group.add(g); g.updateMatrixWorld(true); enlist(list, tag, tag); links.push({ name, child: p.clone().addScaledVector(n, 0.55), parent: p, tol: 1.5 });
      const cut = cutById(S.cut); (bom.settings = bom.settings || []).push({ gem: gemById(S.gem).name, cut: cut.label, w: S.d, L: S.d * cut.ratio, frame: 'Chaton de joaillerie sur chaîne' + haloText(S.halo, H.stones.length - 1), name }); return;
    }
    const ws = Math.max(2, Math.min(10, it.w || 4)), cut = cutById(it.cut || 'rond'), geo = gemGeometry(cut, ws), { crown, pav } = geo.userData, L = ws * cut.ratio, e = 0.4;
    const { pts: outline, dir } = rimOf(geo.userData.poly, 96, (x, z) => V(z * L / 2, 0, x * ws / 2));    // la longueur suit la chaîne
    const g = new THREE.Group(); g.matrixAutoUpdate = false; g.matrix.makeBasis(t, n, t.clone().cross(n)).setPosition(p.clone().addScaledVector(n, pav + 0.5));
    const st = mats.stone(geo, gemById(it.stone || 'diamant'), ws); st.rotation.y = Math.PI / 2; g.add(st);
    const M = [[wallMesh(outline, e, -pav - 0.3, Math.max(0.5, Math.min(crown * 0.3, 1.4)), metal, dir), 'serti clos']];
    const sh = new THREE.Shape(outline.map(q => { const k = 1 + e * 0.6 / (Math.hypot(q.x, q.z) || 1); return new THREE.Vector2(q.x * k, q.z * k); }));
    const plate = new THREE.ExtrudeGeometry(sh, { depth: 0.5, bevelEnabled: false, curveSegments: 4 }); plate.rotateX(Math.PI / 2); plate.translate(0, -pav - 0.2, 0); M.push([new THREE.Mesh(plate, metal), 'fond']);
    for (const sx of [-1, 1]) { const lp = new THREE.Mesh(linkGeo(0.9, 0.9, 0.3), metal); lp.position.set(sx * (L / 2 + e + 0.9), -pav - 0.1, 0); M.push([lp, 'boucle']); }
    M.forEach(([m]) => g.add(m)); group.add(g); g.updateMatrixWorld(true);
    const picked = sel.some(x => tag === x || tag.startsWith(x + ':'));
    st.traverse(x => { if (x.isMesh) parts.push({ mesh: x, stage: 1, kind: 'gem', name: `${name} · ${gemById(it.stone || 'diamant').name.toLowerCase()}`, tag, picked }); });
    M.forEach(([m, nm]) => parts.push({ mesh: m, stage: 1, kind: 'metal', name: `${name} · ${nm}`, tag, picked, metal: NM[0], cast: true }));
    if (picked) { st.traverse(x => { if (x.isMesh) x.material = mats.selGem; }); M.forEach(([m]) => { m.material = mats.sel; }); }
    links.push({ name, child: p.clone().addScaledVector(n, pav + 0.5), parent: p, tol: pav + 1.5 });
    bom.settings = bom.settings || []; bom.settings.push({ gem: gemById(it.stone || 'diamant').name, cut: cut.label, w: ws, L, frame: 'Serti clos sur chaîne', name });
  }

  function placeItem(it0, i) {
    const it = { ...ITEM_DEFAULT, len: ITEM_LEN[it0?.type] ?? 0, ...(it0 || {}) }, ri = rowOf(it.row);
    const label = (ITEM_TYPES.find(t => t[0] === it.type) || ITEM_TYPES[0])[1], tag0 = `item:${i + 1}`, k = i + 1;
    const d = Math.max(2, Math.min(20, it.d || 6));
    if (it.type === 'pont') {
      const a = it.a || { row: 0, s: -30 }, b = it.b || { row: 0, s: 30 };
      const twin = it.mirror && [a, b].every(e => e.item ? ends.has(`${e.item}:-1`) : Math.abs(e.s || 0) > 1);
      (twin ? [1, -1] : [1]).forEach(sg => {
        const tag = sg > 0 ? tag0 : `${tag0}:b`, name = `Élément ${k} · pont de chaîne`;
        ponts.set(`${k}:${sg}`, buildPont(pontEnd(a, sg, name), pontEnd(b, sg, name), it, name, tag));
      });
      return;
    }
    const host = it.on ? ponts.get(`${it.on}:1`) : null;
    if (it.on && !host) return;                       // pont supprimé : la pièce attend
    const hostTwin = it.on && ponts.has(`${it.on}:-1`);
    const sides = it.mirror && (host ? true : Math.abs(it.s || 0) > 1) ? [1, -1] : [1];
    sides.forEach(sg => {
      const tag = sg > 0 ? tag0 : `${tag0}:b`;            // le double en miroir : pièce à part (coulée à part), choisie avec l'original
      const name = `Élément ${k} · ${label.toLowerCase()}`, turn = sg * (it.turn || 0);
      const pd = host ? (sg < 0 && hostTwin ? ponts.get(`${it.on}:-1`) : host) : null;
      const tt = host ? (sg < 0 && !hostTwin ? 1 - (it.t ?? 0.5) : (it.t ?? 0.5)) : 0;
      const s = host ? 0 : onRow(ri, sg * (it.s || 0));
      // point de la chaîne porteuse (rang ou pont) : position, tangente, normale
      const onChain = () => { if (pd) return pontPoint(pd, tt); const a = T[ri].at(s, 0.6); return { p: a.p, t: a.t, n: a.n }; };
      if (it.type === 'perle-rang') {                  // perle enfilée sur la chaîne (trou selon la tangente)
        const a = onChain(), bb = beadById(it.gem); threadBead(a.p, a.t, a.n, bb, it.shape, d, tag, name);
        links.push({ name, child: a.p.clone().addScaledVector(a.n, d / 2 - 0.4), parent: a.p, tol: d / 2 + 1 });
        return;
      }
      if (it.type === 'station') { const a = onChain(); station(a.p, a.t, a.n, it, name, tag); return; }
      const len = Math.max(0, Math.min(300, it.len || 0)), ring = needRing(it.type, len);
      const A = pd ? pontHang(pd, tt, ring) : hang(ri, s, `${name} · accroche`, ring);
      hangBody(A, len, it.chain || 'fine', tag, name, E => {
        // perles enfilées le long d'une chaîne droite, réparties sur sa longueur
        const nb = it.type === 'chaine' && E.P ? Math.min(Math.round(it.beads || 0), beadsMax(len, d)) : 0;
        if (nb) {
          const P = E.P, Nn = E.Nn, cum = cumOf(P), L = cum[cum.length - 1], bb = beadById(it.gem); let j = 1;
          for (let q = 0; q < nb; q++) {
            const sAt = (q + 1) * L / (nb + 1); while (j < P.length - 1 && cum[j] < sAt) j++;
            const kk = (sAt - cum[j - 1]) / ((cum[j] - cum[j - 1]) || 1);
            threadBead(P[j - 1].clone().lerp(P[j], kk), P[j].clone().sub(P[j - 1]).normalize(), Nn[j], bb, it.shape, d, tag, name);
          }
        }
        if (it.type === 'chaine') {
          ends.set(`${k}:${sg}`, E);
          if (it.end === 'perle') dropBead(E, it.gem, Math.min(d, 10), it.shape === 'ronde' ? 'goutte' : it.shape, tag, name);
          else if (it.end === 'breloque') charm(it.motif, Math.max(6, Math.min(40, it.size || 14)), E, name, tag, 0.6, turn);
          return E;
        }
        if (it.type === 'perle') return dropBead(E, it.gem, d, it.shape, tag, name);
        if (it.type === 'grappe') {                    // n perles sur clous à tête, prises dans le même anneau, en éventail
          const n = Math.max(2, Math.min(12, Math.round(it.n || 5)));
          for (let k = 0; k < n; k++) { const u = n === 1 ? 0 : k / (n - 1) - 0.5; dropBead(E, it.gem, d, it.shape, tag, name, u * d * 0.9 / 60, (k % 2) * d * 0.55); }
          return E;
        }
        if (it.type === 'gland') {                     // coupelle (calotte) + n chaînettes de tl mm terminées par une boule
          const n = Math.max(3, Math.min(15, Math.round(it.n || 7))), tl = Math.max(8, Math.min(120, it.tl || 25)), capH = 6, capR = 3.2;
          const lp = frameAt(E.phi, down(E.phi, E.y, 0.4), 1.6), lo = new THREE.Mesh(linkGeo(1.1, 1.1, 0.35), metal); lo.matrixAutoUpdate = false; lo.matrix.copy(mtx(lp.p, lp.U, lp.R));
          add(lo, 'metal', `${name} · bélière de la calotte`, tag); links.push({ name, child: lp.p, parent: E.ringP, tol: 3 });
          const yc = down(E.phi, E.y, 1.4 + capH / 2), fc = frameAt(E.phi, yc, capR), cap = new THREE.Mesh(keep(`cap|${capR}|${capH}`, () => new THREE.CylinderGeometry(0.9, capR, capH, 18, 1, true)), metal);
          cap.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(fc.R, fc.U, fc.n)); cap.position.copy(fc.p); add(cap, 'metal', `${name} · calotte`, tag);
          const yb = down(E.phi, yc, capH / 2 - 0.4), b = batch(), bl = batch();
          for (let k = 0; k < n; k++) {
            const ang = (k / n) * Math.PI * 2, dx = Math.cos(ang) * (capR - 0.8), dz = Math.sin(ang) * (capR - 0.8), q = [];
            const f0 = frameAt(E.phi, yb, capR + dz * 0.6); const ph0 = E.phi + dx / (axes(yb)[0] || 50);
            for (let u = 0; u <= 10; u++) q.push([ph0 + dx * 0.012 * u / 10, u ? down(ph0, yb, tl * u / 10) : yb]);
            const P = [], Nn = []; q.forEach(([ph, yy]) => { const f = frameAt(ph, yy, capR + dz * 0.6 - (capR - 1) * Math.min(1, (yb - yy) / 6)); P.push(f.p); Nn.push(f.n); });
            P[0] = f0.p.clone().addScaledVector(f0.R, dx);
            chainAlong(P, Nn, 'fine', b);
            bl.m.push(new THREE.Matrix4().makeScale(1.1, 1.1, 1.1).setPosition(P[P.length - 1]));
            links.push({ name, child: P[0], parent: fc.p, tol: capR + 1.5 });
            yLow = Math.min(yLow, q[q.length - 1][1] - 2);
          }
          flush(b, chainGeoOf('fine'), `${name} · chaînettes`, `${tag}:chaine`); flush(bl, sphereGeo(1), `${name} · boules`, tag);
          bom.tassels = (bom.tassels || 0) + 1;
          return E;
        }
        if (it.type === 'breloque') return charm(it.motif || 'libellule', Math.max(6, Math.min(40, it.size || 14)), E, name, tag, 0.6, turn);
        if (it.type === 'cabochon') return setting(E, { ...it, w: Math.max(5, Math.min(25, it.w || 8)), turn }, tag, name, false);
        if (it.type === 'medaille') return medal(E, it, name, tag);
        if (it.type === 'initiale') return initial(E, it, name, tag);
        if (it.type === 'barrette') return barrette(E, it, name, tag, turn);
        if (it.type === 'cadenas') return padlock(E, it, name, tag);
        return E;
      });
    });
  }
  // dans l'ordre des dépendances : les pièces sur les rangs, puis les ponts (qui peuvent partir du bout d'une chaîne), puis ce qui pend des ponts
  const level = it => it?.type === 'pont' ? 1 : it?.on ? 2 : 0;
  [0, 1, 2].forEach(L => items.forEach((it, i) => { if (level(it) === L) placeItem(it, i); }));

  // point d'accroche le plus proche d'un point touché : bout d'une chaîne droite, point d'un pont, ou point d'un rang
  const anchorAt = (pt, tag) => {
    const m = /^item:(\d+)(:b)?/.exec(tag || ''), P0 = new THREE.Vector3(...pt);
    if (m) {
      const kk = +m[1], it = items[kk - 1];
      if (it?.type === 'chaine') return { item: kk };
      const pd = it?.type === 'pont' && ponts.get(`${kk}:${m[2] ? -1 : 1}`);
      if (pd) { let bi = 0; pd.P.forEach((p, i) => { if (p.distanceToSquared(P0) < pd.P[bi].distanceToSquared(P0)) bi = i; }); return { on: kk, t: +(pd.cum[bi] / pd.L).toFixed(3) }; }
    }
    let best = null;
    rows.forEach((r, ri) => { const tr = T[ri], lim = tr.half - CLASP; for (let x = -lim; x <= lim; x += 1) { const q = tr.param(x), dd = surf(q.phi, q.y).distanceToSquared(P0); if (!best || dd < best.dd) best = { dd, row: ri, s: x }; } });
    return best ? { row: best.row, s: Math.round(best.s) } : null;
  };
  const pontLen = k => ponts.get(`${k}:1`)?.L || 0;

  flush(ringsB, linkGeo(1.6, 1.6, 0.4), 'Anneaux de jonction', 'rings');

  // ---------- Buste ----------
  if (NK.bust !== false) { const b = new THREE.Mesh(bustMesh(yLow, xMax), bustMat); b.userData.bust = true; group.add(b); }

  // ---------- Contrôles et nomenclature ----------
  const assembly = () => {
    const floating = links.filter(l => l.child.distanceTo(l.parent) > l.tol).map(l => ({ name: l.name, mesh: null, d: +l.child.distanceTo(l.parent).toFixed(2), tol: l.tol }));
    return { total: parts.length, blocks: 1, floating };
  };
  const report = () => {
    const pin = Math.PI * RW * RW, rows2 = rows.map((r, i) => ({ type: r.type, length: T[i].L, drop: T[i].drop, ...rowInfo[i] }));
    let chainVol = 0; bom.chain.forEach((mm, c) => { chainVol += chainVolPerMm(c) * mm; });
    const castVol = parts.filter(p => p.cast).reduce((s, p) => s + meshVolume(p.mesh), 0);
    const loopsVol = (bom.pins * 2 + bom.headpins) * 2 * Math.PI * RL * pin + bom.rings * 2 * Math.PI * 1.6 * Math.PI * 0.16 + bom.spacers * 4 / 3 * Math.PI * 1.1 ** 3 * 0.6;
    const metalVol = chainVol + bom.metalVol + loopsVol + castVol + bom.headpins * pin * 8;
    const beads = [...bom.beads.values()].sort((a, b) => b.n - a.n);
    const stoneG = beads.reduce((s, e) => s + beadVolume(e.shape, e.d) / 1000 * e.b.density * e.n, 0);
    const fmt = (x, k = 1) => x.toFixed(k).replace('.', ',');
    const lines = [];
    rows.forEach((r, i) => lines.push([`Rang ${i + 1}`, `${(ROW_TYPES.find(t => t[0] === r.type) || ROW_TYPES[0])[1]} · ${fmt(T[i].L / 10)} cm · chaîne ${(CHAINS.find(c => c[0] === r.chain) || CHAINS[0])[1].toLowerCase()}`, '1']));
    beads.forEach(e => lines.push([`Perles · ${e.b.name}`, `${(BEAD_SHAPES.find(s => s[0] === e.shape) || BEAD_SHAPES[0])[1].toLowerCase()} Ø ${fmt(e.d)} mm`, `${e.n}`]));
    (bom.river || []).forEach(e => { const c = cutById(e.S.cut); lines.push(['Maillons de rivière', `${gemById(e.S.gem).name}, ${c.label.toLowerCase()} ${fmt(e.S.d, 2)} × ${fmt(e.S.d * c.ratio, 2)} mm` + haloText(e.S.halo), `${e.n}`]); });
    if (bom.focal) lines.push(['Pièce centrale', `${bom.focal.gem}, ${bom.focal.cut.toLowerCase()} ${fmt(bom.focal.w)} × ${fmt(bom.focal.L)} mm · ${bom.focal.frame.toLowerCase()}`, '1']);
    (bom.settings || []).forEach(c => lines.push([c.name.replace(/ · .*/, ''), `cabochon serti · ${c.gem}, ${c.cut.toLowerCase()} ${fmt(c.w)} × ${fmt(c.L)} mm · ${c.frame.toLowerCase()}`, '1']));
    if (bom.tassels) lines.push(['Calottes de gland', `Ø 6,4 mm, hauteur 6 mm`, `${bom.tassels}`]);
    (bom.charms || []).forEach(c => lines.push([c.name, `${((MOTIFS.find(m => m[0] === c.type) || [])[1] || c.type).toLowerCase()} · ${fmt(c.size)} mm`, '1']));
    bom.chain.forEach((mm, c) => lines.push([`Chaîne ${(CHAINS.find(x => x[0] === c) || CHAINS[0])[1].toLowerCase()}`, `longueur totale ${fmt(mm / 10)} cm (prévoir 10 % de marge)`, '']));
    if (bom.pins) lines.push(['Clous à œil', `fil Ø ${fmt(RW * 2)} mm, longueur selon perle + 10 mm`, `${bom.pins}`]);
    if (bom.headpins) lines.push(['Clous à tête', `fil Ø ${fmt(RW * 2)} mm · 30 mm`, `${bom.headpins}`]);
    if (bom.spacers) lines.push(['Perles intercalaires', `métal Ø 2,2 mm`, `${bom.spacers}`]);
    if (bom.rings) lines.push(['Anneaux de jonction', `Ø 3,2 à 4 mm, fil 0,8 mm`, `${bom.rings}`]);
    lines.push(['Fermoir', `mousqueton 10 mm${clasp.ext > 0 ? ` + chaînette de rallonge ${fmt(clasp.ext / 10)} cm` : ''}`, `${rows.length}`]);
    return { rows: rows2, lines, metalG: metalVol / 1000 * NM[3], metalLabel: NM[1], metalKey: NM[0], stoneG, metalVol, beads: beads.reduce((s, e) => s + e.n, 0),
      width: 2 * xMax, drop: Y_TOP - yLow, lengths: rows.map((_, i) => T[i].L) };
  };
  // pièces à couler, une par une (rivière : chaque maillon à part, les identiques fusionnés une fois)
  const castPieces = parts.some(p => p.piece?.startsWith('row')) ? () => { const by = new Map(); for (const p of parts) { const id = p.piece || p.tag; if (!by.has(id)) by.set(id, { m: [], g: [] }); if (p.kind === 'gem') by.get(id).g.push(p); else if (p.cast) by.get(id).m.push(p); } return [...by].filter(([, q]) => q.m.length).map(([id, q]) => ({ id, name: id.startsWith('row') ? 'Maillon' : q.m[0].name.split(' · ')[0], key: q.m[0].key || null, parts: q.m, gems: q.g, cut: null, after: [] })); } : null;
  return { group, parts, ...(castPieces ? { castPieces } : {}), stones: [...(bom.focal ? [bom.focal.w] : []), ...(bom.settings || []).map(c => c.w), ...(bom.river || []).flatMap(e => Array(e.n).fill(e.S.d))], G, head: new THREE.Group(), headR: 0, mode: 'collier', hollowed: 0, splitGap: 0, necklace: true, assembly, report, frontY, yLow, xMax, anchorAt, pontLen };
}

// Muret du serti (contour plan à y constant, de y0 à y1, épaisseur e vers l'extérieur) — même principe que geom.wall
function wallMesh(ring, e, y0, y1, mat, dir = null) {
  const n = ring.length, pos = [], idx = [];
  for (let i = 0; i < n; i++) { const p = ring[i], r = Math.hypot(p.x, p.z) || 1, ox = dir ? dir[i].x : p.x / r, oz = dir ? dir[i].z : p.z / r; pos.push(p.x, y1, p.z, p.x, y0, p.z, p.x + ox * e, y0, p.z + oz * e, p.x + ox * e, y1, p.z + oz * e); }
  for (let k = 0; k < n; k++) for (let q = 0; q < 4; q++) { const k1 = (k + 1) % n, p0 = k * 4 + q, p1 = k * 4 + (q + 1) % 4, q0 = k1 * 4 + q, q1 = k1 * 4 + (q + 1) % 4; idx.push(p0, q0, p1, p1, q0, q1); }
  const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3)); g.setIndex(idx);
  if (signedVol(g) < 0) { const a = g.index.array; for (let i = 0; i < a.length; i += 3) { const t = a[i + 1]; a[i + 1] = a[i + 2]; a[i + 2] = t; } }
  g.computeVertexNormals(); return new THREE.Mesh(g, mat);
}
// contour échantillonné (rayons depuis le centre, pointes comprises) et directions de décalage vers l'extérieur
// (normale moyenne des deux côtés, en onglet limité) ; map(x, z) place un point du contour unitaire dans le repère
function rimOf(poly, n, map) {
  const loc = byAngle(poly, n).filter((p, i, a) => { const q = a[(i + 1) % a.length]; return Math.hypot(p[0] - q[0], p[1] - q[1]) > 1e-4; });   // points confondus (creux du cœur) écartés
  n = loc.length; const pts = loc.map(([x, z]) => map(x, z));
  let A = 0; pts.forEach((p, i) => { const q = pts[(i + 1) % n]; A += p.x * q.z - q.x * p.z; });
  const sg = A >= 0 ? 1 : -1, nrm = (a, b) => { const t = b.clone().sub(a); return V(t.z * sg, 0, -t.x * sg).normalize(); };
  const dir = pts.map((p, i) => {
    const n1 = nrm(pts[(i - 1 + n) % n], p), n2 = nrm(p, pts[(i + 1) % n]), m = n1.clone().add(n2);
    if (m.lengthSq() < 1e-8) return n1; m.normalize(); return m.multiplyScalar(1 / Math.max(0.5, m.dot(n1)));
  });
  return { pts, dir, loc };
}
// griffes : une sur chaque pointe de la taille, les autres en miroir (4, ou 6 au-delà de 9 mm pour les formes sans pointe)
function prongIdx(cut, loc, w, L) {
  const ang = ([x, z]) => Math.atan2(z * L, x * w), n = loc.length, idx = new Set();
  const tips = (cut.points || []).map(([qx, qz]) => { let b = 0, bd = -1e9; loc.forEach((p, i) => { const d = p[0] * qx + p[1] * qz; if (d > bd) { bd = d; b = i; } }); return b; });
  tips.forEach(i => idx.add(i));
  if (tips.length < 3) {
    const base = !tips.length && Math.max(w, L) >= 9 ? [0, 60, 120, 180, 240, 300].map(a => a + 30) : [45, 135, 225, 315];
    for (const a of base) {
      const r = a * Math.PI / 180; if (tips.some(i => Math.abs(Math.atan2(Math.sin(ang(loc[i]) - r), Math.cos(ang(loc[i]) - r))) < 0.55)) continue;
      let b = 0, bd = 1e9; loc.forEach((p, i) => { const d = Math.abs(Math.atan2(Math.sin(ang(p) - r), Math.cos(ang(p) - r))); if (d < bd) { bd = d; b = i; } }); idx.add(b);
    }
  }
  return [...idx].filter(i => i >= 0 && i < n);
}
// barreau rond de a à b (rayon r), boule à chaque bout pour une soudure franche
function rodMeshes(a, b, r, mat) {
  const c = new THREE.Mesh(cylGeo(r), mat); c.position.copy(a).add(b).multiplyScalar(0.5); c.quaternion.setFromUnitVectors(V(0, 1, 0), b.clone().sub(a).normalize()); c.scale.set(1, a.distanceTo(b), 1);
  const s0 = new THREE.Mesh(sphereGeo(r), mat); s0.position.copy(a); return [c, s0];
}
function signedVol(g) {
  const p = g.attributes.position.array, ix = g.index ? g.index.array : null, n = ix ? ix.length : p.length / 3; let v = 0;
  for (let i = 0; i < n; i += 3) {
    const a = (ix ? ix[i] : i) * 3, b = (ix ? ix[i + 1] : i + 1) * 3, c = (ix ? ix[i + 2] : i + 2) * 3;
    v += p[a] * (p[b + 1] * p[c + 2] - p[b + 2] * p[c + 1]) - p[a + 1] * (p[b] * p[c + 2] - p[b + 2] * p[c]) + p[a + 2] * (p[b] * p[c + 1] - p[b + 1] * p[c]);
  }
  return v / 6;
}
function meshVolume(m) { m.updateWorldMatrix(true, false); const s = new THREE.Vector3(); m.matrixWorld.decompose(new THREE.Vector3(), new THREE.Quaternion(), s); return Math.abs(signedVol(m.geometry)) * Math.abs(s.x * s.y * s.z); }
