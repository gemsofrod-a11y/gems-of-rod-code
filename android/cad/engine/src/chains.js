// Chaînes de bijouterie, maillon par maillon (22/12/2026). Chaque modèle est un motif qui se répète : la longueur de chaque
// segment (un nœud de physics.js entre deux segments) et les pièces posées dessus (maillon, boule, cube…), avec leur roulis
// autour de la chaîne. Deux maillons d'une vraie chaîne sont tournés d'un quart de tour l'un par rapport à l'autre, chacun à
// 45° de l'œil : on voit donc toujours le trou des deux. Le fil garde son épaisseur partout (un tore étiré l'épaississait aux bouts).
import * as THREE from 'three';

export const EAR_CHAINS = [['fine', 'Forçat fine'], ['forcat', 'Forçat'], ['gourmette', 'Gourmette'], ['figaro', 'Figaro'], ['venitienne', 'Vénitienne'],
  ['serpent', 'Serpent'], ['corde', 'Corde'], ['boules', 'Boules'], ['satellite', 'Satellite (boules espacées)'], ['trombone', 'Trombone']];
const cache = new Map();
const keep = (k, f) => { if (!cache.has(k)) { const g = f(); g.userData.keep = true; cache.set(k, g); } return cache.get(k); };
/** Maillon : fil rond de rayon w le long d'un ovale (n = 2) ou d'un rectangle arrondi (n > 2), dans le plan xy, long selon x. */
function link(rx, ry, w, n = 2.3) {
  const P = []; for (let i = 0; i < 44; i++) { const t = i / 44 * 2 * Math.PI, c = Math.cos(t), s = Math.sin(t); P.push(new THREE.Vector3(Math.sign(c) * Math.abs(c) ** (2 / n) * rx, Math.sign(s) * Math.abs(s) ** (2 / n) * ry, 0)); }
  return new THREE.TubeGeometry(new THREE.CatmullRomCurve3(P, true), 44, w, 10, true);
}
function box(len, wd, dp) {                          // maille vénitienne : petit cadre carré plié
  const s = new THREE.Shape(), a = len / 2, b = wd / 2, t = wd * 0.2; s.moveTo(-a, -b); s.lineTo(a, -b); s.lineTo(a, b); s.lineTo(-a, b); s.closePath();
  const h = new THREE.Path(); h.moveTo(-a + t, -b + t); h.lineTo(-a + t, b - t); h.lineTo(a - t, b - t); h.lineTo(a - t, -b + t); h.closePath(); s.holes.push(h);
  const g = new THREE.ExtrudeGeometry(s, { depth: dp - 0.26, bevelEnabled: true, bevelThickness: 0.13, bevelSize: 0.07, bevelOffset: -0.05, bevelSegments: 4 }); g.translate(0, 0, -(dp - 0.26) / 2); return g;
}
const lathe = (pts, seg = 20) => new THREE.LatheGeometry(pts.map(([r, x]) => new THREE.Vector2(r, x)), seg).rotateZ(-Math.PI / 2);
const Q = Math.PI / 4;
/** Modèle d'une chaîne à la grosseur k : { segs(i) longueur du segment i, bits(i) pièces du segment i, r rayon hors tout, stiff }. */
export function chainDef(id, k = 1) {
  const S = (rx, ry, w) => { const g = keep(`l|${rx}|${ry}|${w}`, () => link(rx, ry, w)); return { g, len: 2 * (rx - w) }; };
  const alt = (L, a = Q) => ({ segs: () => L.len * k, bits: i => [{ g: L.g, at: 0.5, roll: i % 2 ? a : -a }], stiff: 0 });
  let d;
  switch (id) {
    case 'forcat': d = { ...alt(S(0.92, 0.62, 0.17)), r: 0.79, w: 0.17 }; break;
    case 'trombone': d = { ...alt({ g: keep('tr', () => link(1.85, 0.62, 0.16, 5)), len: 2 * (1.85 - 0.16) }), r: 0.78, w: 0.16 }; break;
    case 'gourmette': d = { ...alt({ g: keep('go', () => link(0.98, 0.7, 0.2)), len: 1.5 }, 0.55), r: 0.6, w: 0.2 }; break;
    case 'figaro': { const a = keep('fi1', () => link(1.75, 0.66, 0.19)), b = keep('fi2', () => link(0.85, 0.62, 0.19)); const L = i => i % 4 ? 1.3 : 3.08;
      d = { segs: i => L(i) * k, bits: i => [{ g: i % 4 ? b : a, at: 0.5, roll: i % 2 ? 0.5 : -0.5 }], r: 0.6, w: 0.19, stiff: 0 }; break; }
    case 'venitienne': d = { segs: () => 0.62 * k, bits: i => [{ g: keep('ve', () => box(0.92, 0.86, 0.46)), at: 0.5, roll: i % 2 ? Math.PI / 2 : 0 }], r: 0.45, w: 0.2, stiff: 0.3 }; break;
    case 'serpent': { const g = keep('se', () => lathe([[0.01, -0.2], [0.4, -0.2], [0.52, -0.11], [0.55, 0], [0.52, 0.11], [0.4, 0.2], [0.01, 0.2]]));
      d = { segs: () => 0.9 * k, bits: () => [1 / 6, 0.5, 5 / 6].map(at => ({ g, at, roll: 0 })), r: 0.55, w: 0.3, stiff: 0.86, smooth: true }; break; }
    case 'corde': { const g = keep('co', () => link(0.46, 0.42, 0.13).rotateX(0.2).rotateY(0.95)); let n = 4;
      d = { segs: () => 0.8 * k, bits: i => [0, 1, 2, 3].map(j => ({ g, at: (j + 0.5) / n, roll: (i * n + j) * (Math.PI + 0.42) })), r: 0.58, w: 0.25, stiff: 0.6, smooth: true }; break; }
    case 'boules': { const g = keep('bo', () => { const p = [[0.01, -0.6], [0.13, -0.6], [0.13, -0.44]]; for (let a = -70; a <= 70; a += 10) p.push([0.46 * Math.cos(a * Math.PI / 180), 0.46 * Math.sin(a * Math.PI / 180)]); p.push([0.13, 0.44], [0.13, 0.6], [0.01, 0.6]); return lathe(p); });
      d = { segs: () => 1.08 * k, bits: () => [{ g, at: 0.5, roll: 0 }], r: 0.46, w: 0.3, stiff: 0.35 }; break; }
    case 'satellite': { const L = S(0.62, 0.43, 0.12), b = keep('sa', () => new THREE.SphereGeometry(0.72, 22, 16));
      d = { segs: i => (i % 7 === 3 ? 1.42 : L.len) * k, bits: i => i % 7 === 3 ? [{ g: b, at: 0.5, roll: 0 }] : [{ g: L.g, at: 0.5, roll: i % 2 ? Q : -Q }], r: 0.72, w: 0.13, stiff: 0 }; break; }
    default: d = { ...alt(S(0.64, 0.44, 0.125)), r: 0.56, w: 0.125 };
  }
  return { ...d, r: d.r * k, k, mass: Math.max(0.05, d.w * d.w * 10 * k * k * k) };
}
/** Segments d'une chaîne de longueur demandée L : un nombre entier de maillons (jamais plus court si exact = false). */
export function segsFor(def, L, atLeast = false) {
  const s = []; let t = 0; for (let i = 0; i < 2000; i++) { const l = def.segs(i); if (atLeast ? t >= L : t + l / 2 > L) break; s.push(l); t += l; }
  if (s.length < 2) while (s.length < 2) s.push(def.segs(s.length)); return s;
}
/** Maillages d'une chaîne (un par sorte de pièce) et leur mise en place à chaque image ; skip(s) : longueurs cachées par une pièce enfilée. */
export function chainMeshes(def, n, metal, skip = () => false, cum = null) {
  const by = new Map(); let s = 0;
  for (let i = 0; i < n; i++) { const l = def.segs(i); for (const b of def.bits(i)) { const L = cum ? cum[i] + l * b.at : s + l * b.at; if (skip(L)) continue; if (!by.has(b.g)) by.set(b.g, []); by.get(b.g).push({ i, at: b.at, roll: b.roll }); } s += l; }
  const list = [...by].map(([g, bits]) => { const m = new THREE.InstancedMesh(g, metal, bits.length); m.frustumCulled = false; return { m, bits }; });
  const t = new THREE.Vector3(), y = new THREE.Vector3(), z = new THREE.Vector3(), p = new THREE.Vector3(), a = new THREE.Vector3(), b = new THREE.Vector3(), M = new THREE.Matrix4(), K = new THREE.Vector3(def.k, def.k, def.k), N = [];
  const pose = R => {
    const x = R.x;
    // face de la chaîne : vers soi, transportée de proche en proche là où elle file dans l'axe de l'œil (passage sous le lobe)
    for (let i = 0; i < R.n - 1; i++) { t.set(x[3 * i + 3] - x[3 * i], x[3 * i + 4] - x[3 * i + 1], x[3 * i + 5] - x[3 * i + 2]).normalize(); z.set(0, 0, 1).addScaledVector(t, -t.z); const k = z.length();
      if (i && k < 0.6) { a.copy(N[i - 1]).addScaledVector(t, -t.dot(N[i - 1])).normalize(); z.addScaledVector(a, (0.6 - k) * 3 * (z.dot(a) < 0 ? 1.6 : 1)); }
      if (z.lengthSq() < 1e-4) z.set(1, 0, 0).addScaledVector(t, -t.x); (N[i] = N[i] || new THREE.Vector3()).copy(z.normalize()); }
    for (const { m, bits } of list) {
      bits.forEach(({ i, at, roll }, j) => {
        const q = 3 * i; a.set(x[q], x[q + 1], x[q + 2]); b.set(x[q + 3], x[q + 4], x[q + 5]); t.copy(b).sub(a);
        if (def.smooth) {                            // serpent, corde : courbe continue d'un nœud à l'autre (Catmull-Rom)
          const h = 3 * Math.max(0, i - 1), e = 3 * Math.min(R.n - 1, i + 2), u = at, u2 = u * u, u3 = u2 * u;
          const cr = (p0, p1, p2, p3) => 0.5 * (2 * p1 + (p2 - p0) * u + (2 * p0 - 5 * p1 + 4 * p2 - p3) * u2 + (3 * p1 - p0 - 3 * p2 + p3) * u3), dr = (p0, p1, p2, p3) => 0.5 * ((p2 - p0) + 2 * (2 * p0 - 5 * p1 + 4 * p2 - p3) * u + 3 * (3 * p1 - p0 - 3 * p2 + p3) * u2);
          p.set(cr(x[h], a.x, b.x, x[e]), cr(x[h + 1], a.y, b.y, x[e + 1]), cr(x[h + 2], a.z, b.z, x[e + 2])); t.set(dr(x[h], a.x, b.x, x[e]), dr(x[h + 1], a.y, b.y, x[e + 1]), dr(x[h + 2], a.z, b.z, x[e + 2]));
        } else p.copy(a).lerp(b, at);
        t.normalize(); z.copy(N[i]).addScaledVector(t, -t.dot(N[i])).normalize(); if (roll) z.applyAxisAngle(t, roll); y.crossVectors(z, t);
        M.makeBasis(t, y, z).scale(K); M.setPosition(p); m.setMatrixAt(j, M);
      });
      m.instanceMatrix.needsUpdate = true; m.boundingSphere = null; m.boundingBox = null;
    }
  };
  return { meshes: list.map(l => l.m), pose };
}
