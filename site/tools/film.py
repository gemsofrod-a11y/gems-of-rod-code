#!/usr/bin/env python3
"""Monte le film de l'accueil à partir des images calculées (téléphone : 24 i/s, 768 images ; ordinateur : 48 i/s, 1535 images, un grand écran montre chaque pas).
    python3 tools/film.py <dossier ordinateur 1920x1080> <dossier téléphone 760x1440>
Cinq plans découpés dans un seul mouvement : la dernière image d'un plan est la première du suivant, donc aucune
couture. Réglé pour être léger et décodé vite (608 px, une image complète sur 4, fastdecode) : il suit le doigt même en 4G. Écrit public/film/f1-5(.mp4|-m.mp4|.webp|-m.webp) et src/film-data.js (vitesse visuelle constante)."""
import hashlib, json, subprocess, sys
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import numpy as np
from PIL import Image
ROOT = Path(__file__).resolve().parents[1]; OUT = ROOT / "public" / "film"; OUT.mkdir(exist_ok=True)
CUT = [0, 192, 336, 480, 624, 767]; D = {"": Path(sys.argv[1]), "-m": Path(sys.argv[2])}
small = lambda d, i: np.asarray(Image.open(d / f"{i:04d}.jpg").convert("L").resize((240, 135))).astype(np.float32)

def job(a):
    s, k = a; d, fps = D[s], 24 if s else 48; n0, n1 = (c * fps // 24 for c in CUT[k:k + 2]); name = f"f{k + 1}{s}"
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-framerate", str(fps), "-start_number", str(n0), "-i", str(d / "%04d.jpg"), "-frames:v", str(n1 - n0 + 1), "-an",
                    "-vf", "scale=%s:flags=lanczos,hqdn3d=1.5:1.5:4:4,format=yuv420p" % ("608:1152" if s else "1440:810"), "-c:v", "libx264", "-preset", "slower", "-tune", "fastdecode", "-crf", "33" if k == 0 else "31", "-threads", "2",
                    "-x264-params", "keyint=4:min-keyint=1:scenecut=0:bframes=0:ref=1", "-movflags", "+faststart", str(OUT / f"{name}.mp4")], check=True)
    im = Image.open(d / f"{n0:04d}.jpg"); im = im.resize((608, 1152) if s else (1440, 810), Image.LANCZOS); im.save(OUT / f"{name}.webp", quality=74, method=6)
    g = [small(d, i) for i in range(n0, n1 + 1)]; m = np.array([np.abs(b - a).mean() for a, b in zip(g, g[1:])])
    q = np.convolve(np.pad(m, 6, mode="edge"), np.ones(13) / 13, mode="valid"); q = np.maximum(q, .2 * np.median(q))
    c = np.concatenate([[0], np.cumsum(q)]); return c / c[-1], float(m.sum())

with ThreadPoolExecutor(2) as ex: R = list(ex.map(job, [(s, k) for s in D for k in range(5)]))
x = np.linspace(0, 1, 101); remap, motion = [], []
for k in range(5):
    a, b = R[k], R[k + 5]; fa, fb = (np.linspace(0, 1, len(c[0])) for c in (a, b))
    remap.append([0, 1] if k == 0 else [round(float((np.interp(t, a[0], fa) + np.interp(t, b[0], fb)) / 2), 4) for t in x]); motion.append(round((a[1] + b[1]) / 2, 1))
codec = set()
for k in range(1, 6):   # ordinateur : les mêmes images, prêtes pour le décodeur du navigateur (nombre, tailles, images)
    f = OUT / f"f{k}.mp4"; run = lambda *o: subprocess.run(["ffmpeg", "-v", "error", "-i", str(f), "-c", "copy", "-bsf:v", "h264_mp4toannexb", *o, "-"], check=True, capture_output=True).stdout
    data = run("-f", "h264"); sizes = [int(l.split(",")[4]) for l in run("-f", "framecrc").decode().splitlines() if l and l[0] != "#"]; assert sum(sizes) == len(data)
    i = data.index(b"\x00\x00\x01\x67") + 4; codec.add("avc1." + data[i:i + 3].hex()); (OUT / f"f{k}.bin").write_bytes(np.array([len(sizes), *sizes], "<u4").tobytes() + data)
assert len(codec) == 1
v = hashlib.sha1(b"".join(p.read_bytes() for p in sorted(OUT.glob("*.mp4")))).hexdigest()[:8]
(ROOT / "src" / "film-data.js").write_text("/* écrit par tools/film.py */\nwindow.GOR_FILM=" + json.dumps({"v": v, "codec": codec.pop(), "motion": motion, "remap": remap}, separators=(",", ":")) + ";\n")
print(motion, v, {p.name: p.stat().st_size // 1024 for p in sorted(OUT.iterdir())})
