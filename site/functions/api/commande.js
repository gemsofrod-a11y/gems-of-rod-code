// GET /api/commande?ref=GOR-… : état d'une commande pour la page de remerciement.
// Ne renvoie aucune coordonnée du client. 30 références inconnues par heure et par IP au plus
// (empêche de deviner des références au hasard).
import { json, refreshOrder, blocked, strike } from '../../lib/shop.js';

export async function onRequestGet({ request, env }) {
  const ref = new URL(request.url).searchParams.get('ref') || '';
  if (!env.ORDERS) return json({ error: 'Commande introuvable.' }, 404);
  if (await blocked(env, request, 'suivi', 30)) return json({ error: 'Trop de demandes : réessayez plus tard.' }, 429);
  let order = /^GOR-\d{8}-[A-Z0-9]{1,8}$/.test(ref) ? JSON.parse((await env.ORDERS.get('commande:' + ref)) || 'null') : null;
  if (!order) { await strike(env, request, 'suivi'); return json({ error: 'Commande introuvable.' }, 404); }
  order = await refreshOrder(env, order);
  return json({ ref: order.ref, status: order.status, total: order.total, shipping: order.shipping, items: order.items.map(i => ({ name: i.name, price: i.price, slug: i.slug })), sold: order.sold || [] });
}
