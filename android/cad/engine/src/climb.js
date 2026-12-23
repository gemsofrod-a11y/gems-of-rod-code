// Contours d'oreille (22/12/2026, demande de Sébastien : « contour d'oreille : grimpeur, ear jacket », d'après Drakon « Gems by Curve ») :
// des chatons de la bague posés un à un le long d'une courbe, soudés sur un rail. Le grimpeur monte du lobe le long de
// l'oreille ; l'ear jacket se glisse derrière le lobe, sur la tige d'une puce, et fait apparaître ses pierres dessous.
// Repère du pendentif : face vers +Y, haut vers −Z. Unités mm.
//  cfg.climb : { kind, n, d, d2, grade, gap, bend, lean, cut, gem, gem2, setting, turn, items: { i: {type, d, cut, gem, setting, motif, halo} }, post, hook, front: {d, cut, gem, setting, halo}, len, lobe }
import * as THREE from 'three';
import { rod, ball, tube, smooth } from './geom.js';
import { cutById, gemGeometry } from './cuts.js';
import { gemById } from './gems.js';
import { headGroup } from './ring.js';
import { motifParts, placeMotif } from './motifs.js';
import { hoopCut } from './hoop.js';
import { DROP_SETS } from './drop.js';

const V = (x, y, z) => new THREE.Vector3(x, y, z);
const num = (x, d, lo, hi) => Math.max(lo, Math.min(hi, Number.isFinite(+x) && x !== null && x !== '' ? +x : d));
export const CLIMB_KINDS = [['grimpeur', 'Grimpeur'], ['jacket', 'Ear jacket']];
export const CLIMB_GRADES = [['bas', 'Plus grosses en bas'], ['haut', 'Plus grosses en haut'], ['milieu', 'Plus grosses au milieu']];
export const CLIMB_ITEMS = [['pierre', 'Pierre sertie'], ['perle', 'Perle'], ['bille', 'Bille'], ['motif', 'Motif']];
const RAIL = 0.45, YR = -0.05;                          // rail rond Ø 0,9 : son dessus reste sous la pointe des pierres

export function buildClimb(cfg, mats, ctx) {
  const { ST, metal, stones, group, parts, setTarget } = ctx, C = cfg.climb, stage = ST.shank, jacket = C.kind === 'jacket', main = jacket ? 'jacket' : 'corps';
  const owner = new Map(), put = (o, name, tag, piece = main, kind = 'metal') => { o.traverse(m => { if (m.isMesh) owner.set(m, piece); }); ctx.add(o, stage, kind, name, tag); return o; };
  const newGroup = () => { const h = new THREE.Group(); group.add(h); setTarget(h); return h; };
  const boxOf = ps => { const b = new THREE.Box3(); ps.forEach(p => { p.mesh.updateWorldMatrix(true, false); b.expandByObject(p.mesh); }); return b; };
  function stoneIn(o, tag, id, label) {
    const cut = hoopCut(o.cut);
    const g = headGroup({ id: tag, label, cut: cut.id, w: num(o.d, 2.5, 1.2, 16), gem: o.gem || 'diamant', setting: DROP_SETS.includes(o.setting) ? o.setting : 'griffes', prongs: o.prongs || 4, halo: Math.round(num(o.halo, 0, 0, 2)), haloGem: o.haloGem }, mats);
    for (const c of [...g.group.children]) { let u = null; c.traverse(m => { if (!u && m.isMesh) u = m.userData; }); if (u) put(c, u.name, u.tag, id, u.kind); }
    stones.push(...g.stones); return g;
  }
  /** Perle ronde collée sur sa calotte et son clou ; y0 = dessous de la calotte. */
  function pearlIn(o, tag, id, label, y0) {
    const R = num(o.d, 2.5, 1.2, 16) / 2, w = 0.34, yc = y0 + w + R, a = Math.min(0.85, 2.4 / R), pr = [], arc = (r, k) => new THREE.Vector2(Math.max(1e-4, r * Math.sin(k / 12 * a)), -r * Math.cos(k / 12 * a));
    const m = mats.stone(gemGeometry(cutById('perle'), 2 * R), gemById(/^perle/.test(o.gem || '') ? o.gem : 'perle-akoya'), 2 * R); m.position.y = yc; put(m, label, `perle:${tag}`, id, 'gem'); stones.push(2 * R);
    for (let k = 0; k <= 12; k++) pr.push(arc(R + w, k)); for (let k = 12; k >= 0; k--) pr.push(arc(R - 0.05, k)); pr.push(pr[0].clone());
    put(new THREE.Mesh(new THREE.LatheGeometry(pr, 40).translate(0, yc, 0), metal), label + ' · calotte', `cap:${tag}`, id); put(rod(V(0, y0 + 0.1, 0), V(0, yc - R * 0.3, 0), 0.35, metal), label + ' · clou', `cap:${tag}`, id);
    return { lowY: y0, lowR: 0.6 };
  }
  // ---------- 1. éléments, au repos à l'origine, longueur selon Z ----------
  const n = Math.round(num(C.n, 5, 1, 15)), d = num(C.d, 3, 1.2, 12), d2 = num(C.d2, d, 1.2, 12), over = C.items || {}, items = [];
  const sizeAt = i => { const t = n > 1 ? i / (n - 1) : 0, k = C.grade === 'haut' ? t : C.grade === 'milieu' ? Math.sin(Math.PI * (n > 1 ? t : 0.5)) : 1 - t; return +(d2 + (d - d2) * k).toFixed(2); };
  for (let i = 0; i < n; i++) {
    const o = { type: 'pierre', d: sizeAt(i), cut: C.cut, gem: C.gem2 && i % 2 ? C.gem2 : C.gem, setting: C.setting, ...(over[i] || {}) }, tag = `d${i}c0`, h = newGroup(), from = parts.length, name = `Pierre ${i + 1}`; let lowR = 0;
    if (o.type === 'bille') { const R = num(o.d, 2.5, 1, 16) / 2; put(ball(V(0, YR + RAIL + R * 0.8 - 0.1, 0), R, metal), 'Bille', `boule:${tag}`); }
    else if (o.type === 'motif') {
      const m = { type: o.motif || 'feuille', size: num(o.d, 5, 2.5, 25) }, g = new THREE.Group(); h.add(g); setTarget(g);
      for (const p of placeMotif(motifParts(m, mats), m, { R: 1e4, phi: 0, dx: 0, dy: -1e4, z0: 0 })) { put(p.obj, 'Motif', `${p.kind === 'gem' ? 'stone' : 'motif'}:${tag}`, main, p.kind); if (p.stone) stones.push(p.stone); }
      const b = boxOf(parts.slice(from).filter(p => p.kind === 'metal')); g.position.set(-(b.min.x + b.max.x) / 2, YR + 0.12 - b.min.y, -(b.min.z + b.max.z) / 2); setTarget(h); g.updateMatrixWorld(true);
      // motif bombé ou ajouré : un pontet monte du rail jusqu'à son métal, au point le plus proche de l'axe
      const ms = parts.slice(from).filter(p => p.kind === 'metal').map(p => p.mesh), ray = new THREE.Raycaster(), hits = [], hw = (b.max.x - b.min.x) / 2, hl = (b.max.z - b.min.z) / 2;
      for (const fx of [0, 0.12, -0.12, 0.25, -0.25, 0.4, -0.4, 0.6, -0.6]) { for (const fz of [0, 0.25, -0.25, 0.5, -0.5, 0.7, -0.7]) { ray.set(V(fx * hw, YR - 5, fz * hl), V(0, 1, 0)); const q = ray.intersectObjects(ms, false)[0]; if (q) hits.push(q.point); } if (hits.length) break; }
      for (const q of hits.slice(0, 3)) put(rod(V(0, YR, q.z), V(q.x, q.y + 0.2, q.z), 0.4, metal), 'Pontet', `motif:${tag}`);
    } else if (o.type === 'perle') { pearlIn(o, tag, main, name, YR + RAIL - 0.05); put(rod(V(0, YR, 0), V(0, YR + RAIL + 0.1, 0), 0.5, metal), name + ' · pivot', `cap:${tag}`);
    } else lowR = stoneIn(o, tag, main, name).lowR;
    const b = boxOf(parts.slice(from)), turn = !!C.turn && o.type === 'pierre';   // en travers : longueur de la pierre perpendiculaire à la courbe
    items.push({ i, h, lowR, e: turn ? Math.max(b.max.x, -b.min.x) : Math.max(b.max.z, -b.min.z), w: turn ? Math.max(b.max.z, -b.min.z) : Math.max(b.max.x, -b.min.x), turn, from, to: parts.length, o });
  }
  // ---------- 2. courbe : arc de longueur libre, courbure donnée ----------
  const flip = !jacket && C.side === 'gauche' ? -1 : 1;   // oreille gauche : miroir exact
  const gap = num(C.gap, 0.15, 0, 6), phi = flip * num(C.bend, jacket ? 110 : 45, -200, 200) * Math.PI / 180, s = [0]; let R = Infinity, L = 0;
  for (let k = 0; k < 14; k++) {                          // les pierres se rapprochent du côté intérieur de l'arc : l'écart en tient compte
    for (let i = 1; i < n; i++) { const a = items[i - 1], b = items[i], w = Math.min(0.6, (a.w + b.w) * 0.35 / Math.abs(R)); s[i] = s[i - 1] + (a.e + b.e + gap) / (1 - w); }
    L = s[n - 1]; const r = Math.abs(phi) > 0.01 && L > 0 ? L / phi : Infinity, rMin = Math.max(...items.map(q => q.w)) + 0.8; R = Number.isFinite(r) ? Math.sign(r) * Math.max(Math.abs(r), rMin) : r;
  }
  // point et direction à l'abscisse x (mm) depuis le départ ; grimpeur : part vers le haut ; jacket : arc centré sous le lobe
  const lean = flip * num(C.lean, jacket ? 0 : 12, -60, 60) * Math.PI / 180;
  const arc = x => { const u = jacket ? x - L / 2 : x, a = Number.isFinite(R) ? u / R : 0, t = Number.isFinite(R) ? R * Math.sin(a) : u, m = Number.isFinite(R) ? R * (1 - Math.cos(a)) : 0; return jacket ? { p: V(t, 0, -m), a } : { p: V(m, 0, -t).applyAxisAngle(V(0, 1, 0), -lean), a: a + lean }; };
  let dz = 0, len = null;
  // ---------- 3. ear jacket : puce de devant, et pierres descendues sous elle ----------
  let front = null;
  if (jacket) {
    const F = C.front || {}, h = newGroup(), a = parts.length, g = F.type === 'perle' ? pearlIn({ d: 6, ...F }, 'front', 'puce', 'Puce de devant', 0) : stoneIn({ d: 4, cut: 'rond', ...F }, 'front', 'puce', 'Puce de devant'), b = boxOf(parts.slice(a)); front = { h, g, b };
    const hx = b.max.x, hz = b.max.z; dz = len = num(C.len, 9, 3, 40);
    // l'arc descend tant qu'une pierre approcherait la puce à moins de 0,4 mm
    const near = () => items.some((q, i) => { const { p } = arc(s[i]), r = Math.hypot(q.e, q.w) * 0.8, x = Math.max(0, Math.abs(p.x) - hx), z = Math.max(0, Math.abs(p.z + dz) - hz); return Math.hypot(x, z) < r + 0.4; });
    while (near() && dz < 60) dz += 0.25;
  }
  const at = x => { const q = arc(x); q.p.z += dz; return q; };
  items.forEach((q, i) => { const { p, a } = at(s[i]); q.h.position.copy(p); q.h.rotation.y = (jacket ? Math.PI / 2 + a : -a) + (q.turn ? Math.PI / 2 : 0); q.h.updateMatrixWorld(true); });
  // ---------- 4. rail, tige, crochet de maintien ----------
  const H = newGroup(), tip = q => Math.max(Math.min(q.e * 0.5, 1.2), q.lowR + 0.1), e0 = tip(items[0]), e1 = tip(items[n - 1]), N = Math.max(12, Math.round((L + e0 + e1) / 0.35)), line = Array.from({ length: N + 1 }, (_, k) => at(-e0 + (L + e0 + e1) * k / N).p.setY(YR));
  put(tube(line, RAIL, metal), 'Rail', 'frame:rail'); for (const p of [line[0], line[N]]) put(ball(p, RAIL, metal), 'Bout du rail', 'frame:rail');
  if (jacket) {
    const lobe = num(C.lobe, 5, 3, 9), yb = front.g.lowY - lobe, h = front.h, y0 = front.g.lowY - 0.15;
    setTarget(h); put(new THREE.Mesh(new THREE.CylinderGeometry(Math.max(1, front.g.lowR + 0.45), Math.max(1, front.g.lowR + 0.45), 0.5, 32).translate(0, y0, 0), metal), 'Pastille de la tige', 'shank:attache', 'puce'); put(rod(V(0, y0 - 0.15, 0), V(0, y0 - lobe - 5.5, 0), 0.4, metal), 'Tige de puce', 'shank:attache', 'puce');
    setTarget(H); put(new THREE.Mesh(new THREE.TorusGeometry(1.05, 0.45, 16, 48).rotateX(Math.PI / 2).translate(0, yb, 0), metal), 'Anneau du jacket', 'shank:jacket');   // trou Ø 1,2 pour la tige Ø 0,8
    // deux bras galbés : de l'anneau, sous le lobe, jusqu'au rail — au premier et au dernier tiers, ou au milieu s'il n'y a qu'une pierre
    const ends = n > 2 ? [at(L * 0.3).p, at(L * 0.7).p] : [at(L / 2).p];
    for (const q of ends) { const P = []; for (let k = 0; k <= 30; k++) { const u = k / 30, z = 1.05 + (q.z - 1.05) * u; P.push(V(q.x * smooth(u), yb + (YR - yb) * smooth(Math.max(0, (u - 0.45) / 0.55)), z)); } put(tube(P, 0.45, metal), 'Bras du jacket', 'shank:jacket'); put(ball(P[30], 0.45, metal), 'Bras du jacket', 'shank:jacket'); }
    put(new THREE.Mesh(new THREE.CylinderGeometry(2.1, 1.5, 1.1, 36).translate(0, yb - 0.42 - 0.55, 0), metal), 'Poussette', 'shank:poussette', null);
  } else {
    const k = Math.min(n - 1, Math.round(num(C.post, 0, 0, 14))), p = at(s[k]).p;
    put(new THREE.Mesh(new THREE.CylinderGeometry(0.95, 0.95, 0.6, 32).translate(p.x, YR - 0.45, p.z), metal), 'Pastille de la tige', 'shank:attache'); put(rod(V(p.x, YR - 0.6, p.z), V(p.x, YR - 11.2, p.z), 0.4, metal), 'Tige de puce', 'shank:attache');
    if (C.hook !== false && n > 1) {                       // fil de maintien : passe derrière l'oreille et redescend
      const q = line[N], r = 2.2, x1 = L + e1, dir = at(x1).p.sub(at(x1 - 0.2).p).setY(0).normalize(), B = [q.clone()]; for (let j = 1; j <= 16; j++) { const a = j / 16 * Math.PI; B.push(q.clone().addScaledVector(dir, 1.6 * Math.sin(a)).setY(YR - r * (1 - Math.cos(a)))); }
      const back = Math.min(L * 0.6, 8); for (let j = 1; j <= 20; j++) B.push(at(x1 - back * j / 20).p.setY(YR - 2 * r - 0.5 * Math.sin(j / 20 * Math.PI)));   // il suit la courbe par derrière : invisible de face
      put(tube(B, 0.4, metal), 'Fil de maintien', 'shank:attache'); put(ball(B[B.length - 1], 0.55, metal), 'Bout du fil', 'shank:attache');
    }
  }
  setTarget(null); group.updateMatrixWorld(true);
  // ---------- 5. mesures ----------
  const all = boxOf(parts.filter(p => !String(p.tag).startsWith('shank:'))), pairs = []; for (let i = 1; i < n; i++) pairs.push(Math.max(0, at(s[i]).p.distanceTo(at(s[i - 1]).p) - items[i].e - items[i - 1].e));
  const castPieces = () => [...(jacket ? [['puce', 'Puce de devant']] : []), [main, jacket ? 'Jacket' : 'Contour']].map(([id, name]) => ({ id, name, parts: parts.filter(p => p.kind === 'metal' && owner.get(p.mesh) === id), cut: null, after: [] }));
  return { units: [], castPieces, info: { kind: jacket ? 'jacket' : 'grimpeur', n, gap: pairs.length ? Math.min(...pairs) : null, length: all.max.z - all.min.z, width: all.max.x - all.min.x, len: jacket ? dz : null, sizes: items.map(q => q.o.d), tiers: [] } };
}
