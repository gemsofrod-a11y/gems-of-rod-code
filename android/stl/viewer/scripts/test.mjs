// Contrôles du calcul des mesures (node scripts/test.mjs) : cube, anneau,
// modèle ouvert, lecture d'un STL binaire et texte par le lecteur de three.js.
import assert from 'node:assert/strict';
import { writeFileSync, mkdirSync } from 'node:fs';
import { STLLoader } from 'three/examples/jsm/loaders/STLLoader.js';
import { OBJLoader } from 'three/examples/jsm/loaders/OBJLoader.js';
import { zipSync, strToU8 } from 'three/examples/jsm/libs/fflate.module.js';
import { measure, grams, MATERIALS } from '../src/measure.js';

const near = (a, b, tol, msg) => assert.ok(Math.abs(a - b) <= tol, `${msg} : ${a} au lieu de ${b}`);

function cube(s, skipLast = false) {
  const v = (x, y, z) => [x * s, y * s, z * s];
  const quads = [
    [v(0,0,0), v(0,1,0), v(1,1,0), v(1,0,0)], [v(0,0,1), v(1,0,1), v(1,1,1), v(0,1,1)],
    [v(0,0,0), v(1,0,0), v(1,0,1), v(0,0,1)], [v(0,1,0), v(0,1,1), v(1,1,1), v(1,1,0)],
    [v(0,0,0), v(0,0,1), v(0,1,1), v(0,1,0)], [v(1,0,0), v(1,1,0), v(1,1,1), v(1,0,1)],
  ];
  const t = [];
  (skipLast ? quads.slice(0, 5) : quads).forEach(([a, b, c, d]) => t.push(a, b, c, a, c, d));
  return new Float32Array(t.flat());
}

// Anneau plat : Ø intérieur 17 mm, épaisseur 2 mm, largeur 3 mm (Z vers le haut).
function ring(n = 256) {
  const R = 10.5, r = 8.5, h = 3, t = [];
  for (let i = 0; i < n; i++) {
    const a = i / n * Math.PI * 2, b = (i + 1) / n * Math.PI * 2;
    const P = (rad, ang, z) => [rad * Math.cos(ang), rad * Math.sin(ang), z];
    const o0 = P(R, a, 0), o1 = P(R, b, 0), O0 = P(R, a, h), O1 = P(R, b, h);
    const i0 = P(r, a, 0), i1 = P(r, b, 0), I0 = P(r, a, h), I1 = P(r, b, h);
    t.push(o0, o1, O1, o0, O1, O0);       // extérieur
    t.push(i0, I1, i1, i0, I0, I1);       // intérieur
    t.push(O0, O1, I1, O0, I1, I0);       // dessus
    t.push(o0, i1, o1, o0, i0, i1);       // dessous
  }
  return { pos: new Float32Array(t.flat()), exact: Math.PI * (R * R - r * r) * h * (n / (2 * Math.PI)) * Math.sin(2 * Math.PI / n) };
}

function binarySTL(pos) {
  const n = pos.length / 9, buf = Buffer.alloc(84 + n * 50);
  buf.writeUInt32LE(n, 80);
  for (let t = 0; t < n; t++) for (let k = 0; k < 9; k++) buf.writeFloatLE(pos[t * 9 + k], 84 + t * 50 + 12 + k * 4);
  return buf;
}
function asciiSTL(pos) {
  let s = 'solid test\n';
  for (let t = 0; t < pos.length / 9; t++) {
    s += ' facet normal 0 0 0\n  outer loop\n';
    for (let k = 0; k < 3; k++) s += `   vertex ${pos[t * 9 + k * 3]} ${pos[t * 9 + k * 3 + 1]} ${pos[t * 9 + k * 3 + 2]}\n`;
    s += '  endloop\n endfacet\n';
  }
  return s + 'endsolid test\n';
}
const ab = (b) => b.buffer.slice(b.byteOffset, b.byteOffset + b.byteLength);

let m = measure(cube(10));
near(m.volume, 1000, 1e-6, 'volume du cube'); near(m.area, 600, 1e-6, 'surface du cube');
assert.deepEqual(m.size, [10, 10, 10]); assert.equal(m.triangles, 12); assert.ok(m.watertight, 'cube fermé');
near(grams(m.volume, MATERIALS.find((x) => x.id === 'jaune').density), 15.5, 1e-9, '1 cm³ d’or jaune');

m = measure(cube(10, true));
assert.equal(m.watertight, false); assert.equal(m.openEdges, 4, 'cube sans couvercle : 4 arêtes ouvertes');

const R = ring();
m = measure(R.pos);
near(m.volume, R.exact, 1e-3 * R.exact, 'volume de l’anneau'); assert.ok(m.watertight, 'anneau fermé');
near(m.size[0], 21, 1e-4, 'largeur de l’anneau'); near(m.size[2], 3, 1e-6, 'hauteur de l’anneau');

const loader = new STLLoader();
for (const [kind, data] of [['binaire', ab(binarySTL(R.pos))], ['texte', ab(Buffer.from(asciiSTL(R.pos)))]]) {
  const g = loader.parse(data);
  const mm = measure(g.getAttribute('position').array);
  near(mm.volume, m.volume, 1e-3, `STL ${kind} relu`); assert.ok(mm.watertight, `STL ${kind} fermé`);
}

// OBJ (sommets indexés, faces en quadrilatères) relu comme la visionneuse le fait.
function toOBJ(pos) {
  let s = '# anneau\no anneau\n';
  for (let i = 0; i < pos.length; i += 3) s += `v ${pos[i]} ${pos[i + 1]} ${pos[i + 2]}\n`;
  for (let t = 0; t < pos.length / 9; t++) s += `f ${t * 3 + 1} ${t * 3 + 2} ${t * 3 + 3}\n`;
  return s;
}
{
  const g = new OBJLoader().parse(toOBJ(R.pos)).children[0].geometry;
  const mm = measure(g.getAttribute('position').array);
  near(mm.volume, m.volume, 1e-3, 'OBJ relu'); assert.ok(mm.watertight, 'OBJ fermé');
}
// 3MF : archive ZIP avec le maillage indexé (relu dans le navigateur : le lecteur a besoin du DOM).
function to3MF(pos) {
  const ids = new Map(), verts = [], tris = [];
  for (let v = 0; v < pos.length / 3; v++) {
    const k = [pos[v * 3], pos[v * 3 + 1], pos[v * 3 + 2]].join(' ');
    if (!ids.has(k)) { ids.set(k, ids.size); verts.push(k.split(' ')); }
    tris.push(ids.get(k));
  }
  let x = '<?xml version="1.0" encoding="UTF-8"?>\n<model unit="millimeter" xmlns="http://schemas.microsoft.com/3dmanufacturing/core/2015/02"><resources><object id="1" type="model"><mesh><vertices>';
  x += verts.map(([a, b, c]) => `<vertex x="${a}" y="${b}" z="${c}"/>`).join('') + '</vertices><triangles>';
  for (let t = 0; t < tris.length; t += 3) x += `<triangle v1="${tris[t]}" v2="${tris[t + 1]}" v3="${tris[t + 2]}"/>`;
  x += '</triangles></mesh></object></resources><build><item objectid="1"/></build></model>';
  return zipSync({
    '[Content_Types].xml': strToU8('<?xml version="1.0" encoding="UTF-8"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="model" ContentType="application/vnd.ms-package.3dmanufacturing-3dmodel+xml"/></Types>'),
    '_rels/.rels': strToU8('<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Target="/3D/3dmodel.model" Id="rel0" Type="http://schemas.microsoft.com/3dmanufacturing/2013/01/3dmodel"/></Relationships>'),
    '3D/3dmodel.model': strToU8(x),
  });
}

// Fichiers d'exemple pour essayer la visionneuse (non versionnés).
mkdirSync('samples', { recursive: true });
writeFileSync('samples/anneau.stl', binarySTL(R.pos));
writeFileSync('samples/cube-10mm.stl', asciiSTL(cube(10)));
writeFileSync('samples/anneau.obj', toOBJ(R.pos));
writeFileSync('samples/anneau.3mf', to3MF(R.pos));
console.log(`OK — anneau Ø17 : ${m.volume.toFixed(1)} mm³, ${grams(m.volume, 15.5).toFixed(2)} g en or jaune 18 ct`);
