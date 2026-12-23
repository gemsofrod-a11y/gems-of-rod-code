#!/usr/bin/env python3
"""Traduction du site gemsofrod.com en 9 langues (demande de Sébastien du 11/12/2026).

Le site est d'abord construit en français (build.py), puis chaque page est traduite
morceau par morceau à partir des dictionnaires site/i18n/<langue>.json :
{"texte français": "traduction"}. Un morceau = le contenu d'un titre, d'un paragraphe,
d'une cellule, d'un bouton… (balises de mise en forme comprises), ou un attribut
(alt, aria-label, title, placeholder, description…).

Un morceau sans traduction reste en français et est signalé : après un ajout au site
(nouvelle pierre, nouveau texte), lancer

    python3 site/tools/i18n.py manquants en      # liste ce qui manque en anglais

et compléter site/i18n/en.json (même chose pour chaque langue).
"""
import html, json, re, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
I18N = ROOT / "i18n"

# code, nom dans sa langue, og:locale, hreflang
LANGS = [("fr", "Français", "fr_FR", "fr"), ("en", "English", "en_GB", "en"), ("es", "Español", "es_ES", "es"),
         ("it", "Italiano", "it_IT", "it"), ("de", "Deutsch", "de_DE", "de"), ("pt", "Português", "pt_PT", "pt"),
         ("ru", "Русский", "ru_RU", "ru"), ("nl", "Nederlands", "nl_NL", "nl"), ("zh", "中文", "zh_CN", "zh-Hans")]
CODES = [l[0] for l in LANGS]
NAME = {l[0]: l[1] for l in LANGS}
LOCALE = {l[0]: l[2] for l in LANGS}
HREFLANG = {l[0]: l[3] for l in LANGS}

INLINE = {"a", "b", "strong", "em", "i", "br", "small", "sup", "sub", "abbr", "span", "time", "q", "u", "s", "mark", "wbr", "code"}
ATTRS = {"alt", "title", "aria-label", "placeholder", "data-label", "data-name", "data-meta", "data-price", "label"}
META = {"description", "og:title", "og:description"}
TOKEN = re.compile(r"(<!--.*?-->|<script\b.*?</script>|<style\b.*?</style>|<svg\b.*?</svg>|<textarea\b.*?</textarea>|<[^>]+>)", re.S | re.I)
TAGNAME = re.compile(r"<\s*(/?)\s*([a-zA-Z][\w-]*)")
ATTR = re.compile(r'([\w:-]+)="([^"]*)"')
PRICE = re.compile(r"^(-?\d{1,3}(?:[   ]\d{3})*),(\d{2}) ?\s?€$")

def norm(s):
    return re.sub(r"\s+", " ", html.unescape(s)).strip()

def load(lang):
    f = I18N / f"{lang}.json"
    d = json.loads(f.read_text()) if f.exists() else {}
    pats = [(re.compile("^" + k[3:] + "$"), v) for k, v in d.items() if k.startswith("re:")]
    return {norm(k): v for k, v in d.items() if not k.startswith("re:")}, pats

def price(lang, s):
    m = PRICE.match(s)
    if not m:
        return None
    ent, dec = re.sub(r"\D", "", m.group(1)), m.group(2)
    if lang in ("en", "zh"):
        return f"€{int(ent):,}.{dec}"
    if lang == "nl":
        return f"€ {int(ent):,}".replace(",", ".") + f",{dec}"
    if lang in ("de", "es", "it", "pt"):
        return f"{int(ent):,}".replace(",", ".") + f",{dec} €"
    return f"{int(ent):,}".replace(",", " ") + f",{dec} €"  # ru

UNIT = {"carat": {"en": "carat", "es": "quilate", "it": "carato", "de": "Karat", "pt": "quilate", "ru": "карат", "nl": "karaat", "zh": "克拉"},
        "carats": {"en": "carats", "es": "quilates", "it": "carati", "de": "Karat", "pt": "quilates", "ru": "карата", "nl": "karaat", "zh": "克拉"}}
NUMERIC = re.compile(r"^(?:[\d\s\u00a0\u202f,.×x·/%‰+–-]|ct\b|mm\b|cm\b|g\b|Mohs\b|carats?\b|<small>|</small>)+$")

def numeric(lang, s):
    """Poids, mesures, duretés : seule la virgule décimale change (anglais, chinois)."""
    if not NUMERIC.match(s) or not re.search(r"\d", s):
        return None
    out = re.sub(r"(?<=\d),(?=\d)", ".", s) if lang in ("en", "zh") else s
    return re.sub(r"\bcarats?\b", lambda m: UNIT[m.group(0)][lang], out)

PHOTO = {"en": "photo", "es": "foto", "it": "foto", "de": "Foto", "pt": "foto", "ru": "фото", "nl": "foto", "zh": "照片"}
def _base(t, m, where, fmt):
    b = t.get(m.group(1), where)
    return None if b is None else fmt(b)
COMPOSE = [
    (r"^(.+), photo (\d+)$", lambda t, m, w: _base(t, m, w, lambda b: f"{b}, {PHOTO[t.lang]} {m.group(2)}")),
    (r'^(.+?) ?<span class="arrow">→</span>$', lambda t, m, w: _base(t, m, w, lambda b: f'{b} <span class="arrow">→</span>')),
    (r"^(.+?)<small>(\d+)</small>$", lambda t, m, w: _base(t, m, w, lambda b: f"{b}<small>{m.group(2)}</small>")),
    (r'^<em class="x-px">(.+)</em>/g$', lambda t, m, w: f'<em class="x-px">{price(t.lang, m.group(1)) or m.group(1)}</em>/g'),
    (r"^© \d{4} Gems of Rod, gemsofrod\.com$", lambda t, m, w: m.group(0)),
    (r"^(En stock :) (\d+)$", lambda t, m, w: _base(t, m, w, lambda b: f"{b} {m.group(2)}")),
    (r"^(Dernière mise à jour :) (.+)$", lambda t, m, w: _base(t, m, w, lambda b: f"{b} {m.group(2)}")),
]

class Tr:
    """Traducteur d'une langue ; garde la trace des morceaux sans traduction."""
    def __init__(self, lang):
        self.lang = lang
        self.d, self.pats = load(lang) if lang != "fr" else ({}, [])
        self.missing, self.seen = {}, set()

    def get(self, s, where=""):
        k = norm(s)
        if not re.search(r"[^\W\d_]", k):  # que des chiffres ou des signes
            return price(self.lang, k) if self.lang != "fr" else None
        self.seen.add(k)
        if self.lang == "fr":
            return None
        if k in self.d:
            return self.d[k]
        p = price(self.lang, k) or numeric(self.lang, k)
        if p:
            return p
        c = self.compose(k, where)
        if c is not False:
            return c
        for rx, rep in self.pats:
            if rx.match(k):
                return rx.sub(rep, k)
        self.missing.setdefault(k, where)
        return None

    def compose(self, k, where):
        """Morceaux faits d'un morceau connu + un ajout régulier (photo n, compteur, flèche…).
        False : pas une forme composée ; None : composée mais la base manque."""
        for rx, fn in COMPOSE:
            m = re.match(rx, k, re.S)
            if m:
                return fn(self, m, where)
        return False

    # -- texte des pages --------------------------------------------------
    def segments(self, toks, where):
        """Traduit une suite de jetons (texte + balises de mise en forme) délimitée par des blocs."""
        out, run = [], []
        def flush():
            if run:
                out.append(self.run(run, where))
                run.clear()
        for t in toks:
            if t.startswith("<"):
                m = TAGNAME.match(t)
                name = m.group(2).lower() if m else ""
                if m and name in INLINE:
                    run.append(t)
                    continue
                flush()
                out.append(t)
            else:
                run.append(t)
        flush()
        return "".join(out)

    @staticmethod
    def _tag(t):
        """('open'|'close'|None, nom) d'un jeton ; None pour le texte et les balises vides."""
        if not t.startswith("<"):
            return None, ""
        m = TAGNAME.match(t)
        if not m or m.group(2).lower() in ("br", "wbr") or t.endswith("/>"):
            return None, ""
        return ("close" if m.group(1) else "open"), m.group(2).lower()

    def run(self, run, where):
        # balises sans partenaire dans la suite (ouvertes avant un bloc, fermées après) : laissées autour
        stack, lone = [], set()
        for i, t in enumerate(run):
            k, _ = self._tag(t)
            if k == "open":
                stack.append(i)
            elif k == "close":
                if stack:
                    stack.pop()
                else:
                    lone.add(i)
        lone |= set(stack)
        blank = lambda i: not run[i].startswith("<") and not run[i].strip()
        a, b = 0, len(run)
        while a < b and (a in lone or blank(a)):
            a += 1
        while b > a and ((b - 1) in lone or blank(b - 1)):
            b -= 1
        return "".join(run[:a]) + self.core(run[a:b], where) + "".join(run[b:])

    def core(self, run, where):
        s = "".join(run)
        if not s.strip():
            return s
        depth, top_text = 0, False
        for t in run:
            k, _ = self._tag(t)
            if k:
                depth += 1 if k == "open" else -1
            elif not t.startswith("<") and depth == 0 and t.strip():
                top_text = True
        if top_text:  # du texte au premier niveau : le morceau entier est une phrase
            lead = re.match(r"^\s*", s).group(0)
            trail = re.search(r"\s*$", s).group(0)
            tr = self.get(s, where)
            return s if tr is None else lead + tr + trail
        out, i = [], 0  # sinon : chaque élément de premier niveau séparément
        while i < len(run):
            k, _ = self._tag(run[i])
            if k == "open":
                depth, j = 1, i + 1
                while j < len(run) and depth:
                    kk, _ = self._tag(run[j])
                    depth += 1 if kk == "open" else -1 if kk == "close" else 0
                    j += 1
                out.append(run[i] + self.run(run[i + 1:j - 1], where) + run[j - 1])
                i = j
            else:
                out.append(run[i])
                i += 1
        return "".join(out)

    def attrs(self, tag, where):
        m = TAGNAME.match(tag)
        if not m or m.group(1):
            return tag
        name = m.group(2).lower()
        if name == "meta":
            key = re.search(r'(?:name|property)="([^"]+)"', tag)
            if not key or key.group(1) not in META:
                return tag
            return re.sub(r'content="([^"]*)"', lambda c: f'content="{self.esc(c.group(1), where)}"', tag)
        def sub(a):
            if a.group(1) not in ATTRS or not a.group(2).strip():
                return a.group(0)
            return f'{a.group(1)}="{self.esc(a.group(2), where)}"'
        return ATTR.sub(sub, tag)

    def esc(self, v, where):
        tr = self.get(v, where)
        return v if tr is None else html.escape(tr, quote=True)

    def json_strings(self, obj, where):
        if isinstance(obj, str):  # codes internes (clés du simulateur, langue) : jamais traduits
            code = re.match(r"^[a-z][a-z_]*$|^[a-z]{2}-[A-Z]{2}$", obj)
            tr = self.get(obj, where) if len(obj) > 1 and not obj.startswith("http") and not code else None
            return obj if tr is None else re.sub(r"<[^>]+>", "", tr)
        if isinstance(obj, list):
            return [self.json_strings(x, where) for x in obj]
        if isinstance(obj, dict):
            return {k: (v if k in ("@type", "@context", "@id", "url", "item", "sku", "priceCurrency", "unitCode", "addressCountry",
                                   "returnPolicyCategory", "returnMethod", "returnFees", "availability", "itemCondition", "image", "logo")
                        else self.json_strings(v, where)) for k, v in obj.items()}
        return obj

    def page(self, doc, where):
        toks = [t for t in TOKEN.split(doc) if t != ""]
        # 1. scripts JSON (données structurées, simulateur) : chaînes traduites
        for i, t in enumerate(toks):
            m = re.match(r'(<script type="application/(?:ld\+)?json"[^>]*>)(.*)(</script>)$', t, re.S)
            if m:
                data = self.json_strings(json.loads(m.group(2)), where)
                toks[i] = m.group(1) + json.dumps(data, ensure_ascii=False).replace("</", "<\\/") + m.group(3)
        # 2. texte, hors <head>
        b = next((i for i, t in enumerate(toks) if t.lower().startswith("<body")), 0)
        for i in range(1, b):
            if toks[i - 1].lower().startswith("<title"):
                toks[i] = self.esc(toks[i], where)
        doc = "".join(toks[:b]) + self.segments(toks[b:], where)
        # 3. attributs (tout le document, <head> compris pour les descriptions)
        return "".join(self.attrs(t, where) if t.startswith("<") and not t.startswith(("<!", "<script", "<style", "<svg")) else t
                       for t in TOKEN.split(doc))

def js_keys():
    """Chaînes passées à tr('…') dans les scripts du site et les scripts intégrés de build.py."""
    keys = set()
    for f in list((ROOT / "src").glob("*.js")) + [ROOT / "tools" / "build.py"]:
        for m in re.finditer(r"""\btr\(\s*(['"])((?:\\.|(?!\1).)*)\1\s*\)""", f.read_text()):
            keys.add(m.group(2).replace("\\'", "'").replace('\\"', '"').replace("\\n", "\n"))
    return sorted(keys)

def is_asset(u):
    p = re.split(r"[?#]", u)[0]
    if not p or p.endswith((".html", "/")) or p in (".", "./"):
        return False
    return bool(re.search(r"\.(webp|png|jpe?g|svg|gif|ico|css|js|woff2?|ttf|xml|json|txt|pdf|mp4)$", p)) or p.startswith(("api/", "img/", "assets/", "fonts/"))

def relocate(doc):
    """Page déplacée d'un dossier plus bas (/en/…) : les fichiers du site (images, styles,
    scripts) restent à la racine, les liens vers les pages restent dans la langue."""
    def fix(m):
        attr, u = m.group(1), m.group(2)
        if re.match(r"^(?:[a-z]+:|/|#|\{)", u) or not is_asset(u):
            return m.group(0)
        return f'{attr}="../{u}"'
    def fix_set(m):
        parts = [x.strip() for x in m.group(1).split(",")]
        return 'srcset="' + ", ".join(fix(re.match(r"()(\S+)", x)).replace('="', "", 1).rstrip('"') + x[len(x.split()[0]):]
                                      if not re.match(r"^(?:[a-z]+:|/)", x) and is_asset(x.split()[0]) else x for x in parts) + '"'
    doc = re.sub(r'\bsrcset="([^"]*)"', fix_set, doc)
    return re.sub(r'\b(href|src|data-src)="([^"]*)"', fix, doc)

if __name__ == "__main__":
    if len(sys.argv) >= 3 and sys.argv[1] == "manquants":
        cles = json.loads((I18N / ".cles.json").read_text())
        for lang in sys.argv[2:]:
            t = Tr(lang)
            miss = [k for k in cles if t.get(k) is None and t.compose(norm(k), "") is False and re.search(r"[^\W\d_]", norm(k))]
            miss = sorted(set(miss) | set(t.missing))
            print(json.dumps({k: "" for k in miss}, ensure_ascii=False, indent=1))
            print(f"{lang} : {len(miss)} morceaux à traduire", file=sys.stderr)
    else:
        print(__doc__)
