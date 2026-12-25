/* Demande de devis de la page « Faire tailler une pierre » : même envoi que la page Tarifs (functions/api/demande.js). */
(() => {
const f = document.getElementById('xDem'); if (!f) return;
const tr = window.tr || (s => s), t0 = Date.now(), v = n => f.elements[n].value.trim(), rep = f.querySelector('.msg'), go = f.querySelector('[type=submit]');
const MSG = {
  recu_doc: tr('Merci, votre demande est bien arrivée. Un email vient de vous être envoyé avec le document à signer si vous acceptez ensuite le devis. Pensez à regarder dans les courriers indésirables.'),
  recu_sans_mail: tr('Merci, votre demande est bien arrivée. L\'email de confirmation n\'a pas pu partir : vérifiez votre adresse, nous vous répondrons à celle-ci.'),
  champs: tr('Merci d\'indiquer votre nom et votre pierre.'),
  email: tr('Merci d\'indiquer une adresse email valide.'),
  trop: tr('Trop de tentatives, merci de réessayer plus tard.'),
  panne: tr('Votre demande n\'a pas pu partir. Merci de réessayer dans un instant ou de nous écrire à gemsofrod@gmail.com.'),
};
f.addEventListener('submit', async ev => {
  ev.preventDefault();
  const bad = [...f.querySelectorAll('[required]')].filter(x => { const k = !x.value.trim() || !x.checkValidity(); x.setAttribute('aria-invalid', String(k)); return k; });
  rep.classList.remove('good');
  if (bad.length) { rep.textContent = bad[0].name === 'email' ? MSG.email : MSG.champs; bad[0].focus(); return; }
  go.disabled = true; rep.textContent = tr('Envoi en cours…');
  let r = {};
  try {
    const q = await fetch('/api/demande', {method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify({
      nom: v('nom'), email: v('email'), telephone: v('telephone'), pierre: v('pierre'), brut: v('brut'), message: v('message'),
      besoin: +v('besoin'), lang: document.documentElement.lang.slice(0, 2), hp: v('gor_verif'), t: Date.now() - t0})});
    r = await q.json();
  } catch (e) {}
  go.disabled = false; rep.textContent = MSG[r.code] || MSG.panne; rep.classList.toggle('good', !!r.ok);
  if (r.ok) f.reset();
});
})();
