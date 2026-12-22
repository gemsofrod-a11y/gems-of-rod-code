// Pièces à couler séparément (22/12/2026, créoles) : une charnière fondue d'un bloc ne s'ouvrirait jamais. Chaque pièce est
// fusionnée à part, sièges creusés, logement du fil percé, puis posée à côté des autres dans le même fichier.
import { solidOf as fromGeo } from './engrave.js';

/** [{ id, name, solid }] : un Manifold par pièce (à libérer par l'appelant). `solidOf(parts)` fusionne, `seat(u, parts)` creuse les sièges. */
export function castSolids(CSG, ring, solidOf, seat) {
  return ring.castPieces().map(c => {
    let u = solidOf(c.parts);
    if (c.cut) { const h = fromGeo(c.cut.clone()), v = u.subtract(h); u.delete(); h.delete(); u = v; }
    if (c.after.length) { const h = solidOf(c.after), v = u.add(h); u.delete(); h.delete(); u = v; }
    return { id: c.id, name: c.name, solid: seat ? seat(u, [...c.parts, ...c.after]) : u };
  });
}
/** Pièces rangées côte à côte (2 mm d'écart), réunies en un seul Manifold. Libère les pièces. */
export function castLayout(CSG, list) {
  let x = null; const moved = list.map(c => { const b = c.solid.boundingBox(), at = x === null ? 0 : x + 2 - b.min[0]; x = (x === null ? b.max[0] : at + b.max[0]); const m = c.solid.translate([at, 0, 0]); c.solid.delete(); return m; });
  const u = CSG.Manifold.union(moved); moved.forEach(m => m.delete()); return u;
}
