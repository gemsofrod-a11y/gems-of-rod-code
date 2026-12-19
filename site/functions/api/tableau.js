// GET /api/tableau : données du tableau de bord privé de Sébastien (widget Android de l'app
// Gestion, fond d'écran animé Windows). Protégé par la clé DASH_KEY réglée dans Cloudflare,
// passée en en-tête « x-cle » seulement (voir checkKey dans lib/shop.js). Rien n'est public.
//
// Sources, chacune facultative (une source absente renvoie { erreur } sans bloquer les autres) :
//  - ventes : paiements réussis SumUp (SUMUP_API_KEY, SUMUP_MERCHANT_CODE), boutique et Tap to Pay ;
//  - visites : Cloudflare Web Analytics par l'API GraphQL (CF_API_TOKEN « Account Analytics : Read »,
//    CF_ACCOUNT_ID, et CF_SITE_TAG si plusieurs sites sont suivis) ;
//  - métaux : même source que la page Tarifs (/api/cours) ;
//  - lettre : liste et campagnes Brevo (BREVO_API_KEY, BREVO_LIST_ID).
// Les cours et le nombre d'inscrits sont relevés une fois par jour dans KV (« tb:AAAA-MM-JJ »)
// pour en tracer la courbe. Réponse gardée 4 minutes dans le cache de Cloudflare (le fond d'écran et le widget lisent toutes les 5 minutes).
import { onRequestGet as cours } from './cours.js';
import { checkKey } from '../../lib/shop.js';

const TZ = 'Europe/Paris';
const DAYS = 30;
const day = (t) => new Intl.DateTimeFormat('en-CA', { timeZone: TZ }).format(new Date(t)); // AAAA-MM-JJ
const lastDays = (n) => Array.from({ length: n }, (_, i) => day(Date.now() - (n - 1 - i) * 86400000));
const round2 = (v) => Math.round(v * 100) / 100;

function reply(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: { 'Content-Type': 'application/json', 'Cache-Control': 'private, no-store', 'Access-Control-Allow-Origin': '*' },
  });
}

async function ventes(env) {
  if (!env.SUMUP_API_KEY || !env.SUMUP_MERCHANT_CODE) return { erreur: 'SumUp non configuré' };
  const today = day(Date.now());
  const month = today.slice(0, 7);
  const prev = day(new Date(month + '-01T12:00:00Z').getTime() - 86400000).slice(0, 7);
  const since = Math.min(Date.now() - DAYS * 86400000, new Date(prev + '-01T00:00:00Z').getTime() - 86400000);
  const base = 'https://api.sumup.com';
  const head = { Authorization: `Bearer ${env.SUMUP_API_KEY}` };
  const code = encodeURIComponent(env.SUMUP_MERCHANT_CODE);
  let url = `${base}/v2.1/merchants/${code}/transactions/history?limit=100&order=descending&oldest_time=${encodeURIComponent(new Date(since).toISOString())}`;
  const pays = [];
  for (let page = 0; url && page < 10; page++) {
    const r = await fetch(url, { headers: head });
    if (!r.ok) return { erreur: 'SumUp ' + r.status };
    const body = await r.json();
    const items = body.items || [];
    let older = false;
    for (const t of items) {
      const ts = Date.parse(t.timestamp);
      if (ts < since) { older = true; continue; }
      if (t.status !== 'SUCCESSFUL' || (t.type && t.type !== 'PAYMENT')) continue;
      pays.push({ ts, amount: Number(t.amount) || 0, label: String(t.product_summary || '').trim() });
    }
    if (older || !items.length) break;
    const next = (body.links || []).find(l => l.rel === 'next');
    const href = next && next.href;
    url = !href ? null : href.startsWith('http') ? href : href.startsWith('/') ? base + href
      : href.startsWith('?') ? `${base}/v2.1/merchants/${code}/transactions/history${href}`
      : `${base}/v2.1/merchants/${code}/transactions/${href}`;
  }
  const byDay = Object.fromEntries(lastDays(DAYS).map(d => [d, { d, ca: 0, n: 0 }]));
  const tot = { [month]: { ca: 0, n: 0 }, [prev]: { ca: 0, n: 0 } };
  for (const p of pays) {
    const d = day(p.ts);
    if (byDay[d]) { byDay[d].ca += p.amount; byDay[d].n++; }
    const m = tot[d.slice(0, 7)];
    if (m) { m.ca += p.amount; m.n++; }
  }
  const last = pays.sort((a, b) => b.ts - a.ts)[0];
  return {
    jours: Object.values(byDay).map(x => ({ ...x, ca: round2(x.ca) })),
    mois: { ca: round2(tot[month].ca), n: tot[month].n },
    moisPrec: { ca: round2(tot[prev].ca), n: tot[prev].n },
    derniere: last ? { montant: last.amount, date: new Date(last.ts).toISOString(), libelle: last.label.slice(0, 60) } : null,
  };
}

async function visites(env) {
  if (!env.CF_API_TOKEN || !env.CF_ACCOUNT_ID) return { erreur: 'Statistiques Cloudflare non configurées' };
  const days = lastDays(DAYS);
  const site = env.CF_SITE_TAG ? ', siteTag: $t' : '';
  const f = `filter: { date_geq: $s, date_leq: $e${site} }`;
  const query = `query($a: string, $s: Date, $e: Date${env.CF_SITE_TAG ? ', $t: string' : ''}) {
    viewer { accounts(filter: { accountTag: $a }) {
      jours: rumPageloadEventsAdaptiveGroups(limit: 100, ${f}, orderBy: [date_ASC]) { count sum { visits } dimensions { date } }
      pages: rumPageloadEventsAdaptiveGroups(limit: 5, ${f}, orderBy: [count_DESC]) { count dimensions { requestPath } }
    } } }`;
  const r = await fetch('https://api.cloudflare.com/client/v4/graphql', {
    method: 'POST',
    headers: { Authorization: `Bearer ${env.CF_API_TOKEN}`, 'Content-Type': 'application/json' },
    body: JSON.stringify({ query, variables: { a: env.CF_ACCOUNT_ID, s: days[0], e: days[days.length - 1], ...(env.CF_SITE_TAG ? { t: env.CF_SITE_TAG } : {}) } }),
  });
  const body = await r.json().catch(() => ({}));
  if (!r.ok || body.errors?.length) return { erreur: 'Cloudflare : ' + String(body.errors?.[0]?.message || r.status).slice(0, 160) };
  const acc = body.data?.viewer?.accounts?.[0] || {};
  const map = Object.fromEntries((acc.jours || []).map(g => [g.dimensions.date, g]));
  const jours = days.map(d => ({ d, visites: map[d]?.sum?.visits || 0, pages: map[d]?.count || 0 }));
  const sum = (arr, k) => arr.reduce((a, x) => a + x[k], 0);
  return {
    jours,
    semaine: { visites: sum(jours.slice(-7), 'visites'), pages: sum(jours.slice(-7), 'pages') },
    mois: { visites: sum(jours, 'visites'), pages: sum(jours, 'pages') },
    top: (acc.pages || []).map(g => ({ page: g.dimensions.requestPath, vues: g.count })),
  };
}

async function metaux(request, waitUntil) {
  const r = await cours({ request: new Request(new URL('/api/cours', request.url)), waitUntil });
  const d = await r.json().catch(() => ({}));
  if (!d.eurGramme) return { erreur: 'cours indisponible' };
  const g = d.eurGramme;
  return { or: g.XAU, argent: g.XAG, platine: g.XPT, palladium: g.XPD, maj: d.maj };
}

async function lettre(env) {
  if (!env.BREVO_API_KEY || !env.BREVO_LIST_ID) return { erreur: 'Brevo non configuré' };
  const head = { 'api-key': env.BREVO_API_KEY, accept: 'application/json' };
  const [l, sent, next] = await Promise.all([
    fetch('https://api.brevo.com/v3/contacts/lists/' + encodeURIComponent(env.BREVO_LIST_ID), { headers: head }).then(r => r.json()),
    fetch('https://api.brevo.com/v3/emailCampaigns?status=sent&limit=1&sort=desc&statistics=globalStats', { headers: head }).then(r => r.json()),
    fetch('https://api.brevo.com/v3/emailCampaigns?status=queued&limit=50&sort=asc', { headers: head }).then(r => r.json()),
  ]);
  if (l.id == null) return { erreur: 'Brevo : ' + String(l.message || 'liste introuvable').slice(0, 120) };
  const c = sent.campaigns?.[0];
  const s = c?.statistics?.globalStats || {};
  const q = (next.campaigns || []).filter(x => x.scheduledAt).sort((a, b) => a.scheduledAt.localeCompare(b.scheduledAt))[0];
  return {
    inscrits: l.uniqueSubscribers ?? l.totalSubscribers ?? 0,
    derniere: c ? {
      nom: c.subject || c.name, date: c.sentDate, envoyes: s.delivered || s.sent || 0,
      ouvertures: s.uniqueViews || 0, clics: s.uniqueClicks || 0,
      tauxOuverture: s.delivered ? Math.round(1000 * (s.uniqueViews || 0) / s.delivered) / 10 : 0,
    } : null,
    prochaine: q ? { nom: q.subject || q.name, date: q.scheduledAt } : null,
  };
}

// Relevé quotidien (cours et inscrits) pour tracer leurs courbes, puis lecture des 30 derniers jours.
async function history(env, m, l) {
  if (!env.ORDERS) return [];
  const today = day(Date.now());
  const snap = { d: today, or: m.or, argent: m.argent, platine: m.platine, inscrits: l.inscrits };
  if (m.or || l.inscrits != null) await env.ORDERS.put('tb:' + today, JSON.stringify(snap), { expirationTtl: 400 * 86400 });
  const days = lastDays(DAYS);
  const vals = await Promise.all(days.map(d => d === today ? snap : env.ORDERS.get('tb:' + d, 'json')));
  return vals.filter(Boolean);
}

const settle = (p) => p.catch(e => ({ erreur: String(e && e.message || e).slice(0, 160) }));

export async function onRequestGet({ request, env, waitUntil }) {
  const url = new URL(request.url);
  const k = await checkKey(env, request);
  if (k === 'off') return reply({ erreur: 'Tableau de bord non activé (réglage DASH_KEY dans Cloudflare).' }, 503);
  if (k === 'locked') return reply({ erreur: 'Trop d\'essais de clé : réessayez dans une heure.' }, 429);
  if (k !== 'ok') return reply({ erreur: 'Clé incorrecte.' }, 401);

  const cache = caches.default;
  const ck = new Request(new URL('/api/tableau/cache', url).toString());
  if (url.searchParams.get('frais') !== '1') {
    const hit = await cache.match(ck);
    if (hit) return reply(await hit.json());
  }
  const [v, vi, m, l] = await Promise.all([settle(ventes(env)), settle(visites(env)), settle(metaux(request, waitUntil)), settle(lettre(env))]);
  const histo = await settle(history(env, m.erreur ? {} : m, l.erreur ? {} : l));
  const data = { maj: new Date().toISOString(), ventes: v, visites: vi, metaux: m, lettre: l, histo: Array.isArray(histo) ? histo : [] };
  waitUntil(cache.put(ck, new Response(JSON.stringify(data), { headers: { 'Cache-Control': 'public, max-age=240' } })));
  return reply(data);
}

export function onRequestOptions() {
  return new Response(null, { headers: { 'Access-Control-Allow-Origin': '*', 'Access-Control-Allow-Headers': 'x-cle' } });
}
