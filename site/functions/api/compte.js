// POST /api/compte : comptes clients (facultatifs : on peut toujours commander sans compte).
// Le navigateur envoie { action, … } ; la réponse donne un « code » que la page traduit
// (les messages restent ainsi dans la langue du client).
//
// Sécurité :
// - mot de passe jamais gardé : empreinte PBKDF2-SHA256 (100 000 tours, sel de 16 octets) ;
// - session = jeton aléatoire de 32 octets dans un cookie HttpOnly, Secure, SameSite=Lax ;
//   seule son empreinte SHA-256 est gardée dans KV (30 jours) ;
// - requêtes acceptées seulement depuis le site lui-même (en-tête Origin) ;
// - 10 mots de passe faux par heure et par IP au plus, inscriptions et oublis limités ;
// - « mot de passe oublié » et inscription ne disent jamais si une adresse a déjà un compte ;
// - les commandes ne s'affichent qu'après confirmation de l'adresse email (lien envoyé).
import { json, isBot, tooMany, blocked, strike, sendMail, maison, esc } from '../../lib/shop.js';

const DAY = 86400, SESSION_DAYS = 30, ITER = 100000;
const enc = new TextEncoder();
const b64 = buf => btoa(String.fromCharCode(...new Uint8Array(buf))).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
const unb64 = s => Uint8Array.from(atob(s.replace(/-/g, '+').replace(/_/g, '/')), c => c.charCodeAt(0));
const rand = n => b64(crypto.getRandomValues(new Uint8Array(n)));
const sha = async s => b64(await crypto.subtle.digest('SHA-256', enc.encode(String(s))));
const okMail = e => /^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(e) && e.length <= 120;
const str = (v, max) => String(v ?? '').trim().slice(0, max);

async function hashPw(pw, salt, iter = ITER) {
  const key = await crypto.subtle.importKey('raw', enc.encode(pw), 'PBKDF2', false, ['deriveBits']);
  return b64(await crypto.subtle.deriveBits({ name: 'PBKDF2', hash: 'SHA-256', salt: unb64(salt), iterations: iter }, key, 256));
}
async function checkPw(user, pw) {
  const h = await hashPw(pw, user.salt, user.iter || ITER);
  let d = h.length ^ user.hash.length;
  for (let i = 0; i < Math.min(h.length, user.hash.length); i++) d |= h.charCodeAt(i) ^ user.hash.charCodeAt(i);
  return d === 0;
}
// faux calcul quand l'adresse n'a pas de compte : même durée de réponse
const DUMMY = { salt: 'AAAAAAAAAAAAAAAAAAAAAA', hash: '' };

const getUser = async (env, email) => JSON.parse((await env.ORDERS.get('user:' + email)) || 'null');
const putUser = (env, u) => env.ORDERS.put('user:' + u.email, JSON.stringify(u));

const cookie = (token, maxAge) => `gor_s=${token}; Path=/; HttpOnly; Secure; SameSite=Lax; Max-Age=${maxAge}`;
const withCookie = (res, c) => { res.headers.append('Set-Cookie', c); return res; };
const readToken = request => (/(?:^|;\s*)gor_s=([A-Za-z0-9_-]{20,80})/.exec(request.headers.get('cookie') || '') || [])[1];

async function openSession(env, user) {
  const token = rand(32);
  await env.ORDERS.put('sess:' + await sha(token), JSON.stringify({ email: user.email, gen: user.gen || 0 }), { expirationTtl: SESSION_DAYS * DAY });
  return cookie(token, SESSION_DAYS * DAY);
}
async function currentUser(env, request) {
  const t = readToken(request);
  if (!t) return null;
  const s = JSON.parse((await env.ORDERS.get('sess:' + await sha(t))) || 'null');
  if (!s) return null;
  const u = await getUser(env, s.email);
  return u && u.verified && (u.gen || 0) === s.gen ? u : null;  // un nouveau mot de passe ferme les autres sessions
}

// Adresses des liens envoyés par email : la page du compte, dans la langue du client.
const LANGS = ['en', 'es', 'it', 'de', 'pt', 'ru', 'nl', 'zh'];
const link = (request, lang, param, token) =>
  `${new URL(request.url).origin}${LANGS.includes(lang) ? '/' + lang : ''}/compte?${param}=${encodeURIComponent(token)}`;
const SIGN = '<p>Avec mes sincères salutations,<br>L\'équipe Gems of Rod</p>';
const btn = (href, label) => `<p style="margin:22px 0"><a href="${esc(href)}" style="background:#d9b673;color:#1a050b;padding:12px 22px;border-radius:999px;text-decoration:none;font-weight:600">${label}</a></p><p style="font-size:13px;color:#666">Si le bouton ne s'ouvre pas, copiez cette adresse dans votre navigateur :<br>${esc(href)}</p>`;

async function sendVerif(env, request, lang, user) {
  const token = rand(24);
  await env.ORDERS.put('verif:' + await sha(token), user.email, { expirationTtl: 2 * DAY });
  return sendMail(env, user.email, 'Confirmez votre compte – Gems of Rod',
    `<p>Madame, Monsieur,</p><p>Merci d'avoir ouvert votre compte Gems of Rod. Pour le confirmer, il suffit de toucher le bouton ci-dessous (lien valable 48 heures).</p>
${btn(link(request, lang, 'verif', token), 'Confirmer mon compte')}<p>Si vous n'êtes pas à l'origine de cette demande, ignorez simplement ce message : aucun compte ne sera ouvert.</p>${SIGN}`);
}

// Commandes d'une adresse : index « cmds: » tenu par /api/checkout, complété une fois
// par les commandes passées avant l'ouverture du compte.
async function backfill(env, email) {
  const refs = new Set(JSON.parse((await env.ORDERS.get('cmds:' + email)) || '[]'));
  let cursor, n = 0;
  do {
    const page = await env.ORDERS.list({ prefix: 'commande:', cursor });
    for (const k of page.keys) {
      if (++n > 3000) break;
      const o = JSON.parse((await env.ORDERS.get(k.name)) || 'null');
      if (o && o.customer && o.customer.email === email) refs.add(o.ref);
    }
    cursor = page.list_complete ? null : page.cursor;
  } while (cursor && n <= 3000);
  await env.ORDERS.put('cmds:' + email, JSON.stringify([...refs]));
}

const SHOWN = ['PAYEE', 'PAYEE_DEJA_VENDUE'];
async function ordersOf(env, email) {
  const refs = JSON.parse((await env.ORDERS.get('cmds:' + email)) || '[]');
  const out = [];
  for (const ref of refs.slice(-50)) {
    const o = JSON.parse((await env.ORDERS.get('commande:' + ref)) || 'null');
    if (o && SHOWN.includes(o.status) && o.customer && o.customer.email === email)
      out.push({ ref: o.ref, date: o.created, status: o.status, total: o.total, shipping: o.shipping,
        items: o.items.map(i => ({ name: i.name, price: i.price, slug: i.slug })) });
  }
  return out.sort((a, b) => String(b.date).localeCompare(String(a.date)));
}

const PROFILE = ['prenom', 'nom', 'telephone', 'adresse', 'complement', 'code_postal', 'ville', 'pays'];
const LIMITS = { prenom: 60, nom: 60, telephone: 30, adresse: 120, complement: 120, code_postal: 12, ville: 80, pays: 2 };
const readProfile = p => Object.fromEntries(PROFILE.map(k => [k, k === 'pays' ? str(p?.[k], 2).toUpperCase() : str(p?.[k], LIMITS[k])]));

const out = (code, status = 200, extra = {}) => json({ ok: status < 300, code, ...extra }, status);

export async function onRequestPost({ request, env }) {
  if (!env.ORDERS) return out('indisponible', 503);
  const origin = request.headers.get('origin');
  if (!origin || origin !== new URL(request.url).origin) return out('refuse', 403);
  const body = await request.json().catch(() => ({}));
  const action = String(body.action || ''), lang = String(body.lang || '').slice(0, 2);
  const email = str(body.email, 120).toLowerCase(), pw = String(body.password || '');

  if (action === 'moi') {
    const u = await currentUser(env, request);
    if (!u) return out('anonyme');
    return out('connecte', 200, { email: u.email, profil: u.profile || {}, commandes: await ordersOf(env, u.email) });
  }

  if (action === 'inscription') {
    if (isBot(body)) return out('verif_envoye');
    if (!okMail(email)) return out('email', 400);
    if (pw.length < 10 || pw.length > 200) return out('mdp_court', 400);
    if (await tooMany(env, request, 'compte-inscr', 5)) return out('trop', 429);
    const old = await getUser(env, email);
    if (old && old.verified) {
      // compte déjà ouvert : on prévient son titulaire, sans rien dire à la personne qui essaie
      await sendMail(env, email, 'Votre compte Gems of Rod',
        `<p>Madame, Monsieur,</p><p>Une demande d'ouverture de compte vient d'être faite avec votre adresse, qui a déjà un compte chez nous. Si c'est vous, connectez-vous ou utilisez « Mot de passe oublié » sur la page de votre compte. Sinon, ignorez ce message : rien n'a changé.</p>${SIGN}`);
      return out('verif_envoye');
    }
    const salt = rand(16);
    const user = { email, salt, hash: await hashPw(pw, salt), iter: ITER, created: new Date().toISOString(), verified: false, gen: 0,
      profile: { prenom: str(body.prenom, 60) } };
    if (!await sendVerif(env, request, lang, user)) return out('mail_off', 503);
    await putUser(env, user);
    return out('verif_envoye');
  }

  if (action === 'verif') {
    const key = 'verif:' + await sha(String(body.token || ''));
    const mail = await env.ORDERS.get(key);
    const u = mail && await getUser(env, mail);
    if (!u) return out('lien_perime', 400);
    await env.ORDERS.delete(key);
    u.verified = true;
    await putUser(env, u);
    await backfill(env, u.email).catch(() => {});
    return withCookie(out('verifie'), await openSession(env, u));
  }

  if (action === 'connexion') {
    if (await blocked(env, request, 'login', 10)) return out('bloque', 429);
    const u = okMail(email) ? await getUser(env, email) : null;
    const good = await checkPw(u || DUMMY, pw);
    if (!u || !good) { await strike(env, request, 'login'); return out('identifiants', 401); }
    if (!u.verified) {
      if (!await tooMany(env, request, 'compte-verif', 3)) await sendVerif(env, request, lang, u);
      return out('non_verifie', 403);
    }
    return withCookie(out('connecte', 200, { email: u.email }), await openSession(env, u));
  }

  if (action === 'deconnexion') {
    const t = readToken(request);
    if (t) await env.ORDERS.delete('sess:' + await sha(t));
    return withCookie(out('deconnecte'), cookie('', 0));
  }

  if (action === 'oubli') {
    if (!okMail(email)) return out('email', 400);
    if (await tooMany(env, request, 'compte-oubli', 5)) return out('trop', 429);
    const u = await getUser(env, email);
    if (u) {
      const token = rand(24);
      await env.ORDERS.put('reset:' + await sha(token), email, { expirationTtl: 3600 });
      const sent = await sendMail(env, email, 'Nouveau mot de passe – Gems of Rod',
        `<p>Madame, Monsieur,</p><p>Vous avez demandé à choisir un nouveau mot de passe pour votre compte Gems of Rod. Le lien ci-dessous est valable une heure.</p>
${btn(link(request, lang, 'reinit', token), 'Choisir un nouveau mot de passe')}<p>Si vous n'êtes pas à l'origine de cette demande, ignorez ce message : votre mot de passe actuel reste valable.</p>${SIGN}`);
      if (!sent) return out('mail_off', 503);
    }
    return out('oubli_envoye');
  }

  if (action === 'reinit') {
    if (pw.length < 10 || pw.length > 200) return out('mdp_court', 400);
    const key = 'reset:' + await sha(String(body.token || ''));
    const mail = await env.ORDERS.get(key);
    const u = mail && await getUser(env, mail);
    if (!u) return out('lien_perime', 400);
    await env.ORDERS.delete(key);
    u.salt = rand(16); u.hash = await hashPw(pw, u.salt); u.iter = ITER;
    u.gen = (u.gen || 0) + 1;     // toutes les anciennes sessions sont fermées
    const first = !u.verified;
    u.verified = true;            // le lien reçu prouve que l'adresse est bien la sienne
    await putUser(env, u);
    if (first) await backfill(env, u.email).catch(() => {});
    return withCookie(out('mdp_change'), await openSession(env, u));
  }

  // actions réservées à un client connecté
  const u = await currentUser(env, request);
  if (!u) return out('anonyme', 401);

  if (action === 'profil') {
    u.profile = readProfile(body.profil);
    await putUser(env, u);
    return out('enregistre', 200, { profil: u.profile });
  }

  if (action === 'supprimer') {
    if (await blocked(env, request, 'login', 10)) return out('bloque', 429);
    if (!await checkPw(u, pw)) { await strike(env, request, 'login'); return out('identifiants', 401); }
    await env.ORDERS.delete('user:' + u.email);
    await env.ORDERS.delete('cmds:' + u.email);
    const t = readToken(request);
    if (t) await env.ORDERS.delete('sess:' + await sha(t));
    // les commandes elles-mêmes restent conservées pour les obligations comptables
    if (maison.email) await sendMail(env, maison.email, 'Compte client supprimé',
      `<p>Le client ${esc(u.email)} a supprimé son compte depuis le site. Ses commandes restent conservées pour la comptabilité.</p>`);
    return withCookie(out('supprime'), cookie('', 0));
  }

  return out('inconnu', 400);
}

export const onRequestGet = () => json({ error: 'Méthode non autorisée.' }, 405);
