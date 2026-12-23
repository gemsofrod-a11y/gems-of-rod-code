// Pesanteur et mouvement (22/12/2026, demande de Sébastien : « de la gravité qui agit, du mouvement quand on bouge les bijoux,
// quelque chose de réel au niveau des chaînes »). Une chaîne est une suite de nœuds (un par jonction de maillons) tenus à la
// longueur exacte du maillon ; une pièce qui pend est un poids au bout ; la peau repousse les deux. Position au repos = vraie
// chaînette, poids compris (un pendentif lourd tire sa chaîne en V), et la même simulation tourne en direct quand on fait
// pivoter la vue, qu'on déplace un bijou ou qu'on incline le téléphone. Unités : mm, s, masses relatives.
// Méthode : dynamique par positions, petits pas (Macklin et al., « Small Steps in Physics Simulation »).
import * as THREE from 'three';

const H = 1 / 960;                                  // pas de calcul
const GAP = 0.15;                                   // écart minimal à la peau
export const GRAVITY = 1900;                        // mm/s² : 5 fois moins que la réalité, sinon un bijou de 2 cm tremble au lieu de balancer
const VMAX = 700, SLEEP = 2.2;
const Y = new THREE.Vector3(0, 1, 0), DOWN = new THREE.Vector3(0, -1, 0);
const q0 = new THREE.Quaternion(), q1 = new THREE.Quaternion(), v0 = new THREE.Vector3(), v1 = new THREE.Vector3(), v2 = new THREE.Vector3(), v3 = new THREE.Vector3();

/** field(x, y) → { inside, front, back } (peau) ou null ; `down` : direction de la pesanteur au repos. */
export function makeWorld(field = null, down = DOWN) {
  const ropes = [], bodies = [], riders = [], D0 = down.clone().normalize(), G = D0.clone().multiplyScalar(GRAVITY);
  let awake = false, calm = 0, idle = 0, home = null, flip = false, grab = null;

  // ---------- Construction ----------
  /**
   * Chaîne. P : tracé de départ ; segs : longueur de chaque maillon ; a, b : accroches ({ at } point fixe, { rope, s } point
   * d'une autre chaîne, { body, local } point d'une pièce) ; b absent : elle pend. both : elle passe devant ET derrière l'oreille.
   */
  function rope({ key, P, segs, r, mass = 0.15, a, b = null, both = false, group = null, stiff = 0, pose = null }) {
    mass = Math.max(mass, 0.3);
    const n = segs.length + 1, cum = new Float64Array(n); for (let i = 1; i < n; i++) cum[i] = cum[i - 1] + segs[i - 1];
    const x = new Float64Array(3 * n), R = { kind: 'rope', key, n, segs, cum, L: cum[n - 1], r, x, p: new Float64Array(3 * n), v: new Float64Array(3 * n), w: new Float64Array(n).fill(1 / mass), rad: new Float64Array(n).fill(r), mass, a: null, b: null, both, group, stiff, pose, rigid: [], touch: new Uint8Array(n) };
    resample(P, x, n, cum);
    R.a = anchor(a); R.b = b ? anchor(b) : null;
    if (R.a.fix) R.w[0] = 0; if (R.b && R.b.fix) R.w[n - 1] = 0;
    Object.defineProperty(R, 'path', { get: () => pathOf(R) });
    ropes.push(R); return R;
  }
  function anchor(o) {
    if (!o) return null; if (o.at) return { fix: o.at.clone() };
    if (o.rope) { const [i, f] = locate(o.rope, o.s); return { rope: o.rope, s: o.s, i, f }; }
    return { body: o.body, local: o.local.clone() };
  }
  function locate(R, s) { let i = 0; while (i < R.n - 2 && R.cum[i + 1] < s) i++; return [i, Math.max(0, Math.min(1, (s - R.cum[i]) / (R.segs[i] || 1)))]; }
  /** Pièce qui pend (obj : origine = point d'accroche, la pièce descend en −y, face en +z). */
  function body({ key, obj, on, mass = 3, pts = null }) {
    const box = new THREE.Box3(); obj.updateMatrixWorld(true); obj.traverse(o => { if (o.isMesh) box.expandByObject(o); });
    const c = box.getCenter(new THREE.Vector3()), h = Math.max(0.8, -c.y), B = { kind: 'body', key, obj, h, w: 1 / mass, mass, a: anchor(on), c: new Float64Array(3), p: new Float64Array(3), v: new Float64Array(3), th: 0, om: 0, extra: 0, q: new THREE.Quaternion(), at: new THREE.Vector3() };
    B.pts = pts || sampleBack(obj); B.feel = feelers(B.pts); point(B.a, B.at); B.c[0] = B.at.x; B.c[1] = B.at.y - h; B.c[2] = B.at.z; orient(B);
    if (B.a.rope && !B.a.rope.b && B.a.s > B.a.rope.L - 0.01) { B.tail = true; B.a.rope.tail = B; }   // pièce du bout : résolue avec la chaîne
    // une pierre lourde au bout d'une chaîne très fine rend le calcul instable : rapport de masses borné (l'allure du mouvement ne change pas)
    if (B.a.rope) { B.mass = Math.min(mass, B.a.rope.mass * Math.min(14, 22 * Math.min(...B.a.rope.segs))); B.w = 1 / B.mass; }
    bodies.push(B); return B;
  }
  /** Pièce déjà posée à sa place (pendentif, breloque de collier…) qui balance autour de `pivot` ; `out` : côté libre (ne rentre jamais dans la peau ou le buste). */
  function swing({ key, objs, pivot, com, out = null, mass = 1, on = null }) {   // on : pièce au-dessus (boucle articulée), son point d'accroche suit
    const dir = com.clone().sub(pivot), h = Math.max(2, dir.length()); dir.normalize();
    const B = { kind: 'swing', key, objs: objs.map(o => { if (o.matrixAutoUpdate) o.updateMatrix(); return { o, m: o.matrix.clone(), auto: o.matrixAutoUpdate }; }), pivot: pivot.clone(), dir, h, out: out && out.clone().normalize(), w: 1 / mass, mass, a: on ? { body: on, local: pivot.clone().sub(on.pivot) } : { fix: pivot.clone() }, c: Float64Array.from([com.x, com.y, com.z]), p: new Float64Array(3), v: new Float64Array(3), th: 0, om: 0, q: new THREE.Quaternion(), at: pivot.clone(), feel: [], pts: [] };
    bodies.push(B); return B;
  }
  /** Pièce enfilée ou sertie sur la chaîne (repère : y le long de la chaîne, z vers soi) ; half : demi-épaisseur vers la peau, len : longueur raide. */
  function rider({ rope: R, s, obj, half = 0, len = 0, mass = 0 }) {
    const ss = Math.max(0, Math.min(R.L, s)), [i, f] = locate(R, ss); riders.push({ rope: R, s: ss, i, f, obj });
    if (mass) { const add = (k, m) => { if (R.w[k] > 0) R.w[k] = 1 / (1 / R.w[k] + m); }; add(i, mass * (1 - f)); add(i + 1, mass * f); }
    const lo = Math.max(0, ss - len / 2), hi = Math.min(R.L, ss + len / 2);
    for (let k = 0; k < R.n; k++) if (Math.abs(R.cum[k] - ss) <= Math.max(len / 2, half, R.segs[Math.min(k, R.n - 2)] * 0.6)) R.rad[k] = Math.max(R.rad[k], half);
    if (len > 0) { const [i0] = locate(R, lo), [i1, f1] = locate(R, hi), j1 = Math.min(R.n - 1, i1 + (f1 > 0 ? 1 : 0)); if (j1 - i0 >= 2) R.rigid.push([i0, j1, R.cum[j1] - R.cum[i0]]); }
  }

  // ---------- Outils ----------
  function resample(P, x, n, cum) {
    const c = [0]; for (let i = 1; i < P.length; i++) c.push(c[i - 1] + P[i].distanceTo(P[i - 1]));
    const T = c[c.length - 1] || 1, L = cum[n - 1] || 1; let j = 1;
    for (let i = 0; i < n; i++) { const s = cum[i] / L * T; while (j < P.length - 1 && c[j] < s) j++; const k = Math.max(0, Math.min(1, (s - c[j - 1]) / ((c[j] - c[j - 1]) || 1))); v0.copy(P[j - 1]).lerp(P[j], k); x[3 * i] = v0.x; x[3 * i + 1] = v0.y; x[3 * i + 2] = v0.z; }
  }
  const pathOf = R => { const P = []; for (let i = 0; i < R.n; i++) P.push(new THREE.Vector3(R.x[3 * i], R.x[3 * i + 1], R.x[3 * i + 2])); return P; };
  function at(R, i, f, out) { const a = 3 * i, b = a + 3; return out.set(R.x[a] + (R.x[b] - R.x[a]) * f, R.x[a + 1] + (R.x[b + 1] - R.x[a + 1]) * f, R.x[a + 2] + (R.x[b + 2] - R.x[a + 2]) * f); }
  function point(A, out) { return A.fix ? out.copy(A.fix) : A.rope ? at(A.rope, A.i, A.f, out) : out.copy(A.local).applyQuaternion(A.body.q).add(A.body.at); }
  function orient(B) {
    v0.set(B.c[0], B.c[1], B.c[2]).sub(B.at).normalize();
    B.q.setFromUnitVectors(B.kind === 'swing' ? B.dir : DOWN, v0);
    if (B.th) B.q.multiply(q0.setFromAxisAngle(B.kind === 'swing' ? B.dir : Y, B.th));
  }
  // sommets du dos et du pourtour de la pièce (repère de la pièce), pour le contact avec la peau
  function sampleBack(obj) {
    const all = []; obj.updateMatrixWorld(true);
    obj.traverse(o => { if (!o.isMesh || o.isInstancedMesh) return; const pos = o.geometry.attributes.position, st = Math.max(1, Math.floor(pos.count / 260)); for (let i = 0; i < pos.count; i += st) all.push(new THREE.Vector3().fromBufferAttribute(pos, i).applyMatrix4(o.matrixWorld)); });
    return all;
  }
  function feelers(pts) {
    if (!pts.length) return []; const out = new Set();
    for (let k = 0; k < 12; k++) { const a = k / 12 * 2 * Math.PI; for (const z of [-0.35, -1.6]) { let b = null, bd = -Infinity; for (const p of pts) { const d = p.x * Math.cos(a) + p.y * Math.sin(a) + p.z * z; if (d > bd) { bd = d; b = p; } } out.add(b); } }
    return [...out];
  }
  const hit = { d: 0, x: 0, y: 0, z: 0 };
  /** Enfoncement d'une sphère (centre, rayon) dans la peau ; rend la poussée (hit) ou faux. */
  function skin(x, y, z, r, both) {
    const s = field(x, y); if (!s.inside) return false;
    const f = s.front, b = s.back, df = f + r - z, db = z - (b - r); if (df <= 0 || (both && db <= 0)) return false;
    const e = 0.3, front = !both || df <= db, k = front ? 'front' : 'back', c0 = s[k];
    const g = (dx, dy) => { const t = field(x + dx, y + dy); return t.inside ? t[k] : c0; };
    const gx = (g(e, 0) - g(-e, 0)) / (2 * e), gy = (g(0, e) - g(0, -e)) / (2 * e), sg = front ? 1 : -1, l = Math.hypot(gx, gy, 1);
    const d = (front ? df : db) * Math.max(0.35, 1 / l); hit.d = d; hit.x = -sg * gx / l; hit.y = -sg * gy / l; hit.z = sg / l; return true;
  }

  // ---------- Un pas ----------
  function dist(x, i, j, L, wi, wj, mode = 0) {     // mode 0 : égalité ; 1 : au plus L ; −1 : au moins L
    const a = 3 * i, b = 3 * j, dx = x[b] - x[a], dy = x[b + 1] - x[a + 1], dz = x[b + 2] - x[a + 2], d = Math.sqrt(dx * dx + dy * dy + dz * dz), W = wi + wj;
    if (!W || d < 1e-9 || (mode > 0 && d <= L) || (mode < 0 && d >= L)) return;
    const k = (d - L) / d / W; x[a] += dx * k * wi; x[a + 1] += dy * k * wi; x[a + 2] += dz * k * wi; x[b] -= dx * k * wj; x[b + 1] -= dy * k * wj; x[b + 2] -= dz * k * wj;
  }
  /** Pousse le point (i, f) d'une chaîne de (dx, dy, dz) pondéré par les masses. */
  function push(R, i, f, dx, dy, dz) { for (const [k, g] of [[i, 1 - f], [i + 1, f]]) { const w = R.w[k] * g; R.x[3 * k] += dx * w; R.x[3 * k + 1] += dy * w; R.x[3 * k + 2] += dz * w; } }
  const wOf = (R, i, f) => R.w[i] * (1 - f) * (1 - f) + R.w[i + 1] * f * f;

  /** Accroches d'une chaîne : point fixe, pièce, ou point d'une autre chaîne (exact : la chaîne suit, sinon elles se tirent l'une l'autre). */
  function pinned(R, exact) {
    const { x, w, n } = R; for (const [A, i] of [[R.a, 0], [R.b, n - 1]]) { if (!A) continue; const q = 3 * i; point(A, v1); if (!A.rope || exact) { x[q] = v1.x; x[q + 1] = v1.y; x[q + 2] = v1.z; continue; }
      const W = w[i] + wOf(A.rope, A.i, A.f); if (!W) continue; const dx = (x[q] - v1.x) / W, dy = (x[q + 1] - v1.y) / W, dz = (x[q + 2] - v1.z) / W;
      x[q] -= dx * w[i]; x[q + 1] -= dy * w[i]; x[q + 2] -= dz * w[i]; push(A.rope, A.i, A.f, dx, dy, dz); }
  }
  function hang(B, exact) {
    point(B.a, B.at); const A = B.a, wq = A.rope && !exact ? wOf(A.rope, A.i, A.f) : 0, dx = B.c[0] - B.at.x, dy = B.c[1] - B.at.y, dz = B.c[2] - B.at.z, d = Math.hypot(dx, dy, dz) || 1e-6, k = (d - B.h) / d / (B.w + wq);
    B.c[0] -= dx * k * B.w; B.c[1] -= dy * k * B.w; B.c[2] -= dz * k * B.w; if (wq) push(A.rope, A.i, A.f, dx * k, dy * k, dz * k);
  }
  /** Longueur exacte de tous les maillons à la fois (système tridiagonal), la pièce du bout comprise. */
  const nx = [], ny = [], nz = [], cp = [], dp = [];
  function links(R, w0, wn) {
    const { x, w, n, segs, tail } = R, m = n - 1 + (tail ? 1 : 0), W = i => i === 0 ? w0 : i === n ? tail.w : i === n - 1 ? wn : w[i];
    let pw = 0, pd = 0;
    for (let k = 0; k < m; k++) {
      const a = 3 * k, T = k === n - 1; let dx, dy, dz; if (T) { dx = tail.c[0] - x[a]; dy = tail.c[1] - x[a + 1]; dz = tail.c[2] - x[a + 2]; } else { dx = x[a + 3] - x[a]; dy = x[a + 4] - x[a + 1]; dz = x[a + 5] - x[a + 2]; }
      const d = Math.sqrt(dx * dx + dy * dy + dz * dz) || 1e-9, l = T ? tail.h : segs[k]; nx[k] = dx / d; ny[k] = dy / d; nz[k] = dz / d;
      const C = Math.max(-0.4 * l, Math.min(0.4 * l, d - l)), wa = W(k), wb = W(k + 1), low = k ? -wa * (nx[k] * nx[k - 1] + ny[k] * ny[k - 1] + nz[k] * nz[k - 1]) : 0;
      const den = (wa + wb) * 1.0005 + 1e-9 - low * pw; if (k) cp[k - 1] = pw; pd = (C - low * pd) / den; dp[k] = pd;
      // pw : coefficient du suivant (calculé avec la direction du maillon suivant)
      if (k < m - 1) { const b = a + 3, S = k + 1 === n - 1; let ux, uy, uz; if (S) { ux = tail.c[0] - x[b]; uy = tail.c[1] - x[b + 1]; uz = tail.c[2] - x[b + 2]; } else { ux = x[b + 3] - x[b]; uy = x[b + 4] - x[b + 1]; uz = x[b + 5] - x[b + 2]; } const u = Math.sqrt(ux * ux + uy * uy + uz * uz) || 1e-9; pw = -wb * (nx[k] * ux + ny[k] * uy + nz[k] * uz) / u / den; cp[k] = pw; }
    }
    for (let k = m - 2; k >= 0; k--) dp[k] -= cp[k] * dp[k + 1];
    for (let k = 0; k < m; k++) {
      const a = 3 * k, la = dp[k] * W(k), lb = dp[k] * W(k + 1); x[a] += nx[k] * la; x[a + 1] += ny[k] * la; x[a + 2] += nz[k] * la;
      if (k === n - 1) { tail.c[0] -= nx[k] * lb; tail.c[1] -= ny[k] * lb; tail.c[2] -= nz[k] * lb; } else { x[a + 3] -= nx[k] * lb; x[a + 4] -= ny[k] * lb; x[a + 5] -= nz[k] * lb; }
    }
  }

  // garde-fou : si un geste très brusque laisse un maillon trop long, il suit le précédent (et la pièce du bout suit la chaîne)
  function guard() {
    for (const R of ropes) {
    const { x, w, n, segs, tail } = R, pull = (i, j, l) => { const a = 3 * i, b = 3 * j, dx = x[b] - x[a], dy = x[b + 1] - x[a + 1], dz = x[b + 2] - x[a + 2], d = Math.sqrt(dx * dx + dy * dy + dz * dz), m = l * 1.02; if (d > m) { const k = m / d; x[b] = x[a] + dx * k; x[b + 1] = x[a + 1] + dy * k; x[b + 2] = x[a + 2] + dz * k; } };
    if (R.b) for (let i = n - 2; i > 0; i--) pull(i + 1, i, segs[i]);
    for (let i = 1; i < n; i++) if (w[i] > 0) pull(i - 1, i, segs[i - 1]);
    if (tail) hang(tail, true);
  }
  }

  function sub(damp) {
    const kd = Math.exp(-damp * H); flip = !flip;
    for (const R of ropes) {
      const { x, p, v, w, n } = R; p.set(x);
      for (let i = 0; i < n; i++) if (w[i] > 0) for (let k = 0; k < 3; k++) { const q = 3 * i + k; v[q] = (v[q] + G.getComponent(k) * H) * kd; x[q] += v[q] * H; }
    }
    for (const B of bodies) { B.p.set(B.c); for (let k = 0; k < 3; k++) { const g = B.kind === 'swing' ? GRAVITY * (B.dir.getComponent(k) + (G.getComponent(k) / GRAVITY - D0.getComponent(k))) : G.getComponent(k); B.v[k] = (B.v[k] + g * H) * kd; B.c[k] += B.v[k] * H; }
      B.om = (B.om - 60 * B.th * H) * Math.exp(-(damp + 0.8) * H); B.th = Math.max(-1.4, Math.min(1.4, B.th + B.om * H)); }
    if (grab) { const R = grab.B; if (R) for (let k = 0; k < 3; k++) R.c[k] += (grab.to.getComponent(k) - R.c[k]) * 0.05; else { const a = 3 * grab.i; for (let k = 0; k < 3; k++) grab.R.x[a + k] += (grab.to.getComponent(k) - grab.R.x[a + k]) * 0.05; } }
    // accroches et longueurs : d'abord à égalité de masses (le poids passe d'une chaîne à l'autre), puis au dernier tour chaque
    // pièce se recale exactement sous la sienne — un maillon ne s'allonge jamais, même sous une pierre lourde
    for (let it = 0; it < 2; it++) {
      const last = it === 1;
      for (const B of bodies) if (!B.tail) hang(B, last);
      for (const R of ropes) {
        const { x, w, n, segs, cum } = R; pinned(R, last);
        // un maillon ne se replie pas sur le précédent ; une chaîne serpent reste souple mais ronde
        const w0 = R.a.body || (last && R.a.rope) ? 0 : w[0];
        if (!last) for (let i = 0; i < n - 2; i++) dist(x, i, i + 2, (segs[i] + segs[i + 1]) * (0.5 + 0.42 * R.stiff), i ? w[i] : w0, w[i + 2], -1);
        if (!last) for (const [i, j, l] of R.rigid) { dist(x, i, j, l, i ? w[i] : w0, w[j]); for (let m = i + 1; m < j; m++) { const t = (cum[m] - cum[i]) / l; for (let k = 0; k < 3; k++) x[3 * m + k] += ((x[3 * i + k] * (1 - t) + x[3 * j + k] * t) - x[3 * m + k]) * 0.5; } }
        links(R, w0, last && R.b && R.b.rope ? 0 : w[n - 1]);
      }
      if (last) for (const B of bodies) if (!B.tail) hang(B, true);
    }
    for (const B of bodies) { point(B.a, B.at); if (B.kind === 'swing') orient(B);
      if (B.out) { const o = B.out, s = (B.c[0] - B.at.x) * o.x + (B.c[1] - B.at.y) * o.y + (B.c[2] - B.at.z) * o.z, lim = B.dir.dot(o) * B.h; if (s < lim) { B.c[0] += (lim - s) * o.x; B.c[1] += (lim - s) * o.y; B.c[2] += (lim - s) * o.z; } }
    }
    // chaînes voisines (pompon, cascade) : elles ne se traversent pas
    const groups = {}; for (const R of ropes) if (R.group) (groups[R.group] = groups[R.group] || []).push(R);
    if (flip) for (const g of Object.values(groups)) for (let a = 0; a < g.length; a++) for (let b = a + 1; b < g.length; b++) {
      const A = g[a], B = g[b], m = Math.min(A.n, B.n), D = (A.r + B.r) * 0.85;
      for (let i = 1; i < m; i++) { const q = 3 * i, dx = B.x[q] - A.x[q], dy = B.x[q + 1] - A.x[q + 1], dz = B.x[q + 2] - A.x[q + 2], d2 = dx * dx + dy * dy + dz * dz; if (d2 >= D * D || d2 < 1e-9) continue; const d = Math.sqrt(d2), k = (d - D) / d * 0.35; A.x[q] += dx * k; A.x[q + 1] += dy * k; A.x[q + 2] += dz * k; B.x[q] -= dx * k; B.x[q + 1] -= dy * k; B.x[q + 2] -= dz * k; }
    }
    guard();
    // peau
    if (field) {
      for (const R of ropes) { const { x, p, w, n, rad, touch } = R; for (let i = 1; i < n; i++) { if (!w[i]) continue; const q = 3 * i; if (!skin(x[q], x[q + 1], x[q + 2], rad[i] + GAP, R.both)) { touch[i] = 0; continue; }
        const d = Math.min(0.6, hit.d); x[q] += hit.x * d; x[q + 1] += hit.y * d; x[q + 2] += hit.z * d; touch[i] = 1;
        // frottement : la chaîne glisse sur la peau en étant freinée
        const ax = x[q] - p[q], ay = x[q + 1] - p[q + 1], az = x[q + 2] - p[q + 2], t = ax * hit.x + ay * hit.y + az * hit.z; if (t > 0) { p[q] += hit.x * t; p[q + 1] += hit.y * t; p[q + 2] += hit.z * t; } x[q] -= (ax - t * hit.x) * 0.02; x[q + 1] -= (ay - t * hit.y) * 0.02; x[q + 2] -= (az - t * hit.z) * 0.02; } }
      if (flip) for (const B of bodies) if (B.feel.length) { orient(B); let bd = 0, bx = 0, by = 0, bz = 0, lev = 1;
        for (const f of B.feel) { v3.copy(f).applyQuaternion(B.q).add(B.at); if (skin(v3.x, v3.y, v3.z, GAP + B.extra, false) && hit.d > bd) { bd = hit.d; bx = hit.x; by = hit.y; bz = hit.z; lev = Math.max(0.35, Math.min(2, -f.y / B.h)); } }
        if (bd > 0) { const k = Math.min(0.5, bd) / lev; B.c[0] += bx * k; B.c[1] += by * k; B.c[2] += bz * k;
          // contact sans rebond : la peau arrête la pièce, elle ne la relance pas (sinon une breloque tremble sans fin)
          const o = (B.c[0] - B.p[0]) * bx + (B.c[1] - B.p[1]) * by + (B.c[2] - B.p[2]) * bz; if (o > 0) { B.p[0] += bx * o; B.p[1] += by * o; B.p[2] += bz * o; }
          if (B.a.rope && lev < 0.7) { const W = wOf(B.a.rope, B.a.i, B.a.f); if (W) push(B.a.rope, B.a.i, B.a.f, bx * bd * 0.5 / W, by * bd * 0.5 / W, bz * bd * 0.5 / W); } B.om *= 0.985; } }
    }
    guard(); if (field) for (const R of ropes) for (let i = 1; i < R.n; i++) if (R.touch[i] && R.w[i] > 0) { const q = 3 * i; if (skin(R.x[q], R.x[q + 1], R.x[q + 2], R.rad[i], R.both)) { const d = Math.min(0.2, hit.d); R.x[q] += hit.x * d; R.x[q + 1] += hit.y * d; R.x[q + 2] += hit.z * d; } }
    // vitesses
    let top = 0;
    const speed = (x, p, v, w, n) => { for (let i = 0; i < n; i++) { const a = 3 * i; if (w && !w[i]) { v[a] = v[a + 1] = v[a + 2] = 0; continue; } let s = 0; for (let k = 0; k < 3; k++) { v[a + k] = (x[a + k] - p[a + k]) / H; s += v[a + k] * v[a + k]; } s = Math.sqrt(s); if (s > VMAX) { const c = VMAX / s; v[a] *= c; v[a + 1] *= c; v[a + 2] *= c; s = VMAX; } if (s > top) top = s; } };
    for (const R of ropes) speed(R.x, R.p, R.v, R.w, R.n);
    for (const B of bodies) { speed(B.c, B.p, B.v, null, 1); top = Math.max(top, Math.abs(B.om) * 3); }
    return top;
  }

  // ---------- Cycle de vie ----------
  /** Avance de dt secondes ; renvoie faux quand tout est immobile (plus rien à redessiner). */
  function step(dt, damp = 1.5 + Math.max(0, idle - 3) * 0.9 + 5 * Math.max(0, idle - 6) ** 2) {          // l'air et les frottements finissent par tout calmer
    if (!awake && !grab) return false; idle = grab ? 0 : idle + dt;
    const n = Math.max(1, Math.min(36, Math.round(dt / H))); let top = 0; for (let i = 0; i < n; i++) top = Math.max(top, sub(damp));
    calm = top < SLEEP * 4 || still(dt) ? calm + dt : 0; if (calm > 0.5 && !grab) { awake = false; stop(); }
    pose(); return true;
  }
  // immobile à l'œil : rien n'a bougé de plus de 0,15 mm depuis un quart de seconde (un tremblement plus petit ne se voit pas)
  let mark0 = null, since = 0, quiet = false;
  function still(dt) {
    since += dt; if (since < 0.25 && mark0) return quiet; since = 0; const now = [...ropes.map(R => R.x), ...bodies.map(B => B.c)]; quiet = !!mark0 && now.every((x, k) => { const o = mark0[k]; for (let i = 0; i < x.length; i++) if (Math.abs(x[i] - o[i]) > 0.15) return false; return true; });
    mark0 = now.map(x => x.slice()); return quiet;
  }
  const stop = () => { ropes.forEach(R => R.v.fill(0)); bodies.forEach(B => { B.v.fill(0); B.om = 0; }); };
  /** Mise au repos (position d'équilibre), puis dernière vérification : aucune pièce dans la peau. */
  function settle(maxT = 2.2) {
    if (home) { grab = null; put(home); stop(); awake = false; calm = 0; pose(); return; }   // position de repos déjà connue : toujours la même
    const saveG = G.clone(); G.copy(D0).multiplyScalar(GRAVITY); grab = null;
    bodies.forEach(B => { if (B.kind === 'swing') { B.at.copy(B.pivot); B.q.identity(); v0.copy(B.dir).multiplyScalar(B.h).add(B.pivot); B.c[0] = v0.x; B.c[1] = v0.y; B.c[2] = v0.z; B.th = 0; } });
    if (ropes.length || bodies.some(B => B.kind === 'body')) for (let round = 0; round < 4; round++) {
      let still = 0; for (let t = 0; t < maxT / H / (round ? 4 : 1); t++) { const s = sub(t * H < 0.5 ? 9 : 5); still = s < SLEEP * 3 ? still + 1 : 0; if (still > 24) break; }
      let deep = false; if (field) for (const B of bodies) if (B.pts.length) { orient(B); let d = 0; for (const f of B.pts) { v3.copy(f).applyQuaternion(B.q).add(B.at); const s = field(v3.x, v3.y); if (s.inside) d = Math.max(d, s.front - v3.z); } if (d > 0.02) { B.extra += d + 0.08; deep = true; } }
      if (!deep) break;
    }
    stop(); G.copy(saveG); awake = false; calm = 0; pose(); home = take();
  }
  const take = () => [ropes.map(R => [R.x.slice(), R.v.slice()]), bodies.map(B => [B.c.slice(), B.v.slice(), B.th, B.om])];
  const put = k => { ropes.forEach((R, i) => { R.x.set(k[0][i][0]); R.v.set(k[0][i][1]); }); bodies.forEach((B, i) => { B.c.set(k[1][i][0]); B.v.set(k[1][i][1]); B.th = k[1][i][2]; B.om = k[1][i][3]; }); };
  function pose() {
    for (const B of bodies) { point(B.a, B.at); orient(B);
      if (B.kind === 'swing') { v1.copy(B.pivot).applyQuaternion(B.q); v2.copy(B.at).sub(v1); M1.makeRotationFromQuaternion(B.q).setPosition(v2); B.objs.forEach(({ o, m }) => { M2.multiplyMatrices(M1, m); if (o.matrixAutoUpdate) M2.decompose(o.position, o.quaternion, o.scale); o.matrix.copy(M2); o.matrixWorldNeedsUpdate = true; }); }
      else { B.obj.position.copy(B.at); B.obj.quaternion.copy(B.q); } }
    for (const R of ropes) R.pose && R.pose(R);
    for (const r of riders) { at(r.rope, r.i, r.f, r.obj.position); frameAt(r.rope, r.i, r.f, r.obj.quaternion); }
  }
  const M1 = new THREE.Matrix4(), M2 = new THREE.Matrix4(), ex = new THREE.Vector3(), ey = new THREE.Vector3(), ez = new THREE.Vector3();
  /** Repère d'une pièce enfilée : y = tangente, z = face (vers soi, ou selon la peau quand elle y repose). */
  function frameAt(R, i, f, q) {
    const a = 3 * Math.max(0, i - (f < 0.25 && i > 0 ? 1 : 0)), b = 3 * Math.min(R.n - 1, i + (f > 0.75 ? 2 : 1)); ey.set(R.x[b] - R.x[a], R.x[b + 1] - R.x[a + 1], R.x[b + 2] - R.x[a + 2]).normalize();
    ez.set(0, 0, 1); if (field && R.touch[i] && skin(R.x[3 * i], R.x[3 * i + 1], R.x[3 * i + 2], R.rad[i] + 1, R.both)) ez.set(hit.x, hit.y, hit.z);
    ez.addScaledVector(ey, -ez.dot(ey)); if (ez.lengthSq() < 0.02) ez.set(0, 1, 0).addScaledVector(ey, -ey.y); ez.normalize(); ex.crossVectors(ey, ez); M1.makeBasis(ex, ey, ez); q.setFromRotationMatrix(M1);
  }

  // ---------- Mouvement ----------
  /** Le bijou tourne de dw (rad/s de variation) autour de C : ce qui pend prend du retard. */
  function kick(dw, C, gain = 1) {
    if (dw.lengthSq() < 1e-7) return; awake = true; calm = idle = 0;
    const add = (x, v, i) => { v0.set(x[i] - C.x, x[i + 1] - C.y, x[i + 2] - C.z); v1.crossVectors(dw, v0).multiplyScalar(-gain); const l = v1.length(); if (l > 260) v1.multiplyScalar(260 / l); v[i] += v1.x; v[i + 1] += v1.y; v[i + 2] += v1.z; };
    for (const R of ropes) for (let i = 0; i < R.n; i++) if (R.w[i] > 0) add(R.x, R.v, 3 * i);
    for (const B of bodies) { add(B.c, B.v, 0); B.om -= dw.dot(D0) * -0.6 * gain; }
  }
  /** Pesanteur inclinée (téléphone penché) : dir unitaire. */
  function gravity(dir) { v0.copy(dir).normalize().multiplyScalar(GRAVITY); if (v0.distanceTo(G) < GRAVITY * 0.012) return; G.copy(v0); awake = true; calm = idle = 0; }
  /** Pichenette sur ce qui est touché. */
  function poke(p, dir, power = 170) { let any = false; for (const R of ropes) for (let i = 0; i < R.n; i++) { const a = 3 * i, d = Math.hypot(R.x[a] - p.x, R.x[a + 1] - p.y, R.x[a + 2] - p.z); if (R.w[i] > 0 && d < 9) { const k = power * (1 - d / 9); R.v[a] += dir.x * k; R.v[a + 1] += dir.y * k; R.v[a + 2] += dir.z * k; any = true; } }
    for (const B of bodies) if (Math.hypot(B.c[0] - p.x, B.c[1] - p.y, B.c[2] - p.z) < B.h + 6) { B.v[0] += dir.x * power; B.v[1] += dir.y * power; B.v[2] += dir.z * power; B.om += 3; any = true; } if (any) { awake = true; calm = idle = 0; } return any; }
  /** Attrape le point le plus proche (maillon ou pièce) ; drag(p) le tire, drop() le lâche. */
  function hold(p) {
    let best = null, bd = 7; for (const R of ropes) for (let i = 1; i < R.n; i++) if (R.w[i] > 0) { const d = Math.hypot(R.x[3 * i] - p.x, R.x[3 * i + 1] - p.y, R.x[3 * i + 2] - p.z); if (d < bd) { bd = d; best = { R, i }; } }
    for (const B of bodies) if (B.kind === 'body') { const d = Math.hypot(B.c[0] - p.x, B.c[1] - p.y, B.c[2] - p.z) - B.h * 0.6; if (d < bd) { bd = d; best = { B }; } }
    if (!best) return false; grab = { ...best, to: p.clone() }; awake = true; calm = idle = 0; return true;
  }
  const drag = p => { if (grab) grab.to.copy(p); }, drop = () => { grab = null; calm = 0; awake = true; };

  // ---------- Reconstruction (curseur, déplacement) : le mouvement continue d'une version à l'autre ----------
  const endAt = (A, out) => point(A, out).toArray();
  function state() { const m = new Map(); for (const R of ropes) m.set(R.key, { P: pathOf(R), a: endAt(R.a, v0), b: R.b ? endAt(R.b, v0) : null }); for (const B of bodies) { point(B.a, B.at); m.set(B.key, { off: [B.c[0] - B.at.x, B.c[1] - B.at.y, B.c[2] - B.at.z], at: B.at.toArray(), v: [...B.v], th: B.th, om: B.om }); } return m; }
  const knows = m => ropes.every(R => m.has(R.key)) && bodies.every(B => m.has(B.key));
  /** Repart de la position précédente : la chaîne suit son accroche, son extrémité traîne, puis elle balance. */
  function restore(m) {
    for (const R of ropes) { const o = m.get(R.key); if (!o || !!o.b !== !!R.b) continue; point(R.a, v1); const dA = v1.clone().sub(v0.fromArray(o.a)), dB = R.b ? point(R.b, v1).clone().sub(v0.fromArray(o.b)) : null; if (dA.length() > 25 || (dB && dB.length() > 25)) continue;
      resample(o.P, R.x, R.n, R.cum); for (let i = 0; i < R.n; i++) { const t = R.cum[i] / R.L, ka = dB ? 1 - t : Math.exp(-3 * t); for (let k = 0; k < 3; k++) R.x[3 * i + k] += dA.getComponent(k) * ka + (dB ? dB.getComponent(k) * t : 0); } R.v.fill(0); }
    for (const B of bodies) { const o = m.get(B.key); if (!o) continue; point(B.a, B.at); const l = Math.hypot(...o.off) || 1; v1.copy(B.at).sub(v0.fromArray(o.at)); if (v1.length() > 25) continue; const lag = B.a.fix ? Math.min(0.8, 0.2 * B.h / (v1.length() || 1)) : 0;   // l'accroche a bougé : la pièce traîne de 11° au plus (changer la pierre d'un pendentif ne le fait plus basculer)
      for (let k = 0; k < 3; k++) { B.c[k] = B.at.getComponent(k) + o.off[k] / l * B.h - v1.getComponent(k) * lag; B.v[k] = o.v[k]; } B.th = o.th; B.om = o.om; }
    awake = true; calm = idle = 0; pose();
  }
  /** Exécute fn sur la position de repos, puis reprend le mouvement où il en était. */
  function atRest(fn) { if (!awake) return fn(); const keep = take(), c = calm, g = grab; settle(); try { return fn(); } finally { put(keep); awake = true; calm = c; grab = g; pose(); } }
  const mark = () => [ropes.length, bodies.length, riders.length], reset = m => { ropes.length = m[0]; bodies.length = m[1]; riders.length = m[2]; };
  return { rope, body, swing, rider, step, settle, pose, kick, gravity, poke, hold, drag, drop, state, restore, knows, atRest, mark, reset, frameAt, at, ropes, bodies, riders, get awake() { return awake || !!grab; }, get empty() { return !ropes.length && !bodies.length; }, wake() { awake = true; calm = idle = 0; } };
}
