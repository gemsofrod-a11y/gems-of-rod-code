#!/usr/bin/env python3
"""Reprend le catalogue de la boutique SumUp (gemsofrod.com) pour le nouveau site.

Lit les pages publiques de la boutique (aucune clé, aucune donnée client),
puis écrit site/data/catalogue.json et les photos en WebP dans
site/public/img/produits/. Relancer après un changement dans SumUp :
    python3 site/tools/import_sumup.py
"""
import html, io, json, re, sys, unicodedata, urllib.error, urllib.request
from pathlib import Path
from PIL import Image

SHOP = "https://gemsofrod.com"
ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data" / "catalogue.json"
IMG = ROOT / "public" / "img" / "produits"
UA = {"User-Agent": "Mozilla/5.0 (site Gems of Rod, reprise catalogue)"}

def get(url):
    with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=40) as r:
        return r.read()

def text(fragment):
    t = re.sub(r"<br\s*/?>", "\n", fragment)
    t = re.sub(r"<[^>]+>", "", t)
    return html.unescape(t).replace("\xa0", " ").strip()

def slugify(s):
    s = unicodedata.normalize("NFKD", s).encode("ascii", "ignore").decode()
    return re.sub(r"[^a-z0-9]+", "-", s.lower()).strip("-")

def product_urls():
    urls, page = [], 1
    while True:
        try:
            h = get(f"{SHOP}/produits?page={page}").decode()
        except urllib.error.HTTPError as e:
            if e.code == 404:
                return urls
            raise
        found = re.findall(r'href="(https://gemsofrod\.com/product/[^"?#]+)"', h)
        new = [u for u in dict.fromkeys(found) if u not in urls]
        if not new:
            return urls
        urls += new
        page += 1

def parse(url):
    h = get(url).decode()
    prod = None
    for block in re.findall(r'<script[^>]*application/ld\+json[^>]*>(.*?)</script>', h, re.S):
        data = json.loads(block)
        for node in data.get("@graph", [data]):
            if node.get("@type") == "Product":
                prod = node
    if not prod:
        raise ValueError(f"pas de fiche produit dans {url}")
    m = re.search(r'data-selector="os-theme-product-description"[^>]*>(.*?)</div>', h, re.S)
    paras = [text(p) for p in re.findall(r"<p>(.*?)</p>", m.group(1), re.S)] if m else []
    specs, intro = [], []
    for p in paras:
        kv = re.match(r"^([^:\n]{2,40}?)\s*:\s*(.+)$", p, re.S)
        if not p or p.lower().startswith("fiche technique"):
            continue
        if kv and len(kv.group(2)) < 120:
            specs.append([kv.group(1).strip(" •\t"), kv.group(2).strip().rstrip(".")])
        else:
            intro.append(p)
    title = re.search(r"<title>(.*?)</title>", h, re.S)
    meta = re.search(r'<meta name="description" content="([^"]*)"', h)
    slug = url.rstrip("/").rsplit("/", 1)[-1]
    offer = prod.get("offers", {})
    imgs = prod.get("image") or []
    if isinstance(imgs, str):
        imgs = [imgs]
    return {
        "slug": slug,
        "id": prod.get("productID"),
        "name": html.unescape(prod["name"]).strip(),
        "category": prod.get("category") or "Autres",
        "price": float(offer.get("price", 0)),
        "available": offer.get("availability", "").endswith("InStock"),
        "seo_title": html.unescape(title.group(1)).strip() if title else prod["name"],
        "summary": html.unescape(meta.group(1)) if meta else prod.get("description", ""),
        "text": intro,
        "specs": specs,
        "source": url,
        "images_src": list(dict.fromkeys(i.split("/image.png")[0] for i in imgs)),
    }

def save_images(p):
    IMG.mkdir(parents=True, exist_ok=True)
    out = []
    for n, src in enumerate(p["images_src"], 1):
        name = f"{p['slug']}-{n}.webp"
        dest = IMG / name
        if not dest.exists():
            im = Image.open(io.BytesIO(get(src))).convert("RGB")
            im.save(dest, "WEBP", quality=86, method=6)
        w, h = Image.open(dest).size
        out.append({"file": f"img/produits/{name}", "w": w, "h": h})
    return out

def main():
    urls = product_urls()
    print(f"{len(urls)} articles trouvés")
    items = []
    for u in urls:
        p = parse(u)
        p["images"] = save_images(p)
        items.append(p)
        print(" ", p["name"], p["price"], len(p["images"]), "photos")
    keep = {Path(i["file"]).name for p in items for i in p["images"]}
    for f in IMG.glob("*.webp"):
        if f.name not in keep:
            f.unlink()
    DATA.parent.mkdir(parents=True, exist_ok=True)
    DATA.write_text(json.dumps({"source": SHOP, "products": items}, ensure_ascii=False, indent=1))
    print("catalogue écrit :", DATA)

if __name__ == "__main__":
    sys.exit(main())
