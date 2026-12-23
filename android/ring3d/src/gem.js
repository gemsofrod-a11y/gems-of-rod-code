// Pierre taillée rendue en direct par lancer de rayons sur la carte graphique :
// Snell, Fresnel, réflexion totale, dispersion et absorption, à partir des plans
// des facettes (n·p ≤ d, pierre convexe). Même physique que FacetRender.kt.
import * as THREE from 'three';

export const MAX_PLANES = 112;

/** Faces (polygones) d'un solide convexe donné par ses plans [x, y, z, d]. */
export function facesOf(planes) {
  const out = [];
  for (let i = 0; i < planes.length; i++) {
    const [nx, ny, nz, d] = planes[i];
    const n = new THREE.Vector3(nx, ny, nz);
    const u = new THREE.Vector3(Math.abs(ny) > 0.9 ? 1 : 0, Math.abs(ny) > 0.9 ? 0 : 1, 0).cross(n).normalize();
    const v = n.clone().cross(u), c = n.clone().multiplyScalar(d), S = 6;
    let poly = [[-S, -S], [S, -S], [S, S], [-S, S]].map(([a, b]) => c.clone().addScaledVector(u, a).addScaledVector(v, b));
    for (let j = 0; j < planes.length && poly.length; j++) {
      if (j === i) continue;
      const q = planes[j], next = [];
      for (let k = 0; k < poly.length; k++) {
        const a = poly[k], b = poly[(k + 1) % poly.length];
        const da = a.x * q[0] + a.y * q[1] + a.z * q[2] - q[3], db = b.x * q[0] + b.y * q[1] + b.z * q[2] - q[3];
        if (da <= 1e-7) next.push(a);
        if ((da < -1e-7 && db > 1e-7) || (da > 1e-7 && db < -1e-7)) next.push(a.clone().lerp(b, da / (da - db)));
      }
      poly = next;
    }
    if (poly.length > 2) out.push({ plane: i, points: poly });
  }
  return out;
}

const STUDIO = /* glsl */`
uniform int uAset, uLamp; uniform mat3 uEnv; uniform float uLight, uSpin, uExposure, uAmb; uniform vec3 uFloor;
float band(float a, float b, float x) { return smoothstep(a, b, x); }
// studio sombre, boîtes à lumière et petites lampes pour le feu
vec3 studioAt(vec3 d, float lamps) {
  d = uEnv * d;
  // code de couleurs ASET : fuite noire, 0-45° vert, 45-75° rouge, 75-90° bleu (tête)
  if (uAset == 1) return d.y < 0. ? vec3(0.) : d.y < .70711 ? vec3(.10, .85, .28) : d.y < .96593 ? vec3(1.1, .10, .10) : vec3(.12, .30, 1.2);
  // soleil franc et lumière douce : mêmes réglages que FacetRenderer.environment
  if (uLamp == 1) { if (d.y < 0.) return uFloor; float s = dot(d, normalize(vec3(-.45, .82, .36))); return vec3(1.04, 1., .93) * (.05 + .30 * d.y + 5.5 * smoothstep(.972, .980, s) + 1.6 * smoothstep(.80, .97, s)) * (1. - .55 * smoothstep(.94, .99, d.y)) * uLight; }
  if (uLamp == 2) { if (d.y < 0.) return uFloor * 2.; return vec3(.98, 1., 1.02) * (.30 + .75 * d.y) * (1. - .75 * smoothstep(.93, .985, d.y)) * uLight; }
  float t = degrees(acos(clamp(d.y, -1., 1.))), ph = atan(d.z, d.x) + uSpin;
  if (d.y < 0.) return uFloor * (1. + .7 * d.y);
  float pan = band(-.1, .5, cos(3. * ph + .6));
  float v = .012 + uAmb * (.35 + .65 * d.y) * (1. - .7 * smoothstep(.97, .99, d.y)) + 2.3 * pan * band(15., 23., t) * (1. - band(46., 57., t));
  v += .6 * band(62., 68., t) * (1. - band(76., 86., t)) * band(0., .4, cos(5. * ph));
  vec2 g = vec2(ph / 6.2832 * 11., t / 15.); vec2 id = floor(g); vec2 f = fract(g) - .5;
  float h = fract(sin(dot(vec2(mod(id.x, 11.), id.y), vec2(127.1, 311.7))) * 43758.5);
  v += lamps * step(.62, h) * (1. - band(.05, .17, length(f * vec2(max(.2, sin(radians(t))) * 2.2, 1.)))) * step(1., id.y) * step(id.y, 4.);
  return vec3(v) * vec3(1.03, 1., .95) * uLight;
}
vec3 studio(vec3 d) { return studioAt(d, 9.); }`;

const VERT = /* glsl */`varying vec3 vP; void main() { vP = position; gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.); }`;
const FRAG = /* glsl */`
precision highp float; precision highp int;
#define MAXP ${MAX_PLANES}
varying vec3 vP;
uniform vec4 uP[MAXP]; uniform vec4 uQ[${MAX_PLANES / 4}]; uniform int uN;
uniform vec3 uCam; uniform mat3 uRot; uniform float uIor, uDisp, uAlpha, uAbsK; uniform vec3 uAbs, uGlow, uFrost;
// zones de couleur : même calcul que ZoneField.kt
uniform int uZones; uniform bool uCore; uniform vec3 uAbs1, uAbs2, uZAxis, uZMid; uniform vec4 uZ; // uZ : limite 1, limite 2, largeur du passage, étendue
${STUDIO}
float polishOf(int i) { return uQ[i / 4][i % 4]; }
float fres(float c1, float c2, float n1, float n2) { float a = (n1 * c1 - n2 * c2) / (n1 * c1 + n2 * c2), b = (n1 * c2 - n2 * c1) / (n1 * c2 + n2 * c1); return .5 * (a * a + b * b); }
void leave(vec3 o, vec3 d, int skip, out float t, out int f) {
  t = 1e9; f = 0;
  for (int i = 0; i < MAXP; i++) { if (i >= uN) break; if (i == skip) continue; vec4 p = uP[i]; float dn = dot(p.xyz, d); if (dn > 1e-5) { float u = (p.w - dot(p.xyz, o)) / dn; if (u < t) { t = u; f = i; } } }
  t = max(t, 0.);
}
float zpos(vec3 p) { p -= uZMid; return (uCore ? length(p.xz) : dot(p, uZAxis)) / uZ.w; }
float zarea(float u, float cut) { float t = (u - cut) / uZ.z + .5; return uZ.z * (t <= 0. ? 0. : t >= 1. ? t - .5 : t * t * .5); }
float beyond(float cut, float a, float b) { return abs(b - a) < 1e-4 ? clamp(((a + b) * .5 - cut) / uZ.z + .5, 0., 1.) : (zarea(b, cut) - zarea(a, cut)) / (b - a); }
// absorption moyenne entre deux points de la pierre
vec3 absorb(vec3 p, vec3 q) {
  if (uZones < 2) return uAbs;
  float h1 = 0., h2 = 0., a = zpos(p);
  if (uCore) { for (int k = 1; k <= 6; k++) { float b = zpos(mix(p, q, float(k) / 6.)); h1 += beyond(uZ.x, a, b) / 6.; h2 += beyond(uZ.y, a, b) / 6.; a = b; } }
  else { float b = zpos(q); h1 = beyond(uZ.x, a, b); h2 = beyond(uZ.y, a, b); }
  return uAbs + (uAbs1 - uAbs) * h1 + (uZones > 2 ? (uAbs2 - uAbs1) * h2 : vec3(0.));
}
vec3 aces(vec3 x) { x *= uExposure; return 1. - exp(-1.3 * x); }
float grain(vec3 p) { return fract(sin(dot(floor(p * 90.), vec3(12.9898, 78.233, 37.719))) * 43758.5453); }
void main() {
  vec3 d = normalize(vP - uCam); int f = 0; float best = 1e9;
  for (int i = 0; i < MAXP; i++) { if (i >= uN) break; float e = abs(dot(uP[i].xyz, vP) - uP[i].w) + (dot(uP[i].xyz, d) > 0. ? 1e3 : 0.); if (e < best) { best = e; f = i; } }
  vec3 N = uP[f].xyz; float pol = polishOf(f), n = uIor, c1 = max(dot(-N, d), 0.);
  float c2 = sqrt(max(1. - (1. - c1 * c1) / (n * n), 0.)), F = fres(c1, c2, 1., n);
  vec3 body = exp(-absorb(vP, vP) * 1.1 * uAbsK);
  vec3 col = (uAset == 1 ? 0. : .32) * F * studioAt(uRot * reflect(d, N), 0.) * pol;
  vec3 q = normalize(d / n + N * (c1 / n - c2)), w = vec3(1. - F), o = vP; int last = f; vec3 inside = uGlow * 0.;
  float len = 0.;
  for (int b = 0; b < 9; b++) {
    float t; int g; leave(o, q, last, t, g); vec3 o2 = o + q * t; w *= exp(-absorb(o, o2) * t * uAbsK); len += t; o = o2;
    vec3 G = uP[g].xyz; float a = dot(G, q), k = 1. - n * n * (1. - a * a), pg = polishOf(g);
    if (pg < .99) { vec3 lit = studio(uRot * G); col += w * (1. - pg) * (.10 + .22 * lit); w *= mix(.45, 1., pg); }
    if (k > 0.) {
      float e = sqrt(k), R = fres(a, e, n, 1.);
      for (int c = 0; c < 3; c++) { // la dispersion joue à la sortie : le rouge sort un peu moins dévié que le violet
        float m = n + (float(c) - 1.) * uDisp * 1.6, kk = 1. - m * m * (1. - a * a); if (kk > 0.) col[c] += w[c] * (1. - R) * pg * studio(uRot * normalize(q * m + G * (sqrt(kk) - m * a)))[c];
      }
      w *= R;
    }
    q = reflect(q, G); last = g; if (max(w.r, max(w.g, w.b)) < .015) break;
  }
  // face brute ou dépolie : lumière diffusée, grain
  float gr = grain(vP); vec3 wn = uRot * N; float dif = .30 + .75 * max(dot(wn, normalize(vec3(-.45, .8, .5))), 0.) + .25 * max(dot(wn, normalize(vec3(.8, .2, .3))), 0.);
  vec3 frost = mix(body, vec3(1.), .28) * uFrost * dif * (.80 + .30 * gr) + .18 * pow(max(dot(uRot * reflect(d, N), normalize(vec3(-.45, .8, .5))), 0.), 6.);
  col = mix(frost * .55 + col * .35, col, pol) + uGlow * (.35 + .65 * exp(-len * .12));
  gl_FragColor = uAset == 1 ? vec4(pow(min(col, 1.), vec3(.8)), 1.) : vec4(pow(aces(col), vec3(1. / 1.45)), uAlpha);
}`;

export class Gem extends THREE.Mesh {
  constructor() {
    const u = {
      uAset: { value: 0 }, uLamp: { value: 0 }, uP: { value: Array.from({ length: MAX_PLANES }, () => new THREE.Vector4()) }, uQ: { value: Array.from({ length: MAX_PLANES / 4 }, () => new THREE.Vector4(1, 1, 1, 1)) }, uN: { value: 0 },
      uCam: { value: new THREE.Vector3() }, uRot: { value: new THREE.Matrix3() }, uIor: { value: 1.76 }, uDisp: { value: 0.02 }, uAlpha: { value: 1 }, uAbsK: { value: 1 },
      uAbs: { value: new THREE.Vector3() }, uAbs1: { value: new THREE.Vector3() }, uAbs2: { value: new THREE.Vector3() }, uZones: { value: 1 }, uCore: { value: false }, uZAxis: { value: new THREE.Vector3(1, 0, 0) }, uZMid: { value: new THREE.Vector3() }, uZ: { value: new THREE.Vector4(0, 9, 0.1, 1) }, uGlow: { value: new THREE.Vector3() }, uFrost: { value: new THREE.Vector3(1, 1, 1) }, uLight: { value: 1 }, uAmb: { value: 0 }, uEnv: { value: new THREE.Matrix3() }, uSpin: { value: 0 }, uExposure: { value: 1 }, uFloor: { value: new THREE.Vector3(0.03, 0.045, 0.04) },
    };
    super(new THREE.BufferGeometry(), new THREE.ShaderMaterial({ uniforms: u, vertexShader: VERT, fragmentShader: FRAG }));
    this.u = u; this.planes = []; this.frustumCulled = false;
    const inv = new THREE.Matrix4();
    this.onBeforeRender = (r, s, cam) => { inv.copy(this.matrixWorld).invert(); u.uCam.value.setFromMatrixPosition(cam.matrixWorld).applyMatrix4(inv); u.uRot.value.setFromMatrix4(new THREE.Matrix4().extractRotation(this.matrixWorld)); this.material.uniformsNeedUpdate = true; };
  }
  /** Éclairage réglé autour de l'œil (pierre en main) plutôt qu'au-dessus de l'établi. */
  lightFromViewer() { this.u.uEnv.value.set(1, 0, 0, 0, 0, 1, 0, -1, 0); }
  /** planes : [nx, ny, nz, d, poli 0..1] ; les plans qui ne touchent plus la pierre sont écartés. */
  setPlanes(all) {
    const faces = facesOf(all), used = [...new Set(faces.map((f) => f.plane))].slice(0, MAX_PLANES), pos = [];
    used.forEach((k, i) => { const p = all[k]; this.u.uP.value[i].set(p[0], p[1], p[2], p[3]); this.u.uQ.value[i >> 2].setComponent(i % 4, p[4] ?? 1); });
    this.u.uN.value = used.length;
    for (const f of faces) for (let k = 1; k < f.points.length - 1; k++) for (const p of [f.points[0], f.points[k], f.points[k + 1]]) pos.push(p.x, p.y, p.z);
    this.geometry.dispose(); this.geometry = new THREE.BufferGeometry(); this.geometry.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3));
    this.planes = used.map((k) => all[k]); this.faces = faces; this.allPlanes = all;
  }
  /** Couleur au travers de 1 cm de pierre (r, v, b de 0 à 1), indice et dispersion. */
  setLook({ rgb = [1, 1, 1], ior = 1.76, disp = 0.018, depth = 1, zones = null }) {
    const abs = (v, c) => v.set(...c.map((x) => -Math.log(Math.min(0.995, Math.max(0.004, x))) * 0.62 * depth));
    this.u.uZones.value = zones ? zones.rgb.length + 1 : 1;
    if (zones) {
      const pts = this.faces.flatMap((f) => f.points), box = new THREE.Box3().setFromPoints(pts), m = box.getCenter(this.u.uZMid.value), ax = this.u.uZAxis.value.set(...zones.axis);
      let e = 1e-6; for (const p of pts) e = Math.max(e, zones.core ? Math.hypot(p.x - m.x, p.z - m.z) : Math.abs((p.x - m.x) * ax.x + (p.y - m.y) * ax.y + (p.z - m.z) * ax.z));
      this.u.uCore.value = !!zones.core; this.u.uZ.value.set(zones.cuts[0], zones.cuts[1] ?? 9, zones.width, e); abs(this.u.uAbs1.value, zones.rgb[0]); abs(this.u.uAbs2.value, zones.rgb[1] || zones.rgb[0]);
    }
    abs(this.u.uAbs.value, rgb); this.u.uIor.value = ior; this.u.uDisp.value = disp;
  }
}

const rad = Math.PI / 180;
/** Plan d'une facette, y vers le haut, comme FacetGeometry.normal. */
export function facet(side, angle, index, wheel, d, polish = 1) {
  const a = angle * rad, f = index / wheel * 2 * Math.PI, s = Math.sin(a);
  return side === 'G' ? [Math.cos(f), 0, Math.sin(f), d, polish] : [s * Math.cos(f), (side === 'P' ? -1 : 1) * Math.cos(a), s * Math.sin(f), d, polish];
}
/** Brillant rond, rondiste de rayon 1 à y = 0 ; pavillon et couronne aux angles donnés. */
export function brilliant({ pav = 41, crown = 34.5, table = 0.56, low = pav + 1.1, girdle = 0.018 } = {}) {
  const P = [], at = (side, ang, idx, r, y) => { const p = facet(side, ang, idx, 96, 0); p[3] = Math.hypot(p[0], p[2]) * r + p[1] * y; P.push(p); };
  const h = girdle + (1 - table) * Math.tan(crown * rad); P.push([0, 1, 0, h, 1]);
  for (let k = 0; k < 8; k++) { at('C', crown, k * 12, 1, girdle); at('P', pav, k * 12, 1, -girdle); at('C', 21, k * 12 + 6, table * Math.cos(22.5 * rad), h); for (const q of [-3, 3]) { const c = Math.cos(11.25 * rad); at('C', crown + 6, k * 12 + q, c, girdle); at('P', low, k * 12 + q, c, -girdle); } }
  for (let k = 0; k < 32; k++) P.push(facet('G', 90, k * 3 + 1.5, 96, 0.998));
  return P;
}
export { THREE };
