"""Contours des pays pour le globe des pays d'origine (WorldGlobe.kt).

Part de la carte déjà embarquée pour l'énigme légendaire et l'allège : un
fichier texte, une ligne par pays, « clé;lon;lat;rayon;anneau|anneau… », où
lon/lat est le centre du pays, rayon son étendue en degrés, et chaque anneau
une suite « lon,lat » en centièmes de degré.

Usage : python3 android/app/scripts/world_outlines.py
"""
import json
import math
import os

ASSETS = os.path.join(os.path.dirname(__file__), "..", "src", "androidMain", "assets")
SOURCE = os.path.join(ASSETS, "legendary_map", "leaflet", "world_data.js")
OUTPUT = os.path.join(ASSETS, "world", "outlines.txt")


def vector(lon, lat):
    a, b = math.radians(lon), math.radians(lat)
    return (math.cos(b) * math.cos(a), math.cos(b) * math.sin(a), math.sin(b))


def area(ring):
    """Superficie approchée, en degrés carrés corrigés de la latitude."""
    total = 0
    for (x1, y1), (x2, y2) in zip(ring, ring[1:] + ring[:1]):
        total += (x2 - x1) * (math.sin(math.radians(y1)) + math.sin(math.radians(y2)))
    return abs(math.degrees(total) / 2)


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


def light(ring, tolerance):
    half = max(range(len(ring)), key=lambda i: math.dist(ring[i], ring[0]))
    return simplify(ring[: half + 1], tolerance)[:-1] + simplify(ring[half:] + ring[:1], tolerance)[:-1]


def key_of(key, ring):
    """Terres lointaines classées à part : le catalogue les cite sous leur propre nom."""
    lon = sum(p[0] for p in ring) / len(ring)
    lat = sum(p[1] for p in ring) / len(ring)
    if key == "denmark" and lon < -15:
        return "greenland"
    if key == "usa" and lon < -154 and lat < 30:
        return "hawaii"
    if key == "italy" and 7 < lon < 10.5 and 38.5 < lat < 41.5:
        return "sardinia"
    return {"czech": "czechia"}.get(key, key)


text = open(SOURCE, encoding="utf-8").read()
world, _ = json.JSONDecoder().raw_decode(text[text.index("{"):])
countries = {}
for feature in world["features"]:
    geometry = feature["geometry"]
    polygons = geometry["coordinates"] if geometry["type"] == "MultiPolygon" else [geometry["coordinates"]]
    for polygon in polygons:
        ring = [tuple(p[:2]) for p in polygon[0]]
        if ring[0] == ring[-1]:
            ring = ring[:-1]
        countries.setdefault(key_of(feature["properties"]["key"], ring), []).append(ring)

lines, points = [], 0
for key, rings in sorted(countries.items()):
    rings.sort(key=area, reverse=True)
    biggest = area(rings[0])
    # Le cadrage suit les terres principales : ni l'Alaska ni les îles lointaines ne le décentrent.
    main = [r for r in rings if area(r) >= 0.3 * biggest]
    cloud = [vector(*p) for r in main for p in r]
    # Plus petit cercle qui contient tout : le centre glisse à pas décroissants vers le point le plus loin.
    centre = cloud[0]
    for step in range(1, 3000):
        far = min(cloud, key=lambda v: sum(a * b for a, b in zip(centre, v)))
        centre = [c + (f - c) / (step + 1) for c, f in zip(centre, far)]
    norm = math.hypot(*centre)
    centre = [c / norm for c in centre]
    radius = max(math.degrees(math.acos(min(1, sum(a * b for a, b in zip(centre, v))))) for v in cloud)
    tolerance = min(0.3, radius / 30)
    kept = [light(r, tolerance) for r in rings if r is rings[0] or area(r) > max(0.25, 0.004 * biggest) or key == "hawaii"]
    kept = [r for r in kept if len(r) >= 3]
    # micro-États plus petits que la précision du fichier (Vatican, Monaco…)
    if not kept or radius < 0.05:
        continue
    points += sum(map(len, kept))
    lon, lat = math.degrees(math.atan2(centre[1], centre[0])), math.degrees(math.asin(centre[2]))
    encoded = "|".join(" ".join(f"{x * 100:.0f},{y * 100:.0f}" for x, y in r) for r in kept)
    lines.append(f"{key};{lon:.1f};{lat:.1f};{radius:.2f};{encoded}")

os.makedirs(os.path.dirname(OUTPUT), exist_ok=True)
with open(OUTPUT, "w", encoding="utf-8") as out:
    out.write("\n".join(lines) + "\n")
print(len(lines), "pays,", points, "points,", os.path.getsize(OUTPUT), "octets")
