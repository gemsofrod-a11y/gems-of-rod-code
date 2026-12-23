"""Tailles vues de dessus, dessinées facette par facette (SVG), pour la page Tarifs.

Chaque facette est un polygone rempli d'une teinte calculée d'après son orientation :
l'ensemble donne l'aspect d'un rendu de pierre facettée, dans les couleurs du site
(grenat profond, vieux rose, or, champagne). Les dessins sont propres à Gems of Rod.

- taille brillant : contour, table, facettes étoile (table → rondiste) et facettes de rondiste ;
- taille à degrés : contours emboîtés, chaque marche découpée en trapèzes ;
- taille rose : dôme de triangles autour d'un sommet ;
- briolette : rangs de triangles en quinconce sur toute la goutte.

Planche de contrôle : python3 tools/cuts.py > planche.html
"""
import math

W = H = 120
C = 60

# Dégradé des teintes de facette (0 = ombre, 1 = reflet)
_STOPS = [(0.0, (34, 9, 18)), (0.32, (104, 30, 50)), (0.6, (190, 128, 96)),
          (0.8, (217, 182, 115)), (1.0, (250, 238, 214))]

KINDS = ["rond", "ovale", "coussin", "marquise", "poire", "princesse", "radiant", "emeraude", "asscher",
         "baguette", "hexagone", "trillion", "coeur", "rose", "briolette", "libre", "cabochon", "retaille", "preforme"]


def _col(v):
    v = max(0.0, min(1.0, v))
    for (a, ca), (b, cb) in zip(_STOPS, _STOPS[1:]):
        if v <= b:
            t = (v - a) / (b - a)
            return "#%02x%02x%02x" % tuple(round(x + (y - x) * t) for x, y in zip(ca, cb))
    return "#faeed6"


def _pts(pts):
    return " ".join(f"{x:.1f},{y:.1f}" for x, y in pts)


def _ctr(pts):
    return sum(x for x, _ in pts) / len(pts), sum(y for _, y in pts) / len(pts)


def _scale(pts, k, cx=C, cy=C):
    return [(cx + (x - cx) * k, cy + (y - cy) * k) for x, y in pts]


def _light(pts, cx, cy, phase=0.0, base=0.5, amp=0.54, j=0):
    """Teinte d'une facette : lumière venant du haut à gauche, modulée par l'orientation."""
    x, y = _ctr(pts)
    a = math.atan2(y - cy, x - cx)
    v = base + amp * math.cos(3 * a + phase) * 0.6 + amp * math.cos(a + 2.3) * 0.4
    return v + 0.09 * math.sin(j * 2.7 + 1.3)        # légère variation d'une facette à l'autre


def _face(pts, v, spark=False):
    cls = ' class="s"' if spark else ""
    return f'<polygon{cls} points="{_pts(pts)}" fill="{_col(v)}"/>'


def _ring(fn, n):
    return [fn(2 * math.pi * i / n) for i in range(n)]


# ---------- contours ----------

def _round(a=44, b=44, n=16):
    return _ring(lambda t: (C + a * math.sin(t), C - b * math.cos(t)), n)


def _cushion(a=44, b=44, n=24, e=0.55):
    def f(t):
        s, c = math.sin(t), math.cos(t)
        return (C + a * math.copysign(abs(s) ** e, s), C - b * math.copysign(abs(c) ** e, c))
    return _ring(f, n)


def _marquise(n=24, w=28, h=50):
    pts = []
    for i in range(n):
        t = 2 * math.pi * i / n
        y = -h * math.cos(t)
        x = w * math.sin(t) * (1 - (y / h) ** 2) ** 0.35 if abs(y) < h else 0
        pts.append((C + x, C + y))
    return pts


def _pear(n=24):
    pts = []
    for i in range(n):
        t = 2 * math.pi * i / n
        y = -math.cos(t)               # -1 en haut (pointe), 1 en bas (rond)
        k = (1 + y) / 2
        x = 34 * math.sin(t) * (k ** 0.45 if y < 0.3 else 1)
        pts.append((C + x, C + 8 + 46 * y))
    return pts


def _trillion(n=4):
    pts = []
    corners = [(-math.pi / 2), (math.pi / 6), (5 * math.pi / 6)]
    P = [(C + 48 * math.cos(a), C + 6 + 48 * math.sin(a)) for a in corners]
    for i in range(3):
        (x1, y1), (x2, y2) = P[i], P[(i + 1) % 3]
        mx, my = (x1 + x2) / 2, (y1 + y2) / 2
        ox, oy = mx - C, my - C - 6
        L = math.hypot(ox, oy)
        for j in range(n):
            s = j / n
            bulge = 6 * math.sin(math.pi * s)
            pts.append((x1 + (x2 - x1) * s + ox / L * bulge, y1 + (y2 - y1) * s + oy / L * bulge))
    return pts


def _heart(n=16):
    pts = []
    for i in range(n):
        t = 2 * math.pi * i / n
        x = 16 * math.sin(t) ** 3
        y = -(13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t))
        pts.append((C + x * 2.8, C - 4 + y * 2.8))
    return pts


def _octo(w, h, c):
    return [(C - w + c, C - h), (C + w - c, C - h), (C + w, C - h + c), (C + w, C + h - c),
            (C + w - c, C + h), (C - w + c, C + h), (C - w, C + h - c), (C - w, C - h + c)]


def _rect(w, h):
    return [(C - w, C - h), (C + w, C - h), (C + w, C + h), (C - w, C + h)]


def _poly(n, r, rot=0.0, sx=1.0):
    return [(C + sx * r * math.cos(rot + 2 * math.pi * i / n), C + r * math.sin(rot + 2 * math.pi * i / n)) for i in range(n)]


def _subdiv(poly):
    """Ajoute le milieu de chaque côté : les sommets d'origine restent aux indices pairs."""
    out = []
    for i, p in enumerate(poly):
        q = poly[(i + 1) % len(poly)]
        out += [p, ((p[0] + q[0]) / 2, (p[1] + q[1]) / 2)]
    return out


def _kite():
    """Cerf-volant aux flancs légèrement galbés, pour les formes libres."""
    P = [(60, 8), (100, 46), (60, 112), (20, 46)]
    out = []
    for i in range(4):
        (x1, y1), (x2, y2) = P[i], P[(i + 1) % 4]
        nx, ny = (y2 - y1), -(x2 - x1)
        L = math.hypot(nx, ny)
        for k in range(4):
            s = k / 4
            b = 4 * math.sin(math.pi * s)
            out.append((x1 + (x2 - x1) * s + nx / L * b, y1 + (y2 - y1) * s + ny / L * b))
    return out


# ---------- styles de facettage ----------

def _brilliant(out, table=0.52, crown=False):
    """Table (ou sommet), facettes étoile et facettes de rondiste, une teinte par facette."""
    n = len(out)
    cx, cy = _ctr(out)
    tab = [_scale([out[i]], table, cx, cy)[0] for i in range(0, n, 2)]
    m = len(tab)
    f = []
    if crown:   # taille rose : triangles autour du sommet
        for k in range(m):
            tri = [(cx, cy), tab[k], tab[(k + 1) % m]]
            f.append(_face(tri, _light(tri, cx, cy, 0.4, 0.62, j=k), k % 2 == 0))
    else:
        f.append(f'<polygon points="{_pts(tab)}" fill="{_col(0.56)}"/>')
        f.append(f'<polygon points="{_pts(_scale(tab, .55, cx, cy))}" fill="{_col(0.72)}" opacity=".35" stroke="none"/>')
    for k in range(m):
        tri = [tab[k], tab[(k + 1) % m], out[(2 * k + 1) % n]]
        f.append(_face(tri, _light(tri, cx, cy, 0.0, 0.55, j=k), k % 3 == 0))
    for k in range(m):
        for d, ph in ((-1, 1.9), (1, 3.4)):
            tri = [tab[k], out[(2 * k) % n], out[(2 * k + d) % n]]
            f.append(_face(tri, _light(tri, cx, cy, ph, 0.44, j=2 * k + d), (k + d) % 4 == 1))
    return "".join(f) + f'<polygon class="o" points="{_pts(out)}" fill="none"/>'


def _steps(out, ks=(1, .8, .62, .46)):
    """Taille à degrés : marches emboîtées, chacune découpée en trapèzes."""
    cx, cy = _ctr(out)
    rings = [_scale(out, k, cx, cy) for k in ks]
    n = len(out)
    f = []
    for r, (A, B) in enumerate(zip(rings, rings[1:])):
        for i in range(n):
            q = [A[i], A[(i + 1) % n], B[(i + 1) % n], B[i]]
            ph = 0.9 if r % 2 else 2.6
            f.append(_face(q, _light(q, cx, cy, ph, 0.48 - 0.05 * r, j=i + 5 * r), (i + r) % 3 == 0))
    f.append(f'<polygon points="{_pts(rings[-1])}" fill="{_col(0.6)}"/>')
    f.append(f'<polygon points="{_pts(_scale(rings[-1], .6, cx, cy))}" fill="{_col(0.42)}" opacity=".5" stroke="none"/>')
    return "".join(f) + f'<polygon class="o" points="{_pts(out)}" fill="none"/>'


def _zip(top, bot):
    """Triangule la bande entre deux rangées de points triées de gauche à droite."""
    tris, i, j = [], 0, 0
    while i < len(top) - 1 or j < len(bot) - 1:
        if j >= len(bot) - 1 or (i < len(top) - 1 and top[i + 1][0] <= bot[j + 1][0]):
            tris.append([top[i], top[i + 1], bot[j]])
            i += 1
        else:
            tris.append([top[i], bot[j + 1], bot[j]])
            j += 1
    return tris


def _briolette():
    """Goutte facettée sur toute sa surface, pointe en haut, sans table."""
    def half(y):          # demi-largeur à la hauteur y (0 = pointe, 1 = bas)
        if y >= 1:
            return 0
        if y > 0.62:
            return 36 * math.sqrt(max(0.0, 1 - ((y - 0.62) / 0.38) ** 2))
        return 36 * (y / 0.62) ** 0.8
    levels = [0, .14, .3, .46, .62, .78, .92, 1]
    rows = []
    for r, y in enumerate(levels):
        w = half(y)
        Y = 6 + 108 * y
        if w < 0.5:
            rows.append([(C, Y)])
            continue
        cols = 4 if r % 2 else 5
        rows.append([(C + w * math.sin((-1 + 2 * c / (cols - 1)) * math.pi / 2), Y) for c in range(cols)])
    f, j = [], 0
    for A, B in zip(rows, rows[1:]):
        for tri in _zip(A, B):
            f.append(_face(tri, _light(tri, C, 64, 1.1, 0.5, j=j), j % 3 == 0))
            j += 1
    outline = [r[-1] for r in rows] + [r[0] for r in reversed(rows)]
    return "".join(f) + f'<polygon class="o" points="{_pts(outline)}" fill="none"/>'


def _cabochon(k):
    g = f"cg{k}"
    return (f'<defs><radialGradient id="{g}" cx="38%" cy="32%" r="75%">'
            f'<stop offset="0" stop-color="{_col(1)}"/><stop offset=".18" stop-color="{_col(.78)}"/>'
            f'<stop offset=".55" stop-color="{_col(.38)}"/><stop offset="1" stop-color="{_col(.05)}"/></radialGradient></defs>'
            f'<ellipse class="o" cx="60" cy="60" rx="40" ry="48" fill="url(#{g})"/>'
            '<path class="s" d="M42 40 Q49 29 62 26" stroke="#fff8ea" stroke-width="3.2" stroke-linecap="round" fill="none" stroke-opacity=".85"/>')


def _preforme():
    rough = [(60, 12), (88, 22), (104, 50), (98, 84), (72, 106), (40, 102), (18, 78), (16, 44), (34, 20)]
    cx, cy = _ctr(rough)
    inner = _scale(rough, .58, cx, cy)
    f = [f'<polygon points="{_pts(inner)}" fill="{_col(.5)}"/>']
    n = len(rough)
    for i in range(n):
        q = [rough[i], rough[(i + 1) % n], inner[(i + 1) % n], inner[i]]
        f.append(f'<polygon points="{_pts(q)}" fill="{_col(_light(q, cx, cy, 1.0, 0.4, 0.3, i))}"/>')
    return f'<g opacity=".8">{"".join(f)}</g><polygon class="o" points="{_pts(rough)}" fill="none"/>'


def svg(kind):
    if kind == "rond":
        body = _brilliant(_round())
    elif kind == "ovale":
        body = _brilliant(_round(34, 48))
    elif kind == "coussin":
        body = _brilliant(_cushion(42, 42, 16))
    elif kind == "marquise":
        body = _brilliant(_marquise(16))
    elif kind == "poire":
        body = _brilliant(_pear(16))
    elif kind == "princesse":
        body = _brilliant(_subdiv(_subdiv(_rect(41, 41))), .56)
    elif kind == "radiant":
        body = _brilliant(_subdiv(_octo(34, 46, 10)), .5)
    elif kind == "trillion":
        body = _brilliant(_trillion(4))
    elif kind == "coeur":
        body = _brilliant(_heart(16))
    elif kind == "libre":
        body = _brilliant(_kite(), .5)
    elif kind == "emeraude":
        body = _steps(_octo(32, 46, 10))
    elif kind == "asscher":
        body = _steps(_octo(42, 42, 13), (1, .84, .68, .53, .4))
    elif kind == "baguette":
        body = _steps(_rect(20, 50), (1, .72, .5))
    elif kind == "hexagone":
        body = _steps(_poly(6, 50, math.pi / 2, .92), (1, .76, .54))
    elif kind == "rose":
        body = _brilliant(_round(46, 46, 12), .5, crown=True)
    elif kind == "briolette":
        body = _briolette()
    elif kind == "cabochon":
        body = _cabochon(kind)
    elif kind == "retaille":
        body = f'<polygon class="d" points="{_pts(_round(54, 54, 24))}" fill="none"/>' + _brilliant(_round(42, 42))
    elif kind == "preforme":
        body = _preforme()
    else:
        raise ValueError(kind)
    return (f'<svg class="x-cut" viewBox="0 0 {W} {H}" aria-hidden="true" stroke="#f3dfb0" '
            f'stroke-width=".45" stroke-linejoin="round" stroke-opacity=".55">{body}</svg>')


if __name__ == "__main__":
    print('<body style="background:#24080f;display:flex;flex-wrap:wrap;gap:20px;padding:20px;font-family:sans-serif">'
          + "".join(f'<div style="width:180px;color:#d9b673;text-align:center">'
                    f'{svg(k).replace("<svg ", "<svg width=180 height=180 ", 1)}<br>{k}</div>' for k in KINDS)
          + "</body>")
