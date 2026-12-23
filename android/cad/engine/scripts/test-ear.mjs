// Contrôles de l'oreille composée (13/12/2026), lancés par test-links.mjs (et seuls : node scripts/test-ear.mjs) :
//  - chaque bijou possible dans chaque trou, oreille droite et gauche, chaque fermoir : aucune position non finie ;
//  - dessus de la peau : le décor ne s'enfonce jamais dans l'oreille ; dessous : le fermoir est derrière, jamais dedans ;
//  - la tige traverse toute l'épaisseur réelle de l'oreille à cet endroit (plus longue que la peau) ;
//  - un anneau ne traverse l'oreille qu'à son trou (diamètre agrandi s'il le faut) ; la barre industrielle passe deux fois
//    dans le cartilage du rebord et ne touche pas la peau entre les deux trous ;
//  - chaque bijou (décor + tige) est d'un seul tenant.
import * as THREE from 'three';
import { DEFAULT } from '../src/ring.js';
import { CUTS } from '../src/cuts.js';
import { EAR_HOLES } from '../src/ear.js';
import { EAR_BACKS, holeTypes, jewelOfType, defaultJewel } from '../src/piercing.js';

export function earCases(buildRing, mats, bad) {
  let n = 0;
  // PART=i/n : ne construit qu'un cas sur n (parts lancées en parallèle : node scripts/parts.mjs)
  const [pi, pn] = (process.env.PART || '0/1').split('/').map(Number);
  function ear(label, E) {
    n++; if (n % pn !== pi) return;
    let r; try { r = buildRing({ ...DEFAULT, jewel: 'oreille', stage: 3, ear: E }, mats); } catch (e) { bad.push(`oreille ${label} : ${e.message}`); return; }
    r.group.updateMatrixWorld(true);
    for (const p of r.parts) if (!p.mesh.matrixWorld.elements.every(Number.isFinite)) { bad.push(`oreille ${label} : position non finie (${p.name})`); return; }
    const A = r.assembly(); if (A.floating.length) bad.push(`oreille ${label} : ${[...new Set(A.floating.map(f => f.name))].join(', ')}`);
    let R; try { R = r.report(); } catch (e) { bad.push(`oreille ${label} : rapport ${e.message}`); return; } const nl = E.holes.length + (E.chains || []).length; if (R.lines.length !== nl) bad.push(`oreille ${label} : ${R.lines.length} lignes au rapport pour ${nl} bijoux et chaînes`);
    R.holes.forEach(h => { if (h.post != null && !(h.post > h.skin)) bad.push(`oreille ${label} : tige de ${h.post} mm pour ${h.skin} mm de peau (${h.at})`); });
    return r;
  }
  for (const H of EAR_HOLES) for (const t of holeTypes(H.id)) {
    ear(`${H.id} ${t}`, { side: 'droite', holes: [jewelOfType(H.id, t)] });
    if (t !== 'anneau' && t !== 'clicker') for (const [b] of EAR_BACKS) ear(`${H.id} ${t} ${b}`, { side: 'droite', holes: [{ ...jewelOfType(H.id, t), back: b }] });
  }
  // la planche complète (un bijou par trou), oreille droite, gauche, peau transparente
  const all = EAR_HOLES.filter(h => !h.cuff).map(h => defaultJewel(h.id));
  for (const side of ['droite', 'gauche']) ear(`complète ${side}`, { side, holes: all });
  ear('transparente', { side: 'droite', see: true, holes: all });
  // décalages et rotations extrêmes : rien ne doit s'enfoncer
  for (const H of EAR_HOLES) if (H.id !== 'industriel') for (const off of [[-2, 0], [2, 0], [0, -2], [0, 2]]) for (const rot of [0, 90])
    ear(`${H.id} décalé ${off} ${rot}°`, { holes: [{ ...defaultJewel(H.id), off, rot }] });
  // anneaux trop petits : agrandis pour enjamber le bord, jamais au travers de l'oreille
  for (const H of EAR_HOLES) if (H.to) { const r = ear(`${H.id} anneau Ø 2`, { holes: [{ ...jewelOfType(H.id, 'anneau'), R: 1 }] }); }
  // chaînes posées une à une (13/12/2026) : drapées d'un bijou à l'autre (1 à 3 brins), pendantes, perles et bouts ;
  // elles reposent sur la peau sans y entrer, le rapport a une ligne par chaîne ; une chaîne vers un trou vide est signalée
  const studs = ['lobe1', 'lobe2', 'lobe3', 'helix', 'tragus', 'flat', 'daith', 'conque'].map(at => jewelOfType(at, holeTypes(at)[0]));
  const ends = ['', 'perle', 'pierre', 'goutte', 'bille', 'etoile', 'lune', 'coeur'];
  for (const [a, b] of [['lobe1', 'lobe2'], ['lobe2', 'lobe3'], ['lobe1', 'helix'], ['tragus', 'lobe1'], ['flat', 'lobe3'], ['daith', 'conque']]) for (const chain of ['fine', 'forcat', 'boules', 'gourmette', 'trombone'])
    ear(`chaîne ${a}→${b} ${chain}`, { side: 'droite', holes: studs, chains: [{ a: { hole: a }, b: { hole: b }, chain, drop: 5, strands: 3, beads: 2 }] });
  ends.forEach((end, i) => ear(`chaîne pendante ${end || 'nue'}`, { side: i % 2 ? 'gauche' : 'droite', holes: studs, chains: [{ a: { hole: studs[i % studs.length].at }, chain: 'fine', len: 25, end, beads: i % 3 }] }));
  { const r = buildRing({ ...DEFAULT, jewel: 'oreille', stage: 3, ear: { holes: [studs[0]], chains: [{ a: { hole: 'lobe1' }, b: { hole: 'helix' } }] } }, mats); n++;
    if (!r.assembly().floating.length) bad.push('oreille chaîne vers un trou vide : non signalée'); }
  // pendants multi-chaînes : chaque style, motif et bout, dans plusieurs trous
  for (const at of ['lobe1', 'lobe2', 'lobe3', 'tragus', 'helix', 'helix-bas', 'anti-tragus']) for (const style of ['barre', 'gland', 'eventail']) for (const pattern of ['degrade', 'v', 'egal'])
    ear(`cascade ${at} ${style} ${pattern}`, { side: 'droite', holes: [{ ...jewelOfType(at, 'cascade'), style, pattern, n: style === 'gland' ? 12 : 5, end: ends[(at.length + style.length) % ends.length], beads: 1 }] });
  // attache d'une chaîne (23/12/2026) : soudée au bord réel de la pièce, vers le bas quelle que soit la rotation de la pierre, tige
  // réglable ; mesurée ici : sous la pièce, sans tige à 0 mm, et 5 mm plus loin à 5 mm
  const att = r => { const b = new THREE.Box3(), D = new THREE.Box3(); r.parts.forEach(p => { if (p.tag.endsWith(':e0:attache')) b.expandByObject(p.mesh, true); else if (p.tag.endsWith(':e0')) D.expandByObject(p.mesh, true); }); return { b, D }; };
  CUTS.forEach((c, i) => [0, 90, 180, -45].forEach((rot, k) => {
    const el = o => ({ side: 'droite', holes: [{ ...jewelOfType('lobe1', 'libre'), els: [{ kind: 'pierre', gem: 'saphir', cut: c.id, size: 5, rot, set: ['griffes', 'clos'][(i + k) % 2], hook: o }] }], chains: [{ a: { hole: 'lobe1', el: 0 }, chain: 'fine', len: 12 }] });
    const r = ear(`attache ${c.id} ${rot}°`, el()); if (!r) return; const A = att(r);
    if (A.b.isEmpty()) return bad.push(`oreille attache ${c.id} ${rot}° : absente`);
    // de biais (−45°), une pierre longue a son coin plus bas que le bord sous son centre : l'anneau est sous le centre
    if (rot === -45 ? A.b.max.y > A.D.getCenter(new THREE.Vector3()).y - 1 : A.b.min.y > A.D.min.y + 0.6) bad.push(`oreille attache ${c.id} ${rot}° : pas sous la pièce (${(A.b.min.y - A.D.min.y).toFixed(2)} mm)`);
    if (A.D.min.y - A.b.min.y > 1.55) bad.push(`oreille attache ${c.id} ${rot}° : trop loin du bord (${(A.D.min.y - A.b.min.y).toFixed(2)} mm)`);
    if (!k) { n--; const r5 = ear(`attache ${c.id} tige 5 mm`, el({ len: 5 })); const g = r5 ? A.b.min.y - att(r5).b.min.y : 5; if (g < 4 || g > 5.3) bad.push(`oreille attache ${c.id} : tige de 5 mm mesurée ${g.toFixed(2)}`); }
  }));
  // chaîne tendue vers un autre trou : l'attache part du bon côté, contre chaque pierre, et ne touche pas le bijou voisin
  CUTS.forEach((c, i) => [['lobe1', 'helix'], ['lobe1', 'lobe2'], ['lobe2', 'tragus']].forEach(([a, b]) => ear(`attache ${c.id} ${a}→${b}`, { side: i % 2 ? 'gauche' : 'droite',
    holes: [{ ...jewelOfType(a, 'libre'), els: [{ kind: 'pierre', gem: 'saphir', cut: c.id, size: 3, rot: 180 * (i % 2), set: 'griffes' }] }, { ...jewelOfType(b, 'puce'), size: 2.5 }], chains: [{ a: { hole: a, el: 0 }, b: { hole: b }, chain: 'fine', drop: 6 }] })));
  for (const e of [{ kind: 'bille', size: 2 }, { kind: 'perle', bead: 'perle', size: 5 }, { kind: 'motif', motif: 'feuille', size: 7 }, { kind: 'motif', motif: 'papillon', size: 8 }, { kind: 'barrette', len: 8, size: 1.2 }, { kind: 'barrette', len: 8, size: 1.2, rot: 90 }]) for (const a of [0, 90, 180, -120])
    ear(`attache ${e.kind} ${a}°`, { side: 'gauche', holes: [{ ...jewelOfType('lobe2', 'libre'), els: [{ ...e, hook: { a, len: a ? 2 : 0 } }] }], chains: [{ a: { hole: 'lobe2', el: 0 }, chain: 'fine', len: 12 }] });
  // scène de démonstration de l'app (« oreille-chaines », App.kt) : pendant multi-chaînes, puces, manchette et trois chaînes
  ear('démo chaînes', { holes: [
    { at: 'lobe1', type: 'cascade', size: 3, gem: 'diamant', cut: 'rond', style: 'barre', n: 5, len: 12, step: 6, pattern: 'v', spread: 4, chain: 'fine', end: 'goutte', endGem: 'saphir', endSize: 3, beads: 1 },
    { at: 'lobe2', type: 'puce', gem: 'diamant', cut: 'rond', size: 2.6, set: 'griffes', back: 'papillon' },
    { at: 'helix', type: 'puce', gem: 'saphir', cut: 'rond', size: 2.2, set: 'clos', back: 'papillon' },
    { at: 'manchette-milieu', type: 'manchette', bands: 2, wire: 1.1, style: 'pave', gem: 'diamant', size: 1.3, off: [0, 0], rot: 0 }],
  chains: [{ a: { hole: 'lobe2' }, b: { hole: 'helix' }, chain: 'fine', drop: 6, strands: 2, gap: 3, beads: 2, beadGem: 'perle' },
    { a: { hole: 'manchette-milieu' }, b: { hole: 'lobe2' }, chain: 'forcat', drop: 4 }, { a: { hole: 'helix' }, chain: 'fine', len: 18, end: 'etoile' }] });
  // manchettes : chaque emplacement, style, 1 à 4 bandes, avec une chaîne vers le lobe
  for (const H of EAR_HOLES.filter(h => h.cuff)) for (const style of ['lisse', 'perle', 'pave', 'pierre', 'torsade']) for (const bands of [1, 2, 3])
    ear(`manchette ${H.id} ${style} ${bands}`, { side: bands % 2 ? 'droite' : 'gauche', holes: [{ ...jewelOfType(H.id, 'manchette'), style, bands }, studs[0]],
      chains: [{ a: { hole: H.id }, b: { hole: 'lobe1' }, drop: 4 }, { a: { hole: H.id }, len: 12, end: 'pierre' }] });
  // oreille libre (19/12/2026) : trous percés où l'on veut, création libre avec tous les éléments, chaînes accrochées à un
  // élément ou à une autre chaîne, éléments posés le long des chaînes (perle, pierre sertie, pampille, breloque)
  const spots = [[-6, -28], [4, -22], [12, 10], [-14, 4], [6, 24], [0, 0], [16, -8]];
  spots.forEach(([x, y], i) => { for (const t of holeTypes('p1')) ear(`trou libre ${x},${y} ${t}`, { side: i % 2 ? 'gauche' : 'droite', holes: [{ ...jewelOfType('p1', t), at: 'p1', p: [x, y] }] }); });
  const kinds = [{ kind: 'pierre', gem: 'rubis', cut: 'poire', size: 3 }, { kind: 'bille', size: 2 }, { kind: 'perle', bead: 'perle', size: 4 },
    { kind: 'motif', motif: 'feuille', size: 7 }, { kind: 'motif', motif: 'etoile', size: 5 }, { kind: 'barrette', len: 9, size: 1.2, n: 4, gem: 'diamant' },
    { kind: 'barrette', len: 6, size: 1 }, { kind: 'pampille', size: 1.6, len: 18, end: 'goutte', endGem: 'emeraude', endSize: 3, beads: 2 }];
  kinds.forEach((e, i) => {
    const els = [{ kind: 'pierre', gem: 'diamant', size: 2.4, x: 0, y: 0 }, { ...e, x: (i % 3 - 1) * 3, y: -5, rot: i * 30 }];
    ear(`libre ${e.kind} ${i}`, { side: i % 2 ? 'gauche' : 'droite', holes: [{ at: 'lobe1', type: 'libre', els }] });
    ear(`libre trou perso ${e.kind} ${i}`, { holes: [{ at: 'p2', p: [2, 12], type: 'libre', back: 'disque', els }] });
  });
  const free = { at: 'p1', p: [-2, -6], type: 'libre', back: 'disque', els: [{ kind: 'pierre', size: 2.2, x: 0, y: 0 }, { kind: 'motif', motif: 'fleur', size: 6, x: 4, y: -4 }, { kind: 'bille', size: 1.6, x: -3, y: -6 }] };
  const items = [{ kind: 'perle', t: 0.3, size: 3 }, { kind: 'station', t: 0.5, size: 2.5, gem: 'saphir' }, { kind: 'pampille', t: 0.7, len: 10, end: 'perle', endSize: 3 },
    { kind: 'breloque', t: 0.85, motif: 'coeur', size: 5 }, { kind: 'breloque', t: 0.2, motif: 'lune', size: 6, len: 6 }, { kind: 'pampille', t: 0.5, len: 0, end: 'etoile', endSize: 4 },
    // pièces du collier libre (20/12/2026) : chacune directement sur la chaîne, au bout d'une chaîne d'accroche, et tournée
    ...[{ kind: 'perle-clou', bead: 'perle', shape: 'goutte', size: 3 }, { kind: 'grappe', bead: 'grenat', size: 2.4, n: 7 }, { kind: 'gland', n: 9, tl: 12 },
      { kind: 'cabochon', gem: 'labradorite', cut: 'cabochon-poire', size: 5, turn: 180 }, { kind: 'medaille', size: 7, style: 'perle' },
      { kind: 'medaille', size: 8, style: 'pierre', gem: 'rubis' }, { kind: 'initiale', letter: 'M', font: 'anglaise', size: 6 }, { kind: 'initiale', letter: 'S', font: 'didot', size: 5 },
      { kind: 'barrette', size: 10, turn: 90 }, { kind: 'barrette', size: 8 }, { kind: 'cadenas', size: 5 }]
      .flatMap((it, i) => [{ ...it, t: 0.3 + 0.04 * i }, { ...it, t: 0.6, len: 8 + i, chain: i % 2 ? 'forcat' : 'fine' }])];
  for (const side of ['droite', 'gauche']) {
    ear(`chaînes libres ${side}`, { side, holes: [free, studs[0], studs[3]], chains: [
      { a: { hole: 'p1', el: 1 }, b: { hole: 'lobe1' }, chain: 'fine', drop: 5, items },
      { a: { chain: 0, t: 0.5 }, chain: 'forcat', len: 16, end: 'pierre', items: [{ kind: 'perle', t: 0.5, size: 2.5 }] },
      { a: { hole: 'helix' }, b: { chain: 0, t: 0.8 }, chain: 'boules', drop: 3 },
      { a: { hole: 'p1', el: 2 }, chain: 'fine', len: 12, end: 'bille' }] });
    items.forEach((it, i) => ear(`élément sur chaîne ${it.kind} ${i} ${side}`, { side, holes: [studs[0], studs[3]], chains: [{ a: { hole: 'lobe1' }, b: { hole: 'helix' }, drop: 4, items: [it] }, { a: { hole: 'helix' }, len: 20, items: [{ ...it, t: 0.6 }] }] }));
  }
  // scène de démonstration « oreille-creation » / « oreille-chaines-libres » (App.kt), à l'identique
  for (const side of ['droite', 'gauche']) ear(`démo oreille libre ${side}`, { side, holes: [
    { at: 'p1', p: [3, 14], type: 'puce', gem: 'saphir', cut: 'rond', size: 2.4, set: 'clos', back: 'papillon' },
    { at: 'p2', p: [-2, -6], type: 'libre', back: 'disque', rot: 0, els: [
      { kind: 'pierre', gem: 'emeraude', cut: 'poire', size: 3.2, x: 0, y: 0, rot: 0 }, { kind: 'perle', bead: 'perle', size: 2.4, x: 3.2, y: 1.5, rot: 0 },
      { kind: 'motif', motif: 'feuille', size: 4, x: -3.4, y: 1.2, rot: 30 }, { kind: 'barrette', len: 6, size: 1.1, n: 3, gem: 'diamant', x: 0, y: -3.8, rot: 90 },
      { kind: 'bille', size: 1.4, x: 2.6, y: -2.4, rot: 0 }, { kind: 'pampille', size: 1.6, len: 8, x: -2.4, y: -2.8, rot: 0 }] },
    { at: 'lobe1', type: 'puce', gem: 'diamant', cut: 'rond', size: 3, set: 'griffes', back: 'papillon' }], chains: [
    { a: { hole: 'lobe1' }, b: { hole: 'p1' }, chain: 'fine', drop: 5, items: [{ kind: 'perle', t: 0.3, gem: 'perle', size: 2.4 }, { kind: 'station', t: 0.55, gem: 'saphir', size: 2 }, { kind: 'pampille', t: 0.75, len: 6, end: 'goutte', endGem: 'rubis' }] },
    { a: { chain: 0, t: 0.45 }, chain: 'fine', len: 12, end: 'etoile', items: [{ kind: 'breloque', t: 1, motif: 'lune', size: 3 }] }] });
  // chaîne arrière (20/12/2026) : part de la puce, passe sous le lobe et remonte au fermoir (1 à 3 brins, creux, chaque fermoir)
  for (const side of ['droite', 'gauche']) for (const back of ['papillon', 'disque', 'bille']) for (const at of ['lobe1', 'lobe2', 'lobe3']) for (const strands of [1, 2]) {
    const J = { ...jewelOfType(at, 'puce'), gem: 'diamant', cut: 'rond', size: 2.6, set: 'griffes', back };
    ear(`chaîne sous le lobe ${at} ${back} ${strands} ${side}`, { side, holes: [J], chains: [{ a: { hole: at }, b: { hole: at, back: true }, chain: strands > 1 ? 'fine' : 'forcat', drop: 3 + strands, strands, gap: 3,
      items: [{ kind: 'perle', t: 0.25, size: 2 }, { kind: 'breloque', t: 0.5, motif: 'etoile', size: 4 }] }] });
  }
  // scènes de démonstration « oreille-chaine-arriere » / « oreille-pieces » (App.kt), à l'identique
  ear('démo chaîne arrière', { holes: [{ at: 'lobe1', type: 'puce', gem: 'diamant', cut: 'rond', size: 3.2, set: 'griffes', back: 'papillon' },
    { at: 'lobe2', type: 'puce', gem: 'diamant', cut: 'rond', size: 2.4, set: 'griffes', back: 'papillon' }, { at: 'helix', type: 'puce', gem: 'diamant', cut: 'rond', size: 2, set: 'clos', back: 'disque' }],
  chains: [{ a: { hole: 'lobe1' }, b: { hole: 'lobe1', back: true }, chain: 'fine', drop: 4, strands: 2, gap: 4, items: [{ kind: 'perle-clou', t: 0.3, bead: 'perle', shape: 'ronde', size: 2.2 }] },
    { a: { hole: 'lobe2' }, b: { hole: 'lobe1' }, chain: 'fine', drop: 5, items: [{ kind: 'breloque', t: 0.5, motif: 'soleil', size: 4 }] }] });
  ear('démo pièces', { holes: [{ at: 'lobe1', type: 'anneau', R: 3.6, wire: 1, stones: 0 }, { at: 'lobe2', type: 'anneau', R: 3.4, wire: 1, stones: 0 },
    { at: 'helix', type: 'puce', gem: 'saphir', cut: 'rond', size: 2.2, set: 'clos', back: 'disque' }], chains: [
    { a: { hole: 'lobe1' }, b: { hole: 'lobe2' }, chain: 'fine', drop: 9, items: [{ kind: 'perle-clou', t: 0.22, bead: 'perle', shape: 'goutte', size: 2.6 },
      { kind: 'medaille', t: 0.5, size: 5, style: 'perle' }, { kind: 'initiale', t: 0.78, letter: 'S', font: 'didot', size: 4.5 }] },
    { a: { hole: 'helix' }, chain: 'fine', len: 24, items: [{ kind: 'barrette', t: 0.45, size: 7, turn: 90 }, { kind: 'cabochon', t: 0.97, gem: 'labradorite', cut: 'cabochon-poire', size: 4, turn: 180 }] }] });
  ear('chaîne sous le lobe vers une autre puce', { holes: [studs[0], { ...studs[0], at: 'lobe2' }], chains: [{ a: { hole: 'lobe1' }, b: { hole: 'lobe2', back: true }, drop: 4 }] });
  ear('chaîne sous le lobe depuis un trou percé', { holes: [{ at: 'p1', p: [2, -24], type: 'puce', gem: 'saphir', size: 2.4, back: 'papillon' }], chains: [{ a: { hole: 'p1' }, b: { hole: 'p1', back: true }, drop: 5 }] });
  { const r = buildRing({ ...DEFAULT, jewel: 'oreille', stage: 3, ear: { holes: [jewelOfType('helix', 'puce')], chains: [{ a: { hole: 'helix' }, b: { hole: 'helix', back: true } }] } }, mats); n++;
    if (!r.assembly().floating.length) bad.push('oreille chaîne sous le bord depuis l’hélix (trop loin) : non signalée'); }
  { const r = buildRing({ ...DEFAULT, jewel: 'oreille', stage: 3, ear: { holes: [studs[0]], chains: [{ a: { chain: 3, t: 0.5 }, len: 10 }] } }, mats); n++;
    if (!r.assembly().floating.length) bad.push('oreille chaîne vers une chaîne absente : non signalée'); }
  // chaton de la bague sur l'oreille (19/12/2026) : chaque taille × chaque serti, avec ou sans halo, d'un seul tenant
  // (pierre tenue par ses griffes ou son muret, rien qui flotte), posé sur la peau sans y entrer
  for (const c of CUTS) for (const set of ['griffes', 'griffes-v', 'couronne', 'clos', 'demi-clos', 'tulipe']) for (const halo of [0, 1])
    ear(`puce ${c.id} ${set}${halo ? ' halo' : ''}`, { side: 'droite', holes: [{ ...jewelOfType('lobe2', 'puce'), cut: c.id, set, halo, size: 4 }] });
  // palette « Ajouter sur l'oreille » (20/12/2026) : trou percé au centre, éléments de chaque sorte posés au centre (c)
  for (const side of ['droite', 'gauche']) ear(`ajouter au centre ${side}`, { side, holes: [{ at: 'p1', p: 'centre', type: 'libre', back: 'disque', els: [
    { kind: 'pierre', cut: 'poire', size: 3.4 }, { kind: 'perle', size: 3, c: 1 }, { kind: 'bille', size: 1.6, c: 2 }, { kind: 'motif', motif: 'fleur', size: 5, c: 3 },
    { kind: 'barrette', len: 6, size: 1.1, c: 4 }, { kind: 'pampille', size: 1.6, len: 10, c: 5 }] }, { at: 'lobe1', type: 'puce', size: 3 }] });
  for (const c of CUTS) ear(`libre ${c.id}`, { side: 'droite', holes: [{ at: 'lobe2', type: 'libre', back: 'papillon', els: [{ kind: 'pierre', cut: c.id, size: 3.5, x: 0, y: 0 }, { kind: 'pierre', cut: 'rond', size: 2, x: 0, y: -4.5 }] }] });
  return n;
}
if (import.meta.url === `file://${process.argv[1]}`) {
  const { buildRing } = await import('../src/ring.js');
  const M = new THREE.MeshBasicMaterial(), mk = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
  const bad = [], n = earCases(buildRing, mk, bad);
  bad.slice(0, 60).forEach(b => console.log('✗', b)); console.log(`${n} oreilles testées, ${bad.length} anomalie(s)`); process.exit(bad.length ? 1 : 0);
}
