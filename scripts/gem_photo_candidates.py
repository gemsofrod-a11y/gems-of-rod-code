#!/usr/bin/env python3
"""Rapporte plusieurs photos libres par pierre, pour choisir à l'œil.

`fetch_gem_images.py` prend la première photo qui passe ses filtres ; pour les
pierres rares c'est trop souvent la mauvaise. Ce script-ci ne choisit rien : il
enregistre jusqu'à PER_GEM vignettes par pierre et leur fiche (titre, licence,
auteur, légende). On les regarde, puis on note les titres retenus dans
`gem_photo_picks.json`, que `fetch_gem_images.py` télécharge tels quels.

Lancement : workflow « Fetch gem images », case « candidates » cochée.
"""

import json
import os
import sys
import time
from pathlib import Path

import fetch_gem_images as fetch

OUT = Path(os.environ.get("CANDIDATES_DIR", "candidates"))
PER_GEM = 14
THUMB_WIDTH = 330  # largeur de vignette standard de Wikimedia, toujours servie
MAX_RUN_SECONDS = 40 * 60
DRAWING_WORDS = ("structure", "-3d-", "diagram", "map of", "spectrum", "unit cell")


def search(query: str, limit: int) -> list:
    params = {
        "action": "query",
        "generator": "search",
        "gsrsearch": query,
        "gsrnamespace": 6,
        "gsrlimit": limit,
        "prop": "imageinfo",
        "iiprop": "url|extmetadata|size",
        "iiextmetadatafilter": "LicenseShortName|ImageDescription|Artist",
        "iiurlwidth": THUMB_WIDTH,
    }
    pages: dict = {}
    more: dict = {}
    for _ in range(4):  # les fiches arrivent parfois en plusieurs réponses
        data = fetch.api_get({**params, **more})
        for key, page in data.get("query", {}).get("pages", {}).items():
            pages.setdefault(key, {}).update(page)
        more = {k: v for k, v in data.get("continue", {}).items() if k == "iistart" or k == "continue" or k.startswith("ii")}
        if "gsroffset" in data.get("continue", {}) or not data.get("continue"):
            break
    return sorted(pages.values(), key=lambda p: p.get("index", 0))


def usable(page: dict, keywords: list):
    title = page.get("title", "")
    info = (page.get("imageinfo") or [None])[0]
    if not info or not title.lower().endswith(fetch.ALLOWED_IMAGE_EXTENSIONS):
        return None
    meta = info.get("extmetadata", {})
    licence = meta.get("LicenseShortName", {}).get("value", "")
    description = fetch.strip_html(meta.get("ImageDescription", {}).get("value", ""))
    text = f"{title} {description}".lower()
    if not fetch.license_is_free(licence) or info.get("width", 0) < 500:
        return None
    if not any(k in text for k in keywords) or any(w in title.lower() for w in DRAWING_WORDS):
        return None
    return {
        "title": title,
        "license": licence,
        "artist": fetch.strip_html(meta.get("Artist", {}).get("value", ""))[:80],
        "description": " ".join(description.split())[:300],
        "width": info.get("width"),
        "height": info.get("height"),
        "thumb": info.get("thumburl"),
    }


def main() -> None:
    wanted = {g.strip() for g in os.environ.get("GEM_IDS", "").split(",") if g.strip()}
    gems = [g for g in fetch.GEMS if g[0] in wanted]
    OUT.mkdir(parents=True, exist_ok=True)
    started = time.monotonic()
    found: dict = {}
    for gem_id, terms, keywords, _ in gems:
        if time.monotonic() - started > MAX_RUN_SECONDS:
            print(f"Temps imparti écoulé, reprendre à {gem_id}.")
            break
        kept: dict = {}
        # d'abord les pierres taillées, plus rares, puis tout le reste
        queries = [f"{terms[0]} (faceted OR cut OR cabochon OR gemstone OR polished)", *terms]
        for n, query in enumerate(queries):
            try:
                pages = search(query, 30)
            except Exception as exc:  # noqa: BLE001
                print(f"  [!] {gem_id} « {query} » : {exc}", file=sys.stderr)
                continue
            print(f"  « {query} » : {len(pages)} page(s), {sum(1 for p in pages if p.get('imageinfo'))} avec fiche, {sum(1 for p in pages if usable(p, keywords))} utilisable(s)")
            room = PER_GEM // 2 if n == 0 else PER_GEM
            for page in pages:
                if len(kept) >= room:
                    break
                item = usable(page, keywords)
                if item:
                    kept.setdefault(item["title"], item)
        items = []
        for item in kept.values():
            name = f"{gem_id}_{len(items):02d}.jpg"
            try:
                fetch.download_image(item.pop("thumb"), OUT / name)
            except Exception as exc:  # noqa: BLE001
                print(f"  [!] vignette {item['title']} : {exc}", file=sys.stderr)
                continue
            items.append({"file": name, **item})
        found[gem_id] = items
        (OUT / "candidates.json").write_text(json.dumps(found, ensure_ascii=False, indent=1), encoding="utf-8")
        print(f"{gem_id} : {len(items)} candidate(s)")


if __name__ == "__main__":
    main()
