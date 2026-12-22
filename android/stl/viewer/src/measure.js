// Mesures d'un maillage STL (positions non indexées, 9 nombres par triangle,
// unités du fichier) : boîte, surface, volume, nombre de triangles et
// étanchéité (chaque arête doit être partagée par exactement deux triangles,
// sinon le volume et donc le poids ne sont qu'une estimation).

export function measure(pos) {
  const n = Math.floor(pos.length / 9);
  let minX = Infinity, minY = Infinity, minZ = Infinity, maxX = -Infinity, maxY = -Infinity, maxZ = -Infinity;
  for (let i = 0; i < n * 9; i += 3) {
    const x = pos[i], y = pos[i + 1], z = pos[i + 2];
    if (x < minX) minX = x; if (x > maxX) maxX = x;
    if (y < minY) minY = y; if (y > maxY) maxY = y;
    if (z < minZ) minZ = z; if (z > maxZ) maxZ = z;
  }
  const size = n ? [maxX - minX, maxY - minY, maxZ - minZ] : [0, 0, 0];
  // Volume signé (somme des tétraèdres origine-triangle), calculé autour du
  // centre de la boîte pour limiter les erreurs d'arrondi.
  const cx = (minX + maxX) / 2, cy = (minY + maxY) / 2, cz = (minZ + maxZ) / 2;
  let vol = 0, area = 0;
  for (let t = 0; t < n; t++) {
    const o = t * 9;
    const ax = pos[o] - cx, ay = pos[o + 1] - cy, az = pos[o + 2] - cz;
    const bx = pos[o + 3] - cx, by = pos[o + 4] - cy, bz = pos[o + 5] - cz;
    const qx = pos[o + 6] - cx, qy = pos[o + 7] - cy, qz = pos[o + 8] - cz;
    vol += ax * (by * qz - bz * qy) - ay * (bx * qz - bz * qx) + az * (bx * qy - by * qx);
    const ux = bx - ax, uy = by - ay, uz = bz - az, vx = qx - ax, vy = qy - ay, vz = qz - az;
    const nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
    area += Math.sqrt(nx * nx + ny * ny + nz * nz);
  }
  vol /= 6; area /= 2;

  // Étanchéité : sommets fusionnés à une tolérance relative à la taille.
  const diag = Math.hypot(size[0], size[1], size[2]) || 1;
  const eps = diag * 1e-6;
  const ids = new Map(); const idx = new Uint32Array(n * 3);
  for (let v = 0; v < n * 3; v++) {
    const k = Math.round(pos[v * 3] / eps) + ',' + Math.round(pos[v * 3 + 1] / eps) + ',' + Math.round(pos[v * 3 + 2] / eps);
    let id = ids.get(k); if (id === undefined) { id = ids.size; ids.set(k, id); } idx[v] = id;
  }
  const edges = new Map(); let degenerate = 0;
  for (let t = 0; t < n; t++) {
    const a = idx[t * 3], b = idx[t * 3 + 1], c = idx[t * 3 + 2];
    if (a === b || b === c || a === c) { degenerate++; continue; }
    for (const [p, q] of [[a, b], [b, c], [c, a]]) {
      const k = p < q ? p * 4294967296 + q : q * 4294967296 + p;
      edges.set(k, (edges.get(k) || 0) + 1);
    }
  }
  let open = 0, overShared = 0;
  for (const c of edges.values()) { if (c === 1) open++; else if (c > 2) overShared++; }
  return {
    triangles: n, vertices: ids.size, size, min: [minX, minY, minZ], max: [maxX, maxY, maxZ],
    volume: Math.abs(vol), inverted: vol < 0, area,
    openEdges: open, nonManifoldEdges: overShared, degenerate,
    watertight: n > 0 && open === 0 && overShared === 0,
  };
}

// Densités en g/cm³ (les mêmes que Studio CAO pour les métaux).
export const MATERIALS = [
  { id: 'jaune', label: 'Or jaune 18 ct', density: 15.5, color: 0xf1c467 },
  { id: 'gris', label: 'Or gris 18 ct', density: 15.9, color: 0xe4e5e8 },
  { id: 'rose', label: 'Or rose 18 ct', density: 15.2, color: 0xeeb29a },
  { id: 'jaune14', label: 'Or jaune 14 ct', density: 13.1, color: 0xeec46f },
  { id: 'jaune9', label: 'Or jaune 9 ct', density: 11.2, color: 0xe6c27a },
  { id: 'argent', label: 'Argent 925', density: 10.4, color: 0xf3f1ec },
  { id: 'platine', label: 'Platine 950', density: 21.4, color: 0xd9dad8 },
  { id: 'palladium', label: 'Palladium 950', density: 12.0, color: 0xcfcfcb },
  { id: 'cire', label: 'Cire de fonte', density: 0.95, color: 0x3d8f6a, matte: true },
  { id: 'resine', label: 'Résine', density: 1.15, color: 0x9aa3ad, matte: true },
];

// Unité du fichier → millimètres (le STL ne dit pas son unité ; mm par défaut).
export const UNITS = { mm: 1, cm: 10, in: 25.4 };

/** Poids en grammes d'un volume en mm³. */
export const grams = (volMm3, density) => volMm3 / 1000 * density;
