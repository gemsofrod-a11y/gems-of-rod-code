#!/usr/bin/env python3
"""
Montage du tutoriel filmé : tronçons screenrecord + journal des gestes (timeline.json) + voix.
  python3 compose.py <dossier> <sortie.mp4> [--from S --to S]   (extrait, pour vérifier)

Sur l'image de l'app : doigt visible en permanence (il glisse jusqu'au bouton avant chaque
toucher), onde à chaque clic, encadré doré + nom du bouton visé, zoom sur les petits boutons,
traînée sur les glissés (curseurs, rotation 3D), encadrés d'annotation. Au-dessus : le chapitre ;
en dessous : le sous-titre de la phrase dite. Montage resserré : voix et gestes à
vitesse normale (× PACE), attentes de l'émulateur ramenées à moins d'une seconde.
"""
import json, math, os, subprocess, sys, wave
import numpy as np
from PIL import Image, ImageDraw, ImageFont

FPS = 25
FW, FH = 720, 1600                 # image de l'app dans la vidéo
K = FW / 1080                      # coordonnées de l'écran (1080 × 2400) → image
TOP, BOT = 104, 236                # bandeaux titre et sous-titres
CW, CH = FW, TOP + FH + BOT
GOLD = (212, 175, 106); GOLD2 = (236, 205, 140); INK = (16, 17, 20); RED = (232, 86, 70); WHITE = (250, 248, 244)

FONT_DIRS = ["/usr/share/fonts/truetype/dejavu/"]
def font(size, bold=False):
    for d in FONT_DIRS:
        p = os.path.join(d, "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf")
        if os.path.exists(p): return ImageFont.truetype(p, size)
    return ImageFont.load_default()

F_SUB, F_TITLE, F_SMALL, F_LABEL, F_BADGE = font(27), font(27, True), font(19), font(22, True), font(21, True)


def ease(u):
    u = max(0.0, min(1.0, u)); return u * u * (3 - 2 * u)


# ---------------- temps : montage resserré ----------------
PACE = 1.12        # voix et gestes un peu plus vifs que le tournage
GAP = 0.8          # un temps mort (écran immobile) ne dure jamais plus que ça à l'écran

def motion(folder, segments, fps=5, thr=0.8):
    """Moments où l'image de l'app change (résultat d'un geste, 3D qui se redessine, panneau qui
    s'ouvre) : gardés à vitesse normale, plus 1,5 s pour bien voir le résultat. Barre d'état exclue."""
    w, h = 72, 150; out = []
    for sgm in segments:
        p = os.path.join(folder, sgm["file"])
        if not os.path.exists(p): continue
        r = subprocess.run(["ffmpeg", "-loglevel", "error", "-i", p, "-vf",
                            f"fps={fps},crop=iw:ih*0.9:0:ih*0.05,scale={w}:{h},format=gray", "-f", "rawvideo", "-"],
                           capture_output=True).stdout
        fr = np.frombuffer(r, np.uint8)[: len(r) // (w * h) * w * h].reshape(-1, h, w).astype(np.int16)
        for i in range(1, len(fr)):
            if np.abs(fr[i] - fr[i - 1]).mean() > thr:
                t = sgm["t0"] + i / fps; out.append((t - 0.5, t + 1.5))
    return out


class TimeMap:
    """Ne garde à vitesse normale (× PACE) que ce qui se voit ou s'entend : phrases dites, gestes
    (visée, toucher, glissé, saisie), encadrés, titres. Entre deux, l'attente de l'émulateur passe
    en accéléré et ne dure jamais plus de GAP secondes : on voit le résultat sans attendre."""
    def __init__(self, tl, motion=()):
        end = tl["end"]; keep = list(motion)       # tout ce qui bouge à l'écran reste à vitesse normale
        for x in tl["says"]: keep.append((x["t"] - 0.15, x["t"] + x["dur"] + 0.25))
        for e in tl["events"]:
            t, ty = e["t"], e["type"]
            if ty == "aim": keep.append((t, t + 0.85))
            elif ty == "tap": keep.append((t - 0.1, t + 0.9))
            elif ty == "swipe" and e.get("kind") == "scroll": keep.append((t, t + min(e["dur"], 0.5)))   # défilement : bref
            elif ty == "swipe": keep.append((t - 0.3, t + e["dur"] + 0.5))
            elif ty == "type": keep.append((t, t + 1.8))
            elif ty in ("key",): keep.append((t, t + 0.8))
            elif ty == "callout": keep.append((t, t + min(e.get("dur", 2.0), 3.0)))
            elif ty == "chapter": keep.append((t, t + 1.6))
        keep = sorted((max(0.0, x), min(end, y)) for x, y in keep if y > x)
        merged = []
        for x, y in keep:
            if merged and x <= merged[-1][1] + 0.35: merged[-1][1] = max(merged[-1][1], y)
            else: merged.append([x, y])
        self.pieces = []; t = 0.0
        for x, y in merged:
            if x > t:
                g = x - t
                self.pieces.append((t, x, max(PACE, g / GAP)))
            self.pieces.append((max(t, x), y, PACE)); t = max(t, y)
        if end > t: self.pieces.append((t, end, max(PACE, (end - t) / 1.5)))
        self.out_starts = []; o = 0.0
        for a, b, sp in self.pieces: self.out_starts.append(o); o += (b - a) / sp
        self.total = o

    def src(self, o):
        for (a, b, sp), os_ in zip(self.pieces, self.out_starts):
            if o < os_ + (b - a) / sp: return a + (o - os_) * sp, sp
        a, b, sp = self.pieces[-1]; return b, 1.0

    def out(self, s):
        for (a, b, sp), os_ in zip(self.pieces, self.out_starts):
            if s < b: return os_ + max(0.0, s - a) / sp
        return self.total


# ---------------- images : lecture des tronçons ----------------
def system_dialog(a):
    """Fenêtre claire « … ne répond pas » d'Android au milieu de l'écran sombre de l'app (émulateur sans carte
    graphique) : ces images sont remplacées par la dernière image propre."""
    h, w = a.shape[:2]
    mid = a[int(h * .48):int(h * .60):4, int(w * .12):int(w * .88):4].min(axis=2)
    side = a[int(h * .30):int(h * .70):4, : max(2, int(w * .04))].mean()
    return (mid > 215).mean() > 0.72 and side < 70


class Frames:
    def __init__(self, folder, segments):
        self.folder = folder
        self.segs = sorted([s for s in segments if os.path.exists(os.path.join(folder, s["file"]))], key=lambda s: s["t0"])
        self.k = -1; self.proc = None; self.i = 0; self.cur = None; self.last = np.zeros((FH, FW, 3), np.uint8) + 18
        self.done = False

    def _open(self, k):
        if self.proc: self.proc.kill()
        self.k = k; self.i = -1; self.done = False
        self.proc = subprocess.Popen(["ffmpeg", "-loglevel", "error", "-i", os.path.join(self.folder, self.segs[k]["file"]),
                                      "-vf", f"setpts=PTS-STARTPTS,fps={FPS},scale={FW}:{FH}", "-f", "rawvideo", "-pix_fmt", "rgb24", "-"],
                                     stdout=subprocess.PIPE, stderr=subprocess.DEVNULL)

    def _read(self):
        b = self.proc.stdout.read(FW * FH * 3)
        if len(b) < FW * FH * 3: self.done = True; return False
        self.cur = np.frombuffer(b, np.uint8).reshape(FH, FW, 3); self.i += 1
        if not system_dialog(self.cur): self.last = self.cur
        return True

    def get(self, t):
        if not self.segs: return self.last
        # tronçon couvrant t : le dernier qui a commencé avant t
        k = max([j for j, s in enumerate(self.segs) if s["t0"] <= t] or [0])
        if k != self.k: self._open(k)
        want = int((t - self.segs[k]["t0"]) * FPS)
        while not self.done and self.i < want:
            if not self._read(): break
        return self.last


# ---------------- gestes ----------------
class Gestures:
    def __init__(self, events):
        self.ev = events
        self.keys = []          # (t, x, y) dans l'image
        self.press = []         # (a, b)
        self.taps = []          # (t, x, y)
        self.boxes = []         # (a, b, box, label, kind)
        self.zooms = []         # (a, b, cx, cy)
        self.trails = []        # (a, b, x1, y1, x2, y2)
        self.badges = []        # (a, b, text)
        self.chapters = []      # (t, title)
        pos = (FW * 0.55, FH * 0.55)
        self.keys.append((0.0, *pos))
        for i, e in enumerate(events):
            t = e["t"]
            if e["type"] == "chapter": self.chapters.append((t, e["title"]))
            elif e["type"] == "aim":
                x, y = e["x"] * K, e["y"] * K
                self.keys.append((t, *pos)); self.keys.append((t + 0.75, x, y)); pos = (x, y)
                nxt = next((f["t"] for f in events[i + 1:] if f["type"] in ("tap", "swipe")), t + 1.0)
                if e.get("box"): self.boxes.append((t, nxt + 1.1, [v * K for v in e["box"]], e.get("label"), "aim"))
                if e.get("zoom"): self.zooms.append((t - 0.1, nxt + 1.3, x, y))
            elif e["type"] == "tap":
                x, y = e["x"] * K, e["y"] * K
                self.keys.append((t, x, y)); pos = (x, y)
                self.press.append((t, t + 0.25)); self.taps.append((t, x, y))
            elif e["type"] == "swipe":
                x1, y1, x2, y2 = e["x1"] * K, e["y1"] * K, e["x2"] * K, e["y2"] * K
                if e.get("kind") == "scroll":
                    self.keys.append((t - 0.5, *pos)); self.keys.append((t, x1, y1))
                self.keys.append((t, x1, y1)); self.keys.append((t + e["dur"], x2, y2)); pos = (x2, y2)
                self.press.append((t, t + e["dur"])); self.trails.append((t, t + e["dur"] + 0.6, x1, y1, x2, y2))
                if e.get("kind") == "orbit": self.badges.append((t, t + e["dur"] + 0.3, "↻ Rotation 3D : glisser le doigt"))
                if e.get("kind") == "scroll": self.badges.append((t, t + e["dur"] + 0.3, "↕ Défilement des réglages"))
            elif e["type"] == "type": self.badges.append((t, t + 3.0, f"⌨ Saisie : « {e['text']} »"))
            elif e["type"] == "key": self.badges.append((t, t + 2.0, "◁ Touche Retour"))
            elif e["type"] == "callout":
                if e.get("box"): self.boxes.append((t, t + e["dur"], [v * K for v in e["box"]], e.get("text"), "callout"))
        self.keys.sort(key=lambda k: k[0])
        acts = [e["t"] for e in events if e["type"] in ("aim", "tap", "swipe")]
        self.shown = (min(acts), max(acts) + 2.5) if acts else (0, 0)      # pas de doigt posé au hasard avant le premier geste ni devant le rendu final

    def cursor(self, t):
        ks = self.keys
        if t <= ks[0][0]: return ks[0][1:]
        for a, b in zip(ks, ks[1:]):
            if a[0] <= t < b[0]:
                u = ease((t - a[0]) / max(1e-3, b[0] - a[0]))
                return a[1] + (b[1] - a[1]) * u, a[2] + (b[2] - a[2]) * u
        return ks[-1][1:]

    def pressed(self, t): return any(a <= t <= b for a, b in self.press)

    def zoom(self, t):
        best = (1.0, FW / 2, FH / 2)
        for a, b, x, y in self.zooms:
            if a <= t <= b:
                z = 1 + 0.85 * min(ease((t - a) / 0.55), ease((b - t) / 0.55))
                if z > best[0]: best = (z, x, y)
        return best

    def chapter(self, t):
        c = [x for x in self.chapters if x[0] <= t + 0.01]
        return c[-1] if c else (0, "")


def rounded(d, box, r, outline, width):
    d.rounded_rectangle(box, r, outline=outline, width=width)


_FINGER = {}
def finger(pressed):
    """Index vu de dessus, bout du doigt sur le point touché (23/12/2026, demande de Sébastien : « avec le doigt »)."""
    if pressed not in _FINGER:
        q = 4; w, h = 58 * q, 190 * q; im = Image.new("RGBA", (w, h), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
        d.rounded_rectangle((3 * q, 0, w - 3 * q, h + 60 * q), 26 * q, fill=(150, 98, 74, 255))               # contour
        d.rounded_rectangle((5 * q, 2 * q, w - 5 * q, h + 60 * q), 24 * q, fill=(233, 184, 154, 255))
        d.rounded_rectangle((10 * q, 5 * q, 26 * q, h + 60 * q), 8 * q, fill=(243, 203, 177, 255))            # reflet
        d.rounded_rectangle((15 * q, 9 * q, w - 15 * q, 43 * q), 13 * q, fill=(250, 226, 214, 255), outline=(205, 150, 126, 255), width=q)   # ongle
        for y in (88, 94): d.arc((14 * q, (y - 7) * q, w - 14 * q, (y + 7) * q), 20, 160, fill=(198, 143, 115, 255), width=q)                # pli
        fade = Image.linear_gradient("L").resize((w, h)).point(lambda v: 255 if v < 150 else max(0, 255 - int((v - 150) * 2.45)))            # s'efface vers la main
        im.putalpha(Image.composite(im.getchannel("A"), Image.new("L", (w, h), 0), fade))
        k = 0.92 if pressed else 1.0
        im = im.resize((int(58 * k), int(190 * k)), Image.LANCZOS)
        # rotation autour du bout du doigt : le doigt vient d'en bas à droite
        box = Image.new("RGBA", (420, 420), (0, 0, 0, 0)); box.paste(im, (210 - im.width // 2, 210 - 6), im)
        _FINGER[pressed] = box.rotate(28, Image.BICUBIC)
    return _FINGER[pressed]


def draw_cursor(o, x, y, pressed):
    d = ImageDraw.Draw(o)
    if pressed: d.ellipse((x - 32, y - 32, x + 32, y + 32), fill=(212, 175, 106, 120), outline=GOLD2, width=4)
    lay = Image.new("RGBA", o.size, (0, 0, 0, 0)); lay.paste(finger(pressed), (int(x) - 210, int(y) - 210)); o.alpha_composite(lay)


def pill(d, x, y, text, fnt, fg=INK, bg=GOLD, anchor="mm"):
    l, t_, r, b = d.textbbox((x, y), text, font=fnt, anchor=anchor)
    d.rounded_rectangle((l - 12, t_ - 7, r + 12, b + 7), 14, fill=bg)
    d.text((x, y), text, font=fnt, fill=fg, anchor=anchor)
    return (l - 12, t_ - 7, r + 12, b + 7)


def overlay(img, g, t):
    o = Image.new("RGBA", img.size, (0, 0, 0, 0)); d = ImageDraw.Draw(o)
    # traînées des glissés
    for a, b, x1, y1, x2, y2 in g.trails:
        if a <= t <= b:
            u = min(1.0, (t - a) / max(0.01, b - 0.6 - a)); xe, ye = x1 + (x2 - x1) * ease(u), y1 + (y2 - y1) * ease(u)
            d.line((x1, y1, xe, ye), fill=(236, 205, 140, 170), width=7)
            d.ellipse((x1 - 9, y1 - 9, x1 + 9, y1 + 9), outline=GOLD2, width=3)
    # encadrés (bouton visé, annotation)
    for a, b, box, label, kind in g.boxes:
        if a <= t <= b:
            al = min(ease((t - a) / 0.3), ease((b - t) / 0.3))
            col = GOLD2 if kind == "aim" else RED
            pulse = 4 + 2 * math.sin(t * 7)
            x1, y1, x2, y2 = box
            rounded(d, (x1 - 6 - pulse, y1 - 6 - pulse, x2 + 6 + pulse, y2 + 6 + pulse), 14, col + (int(235 * al),), 4)
            if label:
                ly = y1 - 32 if y1 > 60 else y2 + 32
                lx = min(max((x1 + x2) / 2, 120), FW - 120)
                pb = pill(d, lx, ly, label, F_LABEL, fg=INK if kind == "aim" else WHITE, bg=(col + (int(240 * al),)))
                # petite flèche de l'étiquette vers l'encadré
                ax = lx; tip = (ax, y1 - 8) if ly < y1 else (ax, y2 + 8)
                base = pb[3] if ly < y1 else pb[1]
                d.polygon([(ax - 9, base), (ax + 9, base), tip], fill=col + (int(240 * al),))
    # ondes des clics
    for tt, x, y in g.taps:
        if tt <= t <= tt + 0.75:
            u = (t - tt) / 0.75
            for k in (0, 0.25):
                v = u - k
                if 0 <= v <= 1:
                    r = 14 + 46 * v; d.ellipse((x - r, y - r, x + r, y + r), outline=(236, 205, 140, int(255 * (1 - v))), width=5)
    # badges (rotation, défilement, saisie)
    for a, b, text in g.badges:
        if a <= t <= b: pill(d, FW / 2, 905, text, F_BADGE, fg=WHITE, bg=(20, 22, 26, 215))
    x, y = g.cursor(t)
    if g.shown[0] <= t <= g.shown[1]: draw_cursor(o, x, y, g.pressed(t))
    img = Image.alpha_composite(img.convert("RGBA"), o).convert("RGB")
    z, cx, cy = g.zoom(t)
    if z > 1.01:
        w, h = FW / z, FH / z
        x0 = min(max(cx - w / 2, 0), FW - w); y0 = min(max(cy - h / 2, 0), FH - h)
        img = img.resize((FW, FH), Image.BILINEAR, box=(x0, y0, x0 + w, y0 + h))
        dz = ImageDraw.Draw(img); pill(dz, FW - 90, 40, f"Zoom ×{z:.1f}", F_BADGE, fg=INK, bg=GOLD)
    return img


def wrap(text, fnt, width, d):
    words, lines, cur = text.split(), [], ""
    for w in words:
        test = (cur + " " + w).strip()
        if d.textlength(test, font=fnt) <= width: cur = test
        else: lines.append(cur); cur = w
    if cur: lines.append(cur)
    return lines


class Bands:
    def __init__(self, part):
        self.part = part; self.cache = {}

    def top(self, chapter, ff, flash):
        key = ("t", chapter, ff, round(flash, 1))
        if key not in self.cache:
            im = Image.new("RGB", (CW, TOP), (13, 14, 17)); d = ImageDraw.Draw(im)
            d.text((22, 16), "GEMS OF ROD · STUDIO CAO · TUTORIEL", font=F_SMALL, fill=GOLD)
            d.text((22, 46), chapter, font=F_TITLE, fill=GOLD2 if flash > 0 else WHITE)
            if flash > 0: d.rectangle((0, TOP - 5, int(CW * flash), TOP), fill=GOLD)
            self.cache[key] = im
        return self.cache[key]

    def bottom(self, text):
        key = ("b", text)
        if key not in self.cache:
            im = Image.new("RGB", (CW, BOT), (13, 14, 17)); d = ImageDraw.Draw(im)
            if text:
                lines = wrap(text, F_SUB, CW - 56, d)[:6]
                f = F_SUB if len(lines) <= 5 else font(23)
                lines = wrap(text, f, CW - 56, d)[:7]
                lh = f.size + 8; y = (BOT - lh * len(lines)) / 2
                for ln in lines: d.text((CW / 2, y + lh / 2), ln, font=f, fill=WHITE, anchor="mm"); y += lh
            self.cache[key] = im
            if len(self.cache) > 400: self.cache.clear()
        return self.cache[key]


def build_audio(folder, says, tm, total, path):
    rate = 22050
    buf = np.zeros(int((total + 2) * rate), np.float32)
    for s in says:
        p = os.path.join(folder, "voice", s["id"] + ".wav")
        if not os.path.exists(p): continue
        q = path + ".tmp.wav"           # voix accélérée au même rythme que l'image (sans changer sa hauteur)
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", p, "-filter:a", f"atempo={PACE}", q], check=True)
        with wave.open(q) as w:
            rate = w.getframerate(); x = np.frombuffer(w.readframes(w.getnframes()), np.int16).astype(np.float32) / 32768
        os.remove(q)
        i = int(tm.out(s["t"]) * rate)
        if i + len(x) > len(buf): buf = np.concatenate([buf, np.zeros(i + len(x) - len(buf), np.float32)])
        buf[i:i + len(x)] += x
    buf = np.clip(buf * 0.95, -1, 1)
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(rate); w.writeframes((buf * 32767).astype(np.int16).tobytes())


def main(folder, out, t_from=None, t_to=None):
    tl = json.load(open(os.path.join(folder, "timeline.json")))
    tm = TimeMap(tl, motion(folder, tl["segments"]))
    g = Gestures(tl["events"]); fr = Frames(folder, tl["segments"]); bands = Bands(tl.get("part"))
    says = tl["says"]
    o0 = 0.0 if t_from is None else tm.out(t_from); o1 = tm.total if t_to is None else tm.out(t_to)
    n0, n1 = int(o0 * FPS), int(o1 * FPS)
    silent = out + ".video.mp4"
    enc = subprocess.Popen(["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{CW}x{CH}", "-r", str(FPS), "-i", "-",
                            "-c:v", "libx264", "-preset", "veryfast", "-crf", "25", "-pix_fmt", "yuv420p", "-movflags", "+faststart", silent], stdin=subprocess.PIPE)
    canvas = Image.new("RGB", (CW, CH), (13, 14, 17))
    for n in range(n0, n1):
        o = n / FPS; t, sp = tm.src(o)
        img = Image.fromarray(fr.get(t))
        img = overlay(img, g, t)
        ct, title = g.chapter(t)
        flash = max(0.0, 1 - (t - ct) / 2.5) if ct else 0.0
        say = next((s["text"] for s in says if s["t"] <= t <= s["t"] + s["dur"] + 0.3), "")
        canvas.paste(bands.top(title, 0, flash), (0, 0))
        canvas.paste(img, (0, TOP))
        canvas.paste(bands.bottom(say), (0, TOP + FH))
        enc.stdin.write(canvas.tobytes())
        if n % (FPS * 30) == 0: print(f"  {o / 60:5.1f} / {o1 / 60:.1f} min", flush=True)
    enc.stdin.close(); enc.wait()
    audio = out + ".wav"
    build_audio(folder, says, tm, tm.total, audio)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", silent, "-ss", f"{o0:.3f}", "-t", f"{o1 - o0:.3f}", "-i", audio,
                    "-map", "0:v", "-map", "1:a", "-c:v", "copy", "-c:a", "aac", "-b:a", "96k", out], check=True)
    os.remove(silent); os.remove(audio)
    print(f"{out} : {(o1 - o0) / 60:.1f} min (tournage {tl['end'] / 60:.1f} min, temps morts resserrés)")


if __name__ == "__main__":
    a = sys.argv[1:]
    tf = float(a[a.index("--from") + 1]) if "--from" in a else None
    tt = float(a[a.index("--to") + 1]) if "--to" in a else None
    main(a[0], a[1], tf, tt)
