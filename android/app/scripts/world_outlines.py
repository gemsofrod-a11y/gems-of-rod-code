"""Contours des pays pour le globe des pays d'origine (WorldGlobe.kt).

Part de Natural Earth 1:50 000 000 (domaine public), dans la version du paquet
npm « world-atlas » 2.0.2, et l'allège : un fichier texte, une ligne par pays,
« clé;lon;lat;rayon;anneau|anneau… », où lon/lat est le centre du pays, rayon
son étendue en degrés, et chaque anneau une suite « lon,lat » en centièmes de
degré. Les frontières communes sont allégées une seule fois : deux pays voisins
restent jointifs.

Usage : npm pack world-atlas@2.0.2 && tar xzf world-atlas-2.0.2.tgz
        python3 android/app/scripts/world_outlines.py package/countries-50m.json
"""
import json
import math
import os
import re
import sys

OUTPUT = os.path.join(os.path.dirname(__file__), "..", "src", "androidMain", "assets", "world", "outlines.txt")
NAMES = {
    "United States of America": "usa", "Dem. Rep. Congo": "democratic_congo",
    "Dominican Rep.": "dominican_republic",
}


def vector(lon, lat):
    a, b = math.radians(lon), math.radians(lat)
    return (math.cos(b) * math.cos(a), math.cos(b) * math.sin(a), math.sin(b))


def area(ring):
    """Superficie approchée, en degrés carrés corrigés de la latitude."""
    if abs(ring[-1][0] - ring[0][0]) > 180:
        # l'Antarctique fait le tour du pôle : sa surface va jusqu'à lui
        return math.degrees(1) * sum(abs(x2 - x1) * (1 - abs(math.sin(math.radians(y1)))) for (x1, y1), (x2, _) in zip(ring, ring[1:]))
    total = 0
    for (x1, y1), (x2, y2) in zip(ring, ring[1:] + ring[:1]):
        total += (x2 - x1) * (math.sin(math.radians(y1)) + math.sin(math.radians(y2)))
    return math.degrees(abs(total) / 2)


def simplify(points, tolerance):
    """Douglas-Peucker sur une ligne ouverte."""
    if len(points) < 3:
        return points
    (x1, y1), (x2, y2) = points[0], points[-1]
    length = math.hypot(x2 - x1, y2 - y1)
    best, index = 0, 0
    for i, (x, y) in enumerate(points[1:-1], 1):
        d = abs((x2 - x1) * (y1 - y) - (x1 - x) * (y2 - y1)) / length if length else math.hypot(x - x1, y - y1)
        if d > best:
            best, index = d, i
    if best <= tolerance:
        return [points[0], points[-1]]
    return simplify(points[: index + 1], tolerance)[:-1] + simplify(points[index:], tolerance)


def centre_and_radius(rings):
    """Plus petit cercle contenant les terres principales : ni l'Alaska ni les îles lointaines ne le décentrent."""
    biggest = max(map(area, rings))
    cloud = [vector(*p) for r in rings if area(r) >= 0.3 * biggest for p in r]
    cloud = cloud[:: max(1, len(cloud) // 160)]
    centre = cloud[0]
    # le centre glisse à pas décroissants vers le point le plus loin
    for step in range(1, 400):
        far = min(cloud, key=lambda v: sum(a * b for a, b in zip(centre, v)))
        centre = [c + (f - c) / (step + 1) for c, f in zip(centre, far)]
    norm = math.hypot(*centre)
    centre = [c / norm for c in centre]
    return centre, max(math.degrees(math.acos(min(1, sum(a * b for a, b in zip(centre, v))))) for v in cloud)


def key_of(key, ring):
    """Terres que le catalogue cite sous leur propre nom, et Crimée rattachée à l'Ukraine (résolution 68/262 de l'ONU)."""
    lon = sum(p[0] for p in ring) / len(ring)
    lat = sum(p[1] for p in ring) / len(ring)
    lon -= 360 * round(lon / 360)
    if key == "usa" and lon < -154 and lat < 23:
        return "hawaii"
    if key == "italy" and 7 < lon < 10.5 and 38.5 < lat < 41.5:
        return "sardinia"
    if key == "russia" and 32 < lon < 37 and 44 < lat < 46.5:
        return "ukraine"
    return key


topology = json.load(open(sys.argv[1], encoding="utf-8"))
(kx, ky), (tx, ty) = topology["transform"]["scale"], topology["transform"]["translate"]
arcs = []
for arc in topology["arcs"]:
    x = y = 0
    line = []
    for dx, dy in arc:
        x, y = x + dx, y + dy
        line.append((x * kx + tx, y * ky + ty))
    arcs.append(line)


def unwrap(line):
    """Suit la ligne à travers le méridien 180° : la longitude continue (181°, 182°…) au lieu de sauter à -179°."""
    out = line[:1]
    for x, y in line[1:]:
        out.append((x - 360 * round((x - out[-1][0]) / 360), y))
    return out


arcs = [unwrap(line) for line in arcs]


def assemble(indices, source):
    ring = []
    for i in indices:
        line = source[i] if i >= 0 else source[~i][::-1]
        ring += line[1:] if ring else line
    return unwrap(ring)[:-1]


countries = {}
for country in topology["objects"]["countries"]["geometries"]:
    if country["type"] is None:
        continue
    polygons = country["arcs"] if country["type"] == "MultiPolygon" else [country["arcs"]]
    name = country["properties"]["name"]
    key = NAMES.get(name) or re.sub(r"[^a-z]+", "_", name.lower()).strip("_")
    for polygon in polygons:
        # l'Antarctique est décrit comme le tour du pôle moins la mer : sa côte est le second anneau
        ring = next((r for r in polygon if any(p[1] > -89.9 for p in assemble(r, arcs))), polygon[0])
        countries.setdefault(key_of(key, assemble(ring, arcs)), []).append(ring)

frames, kept, tolerance = {}, {}, {}
for key, rings in countries.items():
    full = [assemble(r, arcs) for r in rings]
    centre, radius = centre_and_radius(full)
    if radius < 0.05:
        continue  # micro-États plus petits que la précision du fichier
    frames[key] = centre, radius
    biggest = max(map(area, full))
    kept[key] = [r for r, f in zip(rings, full) if area(f) == biggest or area(f) > max(0.25, 0.004 * biggest) or key == "hawaii"]
    for ring in kept[key]:
        for i in ring:
            i = i if i >= 0 else ~i
            tolerance[i] = min(tolerance.get(i, 9), 0.22, radius / 30)


def lighten(i):
    line = arcs[i]
    if line[0] != line[-1]:
        return simplify(line, tolerance[i])
    half = max(range(len(line)), key=lambda j: math.dist(line[j], line[0]))
    return simplify(line[: half + 1], tolerance[i])[:-1] + simplify(line[half:], tolerance[i])


light = {i: lighten(i) for i in tolerance}
lines, points = [], 0
for key in sorted(kept):
    rings = [r for r in (assemble(r, light) for r in kept[key]) if len(r) >= 3]
    if not rings:
        continue
    points += sum(map(len, rings))
    centre, radius = frames[key]
    lon, lat = math.degrees(math.atan2(centre[1], centre[0])), math.degrees(math.asin(centre[2]))
    encoded = "|".join(" ".join(f"{x * 100:.0f},{y * 100:.0f}" for x, y in r) for r in rings)
    lines.append(f"{key};{lon:.1f};{lat:.1f};{radius:.2f};{encoded}")

os.makedirs(os.path.dirname(OUTPUT), exist_ok=True)
with open(OUTPUT, "w", encoding="utf-8") as out:
    out.write("\n".join(lines) + "\n")
print(len(lines), "pays,", points, "points,", os.path.getsize(OUTPUT), "octets")
