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
CUT_WORDS = ("cut", "facet", "gem", "cabochon", "polish", "jewel", "carv")
# Catégorie Wikimedia quand elle ne porte pas le nom du premier terme de recherche
CATEGORIES = {
    "agate-mousse": ["Moss agate", "Dendritic agate"],
    "calcedoine-chromifere": ["Chrome chalcedony", "Mtorolite"],
    "septaria": ["Septarian concretions"],
    "nacre": ["Nacre"],
    "tektite": ["Tektites", "Indochinites"],
    "oeil-de-chat": ["Chrysoberyl cat's eye", "Chrysoberyl"],
    "grenat-mali": ["Grossular", "Mali garnet"],
    "grenat-melanite": ["Melanite"],
    "triphane": ["Triphane", "Spodumene"],
    "bresilianite": ["Brazilianite"],
    "anatase": ["Anatase"],
    "musgravite": ["Musgravite", "Magnesiotaaffeite-6N'3S"],
    "herderite": ["Herderite", "Hydroxylherderite"],
    "liddicoatite": ["Liddicoatite", "Fluor-liddicoatite"],
    "shungite": ["Shungite"],
    "diamant": ["Rough diamonds", "Diamond crystals", "Uncut diamonds"],
    "opale-commune": ["Common opal", "Opal"],
    "topaze-blanche": ["Colourless topaz", "Topaz"],
    "phenakite": ["Phenakite"],
}
DRAWING_WORDS = ("structure", "-3d-", "diagram", "map of", "spectrum", "unit cell")


def read_pages(listing: dict) -> list:
    """Fichiers d'une recherche ou d'une catégorie, avec leurs fiches."""
    params = {
        "action": "query",
        **listing,
        "prop": "imageinfo",
        "iiprop": "url|extmetadata|size",
        "iiextmetadatafilter": "LicenseShortName|ImageDescription|Artist",
        "iiurlwidth": THUMB_WIDTH,
    }
    pages = fetch.api_get(params).get("query", {}).get("pages", {}).values()
    return sorted(pages, key=lambda p: p.get("index", 0))


def search(query: str) -> list:
    return read_pages({"generator": "search", "gsrsearch": query, "gsrnamespace": 6, "gsrlimit": 30})


def category(name: str) -> list:
    """Photos d'une catégorie, celles de ses sous-catégories de pierres taillées d'abord.

    Les catégories ne passent pas par le moteur de recherche de Wikimedia,
    souvent saturé (« cirrussearch-too-busy-error »)."""
    listing = {"action": "query", "list": "categorymembers", "cmtitle": f"Category:{name}", "cmtype": "subcat", "cmlimit": 50}
    subs = [m["title"] for m in fetch.api_get(listing).get("query", {}).get("categorymembers", [])]
    cut = [t for t in subs if any(w in t.lower() for w in CUT_WORDS)]
    others = [t for t in subs if t not in cut]
    # une grande catégorie est rendue par ordre alphabétique : on lit d'abord les
    # fichiers qui portent son nom (« Natrolite… » après des dizaines de « Blueschist… »)
    pages = read_pages({
        "generator": "categorymembers", "gcmtitle": f"Category:{name}", "gcmtype": "file", "gcmlimit": 50,
        "gcmsort": "sortkey", "gcmstartsortkeyprefix": name.split()[0],
    })
    for title in [*cut[:3], f"Category:{name}", *others[:3]]:
        pages += read_pages({"generator": "categorymembers", "gcmtitle": title, "gcmtype": "file", "gcmlimit": 50})
    return pages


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

        def keep(pages: list, words: list) -> None:
            items = [x for x in (usable(p, words) for p in pages) if x]
            # les pierres taillées, plus rares, passent devant
            items.sort(key=lambda x: not any(w in f"{x['title']} {x['description']}".lower() for w in CUT_WORDS[:4]))
            # et celles dont le titre commence par la pierre, avant les associations de minéraux
            items.sort(key=lambda x: not x["title"][5:].lower().startswith(tuple(keywords)))
            print(f"  {len(pages)} page(s), {len(items)} utilisable(s)")
            for item in items:
                if len(kept) < PER_GEM:
                    kept.setdefault(item["title"], item)

        for name in CATEGORIES.get(gem_id, [terms[0]]):
            try:
                # une catégorie large (spodumène, grossulaire) garde le filtre des mots
                keep(category(name), keywords if gem_id in ("grenat-mali", "oeil-de-chat") else [""])
            except Exception as exc:  # noqa: BLE001
                print(f"  [!] {gem_id} catégorie {name} : {exc}", file=sys.stderr)
        for query in terms:
            if len(kept) >= PER_GEM // 2:
                break
            try:
                keep(search(query), keywords)
            except Exception as exc:  # noqa: BLE001
                print(f"  [!] {gem_id} « {query} » : {exc}", file=sys.stderr)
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
