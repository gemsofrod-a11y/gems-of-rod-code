// POST /api/demande : demande de devis envoyée depuis la page Tarifs.
// 1. copie de sécurité dans KV (« demande:<réf> », effacée seule au bout de 90 jours) ;
// 2. la demande part à la maison (répondre à cet email écrit directement au client) ;
// 3. le client reçoit un accusé de réception dans sa langue, avec le document à signer
//    (public/documents/, produit par tools/accord.py) en pièce jointe et en lien.
// L'email au client ne reprend jamais ce qui a été saisi : le formulaire ne peut donc pas
// servir à envoyer un texte de son choix à quelqu'un d'autre.
import { json, isBot, tooMany, sendMail, maison, esc } from '../../lib/shop.js';
import tarifs from '../../data/tarifs.json';
import textes from '../../data/demande-emails.json';

// Adresse dédiée (gemsofrod+devis@gmail.com arrive dans la même boîte) : un seul filtre Gmail
// sur ce destinataire range les demandes et les réponses des clients dans le même libellé.
const BOITE = maison.email.replace('@', '+devis@');
const DOC = '/documents/accord-taille-gems-of-rod.pdf';
const str = (v, max) => String(v ?? '').trim().slice(0, max);
const line = (v, max) => str(v, max).replace(/\s+/g, ' ');
const S = tarifs.simulateur;
const SERTI = { griffes: 'Serti griffes', clos: 'Serti clos' };

// Formulaire de l'accueil : même ordre que ses boutons (home() dans build.py). Le document à signer ne part que pour une taille.
const BESOINS = [['Trouver une pierre'], ['Faire tailler', 1], ['Faire sertir'], ['Bijou sur mesure'], ['Retaille ou réparation', 1]];
const BUDGETS = ['Moins de 100 €', '100 à 500 €', '500 à 1 500 €', 'Plus de 1 500 €', 'Je ne sais pas encore'];

// Choix du simulateur, relus d'après la grille (rien d'inconnu ne passe).
function choix(c = {}) {
  const p = S.prestations.find(x => x[0] === c.prest), out = [];
  if (!p) return { taille: true, lignes: out };
  const n = v => { const x = Number(v); return x > 0 && x < 100000 ? x.toLocaleString('fr-FR') : null; };
  if (p[0] !== 'aucune') out.push(['Prestation', p[1]]);
  if (p[2] != null) {
    const s = S.pierres.find(x => x[0] === c.pierre), k = tarifs.categories[Number(c.cat) - 1];
    if (s) out.push(['Pierre du simulateur', s[0]]);
    else if (k) out.push(['Catégorie', `${k.nom}, ${k.titre}`]);
    if (n(c.poids)) out.push(['Poids une fois taillée', n(c.poids) + ' ct']);
  }
  if (c.urgence === true && p[0] !== 'aucune') out.push(['Urgence', 'oui, moins de 5 jours ouvrés']);
  if (c.photo === true) out.push(['Photographie HD', 'oui']);
  if (c.certificat === true) out.push(['Certificat d’authenticité', 'oui']);
  if (SERTI[c.serti]) out.push(['Sertissage', SERTI[c.serti] + (n(c.mm) ? `, pierre de ${n(c.mm)} mm` : '')]);
  return { taille: p[0] !== 'aucune', lignes: out };
}

async function piece(env, request) {
  try {
    const r = await env.ASSETS.fetch(new URL(DOC, request.url));
    const b = new Uint8Array(await r.arrayBuffer());
    if (!r.ok || b[0] !== 37 || b[1] !== 80) return null;  // « %P » : c'est bien un PDF
    let s = '';
    for (let i = 0; i < b.length; i += 8192) s += String.fromCharCode(...b.subarray(i, i + 8192));
    return [{ name: 'accord-taille-gems-of-rod.pdf', content: btoa(s) }];
  } catch (e) { return null; }
}

export async function onRequestPost({ request, env }) {
  const url = new URL(request.url);
  if ((request.headers.get('origin') || '') !== url.origin) return json({ code: 'refus' }, 403);
  const b = (await request.json().catch(() => null)) || {};
  const d = {
    nom: line(b.nom, 120), email: line(b.email, 120).toLowerCase(), telephone: line(b.telephone, 30),
    pierre: line(b.pierre, 160), brut: line(b.brut, 160), message: str(b.message, 2000), estimation: line(b.estimation, 60),
  };
  const besoin = Number.isInteger(b.besoin) ? BESOINS[b.besoin] : null;
  if (besoin && !d.pierre) d.pierre = besoin[0];
  if (!d.nom || !d.pierre) return json({ code: 'champs' }, 400);
  if (!/^[^@\s<>",;]+@[^@\s<>",;]+\.[^@\s<>",;]+$/.test(d.email)) return json({ code: 'email' }, 400);
  if (!env.ORDERS) return json({ code: 'panne' }, 503);
  if (isBot(b)) return json({ ok: true, code: 'recu' });  // robot : réponse normale, rien n'est envoyé
  if (await tooMany(env, request, 'demande', 5)) return json({ code: 'trop' }, 429);
  // une même adresse ne peut recevoir que 3 accusés de réception par jour
  const kMail = 'rl:demande-mail:' + d.email, sent = Number(await env.ORDERS.get(kMail)) || 0;
  if (sent >= 3) return json({ code: 'trop' }, 429);

  const lang = Object.hasOwn(textes, b.lang) ? b.lang : 'fr', t = textes[lang];
  const c = choix(b.choix && typeof b.choix === 'object' ? b.choix : {});
  if (besoin) { c.taille = !!besoin[1]; c.lignes.unshift(['Demande', besoin[0]]); if (BUDGETS[b.budget]) c.lignes.push(['Budget', BUDGETS[b.budget]]); }
  const ref = 'DEV-' + new Date().toISOString().slice(2, 10).replace(/-/g, '') + '-'
    + [...crypto.getRandomValues(new Uint8Array(3))].map(x => x.toString(16).padStart(2, '0')).join('').toUpperCase();
  await env.ORDERS.put('demande:' + ref, JSON.stringify({ ref, date: new Date().toISOString(), lang, ...d, choix: c.lignes }), { expirationTtl: 90 * 86400 });

  const rows = [['Nom', d.nom], ['Email', d.email], ['Téléphone', d.telephone], ['Langue du client', lang], ['Pierre', d.pierre],
    ['Poids et dimensions actuels', d.brut], ...c.lignes, ['Estimation affichée au client', d.estimation]]
    .filter(r => r[1]).map(([k, v]) => `<tr><td style="padding:5px 14px 5px 0;color:#666;vertical-align:top">${esc(k)}</td><td style="padding:5px 0">${esc(v)}</td></tr>`).join('');
  const recu = await sendMail(env, BOITE, `Demande de devis ${ref} : ${d.pierre.slice(0, 60)}`,
    `<p>Nouvelle demande de devis reçue sur gemsofrod.com. <b>Pour écrire au client, il suffit de répondre à cet email.</b></p>
<table style="border-collapse:collapse">${rows}</table>${d.message ? `<p><b>Message du client</b><br>${esc(d.message).replace(/\n/g, '<br>')}</p>` : ''}
<p style="color:#666">${c.taille ? 'Le client reçoit automatiquement un accusé de réception avec le document à signer.' : 'Demande sans taille : le client reçoit un accusé de réception, sans le document à signer.'} L’estimation est indicative.</p>`,
    { replyTo: d.email });
  if (!recu) return json({ code: 'panne' }, 500);
  // compté seulement une fois la demande arrivée : une panne d'envoi ne bloque pas le client
  await env.ORDERS.put(kMail, String(sent + 1), { expirationTtl: 86400 });

  const doc = url.origin + DOC, p = s => `<p>${esc(s)}</p>`;
  const html = p(t.bonjour) + p(t.recu) + p(t.photos)
    + (c.taille ? p(t.document) + `<p style="margin:22px 0"><a href="${doc}" style="background:#5a1028;color:#ffffff;padding:12px 22px;border-radius:4px;text-decoration:none">${esc(t.bouton)}</a></p>` : '')
    + p(t.garder) + `<p style="color:#666;font-size:13px">${esc(t.ref)} ${ref}. ${esc(t.erreur)}</p>` + `<p>${t.signature.map(esc).join('<br>')}</p>`;
  const files = c.taille ? await piece(env, request) : null;
  let ok = await sendMail(env, d.email, t.sujet, html, { attachments: files, replyTo: BOITE });
  if (!ok && files) ok = await sendMail(env, d.email, t.sujet, html, { replyTo: BOITE });  // pièce jointe refusée : le lien suffit
  if (!ok) await sendMail(env, BOITE, `À faire : ${ref}, accusé de réception non parti`,
    `<p>L’accusé de réception n’a pas pu être envoyé à ${esc(d.email)}. ${c.taille ? `Pensez à joindre vous-même le document à signer : <a href="${doc}">${doc}</a>` : ''}</p>`);
  return json({ ok: true, code: !ok ? 'recu_sans_mail' : c.taille ? 'recu_doc' : 'recu', ref });
}
export const onRequestGet = () => json({ code: 'refus' }, 405);
