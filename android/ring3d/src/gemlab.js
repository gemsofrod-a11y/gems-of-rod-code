import { THREE, Gem, facet, brilliant, facesOf } from './gem.js';
import { buildMachine } from './machine.js';
import { makeScene } from './engine.js';
import { traceRay, rayMeshes, edges } from './optics.js';
import * as lab from './lab.js';
window.G = { lab, traceRay, rayMeshes, edges, THREE, Gem, facet, brilliant, facesOf, buildMachine, makeScene };
