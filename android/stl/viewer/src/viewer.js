// Visionneuse STL de Gems of Rod : affiche un fichier STL (binaire ou texte),
// le fait tourner au doigt, donne ses dimensions, son volume, son poids estimé
// dans chaque métal, et mesure la distance entre deux points touchés.
// Aucun accès réseau : le fichier arrive de l'app Android (window.stl.openUrl)
// ou, dans un navigateur, d'un sélecteur de fichier.
import * as THREE from 'three';
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js';
import { STLLoader } from 'three/examples/jsm/loaders/STLLoader.js';
import { OBJLoader } from 'three/examples/jsm/loaders/OBJLoader.js';
import { ThreeMFLoader } from 'three/examples/jsm/loaders/3MFLoader.js';
import { mergeGeometries } from 'three/examples/jsm/utils/BufferGeometryUtils.js';
import { RoomEnvironment } from 'three/examples/jsm/environments/RoomEnvironment.js';
import { toCreasedNormals } from 'three/examples/jsm/utils/BufferGeometryUtils.js';
import { measure, MATERIALS, UNITS, grams } from './measure.js';

const $ = (id) => document.getElementById(id);
const fmt = (v, d = 2) => v.toLocaleString('fr-FR', { minimumFractionDigits: d, maximumFractionDigits: d });
const store = (k, v) => { try { if (v === undefined) return localStorage.getItem(k); localStorage.setItem(k, v); } catch (e) { return null; } };

const canvas = $('scene');
const renderer = new THREE.WebGLRenderer({ canvas, antialias: true, alpha: true, preserveDrawingBuffer: true });
renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
renderer.toneMapping = THREE.ACESFilmicToneMapping;
renderer.toneMappingExposure = 1.05;
const scene = new THREE.Scene();
scene.environment = new THREE.PMREMGenerator(renderer).fromScene(new RoomEnvironment(), 0.04).texture;
const key = new THREE.DirectionalLight(0xffffff, 1.2); key.position.set(3, 5, 4); scene.add(key);
const camera = new THREE.PerspectiveCamera(35, 1, 0.01, 10000);
camera.position.set(0, 0, 10);
const controls = new OrbitControls(camera, canvas);
controls.enableDamping = true; controls.dampingFactor = 0.12;
controls.screenSpacePanning = true;

let mesh = null, wire = null, info = null, fileName = '', radius = 1;
let dirty = true;
const state = {
  material: store('stl.material') || 'jaune',
  unit: store('stl.unit') || 'mm',
  wire: false,
};

const material = new THREE.MeshStandardMaterial({ metalness: 1, roughness: 0.18, side: THREE.DoubleSide });
function applyMaterial() {
  const m = MATERIALS.find((x) => x.id === state.material) || MATERIALS[0];
  material.color.setHex(m.color);
  material.metalness = m.matte ? 0 : 1;
  material.roughness = m.matte ? 0.55 : 0.18;
  material.needsUpdate = true; dirty = true;
}

function resize() {
  const w = canvas.clientWidth, h = canvas.clientHeight;
  if (!w || !h) return;
  renderer.setSize(w, h, false);
  camera.aspect = w / h; camera.updateProjectionMatrix(); dirty = true;
}
new ResizeObserver(resize).observe(canvas);

(function loop() {
  requestAnimationFrame(loop);
  if (controls.update() || dirty) { renderer.render(scene, camera); dirty = false; }
})();
controls.addEventListener('change', () => { dirty = true; });

// ——— Chargement ———
function toast(msg, ms = 3200) {
  const t = $('toast'); t.textContent = msg; t.classList.add('on');
  clearTimeout(toast.t); toast.t = setTimeout(() => t.classList.remove('on'), ms);
}
function busy(on) { $('busy').classList.toggle('on', on); }

// Format reconnu au contenu (un fichier reçu par Gmail n'a pas toujours la bonne extension).
function formatOf(buffer, name) {
  const b = new Uint8Array(buffer, 0, Math.min(buffer.byteLength, 512));
  if (b[0] === 0x50 && b[1] === 0x4b) return '3mf';                          // archive ZIP
  const ext = (name || '').toLowerCase().split('.').pop();
  if (ext === 'obj') return 'obj';
  if (ext === 'stl') return 'stl';
  const head = new TextDecoder().decode(b);
  if (/^\s*solid/.test(head)) return 'stl';
  if (/^(#.*\n|\s)*(v|o|g|mtllib)\s/m.test(head) && !/[\x00-\x08]/.test(head)) return 'obj';
  return 'stl';
}
// Tous les objets du fichier en un seul maillage de triangles (positions seules, repère du monde).
function flatten(group) {
  group.updateMatrixWorld(true);
  const parts = [];
  group.traverse((o) => {
    if (!o.isMesh || !o.geometry.getAttribute('position')) return;
    let g = o.geometry.index ? o.geometry.toNonIndexed() : o.geometry.clone();
    g = new THREE.BufferGeometry().setAttribute('position', g.getAttribute('position'));
    g.applyMatrix4(o.matrixWorld); parts.push(g);
  });
  return parts.length ? mergeGeometries(parts) : null;
}
function parse(buffer, name) {
  const fmt = formatOf(buffer, name);
  if (fmt === 'obj') return { geo: flatten(new OBJLoader().parse(new TextDecoder().decode(buffer))), zUp: false, fmt };
  if (fmt === '3mf') return { geo: flatten(new ThreeMFLoader().parse(buffer)), zUp: false, fmt };
  return { geo: new STLLoader().parse(buffer), zUp: true, fmt };
}

function show(buffer, name) {
  let geo, zUp = true, fmt = 'stl';
  try { ({ geo, zUp, fmt } = parse(buffer, name)); } catch (e) { geo = null; }
  const pos = geo && geo.getAttribute('position');
  if (!pos || pos.count < 3) { busy(false); toast('Ce fichier ne contient pas de modèle 3D lisible (STL, OBJ ou 3MF).'); return; }
  clearMeasure();
  if (mesh) { scene.remove(mesh); mesh.geometry.dispose(); }
  if (wire) { scene.remove(wire); wire.geometry.dispose(); wire = null; }
  info = measure(pos.array);
  fileName = name || `modèle.${fmt}`;
  // Le STL est en Z vers le haut, three.js en Y : on redresse le modèle. L'OBJ est déjà
  // en Y vers le haut ; le 3MF est redressé par son lecteur.
  if (zUp) geo.rotateX(-Math.PI / 2);
  geo.computeBoundingBox();
  const c = geo.boundingBox.getCenter(new THREE.Vector3());
  geo.translate(-c.x, -c.y, -c.z);
  geo.computeBoundingSphere();
  radius = geo.boundingSphere.radius || 1;
  // Normales lissées sous 35°, arêtes vives au-delà (plus net que les facettes brutes).
  let shown = geo;
  if (pos.count <= 3e6) { try { shown = toCreasedNormals(geo, THREE.MathUtils.degToRad(35)); } catch (e) { shown = geo; } }
  mesh = new THREE.Mesh(shown, material);
  scene.add(mesh);
  if (state.wire) addWire();
  view('iso');
  $('empty').classList.add('off');
  document.body.classList.add('loaded');
  $('name').textContent = fileName; $('panelName').textContent = fileName;
  renderInfo();
  busy(false);
}

function openBuffer(buffer, name) { busy(true); setTimeout(() => show(buffer, name), 30); }
async function openUrl(url, name) {
  busy(true);
  try {
    const r = await fetch(url);
    if (!r.ok) throw new Error(r.status);
    show(await r.arrayBuffer(), name);
  } catch (e) { busy(false); toast("Impossible de lire ce fichier."); }
}
/** Bouton retour d'Android : vrai si la page a refermé quelque chose (panneau, mesure). */
function back() {
  if (document.body.classList.contains('panel')) { document.body.classList.remove('panel'); return true; }
  if (measuring) { $('measure').click(); return true; }
  return false;
}
window.stl = { openUrl, openBuffer, back };

function pick() {
  if (window.Android && window.Android.pickFile) { window.Android.pickFile(); return; }
  $('file').click();
}
$('file').addEventListener('change', (e) => {
  const f = e.target.files[0]; if (!f) return;
  f.arrayBuffer().then((b) => openBuffer(b, f.name)); e.target.value = '';
});
$('open').onclick = pick; $('open2').onclick = pick;

// ——— Vues ———
function view(name) {
  // Le modèle doit tenir dans la plus étroite des deux ouvertures (portrait : la largeur),
  // avec de la marge pour l'en-tête et la barre d'outils.
  const vHalf = THREE.MathUtils.degToRad(camera.fov / 2);
  const hHalf = Math.atan(Math.tan(vHalf) * camera.aspect);
  const d = radius / Math.sin(Math.min(vHalf, hHalf)) * 1.25;
  const dir = { iso: [1, 0.75, 1.2], face: [0, 0, 1], dessus: [0, 1, 0.0001], cote: [1, 0, 0] }[name];
  const v = new THREE.Vector3(...dir).normalize().multiplyScalar(d);
  controls.target.set(0, 0, 0); camera.position.copy(v);
  camera.near = d / 100; camera.far = d * 100; camera.updateProjectionMatrix();
  controls.update(); dirty = true;
  document.querySelectorAll('[data-view]').forEach((b) => b.classList.toggle('sel', b.dataset.view === name));
}
document.querySelectorAll('[data-view]').forEach((b) => { b.onclick = () => mesh && view(b.dataset.view); });

function addWire() {
  wire = new THREE.LineSegments(new THREE.WireframeGeometry(mesh.geometry), new THREE.LineBasicMaterial({ color: 0x1b1b1f, transparent: true, opacity: 0.35 }));
  scene.add(wire);
}
$('wire').onclick = () => {
  state.wire = !state.wire; $('wire').classList.toggle('sel', state.wire);
  if (!mesh) return;
  if (state.wire) addWire(); else if (wire) { scene.remove(wire); wire.geometry.dispose(); wire = null; }
  dirty = true;
};

// ——— Informations ———
function renderInfo() {
  if (!info) return;
  const k = UNITS[state.unit];
  const s = info.size.map((x) => x * k);
  const vol = info.volume * k * k * k;
  $('dims').textContent = `${fmt(s[0])} × ${fmt(s[1])} × ${fmt(s[2])} mm`;
  $('vol').textContent = vol >= 1000 ? `${fmt(vol / 1000, 3)} cm³` : `${fmt(vol)} mm³`;
  $('area').textContent = `${fmt(info.area * k * k, 1)} mm²`;
  $('tris').textContent = info.triangles.toLocaleString('fr-FR');
  const m = MATERIALS.find((x) => x.id === state.material) || MATERIALS[0];
  $('weight').textContent = `${fmt(grams(vol, m.density))} g`;
  $('weightTop').textContent = `${fmt(grams(vol, m.density))} g · ${m.label.replace(/ 18 ct| 950| 925/, '')}`;
  $('weightLabel').textContent = `Poids estimé · ${m.label}`;
  $('all').innerHTML = MATERIALS.map((x) => `<tr class="${x.id === m.id ? 'sel' : ''}" data-m="${x.id}"><td>${x.label}</td><td>${fmt(grams(vol, x.density))} g</td></tr>`).join('');
  $('all').querySelectorAll('tr').forEach((tr) => { tr.onclick = () => setMaterial(tr.dataset.m); });
  const w = $('tight');
  if (info.watertight) { w.textContent = 'Oui — volume fiable'; w.className = 'ok'; }
  else {
    const why = [];
    if (info.openEdges) why.push(`${info.openEdges.toLocaleString('fr-FR')} arêtes ouvertes`);
    if (info.nonManifoldEdges) why.push(`${info.nonManifoldEdges.toLocaleString('fr-FR')} arêtes partagées par plus de 2 faces`);
    w.textContent = `Non (${why.join(', ')}) — volume et poids approximatifs`; w.className = 'warn';
  }
  // Un modèle de quelques dixièmes de mm est probablement en cm ou en pouces.
  const big = Math.max(...s);
  $('unitHint').textContent = big < 2 ? 'Le modèle semble minuscule : le fichier est peut-être en cm ou en pouces.' : big > 400 ? 'Le modèle semble très grand : vérifiez l’unité du fichier.' : '';
}
function setMaterial(id) {
  state.material = id; store('stl.material', id);
  $('metal').value = id; applyMaterial(); renderInfo();
}
$('metal').innerHTML = MATERIALS.map((m) => `<option value="${m.id}">${m.label}</option>`).join('');
$('metal').value = state.material;
$('metal').onchange = (e) => setMaterial(e.target.value);
$('unit').value = state.unit;
$('unit').onchange = (e) => { state.unit = e.target.value; store('stl.unit', state.unit); renderInfo(); clearMeasure(); };
$('infoBtn').onclick = () => document.body.classList.toggle('panel');
$('closePanel').onclick = () => document.body.classList.remove('panel');
applyMaterial();

// ——— Mesurer entre deux points ———
let measuring = false; const marks = []; let line = null;
const ray = new THREE.Raycaster(); const ndc = new THREE.Vector2();
function clearMeasure() {
  marks.forEach((m) => scene.remove(m)); marks.length = 0;
  if (line) { scene.remove(line); line = null; }
  $('dist').textContent = measuring ? 'Touchez un premier point du modèle' : ''; dirty = true;
}
$('measure').onclick = () => {
  measuring = !measuring; $('measure').classList.toggle('sel', measuring);
  document.body.classList.toggle('measuring', measuring); clearMeasure();
};
let down = null;
canvas.addEventListener('pointerdown', (e) => { down = { x: e.clientX, y: e.clientY, t: Date.now() }; });
canvas.addEventListener('pointerup', (e) => {
  if (!measuring || !mesh || !down) return;
  if (Math.hypot(e.clientX - down.x, e.clientY - down.y) > 8 || Date.now() - down.t > 500) return;
  const r = canvas.getBoundingClientRect();
  ndc.set((e.clientX - r.left) / r.width * 2 - 1, -(e.clientY - r.top) / r.height * 2 + 1);
  ray.setFromCamera(ndc, camera);
  const hit = ray.intersectObject(mesh, false)[0];
  if (!hit) return;
  if (marks.length === 2) clearMeasure();
  const dot = new THREE.Mesh(new THREE.SphereGeometry(radius * 0.018, 16, 12), new THREE.MeshBasicMaterial({ color: 0x2f7dd8, depthTest: false }));
  dot.renderOrder = 2; dot.position.copy(hit.point); scene.add(dot); marks.push(dot);
  if (marks.length === 2) {
    const a = marks[0].position, b = marks[1].position;
    line = new THREE.Line(new THREE.BufferGeometry().setFromPoints([a, b]), new THREE.LineBasicMaterial({ color: 0x2f7dd8, depthTest: false }));
    line.renderOrder = 2; scene.add(line);
    const d = a.distanceTo(b) * UNITS[state.unit];
    $('dist').textContent = `Distance : ${fmt(d)} mm`;
  } else $('dist').textContent = 'Touchez un second point';
  dirty = true;
});

// ——— Capture ———
$('shot').onclick = () => {
  if (!mesh) return;
  scene.background = new THREE.Color(0x15171b);
  renderer.render(scene, camera);
  scene.background = null; dirty = true;
  const data = canvas.toDataURL('image/png');
  const name = fileName.replace(/\.(stl|obj|3mf)$/i, '') + '.png';
  if (window.Android && window.Android.shareImage) window.Android.shareImage(data.split(',')[1], name);
  else { const a = document.createElement('a'); a.href = data; a.download = name; a.click(); }
};
