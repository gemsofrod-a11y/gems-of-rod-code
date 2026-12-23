// Affichage sûr (23/12/2026, capture de Sébastien : en choisissant un bijou d'oreille, tige et fermoir vus à travers la peau).
// Sur certains téléphones, la surface d'affichage réallouée (changement de définition, panneau qui s'ouvre) revient sans tampon
// de profondeur : les pièces se peignent dans l'ordre et non selon leur distance. On le contrôle donc sur un pixel, et si la
// profondeur manque, l'image est calculée dans une cible à nous (profondeur comprise) puis recopiée à l'écran.
import * as THREE from 'three';

let probe = null, own = null, since = 0, gl = null;
const px = new Uint8Array(4), sz = new THREE.Vector2();
export const screenState = { checks: 0, broken: false };

/** Deux plans : le rouge devant, puis le vert derrière. Un pixel vert = pas de profondeur. */
function depthWorks(r) {
  if (!probe) {
    const s = new THREE.Scene(), g = new THREE.PlaneGeometry(4, 4);
    [[0xff0000, 0.5, 0], [0x00ff00, -0.5, 1]].forEach(([c, z, o]) => { const m = new THREE.Mesh(g, new THREE.MeshBasicMaterial({ color: c, toneMapped: false })); m.position.z = z; m.renderOrder = o; m.frustumCulled = false; s.add(m); });
    const cam = new THREE.OrthographicCamera(-1, 1, 1, -1, 0.1, 10); cam.position.z = 3; probe = { s, cam };
  }
  gl = r.getContext(); screenState.checks++;
  const sh = r.shadowMap.autoUpdate; r.shadowMap.autoUpdate = false; r.setRenderTarget(null); r.render(probe.s, probe.cam); r.shadowMap.autoUpdate = sh;
  gl.readPixels(gl.drawingBufferWidth >> 1, gl.drawingBufferHeight >> 1, 1, 1, gl.RGBA, gl.UNSIGNED_BYTE, px);
  return !(px[1] > 128 && px[0] < 128);
}
function ownPaint(r, scene, camera) {
  r.getDrawingBufferSize(sz);
  if (!own) {
    const mat = new THREE.ShaderMaterial({ uniforms: { t: { value: null } }, depthTest: false, depthWrite: false, blending: THREE.NoBlending,
      vertexShader: 'varying vec2 u; void main() { u = uv; gl_Position = vec4(position.xy, 0.0, 1.0); }',
      fragmentShader: 'uniform sampler2D t; varying vec2 u; void main() { vec4 c = texture2D(t, u); gl_FragColor = vec4(c.a > 0.0 ? c.rgb / c.a : vec3(0.0), c.a);\n#include <tonemapping_fragment>\n#include <colorspace_fragment>\ngl_FragColor.rgb *= gl_FragColor.a; }' });
    const q = new THREE.Mesh(new THREE.PlaneGeometry(2, 2), mat); q.frustumCulled = false; const s = new THREE.Scene(); s.add(q);
    own = { rt: new THREE.WebGLRenderTarget(sz.x, sz.y, { type: THREE.HalfFloatType, samples: 4, depthBuffer: true }), s, mat, cam: new THREE.Camera() };
    own.mat.uniforms.t.value = own.rt.texture;
  }
  own.rt.setSize(sz.x, sz.y);
  r.setRenderTarget(own.rt); r.render(scene, camera); r.setRenderTarget(null); r.render(own.s, own.cam);
}
/** Dessine la scène ; `check` : contrôler la profondeur (surface réallouée, image fixe). Sinon toutes les 30 images. */
export function paint(r, scene, camera, check = false) {
  if (!screenState.broken && (check || ++since >= 30)) { since = 0; if (!depthWorks(r)) screenState.broken = true; }
  if (screenState.broken) ownPaint(r, scene, camera); else r.render(scene, camera);
}
