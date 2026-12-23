// Contrôles des colliers montés (05/12/2026), lancés par test-links.mjs (et seuls : node scripts/test-necklace.mjs) :
//  - chaque pièce accrochée l'est vraiment (anneau de jonction, boucle de clou, bélière sur son support) ;
//  - longueur réelle de chaque rang = longueur demandée ; aucune valeur non finie ;
//  - aucune perle ne s'enfonce dans le buste ; deux perles d'un même rang ne se chevauchent pas ;
//  - chaque pièce à couler (serti du cabochon, breloque) fusionne en un seul morceau étanche.
import * as THREE from 'three';
import { DEFAULT } from '../src/ring.js';
import { shellsOf } from '../src/cast.js';
import { ROW_TYPES, CHAINS, FRAMES, BEAD_SHAPES, BEADS, CHARM_EXCLUDE, ITEM_TYPES, beadsMax, axes, track } from '../src/necklace.js';
import { MOTIFS } from '../src/catalogue.js';

export function necklaceCases(buildRing, mats, wasm, bad) {
  let n = 0, seen = 0; const [pi, pn] = (process.env.PART || '0/1').split('/').map(Number);   // PART=i/n : un collier sur n
  const pieces = list => {
    const ms = [];
    for (const p of list) for (const g of shellsOf(p.mesh)) {   // volumes lus un à un, comme à l'export
      const q = g.attributes.position;
      const m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) });
      m.merge(); let s; try { s = new wasm.Manifold(m); } catch (e) { ms.forEach(x => x.delete()); return `« ${p.name} » non étanche`; } if (s.volume() <= 0) { ms.forEach(x => x.delete()); s.delete(); return `« ${p.name} » retourné`; } ms.push(s);
    }
    const u = wasm.Manifold.union(ms); ms.forEach(x => x.delete());
    const parts = u.decompose(), k = parts.filter(c => c.volume() > 0.01).length; parts.forEach(c => c.delete()); u.delete();
    return k === 1 ? null : `${k} morceaux une fois fondue`;
  };
  function neck(label, N, { cast = false } = {}) {
    if (seen++ % pn !== pi) return; n++;
    let r; try { r = buildRing({ ...DEFAULT, jewel: 'collier', metal: 'acier-dore', necklace: N }, mats); } catch (e) { bad.push(`collier ${label} : ${e.message}`); return; }
    const A = r.assembly(); if (A.floating.length) bad.push(`collier ${label} : décroché (${[...new Set(A.floating.map(f => f.name))].join(', ')})`);
    r.group.updateMatrixWorld(true);
    const m4 = new THREE.Matrix4();
    for (const p of r.parts) {
      const e = p.mesh.matrixWorld.elements; let ok = e.every(Number.isFinite);
      if (ok && p.mesh.isInstancedMesh) for (let i = 0; i < p.mesh.count && ok; i++) { p.mesh.getMatrixAt(i, m4); ok = m4.elements.every(Number.isFinite); }
      if (!ok) { bad.push(`collier ${label} : position non finie (${p.name})`); break; }
    }
    const R = r.report();
    (N.rows || []).forEach((row, i) => { const want = Math.max(300, Math.min(900, row.length || 420)); if (Math.abs(R.lengths[i] - want) > 0.5) bad.push(`collier ${label} : rang ${i + 1} de ${R.lengths[i]} mm au lieu de ${want}`); });
    if (!(R.metalG > 0 && Number.isFinite(R.metalG)) || !R.lines.length) bad.push(`collier ${label} : rapport vide (${R.metalG} g)`);
    // perles hors du buste (centre de la perle au-dessus de la surface)
    const beads = r.parts.filter(p => p.kind === 'gem' && !p.mesh.isInstancedMesh && p.tag !== 'focal' && !p.tag.startsWith('deco'));
    for (const p of beads) {
      const c = new THREE.Vector3().setFromMatrixPosition(p.mesh.matrixWorld), [a, b, z] = axes(c.y), k = (c.x / a) ** 2 + ((c.z - z) / b) ** 2;
      if (k < 0.995) { bad.push(`collier ${label} : ${p.name} enfoncée dans le buste`); break; }
    }
    // perles d'un même rang : pas de chevauchement (centres à au moins la somme des rayons)
    for (let i = 0; i < (N.rows || []).length; i++) {
      const own = beads.filter(p => p.tag === `row:${i + 1}:perle`).map(p => ({ c: new THREE.Vector3().setFromMatrixPosition(p.mesh.matrixWorld), r: p.mesh.geometry.boundingSphere ? 0 : 0, g: p.mesh.geometry }));
      own.forEach(o => { o.g.computeBoundingBox(); const s = o.g.boundingBox.getSize(new THREE.Vector3()); o.r = Math.min(s.x, s.z) / 2; });
      for (let a = 0; a < own.length; a++) for (let b = a + 1; b < own.length; b++) if (own[a].c.distanceTo(own[b].c) < own[a].r + own[b].r - 0.15) { bad.push(`collier ${label} : perles du rang ${i + 1} qui se chevauchent`); a = own.length; break; }
    }
    if (cast) {
      const groups = {}; r.parts.filter(p => p.cast).forEach(p => { (groups[p.tag] = groups[p.tag] || []).push(p); });
      if (!Object.keys(groups).length) bad.push(`collier ${label} : aucune pièce à couler`);
      for (const [tag, list] of Object.entries(groups)) { const why = pieces(list); if (why) bad.push(`collier ${label} · ${tag} : ${why}`); }
    }
    return r;
  }
  const P = [{ gem: 'perle', d: 6, shape: 'ronde' }, { gem: 'agate-grise', d: 6, shape: 'facettee' }];
  // rangs : chaque montage × chaque chaîne × longueurs
  for (const [type] of ROW_TYPES) for (const [chain] of CHAINS) for (const length of [320, 420, 600])
    neck(`${type} · ${chain} · ${length}`, { rows: [{ type, chain, length, front: 0.6, pattern: P }] });
  // formes et tailles de perles, intercalaires, motif de 1 à 4 perles
  for (const [shape] of BEAD_SHAPES) for (const d of [3, 8, 12]) for (const spacer of [false, true])
    neck(`perles ${shape} Ø ${d}${spacer ? ' + intercalaires' : ''}`, { rows: [{ type: 'chapelet', length: 450, front: 0.8, spacer, pattern: [{ gem: 'cornaline', d, shape }, { gem: 'perle', d: Math.max(3, d - 2), shape: 'ronde' }] }] });
  for (const b of BEADS) neck(`pierre ${b.id}`, { rows: [{ type: 'enfile', length: 400, front: 1, pattern: [{ gem: b.id, d: 6 }] }] });
  // plusieurs rangs superposés
  neck('trois rangs', { rows: [{ type: 'chapelet', length: 380, pattern: P }, { type: 'espacees', length: 450, step: 12, pattern: P }, { type: 'chaine', length: 520, chain: 'gourmette' }] });
  // festons : styles × étages × nombre, accrochés au 1er ou au 2e rang
  for (const style of ['chaine', 'perles']) for (const levels of [1, 2, 3]) for (const count of [1, 4, 7]) for (const row of [0, 1])
    neck(`festons ${style} · ${levels} étage(s) · ${count} · rang ${row + 1}`, { rows: [{ type: 'chapelet', length: 420, pattern: P }, { type: 'chaine', length: 480 }], swags: { count, levels, style, row, drop: 12, span: 0.45, beads: 2 } });
  // pampilles : accroches × formes de perle × dégradé
  for (const at of ['centre', 'rang', 'festons', 'focal']) for (const [shape] of BEAD_SHAPES) for (const graded of [false, true])
    neck(`pampilles ${at} · ${shape}${graded ? ' · dégradées' : ''}`, { rows: [{ type: 'chapelet', length: 420, pattern: P }], swags: { count: 4 }, dangles: { count: 5, at, shape, graded, len: 30 }, focal: { type: 'cabochon' } });
  // pièce centrale : chaque cadre × chaque taille de pierre usuelle, serti fondu en un seul morceau
  for (const [frame] of FRAMES) for (const cut of ['cabochon', 'cabochon-ovale', 'cabochon-poire', 'ovale', 'coeur', 'emeraude']) for (const turn of [0, 90, 180, 270])
    neck(`serti ${frame} · ${cut} · ${turn}°`, { rows: [{ type: 'chapelet', length: 420, pattern: P }], focal: { type: 'cabochon', cut, frame, w: 10, turn } }, { cast: true });
  // briolette : calotte et bélière, toujours pointe en haut (quel que soit le sens demandé), en pièce centrale et en élément
  for (const w of [5, 10, 20, 30]) for (const turn of [0, 90, 180]) neck(`briolette ${w} mm · ${turn}°`, { rows: [{ type: 'chapelet', length: 420, pattern: P }], focal: { type: 'cabochon', cut: 'briolette', w, turn } }, { cast: true });
  for (const w of [6, 14, 25]) neck(`pendentif briolette ${w} mm`, { rows: [{ type: 'chaine', length: 420, chain: 'fine' }], focal: { type: 'aucun' }, items: [{ type: 'cabochon', len: 0, gem: 'amethyste', cut: 'briolette', w, frame: 'griffes' }] }, { cast: true });
  // serti griffes sur les tailles facettées (une griffe par pointe)
  for (const cut of ['rond', 'ovale', 'poire', 'marquise', 'coeur', 'trillion', 'emeraude', 'coussin']) for (const w of [5, 12, 25]) neck(`serti griffes ${cut} ${w} mm`, { rows: [{ type: 'chapelet', length: 420, pattern: P }], dangles: { count: 2, at: 'focal' }, focal: { type: 'cabochon', cut, frame: 'griffes', w } }, { cast: true });
  // gouttes et briolettes enfilées : elles pendent
  for (const type of ['chapelet', 'espacees', 'enfile']) for (const shape of ['goutte', 'briolette']) neck(`rang ${type} · ${shape}`, { rows: [{ type, length: 450, pattern: [{ gem: 'amethyste', d: 8, shape }, { gem: 'perle', d: 4, shape: 'ronde' }] }] });
  for (const w of [5, 16, 26]) neck(`serti dentelle · ${w} mm`, { rows: [{ type: 'chapelet', length: 450, pattern: P }], focal: { type: 'cabochon', cut: 'cabochon-ovale', frame: 'dentelle', w } }, { cast: true });
  // breloques : tous les motifs de bijouterie (feuillages, fleurs, animaux, ornements), au centre et aux festons
  const CHARMS = MOTIFS.filter(([id, , f]) => !CHARM_EXCLUDE.includes(id) && ['Feuillages', 'Fleurs', 'Animaux', 'Ornements'].includes(f));
  for (const [id] of CHARMS) neck(`breloque ${id}`, { rows: [{ type: 'chapelet', length: 420, pattern: P }], focal: { type: 'breloque', motif: id, size: 20 } }, { cast: true });
  for (const at of ['festons', 'rang']) neck(`petites breloques ${at}`, { rows: [{ type: 'chapelet', length: 420, pattern: P }], swags: { count: 4 }, deco: { type: 'feuille', size: 7, at } }, { cast: true });
  // nombre de perles imposé : exactement ce nombre (impair : une au milieu), jamais plus que le rang n'en contient
  for (const type of ['chapelet', 'espacees', 'enfile']) for (const length of [320, 600]) for (const count of [1, 2, 7, 8, 999]) {
    const r = neck(`${type} · ${length} · ${count} perles`, { rows: [{ type, length, count, step: 10, pattern: [{ gem: 'perle', d: 6 }, { gem: 'jaspe-rouge', d: 8 }] }] });
    if (!r) continue; const R = r.report().rows[0], got = r.parts.filter(p => p.tag === 'row:1:perle').length;
    if (R.beads !== Math.min(count, R.max) || got !== R.beads) bad.push(`collier ${type} · ${length} · ${count} perles : ${got} posées, ${R.beads} annoncées (max ${R.max})`);
  }
  // éléments posés un à un : chaque type, sur une chaîne seule ou un chapelet, avec ou sans chaîne d'accroche, inclinés, en miroir
  const CASTS = ['breloque', 'cabochon', 'medaille', 'initiale', 'barrette', 'cadenas', 'station'];
  for (const [type] of ITEM_TYPES) for (const row of ['chaine', 'chapelet']) for (const len of [0, 30]) for (const turn of [0, 90, 180]) for (const mirror of [false, true]) {
    if (type === 'pont' || (['perle-rang', 'station'].includes(type) && len)) continue;
    const it = { type, s: mirror ? 40 : 8, len, turn, mirror, beads: 3, end: 'perle', d: 5, n: 5, tl: 20, motif: 'feuille', size: 12, w: 8, frame: 'perle', style: 'perle', letter: 'R' };
    neck(`élément ${type} · ${row} · chaîne ${len} · ${turn}°${mirror ? ' · miroir' : ''}`, { rows: [{ type: row, length: 450, pattern: P }], swags: { count: 0 }, focal: { type: 'aucun' }, items: [it] }, { cast: CASTS.includes(type) });
  }
  // pendentif serti d'une pierre facettée profonde (06/12/2026 : grandes poire, ovale, marquise, cœur décrochés de la chaîne)
  for (const cut of ['poire', 'ovale', 'marquise', 'coeur', 'emeraude']) for (const w of [10.5, 25]) for (const frame of ['clos', 'perle', 'soleil']) for (const turn of [0, 180])
    neck(`pendentif serti ${cut} ${w} mm · ${frame} · ${turn}°`, { rows: [{ type: 'chaine', length: 420, chain: 'fine' }], focal: { type: 'aucun' }, items: [{ type: 'cabochon', len: 0, gem: 'saphir-bleu', cut, w, frame, turn }] }, { cast: w === 25 && turn === 0 });
  for (const cut of ['poire', 'marquise']) neck(`pièce centrale facettée ${cut} 30 mm`, { rows: [{ type: 'chapelet', length: 420, pattern: P }], focal: { type: 'cabochon', gem: 'saphir-bleu', cut, w: 30, frame: 'dentelle' } }, { cast: true });
  for (const end of ['aucun', 'perle', 'breloque']) for (const len of [20, 120]) for (const d of [3, 8]) {
    const r = neck(`chaîne droite ${len} mm · bout ${end} · perles Ø ${d}`, { rows: [{ type: 'chaine', length: 450 }], focal: { type: 'aucun' }, items: [{ type: 'chaine', len, beads: 99, d, end, motif: 'feuille' }] });
    if (r && r.parts.filter(p => p.tag === 'item:1:perle').length !== beadsMax(len, d) + (end === 'perle' ? 1 : 0)) bad.push(`chaîne droite ${len} mm · Ø ${d} : nombre de perles hors capacité`);
  }
  // pièce centrale déplacée, descendue sur une chaîne, inclinée, avec ses pampilles
  for (const type of ['cabochon', 'breloque']) for (const turn of [0, 180]) neck(`pièce centrale déplacée · ${type} · ${turn}°`, { rows: [{ type: 'chapelet', length: 450, pattern: P }], dangles: { count: 3, at: 'focal' }, focal: { type, s: 35, len: 25, turn, motif: 'libellule' } }, { cast: true });
  // médailles (4 styles), initiales (polices, lettres sans pied central), barrettes couchées, cadenas : une seule pièce coulée
  for (const style of ['lisse', 'rebord', 'perle', 'pierre']) neck(`médaille ${style}`, { rows: [{ type: 'chaine', length: 450 }], focal: { type: 'aucun' }, items: [{ type: 'medaille', style, w: 16 }] }, { cast: true });
  for (const font of ['didot', 'anglaise', 'baton']) for (const letter of ['A', 'U', 'Y', 'M', 'W', 'O']) neck(`initiale ${letter} · ${font}`, { rows: [{ type: 'chaine', length: 450 }], focal: { type: 'aucun' }, items: [{ type: 'initiale', letter, font, size: 14 }] }, { cast: font !== 'anglaise' });
  // ponts : entre deux points d'un rang, d'un rang à l'autre, depuis le bout d'une chaîne droite ; pièces accrochées dessus ; miroir
  for (const drop of [0, 12, 40]) for (const mirror of [false, true]) {
    const items = [{ type: 'chaine', s: -30, len: 30, end: 'aucun' }, { type: 'pont', a: { item: 1 }, b: { row: 1, s: 20 }, drop, mirror, beads: 2, d: 4 },
      { type: 'pont', a: { row: 0, s: -50 }, b: { row: 0, s: -10 }, drop, mirror }, { type: 'perle', on: 2, t: 0.5, mirror }, { type: 'breloque', on: 3, t: 0.3, motif: 'coeur', turn: 90, mirror },
      { type: 'station', on: 2, t: 0.7 }, { type: 'perle-rang', on: 3, t: 0.8, d: 4 }, { type: 'chaine', on: 2, t: 0.4, len: 20, beads: 2, d: 3 }];
    const r = neck(`ponts · courbure ${drop}${mirror ? ' · miroir' : ''}`, { rows: [{ type: 'chaine', length: 420 }, { type: 'chapelet', length: 480, pattern: P }], focal: { type: 'aucun' }, items }, { cast: true });
    if (r && !r.parts.some(p => p.tag.startsWith('item:2:chaine'))) bad.push(`ponts · courbure ${drop} : pont absent`);
    if (r) { const A = r.anchorAt([0, 0, 60], ''); if (!A || !Number.isFinite(A.s)) bad.push('point d’accroche introuvable'); }
  }
  // le tracé tient la longueur demandée sur toute la plage
  for (let L = 300; L <= 900; L += 50) { if (seen++ % pn !== pi) continue; n++; const T = track(L); if (Math.abs(2 * T.half + 12 - L) > 0.5) bad.push(`tracé ${L} mm : ${(2 * T.half + 12).toFixed(1)} mm`); }
  return n;
}

if (import.meta.url === `file://${process.argv[1]}`) {
  const Module = (await import('manifold-3d')).default, { buildRing } = await import('../src/ring.js'), { setCSG } = await import('../src/motifs.js');
  const wasm = await Module(); wasm.setup(); setCSG(wasm);
  const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
  const bad = [], t0 = Date.now(), n = necklaceCases(buildRing, mats, wasm, bad);
  console.log(`${n} colliers testés en ${((Date.now() - t0) / 1000).toFixed(0)} s, ${bad.length} anomalie(s)`); bad.forEach(b => console.log('  ✗ ' + b));
  process.exit(bad.length ? 1 : 0);
}
