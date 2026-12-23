// Motifs décoratifs (création libre, chevalière) et plateau de chevalière.
// Un motif est dessiné à plat dans un repère local (x le long du corps, y vers l'extérieur,
// z le long du doigt, base en y = 0), puis « épouse » le corps : chaque point du métal est
// enroulé sur le cylindre du dessus du corps, comme un motif ciselé à même la bague.
// Les pierres restent rigides (leurs facettes ne se déforment pas). Unités mm.
import * as THREE from 'three';
import { Font } from 'three/examples/jsm/loaders/FontLoader.js';
import { TextGeometry } from 'three/examples/jsm/geometries/TextGeometry.js';
import { toCreasedNormals } from 'three/examples/jsm/utils/BufferGeometryUtils.js';
import { cutById, gemGeometry, byAngle } from './cuts.js';
import { gemById } from './gems.js';
import { wall, solidify, loft, offsetRing, beads } from './geom.js';
import { setEngraveCSG, FONT_STYLES } from './engrave.js';
import { MOTIFS, MOTIF_DEFAULTS, MOTIF_FAMILIES, motifParts, deform } from './catalogue.js';
export { MOTIFS, MOTIF_DEFAULTS, MOTIF_FAMILIES, motifParts, FONT_STYLES };
import FONTS from './fonts.json' with { type: 'json' };

export const PLATEAUX = [['ovale', 'Ovale'], ['rond', 'Rond'], ['coussin', 'Coussin'], ['carre', 'Carré'], ['rectangle', 'Rectangle'], ['tonneau', 'Tonneau'],
  ['octogone', 'Octogone'], ['hexagone', 'Hexagone'], ['navette', 'Navette'], ['ecusson', 'Écusson']];
// Corps de chevalière (recherche du 30/11/2026 sur les chevalières homme) : du plateau posé sur un anneau
// classique à l'anneau plein dont la tête est prise dans la masse, flancs au ras du plateau.
export const SIGNET_BODIES = [['pose', 'Plateau posé'], ['monobloc', 'Monobloc (tête dans la masse)'], ['anglaise', 'Anglaise massive'], ['tank', 'Tank à gradins'], ['ceinturon', 'Ceinturon (jonc large)']];
export const SIGNET_DEFAULT = { body: 'pose', shape: 'ovale', w: 11, l: 13, h: 2.4, bevel: 0.7, face: 'gravure', text: 'GR', font: 'serif', textMode: 'creux', mirror: false, textSize: 0.85, depth: 0.45, gem: 'onyx', cut: 'cabochon-ovale', stoneD: 7 };

/**
 * Pose un motif sur le corps. at : { R, phi, dx, dy, z0 } (rayon du dessus du corps, angle, décalages).
 * Le métal s'enroule sur le cylindre ; les pierres sont posées rigidement au point enroulé.
 */
function flipWinding(g) {
  if (g.index) { const ix = g.index.array; for (let i = 0; i < ix.length; i += 3) { const t = ix[i + 1]; ix[i + 1] = ix[i + 2]; ix[i + 2] = t; } g.index.needsUpdate = true; return; }
  const p = g.attributes.position;
  for (let i = 0; i < p.count; i += 3) for (const k of [0, 1, 2]) { const t = p.getComponent(i + 1, k); p.setComponent(i + 1, k, p.getComponent(i + 2, k)); p.setComponent(i + 2, k, t); }
  p.needsUpdate = true;
}
export function placeMotif(parts, E, at) {
  const local = new THREE.Matrix4().compose(new THREE.Vector3(0, (E.h || 0) - 0.3, E.z || 0),   // 0,3 mm noyé dans le corps : soudure franche à la fonte
    new THREE.Quaternion().setFromEuler(new THREE.Euler(0, (E.rot || 0) * Math.PI / 180, (E.tilt || 0) * Math.PI / 180, 'YZX')), new THREE.Vector3(1, 1, 1));
  // miroir : le motif retourné de part et d'autre de son axe (une feuille qui penchait à gauche penche à droite)
  const mir = E.mirror ? new THREE.Matrix4().makeScale(1, 1, -1) : null;
  const wrap = v => { const phi = at.phi + v.x / at.R, rr = at.R + v.y; return v.set(Math.sin(phi) * rr + at.dx, Math.cos(phi) * rr + at.dy, v.z + at.z0); };
  for (const p of parts) {
    const o = p.obj; o.updateMatrixWorld(true);
    if (p.kind === 'gem') {                          // pierre rigide : repère du corps au point enroulé
      const c = new THREE.Vector3().setFromMatrixPosition(o.matrix); if (mir) c.applyMatrix4(mir); c.applyMatrix4(local); const phi = at.phi + c.x / at.R;
      const n = new THREE.Vector3(Math.sin(phi), Math.cos(phi), 0), tg = new THREE.Vector3(Math.cos(phi), -Math.sin(phi), 0);
      const M = new THREE.Matrix4().makeTranslation(...wrap(c.clone()).toArray()).multiply(new THREE.Matrix4().makeBasis(tg, n, new THREE.Vector3(0, 0, 1)))
        .multiply(new THREE.Matrix4().makeTranslation(-c.x, -c.y, -c.z)).multiply(local).multiply(mir ? mir.clone().multiply(o.matrix).multiply(mir) : o.matrix);
      M.decompose(o.position, o.quaternion, o.scale); o.updateMatrix();
      continue;
    }
    const meshes = []; o.traverse(mesh => { if (mesh.isMesh) meshes.push([mesh, mesh.matrixWorld.clone()]); });
    for (const [mesh, mw] of meshes) {
      const g = mesh.geometry.clone().applyMatrix4(mw);
      if (mir) { g.applyMatrix4(mir); flipWinding(g); }      // une symétrie retourne les faces : on remet l'extérieur dehors
      g.applyMatrix4(local);
      deform(g, wrap); mesh.geometry = g;
    }
    o.traverse(x => { x.position.set(0, 0, 0); x.quaternion.identity(); x.scale.set(1, 1, 1); x.updateMatrix(); });
  }
  return parts;
}

// ---------- Chevalière ----------
const superE = e => () => Array.from({ length: 96 }, (_, i) => { const a = -Math.PI / 2 + i / 96 * 2 * Math.PI, c = Math.cos(a), s = Math.sin(a); return [Math.sign(c) * Math.abs(c) ** (2 / e), Math.sign(s) * Math.abs(s) ** (2 / e)]; });
const PLATEAU_OUTLINE = {
  ovale: () => cutById('ovale').outline(), rond: () => cutById('rond').outline(), coussin: superE(3.2), carre: superE(7), rectangle: superE(7),
  octogone: () => cutById('asscher').outline(), ecusson: () => cutById('bouclier').outline(), navette: () => cutById('marquise').outline(),
  hexagone: () => Array.from({ length: 6 }, (_, i) => { const a = -Math.PI / 2 + i * Math.PI / 3; return [Math.cos(a), Math.sin(a)]; }),
  tonneau: () => {                                       // côtés le long du doigt bombés, bouts droits
    const o = [];
    for (let i = 0; i <= 16; i++) { const z = -1 + i / 8; o.push([0.8 + 0.2 * (1 - z * z), z * 0.999]); }
    for (let i = 0; i <= 16; i++) { const z = 1 - i / 8; o.push([-(0.8 + 0.2 * (1 - z * z)), z * 0.999]); }
    return o;
  },
};
export const signetOf = cfg => {
  const S = { ...SIGNET_DEFAULT, ...(cfg.signet || {}) };
  if (S.shape === 'rond' || S.shape === 'carre') S.l = S.w;
  return S;
};
// Moteur de géométrie booléenne (manifold) : branché par l'app ou les tests ; sans lui, la gravure
// en creux est montrée comme un émail sombre affleurant (la fonte, elle, passe toujours par manifold).
let CSG = null;
export function setCSG(wasm) { CSG = wasm; setEngraveCSG(wasm); }
const toSolid = geo => {
  const g = geo.index ? geo : solidify(geo), p = g.attributes.position;
  const m = new CSG.Mesh({ numProp: 3, vertProperties: new Float32Array(p.array), triVerts: new Uint32Array(g.index.array) }); m.merge(); return new CSG.Manifold(m);
};
const fromSolid = man => {
  const mesh = man.getMesh(), np = mesh.numProp, vp = mesh.vertProperties, pos = new Float32Array(mesh.numVert * 3);
  for (let i = 0; i < mesh.numVert; i++) { pos[3 * i] = vp[i * np]; pos[3 * i + 1] = vp[i * np + 1]; pos[3 * i + 2] = vp[i * np + 2]; }
  const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.BufferAttribute(pos, 3)); g.setIndex(new THREE.BufferAttribute(new Uint32Array(mesh.triVerts), 1));
  return toCreasedNormals(g, Math.PI / 6);
};
function textGeometry(S, maxW, maxL) {
  const font = new Font(FONTS[S.font] || FONTS.serif), glyphs = FONTS[S.font]?.glyphs || FONTS.serif.glyphs;
  const txt = [...String(S.text || '')].map(c => glyphs[c] ? c : (glyphs[c.normalize('NFD')[0]] ? c.normalize('NFD')[0] : (glyphs[c.toUpperCase()] ? c.toUpperCase() : ''))).join('').slice(0, 6);
  if (!txt.trim()) return null;
  // avec manifold : lettres réunies en une section 2D (les polices manuscrites — « fleurie », anglaise… —
  // ont des lettres qui se chevauchent, que TextGeometry laisse en surfaces croisées : solide non étanche,
  // gravure ratée et STL refusé), puis extrudées
  let g = null;
  if (CSG) {
    const parts = [];
    try {
      for (const sh of font.generateShapes(txt, 1)) { const pts = sh.extractPoints(6), cont = [pts.shape, ...pts.holes].filter(c => c.length > 2).map(c => c.map(p => [p.x, p.y])); if (cont.length) parts.push(new CSG.CrossSection(cont, 'EvenOdd')); }
      if (parts.length) {
        const cs = CSG.CrossSection.union(parts), ex = cs.extrude(1), mesh = ex.getMesh(), np = mesh.numProp, vp = mesh.vertProperties, pos = new Float32Array(mesh.numVert * 3);
        for (let i = 0; i < mesh.numVert; i++) { pos[3 * i] = vp[i * np]; pos[3 * i + 1] = vp[i * np + 1]; pos[3 * i + 2] = vp[i * np + 2]; }
        g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.BufferAttribute(pos, 3)); g.setIndex(new THREE.BufferAttribute(new Uint32Array(mesh.triVerts), 1));
        for (const x of [cs, ex]) try { x.delete(); } catch (e) { /* mémoire WASM */ }
        if (!mesh.triVerts.length) g = null;
      }
    } catch (e) { g = null; }
    for (const x of parts) try { x.delete(); } catch (e) { /* mémoire WASM */ }
  }
  if (!g) g = new TextGeometry(txt, { font, size: 1, depth: 1, curveSegments: 6, bevelEnabled: false });
  g.computeBoundingBox(); const bb = g.boundingBox, bw = bb.max.x - bb.min.x, bh = bb.max.y - bb.min.y;
  g.translate(-(bb.min.x + bb.max.x) / 2, -(bb.min.y + bb.max.y) / 2, 0);
  const k = Math.min(maxW / bw, maxL / bh) * Math.min(1, Math.max(0.3, S.textSize));
  g.rotateX(-Math.PI / 2);                           // à plat, haut des lettres vers −z, épaisseur vers +y
  g.scale(S.mirror ? -k : k, 1, k);
  const s = g.index ? g : solidify(g);
  if (S.mirror) { const ix = s.index.array; for (let i = 0; i < ix.length; i += 3) { const a = ix[i + 1]; ix[i + 1] = ix[i + 2]; ix[i + 2] = a; } s.computeVertexNormals(); }   // miroir : on remet les faces à l'endroit
  return { geo: s.attributes.normal ? s : toCreasedNormals(s, Math.PI / 6), w: bw * k, l: bh * k };
}
/**
 * Plateau de chevalière posé sur le dessus du corps. Retourne { outerR, stones }.
 * add(obj, stage, kind, name, tag) ; ST : étapes d'affichage ; G : géométrie générale (rin, t).
 */
export function signet(cfg, G, mats, add, ST) {
  const S = signetOf(cfg), m = mats.metal, t = G.t || 0, W2 = S.w / 2, L2 = S.l / 2, stones = [];
  const P = byAngle(PLATEAU_OUTLINE[S.shape] ? PLATEAU_OUTLINE[S.shape]() : PLATEAU_OUTLINE.ovale(), 128);
  const R0 = G.rin + 0.5, topT = cfg.shankStyle === 'chevaliere' ? 2.4 : cfg.topT;
  const yTop = G.rin + topT + t + S.h, bev = Math.min(S.bevel, S.h * 0.8, Math.min(W2, L2) * 0.4), yEdge = yTop - bev;
  // plateau posé : flancs creusés qui se resserrent sur l'anneau ; corps plein (monobloc…) : flancs droits,
  // le corps s'élargit jusqu'au bord du plateau et la tête est prise dans la masse
  const solid = S.body !== 'pose' && cfg.shankStyle === 'chevaliere';
  const bx = solid ? 1 : 0.6, bz = solid ? 1 : Math.min(0.85, ((cfg.chevA || 0.42 * S.l) * 0.95) / L2);
  const base = P.map(([x, z]) => { const X = x * W2 * bx; return new THREE.Vector3(X, Math.sqrt(Math.max(R0 * R0 - X * X, (0.55 * R0) ** 2)), z * L2 * bz); });
  const rings = [base];
  for (let k = 1; k <= 6; k++) {                     // flancs creusés, comme une chevalière tournée
    const u = k / 6, e = 1 - (1 - u) ** 2.4;
    rings.push(P.map(([x, z], i) => new THREE.Vector3(base[i].x + (x * W2 - base[i].x) * e, base[i].y + (yEdge - base[i].y) * u, base[i].z + (z * L2 - base[i].z) * e)));
  }
  for (let j = 1; j <= 6; j++) {                     // bord du plateau arrondi (quart de cercle)
    const a = j / 6 * Math.PI / 2, ins = bev * (1 - Math.cos(a));
    rings.push(P.map(([x, z]) => new THREE.Vector3(x * (W2 - ins), yEdge + bev * Math.sin(a), z * (L2 - ins))));
  }
  // dessus plat en couronnes successives (pas un seul éventail) : après une gravure, l'ombrage du bord
  // arrondi ne s'étire plus en rayons sur tout le plateau
  for (const k of [0.96, 0.85, 0.65, 0.4, 0.15]) rings.push(P.map(([x, z]) => new THREE.Vector3(x * (W2 - bev) * k, yTop, z * (L2 - bev) * k)));
  let plate = loft(rings), engraved = false;
  const flatW = 2 * (W2 - bev) * 0.82, flatL = 2 * (L2 - bev) * 0.82;
  const engrave = cfg.stage >= ST.decor && S.face === 'gravure' && S.text;
  const txt = engrave ? textGeometry(S, flatW * (S.shape === 'ecusson' ? 0.8 : 1), flatL * (S.shape === 'ecusson' ? 0.8 : 1)) : null;
  if (txt && S.textMode === 'creux' && CSG) {
    try {
      const cutter = txt.geo.clone().scale(1, S.depth + 0.6, 1).translate(0, yTop - S.depth, 0);
      const A = toSolid(plate), B = toSolid(cutter), D = A.subtract(B); plate = fromSolid(D); engraved = true;
      for (const x of [A, B, D]) try { x.delete(); } catch (e) { /* mémoire WASM */ }
    } catch (e) { engraved = false; }
  }
  add(new THREE.Mesh(plate, m), ST.head, 'metal', 'Plateau', 'plateau');
  if (txt && S.textMode === 'relief') {
    add(new THREE.Mesh(txt.geo.clone().scale(1, 0.5, 1).translate(0, yTop - 0.08, 0), m), ST.decor, 'metal', 'Monogramme en relief', 'gravure');
  } else if (txt && !engraved) {                     // aperçu sans moteur booléen : émail sombre affleurant
    add(new THREE.Mesh(txt.geo.clone().scale(1, 0.04, 1).translate(0, yTop - 0.02, 0), mats.engrave || mats.sel), ST.decor, 'mark', 'Gravure', 'gravure');
  }
  if (cfg.stage >= ST.decor && S.face === 'pierre') {
    const cut = cutById(S.cut), d = Math.min(S.stoneD, 2 * (W2 - bev) - 1.2), geo = gemGeometry(cut, d), { crown, pav } = geo.userData;
    const L = d * cut.ratio > 2 * (L2 - bev) - 1.2 ? (2 * (L2 - bev) - 1.2) / cut.ratio : d;
    const g2 = L === d ? geo : gemGeometry(cut, L), yG = yTop + 0.15;
    const st = mats.stone(g2, gemById(S.gem), L); st.position.set(0, yG, 0);
    add(st, ST.decor, 'gem', 'Pierre du plateau', 'stone:signet'); stones.push(L);
    const ring = byAngle(cut.outline(), 64).map(([x, z]) => new THREE.Vector3(x * L / 2, 0, z * L / 2 * cut.ratio));
    add(wall(ring, 0.45, yTop - 0.3, yG + (g2.userData.crown || crown) * 0.3, m, 0, 1, 0.3), ST.decor, 'metal', 'Serti clos du plateau', 'top:signet');
  }
  // perlage (millegrain) tout autour du plat du plateau, juste avant le bord arrondi
  if (S.millegrain && cfg.stage >= ST.head) {
    const r = Math.max(0.12, Math.min(0.22, (S.millegrainR || 0.16))), rim = offsetRing(P.map(([x, z]) => new THREE.Vector3(x * (W2 - bev), 0, z * (L2 - bev))), -r * 1.15, yTop - r * 0.3);
    add(beads(rim, r, m), ST.head, 'metal', 'Perlage du plateau', 'plateau-perlage');
  }
  // filet d'encadrement : contours du plat du plateau, en retrait de chaque valeur (mm), dans le repère de gravure (u = x, v = −z)
  const flat = P.map(([x, z]) => new THREE.Vector3(x * (W2 - bev), 0, z * (L2 - bev)));
  const frameOutline = insets => insets.map(d => { const r = offsetRing(flat, -d, 0).map(p => [p.x, -p.z]); return r.concat([r[0]]); });
  return { outerR: W2 + 0.3, stones, yTop, engraved, frameOutline, W2, L2, bev };
}
