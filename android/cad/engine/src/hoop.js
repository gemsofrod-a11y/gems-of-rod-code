// Créoles (22/12/2026, demande de Sébastien : « créoles : huggie pavée, sertie devant, dormeuse, avec breloque », et pierres
// le long d'une courbe d'après Drakon « Gems by Curve ») : de vraies boucles portables, avec tige et fermoir.
// Vue de côté dans le plan XY : haut de la boucle = +Y, devant = +X (ce qu'on voit de face), largeur de la bande = Z.
// Angles en degrés, comptés depuis le haut vers l'avant : 0 haut, 90 devant, 180 bas, 270 derrière. Unités mm.
//  cfg.hoop : { type, shape, ratio, width, thick, taper, rows: [{ face, from, to, d, d2, count, gap, cut, gem, gem2, set, turn }] }
import * as THREE from 'three';
import { profilePt, rod, ball, tube, wall, smooth } from './geom.js';
import { cutById, gemGeometry, byAngle } from './cuts.js';
import { gemById } from './gems.js';
import { motifParts, placeMotif } from './motifs.js';

const V = (x, y, z = 0) => new THREE.Vector3(x, y, z), D2R = Math.PI / 180;
export const HOOP_TYPES = [['huggie', 'Charnière à clip'], ['infinie', 'Fil continu'], ['dormeuse', 'Dormeuse'], ['tige', 'Tige et poussette'], ['manchette', 'Manchette sans trou']];
export const HOOP_SHAPES = [['rond', 'Ronde'], ['ovale', 'Ovale'], ['goutte', 'Goutte'], ['carre', 'Carrée'], ['trombone', 'Trombone']];
export const HOOP_SETS = [['grains', 'Grains partagés'], ['griffes', 'Griffes partagées'], ['rail', 'Rail'], ['clos', 'Serti clos']];
export const HOOP_RATIO = { rond: 1, ovale: 1.35, goutte: 1.35, carre: 1.05, trombone: 1.8 };

export const num = (x, d, lo, hi) => Math.max(lo, Math.min(hi, Number.isFinite(+x) && x !== null && x !== '' ? +x : d));
const geos = new Map();
export const stoneOf = (cut, w) => { const k = cut + '|' + w.toFixed(3); if (!geos.has(k)) { if (geos.size > 400) geos.clear(); const g = gemGeometry(cutById(cut), w); g.userData.keep = true; geos.set(k, g); } return geos.get(k); };
/** Tailles proposées le long de la créole : ni perle (il lui faut une coupelle), ni briolette (elle pend). */
export const hoopCut = id => { const c = cutById(id || 'rond'); return c.style === 'pearl' || c.id === 'briolette' ? cutById('rond') : c; };

// ---------- Courbe ----------
const NS = 1440;
/** Courbe fermée de la créole (milieu de l'épaisseur), échantillonnée à pas constant : position, normale vers l'extérieur. */
function curveOf(shape, D, ratio, b) {
  const A = D / 2 + b, H = D * ratio / 2 + b, raw = [], M = 2880;
  for (let i = 0; i < M; i++) {
    const t = i / M * 2 * Math.PI, s = Math.sin(t), c = Math.cos(t), se = e => [A * Math.sign(s) * Math.abs(s) ** (2 / e), H * Math.sign(c) * Math.abs(c) ** (2 / e)];
    raw.push(shape === 'carre' ? se(3.6) : shape === 'trombone' ? se(3) : shape === 'goutte' ? [A * s * (1 - 0.42 * smooth((1 + c) / 2)), H * c] : [A * s, H * c]);
  }
  const L = [0]; for (let i = 0; i < M; i++) { const p = raw[i], q = raw[(i + 1) % M]; L.push(L[i] + Math.hypot(q[0] - p[0], q[1] - p[1])); }
  const len = L[M], P = [], N = []; let k = 0;
  for (let i = 0; i < NS; i++) { const l = i / NS * len; while (L[k + 1] < l) k++; const u = (l - L[k]) / (L[k + 1] - L[k] || 1), p = raw[k], q = raw[(k + 1) % M]; P.push(V(p[0] + (q[0] - p[0]) * u, p[1] + (q[1] - p[1]) * u)); }
  for (let i = 0; i < NS; i++) { const a = P[(i + NS - 6) % NS], c = P[(i + 6) % NS], T = c.clone().sub(a).normalize(); N.push(V(-T.y, T.x)); }
  const at = (list, s) => { const x = ((s % 1) + 1) % 1 * NS, i = Math.floor(x) % NS, u = x - Math.floor(x); return list[i].clone().lerp(list[(i + 1) % NS], u); };
  const pos = s => at(P, s), nor = s => at(N, s).normalize();
  // angle vu du centre → abscisse (la courbe est vue d'un seul tenant depuis le centre)
  const ang = P.map(p => { const a = Math.atan2(p.x, p.y); return a < -1e-9 ? a + 2 * Math.PI : Math.max(0, a); });
  const sAt = deg => {
    const turns = Math.floor(deg / 360), a = (deg - turns * 360) * D2R; let lo = 0, hi = NS - 1;
    while (hi - lo > 1) { const m = (lo + hi) >> 1; if (ang[m] <= a) lo = m; else hi = m; }
    const a1 = hi === NS - 1 && a > ang[hi] ? 2 * Math.PI : ang[hi], i0 = a > ang[NS - 1] ? NS - 1 : lo, a0 = ang[i0];
    return turns + (i0 + Math.max(0, Math.min(1, (a - a0) / ((a > ang[NS - 1] ? 2 * Math.PI : a1) - a0 || 1)))) / NS;
  };
  return { len, pos, nor, sAt, A, H };
}

// ---------- Rangs de pierres ----------
/** Pierres d'un rang réparties entre s0 et s1 sur la face (côté sg = +1 dehors, −1 dedans). */
export function layRow(K, R, s0, s1, sg, b) {
  const cut = hoopCut(R.cut), gap = num(R.gap, 0.12, 0.05, 6), d = num(R.d, 1.5, 0.8, 8), d2 = num(R.d2, d, 0.8, 8), turn = !!R.turn, clos = R.set === 'clos', e = clos ? 0.34 : 0;
  const u = stoneOf(cut.id, 1).userData, kL = u.L || 1, along = w => (turn ? w : w * kL) + 2 * e, across = w => (turn ? w * kL : w);
  // longueur vraie le long de la face
  const n = 240, cum = [0], face = s => K.pos(s).addScaledVector(K.nor(s), sg * b); let p = face(s0);
  for (let i = 1; i <= n; i++) { const q = face(s0 + (s1 - s0) * i / n); cum.push(cum[i - 1] + p.distanceTo(q)); p = q; }
  const total = cum[n], sOf = l => { let i = 1; while (i < n && cum[i] < l) i++; const v = (l - cum[i - 1]) / (cum[i] - cum[i - 1] || 1); return s0 + (s1 - s0) * (i - 1 + v) / n; };
  // dégradé : d au milieu du rang, d2 aux deux bouts (grade « bas » : d2 au départ, d à la fin)
  const sizeAt = t => { const k = R.grade === 'bout' ? smooth(t) : R.grade === 'debut' ? smooth(1 - t) : R.grade === 'bords' ? 1 - Math.sin(Math.PI * t) : Math.sin(Math.PI * t); return d2 + (d - d2) * k; };
  const pv = u.pav || 0, lift = Math.min(R.set === 'griffes' ? 0.26 : clos ? 0.2 : 0.02, pv > 0.05 ? pv * 0.6 : -0.03);   // dessous plat (cabochon) : posé dans le métal, jamais au-dessus
  const place = m => {
    if (m < 1) return null;
    const w = Array.from({ length: m }, (_, i) => sizeAt(m === 1 ? 0.5 : i / (m - 1))), sum = w.reduce((a, x) => a + along(x), 0);
    if (sum > total) return null;
    const g = R.loop ? (total - sum) / m : m > 1 ? (total - sum) / (m - 1) : 0; let l = R.loop ? g / 2 : m > 1 ? 0 : (total - sum) / 2;   // tour complet : écart égal aussi entre la dernière et la première
    const list = [];
    for (const x of w) { const s = sOf(l + along(x) / 2); list.push({ s, a: sOf(l), z: sOf(l + along(x)), w: x, len: along(x), wide: across(x) + 2 * e, N: K.nor(s).multiplyScalar(sg), P: face(s) }); l += along(x) + g; }
    // écart réel, corde à corde, au rondiste
    let min = Infinity; for (let i = R.loop && m > 2 ? 0 : 1; i < m; i++) { const a = list[(i + m - 1) % m], c = list[i], pa = a.P.clone().addScaledVector(a.N, lift * a.w), pc = c.P.clone().addScaledVector(c.N, lift * c.w); min = Math.min(min, pa.distanceTo(pc) - (a.len + c.len) / 2); }
    list.forEach((q, i) => { q.i = i; });
    return { list, min: m > 1 ? min : null };
  };
  // nombre le plus grand qui garde l'écart demandé, puis nombre voulu (jamais des pierres qui se touchent)
  const most = g => { let m = Math.min(160, Math.floor((total + g) / (Math.min(along(d), along(d2)) + g))); for (; m > 1; m--) { const r = place(m); if (r && r.min >= g - 1e-6) return m; } return place(1) ? 1 : 0; };
  const max = most(0.06), auto = most(Math.max(0.06, gap)), want = Math.round(num(R.count, 0, 0, 160)), m = want > 0 ? Math.min(want, max) : auto, r = place(m);
  return { R, cut, turn, sg, lift, e, d, d2, s0, s1, max, n: r ? r.list.length : 0, gap: r ? r.min : null, list: r ? r.list : [], wide: Math.max(across(d), across(d2)) + 2 * e };
}

/** Créole complète. `ctx` : { add, target(groupe|null), ST, metal, stones, chaton, stoneInfo, t }. */
export function buildHoop(cfg, mats, ctx) {
  const { add, ST, metal, stones, t } = ctx, H = cfg.hoop, D = num(cfg.innerD, 12, 7, 80);
  const type = HOOP_TYPES.some(x => x[0] === H.type) ? H.type : 'huggie', shape = HOOP_RATIO[H.shape] ? H.shape : 'rond', ratio = shape === 'rond' ? 1 : num(H.ratio, HOOP_RATIO[shape], 0.8, 2.4);
  const rows = (H.rows || []).slice(0, 4).map(r => ({ ...r })), W = num(H.width, 2.2, 1.2, 14) + t;
  // épaisseur : assez de métal sous les pierres (0,45 mm au fond), des deux côtés si deux rangs se font dos à dos
  const need = r => { const c = hoopCut(r.cut), w = Math.max(num(r.d, 1.5, 0.8, 8), num(r.d2, num(r.d, 1.5, 0.8, 8), 0.8, 8)), u = stoneOf(c.id, w).userData; return Math.max(0, (u.pav || 0) - (r.set === 'griffes' ? 0.26 : r.set === 'clos' ? 0.2 : 0.02) * w); };
  const nO = Math.max(0, ...rows.filter(r => r.face !== 'dedans').map(need)), nI = Math.max(0, ...rows.filter(r => r.face === 'dedans').map(need)), back = rows.some((r, i) => rows.some((q, j) => j > i && (r.face === 'dedans') !== (q.face === 'dedans') && Math.max(+r.from || 0, +q.from || 0) < Math.min(+r.to || 0, +q.to || 0)));
  const T = Math.max(num(H.thick, 1.7, 1, 6) + t, rows.length ? (back ? nO + nI : Math.max(nO, nI)) + 0.45 : 0), b = T / 2;
  const K = curveOf(shape, D, ratio, b), mm = x => x / K.len, wr = 0.45;
  // ouverture en haut : la place du lobe (fil ou tige)
  const cuff = type === 'manchette', gapMM = num(H.open, cuff ? 3.5 : Math.max(4.5, Math.min(11, D * 0.45)), cuff ? 2 : 3, D * 0.8), half = gapMM / 2;
  let sA = mm(half), sB = type === 'tige' ? K.sAt(290) : 1 - mm(half);
  const hinge = type === 'huggie' ? K.sAt(num(H.hinge, 212, 190, 250)) : type === 'dormeuse' ? sA : null, rk = Math.max(0.8, Math.min(1.1, b));
  // ---- rangs, coupés aux bouts et à la charnière ----
  const offOf = R => num(R.off, 0, -6, 6);              // rang décalé dans la largeur de la bande : plusieurs rangs côte à côte
  const laid = [], pad = mm(type === 'manchette' ? 2.4 : 0.9), hp = mm(rk + 0.5);
  for (const R of rows) {
    const sg = R.face === 'dedans' ? -1 : 1; let a = K.sAt(num(R.from, 30, 0, 360)), z = K.sAt(num(R.to, 190, 0, 360)); if (a > z) [a, z] = [z, a];
    a = Math.max(a, sA + pad + (type === 'dormeuse' ? hp : 0)); z = Math.min(z, sB - pad);
    if (type === 'huggie') { if ((a + z) / 2 <= hinge) z = Math.min(z, hinge - hp); else a = Math.max(a, hinge + hp); }
    laid.push(z - a > mm(0.8) ? layRow(K, R, a, z, sg, b) : { R, list: [], n: 0, max: 0, gap: null });
  }
  // un chaton posé sur la créole (« pierre devant ») interrompt le rang : jamais deux pierres au même endroit
  for (const c of cfg.sides || []) {
    const s = K.sAt((((+c.th || 0) / D2R) % 360 + 360) % 360), h = num(c.d, 3.5, 1, 20) * Math.max(1, cutById(c.cut || 'rond').ratio) / 2 + 0.25;
    for (const r of laid) if (r.sg === 1) { r.list = r.list.filter(q => (q.a > s ? q.a - s : s > q.z ? s - q.z : 0) * K.len > h); r.n = r.list.length; }
  }
  const runs = L => L.reduce((o, q) => { const r = o[o.length - 1]; if (r && q.i === r[r.length - 1].i + 1) r.push(q); else o.push([q]); return o; }, []);
  // ---- section : largeur portée par les pierres (dégradé suivi), dessus aplani là où elles sont posées ----
  const taper = num(H.taper, 1, 0.35, 1), marks = laid.flatMap(r => runs(r.list).map(L => L.map(q => ({ s: q.s, h0: (q.s - q.a) * K.len, h1: (q.z - q.s) * K.len, a: Math.abs(offOf(r.R)) + q.wide / 2 + (r.R.set === 'rail' ? 0.5 : r.e ? 0.06 : 0.3) }))));
  const sect = s => {
    const u = Math.min(1, Math.max(0, (s - sA) / (sB - sA))), a0 = W / 2 * (taper + (1 - taper) * Math.sin(Math.PI * Math.min(1, u * 1.15)) ** 0.8); let a = a0, flat = 0;
    for (const L of marks) {                            // largeur suivie d'une pierre à l'autre (jamais en vagues), puis fondue dans le corps aux deux bouts
      const p = L[0], q = L[L.length - 1]; let w, d = 0;
      if (s <= p.s) { w = p.a; d = (p.s - s) * K.len - p.h0; } else if (s >= q.s) { w = q.a; d = (s - q.s) * K.len - q.h1; }
      else { let i = 1; while (L[i].s < s) i++; const m = L[i - 1], n = L[i]; w = m.a + (n.a - m.a) * (s - m.s) / (n.s - m.s); }
      const k = smooth(1 - Math.max(0, d - 0.15) / 1.6); a = Math.max(a, a0 + Math.max(0, w - a0) * k); flat = Math.max(flat, k);
    }
    return { a, flat };
  };
  const round = (s, e0, e1) => { const tip = cuff ? 2 : 1.1, x = Math.min(e0 ? (s - e0[0]) * K.len / tip : 1, e1 ? (e1[0] - s) * K.len / tip : 1); return x >= 1 ? 1 : Math.max(0.42, Math.sqrt(Math.max(0, 1 - (1 - Math.max(0, x)) ** 2))); };
  const profile = cfg.profile || 'confort';
  const loftArc = (s0, s1, r0, r1) => {                  // bande de s0 à s1 ; r0, r1 : bout arrondi
    const n = Math.max(60, Math.round((s1 - s0) * K.len / 0.14)), M = 36, pos = [], idx = [];
    for (let i = 0; i <= n; i++) {
      const s = s0 + (s1 - s0) * i / n, C = K.pos(s), N = K.nor(s), { a, flat } = sect(s), k = round(s, r0 && [s0], r1 && [s1]);
      for (let j = 0; j < M; j++) { const [u, v] = profilePt(profile, j / M * 2 * Math.PI, a * k, b * k), [u2, v2] = flat ? profilePt('plat', j / M * 2 * Math.PI, a * k, b * k) : [u, v], x = u + (u2 - u) * flat, y = v + (v2 - v) * flat; pos.push(C.x + N.x * y, C.y + N.y * y, x); }
    }
    for (let i = 0; i < n; i++) for (let j = 0; j < M; j++) { const p = i * M + j, q = p + M, q2 = (i + 1) * M + (j + 1) % M, p2 = i * M + (j + 1) % M; idx.push(p, q, q2, p, q2, p2); }
    for (const [row, flip] of [[0, true], [n, false]]) { const c = K.pos(row ? s1 : s0), k = pos.length / 3; pos.push(c.x, c.y, c.z); for (let j = 0; j < M; j++) { const x = row * M + j, y = row * M + (j + 1) % M; flip ? idx.push(k, x, y) : idx.push(k, y, x); } }
    const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3)); g.setIndex(idx); g.computeVertexNormals(); return new THREE.Mesh(g, metal);
  };
  const piece = new Map(), put = (obj, name, tag, pc, stage = ST.shank) => { add(obj, stage, 'metal', name, tag); obj.traverse(o => { if (o.isMesh) piece.set(o, pc); }); return obj; };
  // ---- corps ----
  const cutS = mm(rk + 0.1), main = type === 'dormeuse' ? 'corps' : type === 'huggie' ? 'avant' : 'corps';
  if (type === 'huggie') { put(loftArc(sA, hinge - cutS, true, false), 'Bras avant', 'shank:1', 'avant'); put(loftArc(hinge + cutS, sB, false, true), 'Bras arrière', 'shank:2', 'arriere'); }
  else put(loftArc(type === 'dormeuse' ? sA + cutS : sA, sB, type !== 'dormeuse', true), 'Corps', 'shank:1', main);
  // ---- charnière : trois charnons sur un axe, jeu de 0,08 mm ----
  if (hinge !== null) {
    const C = K.pos(hinge), hw = Math.max(sect(hinge + cutS * (type === 'dormeuse' ? 1 : -1)).a, type === 'dormeuse' ? 1.6 : 1.1), seg = (2 * hw - 0.16) / 3, dir = K.pos(hinge + cutS + mm(0.45)).sub(C), dirB = K.pos(hinge - cutS - mm(0.45)).sub(C), bore = 0.36;
    const knuckle = zc => { const g = new THREE.LatheGeometry([[bore, -seg / 2], [rk, -seg / 2], [rk, seg / 2], [bore, seg / 2], [bore, -seg / 2]].map(p => new THREE.Vector2(...p)), 40).rotateX(Math.PI / 2); const m = new THREE.Mesh(g, metal); m.position.copy(C).setZ(zc); return m; };
    const tab = (zc, v, w = seg) => { const L = v.length(), g = new THREE.BoxGeometry(w * 0.98, Math.max(0.7, Math.min(rk * 1.1, T * 0.8)), L - bore - 0.12), m = new THREE.Mesh(g, metal); const x = v.clone().normalize(); m.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(V(0, 0, 1), V(0, 0, 1).cross(x).negate(), x.clone())); m.position.copy(C).addScaledVector(x, bore + 0.12 + (L - bore - 0.12) / 2).setZ(zc); return m; };
    const side = seg + 0.08, outV = type === 'dormeuse' ? dir : dirB, midV = type === 'dormeuse' ? dirB : dir, outP = main, midP = type === 'dormeuse' ? 'anse' : 'arriere';
    for (const zc of [-side, side]) { put(knuckle(zc), 'Charnon', 'shank:charniere', outP); put(tab(zc, outV), 'Charnon', 'shank:charniere', outP); }
    put(knuckle(0), 'Charnon central', 'shank:charniere', midP); if (type !== 'dormeuse') put(tab(0, midV), 'Charnon central', 'shank:charniere', midP);
    put(new THREE.Mesh(new THREE.CylinderGeometry(bore + 0.01, bore + 0.01, 2 * hw - 0.02, 24).rotateX(Math.PI / 2).translate(C.x, C.y, 0), metal), 'Axe de charnière', 'shank:charniere', null);
  }
  // ---- fil ou tige ----
  let clear = null;
  if (cuff) { /* ni tige ni fil : la bande serre le cartilage, bouts arrondis */ }
  else if (type === 'tige') {
    const p = K.pos(sA + mm(0.7)), q = V(p.x - Math.max(10.5, p.x + 3), p.y);
    put(rod(p, q, wr, metal), 'Tige', 'shank:tige', main);
    put(new THREE.Mesh(new THREE.TorusGeometry(wr, 0.09, 8, 24).rotateY(Math.PI / 2).translate(q.x + 1.6, q.y, 0), metal), 'Cran de la tige', 'shank:tige', main);
  } else {
    const s1 = 1 + (type === 'dormeuse' ? hinge : sA + mm(0.7)), s0 = sB - mm(0.75), pts = Array.from({ length: 41 }, (_, i) => K.pos(s0 + (s1 - s0) * i / 40));
    if (type === 'dormeuse') { const c = K.pos(hinge), v = pts[39].clone().sub(c).normalize(); pts[40] = c.addScaledVector(v, 0.6); if (pts[39].distanceTo(pts[40]) < 0.05) pts.splice(39, 1); }
    put(tube(pts, wr, metal), type === 'dormeuse' ? 'Anse' : 'Fil', 'shank:tige', type === 'dormeuse' ? 'anse' : main);
    clear = tube(Array.from({ length: 12 }, (_, i) => K.pos(s0 - mm(0.12) + mm(1.4) * i / 11)), wr + 0.08, metal).geometry;   // logement du fil dans le bout arrière (jeu 0,08 mm)
  }
  // ---- pierres et sertis ----
  const up = V(0, 1, 0);
  laid.forEach((r, ri) => {
    const R = r.R, G1 = gemById(R.gem || 'diamant'), G2 = R.gem2 ? gemById(R.gem2) : null, tag = `hoopset:${ri + 1}`, pc = q => type !== 'huggie' ? main : q.s < hinge ? 'avant' : 'arriere';
    const basis = q => { const x = V(0, 0, 1), y = q.N.clone(), z = x.clone().cross(y); const m = new THREE.Matrix4().makeBasis(x, y, z); const Q = new THREE.Quaternion().setFromRotationMatrix(m); return r.turn ? Q.multiply(new THREE.Quaternion().setFromAxisAngle(up, Math.PI / 2)) : Q; };
    r.list.forEach((q, i) => {
      const gem = G2 && i % 2 ? G2 : G1, geo = stoneOf(r.cut.id, q.w), st = mats.stone(geo, gem, q.w), Q = basis(q), c = q.P.clone().addScaledVector(q.N, r.lift * q.w).setZ(offOf(R));
      st.position.copy(c); st.quaternion.copy(Q); add(st, ST.shank, 'gem', 'Pierre de la créole', `hoopstone:${ri + 1}:${i + 1}`); stones.push(q.w);
      if (r.e) {
        const u = geo.userData, out = byAngle(u.poly, 64).map(p => V(p[0] * q.w / 2, 0, p[1] * (u.L || q.w) / 2)), m = wall(out, 0.34, -(r.lift * q.w + 0.4), Math.max(0.12, (u.crown || 0.3) * 0.35), metal, 0, 1, 0.3);
        m.position.copy(c); m.quaternion.copy(Q); put(m, 'Serti clos', tag, pc(q));
      }
    });
    if (r.R.set === 'rail') for (const L of runs(r.list)) {   // deux parois continues qui mordent sur le rondiste
      const a = L[0].a - mm(0.35), z = L[L.length - 1].z + mm(0.35), n = Math.max(40, Math.round((z - a) * K.len / 0.2));
      const wide = s => { let i = 1; while (i < L.length - 1 && L[i].s < s) i++; const p = L[Math.max(0, i - 1)], q = L[Math.min(L.length - 1, i)], k = q === p ? 0 : Math.max(0, Math.min(1, (s - p.s) / (q.s - p.s))); return p.wide + (q.wide - p.wide) * k; };
      for (const sd of [-1, 1]) {
        const pos = [], idx = [], S4 = [[-0.04, -0.35], [0.42, -0.35], [0.42, 0.1], [0.32, 0.2], [0.04, 0.2], [-0.04, 0.1]], M = S4.length;
        for (let i = 0; i <= n; i++) { const s = a + (z - a) * i / n, C = K.pos(s), N = K.nor(s), w = wide(s) / 2; for (const [x, y] of S4) { const h = r.sg * (b + y); pos.push(C.x + N.x * h, C.y + N.y * h, sd * (w + x) + offOf(r.R)); } }
        const f = sd * r.sg > 0;
        for (let i = 0; i < n; i++) for (let j = 0; j < M; j++) { const p = i * M + j, p2 = i * M + (j + 1) % M, q = p + M, q2 = p2 + M; f ? idx.push(p, q, q2, p, q2, p2) : idx.push(p, q2, q, p, p2, q2); }
        for (let j = 1; j < M - 1; j++) { const e0 = n * M; f ? idx.push(0, j, j + 1, e0, e0 + j + 1, e0 + j) : idx.push(0, j + 1, j, e0, e0 + j, e0 + j + 1); }
        let g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3)); g.setIndex(idx); g = g.toNonIndexed(); g.computeVertexNormals();
        put(new THREE.Mesh(g, metal), 'Rail', tag, pc(L[0]));
      }
    }
    if (!r.e && r.R.set !== 'rail') for (const L of runs(r.list)) {   // grains ou griffes partagés entre deux pierres, et aux deux bouts
      const E = L[L.length - 1], spots = [{ s: L[0].a - mm(0.06), q: L[0] }, ...L.slice(1).map((q, i) => ({ s: (L[i].z + q.a) / 2, q: L[i].w < q.w ? L[i] : q })), { s: E.z + mm(0.06), q: E }];
      for (const { s, q } of spots) {
        const N = K.nor(s).multiplyScalar(r.sg), P = K.pos(s).addScaledVector(N, b), z = q.wide / 2 * (r.cut.id === 'rond' ? 0.72 : 0.8), claw = r.R.set === 'griffes', rr = Math.max(0.13, Math.min(claw ? 0.32 : 0.28, (claw ? 0.1 : 0.115) * q.w));
        for (const sd of [-1, 1]) {
          const p = P.clone().setZ(sd * z + offOf(r.R));
          put(claw ? rod(p.clone().addScaledVector(N, -0.3), p.clone().addScaledVector(N, r.lift * q.w + 0.1 * q.w), Math.max(0.17, rr), metal) : ball(p.addScaledVector(N, 0.02 * q.w + rr * 0.35), rr, metal), claw ? 'Griffe partagée' : 'Grain', tag, pc({ s }));
        }
      }
    }
  });
  // ---- corps vu par les motifs, chatons et gravures : repère au point du dessus, jamais dans l'ouverture ----
  const s2 = th => { const s = K.sAt(((th / D2R) % 360 + 360) % 360); return s < sA + mm(1) || s > sB - mm(1) ? (Math.abs(s - sA) % 1 < Math.abs(sB - s) % 1 || s < sA ? sA + mm(1) : sB - mm(1)) : s; };
  const f = th => { const s = s2(th), q = K.pos(s).addScaledVector(K.nor(s), b), { a } = sect(s); return { a, b, r: Math.hypot(q.x, q.y) - b, z: 0, dx: 0, dy: 0 }; };
  f.at = th => {
    const s = s2(th), n = K.nor(s), top = K.pos(s).addScaledVector(n, b), h = mm(0.8), n1 = K.nor(s - h), n2 = K.nor(s + h), turn = Math.acos(Math.min(1, n1.dot(n2))), R = Math.max(3, Math.min(400, 1.6 / Math.max(1e-4, turn) + b));
    return { n, top, R, phi: Math.atan2(n.x, n.y), c: top.clone().addScaledVector(n, -R) };
  };
  const names = { avant: 'Partie avant', arriere: 'Partie arrière', corps: 'Corps', anse: 'Anse', breloque: 'Breloque' };
  /** Pièces à couler séparément (charnière démontée, breloque à part) : [{ id, name, parts, cut }] ; l'axe de charnière est un fil. */
  const castPieces = parts => {
    const by = {}, c = V(0, 0, 0);
    for (const p of parts) {
      if (p.kind !== 'metal') continue;
      let id = piece.get(p.mesh); if (id === null) continue;
      if (id === undefined) { const o = new THREE.Box3().setFromObject(p.mesh).getCenter(c), s = K.sAt((Math.atan2(o.x, o.y) / D2R + 360) % 360); id = type === 'huggie' && s > hinge ? 'arriere' : main; }
      (by[id] = by[id] || []).push(p);
    }
    const rear = type === 'huggie' ? 'arriere' : 'corps';
    return Object.keys(by).map(id => ({ id, name: names[id], parts: by[id].filter(p => !(id === 'corps' && type === 'infinie' && p.tag === 'shank:tige')), after: id === 'corps' && type === 'infinie' ? by[id].filter(p => p.tag === 'shank:tige') : [], cut: id === rear ? clear : null }));
  };
  const info = { type, rows: laid.map(r => ({ n: r.n, max: r.max, gap: r.gap })), width: 2 * K.A + 2 * b, height: 2 * K.H + 2 * b, thick: T, band: Math.max(W, ...marks.flat().map(m => 2 * m.a)), hinge: hinge !== null };
  return { f, K, b, T, sect, piece, info, castPieces, put, sA, sB, mm, bottom: K.sAt(180) };
}

/** Breloque enfilée sur la créole : anneau qui entoure la bande, puis pierre sertie, perle ou motif, face vers l'avant (+X). */
export function hoopCharm(cfg, mats, ctx, H) {
  const { add, ST, metal, stones, chaton, stoneInfo, group, setTarget } = ctx, C = cfg.charm, s = H.bottom, { a } = H.sect(s), wr = 0.4, inn = H.K.pos(s).addScaledVector(H.K.nor(s), -H.b), Rr = Math.max(1.5, a + 0.35 + wr, (Math.hypot(a, 2 * H.b + wr)) * 0.5 + 0.75);
  // l'anneau contourne la bande (demi-largeur a, épaisseur 2b) : ovale si la bande est large
  const Ry = Math.max(Rr * 0.8, H.b + wr + 0.6), cy = inn.y + wr - 0.03 - Ry, g = new THREE.Group(); group.add(g); setTarget(g);
  const pts = Array.from({ length: 48 }, (_, i) => { const x = i / 48 * 2 * Math.PI, se = v => Math.sign(v) * Math.abs(v) ** 0.75; return V(inn.x, cy + Ry * se(Math.cos(x)), Rr * se(Math.sin(x))); });
  const put = (o, name) => { add(o, ST.motif, 'metal', name, 'charm'); return o; }, mine = [];
  put(tube(pts, wr, metal, true), 'Anneau de la breloque');
  const y0 = cy - Ry, drop = 0.9, d = num(C.d, 4, 2, 14), type = C.type || 'pierre', before = ctx.parts.length;
  if (type === 'perle') {
    const geo = stoneOf('perle', d), st = mats.stone(geo, gemById(/^perle/.test(C.gem || '') ? C.gem : 'perle-akoya'), d), yc = y0 - drop - d / 2; st.position.set(inn.x, yc, 0); add(st, ST.motif, 'gem', 'Perle de la breloque', 'charmstone'); stones.push(d);
    const cap = new THREE.Mesh(new THREE.SphereGeometry(d / 2 + 0.22, 32, 10, 0, 2 * Math.PI, 0, 0.7), metal), pos = []; const R1 = d / 2 + 0.25, R0 = d / 2 - 0.12, prof = []; for (let i = 0; i <= 10; i++) prof.push(new THREE.Vector2(Math.max(1e-4, R1 * Math.sin(i / 10 * 0.75)), R1 * Math.cos(i / 10 * 0.75))); for (let i = 10; i >= 0; i--) prof.push(new THREE.Vector2(Math.max(1e-4, R0 * Math.sin(i / 10 * 0.75)), R0 * Math.cos(i / 10 * 0.75)));
    cap.geometry.dispose(); prof.push(prof[0].clone()); cap.geometry = new THREE.LatheGeometry(prof.reverse(), 40); cap.position.set(inn.x, yc, 0); put(cap, 'Calotte de la perle'); put(rod(V(inn.x, y0, 0), V(inn.x, yc + d / 2 + 0.05, 0), 0.42, metal), 'Attache de la breloque');
  } else {
    const h = new THREE.Group(); g.add(h); setTarget(h); let top;
    if (type === 'motif') { for (const p of placeMotif(motifParts({ type: C.motif || 'etoile', size: d * 1.8 }, mats), { size: d * 1.8 }, { R: 1e4, phi: 0, dx: 0, dy: -1e4, z0: 0 })) { add(p.obj, ST.motif, p.kind, 'Breloque', p.kind === 'gem' ? 'charmstone' : 'charm'); if (p.stone) stones.push(p.stone); } }
    else {
      const cut = hoopCut(C.cut), S = stoneInfo(cut.id, d), girdleY = S.pav + 0.35, outline = byAngle(S.poly, 64).map(p => V(p[0] * S.w / 2, 0, p[1] * S.L / 2));
      stones.push(...chaton({ id: 'charm', stage: ST.motif, label: 'Breloque', S, gem: C.gem || cfg.gem || 'diamant', setting: ['clos', 'clos-ras', 'griffes', 'griffes-v', 'demi-clos'].includes(C.setting) ? C.setting : 'clos', prongs: 4, girdleY, lowY: -0.2, lowR: Math.min(S.w, S.L) * 0.24, railY: girdleY - 0.45 * S.pav, outline, t: 0, H: {}, top: 0, e: Math.max(0.4, 0.06 * S.w) }, mats, add));
    }
    // face vers l'avant : +Y de la pièce → +X, haut (−Z) → +Y
    h.quaternion.setFromRotationMatrix(new THREE.Matrix4().makeBasis(V(0, 0, -1), V(1, 0, 0), V(0, -1, 0))); h.updateMatrixWorld(true);
    const bx = new THREE.Box3(); ctx.parts.slice(before).forEach(p => bx.expandByObject(p.mesh)); const mid = bx.getCenter(V(0, 0, 0)); h.position.set(inn.x - mid.x, y0 - drop - bx.max.y, type === 'motif' ? -mid.z : 0); h.updateMatrixWorld(true);
    // attache soudée au métal de la pièce le plus haut dans l'axe
    // toujours derrière le rondiste : l'attache descend à la verticale sur le rail ou le mur, sans jamais traverser la pierre
    let best = null, back = Infinity; const v = V(0, 0, 0), gem = ctx.parts.slice(before).find(p => p.kind === 'gem' && type !== 'motif'); if (gem) { gem.mesh.updateWorldMatrix(true, false); back = gem.mesh.getWorldPosition(v).x - 0.75; } for (const p of ctx.parts.slice(before)) if (p.kind === 'metal') { p.mesh.updateWorldMatrix(true, false); const A = p.mesh.geometry.attributes.position; for (let i = 0; i < A.count; i++) { v.fromBufferAttribute(A, i).applyMatrix4(p.mesh.matrixWorld); const k = v.y - Math.abs(v.z) * 1.2 - 4 * Math.max(0, v.x - back); if (!best || k > best.k) best = { k, v: v.clone() }; } }
    if (best) { h.position.x += inn.x - best.v.x; h.updateMatrixWorld(true); best.v.x = inn.x; }
    setTarget(g); if (best) put(rod(V(inn.x, y0, 0), best.v.clone().add(V(0, -0.12, 0)), 0.42, metal), 'Attache de la breloque');
  }
  setTarget(null); ctx.parts.slice(before - 1).forEach(p => { if (p.kind === 'metal') H.piece.set(p.mesh, 'breloque'); });
}
