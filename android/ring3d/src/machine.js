// Machine à facetter : disque qui tourne, mât, bras à rapporteur, roue d'index, goutte à goutte.
import { THREE, Gem } from './gem.js';
import { RoundedBoxGeometry } from 'three/addons/geometries/RoundedBoxGeometry.js';
const rad = Math.PI / 180;
const canvasTex = (w, h, draw, srgb = true) => { const c = document.createElement('canvas'); c.width = w; c.height = h; draw(c.getContext('2d')); const t = new THREE.CanvasTexture(c); if (srgb) t.colorSpace = THREE.SRGBColorSpace; t.anisotropy = 8; return t; };

export const LAPS = { diamant: { color: '#b9bcc0', rough: 0.42 }, cuivre: { color: '#c9784a', rough: 0.26 }, etain: { color: '#c8cbd0', rough: 0.16 } };

export function buildMachine() {
  const g = new THREE.Group(), std = (color, metalness, roughness, o = {}) => new THREE.MeshPhysicalMaterial({ color, metalness, roughness, ...o });
  const steel = std(0xcfd3d6, 1, 0.24), dark = std(0x2b3130, 1, 0.42), brass = std(0xd9aa4f, 1, 0.22), enamel = std(0x0f3a2b, 0.15, 0.28, { clearcoat: 1, clearcoatRoughness: 0.12 }), wood = std(0x4a2716, 0, 0.42, { clearcoat: 0.6, clearcoatRoughness: 0.25 });
  const add = (geo, mat, x = 0, y = 0, z = 0, parent = g) => { const m = new THREE.Mesh(geo, mat); m.position.set(x, y, z); m.castShadow = m.receiveShadow = true; parent.add(m); return m; };
  const cyl = (r1, r2, h, s = 64) => new THREE.CylinderGeometry(r1, r2, h, s);
  add(new RoundedBoxGeometry(19, 1.7, 12.4, 6, 0.5), enamel, 3.0, -2.25, -0.4);
  add(new RoundedBoxGeometry(19.7, 0.6, 13.1, 5, 0.25), wood, 3.0, -3.25, -0.4);
  add(new RoundedBoxGeometry(19.04, 0.09, 12.44, 3, 0.04), brass, 3.0, -1.72, -0.4);
  // bac et disque
  const bowl = [[4.9, -1.4], [5.25, -1.35], [5.35, 0.1], [5.3, 0.32], [5.1, 0.32], [5.05, 0.05], [4.95, -1.0], [0.5, -1.15]].map(([x, y]) => new THREE.Vector2(x, y));
  add(new THREE.LatheGeometry(bowl, 128), std(0x17201d, 0.6, 0.36, { side: THREE.DoubleSide }));
  const rim = add(new THREE.TorusGeometry(5.2, 0.085, 16, 160), brass, 0, 0.33, 0); rim.rotation.x = Math.PI / 2;
  const lap = new THREE.Group(); g.add(lap);
  const face = canvasTex(1024, 1024, (c) => {
    c.fillStyle = '#fff'; c.fillRect(0, 0, 1024, 1024); c.translate(512, 512);
    for (let i = 0; i < 260; i++) { c.strokeStyle = `rgba(0,0,0,${0.02 + 0.045 * Math.random()})`; c.lineWidth = 0.6 + Math.random() * 1.6; c.beginPath(); c.arc(0, 0, 60 + Math.random() * 450, 0, 7); c.stroke(); }
    for (let i = 0; i < 70; i++) { const a = Math.random() * 7, r = 90 + Math.random() * 400; c.strokeStyle = `rgba(0,0,0,${0.03 + 0.06 * Math.random()})`; c.lineWidth = 1 + Math.random() * 2; c.beginPath(); c.arc(0, 0, r, a, a + 0.15 + Math.random() * 0.5); c.stroke(); }
    c.fillStyle = 'rgba(0,0,0,.30)'; for (const a of [0.4, 2.6, 4.6]) { c.save(); c.rotate(a); c.font = '600 30px serif'; c.textAlign = 'center'; c.fillText('GEMS OF ROD', 0, -150); c.restore(); }
  });
  const lapMat = std(0xc9784a, 1, 0.26, { map: face, roughnessMap: face, clearcoat: 0.5, clearcoatRoughness: 0.08 });
  add(cyl(4.55, 4.55, 0.26, 160), [std(0x9aa0a4, 1, 0.3), lapMat, steel], 0, -0.13, 0, lap);
  add(cyl(0.62, 0.7, 0.34), brass, 0, 0.17, 0, lap); add(cyl(0.3, 0.3, 0.3, 6), steel, 0, 0.45, 0, lap);
  // eau
  const drip = new THREE.Group(); g.add(drip);
  const tube = new THREE.CatmullRomCurve3([[-6.1, -1.6, -3.4], [-6.0, 2.2, -3.3], [-5.2, 3.7, -2.7], [-3.3, 3.75, -1.6], [-2.35, 3.2, -1.05], [-2.3, 2.75, -1.0]].map((p) => new THREE.Vector3(...p)));
  add(new THREE.TubeGeometry(tube, 80, 0.10, 14), brass, 0, 0, 0, drip); add(cyl(0.17, 0.10, 0.5), brass, -2.3, 2.6, -1.0, drip);
  const water = new THREE.MeshPhysicalMaterial({ color: 0xffffff, roughness: 0.02, metalness: 0, transmission: 0, transparent: true, opacity: 0.42, clearcoat: 1 });
  const drops = [0, 1, 2].map(() => add(new THREE.SphereGeometry(0.095, 20, 14), water, 0, 0, 0, drip));
  // glissière, mât, chariot
  const carriage = new THREE.Group(); g.add(carriage);
  add(new RoundedBoxGeometry(5.6, 0.35, 1.5, 4, 0.12), dark, 8.2, -1.5, 0.2);
  add(new RoundedBoxGeometry(1.7, 0.55, 1.7, 4, 0.14), steel, 2.7, -1.1, -0.95, carriage);
  add(cyl(0.27, 0.27, 9.2), steel, 2.7, 3.4, -0.95, carriage); add(new THREE.SphereGeometry(0.34, 32, 20), brass, 2.7, 8.05, -0.95, carriage);
  const head = new THREE.Group(); carriage.add(head);
  add(new RoundedBoxGeometry(1.0, 1.5, 0.9, 4, 0.14), enamel, 2.7, 0, -0.95, head); add(new RoundedBoxGeometry(2.9, 0.55, 0.4, 4, 0.12), dark, 1.35, 0, -0.8, head);
  const knob = add(cyl(0.42, 0.42, 0.36, 40), brass, 3.45, 0, -0.95, head); knob.rotation.z = Math.PI / 2;
  // rapporteur
  const dial = canvasTex(1024, 1024, (c) => {
    c.clearRect(0, 0, 1024, 1024); c.translate(512, 512); const gr = c.createRadialGradient(-150, -200, 40, 0, 0, 512); gr.addColorStop(0, '#fff3cf'); gr.addColorStop(0.55, '#e2bd6c'); gr.addColorStop(1, '#a87a2c');
    c.fillStyle = gr; c.beginPath(); c.arc(0, 0, 506, 0, 7); c.fill(); c.strokeStyle = '#2a1c08'; c.fillStyle = '#2a1c08'; c.textAlign = 'center'; c.textBaseline = 'middle';
    for (let a = 0; a <= 90; a++) { const t = (90 - a) * rad + Math.PI / 2, L = a % 10 === 0 ? 70 : a % 5 === 0 ? 50 : 30; c.lineWidth = a % 10 === 0 ? 7 : 3; const x = Math.cos(t), y = Math.sin(t); c.beginPath(); c.moveTo(x * 490, y * 490); c.lineTo(x * (490 - L), y * (490 - L)); c.stroke(); if (a % 10 === 0) { c.save(); c.translate(x * 368, y * 368); c.font = '700 66px sans-serif'; c.fillText(String(a), 0, 0); c.restore(); } }
    c.lineWidth = 5; c.beginPath(); c.arc(0, 0, 300, 0, 7); c.stroke();
  });
  const disc = add(new THREE.CircleGeometry(1.75, 96), new THREE.MeshPhysicalMaterial({ map: dial, metalness: 0.55, roughness: 0.3, side: THREE.DoubleSide }), 0, 0, -0.44, head); disc.receiveShadow = false;
  const dr = add(new THREE.TorusGeometry(1.75, 0.06, 12, 96), brass, 0, 0, -0.44, head);
  // bras : axe local -y vers la pierre
  const arm = new THREE.Group(); head.add(arm);
  add(cyl(0.30, 0.30, 4.6), steel, 0, -0.6, 0.1, arm); add(cyl(0.46, 0.46, 0.9), brass, 0, 0.1, 0.1, arm); add(cyl(0.40, 0.34, 0.5), dark, 0, -2.75, 0.1, arm);
  const needle = add(new THREE.ConeGeometry(0.07, 1.5, 12), std(0x8a1733, 0.2, 0.3), 0, -0.85, -0.36, arm); needle.rotation.z = Math.PI;
  const gear = new THREE.Group(); gear.position.set(0, 1.95, 0.1); arm.add(gear);
  const sh = new THREE.Shape(); for (let i = 0; i < 96; i++) for (const [q, r] of [[0, 1.0], [0.25, 1.09], [0.5, 1.09], [0.75, 1.0]]) { const a = (i + q) / 96 * 2 * Math.PI; i + q === 0 ? sh.moveTo(r * Math.cos(a), r * Math.sin(a)) : sh.lineTo(r * Math.cos(a), r * Math.sin(a)); }
  const gm = add(new THREE.ExtrudeGeometry(sh, { depth: 0.2, bevelEnabled: true, bevelSize: 0.015, bevelThickness: 0.02 }), brass, 0, 0, 0, gear); gm.rotation.x = Math.PI / 2;
  for (let k = 0; k < 6; k++) { const a = k * Math.PI / 3; add(cyl(0.16, 0.16, 0.26, 24), dark, 0.62 * Math.cos(a), -0.1, 0.62 * Math.sin(a), gear); }
  add(cyl(0.34, 0.4, 0.75, 40), dark, 0, 0.35, 0, gear);
  // porte-pierre
  const dop = new THREE.Group(); arm.add(dop); add(cyl(0.2, 0.2, 0.8, 32), steel, 0, -3.15, 0.1, dop); const cone = add(cyl(0.2, 0.52, 0.55, 48), brass, 0, -3.7, 0.1, dop); const wax = add(cyl(0.53, 0.6, 0.12, 48), std(0x5b1420, 0, 0.35), 0, -4.0, 0.1, dop);
  const holder = new THREE.Group(); holder.position.set(0, -4.05, 0.1); dop.add(holder);
  const gem = new Gem(); holder.add(gem);
  // brume de coupe
  const N = 260, mp = new Float32Array(N * 3), seeds = Array.from({ length: N }, () => [Math.random(), Math.random(), Math.random(), Math.random()]);
  const mist = new THREE.Points(new THREE.BufferGeometry().setAttribute('position', new THREE.BufferAttribute(mp, 3)), new THREE.PointsMaterial({ size: 0.13, transparent: true, opacity: 0.8, color: 0xf4f7f5, depthWrite: false, map: canvasTex(32, 32, (c) => { const r = c.createRadialGradient(16, 16, 0, 16, 16, 16); r.addColorStop(0, '#fff'); r.addColorStop(1, 'rgba(255,255,255,0)'); c.fillStyle = r; c.fillRect(0, 0, 32, 32); }) }));
  mist.frustumCulled = false; g.add(mist);
  const pool = add(new THREE.CircleGeometry(0.9, 48), new THREE.MeshPhysicalMaterial({ color: 0xe6efe9, transparent: true, opacity: 0.22, roughness: 0.03, clearcoat: 1, depthWrite: false }), 0, 0.012, 0); pool.rotation.x = -Math.PI / 2; pool.scale.set(1.5, 0.75, 1);

  const contact = new THREE.Vector3(2.2, 0, 2.0);
  /**
   * st : angle (°), index (0..96), side 'P' | 'C' | 'G', lift (distance au disque), cutting, time (s), scale.
   * La facette travaillée est toujours parallèle au disque : c'est tout le principe de la machine.
   */
  function pose(st) {
    const s = st.scale ?? 0.92, a = (st.side === 'G' ? 90 : st.angle) * rad;
    gem.scale.setScalar(s); lap.rotation.y = -(st.time ?? 0) * 9;
    // pavillon : la pierre pointe vers le disque ; couronne : elle est retournée sur le porte-pierre
    gem.rotation.set(st.side === 'C' ? Math.PI : 0, 0, 0);
    const c = st.side === 'C'; wax.visible = true; gem.position.y = c ? -0.62 * s : -0.16 * s;
    arm.rotation.set(0, 0, 0); arm.rotation.z = -a; // l'axe -y du bras penche vers la gauche
    const idx = (st.index ?? 0) / 96 * 2 * Math.PI; dop.rotation.y = c ? -(Math.PI + idx) : idx + Math.PI; gear.rotation.y = dop.rotation.y;
    // point le plus bas de la pierre dans le repère du bras → hauteur du chariot
    carriage.position.set(0, 0, 0); head.position.set(0, 0, 0); g.updateMatrixWorld(true);
    let low = 1e9; const v = new THREE.Vector3(), lowP = new THREE.Vector3(), cen = new THREE.Vector3(); let n = 0; const G = g.matrixWorld.clone().invert(), M = G.multiply(gem.matrixWorld);
    for (const f of gem.faces || []) for (const p of f.points) { v.copy(p).applyMatrix4(M); if (v.y < low - 1e-3) { low = v.y; lowP.copy(v); n = 1; cen.copy(v); } else if (v.y < low + 2e-2) { cen.add(v); n++; } }
    if (n) lowP.copy(cen).multiplyScalar(1 / n);
    carriage.position.x = contact.x - lowP.x; carriage.position.z = contact.z - lowP.z; head.position.y = -low + (st.lift ?? 0);
    const t = st.time ?? 0; for (let i = 0; i < N; i++) { const q = seeds[i], u = (q[0] + t * (1.4 + q[1])) % 1, on = st.cutting ? 1 : 0; mp[i * 3] = contact.x - u * (2.0 + 1.8 * q[1]) * on; mp[i * 3 + 1] = on ? 0.05 + 1.5 * u * (0.3 + q[2]) * (1.1 - u) : -9; mp[i * 3 + 2] = contact.z + (q[3] - 0.5) * (0.25 + 1.5 * u) - 0.25 * u; }
    mist.geometry.attributes.position.needsUpdate = true; pool.position.set(contact.x - 0.25, 0.012, contact.z);
    drops.forEach((d, i) => { const u = (t * 0.9 + i / 3) % 1; d.position.set(-2.3, 2.35 - 2.35 * u * u, -1.0); d.scale.set(1, 1 + u * 0.8, 1); });
    return head.position.y;
  }
  return { group: g, gem, pose, lapMat, contact, setLap(name) { const l = LAPS[name]; lapMat.color.set(l.color); lapMat.roughness = l.rough * 2; } };
}
