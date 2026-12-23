// Briques géométriques communes (corps, chatons, motifs, chevalière). Unités mm.
// Tous les maillages produits sont fermés (étanches) : la fusion manifold du STL de fonte en dépend.
import * as THREE from 'three';
import { mergeVertices, mergeGeometries } from 'three/examples/jsm/utils/BufferGeometryUtils.js';
// Balayage autour de Z. f(θ) -> { r, a, b, z, dx, dy } ; ouvert entre th0 et th1 (bouts fermés) ou fermé.
// ---------- Profils de corps (u le long du doigt, v radial ; t ∈ [0, 2π[, v > 0 = extérieur) ----------
export function profilePt(name, t, a, b) {
  const c = Math.cos(t), s = Math.sin(t), se = e => [a * Math.sign(c) * Math.abs(c) ** (2 / e), b * Math.sign(s) * Math.abs(s) ** (2 / e)];
  switch (name) {
    case 'rond': return se(2);
    case 'carre': return se(9);
    case 'facette': { const st = Math.PI / 3, i = Math.floor(t / st), f = t / st - i, k0 = i * st, k1 = k0 + st; return [a * (Math.cos(k0) * (1 - f) + Math.cos(k1) * f), b * (Math.sin(k0) * (1 - f) + Math.sin(k1) * f)]; }   // hexagone : six pans plats
    case 'plat': return se(10);
    case 'demi-jonc': return s >= 0 ? [a * Math.sign(c) * Math.abs(c) ** 0.8, -b + 2 * b * s ** 0.9] : [a * Math.sign(c) * Math.abs(c) ** 0.2, -b];
    case 'couteau': return s >= 0 ? [a * Math.sign(c) * Math.abs(c) ** 0.3, -b + 2 * b * (0.3 + 0.7 * (1 - Math.abs(c))) * Math.min(1, s * 6)] : [a * Math.sign(c) * Math.abs(c) ** 0.2, -b];
    default: return se(3.2);     // confort
  }
}

/** Point du profil, aplani vers « plat » de `flat` (0 à 1) : là où un rang de pierres est posé. */
export function profileMix(name, t, a, b, flat = 0) { const p = profilePt(name, t, a, b); if (!flat) return p; const q = profilePt('plat', t, a, b); return [p[0] + (q[0] - p[0]) * flat, p[1] + (q[1] - p[1]) * flat]; }
/** Hauteur du dessus du profil au décalage z (borné à la largeur) : [z, hauteur], interpolée entre deux points. */
export function profileAt(name, z, { a, b, flat = 0 }) {
  const zc = Math.max(-a * 0.97, Math.min(a * 0.97, z)); let lo = 0, hi = Math.PI;      // u décroît de +a à −a quand t va de 0 à π
  for (let i = 0; i < 26; i++) { const m = (lo + hi) / 2; if (profileMix(name, m, a, b, flat)[0] > zc) lo = m; else hi = m; }
  return [zc, profileMix(name, (lo + hi) / 2, a, b, flat)[1]];
}

export function sweep(f, profile, { th0 = -Math.PI, th1 = Math.PI, closed = true, N = 260, M = 32 } = {}) {
  const pos = [], idx = [], n = closed ? N : N + 1;
  for (let i = 0; i < n; i++) {
    const th = th0 + i / N * (th1 - th0), p = f(th), rx = Math.sin(th), ry = Math.cos(th);
    for (let j = 0; j < M; j++) { const [u, v] = profileMix(profile, j / M * 2 * Math.PI, p.a, p.b, p.flat); const R = p.r + v; pos.push(rx * R + (p.dx || 0), ry * R + (p.dy || 0), p.z + u); }
  }
  const rows = closed ? N : N;
  for (let i = 0; i < rows; i++) for (let j = 0; j < M; j++) {
    const i1 = closed ? (i + 1) % N : i + 1;
    const a = i * M + j, b = i1 * M + j, c = i1 * M + (j + 1) % M, d = i * M + (j + 1) % M;
    idx.push(a, b, c, a, c, d);
  }
  if (!closed) for (const [row, flip] of [[0, true], [N, false]]) {    // bouchons aux deux bouts
    let cx = 0, cy = 0, cz = 0; for (let j = 0; j < M; j++) { cx += pos[(row * M + j) * 3]; cy += pos[(row * M + j) * 3 + 1]; cz += pos[(row * M + j) * 3 + 2]; }
    const k = pos.length / 3; pos.push(cx / M, cy / M, cz / M);
    for (let j = 0; j < M; j++) { const a = row * M + j, b = row * M + (j + 1) % M; flip ? idx.push(k, a, b) : idx.push(k, b, a); }
  }
  const g = new THREE.BufferGeometry();
  g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3)); g.setIndex(idx); g.computeVertexNormals();
  return g;
}

export function rod(a, b, r, mat) {
  const g = new THREE.Group(), d = b.clone().sub(a), L = d.length();
  const c = new THREE.Mesh(new THREE.CylinderGeometry(r, r, L, 14, 1), mat);
  c.position.copy(a).add(b).multiplyScalar(0.5); c.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), d.normalize());
  g.add(c, ball(a, r, mat), ball(b, r, mat));
  return g;
}
export function ball(p, r, mat) { const m = new THREE.Mesh(new THREE.SphereGeometry(r, 16, 12), mat); m.position.copy(p); return m; }
// Tube le long d'une courbe ; ouvert, ses deux bouts sont bouchés (maillage étanche pour l'impression).
export function tube(pts, r, mat, closed = false) {
  const curve = new THREE.CatmullRomCurve3(pts, closed), T = Math.max(48, pts.length * 4), R = 12;
  const g = new THREE.TubeGeometry(curve, T, r, R, closed);
  if (!closed) {
    const pos = Array.from(g.attributes.position.array), idx = Array.from(g.index.array);
    for (const [ring, flip] of [[0, true], [T, false]]) {
      const c = curve.getPointAt(ring ? 1 : 0), k = pos.length / 3; pos.push(c.x, c.y, c.z);
      for (let j = 0; j < R; j++) { const a = ring * (R + 1) + j, b = a + 1; flip ? idx.push(k, a, b) : idx.push(k, b, a); }
    }
    const h = new THREE.BufferGeometry(); h.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3)); h.setIndex(idx); h.computeVertexNormals();
    return new THREE.Mesh(h, mat);
  }
  return new THREE.Mesh(g, mat);
}
export const smooth = x => { x = Math.min(1, Math.max(0, x)); return x * x * (3 - 2 * x); };

// Muret fermé (serti clos) suivant un contour 3D au même y, de y0 à y1, épaisseur e vers l'extérieur.
// from/to : portion du contour (demi-clos).
export function wall(ring, e, y0, y1, mat, from = 0, to = 1, lip = 0) {
  const n = ring.length, a = Math.round(from * n), b = Math.round(to * n), full = from === 0 && to === 1;
  const pos = [], idx = [], out = (i) => { const p = ring[(i + n) % n], q = ring[(i + 1) % n], o = ring[(i - 1 + n) % n]; const tx = q.x - o.x, tz = q.z - o.z, l = Math.hypot(tx, tz) || 1; return [tz / l, -tx / l]; };
  const cnt = full ? n : b - a + 1;
  for (let k = 0; k < cnt; k++) {
    const i = a + k, p = ring[i % n], [nx, nz] = out(i);
    const sg = Math.sign(nx * p.x + nz * p.z) || 1;      // normale vers l'extérieur
    const ox = nx * sg, oz = nz * sg;
    pos.push(p.x - ox * lip, y1, p.z - oz * lip, p.x, y0, p.z, p.x + ox * e, y0, p.z + oz * e, p.x + ox * e, y1, p.z + oz * e);
  }
  const segs = full ? n : cnt - 1;
  for (let k = 0; k < segs; k++) for (let q = 0; q < 4; q++) {
    const k1 = (k + 1) % cnt, p0 = k * 4 + q, p1 = k * 4 + (q + 1) % 4, q0 = k1 * 4 + q, q1 = k1 * 4 + (q + 1) % 4;
    idx.push(p0, q0, p1, p1, q0, q1);
  }
  if (!full) for (const [k, flip] of [[0, true], [cnt - 1, false]]) { const s = k * 4; flip ? idx.push(s, s + 1, s + 2, s, s + 2, s + 3) : idx.push(s, s + 2, s + 1, s, s + 3, s + 2); }
  const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3)); g.setIndex(idx); g.computeVertexNormals();
  return new THREE.Mesh(orient(g), mat);
}

// Contour décalé de δ mm (vers l'extérieur) d'un contour 3D plan.
export function offsetRing(ring, d, y) {
  const n = ring.length;
  return ring.map((p, i) => {
    const q = ring[(i + 1) % n], o = ring[(i - 1 + n) % n], tx = q.x - o.x, tz = q.z - o.z, l = Math.hypot(tx, tz) || 1;
    let nx = tz / l, nz = -tx / l; if (nx * p.x + nz * p.z < 0) { nx = -nx; nz = -nz; }
    return new THREE.Vector3(p.x + nx * d, y, p.z + nz * d);
  });
}
// Points répartis à pas constant (abscisse curviligne) sur un contour fermé.
export function along(ring, step) {
  const n = ring.length, seg = ring.map((p, i) => p.distanceTo(ring[(i + 1) % n])), total = seg.reduce((a, b) => a + b, 0);
  const count = Math.max(3, Math.floor(total / step)), out = [];
  for (let k = 0; k < count; k++) {
    let s = k / count * total, i = 0; while (s > seg[i]) { s -= seg[i]; i++; }
    out.push(ring[i].clone().lerp(ring[(i + 1) % n], s / seg[i]));
  }
  return out;
}

// Remet les faces d'un maillage fermé à l'endroit (normales vers l'extérieur, volume positif) :
// la fusion manifold traiterait un solide retourné comme un trou.
export function orient(g) {
  const p = g.attributes.position, ix = g.index.array, a = new THREE.Vector3(), b = new THREE.Vector3(), c = new THREE.Vector3();
  let vol = 0;
  for (let i = 0; i < ix.length; i += 3) { a.fromBufferAttribute(p, ix[i]); b.fromBufferAttribute(p, ix[i + 1]); c.fromBufferAttribute(p, ix[i + 2]); vol += a.dot(b.clone().cross(c)); }
  if (vol < 0) { for (let i = 0; i < ix.length; i += 3) { const t = ix[i + 1]; ix[i + 1] = ix[i + 2]; ix[i + 2] = t; } g.index.needsUpdate = true; g.computeVertexNormals(); }
  return g;
}

// Maillage indexé, sommets soudés (ExtrudeGeometry, TextGeometry… livrent des faces séparées).
export function solidify(geo) {
  const g = geo.index ? geo.toNonIndexed() : geo.clone();
  for (const k of Object.keys(g.attributes)) if (k !== 'position') g.deleteAttribute(k);
  const m = mergeVertices(g, 1e-4); m.computeVertexNormals(); return m;
}
// Tranches successives de même nombre de points (bas → haut), fermées par deux éventails.
export function loft(rings, mat) {
  const n = rings[0].length, pos = [], idx = [];
  rings.forEach(r => r.forEach(p => pos.push(p.x, p.y, p.z)));
  for (let k = 0; k < rings.length - 1; k++) for (let i = 0; i < n; i++) {
    const a = k * n + i, b = k * n + (i + 1) % n, c = (k + 1) * n + (i + 1) % n, d = (k + 1) * n + i;
    idx.push(a, b, c, a, c, d);
  }
  for (const [k, flip] of [[0, true], [rings.length - 1, false]]) {
    const r = rings[k], c = r.reduce((s, p) => s.add(p), new THREE.Vector3()).multiplyScalar(1 / n), ci = pos.length / 3; pos.push(c.x, c.y, c.z);
    for (let i = 0; i < n; i++) { const a = k * n + i, b = k * n + (i + 1) % n; flip ? idx.push(ci, b, a) : idx.push(ci, a, b); }
  }
  const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3)); g.setIndex(idx); g.computeVertexNormals();
  orient(g);
  return mat ? new THREE.Mesh(g, mat) : g;
}


// Perlage (millegrain) : petites billes posées à intervalle régulier le long d'un contour fermé (3D).
// Billes disjointes (pas 2,3 × r) réunies en un seul maillage : chacune reste un solide fermé pour la fusion.
export function beads(ring, r, mat, step = 2.3) {
  const pts = along(ring, r * step), geos = pts.map(p => new THREE.SphereGeometry(r, 10, 8).translate(p.x, p.y, p.z));
  const g = mergeGeometries(geos); g.computeVertexNormals();
  return new THREE.Mesh(g, mat);
}
