// Vignettes des catalogues (pierres, tailles, corps, sertis, modèles), rendues par le moteur lui-même.
// Lancé par scripts/thumbs.mjs (Playwright) ; les images sont versionnées dans assets/thumbs/.
import * as THREE from 'three';
import { buildRing, makeView, DEFAULT, SHANKS, SETTINGS, ACCENTS } from './ring.js';
import Module from 'manifold-3d';
import { MOTIFS, PLATEAUX, SIGNET_BODIES, setCSG } from './motifs.js';
import { ENGRAVINGS, FONT_STYLES, engraveSection } from './engrave.js';
import { BAILS } from './bail.js';
import { EAR_DEFAULT } from './piercing.js';
import { CUTS, cutById, gemGeometry } from './cuts.js';
import { GEMS, gemById } from './gems.js';

const out = [];
function frame(canvas, w, h) {     // fond graphite en dégradé, comme dans l'app
  const c = document.createElement('canvas'); c.width = w * 2; c.height = h * 2; const g = c.getContext('2d');
  const grd = g.createRadialGradient(w, h * 0.7, 10, w, h * 0.8, w * 1.4); grd.addColorStop(0, '#2a2e36'); grd.addColorStop(1, '#121418');
  g.fillStyle = grd; g.fillRect(0, 0, c.width, c.height); g.drawImage(canvas, 0, 0, c.width, c.height);
  return c.toDataURL('image/jpeg', 0.86);
}
function stone(gem, cutId, w = 120, h = 104) {
  const c = document.createElement('canvas'), v = makeView(c, w, h, {}), cut = cutById(cutId);
  v.scene.add(v.mats.stone(gemGeometry(cut, 6), gem, 6));
  const side = cut.style === 'briolette' || cut.style === 'pearl', span = Math.max(6, 6 * cut.ratio);
  const cam = new THREE.PerspectiveCamera(30, w / h, 1, 200);
  if (side) { cam.position.set(0, 2, 22); cam.lookAt(0, 0, 0); } else { cam.position.set(0, 12.6, 7.5); cam.lookAt(0, -0.4, 0); }
  cam.zoom = 6.6 / span; cam.updateProjectionMatrix(); v.draw(cam); return frame(c, w, h);
}
function ring(cfg, cam, w = 120, h = 104) {
  const c = document.createElement('canvas'), v = makeView(c, w, h, { metal: cfg.metal || 'jaune' }), r = buildRing({ ...DEFAULT, ...cfg }, v.mats);
  v.scene.add(r.group); if (typeof cam === 'function') cam = cam(r);
  const k = new THREE.PerspectiveCamera(cam.fov || 32, w / h, 1, 500); k.position.set(...cam.pos); k.lookAt(...cam.look); v.draw(k); return frame(c, w, h);
}
const ISO = { pos: [36, 24, 32], look: [0, 1.6, 0], fov: 34 }, HEAD = r => ({ pos: [11, 13, 15], look: [0, r.G.headY - 1.2, 0], fov: 36 }), SIDE = { pos: [26, 20, 12], look: [3.2, 7, 0], fov: 26 };
const only = location.hash.slice(1);                 // #motifs,plateaux : ne refaire que ces catalogues
const want = k => !only || only.split('=')[0].split(',').includes(k);
if (want('cuts')) for (const cut of CUTS) out.push(['cuts/' + cut.id, stone(gemById(cut.style === 'pearl' ? 'perle-akoya' : cut.style === 'cabochon' ? 'saphir-etoile' : 'diamant'), cut.id)]);
if (want('gems')) for (const gem of GEMS) out.push(['gems/' + gem.id, stone(gem, gem.cut, 96, 84)]);
if (want('shanks')) for (const [id] of SHANKS) out.push(['shanks/' + id, ring({ shankStyle: id, gem2: 'saphir', halo: 0, pave: id === 'eternite', accent: id === 'eternite' ? 'rail' : 'grains', setting: id === 'chevaliere' ? 'clos-ras' : 'griffes', center: id === 'chevaliere' ? 5 : 5.5, gem: id === 'chevaliere' ? 'onyx' : 'diamant', cut: id === 'chevaliere' ? 'cabochon-ovale' : 'rond' }, ISO)]);
const demo = { griffes: {}, 'griffes-doubles': { cut: 'coussin' }, 'griffes-v': { cut: 'princesse' }, 'griffe-aigle': { cut: 'ovale', gem: 'saphir' }, couronne: { prongs: 6, gem: 'rubis' }, clos: { cut: 'ovale', gem: 'emeraude' },
  'demi-clos': { cut: 'emeraude', gem: 'aigue-marine' }, 'clos-ras': { cut: 'cabochon', gem: 'saphir-etoile', shankStyle: 'chevaliere', center: 5 }, tension: { center: 5, shankStyle: 'tension' }, invisible: { cut: 'princesse', center: 6, gem: 'saphir' }, illusion: { center: 3 } };
if (want('settings')) for (const [id] of SETTINGS) out.push(['settings/' + id, ring({ shankStyle: 'effile', halo: 0, pave: false, setting: id, ...demo[id] }, HEAD)]);
if (want('accents')) for (const [id] of ACCENTS) out.push(['accents/' + id, ring({ shankStyle: 'effile', halo: 0, pave: true, accent: id }, SIDE, 180, 110)]);
const rowOf = o => ({ side: 'deux', from: 0, d: 1.4, d2: o.d || 1.4, cut: 'rond', gem: 'diamant', set: 'grains', gap: 0.12, ...o }), bandOf = (rows, o = {}) => ({ mode: 'libre', noHead: true, halo: 0, pave: false, shankStyle: 'droit', rows, ...o });
const T = [['alliance', bandOf([rowOf({ to: 180, d: 2.4, set: 'griffes' })])], ['trois-rangs', bandOf([-1.7, 0, 1.7].map(off => rowOf({ to: 85, off, gem: off ? 'diamant' : 'saphir' })))], ['chevron', bandOf([rowOf({ to: 75, d: 1.5 })], { shankStyle: 'chevron' })], ['spirale', bandOf([rowOf({ to: 150 })], { shankStyle: 'spirale', metal: 'rose' })],
  ['ouverte', { mode: 'libre', noHead: true, halo: 0, pave: false, shankStyle: 'ouvert', open: { gap: 2 }, sides: [{ end: 0, d: 4.6, cut: 'poire', gem: 'emeraude', setting: 'griffes' }, { end: 1, d: 4.6, cut: 'rond', gem: 'diamant', setting: 'griffes' }] }], ['croisee', bandOf([rowOf({ to: 80 })], { shankStyle: 'ouvert', open: { gap: -7, cross: 4.5, ends: 'arrondi' }, metal: 'rose' })],
  ['solitaire', { halo: 0, pave: false, shankStyle: 'effile' }], ['halo', { shankStyle: 'effile', pave: false }], ['halo-pave', { shankStyle: 'effile' }], ['corps-fendu', {}],
  ['double-halo', { halo: 2, metal: 'gris' }], ['trilogie', { shankStyle: 'effile', halo: 0, pave: false, sides: [{ th: -0.5, d: 4 }, { th: 0.5, d: 4 }] }], ['toi-et-moi', { shankStyle: 'toi-et-moi', gem2: 'saphir', cut: 'poire' }],
  ['libre', { mode: 'libre', shankStyle: 'effile', halo: 0, pave: false, elements: [{ type: 'fleur', th: 0 }, { type: 'feuille', th: 0.45, rot: -20 }, { type: 'feuille', th: -0.45, rot: 200 }] }],
  ['chevaliere', { mode: 'chevaliere', shankStyle: 'chevaliere', halo: 0, pave: false, signet: { text: 'GR' } }],
  ['pendentif', { jewel: 'pendentif', halo: 1, pave: false, cut: 'poire', gem: 'saphir', center: 8 }],
  ['boucle', { jewel: 'boucle', halo: 1, pave: false, cut: 'ovale', gem: 'saphir', center: 6, metal: 'gris', earring: { type: 'puce' } }],
  ['contour', { mode: 'libre', jewel: 'boucle', noHead: true, halo: 0, pave: false, climb: { kind: 'jacket', n: 7, d: 3.2, d2: 1.8, grade: 'milieu', cut: 'rond', gem: 'diamant', gem2: 'saphir', front: { d: 5, cut: 'rond', gem: 'saphir', halo: 1 } } }],
  ['pendante', { mode: 'libre', jewel: 'boucle', noHead: true, halo: 0, pave: false, drop: { back: 'puce', tiers: [{ type: 'pierre', d: 5, cut: 'ovale', gem: 'emeraude', halo: 1 }, { type: 'lustre', n: 5, w: 18, node: 2, gem: 'diamant' }, { type: 'pierre', d: 4, cut: 'poire', gem: 'emeraude', setting: 'clos', link: 'chaine', len: 2, pattern: 'v', step: 3 }] } }],
  ['dessin', { mode: 'libre', jewel: 'dessin', noHead: true, halo: 0, pave: false, drawing: { profile: 'rond', mirror: true, use: 'pendentif', strokes: [{ w: 1.1, pts: Array.from({ length: 21 }, (_, i) => { const t = i / 20 * Math.PI; return [8.8 * Math.sin(t) ** 3, -0.55 * (13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t))]; }) }, { w: 0.9, pts: Array.from({ length: 15 }, (_, i) => { const t = i / 14 * 4.5; return [4.5 + t * 1.2, 4 + Math.sin(t * 1.4) * 2.2]; }) }] } }], ['collier', { jewel: 'collier', metal: 'acier-dore', necklace: { rows: [{ type: 'chapelet', length: 420, front: 0.6, pattern: [{ gem: 'perle', d: 6, shape: 'ronde' }, { gem: 'cornaline', d: 6, shape: 'ronde' }] }], swags: { count: 4, drop: 12, levels: 2, span: 0.45 }, dangles: { count: 0 }, focal: { type: 'cabochon', gem: 'labradorite', cut: 'cabochon-poire', w: 10, frame: 'dentelle' } } }],
  ['collier-libre', { jewel: 'collier', metal: 'acier-dore', necklace: { mode: 'libre', rows: [{ type: 'chaine', length: 450, chain: 'forcat' }], swags: { count: 0 }, dangles: { count: 0 }, focal: { type: 'aucun' },
    items: [{ type: 'chaine', s: 0, len: 48, beads: 3, gem: 'amethyste', d: 5, end: 'perle' }, { type: 'perle', s: 16, mirror: true, gem: 'perle', d: 7, shape: 'goutte' },
      { type: 'grappe', s: 30, mirror: true, gem: 'cornaline', d: 4, n: 5 }, { type: 'gland', s: 46, mirror: true, n: 7, tl: 22 }] } }], ['jonc', { mode: 'libre', innerD: 60, shankStyle: 'bombe', halo: 0, pave: false, bottomW: 3, topW: 2.4, bottomT: 2, topT: 2.2 }],
  ['creole', { mode: 'libre', jewel: 'creole', innerD: 13, noHead: true, shankStyle: 'droit', profile: 'confort', halo: 0, pave: false, metal: 'rose', hoop: { type: 'huggie', shape: 'rond', width: 2.6, thick: 1.8, rows: [{ face: 'dehors', from: 25, to: 200, d: 1.7, d2: 1.7, set: 'grains' }] }, charm: { on: true, type: 'pierre', gem: 'emeraude', cut: 'poire', d: 5.5 } }],
  ['boucle-libre', { jewel: 'oreille', metal: 'jaune', ear: { free: true, side: 'droite', skin: 'claire', chains: [{ a: { hole: 'lobe1', el: 1 }, chain: 'fine', len: 12, end: 'perle', endBead: 'perle', endSize: 3.5 }], holes: [{ at: 'lobe1', type: 'libre', back: 'papillon', off: [0, 0], rot: 0,
    els: [{ kind: 'pierre', gem: 'saphir', cut: 'ovale', size: 4, halo: 1, haloGem: 'diamant', x: 0, y: 0 }, { kind: 'cadre', shape: 'poire', size: 12, x: 0, y: -14 }, { kind: 'pierre', gem: 'saphir', cut: 'poire', size: 4, x: 0, y: -14.5 }] }] } }],
  ['oreille', { jewel: 'oreille', metal: 'jaune', ear: EAR_DEFAULT }],
  ['saphir-cathedrale', { metal: 'platine', gem: 'saphir', cut: 'coussin', center: 7, shankStyle: 'cathedrale' }], ['emeraude', { gem: 'emeraude', cut: 'emeraude', halo: 0, setting: 'griffes-doubles', shankStyle: 'effile', accent: 'rail' }]];
if (want('templates')) for (const [id, cfg] of T) if (!only.split('=')[1] || only.split('=')[1].split(',').includes(id)) out.push(['templates/' + id, ring(cfg, cfg.ear && cfg.ear.free ? { pos: [7, -40, 84], look: [-1, -42, 0], fov: 34 } : cfg.jewel === 'oreille' ? { pos: [12, 4, 96], look: [2, 1, 0], fov: 34 } : cfg.innerD > 30 ? { pos: [80, 60, 70], look: [0, 2, 0], fov: 30 } : cfg.jewel === 'pendentif' ? { pos: [3, 52, 4], look: [0, 10, -5], fov: 30 } : cfg.climb ? { pos: [1, 58, 14], look: [0, 0, 4.5], fov: 34 } : cfg.jewel === 'creole' ? { pos: [30, 10, 34], look: [0, -4, 0], fov: 38 } : cfg.drop ? { pos: [1, 84, 25], look: [0, 0, 14.5], fov: 34 } : cfg.jewel === 'boucle' ? { pos: [9, 40, 22], look: [0, 5, 0], fov: 34 } : cfg.jewel === 'dessin' ? { pos: [2, 46, 6], look: [0, 0, -2], fov: 34 } : cfg.jewel === 'collier' ? { pos: [0, -10, 230], look: [0, -38, 40], fov: 34 } : { pos: [36, 26, 30], look: [0, 3, 0], fov: 30 }, 120, 104)]);
// motifs posés sur un anneau fin, vus de près ; plateaux de chevalière vus de dessus en biais
const [BW, BH] = location.search.includes('big') ? [480, 416] : [120, 104];   // ?big : gros plans de contrôle
const CLOSE = { pos: [5.5, 21, 9.5], look: [0, 10.4, 0], fov: 30 };
// cadrage sur le motif lui-même (une branche de 10 mm et une boule de 1,6 mm doivent remplir la vignette)
const FIT = r => { const b = new THREE.Box3(); r.parts.filter(p => p.tag.startsWith('elem:')).forEach(p => b.expandByObject(p.mesh)); const c = b.getCenter(new THREE.Vector3()), k = Math.max(3.2, b.getSize(new THREE.Vector3()).length());
  return { pos: [c.x + k * 0.55, c.y + k * 1.45, c.z + k * 1.0], look: c.toArray(), fov: 30 }; };
const ONLY_IDS = (location.hash.split('=')[1] || '').split('+').filter(Boolean);
if (want('motifs')) for (const [id] of MOTIFS.filter(([i]) => !ONLY_IDS.length || ONLY_IDS.includes(i))) out.push(['motifs/' + id, ring({ mode: 'libre', shankStyle: 'droit', halo: 0, pave: false, elements: [{ type: id, th: 0 }] }, FIT, BW, BH)]);
if (want('plateaux')) for (const [id] of PLATEAUX) out.push(['plateaux/' + id, ring({ mode: 'chevaliere', shankStyle: 'chevaliere', halo: 0, pave: false, signet: { shape: id, text: '', ...(id === 'rectangle' ? { w: 10, l: 14 } : {}) } }, { pos: [17, 40, 28], look: [0, 10, 0], fov: 32 }, BW, BH)]);
// gravures et polices : dessin à plat, gravé sombre sur fond or (le moteur booléen est chargé d'abord)
function flat(E, w, h, pad = 10) {
  const c = document.createElement('canvas'); c.width = w * 2; c.height = h * 2; const g = c.getContext('2d');
  const grd = g.createLinearGradient(0, 0, c.width, c.height); grd.addColorStop(0, '#f1d488'); grd.addColorStop(0.55, '#d4ab55'); grd.addColorStop(1, '#a87d32');
  g.fillStyle = grd; g.fillRect(0, 0, c.width, c.height);
  const sec = engraveSection(E); if (sec) {
    const b = sec.cs.bounds(), k = Math.min((c.width - 4 * pad) / (b.max[0] - b.min[0]), (c.height - 4 * pad) / (b.max[1] - b.min[1]));
    g.fillStyle = '#3b2a0e'; g.beginPath();
    for (const poly of sec.cs.toPolygons()) poly.forEach(([x, y], j) => { const X = c.width / 2 + (x - (b.min[0] + b.max[0]) / 2) * k, Y = c.height / 2 - (y - (b.min[1] + b.max[1]) / 2) * k; j ? g.lineTo(X, Y) : g.moveTo(X, Y); });
    g.fill('evenodd');
  }
  return c.toDataURL('image/jpeg', 0.86);
}
Module({ locateFile: f => f }).then(m => {
  m.setup(); setCSG(m);
  if (want('gravures')) for (const [id] of ENGRAVINGS) out.push(['gravures/' + id, flat({ type: 'gravure', pattern: id, size: 10 }, 120, 104)]);
  if (want('fonts')) for (const [id] of FONT_STYLES) out.push(['fonts/' + id, flat({ type: 'texte', text: 'Gems of Rod', font: id, textSize: 2 }, 200, 70, 6)]);
  const CH = { mode: 'chevaliere', shankStyle: 'chevaliere', halo: 0, pave: false, profile: 'plat' };
  // bélières du pendentif : vue de trois quarts, la bélière au premier plan
  if (want('belieres')) for (const [id] of BAILS) out.push(['belieres/' + id, ring({ jewel: 'pendentif', halo: id === 'v' || id === 'pavee' ? 1 : 0, cut: id === 'v' ? 'poire' : 'rond', center: 6, pave: false, bail: { type: id, size: 4.4 } },
    r => { const b = new THREE.Box3().setFromObject(r.group), c = b.getCenter(new THREE.Vector3()); return { pos: [c.x + 10, c.y + 19, c.z + 5], look: [c.x, c.y, c.z - 0.5], fov: 34 }; })]);
  if (want('corps-chevaliere')) for (const [id] of SIGNET_BODIES) out.push(['corps-chevaliere/' + id, ring({ ...CH, profile: id === 'pose' || id === 'anglaise' ? 'confort' : 'plat', signet: { body: id, face: 'lisse', ...(id === 'tank' ? { shape: 'rectangle', w: 10, l: 14 } : id === 'ceinturon' ? { shape: 'tonneau' } : {}) } }, ISO)]);
  window.__thumbs = out; document.body.dataset.ready = '1';
});
