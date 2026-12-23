// Fabrication (demande de Sébastien, 30/11/2026, d'après les outils de Drakon) :
//  - sièges et trous de dégagement sous chaque pierre (le métal est creusé pour recevoir la pierre et
//    laisser passer la lumière et le nettoyage), dans le poids et dans le STL de fonte ;
//  - écart entre pierres (pierres qui se touchent ou se chevauchent signalées) ;
//  - carte des épaisseurs du métal fusionné (rouge sous le minimum de fonte).
// Unités mm.
import * as THREE from 'three';
import { MeshBVH } from 'three-mesh-bvh';

/** Pierres posées : repère du monde, largeur w, longueur L, couronne et pavillon (rondiste en y = 0 du repère local). */
export function gemSeats(parts) {
  const out = [];
  for (const p of parts) {
    if (p.kind !== 'gem') continue;
    const u = p.mesh.geometry.userData || {}; if (!u.w || /^perle:(d\d|front)/.test(p.tag)) continue;   // perle d'une pendante : enfilée sur son clou, pas de siège
    p.mesh.updateWorldMatrix(true, false);
    const M = p.mesh.matrixWorld.clone(), c = new THREE.Vector3().setFromMatrixPosition(M);
    const ax = new THREE.Vector3().setFromMatrixColumn(M, 0).normalize(), az = new THREE.Vector3().setFromMatrixColumn(M, 2).normalize();
    out.push({ part: p, M, c, ax, az, w: u.w, L: u.L || u.w, crown: u.crown || 0, pav: u.pav || u.w * 0.43, poly: u.poly });
  }
  return out;
}
// rayon du rondiste dans une direction : sur le vrai contour de la pierre quand il est connu (une poire est étroite
// côté pointe), sinon ellipse w × L
const radiusToward = (s, dir) => {
  const x = dir.dot(s.ax), z = dir.dot(s.az), n = Math.hypot(x, z) || 1, dx = x / n, dz = z / n;
  if (s.poly && s.poly.length > 2) {
    let best = 0;
    for (let i = 0; i < s.poly.length; i++) {
      const p = s.poly[i], q = s.poly[(i + 1) % s.poly.length], px = p[0] * s.w / 2, pz = p[1] * s.L / 2, ex = q[0] * s.w / 2 - px, ez = q[1] * s.L / 2 - pz;
      const den = dx * ez - dz * ex; if (Math.abs(den) < 1e-12) continue;
      const t = (px * ez - pz * ex) / den, u = (px * dz - pz * dx) / den;
      if (t > 0 && u >= -1e-6 && u <= 1 + 1e-6) best = Math.max(best, t);
    }
    if (best > 0) return best;
  }
  return 1 / Math.sqrt((dx / (s.w / 2)) ** 2 + (dz / (s.L / 2)) ** 2);
};
/** Écarts entre pierres voisines : { min, pairs: [[i, j, écart]] } (écart < limite) ; une valeur négative = chevauchement. */
export function gemGaps(seats, limit = 0.08) {
  let min = Infinity; const pairs = [];
  for (let i = 0; i < seats.length; i++) for (let j = i + 1; j < seats.length; j++) {
    const a = seats[i], b = seats[j], d = b.c.clone().sub(a.c), D = d.length(); if (D > (Math.max(a.w, a.L) + Math.max(b.w, b.L))) continue;
    const dir = d.clone().normalize(), gap = D - radiusToward(a, dir) - radiusToward(b, dir.clone().negate());
    if (gap < min) min = gap;
    if (gap < limit) pairs.push([i, j, gap]);
  }
  return { min: min === Infinity ? null : min, pairs };
}

/** Métal qui appartient au serti d'une pierre : griffes, rails, clos du même chaton (« stone:X » ↔ « prong:X:1 »,
 * « top:X »…), ou métal de l'élément qui la porte (« elem:3 »). null : pierre sans serti propre (pavé, halo, grains). */
export function ownerOf(gemTag = '') {
  const m = /^stone:([^:]+)/.exec(gemTag); if (m) { const id = m[1]; return t => !t.startsWith('stone') && t.split(':')[1] === id; }
  const e = /^(elem:\d+)/.exec(gemTag); if (e) return t => t === e[1] || t.startsWith(e[1] + ':');
  return null;
}
// sommets de la pierre (repère local, rondiste centré en y = 0) jusqu'au haut du rondiste (relevé de 0,03 mm),
// élargis de `gap` mm vers l'extérieur ; la colette descend aussi de `gap`
// haut du rondiste (repère local) : plus haut sommet posé sur le contour extérieur de la pierre
function girdleTop(s) {
  const p = s.part.mesh.geometry.attributes.position, n = p.count, outer = new Map(), key = (x, z) => Math.round(Math.atan2(z, x) * 1000);
  for (let i = 0; i < n; i++) { const x = p.getX(i), z = p.getZ(i), k = key(x, z); outer.set(k, Math.max(outer.get(k) || 0, Math.hypot(x, z))); }
  let top = 0;
  for (let i = 0; i < n; i++) { const x = p.getX(i), y = p.getY(i), z = p.getZ(i); if (y < (s.crown || 1) * 0.5 && Math.hypot(x, z) >= outer.get(key(x, z)) * 0.999) top = Math.max(top, y); }
  return top;
}
// contour convexe ? (tous les virages dans le même sens)
function convex(poly) {
  if (!poly || poly.length < 3) return true;
  let sign = 0;
  for (let i = 0; i < poly.length; i++) {
    const a = poly[i], b = poly[(i + 1) % poly.length], c = poly[(i + 2) % poly.length];
    const cr = (b[0] - a[0]) * (c[1] - b[1]) - (b[1] - a[1]) * (c[0] - b[0]);
    if (Math.abs(cr) < 1e-9) continue; const sg = Math.sign(cr); if (sign && sg !== sign) return false; sign = sg;
  }
  return true;
}
function pavilionPoints(s, gap) {
  const p = s.part.mesh.geometry.attributes.position, n = p.count, top = girdleTop(s);
  const out = [], half = Math.max(s.w, s.L) / 2;
  for (let i = 0; i < n; i++) {
    const x = p.getX(i), y = p.getY(i), z = p.getZ(i); if (y > top + 1e-6) continue;
    const r = Math.hypot(x, z), k = r > 1e-6 ? (r + gap) / r : 1;
    out.push([x * k, y >= top - 1e-6 ? top + 0.03 : y - (r < half * 0.2 ? gap : 0), z * k]);
  }
  return out;
}
/**
 * Outil qui creuse sous une pierre, dans le repère du monde (19/12/2026, retour de Sébastien : « le métal n'est pas fermé à
 * cause de la 3D de la pierre ») : la forme exacte de la pierre sous le rondiste (+0,04 mm de jeu) — le siège n'entame les
 * griffes et les rails que de l'épaisseur du jeu, sans jamais les trancher — puis, si `pilot`, un trou de dégagement
 * (Ø 55 % de la pierre) sous la colette. L'ancien outil (cylindre de 22 % du pavillon puis cône plus large que la pierre)
 * coupait les griffes d'une marquise de 10 mm et séparait la galerie.
 */
export function seatCutter(CSG, s, { pilot = true } = {}) {
  const { CrossSection, Manifold } = CSG, tmp = [], keep = x => (tmp.push(x), x);
  let u = null;
  try {
    if (!convex(s.poly)) throw 0;                    // cœur : l'enveloppe convexe comblerait l'échancrure (et sa griffe)
    const pts = pavilionPoints(s, 0.04);
    if (pts.length >= 4) u = keep(Manifold.hull(pts.map(([x, y, z]) => [x, -z, y])));   // repère manifold : z = haut de la pierre (base B plus bas)
  } catch (e) { u = null; }
  if (!u) {                                          // contour non convexe : rondiste extrudé, pavillon en cône jusqu'à la colette
    const poly = (s.poly && s.poly.length > 2 ? s.poly : Array.from({ length: 32 }, (_, i) => [Math.cos(i / 32 * 2 * Math.PI), Math.sin(i / 32 * 2 * Math.PI)]));
    const gt = girdleTop(s), o = keep(new CrossSection([poly.map(([x, z]) => [x * (s.w / 2 + 0.04), -z * (s.L / 2 + 0.04)])], 'EvenOdd'));
    const band = keep(keep(o.extrude(2 * gt + 0.03)).translate([0, 0, -gt]));
    const cone = keep(keep(keep(o.extrude(s.pav - gt + 0.04, 0, 0, [0.02, 0.02])).mirror([0, 0, 1])).translate([0, 0, -gt + 0.001]));
    u = keep(Manifold.union([band, cone]));
  }
  if (pilot) {
    const r = Math.min(s.w, s.L) * 0.275, c = keep(CrossSection.circle(r, 24));
    const hole = keep(keep(keep(c.extrude(4)).mirror([0, 0, 1])).translate([0, 0, -s.pav * 0.7]));
    u = keep(Manifold.union([u, hole]));
  }
  // la base B passe du repère manifold (z = haut de la pierre) au repère local de la pierre (y = haut)
  const B = new THREE.Matrix4().makeBasis(new THREE.Vector3(1, 0, 0), new THREE.Vector3(0, 0, -1), new THREE.Vector3(0, 1, 0));
  const out = u.transform(s.M.clone().multiply(B).elements);
  for (const x of tmp) try { x.delete(); } catch (e) { /* mémoire WASM */ }
  return out;
}
// perle d'un chaton : percée et collée sur sa tige, elle ne se creuse pas dans le métal (la tige disparaissait du fichier de fonte)
const drilled = s => /^stone:(main|side)/.test(s.part?.tag || '') && s.part.mesh.geometry.userData.pav * 2 === s.part.mesh.geometry.userData.w;
/**
 * Creuse les sièges dans le métal `u` (Manifold) et le rend (u est libéré). Le trou de dégagement d'une pierre sertie
 * dans un chaton ne creuse que son chaton (`ownerOf`) — jamais le corps ni un motif voisin ; le métal propre est donné
 * par `metalOf(pred)` (Manifold ou null). Les pierres sans serti propre (pavé, halo) creusent tout, trou compris.
 */
export function cutSeats(CSG, u, seats, metalOf) {
  seats = seats.filter(s => !drilled(s));
  const free = (...xs) => xs.forEach(x => { try { x && x.delete(); } catch (e) { /* mémoire WASM */ } });
  const count = m => { const ps = m.decompose(), k = ps.filter(x => x.volume() > 0.01).length; free(...ps); return k; };
  const bare = [];
  // pierres sans serti propre (halo, pavé, ornements) : siège et trou de dégagement creusent tout, comme avant
  for (const s of seats) { try { bare.push(seatCutter(CSG, s, { pilot: !ownerOf(s.part.tag) })); } catch (e) { /* pierre sans géométrie utilisable : non creusée */ } }
  if (bare.length) {
    const c = CSG.Manifold.union(bare); free(...bare); let v = u.subtract(c); free(c); const kv = count(v);
    if (kv > 1) {
      // un trou de dégagement tranche une pièce fine (bras d'un chaton à halo, attache) : les sièges d'abord, puis seulement
      // les trous qui ne détachent rien
      const cut = seats.map(s => { try { return seatCutter(CSG, s, { pilot: false }); } catch (e) { return null; } }).filter(Boolean), c2 = CSG.Manifold.union(cut); free(...cut);
      let w = u.subtract(c2), k = count(w); free(c2);
      if (k < kv) {
        for (const s of seats) { if (ownerOf(s.part.tag)) continue; let h, x; try { h = seatCutter(CSG, s, { pilot: true }); } catch (e) { continue; } x = w.subtract(h); free(h); const kx = count(x); if (kx <= k) { free(w); w = x; k = kx; } else free(x); }
        free(v); v = w;
      } else free(w);
    }
    free(u); u = v;
  }
  // trou de dégagement d'une pierre de chaton (19/12/2026, retour de Sébastien : griffes et rail bas « en dents de scie »
  // dans le STL) : un trou aussi large que le rail bas le rongeait jusqu'à une pellicule déchiquetée. Il n'est percé que
  // là où il traverse du métal plein (fond de serti clos, galerie) — sinon plus étroit, puis on y renonce — ne creuse que
  // son chaton et seulement s'il ne détache rien.
  const owned = [];
  for (const s of seats) {
    try {
      const own = ownerOf(s.part.tag); if (!own) continue;
      const m = metalOf(own); if (!m) continue;
      const h = pilotHole(CSG, s, m); free(m); if (h) owned.push(h);
    } catch (e) { /* pas de trou pour cette pierre */ }
  }
  if (owned.length) {
    let k = count(u);
    for (const h of owned) { const w = u.subtract(h); free(h); const kw = count(w); if (kw <= k) { free(u); u = w; k = kw; } else free(w); }
  }
  return u;
}
/**
 * Trou de dégagement d'une pierre, limité à ce qu'il perce franchement dans `metal` : de Ø 55 % à Ø 18 % de la pierre,
 * le plus large dont le métal enlevé forme un disque plein (≥ 85 % du cylindre de même hauteur, sur toute sa largeur) ;
 * null si aucun ne convient ou s'il n'y a rien à percer. Renvoie la partie du trou dans `metal` (Manifold).
 */
function pilotHole(CSG, s, metal) {
  const B = new THREE.Matrix4().makeBasis(new THREE.Vector3(1, 0, 0), new THREE.Vector3(0, 0, -1), new THREE.Vector3(0, 1, 0));
  const inv = s.M.clone().multiply(B).invert().elements;
  for (const k of [0.275, 0.2, 0.14, 0.09]) {
    const r = Math.min(s.w, s.L) * k, c = CSG.CrossSection.circle(r, 48), e = c.extrude(4), mi = e.mirror([0, 0, 1]), t = mi.translate([0, 0, -s.pav * 0.7]);
    const h = t.transform(s.M.clone().multiply(B).elements); [c, e, mi, t].forEach(x => x.delete());
    const hx = h.intersect(metal); h.delete();
    const V = hx.volume(); if (V < 1e-4) { hx.delete(); return null; }   // rien sous la pierre : pas de trou
    const loc = hx.transform(inv), b = loc.boundingBox(); loc.delete();
    const H = b.max[2] - b.min[2], full = b.max[0] - b.min[0] > 1.9 * r && b.max[1] - b.min[1] > 1.9 * r;
    if (full && V >= 0.85 * Math.PI * r * r * H) return hx;
    hx.delete();
  }
  return null;
}
export function seatCutters(CSG, seats) {
  seats = seats.filter(s => !drilled(s));
  const list = seats.map(s => { try { return seatCutter(CSG, s, { pilot: !ownerOf(s.part.tag) }); } catch (e) { return null; } }).filter(Boolean);
  if (!list.length) return null;
  const u = CSG.Manifold.union(list); for (const x of list) try { x.delete(); } catch (e) { /* mémoire WASM */ }
  return u;
}
/**
 * Pierres qui coupent le métal d'une autre pièce (corps, motif, autre chaton, bélière) : là où la pierre entre dans ce
 * métal, on mesure ce qui reste dessous, dans l'axe de la pierre. Moins de `min` mm (0,3), ou la pierre qui en ressort : le
 * métal serait coupé au siège (retour de Sébastien du
 * 19/12/2026, « le métal n'est pas fermé à cause de la 3D de la pierre »). Une pierre posée dans le corps qui y laisse
 * assez de métal n'est pas signalée. Contrôle rapide sur les maillages (BVH), lancé avec les liaisons.
 * Renvoie [{ gem, into, left, part }] (noms affichés, métal restant en mm, 0 = traversé).
 */
export function gemIntrusions(parts, bvhOf, min = 0.3, skip = () => false) {
  const out = [], o = new THREE.Vector3(), down = new THREE.Vector3(), ray = new THREE.Ray(), N = 11;
  for (const g of parts) {
    if (g.kind !== 'gem') continue;
    const own = ownerOf(g.tag); if (!own || skip(g)) continue;
    const G = bvhOf(g); if (!G) continue;
    g.mesh.updateWorldMatrix(true, false);
    const W = g.mesh.matrixWorld; down.setFromMatrixColumn(W, 1).normalize().negate();
    const u = g.mesh.geometry.userData || {}, w = u.w || 2, L = u.L || w, top = (u.crown || w) + 1, gname = (g.name || '').split(' · ')[0];
    const hosts = parts.filter(m => m.kind === 'metal' && !own(m.tag) && m.tag !== 'plateau' && !/^(grain|halograin)/.test(m.tag) && !(gname && (m.name || '').split(' · ')[0] === gname));
    const Ms = hosts.map(m => ({ m, M: bvhOf(m) })).filter(x => x.M && x.M.box.intersectsBox(G.box));
    if (!Ms.length) continue;
    let worst = null;
    // colonnes verticales (axe de la pierre) sur toute son emprise : ce que la pierre occupe, puis le métal sous elle
    for (let i = 0; i < N; i++) for (let j = 0; j < N; j++) {
      o.set((i / (N - 1) - 0.5) * w * 0.98, top, (j / (N - 1) - 0.5) * L * 0.98).applyMatrix4(W); ray.set(o, down);
      const gh = G.bvh.raycast(ray, THREE.DoubleSide); if (!gh.length) continue;
      const tBot = Math.max(...gh.map(h => h.distance));      // bas de la pierre dans cette colonne
      const gTop = Math.min(...gh.map(h => h.distance));
      for (const { m, M } of Ms) {
        // entrées et sorties du métal le long de la colonne, d'après le sens des faces (doublons de faces confondues ignorés)
        const hs = M.bvh.raycast(ray, THREE.DoubleSide).map(h => ({ t: h.distance, in: h.face.normal.dot(down) < 0 })).sort((x, y) => x.t - y.t);
        let depth = insideOf(M.bvh, o) ? 1 : 0, a = depth ? 0 : null;
        for (const h of hs) {
          const was = depth; depth = Math.max(0, depth + (h.in ? 1 : -1));
          if (!was && depth) a = h.t;
          if (was && !depth && a !== null) {             // intervalle de métal [a, h.t]
            if (a < tBot - 0.02 && h.t > gTop + 0.02) {
              const left = h.t <= tBot ? 0 : h.t - tBot;
              if (left < min && (!worst || left < worst.left)) worst = { gem: g.name, into: m.name, left, part: g, host: m };
            }
            a = null;
          }
        }
      }
    }
    if (worst) out.push(worst);
  }
  return out;
}
/**
 * Tri final avec la fusion (manifold) : une pierre qui traverse le métal (reste 0) n'est retenue que si son siège
 * tranche vraiment cette pièce (deux morceaux, ou anneau du corps ouvert) ; une épaule de cathédrale qui effleure la colette n'est
 * qu'entaillée. Un fond restant de moins de `min` mm (sans traverser) est toujours retenu. `solidOf(parts)` rend le
 * Manifold de ces pièces (l'appelant ne le libère pas).
 */
export function confirmCuts(CSG, found, solidOf) {
  const free = (...xs) => xs.forEach(x => { try { x && x.delete(); } catch (e) { /* mémoire WASM */ } });
  const count = m => { const ps = m.decompose(), k = ps.filter(x => x.volume() > 0.01).length; free(...ps); return k; };
  return found.filter(f => {
    if (f.left > 0) return true;
    try {
      const host = solidOf([f.host]); if (!host) return true;
      const s = gemSeats([f.part])[0]; if (!s) { free(host); return true; }
      const c = seatCutter(CSG, s, { pilot: false }), v = host.subtract(c), split = count(v) > count(host) || v.genus() < host.genus(); free(host, c, v);   // anneau tranché : il reste d'un seul morceau mais n'est plus fermé
      return split;
    } catch (e) { return true; }
  });
}
/** Pierres qui reposent dans le métal par construction : serti tension (le corps tient la pierre), perle collée sur sa tige. */
export const intrusionExempt = cfg => g => g.tag === 'stone:main' && (cfg.setting === 'tension' || cfg.shankStyle === 'tension' || /^perle/.test(cfg.cut || '')) || /^stone:side/.test(g.tag) && /^perle/.test(cfg.sides?.[+g.tag.slice(10).split(':')[0] - 1]?.cut || '');   // une perle repose dans sa coupelle
const RAY = new THREE.Vector3(0.317, 0.837, 0.446).normalize();
function insideOf(bvh, p) { return bvh.raycast(new THREE.Ray(p, RAY), THREE.DoubleSide).length % 2 === 1; }
const IDENT = new THREE.Matrix4();

/**
 * Épaisseur du métal en chaque sommet d'un solide fermé (géométrie indexée, normales vers l'extérieur) :
 * distance jusqu'à la paroi opposée, le long de la normale rentrante. Renvoie un Float32Array.
 */
export function thicknessOf(geo) {
  const bvh = new MeshBVH(geo), p = geo.attributes.position, n = geo.attributes.normal, out = new Float32Array(p.count);
  const ray = new THREE.Ray(), o = new THREE.Vector3(), d = new THREE.Vector3();
  for (let i = 0; i < p.count; i++) {
    d.fromBufferAttribute(n, i).negate(); o.fromBufferAttribute(p, i).addScaledVector(d, 0.004);
    ray.set(o, d); const hit = bvh.raycastFirst(ray, THREE.DoubleSide);
    out[i] = hit ? hit.distance + 0.004 : 9;
  }
  return out;
}
// couleur d'une épaisseur : rouge sous le minimum, orange jusqu'au confort, puis vert
export function thicknessColor(t, min = 0.6, ok = 0.8) {
  // couleurs données en sRGB (sinon le rendu les éclaircit : l'orange devenait jaune pâle)
  const S = THREE.SRGBColorSpace, c = new THREE.Color();
  if (t < min) return c.setRGB(0.86, 0.12, 0.1, S);
  if (t < ok) return c.setRGB(0.95, 0.5, 0.05, S);
  return c.setRGB(0.18, 0.66, 0.3, S).lerp(new THREE.Color().setRGB(0.15, 0.35, 0.85, S), Math.min(1, (t - ok) / 2.5));   // vert → bleu : métal massif
}
