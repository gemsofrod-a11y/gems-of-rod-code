/* Simulateur de tarif (page Tarifs) : estimation indicative d'après site/data/tarifs.json.
   Prix de taille = forfait de la tranche + supplément × (poids − début de la tranche). */
(() => {
const T = JSON.parse(document.getElementById('xSimData').textContent), S = T.simulateur;
const $ = id => document.getElementById(id);
const LOC = document.documentElement.lang || 'fr', tr = window.tr || (s => s);
const eur = v => new Intl.NumberFormat(LOC, {style: 'currency', currency: 'EUR', maximumFractionDigits: 0}).format(Math.round(v));
const num = el => parseFloat(String(el.value).replace(',', '.'));
const f = $('xSim');
const cat = () => $('sPierre').value === 'autre' ? +$('sCat').value : +$('sPierre').selectedOptions[0].dataset.c;
function taille(c, w) {
  const C = T.categories[c - 1], tr = S.tranches;
  let i = w <= tr[1] ? 0 : w <= tr[2] ? 1 : w <= tr[3] ? 2 : 3;
  if (C.prix[i] == null) return null;              // émeraude > 10 ct : sur devis
  return C.prix[i] + (i ? C.sup * (w - tr[i]) : 0);
}
// griffes : moins de 5 mm | 5 à 10 mm | plus de 10 mm ; clos : moins de 8 mm | 8 mm et plus
function range(tab, mm) { const k = tab.findIndex(([max], i) => max == null || (i === 0 ? mm < max : mm <= max)); return tab[k].slice(1); }
function calc() {
  const pr = S.prestations.find(p => p[0] === $('sPrest').value), lignes = [];
  let lo = 0, hi = 0, devis = false;
  const needW = pr[2] != null;
  f.querySelectorAll('.sW').forEach(el => el.hidden = !needW);
  f.querySelectorAll('.sStone').forEach(el => el.hidden = pr[0] === 'aucune' || pr[0] === 'reparation');
  $('sCatWrap').hidden = $('sPierre').value !== 'autre' || !needW;
  $('sUrgWrap').hidden = pr[0] === 'aucune';
  const w = num($('sPoids'));
  if (needW) {
    if (!(w > 0)) { out([], 0, 0, false, tr('Indiquez le poids de la pierre taillée (en carats).')); return; }
    const c = cat(), base = taille(c, w);
    if (base == null) devis = true;
    else {
      let v = base * pr[2];
      lignes.push([`${pr[1]} — ${T.categories[c - 1].nom.toLowerCase()}, ${w.toLocaleString(LOC)} ct`, eur(v)]);
      if ($('sUrg').checked) { lignes.push([tr('Urgence (moins de 5 jours ouvrés)'), '+ ' + eur(v * S.urgence)]); v *= 1 + S.urgence; }
      lo += v; hi += v;
    }
  } else if (pr[0] === 'reparation') {
    let [a, b] = S.reparation;
    lignes.push([pr[1] + tr(', selon l’état'), eur(a) + tr(' à ') + eur(b)]);
    if ($('sUrg').checked) { lignes.push([tr('Urgence (moins de 5 jours ouvrés)'), '+ 50 %']); a *= 1.5; b *= 1.5; }
    lo += a; hi += b;
  }
  if ($('sPhoto').checked) { lignes.push([tr('Photographie HD de la pierre'), eur(S.photo)]); lo += S.photo; hi += S.photo; }
  if ($('sCert').checked) { lignes.push([tr('Certificat d’authenticité'), eur(S.certificat)]); lo += S.certificat; hi += S.certificat; }
  const st = $('sSerti').value; $('sMmWrap').hidden = st === 'aucun';
  if (st !== 'aucun') {
    const mm = num($('sMm'));
    if (!(mm > 0)) { out(lignes, lo, hi, devis, tr('Indiquez la taille de la pierre à sertir (en mm).')); return; }
    const [a, b] = range(S[st], mm);
    lignes.push([(st === 'griffes' ? tr('Serti griffes, pierre de {mm} mm (main d’œuvre)') : tr('Serti clos, pierre de {mm} mm (main d’œuvre)')).replace('{mm}', mm.toLocaleString(LOC)), eur(a) + tr(' à ') + eur(b)]);
    lo += a; hi += b;
  }
  out(lignes, lo, hi, devis, '');
}
function out(lignes, lo, hi, devis, msg) {
  $('sLignes').innerHTML = lignes.map(([l, v]) => `<li><span>${l}</span><b>${v}</b></li>`).join('');
  const tot = $('sTotal'), ac = $('sAcompte');
  if (msg) { tot.textContent = '—'; ac.textContent = msg; $('dEst').textContent = ''; return; }
  if (devis) { tot.textContent = tr('Sur devis'); ac.textContent = tr('Les émeraudes de plus de 10 carats sont chiffrées après examen de la pierre.'); }
  else if (!lignes.length) { tot.textContent = '—'; ac.textContent = tr('Choisissez une prestation.'); }
  else {
    const same = Math.round(lo) === Math.round(hi);
    tot.textContent = same ? eur(lo) : eur(lo) + tr(' à ') + eur(hi);
    ac.textContent = tr('Acompte de {p} % à la commande : {m}. Son versement vaut validation de la commande.').replace('{p}', S.acompte_pourcent).replace('{m}', same ? eur(lo * .3) : eur(lo * .3) + tr(' à ') + eur(hi * .3));
  }
  $('dEst').textContent = lignes.length || devis ? tr('Estimation jointe : {t}').replace('{t}', tot.textContent) : '';
}
f.addEventListener('input', calc); f.addEventListener('change', calc); calc();

/* demande de devis : le nom de la pierre suit le simulateur tant que le client ne l'a pas écrit lui-même */
const d = $('xDem'), t0 = Date.now(), stone = $('dPierre');
let own = false;
const fill = () => { if (!own) stone.value = $('sPierre').value === 'autre' || $('sPrest').value === 'aucune' ? '' : $('sPierre').selectedOptions[0].textContent; };
stone.addEventListener('input', () => { own = !!stone.value.trim(); });
f.addEventListener('change', fill); fill();
const MSG = {
  recu_doc: tr('Merci, votre demande est bien arrivée. Un email vient de vous être envoyé avec le document à signer si vous acceptez ensuite le devis. Pensez à regarder dans les courriers indésirables.'),
  recu: tr('Merci, votre demande est bien arrivée. Un email de confirmation vient de vous être envoyé. Pensez à regarder dans les courriers indésirables.'),
  recu_sans_mail: tr('Merci, votre demande est bien arrivée. L\'email de confirmation n\'a pas pu partir : vérifiez votre adresse, nous vous répondrons à celle-ci.'),
  champs: tr('Merci d\'indiquer votre nom et votre pierre.'),
  email: tr('Merci d\'indiquer une adresse email valide.'),
  trop: tr('Trop de tentatives, merci de réessayer plus tard.'),
  panne: tr('Votre demande n\'a pas pu partir. Merci de réessayer dans un instant ou de nous écrire à gemsofrod@gmail.com.'),
};
const rep = $('dRep'), go = $('dGo');
const say = (code, ok) => { rep.textContent = MSG[code] || MSG.panne; rep.classList.toggle('good', !!ok); };
d.addEventListener('submit', async ev => {
  ev.preventDefault();
  const v = id => $(id).value.trim(), okMail = /^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(v('dEmail'));
  const miss = [['dNom', !v('dNom')], ['dEmail', !okMail], ['dPierre', !v('dPierre')]];
  miss.forEach(([id, on]) => $(id).setAttribute('aria-invalid', on ? 'true' : 'false'));
  const first = miss.find(m => m[1]);
  if (first) { say(first[0] === 'dEmail' ? 'email' : 'champs'); $(first[0]).focus(); return; }
  go.disabled = true; rep.classList.toggle('good', false); rep.textContent = tr('Envoi en cours…');
  let r = {};
  try {
    const q = await fetch('/api/demande', {method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify({
      nom: v('dNom'), email: v('dEmail'), telephone: v('dTel'), pierre: v('dPierre'), brut: v('dBrut'), message: v('dMsg'),
      estimation: $('dEst').textContent ? $('sTotal').textContent : '', lang: LOC.slice(0, 2), hp: $('dHp').value, t: Date.now() - t0,
      choix: {prest: $('sPrest').value, pierre: $('sPierre').value, cat: $('sCat').value, poids: num($('sPoids')), urgence: $('sUrg').checked,
        photo: $('sPhoto').checked, certificat: $('sCert').checked, serti: $('sSerti').value, mm: num($('sMm'))}})});
    r = await q.json();
  } catch (e) {}
  go.disabled = false; say(r.code, r.ok);
  if (r.ok) { d.reset(); own = false; fill(); }
});
})();

(function () {
const g = document.getElementById('xCuts'); if (!g) return;
const bs = document.querySelectorAll('.x-cfilt button');
bs.forEach(b => b.addEventListener('click', () => {
  bs.forEach(x => x.setAttribute('aria-pressed', x === b));
  g.querySelectorAll('.x-cutc').forEach(c => { c.hidden = !!b.dataset.f && c.dataset.f !== b.dataset.f; if (!c.hidden) c.classList.add('x-shown'); });
}));
})();
