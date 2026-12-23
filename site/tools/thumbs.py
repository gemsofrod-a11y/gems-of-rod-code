"""Versions réduites (400 px de large) des photos produits, pour les cartes et vignettes.

Le navigateur choisit lui-même la taille utile (attribut srcset écrit par build.py) :
sur téléphone, une carte de boutique charge la version 400 px au lieu de la photo
entière. À relancer après l'ajout de nouvelles photos :  python3 tools/thumbs.py
"""
from pathlib import Path
from PIL import Image

DIR = Path(__file__).resolve().parent.parent / "public" / "img" / "produits"
W = 400

def main():
    made = 0
    for f in sorted(DIR.glob("*.webp")):
        if f.stem.endswith(f"-{W}"):
            continue
        out = f.with_name(f"{f.stem}-{W}.webp")
        if out.exists() and out.stat().st_mtime >= f.stat().st_mtime:
            continue
        im = Image.open(f)
        if im.width <= W:
            continue
        im.resize((W, round(im.height * W / im.width)), Image.LANCZOS).save(out, "WEBP", quality=80, method=6)
        made += 1
    print(f"{made} vignettes créées dans {DIR}")

if __name__ == "__main__":
    main()
