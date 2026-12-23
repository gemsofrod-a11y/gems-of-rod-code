// Trajet de la lumière dans la pierre : rayons calculés facette par facette.
import { THREE } from './gem.js';
export function traceRay(planes, o, d, n, max = 7) {
  const v = (a) => new THREE.Vector3(...a); let p = v(o), q = v(d).normalize(), t0 = -1e9, f = -1; const seg = [];
  for (let i = 0; i < planes.length; i++) { const N = v(planes[i]), dn = N.dot(q), k = planes[i][3] - N.dot(p); if (dn < -1e-7 && k / dn > t0) { t0 = k / dn; f = i; } }
  if (f < 0) return null; const e = p.clone().addScaledVector(q, t0); for (const pl of planes) if (v(pl).dot(e) > pl[3] + 1e-4) return null;
  seg.push({ a: p, b: e, w: 1, kind: 'in' }); let N = v(planes[f]), c = -N.dot(q); q = q.multiplyScalar(1 / n).addScaledVector(N, c / n - Math.sqrt(1 - (1 - c * c) / (n * n))); p = e; let last = f, w = 1;
  for (let b = 0; b < max && w > 0.04; b++) {
    let t = 1e9, g = -1; for (let i = 0; i < planes.length; i++) { if (i === last) continue; const M = v(planes[i]), dn = M.dot(q); if (dn > 1e-6) { const u = (planes[i][3] - M.dot(p)) / dn; if (u < t) { t = u; g = i; } } }
    const h = p.clone().addScaledVector(q, t), M = v(planes[g]), a = M.dot(q), k = 1 - n * n * (1 - a * a); seg.push({ a: p, b: h, w, kind: 'inside' });
    if (k > 0) { const s = Math.sqrt(k), r1 = (n * a - s) / (n * a + s), r2 = (n * s - a) / (n * s + a), R = (r1 * r1 + r2 * r2) / 2, out = q.clone().multiplyScalar(n).addScaledVector(M, s - n * a); seg.push({ a: h, b: h.clone().addScaledVector(out, 0.85), w: w * (1 - R), kind: out.y > 0.35 ? 'back' : 'leak' }); w *= R; }
    q = q.clone().addScaledVector(M, -2 * a); p = h; last = g;
  }
  return seg;
}
const COL = { in: 0xfff6dc, inside: 0xffdf8a, back: 0xffd25e, leak: 0xff4a5c };
export function rayMeshes(seg, r = 0.012) {
  const g = new THREE.Group();
  for (const s of seg) { const L = s.a.distanceTo(s.b); if (s.w < 0.06 || L < 1e-3) continue; for (const [k, o] of [[1, 0.95], [3.2, 0.22], [7, 0.07]]) { const m = new THREE.Mesh(new THREE.CylinderGeometry(r * k, r * k, L, 12, 1, true), new THREE.MeshBasicMaterial({ color: COL[s.kind], transparent: true, opacity: o * Math.min(1, 0.25 + s.w), blending: THREE.AdditiveBlending, depthTest: false, depthWrite: false, toneMapped: false })); m.position.copy(s.a).lerp(s.b, 0.5); m.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), s.b.clone().sub(s.a).normalize()); m.renderOrder = 5; g.add(m); } }
  return g;
}
export function edges(faces, color = 0xe8c678, opacity = 0.55) { const p = []; for (const f of faces) f.points.forEach((a, i) => { const b = f.points[(i + 1) % f.points.length]; p.push(a.x, a.y, a.z, b.x, b.y, b.z); }); return new THREE.LineSegments(new THREE.BufferGeometry().setAttribute('position', new THREE.Float32BufferAttribute(p, 3)), new THREE.LineBasicMaterial({ color, transparent: true, opacity, depthTest: false, toneMapped: false })); }
