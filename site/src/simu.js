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
let last = '';
function out(lignes, lo, hi, devis, msg) {
  $('sLignes').innerHTML = lignes.map(([l, v]) => `<li><span>${l}</span><b>${v}</b></li>`).join('');
  const tot = $('sTotal'), ac = $('sAcompte');
  if (msg) { tot.textContent = '—'; ac.textContent = msg; last = ''; return; }
  if (devis) { tot.textContent = tr('Sur devis'); ac.textContent = tr('Les émeraudes de plus de 10 carats sont chiffrées après examen de la pierre.'); }
  else if (!lignes.length) { tot.textContent = '—'; ac.textContent = tr('Choisissez une prestation.'); }
  else {
    const same = Math.round(lo) === Math.round(hi);
    tot.textContent = same ? eur(lo) : eur(lo) + tr(' à ') + eur(hi);
    ac.textContent = hi > S.acompte_seuil && lo <= S.acompte_seuil
      ? tr('Acompte de {p} % à la commande si le total dépasse 100 € ; son versement vaut validation de la commande.').replace('{p}', S.acompte_pourcent)
      : hi > S.acompte_seuil
      ? tr('Acompte de {p} % à la commande : {m}. Son versement vaut validation de la commande.').replace('{p}', S.acompte_pourcent).replace('{m}', same ? eur(lo * .3) : eur(lo * .3) + tr(' à ') + eur(hi * .3))
      : tr('Pas d’acompte en dessous de 100 €.');
  }
  last = lignes.map(([l, v]) => `- ${l} : ${v}`).join('\n') + `\nEstimation : ${tot.textContent}`;
  const mail = $('sMail'); if (mail.dataset.to) mail.href = `mailto:${mail.dataset.to}?subject=${encodeURIComponent('Demande de devis — taille et sertissage')}&body=${encodeURIComponent('Bonjour,\n\nJe souhaiterais un devis pour :\n' + last + '\n\nPierre : ' + ($('sPierre').value === 'autre' ? 'autre' : $('sPierre').value) + '\n\nMerci,\n')}`;
}
f.addEventListener('input', calc); f.addEventListener('change', calc); calc();
})();

(function () {
const g = document.getElementById('xCuts'); if (!g) return;
const bs = document.querySelectorAll('.x-cfilt button');
bs.forEach(b => b.addEventListener('click', () => {
  bs.forEach(x => x.setAttribute('aria-pressed', x === b));
  g.querySelectorAll('.x-cutc').forEach(c => { c.hidden = !!b.dataset.f && c.dataset.f !== b.dataset.f; if (!c.hidden) c.classList.add('x-shown'); });
}));
})();
