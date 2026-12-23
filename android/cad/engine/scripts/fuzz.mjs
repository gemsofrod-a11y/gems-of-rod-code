// Banc d'essai au hasard (audit du 19/12/2026) : des bijoux tirés au hasard dans tout le catalogue, comme
// un utilisateur qui essaie tout. Signale : plantage du moteur, position non finie, pièce flottante,
// métal en plusieurs morceaux ou retourné (STL de fonte), pierre qui coupe le métal, reconstruction lente.
// node scripts/fuzz.mjs [nombre=400] [graine=1] [stl=1]
import * as THREE from 'three';
import Module from 'manifold-3d';
import { buildRing, checkLinks, DEFAULT, SHANKS, PROFILES, SETTINGS, ACCENTS, METALS } from '../src/ring.js';
import { CUTS } from '../src/cuts.js';
import { GEMS } from '../src/gems.js';
import { setCSG, MOTIFS, PLATEAUX, SIGNET_BODIES, SIGNET_DEFAULT } from '../src/motifs.js';
import { ENGRAVINGS, FONT_STYLES } from '../src/engrave.js';
import { gemIntrusions, intrusionExempt, confirmCuts } from '../src/fab.js';
import { shellsOf } from '../src/cast.js';
import { CHARM_EXCLUDE } from '../src/necklace.js';
import { BAILS } from '../src/bail.js';

const N = +(process.argv[2] || 400), STL = process.argv[4] !== '0';
let seed = +(process.argv[3] || 1);
const rnd = () => { seed = (seed * 1664525 + 1013904223) % 4294967296; return seed / 4294967296; };
const pick = a => a[Math.floor(rnd() * a.length)];
const range = (a, b) => +(a + (b - a) * rnd()).toFixed(2);
const wasm = await Module(); wasm.setup(); setCSG(wasm);
const M = new THREE.MeshBasicMaterial(), mats = { metal: M, facetMetal: M, sel: M, selGem: M, gem: M, float: M, stone: g => new THREE.Mesh(g, M) };
const ids = l => l.map(x => Array.isArray(x) ? x[0] : x.id);
const cutIds = CUTS.map(c => c.id), gemIds = (GEMS || []).map(g => g.id), metals = Object.keys(METALS);
const int = (a, b) => a + Math.floor(rnd() * (b - a + 1));
const facetCuts = CUTS.filter(c => !['pearl', 'briolette'].includes(c.style)).map(c => c.id);

function solid(parts) {
  const list = [];
  for (const p of parts) if (p.kind === 'metal') for (const g of shellsOf(p.mesh)) {
    const q = g.attributes.position;
    const m = new wasm.Mesh({ numProp: 3, vertProperties: new Float32Array(q.array), triVerts: g.index ? new Uint32Array(g.index.array) : Uint32Array.from({ length: q.count }, (_, i) => i) });
    m.merge(); const part = new wasm.Manifold(m);
    if (part.volume() <= 0) throw new Error(`« ${p.name} » retourné ou non fermé (volume ${part.volume().toFixed(2)})`);
    list.push(part);
  }
  const u = wasm.Manifold.union(list); list.forEach(x => x.delete()); return u;
}

function ringCase() {
  const set = pick(ids(SETTINGS)), shank = set === 'tension' ? 'tension' : pick(ids(SHANKS).filter(s => !['tension', 'chevaliere'].includes(s)));
  const cfg = { shankStyle: shank, profile: pick(ids(PROFILES)), setting: set, cut: pick(facetCuts), gem: pick(gemIds), center: range(3.5, 12),
    prongs: pick([3, 4, 5, 6, 8]), halo: set === 'tension' ? 0 : pick([0, 0, 1, 2]), pave: rnd() < 0.5, accent: pick(ids(ACCENTS)), accentCut: pick(['rond', 'princesse', 'baguette']),
    size: Math.round(range(44, 72)), metal: pick(metals), thick: pick([0, 0, -0.3, 0.4]), paveStone: range(0.9, 1.8), haloStone: range(0.9, 1.8) };
  if (rnd() < 0.2) cfg.shankBend = range(0, 3);
  if (rnd() < 0.15) cfg.sides = [{ th: -0.7, d: range(2, 4), cut: pick(facetCuts) }, { th: 0.7, d: range(2, 4), cut: pick(facetCuts) }];
  if (rnd() < 0.1) cfg.hollow = { on: true };
  return ['bague', cfg];
}
function pendantCase() {
  const cfg = { jewel: 'pendentif', halo: pick([0, 1]), pave: false, cut: pick(facetCuts), gem: pick(gemIds), center: range(5, 14), setting: pick(['griffes', 'clos', 'griffes-doubles', 'couronne']),
    prongs: pick([4, 6]), bail: { type: pick(ids(BAILS)), size: range(2.5, 8), thick: range(0.7, 2.2), gap: range(0.3, 3), taper: range(0.25, 1), width: range(1.2, 9), stone: range(0.8, 2) } };
  const r = rnd();
  if (r < 0.2) cfg.medal = { on: true, shape: pick(['rond', 'ovale', 'coeur', 'carre', 'ecusson']), rim: rnd() < 0.5, w: range(6, 40), l: range(6, 45) };
  else if (r < 0.45) cfg.frame = { shape: pick(['cercle', 'ovale', 'coeur', 'etoile', 'goutte', 'losange']), double: rnd() < 0.3, wire: range(0.7, 1.6), size: range(8, 45), spokes: Math.round(range(2, 8)) };
  return ['pendentif', cfg];
}
function earringCase() {
  const type = pick(['puce', 'dormeuse', 'pendante']);
  return ['boucle', { jewel: 'boucle', halo: pick([0, 1]), pave: false, cut: pick(facetCuts), gem: pick(gemIds), center: range(3, 9), setting: pick(['griffes', 'clos']),
    earring: { type, len: range(2, 30), top: pick(['pierre', 'bille']), topD: range(2, 6), hook: range(6, 20), lever: rnd() < 0.3, wire: range(0.6, 1.2) } }];
}
function linkedCase() {                                // bracelets articulés : rivières, demi-rivières, chaînes
  const river = rnd() < 0.5, bracelet = river ? { type: 'tennis', stones: Array.from({ length: int(1, 3) }, () => ({ cut: pick(facetCuts), gem: pick(gemIds), d: range(1.5, 6), turn: rnd() < 0.4, halo: rnd() < 0.15 ? 1 : 0 })), grad: rnd() < 0.4 ? range(0.1, 0.6) : 0, gap: range(0.1, 2), span: rnd() < 0.4 ? range(60, 240) : 360 }
    : { type: 'gourmette', mid: pick(['aucun', 'plaque', 'pierre', 'motif']), plateS: pick(['rect', 'ovale', 'barre']), plateL: range(10, 50), plateW: range(3, 16), cut: pick(facetCuts), gem: pick(gemIds), d: range(3, 12), motif: pick(CHARMS), size: range(5, 16), count: int(1, 5), spread: range(10, 120), halo: rnd() < 0.3 ? 1 : 0 };
  return ['bracelet articulé', { mode: 'libre', jewel: 'jonc', noHead: true, innerD: range(50, 72), halo: 0, pave: false, elements: [], bracelet: { chain: pick(['gourmette', 'figaro', 'forcat', 'trombone', 'marine']), wire: range(0.6, 2.4), setting: pick(['griffes', 'griffes-v', 'clos', 'clos-ras', 'demi-clos', 'couronne']), ...bracelet } }];
}
function braceletCase() {
  if (rnd() < 0.5) return linkedCase();
  const type = pick(['jonc', 'ouvert', 'manchette']);
  return ['jonc', { mode: 'libre', jewel: 'jonc', innerD: range(50, 70), shankStyle: 'bombe', halo: 0, pave: false, bottomW: 3, topW: 2.4, bottomT: 2, topT: 2.2, profile: pick(ids(PROFILES)),
    bracelet: { type, gap: range(8, 45), width: range(6, 45), ends: pick(['bille', 'pierre', 'aucun']), endD: range(3, 14), endGem: pick(gemIds), stone: range(2, 5), gem: pick(gemIds) }, elements: [] }];
}
function freeCase() {
  const els = [], n = Math.floor(rnd() * 4);
  for (let i = 0; i < n; i++) {
    if (rnd() < 0.7) els.push({ type: pick(ids(MOTIFS)), th: range(-1.4, 1.4), label: 'm' + i, size: range(3, 9), mirror: rnd() < 0.3 });
    else els.push({ type: pick(ENGRAVINGS.map(e => e[0] || e.id)), th: 0, on: pick(['dessus', 'interieur', 'libre']), engraved: rnd() < 0.5, size: range(4, 10), label: 'g' + i });
  }
  const jewel = pick([undefined, undefined, 'creole']);
  const cfg = { mode: 'libre', shankStyle: pick(ids(SHANKS).filter(s => !['tension', 'chevaliere'].includes(s))), profile: pick(ids(PROFILES)), halo: 0, pave: false, elements: els };
  if (jewel) Object.assign(cfg, { jewel, innerD: range(12, 30), charm: { on: rnd() < 0.5, d: range(3, 6), gem: pick(gemIds) } });
  return ['libre', cfg];
}
function signetCase() {
  const face = pick(['gravure', 'pierre', 'lisse']);
  return ['chevaliere', { mode: 'chevaliere', shankStyle: 'chevaliere', halo: 0, pave: false,
    signet: { ...SIGNET_DEFAULT, body: pick(ids(SIGNET_BODIES)), shape: pick(ids(PLATEAUX)), w: range(8, 16), l: range(9, 18), h: range(1.6, 3.5), face, text: pick(['GR', 'A', 'SR', '']), font: pick(FONT_STYLES.map(f => f[0] || f.id)), textMode: pick(['creux', 'relief', 'miroir']), stoneD: range(5, 10) } }];
}

// créole portable (22/12/2026) : fermoir, forme, rangs de pierres, breloque, chaton et motifs au hasard
const CHARMS = MOTIFS.filter(([id, , fam]) => ['Feuillages', 'Fleurs', 'Animaux', 'Ornements'].includes(fam) && !CHARM_EXCLUDE.includes(id)).map(m => m[0]);   // les breloques proposées par l'app
// boucles pendantes (22/12/2026) : 1 à 5 étages tirés dans tous les types, accroches, sertis et tailles
function dropCase() {
  const setting = () => pick(['griffes', 'griffes-v', 'clos', 'clos-ras', 'demi-clos']), tier = () => { const type = pick(['pierre', 'pierre', 'pierre', 'perle', 'bille', 'motif', 'cadre', 'barrette', 'lustre']);
    return { type, d: type === 'cadre' ? range(5, 40) : range(1.5, 14), cut: pick(facetCuts), gem: pick(gemIds), setting: setting(), halo: pick([0, 0, 1, 2]), motif: pick(CHARMS), shape: pick(['cercle', 'ovale', 'goutte', 'losange', 'marquise']),
      inner: pick([0, range(2, 12)]), n: int(1, 9), w: type === 'cadre' ? range(0.45, 1.5) : range(4, 40), node: pick([0, range(1.2, 4)]), link: pick(['anneau', 'chaine', 'tige']), len: range(3, 30), pattern: pick(['egal', 'v', 'v-inverse', 'degrade']), step: range(1, 10) }; };
  return ['pendante', { mode: 'libre', jewel: 'boucle', noHead: true, halo: 0, pave: false, drop: { back: pick(['puce', 'crochet', 'dormeuse']), hook: range(7, 25), wire: range(0.7, 1.2), tiers: Array.from({ length: int(1, 5) }, tier) } }];
}
function rowsCase() {
  const row = () => ({ side: pick(['deux', 'deux', 'droite', 'gauche']), from: range(0, 90), to: range(20, 180), off: pick([0, 0, range(-3, 3)]), d: range(0.8, 4), d2: range(0.8, 4), grade: pick(['haut', 'milieu', 'bas']), count: pick([0, 0, int(1, 30)]), gap: range(0.08, 1), cut: pick(facetCuts), gem: pick(gemIds), set: pick(['grains', 'griffes', 'rail', 'clos']), turn: rnd() < 0.3 });
  const libre = rnd() < 0.5, base = { shankStyle: pick(['droit', 'effile', 'inverse', 'cathedrale', 'fendu', 'croise', 'vague', 'double', 'epaule', 'bombe', 'chevron', 'contour', 'spirale']), profile: pick(['demi-jonc', 'confort', 'plat', 'couteau', 'carre', 'rond']), size: range(44, 68), halo: libre ? 0 : pick([0, 1]), pave: false, wave: range(0.5, 7), coils: int(2, 5), rows: Array.from({ length: int(1, 3) }, row) };
  return ['rangs', libre ? { ...base, mode: 'libre', noHead: true } : { ...base, cut: pick(facetCuts), center: range(3, 10), setting: pick(['griffes', 'clos', 'griffes-v']) }];
}
function climbCase() {
  const type = () => pick(['pierre', 'perle', 'bille', 'motif']), item = () => ({ type: type(), d: range(1.5, 8), cut: pick(facetCuts), gem: pick(gemIds), setting: pick(['griffes', 'griffes-v', 'clos', 'clos-ras', 'demi-clos']), halo: pick([0, 0, 1]), motif: pick(CHARMS) });
  const n = int(1, 12), items = {}; for (let i = 0; i < n; i++) if (rnd() < 0.3) items[i] = item();
  return ['contour', { mode: 'libre', jewel: 'boucle', noHead: true, halo: 0, pave: false, climb: { ...item(), type: undefined, kind: pick(['grimpeur', 'jacket']), n, d2: range(1.2, 5), grade: pick(['bas', 'haut', 'milieu']), gap: range(0, 2), bend: range(-200, 200), lean: range(-60, 60), turn: rnd() < 0.3, side: pick(['droite', 'gauche']), items, post: int(0, 11), hook: rnd() < 0.7, len: range(3, 30), lobe: range(3, 9), front: { ...item(), type: pick(['pierre', 'perle']) } } }];
}
function hoopCase() {
  const row = face => { const a = range(10, 330), b = range(10, 330); return { face, from: Math.min(a, b), to: Math.max(a, b) + 20, d: range(0.9, 3), d2: range(0.9, 3), cut: pick(ids(CUTS)), gem: pick(gemIds), set: pick(['grains', 'griffes', 'rail', 'clos']), grade: pick(['milieu', 'bout']), count: pick([0, 0, 1, 7, 60]), turn: rnd() < 0.3, gap: range(0.08, 1) }; };
  return ['creole', { mode: 'libre', jewel: 'creole', noHead: true, innerD: range(9, 45), shankStyle: 'droit', profile: pick(ids(PROFILES)), halo: 0, pave: false,
    hoop: { type: pick(['huggie', 'infinie', 'dormeuse', 'tige']), shape: pick(['rond', 'ovale', 'goutte', 'carre', 'trombone']), ratio: range(0.9, 2), width: range(1.2, 8), thick: range(1, 3), taper: range(0.35, 1), hinge: range(190, 250), rows: pick([[], [row('dehors')], [row('dehors'), row('dedans')]]) },
    charm: { on: rnd() < 0.5, type: pick(['pierre', 'perle', 'motif']), motif: pick(CHARMS), d: range(2, 9), cut: pick(ids(CUTS)), gem: pick(gemIds), setting: pick(['clos', 'griffes', 'demi-clos']) },
    sides: rnd() < 0.3 ? [{ th: range(0.8, 2.4), d: range(3, 7), cut: pick(ids(CUTS)), gem: pick(gemIds) }] : [] }];
}
const kinds = [rowsCase, climbCase, dropCase, hoopCase, ringCase, ringCase, ringCase, pendantCase, pendantCase, earringCase, braceletCase, freeCase, signetCase];
if (process.env.KIND) kinds.splice(0, kinds.length, { rangs: rowsCase, climb: climbCase, drop: dropCase, hoop: hoopCase, bague: ringCase, libre: freeCase, bracelet: linkedCase }[process.env.KIND]);   // KIND=hoop : une seule famille
const bad = [], slow = [];
const t00 = Date.now();
for (let i = 0; i < N; i++) {
  const [kind, c] = pick(kinds)(), cfg = { ...DEFAULT, ...c }, label = `#${i} ${kind} ${JSON.stringify(c)}`;
  let ring, t0 = performance.now();
  try { ring = buildRing(cfg, mats); } catch (e) { bad.push(`PLANTAGE ${label} : ${e.stack.split('\n').slice(0, 3).join(' | ')}`); continue; }
  const ms = performance.now() - t0;
  ring.group.updateMatrixWorld(true);
  const nan = ring.parts.find(p => !p.mesh.matrixWorld.elements.every(Number.isFinite) || !Array.prototype.every.call(p.mesh.geometry.attributes.position.array, Number.isFinite));
  if (nan) { bad.push(`POSITION NON FINIE ${label} : ${nan.name}`); continue; }
  if (!ring.parts.some(p => p.kind === 'metal')) { bad.push(`AUCUN MÉTAL ${label}`); continue; }
  let L; try { L = checkLinks(ring.parts); } catch (e) { bad.push(`PLANTAGE contrôle ${label} : ${e.message}`); continue; }
  if (L.floating.length) bad.push(`FLOTTANT ${label} : ${[...new Set(L.floating.map(p => p.name))].join(', ')}`);
  if (ms > 1500) slow.push(`${ms.toFixed(0)} ms ${label}`);
  if (STL && !L.floating.length) {
    // pendante : ses pièces sont coulées une par une (anneaux et chaînes sont des apprêts), jamais soudées toutes ensemble
    if (ring.drop || ring.bracelet) for (const c of new Map(ring.castPieces().map(c => [c.key || c.name, c])).values()) try { const u = solid(c.parts), q = u.decompose(), k = q.filter(x => x.volume() > 0.01).length; q.forEach(x => x.delete()); u.delete(); if (k !== 1) bad.push(`STL EN ${k} MORCEAUX ${label} : ${c.name}`); } catch (e) { bad.push(`STL ${label} : ${c.name} ${e.message}`); }
    else try {
      const u = solid(ring.parts), parts = u.decompose(), k = parts.filter(x => x.volume() > 0.01).length; parts.forEach(x => x.delete()); u.delete();
      if (k !== 1) bad.push(`STL EN ${k} MORCEAUX ${label}`);
    } catch (e) { bad.push(`STL ${label} : ${e.message}`); }
    try {
      const P = ring.parts.filter(p => p.kind !== 'calque'), I = confirmCuts(wasm, gemIntrusions(P, p => L.W[P.indexOf(p)], 0.3, intrusionExempt(cfg)), ps => solid(ps));
      if (I.length) bad.push(`PIERRE COUPE LE MÉTAL ${label} : ${I.map(x => `${x.gem} → ${x.into}`).join(', ')}`);
    } catch (e) { bad.push(`PLANTAGE contrôle coupe ${label} : ${e.message}`); }
  }
}
console.log(`${N} bijoux au hasard en ${((Date.now() - t00) / 1000).toFixed(0)} s, ${bad.length} anomalie(s), ${slow.length} lent(s)`);
const group = {}; for (const b of bad) { const k = b.split(' #')[0]; (group[k] = group[k] || []).push(b); }
for (const [k, l] of Object.entries(group)) { console.log(`\n== ${k} (${l.length})`); l.slice(0, 12).forEach(x => console.log(x.slice(0, 900))); }
if (slow.length) { console.log('\n== LENTS'); slow.slice(0, 15).forEach(x => console.log(x.slice(0, 400))); }
