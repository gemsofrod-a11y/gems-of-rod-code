#!/usr/bin/env python3
"""
Tutoriel filmé de Studio CAO : pilote l'app réelle dans l'émulateur par de vrais touchers (adb),
filme l'écran (screenrecord, par tronçons) et note chaque geste dans un journal horodaté
(timeline.json) que compose.py transforme en vidéo : curseur, clics, encadrés, zooms,
sous-titres et voix.

  python3 driver.py collect <partie> <dossier>   # liste des phrases à dire (sans émulateur)
  python3 driver.py run <partie> <dossier>       # tournage dans l'émulateur

Les phrases sont lues par compose.py (voix synthétisée hors ligne par tts.py) : pendant le
tournage, le pilote attend la fin de chaque phrase avant de passer à la suivante, pour que
gestes et paroles restent en phase.
"""
import json, os, re, subprocess, sys, threading, time
import xml.etree.ElementTree as ET

W, H = 1080, 2400                      # écran du Pixel 6 de l'émulateur
EDGE = 110                              # marge des glissés : le bord de l'écran déclenche le geste « Retour »
PANEL = (1500, 2170)                   # zone des réglages (défilante) en bas de l'éditeur
VIEW = (410, 1470)                     # vue 3D
PKG = "fr.gemsofrod.cad"


def sh(*args, check=False, timeout=60):
    try:
        return subprocess.run(["adb", *args], capture_output=True, text=True, timeout=timeout).stdout
    except subprocess.TimeoutExpired:
        return ""


# boutons qui ne bougent jamais dans l'atelier (barre d'outils à gauche, vues à droite), mesurés sur
# une capture de l'app : repli quand l'écran est illisible et que le bouton n'a pas encore été lu
FIXED = {"Choisir": (108, 510), "Déplacer": (108, 648), "Échelle": (108, 792), "Épaisseur": (108, 936),
         "Courber": (108, 1080), "Dessiner": (108, 1224), "Mesurer": (108, 1368),
         "ISO": (948, 456), "FACE": (960, 570), "PROFIL": (972, 684), "DESSUS": (978, 799)}

class Fixed:
    def __init__(self, x, y): self.text = self.desc = ""; self.b = (x - 40, y - 40, x + 40, y + 40)
    cx = property(lambda self: (self.b[0] + self.b[2]) // 2); cy = property(lambda self: (self.b[1] + self.b[3]) // 2)
    area = property(lambda self: 6400)


class Node:
    def __init__(self, e):
        self.text = (e.get("text") or "").strip()
        self.desc = (e.get("content-desc") or "").strip()
        self.cls = e.get("class") or ""
        self.pkg = e.get("package") or ""
        self.checkable = e.get("checkable") == "true"
        self.checked = e.get("checked") == "true"
        self.clickable = e.get("clickable") == "true"
        x1, y1, x2, y2 = map(int, re.findall(r"-?\d+", e.get("bounds") or "[0,0][0,0]"))
        self.b = (x1, y1, x2, y2)

    @property
    def cx(self): return (self.b[0] + self.b[2]) // 2

    @property
    def cy(self): return (self.b[1] + self.b[3]) // 2

    @property
    def area(self): return max(0, self.b[2] - self.b[0]) * max(0, self.b[3] - self.b[1])

    def __repr__(self): return f"<{self.text or self.desc} {self.b}>"


class Driver:
    """Une instance par partie. En mode collect, rien ne touche l'émulateur : on relève les phrases."""

    def __init__(self, mode, out):
        self.mode, self.out = mode, out
        os.makedirs(out, exist_ok=True)
        self.t0 = time.time()
        self.events, self.says, self.idle, self.segments, self.log = [], [], [], [], []
        self.voice = {}
        if mode == "run":
            p = os.path.join(out, "voice.json")
            self.voice = json.load(open(p)) if os.path.exists(p) else {}
        self.say_end = 0.0
        self.rec = None
        self.missing = 0; self.dump_fail = 0; self.dump_cache = []; self.known = {}

    # ---------------- temps et journal ----------------
    def now(self): return time.time() - self.t0

    def ev(self, _type, **kw):
        kw.update(type=_type, t=round(self.now(), 3)); self.events.append(kw); return kw

    def note(self, msg):
        line = f"[{self.now():7.1f}] {msg}"; print(line, flush=True); self.log.append(line)

    # ---------------- enregistrement de l'écran ----------------
    def _start_segment(self, sized=True):
        k = len(self.segments)
        name = f"seg{k:02d}.mp4"
        size = ["--size", "720x1600"] if sized and not getattr(self, "nosize", False) else []
        p = subprocess.Popen(["adb", "shell", "screenrecord", "--verbose", "--time-limit", "175", *size,
                              "--bit-rate", "5000000", f"/sdcard/{name}"], stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        seg = {"file": name, "launch": self.now(), "t0": None}
        def watch():
            for line in p.stdout:
                if seg["t0"] is None and ("Content area" in line or "Configuring recorder" in line or "Main display" in line):
                    seg["t0_line"] = line.strip()
                    if "Content area" in line or "Configuring" in line: seg["t0"] = round(self.now() + 0.15, 3)
        threading.Thread(target=watch, daemon=True).start()
        self.rec = p; self.segments.append(seg)
        time.sleep(1.2)
        if p.poll() is not None and size:           # taille refusée par l'encodeur : pleine taille
            self.note("screenrecord refuse 720x1600, enregistrement en pleine taille"); self.segments.pop(); self.nosize = True
            return self._start_segment(sized=False)
        if seg["t0"] is None: seg["t0"] = round(seg["launch"] + 0.6, 3)

    def _stop_segment(self):
        if not self.rec: return
        sh("shell", "pkill", "-INT", "screenrecord")
        try: self.rec.wait(timeout=10)
        except subprocess.TimeoutExpired: self.rec.kill()
        self.segments[-1]["end"] = round(self.now(), 3)
        self.rec = None
        time.sleep(0.8)                 # le fichier mp4 se referme proprement

    def ensure_rec(self):
        """Tronçons de moins de 3 minutes (limite de screenrecord), coupés entre deux gestes, jamais pendant."""
        if self.mode != "run": return
        if self.rec is None or self.rec.poll() is not None or self.now() - self.segments[-1]["launch"] > 150:
            if self.rec is not None: self._stop_segment()
            self._start_segment()

    # ---------------- arbre de l'écran ----------------
    def dump(self):
        if self.mode != "run": return []
        for k in range(4):
            o = sh("exec-out", "uiautomator", "dump", "/dev/tty", timeout=30)
            if "<hierarchy" not in o:                 # repli : dans un fichier
                sh("shell", "rm", "-f", "/sdcard/ui.xml")
                o2 = sh("shell", "uiautomator", "dump", "--compressed", "/sdcard/ui.xml", timeout=30); o = sh("exec-out", "cat", "/sdcard/ui.xml") or o + " | " + o2
            i = o.find("<?xml")
            if i < 0: i = o.find("<hierarchy")
            if i >= 0:
                xml = o[i:o.rfind(">") + 1]
                try:
                    root = ET.fromstring(xml)
                    nodes = [Node(e) for e in root.iter("node")]
                    if self._anr(nodes): continue      # fenêtre d'erreur fermée : relire l'écran
                    self.dump_cache = nodes
                    for n in nodes:                    # positions déjà vues (repli quand l'écran est illisible)
                        if n.area > 0:
                            for k in (n.text, n.desc):
                                if k:
                                    lst = [m for m in self.known.get(k, []) if m.b != n.b] + [n]
                                    self.known[k] = lst[-6:]   # plusieurs positions (outil, panneau…)
                    return nodes
                except ET.ParseError:
                    pass
            self.dump_fail += 1
            if self.dump_fail <= 12 or self.dump_fail % 25 == 0:
                self.note(f"  lecture de l'écran ratée ({self.dump_fail}) : {o.strip()[-160:]!r}")
            time.sleep(1.5)
        return []

    def _anr(self, nodes):
        """Fenêtre « … ne répond pas » : si c'est Studio CAO, on attend ; si c'est une autre app de
        l'émulateur (le lanceur d'accueil, par exemple), on la ferme pour qu'elle ne recouvre plus l'app."""
        msg = next((n.text for n in nodes if "isn't responding" in n.text or "ne répond pas" in n.text), None)
        if not msg: return False
        ours = "Studio" in msg or "CAO" in msg or "Gems" in msg or "System UI" in msg      # fermer l'interface du téléphone la relancerait en plein tournage
        want = ("Wait", "Attendre") if ours else ("Close app", "Fermer l'application")
        for n in nodes:
            if n.text in want:
                self.note(f"fenêtre « {msg} » : {n.text}"); sh("shell", "input", "tap", str(n.cx), str(n.cy)); time.sleep(2)
                return True
        return False

    def find(self, text, region="any", exact=True, scroll=True, desc=False, nodes=None, up=False, last=False, retry=False):
        """Retrouve un bouton par son texte (ou sa description) ; fait défiler le panneau au besoin
        (vers le bas puis vers le haut, ou d'abord vers le haut si up=True)."""
        if self.mode != "run": return None
        lo, hi = {"panel": PANEL, "view": VIEW, "top": (0, 420), "any": (0, H)}[region]
        def match(n):
            ss = [n.desc] if desc else [n.text, n.desc]       # un bouton-icône porte parfois son nom en description
            ok = any((s == text) if exact else (text.lower() in s.lower()) for s in ss if s)
            return ok and n.area > 0 and lo + 10 < n.cy < hi - 10
        plan = [0] + ([] if not scroll or region not in ("panel", "any") else ([1] * 14 if up else [-1] * 12 + [1] * 16))
        sig = None; stuck = 0
        for k, direction in enumerate(plan):
            if direction and direction == stuck: continue        # bout du panneau atteint dans ce sens
            if direction: self.scroll(direction)
            ns = nodes if (nodes is not None and k == 0) else self.dump()
            if direction and region == "panel" and any(re.match(r"^\d+ choix$", n.text or "") for n in ns):
                # glissé pris pour un toucher par l'émulateur : une liste s'est ouverte, on la referme
                self.note("  liste ouverte par erreur : refermée"); sh("shell", "input", "keyevent", "4"); time.sleep(2); ns = self.dump()
            now = [(n.text, n.b) for n in ns if n.text and n.cy > PANEL[0]]
            if direction and now and now == sig: stuck = direction
            sig = now
            for _ in range(3):                     # écran illisible un instant (3D en calcul) : relire avant de conclure
                if ns: break
                time.sleep(2); ns = self.dump()
            hit = sorted([n for n in ns if match(n)], key=lambda n: n.cy)
            if hit: return hit[-1] if last else hit[0]
            seen = [m for m in self.known.get(text, []) if match(m)] or ([Fixed(*FIXED[text])] if text in FIXED and lo < FIXED[text][1] < hi else [])
            app = [n for n in ns if n.pkg == PKG]
            if seen and (len(app) < 5 or (region == "view" and text in FIXED)):
                # écran illisible pendant le calcul 3D (lecture vide ou incomplète) : bouton fixe (outils, vues)
                # repris d'une lecture précédente ou de sa position mesurée
                self.note(f"« {text} » : position reprise ({len(ns)} éléments lus, dont {len(app)} de l'app)"); return seen[-1]
        self.missing += 1
        self.note(f"INTROUVABLE : « {text} »")
        self.diag(text)
        if not retry and self._resume():           # l'app est retombée sur l'accueil : projet rouvert, on recherche
            return self.find(text, region, exact, scroll, desc, None, up, last, retry=True)
        # un bouton manque : la suite ne montrerait plus ce que dit la voix — on arrête au lieu de tourner dans le vide
        raise RuntimeError(f"bouton introuvable : « {text} »")

    def _resume(self):
        """L'app est revenue à l'accueil (processus relancé) : rouvrir le projet en cours par sa carte."""
        name = getattr(self, "project", None)
        if not name: return False
        top = sh("shell", "dumpsys", "activity", "activities")
        if not any(PKG in l for l in top.splitlines() if "topResumedActivity" in l):
            # l'app a été fermée (gel de plus de 5 s sous l'émulateur sans carte graphique) : la relancer
            self.note("  reprise : app relancée")
            sh("shell", "am", "start", "-W", "-n", f"{PKG}/.MainActivity", "--es", "lang", "fr", timeout=90); time.sleep(8)   # l'émulateur est en anglais
        nodes = self.dump()
        if not any(n.text == "Nouveau projet" for n in nodes): return False
        card = next((n for n in nodes if n.text == name and n.area > 0), None)
        for _ in range(6):                      # « Mes projets » est sous les modèles : descendre la liste
            if card: break
            sh("shell", "input", "swipe", "540", "1900", "540", "900", "600"); time.sleep(2)
            card = next((n for n in self.dump() if n.text == name and n.area > 0), None)
        if not card: return False
        self.note(f"  reprise : projet « {name} » rouvert")
        sh("shell", "input", "tap", str(card.cx), str(card.cy)); self.settle(6, 90)
        return True

    def diag(self, label):
        """Capture d'écran, arbre de l'interface et état de l'app au moment d'un échec (dossier debug/)."""
        if self.mode != "run": return
        dd = os.path.join(self.out, "debug"); os.makedirs(dd, exist_ok=True)
        tag = f"{self.now():07.1f}-" + re.sub(r"[^\w]+", "_", label)[:30]
        try:
            png = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True, timeout=30).stdout
            open(os.path.join(dd, tag + ".png"), "wb").write(png)
        except Exception: pass
        sh("shell", "rm", "-f", "/sdcard/dbg.xml"); sh("shell", "uiautomator", "dump", "/sdcard/dbg.xml", timeout=30)
        open(os.path.join(dd, tag + ".xml"), "w").write(sh("exec-out", "cat", "/sdcard/dbg.xml"))
        top = sh("shell", "dumpsys", "activity", "activities")
        res = [l.strip() for l in top.splitlines() if "mResumedActivity" in l or "topResumedActivity" in l]
        evs = [l for l in sh("logcat", "-b", "events", "-d", timeout=30).splitlines() if re.search(r"am_proc_died|am_kill|am_crash|am_anr|am_low_memory|am_proc_start", l)]
        if evs: open(os.path.join(dd, tag + "-processus.txt"), "w").write("\n".join(evs[-60:]))
        if any("Nouveau projet" == n.text for n in self.dump_cache or []): self.note("  L'APP EST REVENUE À L'ACCUEIL")
        self.note("  au premier plan : " + (res[0] if res else "?"))
        if PKG not in " ".join(res):
            self.note("  L'APP N'EST PLUS AU PREMIER PLAN")
            crash = sh("logcat", "-b", "crash", "-d", timeout=30)
            open(os.path.join(dd, tag + "-crash.txt"), "w").write(crash + "\n\n" + sh("logcat", "-d", "-t", "400", timeout=30))

    def scroll(self, direction, quick=False):
        """direction -1 : faire défiler vers le bas (le contenu monte) ; +1 : remonter."""
        if self.mode != "run": return
        y1, y2 = (2050, 1640) if direction < 0 else (1640, 2050)
        dur = 250 if quick else 700
        self.ensure_rec()
        if not quick: self.ev("swipe", kind="scroll", x1=540, y1=y1, x2=540, y2=y2, dur=dur / 1000)
        sh("shell", "input", "swipe", "540", str(y1), "540", str(y2), str(dur))
        time.sleep(0.9 if not quick else 0.3)

    # ---------------- parole ----------------
    def say(self, text, tts=None):
        """Commence une phrase (sous-titre + voix). Les gestes qui suivent se font pendant qu'elle est dite."""
        key = f"s{len(self.says):03d}"
        if self.mode == "collect":
            self.says.append({"id": key, "text": text, "tts": tts or text}); return
        self.wait_say()
        self.ensure_rec()
        dur = float(self.voice.get(key, {}).get("dur", max(2.0, len(text) / 14)))
        self.says.append({"id": key, "text": text, "t": round(self.now(), 3), "dur": dur})
        self.say_end = self.now() + dur

    def wait_say(self, pad=0.35):
        if self.mode != "run": return
        left = self.say_end + pad - self.now()
        if left > 0: time.sleep(left)

    def chapter(self, title):
        if self.mode == "run": self.wait_say(); self.ensure_rec(); self.ev("chapter", title=title)
        else: self.events.append({"type": "chapter", "title": title})

    def callout(self, text, node=None, box=None, dur=4.0):
        """Encadré + étiquette pour attirer l'attention (sans geste)."""
        if self.mode != "run": return
        b = box or (node.b if node else None)
        self.ev("callout", text=text, box=b, dur=dur)

    # ---------------- gestes ----------------
    def _aim(self, x, y, box=None, label=None, zoom=False):
        self.ensure_rec()
        self.ev("aim", x=x, y=y, box=box, label=label, zoom=zoom)
        time.sleep(1.0)                 # le curseur arrive sur le bouton, l'encadré apparaît

    def tap_xy(self, x, y, label=None, zoom=False, box=None):
        if self.mode != "run": return
        self._aim(x, y, box=box, label=label, zoom=zoom)
        self.ev("tap", x=x, y=y)
        sh("shell", "input", "tap", str(x), str(y))
        time.sleep(0.6)

    def tap(self, text, region="any", label=None, zoom=False, exact=True, desc=False, scroll=True, dx=0, dy=0, up=False, last=False):
        if self.mode != "run": return None
        n = self.find(text, region=region, exact=exact, desc=desc, scroll=scroll, up=up, last=last)
        if not n: return None
        self.tap_xy(n.cx + dx, n.cy + dy, label=label or text, zoom=zoom, box=n.b)
        return n

    def tap_desc(self, desc, label=None, zoom=True):
        return self.tap(desc, region="any", label=label or desc, zoom=zoom, desc=True, scroll=False)

    def tap_first(self, texts, region="any", zoom=True):
        """Touche le premier des libellés présents (ex. le nombre de griffes proposé pour cette taille)."""
        if self.mode != "run": return None
        ns = self.dump()
        lo, hi = {"panel": PANEL, "view": VIEW, "top": (0, 420), "any": (0, H)}[region]
        for t in texts:
            for n in ns:
                if n.text == t and n.area > 0 and lo < n.cy < hi:
                    self.tap_xy(n.cx, n.cy, label=t, zoom=zoom, box=n.b); return n
        return self.tap(texts[0], region=region, zoom=zoom)

    def tap_field(self, i):
        """i-ème champ de saisie de l'écran (fenêtre « Nouveau projet », valeur tapée au clavier)."""
        if self.mode != "run": return
        for _ in range(3):
            fs = sorted([n for n in self.dump() if "EditText" in n.cls and n.area > 0], key=lambda n: n.cy)
            if len(fs) > i:
                f = fs[i]; self.tap_xy(f.cx, f.cy, label=None, box=f.b); return f
            time.sleep(1.5)
        self.note(f"champ de saisie {i} introuvable")

    def type_value(self, label, text):
        """Touche le nombre d'un curseur, tape la valeur au clavier, puis « Valider »."""
        if self.mode != "run": return
        n = self.find(label, region="panel")
        if not n: return
        ns = self.dump()
        v = [m for m in ns if m.b[0] > 600 and abs(m.cy - n.cy) < 40 and re.search(r"\d", m.text)]
        if not v: self.note(f"valeur de « {label} » introuvable"); return
        m = v[0]
        self.tap_xy(m.cx, m.cy, label="Valeur", zoom=True, box=(m.b[0] - 12, m.b[1] - 8, min(W, m.b[2] + 90), m.b[3] + 8))
        time.sleep(1.5)
        self.tap_field(0)
        self.type_text(text)
        self.tap("Valider", scroll=False, zoom=True)

    def callout_text(self, text, label, dur=4.0):
        if self.mode != "run": return
        try: n = self.find(text, region="any", exact=False, scroll=False)
        except RuntimeError: return                # simple encadré d'explication : la suite reste juste sans lui
        if n: self.callout(label, box=(max(0, n.b[0] - 10), n.b[1] - 8, min(W, n.b[2] + 10), n.b[3] + 8), dur=dur)

    def tap_view(self, points, expect):
        """Touche la vue 3D (ex. la pierre du centre) jusqu'à ce que la sélection attendue s'affiche."""
        if self.mode != "run": return False
        for (x, y) in points:
            self.tap_xy(x, y, label="Pierre du centre")
            time.sleep(2.5)
            if any(any(e in n.text for e in expect) for n in self.dump() if n.cy > PANEL[0]): return True
        self.note("sélection dans la vue 3D : rien de sélectionné"); return False

    def tap_axis(self, axis, sign):
        """Bouton − ou + de la position (outil Déplacer) sur la ligne de l'axe X, Y ou Z."""
        if self.mode != "run": return
        n = self.find(axis, region="panel")
        if not n: return
        x = 527 if sign > 0 else 432
        self.tap_xy(x, n.cy, label=f"{axis} {'+' if sign > 0 else '−'}", zoom=True, box=(x - 44, n.cy - 40, x + 44, n.cy + 40))

    def toggle(self, label, want=None, zoom=False):
        """Interrupteur d'un réglage (Toggle) : on touche l'interrupteur sur la ligne de son libellé."""
        if self.mode != "run": return
        n = self.find(label, region="panel")
        if not n: return
        ns = self.dump()
        sw = [s for s in ns if s.checkable and s.b[1] - 90 < n.cy < s.b[3] + 90]
        if not sw:
            self.note(f"interrupteur introuvable pour « {label} »"); return
        s = min(sw, key=lambda s: abs(s.cy - n.cy))
        if want is not None and s.checked == want: return
        self.tap_xy(s.cx, s.cy, label=label, zoom=zoom, box=(n.b[0], min(n.b[1], s.b[1]), s.b[2], max(n.b[3], s.b[3])))

    def slider(self, label, to, lo, hi, dur=2.6, zoom=False):
        """Glisse un curseur jusqu'à la valeur `to` (plage lo..hi), lentement : chaque étape intermédiaire se voit."""
        if self.mode != "run": return
        n = self.find(label, region="panel")
        if not n: return
        n, val, x1, x2, y = self._slider_row(label, n)
        if y > PANEL[1] - 20:           # curseur sous le bord : on fait défiler un peu
            self.scroll(-1); return self.slider(label, to, lo, hi, dur, zoom)
        f0 = 0.5 if val is None else (val - lo) / (hi - lo)
        f1 = (to - lo) / (hi - lo)
        xa, xb = int(x1 + max(0, min(1, f0)) * (x2 - x1)), int(x1 + max(0, min(1, f1)) * (x2 - x1))
        # jamais au ras du bord : un glissé qui part à moins de ~100 px du bord est pris par Android
        # pour le geste « Retour » et ferme le projet
        xa, xb = max(EDGE, min(W - EDGE, xa)), max(EDGE, min(W - EDGE, xb))
        self._aim(xa, y, box=(n.b[0], n.b[1], 1032, y + 40), label=label, zoom=zoom)
        self.ev("swipe", kind="slider", x1=xa, y1=y, x2=xb, y2=y, dur=dur)
        sh("shell", "input", "swipe", str(xa), str(y), str(xb), str(y), str(int(dur * 1000)), timeout=30)
        time.sleep(0.5)
        # le début du glissé est « mangé » par Android : on ajuste jusqu'à la valeur annoncée par la voix
        x, tol = xb, max(0.02, (hi - lo) * 0.0025)
        for _ in range(4):
            n, val, x1, x2, y = self._slider_row(label, n)
            if val is None or abs(val - to) <= tol: break
            sh("shell", "input", "tap", str(x), str(y)); time.sleep(1.2)
            n, val, x1, x2, y = self._slider_row(label, n)
            if val is None or abs(val - to) <= tol: break
            x = max(int(x1), min(int(x2), x + int(round((to - val) / (hi - lo) * (x2 - x1)))))      # un toucher peut aller au bord, pas un glissé
        if val is not None and abs(val - to) > tol: self.note(f"curseur « {label} » : {val} au lieu de {to}")

    def _slider_row(self, label, n):
        """Libellé, valeur affichée et étendue du curseur, relus à l'écran."""
        ns = self.dump()
        n = next((m for m in ns if m.text == label and PANEL[0] < m.cy < PANEL[1]), n)
        val = None                      # valeur affichée à droite du libellé (« 6,50 »)
        for m in ns:
            if m.b[0] > 600 and abs(m.cy - n.cy) < 40 and re.match(r"^[-+−]?\d[\d\s]*([.,]\d+)?$", m.text):
                val = float(re.sub(r"\s", "", m.text).replace(",", ".").replace("−", "-")); break
        bars = [m for m in ns if "SeekBar" in m.cls and m.b[1] >= n.b[1] - 5 and m.b[1] < n.b[3] + 140]
        if bars:
            bar = min(bars, key=lambda m: m.b[1]); return n, val, bar.b[0] + 26, bar.b[2] - 26, bar.cy
        return n, val, 74, 1006, n.b[3] + 48

    def frame(self, view="ISO"):
        """Bijou cadré en grand dès l'ouverture, sans geste montré (l'app publiée avant le 23/12/2026 l'ouvrait petit)."""
        if self.mode != "run": return
        for _ in range(3):              # position lue à l'écran : le bouton « MOUV. » des bijoux qui bougent décale les vues d'un cran
            n = next((m for m in self.dump() if m.text == view and VIEW[0] < m.cy < VIEW[1]), None)
            if n: sh("shell", "input", "tap", str(n.cx), str(n.cy)); time.sleep(1.5); return
            time.sleep(2)
        self.note(f"vue {view} non recadrée")

    def orbit(self, dx, dy, dur=2.5, x=560, y=900):
        """Fait tourner la vue 3D d'un glissé du doigt sur la bague."""
        if self.mode != "run": return
        self._aim(x, y, label=None)
        self.ev("swipe", kind="orbit", x1=x, y1=y, x2=x + dx, y2=y + dy, dur=dur)
        sh("shell", "input", "swipe", str(x), str(y), str(x + dx), str(y + dy), str(int(dur * 1000)), timeout=30)
        time.sleep(0.6)

    def type_text(self, text, field_label=None):
        if self.mode != "run": return
        if field_label:
            n = self.find(field_label, region="any", exact=False, scroll=False)
            if n: self.tap_xy(n.cx, n.cy, label=field_label, box=n.b)
        sh("shell", "input", "keyevent", "123", *(["67"] * 30))           # fin du champ puis effacer
        self.ev("type", text=text)
        for w in text.split(" "):
            sh("shell", "input", "text", w.replace("'", "")); sh("shell", "input", "keyevent", "62"); time.sleep(0.25)
        sh("shell", "input", "keyevent", "67")                              # espace en trop
        time.sleep(0.6)

    def back(self):
        if self.mode != "run": return
        self.ensure_rec(); self.ev("key", text="Retour"); sh("shell", "input", "keyevent", "4"); time.sleep(1.2)

    def hide_keyboard(self):
        if self.mode != "run": return
        sh("shell", "input", "keyevent", "111"); time.sleep(0.6)

    def settle(self, least=3.0, most=45.0):
        """Laisse le moteur 3D recalculer. L'attente au-delà de la phrase en cours est notée « calcul » :
        compose.py la passe en accéléré (avec un badge), sans rien couper."""
        if self.mode != "run": return
        start = self.now()
        time.sleep(least)
        busy = ("Contrôle des liaisons", "Fusion du métal", "Préparation", "Calcul")
        while self.now() - start < most:
            ns = self.dump()
            if not any(any(b in n.text for b in busy) for n in ns): break
            time.sleep(1.5)
        a = max(start, self.say_end)
        if self.now() - a > 2.5: self.idle.append([round(a, 3), round(self.now(), 3)])

    def pause(self, s):
        if self.mode == "run": time.sleep(s)

    # ---------------- début et fin ----------------
    def _calm(self, least=40, most=240, quiet=15):
        """Attend que le téléphone ait fini de démarrer : aucun processus lancé ni arrêté depuis `quiet` secondes."""
        t = time.time(); last, since = None, t
        while time.time() - t < most:
            evs = [l for l in sh("logcat", "-b", "events", "-d", timeout=30).splitlines() if re.search(r"am_proc_start|am_proc_died|am_kill", l)]
            cur = evs[-1] if evs else ""
            if cur != last: last, since = cur, time.time()
            if time.time() - t > least and time.time() - since > quiet: break
            time.sleep(3)
        for _ in range(4):                          # fenêtres « ne répond pas » du démarrage : fermées avant de filmer
            if not any("isn't responding" in n.text or "ne répond pas" in n.text for n in self.dump()): break
            time.sleep(4)
        print(f"téléphone prêt après {time.time() - t:.0f} s", flush=True)

    def start_app(self):
        if self.mode != "run": return
        # Les services Google de l'émulateur se figent au démarrage ; Android les tue et ferme avec eux les apps qui
        # s'en servent (polices), dont Studio CAO en plein tournage (23/12/2026) : coupés avant de filmer.
        sh("shell", "pm", "disable-user", "--user", "0", "com.google.android.gms")
        sh("shell", "settings", "put", "global", "heads_up_notifications_enabled", "0")
        sh("shell", "cmd", "notification", "set_dnd", "none")
        self._calm()
        sh("shell", "settings", "put", "global", "sysui_demo_allowed", "1")          # barre d'état propre, sans icônes d'alerte
        sh("shell", "am", "broadcast", "-a", "com.android.systemui.demo", "-e", "command", "enter")
        sh("shell", "am", "broadcast", "-a", "com.android.systemui.demo", "-e", "command", "notifications", "-e", "visible", "false")
        sh("shell", "pm", "clear", PKG)                     # pas de projets d'un tournage précédent
        sh("shell", "settings", "put", "system", "screen_off_timeout", "1800000")
        sh("shell", "settings", "put", "secure", "show_ime_with_hard_keyboard", "1")
        sh("shell", "am", "start", "-W", "-n", f"{PKG}/.MainActivity", "--es", "lang", "fr", timeout=90)   # l'émulateur est en anglais
        time.sleep(6)
        self.t0 = time.time()

    def finish(self, part):
        if self.mode == "collect":
            json.dump({"says": self.says}, open(os.path.join(self.out, "says.json"), "w"), ensure_ascii=False, indent=1)
            return
        self.wait_say(0.8)
        time.sleep(1.5)
        self._stop_segment()
        for s in self.segments:
            sh("pull", f"/sdcard/{s['file']}", os.path.join(self.out, s["file"]), timeout=180)
        json.dump({"part": part, "segments": self.segments, "events": self.events, "says": self.says, "idle": self.idle,
                   "end": round(self.now(), 3), "missing": self.missing}, open(os.path.join(self.out, "timeline.json"), "w"), ensure_ascii=False, indent=1)
        open(os.path.join(self.out, "driver.log"), "w").write("\n".join(self.log))
        self.note(f"fin : {len(self.segments)} tronçons, {len(self.events)} gestes, {self.missing} boutons introuvables")


if __name__ == "__main__":
    mode, part, out = sys.argv[1], sys.argv[2], sys.argv[3]
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import scenario
    d = Driver(mode, out)
    d.start_app()
    try:
        getattr(scenario, part)(d)
    except Exception as e:                    # le tournage déjà fait reste exploitable
        import traceback; traceback.print_exc(); d.note(f"ARRÊT : {e!r}"); d.stopped = True
    d.finish(part)
    if getattr(d, "stopped", False): open(os.path.join(out, "ARRET"), "w").write(d.log[-1])
