// GET /api/vendus : pièces uniques vendues et articles épuisés, pour les afficher « vendues »,
// et quantités restantes des articles en plusieurs exemplaires (stock affiché en direct).
import { json, isSoldOutKey, remaining } from '../../lib/shop.js';

export async function onRequestGet({ env }) {
  if (!env.ORDERS) return json({ vendus: [], restants: {} });
  const out = [];
  let cursor;
  do {
    const page = await env.ORDERS.list({ prefix: 'epuise:', cursor });
    out.push(...page.keys.map(k => isSoldOutKey(k.name)).filter(Boolean));
    cursor = page.list_complete ? undefined : page.cursor;
  } while (cursor);
  const restants = await remaining(env);
  return new Response(JSON.stringify({ vendus: out, restants }), { headers: { 'Content-Type': 'application/json', 'Cache-Control': 'public, max-age=15' } });
}
