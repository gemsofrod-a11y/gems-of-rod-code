// POST /api/lettre : inscription à la lettre d'information (consentement explicite).
// L'adresse est gardée dans KV (trace du consentement), puis ajoutée à la liste Brevo
// si BREVO_API_KEY et BREVO_LIST_ID sont réglés dans Cloudflare. Les envois, la
// désinscription en un clic et les statistiques se font dans Brevo.
import { json, isBot, tooMany, checkKey } from '../../lib/shop.js';

async function toBrevo(env, email) {
  if (!env.BREVO_API_KEY || !env.BREVO_LIST_ID) return false;
  try {
    const r = await fetch('https://api.brevo.com/v3/contacts', {
      method: 'POST',
      headers: { 'api-key': env.BREVO_API_KEY, 'content-type': 'application/json', accept: 'application/json' },
      // nouvelle inscription volontaire : le contact est (ré)autorisé à recevoir la lettre
      body: JSON.stringify({ email, listIds: [Number(env.BREVO_LIST_ID)], updateEnabled: true, emailBlacklisted: false }),
    });
    if (r.status === 201 || r.status === 204) return true;
    // gardé dans KV avec l'inscription pour comprendre un refus de Brevo
    return 'erreur ' + r.status + ' ' + String((await r.json().catch(() => ({}))).message || '').slice(0, 160);
  } catch { return 'erreur réseau'; }
}

// GET /api/lettre : vérification en lecture seule de la liaison Brevo (n'ajoute aucun contact,
// ne montre ni la clé ni les inscrits) : réglages présents, et réponse de Brevo sur la liste.
// Réservée au propriétaire : même clé que le tableau de bord (en-tête « x-cle »).
export async function onRequestGet({ request, env }) {
  if (await checkKey(env, request) !== 'ok') return json({ error: 'Accès réservé.' }, 403);
  const out = { cle: !!env.BREVO_API_KEY, liste: env.BREVO_LIST_ID ? String(env.BREVO_LIST_ID) : null, kv: !!env.ORDERS };
  if (out.cle && out.liste) {
    try {
      const r = await fetch('https://api.brevo.com/v3/contacts/lists/' + encodeURIComponent(out.liste), {
        headers: { 'api-key': env.BREVO_API_KEY, accept: 'application/json' } });
      out.brevo = r.status;
      if (!r.ok) out.message = String((await r.json().catch(() => ({}))).message || '').slice(0, 160);
    } catch (e) { out.brevo = 'injoignable'; }
  }
  return json(out);
}

export async function onRequestPost({ request, env }) {
  const body = await request.json().catch(() => ({}));
  const email = String(body.email || '').trim().toLowerCase().slice(0, 120);
  if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email)) return json({ error: 'Merci d\'indiquer une adresse email valide.' }, 400);
  if (body.consent !== true) return json({ error: 'Merci de cocher la case d\'accord.' }, 400);
  if (!env.ORDERS) return json({ error: 'L\'inscription sera ouverte très bientôt.' }, 503);
  if (isBot(body)) return json({ ok: true });  // robot : réponse normale, rien n'est enregistré
  if (await tooMany(env, request, 'lettre', 5)) return json({ error: 'Trop de tentatives, merci de réessayer dans une heure.' }, 429);
  const brevo = await toBrevo(env, email);
  await env.ORDERS.put('lettre:' + email, JSON.stringify({ email, date: new Date().toISOString(), source: 'site', brevo }));
  return json({ ok: true });
}
