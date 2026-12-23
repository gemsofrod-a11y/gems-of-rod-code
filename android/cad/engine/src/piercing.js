// Oreille composée (13/12/2026, demande de Sébastien d'après une planche de perceur) : une oreille de présentation et
// ses trous (lobe, 2e et 3e trou, tragus, anti-tragus, daith, rook, anti-hélix, flat, hélix, orbital, industriel,
// contraconch, snug, conque), un bijou par trou. Chaque bijou se lit de part et d'autre de la peau : le décor posé sur la
// face avant (jamais enfoncé dedans), la tige qui traverse l'épaisseur réelle de l'oreille à cet endroit, le fermoir collé
// à la face arrière (poussette papillon, disque plat de labret, bille vissée) ; un anneau passe dans le trou et enjambe le
// bord, son diamètre est agrandi s'il traverserait l'oreille. L'oreille n'est ni pesée ni exportée (comme le buste).
// Repère de l'oreille (ear.js) : x vers l'arrière, y vers le haut, z hors de la tête ; une oreille gauche est le miroir.
import * as THREE from 'three';
import { cutById, gemGeometry } from './cuts.js';
import { headGroup } from './ring.js';
import { gemById } from './gems.js';
import { earGeometry, earField, earPoint, earAt, earNormal, edgeAlong, EAR_HOLES } from './ear.js';
import { BEADS, beadById, beadGeo, beadMat, beadLen } from './necklace.js';
import { EAR_CHAINS, chainDef, segsFor, chainMeshes } from './chains.js';
import { makeWorld } from './physics.js';
import { motifParts } from './catalogue.js';
import { tube } from './geom.js';
import { Font } from 'three/examples/jsm/loaders/FontLoader.js';
import FONTS from './fonts.json' with { type: 'json' };

const V = (x, y, z) => new THREE.Vector3(x, y, z);
const Z = V(0, 0, 1);
const fmt = (x, k = 1) => (+x).toFixed(k).replace('.', ',');

export const EAR_TYPES = [['puce', 'Puce'], ['grappe', 'Fleur'], ['eventail', 'Éventail'], ['grimpeur', 'Grimpeur'], ['pendant', 'Pendant'],
  ['anneau', 'Anneau'], ['clicker', 'Clicker pavé'], ['barre', 'Barre industrielle'], ['cascade', 'Pendant multi-chaînes'], ['manchette', 'Manchette d’oreille'], ['libre', 'Création libre']];
// chaînes d'oreille (13/12/2026, demande de Sébastien : « boucles personnalisées avec plusieurs chaînes ») : posées une à une,
// d'un bijou à un autre (drapées) ou pendantes depuis un bijou, perles enfilées et pièce au bout
export { EAR_CHAINS };
export const CHAIN_ENDS = [['', 'Rien'], ['perle', 'Perle'], ['pierre', 'Pierre sertie'], ['goutte', 'Goutte sertie'], ['bille', 'Bille d’or'], ['etoile', 'Étoile'], ['lune', 'Croissant de lune'], ['coeur', 'Cœur']];
export const CASCADE_PATTERNS = [['degrade', 'Dégradé'], ['v', 'En V'], ['egal', 'Égales']];
export const CASCADE_STYLES = [['barre', 'Barrette'], ['gland', 'Gland (pompon)'], ['eventail', 'Éventail']];
export const CUFF_STYLES = [['lisse', 'Lisse'], ['perle', 'Perlée'], ['pave', 'Pavée'], ['pierre', 'Pierre au centre'], ['torsade', 'Torsadée']];
export const EAR_BEADS = BEADS.map(b => [b.id, b.name]);
export const EAR_BACKS = [['papillon', 'Poussette papillon'], ['disque', 'Disque plat (labret)'], ['bille', 'Bille vissée']];
// Boucle libre (23/12/2026) : attaches en plus des trois fermoirs de tige ; « sans » = on compose d'abord, l'attache se choisit ensuite
export const FREE_BACKS = [['papillon', 'Tige et poussette'], ['disque', 'Tige et disque plat'], ['bille', 'Tige et bille vissée'], ['crochet', 'Crochet'], ['dormeuse', 'Dormeuse'], ['sans', 'Sans attache']];
export const FRAME_SHAPES = [['rond', 'Cercle'], ['ovale', 'Ovale'], ['poire', 'Goutte'], ['coeur', 'Cœur'], ['princesse', 'Carré'], ['losange', 'Losange'], ['marquise', 'Navette']];
export const EAR_SKINS = [['claire', 'Peau claire', 0xeab79b], ['doree', 'Peau dorée', 0xd29a72], ['mate', 'Peau mate', 0xb07850], ['foncee', 'Peau foncée', 0x7a4e34], ['porcelaine', 'Porcelaine', 0xece6dc]];
export const STUD_SETS = [['griffes', 'Griffes'], ['clos', 'Serti clos'], ['bille', 'Bille d’or']];
export const EAR_HOLE_LIST = EAR_HOLES.map(h => [h.id, h.label]);
const LOBES = new Set(['lobe1', 'lobe2', 'lobe3']);
const RINGS = new Set(['anneau', 'clicker']);
const CUFFS = new Set(EAR_HOLES.filter(h => h.cuff).map(h => h.id));
// un pendant à chaînes pend librement : au lobe et sur les bords (pas au fond d'un creux où les chaînes reposeraient dans la conque)
const DANGLE_OK = new Set(['lobe1', 'lobe2', 'lobe3', 'helix', 'helix-bas', 'tragus', 'anti-tragus']);
// messages des contrôles (traduits par l'app : chaînes simples pour scripts/i18n.py)
const ROLE_NAME = { tige: 'Tige', fermoir: 'Fermoir', chaine: 'Chaînes' };
const MSG = ['Enfoncé dans la peau', 'Fermoir dans la peau', 'Tige trop courte', 'Touche la peau entre les trous', 'Touche le bijou voisin', 'Traverse l’oreille',
  'Accrochée à un trou sans bijou', 'Chaîne dans la peau'];
const CHAIN_NAME = 'Chaîne', BACK_NAME = 'Derrière, au fermoir', FAR_MSG = 'Trop loin du bord : la chaîne ne peut pas passer sous l’oreille';

const typeLabel = t => (EAR_TYPES.find(x => x[0] === t) || EAR_TYPES[0])[1];
// Trous percés où l'on veut (19/12/2026, demande de Sébastien) : `at` = « p1 », « p2 »… ; la position (mm) est gardée dans
// le bijou lui-même (J.p = [x, y]) et relue à chaque construction.
const CUSTOM = new Map();
// « Ajouter sur l'oreille » (20/12/2026, demande de Sébastien) : un élément choisi dans la palette apparaît au centre de
// l'oreille (p: 'centre' pour un trou, c: n pour un élément d'une création libre, n = rang d'arrivée pour ne pas les
// empiler), puis se place aux flèches — qui remplacent ce repère par une vraie position.
export function earCentre(k = 0) { const P = earPoint([240, 300]); return { x: P.x + (k % 2 ? 3.4 : 0), y: P.y - 3.4 * k }; }
const customXY = p => Array.isArray(p) ? { x: +p[0] || 0, y: +p[1] || 0 } : p === 'centre' ? earCentre() : null;
/** Position d'un élément de création libre dans le repère du bijou (avant sa rotation), centre de l'oreille résolu. */
export function freeElXY(J, e) {
  if (e.c === undefined || e.c === null || e.x !== undefined) return { x: +e.x || 0, y: +e.y || 0 };
  const P0 = holePos(J.at), off = J.off || [0, 0], C = earCentre(+e.c || 0), dx = C.x - P0.x - (+off[0] || 0), dy = C.y - P0.y - (+off[1] || 0);
  const a = -(+J.rot || 0) * Math.PI / 180; return { x: dx * Math.cos(a) - dy * Math.sin(a), y: dx * Math.sin(a) + dy * Math.cos(a) };
}
/** Trou percé où l'on veut : sa position (centre de l'oreille résolu). */
export function customHoleXY(J) { const r = customXY(J.p); return r ? [r.x, r.y] : [0, 0]; }
export const isCustom = id => /^p\d+$/.test(id || '');
const holeOf = id => isCustom(id) ? { id, label: `Trou ${id.slice(1)}`, p: null, custom: true } : (EAR_HOLES.find(h => h.id === id) || EAR_HOLES[0]);
// Un perceur ne perce jamais à flanc de pli : chaque trou est recalé (1,6 mm au plus) là où la peau est la plus à plat
// — sommet d'un bourrelet ou fond d'un creux —, comme sur l'oreille réelle.
const snapped = new Map();
export function holePos(id) {
  const cu = CUSTOM.get(id), key = cu ? `${id}@${cu.x},${cu.y}` : id;
  if (snapped.has(key)) return snapped.get(key);
  if (CUFFS.has(id)) { const P = earPoint(holeOf(id).p), r = { x: P.x, y: P.y }; snapped.set(id, r); return r; }
  const P = cu ? { x: cu.x, y: cu.y } : isCustom(id) ? earPoint(EAR_HOLES[1].p) : earPoint(holeOf(id).p);
  if (cu) { const C = earPoint(EAR_HOLES.find(h => h.id === 'flat').p);   // touché hors de l'oreille : ramené dessus
    for (let k = 0; k < 60; k++) { const s = earAt(P.x, P.y); if (s.inside && s.edge >= 2) break; P.x += (C.x - P.x) * 0.06; P.y += (C.y - P.y) * 0.06; } }
  let best = { x: P.x, y: P.y, c: Infinity };
  for (let i = -8; i <= 8; i++) for (let j = -8; j <= 8; j++) {
    const x = P.x + i * 0.2, y = P.y + j * 0.2, d2 = (i * i + j * j) * 0.04; if (d2 > 1.6 * 1.6) continue;
    const s = earAt(x, y); if (!s.inside || s.edge < 1.2) continue;
    const n = earNormal(x, y), c = (n.x * n.x + n.y * n.y) / (n.z * n.z) + 0.08 * d2;
    if (c < best.c) best = { x, y, c };
  }
  const r = { x: best.x, y: best.y }; if (snapped.size > 400) snapped.clear(); snapped.set(key, r); return r;
}
/** Bijoux possibles dans un trou : la barre industrielle relie deux trous de l'hélix, elle a le sien. */
export const holeTypes = id => id === 'industriel' ? ['barre'] : CUFFS.has(id) ? ['manchette']
  : isCustom(id) ? EAR_TYPES.map(t => t[0]).filter(t => !RINGS.has(t) && t !== 'barre' && t !== 'manchette')
  : EAR_TYPES.map(t => t[0]).filter(t => t !== 'barre' && t !== 'manchette' && (t !== 'cascade' || DANGLE_OK.has(id)) && (!RINGS.has(t) || holeOf(id).to));
/** Tige : Ø 0,8 mm au lobe (20G, poussette du commerce), Ø 1,2 mm en cartilage (16G, labret des perceurs). */
// un trou percé où l'on veut est « au lobe » s'il est à moins de 8 mm d'un trou de lobe
const isLobe = at => LOBES.has(at) || (CUSTOM.has(at) && [...LOBES].some(l => { const q = holePos(l), c = CUSTOM.get(at); return Math.hypot(q.x - c.x, q.y - c.y) < 8; }));
export const gaugeOf = at => isLobe(at) ? 0.8 : 1.2;
const backDefault = at => isLobe(at) ? 'papillon' : 'disque';
/** Bijou de départ d'un trou (d'après la planche de perceur fournie par Sébastien). */
export function defaultJewel(at) {
  const base = { at, type: 'puce', gem: 'diamant', cut: 'rond', size: 3, set: 'griffes', back: backDefault(at), off: [0, 0], rot: 0 };
  switch (at) {
    case 'lobe1': return { ...base, type: 'grappe', gem: 'saphir', size: 2.8, petalGem: 'diamant', petal: 2.1, n: 6 };
    case 'lobe2': return { ...base, size: 3.2 };
    case 'lobe3': return { ...base, size: 2.8 };
    case 'tragus': return { ...base, gem: 'saphir', size: 2.8 };
    case 'contraconch': return { ...base, gem: 'emeraude', size: 2.4 };
    case 'anti-helix': return { ...base, size: 2.6 };
    case 'flat': return { ...base, type: 'eventail', cut: 'marquise', size: 1.55, n: 4, spread: 70 };
    case 'helix': return { ...base, type: 'grimpeur', n: 5, size: 2.6, small: 1.6, len: 12, dir: -96, bend: 10, middle: 'poire' };
    case 'rook': return { ...base, type: 'pendant', size: 1.8, drop: 'marquise', dropGem: 'diamant', dropSize: 1.8 };
    case 'daith': return { ...base, type: 'clicker', R: 5.2, wire: 1.7, tilt: 70, stones: 11, middle: '' };
    case 'conque': return { ...base, type: 'clicker', R: 7.2, wire: 1.3, tilt: 55, stones: 9, middle: 'marquise', middleSize: 2.4 };
    case 'industriel': return { ...base, type: 'barre', wire: 1.6, ball: 3.2 };
    case 'helix-bas': return { ...base, type: 'anneau', R: 4.6, wire: 1.4, tilt: 40, twist: true };
    case 'orbital': return { ...base, type: 'anneau', R: 5.6, wire: 1.0, tilt: 70, stones: 1 };
    case 'snug': case 'anti-tragus': return { ...base, type: 'anneau', R: 3.4, wire: 0.9, tilt: 50 };
    case 'manchette-haut': case 'manchette-milieu': case 'manchette-bas': return { at, type: 'manchette', bands: 2, wire: 1.1, style: 'pave', gem: 'diamant', size: 1.3, off: [0, 0], rot: 0 };
    default: return { ...base, type: 'puce' };
  }
}
/** Réglages de départ quand on change le type de bijou d'un trou. */
export function jewelOfType(at, type) {
  const d = defaultJewel(at); if (d.type === type) return d;
  const base = { at, gem: 'diamant', cut: 'rond', size: 3, set: 'griffes', back: backDefault(at), off: [0, 0], rot: 0, type };
  return { ...base, ...({ grappe: { gem: 'saphir', size: 2.8, petalGem: 'diamant', petal: 2.1, n: 6 }, eventail: { cut: 'marquise', size: 1.55, n: 5, spread: 88 },
    grimpeur: { n: 5, size: 2.6, small: 1.6, len: 12, dir: -96, bend: 10, middle: 'poire' }, pendant: { size: 2, drop: 'marquise', dropGem: 'diamant', dropSize: 2.2 },
    anneau: { R: 4.2, wire: 1.0, tilt: 45 }, clicker: { R: 5, wire: 1.6, tilt: 60, stones: 9 }, barre: { wire: 1.6, ball: 3.2 },
    cascade: { size: 3, style: 'barre', n: 3, len: 14, step: 6, pattern: 'degrade', spread: 4, chain: 'fine', end: 'perle', endGem: 'perle', endSize: 3, beads: 0 },
    manchette: { bands: 2, wire: 1.1, style: 'pave', size: 1.3 },
    libre: { els: [{ kind: 'pierre', gem: 'diamant', cut: 'rond', size: 2.6, x: 0, y: 0 }, { kind: 'pierre', gem: 'diamant', cut: 'rond', size: 1.8, x: 0, y: -4 }] } }[type] || {}) };
}
export const EAR_DEFAULT = { side: 'droite', skin: 'claire', see: false, holes: ['lobe1', 'lobe2', 'helix', 'tragus'].map(defaultJewel) };

// ---------- Pièces de joaillerie (repère local : y hors de la peau, z vers le haut du bijou, base en y = 0) ----------
let M = null, METAL = null, W = null;              // W : pesanteur (physics.js), une par oreille construite
const tagM = (m, kind, role) => { m.userData.kind = kind; m.userData.role = role; return m; };
// Pierre sertie : le chaton de la bague (headGroup, ring.js) — 19/12/2026, refonte demandée par Sébastien : les griffes
// étaient posées aux coins d'un rectangle (à côté d'une poire ou d'un ovale) et le métal dessous était toujours ovale.
// o : { prongs (nombre), halo, haloStone, haloGem, H } ; set : tout serti de la bague (griffes, griffes-v, clos, tulipe…).
function stone(cutId, gemId, w, { prongs = 4, set = 'griffes', halo = 0, haloStone, haloGem, H } = {}) {
  const st = set === 'bille' || set === 'tension' ? 'griffes' : set;
  const R = headGroup({ cut: cutId || 'rond', gem: gemId || 'diamant', w, setting: st, prongs: prongs === false ? 4 : prongs === true ? 4 : prongs, halo, haloStone, haloGem, H }, { ...M, metal: METAL });
  // platine sous le chaton : la tige (ou le fil d'une création) s'y soude, au centre du rail bas — sous la pointe du pavillon
  R.group.add(new THREE.Mesh(new THREE.CylinderGeometry(R.lowR + 0.05, R.lowR + 0.05, R.lowY + 0.02, 32).translate(0, (R.lowY + 0.02) / 2, 0), METAL));
  if (cutById(cutId || '').id === 'coeur') { const T = new THREE.Group(); T.rotation.y = Math.PI; T.add(...R.group.children); R.group.add(T); }   // cœur dessiné pointe en haut : posé à l'endroit, creux en haut (23/12/2026)
  R.group.traverse(o => { if (o.isMesh) tagM(o, o.userData.kind === 'gem' ? 'gem' : 'metal', 'decor'); });
  R.group.userData.size = 2 * R.outer; R.group.userData.head = R; return R.group;
}
/** Point du métal de la pièce S le plus avancé dans la direction dir (repère de `parent`), 0,1 mm à l'intérieur : une tige s'y soude. */
const ROOT = new THREE.Group();
function metalToward(S, parent, dir) {
  parent.updateMatrixWorld(true); const inv = parent.matrixWorld.clone().invert(), v = V(0, 0, 0); let best = null, bd = -Infinity;
  S.traverse(o => { if (!o.isMesh || o.userData.kind !== 'metal') return; const P = o.geometry.attributes.position, m = o.matrixWorld.clone().premultiply(inv);
    for (let i = 0; i < P.count; i += 3) { v.fromBufferAttribute(P, i).applyMatrix4(m); const d = v.dot(dir); if (d > bd) { bd = d; best = v.clone(); } } });
  return best ? best.addScaledVector(dir, -0.1) : V(0, 0, 0);
}
/** Attache soudée dans l'axe, de l'anneau (0, y) au premier métal de la pièce S : un cœur est creux en haut, son anneau restait dans le vide (23/12/2026). */
function stemTo(S, at, role = 'chaine') {
  (S.parent || S).updateMatrixWorld(true); const v = V(0, 0, 0); let best = null, bd = -Infinity;
  S.traverse(o => { if (!o.isMesh || o.userData.kind !== 'metal') return; const P = o.geometry.attributes.position; for (let i = 0; i < P.count; i++) { v.fromBufferAttribute(P, i).applyMatrix4(o.matrixWorld); const d = v.y - 4 * Math.abs(v.x - at.x); if (d > bd) { bd = d; best = v.clone(); } } });
  best.y -= 0.12; return best.y < at.y - 0.05 ? rodW(at, best, 0.2, role) : null;
}
function ballLocal(r) { const g = new THREE.Group(), b = new THREE.Mesh(new THREE.SphereGeometry(r, 32, 20), METAL); b.position.y = r * 0.92; g.add(tagM(b, 'metal', 'decor')); g.userData.size = 2 * r; return g; }
function rodW(a, b, r, role = 'decor') { const m = new THREE.Mesh(new THREE.CylinderGeometry(r, r, Math.max(0.01, a.distanceTo(b)), 18), METAL); m.position.copy(a).add(b).multiplyScalar(0.5); m.quaternion.setFromUnitVectors(V(0, 1, 0), b.clone().sub(a).normalize()); return tagM(m, 'metal', role); }
function ballW(p, r, role = 'decor') { const m = new THREE.Mesh(new THREE.SphereGeometry(r, 28, 18), METAL); m.position.copy(p); return tagM(m, 'metal', role); }
function tubeW(pts, r, closed = false, role = 'decor') { return tagM(tube(pts, r, METAL, closed), 'metal', role); }   // bouts fermés (geom.js) : un fil ouvert empêchait la fusion du métal pour la fonte

// ---------- Repère sur la peau ----------
/** Repère au point (x, y) mm : N hors de la peau (normale adoucie vers +z, comme une tige percée droit), U vers le haut tourné de rot°, X = N × U. */
function frame(x, y, rot = 0) {
  const s = earAt(x, y), n = earNormal(x, y).lerp(Z, 0.55).normalize(), a = rot * Math.PI / 180;
  const up = V(-Math.sin(a), Math.cos(a), 0), U = up.sub(n.clone().multiplyScalar(up.dot(n))).normalize(), X = n.clone().cross(U);
  return { o: V(x, y, s.front), N: n, U, X, s };
}
// Boucle libre : un élément peut dépasser de l'oreille (sous le lobe, à côté) ; hors de la peau il reste droit, à hauteur du
// point de peau le plus proche en allant vers le trou. ORG = le trou de la boucle en cours, null hors de ce mode.
let ORG = null;
function frameAt(x, y, rot = 0) {
  if (!ORG) return frame(x, y, rot);
  const s = earAt(x, y); if (s.inside && s.edge >= 1) return frame(x, y, rot);
  const L = Math.hypot(ORG.x - x, ORG.y - y), n = Math.max(1, Math.ceil(L / 0.2)); let z = earAt(ORG.x, ORG.y).front;
  for (let k = 0; k <= n; k++) { const q = earAt(x + (ORG.x - x) * k / n, y + (ORG.y - y) * k / n); if (q.inside && q.edge >= 1) { z = q.front; break; } }
  const a = rot * Math.PI / 180, U = V(-Math.sin(a), Math.cos(a), 0);
  return { o: V(x, y, z), N: Z.clone(), U, X: Z.clone().cross(U), s: { ...s, front: z } };
}
const place = (obj, F, lift) => { obj.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(F.X, F.N, F.U)); obj.position.copy(F.o).addScaledVector(F.N, lift); return obj; };
/** Écart à la peau d'un objet posé : côté avant (sg > 0) le plus haut enfoncement sous la face avant, côté arrière (sg < 0)
 *  le plus haut dépassement au-dessus de la face arrière ; mesuré sur les sommets réels (pierre comprise). */
function skinDepth(obj, sg) {
  obj.updateMatrixWorld(true); let m = -Infinity; const v = new THREE.Vector3();
  obj.traverse(o => { if (!o.isMesh) return; const pos = o.geometry.attributes.position, step = Math.max(1, Math.floor(pos.count / 3000));   // chaton de la bague : beaucoup de sommets, échantillon plus fin
    for (let i = 0; i < pos.count; i += step) { v.fromBufferAttribute(pos, i).applyMatrix4(o.matrixWorld); const s = earAt(v.x, v.y); if (!s.inside) continue;
      m = Math.max(m, sg > 0 ? s.front - v.z : v.z - s.back); } });
  return m;
}
/** Pose le décor sur la face avant le long de N, à 0,12 mm de la peau en son point le plus bas ; rend le point d'attache de la tige. */
function seat(obj, F, gap = 0.12) {
  place(obj, F, 0);
  for (let k = 0; k < 8; k++) { const d = skinDepth(obj, 1); if (d === -Infinity) break; const mv = (d + gap) / Math.max(0.3, F.N.z); if (Math.abs(mv) < 0.005) break; obj.position.addScaledVector(F.N, mv); }
  // sur un flanc très incliné, glisser le long de N peut ne pas suffire : on finit en montant droit (le dessous reste à 0,12 mm)
  for (let k = 0; k < 12; k++) { const d = skinDepth(obj, 1); if (d === -Infinity || d + gap < 0.005) break; obj.position.z += d + gap; }
  return obj.position.clone();
}
/** Point le plus haut de la face avant dans un disque de rayon r autour de (x, y). */
const above = (x, y, r) => { let z = -Infinity; for (let i = 0; i <= 8; i++) { const a = i / 8 * 2 * Math.PI, rr = i ? r * 1.1 : 0, s = earAt(x + Math.cos(a) * rr, y + Math.sin(a) * rr); if (s.inside) z = Math.max(z, s.front); } return z; };

// ---------- Tige et fermoir (sous la peau) ----------
// La tige part du dessous du décor, traverse l'oreille le long de −N jusqu'à la face arrière, puis le fermoir s'y colle.
function postAndBack(J, F, base, out, info) {
  const g = gaugeOf(J.at), r = g / 2, pt = d => base.clone().addScaledVector(F.N, -d);
  let tIn = null, tOut = null;
  for (let t = 0; t < 30; t += 0.05) {
    const p = pt(t), s = earAt(p.x, p.y);
    if (!s.inside) { if (tIn !== null) { tOut = t; break; } continue; }
    if (tIn === null && p.z <= s.front) tIn = t;
    if (tIn !== null && p.z <= s.back) { tOut = t; break; }
  }
  if (tIn === null) tIn = 0; if (tOut === null) tOut = tIn + 2.6;
  const back = J.back || backDefault(J.at), C = new THREE.Group();   // repère du fermoir : y = s'éloigne de la peau, vers l'arrière
  if (back === 'papillon') {                         // poussette : deux boucles enroulées posées contre la peau, tube central
    const tube = new THREE.Mesh(new THREE.CylinderGeometry(0.9, 0.9, 3.4, 20), METAL); tube.position.y = 2.1; C.add(tagM(tube, 'metal', 'fermoir'));
    for (const sg of [-1, 1]) { const w = new THREE.Mesh(new THREE.TorusGeometry(1.05, 0.3, 10, 30), METAL); w.position.set(sg * 1.25, 1.35, 0); w.scale.z = 1.3; C.add(tagM(w, 'metal', 'fermoir')); }
  } else if (back === 'bille') {
    const b = new THREE.Mesh(new THREE.SphereGeometry(1.5, 28, 18), METAL); b.position.y = 1.5; C.add(tagM(b, 'metal', 'fermoir'));
  } else {                                           // disque plat Ø 4 × 0,9 : le labret des perceurs, confortable en cartilage
    const d = new THREE.Mesh(new THREE.CylinderGeometry(2, 2, 0.9, 32), METAL); d.position.y = 0.45; C.add(tagM(d, 'metal', 'fermoir'));
  }
  C.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(F.X.clone().negate(), F.N.clone().negate(), F.U)); C.position.copy(pt(tOut));
  for (let k = 0; k < 4; k++) { const d = skinDepth(C, -1); if (d === -Infinity) break; const mv = (d + 0.1) / Math.max(0.3, F.N.z); if (Math.abs(mv) < 0.005) break; C.position.addScaledVector(F.N, -mv); }
  const tC = base.clone().sub(C.position).dot(F.N);
  const len = back === 'papillon' ? Math.max(10, Math.ceil((tC + 3.9) * 2) / 2) : back === 'bille' ? Math.ceil((tC + 1.6) * 2) / 2 : Math.ceil((tC + 0.7) * 2) / 2;
  out.push(C, rodW(base.clone().addScaledVector(F.N, 0.3), pt(len), r, 'tige'));
  // point d'accroche derrière l'oreille (chaîne qui passe sous le lobe et remonte au fermoir) : boucle soudée sous le fermoir
  const bc = C.position.clone().addScaledVector(F.N, back === 'disque' ? -0.45 : -1.2);
  Object.assign(info, { gauge: g, post: len, skin: tOut - tIn, back, backAt: bc, backHook: bc.clone().addScaledVector(F.U, back === 'disque' ? -2.6 : -1.75) });
}

// ---------- Crochet et dormeuse (boucle libre) ----------
/** Fil qui passe dans le trou : devant, il descend jusqu'à un anneau qui porte la boucle ; derrière, il redescend (crochet) ou
 *  repasse sous le bord et se referme sur l'anneau (dormeuse). Rend le point où l'on soude la boucle (bas de l'anneau). */
function earWire(J, x, y, out, info) {
  const wr = 0.4, R = 0.95, under = edgeAlong(x, y, 0, -1), low = J.back === 'dormeuse', drop = Math.max(low ? under + 1.6 : 3.2, Math.min(25, +J.drop || (low ? 0 : 4.5)));
  const s = earAt(x, y), fr = q => { const a = above(x, q, wr); return a === -Infinity ? s.front - 0.4 : a; }, bk = q => { const e = earAt(x, q); return e.inside ? e.back : s.back; };
  // devant et derrière, le fil descend droit, au ras du point le plus bombé du lobe
  const cy = y - drop, span = (f, a, b, m) => { let z = f(a); for (let k = 1; k <= 16; k++) z = m(z, f(a + (b - a) * k / 16)); return z; };
  const cz = span(fr, y - 0.9, cy - R, Math.max) + wr + 0.25, front = [], back = [];
  for (let k = 0; k <= 8; k++) front.push(V(x, cy + R + (y - 1.3 - cy - R) * k / 8, cz));
  const mid = [V(x, y - 0.15, s.front + 0.35), V(x, y, (s.front + s.back) / 2), V(x, y - 0.15, s.back - 0.45)];
  const zb = span(bk, y - 0.9, y - under + 0.2, Math.min) - wr - 0.3;
  if (low) {                                          // le levier passe derrière le lobe, puis dessous, et rejoint l'anneau
    for (let k = 0; k <= 5; k++) back.push(V(x, y - 1.3 - (under - 1.3) * k / 5, zb));
    const yb = y - under - 0.9; back.push(V(x, yb, zb + 0.45)); for (let k = 1; k <= 4; k++) { const u = k / 4; back.push(V(x, yb + (cy + R * 0.2 - yb) * u, zb + 0.45 + (cz - R * 0.2 - zb - 0.45) * u)); }
  } else for (let k = 0; k <= 8; k++) back.push(V(x, y - 1.3 - (Math.max(9, drop + 3) - 1.3) * k / 8, zb - 0.02 * k * k));
  const c = V(x, cy, cz), eye = new THREE.Mesh(new THREE.TorusGeometry(R, wr, 12, 32), METAL); eye.position.copy(c);
  const P = [...front, ...mid, ...back];
  out.push(tubeW(P, wr, false, 'tige'), tagM(eye, 'metal', 'tige')); if (!low) out.push(ballW(P[P.length - 1], wr * 1.05, 'tige'));
  Object.assign(info, { gauge: 2 * wr, skin: s.front - s.back, back: J.back });
  return c.add(V(0, -R, 0));
}

// ---------- Décors posés sur la peau ----------
function decorStud(J) {
  if ((J.set || 'griffes') === 'bille') return ballLocal(Math.max(0.8, (J.size || 3) / 2));
  return stone(J.cut || 'rond', J.gem || 'diamant', J.size || 3, { set: J.set || 'griffes', prongs: +J.prongs || 4, halo: +J.halo || 0, haloStone: +J.haloStone || undefined, haloGem: J.haloGem });
}
function decorFlower(J, stones) {
  // entourage fleur comme chez le joaillier (refait le 20/12/2026, Sébastien trouvait le lobe « trop chargé ») : pétales
  // autour du cœur sur une galerie pleine, tenus par des griffes PARTAGÉES — une entre deux pétales voisins, une entre le
  // cœur et chaque paire de pétales — au lieu de quatre griffes par pierre qui se marchaient dessus.
  const g = new THREE.Group(), n = Math.max(5, Math.min(8, Math.round(J.n || 6))), c = J.size || 2.8, p = J.petal || 2.1;
  const R = Math.max((c + p) / 2 + 0.15, (p + 0.12) / (2 * Math.sin(Math.PI / n))), pl = 0.4, gr = Math.max(0.24, p * 0.13);
  const gem = (cut, id, w, x, z) => { const geo = gemGeometry(cutById(cut), w); geo.computeBoundingBox();
    const m = M.stone(geo, gemById(id), w); m.position.set(x, pl - geo.boundingBox.min.y - 0.08, z); g.add(tagM(m, 'gem', 'decor')); stones.push(w); return m.position.y; };
  const plate = new THREE.Mesh(new THREE.CylinderGeometry(R + p * 0.12, R, pl, 48).translate(0, pl / 2, 0), METAL); g.add(tagM(plate, 'metal', 'decor'));
  const yc = gem(J.cut || 'rond', J.gem || 'saphir', c, 0, 0); let yp = 0;
  for (let k = 0; k < n; k++) { const a = k / n * Math.PI * 2; yp = gem('rond', J.petalGem || 'diamant', p, Math.cos(a) * R, Math.sin(a) * R); }
  const prong = (r, a, y) => { const top = V(Math.cos(a) * r, y + 0.06, Math.sin(a) * r);
    g.add(rodW(V(top.x, pl - 0.05, top.z), top, gr * 0.7)); g.add(ballW(top, gr)); };
  for (let k = 0; k < n; k++) { const a = (k + 0.5) / n * Math.PI * 2;
    prong(R * Math.cos(Math.PI / n), a, yp);                           // entre deux pétales voisins
    prong(c / 2 + gr * 0.55, a, yc); }                                // entre le cœur et la paire de pétales
  g.userData.size = 2 * (R + p * 0.55); return g;
}
function decorFan(J, stones) {
  const g = new THREE.Group(), n = Math.round(J.n || 5), w = J.size || 1.55, spread = (J.spread ?? 88) * Math.PI / 180, cut = J.cut || 'marquise';
  const L = w * (cutById(cut).ratio || 1);
  for (let k = 0; k < n; k++) {
    const a = n === 1 ? 0 : -spread / 2 + spread * k / (n - 1), s = stone(cut, J.gem || 'diamant', w);
    const d = L * 0.62 + w * 0.1; s.position.set(Math.sin(a) * d, 0, Math.cos(a) * d); s.rotation.y = a; g.add(s); stones.push(w);
  }
  const hub = new THREE.Mesh(new THREE.CylinderGeometry(w * 0.55, w * 0.55, 0.6, 24), METAL); hub.position.y = 0.3; g.add(tagM(hub, 'metal', 'decor'));
  for (let k = 0; k < n; k++) { const a = n === 1 ? 0 : -spread / 2 + spread * k / (n - 1); g.add(rodW(V(0, 0.3, 0), V(Math.sin(a) * L * 0.5, 0.3, Math.cos(a) * L * 0.5), Math.max(0.3, w * 0.2))); }
  g.userData.size = 2 * (L * 1.15 + w); return g;
}

// ---------- Chaînes (articulées : contrôlées par leur tracé, pas par contact de maillages) ----------
const GAP = 0.15;
// modèles de chaînes et leur maillon : chains.js ; ck : grosseur (0,6 à 2)
const ckOf = o => clampN(o && o.ck, 0.5, 2.5, 1);
const chainR = (c, k = 1) => chainDef(c || 'fine', k).r;
/** Pose un tracé sur la peau là où il passe devant l'oreille : une chaîne repose sur la peau, jamais dedans. */
function layOn(P, r, keepEnds = true) {
  P.forEach((q, i) => { if (keepEnds && (i === 0 || i === P.length - 1)) return; const s = earAt(q.x, q.y); if (s.inside && q.z < s.front + r + GAP && q.z > s.back - r - GAP) q.z = s.front + r + GAP; });
}
function relax(P, r, n = 4) {
  for (let k = 0; k < n; k++) { for (let i = 1; i < P.length - 1; i++) P[i].lerpVectors(P[i - 1], P[i + 1], 0.5).lerp(P[i], 0.4); layOn(P, r); }
}
const pathLen = P => { let L = 0; for (let i = 1; i < P.length; i++) L += P[i].distanceTo(P[i - 1]); return L; };
/** Chaîne drapée de A à B : la flèche `sag` (mm) se creuse vers le bas, comme une chaîne qui pend entre deux points. */
function drapePath(A, B, sag, r) {
  const n = Math.max(16, Math.ceil(A.distanceTo(B) / 0.4)), P = [];
  for (let i = 0; i <= n; i++) { const t = i / n, q = A.clone().lerp(B, t); q.y -= 4 * sag * t * (1 - t); q.z += 1.2 * sag * t * (1 - t) * 0.15; P.push(q); }
  layOn(P, r); relax(P, r); return P;
}
/** Pose un point hors de l'épaisseur de l'oreille, du côté le plus proche (devant ou derrière). */
function layBoth(P, r) {
  P.forEach((q, i) => { if (i === 0 || i === P.length - 1) return; const s = earAt(q.x, q.y); if (!s.inside || q.z > s.front + r + GAP || q.z < s.back - r - GAP) return;
    q.z = q.z > (s.front + s.back) / 2 ? s.front + r + GAP : s.back - r - GAP; });
}
/**
 * Chaîne qui part de A devant l'oreille, passe sous le bord (le lobe) et remonte derrière jusqu'à B (au fermoir) :
 * la « chaîne arrière » des puces à chaîne. Le creux `sag` se prend sous le bord. Null si le bord est trop loin sous A.
 */
function wrapPath(A, B, sag, r) {
  const x = (A.x + B.x) / 2; let y = Math.min(A.y, B.y), last = null;
  for (let k = 0; k < 90; k++, y -= 0.25) { const s = earAt(x, y); if (!s.inside) break; last = { y, s }; }
  if (!last || earAt(x, y).inside || A.y - y > 22) return null;
  const yb = y - Math.max(1, sag), zf = last.s.front, zb = last.s.back, zm = (zf + zb) / 2, h = (zf - zb) / 2 + r + GAP + 0.6;
  const key = [A, V(A.x * 0.6 + x * 0.4, (A.y + y) / 2, zf + r + GAP), V(x, y + 0.6, zf + r + GAP + 0.2)];
  for (let k = 1; k < 8; k++) { const a = Math.PI * k / 8; key.push(V(x, y - (y - yb) * Math.sin(a) - 0.2, zm + h * Math.cos(a))); }
  key.push(V(x, y + 0.6, zb - r - GAP - 0.2), V(B.x * 0.6 + x * 0.4, (B.y + y) / 2, zb - r - GAP), B);
  const curve = new THREE.CatmullRomCurve3(key), n = Math.max(30, Math.ceil(curve.getLength() / 0.35)), P = curve.getPoints(n);
  for (let k = 0; k < 3; k++) { layBoth(P, r); for (let i = 1; i < P.length - 1; i++) P[i].lerpVectors(P[i - 1], P[i + 1], 0.5).lerp(P[i], 0.5); }
  layBoth(P, r); return P;
}
/** Chaîne qui pend d'aplomb depuis A sur `len` mm (posée sur la peau si elle passe devant l'oreille). */
function hangPath(A, len, r, dx = 0) {
  const n = Math.max(8, Math.ceil(len / 0.4)), P = [];
  for (let i = 0; i <= n; i++) { const t = i / n; P.push(V(A.x + dx * t * t, A.y - len * t, A.z + 0.2 * t)); }
  layOn(P, r); relax(P, r, 2);
  // longueur réelle conservée : le tracé posé sur un relief est plus long, on le raccourcit au bout
  let L = 0; for (let i = 1; i < P.length; i++) { const d = P[i].distanceTo(P[i - 1]); if (L + d > len) { P[i] = P[i - 1].clone().lerp(P[i], (len - L) / d); P.length = i + 1; break; } L += d; }
  return P;
}
const lift = (obj, gap = 0.2) => { for (let k = 0; k < 14; k++) { const d = skinDepth(obj, 1); if (d === -Infinity || d + gap < 0.005) break; obj.position.z += d + gap; } return obj; };
/** Petit anneau de jonction (Ø ext. ~1,6 mm) en p, face vers soi. */
function jumpRing(p, r = 0.55, w = 0.18) { const m = new THREE.Mesh(new THREE.TorusGeometry(r, w, 8, 24), METAL); m.position.copy(p); return tagM(m, 'metal', 'chaine'); }
/** Pièce au bout d'une chaîne qui pend (repère : origine = dernier maillon, y vers le haut, z vers soi). Renvoie le groupe, ou null. */
function chainEnd(spec, stones) {
  const E = V(0, 0, 0);
  const kind = spec.end || '', G = new THREE.Group(), out = { push: (...o) => o.forEach(x => G.add(x)), get length() { return G.children.length; } }; if (!kind) return null;
  const size = Math.max(1.5, Math.min(12, +spec.endSize || 3)), ring = jumpRing(E.clone().add(V(0, -0.5, 0)));
  out.push(ring); const top = E.clone().add(V(0, -1.05, 0));
  const flat = (obj, c) => { obj.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(V(-1, 0, 0), Z.clone(), V(0, 1, 0))); obj.position.copy(c); return obj; };
  if (kind === 'perle') {
    const b = beadById(spec.endBead || 'perle'), shape = spec.endShape || 'ronde', L = beadLen(shape, size), m = new THREE.Mesh(beadGeo(shape, size, b), beadMat(b, shape === 'facettee' || shape === 'briolette'));
    const drop = shape === 'goutte' || shape === 'briolette';
    m.position.copy(top).add(V(0, drop ? -0.8 * size - 0.3 : -L / 2 - 0.5, 0)); tagM(m, 'bead', 'chaine'); out.push(m);
    const pin = tagM(new THREE.Mesh(new THREE.CylinderGeometry(0.2, 0.2, L + 1.2, 8), METAL), 'metal', 'chaine'); pin.position.copy(top).add(V(0, -L / 2 - 0.3, 0)); out.push(pin);
    if (!drop) out.push(ballW(top.clone().add(V(0, -L - 1.1, 0)), 0.45, 'chaine'));
  } else if (kind === 'bille') out.push(ballW(top.clone().add(V(0, -size / 2, 0)), size / 2, 'chaine'));
  else if (kind === 'pierre' || kind === 'goutte') {
    const cut = kind === 'goutte' ? 'poire' : (spec.endCut || 'rond'), S = stone(cut, spec.endGem || 'diamant', size, { set: 'clos' });
    const L = size * (cutById(cut).ratio || 1); flat(S, top.clone().add(V(0, -L / 2 - 0.4, -0.3)));
    if (kind === 'goutte') S.quaternion.multiply(new THREE.Quaternion().setFromAxisAngle(V(0, 1, 0), Math.PI));
    S.traverse(o => { if (o.isMesh) o.userData.role = 'chaine'; }); out.push(S); stones.push(size);
    const lp = tagM(new THREE.Mesh(new THREE.TorusGeometry(0.45, 0.17, 8, 20), METAL), 'metal', 'chaine'); lp.position.copy(top).add(V(0, -0.25, 0)); out.push(lp);
    const stem = stemTo(S, lp.position.clone().add(V(0, -0.45, 0))); if (stem) out.push(stem);
  } else {                                             // breloques plates découpées : étoile, croissant, cœur (0,6 mm d'épaisseur)
    const sh = new THREE.Shape(), R = size / 2;
    if (kind === 'etoile') for (let i = 0; i < 10; i++) { const a = Math.PI / 2 + i * Math.PI / 5, rr = i % 2 ? R * 0.45 : R; i ? sh.lineTo(Math.cos(a) * rr, Math.sin(a) * rr) : sh.moveTo(Math.cos(a) * rr, Math.sin(a) * rr); }
    else if (kind === 'lune') { sh.absarc(0, 0, R, Math.PI * 0.35, Math.PI * 1.65, false); sh.absarc(R * 0.45, 0, R * 0.78, Math.PI * 1.5, Math.PI * 0.5, true); }
    else { sh.moveTo(0, -R); sh.bezierCurveTo(R * 1.1, -R * 0.1, R * 0.9, R * 0.9, 0, R * 0.45); sh.bezierCurveTo(-R * 0.9, R * 0.9, -R * 1.1, -R * 0.1, 0, -R); }
    const g = puffed(sh, R);
    const m = new THREE.Mesh(g, METAL); m.position.copy(top).add(V(0, -R - 0.2, 0)); out.push(tagM(m, 'metal', 'chaine'));
  }
  return G;
}
/** Breloque bombée (étoile, lune, cœur « pilule ») : le bord est arrondi loin vers le centre, le métal accroche la lumière sous tous les angles. */
function puffed(sh, R) {
  const k = R * 0.2, g = new THREE.ExtrudeGeometry(sh, { depth: 0.1, bevelEnabled: true, bevelThickness: Math.max(0.3, R * 0.24), bevelSize: k, bevelOffset: -k, bevelSegments: 7, curveSegments: 22 });
  g.translate(0, 0, -0.05); return g;
}
const q3 = new THREE.Vector3();
const massOf = o => { const b = new THREE.Box3(); o.updateMatrixWorld(true); o.traverse(m => { if (m.isMesh) b.expandByObject(m); }); const s = b.getSize(V(0, 0, 0)); return Math.max(1, Math.min(9, s.x * s.y * s.z * 0.12)); };
/** Tout ce qui est enfilé ou serti sur la chaîne, à la longueur s (mm) : groupe canonique (y = le long, z = vers soi). */
function thread(R, s, obj, o = {}) { const g = new THREE.Group(); g.add(obj); W.rider({ rope: R, s, obj: g, ...o }); return g; }
/**
 * Une chaîne complète : tracé de départ P → chaîne simulée (physics.js), maillons, perles, pièce du bout ; info.chains
 * reçoit sa ligne. at : { a, b } accroches (point fixe par défaut), key : nom gardé d'une construction à l'autre.
 */
function buildChain(P, spec, out, stones, info, label, { key, a, b, both = false, group = null } = {}) {
  const c = spec.chain || 'fine', def = chainDef(c, ckOf(spec)), to = !!spec.to, items = spec.items || [], hide = [];
  const segs = segsFor(def, pathLen(P), to);
  // pierres et perles posées sur la chaîne : les maillons cachés dedans ne sont pas dessinés
  const L = segs.reduce((x, y) => x + y, 0), nb = Math.max(0, Math.min(12, Math.round(+spec.beads || 0))), bd = Math.max(1.5, Math.min(8, +spec.beadD || 2.5));
  items.forEach(it => { if (it.kind === 'station') hide.push([L * itemT(it), stationLen(it) / 2]); });
  const vis = chainMeshes(def, segs.length, METAL, s => hide.some(([x, h]) => Math.abs(s - x) < h));
  const R = W.rope({ key: key || label, P, segs, r: def.r, mass: def.mass, a: a || { at: P[0] }, b: to ? b || { at: P[P.length - 1] } : null, both, group, stiff: def.stiff, pose: vis.pose });
  vis.pose(R); vis.meshes.forEach(m => out.push(tagM(m, 'metal', 'chaine')));
  if (nb) { const b0 = beadById(spec.beadGem || 'perle'); for (let k = 0; k < nb; k++) { const m = tagM(new THREE.Mesh(beadGeo('ronde', bd, b0), beadMat(b0, false)), 'bead', 'chaine'); out.push(thread(R, L * (k + 1) / (nb + 1), m, { half: bd / 2, len: bd * 0.8, mass: bd ** 3 * 0.05 })); } }
  if (!to) { const E = chainEnd(spec, stones); if (E) { out.push(E); W.body({ key: `${R.key}:bout`, obj: E, on: { rope: R, s: L }, mass: massOf(E) }); } }
  const line = { label, chain: c, len: L, beads: nb, end: to ? '' : (spec.end || ''), r: def.r }; Object.defineProperty(line, 'path', { get: () => R.path, enumerable: false });
  (info.chains = info.chains || []).push(line);
  return R;
}

// ---------- Point d'accroche d'un bijou (pour y suspendre des chaînes) ----------
/**
 * Anneau d'accroche soudé au bord d'un décor posé (repère F) ; renvoie le point d'accroche. Retour de Sébastien du 23/12/2026
 * (« j'aime pas trop cette tige, j'aimerais pouvoir la sélectionner pour la rétrécir ») : l'anneau était placé d'après la plus
 * grande dimension de la pièce, au bout d'une tige partie du centre, et tournait avec la pierre (pierre à 180° : tige en l'air).
 * Il se soude maintenant contre le vrai bord du métal, vers le bas ou du côté où part la chaîne (`side`, hookSides), et se règle seul :
 * O = { len : tige en plus (mm), a : angle autour de la pièce depuis cette position (°), w : Ø du fil }. Pièces à part (userData.att → « …:attache »).
 */
function hookUnder(D, F, out, O = {}, side = 0) {
  O = O || {}; D.updateMatrixWorld(true);
  const F0 = frameAt(F.o.x, F.o.y, side + (+O.a || 0)), d = F0.U.clone().addScaledVector(F.N, -F0.U.dot(F.N)).normalize().negate(), r = Math.max(0.15, Math.min(0.6, (+O.w || 0.4) / 2)), R = 0.4 + r;
  const len = Math.max(0, Math.min(20, +O.len || 0)), H = D.userData.head, top = H ? (H.bezel ? H.girdleY + 0.1 : H.railY + 0.25) : 2.2;   // serti clos : le bord est la paroi, à hauteur du rondiste
  // premier métal rencontré en venant du dehors, à chaque hauteur jusqu'au rail haut ; à bord égal, le plus près de la peau
  const metal = []; D.traverse(o => { if (o.isMesh && o.userData.kind === 'metal') metal.push(o); });
  const ray = new THREE.Raycaster(); let e = null, far = -Infinity;
  for (let h = 0.15; h <= top; h += 0.15) {
    ray.set(D.position.clone().addScaledVector(F.N, h).addScaledVector(d, 40), d.clone().negate());
    const q = ray.intersectObjects(metal, false)[0]; if (q && 40 - q.distance > far + 0.08) { far = 40 - q.distance; e = q.point.clone(); }
  }
  if (!e) e = metalToward(D, ROOT, d);
  const ring = jumpRing(e.clone().addScaledVector(d, R + r - 0.1 + len), R, r); ring.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(d.clone().cross(F.N), d, F.N)); ring.userData.role = 'decor';
  lift(ring, 0.15); const rod = rodW(e.clone().addScaledVector(d, -0.15), ring.position.clone().addScaledVector(d, -R), Math.max(0.15, r));
  ring.userData.att = rod.userData.att = true; ring.userData.dir = d.clone(); out.push(ring, rod);
  return ring.position.clone().addScaledVector(d, R - 0.05);
}

// ---------- Pendant multi-chaînes ----------
function cascade(J, F, D, out, stones, info) {
  const n = Math.max(1, Math.min(J.style === 'gland' ? 15 : 9, Math.round(J.n || 3))), len = Math.max(3, +J.len || 14), step = +(J.step ?? 6);
  const style = J.style || 'barre', spread = Math.max(0, +J.spread || 4), size = D.userData.size || 3;
  D.updateMatrixWorld(true); const c0 = D.position.clone().addScaledVector(F.N, 0.5), mid = (n - 1) / 2;   // dans le rail bas du chaton
  const Ls = [...Array(n)].map((_, i) => len + Math.max(0, step) * (J.pattern === 'egal' ? 0 : J.pattern === 'v' ? mid - Math.abs(i - mid) : i));
  const anchors = [], Hg = new THREE.Group(), top = c0.clone().addScaledVector(F.U, -(size / 2 + 0.4));
  // la partie qui pend (calotte ou barrette et ses anneaux) est montée à part, écartée de la peau d'un bloc, puis soudée
  // au serti par une barrette : sur un lobe ou un bord penché, elle ne rentre jamais dans l'oreille
  Hg.position.copy(top);
  if (style === 'gland') {                             // calotte conique sous la pierre, chaînes serrées en pompon
    const cap = new THREE.Mesh(new THREE.CylinderGeometry(0.45, 1.25, 2.4, 24), METAL); cap.position.set(0, -1.2, 0); Hg.add(tagM(cap, 'metal', 'decor'));
    for (let i = 0; i < n; i++) { const a = i / n * 2 * Math.PI; anchors.push(V(Math.cos(a) * 0.85, -2.3, Math.sin(a) * 0.6)); }
  } else {
    const X = V(1, 0, 0), fan = style === 'eventail' && n > 1, w = fan ? 0 : spread, bc = V(0, -0.5, 0);
    if (fan) {                                          // éventail : un ovale ajouré, les chaînes pendent de sa moitié basse (la pesanteur les rassemblerait sinon en un paquet)
      const cr = chainR(J.chain || 'fine', ckOf(J)), rx = Math.max(spread / 2, 2, n * (2 * cr + 0.35) / 1.9), ry = rx * 0.72, oval = []; for (let k = 0; k < 40; k++) { const a = k / 40 * 2 * Math.PI; oval.push(V(Math.sin(a) * rx, bc.y - ry + Math.cos(a) * ry, 0)); }
      Hg.add(tagM(new THREE.Mesh(new THREE.TubeGeometry(new THREE.CatmullRomCurve3(oval, true), 72, 0.34, 12, true), METAL), 'metal', 'decor'), ballW(bc, 0.5));
      for (let i = 0; i < n; i++) { const x = (i / (n - 1) - 0.5) * 2 * rx * 0.95, y = bc.y - ry - ry * Math.sqrt(1 - (x / rx) ** 2), p = V(x, y - 0.3, 0), r = jumpRing(p, 0.5, 0.17); r.userData.role = 'decor'; Hg.add(r); anchors.push(p.clone().add(V(0, -0.45, 0))); }
    } else if (w > 0) Hg.add(rodW(bc.clone().addScaledVector(X, -w / 2 - 0.3), bc.clone().addScaledVector(X, w / 2 + 0.3), 0.38));
    else Hg.add(ballW(bc, 0.5));
    if (!fan) for (let i = 0; i < n; i++) { const u = n === 1 ? 0 : i / (n - 1) - 0.5, p = bc.clone().addScaledVector(X, u * w).add(V(0, -0.65, 0)), r = jumpRing(p, 0.5, 0.17); r.userData.role = 'decor'; Hg.add(r); anchors.push(p.clone().add(V(0, -0.45, 0))); }
  }
  lift(Hg, 0.25); Hg.updateMatrixWorld(true);
  out.push(Hg, rodW(c0, Hg.position.clone().add(V(0, style === 'gland' ? -0.3 : -0.5, 0)), 0.3));
  anchors.forEach(a => a.add(Hg.position));
  const fine = style === 'gland' ? (J.chain === 'forcat' ? 'fine' : J.chain || 'fine') : J.chain || 'fine';
  anchors.forEach((A, i) => {
    const u = n === 1 ? 0 : i / (n - 1) - 0.5, dx = style === 'gland' ? (A.x - anchors.reduce((s, a) => s + a.x, 0) / n) * 0.6 : 0;
    const P = hangPath(A, Ls[i], chainR(fine, ckOf(J)), dx); buildChain(P, { ...J, chain: fine, beads: style === 'gland' ? 0 : J.beads, items: null, to: false }, out, stones, info, `${CHAIN_NAME} ${i + 1}`, { key: `${J.at}:c${i}`, group: `${J.at}:c` });
  });
  info.desc.push(`${n} chaînes de ${fmt(Math.min(...Ls), 0)} à ${fmt(Math.max(...Ls), 0)} mm`);
}

// ---------- Manchette d'oreille (sans trou : elle enserre le rebord) ----------
function cuff(J, out, stones, info) {
  const P0 = earPoint(holeOf(J.at).p), off = J.off || [0, 0];
  let x = P0.x + (+off[0] || 0), y = P0.y + (+off[1] || 0);
  // direction vers l'extérieur : celle où le bord est le plus proche (point posé dehors : on revient d'abord dans l'oreille)
  if (!earAt(x, y).inside) {
    let bi = null; for (let i = 0; i < 72; i++) { const a = i / 72 * 2 * Math.PI; for (let t = 0.1; t < 12; t += 0.1) if (earAt(x + Math.cos(a) * t, y + Math.sin(a) * t).inside) { if (!bi || t < bi.t) bi = { t, a }; break; } }
    if (bi) { x += Math.cos(bi.a) * (bi.t + 0.6); y += Math.sin(bi.a) * (bi.t + 0.6); }
  }
  let best = { d: Infinity, a: 0 }; for (let i = 0; i < 72; i++) { const a = i / 72 * 2 * Math.PI, d = edgeAlong(x, y, Math.cos(a), Math.sin(a)); if (d < best.d) best = { d, a }; }
  const o = V(Math.cos(best.a), Math.sin(best.a), 0), tng = V(-o.y, o.x, 0), wr = Math.max(0.35, (+J.wire || 1.1) / 2), depth = 3.6;
  const R0 = V(x, y, 0).addScaledVector(o, best.d);       // bord
  const nb = Math.max(1, Math.min(3, Math.round(J.bands || 2))), sp = Math.max(1.4, 2 * wr + 0.7), apex = [], fronts = [];
  let skin = 0;
  for (let b = 0; b < nb; b++) {
    const c = R0.clone().addScaledVector(tng, (b - (nb - 1) / 2) * sp), front = [], back = [];
    let e = 0; for (let s = 0.05; s < 6; s += 0.05) { const q = c.clone().addScaledVector(o, -s); if (earAt(q.x, q.y).inside) { e = s; break; } }
    // chaque face est suivie à distance constante le long de sa normale (le bord arrondi descend raide : un simple décalage
    // vertical laisserait le fil entrer dans la peau)
    const at = (s, k) => { const q = c.clone().addScaledVector(o, -s), st = earAt(q.x, q.y); return st.inside ? st[k] : null; };
    for (let s = depth; s >= e; s -= 0.1) {
      const q = c.clone().addScaledVector(o, -s), st = earAt(q.x, q.y); if (!st.inside) continue;
      for (const [k, sg, list] of [['front', 1, front], ['back', -1, back]]) {
        const h = 0.08, a1 = at(s - h, k), a0 = at(s + h, k), f = st[k];
        const du = a1 !== null && a0 !== null ? (a1 - a0) / (2 * h) : a0 !== null ? (f - a0) / h : 0;   // pente vers l'extérieur
        const L = Math.hypot(du, 1), d = wr + GAP;    // normale sortante : (−f′, 1) devant, (f′, −1) derrière
        const p = q.clone().addScaledVector(o, -sg * du / L * d); p.z = f + sg * d / L;
        if (sg > 0) list.push(p); else list.unshift(p);
      }
    }
    for (const L of [front, back]) for (let k = L.length - 2; k > 0; k--) if (L[k].distanceTo(L[k + 1]) < 0.08) L.splice(k, 1);
    const qe = c.clone().addScaledVector(o, -e), se = earAt(qe.x, qe.y), zm = (se.front + se.back) / 2, rad = (se.front - se.back) / 2 + wr + GAP;
    skin = Math.max(skin, se.front - se.back);
    const arc = []; for (let i = 1; i < 12; i++) { const f = i / 12 * Math.PI; arc.push(qe.clone().setZ(zm).addScaledVector(o, rad * Math.sin(f) + 0.2 * Math.sin(f)).add(V(0, 0, rad * Math.cos(f)))); }
    if (!front.length || !back.length) continue;
    const pts = [...front, ...arc, ...back];             // face avant (du dedans vers le bord), tour du bord, dos (du bord vers le dedans)
    if (J.style === 'torsade') for (let k = 0; k < 2; k++) out.push(tubeW(pts.map((q, i) => q.clone().addScaledVector(tng, Math.cos(i * 0.9 + k * Math.PI) * wr * 0.45).add(V(0, 0, Math.sin(i * 0.9 + k * Math.PI) * wr * 0.45))), wr * 0.6));
    else out.push(tubeW(pts, wr));
    for (const end of [pts[0], pts[pts.length - 1]]) out.push(ballW(end, wr * 1.15));
    apex.push(arc[5]); fronts.push(front);
  }
  const nbo = fronts.length;
  if (nbo > 1) {                                       // les bandes sont reliées au sommet du bord et au bout de la face avant
    out.push(tubeW(nbo > 2 ? apex : [apex[0], apex[0].clone().lerp(apex[1], 0.5), apex[1]], wr * 0.8));
    const f0 = fronts[0][0], f1 = fronts[nbo - 1][0]; out.push(tubeW([f0, f0.clone().lerp(f1, 0.5), f1], wr * 0.7));
  }
  // décor sur la face avant (milieu de chaque bande)
  const st0 = stones.length, sz = Math.max(0.8, +J.size || 1.3);
  fronts.forEach((front, b) => {
    const k = Math.floor(front.length * 0.55), p = front[k]; if (!p) return;
    if (J.style === 'perle') out.push(ballW(p.clone().add(V(0, 0, wr * 0.6)), wr * 1.25));
    if (J.style === 'pave' || (J.style === 'pierre' && b === Math.floor((nb - 1) / 2))) {
      const w = J.style === 'pierre' ? Math.max(sz, 2.2) : sz, F = frame(p.x, p.y, 0), S = stone(J.style === 'pierre' ? (J.cut || 'rond') : 'rond', J.gem || 'diamant', w, { set: 'clos' });
      place(S, { ...F, o: p.clone() }, 0); S.position.z = p.z - wr * 0.4; lift(S, 0.12); out.push(S); stones.push(w);
    }
  });
  const hk = nbo ? fronts[nbo - 1][0].clone() : R0.clone();
  info.hook = hk.add(V(0, -wr - 0.4, 0)); info.cuff = true; info.skin = skin; info.stones = stones.length - st0;
  info.desc.unshift(nbo > 1 ? `${nbo} bandes` : 'Une bande', `Fil de ${fmt(2 * wr)} mm`, 'Sans trou, enserre le rebord');
}

// ---------- Un bijou ----------
// ---------- Création libre : éléments posés un à un ----------
export const FREE_KINDS = [['pierre', 'Pierre'], ['bille', 'Bille d’or'], ['perle', 'Perle'], ['motif', 'Motif'], ['barrette', 'Barrette'], ['pampille', 'Pampille'], ['cadre', 'Cadre']];
const freeName = k => (FREE_KINDS.find(x => x[0] === k) || FREE_KINDS[0])[1];
function freeLabel(e, w) {
  const k = e.kind || 'pierre';
  if (k === 'barrette') return `Barrette ${fmt(+e.len || 8)} mm`;
  if (k === 'pampille') return `Pampille ${fmt(+e.len || 15, 0)} mm`;
  if (k === 'cadre') return `Cadre ${fmt(w)} mm`;
  if (k === 'motif') return `Motif ${fmt(w)} mm`;
  return `${freeName(k)} ${fmt(w)} mm`;
}
/** Un élément de création libre, repère local (y hors de la peau, z vers le haut) : pierre, bille, perle, motif, barrette, pampille. */
function freeEl(e, w, stones, J) {
  const k = e.kind || 'pierre';
  if (k === 'bille' || k === 'pampille') return ballLocal(w / 2);
  if (k === 'perle') {                                // perle sur une coupelle (tige collée dans la perle, comme une puce perle)
    const b = beadById(e.bead || 'perle'), g = new THREE.Group();
    g.add(tagM(new THREE.Mesh(new THREE.CylinderGeometry(w * 0.26, w * 0.2, 0.5, 24).translate(0, 0.25, 0), METAL), 'metal', 'decor'));
    const m = new THREE.Mesh(beadGeo('ronde', w, b), beadMat(b, false)); m.position.y = 0.45 + w / 2; g.add(tagM(m, 'bead', 'decor'));
    g.userData.size = w; return g;
  }
  if (k === 'cadre') {                                // fil d'or fermé posé à plat : cercle, ovale, goutte, cœur, carré, losange, navette
    const g = new THREE.Group(), r = Math.max(0.35, Math.min(1, (+e.wire || 0.9) / 2)), id = e.shape || 'rond', c = cutById(id === 'losange' ? 'princesse' : id), R = Math.max(1, w / 2 - r);
    let P = c.outline().map(([x, z]) => [x * R, z * R * (c.ratio || 1)]);
    if (id === 'losange') P = P.map(([x, z]) => [(x - z) * 0.62, (x + z) * 0.95]);
    // points régulièrement espacés : les angles restent nets (fil droit d'un angle à l'autre, boule à chaque pointe)
    const Q = P.filter((p, i) => { const q = P[(i + 1) % P.length]; return Math.hypot(p[0] - q[0], p[1] - q[1]) > 1e-3; }).map(([x, z]) => V(x, r, z)), path = new THREE.CurvePath();
    Q.forEach((p, i) => path.add(new THREE.LineCurve3(p, Q[(i + 1) % Q.length])));
    Q.forEach((p, i) => { const a = Q[(i + Q.length - 1) % Q.length], b = Q[(i + 1) % Q.length]; if (p.clone().sub(a).angleTo(b.clone().sub(p)) > 0.35) { const m = new THREE.Mesh(new THREE.SphereGeometry(r, 18, 12), METAL); m.position.copy(p); g.add(tagM(m, 'metal', 'decor')); } });
    g.add(tagM(new THREE.Mesh(new THREE.TubeGeometry(path, Math.max(96, Q.length * 4), r, 12, true), METAL), 'metal', 'decor'));
    g.userData.size = w; return g;
  }
  if (k === 'motif') {                                // motif du catalogue posé à plat sur la peau, sa pointe vers le haut
    const g = new THREE.Group(), inner = new THREE.Group();
    motifParts({ type: e.motif || 'feuille', size: w, thick: 0.6, gem: e.gem || 'diamant', cut: e.cut || 'rond' }, { ...M, metal: METAL }).forEach(p => {
      p.obj.traverse(o => { if (o.isMesh) tagM(o, p.kind === 'gem' ? 'gem' : 'metal', 'decor'); }); inner.add(p.obj); if (p.stone) stones.push(p.stone); });
    inner.rotation.y = -Math.PI / 2; g.add(inner); if (e.flip) g.scale.x = -1; g.updateMatrixWorld(true);
    const box = new THREE.Box3().setFromObject(g), c = box.getCenter(V(0, 0, 0)); inner.position.set(e.flip ? c.x : -c.x, -box.min.y, -c.z);
    g.userData.size = Math.max(box.max.z - box.min.z, 1); return g;
  }
  if (k === 'barrette') {                             // barrette lisse, ou sertie de pierres en serti clos sur toute sa longueur
    const L = Math.max(2, +e.len || 8), r = Math.max(0.35, w / 2), g = new THREE.Group();
    const bar = new THREE.Mesh(new THREE.CapsuleGeometry(r, Math.max(0.01, L - 2 * r), 8, 20), METAL); bar.rotation.x = Math.PI / 2; bar.position.y = r; g.add(tagM(bar, 'metal', 'decor'));
    const n = Math.max(0, Math.min(15, Math.round(+e.n || 0)));
    if (n) { const d = Math.min(+e.stone || r * 2.2, (L - 0.4) / n - 0.2);
      for (let i = 0; i < n; i++) { const S = stone('rond', e.gem || 'diamant', d, { set: 'clos' }); S.position.set(0, r * 0.9, -L / 2 + (i + 0.5) * L / n); g.add(S); stones.push(d); } }
    g.userData.size = L; return g;
  }
  stones.push(w);
  return stone(e.cut || 'rond', e.gem || 'diamant', w, { set: e.set || (J.set === 'clos' ? 'clos' : 'griffes'), prongs: +e.prongs || 4, halo: +e.halo || 0, haloStone: +e.haloStone || undefined, haloGem: e.haloGem });
}
/** Côté de chaque attache (° depuis le bas) : vers l'autre bout de la première chaîne tendue, pour qu'elle ne passe pas sur la pièce. */
function hookSides(holes, chains) {
  const out = {}, xy = e => { const J = holes.find(j => j.at === e.hole); if (!J || CUFFS.has(e.hole)) return null; const P = holePos(e.hole), o = J.off || [0, 0], a = (+J.rot || 0) * Math.PI / 180, q = { x: P.x + (+o[0] || 0), y: P.y + (+o[1] || 0) };
    const i = J.type !== 'libre' ? -1 : e.el ?? (ORG ? -1 : (J.els || []).length - 1), E = (J.els || [])[i]; if (E) { const r = freeElXY(J, E); q.x += r.x * Math.cos(a) - r.y * Math.sin(a); q.y += r.x * Math.sin(a) + r.y * Math.cos(a); } return q; };
  for (const c of chains) if (c.a.hole && (!c.b || c.b.back)) out[`${c.a.hole}:${c.a.el ?? ''}`] = 0;   // une chaîne qui pend part du bas : elle ne passe pas sur la pièce
  for (const c of chains) { if (!c.b || !c.b.hole || !c.a.hole || c.b.back) continue; const A = xy(c.a), B = xy(c.b); if (!A || !B) continue;
    for (const [e, P, Q] of [[c.a, A, B], [c.b, B, A]]) { const k = `${e.hole}:${e.el ?? ''}`, dx = Q.x - P.x, dy = Q.y - P.y; if (k in out || Math.hypot(dx, dy) < 1) continue;
      out[k] = Math.hypot(dx, dy) < 12 ? 0 : Math.atan2(dx, -dy) * 180 / Math.PI; } }   // deux trous voisins : vers le bas, sinon les deux anneaux se feraient face et toucheraient le bijou d'à côté
  return out;
}
/**
 * Boucle libre (23/12/2026, demande de Sébastien : « construire ma propre boucle d'oreille librement », sur une oreille comme
 * base de travail) : l'attache au trou, puis des éléments posés où l'on veut — même au-delà du bord — et soudés entre eux par
 * un fil (`link: 'sans'` : pas de fil ; `to` : n° de l'élément auquel il est relié, ou « attache » ; sinon le plus proche).
 */
function freeEarring(J, x, y, rot, out, info, stones, needHook, hookEls) {
  const a = rot * Math.PI / 180, st0 = stones.length, nodes = [], wire = J.back === 'crochet' || J.back === 'dormeuse', post = !wire && J.back !== 'sans';
  const els = (J.els || []).map((e, i) => { const r = freeElXY(J, e); return { e, i, x: x + r.x * Math.cos(a) - r.y * Math.sin(a), y: y + r.x * Math.sin(a) + r.y * Math.cos(a) }; });
  let fit = null;
  if (wire) { const p = earWire(J, x, y, out, info); fit = { p, kind: 'attache' }; }
  // la tige est soudée derrière l'élément posé sur le trou ; s'il n'y en a pas, une petite bille lui sert de tête
  const on = post ? els.filter(q => Math.hypot(q.x - x, q.y - y) < 1.2 && q.e.kind !== 'cadre').sort((p, q) => Math.hypot(p.x - x, p.y - y) - Math.hypot(q.x - x, q.y - y))[0] : null;
  if (post && !on) { const F = frame(x, y, rot), D = ballLocal(1.1), base = seat(D, F); out.push(D); fit = { p: base.clone().addScaledVector(F.N, 0.3), kind: 'attache', D, F }; postAndBack(J, F, base, out, info); }
  els.forEach(q => {
    const F = frameAt(q.x, q.y, (+q.e.rot || 0) + rot), D = freeEl(q.e, +q.e.size || 2.4, stones, J), own = o => o.traverse(m => { if (m.isMesh) m.userData.el = q.i; });
    seat(D, F); const up = Math.max(0, Math.min(10, +q.e.z || 0)); if (up) D.position.addScaledVector(F.N, up);
    D.updateMatrixWorld(true); own(D); out.push(D); const base = D.position.clone();
    nodes[q.i] = { D, F, base, p: base.clone().addScaledVector(F.N, 0.3), kind: q.e.kind || 'pierre', w: +q.e.size || 2.4 };
    if (q.e.kind === 'pampille') {
      const sub = [], hook = hookUnder(D, F, sub, q.e.hook), c = q.e.chain || 'fine', P = hangPath(hook, Math.max(2, +q.e.len || 15), chainR(c, ckOf(q.e)));
      buildChain(P, { ...q.e, chain: c, items: null, to: false }, sub, stones, info, `Pampille ${q.i + 1}`, { key: `${J.at}:p${q.i}` }); sub.forEach(o => { own(o); out.push(o); });
    }
    if (hookEls && hookEls.has(q.i)) { const n = out.length; (info.elHooks = info.elHooks || {})[q.i] = hookUnder(D, F, out, q.e.hook, SIDES[`${J.at}:${q.i}`]).clone(); out.slice(n).forEach(own); }
    (info.elPos = info.elPos || {})[q.i] = base.clone();
  });
  // point de soudure d'un élément du côté de `t` : le métal le plus proche (un cadre est vide en son milieu), sinon son dessous
  const joint = (n, t) => { if (!n.D || !['cadre', 'motif', 'barrette'].includes(n.kind)) return n.p.clone(); const v = V(0, 0, 0); let b = null, bd = Infinity;
    // ce qui est au milieu d'un cadre s'y suspend : fil droit jusqu'au haut du cadre
    const hang = n.kind === 'cadre' && Math.hypot(t.x - n.p.x, t.y - n.p.y) < n.w * 0.3;
    n.D.traverse(o => { if (!o.isMesh || o.userData.kind !== 'metal') return; const P = o.geometry.attributes.position, st = Math.max(1, Math.floor(P.count / 4000)); for (let k = 0; k < P.count; k += st) { v.fromBufferAttribute(P, k).applyMatrix4(o.matrixWorld); const d = v.distanceTo(t) + (hang ? 4 * Math.abs(v.x - t.x) + (v.y < t.y ? 50 : 0) : 0); if (d < bd) { bd = d; b = v.clone(); } } }); return b || n.p.clone(); };
  const order = els.map(q => q.i), done = fit ? [fit] : on ? [nodes[on.i]] : order.length ? [nodes[order[0]]] : [];
  const wr = 0.35, pairs = new Set();
  for (const i of order) {
    const n = nodes[i], e = J.els[i]; if (n === done[0]) continue;
    if (e.link === 'sans') { done.push(n); continue; }
    const to = e.to === 'attache' ? fit || (on && nodes[on.i]) : e.to !== undefined && e.to !== null && +e.to !== i ? nodes[+e.to] : null;
    let from = to; if (!from) { let bd = Infinity; for (const c of done) { const d = joint(c, n.p).distanceTo(joint(n, c.p)); if (d < bd) { bd = d; from = c; } } }
    done.push(n); if (!from || from === n) continue;
    const key = [nodes.indexOf(from), i].sort().join('-'); if (pairs.has(key)) continue; pairs.add(key);
    let B = joint(n, from.p), A = joint(from, B); B = joint(n, A); const dir = B.clone().sub(A), L = dir.length(); if (L > 1e-3) dir.divideScalar(L); else dir.set(0, 1, 0);
    A.addScaledVector(dir, -0.18); B.addScaledVector(dir, 0.18); const path = [];
    for (let s = 0; s <= 24; s++) { const t = s / 24, q = A.clone().lerp(B, t), h = above(q.x, q.y, wr); if (t > 0 && t < 1) q.z = Math.max(q.z, h + wr + 0.1); path.push(q); }
    const m = tubeW(path, wr); m.userData.el = i; out.push(m);
  }
  if (needHook) { const n = fit || (on && nodes[on.i]) || nodes[order[order.length - 1]]; if (n) info.hook = n.D ? hookUnder(n.D, n.F, out, J.hook, SIDES[`${J.at}:`]) : n.p.clone(); }
  if (on) { const n = nodes[on.i];
    // motif ajouré ou croissant : pas de métal au milieu, un petit pont rejoint la tige
    if (n.kind === 'motif') { const c = joint(n, n.p), d = c.clone().sub(n.p), L = d.length(); if (L > 0.3) { const m = rodW(n.p, c.addScaledVector(d, 0.15 / L), 0.35, 'tige'); out.push(m); } }
    postAndBack(J, n.F, n.base, out, info); }
  info.desc.push(els.length ? `Création de ${els.length} éléments` : 'Aucun élément'); els.forEach(q => info.desc.push(freeLabel(q.e, +q.e.size || 2.4)));
  info.stones = stones.length - st0;
}
let SIDES = {};
function buildJewel(J, k, stones, needHook = false, hookEls = null) {
  const H = holeOf(J.at), P0 = holePos(J.at), off = J.off || [0, 0];
  if (CUFFS.has(J.at)) { const out = [], info = { label: H.label, type: 'manchette', desc: [] }; cuff(J, out, stones, info); return { out, info }; }
  let x = P0.x + (+off[0] || 0), y = P0.y + (+off[1] || 0);
  for (let k = 0; k < 20; k++) { const s = earAt(x, y); if (s.inside && s.edge >= 1.2) break; x += (P0.x - x) * 0.2; y += (P0.y - y) * 0.2; }   // décalage ramené dans l'oreille
  const out = [], info = { label: H.label, type: J.type, desc: [] }, rot = +J.rot || 0;
  const studLike = ['puce', 'grappe', 'eventail', 'pendant', 'cascade'];
  if (studLike.includes(J.type)) {
    const F = frame(x, y, rot), st0 = stones.length;
    const D = J.type === 'grappe' ? decorFlower(J, stones) : J.type === 'eventail' ? decorFan(J, stones) : decorStud(J);
    if ((J.type === 'puce' || J.type === 'cascade') && (J.set || 'griffes') !== 'bille') stones.push(J.size || 3);
    if (J.type === 'pendant') stones.push(J.size || 2);
    const base = seat(D, F); out.push(D);
    if (J.type === 'pendant') {                      // tige sous le serti, anneau, pierre qui pend d'aplomb, écartée de la peau sur toute sa hauteur
      const sz = J.size || 2, ringR = 0.9, tw = 0.25, hook = base.clone().addScaledVector(F.N, 0.25);
      const dw = J.dropSize || 2.2, dcut = J.drop || 'marquise', dl = dw * (cutById(dcut).ratio || 1), pointUp = !!cutById(dcut).points && !['marquise', 'coeur'].includes(dcut);
      const Hg = new THREE.Group(), rc = V(0, -(sz * 0.5 + 0.35 + ringR), 0), cy = rc.y - ringR - 0.3 - dl / 2;   // partie qui pend, repère centré sous le crochet
      const jr = new THREE.Mesh(new THREE.TorusGeometry(ringR, tw, 10, 32), METAL); jr.position.copy(rc); jr.rotation.y = Math.PI / 2; Hg.add(tagM(jr, 'metal', 'decor'));
      const S = stone(dcut, J.dropGem || 'diamant', dw), U = V(0, pointUp ? -1 : 1, 0);
      place(S, { o: V(0, cy, 0), N: Z.clone(), U, X: Z.clone().cross(U) }, 0); Hg.add(S); stones.push(dw);
      // attache : le point du métal du chaton (griffe ou rail) le plus haut, vers l'anneau — chaton de la bague depuis le 19/12/2026
      Hg.add(rodW(V(0, rc.y - ringR + 0.05, 0), metalToward(S, Hg, V(0, 1, 0)), 0.28));
      Hg.position.copy(hook);
      for (let k = 0; k < 12; k++) { const d = skinDepth(Hg, 1); if (d === -Infinity || d + 0.2 < 0.005) break; Hg.position.z += d + 0.2; }
      Hg.updateMatrixWorld(true); out.push(Hg, rodW(hook, Hg.localToWorld(V(0, rc.y + ringR - 0.05, 0)), 0.3));
      W.swing({ key: `${J.at}:pend`, objs: [Hg], pivot: Hg.localToWorld(V(0, rc.y + ringR, 0)), com: Hg.localToWorld(V(0, cy, 0)), out: Z });
      info.desc.push(`Pierre pendante ${fmt(dw)} mm`);
    }
    if (J.type === 'cascade') { cascade(J, F, D, out, stones, info); info.hook = info.chains[0].path[0].clone(); }
    else if (needHook) info.hook = hookUnder(D, F, out, J.hook, SIDES[`${J.at}:`]);
    postAndBack(J, F, base, out, info);
    info.desc.unshift(J.type === 'cascade' ? (J.set === 'bille' ? `Bille ${fmt(J.size || 3)} mm` : `Pierre ${fmt(J.size || 3)} mm`) : J.type === 'grappe' ? `Fleur de ${Math.round(J.n || 6) + 1} pierres` : J.type === 'eventail' ? `Éventail de ${Math.round(J.n || 5)} pierres` : (J.set === 'bille' ? `Bille ${fmt(J.size || 3)} mm` : `Pierre ${fmt(J.size || 3)} mm`));
    info.stones = stones.length - st0;
  } else if (J.type === 'libre' && ORG) {
    ORG = { x, y }; freeEarring(J, x, y, rot, out, info, stones, needHook, hookEls);
  } else if (J.type === 'grimpeur' || J.type === 'libre') {
    // posés un à un sur la peau (chacun sur sa propre normale), reliés par un fil d'or qui suit la peau
    const st0 = stones.length, pts = [];
    if (J.type === 'grimpeur') {
      // le grimpeur suit le sommet du bourrelet (hélix, anthélix) : chaque pierre est recalée en travers sur le point le plus haut
      const n = Math.max(2, Math.round(J.n || 5)), len = J.len || 12, step = len / (n - 1), bend = (J.bend || 0) * Math.PI / 180 / Math.max(1, n - 1);
      let dir = V(Math.cos(((J.dir ?? -96) + rot) * Math.PI / 180), Math.sin(((J.dir ?? -96) + rot) * Math.PI / 180), 0), p = V(x, y, 0);
      const big = J.size || 2.6, sm = J.small || 1.6;
      for (let i = 0; i < n; i++) {
        if (i) {
          dir.applyAxisAngle(Z, bend); let q = p.clone().addScaledVector(dir, step);
          if (J.follow !== false) { const side = V(-dir.y, dir.x, 0); let bz = -Infinity, bq = q;
            for (let o = -1.4; o <= 1.4; o += 0.1) { const c = q.clone().addScaledVector(side, o), sc = earAt(c.x, c.y); if (sc.inside && sc.edge > 1 && sc.front - 0.15 * Math.abs(o) > bz) { bz = sc.front - 0.15 * Math.abs(o); bq = c; } }
            q = bq; }
          dir = q.clone().sub(p).normalize(); p = q;
        }
        const t = i / (n - 1), w = sm + (big - sm) * Math.sin(Math.PI * t), mid = J.middle && i === Math.floor((n - 1) / 2);
        pts.push({ x: p.x, y: p.y, w, cut: mid ? J.middle : (J.cut || 'rond'), gem: J.gem || 'diamant', rot: Math.atan2(dir.y, dir.x) * 180 / Math.PI - 90 });
      }
    } else {
      (J.els || []).forEach((e, i) => {
        const a = rot * Math.PI / 180, r = freeElXY(J, e), ex = r.x * Math.cos(a) - r.y * Math.sin(a), ey = r.x * Math.sin(a) + r.y * Math.cos(a);
        let px = x + ex, py = y + ey;
        for (let k = 0; k < 20; k++) { const s = earAt(px, py); if (s.inside && s.edge >= 1) break; px += (x - px) * 0.2; py += (y - py) * 0.2; }   // ramené sur l'oreille
        pts.push({ x: px, y: py, w: e.size || 2.4, cut: e.cut || 'rond', gem: e.gem || 'diamant', ball: e.kind === 'bille', e, i, rot: (+e.rot || 0) + rot });
      });
      if (!pts.length) pts.push({ x, y, w: 2.4, cut: 'rond', gem: 'diamant', rot, e: { kind: 'pierre' }, i: 0 });
    }
    const bases = [];
    pts.forEach((q, i) => {
      const F = frame(q.x, q.y, q.rot);
      const D = J.type === 'libre' ? freeEl(q.e, q.w, stones, J) : stone(q.cut, q.gem, q.w, { set: J.set === 'clos' ? 'clos' : 'griffes' });
      const base = seat(D, F); out.push(D); if (J.type !== 'libre') stones.push(q.w);
      if (J.type === 'libre') D.traverse(o => { if (o.isMesh) o.userData.el = q.i; });
      bases.push({ F, D, base, p: base.clone().addScaledVector(F.N, 0.3), w: q.w, kind: q.e && q.e.kind });
      // pampille : une chaîne qui pend de l'élément, avec ses perles et sa pièce au bout
      if (J.type === 'libre' && q.e.kind === 'pampille') {
        const sub = [], hook = hookUnder(D, F, sub, q.e.hook), c = q.e.chain || 'fine', P = hangPath(hook, Math.max(2, +q.e.len || 15), chainR(c, ckOf(q.e)));
        buildChain(P, { ...q.e, chain: c, items: null, to: false }, sub, stones, info, `Pampille ${q.i + 1}`, { key: `${J.at}:p${q.i}` });
        sub.forEach(o => { o.traverse(m => { if (m.isMesh) m.userData.el = q.i; }); out.push(o); });
      }
      if (J.type === 'libre' && hookEls && hookEls.has(q.i)) (info.elHooks = info.elHooks || {})[q.i] = hookUnder(D, F, out, q.e.hook, SIDES[`${J.at}:${q.i}`]).clone(), out.slice(-2).forEach(o => { o.userData.el = q.i; });
      if (J.type === 'libre') (info.elPos = info.elPos || {})[q.i] = base.clone();
    });
    // fil d'or : du premier (posé sur le trou) à chacun des suivants, en suivant la peau
    const wr = Math.max(0.28, Math.min(0.5, Math.min(...pts.map(q => q.w)) * 0.16));
    for (let i = 1; i < bases.length; i++) {
      const from = J.type === 'grimpeur' ? bases[i - 1] : bases.slice(0, i).reduce((b, c) => c.p.distanceTo(bases[i].p) < b.p.distanceTo(bases[i].p) ? c : b);
      const A = from.p, B = bases[i].p, path = [];
      for (let s = 0; s <= 24; s++) { const t = s / 24, q = A.clone().lerp(B, t); q.z = Math.max(q.z, above(q.x, q.y, wr) + wr + (t > 0 && t < 1 ? 0.15 : 0.08)); path.push(q); }
      out.push(tubeW(path, wr));
      // barrette couchée sur une pente : le fil, tenu au-dessus de la peau, peut finir à côté d'elle — un point de soudure les réunit
      if (bases[i].kind === 'barrette') { bases[i].D.updateMatrixWorld(true); const e = path[24], c = V(0, 0, 0); let cd = Infinity; bases[i].D.traverse(o => { if (!o.isMesh) return; const a = o.geometry.attributes.position; for (let k = 0; k < a.count; k++) { q3.fromBufferAttribute(a, k).applyMatrix4(o.matrixWorld); const d = q3.distanceTo(e); if (d < cd) { cd = d; c.copy(q3); } } }); if (cd > 0.02 && cd < 6) out.push(rodW(e, c.addScaledVector(q3.copy(c).sub(e).normalize(), 0.12), wr * 0.8)); }
    }
    if (needHook) { const L = bases[bases.length - 1]; info.hook = hookUnder(L.D, L.F, out, J.hook, SIDES[`${J.at}:`]); }
    const F0 = bases[0].F; postAndBack(J, F0, bases[0].base, out, info);
    info.desc.unshift(J.type === 'grimpeur' ? `Grimpeur de ${pts.length} pierres sur ${fmt(J.len || 12, 0)} mm` : `Création de ${pts.length} éléments`);
    if (J.type === 'libre') pts.forEach(q => info.desc.push(freeLabel(q.e, q.w)));
    info.stones = stones.length - st0;
  } else if (RINGS.has(J.type)) {
    hoop(J, x, y, out, info, stones);
  } else if (J.type === 'barre') {
    // Industriel réel : une barre droite qui traverse DEUX FOIS le cartilage du rebord (hélix avant puis hélix arrière),
    // à mi-épaisseur aux deux trous ; entre les deux elle passe juste au-dessus de la conque supérieure, ses bouts
    // disparaissent dans le repli du rebord et seules les billes ressortent, de l'autre côté du cartilage.
    const B = holeOf('industriel'), wr = (J.wire || 1.6) / 2, ra = (J.ball || 3.2) / 2;
    const A0 = earPoint(B.p), B0 = earPoint(B.q);
    const a = V(A0.x + (+off[0] || 0), A0.y + (+off[1] || 0), 0), b = V(B0.x, B0.y, 0);
    const inTissue = (q, m = 0) => { const s = earAt(q.x, q.y); return s.inside && q.z < s.front + m && q.z > s.back - m; };
    // entre les trous (hors 2,5 mm autour de chacun), la barre ne doit pas toucher la peau
    const clearOf = (p, q) => { const d0 = p.distanceTo(q), u = q.clone().sub(p).normalize();
      for (let i = 0; i <= 120; i++) { const d = d0 * i / 120; if (d < 2.5 || d > d0 - 2.5) continue; if (inTissue(p.clone().addScaledVector(u, d), wr + 0.15)) return false; } return true; };
    // hauteur de la barre dans chaque trou : la plus basse possible dans l'épaisseur du rebord (au plus près de la face
    // arrière) qui passe encore au-dessus de la peau entre les deux trous — la barre traverse alors le rebord et ressort
    // par sa tranche, les billes se posent contre le bord de l'oreille au lieu de flotter au-dessus
    const sa0 = earAt(a.x, a.y), sb0 = earAt(b.x, b.y), zs = (s, k) => s.back + wr + 0.1 + (s.front - s.back - 2 * wr - 0.2) * k;
    let best = null;
    for (let i = 0; i <= 8; i++) for (let j = 0; j <= 8; j++) {
      const p = a.clone().setZ(zs(sa0, i / 8)), q = b.clone().setZ(zs(sb0, j / 8));
      if ((!best || i + j < best.k) && clearOf(p, q)) best = { k: i + j, p, q };
    }
    if (best) { a.copy(best.p); b.copy(best.q); } else { a.z = zs(sa0, 0.5); b.z = zs(sb0, 0.5); }
    const dir = b.clone().sub(a).normalize(), L0 = a.distanceTo(b);
    const clear = !!best;
    // sortie du cartilage de chaque côté : la bille se visse juste après et vient s'appuyer contre la peau — on la pousse
    // vers l'extérieur le long de la barre jusqu'à la première position où elle ne rentre plus dans l'oreille (elle la touche)
    const exitFrom = (p0, sg) => { let t = 0; while (t < 12 && inTissue(p0.clone().addScaledVector(dir, sg * t))) t += 0.05; return p0.clone().addScaledVector(dir, sg * t); };
    const SPH = []; for (let i = 0; i < 40; i++) { const y = 1 - 2 * (i + 0.5) / 40, r = Math.sqrt(1 - y * y), th = i * 2.39996; SPH.push(V(Math.cos(th) * r, y, Math.sin(th) * r)); }
    const ballAt = (p0, sg) => { for (let t = 0; t < 14; t += 0.05) { const c = p0.clone().addScaledVector(dir, sg * t); if (!SPH.some(u => inTissue(c.clone().addScaledVector(u, ra * 0.8)))) return c; } return p0.clone().addScaledVector(dir, sg * 14); };
    const ea = exitFrom(a, -1), eb = exitFrom(b, 1), ca = ballAt(a, -1), cb = ballAt(b, 1);
    out.push(rodW(ca, cb, wr)); out.push(ballW(ca, ra), ballW(cb, ra));
    info.hook = (ca.y < cb.y ? ca : cb).clone().add(V(0, -ra, 0));
    const sa = earAt(a.x, a.y), sb = earAt(b.x, b.y);
    Object.assign(info, { gauge: 2 * wr, post: ea.distanceTo(eb), skin: Math.max(sa.front - sa.back, sb.front - sb.back), back: 'bille', clear, bar: true });
    info.desc.unshift(`Barre de ${fmt(ca.distanceTo(cb) - 2 * ra * 0.85, 0)} mm`, 'Traverse le rebord deux fois');
  }
  return { out, info };
}

/** Anneau passé dans le trou : enjambe le bord dans la direction du trou (to, tourné de rot°), penché de tilt° vers le bas.
 *  Diamètre agrandi s'il le faut pour que la moitié avant reste au-dessus de la peau et la moitié arrière derrière l'oreille. */
// Piercings de pli : le trou traverse un bourrelet de cartilage de part en part (les deux bouts du canal sont sur la face avant),
// l'anneau pend devant l'oreille — daith dans la conque, rook entre les branches de l'anthélix, snug dans l'anthélix…
export const FOLDS = new Set(['daith', 'rook', 'snug', 'tragus', 'anti-tragus']);
/** Direction qui traverse le bourrelet au point (x, y) : celle où la face avant se courbe le plus (hessienne). */
function acrossRidge(x, y) {
  const h = 0.4, f = (a, b) => earAt(a, b).front, f0 = f(x, y);
  const fxx = (f(x + h, y) - 2 * f0 + f(x - h, y)) / (h * h), fyy = (f(x, y + h) - 2 * f0 + f(x, y - h)) / (h * h);
  const fxy = (f(x + h, y + h) - f(x + h, y - h) - f(x - h, y + h) + f(x - h, y - h)) / (4 * h * h);
  const th = 0.5 * Math.atan2(2 * fxy, fxx - fyy), c1 = V(Math.cos(th), Math.sin(th), 0), c2 = V(-Math.sin(th), Math.cos(th), 0);
  const k = c => fxx * c.x * c.x + 2 * fxy * c.x * c.y + fyy * c.y * c.y;
  return k(c1) < k(c2) ? c1 : c2;
}
/** Anneau passé dans le trou. Trou au bord (lobe, hélix, conque…) : il enjambe le bord dans la direction du trou (to, tourné
 *  de rot°), penché de tilt° vers le bas. Trou de pli : il traverse le bourrelet et pend devant l'oreille du côté de to.
 *  Diamètre agrandi s'il le faut pour ne toucher la peau qu'au trou. */
function hoop(J, x, y, out, info, stones) {
  const H = holeOf(J.at), to = H.to || [0, 1], rot = (+J.rot || 0) * Math.PI / 180, a0 = Math.atan2(-to[1], to[0]) + rot, a = V(Math.cos(a0), Math.sin(a0), 0);
  const wr = (J.wire || 1.2) / 2, s0 = earAt(x, y), mid = (s0.front + s0.back) / 2, fold = FOLDS.has(J.at);
  const inSkin = (p, m) => { const s = earAt(p.x, p.y); return s.inside && p.z < s.front + m && p.z > s.back - m; };
  // ringAt(R, t) = trou + R·e1 + R·(cos t·e1 + sin t·e2) : le trou est en t = π
  const frameOf = lean => {
    if (fold) {
      const c = acrossRidge(x, y); let b = V(-c.y, c.x, 0); if (b.dot(a) < 0) b.negate();
      return [b.clone().add(V(0, 0, Math.tan(lean * Math.PI / 180))).normalize(), c];   // pend en s'écartant de l'oreille
    }
    const tilt = (J.tilt ?? 45) * Math.PI / 180, side = V(a.y, -a.x, 0); if (side.y > 0) side.negate();
    return [a, Z.clone().multiplyScalar(Math.cos(tilt)).add(side.multiplyScalar(Math.sin(tilt)))];
  };
  let e1, e2;
  const ringAt = (R, t) => V(x, y, mid).addScaledVector(e1, R).addScaledVector(e1, Math.cos(t) * R).addScaledVector(e2, Math.sin(t) * R);
  // l'anneau ne traverse l'oreille qu'au trou : depuis le trou (t = π) on suit le fil dans les deux sens jusqu'à sa sortie
  // de la peau (le canal du piercing), puis tout le reste du tour doit rester hors de l'oreille, à un rayon de fil près
  const clear = R => {
    const N = 240, T = i => Math.PI + i / N * 2 * Math.PI, m = wr + 0.1;
    let i1 = 0; while (i1 < N / 2 && inSkin(ringAt(R, T(i1)), m)) i1++;
    let i0 = 0; while (i0 > -N / 2 && inSkin(ringAt(R, T(i0)), m)) i0--;
    for (let i = i1; i <= N + i0; i++) if (inSkin(ringAt(R, T(i)), m)) return false;
    return true;
  };
  // diamètre demandé d'abord ; sinon un peu plus grand, puis (pli) un peu plus écarté de l'oreille
  const want = Math.max(1.5, J.R || 4); let R = want, ok = false;
  for (const lean of fold ? [12, 22, 35, 50] : [0]) {
    [e1, e2] = frameOf(lean); R = want;
    while (!clear(R) && R < Math.max(12, want)) R += 0.25;
    if ((ok = clear(R))) break;
  }
  if (!ok) { [e1, e2] = frameOf(12); R = want; }
  const fitted = ok && R > want + 0.01, e3 = e1.clone().cross(e2); if (e3.z < 0) e3.negate();
  const pts = []; for (let i = 0; i < 160; i++) pts.push(ringAt(R, i / 160 * 2 * Math.PI));
  info.hook = pts.reduce((m, q) => q.y < m.y ? q : m, pts[0]).clone().add(V(0, -wr, 0));
  const c = V(x, y, mid).addScaledVector(e1, R);
  if (J.twist) for (let k = 0; k < 3; k++) {         // anneau torsadé : trois brins
    const P = pts.map((q, i) => { const t = i / 160 * 2 * Math.PI, ph = t * 14 + k * 2.09, rr = wr * 0.55; return q.clone().addScaledVector(e3, Math.cos(ph) * rr).add(q.clone().sub(c).normalize().multiplyScalar(Math.sin(ph) * rr)); });
    out.push(tubeW(P, wr * 0.5, true));
  } else out.push(tubeW(pts, wr, true));
  const n = Math.round(J.stones || 0), st0 = stones.length;
  for (let i = 0; i < n; i++) {                      // pavé sur la face de l'anneau tournée vers soi : arc avant (bord) ou bas de l'anneau qui pend (pli)
    const u = n === 1 ? 0.5 : i / (n - 1), t = fold ? (u - 0.5) * 0.72 * Math.PI : Math.PI * (n === 1 ? 0.5 : 0.18 + 0.64 * u);
    const q = ringAt(R, t), tang = e1.clone().multiplyScalar(-Math.sin(t)).addScaledVector(e2, Math.cos(t)).normalize();
    const big = J.middle && i === Math.floor(n / 2), w = big ? (J.middleSize || 2.4) : Math.max(1, wr * 1.9);
    const S = stone(big ? J.middle : 'rond', J.gem || 'diamant', w, { prongs: big }), F = { o: q.clone().addScaledVector(e3, wr * 0.45), N: e3.clone(), U: tang, X: e3.clone().cross(tang) };
    out.push(place(S, F, 0)); stones.push(w);
  }
  Object.assign(info, { gauge: 2 * wr, inner: 2 * (R - wr), fitted, clear: ok, skin: s0.front - s0.back, stones: stones.length - st0 });
  info.desc.unshift(`Ø intérieur ${fmt(2 * (R - wr))} mm`, `Fil de ${fmt(2 * wr)} mm`, ...(n ? [`Serti de ${n} pierres`] : []), ...(J.twist ? ['Torsadé'] : []));
}

// ---------- Oreille composée ----------
const skinMats = new Map();
function skinMat(id, see) {
  const k = id + (see ? ':v' : ''); if (skinMats.has(k)) return skinMats.get(k);
  const c = (EAR_SKINS.find(s => s[0] === id) || EAR_SKINS[0])[2], porc = id === 'porcelaine';
  const m = new THREE.MeshPhysicalMaterial({ color: c, vertexColors: true, roughness: porc ? 0.42 : 0.5, clearcoat: porc ? 0.6 : 0.12, clearcoatRoughness: porc ? 0.2 : 0.5,
    sheen: porc ? 0 : 0.7, sheenColor: 0xffc9b0, sheenRoughness: 0.45, envMapIntensity: porc ? 0.7 : 0.55, transparent: see, opacity: see ? 0.38 : 1, depthWrite: !see, side: THREE.DoubleSide });
  skinMats.set(k, m); return m;
}
const markerMat = new THREE.MeshBasicMaterial({ color: 0x2a2e35, transparent: true, opacity: 0.55 });
const markerOn = new THREE.MeshBasicMaterial({ color: 0xc9a45c });

// ---------- Éléments accrochés le long d'une chaîne ----------
// mêmes pièces que sur le collier libre (20/12/2026, demande de Sébastien : « même principe que les colliers pour les éléments »),
// à l'échelle d'une boucle d'oreille : chacune pend d'aplomb de la chaîne, par une chaîne d'accroche (len) si on veut, et se tourne
// au quart de tour (turn)
export const CHAIN_ITEMS = [['perle', 'Perle enfilée'], ['station', 'Pierre sertie'], ['pampille', 'Pampille'], ['breloque', 'Breloque'],
  ['perle-clou', 'Perle sur clou'], ['grappe', 'Grappe de perles'], ['gland', 'Gland (pompon de chaînes)'], ['cabochon', 'Pendentif serti'],
  ['medaille', 'Médaille'], ['initiale', 'Initiale'], ['barrette', 'Barrette'], ['cadenas', 'Cadenas']];
const HANGING = new Set(['perle-clou', 'grappe', 'gland', 'cabochon', 'medaille', 'initiale', 'barrette', 'cadenas']);
const clampN = (x, a, b, d) => Math.max(a, Math.min(b, Number.isFinite(+x) ? +x : d));
const flatOn = obj => { obj.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(V(-1, 0, 0), Z.clone(), V(0, 1, 0))); return obj; };
/**
 * Pièce qui pend (repère local : origine = accroche, la pièce descend en -y, face vers soi en +z) : sa bélière à l'origine,
 * le corps dessous, tourné au quart de tour autour de son centre. Renvoie le groupe et la ligne du rapport.
 */
function hangingBody(it, stones) {
  const kind = it.kind, g = new THREE.Group(), C = new THREE.Group(), add = (m, k = 'metal') => C.add(tagM(m, k, 'chaine'));
  const loop = tagM(new THREE.Mesh(new THREE.TorusGeometry(0.42, 0.14, 8, 20), METAL), 'metal', 'chaine'); loop.position.y = -0.4; loop.rotation.y = Math.PI / 2; g.add(loop);
  let desc = '', lx = 0, turns = true, tassels = null;
  if (kind === 'perle-clou' || kind === 'grappe') {                 // perles sur clous à tête, prises dans la même boucle (en éventail pour la grappe)
    const b = beadById(it.bead || 'perle'), shape = it.shape || 'ronde', d = clampN(it.size, 1.5, 8, 3), L = beadLen(shape, d);
    const n = kind === 'grappe' ? Math.round(clampN(it.n, 2, 9, 5)) : 1;
    for (let k = 0; k < n; k++) {
      const u = n === 1 ? 0 : k / (n - 1) - 0.5, dir = V(Math.sin(u * 1.1), -Math.cos(u * 1.1), 0), drop = n > 1 ? (k % 2) * d * 0.5 : 0, z = n > 1 ? ((k % 3) - 1) * d * 0.35 : 0;
      const a = V(0, 0, z), e = dir.clone().multiplyScalar(drop + L + 0.3).setZ(z);
      add(rodW(a, e, 0.16)); add(ballW(e, 0.3));
      const m = new THREE.Mesh(beadGeo(shape, d, b), beadMat(b, shape === 'facettee' || shape === 'briolette'));
      m.position.copy(dir.clone().multiplyScalar(drop + L / 2 + 0.1)).setZ(z); m.quaternion.setFromUnitVectors(V(0, 1, 0), dir.clone().negate()); add(m, 'bead');
    }
    desc = n > 1 ? `Grappe de ${n} perles Ø ${fmt(d)} mm` : `Perle sur clou Ø ${fmt(d)} mm`; turns = false;
  } else if (kind === 'gland') {                                   // calotte + chaînettes terminées par une boule
    const n = Math.round(clampN(it.n, 3, 12, 7)), tl = clampN(it.tl, 4, 30, 10), capR = 1.3, capH = 2.2;
    const cap = new THREE.Mesh(new THREE.CylinderGeometry(0.4, capR, capH, 20), METAL); cap.position.y = -capH / 2; add(cap);
    for (let k = 0; k < n; k++) {
      const a = 2 * Math.PI * k / n; (tassels = tassels || []).push({ p: V(Math.cos(a) * (capR - 0.45), -capH + 0.15, Math.sin(a) * (capR - 0.45)), len: tl });   // chaînettes simulées une à une (chainItem)
    }
    desc = `Gland de ${n} chaînettes de ${fmt(tl, 0)} mm`; turns = false;
  } else if (kind === 'cabochon') {                                // pierre sertie clos qui pend par sa bélière
    const cut = it.cut || 'cabochon-ovale', w = clampN(it.size, 2, 10, 4), L = w * (cutById(cut).ratio || 1), S = stone(cut, it.gem || 'labradorite', w, { set: 'clos' });
    flatOn(S).position.set(0, -L / 2 - 0.35, -0.3); C.add(S); S.traverse(o => { if (o.isMesh) o.userData.role = 'chaine'; }); stones.push(w);
    if (cut === 'coeur') { const stem = stemTo(S, V(0, 0, 0)); if (stem) C.add(stem); }
    desc = `Pendentif serti ${fmt(w)} mm`;
  } else if (kind === 'medaille') {
    const D = clampN(it.size, 4, 14, 7), st = it.style || 'lisse', th = st === 'pierre' ? 1.0 : 0.6;
    const disc = new THREE.Mesh(new THREE.CylinderGeometry(D / 2, D / 2, th, 60), METAL); disc.rotation.x = Math.PI / 2; disc.position.y = -D / 2; add(disc);
    // face légèrement bombée (calotte de 0,3 mm) : une face plate polie ne renverrait que le fond sombre du studio
    if (st !== 'pierre') { const a = D / 2 - (st === 'lisse' ? 0 : 0.45), hh = 0.3, Rc = (a * a + hh * hh) / (2 * hh), cap = new THREE.Mesh(new THREE.SphereGeometry(Rc, 64, 16, 0, 2 * Math.PI, 0, Math.asin(a / Rc)), METAL);
      cap.rotation.x = Math.PI / 2; cap.position.set(0, -D / 2, th / 2 - (Rc - hh)); add(cap); }
    if (st !== 'lisse') { const rim = new THREE.Mesh(new THREE.TorusGeometry(D / 2 - 0.25, 0.25, 8, 60), METAL); rim.position.set(0, -D / 2, th / 2); add(rim); }
    if (st === 'perle') { const rr = D / 2 - 0.9, n = Math.max(10, Math.round(2 * Math.PI * rr / 0.75)); for (let k = 0; k < n; k++) { const a = 2 * Math.PI * k / n; add(ballW(V(Math.cos(a) * rr, -D / 2 + Math.sin(a) * rr, th / 2), 0.28)); } }
    if (st === 'pierre') { const ws = Math.max(1.2, D * 0.3), S = stone('rond', it.gem || 'diamant', ws, { set: 'clos' }); flatOn(S).position.set(0, -D / 2, th / 2 + 0.1); C.add(S); S.traverse(o => { if (o.isMesh) o.userData.role = 'chaine'; }); stones.push(ws); }
    desc = `Médaille Ø ${fmt(D)} mm`; turns = false;
  } else if (kind === 'initiale') {
    const ch = (String(it.letter || 'A').toUpperCase().match(/[A-Z0-9&]/) || ['A'])[0], h = clampN(it.size, 4, 12, 6), F = FONTS[it.font] || FONTS.didot;
    const geo = new THREE.ExtrudeGeometry(new Font(F).generateShapes(ch, h * 1.35), { depth: 0.4, bevelEnabled: true, bevelThickness: 0.3, bevelSize: 0.12, bevelSegments: 4, curveSegments: 8 });   // arêtes arrondies (lettre polie)
    geo.computeBoundingBox(); const bb = geo.boundingBox; geo.translate(-(bb.min.x + bb.max.x) / 2, -bb.max.y, -0.4);
    // la bélière tombe sur la matière la plus haute, au plus près du milieu (U, V, Y : sur un jambage)
    const pa = geo.attributes.position, H = bb.max.y - bb.min.y; let best = Infinity;
    for (let i = 0; i < pa.count; i++) if (pa.getY(i) > -H * 0.06 && Math.abs(pa.getX(i)) < best) { best = Math.abs(pa.getX(i)); lx = pa.getX(i); }
    add(new THREE.Mesh(geo, METAL)); desc = `Initiale ${ch} · ${fmt(h, 0)} mm`;
  } else if (kind === 'barrette') {
    const Lb = clampN(it.size, 4, 20, 10), wb = 1.4, bar = new THREE.Mesh(new THREE.CapsuleGeometry(wb / 2, Lb - wb, 8, 20), METAL);   // jonc arrondi
    bar.scale.z = 0.6; bar.position.y = -Lb / 2; add(bar); desc = `Barrette ${fmt(Lb, 0)} mm`;
  } else {                                                         // cadenas : anse prise dans le corps, trou de serrure
    const W = clampN(it.size, 3, 10, 5), Hb = W * 0.82, r = W * 0.28, tube = Math.max(0.25, W * 0.075);
    const sh = new THREE.Mesh(new THREE.TorusGeometry(r, tube, 10, 40), METAL); sh.position.y = -(r + tube); add(sh);
    const body = new THREE.Mesh(new THREE.SphereGeometry(0.5, 40, 24), METAL); body.scale.set(W, Hb, W * 0.36); body.position.y = -(r + tube) - Hb / 2 + 0.2; add(body);   // cadenas bombé
    const kh = new THREE.Mesh(new THREE.CylinderGeometry(W * 0.06, W * 0.06, 0.2, 14), M.keyhole || new THREE.MeshStandardMaterial({ color: 0x1a1410, roughness: 0.6 }));
    kh.rotation.x = Math.PI / 2; kh.position.set(0, -(r + tube) - Hb * 0.55, W * 0.17); C.add(tagM(kh, 'metal', 'chaine'));
    desc = `Cadenas ${fmt(W)} mm`; turns = false;
  }
  // sens au quart de tour autour du centre de la pièce, puis le haut de la pièce remis sous la bélière
  const turn = turns ? ((Math.round((+it.turn || 0) / 90) % 4) + 4) % 4 : 0;
  C.position.x = -lx; if (turn) { const w = new THREE.Group(); w.add(C); w.updateMatrixWorld(true); const c = new THREE.Box3().setFromObject(w).getCenter(V(0, 0, 0)); C.position.sub(c); const R = new THREE.Group(); R.rotation.z = turn * Math.PI / 2; R.add(C); g.add(R); }
  else g.add(C);
  g.updateMatrixWorld(true); const box = new THREE.Box3(); C.updateMatrixWorld(true); C.traverse(o => { if (o.isMesh && !o.isInstancedMesh) box.expandByObject(o); });
  const host = C.parent === g ? C : C.parent; host.position.y += -0.7 - box.max.y; if (turn) host.position.x -= (box.min.x + box.max.x) / 2;
  if (tassels) { g.updateMatrixWorld(true); tassels.forEach(t => C.localToWorld(t.p)); }
  return { g, desc, tassels };
}
/** Point d'un tracé à la fraction t de sa longueur, et la tangente. */
function pointOn(P, t) {
  const cum = [0]; for (let i = 1; i < P.length; i++) cum.push(cum[i - 1] + P[i].distanceTo(P[i - 1]));
  const L = cum[cum.length - 1], s = L * t; let j = 1; while (j < P.length - 1 && cum[j] < s) j++;
  const kk = (s - cum[j - 1]) / ((cum[j] - cum[j - 1]) || 1);
  return { p: P[j - 1].clone().lerp(P[j], kk), tan: P[j].clone().sub(P[j - 1]).normalize(), L };
}
/** Fraction de la longueur d'un tracé la plus proche du point p (dans le plan de l'oreille). */
function nearestT(P, p) {
  let best = 0, bd = Infinity, L = 0, at = 0;
  for (let i = 0; i < P.length; i++) { if (i) L += P[i].distanceTo(P[i - 1]); const d = Math.hypot(P[i].x - p.x, P[i].y - p.y); if (d < bd) { bd = d; at = L; } }
  return L ? at / L : 0.5;
}
const itemT = it => Math.max(0.03, Math.min(0.97, it.t ?? 0.5));
const itemSize = it => Math.max(1, Math.min(14, +it.size || 3));
const stationLen = it => itemSize(it) * (cutById(it.cut || 'rond').ratio || 1) + 1.0;
/** Élément posé sur une chaîne simulée R : perle et pierre font corps avec elle, le reste y pend et pèse dessus. */
function chainItem(it, R, C, out, stones, info, key) {
  const kind = it.kind || 'perle', size = itemSize(it), s = R.L * itemT(it), chain = it.chain || C.chain || 'fine', ck = ckOf(it.ck ? it : C);
  const role = o => { o.traverse(m => { if (m.isMesh) m.userData.role = 'chaine'; }); return o; };
  if (kind === 'perle') {
    const b = beadById(it.bead || 'perle'), sh = it.shape || 'ronde', m = tagM(new THREE.Mesh(beadGeo(sh, size, b), beadMat(b, sh === 'facettee')), 'bead', 'chaine');
    out.push(thread(R, s, m, { half: size / 2, len: beadLen(sh, size) * 0.8, mass: size ** 3 * 0.05 })); info.desc.push(`Perle ${fmt(size)} mm`); return;
  }
  if (kind === 'station') {                           // pierre en serti clos, deux anneaux de part et d'autre où la chaîne s'accroche
    const cut = it.cut || 'rond', L = size * (cutById(cut).ratio || 1), S = stone(cut, it.gem || 'diamant', size, { set: 'clos' }), g = new THREE.Group(), back = size * 0.3;
    place(S, { o: V(0, 0, -back), N: Z.clone(), U: V(0, 1, 0), X: V(-1, 0, 0) }, 0); g.add(role(S)); stones.push(size);
    for (const sg of [-1, 1]) g.add(jumpRing(V(0, sg * (L / 2 + 0.35), 0), 0.45, 0.15));
    out.push(thread(R, s, g, { half: back + 0.05, len: L + 1.0, mass: size ** 3 * 0.06 })); info.desc.push(`Pierre sertie ${fmt(size)} mm`); return;
  }
  // chaîne d'accroche entre la chaîne et la pièce (len), sinon pièce prise directement dans l'anneau
  const hung = (len, obj, name = '') => {
    if (len < 1) { obj.add(jumpRing(V(0, 0, 0), 0.5, 0.16)); out.push(obj); return W.body({ key: `${key}:b`, obj, on: { rope: R, s }, mass: massOf(obj) }); }
    out.push(thread(R, s, jumpRing(V(0, 0, 0), 0.5, 0.16)));
    const Q = W.at(R, ...locate(R, s), V(0, 0, 0)), P = hangPath(Q, len, chainR(chain, ck)), K = buildChain(P, { chain, ck }, out, stones, { desc: [], chains: [] }, name, { key: `${key}:l`, a: { rope: R, s } });
    obj.add(jumpRing(V(0, -0.3, 0), 0.45, 0.15)); out.push(obj); return W.body({ key: `${key}:b`, obj, on: { rope: K, s: K.L }, mass: massOf(obj) });
  };
  const wrapDown = (o, y) => { const g = new THREE.Group(); o.position.y += y; g.add(o); return g; };
  if (kind === 'pampille') {
    const len = Math.max(0, +(it.len ?? 12)), spec = { ...it, end: it.end || 'perle' };
    if (len < 1) { hung(0, wrapDown(chainEnd(spec, stones), -0.45)); return; }
    out.push(thread(R, s, jumpRing(V(0, 0, 0), 0.5, 0.16)));
    const Q = W.at(R, ...locate(R, s), V(0, 0, 0)); buildChain(hangPath(Q, len, chainR(chain, ck)), { ...it, chain, ck, items: null, to: false }, out, stones, info, 'Pampille', { key: `${key}:l`, a: { rope: R, s } }); return;
  }
  const len = Math.max(0, +(it.len ?? 0)), dy = len < 1 ? -0.45 : -0.6;
  if (HANGING.has(kind)) {                            // pièce du collier libre : bélière prise dans un anneau, chaîne d'accroche au choix
    const { g, desc, tassels } = hangingBody(it, stones), B = hung(len, wrapDown(g, dy)); info.desc.push(desc);
    if (tassels) { B.mass += 2; B.w = 1 / B.mass; tassels.forEach((t, k) => { const A = t.p.clone().add(V(0, dy, 0)), P0 = A.clone().add(B.at);
      buildChain(hangPath(P0, t.len, chainR('fine', 0.85)), { chain: 'fine', ck: 0.85, end: 'bille', endSize: 1.5 }, out, stones, { desc: [], chains: [] }, 'Gland', { key: `${key}:g${k}`, a: { body: B, local: A }, group: `${key}:g` }); }); }
    return;
  }
  const inner = new THREE.Group(), w = new THREE.Group();   // breloque : un motif du catalogue qui pend de face, sa pointe vers le haut
  motifParts({ type: it.motif || 'etoile', size, thick: 0.6, gem: it.gem || 'diamant' }, { ...M, metal: METAL }).forEach(q => { q.obj.traverse(o => { if (o.isMesh) tagM(o, q.kind === 'gem' ? 'gem' : 'metal', 'chaine'); }); inner.add(q.obj); if (q.stone) stones.push(q.stone); });
  inner.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(V(0, 1, 0), V(0, 0, 1), V(1, 0, 0)));
  const tq = ((Math.round((+it.turn || 0) / 90) % 4) + 4) % 4; if (tq) inner.quaternion.premultiply(new THREE.Quaternion().setFromAxisAngle(Z, tq * Math.PI / 2));   // sens au quart de tour
  w.add(inner); w.updateMatrixWorld(true);
  const box = new THREE.Box3().setFromObject(w), c = box.getCenter(V(0, 0, 0)); inner.position.set(-c.x, dy + 0.05 - box.max.y, -c.z);
  hung(len, w); info.desc.push(`Breloque ${fmt(size)} mm`);
}
const locate = (R, s) => { let i = 0; while (i < R.n - 2 && R.cum[i + 1] < s) i++; return [i, Math.max(0, Math.min(1, (s - R.cum[i]) / R.segs[i]))]; };
export function buildEar(cfg, mats, G, checkLinks) {
  M = mats; const world = W = makeWorld(earField), E = { ...EAR_DEFAULT, ...(cfg.ear || {}) }, holes = (E.holes || []).filter(j => j && j.at);
  ORG = E.free ? { x: 0, y: 0 } : null; CUSTOM.clear(); holes.forEach(J => { const r = isCustom(J.at) && customXY(J.p); if (r) CUSTOM.set(J.at, r); });
  const root = new THREE.Group(), group = new THREE.Group(); root.add(group);
  if (E.side === 'gauche') group.scale.x = -1;       // oreille gauche : miroir de la droite
  const parts = [], stones = [], infos = [], sel = cfg.select || [];
  const support = new THREE.Mesh(earGeometry(), skinMat(E.skin, !!E.see)); support.userData.bust = true; support.renderOrder = E.see ? 5 : 0; support.visible = !E.hide; group.add(support);
  // Contrôles d'un bijou (repère de l'oreille) : décor au-dessus de la peau, fermoir derrière, anneau qui ne traverse
  // l'oreille qu'au trou, bijou d'un seul tenant
  const q = new THREE.Vector3();
  // une chaîne (articulée) se contrôle par son tracé : elle repose sur la peau, jamais dedans
  const chainInSkin = I => (I.chains || []).some(c => c.path.some((p, i) => { if (i < 2 || i > c.path.length - 3) return false; const s = earAt(p.x, p.y); return s.inside && p.z < s.front + c.r - 0.05 && p.z > s.back - c.r + 0.05; }));
  const loose = new Set();                           // boucle libre : morceaux de métal qui ne tiennent à rien (en rouge)
  const jewelIssues = (I, mine, inv) => {
    const bad = [];
    const inSkin = role => mine.filter(p => p.role === role && p.kind !== 'marker').some(p => {
      const pos = p.mesh.geometry.attributes.position, step = Math.max(1, Math.floor(pos.count / 300));
      for (let i = 0; i < pos.count; i += step) { q.fromBufferAttribute(pos, i).applyMatrix4(p.mesh.matrixWorld); if (inv) q.applyMatrix4(inv); const s = earAt(q.x, q.y); if (s.inside && q.z < s.front - 0.05 && q.z > s.back + 0.05) return true; }
      return false;
    });
    if (RINGS.has(I.type)) { if (I.clear === false) bad.push(`${I.name} · ${MSG[5]}`); }
    else if (I.bar) { if (I.clear === false) bad.push(`${I.name} · ${MSG[3]}`); }
    else if (I.type !== 'barre' && inSkin('decor')) bad.push(`${I.name} · ${MSG[0]}`);
    if (inSkin('fermoir')) bad.push(`${I.name} · ${MSG[1]}`);
    if (I.post && I.post < I.skin + 0.4) bad.push(`${I.name} · ${MSG[2]}`);
    if (checkLinks) checkLinks(mine.filter(p => p.kind !== 'marker' && p.role !== 'fermoir' && p.role !== 'chaine')).floating.forEach(p => { bad.push(p.name); if (E.free) loose.add(p); });
    if (chainInSkin(I)) bad.push(`${I.name} · ${MSG[7]}`);
    return bad;
  };
  // chaînes : accrochées à un bijou ({ hole }), à un élément d'une création libre ({ hole, el }) ou à une autre chaîne ({ chain, t })
  const chains = (E.chains || []).filter(c => c && c.a && (c.a.hole || c.a.chain !== undefined));
  const ends = chains.flatMap(c => [c.a, c.b].filter(Boolean)), elOf = e => e.el !== undefined && e.el !== null;
  const hooked = new Set(ends.filter(e => e.hole && !elOf(e) && !e.back).map(e => e.hole)), hookEls = new Map();
  ends.filter(e => e.hole && elOf(e)).forEach(e => { if (!hookEls.has(e.hole)) hookEls.set(e.hole, new Set()); hookEls.get(e.hole).add(+e.el); });
  SIDES = hookSides(holes, chains);
  holes.forEach((J, k) => {
    METAL = mats.metalOf ? mats.metalOf(J.metal || cfg.metal || 'jaune') : mats.metal;
    const tag = `trou:${J.at}`, picked = sel.some(s => tag === s || tag.startsWith(s + ':'));
    // un décalage qui ferait entrer le bijou dans la peau (ou l'anneau dans un pli) est ramené vers le trou jusqu'à ce qu'il tienne
    let built, mine, moved = false;
    // (un anneau tourné en travers du bord est ensuite redressé vers le bord)
    const offd = !E.free && J.off && (+J.off[0] || +J.off[1]), rotd = RINGS.has(J.type) && +J.rot;
    const tries0 = W.mark(), tries = [[1, 1], ...(offd ? [[0.6, 1], [0.3, 1], [0, 1]] : []), ...(rotd ? [[0, 0.5], [0, 0]] : [])];
    for (const [f, rf] of tries) {
      const last = f === tries[tries.length - 1][0] && rf === tries[tries.length - 1][1];
      const Jf = f === 1 && rf === 1 ? J : { ...J, off: J.off ? [J.off[0] * f, J.off[1] * f] : [0, 0], rot: (+J.rot || 0) * rf }, st0 = stones.length;
      built = buildJewel(Jf, k, stones, hooked.has(J.at), hookEls.get(J.at));
      const name = E.free ? 'Boucle libre' : `${built.info.label} · ${typeLabel(J.type)}`;
      mine = [];
      built.out.forEach(o => { o.updateMatrixWorld(true); o.traverse(m => { if (!m.isMesh) return; const kind = m.userData.kind || 'metal', role = m.userData.role || 'decor';
        const el = (m.userData.el !== undefined ? `:e${m.userData.el}` : '') + (m.userData.att ? ':attache' : '');
        mine.push({ mesh: m, stage: 1, kind, name: E.free && m.userData.el !== undefined && !m.userData.att ? `Élément ${m.userData.el + 1}` : m.userData.att ? `${name} · Attache` : role === 'decor' ? name : `${name} · ${ROLE_NAME[role]}`, tag: role === 'decor' ? tag + el : `${tag}${el}:${role}`, picked, metal: kind === 'metal' ? (J.metal || cfg.metal || 'jaune') : null, cast: kind === 'metal' && role !== 'chaine' && !(E.free && role === 'fermoir'), jewel: k, role }); }); });
      built.info.name = name;
      if (last || !jewelIssues(built.info, mine, null).length) { moved = f !== 1 || rf !== 1; break; }
      stones.length = st0; W.reset(tries0);
    }
    const { out, info } = built;
    out.forEach(o => group.add(o));
    mine.forEach(p => { parts.push(p); if (picked) p.mesh.material = p.kind === 'gem' ? mats.selGem : mats.sel; });
    infos.push({ ...info, at: J.at, k, moved, metal: J.metal || cfg.metal || 'jaune' });
  });
  // chaînes posées une à une : d'un bijou à un autre (drapée, 1 à 3 brins étagés) ou pendante depuis un bijou
  const chainPts = [];                               // tracé de chaque chaîne posée (on peut y accrocher une autre chaîne)
  const endLabel = e => !e ? '' : e.chain !== undefined ? `${CHAIN_NAME} ${+e.chain + 1}` : e.back ? `${holeOf(e.hole).label} · ${BACK_NAME}` : `${holeOf(e.hole).label}${elOf(e) ? ` · Élément ${+e.el + 1}` : ''}`;
  const extra = [];
  const endOf = e => {
    if (!e) return null;
    if (e.chain !== undefined) { const R = chainPts[+e.chain]; if (!R) return null; const s = R.L * Math.max(0.02, Math.min(0.98, e.t ?? 0.5)), q = W.at(R, ...locate(R, s), V(0, 0, 0)); extra.push(thread(R, s, jumpRing(V(0, 0, 0), 0.5, 0.16))); q.on = { rope: R, s }; return q; }
    const I = infos.find(I => I.at === e.hole); if (!I) return null;
    if (e.back) { if (!I.backHook) return null; const h = I.backHook.clone(); extra.push(rodW(I.backAt, h.clone().add(V(0, 0.45, 0)), 0.2), jumpRing(h, 0.5, 0.16)); return h; }
    if (elOf(e)) return I.elHooks && I.elHooks[+e.el] ? I.elHooks[+e.el].clone() : null;
    return I.hook ? I.hook.clone() : null;
  };
  chains.forEach((C, i) => {
    METAL = mats.metalOf ? mats.metalOf(C.metal || cfg.metal || 'jaune') : mats.metal;
    extra.length = 0;
    const A = endOf(C.a), B = C.b ? endOf(C.b) : null, to = !!B;
    const tag = `chaine:${i}`, picked = sel.some(s => tag === s || tag.startsWith(s + ':')), name = `${CHAIN_NAME} ${i + 1}`, key = `c${i}`;
    const info = { label: name, name, type: 'chaine', desc: [], k: key, chainOf: i, a: C.a.hole || '', b: C.b ? (C.b.hole || '') : null, aLabel: endLabel(C.a), bLabel: C.b ? endLabel(C.b) : '', back: !!C.b?.back };
    if (!A || (C.b && !B)) { info.missing = true; infos.push(info); chainPts[i] = null; return; }
    const wrap = !!C.b?.back;
    if (wrap && !wrapPath(A, B, 4, 0.5)) { info.far = true; infos.push(info); chainPts[i] = null; return; }
    const r = chainR(C.chain || 'fine', ckOf(C)), out = [...extra], st0 = stones.length;
    const strands = to ? Math.max(1, Math.min(3, Math.round(C.strands || 1))) : 1;
    for (let s = 0; s < strands; s++) {
      const sag = Math.max(0, +(C.drop ?? 6)) + s * Math.max(1, +(C.gap ?? 3));
      const P = wrap ? wrapPath(A, B, sag, r) : to ? drapePath(A, B, sag, r) : hangPath(A, Math.max(3, +C.len || 20), r);
      const R = buildChain(P, { ...C, to, items: s ? null : C.items }, out, stones, info, name, { key: `${key}:${s}`, a: A.on, b: B ? B.on : undefined, both: wrap });
      if (!s) chainPts[i] = R;
    }
    // éléments accrochés le long de la chaîne (comme sur le collier libre) : perle enfilée, pierre sertie, pampille, breloque
    (C.items || []).forEach((it, k) => { const sub = []; chainItem(it, chainPts[i], C, sub, stones, info, `${key}:i${k}`);
      sub.forEach(o => { o.traverse(m => { if (m.isMesh) m.userData.item = k; }); out.push(o); }); });
    info.stones = stones.length - st0;
    out.forEach(o => { o.updateMatrixWorld(true); group.add(o); o.traverse(m => { if (!m.isMesh) return; const kind = m.userData.kind || 'metal';
      const P = { mesh: m, stage: 1, kind, name, tag: m.userData.item !== undefined ? `${tag}:k${m.userData.item}` : tag, picked, metal: kind === 'metal' ? (C.metal || cfg.metal || 'jaune') : null, cast: false, jewel: key, role: 'chaine' };
      parts.push(P); if (picked) m.material = kind === 'gem' ? mats.selGem : mats.sel; }); });
    infos.push(info);
  });
  // trous libres : petits points sur la peau, qu'on touche pour y poser un bijou (étapes 1 et 2)
  const used = new Set(holes.map(j => j.at));
  if (!E.free && (cfg.stage || 3) < 3) for (const H of EAR_HOLES) {
    if (H.id === 'industriel' && (used.has('helix-avant'))) continue;
    const p = H.id === 'industriel' ? earPoint(H.p) : holePos(H.id), s = earAt(p.x, p.y), n = earNormal(p.x, p.y), on = used.has(H.id);
    if (on) continue;
    const m = new THREE.Mesh(new THREE.CircleGeometry(0.75, 24), markerMat); m.position.set(p.x, p.y, s.front).addScaledVector(n, 0.06); m.lookAt(m.position.clone().add(n));
    group.add(m); parts.push({ mesh: m, stage: 1, kind: 'marker', name: H.label, tag: `libre:${H.id}`, picked: false, metal: null, cast: false });
  }
  W.settle(); root.updateMatrixWorld(true);

  const assembly = () => {
    loose.clear(); const floating = [], inv = new THREE.Matrix4().copy(group.matrixWorld).invert();
    infos.forEach(I => {
      if (I.type === 'chaine') { if (I.missing) floating.push({ name: `${I.name} · ${MSG[6]}`, d: 0, tol: 0 }); else if (I.far) floating.push({ name: `${I.name} · ${FAR_MSG}`, d: 0, tol: 0 }); else if (chainInSkin(I)) floating.push({ name: `${I.name} · ${MSG[7]}`, d: 0, tol: 0 }); return; }
      jewelIssues(I, parts.filter(p => p.jewel === I.k), inv).forEach(name => floating.push({ name, d: 0, tol: 0 }));
    });
    // deux bijoux voisins ne doivent pas se toucher : le métal des deux, contrôlé ensemble, ne doit pas faire moins de blocs que séparément
    if (checkLinks) {
      const own = infos.map(I => parts.filter(p => p.jewel === I.k && p.kind === 'metal' && p.role !== 'fermoir' && p.role !== 'chaine'));
      const box = own.map(l => { const b = new THREE.Box3(); l.forEach(p => b.expandByObject(p.mesh)); return b; });
      const blocks = own.map(l => l.length ? checkLinks(l).blocks : 0);
      for (let i = 0; i < infos.length; i++) for (let j = i + 1; j < infos.length; j++) {
        if (!own[i].length || !own[j].length || !box[i].intersectsBox(box[j]) || !own[i].some(a => own[j].some(b => new THREE.Box3().setFromObject(a.mesh).intersectsBox(new THREE.Box3().setFromObject(b.mesh))))) continue;
        if (checkLinks([...own[i], ...own[j]]).blocks < blocks[i] + blocks[j]) floating.push({ name: `${infos[i].name} · ${MSG[4]} · ${infos[j].label}`, d: 0, tol: 0 });
      }
    }
    return { total: parts.filter(p => p.kind !== 'marker').length, blocks: infos.length, floating, loose: [...loose] };
  };
  const report = () => {
    const Q = E.free && E.pair !== false ? '2' : '1';   // boucle libre : la paire
    const chainLine = c => [(EAR_CHAINS.find(x => x[0] === c.chain) || EAR_CHAINS[0])[1], `${fmt(c.len, 0)} mm`, ...(c.beads ? [`${c.beads} perles`] : []), ...(c.end ? [(CHAIN_ENDS.find(x => x[0] === c.end) || CHAIN_ENDS[0])[1]] : [])].join(' · ');
    const lines = infos.map(I => {
      if (I.type === 'chaine') return [I.name, I.missing ? MSG[6] : I.far ? FAR_MSG : [...(I.back ? [BACK_NAME] : []), ...(I.chains || []).map(chainLine), ...I.desc].join(' · '), Q];
      const extra = [];
      if (I.type !== 'cascade') (I.chains || []).forEach(c => extra.push(chainLine(c)));
      if (I.post) extra.push(`Tige Ø ${fmt(I.gauge)} × ${fmt(I.post)} mm`);
      if (I.back && I.type !== 'barre' && !I.cuff) extra.push(((E.free ? FREE_BACKS : EAR_BACKS).find(b => b[0] === I.back) || EAR_BACKS[0])[1]);
      if (I.fitted) extra.push('Agrandi pour ne toucher la peau qu’au trou');
      if (I.moved) extra.push('Position corrigée pour ne pas toucher la peau');
      if (I.skin) extra.push(`Épaisseur de l’oreille ${fmt(I.skin)} mm`);
      return [I.name, [...I.desc, ...extra].join(' · '), Q];
    });
    return { lines, chains: infos.filter(I => I.type === 'chaine').map(I => ({ i: I.chainOf, a: I.a, b: I.b, aLabel: I.aLabel, bLabel: I.bLabel, missing: !!I.missing, far: !!I.far, back: !!I.back, len: +(chainPts[I.chainOf] ? chainPts[I.chainOf].L : 0).toFixed(1) })),
      holes: infos.filter(I => I.type !== 'chaine').map(I => ({ at: I.at, type: I.type, skin: +(I.skin ?? 0).toFixed(2), post: I.post ? +I.post.toFixed(1) : null, gauge: I.gauge, inner: I.inner ? +I.inner.toFixed(2) : null, fitted: !!I.fitted, moved: !!I.moved })) };
  };
  // toucher : chaîne touchée (point le long), élément d'une création libre, bijou posé ou trou le plus proche (6 mm au plus) ;
  // pt = point touché sur la peau (mm), pour percer un trou à cet endroit
  const anchorAt = (pt, tag = '') => {
    const p = group.worldToLocal(V(...pt)), s = earAt(p.x, p.y), base = s.inside && s.edge >= 1 ? { pt: [+p.x.toFixed(2), +p.y.toFixed(2)] } : {};
    const mc = /^chaine:(\d+)/.exec(tag), me = /^trou:([^:]+):e(\d+)/.exec(tag), mj = /^trou:([^:]+)/.exec(tag);
    if (mc && chainPts[+mc[1]]) return { ...base, chain: +mc[1], t: +nearestT(chainPts[+mc[1]].path, p).toFixed(3) };
    if (me) return { ...base, hole: me[1], el: +me[2] };
    if (mj) return { ...base, hole: mj[1] };
    let best = null; const consider = (q, o) => { const d = Math.hypot(q.x - p.x, q.y - p.y); if (d < 6 && (!best || d < best.d)) best = { d, o }; };
    infos.forEach(I => { if (I.type === 'chaine' || !I.at) return; if (I.elPos) Object.entries(I.elPos).forEach(([e, q]) => consider(q, { hole: I.at, el: +e })); else consider(holePos(I.at), { hole: I.at }); });
    for (const H of EAR_HOLES) consider(H.id === 'industriel' ? earPoint(H.p) : holePos(H.id), { hole: H.id });
    return best ? { ...base, ...best.o } : (base.pt ? base : null);
  };
  const chainLen = i => chainPts[i] ? chainPts[i].L : 0;
  return { group: root, parts, stones, G, head: new THREE.Group(), headR: 0, mode: 'oreille', hollowed: 0, splitGap: 0, ear: true, free: !!E.free, pair: !!E.free && E.pair !== false, hideEar: !!E.hide, home: E.free && holes[0] ? holePos(holes[0].at) : null, assembly: () => world.atRest(assembly), report, anchorAt, world, worldGroup: group, chainLen, mirror: E.side === 'gauche' };
}
