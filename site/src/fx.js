/* Effets « écrin » sur tout le site (validés par Sébastien le 20/12/2026) : tout est construit avec ce qui est déjà sur la page. */
{
const calm = matchMedia('(prefers-reduced-motion: reduce)').matches;
const fine = matchMedia('(hover: hover) and (pointer: fine)').matches;

/* grain */
document.body.insertAdjacentHTML('beforeend', '<div class="fx-grain" aria-hidden="true"></div>');

/* or liquide sur les mots en italique des titres de section */
document.querySelectorAll('main h2').forEach(h => { if (h.querySelector('em')) h.classList.add('fx-or'); });

/* bandeau : les univers de la boutique (section Explorer), en deux lignes de sens opposés */
const cats = [...document.querySelectorAll('.x-cats a.x-c span:first-child')].map(s => s.textContent.trim());
const manif = document.querySelector('.x-manif');
if (cats.length && manif) {
  const half = Math.ceil(cats.length / 2);
  const esc = s => s.replace(/[&<>]/g, c => ({'&': '&amp;', '<': '&lt;', '>': '&gt;'}[c]));
  const run = list => { const one = [...list, 'Gems of Rod'].map(t => `<span>${esc(t)}</span><i>✦</i>`).join(''); return one + one + one + one; };
  manif.insertAdjacentHTML('afterend', `<section class="fx-band" aria-hidden="true"><div class="fx-track fx-l">${run(cats.slice(0, half))}</div><div class="fx-track fx-r">${run(cats.slice(half))}</div></section>`);
}

/* titres de section : montée depuis un masque, ligne par ligne */
const heads = [...document.querySelectorAll('main h2')].filter(h => !h.closest('.x-hero, .x-manif, .x-work'));
heads.forEach(h => {  /* les nœuds sont déplacés, pas recopiés : liens et boutons gardent leur comportement */
  const outer = document.createElement('span'), inner = document.createElement('span');
  outer.className = 'fx-mask'; outer.append(inner); inner.append(...h.childNodes); h.append(outer);
});
if (calm || !('IntersectionObserver' in window)) heads.forEach(h => h.classList.add('fx-in'));
else {
  const io = new IntersectionObserver(es => es.forEach(e => { if (e.isIntersecting) { e.target.classList.add('fx-in'); io.unobserve(e.target); } }), {rootMargin: '0px 0px -12% 0px'});
  heads.forEach(h => io.observe(h));
}

/* reflet doré qui suit la souris (ordinateur) */
const spots = document.querySelectorAll('.x-track .x-im, .x-fact, .card');
spots.forEach(c => c.classList.add('fx-spot'));
if (fine) spots.forEach(c => c.addEventListener('pointermove', e => {
  const r = c.getBoundingClientRect();
  c.style.setProperty('--mx', (e.clientX - r.left) + 'px');
  c.style.setProperty('--my', (e.clientY - r.top) + 'px');
}));
}
