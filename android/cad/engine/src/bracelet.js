// Bracelets articulés (22/12/2026, demande de Sébastien : « après tu t'actives sur les bagues, bague libre, bracelets… »).
// Avant, le tennis était un cercle rigide impossible à enfiler et les mailles de la gourmette étaient posées à plat et soudées.
// Ici tout s'articule : maillons sertis à charnière (vrai chaton de la bague, axe en fil), mailles réellement entrelacées,
// fermoir à cliquet ou mousqueton. Repère du jonc : poignet au centre, dessus = +Y (angle 0), largeur = Z. Unités mm.
//  cfg.bracelet (type 'tennis')    : { stones: [{ cut, gem, d, turn }], setting, prongs, gap, grad, span, chain, wire }
//  cfg.bracelet (type 'gourmette') : { chain, wire, mid: 'aucun'|'plaque'|'pierre'|'motif', plateL, plateW, plateT, plateS, count, spread, cut, gem, d, setting, halo, turn, motif, size }
import * as THREE from 'three';
import { rod, ball, tube, sweep } from './geom.js';
import { fuse, headKit } from './heads.js';
import { motifParts, placeMotif } from './motifs.js';
import { hoopCut, num } from './hoop.js';

const V = (x, y, z = 0) => new THREE.Vector3(x, y, z), PI = Math.PI;
export const BRACE_CHAINS = [['gourmette', 'Gourmette'], ['figaro', 'Figaro'], ['forcat', 'Forçat'], ['trombone', 'Trombone'], ['marine', 'Marine']];
export const BRACE_MIDS = [['aucun', 'Chaîne seule'], ['plaque', 'Plaque à graver'], ['pierre', 'Pierres serties'], ['motif', 'Motifs']];
export const BRACE_PLATES = [['rect', 'Rectangle'], ['ovale', 'Ovale'], ['barre', 'Barre fine']];
export const BRACE_SETS = ['griffes', 'griffes-v', 'clos', 'clos-ras', 'demi-clos', 'couronne'];
const NP = 72, TAU = 2 * PI;

// ---------- Mailles : axe fermé dans le repère (x le long du bracelet, y hors du poignet, z largeur) ----------
const loopPts = f => Array.from({ length: NP }, (_, i) => f(i / NP * TAU));
const pill = (a, b) => { const s = a - b, P = 4 * s + TAU * b; return loopPts(t => { let u = t / TAU * P; if (u < PI * b / 2) return [s + b * Math.cos(u / b), b * Math.sin(u / b)]; u -= PI * b / 2; if (u < 2 * s) return [s - u, b]; u -= 2 * s; if (u < PI * b) return [-s - b * Math.sin(u / b), b * Math.cos(u / b)]; u -= PI * b; if (u < 2 * s) return [-s + u, -b]; u -= 2 * s; return [s + b * Math.sin(u / b), -b * Math.cos(u / b)]; }); };
/** Maille de fil `w` (Ø) : { pts, r, bar }. La gourmette est vrillée (elle se couche à plat), le forçat alterne à plat / debout. */
function linkOf(kind, w, i, s) {
  const r = w / 2;
  if (kind === 'gourmette' || kind === 'figaro') { const long = kind === 'figaro' && i % 4 === 3, b = 1.5 * w, a = (long ? 3.1 : 2.15) * w * s; return { key: `g${long}`, r, pts: loopPts(t => V(a * Math.cos(t), 0.8 * w * Math.sin(2 * t), b * Math.sin(t))) }; }
  const [ka, kb] = { forcat: [2.35, 1.6], trombone: [4.6, 1.6], marine: [2.9, 1.95] }[kind], up = i % 2 === 0, P = pill(ka * w * s, kb * w);
  return { key: `${kind}${up}`, r, pts: P.map(([x, q]) => up ? V(x, q, 0) : V(x, 0, q)), bar: kind === 'marine' ? (up ? V(0, kb * w, 0) : V(0, 0, kb * w)) : null };
}
const halfH = (kind, w) => (kind === 'gourmette' || kind === 'figaro' ? 0.8 : { forcat: 1.6, trombone: 1.6, marine: 1.95 }[kind]) * w + w / 2;
/** Angle qui sépare deux mailles tendues l'une sur l'autre (B après A sur le cercle de rayon R) : leurs fils s'appuient sans se pénétrer. */
const QB = new Float64Array(3 * 4 * NP), PULLS = new Map();   // PULLS : angles déjà trouvés, gardés d'une construction à l'autre
function pull(A, B, R) {
  const PA = new Float64Array(A.pts.length * 3); A.pts.forEach((p, i) => { PA[3 * i] = p.x; PA[3 * i + 1] = p.y; PA[3 * i + 2] = p.z; });
  const want = (A.r + B.r) * 0.965 - 0.02, d = al => {
    const c = Math.cos(al), s = Math.sin(al), n = B.pts.length; let m = 1e18;
    for (let i = 0; i < n; i++) { const p = B.pts[i], k = 3 * i; QB[k] = (R + p.y) * s + p.x * c; QB[k + 1] = (R + p.y) * c - p.x * s - R; QB[k + 2] = p.z; }
    for (let i = 0; i < n; i++) {
      const k = 3 * i, j = i + 1 < n ? k + 3 : 0, ax = QB[k], ay = QB[k + 1], az = QB[k + 2], x = QB[j] - ax, y = QB[j + 1] - ay, z = QB[j + 2] - az, L = x * x + y * y + z * z || 1;
      for (let a = 0; a < PA.length; a += 3) { const px = PA[a] - ax, py = PA[a + 1] - ay, pz = PA[a + 2] - az; let t = (px * x + py * y + pz * z) / L; t = t < 0 ? 0 : t > 1 ? 1 : t; const u = px - x * t, v = py - y * t, w = pz - z * t, q = u * u + v * v + w * w; if (q < m) m = q; }
    }
    return Math.sqrt(m);
  };
  const mx = Math.max(...A.pts.map(p => p.x)), mn = Math.min(...B.pts.map(p => p.x)), top = (mx - mn) / R, st = 0.12 * Math.min(A.r, B.r) / R;
  let hi = top, lo = null; for (let a = top - st; a > top - 5 * (A.r + B.r) / R; a -= st) { if (d(a) >= want) { lo = a; break; } hi = a; }
  if (lo === null) return null;
  for (let k = 0; k < 9; k++) { const m = (lo + hi) / 2; d(m) >= want ? lo = m : hi = m; } return lo;
}
/** Mailles tendues entre deux boucles soudées (`A` à l'angle a, `B` à l'angle b) : nombre entier, taille ajustée pour tomber juste. */
function layArc(A, a, B, b, kind, w, R) {
  const alt = !['gourmette', 'figaro'].includes(kind), odd = B.key === 'anneau' ? 0 : 1, memo = PULLS, sig = `${kind}|${w}|${R}|`; if (memo.size > 6000) memo.clear();
  const run = (n, s) => {
    const L = Array.from({ length: n }, (_, i) => { const q = linkOf(kind, w, i, s); if (q.key === 'gtrue') q.pts = q.pts.map(p => V((R + p.y) * Math.sin(p.x / R), (R + p.y) * Math.cos(p.x / R) - R, p.z)); return q; }), P = []; let th = a, prev = A;
    for (let i = 0; i <= n; i++) { const q = i < n ? L[i] : B, k = i === 0 || i === n ? null : `${sig}${prev.key}|${q.key}|${s}`; let x = k && memo.get(k); if (!x) { x = pull(prev, q, R); if (x === null) return null; if (k) memo.set(k, x); } th += x; if (i < n) P.push({ link: q, th }); prev = q; }
    return { P, end: th };
  };
  const one = run(alt ? 2 + odd : 4, 1), more = run(alt ? 4 + odd : 8, 1); if (!one || !more) return null;
  const per = (more.end - one.end) / (alt ? 2 : 4); let best = null;
  let n0 = Math.max(1, Math.round((alt ? 2 + odd : 4) + (b - one.end) / per)); { const e = run(n0, 1); if (e) n0 = Math.max(1, n0 + Math.round((b - e.end) / per)); }   // longue chaîne : compte repris sur la vraie arrivée
  for (const n of [n0, n0 - 1, n0 + 1, n0 - 2, n0 + 2, n0 - 3, n0 + 3]) {
    if (n < 1 || (alt && n % 2 !== odd)) continue;
    // de la taille courante, on resserre ou on agrandit pas à pas jusqu'à dépasser la cible, puis on affine
    const e1 = run(n, 1); if (!e1) continue; const dir = e1.end > b ? -1 : 1, lim = dir > 0 ? 1.7 : kind === 'trombone' ? 0.5 : 0.86; let s0 = 1, s1 = null;
    for (let s = 1 + dir * 0.07; dir > 0 ? s <= lim : s >= lim; s += dir * 0.07) { const e = run(n, s); if (!e) break; if ((e.end > b) === (dir > 0)) { s1 = s; break; } s0 = s; }
    if (s1 === null) continue; let lo = Math.min(s0, s1), hi = Math.max(s0, s1);
    for (let k = 0; k < 14; k++) { const m = (lo + hi) / 2, e = run(n, m); if (!e) { lo = m; continue; } e.end > b ? hi = m : lo = m; }
    const s = (lo + hi) / 2; if (!best || Math.abs(s - 1) < Math.abs(best.s - 1)) best = { s, n };
    if (Math.abs(s - 1) < 0.1) break;
  }
  return best && { ...run(best.n, best.s), s: best.s };
}

/** @returns {{ info, castPieces }} */
export function buildBracelet(cfg, mats, ctx) {
  const { ST, metal, stones, group, parts, setTarget, G } = ctx, B = cfg.bracelet || {}, stage = ST.shank, rin = G.rin, owner = new Map(), pieces = new Map();
  const put = (h, o, name, tag, id, kind = 'metal') => { setTarget(h); o.traverse(m => { if (m.isMesh) owner.set(m, id); }); ctx.add(o, stage, kind, name, tag); setTarget(null); return o; };
  const at = (th, R) => { const h = new THREE.Group(); h.position.set(Math.sin(th) * R, Math.cos(th) * R, 0); h.rotation.z = -th; group.add(h); return h; };
  const piece = (id, name, key = null) => pieces.set(id, { name, key });
  const box = (x0, x1, y0, y1, z0, z1) => { const m = new THREE.Mesh(new THREE.BoxGeometry(x1 - x0, y1 - y0, z1 - z0), metal); m.position.set((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2); return m; };
  const kind = BRACE_CHAINS.some(c => c[0] === B.chain) ? B.chain : 'gourmette', wire = num(B.wire, 1.2, 0.5, kind === 'trombone' ? 2.4 : 3), hh = halfH(kind, wire), lw = Math.max(0.9, Math.min(1.6, wire * 1.05)), ringR = 1.5 * lw + 0.55 * wire;
  const Rc = rin + Math.max(hh, ringR + lw * 0.46 - 0.45);   // l'anneau du fermoir, debout, ne s'enfonce pas dans le poignet
  const bent = p => V((Rc + p.y) * Math.sin(p.x / Rc), (Rc + p.y) * Math.cos(p.x / Rc) - Rc, p.z);   // point posé sur l'arrondi du poignet (repère de la pièce)
  let nLinks = 0, seq = 0, chainLen = 0;
  /** Chaîne entre deux boucles, posée sur le cercle Rc. */
  const chain = (A, a, E, b) => {
    const L = layArc(A, a, E, b, kind, wire, Rc); if (!L) return false; const geos = new Map();
    for (const { link, th } of L.P) {
      let g = geos.get(link.key); if (!g) { const o = [tube(link.pts, link.r, metal, true)]; if (link.bar) o.push(rod(link.bar, link.bar.clone().negate(), link.r * 0.85, metal)); g = o.length > 1 ? fuse(o) : o[0].geometry; geos.set(link.key, g); }
      const id = `m${seq++}`; piece(id, 'Maille', link.key + L.s.toFixed(4)); put(at(th, Rc), new THREE.Mesh(g, metal), 'Maille', 'shank:maille', id); nLinks++;
    }
    chainLen += (b - a) * Rc; return true;
  };
  // ---------- Boucle soudée au bout d'une pièce (œillet couché) : centre à x, dans le repère de la pièce ----------
  const twist = kind === 'gourmette' || kind === 'figaro';   // œillet vrillé comme les mailles gourmette
  const eye = (x, sg, y = 0) => { const w = Math.max(0.7, Math.min(1.4, wire)), r = w / 2, a = (twist ? 1.5 : 1.25) * wire + 0.6 * w, b = (twist ? 1 : 1.15) * wire + 0.5 * w; return { r, key: 'oeil', a, pts: loopPts(t => V(x + sg * (a - r) + a * Math.cos(t), y + (twist ? 0.7 * wire * Math.sin(2 * t) : 0), b * Math.sin(t))).map(bent) }; };
  const putEye = (h, e, id, name) => put(h, tube(e.pts, e.r, metal, true), name + ' · œillet', 'shank:oeillet', id);
  // ---------- Mousqueton dessous (angle π) et son anneau ----------
  function lobster() {
    const w = lw, k = lw / 1.1, h = at(PI, Rc), id = 'mousqueton'; piece(id, 'Mousqueton');
    const H = loopPts(t => { const c = Math.cos(t), x = -5.2 * k * c, f = 0.72 + 0.28 * c; return V(x, 0, 2.55 * k * Math.sin(t) * f); }).map(bent);   // bec large côté anneau, qui s'affine vers la queue
    put(h, tube(H, w / 2, metal, true), 'Mousqueton', 'shank:fermoir', id);
    put(h, rod(bent(V(4.9 * k, 0, 0)), V(1.7 * k, 0, 0), w * 0.62, metal), 'Mousqueton · corps', 'shank:fermoir', id); put(h, rod(V(1.9 * k, 0, 0), V(0.7 * k, 0, -1.9 * k), w * 0.42, metal), 'Mousqueton · levier', 'shank:fermoir', id);
    put(h, ball(V(1.3 * k, 0, 2.6 * k), w * 0.55, metal), 'Mousqueton · poussoir', 'shank:fermoir', id); put(h, rod(V(1.3 * k, 0, 2.6 * k), V(1.7 * k, 0, 0.1), w * 0.36, metal), 'Mousqueton · poussoir', 'shank:fermoir', id);
    const tail = eye(5.2 * k, 1); putEye(h, tail, id, 'Mousqueton');
    const R = ringR, ring = { r: w * 0.46, key: 'anneau', pts: loopPts(t => V(R * Math.cos(t), R * Math.sin(t) * 0.999, 0)) };   // anneau debout, pris par le bec
    const da = pull(ring, { r: w / 2, pts: H }, Rc); const thR = PI - da, rid = 'anneau'; piece(rid, 'Anneau du fermoir'); put(at(thR, Rc), tube(ring.pts, ring.r, metal, true), 'Anneau du fermoir', 'shank:fermoir', rid);
    return { inL: { loop: ring, th: thR }, outR: { loop: tail, th: PI } };   // la chaîne arrive sur l'anneau, repart de l'œillet
  }
  // ---------- Pierre sertie : le vrai chaton de la bague ----------
  const head = (S, label) => headKit(S, label, mats);
  /** Pose un chaton préparé dans le repère `h`, dessous à la hauteur y. */
  function putHead(h, H, y, name, id, i) {
    const m = new THREE.Mesh(H.geo, metal); m.position.y = y; put(h, m, name + ' · chaton', 'shank:maillon', id);
    H.gems.forEach((q, j) => { const s = q.make(); q.M.decompose(s.position, s.quaternion, s.scale); s.position.y += y; put(h, s, name + (q.main ? ' · pierre' : ' · pierre de halo'), q.main ? `stone:b${i}` : `halostone:b${i}`, id, 'gem'); }); stones.push(...H.stones);
  }
  const stoneCfg = (o, d) => ({ cut: hoopCut(o.cut).id, gem: o.gem || 'diamant', d: Math.round(d * 20) / 20, turn: !!o.turn, setting: BRACE_SETS.includes(B.setting) ? B.setting : 'griffes', prongs: B.prongs || 4, halo: Math.round(num(o.halo, 0, 0, 2)), haloGem: o.haloGem });
  const info = { type: B.type, n: 0, gap: null, max: null, links: 0, length: 0 };

  if (B.type === 'tennis') {
    // ---------- Rivière articulée : un chaton par maillon, charnière à trois charnons entre deux ----------
    const pat = (B.stones && B.stones.length ? B.stones : [{ cut: 'rond', gem: B.gem || 'diamant', d: B.stone ?? 2.5 }]).slice(0, 4), grad = num(B.grad, 0, 0, 0.65), gapAsk = num(B.gap, 0.15, 0.08, 6), span = num(B.span, 360, 40, 360), full = span > 300;
    const base = pat.map(o => num(o.d, 2.5, 1.3, 14)), rk = Math.max(0.36, Math.min(0.55, 0.12 * Math.min(...base) + 0.12)), bore = rk * 0.46, dHalf = (i, m) => 1 - grad * (m ? i / m : 0);
    const cell = (i, m) => { const k = Math.abs(i) % pat.length, S = stoneCfg(pat[k], Math.max(1.3, base[k] * dHalf(Math.abs(i), m))), H = head(S, 'Maillon'); return { S, H, half: H.hx }; };
    const Lof = c => Math.max(2 * c.half + gapAsk, 2 * rk + 0.9);
    // hauteur : la charnière passe sous le rail bas quand la maille est courte
    const deep = m => { let q = 0; for (let i = 0; i <= m; i++) { const c = cell(i, m); if (Lof(c) / 2 < c.H.lowR + 0.26 + rk + 0.18) q = 1; } return q ? 0.26 + rk + 0.08 : 0; };
    const Rj = rin + rk + 0.02, ang = L => 2 * Math.asin(Math.min(0.99, L / 2 / Rj)), hwOf = c => Math.max(0.95, Math.min(3.2, 0.36 * c.S.d + 0.2)), box0 = 7.5;
    const need = (m, e = 0) => { let s = ang(Lof(cell(0, m)) + e); for (let i = 1; i <= m; i++) s += 2 * ang(Lof(cell(i, m)) + e); return s; };
    const room = full ? TAU - ang(box0) : span / 180 * PI; let m = 1; while (m < 90 && need(m + 1) <= room) m++;
    if (B.count) m = Math.max(1, Math.min(m, Math.round((B.count - 1) / 2)));
    const whole = full && !(B.count && need(m) < room * 0.93); let C = null, okC = true;
    if (!whole) {                                      // demi-rivière : on retire des maillons tant que la chaîne n'a pas la place de se fermer
      C = lobster(); okC = false;
      for (; m >= 1; m--) { const th = need(m) / 2 - ang(Lof(cell(m, m))) / 2, xi = Lof(cell(m, m)) / 2 - rk - 0.12; if (layArc(eye(xi - 0.15, 1), th, C.inL.loop, C.inL.th, kind, wire, Rc) && layArc(C.outR.loop, C.outR.th, eye(-xi + 0.15, -1), TAU - th, kind, wire, Rc)) { okC = true; break; } if (m === 1) break; }
    }
    const yR = deep(m); let e = 0;
    if (whole) { let lo = 0, hi = 3; for (let k = 0; k < 30; k++) { e = (lo + hi) / 2; need(m, e) > room ? hi = e : lo = e; } e = lo; }
    const hw = Math.min(...Array.from({ length: m + 1 }, (_, i) => hwOf(cell(i, m)))), seg = (2 * hw - 0.16) / 3, side = seg + 0.08;
    const knuckle = (x, z) => { const g = new THREE.LatheGeometry([[bore, -seg / 2], [rk, -seg / 2], [rk, seg / 2], [bore, seg / 2], [bore, -seg / 2]].map(p => new THREE.Vector2(...p)), 24).rotateX(PI / 2), k = new THREE.Mesh(g, metal); k.position.set(x, 0, z); return k; };
    const tabH = rk * 0.62, right = (x, x0) => [knuckle(x, 0), box(x0, x - bore - 0.1, -tabH, tabH, -seg * 0.49, seg * 0.49)];                     // charnon central, vers la suivante
    const left = (x, x0) => [-side, side].flatMap(z => [knuckle(x, z), box(x + bore + 0.1, x0, -tabH, tabH, z - seg * 0.49, z + seg * 0.49)]);   // deux charnons, vers la précédente
    const axle = (th) => put(at(th, Rj), new THREE.Mesh(new THREE.CylinderGeometry(bore + 0.01, bore + 0.01, 2 * hw - 0.02, 18).rotateX(PI / 2), metal), 'Axe', 'shank:axe', null);
    const cells = new Map(), geos = new Map(); let widest = 1e9;
    const place = (i, th, L, ends) => {
      const c = cell(i, m), H = c.H, R0 = Rj * Math.cos(ang(L) / 2), h = at(th, R0), id = `r${i}`, key = JSON.stringify([c.S.cut, c.S.d, c.S.turn, L.toFixed(3), ends]), X = L / 2, xi = X - rk - 0.12; piece(id, ends ? 'Maillon du bout' : 'Maillon', key);
      let g = geos.get(key);
      if (!g) {
        const o = [], pz = Math.min(hw, H.lowR + 0.1), px = Math.min(xi, H.lowR + 0.05);
        o.push(box(-xi, xi, -tabH, tabH, -hw, hw)); if (yR) o.push(box(-px, px, -tabH, yR, -pz, pz)); else o.push(box(-px, px, -tabH, 0.05, -pz, pz));
        if (ends !== 'R') o.push(...right(X, xi - 0.1)); if (ends !== 'L') o.push(...left(-X, -xi + 0.1));
        const hd = new THREE.Mesh(H.geo, metal); hd.position.y = yR - H.lowY; o.push(hd); g = fuse(o); geos.set(key, g);
      }
      put(h, new THREE.Mesh(g, metal), 'Maillon · chaton', 'shank:maillon', id);
      H.gems.forEach((q, j) => { const s = q.make(); q.M.decompose(s.position, s.quaternion, s.scale); s.position.y += yR - H.lowY; put(h, s, q.main ? 'Maillon · pierre' : 'Maillon · pierre de halo', q.main ? `stone:b${i}` : `halostone:b${i}`, id, 'gem'); }); stones.push(...H.stones);
      cells.set(i, { th, L, h, X, xi }); return cells.get(i);
    };
    let thR = 0, thL = 0; { const L = Lof(cell(0, m)) + e; place(0, 0, L, null); thR = ang(L) / 2; thL = -thR; }
    for (let i = 1; i <= m; i++) { const L = Lof(cell(i, m)) + e, a = ang(L), end = !whole && i === m; axle(thR); axle(thL); place(i, thR + a / 2, L, end ? 'R' : null); place(-i, thL - a / 2, L, end ? 'L' : null); thR += a; thL -= a; widest = Math.min(widest, L - 2 * 0); }
    // écart réel entre deux pierres voisines, mesuré au rondiste
    const half = i => { const u = cell(i, m).H.gems[0].mesh.geometry.userData, S = cell(i, m).S; return (S.turn ? u.L : u.w) / 2; }; let gg = 1e9; for (let i = 0; i < m; i++) gg = Math.min(gg, cells.get(i).L / 2 + cells.get(i + 1).L / 2 - half(i) - half(i + 1));
    info.n = 2 * m + 1; info.gap = gg; info.max = (() => { let q = 1; while (q < 90 && need(q + 1) <= room) q++; return 2 * q + 1; })();
    if (whole) {
      // ---------- Fermoir à cliquet : boîte et languette, aux deux bouts de la rivière ----------
      const X = box0 / 2, h = at(PI, Rj * Math.cos(ang(box0) / 2)), W = Math.max(hw, 1.5) + 0.25, y0 = -rk, y1 = Math.max(2.2, yR + 1.5), xb = X - rk - 0.12, x1 = xb - 0.9, wl = 0.42; axle(thR); axle(thL);
      piece('boite', 'Fermoir · boîte'); piece('languette', 'Fermoir · languette');
      // le bracelet arrive par la gauche (x < 0) : la boîte y porte les deux charnons ; la languette repart à droite
      const bx = (a, b, c, d, f, g) => put(h, box(a, b, c, d, f, g), 'Fermoir · boîte', 'shank:fermoir', 'boite'), tg = o => put(h, o, 'Fermoir · languette', 'shank:fermoir', 'languette');
      bx(-xb, x1, y0, y0 + wl, -W, W); bx(-xb, x1, y1 - wl, y1, -W, -0.55); bx(-xb, x1, y1 - wl, y1, 0.55, W); bx(-xb, x1 - 2.2, y1 - wl, y1, -0.6, 0.6); bx(-xb, x1, y0, y1, -W, -W + wl); bx(-xb, x1, y0, y1, W - wl, W); bx(-xb, -xb + wl, y0, y1, -W, W);
      for (const o of left(-X, -xb + 0.1)) put(h, o, 'Fermoir · charnon', 'shank:fermoir', 'boite');
      tg(box(x1 - 0.005, x1 + 0.55, y0, y1, -W, W)); tg(box(x1 + 0.45, xb, -tabH, tabH, -seg * 0.49, seg * 0.49)); for (const o of right(X, xb - 0.1)) tg(o);
      const zl = W - wl - 0.12, ym = y0 + wl + 0.12; tg(box(x1 - 4.2, x1 + 0.2, ym, ym + 0.35, -zl, zl));                         // lame du dessous
      const lf = new THREE.Mesh(new THREE.BoxGeometry(3.9, 0.32, 2 * zl), metal), rise = Math.max(0.05, y1 - wl - 0.14 - ym - 0.5); lf.position.set(x1 - 2.25, ym + 0.2 + rise / 2, 0); lf.rotation.z = Math.atan2(rise, 3.9); tg(lf);   // ressort en V
      tg(box(x1 - 1.35, x1 - 0.65, ym + 0.2, y1 + 0.35, -0.42, 0.42)); tg(box(x1 - 1.7, x1 - 0.3, y1 + 0.12, y1 + 0.5, -0.5, 0.5));   // poussoir, dans l'encoche du dessus
    } else {
      // ---------- demi-rivière : œillets aux deux bouts, puis chaîne et mousqueton ----------
      const rr = cells.get(m), ll = cells.get(-m), er = eye(rr.xi - 0.15, 1), el = eye(-ll.xi + 0.15, -1), dy = Rc - Rj * Math.cos(ang(rr.L) / 2);
      for (const [c, x, id, sg] of [[rr, er, `r${m}`, 1], [ll, el, `r${-m}`, -1]]) { put(c.h, tube(x.pts.map(p => V(p.x, p.y + dy, p.z)), x.r, metal, true), 'Maillon · œillet', 'shank:oeillet', id); put(c.h, rod(V(sg * (c.xi - 0.3), 0, 0), V(sg * (c.xi + 0.1), dy, 0), Math.max(0.35, x.r * 0.9), metal), 'Maillon · attache', 'shank:oeillet', id); }
      info.ok = okC && chain(er, rr.th, C.inL.loop, C.inL.th) && chain({ ...C.outR.loop }, C.outR.th, el, TAU + ll.th);
    }
  } else {
    // ---------- Chaîne : mailles entrelacées, avec plaque, pierres serties ou motifs ----------
    const C = lobster(), mid = BRACE_MIDS.some(x => x[0] === B.mid) ? B.mid : 'plaque', nodes = [];
    if (mid === 'plaque') {
      const shape = BRACE_PLATES.some(x => x[0] === B.plateS) ? B.plateS : 'rect', PL = num(B.plateL, 30, 8, 60), PW = shape === 'barre' ? Math.min(num(B.plateW, 8, 1.6, 20), 3.2) : num(B.plateW, 8, 3, 20), T = num(B.plateT, 1.4, 0.8, 3), R = Math.max(Rc, rin + T / 2), hp = PL / 2 / R, id = 'plaque', cr = shape === 'ovale' ? PL / 2 : Math.min(PW / 2, shape === 'barre' ? PW / 2 : 1.6);
      const f = th => { const s = Math.min(1, Math.max(0, (cr - (hp - Math.abs(th)) * R) / cr)), k = Math.sqrt(Math.max(0, 1 - s * s)); return { r: R, a: shape === 'ovale' ? Math.max(0.35, PW / 2 * k) : PW / 2 - Math.min(cr, PW / 2 - 0.3) * (1 - k), b: T / 2, z: 0, dx: 0, dy: 0 }; };
      piece(id, 'Plaque'); put(group, new THREE.Mesh(sweep(f, 'plat', { th0: -hp, th1: hp, closed: false, N: 240 }), metal), 'Plaque', 'shank:plaque', id);
      const mk = sg => { const e = eye(-0.25 * sg, sg), th = sg * hp, p = { ...e, pts: e.pts.map(q => V(q.x, q.y + R - Rc, q.z)) }; putEye(at(th, Rc), p, id, 'Plaque'); return { loop: p, th }; };
      nodes.push({ l: mk(-1), r: mk(1) });
    } else if (mid !== 'aucun') {
      const o = { cut: B.cut || 'rond', gem: B.gem || 'diamant', halo: B.halo, haloGem: B.haloGem, turn: B.turn }, d = num(mid === 'motif' ? B.size : B.d, mid === 'motif' ? 9 : 5, 2, 24); let H = null, proto = null;
      const w2 = () => (mid === 'pierre' ? H.hx : proto.hx);
      if (mid === 'pierre') H = head(stoneCfg(o, d), 'Pierre'); else {
        const E = { type: B.motif || 'trefle', size: d }, F = { R: 1e4, phi: 0, dx: 0, dy: -1e4, z0: 0 }, L = placeMotif(motifParts(E, mats), E, F), M = L.filter(p => p.kind !== 'gem').map(p => p.obj); L.forEach(p => p.obj.updateMatrixWorld(true));
        const geo = fuse(M), bb = new THREE.Box3().setFromBufferAttribute(geo.attributes.position); for (const p of L) bb.expandByObject(p.obj);
        const cx = (bb.min.x + bb.max.x) / 2, cz = (bb.min.z + bb.max.z) / 2; geo.translate(-cx, -bb.min.y, -cz); geo.userData.shells.forEach(q => q.M.premultiply(new THREE.Matrix4().makeTranslation(-cx, -bb.min.y, -cz)));
        const P = geo.attributes.position, ext = sg => { let b = null; for (let i = 0; i < P.count; i++) { const s = sg * P.getX(i) - 2.5 * Math.abs(P.getZ(i)); if (!b || s > b.s) b = { s, v: V(P.getX(i), P.getY(i), P.getZ(i)) }; } return b.v; };
        proto = { E, F, geo, gems: L.filter(p => p.kind === 'gem'), off: V(-cx, -bb.min.y, -cz), hx: (bb.max.x - bb.min.x) / 2, L: ext(-1), R: ext(1), stones: L.map(p => p.stone).filter(Boolean) };
      }
      const hxOf = w2(), e0 = eye(0, 1), step = (2 * w2() + 4 * e0.a + 9 * wire) / Rc, free = C.inL.th - (w2() + 2 * e0.a) / Rc - 8 * wire / Rc, most = Math.max(1, Math.floor(free * 2 / step) + 1);
      // autant de pièces que demandé ; l'espacement glisse jusqu'à ce que chaque bout de chaîne tombe sur un nombre entier de mailles
      const eA = eye(hxOf + 0.1, 1), eB = eye(-hxOf - 0.1, -1), last = th => layArc(eA, th, C.inL.loop, C.inL.th, kind, wire, Rc), first = th => layArc(C.outR.loop, C.outR.th - TAU, eB, th, kind, wire, Rc); let n = Math.min(Math.round(num(B.count, 1, 1, 9)), most), sq = 0;
      for (; n > 1; n--) {
        const sp = Math.max(step, Math.min(2 * free / (n - 1), num(B.spread, 40, 5, 170) / 180 * PI)); let done = false;
        for (let k = 0; k < 30 && !done; k++) { const q = Math.min(2 * free / (n - 1), Math.max(step * 0.8, sp * (1 + (k % 2 ? -1 : 1) * Math.ceil(k / 2) * 0.03))); if (layArc(eA, 0, eB, q, kind, wire, Rc) && last(q * (n - 1) / 2) && first(-q * (n - 1) / 2)) { sq = q; done = true; } }
        if (done) break;
      }
      info.n = n; info.max = most;
      for (let i = 0; i < n; i++) {
        const th = (i - (n - 1) / 2) * sq, id = `n${i}`, name = mid === 'pierre' ? 'Pierre' : 'Motif', h = at(th, Rc), hx = w2(), y = mid === 'pierre' ? -Math.min(hh - 0.05, 0.3) : -Math.min(hh - 0.05, 0.6); piece(id, name, mid);
        const eL = eye(-hx - 0.1, -1), eR = eye(hx + 0.1, 1);
        if (mid === 'pierre') { putHead(h, H, y - H.lowY + 0.26, name, id, i); const yl = y + 0.26; for (const [e, sg] of [[eL, -1], [eR, 1]]) { putEye(h, e, id, name); put(h, rod(V(sg * H.lowR, yl, 0), bent(V(sg * (hx + 0.1), 0, 0)), Math.max(0.35, e.r * 0.9), metal), name + ' · attache', 'shank:oeillet', id); } }
        else {
          const g = new THREE.Mesh(proto.geo, metal); g.position.y = y; put(h, g, 'Motif · corps', 'shank:motif', id);
          (i ? placeMotif(motifParts(proto.E, mats), proto.E, proto.F).filter(p => p.kind === 'gem') : proto.gems).forEach((q, j) => { const s = q.obj; s.applyMatrix4(new THREE.Matrix4().makeTranslation(proto.off.x, proto.off.y + y, proto.off.z)); put(h, s, 'Motif · pierre', `stone:b${i}m${j}`, id, 'gem'); }); stones.push(...proto.stones);
          for (const [e, sg, q] of [[eL, -1, proto.L], [eR, 1, proto.R]]) { putEye(h, e, id, name); put(h, rod(V(q.x - sg * 0.3, q.y + y, q.z), bent(V(sg * (hx + 0.1), 0, 0)), Math.max(0.35, e.r * 0.9), metal), name + ' · attache', 'shank:oeillet', id); }
        }
        nodes.push({ l: { loop: eL, th }, r: { loop: eR, th } });
      }
    }
    let ok = true, from = null;                          // du mousqueton (repart à droite de π, donc à −π) jusqu'à l'anneau
    from = { loop: C.outR.loop, th: C.outR.th - TAU }; for (const q of nodes) { ok = chain(from.loop, from.th, q.l.loop, q.l.th) && ok; from = q.r; } ok = chain(from.loop, from.th, C.inL.loop, C.inL.th) && ok; info.ok = ok;
  }
  info.links = nLinks; info.length = TAU * (rin + 1); info.chain = chainLen; group.updateMatrixWorld(true); setTarget(null);
  const castPieces = () => { const by = new Map(); for (const p of parts) { const id = owner.get(p.mesh); if (!id || !pieces.has(id)) continue; if (!by.has(id)) by.set(id, { metal: [], gems: [] }); by.get(id)[p.kind === 'gem' ? 'gems' : 'metal'].push(p); } return [...by].filter(([, q]) => q.metal.length).map(([id, q]) => ({ id, name: pieces.get(id).name, key: pieces.get(id).key && pieces.get(id).name + pieces.get(id).key, parts: q.metal, gems: q.gems, cut: null, after: [] })); };
  return { info, castPieces };
}
