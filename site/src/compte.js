/* Gems of Rod : espace client (page compte). Parle à /api/compte ; les messages viennent
   sous forme de codes et sont traduits ici, dans la langue de la page. */
{
const $ = s => document.querySelector(s);
const tr = window.tr || (s => s);
const ROOT = document.documentElement.dataset.root || '';
const LOC = document.documentElement.lang || 'fr';
const LANG = LOC.slice(0, 2);
const eur = new Intl.NumberFormat(LOC, {style: 'currency', currency: 'EUR'});
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c]));
const t0 = Date.now();

const MSG = {
  verif_envoye: tr('Merci. Un email de confirmation vient de vous être envoyé : touchez le lien qu\'il contient pour ouvrir votre compte. Pensez à regarder dans les courriers indésirables.'),
  oubli_envoye: tr('Si un compte existe à cette adresse, un email vient de vous être envoyé avec un lien valable une heure.'),
  verifie: tr('Votre adresse est confirmée : bienvenue dans votre compte.'),
  mdp_change: tr('Votre nouveau mot de passe est enregistré.'),
  enregistre: tr('Votre adresse est enregistrée.'),
  deconnecte: tr('Vous êtes déconnecté.'),
  supprime: tr('Votre compte a été supprimé.'),
  email: tr('Merci d\'indiquer une adresse email valide.'),
  mdp_court: tr('Le mot de passe doit compter au moins 10 caractères.'),
  identifiants: tr('Email ou mot de passe incorrect.'),
  non_verifie: tr('Votre adresse n\'est pas encore confirmée : nous venons de vous renvoyer l\'email de confirmation.'),
  lien_perime: tr('Ce lien n\'est plus valable. Demandez-en un nouveau.'),
  bloque: tr('Trop d\'essais : par sécurité, réessayez dans une heure.'),
  trop: tr('Trop de tentatives, merci de réessayer dans une heure.'),
  mail_off: tr('L\'envoi d\'emails n\'est pas encore activé. Écrivez-nous pour ouvrir votre compte.'),
  anonyme: tr('Votre session a expiré : merci de vous reconnecter.'),
  indisponible: tr('Les comptes clients seront ouverts très bientôt.'),
  offline: tr('Aperçu : les comptes fonctionneront une fois le site en ligne.'),
};
const ERR = tr('Une erreur est survenue. Réessayez dans un instant.');
const STATUS = {PAYEE: tr('Payée'), PAYEE_DEJA_VENDUE: tr('Remboursement en cours')};

async function call(action, data = {}) {
  try {
    const r = await fetch(ROOT + 'api/compte', {method: 'POST', credentials: 'same-origin',
      headers: {'Content-Type': 'application/json'}, body: JSON.stringify({action, lang: LANG, ...data})});
    if (!(r.headers.get('content-type') || '').includes('json')) return {code: 'offline'};
    return await r.json();
  } catch (e) { return {code: 'offline'}; }
}
function say(code, good) {
  const m = $('#acMsg');
  m.textContent = MSG[code] || (code ? ERR : '');
  m.classList.toggle('good', !!good);
  if (m.textContent) m.scrollIntoView({block: 'nearest', behavior: 'smooth'});
}
const BOXES = ['acLogin', 'acSignup', 'acForgot', 'acReset', 'acSpace'];
function show(id) {
  for (const b of BOXES) $('#' + b).hidden = b !== id;
  $('#acLead').hidden = id === 'acSpace';
}
function busy(form, on) { const b = form.querySelector('[type=submit]'); if (b) b.disabled = on; }

function drawOrders(list) {
  const box = $('#acOrders');
  if (!list || !list.length) { box.innerHTML = '<p class="empty">' + esc(tr('Aucune commande pour le moment.')) + ' <a href="boutique">' + esc(tr('Voir la boutique')) + '</a></p>'; return; }
  box.innerHTML = list.map(o => {
    const d = new Date(o.date);
    return `<div class="ac-order"><div class="ac-oh"><b>${esc(o.ref)}</b><span>${isNaN(d) ? '' : esc(d.toLocaleDateString(LOC))}</span><span class="ac-st">${esc(STATUS[o.status] || o.status)}</span></div>`
      + o.items.map(i => `<div class="sumrow"><span>${esc((window.GOR_NAMES || {})[i.slug] || i.name)}</span><span>${eur.format(i.price)}</span></div>`).join('')
      + `<div class="sumrow"><span>${esc(tr('Livraison'))}</span><span>${o.shipping ? eur.format(o.shipping) : esc(tr('Offerte'))}</span></div>`
      + `<div class="sumrow total"><span>${esc(tr('Total payé'))}</span><b>${eur.format(o.total)}</b></div></div>`;
  }).join('');
}
function drawSpace(r) {
  const p = r.profil || {};
  $('#acHello').textContent = p.prenom ? tr('Bonjour {prenom}').replace('{prenom}', p.prenom) : tr('Bienvenue');
  $('#acWho').textContent = r.email || '';
  for (const k of ['prenom', 'nom', 'telephone', 'adresse', 'complement', 'code_postal', 'ville', 'pays']) { const el = $('#ap-' + k); if (el) el.value = p[k] || ''; }
  drawOrders(r.commandes);
  show('acSpace');
}
async function loadSpace(code) {
  const r = await call('moi');
  if (r.code === 'connecte') { drawSpace(r); if (code) say(code, true); return true; }
  show('acLogin'); if (r.code === 'offline' || r.code === 'indisponible') say(r.code);
  return false;
}

document.addEventListener('click', e => {
  const go = e.target.closest('[data-go]');
  if (go) { show(go.dataset.go); say(''); const f = $('#' + go.dataset.go + ' input:not([tabindex="-1"])'); if (f) f.focus(); }
});

$('#acLogin').addEventListener('submit', async e => {
  e.preventDefault(); const f = e.currentTarget; busy(f, true);
  const r = await call('connexion', {email: $('#acLoginEmail').value.trim(), password: $('#acLoginPw').value});
  busy(f, false);
  if (r.code === 'connecte') { $('#acLoginPw').value = ''; await loadSpace(); say(''); } else say(r.code);
});
$('#acSignup').addEventListener('submit', async e => {
  e.preventDefault(); const f = e.currentTarget;
  const email = $('#acSignEmail').value.trim(), password = $('#acSignPw').value;
  if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email)) { say('email'); return; }
  if (password.length < 10) { say('mdp_court'); return; }
  busy(f, true);
  const r = await call('inscription', {email, password, prenom: $('#acSignPrenom').value.trim(), hp: $('#acHp').value, t: Date.now() - t0});
  busy(f, false);
  if (r.code === 'verif_envoye') { f.reset(); show('acLogin'); say(r.code, true); } else say(r.code);
});
$('#acForgot').addEventListener('submit', async e => {
  e.preventDefault(); const f = e.currentTarget; busy(f, true);
  const r = await call('oubli', {email: $('#acForgotEmail').value.trim()});
  busy(f, false); say(r.code, r.code === 'oubli_envoye');
});
$('#acReset').addEventListener('submit', async e => {
  e.preventDefault(); const f = e.currentTarget, password = $('#acResetPw').value;
  if (password.length < 10) { say('mdp_court'); return; }
  busy(f, true);
  const r = await call('reinit', {token: new URLSearchParams(location.search).get('reinit') || '', password});
  busy(f, false);
  if (r.code === 'mdp_change') { history.replaceState(null, '', location.pathname); await loadSpace('mdp_change'); } else say(r.code);
});
$('#acProfile').addEventListener('submit', async e => {
  e.preventDefault(); const f = e.currentTarget, profil = {};
  for (const k of ['prenom', 'nom', 'telephone', 'adresse', 'complement', 'code_postal', 'ville', 'pays']) profil[k] = $('#ap-' + k).value.trim();
  busy(f, true);
  const r = await call('profil', {profil});
  busy(f, false);
  if (r.code === 'enregistre') { say('enregistre', true); if (profil.prenom) $('#acHello').textContent = tr('Bonjour {prenom}').replace('{prenom}', profil.prenom); }
  else { say(r.code); if (r.code === 'anonyme') show('acLogin'); }
});
$('#acLogout').addEventListener('click', async () => { await call('deconnexion'); show('acLogin'); say('deconnecte', true); });
$('#acDelete').addEventListener('submit', async e => {
  e.preventDefault(); const f = e.currentTarget;
  if (!confirm(tr('Supprimer définitivement votre compte ?'))) return;
  busy(f, true);
  const r = await call('supprimer', {password: $('#acDelPw').value});
  busy(f, false);
  if (r.code === 'supprime') { $('#acDelPw').value = ''; show('acLogin'); say('supprime', true); } else say(r.code);
});

/* liens reçus par email : ?verif=… (confirmer l'adresse) ou ?reinit=… (nouveau mot de passe) */
(async () => {
  const q = new URLSearchParams(location.search);
  if (q.get('reinit')) { show('acReset'); $('#acResetPw').focus(); return; }
  if (q.get('verif')) {
    const r = await call('verif', {token: q.get('verif')});
    history.replaceState(null, '', location.pathname);
    if (r.code === 'verifie') { await loadSpace('verifie'); return; }
    show('acLogin'); say(r.code); return;
  }
  await loadSpace();
})();
}
