#!/usr/bin/env python3
"""Construit le site statique Gems of Rod dans site/dist/.

    python3 site/tools/build.py

Entrées : site/data/catalogue.json (repris de SumUp par import_sumup.py),
site/data/maison.json (coordonnées affichées), site/public/ (photos, logo),
site/src/ (styles et script). Sortie : des pages HTML prêtes à publier.
"""
import hashlib
import html, json, re, shutil, sys, zipfile
from datetime import date
from pathlib import Path
from urllib.parse import quote

sys.path.insert(0, str(Path(__file__).resolve().parent))
import pages  # noqa: E402
import cuts  # noqa: E402
import i18n  # noqa: E402

ROOT = Path(__file__).resolve().parents[1]
DIST = ROOT / "dist"
SITE = "https://gemsofrod.com"

def clean(path):
    """Adresse publique d'une page : Cloudflare Pages sert /tarifs et redirige /tarifs.html (308).
    Google doit recevoir l'adresse finale (canonical, sitemap, données structurées)."""
    path = re.sub(r"(^|/)index\.html$", r"\1", path)
    return f"{SITE}/" + re.sub(r"\.html$", "", path)
CAT = json.loads((ROOT / "data" / "catalogue.json").read_text())["products"]
# Noms affichés sur le site (data/noms.json, validés par Sébastien) ; SumUp garde les siens.
NOMS = json.loads((ROOT / "data" / "noms.json").read_text())
for _p in CAT:
    _p["name"] = NOMS.get(_p["slug"], _p["name"])
# Ligne sous le nom et familles de couleur (data/cartes.json, filtre de la boutique).
CARTES = json.loads((ROOT / "data" / "cartes.json").read_text())["pieces"]
COULEURS = [("bleu", "Bleu", "#3d6fb6"), ("violet", "Violet", "#7a4fa8"), ("rose", "Rose", "#d77a9c"),
            ("jaune", "Jaune et doré", "#e2b64a"), ("vert", "Vert", "#5f9a5a"), ("orange", "Orange et miel", "#c9783a"),
            ("incolore", "Incolore", "#e9e6e0"), ("bicolore", "Bicolore et changeante", "linear-gradient(135deg,#7a4fa8 50%,#e2b64a 50%)")]
MAISON = json.loads((ROOT / "data" / "maison.json").read_text())
# Stock en ligne : pièce unique (1) sauf les articles listés dans stock.json (ex. loupes).
STOCK = {k: v for k, v in json.loads((ROOT / "data" / "stock.json").read_text()).items() if isinstance(v, dict)}
def qty(p): return int(STOCK.get(p["slug"], {}).get("quantite", 1)) if p["available"] else 0
def unique(p): return p["slug"] not in STOCK
UNIQUE = '<span class="uniq">Pièce unique</span>'
LOT = '<span class="uniq">Vendu par lot</span>'


def badge(p):
    """Pastille de la carte : « Vendu par lot » pour un lot (demande de Sébastien, 15/12/2026), sinon « Pièce unique »."""
    if not unique(p):
        return ''
    return LOT if p['slug'].startswith('lot-') else UNIQUE

def qty_txt(n): return f"En stock : {n}" if n > 0 else "Épuisé"
TARIFS = json.loads((ROOT / "data" / "tarifs.json").read_text())
BY = {p["slug"]: p for p in CAT}
EMAIL = MAISON.get("email", "").strip()
INSTAGRAM = MAISON.get("instagram", "")
TIKTOK = MAISON.get("tiktok", "")
SOCIAL_SVG = {
    "Instagram": '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="3" width="18" height="18" rx="5" fill="none" stroke="currentColor" stroke-width="1.8"/><circle cx="12" cy="12" r="4.2" fill="none" stroke="currentColor" stroke-width="1.8"/><circle cx="17.4" cy="6.6" r="1.2" fill="currentColor"/></svg>',
    "TikTok": '<svg viewBox="0 0 24 24" aria-hidden="true"><path fill="currentColor" d="M16.6 3h-3.2v12.2a2.9 2.9 0 1 1-2.9-2.9c.3 0 .6 0 .9.1V9.1a6.1 6.1 0 1 0 5.2 6V9.2a7.6 7.6 0 0 0 4.4 1.4V7.4a4.4 4.4 0 0 1-4.4-4.4Z"/></svg>',
}
def social_icons():
    links = [(n, u) for n, u in (("Instagram", INSTAGRAM), ("TikTok", TIKTOK)) if u]
    return '<div class="social">' + "".join(
        f'<a href="{e(u)}" target="_blank" rel="noopener" aria-label="Gems of Rod sur {n}" title="{n}">{SOCIAL_SVG[n]}</a>' for n, u in links) + '</div>' if links else ""
PHONE = MAISON.get("legal", {}).get("telephone", "").strip()
PHONE_INTL = "+33" + re.sub(r"\D", "", PHONE)[1:] if PHONE.startswith("0") else re.sub(r"[^\d+]", "", PHONE)
GOOGLE = MAISON.get("fiche_google", "")  # fiche Google Business Profile (lien « Partager »)
PLAY = MAISON.get("application", "")
TERMS = MAISON["conditions"]

# Pièces mises en avant sur l'accueil (ordre d'affichage) ; ignorées si vendues.
HERO = MAISON["vitrine_ouverture"]
FEATURED = MAISON["selection_du_moment"]
CATS = [("pierres-fines", "Pierres fines", "Pierres Fines"), ("pierres-brutes", "Pierres brutes", "Pierres Brutes"),
        ("pierres-de-synthese", "Pierres de synthèse", "Pierres de synthèse"), ("bijoux", "Bijoux", "Bijoux"),
        ("collaborations", "Collaborations", "Collaborations"), ("materiel", "Matériel", "Matériel")]
CAT_KEY = {src: (key, label) for key, label, src in CATS}

e = lambda s: html.escape(str(s), quote=True)
eur = lambda v: f"{v:,.2f}".replace(",", " ").replace(".", ",").replace(" ", " ") + " €"
avail = [p for p in CAT if p["available"]]
catkey = lambda p: CAT_KEY.get(p["category"], ("autres", p["category"]))

def contact(subject):
    """Lien de contact : email si renseigné dans maison.json, sinon le bas de page."""
    return f"mailto:{EMAIL}?subject={quote(subject)}" if EMAIL else "#contact"

def spec(p, *keys):
    for k, v in p["specs"]:
        if k.lower() in keys:
            return v
    return ""

def card_meta(p):
    if p["slug"] in CARTES:
        return CARTES[p["slug"]]["ligne"]
    sp = re.sub(r"\s*\(.*?\)", "", spec(p, "espèce", "pierre"))
    second = spec(p, "origine") or spec(p, "taille") or spec(p, "métal")
    return ", ".join(x for x in (sp, second) if x) or catkey(p)[1]

CARD_SIZES = "(max-width:760px) 50vw, (max-width:1060px) 33vw, 25vw"

def srcset(r, f, sizes=CARD_SIZES):
    """Attributs srcset/sizes si une version 400 px existe (tools/thumbs.py)."""
    small = re.sub(r"\.webp$", "-400.webp", f)
    if not f or small == f or not (ROOT / "public" / small).exists():
        return ""
    return f' srcset="{r}{e(small)} 400w, {r}{e(f)} 640w" sizes="{sizes}"'

def img(p, i=0):
    if not p["images"]:
        return ""
    return p["images"][min(i, len(p["images"]) - 1)]["file"]

ICON = {
 "bagplus": '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4" aria-hidden="true"><path d="M5 8h14l-1.2 12H6.2z"/><path d="M9 8V6a3 3 0 0 1 6 0v2"/><path class="pl" d="M12 11.5v5M9.5 14h5"/><path class="ck" d="M9.3 14.2l1.9 1.9 3.6-3.8"/></svg>',
 "zoom": '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4"><path d="M14 4h6v6M10 20H4v-6M20 4l-7 7M4 20l7-7"/></svg>',
 "cart": '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4"><path d="M5 8h14l-1.2 12H6.2z"/><path d="M9 8V6a3 3 0 0 1 6 0v2"/></svg>',
 "menu": '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4"><path d="M4 8h16M4 16h16"/></svg>',
 "close": '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4"><path d="m6 6 12 12M18 6 6 18"/></svg>',
 "prev": '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4"><path d="m14 6-6 6 6 6"/></svg>',
 "user": '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4"><circle cx="12" cy="8.5" r="3.6"/><path d="M4.8 20c.8-3.8 3.6-6 7.2-6s6.4 2.2 7.2 6"/></svg>',
 "next": '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.4"><path d="m10 6 6 6-6 6"/></svg>',
}

def ver(name):
    """Empreinte du fichier : change à chaque modification, ce qui oblige les navigateurs
    à recharger le CSS/JS au lieu de garder l'ancienne version en mémoire."""
    return hashlib.sha1((DIST / "assets" / name).read_bytes()).hexdigest()[:8]


TOOLS = ('<!--LANGSEL-->' + '<a class="icon-btn acct-btn" id="acctBtn" href="{R}compte.html" aria-label="Mon compte" title="Mon compte">' + ICON["user"] + '</a>' + f'<button class="icon-btn" id="cartBtn" aria-label="Ouvrir le panier">{ICON["cart"]}<span class="count" id="count"></span></button>'
         f'<button class="icon-btn" id="menuBtn" aria-label="Menu" aria-expanded="false">{ICON["menu"]}</button>')

def home_header(r):
    """Barre transparente de l'accueil immersif : petit logo (apparaît quand le grand logo part),
    liens, bouton Boutique doré, panier et menu."""
    return f"""<header class="x-top">
<a href="{r}index.html" id="xTopLogo" class="x-tl" aria-label="Gems of Rod, accueil"><img src="{r}img/logo/logo.webp" srcset="{r}img/logo/logo-480.webp 480w, {r}img/logo/logo.webp 1000w" sizes="240px" alt="" width="1000" height="617"></a>
<span class="x-mid">PIERRES PRÉCIEUSES &amp; FINES</span>
<nav class="x-nav" aria-label="Navigation principale"><a class="x-menu x-hideS" href="{r}histoire.html">Notre histoire</a><a class="x-menu x-hideS" href="{r}tarifs.html">Tarifs</a><a class="x-menu x-hideS" href="#atelier">L'atelier</a><a class="x-menu x-hideS" href="#sur-mesure">Sur mesure</a><a class="x-shop" href="{r}boutique.html">{ICON['cart']}Boutique</a>{TOOLS.replace("{R}", r)}</nav>
</header>"""

def page(r, title, desc, body, path, current="", head_extra="", search="", home=False):
    nav = [(f"{r}boutique.html", "Boutique"), (f"{r}histoire.html", "Notre histoire"), (f"{r}tarifs.html", "Tarifs"), (f"{r}index.html#atelier", "L'atelier"), (f"{r}index.html#sur-mesure", "Sur mesure"), ("#contact", "Contact")]
    links = "".join(f'<a href="{h}"{" aria-current=page" if l == current else ""}>{l}</a>' for h, l in nav)
    shop_links = "".join(f'<li><a href="{r}boutique.html#{k}">{l}</a></li>' for k, l, _ in CATS if any(catkey(p)[0] == k for p in avail))
    contact_links = (f'<li><a href="mailto:{e(EMAIL)}">{e(EMAIL)}</a></li>' if EMAIL else "") + \
                    (f'<li><a href="tel:{PHONE_INTL}">{e(PHONE)}</a></li>' if PHONE else "") + \
                    (f'<li><a href="{e(GOOGLE)}" rel="noopener" target="_blank">Avis Google</a></li>' if GOOGLE else "") + \
                    f'<li><a href="{r}index.html#sur-mesure">Demander un devis</a></li>'
    if home:
        top = home_header(r)
    else:
        top = ('<div class="ribbon">' + " · ".join(e(t) for t in TERMS) + '</div>\n<header><div class="bar">\n'
               f'<a class="logo" href="{r}index.html" aria-label="Gems of Rod, accueil"><img src="{r}img/logo/monogramme.webp" alt="" width="77" height="48">Gems of Rod</a>\n'
               f'<nav class="main" aria-label="Navigation principale">{links}</nav>\n<div class="tools">{TOOLS.replace("{R}", r)}</div>\n</div></header>')
    home_js = f'<script src="{r}assets/gem.js?v={ver("gem.js")}"></script><script src="{r}assets/home.js?v={ver("home.js")}"></script>' if home else ""
    body_cls = ' class="imm"' if home else ""
    return f"""<!DOCTYPE html>
<html lang="fr" data-root="{r}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{e(title)}</title>
<meta name="claude:search" content="{e(search or 'Site de la boutique en ligne Gems of Rod, atelier lapidaire : pierres précieuses et fines taillées à la main, bijoux et créations sur mesure. Thème sombre bordeaux et or, photos des pierres, panier et fiches techniques.')}">
<meta name="description" content="{e(desc)}">
<link rel="canonical" href="{clean(path)}">
<!--HREFLANG--><meta property="og:title" content="{e(title)}"><meta property="og:description" content="{e(desc)}"><meta property="og:url" content="{clean(path)}"><meta property="og:locale" content="fr_FR"><meta property="og:site_name" content="Gems of Rod">
{'' if 'og:type' in head_extra else '<meta property="og:type" content="website">'}{'' if 'og:image' in head_extra else f'<meta property="og:image" content="{SITE}/img/maison/partage-jenny.jpg">'}<meta name="twitter:card" content="summary_large_image">
<link rel="icon" href="{r}img/logo/icone-32.png" sizes="32x32"><link rel="apple-touch-icon" href="{r}img/logo/icone-180.png">
<meta name="theme-color" content="#16050c">
<link rel="preload" href="{r}fonts/geologica-latin.woff2" as="font" type="font/woff2" crossorigin>
<link rel="stylesheet" href="{r}assets/site.css?v={ver('site.css')}">
<link rel="stylesheet" href="{r}assets/fx.css?v={ver('fx.css')}">
<!--I18NJS--><script>window.tr=s=>(window.GOR_T||{{}})[s]||s</script>
{head_extra}<link rel="stylesheet" href="{r}assets/refonte.css?v={ver('refonte.css')}">
</head>
<body{body_cls}>
{top}
<nav class="mnav" id="mnav" aria-label="Menu">{links}<a href="{r}compte.html"{" aria-current=page" if current == "Mon compte" else ""}>Mon compte</a></nav>
<main>
{body}
{letter_band(r)}
</main>
<footer id="contact"><div class="foot">
<div><img class="brandf" src="{r}img/logo/logo-480.webp" alt="Gems of Rod" width="210" height="130" loading="lazy"><p>Atelier lapidaire et maison de gemmes de couleur. Pierres précieuses et fines naturelles, taillées à la main en France.</p>{social_icons()}</div>
<div><h2>Boutique</h2><ul>{shop_links}</ul></div>
<div><h2>Contact</h2><ul>{contact_links}</ul></div>
<div><h2>Informations</h2><ul><li><a href="{r}livraison-retours.html">Livraison et retours</a></li><li><a href="{r}cgv.html">Conditions générales de vente</a></li><li><a href="{r}mentions-legales.html">Mentions légales</a></li><li><a href="{r}cgv.html#mediation">Médiation : CM2C</a></li><li><a href="{r}confidentialite.html">Confidentialité</a></li><li><a href="{r}compte.html">Mon compte</a></li></ul></div>
</div>
<div class="legal"><span>© {date.today().year} Gems of Rod, gemsofrod.com</span><span>Paiement sécurisé par SumUp</span></div></footer>
<div class="veil" id="veil"></div>
<div class="cookie" id="cookieNote" role="region" aria-label="Cookies" hidden><div><p>Ce site ne dépose aucun cookie de suivi ni de publicité. Votre panier reste dans votre navigateur, une mesure d'audience anonyme, sans cookie, nous aide à améliorer le site, et un cookie de connexion, strictement nécessaire, n'est créé que si vous vous connectez à votre compte client.</p><a href="{r}confidentialite.html#cookies">Politique de confidentialité</a></div><button class="btn" id="cookieOk" type="button">J'ai compris</button></div>
<aside class="cart" id="cart" aria-label="Panier" aria-hidden="true">
<div class="cart-h"><h3>Votre panier</h3><button class="icon-btn" id="closeCart" aria-label="Fermer le panier">{ICON['close']}</button></div>
<div class="cart-l" id="cartList"></div>
<div class="cart-f"><div class="tot"><span>Total</span><b id="total"></b></div>
<a class="btn solid wide" id="pay" href="{r}commande.html">Commander <span class="arrow">→</span></a>
<small id="payMsg">{e(TERMS[0])}. Paiement par carte via SumUp.</small></div>
</aside>
<div class="toast" id="toast" role="status" aria-live="polite"></div>
{nl_pop(r)}
<script src="{r}assets/catalogue.js?v={ver('catalogue.js')}"></script>
<script src="{r}assets/site.js?v={ver('site.js')}"></script>{home_js}
<script src="{r}assets/fx.js?v={ver('fx.js')}"></script>
</body>
</html>
"""

def nl_form(r, s=""):
    """Formulaire d'inscription à la lettre (bas de toutes les pages, et fenêtre d'invitation avec s="p")."""
    return (f'<form class="nl" novalidate><div class="hp" aria-hidden="true"><input class="nl-hp" name="gor_verif" type="text" tabindex="-1" autocomplete="off"></div>'
            f'<label for="nlEmail{s}" class="vh">Votre adresse email</label><input id="nlEmail{s}" class="nl-email" type="email" placeholder="Votre adresse email" autocomplete="email">'
            f'<button class="btn solid" type="submit">S\'inscrire</button><label class="check"><input type="checkbox" class="nl-ok"> <span>J\'accepte de recevoir la lettre de Gems of Rod. Désinscription en un clic, voir la <a href="{r}confidentialite.html">confidentialité</a>.</span></label>'
            f'<p class="msg nl-msg" aria-live="polite"></p></form>')

def letter_band(r):
    return (f'<section class="band letter">\n <div class="wrap">\n  <div><h2>Les nouvelles pierres, en avant-première</h2><p class="lead" style="margin-top:12px">Une lettre par mois : nouvelles pierres, coulisses de l\'atelier, conseils pour bien choisir.</p></div>\n  '
            + nl_form(r) + '\n </div>\n</section>')

def nl_pop(r):
    """Fenêtre d'invitation à la lettre : montrée une fois (site.js), jamais pendant une commande."""
    return (f'<div class="nlpop" id="nlPop" role="dialog" aria-modal="false" aria-labelledby="nlPopT" hidden><button class="icon-btn nlpop-x" id="nlPopX" type="button" aria-label="Fermer">{ICON["close"]}</button>'
            f'<img src="{r}img/logo/monogramme.webp" alt="" width="77" height="48"><h2 id="nlPopT">Les nouvelles pierres, en avant-première</h2>'
            f'<p>Une lettre par mois : nouvelles pierres, coulisses de l\'atelier, conseils pour bien choisir.</p>{nl_form(r, "p")}</div>')

def card(p, r, lazy=True, prio=False):
    key, label = catkey(p)
    second = f'<img src="{r}{e(img(p, 1))}"{srcset(r, img(p, 1))} alt="" loading="lazy">' if len(p["images"]) > 1 else ""
    cols = " ".join(CARTES.get(p["slug"], {}).get("couleurs", []))
    return f"""<article class="card" data-cat="{key}" data-col="{cols}" data-price="{p['price']}" data-name="{e(p['name'])}">
<div class="pic"><img src="{r}{e(img(p))}"{srcset(r, img(p))} alt="{e(p['name'])}"{' loading="lazy"' if lazy else ' fetchpriority="high"' if prio else ''}>{second}{badge(p)}</div>
<div class="cb"><h3><a href="{r}produit/{p['slug']}.html">{e(p['name'])}</a></h3><p class="meta">{e(card_meta(p))}</p>
{'' if unique(p) else f'<p class="qty" data-qty="{p["slug"]}">{qty_txt(qty(p))}</p>'}
<div class="row"><span class="price">{eur(p['price'])}</span><button class="add ico" data-slug="{p['slug']}" aria-label="Ajouter au panier" title="Ajouter au panier">{ICON["bagplus"]}</button></div></div>
</article>"""

def short(p):
    sp = re.sub(r"\s*\(.*?\)", "", spec(p, "espèce", "pierre"))
    col = spec(p, "couleur").split(" ")[0].lower()
    if sp:
        return f"{sp} {col}".strip() if col and col not in sp.lower() else sp
    n = p["name"].split(":")[-1] if ":" in p["name"] else p["name"]
    return re.sub(r"\s*[–-]\s.*$|\s+de\s+\d.*$|,?\s+\d.*$", "", n).strip().rstrip(",")

LAZY = ' loading="lazy"'

TEINTES = {"bleu": "#12345c", "violet": "#4b1140", "rose": "#5c1735", "jaune": "#6b430c", "vert": "#0f4a43", "orange": "#6a2f0d", "incolore": "#3b3240", "bicolore": "#4a2450"}

def teinte(p):
    """Couleur que prend l'accueil devant une pièce : maison.json (accueil_teintes), sinon sa famille de couleur."""
    cols = CARTES.get(p["slug"], {}).get("couleurs", [])
    return MAISON.get("accueil_teintes", {}).get(p["slug"]) or TEINTES.get(cols[0] if cols else "", "#4a1022")


def home():
    """Accueil de la refonte (23/12/2026, validée par Sébastien sur la vidéo « Projet de refonte ») :
    pierre taillée au défilement (gem.js + home.js), pièces, boutique par couleur, bague sur mesure."""
    r = ""
    count = lambda *ks: sum(1 for p in avail if catkey(p)[0] in ks)
    # 1. pièces mises en avant (01/06) : choix et textes de maison.json, pièces vendues retirées
    pieces = [(BY[s], t, m) for s, t, m in MAISON.get("accueil_pieces", []) if s in BY and BY[s]["available"]]
    if len(pieces) < 3:
        pieces += [(p, short(p), card_meta(p)) for p in sorted(avail, key=lambda p: -p["price"]) if p not in [x[0] for x in pieces]][:6 - len(pieces)]
    slides = "".join(
        f'<div class="g-sl" data-name="{e(t)}" data-meta="{e(m)}" data-price="{e(eur(p["price"]))}" data-href="produit/{p["slug"]}.html" data-tint="{teinte(p)}">'
        f'<img src="{e(img(p))}" alt="{e(p["name"])}"{LAZY}></div>'
        for i, (p, t, m) in enumerate(pieces))
    p0, t0, m0 = pieces[0]
    # 2. par la couleur : toutes les pièces en vente qui ont une couleur, rangées par famille
    order = [k for k, _, _ in COULEURS]
    cols = lambda p: CARTES.get(p["slug"], {}).get("couleurs", [])
    tinted = sorted((p for p in avail if cols(p)), key=lambda p: (order.index(cols(p)[0]), -p["price"]))
    heart = max(tinted, key=lambda p: (p["slug"].startswith("l-eclat-des-profondeurs"), p["price"]))["slug"]
    stones = "".join(f'<a class="g-st" href="produit/{p["slug"]}.html" data-col="{" ".join(cols(p))}"{" data-heart" if p["slug"] == heart else ""}>'
                     f'<img src="{e(img(p))}"{srcset("", img(p), "200px")} alt="" loading="lazy" width="200" height="200"><span><b>{e(p["name"])}</b><small>{eur(p["price"])}</small></span></a>' for p in tinted)
    hues = '<button type="button" data-c="" data-tint="#4a1022" aria-pressed="true">Toutes</button>' + "".join(
        f'<button type="button" data-c="{k}" data-tint="{TEINTES[k]}" aria-pressed="false">{l}</button>' for k, l, _ in COULEURS if any(k in cols(p) for p in tinted))
    # 3. univers (catégories ayant au moins une pièce en vente)
    peek_img = {"pierres-fines": "spinelle-rose-0-875-carat", "pierres-brutes": "lot-apatite-bleue-28-596-carat",
                "bijoux": "bague-solitaire-argent-925-and-saphir-rose-synthetique", "collaborations": "pendentif-citrine-et-argent-925",
                "pierres-de-synthese": "saphir-synthetique-rose-carre-taille-main-5-615-carats", "materiel": "schweizer-loupe-d-horloger-joaillier-tech-line-15x"}
    univ = []
    for k, l, _ in CATS:
        n = count(k)
        if not n:
            continue
        s = peek_img.get(k)
        pic = BY[s] if s in BY and BY[s]["available"] and catkey(BY[s])[0] == k else next(p for p in avail if catkey(p)[0] == k)
        univ.append((k, l, n, pic))
    rows = "".join(f'<a class="x-c" href="boutique.html#{k}"><span>{l}</span><span class="x-n">{n}</span></a>' for k, l, n, _ in univ)
    peeks = "".join(f'<img src="{e(img(p))}"{srcset("", img(p), "(max-width:760px) 40vw, 22vw")} alt="" loading="lazy">' for _, _, _, p in univ)
    # 4. chiffres (la grande aigue-marine seulement tant qu'elle est en vente)
    big = BY.get("l-eclat-des-profondeurs-aigue-marine-de-22-48-carats")
    facts = ['<div class="x-fact x-rv"><b data-n="8" data-d="0">8<small>/10</small></b><p><strong>Dureté du spinelle sur l\'échelle de Mohs</strong>Assez dure pour être portée tous les jours en bague, sans craindre les rayures du quotidien.</p></div>']
    if big and big["available"]:
        facts.append('<div class="x-fact x-rv"><b data-n="22.48" data-d="2">22,48<small>ct</small></b><p><strong>Notre plus grande aigue-marine</strong>« L\'Éclat des Profondeurs », 24 mm de long, sans aucun traitement.</p></div>')
    facts.append(f'<div class="x-fact x-rv"><b data-n="{len(avail)}" data-d="0">{len(avail)}<small>pièces</small></b><p><strong>En ligne aujourd\'hui</strong>Pierres fines, pierres brutes, bijoux et collaborations, chacune expédiée en Colissimo suivi et assuré.</p></div>')
    app = f"""<section class="band">
 <div class="wrap app">
  <img src="img/maison/app.webp" alt="Icône de l'application Gems of Rod Encyclopédie" loading="lazy">
  <div><h3 style="font-size:28px">L'application Gems of Rod Encyclopédie</h3><p>173 pierres précieuses, pierres fines et minéraux ornementaux : fiches techniques, origines, prix indicatifs au carat et un atelier de facettage pour simuler vos tailles. Gratuite et entièrement hors-ligne.</p></div>
  <a class="btn" href="{e(PLAY)}">Google Play <span class="arrow">→</span></a>
 </div>
</section>""" if PLAY else ""
    mail = f'<a class="x-mail" href="{contact("Demande de pierre ou de bijou sur mesure")}">→ nous écrire</a>' + (f'<span class="x-cap">{e(EMAIL)}</span>' if EMAIL else "")
    body = f"""
<canvas id="gGl" aria-hidden="true"></canvas>
<section class="g-hero" id="gHero">
 <div class="g-pin">
  <img class="g-poster" src="img/maison/pierre-taillee.webp" alt="" width="900" height="900" loading="lazy">
  <div class="g-lay" id="gS1"><h1 id="gT1">Chaque pierre a traversé des millions d'années avant d'arriver jusqu'à vous.</h1>
   <p>Pierres précieuses et fines, taillées à la main, choisies une à une par un lapidaire.</p></div>
  <div class="g-lay g-hud" id="gHud" aria-hidden="true"><div class="g-r"><div><p>Facette</p><b id="gFn">0</b></div><span id="gAng"></span></div>
   <ul class="g-stages" id="gStages"><li>Ébauche</li><li>Pavillon</li><li>Couronne</li><li>Table</li></ul></div>
  <div class="g-lay" id="gS3"><h2 id="gT3">Nous choisissons celles qui méritent la lumière.</h2></div>
 </div>
</section>

<section class="g-pieces" id="gPieces" aria-label="Nos pièces" style="height:{170 + len(pieces) * 80}svh">
 <div class="g-pin">
  <div class="g-bg"></div>
  <div id="gFrame">{slides}</div>
  <canvas id="gFacets" aria-hidden="true"></canvas>
  <div class="g-info" id="gInfo">
   <h3 id="xName">{e(t0)}</h3>
   <p id="xMeta">{e(m0)}</p>
   <div class="g-buy"><span class="price" id="xPrice">{eur(p0["price"])}</span><a class="btn solid" id="xLink" href="produit/{p0["slug"]}.html">Voir la pièce</a></div>
  </div>
 </div>
</section>

<section class="g-col" id="gCol">
 <div class="g-in">
  <div class="g-head"><h2>Par la couleur</h2><a class="btn" href="boutique.html">Toute la boutique</a></div>
  <div class="g-hues" id="gHues" role="group" aria-label="Couleurs">{hues}</div>
  <div class="g-wheel" id="gWheel">{stones}</div>
 </div>
</section>

<section class="x-atl" id="atelier">
 <figure class="x-shot" id="xShot" style="margin:0"><img src="img/maison/bruts.webp" alt="Cristaux bruts de gemmes avant la taille à la main" loading="lazy"></figure>
 <div class="x-rv">
  <p class="x-cap">L'atelier</p>
  <h2>Taillées dans <em>mon atelier</em>, en France.</h2>
  <p>Spinelles, topazes, grenats, aigues-marines : je les taille facette par facette pour faire ressortir leur éclat et leur couleur.</p>
  <p>Je choisis la taille selon la pierre brute que j'ai sur la table. Les joailliers et les créateurs les montent en bijoux, les collectionneurs les gardent telles quelles.</p>
  <a class="btn" href="boutique.html#pierres-fines" style="margin-top:10px">Voir les pierres taillées <span class="arrow">→</span></a>
 </div>
</section>

<section class="x-me">
 <div class="x-in">
  <figure style="margin:0"><div class="x-pic" id="xPic"><img src="img/maison/portrait.webp" alt="{e(MAISON['fondateur'])}, artisan lapidaire et fondateur de Gems of Rod" loading="lazy"></div><figcaption class="x-cap">{e(MAISON['fondateur'])} — lapidaire, fondateur</figcaption></figure>
  <div class="x-rv">
   <p class="x-cap">Le lapidaire</p>
   <h2>Chaque pierre, <em>décrite sans détour.</em></h2>
   <p>Pour chaque pierre, j'indique le poids, les dimensions, le traitement, et l'origine quand on peut l'établir. Une fiche d'identification est disponible sur demande.</p>
   <a class="x-go" href="histoire.html">Lire notre histoire →</a>
  </div>
 </div>
</section>

<section class="x-facts">{"".join(facts)}</section>

<section class="g-ring" id="sur-mesure">
 <div class="g-pin" id="gRing">
  <img class="g-poster" src="img/maison/bague-sur-mesure.webp" alt="" width="900" height="900" loading="lazy">
  <div class="g-lay" id="gRingT"><h2 id="gT7">Votre bijou, dessiné autour de votre pierre.</h2>
   <div class="g-more"><p>Bague, pendentif, boucles d'oreilles ou chevalière : la pièce est créée autour de la pierre que vous aurez choisie.</p>
   <a class="btn solid" href="{contact('Demande de devis sur mesure')}">Demander un devis</a></div></div>
 </div>
</section>

<section class="x-sm">
 <div class="x-steps" id="xSteps">
  <div class="x-step" style="--d:0s"><b>1</b><h3>Un premier échange</h3><p>Vos envies, l'occasion, votre budget et vos mesures, de vive voix ou par message.</p></div>
  <div class="x-step" style="--d:.18s"><b>2</b><h3>Le choix de la pierre</h3><p>Une sélection de pierres avec leur poids, leur origine et leurs traitements.</p></div>
  <div class="x-step" style="--d:.36s"><b>3</b><h3>Le dessin en 3D</h3><p>Modélisation, vues cotées et rendu réaliste pour valider chaque détail avant la fonte.</p></div>
  <div class="x-step" style="--d:.54s"><b>4</b><h3>La fabrication</h3><p>Fonte, sertissage et polissage, puis remise en main propre ou envoi assuré.</p></div>
 </div>
 <div class="x-terms"><span>Devis valable {MAISON['devis_validite_jours']} jours · acompte de {MAISON['acompte_pourcent']} % à la commande, qui vaut validation.</span><a class="btn" href="{contact('Demande de devis sur mesure')}">Demander un devis <span class="arrow">→</span></a></div>
</section>

<section class="x-cats" id="xCats">
 <div class="x-head"><h2>Explorer</h2><span class="x-cap">{len(univ)} univers</span></div>
 <div>{rows}</div>
 <div class="x-peek" id="xPeek" aria-hidden="true">{peeks}</div>
</section>

<section class="x-end">
 <p class="x-big x-rv">Pour une pierre précise<br><em>et un bijou</em> sur mesure.</p>
 <div class="x-row x-rv">{mail}</div>
</section>

{app}"""
    org = {"@context": "https://schema.org", "@type": "OnlineStore", "@id": f"{SITE}/#maison", "name": "Gems of Rod",
           "url": f"{SITE}/", "logo": f"{SITE}/img/logo/logo.webp", "image": f"{SITE}/img/maison/partage-jenny.jpg",
           "description": "Atelier lapidaire en France : pierres précieuses et fines naturelles taillées à la main, bijoux et créations sur mesure.",
           "foundingDate": "2024-03", "areaServed": "FR", "knowsLanguage": "fr",
           "knowsAbout": ["taille de pierres précieuses", "lapidaire", "pierres fines", "gemmologie", "sertissage", "bijoux sur mesure"]}
    if EMAIL:
        org["email"] = EMAIL
    if PHONE:
        org["telephone"] = PHONE_INTL
    same = [u for u in (INSTAGRAM, TIKTOK, GOOGLE) if u]
    if same:
        org["sameAs"] = same
    org = [org, {"@context": "https://schema.org", "@type": "WebSite", "name": "Gems of Rod", "url": f"{SITE}/",
                 "inLanguage": "fr-FR", "publisher": {"@id": f"{SITE}/#maison"}}]
    head = (f'<link rel="stylesheet" href="assets/home.css?v={ver("home.css")}">\n'
            f'<meta property="og:image" content="{SITE}/img/maison/partage-jenny.jpg">\n'
            '<script>document.documentElement.classList.add("js")</script>\n'
            f'<script type="application/ld+json">{json.dumps(org, ensure_ascii=False)}</script>\n')
    return page(r, "Lapidaire en France, pierres taillées main | Gems of Rod",
                "Atelier lapidaire en France : pierres précieuses et fines naturelles, taillées à la main et documentées, pour créateurs de bijoux et collectionneurs.",
                body, "", head_extra=head, home=True)

def histoire():
    """Page « Notre histoire » : uniquement les faits donnés par Sébastien (10/12/2026)."""
    r = ""
    steps = [
        ("2020", "Pendant le confinement", "Tout commence pendant le confinement. Le temps s'arrête, et une passion naît pour les pierres : leur couleur, leur origine, la lumière qu'elles renvoient."),
        ("Ensuite", "En autodidacte", "J'apprends seul : la gemmologie, la lecture d'une pierre brute, puis la taille, facette par facette."),
        ("Mars 2024", "Gems of Rod devient officiel", "La passion devient une maison : la sélection, la taille et la vente de pierres précieuses et de pierres fines naturelles."),
        ("Aujourd'hui", "L'atelier et la boutique", "Je taille dans mon atelier, en France, des spinelles, des grenats, des aigues-marines, et bien d'autres. Les pierres sont en vente sur gemsofrod.com, les bijoux se créent sur mesure autour de la pierre choisie, et l'application Gems of Rod Encyclopédie partage gratuitement ce que j'apprends."),
    ]
    items = "".join(f'<li class="x-ts x-rv"><span class="x-dot" aria-hidden="true"></span><p class="x-yr">{y}</p><h2>{t}</h2><p>{d}</p></li>' for y, t, d in steps)
    body = f"""
<section class="x-hist">
 <p class="x-cap">Notre histoire</p>
 <h1>Née d'une passion, <em>devenue une maison.</em></h1>
 <p class="x-lead">Gems of Rod, c'est l'histoire d'un lapidaire autodidacte : {e(MAISON['fondateur'])}.</p>
</section>

<section class="x-tline">
 <ol id="xTl"><span class="x-fill" id="xFill" aria-hidden="true"></span>{items}</ol>
</section>

<section class="x-atl" style="padding-top:6vh">
 <figure class="x-shot x-open" style="margin:0"><img src="img/maison/bruts.webp" alt="Cristaux bruts de gemmes avant la taille à la main" loading="lazy"></figure>
 <div class="x-rv">
  <p class="x-cap">L'atelier</p>
  <h2>Chaque pierre, <em>taillée à la main.</em></h2>
  <p>Je choisis la taille selon la pierre brute que j'ai sur la table. Les joailliers et les créateurs les montent en bijoux, les collectionneurs les gardent telles quelles.</p>
  <div style="display:flex;gap:12px;flex-wrap:wrap;margin-top:18px"><a class="btn solid" href="boutique.html">Découvrir la boutique <span class="arrow">→</span></a><a class="btn" href="index.html#sur-mesure">Créer un bijou sur mesure</a></div>
 </div>
</section>
<script>
{{const tl=document.getElementById('xTl'),fill=document.getElementById('xFill'),red=matchMedia('(prefers-reduced-motion: reduce)').matches;
const f=()=>{{const r=tl.getBoundingClientRect(),p=Math.min(1,Math.max(0,(innerHeight*0.6-r.top)/r.height));fill.style.transform='scaleY('+(red?1:p)+')';}};
addEventListener('scroll',f,{{passive:true}});addEventListener('resize',f);f();
const els=document.querySelectorAll('.x-rv');
if('IntersectionObserver' in window){{const io=new IntersectionObserver(es=>es.forEach(x=>{{if(x.isIntersecting){{x.target.classList.add('x-shown');io.unobserve(x.target);}}}}),{{threshold:.3}});els.forEach(el=>io.observe(el));}}else els.forEach(el=>el.classList.add('x-shown'));}}
</script>"""
    head = (f'<link rel="stylesheet" href="assets/home.css?v={ver("home.css")}">\n'
            '<script>document.documentElement.classList.add("js")</script>\n')
    return page(r, "Notre histoire | Gems of Rod",
                "L'histoire de Gems of Rod : une passion pour les pierres née pendant le confinement, un apprentissage de lapidaire en autodidacte, une maison officielle depuis mars 2024.",
                body, "histoire.html", current="Notre histoire", head_extra=head)

def tarifs():
    """Page « Tarifs & cours des métaux » : grille de site/data/tarifs.json (reprise de backend/app/pricing.py)."""
    t = TARIFS
    prix = lambda v: f"{v} €" if v is not None else "sur devis"
    cats = "".join(
        f'<tr><th scope="row"><b>{e(c["nom"])}</b><span>{e(c["titre"])}</span><small>{e(c["ex"])}</small></th>'
        + "".join(f'<td data-l="{l}">{prix(v)}</td>' for l, v in zip(("≤ 1 ct", "1 à 3 ct", "3 à 10 ct", "> 10 ct"), c["prix"]))
        + f'<td data-l="Au-delà">+{c["sup"]} €/ct</td></tr>' for c in t["categories"])
    rows = lambda lst: "".join(f'<li><div><b>{e(a)}</b>{f"<small>{e(b)}</small>" if c else ""}</div><span>{e(c or b)}</span></li>'
                               for a, b, c in ((x[0], x[1], x[2] if len(x) > 2 else None) for x in lst))
    sert = "".join(f'<li><div><b>{e(n)}</b><small>{e(d)}</small></div><span>' + "<br>".join(f"{e(a)} : {e(b)}" for a, b in g) + '</span></li>'
                   for n, d, g in t["sertissage"])
    met = "".join(f'<li data-s="{s}" data-k="{k}"><div><b>{e(n)}</b><small>{e(d)}</small></div><span><em class="x-px">{eur(v)}</em>/g</span></li>'
                  for s, k, n, d, v in t["metaux"])
    poin = "".join(f'<li><div><b>{e(a)}</b></div><span>{e(b)}</span></li>' for a, b in t["poincons"])
    cond = "".join(f"<li>{e(c)}</li>" for c in t["conditions"])
    tl = t["tailles"]
    fams = dict(tl["familles"])
    def cutcard(c):
        pills = f'<li>{e(fams[c["fam"]])}</li>'
        if any(ch.isdigit() for ch in c["ll"]):
            pills += f'<li>L/l {e(c["ll"])}</li>'
        fac = c["fac"]
        if fac == "aucune":
            pass
        elif fac.startswith("selon"):
            pills += f"<li>facettes {e(fac)}</li>"
        elif fac != "—":
            pills += f"<li>{e(fac)} facettes</li>"
        return (f'<article class="x-cutc x-rv" data-f="{c["fam"]}"><div class="x-cutv">{cuts.svg(c["k"])}</div><h3>{e(c["nom"])}</h3>'
                f'<ul class="x-pills">{pills}</ul><p>{e(c["desc"])}</p><dl><dt>Atout</dt><dd>{e(c["atout"])}</dd><dt>À savoir</dt><dd>{e(c["savoir"])}</dd></dl>'
                f'<p class="x-cutp">{e(tl["tarifs"][c["tarif"]])}</p></article>')
    tc = "".join(cutcard(c) for c in tl["liste"])
    tfilt = '<button type="button" aria-pressed="true" data-f="">Toutes</button>' + "".join(
        f'<button type="button" aria-pressed="false" data-f="{k}">{e(n)}</button>' for k, n in tl["familles"])
    sim = t["simulateur"]
    prest = "".join(f'<option value="{k}">{e(l)}</option>' for k, l, _ in sim["prestations"])
    groups = {}
    for n, c in sim["pierres"]:
        groups.setdefault(c, []).append(f'<option value="{e(n)}" data-c="{c}"{" selected" if n == "Spinelle" else ""}>{e(n)}</option>')
    pierres = "".join(f'<optgroup label="{e(t["categories"][c-1]["nom"])} · {e(t["categories"][c-1]["titre"])}">' + "".join(o) + "</optgroup>" for c, o in sorted(groups.items()))
    cats = "".join(f'<option value="{i+1}">{e(c["nom"])} · {e(c["titre"])}</option>' for i, c in enumerate(t["categories"]))
    simdata = json.dumps({"categories": t["categories"], "simulateur": sim}, ensure_ascii=False).replace("</", "<\\/")
    body = f"""
<section class="x-hist">
 <p class="x-cap">Tarifs de l'atelier</p>
 <h1>La taille, <em>au juste prix.</em></h1>
 <p class="x-lead">Forfaits par pièce pour la taille de vos pierres et le sertissage, et le cours des métaux précieux. TVA non applicable, article 293 B du CGI.</p>
 <nav class="x-chips" aria-label="Sur cette page"><a href="#simulateur">Simulateur</a><a href="#demande">Demande de devis</a><a href="#tailles">Les tailles</a><a href="#taille">Taille</a><a href="#speciales">Tailles spéciales</a><a href="#sertissage">Sertissage</a><a href="#metaux">Cours des métaux</a></nav>
</section>

<section class="x-tar" id="simulateur">
 <div class="x-rv"><p class="x-cap">Estimation en ligne</p><h2>Simulez <em>votre tarif</em></h2>
 <p class="x-note">Choisissez la pierre, son poids une fois taillée et la prestation : l'estimation se calcule d'après la grille de l'atelier.</p></div>
 <div class="x-sim">
  <form class="x-simf" id="xSim" onsubmit="return false">
   <label>Prestation<select id="sPrest">{prest}</select></label>
   <label class="sStone">Pierre<select id="sPierre">{pierres}<option value="autre">Autre pierre…</option></select></label>
   <label id="sCatWrap" hidden>Catégorie de la pierre<select id="sCat">{cats}</select></label>
   <label class="sW">Poids de la pierre taillée (carats)<input id="sPoids" type="number" inputmode="decimal" min="0.01" step="0.01" value="2"></label>
   <fieldset><legend>Options</legend>
    <label class="x-ck" id="sUrgWrap"><input type="checkbox" id="sUrg"> Urgence, moins de 5 jours ouvrés (+50 %)</label>
    <label class="x-ck"><input type="checkbox" id="sPhoto"> Photographie HD de la pierre ({t["simulateur"]["photo"]} €)</label>
    <label class="x-ck"><input type="checkbox" id="sCert"> Certificat d'authenticité ({t["simulateur"]["certificat"]} €)</label>
   </fieldset>
   <label>Sertissage<select id="sSerti"><option value="aucun">Pas de sertissage</option><option value="griffes">Serti griffes</option><option value="clos">Serti clos</option></select></label>
   <label id="sMmWrap" hidden>Taille de la pierre à sertir (mm)<input id="sMm" type="number" inputmode="decimal" min="0.5" step="0.1" value="6"></label>
  </form>
  <aside class="x-simr" aria-live="polite">
   <p class="x-cap">Votre estimation</p>
   <ul id="sLignes"></ul>
   <p class="x-tot" id="sTotal">—</p>
   <p class="x-ac" id="sAcompte"></p>
   <a class="btn solid wide" id="sMail" href="#demande">Demander ce devis <span class="arrow">→</span></a>
   <p class="x-sm2">Estimation indicative, sans engagement : le prix ferme est donné après examen de la pierre. Tarifs HT, TVA non applicable (art. 293 B du CGI). Sertissage : main d'œuvre seule, hors pierre et monture. Devis valable {t["simulateur"]["validite_jours"]} jours.</p>
  </aside>
 </div>
 <script type="application/json" id="xSimData">{simdata}</script>
</section>

<section class="x-tar" id="demande">
 <div class="x-rv"><p class="x-cap">Votre demande</p><h2>Demandez <em>votre devis</em></h2>
 <p class="x-note">Décrivez votre pierre et le travail souhaité : l'estimation du simulateur est jointe à votre demande. C'est gratuit et sans engagement.</p></div>
 <form class="form x-dem" id="xDem" novalidate><div class="hp" aria-hidden="true"><input id="dHp" name="gor_verif" type="text" tabindex="-1" autocomplete="off"></div>
  <div class="fields">
   <label>Nom et prénom<input id="dNom" name="nom" autocomplete="name" maxlength="120" required></label>
   <label>Email<input id="dEmail" name="email" type="email" autocomplete="email" maxlength="120" required></label>
   <label>Téléphone <small>(facultatif)</small><input id="dTel" name="telephone" type="tel" autocomplete="tel" maxlength="30"></label>
   <label>Votre pierre<input id="dPierre" name="pierre" maxlength="160" required></label>
   <label class="full">Poids et dimensions actuels <small>(facultatif)</small><input id="dBrut" name="brut" maxlength="160"></label>
   <label class="full">Le travail souhaité <small>(facultatif)</small><textarea id="dMsg" name="message" rows="4" maxlength="2000"></textarea></label>
  </div>
  <p class="x-dest" id="dEst"></p>
  <button class="btn solid wide" type="submit" id="dGo">Envoyer ma demande</button>
  <p class="msg" id="dRep" role="status"></p>
  <p class="small">Vous recevez aussitôt un email de confirmation. Pour une taille ou une retaille, il contient le <a href="documents/accord-taille-gems-of-rod.pdf" target="_blank" rel="noopener">document à signer</a> si vous acceptez ensuite le devis. Vos informations servent uniquement à répondre à votre demande : voir la <a href="confidentialite.html">politique de confidentialité</a>.</p>
 </form>
</section>

<section class="x-tar" id="tailles">
 <div class="x-rv"><p class="x-cap">Guide</p><h2>Les tailles <em>en détail</em></h2>
 <p class="x-note">Chaque pierre brute se prête mieux à certaines formes : je choisis la taille avec vous selon la forme du brut, sa couleur et le bijou prévu. Chaque dessin montre la pierre vue de dessus, facette par facette.</p></div>
 <div class="x-cfilt" role="group" aria-label="Filtrer les tailles par famille">{tfilt}</div>
 <div class="x-cuts" id="xCuts">{tc}</div>
 <p class="x-note x-sm2">L/l : rapport longueur / largeur. Rapports et nombres de facettes sont des repères pour une taille standard : ils varient selon la pierre et le dessin choisi. « Tarif confirmé sur devis » : forme chiffrée après examen du brut.</p>
</section>

<section class="x-tar" id="taille">
 <div class="x-rv"><p class="x-cap">Facettage</p><h2>Taille classique</h2>
 <p class="x-note">Rond, ovale, coussin, marquise, poire, émeraude, trillion… Le prix dépend de la pierre et de son poids final.</p></div>
 <table class="x-grid"><thead><tr><th scope="col">Pierre</th><th scope="col">≤ 1 ct</th><th scope="col">1 à 3 ct</th><th scope="col">3 à 10 ct</th><th scope="col">&gt; 10 ct</th><th scope="col">Au-delà du seuil</th></tr></thead>
 <tbody>{cats}</tbody></table>
</section>

<section class="x-tar" id="speciales">
 <div class="x-rv"><p class="x-cap">Sur mesure</p><h2>Tailles spéciales et fantaisie</h2></div>
 <ul class="x-list">{rows(t["speciales"])}</ul>
 <div class="x-rv"><h3>Prestations annexes</h3></div>
 <ul class="x-list">{rows(t["annexes"])}</ul>
</section>

<section class="x-tar" id="sertissage">
 <div class="x-rv"><p class="x-cap">Bijouterie</p><h2>Sertissage</h2>
 <p class="x-note">Main d'œuvre seule, hors pierre et monture. Chaque bijou fait l'objet d'un devis personnalisé.</p></div>
 <ul class="x-list">{sert}</ul>
</section>

<section class="x-tar" id="conditions">
 <div class="x-rv"><p class="x-cap">À savoir</p><h2>Conditions</h2></div>
 <ul class="x-cond">{cond}</ul>
 <blockquote class="x-clause"><p class="x-cap">Clause de risque de casse</p><p>« {e(t["clause_casse"])} »</p></blockquote>
</section>

<section class="x-tar" id="metaux">
 <div class="x-rv"><p class="x-cap">Marchés</p><h2>Cours des métaux précieux</h2>
 <p class="x-note" id="xMaj">Valeur du métal au gramme, relevée le {e(t["metaux_releve"])}.</p></div>
 <ul class="x-list x-met" id="xMet">{met}</ul>
 <p class="x-note">Cours de référence du marché, à titre indicatif : ce n'est ni un prix d'achat ni un prix de vente. Le prix du métal retenu pour un bijou est celui du jour de la commande. Sources : gold-api.com et taux de change de la Banque centrale européenne.</p>
 <div class="x-rv"><h3>Lire un poinçon</h3></div>
 <ul class="x-list">{poin}</ul>
 <p class="x-note">L'or gris est rhodié pour sa teinte blanche ; ce dépôt s'use avec le temps et se renouvelle à l'atelier.</p>
</section>

<section class="x-tar x-tend x-rv">
 <h2>Un projet, <em>une pierre à tailler ?</em></h2>
 <p class="x-note">Devis gratuit, établi selon votre pierre.</p>
 <div style="display:flex;gap:12px;flex-wrap:wrap;justify-content:center;margin-top:18px"><a class="btn solid" href="index.html#sur-mesure">Demander un devis <span class="arrow">→</span></a><a class="btn" href="boutique.html">Voir la boutique</a></div>
</section>
<script>
{{const els=document.querySelectorAll('.x-rv');
if('IntersectionObserver' in window){{const io=new IntersectionObserver(es=>es.forEach(x=>{{if(x.isIntersecting){{x.target.classList.add('x-shown');io.unobserve(x.target);}}}}),{{threshold:.2}});els.forEach(el=>io.observe(el));}}else els.forEach(el=>el.classList.add('x-shown'));
const L=document.documentElement.lang||'fr',fmt=v=>new Intl.NumberFormat(L,{{style:'currency',currency:'EUR',minimumFractionDigits:2}}).format(v);
fetch(document.documentElement.dataset.root+'api/cours').then(r=>r.ok?r.json():null).then(d=>{{if(!d||!d.eurGramme)return;
document.querySelectorAll('#xMet li').forEach(li=>{{const g=d.eurGramme[li.dataset.s];if(g>0)li.querySelector('.x-px').textContent=fmt(g*parseFloat(li.dataset.k));}});
const m=new Date(d.maj);document.getElementById('xMaj').textContent=isNaN(m)?tr('Valeur du métal au gramme, cours en direct.'):tr('Valeur du métal au gramme, cours en direct du %1 à %2.').replace('%1',m.toLocaleDateString(L)).replace('%2',m.toLocaleTimeString(L,{{hour:'2-digit',minute:'2-digit'}}));
document.getElementById('xMet').classList.add('x-live');}}).catch(()=>{{}});}}
</script>
<script src="assets/simu.js?v={ver("simu.js")}"></script>"""
    head = (f'<link rel="stylesheet" href="assets/home.css?v={ver("home.css")}">\n'
            '<script>document.documentElement.classList.add("js")</script>\n')
    return page("", "Tarifs et cours des métaux précieux | Gems of Rod",
                "Tarifs de taille de pierres précieuses et fines par poids, 19 tailles expliquées, sertissage, simulateur de prix et cours de l'or et de l'argent actualisé.",
                body, "tarifs.html", current="Tarifs", head_extra=head)

def shop():
    r = ""
    present = [(k, l) for k, l, _ in CATS if any(catkey(p)[0] == k for p in avail)]
    n = lambda k: sum(1 for p in avail if catkey(p)[0] == k)
    chips = f'<button class="chip" data-f="all" aria-pressed="true">Tout<small>{len(avail)}</small></button>' + "".join(
        f'<button class="chip" data-f="{k}" aria-pressed="false">{l}<small>{n(k)}</small></button>' for k, l in present)
    ncol = lambda c: sum(1 for p in avail if c in CARTES.get(p["slug"], {}).get("couleurs", []))
    cchips = f'<button class="chip cchip" data-c="all" aria-pressed="true">Toutes les couleurs</button>' + "".join(
        f'<button class="chip cchip" data-c="{k}" aria-pressed="false" title="{l}"><i style="background:{sw}"></i><span>{l}</span><small>{ncol(k)}</small></button>'
        for k, l, sw in COULEURS if ncol(k))
    cards = "".join(card(p, r, lazy=i > 7, prio=i < 2) for i, p in enumerate(sorted(avail, key=lambda p: p["name"].lower())))
    body = f"""
<section class="band" style="padding-top:clamp(28px,4vw,56px)">
 <div class="wrap">
  <h1>La boutique</h1><p class="lead" style="margin-top:12px">Pierres précieuses et fines naturelles taillées à la main, bijoux et matériel de gemmologie.</p>
  <div class="filters"><div class="chips" role="group" aria-label="Catégories">{chips}</div>
  <div class="chips colors" role="group" aria-label="Couleurs">{cchips}</div>
  <label class="sort" for="sort"><span id="shopCount"></span><select id="sort"><option value="nom">Nom A–Z</option><option value="prix-asc">Prix croissant</option><option value="prix-desc">Prix décroissant</option></select></label></div>
  <h2 class="vh">Nos pièces</h2><div class="grid" id="shopGrid">{cards}</div>
 </div>
</section>"""
    return page(r, "Boutique | Gems of Rod", "Pierres précieuses et fines naturelles taillées à la main en France, bijoux et matériel : toute la boutique Gems of Rod.",
                body, "boutique.html", current="Boutique")

def product(p):
    r = "../"
    key, label = catkey(p)
    imgs = p["images"]
    slides = "".join(f'<img src="{r}{e(i["file"])}" alt="{e(p["name"])}, photo {n + 1}" width="{i["w"]}" height="{i["h"]}"{" loading=lazy" if n else ""}>' for n, i in enumerate(imgs))
    many = len(imgs) > 1
    thumbs = "".join(f'<button aria-label="Photo {n + 1}"><img src="{r}{e(i["file"])}" alt="" loading="lazy"></button>' for n, i in enumerate(imgs)) if many else ""
    nav = f'<div class="galnav"><button class="icon-btn" id="prev" aria-label="Photo précédente">{ICON["prev"]}</button><button class="icon-btn" id="next" aria-label="Photo suivante">{ICON["next"]}</button></div>' if many else ""
    text = list(p["text"])
    quote_html = f"<blockquote>{e(text.pop(0))}</blockquote>" if text and text[0].startswith("«") else ""
    specs = "".join(f'<tr><th scope="row">{e(k)}</th><td>{e(v)}</td></tr>' for k, v in p["specs"])
    related = sorted((x for x in avail if x["category"] == p["category"] and x is not p), key=lambda x: abs(x["price"] - p["price"]))[:4]
    related = related or [x for x in avail if x is not p][:4]
    body = f"""
<section class="band" style="padding-top:clamp(20px,3vw,40px)">
 <div class="wrap">
  <nav class="crumbs" aria-label="Fil d'Ariane"><a href="{r}index.html">Accueil</a><span>/</span><a href="{r}boutique.html#{key}">{e(label)}</a><span>/</span><span>{e(p['name'])}</span></nav>
  <div class="prod">
   <div class="gal"><div class="galbox"><div class="slides" id="slides" tabindex="0" aria-label="Photos">{slides}</div>{nav}<button class="icon-btn zoom" id="zoomBtn" aria-label="Agrandir la photo" title="Agrandir la photo">{ICON["zoom"]}</button></div><div class="thumbs">{thumbs}</div></div>
   <div class="info">
    <span class="tag">{e(label)}</span>{(' ' + badge(p)) if badge(p) else ''}
    <h1>{e(p['name'])}</h1>
    <span class="price">{eur(p['price'])}</span>
    {'' if unique(p) else f'<p class="stock" data-qty="{p["slug"]}">{qty_txt(qty(p))}</p>'}
    <div class="buy"><button class="btn solid add" data-slug="{p['slug']}" data-label="Ajouter au panier">Ajouter au panier</button>
    <a class="btn" href="{contact(p['name'])}">Poser une question</a></div>
    <ul class="assur">{"".join(f"<li>{e(t)}</li>" for t in TERMS)}<li>Paiement par carte sécurisé via SumUp</li></ul>
    <div class="desc">{quote_html}{"".join(f"<p>{e(t)}</p>" for t in text)}</div>
    {f'<table class="specs"><caption>Fiche technique</caption><tbody>{specs}</tbody></table>' if specs else ''}
   </div>
  </div>
 </div>
</section>
<section class="band" style="padding-top:0">
 <div class="wrap"><div class="head"><h2>Vous aimerez aussi</h2><a class="btn" href="{r}boutique.html#{key}">{e(label)} <span class="arrow">→</span></a></div>
 <div class="grid">{"".join(card(x, r) for x in related)}</div></div>
</section>
<div class="buybar" id="buybar" aria-hidden="true"><img src="{r}{e(re.sub(r"[.]webp$", "-400.webp", img(p)) if srcset(r, img(p)) else img(p))}" alt="" loading="lazy"><div><b>{e(p['name'])}</b><span class="price">{eur(p['price'])}</span></div><button class="add ico" data-slug="{p['slug']}" aria-label="Ajouter au panier" title="Ajouter au panier" tabindex="-1">{ICON["bagplus"]}</button></div>"""
    ld = {"@context": "https://schema.org", "@type": "Product", "name": p["name"], "description": p["summary"],
          "image": [f"{SITE}/{i['file']}" for i in imgs], "sku": p.get("id"),
          "brand": {"@type": "Brand", "name": "Gems of Rod"},
          "offers": {"@type": "Offer", "price": f"{p['price']:.2f}", "priceCurrency": "EUR", "url": clean(f"produit/{p['slug']}.html"),
                     "availability": "https://schema.org/InStock" if p["available"] else "https://schema.org/SoldOut",
                     "itemCondition": "https://schema.org/NewCondition", "seller": {"@type": "Organization", "name": "Gems of Rod", "url": f"{SITE}/"},
                     **OFFER_TERMS}}
    crumbs = {"@context": "https://schema.org", "@type": "BreadcrumbList", "itemListElement": [
        {"@type": "ListItem", "position": 1, "name": "Accueil", "item": f"{SITE}/"},
        {"@type": "ListItem", "position": 2, "name": "Boutique", "item": clean("boutique.html")},
        {"@type": "ListItem", "position": 3, "name": p["name"], "item": clean(f"produit/{p['slug']}.html")}]}
    extra = f'<meta property="og:type" content="product"><meta property="product:price:amount" content="{p["price"]:.2f}"><meta property="product:price:currency" content="EUR">\n<script type="application/ld+json">{json.dumps(crumbs, ensure_ascii=False)}</script>\n<meta property="og:image" content="{SITE}/{e(img(p))}">\n<script type="application/ld+json">{json.dumps(ld, ensure_ascii=False)}</script>\n'
    return page(r, p["seo_title"], p["summary"], body, f"produit/{p['slug']}.html", head_extra=extra,
                search=f"Fiche produit de la boutique Gems of Rod : {p['name']}. Galerie de photos, prix, fiche technique et ajout au panier, sur fond bordeaux et or.")

# Livraison et retours déclarés à Google (fiches marchandes), d'après data/maison.json et les CGV.
_fr = MAISON.get("livraison", {}).get("FR", {})
_exp = [int(x) for x in re.findall(r"\d+", str(MAISON.get("expedition_sous_jours_ouvres", "")))] or [1, 2]
OFFER_TERMS = {
    "hasMerchantReturnPolicy": {"@type": "MerchantReturnPolicy", "applicableCountry": "FR",
                                "returnPolicyCategory": "https://schema.org/MerchantReturnFiniteReturnWindow", "merchantReturnDays": 14,
                                "returnMethod": "https://schema.org/ReturnByMail",
                                "returnFees": "https://schema.org/ReturnFeesCustomerResponsibility" if MAISON.get("retour_frais") == "client" else "https://schema.org/FreeReturn"}}
if _fr.get("prix") is not None:
    OFFER_TERMS["shippingDetails"] = {"@type": "OfferShippingDetails",
        "shippingRate": {"@type": "MonetaryAmount", "value": f"{_fr['prix']:.2f}", "currency": "EUR"},
        "shippingDestination": {"@type": "DefinedRegion", "addressCountry": "FR"},
        "deliveryTime": {"@type": "ShippingDeliveryTime",
                         "handlingTime": {"@type": "QuantitativeValue", "minValue": min(_exp), "maxValue": max(_exp), "unitCode": "DAY"},
                         "transitTime": {"@type": "QuantitativeValue", "minValue": 1, "maxValue": 3, "unitCode": "DAY"}}}

# ---------------------------------------------------------------------------
# Langues (11/12/2026) : le site est construit en français, puis chaque page est
# traduite par tools/i18n.py dans dist/<langue>/ (dictionnaires site/i18n/<langue>.json).
# langues publiées (sélecteur, hreflang, sitemap) : celles qui ont leur dictionnaire
LIVE = [L for L in i18n.CODES if L == "fr" or (i18n.I18N / f"{L}.json").exists()]
ALTS = [(L, i18n.HREFLANG[L]) for L in LIVE] + [("fr", "x-default")]
LEGAL = {"cgv.html", "mentions-legales.html", "confidentialite.html", "livraison-retours.html"}

def lang_url(lang, rel):
    rel = re.sub(r"\.html$", "", re.sub(r"(^|/)index\.html$", r"\1", rel))
    return f"{SITE}/" + ("" if lang == "fr" else lang + "/") + rel

def langsel(lang, rel):
    if rel == "404.html":
        rel = "index.html"
    path = lambda L: lang_url(L, rel)[len(SITE):]
    items = "".join(f'<li><a href="{path(L)}" hreflang="{i18n.HREFLANG[L]}" lang="{i18n.HREFLANG[L]}"{" aria-current=true" if L == lang else ""}>'
                    f'<img src="/img/flags/{L}.svg" alt="" width="24" height="16"><span>{i18n.NAME[L]}</span></a></li>' for L in LIVE)
    return (f'<div class="lang"><button class="icon-btn lang-btn" id="langBtn" type="button" aria-haspopup="true" aria-expanded="false" '
            f'aria-controls="langMenu" aria-label="Langue · Language : {i18n.NAME[lang]}" title="{i18n.NAME[lang]}">'
            f'<img src="/img/flags/{lang}.svg" alt="" width="24" height="16"></button><ul class="lang-menu" id="langMenu" hidden>{items}</ul></div>')

def localise():
    fr_pages = [f for f in sorted(DIST.rglob("*.html")) if f.relative_to(DIST).parts[0] not in (*i18n.CODES, "outils", "tableau")]
    js = i18n.js_keys()
    src = {f.relative_to(DIST).as_posix(): f.read_text() for f in fr_pages}
    seen, report = set(), {}
    for lang in LIVE:
        T = i18n.Tr(lang)
        if lang != "fr":
            names = {p["slug"]: T.get(p["name"], "noms") for p in avail}
            names = {k: v for k, v in names.items() if v}
            jsd = {k: re.match(r"^\s*", k).group(0) + v + re.search(r"\s*$", k).group(0)
                   for k, v in ((k, T.get(k, "scripts")) for k in js) if v}
            head = ("<script>window.GOR_T=" + json.dumps(jsd, ensure_ascii=False, separators=(",", ":")).replace("</", "<\\/")
                    + ";window.GOR_NAMES=" + json.dumps(names, ensure_ascii=False, separators=(",", ":")).replace("</", "<\\/") + "</script>")
        for rel, doc in src.items():
            if lang == "fr":
                T.page(doc, rel)  # relève les morceaux à traduire
            else:
                doc = i18n.relocate(T.page(doc, rel))
                doc = re.sub(r'<html lang="fr" data-root="(?!/)', f'<html lang="{i18n.HREFLANG[lang]}" data-root="../', doc)
                doc = doc.replace('<html lang="fr"', f'<html lang="{i18n.HREFLANG[lang]}"')
                doc = re.sub(r'(rel="canonical" href="|property="og:url" content=")' + re.escape(SITE) + "/", rf"\g<1>{SITE}/{lang}/", doc)
                doc = doc.replace('content="fr_FR"', f'content="{i18n.LOCALE[lang]}"')
                doc = re.sub(r'(<script type="application/ld\+json">.*?</script>)',
                             lambda m: re.sub(r'"' + re.escape(SITE) + r'/(?!img/|assets/)', f'"{SITE}/{lang}/', m.group(1))
                             .replace('"inLanguage": "fr-FR"', f'"inLanguage": "{i18n.HREFLANG[lang]}"'), doc, flags=re.S)
                doc = doc.replace("<!--I18NJS-->", head)
                if rel in LEGAL:
                    note = T.get("Traduction fournie à titre d'information : seule la version française de ce document fait foi.", rel) or ""
                    doc = doc.replace("<main>\n", f'<main>\n<p class="tr-note">{note}</p>\n', 1) if note else doc
            alts = "" if rel == "404.html" else "".join(f'<link rel="alternate" hreflang="{h}" href="{lang_url(L, rel)}">' for L, h in ALTS) + "\n"
            doc = doc.replace("<!--HREFLANG-->", alts).replace("<!--I18NJS-->", "").replace("<!--LANGSEL-->", langsel(lang, rel))
            out = DIST / rel if lang == "fr" else DIST / lang / rel
            out.parent.mkdir(parents=True, exist_ok=True)
            out.write_text(doc)
        if lang == "fr":
            seen = T.seen | set(js) | {"Traduction fournie à titre d'information : seule la version française de ce document fait foi."}
        else:
            report[lang] = len(T.missing)
    i18n.I18N.mkdir(exist_ok=True)
    (i18n.I18N / ".cles.json").write_text(json.dumps(sorted(seen), ensure_ascii=False, indent=0))
    if any(report.values()):
        print("Traductions manquantes (restées en français) : " + ", ".join(f"{k} {v}" for k, v in report.items())
              + " — voir python3 tools/i18n.py manquants <langue>")

def main():
    if DIST.exists():
        shutil.rmtree(DIST)
    shutil.copytree(ROOT / "public", DIST)
    (DIST / "assets").mkdir()
    for f in ("site.css", "site.js", "home.css", "refonte.css", "gem.js", "home.js", "simu.js", "fx.css", "fx.js", "compte.js"):
        shutil.copy(ROOT / "src" / f, DIST / "assets" / f)
    mini = {p["slug"]: {"name": p["name"], "price": p["price"], "img": img(p)} for p in avail}
    ship = {k: z.get("prix") for k, z in MAISON.get("livraison", {}).items()}
    (DIST / "assets" / "catalogue.js").write_text("window.GOR_CAT=" + json.dumps(mini, ensure_ascii=False, separators=(",", ":"))
                                                 + ";\nwindow.GOR_SHIP=" + json.dumps(ship) + ";\n")
    (DIST / "index.html").write_text(home())
    (DIST / "boutique.html").write_text(shop())
    (DIST / "histoire.html").write_text(histoire())
    (DIST / "tarifs.html").write_text(tarifs())
    upd = date.today().strftime("%d/%m/%Y")
    extra = [("commande.html", "Votre commande | Gems of Rod", "Finaliser votre commande Gems of Rod.", pages.commande(MAISON)),
             ("compte.html", "Mon compte | Gems of Rod", "Votre compte client Gems of Rod : commandes et adresse de livraison.", pages.compte(MAISON).replace("COMPTEVER", ver("compte.js"))),
             ("merci.html", "Merci | Gems of Rod", "Confirmation de commande Gems of Rod.", pages.merci()),
             ("mentions-legales.html", "Mentions légales | Gems of Rod", "Mentions légales de gemsofrod.com : éditeur, hébergement, médiation de la consommation et contact de Gems of Rod, lapidaire.", pages.mentions(MAISON, upd)),
             ("cgv.html", "Conditions générales de vente | Gems of Rod", "Conditions générales de vente de Gems of Rod : commande, paiement sécurisé par SumUp, livraison, droit de rétractation de 14 jours et médiation.", pages.cgv(MAISON, upd)),
             ("livraison-retours.html", "Livraison et retours | Gems of Rod", "Livraison Colissimo suivie et assurée, retours sous 14 jours.", pages.livraison(MAISON, upd)),
             ("confidentialite.html", "Confidentialité | Gems of Rod", "Confidentialité chez Gems of Rod : données collectées pour une commande ou la lettre d'information, prestataires, mesure d'audience sans cookie et vos droits.", pages.confidentialite(MAISON, upd))]
    for name, title, desc, body in extra:
        (DIST / name).write_text(page("", title, desc, body, name, head_extra='<meta name="robots" content="noindex">\n' if name == "compte.html" else ""))
    # Page introuvable : Cloudflare Pages la sert avec le code 404 (sinon toute adresse inconnue
    # renvoie l'accueil en 200, ce que Google prend pour des pages en double).
    (DIST / "404.html").write_text(page("/", "Page introuvable | Gems of Rod", "Cette page n'existe pas ou plus.",
        '<section class="band"><div class="wrap" style="text-align:center;padding:12vh 0">'
        '<h1>Page introuvable</h1><p class="lead" style="margin:18px auto 30px">Cette page n\'existe pas ou plus. Les pierres vendues quittent la boutique, mais la vitrine continue.</p>'
        '<a class="btn solid" href="/boutique">Voir la boutique</a> <a class="btn" href="/">Retour à l\'accueil</a></div></section>',
        "404.html", head_extra='<meta name="robots" content="noindex">\n'))
    (DIST / "produit").mkdir()
    for p in CAT:
        (DIST / "produit" / f"{p['slug']}.html").write_text(product(p))
    today = date.today().isoformat()
    urls = [(clean(x), []) for x in ("index.html", "boutique.html", "tarifs.html", "histoire.html", "livraison-retours.html")]
    urls += [(clean(f"produit/{p['slug']}.html"), [f"{SITE}/{i['file']}" for i in p.get("images", [])][:5]) for p in avail]
    urls = [(u, ims, rel) for (u, ims), rel in zip(urls, [*(x for x in ("index.html", "boutique.html", "tarifs.html", "histoire.html", "livraison-retours.html")), *(f"produit/{p['slug']}.html" for p in avail)])]
    (DIST / "sitemap.xml").write_text('<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9" '
                                      'xmlns:image="http://www.google.com/schemas/sitemap-image/1.1" xmlns:xhtml="http://www.w3.org/1999/xhtml">\n'
                                      + "".join(f"<url><loc>{lang_url(L, rel)}</loc><lastmod>{today}</lastmod>"
                                                + "".join(f'<xhtml:link rel="alternate" hreflang="{h}" href="{lang_url(K, rel)}"/>' for K, h in ALTS)
                                                + "".join(f"<image:image><image:loc>{html.escape(i)}</image:loc></image:image>" for i in ims)
                                                + "</url>\n" for u, ims, rel in urls for L in LIVE) + "</urlset>\n")
    # Flux produits pour Google Merchant Center (fiches gratuites de l'onglet Shopping) :
    # https://gemsofrod.com/google-produits.xml, refait à chaque mise en ligne, pièces disponibles seulement.
    x = html.escape
    items = []
    for p in avail:
        url = clean(f"produit/{p['slug']}.html")
        title = re.sub(r"\s*\|\s*Gems of Rod\s*$", "", p.get("seo_title") or p["name"])[:150]
        ims = [f"{SITE}/{i['file']}" for i in p["images"]]
        it = [f"<g:id>{x(p['slug'][:50])}</g:id>", f"<title>{x(title)}</title>", f"<description>{x(p['summary'])}</description>",
              f"<link>{url}</link>", f"<g:image_link>{x(ims[0])}</g:image_link>",
              *[f"<g:additional_image_link>{x(i)}</g:additional_image_link>" for i in ims[1:10]],
              "<g:availability>in_stock</g:availability>", f"<g:price>{p['price']:.2f} EUR</g:price>",
              "<g:brand>Gems of Rod</g:brand>", "<g:condition>new</g:condition>", "<g:identifier_exists>no</g:identifier_exists>",
              f"<g:product_type>{x(catkey(p)[1])}</g:product_type>"]
        if _fr.get("prix") is not None:
            it.append(f"<g:shipping><g:country>FR</g:country><g:service>Colissimo suivi et assuré</g:service><g:price>{_fr['prix']:.2f} EUR</g:price></g:shipping>")
        items.append("<item>" + "".join(it) + "</item>")
    (DIST / "google-produits.xml").write_text('<?xml version="1.0" encoding="UTF-8"?>\n<rss version="2.0" xmlns:g="http://base.google.com/ns/1.0"><channel>'
        f'<title>Gems of Rod</title><link>{SITE}/</link><description>Pierres précieuses et fines taillées à la main</description>\n'
        + "\n".join(items) + "\n</channel></rss>\n")
    (DIST / "robots.txt").write_text(f"User-agent: *\nAllow: /\nDisallow: /outils/\nDisallow: /tableau/\nDisallow: /cdn-cgi/\nSitemap: {SITE}/sitemap.xml\n")
    # Fond d'écran « tableau de bord » pour Lively Wallpaper (Windows) : servi tel quel (aperçu dans
    # un navigateur, /tableau/#demo) et en paquet à importer dans Lively. Données lues par
    # /api/tableau avec la clé privée DASH_KEY (jamais dans le dépôt). Hors index (robots + noindex).
    shutil.copytree(ROOT / "tableau", DIST / "tableau")
    with zipfile.ZipFile(DIST / "tableau" / "gems-of-rod-tableau.zip", "w", zipfile.ZIP_DEFLATED) as z:
        for f in sorted((ROOT / "tableau").rglob("*")):
            if f.is_file():
                z.write(f, f.relative_to(ROOT / "tableau").as_posix())
    # Emails de la lettre (site/emails/) : servis tels quels et sur une page « Copier le code »,
    # pour les coller dans Brevo depuis un téléphone. Hors index (robots + noindex).
    (DIST / "outils").mkdir()
    for f in sorted((ROOT / "emails").glob("*.html")):
        code = f.read_text()
        (DIST / "outils" / f.name).write_text(code)
        # Version « bloc HTML » de l'éditeur glisser-déposer de Brevo : styles + contenu du body.
        bloc = (re.search(r"<style>.*?</style>", code, re.S).group(0) + "\n"
                + re.search(r"<body[^>]*>(.*)</body>", code, re.S).group(1).strip())
        (DIST / "outils" / f"{f.stem}-code.html").write_text(
            '<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><meta name="robots" content="noindex">'
            '<meta name="viewport" content="width=device-width,initial-scale=1"><title>Code de l\'email</title>'
            '<style>body{margin:0;padding:18px;background:#1a050b;color:#f4e6df;font:16px Helvetica,Arial,sans-serif}'
            'button{width:100%;padding:18px;font-size:18px;background:#d9b673;color:#24080f;border:0;border-radius:6px;font-weight:600}'
            'textarea{width:100%;height:22vh;margin-top:14px;box-sizing:border-box;background:#24080f;color:#e8d3cc;border:1px solid #4a1c28;font:11px monospace}'
            'p{line-height:1.5}a{color:#e2c07e}</style></head><body>'
            f'<p>Code de l\'email <b>{f.stem}</b> : touchez le bouton puis collez-le dans Brevo. '
            f'<a href="{f.name}">Voir l\'email</a></p>'
            '<p><b>Éditeur glisser-déposer de Brevo</b> (bloc « HTML ») :</p>'
            '<button id="b2">Copier le code du bloc HTML</button><textarea id="t2" readonly>' + html.escape(bloc) + '</textarea>'
            '<p><b>Éditeur « Coder votre propre contenu »</b> (page entière) :</p>'
            '<button id="b">Copier le code complet</button><textarea id="t" readonly>' + html.escape(code) + '</textarea>'
            '<script>for(const[b,t]of[[b,t],[b2,t2]])b.onclick=async()=>{try{await navigator.clipboard.writeText(t.value)}catch(e){t.select();document.execCommand("copy")}'
            'b.textContent="Code copié ✓"}</script></body></html>')
    # Anciennes adresses de la boutique SumUp (gemsofrod.com/product/<slug>), connues de Google :
    # redirigées pour de bon vers la fiche du nouveau site, le reste vers la boutique.
    # Autres adresses de l'ancienne boutique (/article/…, /page/…, /produits…) relevées dans l'index de
    # Google le 14/12/2026 : sans elles, Search Console signale des pages « Introuvable (404) ».
    old_pages = {"l-atelier": "/histoire", "savoir-faire": "/histoire", "le-metier-de-lapidaire": "/histoire",
             "grilles-tarifaires": "/tarifs", "nos-certificats": "/tarifs", "mentions-legales": "/mentions-legales",
             "pierres-fines-naturelles": "/boutique", "pierres-brutes-lapidaire": "/boutique",
             "materiel-lapidaire-loupes": "/boutique", "les-collaboration": "/boutique"}
    rules = [f"/{d}/{p['slug']} /produit/{p['slug']} 301\n" for d in ("product", "article") for p in CAT]
    rules += [f"/article/{p['slug'].removesuffix('-synthetique')} /produit/{p['slug']} 301\n"
              for p in CAT if p["slug"].endswith("-synthetique")]
    rules += [f"/page/{k} {v} 301\n" for k, v in old_pages.items()]
    rules += ["/index.php / 301\n", "/index.php/* /:splat 301\n", "/product/* /boutique 301\n",
              "/article/* /boutique 301\n", "/page/* / 301\n", "/produits /boutique 301\n",
              "/categorie/* /boutique 301\n", "/cat%C3%A9gorie/* /boutique 301\n", "/catégorie/* /boutique 301\n",
              "/politique-cookies /confidentialite 301\n", "/essai / 302\n"]
    (DIST / "_redirects").write_text("".join(rules))
    # En-têtes Cloudflare : HTTPS imposé aux navigateurs (HSTS, sans les sous-domaines : la
    # messagerie LWS mail.gemsofrod.com reste à part), protections de base et cache long des
    # fichiers versionnés (?v=… change à chaque modification) ; photos gardées 7 jours.
    (DIST / "_headers").write_text(
        "/*\n  Strict-Transport-Security: max-age=31536000\n  X-Content-Type-Options: nosniff\n"
        "  X-Frame-Options: SAMEORIGIN\n  Referrer-Policy: strict-origin-when-cross-origin\n"
        "  Permissions-Policy: camera=(), microphone=(), geolocation=(), payment=()\n"
        # CSP : scripts, styles, images et polices du site seulement (plus la mesure d'audience
        # Cloudflare, sans cookie) ; aucune page ne peut être affichée dans le cadre d'un autre site.
        "  Content-Security-Policy: default-src 'self'; script-src 'self' 'unsafe-inline' https://static.cloudflareinsights.com; "
        "style-src 'self' 'unsafe-inline'; img-src 'self' data: blob:; font-src 'self'; "
        "connect-src 'self' https://gemsofrod.com https://cloudflareinsights.com; media-src 'self'; object-src 'none'; base-uri 'self'; "
        "form-action 'self'; frame-ancestors 'self'; upgrade-insecure-requests\n"
        "  Cross-Origin-Opener-Policy: same-origin\n"
        "/assets/*\n  Cache-Control: public, max-age=31536000, immutable\n"
        "/documents/*\n  X-Robots-Tag: noindex\n"
        "/fonts/*\n  Cache-Control: public, max-age=31536000, immutable\n"
        "/img/*\n  Cache-Control: public, max-age=604800, stale-while-revalidate=86400\n")
    localise()
    # Liens internes vers l'adresse finale (sans « .html ») : plus de redirection à chaque clic ni pour Google.
    for f in DIST.rglob("*.html"):
        if f.relative_to(DIST).parts[0] in ("outils", "tableau"):
            continue
        t = f.read_text()
        t = re.sub(r'href="((?:\.\./)*)index\.html', lambda m: f'href="{m.group(1) or "./"}', t)
        t = re.sub(r'href="((?:\.\./)*[a-z0-9/-]+)\.html', r'href="\1', t)
        f.write_text(t)
    print(f"site construit dans {DIST} : {len(CAT)} fiches produits")
    if pages.MISSING:
        print("À compléter dans data/maison.json avant la mise en ligne :")
        for m in dict.fromkeys(pages.MISSING):
            print("  -", m)

if __name__ == "__main__":
    main()
