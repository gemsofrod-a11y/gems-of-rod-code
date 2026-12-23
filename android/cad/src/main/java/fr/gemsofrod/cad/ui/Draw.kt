package fr.gemsofrod.cad.ui

import fr.gemsofrod.cad.tr
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

/**
 * Mode Dessin à plat (demande de Sébastien, 01/12/2026 : « dessiner au stylet et créer le métal d'après mes tracés »).
 * Feuille quadrillée au millimètre ; chaque trait devient un fil de métal (rond ou plat), une forme fermée peut devenir
 * une plaque ; symétrie gauche ↔ droite. « Créer le métal » enregistre le dessin dans la création (cfg.drawing), le
 * moteur le construit (engine/src/draw.js) et l'atelier enchaîne : attache (bélière, tige de puce, broche), puis décor.
 *
 * 09/12/2026 (demande de Sébastien) : formes de base (ligne, arc, cercle, ovale, carré, rectangle, triangle, losange,
 * hexagone, étoile, cœur, goutte) tracées en tirant un cadre, et outil « Points » : chaque tracé est porté par des points
 * que l'on déplace ; toucher la courbe entre deux points en ajoute un qu'on tire pour courber l'élément. Un point est
 * « arrondi » (la courbe passe en douceur, Catmull-Rom) ou « angle » (cassure nette). Le moteur reçoit toujours la courbe
 * échantillonnée (pts), les points de contrôle (ctrl) servent à rouvrir le dessin.
 */
internal data class Node(val p: Offset, val corner: Boolean)
internal data class Trace(val nodes: List<Node>, val closed: Boolean, val w: Float, val fill: Boolean)

/** Courbe passant par les points, segment par segment (chaque segment avec ses deux bouts) :
 *  Hermite cubique, tangente nulle aux angles, Catmull-Rom aux points arrondis. */
internal fun segmentsOf(t: Trace, step: Float = 0.25f): List<List<Offset>> {
    val n = t.nodes.size
    if (n < 2) return emptyList()
    fun p(i: Int) = t.nodes[((i % n) + n) % n].p
    fun tan(i: Int): Offset {
        if (t.nodes[i].corner) return Offset.Zero
        if (!t.closed && i == 0) return p(1) - p(0)
        if (!t.closed && i == n - 1) return p(n - 1) - p(n - 2)
        return (p(i + 1) - p(i - 1)) * 0.5f
    }
    return (0 until if (t.closed) n else n - 1).map { i ->
        val a = p(i); val b = p(i + 1); val ma = tan(i); val mb = tan((i + 1) % n)
        val k = maxOf(4, ((b - a).getDistance() / step).toInt() + 1)
        (0..k).map { j ->
            val s = j.toFloat() / k; val s2 = s * s; val s3 = s2 * s
            a * (2 * s3 - 3 * s2 + 1) + ma * (s3 - 2 * s2 + s) + b * (-2 * s3 + 3 * s2) + mb * (s3 - s2)
        }
    }
}

/** La courbe entière (sans répéter le premier point d'une forme fermée). */
internal fun curveOf(t: Trace, step: Float = 0.25f): List<Offset> {
    if (t.nodes.size == 1) return listOf(t.nodes[0].p)
    val segs = segmentsOf(t, step); if (segs.isEmpty()) return emptyList()
    val out = segs.flatMap { it.dropLast(1) }.toMutableList()
    if (!t.closed) out.add(segs.last().last())
    return out
}

/** Simplification d'un tracé à main levée (Ramer-Douglas-Peucker) : on garde les points qui portent la forme. */
internal fun simplify(pts: List<Offset>, eps: Float): List<Offset> {
    if (pts.size < 3) return pts
    fun dist(p: Offset, a: Offset, b: Offset): Float {
        val ab = b - a; val l2 = ab.x * ab.x + ab.y * ab.y
        if (l2 == 0f) return (p - a).getDistance()
        val u = (((p - a).x * ab.x + (p - a).y * ab.y) / l2).coerceIn(0f, 1f)
        return (p - (a + ab * u)).getDistance()
    }
    var idx = 0; var dmax = 0f
    for (i in 1 until pts.size - 1) { val d = dist(pts[i], pts[0], pts.last()); if (d > dmax) { dmax = d; idx = i } }
    if (dmax <= eps) return listOf(pts[0], pts.last())
    return simplify(pts.subList(0, idx + 1), eps).dropLast(1) + simplify(pts.subList(idx, pts.size), eps)
}

/** Les formes de base, dans un cadre [-1, 1] (y vers le bas) : (points, fermée). */
internal val SHAPES = listOf(
    "ligne" to tr("Ligne"), "arc" to tr("Arc"), "cercle" to tr("Cercle"), "ovale" to tr("Ovale"), "carre" to tr("Carré"), "rectangle" to tr("Rectangle"),
    "triangle" to tr("Triangle"), "losange" to tr("Losange"), "hexagone" to tr("Hexagone"), "etoile" to tr("Étoile"), "coeur" to tr("Cœur"), "goutte" to tr("Goutte"),
)

internal fun shapeNodes(id: String): Pair<List<Node>, Boolean> {
    fun c(x: Double, y: Double) = Node(Offset(x.toFloat(), y.toFloat()), true)
    fun s(x: Double, y: Double) = Node(Offset(x.toFloat(), y.toFloat()), false)
    fun ring(k: Int, a0: Double, r: (Int) -> Double, corner: Boolean) = (0 until k).map { i ->
        val a = Math.toRadians(a0 + 360.0 * i / k); val rr = r(i); Node(Offset((Math.cos(a) * rr).toFloat(), (Math.sin(a) * rr).toFloat()), corner) }
    return when (id) {
        "ligne" -> listOf(c(-1.0, 0.0), c(1.0, 0.0)) to false
        "arc" -> (0..4).map { i -> val a = Math.PI - i * Math.PI / 4; s(Math.cos(a), 1 - 2 * Math.sin(a)) } to false
        "cercle", "ovale" -> ring(8, 0.0, { 1.0 }, false) to true
        "carre", "rectangle" -> listOf(c(-1.0, -1.0), c(1.0, -1.0), c(1.0, 1.0), c(-1.0, 1.0)) to true
        "triangle" -> listOf(c(0.0, -1.0), c(1.0, 1.0), c(-1.0, 1.0)) to true
        "losange" -> listOf(c(0.0, -1.0), c(1.0, 0.0), c(0.0, 1.0), c(-1.0, 0.0)) to true
        "hexagone" -> ring(6, 30.0, { 1.0 }, true) to true
        "etoile" -> ring(10, -90.0, { if (it % 2 == 0) 1.0 else 0.42 }, true) to true
        "coeur" -> listOf(c(0.0, 1.0), s(0.82, 0.12), s(0.95, -0.55), s(0.5, -0.95), c(0.0, -0.6), s(-0.5, -0.95), s(-0.95, -0.55), s(-0.82, 0.12)) to true
        "goutte" -> listOf(c(0.0, -1.0), s(0.5, -0.3), s(0.75, 0.35), s(0.0, 1.0), s(-0.75, 0.35), s(-0.5, -0.3)) to true
        else -> emptyList<Node>() to false
    }
}

/** Forme tirée de a à b (mm). Cercle, carré, étoile, hexagone restent réguliers. */
internal fun shapeTrace(id: String, a: Offset, b: Offset, w: Float, fill: Boolean): Trace {
    val (unit, closed) = shapeNodes(id)
    if (id == "ligne") return Trace(listOf(Node(a, true), Node(b, true)), false, w, false)
    var hx = Math.abs(b.x - a.x) / 2f; var hy = Math.abs(b.y - a.y) / 2f
    if (id in listOf("cercle", "carre", "etoile", "hexagone")) { val r = maxOf(hx, hy); hx = r; hy = r }
    val c = Offset(a.x + (if (b.x >= a.x) hx else -hx), a.y + (if (b.y >= a.y) hy else -hy))
    return Trace(unit.map { Node(Offset(c.x + it.p.x * hx, c.y + it.p.y * hy), it.corner) }, closed, w, fill && closed)
}

private fun distToSeg(p: Offset, a: Offset, b: Offset): Float {
    val ab = b - a; val l2 = ab.x * ab.x + ab.y * ab.y
    if (l2 == 0f) return (p - a).getDistance()
    val u = (((p - a).x * ab.x + (p - a).y * ab.y) / l2).coerceIn(0f, 1f)
    return (p - (a + ab * u)).getDistance()
}

/** Segment (entre le point i et le suivant) le plus proche de p, s'il est à moins de tol. */
private fun nearSegment(t: Trace, p: Offset, tol: Float): Int? {
    var best: Int? = null; var bd = tol
    segmentsOf(t).forEachIndexed { i, seg -> for (k in 0 until seg.size - 1) { val d = distToSeg(p, seg[k], seg[k + 1]); if (d < bd) { bd = d; best = i } } }
    return best
}

private fun toJson(t: Trace): JSONObject {
    val pts = curveOf(t)
    return JSONObject().put("w", t.w.toDouble()).put("fill", t.fill && t.closed).put("closed", t.closed)
        .put("pts", JSONArray(pts.map { JSONArray(listOf(round2(it.x), round2(it.y))) }))
        .put("ctrl", JSONArray(t.nodes.map { JSONArray(listOf(round2(it.p.x), round2(it.p.y), if (it.corner) 1 else 0)) }))
}

private fun fromJson(s: JSONObject): Trace {
    val w = s.optDouble("w", 1.0).toFloat(); val fill = s.optBoolean("fill")
    val c = s.optJSONArray("ctrl")
    if (c != null && c.length() >= 2) return Trace((0 until c.length()).map { j -> c.getJSONArray(j).let { Node(Offset(it.getDouble(0).toFloat(), it.getDouble(1).toFloat()), it.optInt(2) == 1) } },
        s.optBoolean("closed", fill), w, fill)
    // ancien tracé (avant le 09/12/2026) : seulement la courbe — on la ramène à quelques points arrondis
    val p = s.getJSONArray("pts"); val pts = (0 until p.length()).map { j -> p.getJSONArray(j).let { Offset(it.getDouble(0).toFloat(), it.getDouble(1).toFloat()) } }
    return fromFreehand(pts, w, fill)
}

private fun fromFreehand(pts: List<Offset>, w: Float, fill: Boolean): Trace {
    val closed = fill || (pts.size > 3 && (pts.first() - pts.last()).getDistance() < maxOf(1.2f, w * 2))
    var nodes = simplify(pts, 0.12f)
    if (closed && nodes.size > 3 && (nodes.first() - nodes.last()).getDistance() < maxOf(1.2f, w * 2)) nodes = nodes.dropLast(1)
    return Trace(nodes.map { Node(it, false) }, closed && nodes.size > 2, w, fill && closed)
}

/** Dessin de démonstration (captures) : une étoile, un cœur, un cercle et un arc courbé par un point ajouté. */
internal fun demoTraces(): List<Trace> = listOf(
    shapeTrace("coeur", Offset(-7f, -7f), Offset(7f, 6f), 1.0f, false),
    shapeTrace("etoile", Offset(-12f, -13.5f), Offset(-6f, -7.5f), 0.8f, true),
    shapeTrace("cercle", Offset(7f, -12f), Offset(11f, -8f), 0.8f, false),
    Trace(listOf(Node(Offset(-10f, 10f), false), Node(Offset(-4f, 13.5f), false), Node(Offset(0f, 8.5f), true), Node(Offset(4f, 13.5f), false), Node(Offset(10f, 10f), false)), false, 0.9f, false),
)

/** Pendentif de démonstration en métal : cercle, étoile pleine dont les pointes touchent le cercle, barre ondulée
 *  courbée par des points — d'un seul tenant (vérifié avec le moteur). */
internal fun demoMetalStrokes(): JSONArray = JSONArray().apply {
    listOf(
        shapeTrace("cercle", Offset(-10f, -10f), Offset(10f, 10f), 1.0f, false),
        shapeTrace("etoile", Offset(-10f, -10f), Offset(10f, 10f), 0.9f, true),
        Trace(listOf(Node(Offset(-10f, 0f), false), Node(Offset(-5f, -2.5f), false), Node(Offset(0f, 0f), true), Node(Offset(5f, 2.5f), false), Node(Offset(10f, 0f), false)), false, 0.9f, false),
    ).forEach { put(toJson(it)) }
}

@Composable
fun DrawScreen(m: EditorModel, demo: String? = null, onDone: () -> Unit) {
    val d0 = m.ring.json().optJSONObject("drawing") ?: JSONObject()
    var traces by remember {
        mutableStateOf(if (demo == "dessin-formes" || demo == "dessin-points") demoTraces() else {
            val a = d0.optJSONArray("strokes") ?: JSONArray(); (0 until a.length()).map { fromJson(a.getJSONObject(it)) }
        })
    }
    val past = remember { mutableStateListOf<List<Trace>>() }
    val future = remember { mutableStateListOf<List<Trace>>() }
    fun commit(next: List<Trace>) { past.add(traces); future.clear(); traces = next }
    var tool by remember { mutableStateOf(when (demo) { "dessin-formes" -> "formes"; "dessin-points" -> "points"; else -> "main" }) }
    var shape by remember { mutableStateOf(if (demo == "dessin-formes") "etoile" else "cercle") }
    var sel by remember { mutableStateOf(if (demo == "dessin-points") 3 else -1) }
    var selNode by remember { mutableStateOf(if (demo == "dessin-points") 1 else -1) }
    var w by remember { mutableStateOf(d0.optDouble("w", 1.0).toFloat()) }
    var fill by remember { mutableStateOf(false) }
    var mirror by remember { mutableStateOf(d0.optBoolean("mirror") && demo != "dessin-formes" && demo != "dessin-points") }
    var profile by remember { mutableStateOf(d0.optString("profile", "rond")) }
    var thick by remember { mutableStateOf(d0.optDouble("thick", 1.0)) }
    var span by remember { mutableStateOf(d0.optDouble("span", 30.0).toFloat()) }   // largeur de la feuille (mm)
    var current by remember { mutableStateOf<Trace?>(null) }                         // tracé en cours (main levée ou forme)

    fun save() {
        val strokes = JSONArray(); traces.forEach { strokes.put(toJson(it)) }
        val d = JSONObject(d0.toString()).put("strokes", strokes).put("w", w.toDouble()).put("mirror", mirror).put("profile", profile).put("thick", thick).put("span", span.toDouble())
        if (!d.has("use")) d.put("use", "pendentif")
        m.edit(m.ring.with("drawing", d))
    }
    fun replaceSel(f: (Trace) -> Trace) { if (sel in traces.indices) commit(traces.mapIndexed { i, t -> if (i == sel) f(t) else t }) }

    Column(Modifier.fillMaxSize().background(C.bg)) {
        TopBar(tr("Dessin"), tr("{0} élément(s) · feuille de {1} mm", traces.size, span.toInt()), onBack = { save(); onDone() }) {
            Row {
                IconBox(Icons.AutoMirrored.Filled.Undo, tr("Annuler"), past.isNotEmpty()) { future.add(traces); traces = past.removeAt(past.size - 1); sel = -1; selNode = -1 }
                IconBox(Icons.AutoMirrored.Filled.Redo, tr("Rétablir"), future.isNotEmpty()) { past.add(traces); traces = future.removeAt(future.size - 1); sel = -1; selNode = -1 }
                IconBox(Icons.Filled.DeleteSweep, tr("Tout effacer"), traces.isNotEmpty()) { commit(emptyList()); sel = -1; selNode = -1 }
            }
        }
        // ---- outils ----
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
            Chips(listOf("main" to tr("✎ Main levée"), "formes" to tr("◯ Formes"), "points" to tr("• Points / courber")), tool) { tool = it; if (it != "points") { sel = -1; selNode = -1 } }
        }
        // ---- feuille ----
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp).aspectRatio(1f).clip(RoundedCornerShape(14.dp)).background(Color(0xFFF4EFE4))
            .pointerInput(span, w, fill, tool, shape) {
                val mmPerPx = { span / size.width }
                fun mm(o: Offset) = Offset((o.x - size.width / 2f) * mmPerPx(), (o.y - size.height / 2f) * mmPerPx())
                awaitEachGesture {
                    val down = awaitFirstDown(); down.consume()
                    val p0 = mm(down.position); val tol = 26f * mmPerPx()
                    when (tool) {
                        "main" -> {
                            val pts = mutableListOf(p0)
                            while (true) {
                                val ev = awaitPointerEvent(); val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                                if (!c.pressed) break
                                if (c.positionChange() != Offset.Zero) { c.consume(); val p = mm(c.position); if ((p - pts.last()).getDistance() > 0.08f) { pts.add(p); current = Trace(pts.map { Node(it, false) }, false, w, fill) } }
                            }
                            if (pts.size >= 2) commit(traces + fromFreehand(pts, w, fill))
                            current = null
                        }
                        "formes" -> {
                            var p1 = p0; var moved = false
                            while (true) {
                                val ev = awaitPointerEvent(); val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                                if (!c.pressed) break
                                if (c.positionChange() != Offset.Zero) { c.consume(); p1 = mm(c.position); if ((p1 - p0).getDistance() > 0.6f) moved = true; if (moved) current = shapeTrace(shape, p0, p1, w, fill) }
                            }
                            // simple toucher : la forme est posée à 10 mm, centrée sur le doigt
                            val t = if (moved) shapeTrace(shape, p0, p1, w, fill) else shapeTrace(shape, p0 - Offset(5f, if (shape == "ligne") 0f else 5f), p0 + Offset(5f, if (shape == "ligne") 0f else 5f), w, fill)
                            commit(traces + t); sel = traces.size - 1; selNode = -1
                            current = null
                        }
                        else -> {
                            // 1) un point du tracé choisi ; 2) la courbe du tracé choisi : nouveau point ; 3) un autre tracé
                            val st = traces.getOrNull(sel)
                            var node = st?.nodes?.indexOfFirst { (it.p - p0).getDistance() < tol } ?: -1
                            var base = traces
                            if (st != null && node < 0) {
                                val seg = nearSegment(st, p0, tol * 0.8f)
                                if (seg != null) {
                                    val nn = st.nodes.toMutableList(); nn.add(seg + 1, Node(p0, false))
                                    past.add(traces); future.clear()
                                    base = traces.mapIndexed { i, t -> if (i == sel) t.copy(nodes = nn) else t }; traces = base
                                    node = seg + 1
                                }
                            } else if (node >= 0) { past.add(traces); future.clear() }
                            if (node < 0) {
                                sel = traces.indexOfLast { t -> nearSegment(t, p0, tol) != null || (t.closed && t.fill && inside(p0, curveOf(t))) }
                                selNode = -1
                            } else {
                                selNode = node
                                while (true) {
                                    val ev = awaitPointerEvent(); val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!c.pressed) break
                                    if (c.positionChange() != Offset.Zero) {
                                        c.consume(); val p = mm(c.position)
                                        traces = traces.mapIndexed { i, t -> if (i == sel) t.copy(nodes = t.nodes.mapIndexed { j, nd -> if (j == node) nd.copy(p = p) else nd }) else t }
                                    }
                                }
                            }
                        }
                    }
                }
            }) {
            Canvas(Modifier.fillMaxSize()) {
                val k = size.width / span
                fun px(p: Offset) = Offset(size.width / 2f + p.x * k, size.height / 2f + p.y * k)
                // quadrillage : 1 mm fin, 5 mm marqué, axe de symétrie au centre
                val n = (span / 2).toInt() + 1
                for (i in -n..n) {
                    val major = i % 5 == 0; val col = if (major) Color(0x33201A10) else Color(0x14201A10)
                    drawLine(col, Offset(size.width / 2f + i * k, 0f), Offset(size.width / 2f + i * k, size.height), if (major) 1.4f else 0.8f)
                    drawLine(col, Offset(0f, size.height / 2f + i * k), Offset(size.width, size.height / 2f + i * k), if (major) 1.4f else 0.8f)
                }
                if (mirror) drawLine(Color(0xFFB8913A), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
                fun drawCurve(pts: List<Offset>, closed: Boolean, tw: Float, tf: Boolean, ghost: Boolean, hi: Boolean) {
                    if (pts.size < 2) return
                    val path = Path().apply { moveTo(px(pts[0]).x, px(pts[0]).y); pts.drop(1).forEach { lineTo(px(it).x, px(it).y) }; if (closed) close() }
                    val metal = if (ghost) Color(0x88B8913A) else if (hi) Color(0xFFD9A93E) else Color(0xFFB8913A)
                    if (tf) drawPath(path, metal.copy(alpha = if (ghost) 0.25f else 0.45f), style = Fill)
                    drawPath(path, metal, style = Stroke(tw * k, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                fun drawTrace(t: Trace, hi: Boolean) {
                    val c = curveOf(t)
                    drawCurve(c, t.closed, t.w, t.fill, false, hi)
                    if (mirror) drawCurve(c.map { Offset(-it.x, it.y) }, t.closed, t.w, t.fill, true, false)
                }
                traces.forEachIndexed { i, t -> drawTrace(t, tool == "points" && i == sel) }
                current?.let { drawTrace(it, false) }
                // poignées des points du tracé choisi : carré = angle, rond = arrondi ; le point actif en or plein
                if (tool == "points") traces.getOrNull(sel)?.let { t ->
                    val c = curveOf(t)
                    drawPath(Path().apply { moveTo(px(c[0]).x, px(c[0]).y); c.drop(1).forEach { lineTo(px(it).x, px(it).y) }; if (t.closed) close() },
                        Color(0xFF3A6EA5), style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
                    t.nodes.forEachIndexed { j, nd ->
                        val q = px(nd.p); val on = j == selNode; val r = if (on) 16f else 11f
                        val fillC = if (on) Color(0xFFE0B54A) else Color.White
                        if (nd.corner) {
                            drawRect(fillC, Offset(q.x - r, q.y - r), androidx.compose.ui.geometry.Size(2 * r, 2 * r))
                            drawRect(Color(0xFF3A6EA5), Offset(q.x - r, q.y - r), androidx.compose.ui.geometry.Size(2 * r, 2 * r), style = Stroke(if (on) 5f else 3f))
                        } else {
                            drawCircle(fillC, r, q); drawCircle(Color(0xFF3A6EA5), r, q, style = Stroke(if (on) 5f else 3f))
                        }
                    }
                }
            }
        }
        // ---- réglages ----
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 10.dp)) {
            val selected = traces.getOrNull(sel)
            when (tool) {
                "main" -> Text(tr("Dessinez au stylet ou au doigt : chaque trait devient un fil de métal. Une forme fermée peut devenir une plaque pleine (« Remplir »). Le trait est ensuite porté par des points, modifiables avec l’outil « Points »."), color = C.text2, fontSize = 12.sp)
                "formes" -> {
                    Text(tr("Choisissez une forme puis tirez un cadre sur la feuille (un simple toucher la pose à 10 mm). Cercle, carré, étoile et hexagone restent réguliers."), color = C.text2, fontSize = 12.sp)
                    Label(tr("Forme")); Chips(SHAPES, shape) { shape = it }
                }
                else -> {
                    Text(if (selected == null) tr("Touchez un élément pour le choisir. Ses points apparaissent : faites-les glisser. Touchez la courbe entre deux points pour en ajouter un et tirez-le pour courber l’élément.")
                        else tr("{0} point(s) · rond = point arrondi, carré = angle. Touchez la courbe pour ajouter un point, puis tirez-le pour courber.", selected.nodes.size), color = C.text2, fontSize = 12.sp)
                    if (selected != null) {
                        val nd = selected.nodes.getOrNull(selNode)
                        Gap(6)
                        Chips(buildList {
                            if (nd != null) { add("angle" to if (nd.corner) tr("Rendre arrondi") else tr("Rendre anguleux")); if (selected.nodes.size > 2) add("suppr" to tr("Supprimer le point")) }
                            add("fermer" to if (selected.closed) tr("Ouvrir la forme") else tr("Fermer la forme"))
                            add("plaque" to if (selected.fill) tr("Fil seulement") else tr("Plaque pleine"))
                            add("tout" to tr("Supprimer l’élément"))
                        }, null) { a ->
                            when (a) {
                                "angle" -> replaceSel { t -> t.copy(nodes = t.nodes.mapIndexed { j, x -> if (j == selNode) x.copy(corner = !x.corner) else x }) }
                                "suppr" -> { replaceSel { t -> t.copy(nodes = t.nodes.filterIndexed { j, _ -> j != selNode }) }; selNode = -1 }
                                "fermer" -> replaceSel { t -> if (t.nodes.size < 3) t else t.copy(closed = !t.closed, fill = t.fill && !t.closed) }
                                "plaque" -> replaceSel { t -> if (t.nodes.size < 3) t else t.copy(fill = !t.fill, closed = true) }
                                "tout" -> { commit(traces.filterIndexed { i, _ -> i != sel }); sel = -1; selNode = -1 }
                            }
                        }
                    }
                }
            }
            Label(tr("Taille de la feuille")); Chips(listOf("15" to tr("15 mm"), "20" to tr("20 mm"), "30" to tr("30 mm"), "45" to tr("45 mm"), "60" to tr("60 mm")), span.toInt().toString()) { span = it.toFloat() }
            if (tool == "points" && selected != null)
                ValueSlider(tr("Épaisseur de l’élément choisi"), selected.w.toDouble(), 0.5..3.0, "mm", step = 0.05) { v -> traces = traces.mapIndexed { i, t -> if (i == sel) t.copy(w = v.toFloat()) else t } }
            else ValueSlider(tr("Épaisseur du trait"), w.toDouble(), 0.5..3.0, "mm", step = 0.05) { w = it.toFloat() }
            if (tool != "points") Toggle(tr("Remplir la forme (plaque)"), fill, tr("Pour le prochain élément : une forme fermée devient une plaque de métal")) { fill = it }
            Toggle(tr("Symétrie gauche ↔ droite"), mirror, tr("Chaque élément est recopié en miroir de l’autre côté de l’axe doré")) { mirror = it }
            Label(tr("Profil du fil")); Chips(listOf("rond" to tr("Rond (fil)"), "plat" to tr("Plat (découpé)")), profile) { profile = it }
            ValueSlider(if (profile == "plat") tr("Épaisseur du métal") else tr("Épaisseur des plaques"), thick, 0.5..3.0, "mm", step = 0.05) { thick = it }
            Gap(10)
            GoldButton(tr("Créer le métal"), enabled = traces.isNotEmpty()) { save(); onDone() }
        }
    }
}

/** Point dans un polygone (règle pair-impair). */
private fun inside(p: Offset, poly: List<Offset>): Boolean {
    var c = false; var j = poly.size - 1
    for (i in poly.indices) {
        val a = poly[i]; val b = poly[j]
        if ((a.y > p.y) != (b.y > p.y) && p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) c = !c
        j = i
    }
    return c
}

private fun round2(v: Float) = Math.round(v * 100) / 100.0

@Composable
private fun IconBox(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(Modifier.size(40.dp).clip(CircleShape).clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, label, tint = if (enabled) Color(0xFFCFCAC0) else Color(0xFF55524C))
    }
}

/** Atelier d'un dessin à plat, étape 1 : retoucher le dessin et le métal des fils. */
@Composable
internal fun DrawingPanel(m: EditorModel, onRedraw: () -> Unit) {
    val d = m.ring.json().optJSONObject("drawing") ?: JSONObject()
    fun set(key: String, v: Any?) = m.edit(m.ring.with("drawing", JSONObject(d.toString()).put(key, v)))
    Text(tr("{0} trait(s). Les traits qui ne se touchent pas apparaissent en rouge : ils doivent se croiser pour former une seule pièce.", d.optJSONArray("strokes")?.length() ?: 0), color = C.text2, fontSize = 12.sp)
    Gap(8); GoldButton(tr("Modifier le dessin"), onClick = onRedraw)
    Label(tr("Profil du fil")); Chips(listOf("rond" to tr("Rond (fil)"), "plat" to tr("Plat (découpé)")), d.optString("profile", "rond")) { set("profile", it) }
    ValueSlider(tr("Épaisseur"), d.optDouble("thick", 1.0), 0.5..3.0, "mm", step = 0.05) { set("thick", it) }
    Toggle(tr("Symétrie gauche ↔ droite"), d.optBoolean("mirror"), null) { set("mirror", it) }
}

/** Étape 2 : ce que devient le dessin — pendentif (bélière), puce, broche ou motif seul. */
@Composable
internal fun AttachPanel(m: EditorModel) {
    val d = m.ring.json().optJSONObject("drawing") ?: JSONObject(); val use = d.optString("use", "pendentif")
    Label(tr("Le dessin devient"))
    Chips(listOf("pendentif" to tr("Pendentif"), "puce" to tr("Boucle (puce)"), "broche" to tr("Broche"), "aucune" to tr("Motif seul")), use) { m.edit(m.ring.with("drawing", JSONObject(d.toString()).put("use", it))) }
    when (use) {
        "pendentif" -> { Gap(6); BailPanel(m) }
        "puce" -> Text(tr("Tige Ø 0,8 × 11 mm sur une pastille soudée au dos ; la poussette est un apprêt du commerce. Une paire : poids et chiffrage à doubler."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        "broche" -> Text(tr("Barrette au dos : deux pastilles soudées et l’épingle. Le fermoir est un apprêt du commerce."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        else -> Text(tr("Le dessin reste un motif seul (à souder sur une autre pièce, ou à imprimer tel quel)."), color = C.text2, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
    }
}
