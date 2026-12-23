// Écrit assets/engine/catalog.json : la même liste de pierres, tailles, corps et sertis que le moteur,
// lue par l'app Kotlin (une seule source de vérité).
import { writeFileSync } from 'node:fs';
import { CUTS } from '../src/cuts.js';
import { GEMS, GROUPS } from '../src/gems.js';
import { SHANKS, PROFILES, SETTINGS, ACCENTS, ACCENT_CUTS, METALS, prongPlan } from '../src/ring.js';
import { MOTIFS, MOTIF_DEFAULTS, PLATEAUX, FONT_STYLES, SIGNET_DEFAULT, SIGNET_BODIES } from '../src/motifs.js';
import { ENGRAVINGS, ENGRAVE_DEFAULTS } from '../src/engrave.js';
import { BEADS, BEAD_SHAPES, ROW_TYPES, CHAINS, FRAMES, NECK_METALS, CHARM_EXCLUDE } from '../src/necklace.js';
import { EAR_TYPES, EAR_BACKS, EAR_SKINS, STUD_SETS, FOLDS, holeTypes, jewelOfType, EAR_DEFAULT, EAR_CHAINS, CHAIN_ENDS, CASCADE_PATTERNS, CASCADE_STYLES, CUFF_STYLES, FREE_KINDS, FREE_BACKS, FRAME_SHAPES, CHAIN_ITEMS } from '../src/piercing.js';
import { EAR_HOLES } from '../src/ear.js';
const pair = l => l.map(([id, label]) => ({ id, label }));
const out = {
  cuts: CUTS.map(({ id, label, family, ratio, style, points }) => ({ id, label, family, ratio, style, pointed: !!(points || []).length,
    prongs: { griffes: prongPlan(id, 'griffes', 4).choices, couronne: prongPlan(id, 'couronne', 6).choices } })),
  gems: GEMS.map(({ id, name, group, ri, sg, disp, mohs, look, cut }) => ({ id, name, group, ri, sg, disp, mohs, look, cut })),
  groups: GROUPS, shanks: pair(SHANKS), profiles: pair(PROFILES), settings: pair(SETTINGS), accents: pair(ACCENTS), accentCuts: pair(ACCENT_CUTS),
  metals: Object.entries(METALS).map(([id, m]) => ({ id, label: m.label, density: m.density })),
  motifs: MOTIFS.map(([id, label, family]) => ({ id, label, family, ...MOTIF_DEFAULTS[id] })), plateaux: pair(PLATEAUX), fonts: pair(FONT_STYLES), signet: SIGNET_DEFAULT,
  bodies: pair(SIGNET_BODIES), engravings: ENGRAVINGS.map(([id, label, family]) => ({ id, label, family })), engraveDefaults: ENGRAVE_DEFAULTS,
  // colliers montés (05/12/2026)
  necklace: { beads: BEADS.map(({ id, name, color }) => ({ id, label: name, color })), shapes: pair(BEAD_SHAPES), rows: pair(ROW_TYPES), chains: pair(CHAINS), frames: pair(FRAMES),
    metals: NECK_METALS.map(([id, label, , density]) => ({ id, label, density })), charmExclude: CHARM_EXCLUDE },
  // oreille composée (13/12/2026) : trous, bijoux possibles dans chacun et leurs réglages de départ
  ear: { holes: EAR_HOLES.map(h => ({ id: h.id, label: h.label, edge: !!h.to, fold: FOLDS.has(h.id), types: holeTypes(h.id), defaults: Object.fromEntries(holeTypes(h.id).map(t => [t, jewelOfType(h.id, t)])) })),
    types: pair(EAR_TYPES), backs: pair(EAR_BACKS), skins: pair(EAR_SKINS), sets: pair(STUD_SETS), start: EAR_DEFAULT,
    chains: pair(EAR_CHAINS), ends: pair(CHAIN_ENDS), patterns: pair(CASCADE_PATTERNS), styles: pair(CASCADE_STYLES), cuffStyles: pair(CUFF_STYLES), cuffs: EAR_HOLES.filter(h => h.cuff).map(h => h.id),
    // oreille libre (19/12/2026) : trou percé où l'on veut (réglages de départ communs), éléments de création libre, éléments sur une chaîne
    custom: { types: holeTypes('p0'), defaults: Object.fromEntries(holeTypes('p0').map(t => [t, jewelOfType('p0', t)])) }, freeKinds: pair(FREE_KINDS), freeBacks: pair(FREE_BACKS), frameShapes: pair(FRAME_SHAPES), chainItems: pair(CHAIN_ITEMS) },
};
writeFileSync(new URL('../../src/main/assets/engine/catalog.json', import.meta.url), JSON.stringify(out));
console.log(`catalog.json : ${out.cuts.length} tailles, ${out.gems.length} pierres, ${out.shanks.length} corps, ${out.settings.length} sertis, ${out.motifs.length} motifs, ${out.plateaux.length} plateaux, ${out.bodies.length} corps de chevalière, ${out.engravings.length} gravures, ${out.fonts.length} polices, ${out.necklace.beads.length} perles de collier`);
