// Vues professionnelles de l'Atelier (WebView, page assets/ring3d/gemlab.html).
// lab.show(json) : { mode: 'machine'|'light'|'aset'|'hand', planes: [[nx,ny,nz,d,poli]…],
//   rgb, ior, disp, side, angle, index, cutting, lap }. lab.tilt(x, y) : inclinaison du téléphone.
// Tout le calcul de la taille vient de l'app (FacetGeometry) ; ici on ne fait que montrer.
import { THREE, Gem } from './gem.js';
import { buildMachine } from './machine.js';
import { traceRay, rayMeshes, edges } from './optics.js';
import { makeScene, disposeObject } from './engine.js';

const bridge = window.AndroidRing || { onReady() {}, onError(m) { console.error(m); }, onView() {} };
let R, cur = null, W = 0, H = 0, st = null, yaw = 0.5, pitch = 0.35, auto = true, touch = null, tiltX = 0, tiltY = 0, scale = 1, slow = 0, fast = 0, still = 0, dirty = true, pinch = 0;
const views = {};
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
  v.gem.setLook({ rgb: s.rgb, ior: s.ior, disp: s.disp, depth: s.mode === 'light' ? 0.6 : 0.8 });
  v.gem.u.uFrost.value.set(1.15, 1.15, 1.15); v.gem.u.uAset.value = s.mode === 'aset' ? 1 : 0; v.gem.u.uAbsK.value = s.mode === 'aset' ? 0 : 1;
  if (s.mode === 'light') {
    v.gem.material.transparent = true; v.gem.u.uAlpha.value = 0.34; disposeObject(v.extra); v.extra.clear(); v.extra.add(edges(v.gem.faces));
    let ext = 0; for (const f of v.gem.faces) for (const p of f.points) ext = Math.max(ext, Math.abs(p.x));
    for (const x of [-0.6, -0.34, 0.34, 0.6]) { const q = traceRay(s.planes, [x * ext, 1.22 * ext, 0.0011], [0, -1, 0], s.ior); if (q) v.extra.add(rayMeshes(q, 0.0095 * ext)); }
  }
  let r = 0; for (const f of v.gem.faces) for (const p of f.points) r = Math.max(r, Math.hypot(p.x, p.z)); v.size = Math.max(0.2, r);
  if (s.mode === 'machine') v.machine.setLap(s.lap || 'cuivre');
  if (fresh) { yaw = s.mode === 'aset' ? 0 : s.mode === 'light' ? 0 : 0.5; pitch = s.mode === 'aset' ? 0 : 0.35; auto = s.mode === 'hand'; }
  if (s.mode === 'aset' && s.tilt != null) pitch = s.tilt * Math.PI / 180;
  st = s; cur = v; dirty = true; still = 0;
}

function frame(t) {
  requestAnimationFrame(frame);
  const c = R.domElement, w = c.clientWidth || innerWidth, h = c.clientHeight || innerHeight; if (!cur || w < 2 || h < 2) return;
  const moving = auto || touch || st.mode === 'machine' && st.cutting; if (moving) still = 0; else still++;
  if (!moving && !dirty && still > 2 && w === W && h === H) return; // rien ne bouge : l'image reste, la batterie aussi
  // résolution adaptée au téléphone : baissée si l'image traîne, pleine dès que tout est au repos
  const now = performance.now(), dt = now - (frame.last || now); frame.last = now;
  if (moving && dt < 400) { if (dt > 42) slow++; else if (dt < 20) fast++; if (slow > 5) { scale = Math.max(0.4, scale * 0.8); slow = fast = 0; } if (fast > 90) { scale = Math.min(1, scale * 1.15); slow = fast = 0; } }
  const pr = Math.min(devicePixelRatio || 1, 2.5) * (moving ? scale : 1); if (w !== W || h !== H || Math.abs(R.getPixelRatio() - pr) > 0.02) { W = w; H = h; R.setPixelRatio(pr); R.setSize(w, h, false); }
  const v = cur, cam = v.cam, asp = w / h; cam.aspect = asp; if (auto) yaw += 0.006;
  if (v.machine) {
    v.machine.pose({ angle: st.angle, index: st.index, side: st.side, cutting: st.cutting, lift: st.lift || 0, time: st.cutting ? t / 1000 : 0, scale: 1.2 });
    const d = 17 * Math.max(1, 0.78 / asp) / v.zoom, a = yaw - 0.72, e = 0.30 + pitch * 0.4, k = v.machine.contact; cam.position.set(k.x + 0.6 + d * Math.sin(a) * Math.cos(e), 2 + d * Math.sin(e), k.z + d * Math.cos(a) * Math.cos(e)); cam.lookAt(k.x + 0.6, 2.0, 0.6);
  } else {
    const d = (st.mode === 'aset' ? 20.5 : 4.75) * v.size * Math.max(1, 1 / asp) / v.zoom;
    if (st.mode === 'light') { v.gem.rotation.set(0, 0, 0); cam.position.set(d * 1.12 * Math.sin(yaw), 0.12 * d + pitch * 0.5, d * 1.12 * Math.cos(yaw)); cam.lookAt(0, 0.02 * v.size, 0); } else {
      // de face : la table regarde l'œil ; le doigt incline la pierre
      v.gem.rotation.order = 'XYZ'; if (st.mode === 'aset') { v.gem.rotation.set(Math.PI / 2 - pitch, 0, 0); v.gem.rotateY(yaw); } else { v.gem.rotation.set(1.18 - pitch * 0.4 + tiltY * 0.35, 0, -tiltX * 0.35); v.gem.rotateY(yaw); }
      v.gem.u.uSpin.value = 0; cam.position.set(0, 0, d); cam.lookAt(0, 0, 0);
    }
  }
  cam.updateProjectionMatrix(); R.render(v.scene, cam); dirty = false;
}

function start() {
  const c = document.getElementById('view');
  try { R = new THREE.WebGLRenderer({ canvas: c, antialias: true, powerPreference: 'high-performance' }); if (!R.capabilities.isWebGL2) throw new Error('webgl2'); } catch (e) { bridge.onError(String((e && e.message) || e)); return; }
  R.toneMapping = THREE.ACESFilmicToneMapping; R.toneMappingExposure = 0.95; R.outputColorSpace = THREE.SRGBColorSpace; R.shadowMap.enabled = true; R.shadowMap.type = THREE.PCFSoftShadowMap;
  c.addEventListener('webglcontextlost', (e) => { e.preventDefault(); bridge.onError('context'); });
  const at = (e) => ({ x: e.touches[0].clientX, y: e.touches[0].clientY });
  c.addEventListener('touchstart', (e) => { auto = false; touch = at(e); pinch = 0; }, { passive: true });
  c.addEventListener('touchmove', (e) => {
    if (!cur) return;
    if (e.touches.length > 1) { const q = Math.hypot(e.touches[0].clientX - e.touches[1].clientX, e.touches[0].clientY - e.touches[1].clientY); if (pinch) cur.zoom = Math.min(4, Math.max(0.6, cur.zoom * q / pinch)); pinch = q; touch = at(e); return; }
    if (pinch) { pinch = 0; touch = at(e); return; }
    const p = at(e), dx = p.x - touch.x, dy = p.y - touch.y; touch = p; yaw += (cur.machine ? -1 : 1) * dx * 0.008; pitch = Math.min(st.mode === 'aset' ? 0.53 : 1.2, Math.max(st.mode === 'aset' ? -0.53 : -0.6, pitch + dy * 0.006)); if (st.mode === 'aset' && bridge.onView) bridge.onView(pitch * 180 / Math.PI);
  }, { passive: true });
  c.addEventListener('touchend', (e) => { if (!e.touches.length) touch = null; dirty = true; }, { passive: true });
  requestAnimationFrame(frame); bridge.onReady();
}
window.lab = { show, tilt(x, y) { if (Math.abs(x - tiltX) + Math.abs(y - tiltY) > 0.01) { tiltX = x; tiltY = y; if (st && st.mode === 'hand') dirty = true; } }, set(y, p, z) { auto = false; yaw = y; pitch = p; if (cur && z) cur.zoom = z; still = 0; dirty = true; }, state: () => ({ mode: st && st.mode, scale, yaw, pitch }) };
start();
