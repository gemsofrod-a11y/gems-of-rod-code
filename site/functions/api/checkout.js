// POST /api/checkout : prépare le paiement SumUp d'un panier et renvoie l'adresse
// de la page de paiement sécurisée. Les prix sont relus dans le catalogue, jamais
// pris au navigateur.
import { catalogue, json, isBot, tooMany, round, shippingFor, readCustomer, reference, sumup, markPending, soldOutKey } from '../../lib/shop.js';

export async function onRequestPost({ request, env }) {
  if (!env.SUMUP_API_KEY || !env.SUMUP_MERCHANT_CODE || !env.ORDERS)
    return json({ error: 'Le paiement en ligne n\'est pas encore activé. Écrivez-nous pour réserver cette pièce.' }, 503);
  let body;
  try { body = await request.json(); } catch { return json({ error: 'Demande illisible.' }, 400); }
  if (isBot(body)) return json({ error: 'Demande refusée. Écrivez-nous si le problème persiste.' }, 400);
  if (await tooMany(env, request, 'checkout', 20)) return json({ error: 'Trop de tentatives, merci de réessayer dans une heure.' }, 429);

  const slugs = [...new Set((Array.isArray(body.items) ? body.items : []).map(String))].slice(0, 30);
  const items = slugs.map(s => catalogue.products.find(p => p.slug === s && p.available)).filter(Boolean);
  if (!items.length || items.length !== slugs.length)
    return json({ error: 'Une pièce de votre panier n\'est plus disponible. Actualisez la page.' }, 409);
  for (const p of items)
    if (await env.ORDERS.get(soldOutKey(p.slug))) return json({ error: `« ${p.name} » vient d'être vendue. Retirez-la du panier pour continuer.`, sold: p.slug }, 409);

  const customer = readCustomer(body.customer);
  if (customer.error) return json({ error: customer.error }, 400);
  if (body.cgv !== true) return json({ error: 'Merci d\'accepter les conditions générales de vente.' }, 400);
  const shipping = shippingFor(customer.pays);
  if (shipping === null) return json({ error: 'Nous ne livrons pas encore ce pays en ligne : écrivez-nous, nous trouverons une solution.' }, 400);

  const subtotal = round(items.reduce((a, p) => a + p.price, 0));
  const total = round(subtotal + shipping);
  const ref = reference();
  const origin = new URL(request.url).origin;
  const lang = ['en', 'es', 'it', 'de', 'pt', 'ru', 'nl', 'zh-Hans'].includes(body.lang) ? '/' + body.lang.slice(0, 2) : '';
  const { ok, data } = await sumup(env, '/v0.1/checkouts', {
    method: 'POST',
    body: JSON.stringify({
      checkout_reference: ref,
      amount: total,
      currency: 'EUR',
      merchant_code: env.SUMUP_MERCHANT_CODE,
      description: `${ref} : ${items.map(p => p.name).join(', ')}`.slice(0, 250),
      redirect_url: `${origin}${lang}/merci?commande=${ref}`,
      return_url: `${origin}/api/sumup-webhook`,
      hosted_checkout: { enabled: true },
    }),
  });
  if (!ok || !data.hosted_checkout_url)
    return json({ error: 'Le paiement n\'a pas pu être préparé. Réessayez dans un instant ou écrivez-nous.' }, 502);

  const order = {
    ref, checkout_id: data.id, status: 'EN_ATTENTE', created: new Date().toISOString(),
    items: items.map(p => ({ slug: p.slug, name: p.name, price: p.price })), subtotal, shipping, total, customer,
  };
  await env.ORDERS.put('commande:' + ref, JSON.stringify(order));
  await markPending(env, order);
  // index des commandes par adresse, lu par l'espace client (/api/compte)
  const ck = 'cmds:' + customer.email, refs = JSON.parse((await env.ORDERS.get(ck)) || '[]');
  if (!refs.includes(ref)) await env.ORDERS.put(ck, JSON.stringify([...refs, ref].slice(-200)));
  return json({ url: data.hosted_checkout_url, ref });
}
