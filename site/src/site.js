/* Gems of Rod : panier, menu, boutique et galerie. Aucune dépendance. */
{
const $ = s => document.querySelector(s);
const $$ = s => [...document.querySelectorAll(s)];
const ROOT = document.documentElement.dataset.root || '';
const CAT = window.GOR_CAT || {};
/* langue de la page : textes traduits (window.GOR_T, voir tools/i18n.py) et noms des pièces */
const LOC = document.documentElement.lang || 'fr';
const tr = window.tr || (s => s);
for (const [s, n] of Object.entries(window.GOR_NAMES || {})) if (CAT[s]) CAT[s].name = n;
const eur = new Intl.NumberFormat(LOC, {style: 'currency', currency: 'EUR'});
const esc = s => String(s).replace(/[&<>"']/g, c => ({'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c]));

/* panier : une ligne par article, quantité 1 (pièces uniques) */
let cart = [];
try { cart = JSON.parse(localStorage.getItem('gor-cart') || '[]').filter(s => CAT[s]); } catch (e) {}
let sold = new Set();  /* pièces déjà vendues : restent affichées, marquées « Vendue » */
const save = () => { try { localStorage.setItem('gor-cart', JSON.stringify(cart)); } catch (e) {} };

const SOLD_MSG = tr('Vendue avant votre paiement : cette pierre a trouvé preneur entre-temps.');
const BIN = '<svg viewBox="0 0 24 24" aria-hidden="true"><g class="lid"><path d="M4 6.5h16"/><path d="M9.5 6.5V4.8c0-.7.5-1.2 1.2-1.2h2.6c.7 0 1.2.5 1.2 1.2v1.7"/></g><path d="M6 6.5l.9 12.6c.1 1 .9 1.8 1.9 1.8h6.4c1 0 1.8-.8 1.9-1.8L18 6.5"/><path d="M10 10.5v6.5M14 10.5v6.5"/></svg>';
const line = s => { const p = CAT[s], v = sold.has(s); return `<div class="it${v ? ' gone' : ''}"><img src="${ROOT}${esc(p.img)}" alt="" loading="lazy"><div><b>${esc(p.name)}</b>${v ? `<em class="gone-msg">${SOLD_MSG}</em>` : ''}</div><div class="end"><span class="price">${v ? tr('Vendue') : eur.format(p.price)}</span><button class="rm" data-rm="${esc(s)}" aria-label="${esc(tr('Retirer du panier'))} : ${esc(p.name)}" title="${esc(tr('Retirer du panier'))}">${BIN}</button></div></div>`; };
function drawCart() {
  const c = $('#count');
  if (c) { c.textContent = cart.length || ''; c.dataset.n = cart.length; }
  const list = $('#cartList');
  if (!list) return;
  list.innerHTML = cart.length ? cart.map(line).join('') : '<p class="empty">' + tr('Votre panier est vide.') + '</p>';
  $('#total').textContent = eur.format(cart.filter(s => !sold.has(s)).reduce((a, s) => a + CAT[s].price, 0));
  $$('.add').forEach(b => { if (sold.has(b.dataset.slug)) return; const inCart = cart.includes(b.dataset.slug); b.classList.toggle('done', inCart); const t = inCart ? tr('Dans le panier') : (b.dataset.label || tr('Ajouter au panier')); if (b.classList.contains('ico')) { b.setAttribute('aria-label', t); b.title = t; } else b.textContent = t; });
}
function openCart(on) {
  $('#cart').classList.toggle('on', on); $('#veil').classList.toggle('on', on);
  $('#cart').setAttribute('aria-hidden', String(!on));
  if (on) $('#closeCart').focus();
}
let toastT;
function toast(t) { const el = $('#toast'); el.textContent = t; el.classList.add('on'); clearTimeout(toastT); toastT = setTimeout(() => el.classList.remove('on'), 2600); }

document.addEventListener('click', e => {
  const b = e.target.closest('.btn');
  if (b) {
    const r = b.getBoundingClientRect(), d = Math.max(r.width, r.height) * 2, sp = document.createElement('span');
    sp.className = 'ripple';
    sp.style.cssText = `width:${d}px;height:${d}px;left:${e.clientX - r.left - d / 2}px;top:${e.clientY - r.top - d / 2}px`;
    b.appendChild(sp); setTimeout(() => sp.remove(), 750);
  }
  const add = e.target.closest('.add');
  if (add) {
    e.preventDefault();
    const s = add.dataset.slug;
    if (sold.has(s)) { toast(tr('Cette pierre a déjà été vendue.')); return; }
    if (cart.includes(s)) { openCart(true); return; }
    cart.push(s); save(); drawCart();
    const c = $('#count'); c.classList.remove('pop'); void c.offsetWidth; c.classList.add('pop');
    toast(tr('Ajouté au panier : ') + CAT[s].name);
  }
  const rm = e.target.closest('[data-rm]');
  if (rm && !rm.disabled) { // la ligne glisse et se replie, puis le panier est redessiné
    rm.disabled = true; const it = rm.closest('.it'); it.style.height = it.offsetHeight + 'px'; void it.offsetWidth; it.classList.add('out');
    setTimeout(() => { cart = cart.filter(x => x !== rm.dataset.rm); save(); drawCart(); document.dispatchEvent(new Event('cartchange')); }, 380); }
  if (e.target.closest('.mnav a')) toggleMenu(false);
});
const toggleMenu = on => { $('#mnav').classList.toggle('on', on); $('#menuBtn').setAttribute('aria-expanded', String(on)); };
$('#menuBtn').addEventListener('click', () => toggleMenu(!$('#mnav').classList.contains('on')));
/* sélecteur de langue */
const langBtn = $('#langBtn'), langMenu = $('#langMenu');
const langOpen = on => { if (!langMenu) return; langMenu.hidden = !on; langBtn.setAttribute('aria-expanded', String(on)); };
if (langBtn) {
  langBtn.addEventListener('click', e => { e.stopPropagation(); langOpen(langMenu.hidden); });
  document.addEventListener('click', e => { if (!e.target.closest('.lang')) langOpen(false); });
}
$('#cartBtn').addEventListener('click', () => openCart(true));
$('#closeCart').addEventListener('click', () => openCart(false));
$('#veil').addEventListener('click', () => openCart(false));
document.addEventListener('keydown', e => { if (e.key === 'Escape') { openCart(false); toggleMenu(false); langOpen(false); } });
/* appels aux fonctions du site (absentes dans l'aperçu : réponse claire) */
async function api(path, body) {
  try {
    const r = await fetch(ROOT + 'api/' + path, body ? {method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify(body)} : {});
    const ct = r.headers.get('content-type') || '';
    if (!ct.includes('json')) return {offline: true};
    return Object.assign({httpOk: r.ok}, await r.json());
  } catch (e) { return {offline: true}; }
}

const T0 = Date.now();  // anti-spam : délai depuis l'affichage de la page
const bad = (el, on) => el && el.setAttribute('aria-invalid', on ? 'true' : 'false');
/* lettre d'information : formulaire en bas de chaque page et fenêtre d'invitation */
const NLK = 'gor-nl';  // 'ok' = inscrit ; sinon date du refus (la fenêtre revient 60 jours plus tard)
$$('form.nl').forEach(f => f.addEventListener('submit', async e => {
  e.preventDefault();
  const em = f.querySelector('.nl-email'), msg = f.querySelector('.nl-msg'), v = em.value.trim();
  const okMail = /^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(v);
  bad(em, !okMail);
  if (!okMail) { msg.textContent = tr('Merci d\'indiquer une adresse email valide.'); em.focus(); return; }
  if (!f.querySelector('.nl-ok').checked) { msg.textContent = tr('Merci de cocher la case d\'accord.'); return; }
  const r = await api('lettre', {email: v, consent: true, hp: f.querySelector('.nl-hp').value, t: Date.now() - T0});
  msg.textContent = r.offline ? tr('Aperçu : l\'inscription fonctionnera une fois le site en ligne.')
    : r.ok ? tr('Merci, vous êtes inscrit. À très bientôt.') : tr(r.error || 'Inscription impossible pour le moment.');
  if (r.ok) { f.reset(); try { localStorage.setItem(NLK, 'ok'); } catch (x) {} if (f.closest('#nlPop')) setTimeout(closePop, 2600); }
}));
const pop = $('#nlPop');
function closePop(remember) {
  if (!pop || pop.hidden) return;
  pop.classList.toggle('on', false);
  setTimeout(() => { pop.hidden = true; }, 500);
  if (remember) try { if (localStorage.getItem(NLK) !== 'ok') localStorage.setItem(NLK, String(Date.now())); } catch (x) {}
}
if (pop) {
  let seen = null; try { seen = localStorage.getItem(NLK); } catch (x) {}
  const fresh = !seen || (seen !== 'ok' && Date.now() - Number(seen) > 60 * 864e5);
  const inView = el => { const r = el.getBoundingClientRect(); return r.top < innerHeight && r.bottom > 0; };
  const busy = () => (document.getElementById('film') && !document.body.classList.contains('past-film')) || document.documentElement.classList.contains('x-intro-on') || ($('#cart') && $('#cart').getAttribute('aria-hidden') === 'false')
    || ($('#cookieNote') && !$('#cookieNote').hidden) || $$('.letter').some(inView);
  if (fresh && !$('#orderForm') && !$('#thanks')) {
    const t1 = Date.now();
    const tick = setInterval(() => {
      const far = scrollY > (document.documentElement.scrollHeight - innerHeight) * 0.45;
      if ((Date.now() - t1 > 25000 || far) && Date.now() - t1 > 6000 && !busy()) {
        clearInterval(tick); pop.hidden = false; requestAnimationFrame(() => pop.classList.add('on'));
      }
    }, 1000);
    $('#nlPopX').addEventListener('click', () => closePop(true));
    document.addEventListener('keydown', e => { if (e.key === 'Escape') closePop(true); });
  }
}

/* pièces déjà vendues en ligne */
function markSold(slugs) {
  slugs.forEach(s => sold.add(s));
  $$('.card').forEach(c => { const b = c.querySelector('.add'); if (b && sold.has(b.dataset.slug)) { c.classList.add('sold'); b.disabled = true; if (b.classList.contains('ico')) { b.setAttribute('aria-label', tr('Vendue')); b.title = tr('Vendue'); } else b.textContent = tr('Vendue'); } });
  $$('.g-st,.k-pc').forEach(c => { if ([...sold].some(s => c.getAttribute('href').replace(/\.html$/, '').endsWith('/' + s))) { c.classList.add('sold'); c.querySelector('small').textContent = tr('Vendue'); } });
  $$('.g-sl').forEach(c => { if ([...sold].some(s => c.dataset.href.endsWith('/' + s + '.html') || c.dataset.href.endsWith('/' + s))) c.dataset.price = tr('Vendue'); });
  $$('.buybar .add').forEach(b => { if (sold.has(b.dataset.slug)) { b.disabled = true; b.setAttribute('aria-label', tr('Vendue')); b.title = tr('Vendue'); } });
  $$('.info .add').forEach(b => { if (sold.has(b.dataset.slug)) { b.disabled = true; b.textContent = tr('Cette pièce est vendue'); const st = $('.info .stock'); if (st) { st.textContent = tr('Vendue'); st.classList.add('gone'); } } });
  $$('[data-qty]').forEach(q => { if (sold.has(q.dataset.qty)) { q.textContent = tr('Épuisé'); q.classList.add('gone'); } });
  drawCart(); drawSummary();
}
/* stock en direct : quantités restantes des articles en plusieurs exemplaires */
function showQty(rest) {
  $$('[data-qty]').forEach(q => { const n = rest[q.dataset.qty]; if (typeof n === 'number') { q.textContent = n > 0 ? tr('En stock : ') + n : tr('Épuisé'); q.classList.toggle('gone', n <= 0); } });
}
api('vendus').then(r => { if (r.restants) showQty(r.restants); if ((r.vendus || []).length) markSold(r.vendus); });

/* page de commande */
const form = $('#orderForm');
const SHIP = window.GOR_SHIP || {};
function drawSummary() {
  if (!form) return;
  const items = cart.filter(s => !sold.has(s)).map(s => CAT[s]);
  $('#sumList').innerHTML = cart.length ? cart.map(line).join('')
    : '<p class="empty">' + tr('Votre panier est vide.') + ' <a href="boutique">' + tr('Voir la boutique') + '</a></p>';
  const ship = SHIP[$('#f-pays').value];
  const sub = items.reduce((a, p) => a + p.price, 0);
  $('#sumShip').textContent = typeof ship === 'number' ? (ship ? eur.format(ship) : tr('Offerte')) : tr('À confirmer');
  $('#sumTotal').textContent = eur.format(sub + (typeof ship === 'number' ? ship : 0));
  $('#orderPay').disabled = !items.length;
}
if (form) {
  try { const saved = JSON.parse(localStorage.getItem('gor-client') || '{}'); for (const [k, v] of Object.entries(saved)) { const el = $('#f-' + k); if (el && k !== 'message') el.value = v; } } catch (e) {}
  /* client connecté : son adresse enregistrée remplit les champs encore vides ;
     sinon, une fenêtre propose de créer son compte (ou de se connecter) avant de commander */
  const fill = r => { const p = Object.assign({email: r.email}, r.profil || {});
    for (const [k, v] of Object.entries(p)) { const el = $('#f-' + k); if (el && v && (!el.value || k === 'pays')) el.value = v; } drawSummary(); };
  const ask = $('#acAsk'), askMsg = $('#acAskMsg'), t0 = Date.now();
  const ASK_MSG = {
    email: tr('Merci d\'indiquer une adresse email valide.'),
    mdp_court: tr('Le mot de passe doit compter au moins 10 caractères.'),
    identifiants: tr('Email ou mot de passe incorrect.'),
    non_verifie: tr('Votre adresse n\'est pas encore confirmée : nous venons de vous renvoyer l\'email de confirmation.'),
    bloque: tr('Trop d\'essais : par sécurité, réessayez dans une heure.'),
    trop: tr('Trop de tentatives, merci de réessayer dans une heure.'),
    mail_off: tr('L\'envoi d\'emails n\'est pas encore activé. Écrivez-nous pour ouvrir votre compte.'),
  };
  const askSay = (code, good) => { askMsg.textContent = ASK_MSG[code] || (/\s/.test(code || '') ? code : code ? tr('Une erreur est survenue. Réessayez dans un instant.') : ''); askMsg.classList.toggle('good', !!good); };
  function askClose() {
    if (!ask || ask.hidden) return;
    ask.classList.toggle('on', false); setTimeout(() => { ask.hidden = true; }, 350);
    try { sessionStorage.setItem('gor-acask', '1'); } catch (e) {}
    $('#f-prenom').focus();
  }
  function askOpen() {
    let seen = false; try { seen = !!sessionStorage.getItem('gor-acask'); } catch (e) {}
    if (!ask || seen || !cart.length) return;
    ask.hidden = false; requestAnimationFrame(() => ask.classList.toggle('on', true));
    const em = $('#f-email').value; if (em) { $('#acAskEmail').value = em; $('#acAskLEmail').value = em; }
    setTimeout(() => $('#acAskEmail').focus(), 60);
  }
  api('compte', {action: 'moi'}).then(r => { if (r.code === 'connecte') fill(r); else if (r.code === 'anonyme') askOpen(); });
  if (ask) {
    const busy = (f, on) => { f.querySelector('[type=submit]').disabled = on; };
    $('#acAskX').addEventListener('click', askClose);
    $('#acAskSkip').addEventListener('click', askClose);
    ask.addEventListener('click', e => { if (e.target === ask) askClose(); });
    document.addEventListener('keydown', e => { if (e.key === 'Escape') askClose(); });
    $('#acAskSwap').addEventListener('click', () => {
      const toLog = !$('#acAskSign').hidden;
      $('#acAskSign').hidden = toLog; $('#acAskLog').hidden = !toLog; askSay('');
      $('#acAskSwap').textContent = toLog ? tr('Créer un compte') : tr('J\'ai déjà un compte');
      $(toLog ? '#acAskLEmail' : '#acAskEmail').focus();
    });
    $('#acAskSign').addEventListener('submit', async e => {
      e.preventDefault(); const f = e.currentTarget;
      const email = $('#acAskEmail').value.trim(), password = $('#acAskPw').value, prenom = $('#acAskPrenom').value.trim();
      if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email)) { askSay('email'); return; }
      if (password.length < 10) { askSay('mdp_court'); return; }
      busy(f, true);
      const r = await api('compte', {action: 'inscription', email, password, prenom, lang: LOC.slice(0, 2), hp: $('#acAskHp').value, t: Date.now() - t0});
      busy(f, false);
      if (r.code !== 'verif_envoye') { askSay(r.offline ? tr('Aperçu : les comptes fonctionneront une fois le site en ligne.') : r.code); return; }
      $('#f-email').value = email; if (prenom && !$('#f-prenom').value) $('#f-prenom').value = prenom;
      askSay(tr('Votre compte est créé : confirmez-le plus tard avec le lien reçu par email. Vous pouvez commander dès maintenant.'), true);
      f.hidden = true; $('#acAskSwap').hidden = true; $('#acAskSkip').textContent = tr('Continuer ma commande');
    });
    $('#acAskLog').addEventListener('submit', async e => {
      e.preventDefault(); const f = e.currentTarget; busy(f, true);
      const r = await api('compte', {action: 'connexion', email: $('#acAskLEmail').value.trim(), password: $('#acAskLPw').value, lang: LOC.slice(0, 2)});
      busy(f, false);
      if (r.code !== 'connecte') { askSay(r.offline ? tr('Aperçu : les comptes fonctionneront une fois le site en ligne.') : r.code); return; }
      $('#acAskLPw').value = '';
      const me = await api('compte', {action: 'moi'}); if (me.code === 'connecte') fill(me);
      askClose();
    });
  }
  $('#f-pays').addEventListener('change', drawSummary);
  document.addEventListener('cartchange', drawSummary);
  form.addEventListener('submit', async e => {
    e.preventDefault();
    const msg = $('#orderMsg'), btn = $('#orderPay');
    const customer = {};
    ['prenom', 'nom', 'email', 'telephone', 'adresse', 'complement', 'code_postal', 'ville', 'pays', 'message'].forEach(k => customer[k] = $('#f-' + k).value.trim());
    const req = ['prenom', 'nom', 'email', 'adresse', 'code_postal', 'ville'];
    req.forEach(k => bad($('#f-' + k), !customer[k] || (k === 'email' && !/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(customer.email))));
    const need = req.find(k => !customer[k]);
    if (need) { msg.textContent = tr('Merci de compléter tous les champs obligatoires.'); $('#f-' + need).focus(); return; }
    if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(customer.email)) { msg.textContent = tr('Merci d\'indiquer une adresse email valide.'); $('#f-email').focus(); return; }
    if (!$('#f-cgv').checked) { msg.textContent = tr('Merci d\'accepter les conditions générales de vente.'); return; }
    try { const {message, ...keep} = customer; localStorage.setItem('gor-client', JSON.stringify(keep)); } catch (e) {}
    btn.disabled = true; btn.textContent = tr('Préparation du paiement…'); msg.textContent = '';
    const r = await api('checkout', {items: cart.filter(s => !sold.has(s)), customer, cgv: true, lang: LOC, hp: $('#f-hp').value, t: Date.now() - T0});
    if (r.url && /^https:\/\/([a-z0-9-]+\.)*sumup\.com\//.test(r.url)) { location.href = r.url; return; }
    btn.disabled = false; btn.textContent = tr('Payer par carte');
    msg.textContent = r.offline ? tr('Aperçu : le paiement SumUp sera actif une fois le site en ligne. Votre formulaire est bien rempli.') : tr(r.error || 'Le paiement n\'a pas pu être préparé.');
    if (r.sold) markSold([r.sold]);
  });
  drawSummary();
}

/* page de remerciement */
const thanks = $('#thanks');
if (thanks) {
  const ref = new URLSearchParams(location.search).get('commande');
  const show = r => {
    const m = $('#thanksMsg');
    if (r.offline || !ref) { m.textContent = tr('Aucune commande à afficher.'); return; }
    if (r.status === 'PAYEE') {
      m.textContent = tr('Votre commande {ref} est confirmée et payée. Un email de confirmation vient de vous être envoyé ; vous recevrez le numéro de suivi Colissimo dès l\'expédition.').replace('{ref}', r.ref);
      $('#thanksList').innerHTML = r.items.map(i => `<div class="it"><b>${esc(i.name)}</b><span class="price">${eur.format(i.price)}</span></div>`).join('')
        + `<div class="sumrow"><span>${tr('Livraison')}</span><span>${r.shipping ? eur.format(r.shipping) : tr('Offerte')}</span></div><div class="sumrow total"><span>${tr('Total payé')}</span><b>${eur.format(r.total)}</b></div>`;
      const paid = new Set(r.items.map(i => i.slug)); cart = cart.filter(s => !paid.has(s)); save(); drawCart();
    } else if (r.status === 'EN_ATTENTE') {
      m.textContent = tr('Votre paiement est en cours de confirmation par SumUp…'); setTimeout(() => api('commande?ref=' + encodeURIComponent(ref)).then(show), 3000);
    } else if (r.status === 'DEJA_VENDUE') {
      markSold(r.sold);
      const names = r.items.filter(i => r.sold.includes(i.slug)).map(i => '« ' + ((window.GOR_NAMES || {})[i.slug] || i.name) + ' »').join(', ');
      m.textContent = (r.sold.length > 1 ? tr('Nous sommes désolés : {noms} ont été vendues à un autre client juste avant votre paiement. Votre paiement a été annulé et rien n\'a été débité.')
        : tr('Nous sommes désolés : {noms} a été vendue à un autre client juste avant votre paiement. Votre paiement a été annulé et rien n\'a été débité.')).replace('{noms}', names);
    } else if (r.status === 'PAYEE_DEJA_VENDUE') {
      markSold(r.sold);
      m.textContent = tr('Nous sommes désolés : une pierre de votre commande a été vendue à un autre client quelques instants avant votre paiement. Vous serez remboursé intégralement et nous vous contactons par email dans les plus brefs délais.');
    } else if (r.status === 'ECHOUEE' || r.status === 'EXPIREE') {
      m.textContent = tr('Le paiement n\'a pas abouti et rien n\'a été débité. Votre panier est intact : vous pouvez réessayer.');
    } else m.textContent = tr(r.error || 'Commande introuvable.');
  };
  api('commande?ref=' + encodeURIComponent(ref || '')).then(show);
}

/* boutique : filtres et tri */
const grid = $('#shopGrid');
if (grid) {
  const cards = $$('#shopGrid .card');
  let cat = 'all', col = 'all';
  const fromHash = () => { const h = location.hash.slice(1); if (h && $$('.chip[data-f]').some(c => c.dataset.f === h)) cat = h; };
  const apply = () => {
    const sort = $('#sort').value;
    const vis = cards.filter(c => (cat === 'all' || c.dataset.cat === cat) && (col === 'all' || (c.dataset.col || '').split(' ').includes(col)));
    vis.sort((a, b) => sort === 'prix-asc' ? a.dataset.price - b.dataset.price
      : sort === 'prix-desc' ? b.dataset.price - a.dataset.price
      : a.dataset.name.localeCompare(b.dataset.name, LOC));
    cards.forEach(c => { c.hidden = !vis.includes(c); });
    vis.forEach(c => grid.appendChild(c));
    $$('.chip[data-f]').forEach(c => c.setAttribute('aria-pressed', String(c.dataset.f === cat)));
    $$('.chip[data-c]').forEach(c => c.setAttribute('aria-pressed', String(c.dataset.c === col)));
    $('#shopCount').textContent = (vis.length > 1 ? tr('{n} pièces') : tr('{n} pièce')).replace('{n}', vis.length);
  };
  $$('.chip[data-c]').forEach(c => c.addEventListener('click', () => { col = c.dataset.c; apply(); }));
  $$('.chip[data-f]').forEach(c => c.addEventListener('click', () => {
    cat = c.dataset.f;
    try { history.replaceState(null, '', cat === 'all' ? location.pathname : '#' + cat); } catch (e) {}
    apply();
  }));
  $('#sort').addEventListener('change', apply);
  window.addEventListener('hashchange', () => { fromHash(); apply(); });
  fromHash(); apply();
}

/* fiche produit : galerie */
const slides = $('#slides');
if (slides) {
  const imgs = $$('#slides img'), th = $$('.thumbs button');
  const go = i => { i = (i + imgs.length) % imgs.length; slides.scrollTo({left: i * slides.clientWidth, behavior: 'smooth'}); };
  const cur = () => Math.round(slides.scrollLeft / Math.max(1, slides.clientWidth));
  const mark = () => th.forEach((b, i) => b.setAttribute('aria-current', String(i === cur())));
  slides.addEventListener('scroll', () => requestAnimationFrame(mark), {passive: true});
  th.forEach((b, i) => b.addEventListener('click', () => go(i)));
  const pv = $('#prev'), nx = $('#next');
  if (pv) pv.addEventListener('click', () => go(cur() - 1));
  if (nx) nx.addEventListener('click', () => go(cur() + 1));
  slides.addEventListener('keydown', e => { if (e.key === 'ArrowLeft') go(cur() - 1); if (e.key === 'ArrowRight') go(cur() + 1); if (e.key === 'Enter') lightbox(imgs, cur()); });
  mark();
  imgs.forEach((im, i) => im.addEventListener('click', () => lightbox(imgs, i)));
  const zb = $('#zoomBtn'); if (zb) zb.addEventListener('click', () => lightbox(imgs, cur()));
}

/* photos en plein écran : glisser pour changer, pincer, double-toucher ou molette pour zoomer */
function lightbox(imgs, start) {
  const n = imgs.length, lb = document.createElement('div');
  lb.className = 'lb'; lb.setAttribute('role', 'dialog'); lb.setAttribute('aria-modal', 'true'); lb.setAttribute('aria-label', tr('Photos en plein écran'));
  const ico = id => { const b = $(id); return b ? b.innerHTML : ''; };
  lb.innerHTML = `<div class="lb-stage"><div class="lb-track">${imgs.map(im => `<div class="lb-s"><img src="${esc(im.dataset.hd || im.currentSrc || im.src)}" alt="${esc(im.alt)}" draggable="false"></div>`).join('')}</div></div>
<button class="icon-btn lb-x" aria-label="${esc(tr('Fermer'))}">${ico('#closeCart') || '×'}</button>${n > 1 ? `<button class="icon-btn lb-p" aria-label="${esc(tr('Photo précédente'))}">${ico('#prev')}</button><button class="icon-btn lb-n" aria-label="${esc(tr('Photo suivante'))}">${ico('#next')}</button><span class="lb-c"></span>` : ''}<span class="lb-h">${esc(tr('Pincez ou touchez deux fois pour zoomer'))}</span>`;
  document.body.appendChild(lb); document.documentElement.classList.add('lb-on');
  const stage = lb.querySelector('.lb-stage'), track = lb.querySelector('.lb-track'), cnt = lb.querySelector('.lb-c');
  const ims = [...lb.querySelectorAll('.lb-s img')], back = document.activeElement;
  let i = start, s = 1, x = 0, y = 0, pinch = null, drag = null, lastTap = 0;
  const pts = new Map(), im = () => ims[i];
  const put = () => { im().style.transform = `translate(${x}px,${y}px) scale(${s})`; lb.classList.toggle('zoomed', s > 1.01); };
  const clampXY = () => { const r = im(), mx = Math.max(0, (r.clientWidth * s - stage.clientWidth) / 2), my = Math.max(0, (r.clientHeight * s - stage.clientHeight) / 2);
    x = Math.min(mx, Math.max(-mx, x)); y = Math.min(my, Math.max(-my, y)); };
  const center = (cx, cy) => { const b = stage.getBoundingClientRect(); return [cx - b.left - b.width / 2, cy - b.top - b.height / 2]; };
  const zoomAt = (s2, px, py) => { s2 = Math.min(5, Math.max(1, s2)); x = px - (px - x) * s2 / s; y = py - (py - y) * s2 / s; s = s2; if (s <= 1.01) { s = 1; x = y = 0; } clampXY(); put(); };
  const show = (anim = true) => { ims.forEach(m => { m.style.transform = ''; }); s = 1; x = y = 0; lb.classList.remove('zoomed');
    track.style.transition = anim ? 'transform .38s cubic-bezier(.2,.7,.2,1)' : 'none'; track.style.transform = `translateX(${-i * 100}%)`; if (cnt) cnt.textContent = `${i + 1} / ${n}`; };
  const goTo = k => { i = Math.min(n - 1, Math.max(0, k)); show(); };
  const close = () => { lb.parentNode && lb.parentNode.removeChild(lb); document.documentElement.classList.remove('lb-on'); document.removeEventListener('keydown', key); if (back && back.focus) back.focus(); };
  const key = e => { if (e.key === 'Escape') close(); if (e.key === 'ArrowLeft') goTo(i - 1); if (e.key === 'ArrowRight') goTo(i + 1); };
  document.addEventListener('keydown', key);
  lb.querySelector('.lb-x').addEventListener('click', close);
  if (n > 1) { lb.querySelector('.lb-p').addEventListener('click', () => goTo(i - 1)); lb.querySelector('.lb-n').addEventListener('click', () => goTo(i + 1)); }
  stage.addEventListener('pointerdown', e => {
    stage.setPointerCapture(e.pointerId); pts.set(e.pointerId, [e.clientX, e.clientY]);
    if (pts.size === 2) { const [a, b] = [...pts.values()]; pinch = {d: Math.hypot(a[0] - b[0], a[1] - b[1]) || 1, s, x, y, c: center((a[0] + b[0]) / 2, (a[1] + b[1]) / 2)}; drag = null; }
    else if (pts.size === 1) drag = {sx: e.clientX, sy: e.clientY, x, y, t: Date.now(), moved: false};
  });
  stage.addEventListener('pointermove', e => {
    if (!pts.has(e.pointerId)) return; pts.set(e.pointerId, [e.clientX, e.clientY]);
    if (pinch && pts.size === 2) { const [a, b] = [...pts.values()], d = Math.hypot(a[0] - b[0], a[1] - b[1]), c = center((a[0] + b[0]) / 2, (a[1] + b[1]) / 2);
      const s2 = Math.min(5, Math.max(1, pinch.s * d / pinch.d)); s = s2; x = c[0] - (pinch.c[0] - pinch.x) * s2 / pinch.s; y = c[1] - (pinch.c[1] - pinch.y) * s2 / pinch.s; clampXY(); put(); return; }
    if (!drag) return; const dx = e.clientX - drag.sx, dy = e.clientY - drag.sy;
    if (Math.abs(dx) + Math.abs(dy) > 8) drag.moved = true;
    if (s > 1) { x = drag.x + dx; y = drag.y + dy; clampXY(); put(); }
    else if (n > 1) { track.style.transition = 'none'; track.style.transform = `translateX(calc(${-i * 100}% + ${dx}px))`; }
  });
  const up = e => {
    if (!pts.has(e.pointerId)) return; pts.delete(e.pointerId);
    if (pinch) { if (pts.size < 2) { pinch = null; drag = null; if (s <= 1.01) show(false); } return; }
    if (!drag) return; const dx = e.clientX - drag.sx, d = drag; drag = null;
    if (!d.moved && Date.now() - d.t < 300) {
      const [px, py] = center(e.clientX, e.clientY);
      if (e.pointerType === 'mouse' || Date.now() - lastTap < 320) { lastTap = 0; zoomAt(s > 1.01 ? 1 : 2.6, px, py); }
      else lastTap = Date.now();
      return;
    }
    if (s <= 1.01 && n > 1) { if (dx < -60) goTo(i + 1); else if (dx > 60) goTo(i - 1); else show(); }
  };
  stage.addEventListener('pointerup', up); stage.addEventListener('pointercancel', up);
  stage.addEventListener('wheel', e => { e.preventDefault(); const [px, py] = center(e.clientX, e.clientY); zoomAt(s * (e.deltaY < 0 ? 1.18 : 1 / 1.18), px, py); }, {passive: false});
  show(false); lb.querySelector('.lb-x').focus();
}

/* fiche produit : barre d'achat qui reste visible sur téléphone */
const buybar = $('#buybar'), buyMain = $('.info .buy');
if (buybar && buyMain && 'IntersectionObserver' in window) {
  new IntersectionObserver(([en]) => { const on = !en.isIntersecting && en.boundingClientRect.top < 0;
    buybar.classList.toggle('on', on); buybar.setAttribute('aria-hidden', String(!on)); buybar.querySelector('.add').tabIndex = on ? 0 : -1; }).observe(buyMain);
}

drawCart();
}

/* bandeau d'information : aucun cookie, mesure d'audience sans cookie (affiché une fois) */
(() => {
  const note = document.getElementById('cookieNote');
  if (!note) return;
  let seen = false;
  try { seen = !!localStorage.getItem('gor-info'); } catch (e) {}
  if (seen) return;
  note.hidden = false;
  document.getElementById('cookieOk').addEventListener('click', () => { note.hidden = true; try { localStorage.setItem('gor-info', '1'); } catch (e) {} });
})();
