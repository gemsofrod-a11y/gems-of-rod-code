// Bijoux rigides qui pendent (22/12/2026) : pendentif autour de sa bélière, boucle pendante autour de son attache, breloque de
// créole, pièces d'un collier. Chacun balance d'un bloc autour de son point d'accroche et revient exactement à sa place.
import * as THREE from 'three';
import { makeWorld } from './physics.js';

const V = (x, y, z) => new THREE.Vector3(x, y, z);
const STILL = new Set(['pont', 'station', 'perle-rang']);   // pièces de collier prises dans la chaîne : elles ne pendent pas
/** Monde du bijou construit (ring), ou null si rien n'y pend. */
export function swayWorld(ring, cfg) {
  if (ring.world) return ring.world;                 // oreille : déjà simulée (piercing.js)
  const parts = ring.parts, root = ring.group; root.updateMatrixWorld(true);
  const top = o => { while (o.parent && o.parent !== root) o = o.parent; return o.parent === root ? o : null; };
  const boxOf = ps => { const b = new THREE.Box3(); ps.forEach(p => b.expandByObject(p.mesh)); return b; };
  const objsOf = ps => [...new Set(ps.map(p => top(p.mesh)).filter(Boolean))];
  const flat = cfg.jewel === 'pendentif' || cfg.jewel === 'dessin' || cfg.jewel === 'boucle';
  if (ring.dropUnits) {                              // pendante articulée : chaque étage balance sous celui du dessus
    if (!ring.dropUnits.length) return null;
    const W = makeWorld(null, V(0, 0, 1)), U = ring.dropUnits, own = new Map(U.map(u => [u, new THREE.Box3().setFromObject(u.h)])), sub = new Map(U.map(u => [u, own.get(u).clone()])), B = new Map();
    for (let i = U.length - 1; i >= 0; i--) if (U[i].parent) sub.get(U[i].parent).union(sub.get(U[i]));
    for (const u of U) { const b = sub.get(u); B.set(u, W.swing({ key: u.key, objs: [u.h], pivot: u.pivot, com: V(u.pivot.x, u.pivot.y, Math.max(u.pivot.z + 2, (b.min.z + 2 * b.max.z) / 3)), on: u.parent ? B.get(u.parent) : null })); }
    W.centre = V(0, -60, -40); return W;
  }
  if (flat) {                                        // face vers +Y, haut vers −Z
    const hook = parts.filter(p => p.tag === (cfg.jewel === 'boucle' ? 'shank:attache' : 'shank:bail'));
    if (!hook.length || (cfg.jewel === 'boucle' && !['pendante', 'dormeuse'].includes(cfg.earring?.type))) return null;
    const h = boxOf(hook), all = boxOf(parts), c = all.getCenter(V(0, 0, 0)), W = makeWorld(null, V(0, 0, 1)), pivot = V((h.min.x + h.max.x) / 2, (h.min.y + h.max.y) / 2, h.min.z + 1.2);
    W.swing({ key: 'tout', objs: [...root.children], pivot, com: V(pivot.x, pivot.y, Math.max(pivot.z + 4, c.z)) }); W.centre = pivot.clone().add(V(0, -60, -40)); return W;
  }
  if (cfg.jewel === 'creole') {
    const ps = parts.filter(p => /(^|:)charm/.test(p.tag)); if (!ps.length) return null;
    const b = boxOf(ps), W = makeWorld(null), pivot = V((b.min.x + b.max.x) / 2, b.max.y - 0.35, (b.min.z + b.max.z) / 2); W.swing({ key: 'breloque', objs: objsOf(ps), pivot, com: V(pivot.x, (b.min.y + b.max.y) / 2, pivot.z) }); W.centre = V(0, 0, -60); return W;
  }
  if (ring.necklace) {
    const W = makeWorld(null), N = cfg.necklace || {}, add = (key, ps) => {
      if (!ps.length) return; const b = boxOf(ps), c = b.getCenter(V(0, 0, 0)); if (b.max.x - b.min.x > 45 || c.z < 5) return;   // pièces réparties tout le long : elles restent sur le rang
      const pivot = V(c.x, b.max.y - 0.6, c.z), out = V(c.x, 0, c.z).normalize();
      W.swing({ key, objs: objsOf(ps), pivot, com: V(c.x, b.min.y * 0.6 + b.max.y * 0.4, c.z), out });
    };
    const dangles = parts.filter(p => /^dangle/.test(p.tag)), withFocal = (N.dangles?.at || 'centre') !== 'festons';
    add('focal', [...parts.filter(p => /^focal/.test(p.tag)), ...(withFocal && dangles.length && boxOf(dangles).getSize(V(0, 0, 0)).x < 45 ? dangles : [])]);
    (N.items || []).forEach((it, k) => { if (STILL.has(it.type) || (it.on !== undefined && it.on !== null)) return; const ps = parts.filter(p => p.tag === `item:${k + 1}` || p.tag.startsWith(`item:${k + 1}:`));
      for (const sg of it.mirror ? [-1, 1] : [0]) add(`item${k}:${sg}`, sg ? ps.filter(p => Math.sign(new THREE.Box3().setFromObject(p.mesh).getCenter(V(0, 0, 0)).x) === sg) : ps); });
    W.centre = V(0, 0, 0); return W.empty ? null : W;
  }
  return null;
}
