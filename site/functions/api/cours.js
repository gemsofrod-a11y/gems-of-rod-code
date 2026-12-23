// GET /api/cours : cours du métal pur en €/g (or, argent, platine, palladium), pour la page Tarifs.
// Sources publiques gratuites, sans clé : gold-api.com (cours spot en $/once troy) et
// frankfurter.dev (taux de change de la BCE). Réponse gardée 30 min dans le cache de Cloudflare.
// Aucune donnée de visiteur n'est envoyée à ces services.
const OZ = 31.1034768; // grammes dans une once troy
const SYMBOLS = ['XAU', 'XAG', 'XPT', 'XPD'];

export async function onRequestGet({ request, waitUntil }) {
  const cache = caches.default;
  const key = new Request(new URL('/api/cours', request.url).toString());
  const hit = await cache.match(key);
  if (hit) return hit;
  try {
    const get = async (u) => {
      const r = await fetch(u, { headers: { Accept: 'application/json' }, cf: { cacheTtl: 600 } });
      if (!r.ok) throw new Error(u + ' ' + r.status);
      return r.json();
    };
    const [fx, ...metals] = await Promise.all([
      get('https://api.frankfurter.dev/v1/latest?base=USD&symbols=EUR'),
      ...SYMBOLS.map(s => get('https://api.gold-api.com/price/' + s)),
    ]);
    const rate = fx?.rates?.EUR;
    if (!(rate > 0)) throw new Error('taux');
    const eurGramme = {};
    let maj = '';
    metals.forEach((m, i) => {
      if (!(m?.price > 0)) throw new Error('prix ' + SYMBOLS[i]);
      eurGramme[SYMBOLS[i]] = Math.round(m.price * rate / OZ * 10000) / 10000;
      if (m.updatedAt > maj) maj = m.updatedAt;
    });
    const res = new Response(JSON.stringify({ eurGramme, usdEur: rate, maj }), {
      headers: { 'Content-Type': 'application/json', 'Cache-Control': 'public, max-age=1800' },
    });
    waitUntil(cache.put(key, res.clone()));
    return res;
  } catch (err) {
    return new Response(JSON.stringify({ erreur: 'cours indisponible' }), {
      status: 503, headers: { 'Content-Type': 'application/json', 'Cache-Control': 'no-store' },
    });
  }
}
