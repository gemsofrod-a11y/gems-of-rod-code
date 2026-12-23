// Contrôle de fabrication sur tout le catalogue (lancé par la CI à chaque compilation) :
//  - aucune pièce flottante (contrôle au 0,02 mm sur les maillages réels) ;
//  - métal fusionnable en un seul solide étanche (export STL pour la fonte).
import * as THREE from 'three';
import Module from 'manifold-3d';
import { buildRing, checkLinks, prongPlan, DEFAULT, SHANKS, PROFILES, SETTINGS, ACCENTS } from '../src/ring.js';
import { CUTS } from '../src/cuts.js';
import { setCSG, MOTIFS, PLATEAUX, SIGNET_BODIES, SIGNET_DEFAULT } from '../src/motifs.js';
import { ENGRAVINGS, FONT_STYLES } from '../src/engrave.js';
import { gemSeats, gemGaps, seatCutters, cutSeats, gemIntrusions, intrusionExempt, confirmCuts } from '../src/fab.js';
import { BAILS } from '../src/bail.js';
import { shellsOf } from '../src/cast.js';
import { necklaceCases } from './test-necklace.mjs';
import { earCases } from './test-ear.mjs';
const wasm = await Module(); wasm.setup(); setCSG(wasm);   // gravure en creux de la chevalière
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const bad = []; let n = 0;
function solid(ring) {
  const list = [];
  for (const p of ring.parts) if (p.kind === 'metal') for (const g of shellsOf(p.mesh)) {   // volumes lus un à un, comme à l'export
    const q = g.attributes.position;
    const m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) });
    m.merge(); const part = new wasm.Manifold(m);
    if (part.volume() <= 0) throw new Error(`« ${p.name} » retourné (volume ${part.volume().toFixed(2)} mm³)`);   // un solide retourné serait soustrait
    list.push(part);
  }
  const u = wasm.Manifold.union(list); for (const x of list) x.delete();   // mémoire WASM libérée à chaque cas
  return u;
}
// métal fusionné : un seul morceau (les miettes de volume nul laissées par la fusion ne comptent pas)
// modèles connus pour trancher le métal (aucun aujourd'hui)
const KNOWN_CUT = new Set();
// PART=i/n : un cas sur n (parts lancées en parallèle par scripts/parts.mjs) ; chaque cas va à une part et une seule
const [pi, pn] = (process.env.PART || '0/1').split('/').map(Number); let seen = 0; const mine = () => seen++ % pn === pi;
function run(label, cfg, expectOK = true, stl = false, check) {
  if (!mine()) return; n++;
  const ring = buildRing({ ...DEFAULT, ...cfg }, mats), L = checkLinks(ring.parts), ok = !L.floating.length;
  if (ok !== expectOK) bad.push(`${label} : ${ok ? 'relié (attendu flottant)' : [...new Set(L.floating.map(p => p.name))].join(', ')}`);
  if (stl) { try { const u = solid(ring); if (u.isEmpty()) throw new Error('solide vide'); const parts = u.decompose(), k = parts.filter(c => c.volume() > 0.01).length; parts.forEach(c => c.delete()); u.delete(); if (k !== 1) throw new Error(`${k} morceaux après fusion`); } catch (e) { bad.push(`${label} : métal non étanche (${e.message || e})`); } }
  // pierre de chaton qui entre dans le corps, un motif ou un autre chaton (19/12/2026) : jamais dans un modèle relié
  if (expectOK && !KNOWN_CUT.has(label)) { const P = ring.parts.filter(p => p.kind !== 'calque'), I = confirmCuts(wasm, gemIntrusions(P, p => L.W[P.indexOf(p)], 0.3, intrusionExempt({ ...DEFAULT, ...cfg })), ps => solid({ parts: ps }));
    if (I.length) bad.push(`${label} : pierre qui entre dans le métal (${I.map(x => `${x.gem} → ${x.into} reste ${x.left.toFixed(2)} mm`).join(', ')})`); }
  if (check) { const why = check(ring); if (why) bad.push(`${label} : ${why}`); }
}
const cuts = ['rond', 'ovale', 'coussin', 'princesse', 'radiant', 'emeraude', 'asscher', 'poire', 'marquise', 'coeur', 'trillion', 'baguette', 'ancienne', 'rose', 'cabochon-ovale'];
for (const [set] of SETTINGS) for (const cut of cuts) for (const halo of set === 'tension' ? [0] : [0, 1])
  run(`serti ${set} · ${cut} · halo ${halo}`, { setting: set, cut, halo, shankStyle: set === 'tension' ? 'tension' : 'effile', pave: false }, true, cut === 'ovale');
run('perle', { cut: 'perle', gem: 'perle-akoya', center: 8, halo: 0, pave: false, shankStyle: 'effile' }, true, true);
for (const [st] of SHANKS) for (const [pr] of PROFILES)
  run(`corps ${st} · ${pr}`, { shankStyle: st, profile: pr, halo: st === 'tension' ? 0 : 1, pave: true, setting: st === 'chevaliere' ? 'clos-ras' : 'griffes', cut: st === 'chevaliere' ? 'cabochon-ovale' : 'rond', center: st === 'chevaliere' || st === 'tension' ? 5 : 6.5 }, true, pr === 'confort');
for (const [ac] of ACCENTS) for (const st of ['effile', 'fendu', 'cathedrale', 'droit', 'eternite']) run(`accent ${ac} · ${st}`, { accent: ac, shankStyle: st, pave: true }, true, st === 'fendu');
for (const ac of ['rond', 'princesse', 'baguette']) for (const accent of ['grains', 'rail', 'etoile']) run(`accent ${accent} · ${ac}`, { accentCut: ac, accent, pave: true, halo: 1 }, true, true);
// grains et pierres du pavé posés sur la courbe réelle du profil (un profil bombé retombe vers les bords)
for (const [ac] of ACCENTS) for (const profile of ['demi-jonc', 'couteau', 'rond', 'confort', 'plat', 'carre']) run(`accent ${ac} · profil ${profile}`, { accent: ac, profile, pave: true }, true);
for (const off of [[2, 0, 0], [0, 1.5, 0], [0, 0, 1.2]]) run(`déplacement ${off}`, { head: { off } }, true, true);
run('le corps ne suit pas', { follow: false, head: { off: [0, 1.5, 0] } }, false);
for (const thick of [-0.3, 0.5]) run(`épaisseur ${thick}`, { thick }, true, true);
run('courbure', { shankStyle: 'effile', shankBend: 2.5, head: { bend: 0.6 } }, true, true);
run('toi et moi', { shankStyle: 'toi-et-moi', gem2: 'saphir', cut: 'poire', pave: true }, true, true);
for (const st of ['effile', 'fendu', 'double']) run(`trilogie ${st}`, { shankStyle: st, halo: 0, pave: true, sides: [{ th: -0.7, d: 3 }, { th: 0.7, d: 3 }] }, true, true);
run('chaton ajouté décollé', { shankStyle: 'effile', halo: 0, pave: false, sides: [{ th: 0.5, d: 4, off: [0, 1.0, 0] }] }, false);
// Nombre de griffes : le moteur pose exactement le nombre que l'interface affiche, pour chaque taille et serti à griffes.
let nProngs = 0;
for (const cut of CUTS.filter(c => !['cabochon', 'pearl', 'briolette'].includes(c.style))) for (const set of ['griffes', 'griffes-doubles', 'griffes-v', 'griffe-aigle', 'couronne']) for (const asked of [3, 4, 6, 8]) {
  if (!mine()) continue;
  const plan = prongPlan(cut.id, set, asked), ring = buildRing({ ...DEFAULT, cut: cut.id, setting: set, prongs: asked, halo: 0, pave: false, stage: 1 }, mats);
  const made = new Set(ring.parts.filter(p => p.tag.startsWith('prong:main:')).map(p => p.tag)).size;
  nProngs++;
  if (made !== plan.count) bad.push(`griffes ${cut.id} · ${set} · demandé ${asked} : ${made} posées, ${plan.count} annoncées`);
  if (!plan.choices.includes(plan.count)) bad.push(`griffes ${cut.id} · ${set} : ${plan.count} hors des choix ${plan.choices}`);
  // symétrie gauche/droite : chaque griffe a sa jumelle de l'autre côté de la pierre (marquise : il en manquait une)
  const tips = {}; for (const p of ring.parts.filter(p => p.tag.startsWith('prong:main:'))) {
    const b = new THREE.Box3().setFromObject(p.mesh), c = b.getCenter(new THREE.Vector3()); (tips[p.tag] = tips[p.tag] || []).push(c);
  }
  const cs = Object.values(tips).map(l => l.reduce((a, v) => a.add(v), new THREE.Vector3()).multiplyScalar(1 / l.length));
  const lone = cs.filter(c => !cs.some(o => Math.abs(o.x + c.x) < 0.05 && Math.abs(o.z - c.z) < 0.05));
  if (lone.length) bad.push(`griffes ${cut.id} · ${set} · ${plan.count} : ${lone.length} griffe(s) sans jumelle de l'autre côté`);
}
n += nProngs;
// Corps sans cassure : d'un pas de balayage au suivant, l'axe du corps tourne de moins de 8°
// (1,4° pour un anneau rond) ; l'épaulé à degrés a des marches voulues et n'est pas contrôlé.
let nSmooth = 0;
const kink = ring => {
  let worst = 0;
  for (const p of ring.parts.filter(p => p.tag.startsWith('shank') && p.tag !== 'shank:bout')) {
    const a = p.mesh.geometry.attributes.position, M = 32, rows = Math.floor((a.count - 2) / M), c = [];
    for (let i = 0; i < rows; i++) { const v = new THREE.Vector3(); for (let j = 0; j < M; j++) v.add(new THREE.Vector3().fromBufferAttribute(a, i * M + j)); c.push(v.multiplyScalar(1 / M)); }
    for (let i = 1; i < rows - 1; i++) worst = Math.max(worst, c[i].clone().sub(c[i - 1]).angleTo(c[i + 1].clone().sub(c[i])) * 180 / Math.PI);
  }
  return worst;
};
// (épaulé, tressé, facetté : angles voulus — marches, brins qui s'entrecroisent, pans plats)
for (const [st] of SHANKS.filter(([id]) => !['epaule', 'tresse', 'facette'].includes(id))) for (const bend of [-3, -1.5, 0, 2, 3]) {
  nSmooth++;
  const w = kink(buildRing({ ...DEFAULT, shankStyle: st, shankBend: bend, halo: 0, pave: false, stage: 2 }, mats));
  if (w > 8) bad.push(`courbure ${st} ${bend} mm : cassure de ${w.toFixed(1)}° dans le corps`);
}
n += nSmooth;
// Sélection d'un seul élément : toucher la griffe 1 ne surligne qu'elle (pas la griffe 10).
run('sélection griffe 1 sur 10', { setting: 'couronne', prongs: 10, halo: 0, pave: false, select: ['prong:main:1'] }, true, false,
  r => { const tags = new Set(r.parts.filter(p => p.picked).map(p => p.tag)); return tags.size === 1 && tags.has('prong:main:1') ? null : `surligné : ${[...tags].join(', ')}`; });
run('griffe déplacée seule', { setting: 'griffes', halo: 0, pave: false, head: { prong: { 2: { off: [0.4, 0.3, -0.2] } } } }, true, true);
run('rails et griffes épaissis un par un', { head: { railR: 0.45, lowRailR: 0.5, prong: { 1: { r: 0.5, bend: 0.3 } } } }, true, true);
// Chevalière : chaque forme de plateau, gravure en creux (vraiment creusée), en relief, en miroir, ou pierre sertie.
const CHEV = { mode: 'chevaliere', shankStyle: 'chevaliere', halo: 0, pave: false };
for (const [shape] of PLATEAUX) {
  run(`chevalière ${shape} · creux`, { ...CHEV, signet: { shape, text: 'GR' } }, true, true, r => r.parts.some(p => p.kind === 'mark') ? 'gravure non creusée' : null);
  run(`chevalière ${shape} · relief miroir`, { ...CHEV, signet: { shape, text: 'ÉA', textMode: 'relief', mirror: true, font: 'baton' } }, true, true, r => r.parts.some(p => p.tag === 'gravure') ? null : 'monogramme absent');
  run(`chevalière ${shape} · pierre`, { ...CHEV, signet: { shape, face: 'pierre', gem: 'onyx', cut: 'cabochon-ovale', stoneD: 8 } }, true, true, r => r.stones.length === 1 ? null : 'pierre absente');
}
// Corps de chevalière (plateau posé, monobloc, anglaise, tank, ceinturon) × chaque forme de plateau : un seul bloc.
for (const [body] of SIGNET_BODIES) for (const [shape] of PLATEAUX) run(`chevalière ${body} · ${shape}`, { ...CHEV, profile: 'plat', signet: { body, shape, text: 'R' } }, true, shape === 'ovale');
// Gravures : chaque motif vraiment creusé dans le plateau (sinon le calque resterait affiché), sur l'anneau, à l'intérieur, en relief ;
// chaque police ; pierres au détail posées sur le plateau.
let nGrav = 0;
const engraved = r => r.parts.some(p => p.kind === 'calque') ? 'gravure non creusée' : null;
for (const [pattern] of ENGRAVINGS) {
  nGrav++; run(`gravure ${pattern} · plateau`, { ...CHEV, signet: { body: 'monobloc', face: 'lisse' }, elements: [{ type: 'gravure', pattern, on: 'plateau', engraved: true, size: 8 }] }, true, false, engraved);
}
for (const on of ['anneau', 'interieur']) for (const pattern of ['ecorce', 'guilloche', 'fleur-de-lys']) {
  nGrav++; run(`gravure ${pattern} · ${on}`, { shankStyle: 'droit', topW: 3, halo: 0, pave: false, elements: [{ type: 'gravure', pattern, on, th: on === 'interieur' ? Math.PI : 0.9, engraved: true, size: 2.5 }] }, true, on === 'anneau' && pattern === 'ecorce', engraved);
}
run('gravure en relief', { ...CHEV, signet: { face: 'lisse' }, elements: [{ type: 'gravure', pattern: 'etoile', on: 'plateau', engraved: true, relief: true, size: 6 }] }, true, true, r => r.parts.some(p => p.kind === 'metal' && p.tag === 'elem:1') ? null : 'relief absent');
run('calque avant gravure', { ...CHEV, elements: [{ type: 'gravure', pattern: 'clous', on: 'plateau', size: 7 }] }, true, false, r => r.parts.some(p => p.kind === 'calque') ? null : 'calque absent');
for (const [font] of FONT_STYLES) { nGrav++; run(`texte ${font}`, { ...CHEV, signet: { face: 'lisse' }, elements: [{ type: 'texte', text: 'Sébastien', font, on: 'plateau', engraved: true, textSize: 2.4 }] }, true, false, engraved); }
run('inscription intérieure', { ...CHEV, elements: [{ type: 'texte', text: 'Pour toujours ♥ 30.11.2026', font: 'capitales', on: 'interieur', engraved: true, textSize: 1.3 }] }, true, true, engraved);
// image gravée (armoiries) : écu sombre percé d'un cercle clair, seuillé puis creusé dans le plateau
const shield = (() => { const w = 120, h = 140, px = new Uint8Array(w * h).fill(255);
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) { const u = (x - 60) / 55, v = (y - 60) / 60; if (Math.abs(u) < 1 && (v < 0.3 ? v > -1 : u * u + (v - 0.3) ** 2 * 1.5 < 1) && Math.hypot(x - 60, y - 60) > 25) px[y * w + x] = 30; }
  return { w, h, data: Buffer.from(px).toString('base64') }; })();
for (const on of ['plateau', 'anneau']) { nGrav++; run(`image gravée · ${on}`, { ...CHEV, signet: { face: 'lisse' }, elements: [{ type: 'image', img: shield, on, th: 0.9, size: on === 'plateau' ? 8 : 4, engraved: true }] }, true, on === 'plateau', engraved); }
run('image gravée en relief inversée', { ...CHEV, signet: { face: 'lisse' }, elements: [{ type: 'image', img: shield, invert: true, on: 'plateau', size: 8, engraved: true, relief: true }] }, true, true, r => r.parts.some(p => p.tag === 'elem:1' && p.kind === 'metal') ? null : 'relief absent');
run('pierres au détail sur le plateau', { ...CHEV, signet: { body: 'monobloc', face: 'lisse' }, elements: [{ type: 'pierre-clos', on: 'plateau', px: 0, size: 2.5 }, { type: 'pierre-grains', on: 'plateau', px: 2.6, size: 1.8 }, { type: 'pierre-etoile', on: 'plateau', px: -2.6, size: 1.8 }] }, true, true,
  r => r.stones.length === 3 ? null : `${r.stones.length} pierres au lieu de 3`);
run('chevalière pavée, corps droit', { ...CHEV, shankStyle: 'droit', pave: true, signet: { text: 'M' } }, true, true);
// Création libre : chaque motif sur quatre corps, seul puis à plusieurs, tout relié et fusionnable.
let nMotifs = 0;
// pavé de surface et perlage : faits pour une surface large ou un bord, testés à part (lot 3) ; pas sur un anneau fin
const SURFACE_MOTIFS = ['pierre-pave', 'millegrain'];
for (const [type] of MOTIFS.filter(([id]) => !SURFACE_MOTIFS.includes(id))) for (const st of ['droit', 'effile', 'fendu', 'chevaliere']) {
  nMotifs++; run(`motif ${type} · ${st}`, { mode: 'libre', shankStyle: st, halo: 0, pave: false, elements: [{ type, th: 0.1, rot: 30 }] }, true, st === 'effile');
}
// Miroir : chaque motif retourné reste soudé et fusionnable (faces remises dans le bon sens)
for (const [type] of MOTIFS.filter(([id]) => !SURFACE_MOTIFS.includes(id))) { nMotifs++; run(`motif ${type} en miroir`, { mode: 'libre', shankStyle: 'effile', halo: 0, pave: false, elements: [{ type, th: 0.1, rot: 30, mirror: true }] }, true, true); }
// Déplacement et rotation libres (flèches et anneaux du gizmo) : un petit déplacement garde tout soudé,
// un motif tourné reste fusionnable ; soulevé de 3 mm, il doit être signalé flottant.
run('motif déplacé et tourné', { mode: 'libre', shankStyle: 'effile', halo: 0, pave: false, elements: [{ type: 'papillon', th: 0.3, off: [0.4, 0, 0.6], rot3: [0, 35, 8] }] }, true, true);
run('deux fleurs indépendantes', { mode: 'libre', shankStyle: 'effile', halo: 0, pave: false, elements: [{ type: 'fleur', th: 0, rot3: [0, 20, 0] }, { type: 'fleur', th: 0.6, off: [0, 0, 0.8] }] }, true, true, r => r.stones.length === 2 ? null : 'deux pierres attendues');
run('motif soulevé', { mode: 'libre', shankStyle: 'effile', halo: 0, pave: false, elements: [{ type: 'feuille', th: 0, off: [0, 3, 0] }] }, false);
run('chaton tourné', { halo: 0, pave: false, head: { rot: [0, 45, 0], stoneRot: [0, 20, 0] } }, true, true);
run('chaton ajouté tourné', { shankStyle: 'effile', halo: 0, pave: false, sides: [{ th: 0.6, d: 3.5, rot: [0, 30, 6] }] }, true, true);
run('composition libre', { mode: 'libre', shankStyle: 'effile', pave: true, elements: [{ type: 'fleur', th: 0 }, { type: 'feuille', th: 0.45, rot: -20 }, { type: 'feuille', th: -0.45, rot: 200 }, { type: 'volute', th: 0.9 }],
  sides: [{ th: -1, d: 3 }] }, true, true, r => r.stones.length >= 2 ? null : 'pierres manquantes');   // fleur sertie + chaton ajouté (les motifs laissent peu de place au pavé)
// Métal propre à une partie : chaton central, chaton ajouté et élément gardent leur métal, le reste suit la bague.
run('métaux par partie', { mode: 'bague', metal: 'jaune', halo: 0, pave: false, head: { metal: 'gris' }, sides: [{ th: 0.6, d: 3, metal: 'rose' }], elements: [{ type: 'feuille', th: -0.6, metal: 'argent' }], stage: 3 }, true, true, r => {
  const of = t => new Set(r.parts.filter(p => p.kind === 'metal' && p.tag.startsWith(t)).map(p => p.metal));
  const want = [['prong:main', 'gris'], ['top:side1', 'rose'], ['elem:1', 'argent'], ['shank', 'jaune']].filter(([t, m]) => { const s = of(t); return s.size !== 1 || !s.has(m); });
  return want.length ? 'métal inattendu : ' + want.map(([t, m]) => `${t} ≠ ${m} (${[...of(t)]})`).join(', ') : null;
});
// Pierre d'ornement sur un corps à deux branches : sertie dans une branche, sans tige jusqu'à l'autre (demande de Sébastien).
for (const type of ['pierre-grains', 'pierre-clos', 'pierre-griffes', 'pierre-etoile', 'rang-pierres']) run(`${type} sans tige · fendu`, { mode: 'libre', shankStyle: 'fendu', halo: 0, pave: false, elements: [{ type, th: 0.6 }] }, true, false,
  r => r.parts.some(p => p.name.includes('pont')) ? 'tige (pont) encore présente' : null);
// Fabrication (d'après Drakon) : sièges et trous sous les pierres sans couper le métal en morceaux,
// aucune pierre qui en touche une autre dans les modèles, évidement qui allège en gardant un seul bloc.
let nFab = 0;
// sièges creusés comme à l'export (cutSeats : trou de dégagement d'un chaton limité à son chaton)
const solidOnly = (r, pred) => { const ps = r.parts.filter(p => p.kind === 'metal' && pred(p.tag)); return ps.length ? solid({ parts: ps }) : null; };
const seated = r => { const u = solid(r), v0 = u.volume(), v = cutSeats(wasm, u, gemSeats(r.parts), pred => solidOnly(r, pred)), parts = v.decompose(), k = parts.filter(x => x.volume() > 0.01).length;
  const why = k !== 1 ? `${k} morceaux une fois les sièges creusés` : v.volume() >= v0 - 1e-6 && gemSeats(r.parts).length ? 'sièges non creusés' : null;
  parts.forEach(x => x.delete()); v.delete(); return why; };
// 19/12/2026 (retour de Sébastien : STL d'une marquise « pas fermé ») : chaque taille, chaque serti, petite et grande
// pierre — un seul morceau une fois creusé, et le corps jamais entamé par le siège ni par le trou de dégagement
const bodyKept = r => { const why = seated(r); if (why) return why;
  const b = solidOnly(r, t => t.startsWith('shank')); if (!b) return null; const b0 = b.volume(), c = cutSeats(wasm, b, gemSeats(r.parts), () => null), lost = b0 - c.volume(); c.delete();
  return lost > 0.01 ? `corps entamé de ${lost.toFixed(2)} mm³ par les sièges` : null; };
for (const cut of ['rond', 'ovale', 'coussin', 'poire', 'marquise', 'emeraude', 'princesse', 'coeur', 'radiant', 'asscher', 'trillion', 'baguette'])
  for (const setting of ['griffes', 'clos', 'tulipe']) for (const center of [5, 10]) { nFab++; run(`sièges · ${cut} · ${setting} · ${center} mm`, { cut, setting, center, shankStyle: 'effile', halo: 0, pave: false }, true, false, bodyKept); }
// 19/12/2026 (rapport de Sébastien : « le métal se coupe en 20 morceaux une fois les sièges creusés ») : chaque pierre
// d'ornement, sur plusieurs corps et en plusieurs tailles, garde un seul morceau une fois ses sièges creusés (le pavé
// débordait du corps et ses grains ne tenaient plus à rien ; le serti étoilé enfermait sa pierre dans la plaque)
for (const type of ['pierre-clos', 'pierre-cluster', 'pierre-etoile', 'pierre-grains', 'pierre-griffes', 'pierre-pave', 'pierre-rang-onde', 'rang-pierres'])
  for (const shankStyle of ['effile', 'bombe', 'droit']) for (const size of [1.2, 2.5]) { nFab++;
    run(`sièges · ${type} · ${shankStyle} · ${size} mm`, { mode: 'libre', shankStyle, halo: 0, pave: false, metal: 'argent', elements: [{ type, th: 0.6, size, metal: 'rose' }] }, true, false, seated); }
for (const cut of ['rond', 'ovale', 'poire', 'coeur', 'emeraude', 'trillion']) { nFab++;   // marquise de 2,5 mm : ses pointes plongent dans un corps effilé (alerte légitime)
  run(`sièges · serti étoilé · ${cut}`, { mode: 'libre', shankStyle: 'effile', halo: 0, pave: false, elements: [{ type: 'pierre-etoile', th: 0.5, cut, size: 2.5 }] }, true, false, seated); }
// alerte « pierre qui coupe le métal » : doit se déclencher quand une pierre de chaton tranche le corps
const cuts3 = r => { const L = checkLinks(r.parts), P = r.parts.filter(p => p.kind !== 'calque'); return confirmCuts(wasm, gemIntrusions(P, p => L.W[P.indexOf(p)]), ps => solid({ parts: ps })); };
for (const [label, cfg] of [['chaton ajouté enfoncé de 2 mm (création libre)', { mode: 'libre', shankStyle: 'effile', halo: 0, pave: false, sides: [{ th: 0, d: 10, cut: 'marquise', off: [0, -2, 0] }] }],
  ['chaton ajouté traversant (création libre)', { mode: 'libre', shankStyle: 'effile', halo: 0, pave: false, sides: [{ th: 0, d: 10, cut: 'marquise', off: [0, -4, 0] }] }],
  ['chaton rond enfoncé (création libre)', { mode: 'libre', shankStyle: 'droit', halo: 0, pave: false, sides: [{ th: 0, d: 6, off: [0, -1.8, 0] }] }]]) {
  if (!mine()) continue; n++; const r = buildRing({ ...DEFAULT, ...cfg }, mats); if (!cuts3(r).length) bad.push(`alerte · ${label} : pierre qui coupe le métal non signalée`);
}
for (const [label, cfg] of [['solitaire halo pavé', {}], ['trilogie', { shankStyle: 'effile', halo: 0, pave: false, sides: [{ th: -0.5, d: 4 }, { th: 0.5, d: 4 }] }], ['micro-pavé', { accent: 'micro' }], ['serti étoilé', { accent: 'etoile' }],
  ['éternité', { shankStyle: 'eternite', accent: 'rail' }], ['chevalière pierre', { ...CHEV, signet: { face: 'pierre' } }], ['pierres posées', { mode: 'libre', shankStyle: 'droit', halo: 0, pave: false, elements: [{ type: 'pierre-clos', th: 0.3 }, { type: 'rang-pierres', th: -0.4 }, { type: 'pierre-griffes', th: 0.8 }] }]]) {
  nFab++; run(`sièges · ${label}`, cfg, true, false, seated);
  nFab++; run(`écart entre pierres · ${label}`, cfg, true, false, r => { const g = gemGaps(gemSeats(r.parts)); return g.pairs.length ? `${g.pairs.length} paire(s) de pierres se touchent (${g.min.toFixed(2)} mm)` : null; });
}
for (const [label, cfg] of [['bague large', { shankStyle: 'effile', bottomW: 3.2, bottomT: 2.2, topW: 3, halo: 0, pave: false, hollow: { on: true, wall: 0.8 } }],
  ['chevalière anglaise', { ...CHEV, signet: { body: 'anglaise', face: 'lisse' }, hollow: { on: true, wall: 0.8 } }], ['chevalière monobloc gravée', { ...CHEV, profile: 'plat', signet: { body: 'monobloc', text: 'GR' }, hollow: { on: true, wall: 1 } }]]) {
  nFab++; run(`évidée · ${label}`, cfg, true, true, r => {
    if (!r.hollowed) return 'rien d’évidé'; const A = solid(buildRing({ ...DEFAULT, ...cfg, hollow: null }, mats)), B = solid(r), full = A.volume(), v = B.volume(); A.delete(); B.delete();
    return v < full * 0.97 ? null : `poids presque inchangé (${v.toFixed(0)} / ${full.toFixed(0)} mm³)`; });
}
// Lot 3 (d'après Drakon) : rang ondulé et dégradé, pavé de surface, micro-cluster, perlage, serti tulipe
const noTouch = r => { const g = gemGaps(gemSeats(r.parts)); return g.pairs.length ? `${g.pairs.length} paire(s) de pierres se touchent` : null; };
for (const [label, cfg] of [
  ['rang ondulé dégradé', { mode: 'libre', shankStyle: 'effile', topW: 4, halo: 0, pave: false, elements: [{ type: 'pierre-rang-onde', th: 0, count: 11, size: 1, sizeEnd: 2.2, wave: 1.2, waves: 1.5 }] }],
  ['pavé de surface plateau', { ...CHEV, profile: 'plat', signet: { body: 'monobloc', face: 'lisse' }, elements: [{ type: 'pierre-pave', on: 'plateau', width: 9, length: 11 }] }],
  ['pavé rectangle', { ...CHEV, profile: 'plat', signet: { body: 'monobloc', face: 'lisse', shape: 'rectangle', w: 10, l: 14 }, elements: [{ type: 'pierre-pave', on: 'plateau', width: 8, length: 12, shape: 'rectangle', size: 1.3 }] }],
  ['micro-cluster', { mode: 'libre', shankStyle: 'effile', halo: 0, pave: false, elements: [{ type: 'pierre-cluster', th: 0 }] }],
  ['perlage du serti clos', { setting: 'clos', halo: 0, pave: false, shankStyle: 'effile', head: { millegrain: true } }],
  ['perlage du plateau', { ...CHEV, signet: { millegrain: true } }],
  ['rang de perlage', { mode: 'libre', shankStyle: 'droit', halo: 0, pave: false, elements: [{ type: 'millegrain', th: 0.3 }] }]]) { nFab++; run(`lot 3 · ${label}`, cfg, true, true, noTouch); }
for (const cut of ['rond', 'ovale', 'coussin', 'poire', 'marquise', 'emeraude']) { nFab++; run(`serti tulipe · ${cut}`, { setting: 'tulipe', cut, halo: 0, pave: false, shankStyle: 'effile' }, true, cut === 'ovale'); }
// Lot 4 (d'après Drakon) : nouveaux corps, pendentif à bélière, jonc, créole, ajourés percés de part en part
for (const st of ['bombe', 'tresse', 'infini', 'criss-cross', 'facette']) for (const mode of ['bague', 'libre']) { nFab++; run(`corps ${st} · ${mode}`, { shankStyle: st, mode, halo: mode === 'bague' ? 1 : 0, pave: mode === 'bague' }, true, true, noTouch); }
for (const [label, cfg] of [['pendentif', { jewel: 'pendentif', halo: 0, pave: false }], ['pendentif halo poire', { jewel: 'pendentif', halo: 1, cut: 'poire', center: 8, pave: false }], ['pendentif serti clos', { jewel: 'pendentif', setting: 'clos', cut: 'ovale', halo: 0, pave: false }],
  ['jonc bombé', { mode: 'libre', innerD: 60, shankStyle: 'bombe', halo: 0, pave: false }], ['créole pavée', { mode: 'libre', innerD: 16, shankStyle: 'droit', profile: 'rond', halo: 0, pave: true }],
  ['dentelle ajourée', { mode: 'libre', shankStyle: 'bombe', halo: 0, pave: false, elements: [{ type: 'gravure', pattern: 'dentelle', on: 'anneau', th: 0, size: 8, stretch: 0.55, through: true, engraved: true }] }],
  ['voronoï ajouré', { mode: 'libre', shankStyle: 'bombe', halo: 0, pave: false, elements: [{ type: 'gravure', pattern: 'voronoi', on: 'anneau', th: 0, size: 7, stretch: 0.6, through: true, engraved: true }] }]]) { nFab++; run(`lot 4 · ${label}`, cfg, true, true, label.includes('ajour') ? engraved : noTouch); }
// Bélières (demande de Sébastien, 30/11/2026) : chaque modèle soudé au chaton, métal en un seul morceau
for (const type of BAILS.map(b => b[0])) for (const [lb, c] of [['griffes', { halo: 0 }], ['halo poire', { halo: 1, cut: 'poire', center: 8 }], ['serti clos', { setting: 'clos', cut: 'ovale', halo: 0 }], ['marquise', { cut: 'marquise', halo: 0 }]]) for (const size of [2.5, 8]) {
  nFab++; run(`bélière ${type} · ${lb} · Ø ${size}`, { jewel: 'pendentif', pave: false, ...c, bail: { type, size } }, true, true, r => { const st = gemSeats(r.parts), g = gemGaps(st).pairs.filter(x => x[2] < 0.02); return g.length ? `pierres qui se touchent (${g.map(x => st[x[0]].part.name + ' / ' + st[x[1]].part.name).join(', ')})` : (type === 'pavee' && size >= 8 && !r.parts.some(p => p.tag.startsWith('bailstone')) ? 'bélière pavée sans diamant' : null); });
}
// Gravure déplacée au gizmo (demande de Sébastien) : flèche Y, anneau bleu (du plateau vers le corps), anneau rouge ;
// le calque doit exister, rester collé au métal, et être réellement descendu sur le corps quand on le demande
const calqueBox = r => { const b = new THREE.Box3(); r.parts.filter(p => p.kind === 'calque').forEach(p => b.expandByObject(p.mesh)); return b; };
for (const [lb, E, down] of [['plateau', { on: 'plateau' }, false], ['plateau → corps (anneau bleu)', { on: 'plateau', rot3: [0, 0, -45] }, true], ['plateau → corps (flèche Y)', { on: 'plateau', off: [3, -6, 0] }, true],
  ['anneau · flèche Y', { on: 'anneau', th: 0.9, off: [0, -3, 0] }, true], ['anneau · anneau rouge', { on: 'anneau', th: 0.9, rot3: [40, 0, 0] }, true], ['anneau · anneau bleu', { on: 'anneau', th: 0.9, rot3: [0, 0, -40] }, true], ['intérieur', { on: 'interieur' }, true]])
  for (const body of ['monobloc', 'pose']) { nGrav++; run(`gravure déplacée · ${lb} · ${body}`, { mode: 'chevaliere', signet: { ...SIGNET_DEFAULT, face: 'lisse', body }, profile: 'plat', halo: 0, pave: false, elements: [{ type: 'gravure', pattern: 'martele', size: 6, ...E }] }, true, false, r => {
    const b = calqueBox(r); if (b.isEmpty()) return 'calque absent';
    const top = r.parts.filter(p => p.tag === 'plateau').reduce((m, p) => Math.max(m, new THREE.Box3().setFromObject(p.mesh).max.y), -Infinity);
    if (down && b.getCenter(new THREE.Vector3()).y > top - 1) return 'le calque n\'est pas descendu sur le corps';
    if (!down && b.min.y < top - 1) return 'le calque a quitté le plateau';
  }); }
// Posé partout (01/12/2026) : projecteur orienté au gizmo, le calque épouse le métal (plateau, flanc, côté, épaule),
// se creuse dans le métal, et les déformations (courbure, ondulation, inclinaison, évasement) gardent un dessin valable
for (const [lb, E] of [['plateau', {}], ['flanc', { th: 1.25 }], ['côté de la tête', { rot3: [90, 0, 0], off: [0, -3.5, 0] }], ['épaule tournée', { th: -1.0, rot3: [0, 0, 25] }],
  ['déformé', { th: 1.1, bend: 0.6, wave: 0.4, waveN: 2, shear: 20, taper: 0.3 }]]) for (const engraved of [false, true]) for (const body of ['monobloc', 'pose']) {
  nGrav++;
  run(`posé partout · ${lb}${engraved ? ' · gravé' : ''} · ${body}`, { mode: 'chevaliere', signet: { ...SIGNET_DEFAULT, face: 'lisse', body }, profile: 'plat', halo: 0, pave: false,
    elements: [{ type: 'gravure', pattern: 'nid', size: 7, on: 'libre', engraved, ...E }] }, true, engraved, r => {
    if (engraved) return null;
    const b = calqueBox(r); if (b.isEmpty()) return 'calque absent';
    // le calque colle au métal : son centre est à moins de 1 mm d'une pièce de métal
    const c = b.getCenter(new THREE.Vector3());
    const near = r.parts.some(p => p.kind === 'metal' && new THREE.Box3().setFromObject(p.mesh).expandByScalar(1).containsPoint(c));
    return near ? null : 'calque loin du métal';
  });
}
// Boucles d'oreilles (phase 3, 01/12/2026) : puce, dormeuse, pendante (tête pierre ou bille) ; créole avec breloque
for (const type of ['puce', 'dormeuse', 'pendante']) for (const [lb, c] of [['griffes', { halo: 0 }], ['serti clos', { setting: 'clos', cut: 'ovale', halo: 0 }], ['halo poire', { halo: 1, cut: 'poire' }], ['cœur', { cut: 'coeur', halo: 0 }]])
  for (const extra of [{}, { top: 'bille', lever: true, len: 14 }]) { nFab++; run(`boucle ${type} · ${lb}${extra.top ? ' · bille/levier' : ''}`, { jewel: 'boucle', center: 5, pave: false, ...c, earring: { type, ...extra } }, true, true); }
for (const d of [3, 5]) { nFab++; run(`créole ornée · breloque Ø ${d}`, { mode: 'libre', jewel: 'creole', innerD: 16, shankStyle: 'droit', profile: 'rond', halo: 0, pave: true, charm: { on: true, d } }, true, true); }
// Bracelets (phase 4, 01/12/2026) : jonc ouvert (billes, pierres), manchette, tennis, gourmette, jonc décoré partout
{
  const base = { mode: 'libre', jewel: 'jonc', innerD: 60, shankStyle: 'bombe', halo: 0, pave: false, bottomW: 3, topW: 2.4, bottomT: 2, topT: 2.2 };
  for (const [lb, extra] of [['jonc ouvert · billes', { bracelet: { type: 'ouvert' } }], ['jonc ouvert · pierres', { bracelet: { type: 'ouvert', ends: 'pierre', endGem: 'rubis' } }],
    ['manchette', { profile: 'plat', bracelet: { type: 'manchette', gap: 30, width: 24 } }], ['manchette · têtes billes', { profile: 'plat', bracelet: { type: 'manchette', gap: 20, ends: 'bille' } }],
    ['tennis Ø 2,5', { bracelet: { type: 'tennis', stone: 2.5 } }], ['tennis Ø 4', { bracelet: { type: 'tennis', stone: 4 } }],
    ['gourmette', { bracelet: { type: 'gourmette' } }], ['gourmette fine', { bracelet: { type: 'gourmette', wire: 0.7, plateL: 20 } }],
    ['jonc décoré ×10', { elements: [{ type: 'fleur', th: 0, repeat: 10 }] }]]) { nFab++; run(`bracelet ${lb}`, { ...base, ...extra }, true, true); }
}
// Pendentifs (phase 5, 01/12/2026) : médaille sans pierre (formes, rebord, gravée), cadres de forme libre (simples, doubles,
// avec halo), pierres libres autour, motifs posés à plat : tout relié à la bélière, un seul morceau de métal
{
  const P = { jewel: 'pendentif', halo: 0, pave: false, bail: { type: 'anneau' } };
  const cases = [];
  for (const shape of ['rond', 'ovale', 'coeur', 'carre', 'ecusson']) for (const rim of [false, true]) cases.push([`médaille ${shape}${rim ? ' · rebord' : ''}`, { ...P, medal: { on: true, shape, rim } }]);
  cases.push(['médaille gravée', { ...P, medal: { on: true, shape: 'rond', rim: true }, elements: [{ type: 'texte', text: 'Léa', font: 'anglaise', on: 'libre', textSize: 3, engraved: true }] }]);
  for (const shape of ['cercle', 'ovale', 'coeur', 'etoile', 'goutte', 'losange']) for (const dbl of [false, true]) cases.push([`cadre ${shape}${dbl ? ' double' : ''}`, { ...P, cut: 'rond', frame: { shape, double: dbl } }]);
  cases.push(['cadre cœur + halo poire', { ...P, halo: 1, cut: 'poire', frame: { shape: 'coeur' } }]);
  cases.push(['pierres libres ×3', { ...P, sides: [{ th: 2.2, d: 3 }, { th: 3.14, d: 3.5 }, { th: -2.2, d: 3 }] }]);
  cases.push(['motifs autour', { ...P, elements: [{ type: 'feuille', th: 1.9 }, { type: 'feuille', th: -1.9, mirror: true }] }]);
  cases.push(['médaille + fleur', { ...P, medal: { on: true, shape: 'rond' }, elements: [{ type: 'fleur', th: 0 }] }]);
  for (const [lb, cfg] of cases) { nFab++; run(`pendentif ${lb}`, cfg, true, true); }
}
// Mode Dessin (01/12/2026) : tracés → fils ronds ou plats, plaques, attaches (bélière, tige de puce, broche) ;
// fil dessiné au doigt sur une bague, soudé à la surface ; tout reste relié et le métal sort en un seul morceau
{
  const heart = Array.from({ length: 21 }, (_, i) => { const t = i / 20 * Math.PI; return [8.8 * Math.sin(t) ** 3, -0.55 * (13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t))]; });
  const leaf = [[0, -6], [1.5, -3], [2.5, 0], [1.5, 3], [0, 6]], zig = [[-5, 0], [-2.5, -2], [0, 0], [2.5, -2], [5, 0]];
  for (const [lb, strokes, mirror] of [['cœur symétrique', [{ pts: heart, w: 1.1 }], true], ['feuille', [{ pts: leaf, w: 1.2 }, { pts: [[0, -6], [0, 6]], w: 0.8 }], true], ['zigzag', [{ pts: zig, w: 1 }], false],
    ['cœur rempli', [{ pts: heart.concat(heart.slice().reverse().map(([x, y]) => [-x, y])), w: 1, fill: true }], false]])
    for (const profile of ['rond', 'plat']) for (const use of ['pendentif', 'puce', 'broche', 'aucune']) {
      nFab++; run(`dessin ${lb} · ${profile} · ${use}`, { mode: 'libre', jewel: 'dessin', noHead: true, halo: 0, pave: false, drawing: { strokes, mirror, profile, thick: 1, use }, bail: { type: 'anneau' } }, true, true);
    }
  const pts = Array.from({ length: 20 }, (_, i) => { const th = 0.6 + i * 0.03; return [Math.sin(th) * 10.4, Math.cos(th) * 10.4, (i - 10) * 0.12]; });
  const ns = pts.map(p => { const l = Math.hypot(p[0], p[1]); return [p[0] / l, p[1] / l, 0]; });
  for (const r of [0.3, 0.5, 1.0]) { nFab++; run(`fil dessiné sur la bague · Ø ${2 * r}`, { mode: 'libre', halo: 0, pave: false, shankStyle: 'droit', elements: [{ type: 'fil', pts, ns, r }] }, true, true); }
}
// Réactivité (01/12/2026) : un calque refait seul (gizmo, curseur) est identique à celui d'une reconstruction complète
{
  const base = { mode: 'chevaliere', signet: { ...SIGNET_DEFAULT, face: 'lisse', body: 'monobloc' }, profile: 'plat', halo: 0, pave: false };
  for (const E0 of [{ type: 'gravure', pattern: 'martele', on: 'anneau', th: 0.9, size: 6 }, { type: 'gravure', pattern: 'fleur-de-lys', on: 'plateau', size: 7 }, { type: 'texte', text: 'GR', font: 'anglaise', on: 'plateau' },
    { type: 'gravure', pattern: 'martele', on: 'plateau', size: 6, engraved: true }]) {
    if (!mine()) continue; n++; nGrav++;
    const E1 = { ...E0, off: [0.6, -0.2, 0.3], rot3: [0, 15, 0] }, preview = E0.engraved ? 0 : undefined;
    const r = buildRing({ ...DEFAULT, ...base, elements: [E0], preview }, mats); r.redoCalque(E1, 0);
    const full = buildRing({ ...DEFAULT, ...base, elements: [E1], preview }, mats);
    const box = x => { const b = new THREE.Box3(); x.parts.filter(p => p.kind === 'calque').forEach(p => b.expandByObject(p.mesh)); return b; };
    const a = box(r), b = box(full);
    if (a.isEmpty() || b.isEmpty() || a.min.distanceTo(b.min) > 1e-6 || a.max.distanceTo(b.max) > 1e-6) bad.push(`calque refait seul (${E0.pattern || E0.type}${E0.engraved ? ', gravé en aperçu' : ''}) : différent de la reconstruction complète`);
    if (r.parts.filter(p => p.kind === 'calque').length !== 1) bad.push(`calque refait seul (${E0.pattern || E0.type}) : ${r.parts.filter(p => p.kind === 'calque').length} calques au lieu d'un`);
  }
}
run('motif décollé', { mode: 'libre', shankStyle: 'droit', halo: 0, pave: false, elements: [{ type: 'coeur', th: 0, h: 1.5 }] }, false);
{ const M = new THREE.MeshBasicMaterial(), mk = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) }; var nNeck = necklaceCases(buildRing, mk, wasm, bad); n += nNeck; var nEar = earCases(buildRing, mk, bad); n += nEar; }
console.log(`${n} cas testés (dont ${nNeck} colliers, ${nProngs} sur le nombre de griffes, ${nSmooth} sur la courbure, ${nMotifs} sur les ${MOTIFS.length} motifs, ${nGrav} sur les gravures, ${nFab} de fabrication), ${bad.length} anomalie(s)`);
bad.forEach(b => console.log('  ✗ ' + b));
process.exit(bad.length ? 1 : 0);
