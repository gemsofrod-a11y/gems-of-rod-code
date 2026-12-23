// POST /api/sumup-webhook : SumUp signale qu'un paiement a changé d'état.
// On ne croit pas le message sur parole : l'état est relu chez SumUp. Un appelant qui envoie
// des paiements inconnus est ignoré après 30 essais dans l'heure (pas d'appels SumUp en rafale).
import { json, sumup, refreshOrder, blocked, strike } from '../../lib/shop.js';

export async function onRequestPost({ request, env }) {
  const body = await request.json().catch(() => ({}));
  if (body.event_type !== 'CHECKOUT_STATUS_CHANGED' || typeof body.id !== 'string' || body.id.length > 80 || !env.ORDERS) return json({ ok: true });
  if (await blocked(env, request, 'webhook', 30)) return json({ ok: true });
  const { ok, data } = await sumup(env, `/v0.1/checkouts/${encodeURIComponent(body.id)}`);
  const order = ok && data.checkout_reference ? JSON.parse((await env.ORDERS.get('commande:' + data.checkout_reference)) || 'null') : null;
  if (order && order.checkout_id === body.id) await refreshOrder(env, order);
  else await strike(env, request, 'webhook');
  return json({ ok: true });
}
