// Boucles pendantes (22/12/2026, demande de Sébastien : « pierre qui pend, chandelier à étages, articulée », « tout libre »).
// Une boucle est une suite d'étages accrochés l'un sous l'autre : pierre sertie (vrai chaton de la bague), perle, bille, motif,
// cadre ajouré (avec une pierre qui balance dedans), barrette ou lustre qui portent plusieurs pendants. Tout est articulé :
// œillet soudé, anneau de jonction ou chaîne, œillet. Repère du pendentif : face vers +Y, haut vers −Z. Unités mm.
//  cfg.drop : { back, hook, wire, tiers: [{ type, d, cut, gem, setting, halo, haloGem, motif, shape, inner, n, w, node, link, len, pattern, step }] }
import * as THREE from 'three';
import { rod, ball, tube } from './geom.js';
import { cutById, gemGeometry } from './cuts.js';
import { gemById } from './gems.js';
import { headGroup } from './ring.js';
import { motifParts, placeMotif } from './motifs.js';
import { hoopCut } from './hoop.js';

const V = (x, y, z) => new THREE.Vector3(x, y, z);
export const DROP_BACKS = [['puce', 'Tige et poussette'], ['crochet', 'Crochet'], ['dormeuse', 'Dormeuse'], ['traversante', 'Chaîne traversante']];
export const DROP_TYPES = [['pierre', 'Pierre sertie'], ['perle', 'Perle'], ['bille', 'Bille'], ['motif', 'Motif'], ['cadre', 'Cadre ajouré'], ['barrette', 'Barrette'], ['lustre', 'Lustre']];
export const DROP_SHAPES = [['cercle', 'Cercle', 1], ['ovale', 'Ovale', 0.74], ['goutte', 'Goutte', 0.72], ['losange', 'Losange', 0.78], ['marquise', 'Marquise', 0.52]];
export const DROP_LINKS = [['anneau', 'Anneau'], ['chaine', 'Chaîne'], ['tige', 'Tige articulée']];
export const DROP_SETS = ['griffes', 'griffes-v', 'clos', 'clos-ras', 'demi-clos'];
export const isSupport = t => t === 'barrette' || t === 'lustre';

const num = (x, d, lo, hi) => Math.max(lo, Math.min(hi, Number.isFinite(+x) && x !== null && x !== '' ? +x : d));
const LR = 0.75, LW = 0.3, JR = 0.85, JW = 0.27, KISS = 0.03;              // œillet, anneau de jonction (rayon, fil), appui l'un sur l'autre
const LK = { h: 1.05, w: 0.62, r: 0.25 }, PITCH = 2 * LK.h - 2 * LK.r + KISS;   // maillon de chaîne
const keep = new Map(), geo = (k, f) => { if (!keep.has(k)) { const g = f(); g.userData.keep = true; keep.set(k, g); } return keep.get(k); };

/** Contour d'un cadre : hauteur 1, haut en z = −0,5 ; n points. */
function outline(shape, n = 96) {
  const P = [], k = (DROP_SHAPES.find(s => s[0] === shape) || DROP_SHAPES[0])[2] / 2;
  for (let i = 0; i < n; i++) {
    const t = i / n * 2 * Math.PI, s = Math.sin(t), c = Math.cos(t);
    if (shape === 'goutte') P.push([k * s * (1 - 0.55 * ((1 + c) / 2) ** 1.4) * 1.08, -c / 2]);
    else if (shape === 'losange') { const e = 1.25; P.push([k * Math.sign(s) * Math.abs(s) ** (2 / e), -Math.sign(c) * Math.abs(c) ** (2 / e) / 2]); }
    else if (shape === 'marquise') P.push([k * Math.sign(s) * Math.abs(s) ** 1.35, -c / 2]);
    else P.push([k * s, -c / 2]);
  }
  return P;
}
const inside = (P, x, z) => { let c = false; for (let i = 0, j = P.length - 1; i < P.length; j = i++) if ((P[i][1] > z) !== (P[j][1] > z) && x < (P[j][0] - P[i][0]) * (z - P[i][1]) / (P[j][1] - P[i][1]) + P[i][0]) c = !c; return c; };

export function buildDrop(cfg, mats, ctx) {
  const { ST, metal, stones, group, parts, setTarget } = ctx, D = cfg.drop, stage = ST.shank;
  const tiers = (D.tiers || []).filter(t => t && t.type).slice(0, 8), back = D.back || 'puce', wr = num(D.wire, 0.9, 0.7, 1.2) / 2;
  const owner = new Map(), units = [], info = [];
  const put = (o, name, tag, piece, kind = 'metal') => { o.traverse(m => { if (m.isMesh) owner.set(m, piece); }); ctx.add(o, stage, kind, name, tag); return o; };
  const newGroup = () => { const h = new THREE.Group(); group.add(h); setTarget(h); return h; };
  const torus = (R, w, axis) => geo(`t|${R}|${w}|${axis}`, () => { const g = new THREE.TorusGeometry(R, w, 14, 40); return axis === 'y' ? g.rotateX(Math.PI / 2) : g.rotateY(Math.PI / 2); });
  const ringAt = (R, w, axis, p) => { const m = new THREE.Mesh(torus(R, w, axis), metal); m.position.copy(p); return m; };
  const boxOf = (ps, f = () => true) => { const b = new THREE.Box3(); ps.filter(f).forEach(p => { p.mesh.updateWorldMatrix(true, false); b.expandByObject(p.mesh); }); return b; };

  /** Point du métal le plus haut (sg = −1) ou le plus bas (+1) dans l'axe, derrière le rondiste : l'œillet s'y soude sans toucher la pierre. */
  function anchor(ps, sg, girdle) {
    let best = null, ext = -Infinity; const v = V(0, 0, 0), yMax = Math.max(girdle - 0.75, boxOf(ps, p => p.kind === 'metal').min.y + 0.12);   // cabochon : fond plat tout près du rail bas
    for (const p of ps) {
      p.mesh.updateWorldMatrix(true, false); const A = p.mesh.geometry.attributes.position;
      for (let i = 0; i < A.count; i++) {
        v.fromBufferAttribute(A, i).applyMatrix4(p.mesh.matrixWorld); const z = sg * v.z;
        if (Math.abs(v.x) < 1.2) ext = Math.max(ext, z); if (p.kind !== 'metal') continue;
        const k = z - 4 * Math.abs(v.x) - 12 * Math.max(0, v.y - yMax); if (!best || k > best.k) best = { k, v: v.clone() };
      }
    }
    if (ext === -Infinity) {                         // motif aux longues arêtes droites (hexagone, triangle, barre) : aucun sommet au milieu, on suit les arêtes
      best = null; const a = V(0, 0, 0), b = V(0, 0, 0);
      for (const p of ps) if (p.kind === 'metal') {
        const G = p.mesh.geometry, A = G.attributes.position, n = G.index ? G.index.count : A.count, at = (i, o) => o.fromBufferAttribute(A, G.index ? G.index.getX(i) : i).applyMatrix4(p.mesh.matrixWorld);
        for (let i = 0; i < n; i++) { at(i, a); at(i % 3 === 2 ? i - 2 : i + 1, b); for (let u = 0; u < 1; u += 1 / 24) {
          v.lerpVectors(a, b, u); const z = sg * v.z; if (Math.abs(v.x) < 1.2) ext = Math.max(ext, z);
          const k = z - 4 * Math.abs(v.x) - 12 * Math.max(0, v.y - yMax); if (!best || k > best.k) best = { k, v: v.clone() };
        } }
      }
      if (ext === -Infinity) ext = sg * best.v.z;
    }
    return { v: best.v, ext };
  }
  function loop(h, ps, sg, girdle, tag, id) {
    const { v, ext } = anchor(ps, sg, girdle), c = V(v.x, v.y, sg * (ext + LR + LW + 0.05)); setTarget(h);
    put(ringAt(LR, LW, 'y', c), sg < 0 ? 'Œillet du haut' : 'Œillet du bas', `loop:${tag}`, id);
    put(rod(V(v.x, v.y, v.z - sg * 0.12), V(v.x, v.y, c.z - sg * LR), 0.36, metal), 'Attache de l’œillet', `loop:${tag}`, id);
    return c;
  }
  // ---------- Une pièce, au repos à l'origine ; rend ses œillets et son encombrement ----------
  function stoneIn(o, tag, id, label) {
    const cut = hoopCut(o.cut), g = headGroup({ id: tag, label, cut: cut.id, w: num(o.d, 5, 1.5, 25), gem: o.gem || 'diamant', setting: DROP_SETS.includes(o.setting) ? o.setting : 'griffes', prongs: o.prongs || 4, halo: Math.round(num(o.halo, 0, 0, 2)), haloGem: o.haloGem }, mats);
    for (const c of [...g.group.children]) { let u = null; c.traverse(m => { if (!u && m.isMesh) u = m.userData; }); if (u) put(c, u.name, u.tag, id, u.kind); }
    stones.push(...g.stones); return g;
  }
  function make(t, i, j, top, bottom) {
    const tag = `d${i}c${j}`, id = `e${i}c${j}`, h = newGroup(), from = parts.length, name = i ? `Étage ${i + 1}` : 'Tête', d = num(t.d, 5, 1.5, 40); let girdle = 1e3, post = null, w0 = null;
    if (t.type === 'pierre') { const g = stoneIn(t, tag, id, name); girdle = g.girdleY; post = { x: 0, z: 0, y: g.lowY, r: Math.max(1, g.lowR + 0.45) }; }
    else if (t.type === 'perle' || t.type === 'bille') {
      const R = Math.min(d, 20) / 2;
      if (t.type === 'bille') put(ball(V(0, 0, 0), R, metal), 'Bille', `boule:${tag}`, id);
      else {
        const m = mats.stone(gemGeometry(cutById('perle'), 2 * R), gemById(/^perle/.test(t.gem || '') ? t.gem : 'perle-akoya'), 2 * R); put(m, 'Perle', `perle:${tag}`, id, 'gem'); stones.push(2 * R);
        for (const sg of [top ? -1 : 0, bottom ? 1 : 0]) if (sg) {     // calotte ouvragée aux deux bouts percés
          const pr = [], a1 = Math.min(0.75, 1.9 / R); for (let k = 0; k <= 10; k++) pr.push(new THREE.Vector2(Math.max(1e-4, (R + 0.28) * Math.sin(k / 10 * a1)), (R + 0.28) * Math.cos(k / 10 * a1))); for (let k = 10; k >= 0; k--) pr.push(new THREE.Vector2(Math.max(1e-4, (R - 0.05) * Math.sin(k / 10 * a1)), (R - 0.05) * Math.cos(k / 10 * a1))); pr.push(pr[0].clone());
          put(new THREE.Mesh(new THREE.LatheGeometry(pr.reverse(), 36).rotateX(sg * Math.PI / 2), metal), 'Calotte de la perle', `cap:${tag}`, id);
        }
        put(rod(V(0, 0, top ? -R - 0.15 : -0.3), V(0, 0, bottom ? R + 0.15 : 0.3), 0.36, metal), 'Clou de la perle', `cap:${tag}`, id);
      }
      post = { x: 0, z: 0, y: -R - 0.1, r: Math.min(1.3, Math.max(0.8, R * 0.5)), core: true };
    } else if (t.type === 'cadre') {
      const S = outline(t.shape), fw = num(t.w, 0.55, 0.45, 1.5); let H = Math.max(5, d), inner = null;
      if (num(t.inner, 0, 0, 20) > 0) {                               // pierre qui balance dans le cadre : le cadre s'agrandit s'il le faut
        const g = newGroup(), a = parts.length, iid = id + 'i', q = stoneIn({ cut: t.cut, gem: t.gem, setting: t.setting, d: Math.max(2, t.inner), halo: 0 }, tag + 'i', iid, 'Pierre du cadre'), c = loop(g, parts.slice(a), -1, q.girdleY, tag + 'i', iid), b = boxOf(parts.slice(a));
        const fit = () => { const P = S.map(p => [p[0] * (H - 2 * fw - 1.2), p[1] * (H - 2 * fw - 1.2)]), z0 = zc(H) - c.z, hx = Math.max(b.max.x, -b.min.x), zs = [c.z + LR, b.min.z * 0.4 + b.max.z * 0.6, b.max.z]; return [[0.9, zs[0]], [hx, zs[1]], [hx * 0.62, zs[2]]].every(([x, z]) => inside(P, x, z + z0) && inside(P, -x, z + z0)); };
        const RR = Math.max(JR, fw + LW + JW + 0.15), zc = Hh => -Hh / 2 - fw - JW + KISS + 2 * RR - JW - LW + KISS + LR;   // fil du cadre → anneau → œillet
        while (!fit() && H < 60) H += 0.5;
        g.position.set(-c.x, -c.y, zc(H) - c.z); g.updateMatrixWorld(true); setTarget(g); put(ringAt(RR, JW, 'x', V(c.x, c.y, c.z - (RR + LR - JW - LW + KISS))), 'Anneau', `link:${tag}i`, null); inner = { g, z: -H / 2, id: iid };
      }
      setTarget(h); put(tube(S.map(([x, z]) => V(x * H, 0, z * H)), fw, metal, true), 'Cadre', `frame:${tag}`, id); post = { x: 0, z: -H / 2, y: -fw, r: 0.9 }; h.userData.inner = inner; w0 = H;
    } else if (t.type === 'motif') {
      const m = { type: t.motif || 'etoile', size: d }; for (const p of placeMotif(motifParts(m, mats), m, { R: 1e4, phi: 0, dx: 0, dy: -1e4, z0: 0 })) { put(p.obj, 'Motif', `${p.kind === 'gem' ? 'stone' : 'motif'}:${tag}`, id, p.kind); if (p.stone) stones.push(p.stone); }
    }
    const ps = parts.slice(from).filter(p => { const o = owner.get(p.mesh); return o === id; });
    if (t.type === 'motif') { const b = boxOf(ps); let q = null; const v = V(0, 0, 0), cz = (b.min.z + b.max.z) / 2; for (const p of ps) if (p.kind === 'metal') { const A = p.mesh.geometry.attributes.position; for (let k = 0; k < A.count; k++) { v.fromBufferAttribute(A, k).applyMatrix4(p.mesh.matrixWorld); const s = Math.hypot(v.x, v.z - cz) + 2.5 * (v.y - b.min.y); if (!q || s < q.s) q = { s, v: v.clone() }; } } post = { x: q.v.x, z: q.v.z, y: q.v.y, r: 0.9 }; }
    return { h, id, tag, name, post, w0, top: top ? loop(h, ps, -1, girdle, tag, id) : null, bottoms: bottom ? [loop(h, ps, 1, girdle, tag, id)] : [], box: boxOf(parts.filter(p => owner.get(p.mesh) === id)) };
  }
  // ---------- Barrette et lustre : portent n pendants, élargis à la vraie largeur de ce qui pend dessous ----------
  function support(t, i, n, pitch, top) {
    const tag = `d${i}c0`, id = `e${i}c0`, h = newGroup(), nd = num(t.node, 0, 0, 4), W = Math.max(num(t.w, 14, 4, 60), Math.max(pitch, nd >= 1.2 ? nd + 1.6 : 0) * (n - 1)), step = n > 1 ? W / (n - 1) : 0, X = Array.from({ length: n }, (_, k) => (k - (n - 1) / 2) * step), node = nd, r = 0.5, bottoms = [];
    let zAt;
    if (t.type === 'barrette') { zAt = () => 0; put(rod(V(-W / 2, 0, 0), V(W / 2, 0, 0), r, metal), 'Barrette', `frame:${tag}`, id); for (const s of [-1, 1]) put(ball(V(s * W / 2, 0, 0), r * 1.45, metal), 'Bout de la barrette', `frame:${tag}`, id); }
    else {
      const dep = 0.17 * W, z1 = Math.max(3.2, 0.36 * W), P = []; zAt = x => z1 + dep * (1 - (2 * x / W) ** 2);
      const side = u => V(W / 2 * (0.2 * 2 * u * (1 - u) + u * u), 0, z1 * (2 * u * (1 - u) * 0.75 + u * u));   // flanc creux, de la pointe au coin
      for (let k = 0; k < 20; k++) P.push(side(k / 20)); for (let k = 0; k <= 36; k++) { const x = W / 2 - k / 36 * W; P.push(V(x, 0, zAt(x))); } for (let k = 19; k > 0; k--) { const q = side(k / 20); q.x *= -1; P.push(q); }
      const at = u => P.slice(0, 1)[0].clone().lerp(V(0, 0, z1), u);
      put(tube(P, r, metal, true), 'Lustre', `frame:${tag}`, id);
      const spokes = X.filter(x => Math.abs(x) < W / 2 - 0.5);          // rayons galbés, de la pointe à chaque pendant
      for (const x of spokes.length ? spokes : [0]) put(tube(Array.from({ length: 13 }, (_, k) => { const u = k / 12, a = at(0); return V(x * u * u, 0, a.z + (zAt(x) - a.z) * u); }), 0.36, metal), 'Rayon', `frame:${tag}`, id);
    }
    X.forEach((x, k) => {
      const z = zAt(x); let zb = z + r;
      if (node >= 1.2) {     // petite pierre sertie au-dessus de chaque pendant
        const before = parts.length, q = newGroup(); stoneIn({ d: node, cut: 'rond', gem: t.gem, setting: 'clos' }, `${tag}n${k}`, id, 'Pierre de l’attache'); const b = boxOf(parts.slice(before)); q.position.set(x, -b.min.y - 0.45, z); q.updateMatrixWorld(true); zb = z + b.max.z; setTarget(h); h.add(q); setTarget(h);
      }
      const c = V(x, 0, zb + LR + LW * 0.4); setTarget(h); put(ringAt(LR, LW, 'y', c), 'Œillet du bas', `loop:${tag}`, id); put(rod(V(x, 0, z), V(x, 0, c.z - LR), 0.36, metal), 'Attache de l’œillet', `loop:${tag}`, id); bottoms.push(c);
    });
    h.updateMatrixWorld(true); let tp = null; if (top) { tp = V(0, 0, -r - LR - LW * 0.4); put(ringAt(LR, LW, 'y', tp), 'Œillet du haut', `loop:${tag}`, id); put(rod(V(0, 0, 0), V(0, 0, tp.z + LR), 0.36, metal), 'Attache de l’œillet', `loop:${tag}`, id); }
    return { h, id, tag, name: i ? `Étage ${i + 1}` : 'Tête', post: { x: 0, z: 0, y: -r, r: 1 }, top: tp, bottoms, box: boxOf(parts.filter(p => owner.get(p.mesh) === id)), W, step };
  }
  // ---------- 1. pièces ----------
  const hung = back !== 'puce', last = tiers.length - 1, sup = tiers.findIndex((t, i) => isSupport(t.type) && i < last), cols = i => sup >= 0 && i > sup ? Math.round(num(tiers[sup].n, 3, 1, 9)) : 1, rows = [];
  tiers.forEach((t, i) => { if (i === sup) return; const q = isSupport(t.type) ? { ...t, type: 'bille', d: 3 } : t; rows[i] = Array.from({ length: cols(i) }, (_, j) => make(q, i, j, i > 0 || hung, i < last)); });
  if (sup >= 0) {
    let w = 2.4; for (let i = sup + 1; i <= last; i++) for (const p of rows[i]) w = Math.max(w, 2 * Math.max(p.box.max.x - p.top.x, p.top.x - p.box.min.x));
    rows[sup] = [support(tiers[sup], sup, cols(sup + 1), w + 0.6, sup > 0 || hung)];
  }
  // ---------- 2. attache à l'oreille ----------
  let hookLoop = null, rear = null;
  if (back === 'traversante') {                                       // un petit U passe dans le lobe ; derrière, une chaîne et sa barrette qu'on enfile
    newGroup(); const R = 2.6, zt = -LR - 2.2, P = []; hookLoop = V(0, 0, 0); rear = V(0, -2 * R, 0);
    for (const c of [hookLoop, rear]) put(ringAt(LR, LW, 'y', c), 'Œillet du U', 'shank:attache', null);
    P.push(V(0, 0, -LR)); for (let k = 0; k <= 24; k++) { const a = k / 24 * Math.PI; P.push(V(0, -R * (1 - Math.cos(a)), zt - R * 0.8 * Math.sin(a))); } P.push(V(0, -2 * R, -LR)); put(tube(P, wr * 0.9, metal), 'U du lobe', 'shank:attache', null);
  } else if (hung) {
    const h = newGroup(), H = num(D.hook, 12, 7, 25), R = Math.min(3.2, H * 0.3), c = V(0, 0, 0), z0 = -LR, zt = -H + R, P = []; hookLoop = c;
    put(ringAt(LR, LW, 'y', c), 'Œillet du crochet', 'shank:attache', null); put(ball(V(0, 0, z0 - 0.35), 0.75, metal), 'Perle du crochet', 'shank:attache', null);
    for (let k = 0; k <= 8; k++) P.push(V(0, 0, z0 + (zt - z0) * k / 8)); for (let k = 1; k <= 24; k++) { const a = k / 24 * Math.PI; P.push(V(0, -R * (1 - Math.cos(a)), zt - R * Math.sin(a))); }
    const zEnd = back === 'dormeuse' ? -H * 0.32 : -H * 0.12; for (let k = 1; k <= 8; k++) { const u = k / 8; P.push(V(0, -2 * R - 0.9 * u * u * (back === 'dormeuse' ? 0 : 1), zt + (zEnd - zt) * u)); }
    put(tube(P, wr, metal), back === 'dormeuse' ? 'Anse de la dormeuse' : 'Crochet', 'shank:attache', null);
    if (back === 'dormeuse') { const e = P[P.length - 1], L = []; for (let k = 0; k <= 20; k++) { const u = k / 20; L.push(V(0, e.y * (1 - u) ** 1.5, e.z - 0.6 + (z0 - 0.35 - e.z + 0.6) * Math.min(1, u * 1.35) ** 0.8)); } put(tube(L, wr * 1.15, metal), 'Levier de la dormeuse', 'shank:attache', null); }
  }
  // ---------- 3. accrochage ----------
  const unit = (key, h, pivot, parent) => { const u = { key, h, pivot, parent }; units.push(u); return u; };
  function link(t, i, j, c, extra, parent) {                          // de l'œillet du dessus (centre c) à celui du dessous : centre à atteindre et dernier support
    const tag = `d${i}c${j}`; let z = c.z + LR, x = c.x, y = c.y, wA = LW, up = parent;
    const jump = () => { const h = newGroup(), zc = z - wA - JW + KISS + JR; put(ringAt(JR, JW, 'x', V(x, y, zc)), 'Anneau', `link:${tag}`, null); z = zc + JR; wA = JW; return h; };
    const type = t.link || 'anneau', len = num(t.len, 0, 0, 60) + extra, piv = () => V(x, y, z);
    if (type === 'chaine' || (type === 'anneau' && extra > 0.5)) {
      const n = 2 * Math.max(0, Math.round((len / PITCH - 1) / 2)) + 1, seg = Math.max(1, Math.ceil(n / 5)); let h = null;
      for (let k = 0; k < n; k++) {
        if (k % seg === 0) { h = newGroup(); up = unit(`${tag}:m${k}`, h, piv(), up); }
        const face = k % 2 === 1, g = geo(face ? 'mf' : 'mp', () => tube(Array.from({ length: 36 }, (_, q) => { const a = q / 36 * 2 * Math.PI, u = Math.sign(Math.sin(a)) * Math.abs(Math.sin(a)) ** 0.85 * (LK.w - LK.r), v = Math.sign(Math.cos(a)) * Math.abs(Math.cos(a)) ** 0.85 * (LK.h - LK.r); return face ? V(u, 0, v) : V(0, u, v); }), LK.r, metal, true).geometry), m = new THREE.Mesh(g, metal), zc = z - wA - LK.r + KISS + LK.h - LK.r;
        m.position.set(x, y, zc); put(m, 'Maillon', `link:${tag}`, null); z = zc + LK.h - LK.r; wA = LK.r;
      }
      return { x, y, z: z - wA - LW + KISS + LR, up, pivot: piv() };
    }
    let p0 = piv(), h = jump();
    if (type === 'tige') {
      up = unit(`${tag}:a`, h, p0, up); const L = Math.max(3, len), id = `t${i}c${j}`, z1 = z - wA - LW + KISS + LR, z2 = z1 + L; p0 = piv(); h = newGroup(); up = unit(`${tag}:t`, h, p0, up);
      put(ringAt(LR, LW, 'y', V(x, y, z1)), 'Œillet du haut', `tige:${tag}`, id); put(rod(V(x, y, z1 + LR), V(x, y, z2 - LR), 0.4, metal), 'Tige articulée', `tige:${tag}`, id); put(ringAt(LR, LW, 'y', V(x, y, z2)), 'Œillet du bas', `tige:${tag}`, id);
      z = z2 + LR; wA = LW; p0 = piv(); h = jump();
    }
    up = unit(`${tag}:a2`, h, p0, up); return { x, y, z: z - wA - LW + KISS + LR, up, pivot: piv() };
  }
  if (rear) {
    const l = link({ link: 'chaine', len: num(D.rear, 25, 4, 80) }, 'r', 0, rear, 0, null), L = num(D.stick, 18, 8, 30), h = newGroup(); unit('barrette', h, l.pivot, l.up);
    put(ringAt(LR, LW, 'y', V(l.x, l.y, l.z)), 'Œillet de la barrette', 'shank:barrette', null); put(rod(V(l.x, l.y, l.z + LR), V(l.x, l.y, l.z + LR + L), 0.4, metal), 'Barrette à enfiler', 'shank:barrette', null);
  }
  const inner = (p, u) => { const q = p.h.userData.inner; if (!q) return; q.g.position.add(p.h.position); q.g.updateMatrixWorld(true); unit(p.tag + ':i', q.g, V(p.h.position.x, p.h.position.y, p.h.position.z + q.z), u); };
  const place = (p, x, y, z) => { p.h.position.set(x - p.top.x, y - p.top.y, z - p.top.z); p.h.updateMatrixWorld(true); };
  let above = [{ c: hookLoop, u: null }];
  tiers.forEach((t, i) => {
    const R = rows[i], next = [];
    if (!i && !hung) { above = R[0].bottoms.map(c => ({ c: c.clone(), u: null })); inner(R[0], null); return; }
    R.forEach((p, j) => {
      const a = above[j] || above[0], m = (R.length - 1) / 2, k = R.length > 1 && i === sup + 1 ? (t.pattern === 'v' ? m - Math.abs(j - m) : t.pattern === 'v-inverse' ? Math.abs(j - m) : t.pattern === 'degrade' ? j : 0) * num(t.step, 3, 0, 15) : 0;
      const l = link(t, i, j, a.c, k, a.u); place(p, l.x, l.y, l.z); const u = unit(p.tag, p.h, l.pivot, l.up); inner(p, u); for (const b of p.bottoms) next.push({ c: b.clone().add(p.h.position), u });
    });
    above = next;
  });
  if (!hung && rows[0]) {                                              // tige de puce soudée derrière la tête
    const p = rows[0][0], q = p.post; setTarget(p.h); const y = q.y - 0.15; put(new THREE.Mesh(geo(`pad|${q.r.toFixed(2)}`, () => new THREE.CylinderGeometry(q.r, q.r, 0.5, 32)), metal), 'Pastille de la tige', 'shank:attache', p.id).position.set(q.x, y, q.z);
    if (q.core) put(rod(V(q.x, 0, q.z), V(q.x, y, q.z), 0.4, metal), 'Pivot de la tige', 'shank:attache', p.id);
    put(rod(V(q.x, y - 0.15, q.z), V(q.x, y - 10.7, q.z), 0.4, metal), 'Tige de puce', 'shank:attache', p.id);
  }
  setTarget(null); group.updateMatrixWorld(true);
  // ---------- 4. mesures : écart réel entre pendants voisins ----------
  const all = boxOf(parts, p => p.tag !== 'shank:attache' || hung);
  tiers.forEach((t, i) => {
    const B = rows[i].map(p => boxOf(parts.filter(q => owner.get(q.mesh) === p.id || owner.get(q.mesh) === p.id + 'i'))); let gap = null; for (let j = 1; j < B.length; j++) if (B[j].min.z < B[j - 1].max.z && B[j].max.z > B[j - 1].min.z) gap = Math.min(gap ?? 1e9, B[j].min.x - B[j - 1].max.x);
    info.push({ n: rows[i].length, gap, w: B[0].max.x - B[0].min.x, h: B[0].max.z - B[0].min.z });
  });
  const castPieces = () => { const by = new Map(), nm = new Map(); rows.flat().forEach(p => { nm.set(p.id, p.name); nm.set(p.id + 'i', 'Pierre du cadre'); }); for (const p of parts) { if (p.kind !== 'metal') continue; const id = owner.get(p.mesh); if (!id) continue; if (!by.has(id)) by.set(id, []); by.get(id).push(p); } return [...by].map(([id, ps]) => ({ id, name: nm.get(id) || 'Tige articulée', parts: ps, cut: null, after: [] })); };
  return { units, castPieces, info: { back, tiers: info, length: all.max.z - all.min.z, width: all.max.x - all.min.x, links: units.length } };
}
