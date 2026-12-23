// Rangs de pierres le long du corps d'une bague ou d'un jonc (22/12/2026, « après tu t'actives sur les bagues », d'après
// Drakon « Gems by Curve ») : plage, dégradé, écart, nombre, alternance de deux pierres, serti ; jusqu'à 4 rangs côte à côte.
// Le corps s'élargit et s'épaissit de lui-même sous les pierres ; un rang s'arrête au chaton, aux pierres et motifs posés.
//  cfg.rows : [{ side: 'deux'|'droite'|'gauche', from, to, off, d, d2, grade: 'haut'|'milieu'|'bas', count, gap, cut, gem, gem2, set, turn }]
// Angles en degrés depuis le sommet : 0 = sous la tête, 90 = sur le côté, 180 = sous le doigt.
import * as THREE from 'three';
import { profileAt, rod, ball, wall, smooth } from './geom.js';
import { cutById, byAngle } from './cuts.js';
import { gemById } from './gems.js';
import { layRow, stoneOf, hoopCut, num } from './hoop.js';

const D2R = Math.PI / 180, PI = Math.PI;
/** Corps qui ne portent pas de rang réglable : brins qui se croisent, facettes, corps ouvert qui pince la pierre. */
export const NO_ROWS = ['torsade', 'tresse', 'infini', 'criss-cross', 'facette', 'tension', 'chevaliere'];
export const rowsOf = cfg => (cfg.rows || []).length && ['bague', 'libre'].includes(cfg.mode || 'bague') && !NO_ROWS.includes(cfg.shankStyle) && [undefined, null, 'bague', 'jonc'].includes(cfg.jewel)
  && !['tennis', 'gourmette'].includes(cfg.jewel === 'jonc' ? cfg.bracelet?.type : '') ? cfg.rows.slice(0, 4) : [];

/** Épaisseur de corps que demandent les pierres (0,45 mm de métal sous la pointe). */
export function rowThick(rows) {
  return Math.max(0, ...rows.map(r => {
    const d = num(r.d, 1.5, 0.8, 8), w = Math.max(d, num(r.d2, d, 0.8, 8)), u = stoneOf(hoopCut(r.cut).id, w).userData;
    return (u.pav || 0) - (r.set === 'griffes' ? 0.26 : r.set === 'clos' ? 0.2 : 0.02) * w + 0.45;
  }));
}

/**
 * Pose les rangs. `f` : une fonction de corps par branche (th → { a, b, r, z, dx, dy, flat }), sans élargissement ;
 * `block` : [{ th, h }] angles occupés (demi-largeur en mm) ; `head` : { x, z, r } emprise du chaton vue de dessus ;
 * `lim` : angle maximal (corps ouvert). Rend les pierres posées et `marks`, la largeur demandée le long de chaque branche.
 */
export function planRows(cfg, fs, { block = [], head = null, lim = PI, first = 0 }) {
  const rows = rowsOf(cfg), out = [], prof = cfg.profile, taken = [];
  fs.forEach((f, bi) => {
    const top = (th, off) => { const p = f(th), [, v] = profileAt(prof, off, p); return new THREE.Vector3(Math.sin(th) * (p.r + v) + (p.dx || 0), Math.cos(th) * (p.r + v) + (p.dy || 0), p.z + off); };
    const Rm = f(PI / 2).r + f(PI / 2).b;
    rows.forEach((R, ri) => {
      const d0 = num(R.d, 1.5, 0.8, 8), dM = Math.max(d0, num(R.d2, d0, 0.8, 8)), off = num(R.off, 0, -10, 10), cutR = hoopCut(R.cut).ratio || 1, h = dM * Math.max(1, cutR) / 2;
      const face = th => top(th, off);
      const nor = th => { const T = face(th + 0.01).sub(face(th - 0.01)).normalize(), n = new THREE.Vector3(Math.sin(th), Math.cos(th), 0); return n.addScaledVector(T, -n.dot(T)).normalize(); };
      const wide = dM * Math.max(1, cutR) + 1;
      const busy = th => {
        const p = face(th);
        if (head && Math.cos(th) > 0 && Math.hypot(p.x - head.x, p.z - head.z) < head.r + h + 0.25) return true;
        if (block.some(b => Math.abs(Math.atan2(Math.sin(th - b.th), Math.cos(th - b.th))) * Rm < b.h + h + 0.35)) return true;
        // deux branches : une pierre ne se pose que là où elles sont bien écartées (ou réunies : alors une seule fois)
        if (fs.length > 1) { const g = Math.abs(fs[0](th).z - fs[1](th).z); if (g < 0.02 ? bi > 0 : g < wide) return true; }
        return false;
      };
      let from = num(R.from, 25, 0, 180) * D2R, to = Math.min(num(R.to, 90, 0, 180) * D2R, lim); if (from > to) [from, to] = [to, from]; from = Math.max(from, first);
      const side = R.side || 'deux', loop = side === 'deux' && from < 0.02 && to > PI - 0.02 && lim >= PI && cfg.shankStyle !== 'spirale';
      const spans = side === 'deux' ? (from < 0.02 ? [[-to, to]] : to > PI - 0.02 && cfg.shankStyle !== 'spirale' ? [[from, 2 * PI - from]] : [[-to, -from], [from, to]]) : side === 'gauche' ? [[-to, -from]] : [[from, to]];
      // plages libres, au pas de 0,2 mm
      const segs = []; let whole = loop;
      for (const [x, y] of spans) { const n = Math.max(2, Math.ceil((y - x) * Rm / 0.2)); let c = null; for (let i = 0; i <= n; i++) { const th = x + (y - x) * i / n; if (busy(th)) { whole = false; if (c) { segs.push(c); c = null; } } else if (c) c[1] = th; else c = [th, th]; } if (c) segs.push(c); }
      if (loop && !whole && segs.length > 1) {          // tour complet coupé par le chaton : les deux morceaux du dessous n'en font qu'un
        const a = segs[0], z = segs[segs.length - 1]; if (a[0] < -PI + 0.02 && z[1] > PI - 0.02) { segs.pop(); segs[0] = [z[0] - 2 * PI, a[1]]; }
      }
      const ok = segs.filter(s => (s[1] - s[0]) * Rm > 0.7), sum = ok.reduce((m, s) => m + s[1] - s[0], 0), want = Math.round(num(R.count, 0, 0, 160));
      const K = { pos: face, nor };
      const laid = ok.map(([x, y]) => {
        const up = R.grade || 'haut', mid = (x + y) / 2, across = x < -0.02 && y > 0.02 && y - x < 2 * PI - 0.05 && Math.abs(mid) < 0.3;
        const under = x < PI && y > PI || x < -PI && y > -PI;   // rang d'un seul tenant : par-dessus la tête ou sous le doigt
        const grade = whole || up === 'milieu' ? 'milieu' : across ? (up === 'bas' ? 'bords' : 'milieu') : under ? (up === 'bas' ? 'milieu' : 'bords') : (up === 'bas') === (mid > 0) ? 'bout' : 'debut';
        return layRow(K, { ...R, grade, count: want ? Math.max(1, Math.round(want * (y - x) / sum)) : 0, loop: whole }, x, y, 1, 0);
      });
      const e = { bi, ri, R, off, K, laid, whole, f };
      laid.forEach(L => { L.list = L.list.filter(q => { const c = q.P, clash = taken.some(o => o.row !== ri + ':' + bi && o.c.distanceTo(c) < (o.w + Math.max(q.wide, q.len)) / 2 + 0.02 && Math.min(o.w, q.wide) > 0); if (clash) return false; return true; }); L.n = L.list.length; });
      laid.forEach(L => L.list.forEach(q => taken.push({ c: q.P, w: Math.min(q.wide, q.len), row: ri + ':' + bi })));
      out.push(e);
    });
  });
  // largeur demandée le long de chaque branche : suit les pierres, fondue dans le corps aux deux bouts
  const runs = L => L.reduce((o, q) => { const r = o[o.length - 1]; if (r && q.i === r[r.length - 1].i + 1) r.push(q); else o.push([q]); return o; }, []);
  const marks = fs.map((f, bi) => out.filter(e => e.bi === bi).flatMap(e => e.laid.flatMap(L => runs(L.list).map(r => ({ whole: e.whole && r.length === L.list.length, list: r.map(q => {
    const g = 0.01, sl = Math.abs(f(q.s + g).z - f(q.s - g).z) / (2 * g * (f(q.s).r + f(q.s).b));   // corps en biais (chevron, vague) : la bande est coupée de travers
    return { s: q.s, h: (q.z - q.a) / 2, a: Math.abs(e.off) + (q.wide / 2 + (e.R.set === 'rail' ? 0.5 : L.e ? 0.06 : 0.3)) * Math.hypot(1, sl) };
  }) })))));
  const widen = (bi, th, a0, R0) => {
    let a = a0, flat = 0;
    for (const m of marks[bi]) for (const k0 of [-2 * PI, 0, 2 * PI]) {
      const L = m.list, x = th + k0, p = L[0], q = L[L.length - 1]; let w, d = 0;
      if (x <= p.s) { w = p.a; d = m.whole || head && p.s > 0 && p.s < 1.3 && x >= -0.02 ? 0 : (p.s - p.h - x) * R0; } else if (x >= q.s) { w = q.a; d = m.whole || head && q.s < 0 && q.s > -1.3 && x <= 0.02 ? 0 : (x - q.s - q.h) * R0; }   // jusqu'au chaton : même largeur, le corps ne se pince pas
      else { let i = 1; while (L[i].s < x) i++; const u = L[i - 1], v = L[i]; w = u.a + (v.a - u.a) * (x - u.s) / (v.s - u.s); }
      const k = smooth(1 - Math.max(0, d - 0.25) / Math.max(2.4, 4.5 * (w - a0))); a = Math.max(a, a0 + Math.max(0, w - a0) * k); flat = Math.max(flat, k);
    }
    return { a, flat };
  };
  const info = rows.map((R, i) => { const L = out.filter(e => e.ri === i).flatMap(e => e.laid), g = L.map(x => x.gap).filter(x => x !== null && x !== undefined); return { n: L.reduce((m, x) => m + x.n, 0), max: L.reduce((m, x) => m + x.max, 0), gap: g.length ? Math.min(...g) : null }; });
  return { out, widen, info };
}

/** Pierres et sertis, une fois le corps élargi. `fs` : corps définitif de chaque branche. */
export function buildRows(cfg, plan, fs, mats, { add, stage, metal, stones }) {
  const up = new THREE.Vector3(0, 1, 0), prof = cfg.profile;
  for (const { bi, ri, R, off, laid, K, whole } of plan.out) {
    const f = fs[bi], G1 = gemById(R.gem || cfg.accentGem || 'diamant'), G2 = R.gem2 ? gemById(R.gem2) : null, tag = `rowset:${ri + 1}`;
    // point du métal à l'angle th et à la cote z le long du doigt
    const onMetal = (th, z) => { const p = f(th), u = z - p.z, [, v] = profileAt(prof, u, p); return new THREE.Vector3(Math.sin(th) * (p.r + v) + (p.dx || 0), Math.cos(th) * (p.r + v) + (p.dy || 0), z); };
    const frame = s => { const n = K.nor(s), T = K.pos(s + 0.01).sub(K.pos(s - 0.01)).normalize(), x = n.clone().cross(T).normalize(); return { n, T: x.clone().cross(n), x }; };   // x : largeur, n : dehors, T : le long
    const beside = (s, w) => { const { n, x } = frame(s), P = K.pos(s).addScaledVector(x, w), p = f(s), th = Math.atan2(P.x - (p.dx || 0), P.y - (p.dy || 0)); return { P: onMetal(th, P.z), n, x }; };
    const mm = 1 / (f(PI / 2).r + f(PI / 2).b);
    for (const L of laid) {
      if (!L.list.length) continue;
      const claw = R.set === 'griffes', runs = L.list.reduce((o, q) => { const r = o[o.length - 1]; if (r && q.i === r[r.length - 1].i + 1) r.push(q); else o.push([q]); return o; }, []);
      for (const q of L.list) {
        const F = frame(q.s), Q = new THREE.Quaternion().setFromRotationMatrix(new THREE.Matrix4().makeBasis(F.x, F.n, F.x.clone().cross(F.n))); if (L.turn) Q.multiply(new THREE.Quaternion().setFromAxisAngle(up, PI / 2));
        const geo = stoneOf(L.cut.id, q.w), st = mats.stone(geo, G2 && q.i % 2 ? G2 : G1, q.w), c = K.pos(q.s).addScaledVector(F.n, L.lift * q.w);
        st.position.copy(c); st.quaternion.copy(Q); add(st, stage, 'gem', 'Pierre du rang', `rowstone:${ri + 1}:${q.i + 1}`); stones.push(q.w);
        if (L.e) { const u = geo.userData, o = byAngle(u.poly, 64).map(p => new THREE.Vector3(p[0] * q.w / 2, 0, p[1] * (u.L || q.w) / 2)), m = wall(o, 0.34, -(L.lift * q.w + 0.4), Math.max(0.12, (u.crown || 0.3) * 0.35), metal, 0, 1, 0.3); m.position.copy(c); m.quaternion.copy(Q); add(m, stage, 'metal', 'Serti clos', tag); }
      }
      for (const r of runs) {
        const E = r[r.length - 1], B = r[0], shut = whole && r.length === L.list.length;
        if (R.set === 'rail') {
          const a = shut ? B.s : B.a - 0.35 * mm, z = shut ? B.s + 2 * PI : E.z + 0.35 * mm, n = Math.max(40, Math.round((z - a) / mm / 0.2)), S4 = [[-0.04, -0.35], [0.42, -0.35], [0.42, 0.1], [0.32, 0.2], [0.04, 0.2], [-0.04, 0.1]], M = S4.length;
          const wide = s => { if (s <= B.s) return B.wide; if (s >= E.s) return shut ? E.wide + (B.wide - E.wide) * (s - E.s) / (B.s + 2 * PI - E.s) : E.wide; let i = 1; while (r[i].s < s) i++; const p = r[i - 1], q = r[i]; return p.wide + (q.wide - p.wide) * (s - p.s) / (q.s - p.s); };
          for (const sd of [-1, 1]) {
            const pos = [], idx = [], N = shut ? n : n + 1;
            for (let i = 0; i < N; i++) { const s = a + (z - a) * i / n, F = frame(s), P = K.pos(s), w = wide(s) / 2; for (const [x, y] of S4) { const p = P.clone().addScaledVector(F.x, sd * (w + x)).addScaledVector(F.n, y); pos.push(p.x, p.y, p.z); } }
            const flip = sd < 0;
            for (let i = 0; i < n; i++) for (let j = 0; j < M; j++) { const p = i * M + j, p2 = i * M + (j + 1) % M, o = (i + 1) % N * M, q = o + j, q2 = o + (j + 1) % M; flip ? idx.push(p, q, q2, p, q2, p2) : idx.push(p, q2, q, p, p2, q2); }
            if (!shut) for (let j = 1; j < M - 1; j++) { const e0 = n * M; flip ? idx.push(0, j, j + 1, e0, e0 + j + 1, e0 + j) : idx.push(0, j + 1, j, e0, e0 + j, e0 + j + 1); }
            let g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3)); g.setIndex(idx); g = g.toNonIndexed(); g.computeVertexNormals(); add(new THREE.Mesh(g, metal), stage, 'metal', 'Rail', tag);
          }
        } else if (!L.e) {
          const spots = r.slice(1).map((q, i) => ({ s: (r[i].z + q.a) / 2, q: r[i].w < q.w ? r[i] : q }));
          if (shut) spots.push({ s: (E.z + B.a + 2 * PI) / 2, q: E.w < B.w ? E : B }); else spots.unshift({ s: B.a - 0.06 * mm, q: B }), spots.push({ s: E.z + 0.06 * mm, q: E });
          for (const { s, q } of spots) for (const sd of [-1, 1]) {
            const rr = Math.max(0.13, Math.min(claw ? 0.32 : 0.28, (claw ? 0.1 : 0.115) * q.w)), { P, n } = beside(s, sd * q.wide / 2 * (L.cut.id === 'rond' ? 0.72 : 0.8));
            add(claw ? rod(P.clone().addScaledVector(n, -0.3), P.clone().addScaledVector(n, L.lift * q.w + 0.1 * q.w), Math.max(0.17, rr), metal) : ball(P.addScaledVector(n, 0.02 * q.w + rr * 0.35), rr, metal), stage, 'metal', claw ? 'Griffe partagée' : 'Grain', tag);
          }
        }
      }
    }
  }
}
