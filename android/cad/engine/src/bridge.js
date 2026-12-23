// Pont entre le moteur 3D et l'app Android (Studio CAO).
// L'app appelle window.cad.* via evaluateJavascript ; le moteur répond par l'interface
// Java « Android » (onReady, onState, onPick, onMove, onReport, onFile, onViews, onError).
// Tout est local : aucun accès réseau, le WASM de fusion (manifold) est servi depuis les assets.
import { paint, screenState } from './screen.js';
import { castSolids, castLayout, shellsOf } from './cast.js';
import * as THREE from 'three';
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js';
import Module from 'manifold-3d';
import { swayWorld } from './sway.js';
import { buildRing, makeView, checkLinks, DEFAULT, METALS, geometryOf, prongPlan, rotQ } from './ring.js';
import { setCSG } from './motifs.js';
import { isEngraving, free } from './engrave.js';
import { gemSeats, gemGaps, cutSeats, gemIntrusions, confirmCuts, intrusionExempt, thicknessOf, thicknessColor } from './fab.js';
import { gemById } from './gems.js';
import { freeElXY, customHoleXY } from './piercing.js';
import { cutById } from './cuts.js';

const A = window.Android || { onReady() {}, onState() {}, onPick() {}, onMove() {}, onReport() {}, onFile() {}, onViews() {}, onError: e => console.error(e) };
const send = (fn, obj) => { try { A[fn](typeof obj === 'string' ? obj : JSON.stringify(obj)); } catch (e) { console.error(e); } };

let cfg = { ...DEFAULT }, view = { tool: 'choisir', select: [], ambiance: 'studio' };
let framed = false, v = null, ring = null, metalKey = null, camera, controls, gizmo = null, dirty = true, linkTimer = 0;
let manifold = null;
// La fusion (WASM) se charge en parallèle : le rapport et l'export l'attendent au lieu d'échouer.
// Dès qu'elle est prête, elle sert aussi à graver la chevalière en creux (on reconstruit la vue).
const manifoldReady = Module({ locateFile: f => f }).then(m => { m.setup(); manifold = m; setCSG(m); if (ring && (cfg.mode === 'chevaliere' || cfg.jewel === 'dessin' || cfg.hollow?.on || view.thickness || (cfg.elements || []).some(e => isEngraving(e.type)))) rebuild(); return m; });
manifoldReady.catch(e => send('onError', 'fusion du métal indisponible : ' + e));

const canvasHost = () => document.getElementById('view');
function size() { const el = canvasHost(); return [el.clientWidth || 400, el.clientHeight || 400]; }

function ensureView() {
  if (v && metalKey === cfg.metal) return;
  const [w, h] = size();
  v = makeView(document.createElement('canvas'), w, h, { metal: cfg.metal });
  metalKey = cfg.metal; curPR = 0;
  const el = v.r.domElement;
  if (el.parentNode !== canvasHost()) { canvasHost().innerHTML = ''; canvasHost().appendChild(el); }
  el.style.width = '100%'; el.style.height = '100%'; el.style.touchAction = 'none';
  if (!camera) {
    camera = new THREE.PerspectiveCamera(32, w / h, 1, 500); camera.position.set(42, 26, 32);
    controls = new OrbitControls(camera, el); controls.target.set(0, 3, 0); controls.enableDamping = true; controls.minDistance = 12; controls.maxDistance = 140;
    controls.addEventListener('change', () => { dirty = true; if (touching) orbiting = true; });
    controls.addEventListener('start', () => { touching = true; preset0 = null; });   // un simple toucher ne change plus la définition : surface réallouée deux fois pour rien
    controls.addEventListener('end', () => { touching = false; if (orbiting) { orbiting = false; busy(); } });
    installPointer(el);
  }
  dirty = true;
}

// ---------- Sélection sans reconstruction (23/12/2026, demande de Sébastien : « attention à la lenteur ») ----------
const under = (tag, sel) => sel.some(s => tag === s || tag.startsWith(s + ':'));
const cutsPick = sel => (cfg.elements || []).some((E, i) => E && E.engraved && isEngraving(E.type) && under(`elem:${i + 1}`, sel || []));
/** Repeint ce qui est choisi (bleu), en défaut (rouge) ou ni l'un ni l'autre, sur le bijou déjà construit. */
function paintPick(sel = view.select || []) {
  for (const p of ring.parts) { p.picked = under(p.tag || '', sel); p.mesh.material = p.bad ? v.mats.float : p.picked ? (p.kind === 'gem' ? v.mats.selGem : v.mats.sel) : p.base; }
  ring.group.traverse(o => { if (o.userData.overlay) o.visible = !under(o.userData.tag || '', sel); }); dirty = true;
}
/** Seule la vue a changé (sélection, outil) : rien n'est reconstruit. Faux si le métal doit changer. */
function onlyView(prev, a, b) {
  if (!ring || ring.live || a.thickness || b.thickness || dragPreview !== undefined || cutsPick(b.select) || canon(prev) !== canon(cfg)) return false;
  paintPick(); placeGizmo(); builtKey = canon(cfg) + '|' + canon(view); return true;
}

// ---------- Construction ----------
let buildMs = 0;                                     // durée de la dernière reconstruction (rythme du gizmo adapté au téléphone)
function rebuild({ check = true } = {}) {
  ensureView();
  const t0 = performance.now(), before = ring?.world && ring.jewelKind === cfg.jewel ? ring.world.state() : null;   // position des chaînes, reprise après la construction
  if (pull) { pull = null; controls.enabled = true; }
  if (ring) { v.scene.remove(ring.group); dispose(ring.group); }
  const live = cutsPick(view.select);                  // gravure creusée choisie : montrée en calque, donc construite ainsi
  ring = buildRing({ ...cfg, select: live ? view.select : [], preview: dragPreview }, v.mats); ring.live = live; ring.parts.forEach(p => { p.base = p.mesh.material; }); if (!live) paintPick();
  ring.jewelKind = cfg.jewel; ring.world = swayWorld(ring, cfg); shadows();
  builtKey = canon(cfg) + '|' + canon(view);
  v.scene.add(ring.group);
  placeGizmo();
  dirty = true;
  const G = ring.G, counts = {};
  ring.stones.forEach(d => { const k = d.toFixed(2); counts[k] = (counts[k] || 0) + 1; });
  const box = jewelBox(), sz = box.getSize(new THREE.Vector3());
  // cotes utiles à l'outil Mesurer : encombrement, largeur et hauteur de la tête au-dessus du doigt
  const state = { parts: ring.parts.length, stones: counts, rin: G.rin, headY: G.headY, splitGap: ring.splitGap, checking: check,
    size: [sz.x, sz.y, sz.z], headWidth: cfg.noHead ? 0 : 2 * G.outerR, headHeight: box.max.y - G.rin,
    prongs: prongPlan(G.S.cut.id, cfg.setting, cfg.prongs), hollowed: ring.hollowed || 0 };
  if (ring.necklace) { const R = ring.report(); Object.assign(state, { headWidth: R.width, headHeight: R.drop, necklace: { lines: R.lines, lengths: R.lengths, width: R.width, drop: R.drop, beads: R.beads, rows: R.rows } }); }
  if (ring.drop) Object.assign(state, { [ring.climb ? 'climb' : 'drop']: ring.drop, headWidth: 0, headHeight: ring.drop.length });
  if (ring.rows) state.rows = ring.rows;
  if (ring.bracelet) state.bracelet = ring.bracelet;
  if (ring.hoop) Object.assign(state, { hoop: ring.hoop, headWidth: 0, headHeight: sz.y });
  if (ring.ear) { const R = ring.report(); Object.assign(state, { headWidth: sz.x, headHeight: sz.y, ear: { lines: R.lines, holes: R.holes, chains: R.chains } }); }
  controls.maxDistance = ring.necklace ? 900 : ring.ear ? 320 : 140; camera.far = ring.necklace ? 4000 : 500; camera.updateProjectionMatrix();
  if (before && ring.world && moving()) ring.world.restore(before);
  if (tilt) window.cad.lean(tilt);
  send('onState', state);
  buildMs = performance.now() - t0; window.cad && (window.cad.stats = { ...window.cad.stats, builds: (window.cad.stats?.builds || 0) + 1, lastMs: buildMs });
  // contrôle des liaisons : une fois le geste fini (½ s sans nouvelle modification), plus à chaque cran de curseur
  clearTimeout(linkTimer);
  if (check && (ring.necklace || ring.ear)) { linkTimer = setTimeout(() => {   // collier : assemblage articulé, chaque accroche vérifiée
    const L = ring.assembly(); (L.loose || []).forEach(p => { p.mesh.material = v.mats.float; }); dirty = true;
    send('onState', { ...state, checking: false, total: L.total, floating: [...new Set(L.floating.map(p => p.name))], floatingCount: L.floating.length, gemGap: null, gemCollisions: 0, thickness: null });
  }, 200); return; }
  if (check) { linkTimer = setTimeout(() => still(() => {
    const L = checkLinks(ring.parts);
    const bad = p => { p.bad = true; p.mesh.material = v.mats.float; }; L.floating.forEach(bad);
    // pierres qui se touchent ou se chevauchent (moins de 0,08 mm) : en rouge, comme une pièce flottante
    const seats = gemSeats(ring.parts), gaps = gemGaps(seats);
    gaps.pairs.forEach(([i, j]) => { bad(seats[i].part); bad(seats[j].part); });
    let cuts = []; try { cuts = gemCutsOf(L); } catch (e) { /* contrôle indisponible : rien signalé */ }
    cuts.forEach(f => bad(f.part));
    const thick = view.thickness && manifold ? thicknessOverlay() : null;
    dirty = true;
    send('onState', { ...state, checking: false, total: L.total, floating: [...new Set(L.floating.map(p => p.name))], floatingCount: L.floating.length,
      gemGap: gaps.min, gemCollisions: gaps.pairs.length, gemCuts: cutsJson(cuts), thickness: thick });
  }), 450); }
}
// ---------- Pesanteur et mouvement (22/12/2026, demande de Sébastien) ----------
// Tourner la vue, c'est tourner la tête : ce qui pend prend du retard, balance et se calme (physics.js). Rien n'est redessiné
// une fois immobile. Coupé sur les rendus logiciels (émulateur des captures), sauf vidéo de démonstration (__motion).
let preset0 = null;                                   // dernière vue cadrée (ISO, Face…), tant que l'utilisateur n'a pas bougé la caméra
let pull = null, camDir = null, camW = null, tickAt = 0, slow = 16, tilt = 0;
const moving = () => !!(ring && ring.world && !ring.world.empty && view.motion !== false && (!globalThis.__softGL || globalThis.__motion));
/** Exécute fn sur le bijou au repos (contrôles, cotes), puis rend la main au mouvement. */
const still = fn => ring && ring.world ? ring.world.atRest(() => { ring.group.updateMatrixWorld(true); return fn(); }) : fn();
/** Bijou remis d'aplomb : avant une image, un plan, un rapport ou un fichier. */
const rest = () => { if (ring && ring.world && ring.world.awake) { ring.world.settle(); ring.group.updateMatrixWorld(true); } };
const toLocal = d => { const x = d.clone(); if (ring.mirror) x.x = -x.x; return x; };
function motion(dt) {
  const W = ring.world, d = camera.position.clone().sub(controls.target).normalize(), mir = ring.mirror ? -1 : 1;
  if (camDir && dt > 0) {
    const w = camDir.clone().cross(d).multiplyScalar(-1 / dt); if (w.length() > 9) w.setLength(9);   // vitesse apparente du bijou (rad/s)
    if (!camW) camW = w.clone().multiplyScalar(0); const next = camW.clone().lerp(w, 1 - Math.exp(-dt / 0.05)), dw = next.clone().sub(camW); camW = next;
    dw.y *= mir; dw.z *= mir; if (dw.length() > 0.004) W.kick(dw, W.centre || new THREE.Vector3(0, 10, -70), ring.ear ? 0.62 : 0.8);
  }
  camDir = d;
  return W.step(dt);
}
/** Ombres portées du bijou sur la peau (oreille). */
function shadows() {
  const on = !!ring.ear; v.scene.environmentRotation.set(on ? (globalThis.__envx ?? 1.15) : 0, on ? (globalThis.__envy ?? 0) : 0, 0);   // un bijou d'oreille se regarde de face : les boîtes à lumière du studio passent devant lui
  const key = v.scene.children.find(c => c.isDirectionalLight); if (!key) return;
  v.r.shadowMap.autoUpdate = false; v.r.shadowMap.needsUpdate = true;
  if (v.r.shadowMap.enabled !== on) { v.r.shadowMap.enabled = on; v.r.shadowMap.type = THREE.PCFSoftShadowMap; v.scene.traverse(o => { if (o.material) [].concat(o.material).forEach(m => { m.needsUpdate = true; }); }); }
  key.castShadow = on; if (!on) { key.position.set(-6, 14, 10); key.intensity = 1.2; return; }
  key.position.set(-26, 44, 62); key.intensity = 1.7; key.shadow.mapSize.set(2048, 2048); const c = key.shadow.camera; c.left = -34; c.right = 34; c.top = 44; c.bottom = -56; c.near = 10; c.far = 150; c.updateProjectionMatrix(); key.shadow.bias = -0.0006; key.shadow.normalBias = 0.05; key.shadow.radius = 5;
  ring.group.traverse(o => { if (!o.isMesh) return; if (o.userData.bust) o.receiveShadow = true; else o.castShadow = true; });
}

// ---------- Réactivité (01/12/2026) ----------
// Clé canonique (clés triées) : deux réglages identiques ne reconstruisent rien (ex. l'app renvoie la position finale du gizmo).
let builtKey = '', dragPreview = undefined;
function canon(o) { return JSON.stringify(o, (k, val) => val && typeof val === 'object' && !Array.isArray(val) ? Object.keys(val).sort().reduce((m, x) => (m[x] = val[x], m), {}) : val); }
const isCalque = E => E && isEngraving(E.type);
// seule une gravure (calque) a changé, rien d'autre : renvoie son index, sinon -1
function onlyCalqueChanged(a, b) {
  const ea = a.elements || [], eb = b.elements || [];
  if (ea.length !== eb.length || canon({ ...a, elements: 0 }) !== canon({ ...b, elements: 0 })) return -1;
  let k = -1;
  for (let i = 0; i < ea.length; i++) if (canon(ea[i]) !== canon(eb[i])) { if (k >= 0) return -1; k = i; }
  if (k < 0 || !isCalque(ea[k]) || !isCalque(eb[k]) || ea[k].type !== eb[k].type) return -1;
  if (!!ea[k].engraved !== !!eb[k].engraved || !!ea[k].relief !== !!eb[k].relief) return -1;   // « Graver » / « Effacer » : le métal change
  return k;
}
// gravure déjà creusée qu'on règle (curseur, position…) : aperçu en calque tant que ça bouge, métal creusé ½ s après l'arrêt
let settleTimer = 0, dragging = false;
function previewEngraved(k) {
  clearTimeout(settleTimer);
  if (dragPreview !== k) { dragPreview = k; rebuild({ check: false }); }   // une fois : métal sans cette gravure, gravure en calque
  else if (!fastCalque(k)) rebuild({ check: false });
  settleTimer = setTimeout(() => { if (dragging) return; dragPreview = undefined; rebuild(); }, 450);
}
// refait seulement le calque k (pas la bague) ; false si la voie rapide ne s'applique pas
function fastCalque(k) {
  if (!ring || !ring.redoCalque) return false;
  const t0 = performance.now();
  const done = ring.redoCalque(cfg.elements[k], k);
  if (!done) return false;
  ring.parts.forEach(p => { p.base = p.base || p.mesh.material; }); paintPick();
  builtKey = canon(cfg) + '|' + canon(view);
  placeGizmo(); dirty = true; buildMs = Math.max(8, performance.now() - t0);
  window.cad && (window.cad.stats = { ...window.cad.stats, builds: (window.cad.stats?.builds || 0) + 1, lastMs: buildMs, fast: (window.cad.stats?.fast || 0) + 1 });
  return true;
}
// demandes de l'app regroupées : seule la dernière est traitée (les crans intermédiaires d'un curseur sont sautés)
let pendingLoad = null, loadScheduled = false;
let lastLoadAt = 0;
function flushLoad() {
  loadScheduled = false; const o = pendingLoad; pendingLoad = null; if (!o) return;
  const now = performance.now(); if (now - lastLoadAt < 400) busy(300); lastLoadAt = now;   // réglages qui s'enchaînent : un curseur glisse
  const prev = cfg, prevView = view;
  cfg = { ...DEFAULT, ...o.cfg }; view = { ...view, ...(o.view || {}), thickness: !!(o.view || {}).thickness };
  if (ring && canon(cfg) + '|' + canon(view) === builtKey) return;                 // rien n'a changé
  if (onlyView(prev, prevView, view)) return;
  const k = ring && canon(view) === canon(prevView) ? onlyCalqueChanged(prev, cfg) : -1;
  if (k >= 0 && cfg.elements[k].engraved && !dragging) { previewEngraved(k); return; }
  if (k >= 0 && fastCalque(k)) return;
  if (dragPreview !== undefined && !dragging) { clearTimeout(settleTimer); dragPreview = undefined; }   // autre réglage : la gravure est recreusée
  rebuild();
  if (!framed) { framed = true; window.cad.camera(ring.ear ? 'face' : 'iso'); }
}
function dispose(o) { o.traverse(m => { if (m.isMesh && m.geometry && !m.geometry.userData.planes && !m.geometry.userData.keep) m.geometry.dispose(); }); }   // keep : calque gardé en mémoire

/** Boucle libre : le lobe autour du trou, base de travail cadrée même quand la boucle est vide ou toute petite. */
function homeBox() { const x = ring.home.x * (ring.mirror ? -1 : 1), y = ring.home.y; return new THREE.Box3(new THREE.Vector3(x - 9, y - 14, -4), new THREE.Vector3(x + 9, y + 6, 8)); }
// Boîte du bijou lui-même (un collier est posé sur un buste de présentation, qui n'est pas cadré)
function jewelBox() {
  if (!ring.necklace && !ring.ear) return new THREE.Box3().setFromObject(ring.group);
  const b = new THREE.Box3(); ring.group.updateMatrixWorld(true); ring.parts.forEach(p => { if (p.kind !== 'marker') b.expandByObject(p.mesh); });
  if (b.isEmpty() && ring.home) return homeBox();
  return b;
}
// buste du collier (enfant direct) ou oreille (rangée dans un sous-groupe : 19/12/2026, « Percer ici » ne touchait jamais la peau)
const bustOf = () => { if (!ring) return null; let b = ring.group.children.find(o => o.userData.bust); if (!b) ring.group.traverse(o => { if (!b && o.userData.bust) b = o; }); return b || null; };

// ---------- Boucle d'affichage ----------
// Fluidité (06/12/2026) : pendant un geste (vue qu'on tourne, flèche qu'on tire, curseur qu'on glisse), l'image est calculée
// en définition réduite, puis refaite en pleine définition un instant après — sur toutes les catégories de l'app.
let lowUntil = 0, renderedLow = false, curPR = 0, curW = 0, curH = 0, orbiting = false, touching = false;
const busy = (ms = 260) => { lowUntil = Math.max(lowUntil, performance.now() + ms); dirty = true; };
function frame() {
  requestAnimationFrame(frame);
  if (!v || globalThis.__film) return;
  if (controls && controls.update()) dirty = true;
  const now = performance.now(), gap = now - tickAt; tickAt = now;
  let ran = false;
  if (moving() && !globalThis.__film) { ran = motion(Math.min(1 / 30, Math.max(1 / 240, gap / 1000))); if (ran) { dirty = true; if (gap < 200) slow += (gap - slow) * 0.08; } else slow = 16; }
  // téléphone modeste : si le balancement passe sous 30 images/s, il se dessine en définition réduite, puis l'image nette revient
  const low = (moving() && ring.world.awake && slow > 33) || orbiting || dragging || performance.now() < lowUntil;
  if (!low && renderedLow) dirty = true;            // geste fini : une image nette
  if (!dirty) return;
  const [w, h] = size(), full = Math.min(2, window.devicePixelRatio || 1), pr = low ? Math.min(full, 1) : full;
  const fresh = pr !== curPR || w !== curW || h !== curH;
  const resized = w !== curW || h !== curH;          // vue mise en place, panneau ouvert, clavier : le bijou est recadré (23/12/2026)
  if (fresh) { v.r.setPixelRatio(pr); v.r.setSize(w, h, false); curPR = pr; curW = w; curH = h; camera.aspect = w / h; camera.updateProjectionMatrix(); if (resized && preset0) { window.cad.camera(preset0); dirty = true; } }
  applyAmbiance(view.ambiance);
  if (!orbiting || ran) v.r.shadowMap.needsUpdate = true;   // on tourne seulement la vue : les ombres n'ont pas bougé
  paint(v.r, v.scene, camera, fresh || !(low || (moving() && ring.world.awake))); dirty = false; renderedLow = low;
}
requestAnimationFrame(frame);
window.addEventListener('resize', () => { dirty = true; });

const AMB = { studio: [null, 1.0, 0xffffff], jour: [0xf2f3f5, 1.15, 0xfff6e8], bougie: [0x140d08, 0.8, 0xffb36b], clair: [0xf7f6f3, 1.05, 0xffffff] };
function applyAmbiance(name) {
  const [bg, exp, col] = AMB[name] || AMB.studio;
  v.scene.background = bg == null ? null : new THREE.Color(bg); v.r.toneMappingExposure = exp;
  v.scene.children.forEach(c => { if (c.isDirectionalLight) c.color.set(col); });
}

// ---------- Sélection au doigt ----------
function installPointer(el) {
  const ray = new THREE.Raycaster(), ndc = new THREE.Vector2();
  let down = null, drag = null;
  const at = e => { const r = el.getBoundingClientRect(); ndc.set((e.clientX - r.left) / r.width * 2 - 1, -(e.clientY - r.top) / r.height * 2 + 1); ray.setFromCamera(ndc, camera); };
  const screenOf = (p, r) => { const q = p.clone().project(camera); return new THREE.Vector2((q.x + 1) / 2 * r.width + r.left, (1 - q.y) / 2 * r.height + r.top); };
  // Oreille (23/12/2026) : un doigt est bien plus large qu'une chaîne de 1 mm — à côté, le bijou ou la chaîne visible le plus
  // proche dans un rayon de 20 points d'écran est proposé à l'app (`near`), qui s'en sert pour choisir ou accrocher une chaîne.
  const nearPart = (e, bust) => {
    const list = ring.parts.filter(p => /^(trou|chaine):/.test(p.tag)), meshes = list.map(p => p.mesh);
    for (const r of [5, 10, 15, 20]) for (let k = 0; k < 12; k++) {
      const a = k * Math.PI / 6; at({ clientX: e.clientX + r * Math.cos(a), clientY: e.clientY + r * Math.sin(a) });
      const h = ray.intersectObjects(meshes, false)[0]; if (!h) continue;
      const skin = bust && ray.intersectObject(bust, false)[0]; if (skin && skin.distance < h.distance) continue;   // caché derrière l'oreille
      const p = list.find(q => q.mesh === h.object); return { tag: p.tag, name: p.name, anchor: ring.anchorAt(h.point.toArray(), p.tag) };
    }
    return null;
  };
  // Mode Dessin sur la bague (01/12/2026) : un trait commencé sur le métal suit la surface, le métal apparaît au lâcher
  let pen = null;
  const metalHit = e => { at(e); const h = ray.intersectObjects(ring.parts.filter(p => p.kind === 'metal').map(p => p.mesh), false)[0]; if (!h) return null;
    const n = h.face.normal.clone().transformDirection(h.object.matrixWorld); if (n.dot(ray.ray.direction) > 0) n.negate(); return { p: h.point, n }; };
  el.addEventListener('pointerdown', e => {
    if (view.tool === 'dessin' && ring) {
      const h = metalHit(e);
      if (h) {
        controls.enabled = false; el.setPointerCapture(e.pointerId);
        const r = view.penR || 0.5, geo = new THREE.BufferGeometry(), line = new THREE.Line(geo, new THREE.LineBasicMaterial({ color: 0x4f9dff, depthTest: false }));
        line.renderOrder = 20; v.scene.add(line);
        pen = { pts: [h.p.clone()], ns: [h.n.clone()], line, r };
        return;
      }
    }
    down = { x: e.clientX, y: e.clientY };
    at(e); const hit = gizmo && ray.intersectObjects(gizmo.handles, false)[0];
    if (!hit) {                                        // oreille : attraper une chaîne ou ce qui y pend, la tirer, la lâcher
      if (!ring || !ring.ear || !moving() || pull) return;
      const all = ray.intersectObjects([...ring.parts.map(p => p.mesh), bustOf()].filter(Boolean), false)[0], part = all && ring.parts.find(p => p.mesh === all.object);
      if (!part || part.role !== 'chaine' || !ring.world.hold(ring.worldGroup.worldToLocal(all.point.clone()))) return;
      controls.enabled = false; el.setPointerCapture(e.pointerId);
      pull = { plane: new THREE.Plane().setFromNormalAndCoplanarPoint(camera.getWorldDirection(new THREE.Vector3()).negate(), all.point) }; return;
    }
    controls.enabled = false;
    const r = el.getBoundingClientRect(), o = gizmo.group.position.clone();
    if (hit.object.userData.rotAxis) {                 // anneau : rotation autour de cet axe
      const axis = hit.object.userData.rotAxis, c = screenOf(o, r);
      const facing = axis.dot(camera.position.clone().sub(o)) > 0 ? 1 : -1;
      drag = { rot: axis, c, a0: Math.atan2(e.clientY - c.y, e.clientX - c.x), facing, start: gizmo.rot(), startOff: gizmo.value(), last: 0 };
    } else {                                           // flèche : translation le long de cet axe
      const axis = hit.object.userData.axis;
      const p0 = o.clone().project(camera), p1 = o.clone().add(axis).project(camera);
      const sv = new THREE.Vector2((p1.x - p0.x) * r.width / 2, -(p1.y - p0.y) * r.height / 2);      // pixels par mm le long de l'axe
      drag = { axis, sv, start: [...gizmo.value()], x: e.clientX, y: e.clientY, last: 0 };
    }
    // gravure : glissée en calque (même dessin, même finesse), le métal n'est creusé qu'au lâcher
    const ek = gizmo.path.startsWith('elem') ? +gizmo.path.slice(4) - 1 : -1, E = cfg.elements?.[ek];
    drag.calque = isCalque(E) ? ek : -1;
    dragging = true; clearTimeout(settleTimer);
    if (drag.calque >= 0 && E.engraved && dragPreview !== ek) { dragPreview = ek; rebuild({ check: false }); }
    el.setPointerCapture(e.pointerId);
  });
  el.addEventListener('pointermove', e => {
    if (pen) {
      const h = metalHit(e); if (!h) return;
      const last = pen.pts[pen.pts.length - 1]; if (last.distanceTo(h.p) < 0.15) return;
      if (last.distanceTo(h.p) > 4) return;                  // saut vers une autre face de la bague : ignoré
      pen.pts.push(h.p.clone()); pen.ns.push(h.n.clone());
      pen.line.geometry.dispose(); pen.line.geometry = new THREE.BufferGeometry().setFromPoints(pen.pts.map((p, i) => p.clone().addScaledVector(pen.ns[i], pen.r)));
      dirty = true; return;
    }
    if (pull) { at(e); const q = ray.ray.intersectPlane(pull.plane, new THREE.Vector3()); if (q) ring.world.drag(ring.worldGroup.worldToLocal(q)); dirty = true; return; }
    if (!drag) return;
    if (drag.rot) {
      let da = Math.atan2(e.clientY - drag.c.y, e.clientX - drag.c.x) - drag.a0;
      da = Math.atan2(Math.sin(da), Math.cos(da));
      const snap = (view.step || 0.1) >= 0.5 ? 15 : (view.step || 0.1) >= 0.1 ? 5 : 1;
      const deg = Math.round(-da * drag.facing * 180 / Math.PI / snap) * snap;
      const q = new THREE.Quaternion().setFromAxisAngle(drag.rot, deg * Math.PI / 180).multiply(rotQ(drag.start));
      const eu = new THREE.Euler().setFromQuaternion(q, 'XYZ'), val = [eu.x, eu.y, eu.z].map(v => Math.round(v * 1800 / Math.PI) / 10);
      gizmo.setRot(val);
    } else {
      const d = new THREE.Vector2(e.clientX - drag.x, e.clientY - drag.y), mm = d.dot(drag.sv) / Math.max(1e-6, drag.sv.lengthSq());
      const step = view.step || 0.05, k = Math.round(mm / step) * step;
      gizmo.set(drag.start.map((s, i) => +(s + drag.axis.getComponent(i) * k).toFixed(3)));
    }
    // rythme adapté au téléphone : jamais plus vite que la dernière reconstruction ne le permet
    const now = performance.now();
    if (now - drag.last > Math.max(drag.calque >= 0 ? 16 : 60, buildMs * 1.25)) {
      drag.last = now;
      if (!(drag.calque >= 0 && fastCalque(drag.calque))) rebuild({ check: false });
      drag.last = performance.now(); send('onMove', gizmo.message(false));
    }
  });
  el.addEventListener('pointercancel', () => { if (pull) { pull = null; ring && ring.world && ring.world.drop(); controls.enabled = true; } });
  el.addEventListener('pointerup', e => {
    if (pen) {
      const P = pen; pen = null; controls.enabled = true; v.scene.remove(P.line); P.line.geometry.dispose(); dirty = true;
      if (P.pts.length >= 3) send('onStroke', { pts: P.pts.map(p => p.toArray().map(x => +x.toFixed(3))), ns: P.ns.map(n => n.toArray().map(x => +x.toFixed(3))), r: P.r });
      return;
    }
    if (pull) { pull = null; ring.world.drop(); controls.enabled = true; }
    if (drag) {
      controls.enabled = true; const k = drag.calque, wasPreview = dragPreview !== undefined; drag = null; dragPreview = undefined; dragging = false; clearTimeout(settleTimer);
      // au lâcher : calque simple → ce seul calque ; gravure creusée → bague complète (métal creusé, liaisons contrôlées)
      if (!(k >= 0 && !wasPreview && fastCalque(k))) rebuild();
      send('onMove', gizmo.message(true)); return; }
    if (!down || Math.hypot(e.clientX - down.x, e.clientY - down.y) > 8 || !ring) return;   // un glissé fait tourner la vue
    at(e);
    const bust = ring.necklace || ring.ear ? bustOf() : null;
    const hits = ray.intersectObjects([...ring.parts.map(p => p.mesh), ...(bust ? [bust] : [])], false), hit = (ring.hideEar && hits.find(h => h.object !== bust)) || hits[0];   // oreille masquée : on touche aussi ce qu'elle cache
    const part = hit && ring.parts.find(p => p.mesh === hit.object);
    if (hit && moving()) ring.world.poke(ring.worldGroup ? ring.worldGroup.worldToLocal(hit.point.clone()) : hit.point, toLocal(ray.ray.direction).multiplyScalar(-0.3).add(new THREE.Vector3(0.9, 0.1, 0)), 120);   // une pichenette
    // collier : point d'accroche le plus proche du toucher (rang, pont ou bout d'une chaîne droite) — sert à tendre un pont
    const anchor = hit && ring.anchorAt ? ring.anchorAt(hit.point.toArray(), part ? part.tag : '') : null;
    const near = ring.ear && (!part || part.tag.startsWith('libre:')) ? nearPart(e, bust) : null;
    send('onPick', { tag: part ? part.tag : '', name: part ? part.name : '', anchor, ...(near ? { near } : {}) });
  });
}

// Gizmo de l'élément sélectionné : flèches X (rouge), Y (vert), Z (bleu) pour le déplacer,
// et trois anneaux de mêmes couleurs pour le tourner autour de chaque axe.
function placeGizmo() {
  if (gizmo) { v.scene.remove(gizmo.group); gizmo = null; }
  if (view.tool !== 'deplacer' || !view.moveTarget || !ring) return;
  const t = view.moveTarget, group = new THREE.Group(), handles = [];
  const boxOf = tag => { const b = new THREE.Box3(); ring.parts.filter(p => p.tag === tag || p.tag.startsWith(tag + ':')).forEach(p => b.expandByObject(p.mesh)); return b.isEmpty() ? null : b; };
  let get, set, getR = null, setR = null, origin, axes = 'XYZ', ringAxes = 'XYZ';
  let dirY = null;                                    // attache d'une chaîne : flèche verte dans l'axe de la tige
  let neckPiece = null;                               // collier : la pièce entière renvoyée à l'app (pont, pièce posée sur un pont…)
  const head = () => ({ ...(cfg.head || {}) });
  if (t === 'head') {
    get = () => (cfg.head?.off || [0, 0, 0]); set = val => { cfg.head = { ...head(), off: val }; };
    getR = () => (cfg.head?.rot || [0, 0, 0]); setR = val => { cfg.head = { ...head(), rot: val }; };
    origin = () => new THREE.Vector3(...get()).add(new THREE.Vector3(0, ring.G.headY, 0));
  } else if (t === 'stone') {
    get = () => (cfg.head?.stoneOff || [0, 0, 0]); set = val => { cfg.head = { ...head(), stoneOff: val }; };
    getR = () => (cfg.head?.stoneRot || [0, 0, 0]); setR = val => { cfg.head = { ...head(), stoneRot: val }; };
    origin = () => { const b = boxOf('stone:main'); return b ? b.getCenter(new THREE.Vector3()) : new THREE.Vector3(); };
  } else if (t.startsWith('side')) {
    const k = +t.slice(4) - 1, upd = (key, val) => { cfg.sides = cfg.sides.map((s, i) => i === k ? { ...s, [key]: val } : s); };
    get = () => (cfg.sides?.[k]?.off || [0, 0, 0]); set = val => upd('off', val);
    getR = () => (cfg.sides?.[k]?.rot || [0, 0, 0]); setR = val => upd('rot', val);
    origin = () => { const m = ring.parts.find(p => p.tag === `stone:side${k + 1}`); return m ? m.mesh.getWorldPosition(new THREE.Vector3()) : new THREE.Vector3(); };
  } else if (t.startsWith('elem')) {
    const k = +t.slice(4) - 1, upd = (key, val) => { cfg.elements = cfg.elements.map((s, i) => i === k ? { ...s, [key]: val } : s); };
    get = () => (cfg.elements?.[k]?.off || [0, 0, 0]); set = val => upd('off', val);
    getR = () => (cfg.elements?.[k]?.rot3 || [0, 0, 0]); setR = val => upd('rot3', val);
    origin = () => { const b = boxOf(`elem:${k + 1}`); return b ? b.getCenter(new THREE.Vector3()) : new THREE.Vector3(); };
  } else if (t.startsWith('neckItem') || t === 'neckFocal') {
    // collier : une pièce pend toujours d'aplomb de son rang ou de son pont — flèche X = glisser le long de la chaîne,
    // flèche Y = chaîne d'accroche plus longue ou plus courte ; un pont : X = le faire glisser, Y = sa courbure. Pas d'anneau :
    // la pesanteur ne laisse rien pencher.
    const k = t === 'neckFocal' ? -1 : +t.slice(8) - 1, N = () => ({ ...(cfg.necklace || {}) });
    const it = () => (k < 0 ? (cfg.necklace?.focal || {}) : (cfg.necklace?.items?.[k] || {}));
    const put = o => { const n = N(); if (k < 0) n.focal = { ...it(), ...o }; else n.items = (n.items || []).map((x, i) => i === k ? { ...x, ...o } : x); cfg.necklace = n; };
    const lenOf = () => it().len ?? (it().type === 'chaine' ? 40 : 0);
    neckPiece = it;
    if (it().type === 'pont') {
      const a = () => it().a || { row: 0, s: -30 }, b = () => it().b || { row: 0, s: 30 }, mid = () => ((a().item ? 0 : a().s || 0) + (b().item ? 0 : b().s || 0)) / 2;
      get = () => [mid(), -(it().drop ?? 10), 0];
      set = val => { const dx = +(val[0] - mid()).toFixed(1), mv = e => e.item ? e : { ...e, s: +((e.s || 0) + dx).toFixed(1) };
        put({ a: mv(a()), b: mv(b()), drop: Math.max(0, Math.min(150, +(-val[1]).toFixed(1))) }); };
    } else if (k >= 0 && it().on) {                  // pièce posée sur un pont : X = le long du pont (t de 0 à 1)
      const L = () => Math.max(1, ring.pontLen ? ring.pontLen(it().on) : 60);
      get = () => [(it().t ?? 0.5) * L(), -lenOf(), 0];
      set = val => put({ t: +Math.max(0.03, Math.min(0.97, val[0] / L())).toFixed(3), len: Math.max(0, Math.min(300, +(-val[1]).toFixed(1))) });
    } else {
      get = () => [it().s || 0, -lenOf(), 0];
      set = val => put({ s: +val[0].toFixed(1), len: Math.max(0, Math.min(300, +(-val[1]).toFixed(1))) });
    }
    axes = 'XY'; ringAxes = '';
    const tag = k < 0 ? 'focal' : `item:${k + 1}`;
    origin = () => { const b = new THREE.Box3(); ring.parts.filter(p => (p.tag === tag || p.tag.startsWith(tag + ':')) && !p.tag.startsWith(tag + ':b')).forEach(p => b.expandByObject(p.mesh)); return !b.isEmpty() ? new THREE.Vector3(b.getCenter(new THREE.Vector3()).x, b.max.y, b.max.z + 2) : new THREE.Vector3(); };
  } else if (t.startsWith('earH:')) {
    // oreille (23/12/2026) : l'attache seule (anneau et tige où pend une chaîne) — flèche Y = longueur de la tige, anneau bleu =
    // la faire tourner autour de la pièce ; earH:<trou> bijou entier, earH:<trou>:<i> élément d'une création libre
    const [, at, el] = t.split(':'), sx = ring.mirror ? -1 : 1, J = () => (cfg.ear?.holes || []).find(j => j.at === at) || {};
    const O = () => (el === undefined ? J().hook : ((J().els || [])[+el] || {}).hook) || {};
    const put = o => { const h = { ...O(), ...o }, e = { ...(cfg.ear || {}) }; e.holes = (e.holes || []).map(j => j.at !== at ? j : el === undefined ? { ...j, hook: h } : { ...j, els: (j.els || []).map((x, k) => k === +el ? { ...x, hook: h } : x) }); cfg.ear = e; };
    neckPiece = J;
    const tag = `trou:${at}${el === undefined ? '' : `:e${el}`}:attache`, q = ring.parts.find(p => p.tag === tag && p.mesh.userData.dir)?.mesh.userData.dir;
    dirY = q ? new THREE.Vector3(q.x * sx, q.y, 0).normalize() : new THREE.Vector3(0, -1, 0); const D = dirY;   // la flèche suit la tige : tirer vers dehors l'allonge
    get = () => [D.x * (+O().len || 0), D.y * (+O().len || 0), 0]; set = val => put({ len: Math.max(0, Math.min(20, +(val[0] * D.x + val[1] * D.y).toFixed(2))) });
    getR = () => [0, 0, (+O().a || 0) * sx]; setR = val => { let a = val[2] * sx; a -= 360 * Math.round(a / 360); put({ a: +a.toFixed(1) }); };
    axes = 'Y'; ringAxes = 'Z';
    origin = () => { const b = boxOf(tag); if (!b) return new THREE.Vector3(); const c = b.getCenter(new THREE.Vector3()); return c.setZ(b.max.z + 1); };
  } else if (t.startsWith('earJ:') || t.startsWith('earE:')) {
    // oreille (19/12/2026) : un bijou, ou un élément d'une création libre, glisse sur la peau — flèches X/Y dans le plan de
    // l'oreille (le moteur le repose toujours sur la peau), anneau bleu = le tourner. Un trou percé où l'on veut se déplace
    // avec son bijou (J.p) ; un trou de la planche garde sa place, le bijou s'en écarte (J.off).
    const [, at, el] = t.split(':'), sx = ring.mirror ? -1 : 1;
    const J = () => (cfg.ear?.holes || []).find(j => j.at === at) || {};
    const put = o => { const e = { ...(cfg.ear || {}) }; e.holes = (e.holes || []).map(j => j.at === at ? { ...j, ...o } : j); cfg.ear = e; };
    neckPiece = J;
    const front = tag => () => { const b = boxOf(tag); if (!b) return new THREE.Vector3(); const c = b.getCenter(new THREE.Vector3()); return c.setZ(b.max.z + 1); };
    if (el === undefined) {
      const key = /^p\d+$/.test(at) ? 'p' : 'off';
      get = () => { const v = key === 'p' ? customHoleXY(J()) : (J()[key] || [0, 0]); return [(+v[0] || 0) * sx, +v[1] || 0, 0]; };
      set = val => put({ [key]: [+(val[0] * sx).toFixed(2), +(+val[1]).toFixed(2)] });
      getR = () => [0, 0, (+J().rot || 0) * sx]; setR = val => put({ rot: +(val[2] * sx).toFixed(1) });
      origin = front(`trou:${at}`);
    } else {
      const i = +el, ang = () => (+J().rot || 0) * Math.PI / 180, eOf = () => (J().els || [])[i] || {};
      const putE = o => put({ els: (J().els || []).map((e, k) => k === i ? { ...e, ...o } : e) });
      get = () => { const { x, y } = freeElXY(J(), eOf()), c = Math.cos(ang()), s = Math.sin(ang()); return [(x * c - y * s) * sx, x * s + y * c, 0]; };
      set = val => { const c = Math.cos(ang()), s = Math.sin(ang()), X = val[0] * sx, Y = val[1]; putE({ x: +(X * c + Y * s).toFixed(2), y: +(-X * s + Y * c).toFixed(2), c: undefined }); };
      getR = () => [0, 0, (+eOf().rot || 0) * sx]; setR = val => putE({ rot: +(val[2] * sx).toFixed(1) });
      origin = front(`trou:${at}:e${i}`);
    }
    axes = 'XY'; ringAxes = 'Z';
  } else if (t.startsWith('earC:')) {
    // oreille : élément accroché sur une chaîne — flèche X = le glisser le long de la chaîne, flèche Y = sa chaîne d'accroche
    const [ci, ki] = t.slice(5).split(':').map(Number);
    const C = () => (cfg.ear?.chains || [])[ci] || {}, It = () => (C().items || [])[ki] || {};
    const put = o => { const e = { ...(cfg.ear || {}) }; e.chains = (e.chains || []).map((c, k) => k === ci ? { ...c, items: (c.items || []).map((x, j) => j === ki ? { ...x, ...o } : x) } : c); cfg.ear = e; };
    neckPiece = C;
    const L = () => Math.max(1, ring.chainLen ? ring.chainLen(ci) : 20), hangs = ['pampille', 'breloque'].includes(It().kind);
    get = () => [(It().t ?? 0.5) * L(), -(+It().len || 0), 0];
    set = val => put({ t: +Math.max(0.03, Math.min(0.97, val[0] / L())).toFixed(3), ...(hangs ? { len: Math.max(0, Math.min(60, +(-val[1]).toFixed(1))) } : {}) });
    axes = hangs ? 'XY' : 'X'; ringAxes = '';
    origin = () => { const b = boxOf(`chaine:${ci}:k${ki}`); if (!b) return new THREE.Vector3(); const c = b.getCenter(new THREE.Vector3()); return c.setZ(b.max.z + 1); };
  } else if (t.startsWith('prong')) {                // une griffe seule : sa pointe se déplace, son pied reste sur le rail
    const i = +t.slice(5), prong = () => ({ ...((cfg.head || {}).prong || {}) });
    get = () => (prong()[i]?.off || [0, 0, 0]);
    set = val => { const pr = prong(); pr[i] = { ...(pr[i] || {}), off: val }; cfg.head = { ...head(), prong: pr }; };
    origin = () => { const b = boxOf(`prong:main:${i}`); return b ? new THREE.Vector3(b.getCenter(new THREE.Vector3()).x, b.max.y, b.getCenter(new THREE.Vector3()).z) : new THREE.Vector3(); };
  } else return;
  const glow = m => { m.traverse(o => { if (o.material) { o.material.depthTest = false; o.material.transparent = true; } o.renderOrder = 10; }); return m; };
  const big = ring.necklace ? 3 : ring.ear ? 1.6 : 1;                 // un collier se regarde de loin : gizmo plus grand
  for (const [dir, col, nm] of [[[1, 0, 0], 0xff5a52, 'X'], [[0, 1, 0], 0x5fd17a, 'Y'], [[0, 0, 1], 0x4f9dff, 'Z']]) {
    const d = nm === 'Y' && dirY ? dirY.clone() : new THREE.Vector3(...dir);
    if (axes.includes(nm)) {
    group.add(glow(new THREE.ArrowHelper(d, new THREE.Vector3(), 4.6, col, 1.2, 0.7)));
    const grab = new THREE.Mesh(new THREE.CylinderGeometry(0.7, 0.7, 5, 8), new THREE.MeshBasicMaterial({ visible: false }));
    grab.position.copy(d.clone().multiplyScalar(2.6)); grab.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), d); grab.userData.axis = d;
    group.add(grab); handles.push(grab);
    }
    if (getR && ringAxes.includes(nm)) {                                      // anneau de rotation autour de cet axe (le tore est dans le plan XY, d'axe Z)
      const orient = new THREE.Quaternion().setFromUnitVectors(new THREE.Vector3(0, 0, 1), d);
      const ringM = glow(new THREE.Mesh(new THREE.TorusGeometry(3.3, 0.07, 8, 96), new THREE.MeshBasicMaterial({ color: col, opacity: 0.85 })));
      const ringG = new THREE.Mesh(new THREE.TorusGeometry(3.3, 0.55, 8, 48), new THREE.MeshBasicMaterial({ visible: false }));
      for (const r of [ringM, ringG]) r.quaternion.copy(orient);
      ringG.userData.rotAxis = d; group.add(ringM, ringG); handles.push(ringG);
    }
  }
  group.position.copy(origin()); group.scale.setScalar(big); v.scene.add(group);
  gizmo = {
    group, handles, path: t, value: () => [...get()], rot: () => [...(getR ? getR() : [0, 0, 0])],
    set: val => { set(val); }, setRot: val => { if (setR) setR(val); },
    message: final => ({ path: t, value: [...get()], rot: getR ? [...getR()] : null, final, neck: neckPiece ? neckPiece() : undefined }),
  };
}

// ---------- Fusion du métal en un seul solide (export, poids exact) ----------
// Carte des épaisseurs : le métal fusionné (sièges compris) coloré sommet par sommet, à la place du métal poli.
function thicknessOverlay() {
  try {
    const u = metalSolid({ seats: cfg.seats !== false }), mesh = u.getMesh(), np = mesh.numProp, pos = new Float32Array(mesh.numVert * 3); free(u);
    for (let i = 0; i < mesh.numVert; i++) for (let k = 0; k < 3; k++) pos[3 * i + k] = mesh.vertProperties[i * np + k];
    const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.BufferAttribute(pos, 3)); g.setIndex(new THREE.BufferAttribute(new Uint32Array(mesh.triVerts), 1)); g.computeVertexNormals();
    const t = thicknessOf(g), col = new Float32Array(t.length * 3), min = view.minThick || 0.6;
    t.forEach((x, i) => { const c = thicknessColor(x, min); col[3 * i] = c.r; col[3 * i + 1] = c.g; col[3 * i + 2] = c.b; });
    g.setAttribute('color', new THREE.BufferAttribute(col, 3));
    // couleurs franches, sans reflets du studio
    const over = new THREE.Mesh(g, new THREE.MeshLambertMaterial({ vertexColors: true, toneMapped: false, emissive: 0x222222 }));
    ring.parts.forEach(p => { if (p.kind === 'metal') p.mesh.visible = false; });
    ring.group.add(over);
    const sorted = Array.from(t).filter(x => x < 9).sort((a, b) => a - b), thin = sorted.filter(x => x < min).length;
    return { min: sorted[Math.floor(sorted.length * 0.005)] ?? null, thinShare: sorted.length ? thin / sorted.length : 0, limit: min };
  } catch (e) { return null; }
}
// Pierres qui coupent le métal d'une autre pièce (19/12/2026, retour de Sébastien : STL « pas fermé » sous la pierre) :
// repérées sur les maillages, puis confirmées par la fusion quand la pierre traverse (corps vraiment tranché ?).
function gemCutsOf(L) {
  const P = ring.parts.filter(p => p.kind !== 'calque');
  let found = gemIntrusions(P, p => L.W[P.indexOf(p)], 0.3, intrusionExempt(cfg));
  if (manifold && found.some(f => f.left === 0)) found = confirmCuts(manifold, found, ps => metalSolid({ only: ps }));
  return found;
}
const cutsJson = list => list.map(f => ({ gem: f.gem, into: f.into, left: +f.left.toFixed(2) }));
function metalSolid({ shrink = 0, sprue = false, only = null, seats = false } = {}) {
  const { Manifold, Mesh } = manifold, list = [];
  const add = geo => {
    const p = geo.attributes.position, tri = geo.index ? new Uint32Array(geo.index.array) : Uint32Array.from({ length: p.count }, (_, i) => i);
    if (geo.userData.mirror) for (let i = 0; i < tri.length; i += 3) { const t = tri[i + 1]; tri[i + 1] = tri[i + 2]; tri[i + 2] = t; }   // oreille gauche : miroir, faces remises à l'endroit
    const m = new Mesh({ numProp: 3, vertProperties: new Float32Array(p.array), triVerts: tri }); m.merge(); list.push(new Manifold(m));
  };
  for (const p of only || ring.parts.filter(q => !(ring.necklace || ring.ear) || q.cast)) if (p.kind === 'metal') { for (const g of shellsOf(p.mesh)) { g.userData.mirror = p.mesh.matrixWorld.determinant() < 0; add(g); } }
  if (sprue) {                                       // tige de coulée Ø 2,5 mm sous le corps
    const y = -ring.G.rin - 0.4, c = new THREE.CylinderGeometry(1.25, 1.25, 8, 24); c.translate(0, y - 4, 0); add(c);
  }
  // chaque solide intermédiaire est libéré (mémoire WASM) ; l'appelant libère le résultat
  let u = Manifold.union(list); free(...list);
  // sièges sous les pierres ; le trou de dégagement d'une pierre de chaton ne creuse que son chaton (jamais le corps)
  if (seats) { const src = only || ring.parts.filter(q => !(ring.necklace || ring.ear) || q.cast); u = cutSeats(manifold, u, gemSeats(ring.parts), pred => { const ps = src.filter(q => q.kind === 'metal' && pred(q.tag)); return ps.length ? metalSolid({ only: ps }) : null; }); }
  if (shrink) { const v = u.scale([1 + shrink, 1 + shrink, 1 + shrink]); free(u); u = v; }
  return u;
}
/** Métal à couler. Créole à charnière ou à breloque : pièces séparées, côte à côte (22/12/2026) ; `extra` = pièces prévues en plus de la première. */
function castMetal(o = {}) {
  const seats = cfg.seats !== false;
  if (ring.pair) {                                   // boucle libre : la paire, la 2e en miroir, côte à côte
    const u = metalSolid({ ...o, seats }); let n = 1; try { const ps = u.decompose(); n = ps.filter(x => x.volume() > 0.01).length; free(...ps); } catch (e) { /* ancienne version */ }
    if (!n) return { u, extra: 0, cast: [] };
    const b = u.boundingBox(), m = u.mirror([1, 0, 0]), t = m.translate([2 * b.max[0] + 4, 0, 0]), w = manifold.Manifold.union([u, t]); free(u, m, t);
    return { u: w, extra: n, cast: [] };
  }
  if (!ring.castPieces) return { u: metalSolid({ ...o, seats }), extra: 0, cast: [] };
  const list = castSolids(manifold, ring, ps => metalSolid({ only: ps }), seats ? (u, src, gems) => cutSeats(manifold, u, gemSeats(gems || ring.parts), pred => { const ps = src.filter(q => q.kind === 'metal' && pred(q.tag)); return ps.length ? metalSolid({ only: ps }) : null; }) : null);
  const cast = list.map(c => c.name); let u = castLayout(manifold, list);
  if (o.shrink) { const k = 1 + o.shrink, v = u.scale([k, k, k]); free(u); u = v; }
  const by = new Map(); cast.forEach(n => by.set(n, (by.get(n) || 0) + 1));   // pièces identiques regroupées : « Étage 3 × 5 »
  return { u, extra: cast.length - 1, cast: [...by].map(([n, k]) => k > 1 ? `${n} × ${k}` : n) };
}
function solidToStl(u) {
  const mesh = u.getMesh(), vp = mesh.vertProperties, tv = mesh.triVerts, nt = tv.length / 3, np = mesh.numProp;
  const buf = new ArrayBuffer(84 + nt * 50), dv = new DataView(buf);
  const head = 'Gems of Rod - Studio CAO - mm'; for (let i = 0; i < head.length; i++) dv.setUint8(i, head.charCodeAt(i));
  dv.setUint32(80, nt, true);
  const a = new THREE.Vector3(), b = new THREE.Vector3(), c = new THREE.Vector3(), n = new THREE.Vector3();
  for (let t = 0; t < nt; t++) {
    a.fromArray(vp, tv[3 * t] * np); b.fromArray(vp, tv[3 * t + 1] * np); c.fromArray(vp, tv[3 * t + 2] * np);
    n.subVectors(b, a).cross(c.clone().sub(a)).normalize();
    const o = 84 + t * 50; [n, a, b, c].forEach((q, k) => { dv.setFloat32(o + k * 12, q.x, true); dv.setFloat32(o + k * 12 + 4, q.y, true); dv.setFloat32(o + k * 12 + 8, q.z, true); });
  }
  return buf;
}
// OBJ : sommets partagés (v) et triangles (f, numérotés à partir de 1), en millimètres.
function solidToObj(u) {
  const mesh = u.getMesh(), vp = mesh.vertProperties, tv = mesh.triVerts, np = mesh.numProp, n = vp.length / np, out = ['# Gems of Rod - Studio CAO - unites : mm', 'o bague'];
  for (let i = 0; i < n; i++) out.push(`v ${vp[i * np].toFixed(4)} ${vp[i * np + 1].toFixed(4)} ${vp[i * np + 2].toFixed(4)}`);
  for (let t = 0; t < tv.length; t += 3) out.push(`f ${tv[t] + 1} ${tv[t + 1] + 1} ${tv[t + 2] + 1}`);
  return new TextEncoder().encode(out.join('\n') + '\n').buffer;
}
const b64 = buf => { const u8 = new Uint8Array(buf); let s = ''; for (let i = 0; i < u8.length; i += 0x8000) s += String.fromCharCode.apply(null, u8.subarray(i, i + 0x8000)); return btoa(s); };

// ---------- Images (rendu, vignettes, vues cotées) ----------
function snapshot(w, h, cam, amb = view.ambiance, jpeg = false) {
  if (!globalThis.__film) rest();
  const old = v.r.getPixelRatio(); v.r.setPixelRatio(1); v.r.setSize(w, h, false);
  const c = cam || camera.clone(); c.aspect = w / h; c.updateProjectionMatrix();
  const giz = gizmo && gizmo.group.visible; if (gizmo) gizmo.group.visible = false;
  applyAmbiance(amb); paintPick([]); v.r.shadowMap.needsUpdate = true; paint(v.r, v.scene, c, true); paintPick();   // image livrée : jamais de bleu de sélection
  const url = jpeg ? v.r.domElement.toDataURL('image/jpeg', 0.9) : v.r.domElement.toDataURL('image/png');
  if (gizmo) gizmo.group.visible = giz; v.r.setPixelRatio(old); curPR = 0; dirty = true;
  return url.split(',')[1];
}
// Caméra du rendu : même angle que la vue de l'atelier, mais la bague remplit l'image (86 % du côté le plus serré),
// quel que soit le recul choisi dans l'atelier.
// Bijoux portés à plat (pendentif, dessin, boucle d'oreille) : repère du pendentif, face vers +Y, haut vers −Z. Le rendu, la
// vignette et la vidéo 360° les montrent de face, bélière en haut (12/12/2026, demande de Sébastien), vus un
// peu d'en haut pour garder le relief ; une bague garde la vue choisie dans l'atelier.
const earJewel = () => cfg.jewel === 'oreille';
const flatJewel = () => cfg.jewel === 'pendentif' || cfg.jewel === 'dessin' || cfg.jewel === 'boucle';
const FRONT_DIR = new THREE.Vector3(0, 1, -0.14).normalize(), FRONT_UP = new THREE.Vector3(0, 0, -1);
function fitCamera(aspect, fill = 0.86) {
  rest();
  const c = camera.clone(); c.aspect = aspect; c.updateProjectionMatrix();
  const box = jewelBox(), mid = box.getCenter(new THREE.Vector3()), flat = flatJewel() && !ring.necklace;
  const dir = flat ? FRONT_DIR.clone() : earJewel() ? new THREE.Vector3(0.12, 0.08, 1).normalize() : camera.position.clone().sub(controls.target).normalize();
  c.up.copy(flat ? FRONT_UP : earJewel() ? new THREE.Vector3(0, 1, 0) : camera.up);
  const pts = []; for (let i = 0; i < 8; i++) pts.push(new THREE.Vector3(i & 1 ? box.max.x : box.min.x, i & 2 ? box.max.y : box.min.y, i & 4 ? box.max.z : box.min.z));
  let d = Math.max(4, box.getSize(new THREE.Vector3()).length() * 1.5), target = mid.clone();
  for (let k = 0; k < 6; k++) {
    c.position.copy(target).addScaledVector(dir, d); c.lookAt(target); c.updateMatrixWorld();
    let x0 = 1, x1 = -1, y0 = 1, y1 = -1;
    for (const q of pts) { const n = q.clone().project(c); x0 = Math.min(x0, n.x); x1 = Math.max(x1, n.x); y0 = Math.min(y0, n.y); y1 = Math.max(y1, n.y); }
    // recentre (décalage mesuré à l'écran ramené dans le monde), puis ajuste le recul
    const half = Math.tan(c.fov * Math.PI / 360) * d, right = new THREE.Vector3().setFromMatrixColumn(c.matrixWorld, 0), up = new THREE.Vector3().setFromMatrixColumn(c.matrixWorld, 1);
    target.addScaledVector(right, (x0 + x1) / 2 * half * aspect).addScaledVector(up, (y0 + y1) / 2 * half);
    d *= Math.max((x1 - x0) / 2, (y1 - y0) / 2) / fill;
  }
  c.position.copy(target).addScaledVector(dir, d); c.lookAt(target); c.near = Math.max(0.05, d / 100); c.far = d * 10; c.updateProjectionMatrix();
  return c;
}
function orthoViews() {
  rest();
  const box = jewelBox(), G = ring.G, out = [], bust = bustOf();
  if (bust) bust.visible = false;                    // plans : le bijou seul
  const defs = [['FACE', [0, 0, 60], [0, 1, 0]], ['PROFIL', [60, 0, 0], [0, 1, 0]], ['DESSUS', [0, 60, 0.001], [0, 0, -1]]];
  const W = 600, H = 660, m = 1.6;
  for (const [name, pos, up] of defs) {
    // cadre calé sur la boîte englobante : [gauche, droite] × [bas, haut] vus par cette caméra
    const [x0, x1, y0, y1] = name === 'FACE' ? [box.min.x, box.max.x, box.min.y, box.max.y] : name === 'PROFIL' ? [-box.max.z, -box.min.z, box.min.y, box.max.y] : [box.min.x, box.max.x, -box.max.z, -box.min.z];
    let hw = (x1 - x0) / 2 + m, hh = (y1 - y0) / 2 + m; if (hw / hh > W / H) hh = hw * H / W; else hw = hh * W / H;
    const cx = (x0 + x1) / 2, cy = (y0 + y1) / 2;
    const cam = new THREE.OrthographicCamera(cx - hw, cx + hw, cy + hh, cy - hh, -200, 200);
    cam.up.set(...up); cam.position.set(...pos); cam.lookAt(0, 0, 0); cam.updateProjectionMatrix();
    const img = snapshot(W, H, cam, 'clair');
    const proj = (x, y, z) => { const p = new THREE.Vector3(x, y, z).project(cam); return [(p.x + 1) / 2 * W, (1 - p.y) / 2 * H]; };
    let dims = [];
    if (ring.ear) { if (name === 'FACE') dims = [{ a: proj(box.min.x, box.max.y + 2, 0), b: proj(box.max.x, box.max.y + 2, 0), t: (box.max.x - box.min.x).toFixed(1) }, { a: proj(box.max.x + 2, box.max.y, 0), b: proj(box.max.x + 2, box.min.y, 0), t: (box.max.y - box.min.y).toFixed(1), v: true }]; out.push({ name, png: img, w: W, h: H, dims }); continue; }
    if (ring.necklace) { if (name === 'FACE') dims = [{ a: proj(-ring.xMax, box.max.y + 2, 0), b: proj(ring.xMax, box.max.y + 2, 0), t: (2 * ring.xMax).toFixed(1) }]; out.push({ name, png: img, w: W, h: H, dims }); continue; }
    if (ring.hoop) { const w = ring.hoop.width / 2; dims = name === 'FACE' ? [{ a: proj(-w, box.max.y + 1, 0), b: proj(w, box.max.y + 1, 0), t: (2 * w).toFixed(1) }, { a: proj(box.max.x + 1.5, box.max.y, 0), b: proj(box.max.x + 1.5, box.min.y, 0), t: (box.max.y - box.min.y).toFixed(1), v: true }] : name === 'PROFIL' ? [{ a: proj(0, box.max.y + 1, box.min.z), b: proj(0, box.max.y + 1, box.max.z), t: (box.max.z - box.min.z).toFixed(1) }] : []; out.push({ name, png: img, w: W, h: H, dims }); continue; }
    if (name === 'FACE') dims = [{ a: proj(-G.rin, 0, 0), b: proj(G.rin, 0, 0), t: 'Ø ' + (2 * G.rin).toFixed(2) }, { a: proj(box.max.x + 1.5, box.max.y, 0), b: proj(box.max.x + 1.5, box.min.y, 0), t: (box.max.y - box.min.y).toFixed(2), v: true }];
    if (name === 'PROFIL') dims = [{ a: proj(0, box.max.y + 1, box.min.z), b: proj(0, box.max.y + 1, box.max.z), t: (box.max.z - box.min.z).toFixed(2) }, { a: proj(0, box.min.y - 1.2, -cfg.bottomW / 2), b: proj(0, box.min.y - 1.2, cfg.bottomW / 2), t: (+cfg.bottomW).toFixed(2) }];
    if (name === 'DESSUS' && !cfg.noHead) dims = [{ a: proj(-G.S.w / 2, 20, G.outerR + 1.5), b: proj(G.S.w / 2, 20, G.outerR + 1.5), t: 'pierre ' + G.S.w.toFixed(2) + ' × ' + G.S.L.toFixed(2) }];
    out.push({ name, png: img, w: W, h: H, dims });
  }
  if (bust) bust.visible = !ring.hideEar;
  return out;
}

// ---------- API appelée par l'app ----------
window.cad = {
  // carte des épaisseurs : seulement quand l'app la demande (pas de reste d'un écran précédent)
  load(json) { pendingLoad = JSON.parse(json); if (!loadScheduled) { loadScheduled = true; setTimeout(flushLoad, 0); } },
  loadNow(json) { pendingLoad = JSON.parse(json); flushLoad(); },
  setView(json) { if (pendingLoad) flushLoad(); const was = view; view = { ...view, ...JSON.parse(json) }; if (ring && !onlyView(cfg, was, view)) { rebuild({ check: false }); } },
  camera(preset) {
    if (pendingLoad) flushLoad();
    // Direction de la vue, puis cadrage sur ce qui est réellement construit (à l'étape Chaton, la tête seule),
    // aux dimensions réelles de la vue : avec celles d'avant la mise en page, le bijou restait tout petit.
    preset0 = preset; const [vw, vh] = size(), asp = vw / vh;
    const D = { iso: [42, 26, 32], face: [0, 4, 62], profil: [62, 4, 0], dessus: [0, 64, 0.01], tete: [16, 20, 18], dos: [0, 4, -62], ...(flatJewel() ? { iso: [17, 46, 24], face: [0, 64, 0.01], dessus: [0, 6, -62], profil: [62, 4, 0.01], dos: [0, -64, 0.01] } : {}) }[preset] || [42, 26, 32];   // bijou qui pend : toujours présenté de face, jamais couché
    const box = still(jewelBox); if (ring.home && !ring.hideEar) box.union(homeBox()); const c = box.getCenter(new THREE.Vector3());   // cadré sur le bijou d'aplomb, même s'il balance encore
    const r = Math.max(2, box.getSize(new THREE.Vector3()).length() / 2);
    const half = Math.min(camera.fov, 2 * Math.atan(Math.tan(camera.fov * Math.PI / 360) * asp) * 180 / Math.PI) * Math.PI / 360;
    const d = Math.min(controls.maxDistance, Math.max(controls.minDistance, (cfg.jewel === 'jonc' ? 1.34 : 1.15) * r / Math.sin(half)));   // bracelet : le centre reste sous le bandeau « pièces reliées »
    if (cfg.jewel === 'jonc') c.y += 0.08 * r;
    camera.position.copy(c).add(new THREE.Vector3(...D).normalize().multiplyScalar(d));
    controls.target.copy(c); controls.update(); dirty = true; camDir = camW = null;   // saut de vue (Face, Profil…) : pas un mouvement de tête, rien ne balance
  },
  /** Téléphone penché (degrés, autour de l'axe du regard) : la pesanteur suit, ce qui pend aussi. */
  lean(deg) {
    tilt = Math.max(-40, Math.min(40, +deg || 0)); if (!moving()) return; const flat = flatJewel(), down = flat ? new THREE.Vector3(0, 0, 1) : new THREE.Vector3(0, -1, 0);
    const axis = flat ? new THREE.Vector3(0, -1, 0) : camera.getWorldDirection(new THREE.Vector3()); ring.world.gravity(toLocal(down.applyAxisAngle(axis, tilt * Math.PI / 180))); dirty = true;
  },
  /** Donne un coup au bijou (bouton « Balancer »). */
  shake(power = 1) { if (!moving()) return; ring.world.kick(new THREE.Vector3(1.6, 4.2, 1.2).multiplyScalar(power), ring.world.centre || new THREE.Vector3(0, 10, -70), 0.7); dirty = true; },
  /** Démonstrations filmées image par image : avance de ms, dessine. Vue : azimut, hauteur (degrés), recul, cible. */
  filmStep(ms, o = {}) {
    globalThis.__film = true; window.cad.screen = screenState;
    if (o.az !== undefined) { const r = o.r || camera.position.distanceTo(controls.target), a = o.az * Math.PI / 180, e = (o.el || 0) * Math.PI / 180; if (o.at) controls.target.set(...o.at); const f = flatJewel(); camera.up.set(0, f ? 0 : 1, f ? -1 : 0); (f ? camera.position.set(Math.sin(a) * Math.cos(e), Math.cos(a) * Math.cos(e), -Math.sin(e)) : camera.position.set(Math.sin(a) * Math.cos(e), Math.sin(e), Math.cos(a) * Math.cos(e))).multiplyScalar(r).add(controls.target); camera.lookAt(controls.target); camera.updateMatrixWorld(); }
    if (moving()) for (let t = 0; t < ms - 0.01; t += 1000 / 60) motion(1 / 60);
    if (!o.skip) { applyAmbiance(view.ambiance); v.r.shadowMap.needsUpdate = true; paint(v.r, v.scene, camera); }
  },
  world() { return ring && ring.world; },
  // cadrer une seule pièce (tag ou préfixe de tag), vue de face
  focus(tag) {
    if (pendingLoad) flushLoad(); if (!ring) return; preset0 = null;
    const b = new THREE.Box3(); ring.group.updateMatrixWorld(true);
    ring.parts.filter(p => p.tag === tag || p.tag.startsWith(tag + ':')).forEach(p => b.expandByObject(p.mesh));
    if (b.isEmpty()) return;
    const c = b.getCenter(new THREE.Vector3()), r = Math.max(4, b.getSize(new THREE.Vector3()).length() / 2), d = Math.max(controls.minDistance, 2.6 * r / Math.tan(camera.fov * Math.PI / 360));
    camera.position.copy(c).add(new THREE.Vector3(0, 0.1, 1).normalize().multiplyScalar(d)); controls.target.copy(c); controls.update(); dirty = true;
  },
  report() { if (pendingLoad) flushLoad(); manifoldReady.then(() => this._report(), e => send('onError', 'rapport : ' + e)); },
  _report() {
    rest();
    if (ring.necklace) return this._reportNecklace();
    try {
      const L = ring.ear ? ring.assembly() : checkLinks(ring.parts), { u, extra, cast } = castMetal(), vol = u.volume(), m = METALS[cfg.metal] || METALS.jaune;
      // plusieurs métaux : le volume fusionné est réparti selon le volume de chaque métal (les soudures se recouvrent un peu)
      const byMetal = {};
      for (const p of ring.parts) if (p.kind === 'metal') { const k = p.metal || cfg.metal; byMetal[k] = byMetal[k] || []; byMetal[k].push(p); }
      const keys = Object.keys(byMetal), share = keys.length > 1 ? keys.map(k => { try { const x = metalSolid({ only: byMetal[k], seats: cfg.seats !== false }), vk = x.volume(); free(x); return vk; } catch (e) { return 0; } }) : [vol];
      if (!share.some(v => v > 0)) share.fill(1);   // repli : parts égales plutôt qu'un rapport en erreur
      const tot = share.reduce((a, b) => a + b, 0);
      const metals = keys.map((k, i) => { const M = METALS[k] || m, v2 = vol * share[i] / tot; return { key: k, label: M.label, volume: v2, grams: v2 / 1000 * M.density }; });
      const grams = metals.reduce((a, b) => a + b.grams, 0);
      const stones = {}; ring.parts.filter(p => p.kind === 'gem').forEach(p => { const k = p.name; stones[k] = (stones[k] || 0) + 1; });
      const gg = gemGaps(gemSeats(ring.parts)); let pieces = 1; try { const parts = u.decompose(); pieces = parts.filter(x => x.volume() > 0.01).length - extra; free(...parts); } catch (e) { /* ancienne version */ }
      let cuts = []; try { cuts = ring.ear ? [] : gemCutsOf(L.W ? L : checkLinks(ring.parts)); } catch (e) { /* contrôle indisponible */ }
      send('onReport', { cast, gemGap: gg.min, gemCollisions: gg.pairs.length, gemCuts: cutsJson(cuts), pieces, seats: cfg.seats !== false, volume: vol, grams, density: m.density, metal: metals.length > 1 ? metals.map(x => x.label).join(' + ') : (METALS[keys[0]] || m).label, metals, watertight: true, triangles: u.numTri(),
        parts: L.total, floating: [...new Set(L.floating.map(p => p.name))], stones: ring.pair ? [...ring.stones, ...ring.stones] : ring.stones, topT: cfg.topT + (cfg.thick || 0), prongD: 2 * ((cfg.head?.prongR || 0.36) + (cfg.thick || 0) / 2), ...(ring.ear ? { ear: ring.report() } : {}) });
      free(u);
    } catch (e) { send('onError', 'rapport : ' + e); }
  },
  // Collier : poids estimé pièce par pièce (chaînes au mètre, clous, apprêts, pièces coulées), nomenclature de montage.
  _reportNecklace() {
    try {
      const R = ring.report(), L = ring.assembly();
      send('onReport', { volume: R.metalVol, grams: R.metalG, metal: R.metalLabel, metals: [{ key: R.metalKey, label: R.metalLabel, grams: R.metalG }], triangles: 0, parts: L.total,
        floating: [...new Set(L.floating.map(p => p.name))], stones: ring.stones, topT: 9, prongD: 9, gemGap: null, gemCollisions: 0, pieces: 1, seats: false,
        necklace: { lines: R.lines, stoneGrams: R.stoneG, beads: R.beads, width: R.width, drop: R.drop, lengths: R.lengths, rows: R.rows } });
    } catch (e) { send('onError', 'rapport : ' + e); }
  },
  exportStl(json) { if (pendingLoad) flushLoad(); manifoldReady.then(() => this._exportStl(json), e => send('onError', 'export : ' + e)); },
  _exportStl(json) {
    rest();
    try {
      if (ring.necklace && !ring.parts.some(p => p.cast)) { send('onError', 'export : ce collier n’a pas de pièce à couler (chaînes, clous et perles s’achètent montés) — ajoutez un cabochon serti ou une breloque'); return; }
      const o = JSON.parse(json || '{}'), { u, extra: more, cast } = castMetal({ shrink: o.shrink ? 0.015 : 0, sprue: !!o.sprue }), format = o.format || 'stl';
      // STL binaire, ou OBJ (texte) : l'app en fait aussi le 3MF (archive zip) attendu par les imprimantes résine récentes
      // fichier de fonte : morceaux du métal et pierres qui le coupent, rappelés à l'export (jamais un fichier « propre » en silence)
      let pieces = 1; try { const ps = u.decompose(); pieces = ps.filter(x => x.volume() > 0.01).length - more; free(...ps); } catch (e) { /* ancienne version */ }
      let cuts = []; try { if (!ring.necklace && !ring.ear) cuts = gemCutsOf(checkLinks(ring.parts)); } catch (e) { /* contrôle indisponible */ }
      const extra = { pieces, cast, gemCuts: cutsJson(cuts) };
      if (format === 'stl') send('onFile', { kind: 'stl', format, data: b64(solidToStl(u)), triangles: u.numTri(), volume: u.volume(), ...extra });
      else send('onFile', { kind: 'mesh', format, data: b64(solidToObj(u)), triangles: u.numTri(), volume: u.volume(), ...extra });
      free(u);
    }
    catch (e) { send('onError', 'export : ' + e); }
  },
  render(json) { if (pendingLoad) flushLoad(); const o = JSON.parse(json || '{}'), w = o.w || 1080, h = o.h || 1350; send('onFile', { kind: 'png', purpose: o.purpose || 'rendu', data: snapshot(w, h, fitCamera(w / h), o.ambiance || view.ambiance) }); },
  views() { if (pendingLoad) flushLoad(); try { send('onViews', orthoViews()); } catch (e) { send('onError', 'vues : ' + e); } },
  // Vidéo 360° (lot 5, d'après Drakon « Render & Animation ») : la bague tourne sur elle-même, une image par pas
  // d'angle, envoyée à l'app au fur et à mesure (l'app assemble le MP4). Cadrage du rendu, un peu plus large pour que
  // rien ne sorte de l'image en tournant.
  turntable(json) {
    if (pendingLoad) flushLoad();
    try {
      const o = JSON.parse(json || '{}'), w = o.w || 720, h = o.h || 720, n = o.frames || 120, amb = o.ambiance || view.ambiance;
      const base = fitCamera(w / h, 0.72), box = jewelBox(), c = box.getCenter(new THREE.Vector3());
      const rel = base.position.clone().sub(c), axis = base.up.clone().normalize();   // bague : autour de Y ; pendentif : autour de son fil (−Z)
      let i = 0;
      const step = () => {
        const a = i / n * 2 * Math.PI, cam = base.clone();
        cam.up.copy(axis); cam.position.copy(c).add(rel.clone().applyAxisAngle(axis, a)); cam.lookAt(c); cam.updateProjectionMatrix();
        send('onFile', { kind: 'frame', index: i, total: n, w, h, data: snapshot(w, h, cam, amb, true) });
        if (++i < n) setTimeout(step, 0);
      };
      step();
    } catch (e) { send('onError', 'vidéo : ' + e); }
  },
};
send('onReady', { version: 1 });
