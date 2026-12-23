// Vues professionnelles de l'Atelier (WebView, page assets/ring3d/gemlab.html).
// lab.show(json) : { mode: 'machine'|'light'|'aset'|'hand', planes: [[nx,ny,nz,d,poli]…],
//   rgb, ior, disp, side, angle, index, cutting, lap }. lab.tilt(x, y) : inclinaison du téléphone.
// Tout le calcul de la taille vient de l'app (FacetGeometry) ; ici on ne fait que montrer.
import { THREE, Gem } from './gem.js';
import { buildMachine } from './machine.js';
import { traceRay, rayMeshes, edges } from './optics.js';
import { makeScene, disposeObject } from './engine.js';

const bridge = window.AndroidRing || { onReady() {}, onError(m) { console.error(m); }, onView() {} };
let R, cur = null, W = 0, H = 0, st = null, yaw = 0.5, pitch = 0.35, auto = true, vx = 0, vy = 0, home = false, lastTap = 0, lastMove = 0, moved = 0, touch = null, tiltX = 0, tiltY = 0, scale = 1, fence = null, sharp = false, warm = true, step = 2, worst = 0, since = 0, fine = 0, sent = 0, drawn = 1, perPixel = 0, rest = 0, cost = 0, dirty = true, pinch = 0;
const views = {}, STEPS = [1, 0.7, 0.5, 0.35, 0.22];
// pierre en main : orientation libre, on la roule sous le doigt. Au repos, la table regarde l'œil.
const FACE = new THREE.Quaternion().setFromAxisAngle(new THREE.Vector3(1, 0, 0), Math.PI / 2), AX = new THREE.Vector3(1, 0, 0), AY = new THREE.Vector3(0, 1, 0), AZ = new THREE.Vector3(0, 0, 1);
const hold = FACE.clone(), tmpQ = new THREE.Quaternion();
const roll = (dx, dy) => { hold.premultiply(tmpQ.setFromAxisAngle(AY, dx)).premultiply(tmpQ.setFromAxisAngle(AX, dy)).normalize(); };
const bg = { machine: '#14251e', light: '#0a1210', aset: '#f4f2ea', hand: '#0b1512' };

function view(mode) {
  if (views[mode]) return views[mode];
  const v = { mode, scene: null, cam: new THREE.PerspectiveCamera(mode === 'machine' ? 33 : mode === 'aset' ? 6 : 26, 1, 0.1, 200), gem: null, zoom: 1 };
  if (mode === 'machine') {
    v.scene = makeScene(R); v.scene.environmentIntensity = 0.8;
    v.scene.traverse((o) => { if (o.isDirectionalLight && o.intensity > 1) { o.castShadow = true; o.shadow.mapSize.set(1024, 1024); Object.assign(o.shadow.camera, { left: -12, right: 12, top: 12, bottom: -12, far: 40 }); o.shadow.radius = 5; o.shadow.bias = -0.0006; } });
    v.machine = buildMachine(); v.scene.add(v.machine.group); v.gem = v.machine.gem;
  } else { v.scene = new THREE.Scene(); v.gem = new Gem(); v.scene.add(v.gem); v.extra = new THREE.Group(); v.scene.add(v.extra); if (mode !== 'light') v.gem.lightFromViewer(); }
  v.scene.background = new THREE.Color(bg[mode]);
  return (views[mode] = v);
}

function show(json) {
  const s = typeof json === 'string' ? JSON.parse(json) : json, v = view(s.mode), fresh = !cur || cur !== v;
  const key = JSON.stringify(s.planes); if (v.key !== key) { v.gem.setPlanes(s.planes); v.key = key; }
  v.gem.setLook({ rgb: s.rgb, ior: s.ior, disp: s.disp, depth: (s.mode === 'light' ? 0.6 : 0.8) * (s.depth || 1), zones: s.zones });
  v.gem.u.uFrost.value.set(1.15, 1.15, 1.15); v.gem.u.uLamp.value = s.lamp || 0; v.gem.u.uAmb.value = s.mode === 'hand' ? 0.16 : 0; v.gem.u.uAset.value = s.mode === 'aset' ? 1 : 0; v.gem.u.uAbsK.value = s.mode === 'aset' ? 0 : 1;
  if (s.mode === 'light') {
    v.gem.material.transparent = true; v.gem.u.uAlpha.value = 0.34; disposeObject(v.extra); v.extra.clear(); v.extra.add(edges(v.gem.faces));
    let ext = 0; for (const f of v.gem.faces) for (const p of f.points) ext = Math.max(ext, Math.abs(p.x));
    for (const x of [-0.6, -0.34, 0.34, 0.6]) { const q = traceRay(s.planes, [x * ext, 1.22 * ext, 0.0011], [0, -1, 0], s.ior); if (q) v.extra.add(rayMeshes(q, 0.0095 * ext)); }
  }
  let r = 0; for (const f of v.gem.faces) for (const p of f.points) r = Math.max(r, Math.hypot(p.x, p.z)); v.size = Math.max(0.2, r);
  if (s.mode === 'machine') v.machine.setLap(s.lap || 'cuivre');
  if (fresh) { perPixel = 0; warm = true; step = 2; worst = 0; yaw = s.mode === 'aset' ? 0 : s.mode === 'light' ? 0 : 0.5; pitch = s.mode === 'aset' ? 0 : 0.35; auto = s.mode === 'hand'; if (auto) { hold.copy(FACE); roll(0.25, -0.35); } vx = vy = 0; home = false; }
  if (s.mode === 'aset' && s.tilt != null) pitch = s.tilt * Math.PI / 180;
  st = s; cur = v; dirty = true; sharp = false;
}

function frame(t) {
  requestAnimationFrame(frame);
  const c = R.domElement, w = c.clientWidth || innerWidth, h = c.clientHeight || innerHeight; if (!cur || w < 2 || h < 2) return;
  const moving = auto || touch || home || Math.abs(vx) + Math.abs(vy) > 0.0006 || st.mode === 'machine' && st.cutting; if (moving) sharp = false;
  if (!moving && !dirty && sharp && w === W && h === H) return; // rien ne bouge : l'image reste, la batterie aussi
  // Jamais deux images en attente : tant que la carte graphique n'a pas rendu la précédente, on patiente,
  // puis on lui laisse souffler (un téléphone très lent resterait figé, « l'application ne répond pas »).
  const gl = R.getContext(), clock = performance.now();
  if (fence) {
    if (gl.getSyncParameter(fence, gl.SYNC_STATUS) !== gl.SIGNALED) return;
    gl.deleteSync(fence); fence = null; const ms = Math.max(4, clock - sent), one = ms / drawn; // la première image d'une vue compte aussi la préparation du moteur : on ne s'y fie pas
    if (warm) warm = false; else perPixel = perPixel && moving ? perPixel * 0.7 + one * 0.3 : one; rest = ms > 40 ? clock + Math.min(400, ms * 0.7) : 0; cost = ms;
  }
  if (clock < rest) return;
  // finesse par paliers, d'après le temps mesuré par pixel : 28 ms par image en mouvement, 450 ms au repos.
  // Changer de palier oblige le téléphone à réserver une nouvelle image : on descend vite si ça traîne, on ne
  // remonte qu'après deux secondes confortables, et jamais vers un palier qui a déjà traîné.
  const full = Math.min(devicePixelRatio || 1, 2.5), allowed = perPixel ? Math.sqrt((moving ? 28 : 450) / (perPixel * w * h)) / full : 0;
  if (moving && perPixel) {
    if (allowed < STEPS[step] * 0.8 && step < STEPS.length - 1) { worst = Math.max(worst, step + 1); while (step < STEPS.length - 1 && allowed < STEPS[step] * 0.9) step++; since = clock; }
    else if (step > worst && allowed > STEPS[step - 1] * 1.15) { if (clock - since > 2000) { step--; since = clock; } } else since = clock;
  }
  scale = moving || !perPixel ? STEPS[step] : Math.max(STEPS[step], STEPS.find((x) => x <= allowed) || 0);
  const want = full * scale;
  if (w !== W || h !== H || Math.abs(R.getPixelRatio() - want) > 0.01) { W = w; H = h; R.setPixelRatio(want); R.setSize(w, h, false); }
  const v = cur, cam = v.cam, asp = w / h; cam.aspect = asp; if (auto) { const turn = Math.min(0.08, (clock - (sent || clock)) * 0.00036); yaw += turn; tmpQ.setFromAxisAngle(AY, turn); hold.multiply(tmpQ); }
  if (home) { hold.slerp(FACE, 0.16); if (hold.angleTo(FACE) < 0.004) { hold.copy(FACE); home = false; } } else if (!touch && st.mode === 'hand') { roll(vx, vy); vx *= 0.94; vy *= 0.94; } else if (st.mode !== 'hand') vx = vy = 0;
  if (v.machine) {
    v.machine.pose({ angle: st.angle, index: st.index, side: st.side, cutting: st.cutting, lift: st.lift || 0, time: st.cutting ? t / 1000 : 0, scale: 1.2 });
    const d = 17 * Math.max(1, 0.78 / asp) / v.zoom, a = yaw - 0.72, e = 0.30 + pitch * 0.4, k = v.machine.contact; cam.position.set(k.x + 0.6 + d * Math.sin(a) * Math.cos(e), 2 + d * Math.sin(e), k.z + d * Math.cos(a) * Math.cos(e)); cam.lookAt(k.x + 0.6, 2.0, 0.6);
  } else {
    const d = (st.mode === 'aset' ? 20.5 : 4.75) * v.size * Math.max(1, 1 / asp) / v.zoom;
    if (st.mode === 'light') { v.gem.rotation.set(0, 0, 0); cam.position.set(d * 1.12 * Math.sin(yaw), 0.12 * d + pitch * 0.5, d * 1.12 * Math.cos(yaw)); cam.lookAt(0, 0.02 * v.size, 0); } else {
      // de face : la table regarde l'œil ; le doigt incline la pierre
      v.gem.rotation.order = 'XYZ'; if (st.mode === 'aset') { v.gem.rotation.set(Math.PI / 2 - pitch, 0, 0); v.gem.rotateY(yaw); } else { v.gem.quaternion.copy(hold).premultiply(tmpQ.setFromAxisAngle(AX, tiltY * 0.35)).premultiply(tmpQ.setFromAxisAngle(AY, -tiltX * 0.35)); }
      v.gem.u.uSpin.value = 0; cam.position.set(0, 0, d); cam.lookAt(0, 0, 0);
    }
  }
  cam.updateProjectionMatrix(); R.render(v.scene, cam); dirty = false;
  // au repos, on affine jusqu'à la pleine finesse (cinq images au plus), puis plus rien ne se calcule
  fine = moving ? 0 : fine + 1; sharp = !moving && perPixel > 0 && (want >= full * 0.98 || fine > 4);
  sent = performance.now(); drawn = w * h * R.getPixelRatio() ** 2; fence = gl.fenceSync(gl.SYNC_GPU_COMMANDS_COMPLETE, 0); gl.flush();
}

function start() {
  const c = document.getElementById('view');
  try { R = new THREE.WebGLRenderer({ canvas: c, antialias: true, powerPreference: 'high-performance' }); if (!R.capabilities.isWebGL2) throw new Error('webgl2'); } catch (e) { bridge.onError(String((e && e.message) || e)); return; }
  R.toneMapping = THREE.ACESFilmicToneMapping; R.toneMappingExposure = 0.95; R.outputColorSpace = THREE.SRGBColorSpace; R.shadowMap.enabled = true; R.shadowMap.type = THREE.PCFSoftShadowMap;
  c.addEventListener('webglcontextlost', (e) => { e.preventDefault(); bridge.onError('context'); });
  const at = (e) => ({ x: e.touches[0].clientX, y: e.touches[0].clientY });
  c.addEventListener('touchstart', (e) => { auto = false; home = false; touch = at(e); pinch = 0; vx = vy = 0; moved = 0; }, { passive: true });
  c.addEventListener('touchmove', (e) => {
    if (!cur) return;
    if (e.touches.length > 1) { const q = Math.hypot(e.touches[0].clientX - e.touches[1].clientX, e.touches[0].clientY - e.touches[1].clientY); if (pinch) cur.zoom = Math.min(4, Math.max(0.6, cur.zoom * q / pinch)); pinch = q; touch = at(e); return; }
    if (pinch) { pinch = 0; touch = at(e); return; }
    const p = at(e), dx = p.x - touch.x, dy = p.y - touch.y; touch = p; moved += Math.abs(dx) + Math.abs(dy);
    if (st.mode === 'hand') { vx = dx * 0.009; vy = dy * 0.009; roll(vx, vy); lastMove = performance.now(); return; }
    yaw += (cur.machine ? -1 : 1) * dx * 0.008; pitch = Math.min(st.mode === 'aset' ? 0.53 : 1.2, Math.max(st.mode === 'aset' ? -0.53 : -0.6, pitch + dy * 0.006)); if (st.mode === 'aset' && bridge.onView) bridge.onView(pitch * 180 / Math.PI);
  }, { passive: true });
  c.addEventListener('touchend', (e) => { if (!e.touches.length) {
    touch = null; if (performance.now() - lastMove > 70) vx = vy = 0; // doigt posé puis levé : la pierre reste où elle est
    // deux touchers rapides : de face, taille normale
    const now = performance.now(); if (moved < 8) { if (now - lastTap < 320) { vx = vy = 0; home = st.mode === 'hand'; if (cur) cur.zoom = 1; if (st.mode === 'aset') { pitch = 0; yaw = 0; if (bridge.onView) bridge.onView(0); } } lastTap = now; }
  } dirty = true; }, { passive: true });
  requestAnimationFrame(frame); bridge.onReady();
}
/** Image carrée de la pierre telle qu'on la voit, pour le partage. */
function snap(size) {
  if (!cur || cur.machine) return; const cam = cur.cam, d = cam.position.length(), keep = 4.75 * cur.size / cur.zoom;
  R.setPixelRatio(1); R.setSize(size, size, false); cam.aspect = 1; cam.position.multiplyScalar(keep / d); cam.updateProjectionMatrix(); R.render(cur.scene, cam);
  const url = R.domElement.toDataURL('image/png'); W = H = 0; dirty = true; sharp = false; bridge.onSheet(url);
}
window.lab = { show, snap, roll(x, y) { auto = false; roll(x, y); dirty = true; sharp = false; }, tilt(x, y) { if (Math.abs(x - tiltX) + Math.abs(y - tiltY) > 0.01) { tiltX = x; tiltY = y; if (st && st.mode === 'hand') dirty = true; } }, set(y, p, z) { auto = false; yaw = y; pitch = p; if (cur && z) cur.zoom = z; sharp = false; dirty = true; }, state: () => ({ mode: st && st.mode, scale, cost, waiting: !!fence, yaw, pitch }) };
start();
