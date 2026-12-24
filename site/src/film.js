/* Accueil « film » : moteur de défilement du skill 3D Premium Website (vidéo avancée par le doigt, défilement
   natif, aucun blocage), textes des chapitres, puis sections. Le film est calculé à partir du vrai logo.
   Mouvement réduit ou économie de données : images fixes, aucune vidéo téléchargée. */
(function () {
'use strict';
const WORKER = document.currentScript.dataset.worker;
const root = document.getElementById('film'); if (!root) return;
const $ = (s, r = document) => r.querySelector(s), $$ = (s, r = document) => [...r.querySelectorAll(s)];
const clamp = (v, a = 0, b = 1) => Math.min(b, Math.max(a, v)), smooth = v => { v = clamp(v); return v * v * (3 - 2 * v); };
const reduce = matchMedia('(prefers-reduced-motion: reduce)').matches, net = navigator.connection || {};
const still = reduce || !!net.saveData || /(^|-)2g$/.test(net.effectiveType || '');
const touch = matchMedia('(hover: none) and (pointer: coarse)').matches, tall = matchMedia('(max-aspect-ratio: 1/1)');
const base = document.documentElement.dataset.root || '', G = !reduce && window.gsap;
const V = window.GOR_FILM;

/* titres coupés en lignes à l'affichage (chaque langue, chaque largeur) */
const lines = h => { const t = h.dataset.t || (h.dataset.t = h.textContent.trim()); h.textContent = ''; const sp = /\s/.test(t);
  const ws = (sp ? t.split(/\s+/) : [...t]).map(w => { const s = document.createElement('span'); s.style.display = 'inline-block'; s.textContent = w; h.append(s, sp ? ' ' : ''); return s; });
  const out = []; let y = -1e9; ws.forEach(s => { if (s.offsetTop > y + 4) { out.push([]); y = s.offsetTop; } out[out.length - 1].push(s.textContent); });
  h.textContent = ''; return out.map(l => { const a = document.createElement('span'), b = document.createElement('span'); a.className = 'k-ln'; b.textContent = l.join(sp ? ' ' : '') + (sp ? ' ' : ''); a.append(b); h.append(a); return b; }); };
const plain = h => { if (h.dataset.t) h.textContent = h.dataset.t; };

/* ---- film ---- */
const layers = $$('.k-layer', root), bands = $$('.k-band', root), nav = $$('.k-chap button');
const mv = V.motion.slice(1), mean = mv.reduce((a, b) => a + b, 0) / mv.length;
mv.forEach((m, k) => { bands[k + 1].style.height = Math.round(clamp(140 * m / mean, 120, 165)) + 'vh'; });
const segs = bands.map((band, i) => ({ band, layer: layers[i], start: 0, end: 0, cur: 0, target: 0, show: i === 0 }));
const src = i => base + 'film/f' + (i + 1) + (tall.matches ? '-m' : '') + '.mp4?v=' + V.v;
let broken = !(window.VideoDecoder && window.Worker && HTMLCanvasElement.prototype.transferControlToOffscreen && V.codec), probe = false, top0 = 0, total = 1, vh = innerHeight, vw = innerWidth, active = -1, dirty = true, last = performance.now(), unlocked = false, idle = 0, orient = tall.matches;
const drop = s => { if (s.abort) s.abort.abort(); if (s.video) s.video.remove(); if (s.url) URL.revokeObjectURL(s.url); s.abort = s.video = s.url = null; s.busy = s.ready = s.failed = false; };
function measure() { const y = scrollY; top0 = root.getBoundingClientRect().top + y; vh = innerHeight; vw = innerWidth;
  if (orient !== tall.matches) { orient = tall.matches; segs.forEach(drop); canvasMode(); }
  segs.forEach(s => { const r = s.band.getBoundingClientRect(); s.start = r.top + y - top0; s.end = s.start + r.height; });
  total = Math.max(segs[segs.length - 1].end, vh); dirty = true; }
const unlock = async v => { if (!v || !touch) return; try { await v.play(); v.pause(); } catch (e) { /* iOS */ } };
async function load(s, i) {
  if (probe) return;
  if (wk) { if (!s.busy) { s.busy = true; wk.postMessage({ load: i }); } return; }
  if (still || s.busy || s.ready || s.failed) return; s.busy = true; const ab = s.abort = new AbortController();
  try { const r = await fetch(src(i), { signal: ab.signal }); if (!r.ok) throw 0; const b = await r.blob(); if (ab.signal.aborted) return;
    const v = document.createElement('video'); v.muted = v.playsInline = true; v.preload = 'auto'; v.setAttribute('muted', ''); v.setAttribute('playsinline', ''); v.style.opacity = 0; v.src = s.url = URL.createObjectURL(b);
    v.addEventListener('loadedmetadata', () => { s.ready = true; dirty = true; }, { once: true });
    v.addEventListener('loadeddata', () => { if (unlocked) unlock(v); }, { once: true });
    v.addEventListener('seeked', () => { v.style.opacity = 1; }, { once: true });
    v.addEventListener('error', () => { v.remove(); s.failed = true; s.ready = false; }, { once: true });
    s.layer.append(v); s.video = v;
  } catch (e) { if (!ab.signal.aborted) { s.failed = true; s.busy = false; } } }
/* ordinateur : film-worker.js décode et dessine les images hors du fil de la page. Navigateur sans WebCodecs, écran en
   hauteur ou erreur : on garde la <video>. */
let wk = null, cv = null, shown = false;
function canvasMode() { if (wk) { wk.terminate(); wk = null; cv.remove(); shown = false; segs.forEach(drop); } probe = !broken && !still && !tall.matches; if (!probe) return;
  cv = document.createElement('canvas'); cv.className = 'k-cv'; cv.width = 1440; cv.height = 810; layers[layers.length - 1].after(cv); const off = cv.transferControlToOffscreen(), w = wk = new Worker(base + WORKER);
  const no = () => { if (w !== wk) return; broken = true; canvasMode(); dirty = true; };
  w.onerror = no; w.onmessage = ({ data: d }) => { if (w !== wk) return; if (d.fail) no(); else if (d.ok) probe = false; else if (d.shown) shown = true; else if (d.ready !== undefined) segs[d.ready].ready = true; else if (window.FILM_TEST) FILM_TEST(d.d); dirty = true; };
  w.postMessage({ cv: off, init: { remap: V.remap, test: !!window.FILM_TEST, src: segs.map((s, i) => new URL(base + 'film/f' + (i + 1) + '.bin?v=' + V.v, document.baseURI).href),
    conf: { codec: V.codec, codedWidth: 1440, codedHeight: 810, hardwareAcceleration: 'prefer-software', optimizeForLatency: true } } }, [off]); }
/* inertie : le doigt pousse déjà la page en continu, la molette avance par crans de 100 px. Deux lissages à la suite
   donnent une vitesse sans à-coups entre deux crans ; au toucher, un seul, court. */
const soft = matchMedia('(pointer: coarse)').matches ? .8 : .88; let p1 = null, p2 = 0, at = 0;
function glide(dt) { const y = clamp(scrollY - top0, 0, total), k = 1 - Math.pow(soft, dt / 16.67);
  if (p1 === null || Math.abs(y - p2) > 2.5 * vh) p1 = p2 = y; else { p1 += (y - p1) * k; p2 = touch ? p1 : p2 + (p1 - p2) * k; if (Math.abs(y - p2) < .3) p1 = p2 = y; }
  if (p2 !== at) { at = p2; dirty = true; } }
function layout() {
  const t = still ? clamp(scrollY - top0, 0, total) : at; let idx = 0;
  segs.forEach((s, i) => { if (t >= s.start) idx = i; });
  segs.forEach((s, i) => { s.target = clamp((t - s.start) / Math.max(s.end - s.start, 1)); if (!i && !still) s.target = Math.max(s.target, idle);
    /* les images de raccord sont identiques : passage net d'un plan à l'autre */
    s.show = i === idx; s.layer.style.opacity = s.show ? 1 : 0;
    if (t > s.start - 2 * vh && t < s.end + 1.6 * vh && (i === idx || !i || segs[i - 1].ready || segs[i - 1].failed)) load(s, i); });
  if (idx !== active) { active = idx; nav.forEach((b, i) => i === idx ? b.setAttribute('aria-current', 'step') : b.removeAttribute('aria-current')); } }
function tick(now) { const dt = Math.min(64, now - last); last = now;
  if (!still && idle < .62) { idle = Math.min(.62, idle + dt / 14000); dirty = true; }
  if (!still) glide(dt);
  if (dirty) { dirty = false; layout(); chapter(); }
  if (wk) { const i = Math.max(0, active), s = segs[i]; cv.style.opacity = shown && s.ready ? 1 : 0; if (s.ready) wk.postMessage({ i, u: s.target, rest: p1 === p2 && idle >= .62 }); }
  else if (!still) { segs.forEach((s, i) => { const v = s.video; if (!v || !s.ready) return; s.cur = s.target; if (v.seeking) return;
      const r = V.remap[i], f = s.cur * (r.length - 1), a = Math.min(r.length - 2, f | 0), x = clamp(r[a] + (r[a + 1] - r[a]) * (f - a), 0, .996) * (v.duration || 1);
      if (Math.abs(v.currentTime - x) > .01) try { v.currentTime = x; } catch (e) { /* refusé */ } }); }
  requestAnimationFrame(tick); }

/* ---- textes : un seul chapitre à la fois ---- */
const pins = $$('.k-pin', root), caps = pins.map(p => p.firstElementChild); let cur = -1, wait = null, first = true;
function chapter() { let k = 0; const y = scrollY - top0; segs.forEach((s, i) => { if (y >= s.start - 1) k = i; }); if (y > total) k = -1; if (k === cur) return;
  const prev = cur; cur = k; if (wait) { wait.kill(); wait = null; }
  if (prev >= 0) { if (G) { gsap.killTweensOf(caps[prev]); gsap.to(caps[prev], { opacity: 0, y: -12, duration: .2, ease: 'power2.in', onComplete: () => { if (cur !== prev) pins[prev].style.visibility = 'hidden'; } }); } else pins[prev].style.visibility = 'hidden'; }
  if (k < 0) return;
  const enter = () => { pins[k].style.visibility = 'visible'; if (!G) return; const c = caps[k], h = $('[data-lines]', c); gsap.killTweensOf(c); gsap.set(c, { opacity: 1, y: 0 });
    gsap.fromTo(lines(h), { yPercent: 112 }, { yPercent: 0, duration: .75, stagger: .06, ease: 'expo.out', onComplete: () => plain(h) });
    gsap.fromTo($$('[data-fade]', c), { opacity: 0, y: 14 }, { opacity: 1, y: 0, duration: .6, stagger: .05, delay: .08, ease: 'expo.out' }); };
  if (G && !first) wait = gsap.delayedCall(prev >= 0 ? .16 : 0, enter); else enter(); first = false; }

/* ---- en-tête et recouvrement ---- */
const hdr = $('.k-hdr'), prog = $('.k-prog'), stage = $('.k-stage', root); let ly = scrollY;
const scroll = () => { dirty = true; const y = scrollY, end = root.offsetTop + root.offsetHeight - vh, past = y > end - 40;
  prog.style.setProperty('--p', clamp((y - root.offsetTop) / Math.max(1, end)).toFixed(4)); document.body.classList.toggle('past-film', past); hdr.classList.toggle('is-solid', y > end - vh * .5);
  if (past && y > ly + 2 && !$('#mnav.on')) hdr.classList.add('is-hidden'); else if (y < ly - 2 || !past) hdr.classList.toggle('is-hidden', false); ly = y;
  const k = clamp((y - (end - vh)) / vh); stage.style.transform = k > 0 && !reduce ? `translate3d(0,${(-k * .2 * vh).toFixed(1)}px,0)` : ''; };
nav.forEach((b, i) => b.addEventListener('click', () => scrollTo({ top: top0 + segs[i].start + (i ? .5 : 0) * (segs[i].end - segs[i].start), behavior: reduce ? 'auto' : 'smooth' })));
addEventListener('scroll', scroll, { passive: true }); addEventListener('resize', () => { if (!(touch && innerWidth === vw)) { measure(); scroll(); } });
['pointerdown', 'touchstart'].forEach(e => addEventListener(e, () => { if (!unlocked) { unlocked = true; segs.forEach(s => unlock(s.video)); } }, { once: true, passive: true }));
canvasMode(); if (document.fonts) document.fonts.ready.then(measure); measure(); scroll(); requestAnimationFrame(tick);
if (G) { gsap.fromTo(stage, { clipPath: 'inset(7% 7% 7% 7%)' }, { clipPath: 'inset(0% 0% 0% 0%)', duration: 1.5, delay: .1, ease: 'expo.inOut', clearProps: 'clipPath' }); gsap.fromTo(stage, { '--z': 1.14 }, { '--z': 1, duration: 2.1, delay: .1, ease: 'expo.out' }); }

/* ---- pièces par couleur : six à la fois ---- */
const cards = $$('.k-pc'), hues = $$('.k-hues button');
hues.forEach(b => b.addEventListener('click', () => { hues.forEach(x => x.setAttribute('aria-pressed', String(x === b))); const c = b.dataset.c; let n = 0;
  cards.forEach(a => { a.hidden = !(c ? a.dataset.col.split(' ').includes(c) && n < 6 && ++n : a.hasAttribute('data-une')); });
  if (G) gsap.fromTo(cards.filter(a => !a.hidden), { opacity: 0, y: 18 }, { opacity: 1, y: 0, duration: .7, stagger: .05, ease: 'expo.out' }); if (window.ScrollTrigger) ScrollTrigger.refresh(); }));

/* ---- demande de devis : même envoi que la page Tarifs (functions/api/demande.js) ---- */
const form = $('.k-form'), t0 = Date.now();
if (form) {
  const gs = $$('.k-chips', form), pick = g => $$('button', g).findIndex(b => b.getAttribute('aria-pressed') === 'true');
  gs.forEach(g => { const bs = $$('button', g); bs.forEach(b => b.addEventListener('click', () => bs.forEach(x => x.setAttribute('aria-pressed', String(x === b))))); });
  const MSG = {
    recu_doc: tr('Merci, votre demande est bien arrivée. Un email vient de vous être envoyé avec le document à signer si vous acceptez ensuite le devis. Pensez à regarder dans les courriers indésirables.'),
    recu: tr('Merci, votre demande est bien arrivée. Un email de confirmation vient de vous être envoyé. Pensez à regarder dans les courriers indésirables.'),
    recu_sans_mail: tr('Merci, votre demande est bien arrivée. L\'email de confirmation n\'a pas pu partir : vérifiez votre adresse, nous vous répondrons à celle-ci.'),
    champs: tr('Merci d’indiquer votre nom et votre demande.'),
    email: tr('Merci d\'indiquer une adresse email valide.'),
    trop: tr('Trop de tentatives, merci de réessayer plus tard.'),
    panne: tr('Votre demande n\'a pas pu partir. Merci de réessayer dans un instant ou de nous écrire à gemsofrod@gmail.com.'),
  };
  const et = $('.k-etat', form), go = $('[type=submit]', form), val = n => form.elements[n].value.trim();
  form.addEventListener('submit', async ev => { ev.preventDefault();
    const bad = $$('[required]', form).filter(x => { const k = !x.value.trim() || !x.checkValidity(); x.setAttribute('aria-invalid', String(k)); return k; });
    if (bad.length) { et.textContent = bad.every(x => x.name === 'email') ? MSG.email : MSG.champs; bad[0].focus(); return; }
    go.disabled = true; et.textContent = tr('Envoi en cours…'); let r = {};
    try { const q = await fetch('/api/demande', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ nom: val('nom'), email: val('email'), pierre: val('pierre'), message: val('projet'),
      besoin: pick(gs[0]), budget: pick(gs[1]), lang: document.documentElement.lang.slice(0, 2), hp: val('gor_verif'), t: Date.now() - t0 }) }); r = await q.json(); } catch (e) { /* panne */ }
    go.disabled = false; et.textContent = MSG[r.code] || MSG.panne; if (r.ok) form.reset(); }); }

/* ---- sections : lignes qui montent, services, escalier de la méthode ---- */
if (!G || !window.ScrollTrigger) return;
gsap.registerPlugin(ScrollTrigger);
const see = (el, start, f) => ScrollTrigger.create({ trigger: el, start, once: true, onEnter: f });
$$('main [data-lines]').filter(h => !root.contains(h)).forEach(h => { gsap.set(h, { opacity: 0 }); see(h, 'top 88%', () => { gsap.set(h, { opacity: 1 }); gsap.fromTo(lines(h), { yPercent: 112 }, { yPercent: 0, duration: 1.1, stagger: .09, ease: 'expo.out', onComplete: () => plain(h) }); }); });
$$('main [data-fade]').filter(h => !root.contains(h)).forEach(p => gsap.fromTo(p, { opacity: 0, y: 16 }, { opacity: 1, y: 0, duration: 1, ease: 'expo.out', scrollTrigger: { trigger: p, start: 'top 90%', once: true } }));
const sv = $$('.k-svc'), st = c => $$('svg *', c).filter(x => x.getTotalLength);
sv.forEach(c => { gsap.set(c, { opacity: 0, y: 22 }); st(c).forEach(x => { const L = Math.ceil(x.getTotalLength()); x.style.strokeDasharray = L; x.style.strokeDashoffset = L; }); see(c, 'top 90%', () => { gsap.to(c, { opacity: 1, y: 0, duration: .9, ease: 'expo.out' }); gsap.to(st(c), { strokeDashoffset: 0, duration: 1.2, delay: .15, stagger: .06, ease: 'power2.inOut' }); }); });
if (matchMedia('(min-width: 861px)').matches) $$('.k-step').forEach((s, i) => gsap.fromTo(s, { y: 50 * (i + 1) }, { y: 0, ease: 'none', scrollTrigger: { trigger: '.k-steps', start: 'top 92%', end: 'top 34%', scrub: .5 } }));
addEventListener('load', () => ScrollTrigger.refresh());
})();
