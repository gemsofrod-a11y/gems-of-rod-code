#!/usr/bin/env python3
"""Range les images de tools/taille.cjs en deux paquets (une image sur 4 d'abord, puis le reste) : python3 tools/taille.py <dossier>
Paquet : taille de l'en-tête (uint32), en-tête JSON {i: rangs, z: tailles, n: [facettes posées, angle]}, images webp."""
import hashlib, io, json, struct, sys
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from PIL import Image
D = Path(sys.argv[1]); OUT = Path(__file__).resolve().parents[1] / "public" / "img" / "taille"; OUT.mkdir(exist_ok=True)
def one(i):
    b = io.BytesIO(); Image.open(D / f"{i:03d}.webp").convert("RGB").save(b, "WEBP", quality=74, method=6); return b.getvalue()
with ThreadPoolExecutor(3) as ex: im = list(ex.map(one, range(300)))
info = [json.loads((D / f"{i:03d}.json").read_text()) for i in range(300)]; h = hashlib.sha1()
first = [i for i in range(300) if i % 4 == 0 or i in (239, 299)]
for name, ix in (("a", first), ("b", [i for i in range(300) if i not in first])):
    j = json.dumps({"i": ix, "z": [len(im[i]) for i in ix], "n": [[info[i][0], info[i][1] and round(info[i][1], 1)] for i in ix]}, separators=(",", ":")).encode()
    b = struct.pack("<I", len(j)) + j + b"".join(im[i] for i in ix); (OUT / f"{name}.bin").write_bytes(b); h.update(b); print(name, len(ix), len(b) // 1024, "Ko")
print("version à reporter dans home.js (LITE) :", h.hexdigest()[:8])
