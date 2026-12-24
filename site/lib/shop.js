// Outils partagés par les fonctions Cloudflare de la boutique (site/functions).
// Aucune clé ici : SUMUP_API_KEY, SUMUP_MERCHANT_CODE, RESEND_API_KEY et MAIL_FROM
// sont des variables du projet Cloudflare, les commandes vivent dans le KV ORDERS.
import catalogue from '../data/catalogue.json';
import noms from '../data/noms.json';
import maison from '../data/maison.json';
import stock from '../data/stock.json';

// Noms affichés sur le site (data/noms.json) : les mêmes dans les emails de commande.
for (const p of catalogue.products) if (noms[p.slug]) p.name = noms[p.slug];

export { catalogue, maison };

// Stock : une pièce unique par défaut ; les articles en plusieurs exemplaires sont
// listés dans data/stock.json. Le marqueur « épuisé » et le compteur de ventes sont
// liés à la date du stock (« depuis ») : un réassort les remet à zéro.
const stockOf = slug => {
  const s = stock[slug];
  return s && s.quantite > 0 ? { qty: s.quantite, tag: String(s.depuis) } : { qty: 1, tag: 'u' };
};
export const soldOutKey = slug => `epuise:${slug}@${stockOf(slug).tag}`;
export const isSoldOutKey = name => {
  const m = name.match(/^epuise:(.+)@([^@]+)$/);
  return m && stockOf(m[1]).tag === m[2] ? m[1] : null;
};
// Enregistre une vente ; renvoie 'ok', 'dernier' (l'article vient de s'épuiser) ou 'deja' (plus rien).
async function recordSale(env, slug, ref) {
  const { qty, tag } = stockOf(slug);
  const by = await env.ORDERS.get(soldOutKey(slug));
  if (by && by !== ref) return 'deja';
  const k = `ventes:${slug}@${tag}`;
  const n = Number(await env.ORDERS.get(k) || 0) + 1;
  await env.ORDERS.put(k, String(n));
  if (n >= qty) { await env.ORDERS.put(soldOutKey(slug), ref); return 'dernier'; }
  return 'ok';
}

// Quantités restantes en ligne des articles listés dans stock.json : { slug: n }.
export async function remaining(env) {
  const out = {};
  for (const [slug, s] of Object.entries(stock)) {
    if (!s || typeof s !== 'object' || !(s.quantite > 0)) continue;
    const { qty, tag } = stockOf(slug);
    if (await env.ORDERS.get(soldOutKey(slug))) { out[slug] = 0; continue; }
    out[slug] = Math.max(0, qty - Number(await env.ORDERS.get(`ventes:${slug}@${tag}`) || 0));
  }
  return out;
}

export const json = (data, status = 200) =>
  new Response(JSON.stringify(data), { status, headers: { 'Content-Type': 'application/json; charset=utf-8', 'Cache-Control': 'no-store' } });

export const round = n => Math.round(n * 100) / 100;
export const eur = n => n.toLocaleString('fr-FR', { style: 'currency', currency: 'EUR' });
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

// Frais de port d'un pays (code ISO à 2 lettres), ou null si on n'y livre pas.
export function shippingFor(country) {
  const z = (maison.livraison || {})[country];
  return z && typeof z.prix === 'number' ? z.prix : null;
}

const str = (v, max) => String(v ?? '').trim().slice(0, max);

// Coordonnées saisies par le client, vérifiées et bornées.
export function readCustomer(c = {}) {
  const out = {
    prenom: str(c.prenom, 60), nom: str(c.nom, 60), email: str(c.email, 120).toLowerCase(),
    telephone: str(c.telephone, 30), adresse: str(c.adresse, 120), complement: str(c.complement, 120),
    code_postal: str(c.code_postal, 12), ville: str(c.ville, 80), pays: str(c.pays, 2).toUpperCase(),
    message: str(c.message, 1000),
  };
  if (!out.prenom || !out.nom) return { error: 'Merci d\'indiquer votre prénom et votre nom.' };
  if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(out.email)) return { error: 'Merci d\'indiquer une adresse email valide.' };
  if (!out.adresse || !out.code_postal || !out.ville) return { error: 'Merci de compléter l\'adresse de livraison.' };
  return out;
}

export const reference = () => {
  const d = new Date(), p = n => String(n).padStart(2, '0');
  const rnd = crypto.getRandomValues(new Uint32Array(1))[0].toString(36).toUpperCase().slice(0, 5);
  return `GOR-${d.getUTCFullYear()}${p(d.getUTCMonth() + 1)}${p(d.getUTCDate())}-${rnd}`;
};

export async function sumup(env, path, init = {}) {
  const r = await fetch('https://api.sumup.com' + path, {
    ...init,
    headers: { Authorization: `Bearer ${env.SUMUP_API_KEY}`, 'Content-Type': 'application/json', ...(init.headers || {}) },
  });
  const data = await r.json().catch(() => ({}));
  return { ok: r.ok, status: r.status, data };
}

// Paiements en cours : une clé par pièce et par commande, pour pouvoir annuler
// les paiements des autres clients dès qu'une pièce est payée.
const PENDING_TTL = 2 * 3600;  // une page de paiement SumUp dure 30 minutes
export async function markPending(env, order) {
  for (const it of order.items)
    await env.ORDERS.put(`encours:${it.slug}:${order.ref}`, order.checkout_id, { expirationTtl: PENDING_TTL });
}

// Une pièce vient d'être payée : les autres clients qui étaient en train de la payer
// voient leur paiement annulé chez SumUp (rien n'est débité) et leur commande passe
// « déjà vendue », pour qu'ils reçoivent le message avant de payer.
async function cancelOthers(env, order) {
  const done = new Set([order.ref]);
  for (const it of order.items) await env.ORDERS.delete(`encours:${it.slug}:${order.ref}`);
  // seuls les articles qui viennent de s'épuiser annulent les paiements des autres
  for (const it of order.items.filter(i => (order.exhausted || []).includes(i.slug))) {
    const { keys } = await env.ORDERS.list({ prefix: `encours:${it.slug}:` });
    for (const k of keys) {
      const ref = k.name.slice(`encours:${it.slug}:`.length);
      if (done.has(ref)) continue;
      done.add(ref);
      const other = JSON.parse((await env.ORDERS.get('commande:' + ref)) || 'null');
      if (!other || !['EN_ATTENTE', 'ECHOUEE'].includes(other.status)) continue;
      const { ok } = await sumup(env, `/v0.1/checkouts/${encodeURIComponent(other.checkout_id)}`, { method: 'DELETE' });
      if (!ok) continue;  // déjà payé entre-temps : refreshOrder le verra et le signalera
      const mine = new Set(order.items.map(i => i.slug));
      other.status = 'DEJA_VENDUE';
      other.sold = other.items.map(i => i.slug).filter(s => mine.has(s));
      other.updated = new Date().toISOString();
      await env.ORDERS.put('commande:' + ref, JSON.stringify(other));
      for (const o of other.items) await env.ORDERS.delete(`encours:${o.slug}:${ref}`);
    }
  }
}

// Met à jour une commande d'après l'état réel du paiement chez SumUp.
// Renvoie la commande (éventuellement mise à jour) ; envoie les emails au passage à « payée ».
export async function refreshOrder(env, order) {
  if (!order || !['EN_ATTENTE', 'ECHOUEE'].includes(order.status) || !order.checkout_id) return order;
  const { ok, data } = await sumup(env, `/v0.1/checkouts/${encodeURIComponent(order.checkout_id)}`);
  if (!ok) return order;
  const before = order.status;
  if (data.status === 'PAID') order.status = 'PAYEE';
  else if (data.status === 'FAILED') order.status = 'ECHOUEE';
  else if (data.status === 'EXPIRED') order.status = 'EXPIREE';
  if (order.status === before) return order;
  order.updated = new Date().toISOString();
  if (order.status === 'PAYEE') {
    order.transaction_code = data.transaction_code || '';
    // Deux clients ont payé la dernière pièce au même instant : le second est remboursé.
    const taken = [], last = [];
    for (const it of order.items) {
      if (await env.ORDERS.get(soldOutKey(it.slug)).then(by => by && by !== order.ref)) taken.push(it.slug);
    }
    if (taken.length) {
      order.status = 'PAYEE_DEJA_VENDUE';
      order.sold = taken;
    } else for (const it of order.items) if (await recordSale(env, it.slug, order.ref) === 'dernier') last.push(it.slug);
    order.exhausted = last;
  }
  await env.ORDERS.put('commande:' + order.ref, JSON.stringify(order));
  if (order.status === 'PAYEE') {
    await cancelOthers(env, order).catch(() => {});
    await notify(env, order).catch(() => {});
  } else if (order.status !== 'ECHOUEE') {  // un paiement refusé peut encore être retenté
    for (const it of order.items) await env.ORDERS.delete(`encours:${it.slug}:${order.ref}`);
    if (order.status === 'PAYEE_DEJA_VENDUE') await notifyRefund(env, order).catch(() => {});
  }
  return order;
}

const sender = env => (to, subject, html, { replyTo, attachments } = {}) => fetch('https://api.resend.com/emails', {
  method: 'POST',
  headers: { Authorization: `Bearer ${env.RESEND_API_KEY}`, 'Content-Type': 'application/json' },
  body: JSON.stringify({ from: env.MAIL_FROM, to: [to], reply_to: replyTo || maison.email || undefined, subject, html,
    attachments: attachments ? attachments.map(a => ({ filename: a.name, content: a.content })) : undefined }),
});

// Paiement reçu pour une pièce déjà vendue : remboursement à faire par la maison.
async function notifyRefund(env, order) {
  if (!env.RESEND_API_KEY || !env.MAIL_FROM) return;
  const send = sender(env), c = order.customer;
  const names = order.items.filter(i => order.sold.includes(i.slug)).map(i => esc(i.name)).join(', ');
  await send(c.email, `Votre commande ${order.ref} – Gems of Rod`,
    `<p>Madame, Monsieur,</p><p>Nous sommes sincèrement désolés : ${names} a été vendue à un autre client quelques instants avant votre paiement.</p>
<p>Votre paiement de ${eur(order.total)} vous sera remboursé intégralement. Nous revenons vers vous très rapidement ; si une autre pièce de notre sélection vous intéresse, il suffit de répondre à ce message.</p>
<p>Avec mes sincères salutations,<br>L'équipe Gems of Rod</p>`);
  if (maison.email) await send(maison.email, `À rembourser : commande ${order.ref} (${eur(order.total)})`,
    `<p>La commande <b>${esc(order.ref)}</b> a été payée (transaction SumUp ${esc(order.transaction_code)}) alors que ${names} venait d'être vendue à un autre client.</p>
<p>À rembourser depuis SumUp : ${eur(order.total)} à ${esc(c.prenom + ' ' + c.nom)} (${esc(c.email)}). Le client a été prévenu par email.</p>`);
}

// Emails de confirmation (client) et d'alerte (maison), si Resend est configuré.
async function notify(env, order) {
  if (!env.RESEND_API_KEY || !env.MAIL_FROM) return;
  const c = order.customer;
  const lines = order.items.map(i => `<tr><td style="padding:6px 0">${esc(i.name)}</td><td style="padding:6px 0;text-align:right">${eur(i.price)}</td></tr>`).join('');
  const table = `<table style="width:100%;border-collapse:collapse">${lines}
<tr><td style="padding:6px 0">Livraison</td><td style="padding:6px 0;text-align:right">${eur(order.shipping)}</td></tr>
<tr><td style="padding:6px 0"><b>Total payé</b></td><td style="padding:6px 0;text-align:right"><b>${eur(order.total)}</b></td></tr></table>`;
  const address = [c.prenom + ' ' + c.nom, c.adresse, c.complement, c.code_postal + ' ' + c.ville, c.pays].filter(Boolean).map(esc).join('<br>');
  const send = sender(env);
  await send(c.email, `Votre commande ${order.ref} – Gems of Rod`,
    `<p>Madame, Monsieur,</p><p>Nous vous remercions pour votre commande <b>${esc(order.ref)}</b>, dont le paiement a bien été reçu.</p>${table}
<p>Elle sera expédiée par ${esc((maison.conditions || [])[0] || 'Colissimo suivi et assuré')} à l'adresse suivante :<br>${address}</p>
<p>Vous recevrez le numéro de suivi dès l'expédition. Pour toute question, il suffit de répondre à ce message.</p>
<p>Avec mes sincères salutations,<br>L'équipe Gems of Rod</p>`);
  if (maison.email) await send(maison.email, `Nouvelle commande payée ${order.ref} (${eur(order.total)})`,
    `<p>Commande <b>${esc(order.ref)}</b> payée (transaction SumUp ${esc(order.transaction_code)}).</p>${table}
<p><b>Livraison</b><br>${address}<br>${esc(c.email)}${c.telephone ? ' – ' + esc(c.telephone) : ''}</p>
${c.message ? `<p><b>Message du client</b><br>${esc(c.message)}</p>` : ''}
<p>Le stock en ligne a été décompté (une pièce unique ou un article épuisé s'affiche « Vendue ») ; pensez à mettre à jour le stock SumUp et l'app Gestion.</p>`);
}

// Anti-spam des formulaires : champ piège invisible (rempli seulement par les robots) et
// délai minimum entre l'affichage de la page et l'envoi (un humain met plus de 2 secondes).
export const isBot = body => !!String(body.hp || '').trim() || (typeof body.t === 'number' && body.t < 2000);

// Limite d'envois par adresse IP sur une heure (compteur gardé dans KV, effacé seul).
export async function tooMany(env, request, what, max) {
  if (!env.ORDERS) return false;
  const ip = request.headers.get('cf-connecting-ip') || '';
  if (!ip) return false;
  const key = `rl:${what}:${ip}`;
  const n = Number(await env.ORDERS.get(key)) || 0;
  if (n >= max) return true;
  await env.ORDERS.put(key, String(n + 1), { expirationTtl: 3600 });
  return false;
}

// Essais ratés (référence inconnue, faux signalement…) : seuls les échecs sont comptés dans KV,
// pour ne pas dépenser d'écriture à chaque visite normale. blocked() lit sans écrire, strike() compte.
const strikeKey = (request, what) => `rl:${what}:${request.headers.get('cf-connecting-ip') || ''}`;
export async function blocked(env, request, what, max) {
  if (!env.ORDERS || !request.headers.get('cf-connecting-ip')) return false;
  return (Number(await env.ORDERS.get(strikeKey(request, what))) || 0) >= max;
}
export async function strike(env, request, what) {
  if (!env.ORDERS || !request.headers.get('cf-connecting-ip')) return;
  const k = strikeKey(request, what);
  await env.ORDERS.put(k, String((Number(await env.ORDERS.get(k)) || 0) + 1), { expirationTtl: 3600 });
}

// Clé privée (DASH_KEY) : comparée en temps constant (empreintes SHA-256), lue seulement dans
// l'en-tête « x-cle » (jamais dans l'adresse, qui finit dans les journaux), et 10 essais ratés
// par heure et par adresse IP au plus : au-delà, même la bonne clé est refusée jusqu'à l'heure suivante.
const sha = async s => new Uint8Array(await crypto.subtle.digest('SHA-256', new TextEncoder().encode(String(s))));
export async function sameSecret(a, b) {
  const [x, y] = await Promise.all([sha(a), sha(b)]);
  let d = 0;
  for (let i = 0; i < x.length; i++) d |= x[i] ^ y[i];
  return d === 0;
}
export async function checkKey(env, request) {
  if (!env.DASH_KEY) return 'off';
  if (await blocked(env, request, 'cle', 10)) return 'locked';
  if (await sameSecret(request.headers.get('x-cle') || '', env.DASH_KEY)) return 'ok';
  await strike(env, request, 'cle');
  return 'bad';
}

// Emails de service (comptes clients, demandes de devis) : Resend si RESEND_API_KEY et MAIL_FROM sont réglés,
// sinon l'envoi transactionnel de Brevo (BREVO_API_KEY, expéditeur vérifié = email de la maison).
// Options : replyTo (adresse de réponse), attachments ([{ name, content en base64 }]).
// Renvoie true si l'email est parti.
export async function sendMail(env, to, subject, html, opts = {}) {
  try {
    if (env.RESEND_API_KEY && env.MAIL_FROM) return (await sender(env)(to, subject, html, opts)).ok;
    if (env.BREVO_API_KEY && maison.email) {
      const r = await fetch('https://api.brevo.com/v3/smtp/email', {
        method: 'POST',
        headers: { 'api-key': env.BREVO_API_KEY, 'content-type': 'application/json', accept: 'application/json' },
        body: JSON.stringify({ sender: { name: 'Gems of Rod', email: maison.email }, to: [{ email: to }], subject, htmlContent: html,
          replyTo: opts.replyTo ? { email: opts.replyTo } : undefined, attachment: opts.attachments || undefined }),
      });
      // Refus : motif gardé 30 jours dans KV (aucune adresse, aucun contenu), sinon la panne serait invisible.
      if (!r.ok && env.ORDERS) await env.ORDERS.put('mail:refus', JSON.stringify({ le: new Date().toISOString(), statut: r.status,
        motif: (await r.text()).slice(0, 300) }), { expirationTtl: 30 * 86400 });
      return r.ok;
    }
  } catch (e) {}
  return false;
}
export { esc };
