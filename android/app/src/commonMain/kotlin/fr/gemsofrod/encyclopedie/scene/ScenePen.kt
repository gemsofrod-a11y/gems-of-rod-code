package fr.gemsofrod.encyclopedie.scene

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Petit moteur de dessin des animations d'articles. Les scènes sont écrites une
 * seule fois, sans rien d'Android, dans un cadre de [SCENE_W] × [SCENE_H] : l'écran
 * les peint avec Compose, et un simple programme peut les filmer pour les relire.
 */
const val SCENE_W = 360f
const val SCENE_H = 210f

/** Tracé : points et courbes, dans l'ordre où ils ont été posés. */
class ScenePath {
    var ops = ByteArray(32); private set
    var pts = FloatArray(96); private set
    var opCount = 0; private set
    var ptCount = 0; private set

    private fun add(op: Byte, vararg v: Float) {
        if (opCount == ops.size) ops = ops.copyOf(opCount * 2)
        if (ptCount + v.size > pts.size) pts = pts.copyOf(pts.size * 2)
        ops[opCount++] = op
        v.forEach { pts[ptCount++] = it }
    }

    fun move(x: Float, y: Float) = apply { add(MOVE, x, y) }
    fun line(x: Float, y: Float) = apply { add(LINE, x, y) }
    fun quad(cx: Float, cy: Float, x: Float, y: Float) = apply { add(QUAD, cx, cy, x, y) }
    fun cubic(ax: Float, ay: Float, bx: Float, by: Float, x: Float, y: Float) = apply { add(CUBIC, ax, ay, bx, by, x, y) }
    fun close() = apply { add(CLOSE) }

    companion object {
        const val MOVE: Byte = 0
        const val LINE: Byte = 1
        const val QUAD: Byte = 2
        const val CUBIC: Byte = 3
        const val CLOSE: Byte = 4
    }
}

/** Couleur unie, dégradé droit ou halo. Couleurs en ARGB. */
sealed class Ink {
    class Flat(val color: Int) : Ink()
    class Linear(val x0: Float, val y0: Float, val x1: Float, val y1: Float, val colors: IntArray) : Ink()
    class Radial(val x: Float, val y: Float, val r: Float, val colors: IntArray) : Ink()
}

/** Dégradés : 3 couleurs au plus. À 4, un fond animé arrêtait le moteur graphique du simulateur. */
interface ScenePen {
    fun fill(path: ScenePath, ink: Ink)
    fun stroke(path: ScenePath, color: Int, width: Float)
    fun disc(x: Float, y: Float, r: Float, color: Int)
    fun clip(path: ScenePath, draw: () -> Unit)
}

/** Une animation : [steps] étapes ; [draw] reçoit le temps en étapes, de 0 à [steps]. */
class ArticleScene(val id: String, val steps: Int, private val content: ScenePen.(Float) -> Unit) {
    fun draw(pen: ScenePen, t: Float) {
        pen.content(t)
        pen.finish()
    }
}

/** Finition commune : coins assombris et léger reflet en haut, comme une image sous verre. */
private fun ScenePen.finish() {
    val dark = 0xFF shl 24
    fill(frame, Ink.Radial(180f, 98f, 235f, intArrayOf(0, fade(dark, 0.05f), fade(dark, 0.52f))))
    fill(gloss, Ink.Linear(0f, 0f, 0f, 46f, intArrayOf(fade(rgb(0xFFFFFF), 0.045f), fade(rgb(0xFFFFFF), 0f))))
}

private val frame = rect(0f, 0f, SCENE_W, SCENE_H)
private val gloss = rect(0f, 0f, SCENE_W, 46f)

// ---- temps -------------------------------------------------------------------------------

/** 0 avant [a], 1 après [b], en douceur entre les deux. */
internal fun ease(t: Float, a: Float, b: Float): Float {
    val u = ((t - a) / (b - a)).coerceIn(0f, 1f)
    return u * u * (3f - 2f * u)
}

/** Apparaît entre [a] et [b], disparaît entre [c] et [d]. */
internal fun during(t: Float, a: Float, b: Float, c: Float, d: Float) = ease(t, a, b) * (1f - ease(t, c, d))

internal fun lerp(a: Float, b: Float, u: Float) = a + (b - a) * u

internal fun wave(v: Float) = sin(v * 2.0 * PI).toFloat()

// ---- couleurs ----------------------------------------------------------------------------

internal fun rgb(v: Int): Int = v or (0xFF shl 24)

internal fun fade(color: Int, a: Float): Int {
    val alpha = ((color ushr 24) * a.coerceIn(0f, 1f)).toInt()
    return (color and 0xFFFFFF) or (alpha shl 24)
}

internal fun mix(a: Int, b: Int, u: Float): Int {
    val v = u.coerceIn(0f, 1f)
    fun part(shift: Int): Int {
        val x = (a ushr shift) and 255; val y = (b ushr shift) and 255
        return (x + (y - x) * v).toInt() shl shift
    }
    return part(24) or part(16) or part(8) or part(0)
}

internal fun light(c: Int, u: Float) = mix(c, (c and (0xFF shl 24)) or 0xFFFFFF, u)
internal fun dark(c: Int, u: Float) = mix(c, c and (0xFF shl 24), u)

// ---- hasard toujours identique ------------------------------------------------------------

internal class Dice(private var seed: Int) {
    fun next(): Float {
        seed = seed * 1103515245 + 12345
        return ((seed ushr 8) and 0xFFFF) / 65536f
    }
    fun range(a: Float, b: Float) = a + (b - a) * next()
}

// ---- formes ------------------------------------------------------------------------------

internal fun rect(x0: Float, y0: Float, x1: Float, y1: Float) =
    ScenePath().move(x0, y0).line(x1, y0).line(x1, y1).line(x0, y1).close()

internal fun poly(vararg v: Float) = ScenePath().apply {
    for (i in v.indices step 2) if (i == 0) move(v[0], v[1]) else line(v[i], v[i + 1])
    close()
}

internal fun segment(x0: Float, y0: Float, x1: Float, y1: Float) = ScenePath().move(x0, y0).line(x1, y1)

private const val K = 0.5523f

internal fun oval(x: Float, y: Float, rx: Float, ry: Float) = ScenePath()
    .move(x + rx, y)
    .cubic(x + rx, y + ry * K, x + rx * K, y + ry, x, y + ry)
    .cubic(x - rx * K, y + ry, x - rx, y + ry * K, x - rx, y)
    .cubic(x - rx, y - ry * K, x - rx * K, y - ry, x, y - ry)
    .cubic(x + rx * K, y - ry, x + rx, y - ry * K, x + rx, y)
    .close()

/** Contour irrégulier et souple : une poche, une bulle de magma. */
internal fun blob(x: Float, y: Float, rx: Float, ry: Float, seed: Int, rough: Float = 0.12f, count: Int = 14): ScenePath {
    val dice = Dice(seed)
    val px = FloatArray(count); val py = FloatArray(count)
    for (i in 0 until count) {
        val a = 2.0 * PI * i / count
        val k = 1f + dice.range(-rough, rough)
        px[i] = x + (rx * k * cos(a)).toFloat(); py[i] = y + (ry * k * sin(a)).toFloat()
    }
    val path = ScenePath().move((px[count - 1] + px[0]) / 2, (py[count - 1] + py[0]) / 2)
    for (i in 0 until count) {
        val n = (i + 1) % count
        path.quad(px[i], py[i], (px[i] + px[n]) / 2, (py[i] + py[n]) / 2)
    }
    return path.close()
}

internal fun ScenePen.fill(path: ScenePath, color: Int) {
    if (color ushr 24 != 0) fill(path, Ink.Flat(color))
}

internal fun ScenePen.line(x0: Float, y0: Float, x1: Float, y1: Float, color: Int, width: Float) =
    stroke(segment(x0, y0, x1, y1), color, width)

internal fun ScenePen.vertical(path: ScenePath, y0: Float, y1: Float, vararg colors: Int) =
    fill(path, Ink.Linear(0f, y0, 0f, y1, colors))

internal fun ScenePen.glow(x: Float, y: Float, r: Float, color: Int, a: Float = 1f) {
    if (a > 0.01f && r > 0.5f) fill(oval(x, y, r, r), Ink.Radial(x, y, r, intArrayOf(fade(color, a), fade(color, 0f))))
}

/** Éclat à quatre branches. */
internal fun ScenePen.sparkle(x: Float, y: Float, r: Float, a: Float) {
    if (a <= 0.02f) return
    val k = r * 0.12f
    fill(poly(x, y - r, x + k, y - k, x + r, y, x + k, y + k, x, y + r, x - k, y + k, x - r, y, x - k, y - k), fade(rgb(0xFFFFFF), a))
}

/** Flèche pleine, de (x0, y0) vers (x1, y1). */
internal fun ScenePen.arrow(x0: Float, y0: Float, x1: Float, y1: Float, color: Int, width: Float) {
    val dx = x1 - x0; val dy = y1 - y0
    val len = kotlin.math.sqrt(dx * dx + dy * dy)
    if (len < 1f || color ushr 24 == 0) return
    val ux = dx / len; val uy = dy / len
    val head = min(width * 2.4f, len * 0.7f); val w = width / 2; val h = width * 1.35f
    val bx = x1 - ux * head; val by = y1 - uy * head
    fill(poly(
        x0 - uy * w, y0 + ux * w, bx - uy * w, by + ux * w, bx - uy * h, by + ux * h, x1, y1,
        bx + uy * h, by - ux * h, bx + uy * w, by - ux * w, x0 + uy * w, y0 - ux * w
    ), color)
}

/** Cristal en prisme à pointe, qui pousse depuis sa base ; [angle] en degrés, 0 = vers le haut. */
internal fun ScenePen.prism(x: Float, y: Float, length: Float, width: Float, angle: Float, color: Int, flat: Boolean = false, a: Float = 1f) {
    if (length < 0.6f || width < 0.4f) return
    val r = angle * PI.toFloat() / 180f
    val ux = sin(r); val uy = -cos(r); val vx = cos(r); val vy = sin(r)
    fun px(s: Float, l: Float) = x + vx * s * width / 2 + ux * l
    fun py(s: Float, l: Float) = y + vy * s * width / 2 + uy * l
    fun quad(s0: Float, s1: Float, l0: Float, l1: Float, tone: Int, alpha: Float) =
        fill(poly(px(s0, l0), py(s0, l0), px(s1, l0), py(s1, l0), px(s1, l1), py(s1, l1), px(s0, l1), py(s0, l1)), fade(tone, alpha * a))
    val shoulder = if (flat) length - width * 0.10f else maxOf(length - width * 0.75f, length * 0.35f)
    val edges = floatArrayOf(-1f, -0.42f, 0.38f, 1f)
    val tones = intArrayOf(dark(color, 0.38f), light(color, 0.14f), dark(color, 0.16f))
    val white = rgb(0xFFFFFF)
    for (i in 0..2) {
        quad(edges[i], edges[i + 1], 0f, shoulder, tones[i], 1f)
        if (!flat) fill(poly(px(edges[i], shoulder), py(edges[i], shoulder), px(edges[i + 1], shoulder), py(edges[i + 1], shoulder), px(0.06f, length), py(0.06f, length)), fade(light(tones[i], 0.30f), a))
    }
    // matière : pied plus sombre, cœur éclairé, voile interne et liseré de lumière
    quad(-1f, 1f, 0f, shoulder * 0.24f, dark(color, 0.75f), 0.30f)
    quad(-1f, 1f, 0f, shoulder * 0.10f, dark(color, 0.75f), 0.30f)
    quad(-0.42f, 0.38f, shoulder * 0.42f, shoulder, light(color, 0.75f), 0.20f)
    fill(poly(px(-0.42f, shoulder * 0.30f), py(-0.42f, shoulder * 0.30f), px(0.38f, shoulder * 0.52f), py(0.38f, shoulder * 0.52f), px(0.38f, shoulder * 0.60f), py(0.38f, shoulder * 0.60f), px(-0.42f, shoulder * 0.36f), py(-0.42f, shoulder * 0.36f)), fade(white, 0.16f * a))
    if (flat) fill(poly(px(-1f, shoulder), py(-1f, shoulder), px(-0.42f, length), py(-0.42f, length), px(0.38f, length), py(0.38f, length), px(1f, shoulder), py(1f, shoulder)), fade(light(color, 0.58f), a))
    quad(-0.34f, -0.20f, shoulder * 0.10f, shoulder * 0.94f, white, 0.36f)
    quad(0.80f, 0.88f, shoulder * 0.20f, shoulder * 0.90f, white, 0.20f)
    val thin = maxOf(width * 0.035f, 0.45f)
    for (e in floatArrayOf(-0.42f, 0.38f)) line(px(e, 0f), py(e, 0f), px(e, shoulder), py(e, shoulder), fade(light(color, 0.7f), 0.55f * a), thin)
    line(px(-1f, shoulder), py(-1f, shoulder), px(1f, shoulder), py(1f, shoulder), fade(light(color, 0.8f), 0.55f * a), thin)
}

/** Octaèdre : le cristal brut du diamant. */
internal fun ScenePen.octahedron(x: Float, y: Float, r: Float, color: Int, a: Float = 1f) {
    if (r < 0.4f || a <= 0f) return
    val w = r * 0.86f; val n = r * 0.14f; val mx = x - r * 0.18f; val my = y + n; val sy = y + n * 0.2f
    fill(poly(x, y - r, x - w, sy, mx, my), fade(light(color, 0.62f), a))
    fill(poly(x, y - r, x + w, sy, mx, my), fade(light(color, 0.12f), a))
    fill(poly(x, y + r, x - w, sy, mx, my), fade(dark(color, 0.16f), a))
    fill(poly(x, y + r, x + w, sy, mx, my), fade(dark(color, 0.46f), a))
    if (r < 9f) return
    // reflets du fond vus à travers, triangles de croissance et arêtes brillantes
    fill(poly(x, y - r, mx + r * .10f, my, x + r * .34f, y + n * .7f), fade(rgb(0xFFFFFF), 0.38f * a))
    fill(poly(x, y + r, mx - r * .22f, my - r * .01f, mx + r * .08f, my), fade(rgb(0xFFFFFF), 0.30f * a))
    fill(poly(x, y + r, x + w * .62f, y + n * .45f, x + w * .86f, y + n * .3f), fade(light(color, 0.5f), 0.32f * a))
    for (k in 0..2) { val u = 0.34f + k * 0.17f; val cx = lerp(x, x - w * .55f, u); val cy = lerp(y - r, y + n * .5f, u); val h = r * (0.05f + 0.018f * k); stroke(poly(cx, cy + h, cx - h, cy - h * .7f, cx + h, cy - h * .7f), fade(dark(color, 0.35f), 0.45f * a), 0.7f) }
    val edge = fade(rgb(0xFFFFFF), 0.75f * a)
    stroke(poly(x, y - r, x + w, sy, x, y + r, x - w, sy), edge, 1f)
    for (p in arrayOf(floatArrayOf(x, y - r), floatArrayOf(x, y + r), floatArrayOf(x - w, sy), floatArrayOf(x + w, sy))) line(mx, my, p[0], p[1], edge, 0.8f)
}

/** Grenat ou rubis dans sa roche : polygone à facettes. */
internal fun ScenePen.facetedGrain(x: Float, y: Float, r: Float, color: Int, sides: Int = 6, turn: Float = 0f, a: Float = 1f) {
    if (r < 0.4f || a <= 0f) return
    fun vx(i: Float, k: Float) = x + r * k * cos(turn + 2.0 * PI * i / sides).toFloat()
    fun vy(i: Float, k: Float) = y + r * k * sin(turn + 2.0 * PI * i / sides).toFloat()
    val fine = r > 6f
    if (r > 12f) disc(x + r * 0.06f, y + r * 0.10f, r * 1.04f, fade(0xFF shl 24, 0.28f * a))
    for (n in 0 until sides) {
        val i = n.toFloat(); val up = -sin(turn + 2.0 * PI * (i + 0.5) / sides).toFloat()
        val tone = if (up > 0) light(color, up * 0.42f) else dark(color, -up * 0.52f)
        fill(poly(vx(i, 1f), vy(i, 1f), vx(i + 1, 1f), vy(i + 1, 1f), vx(i + 1, 0.55f), vy(i + 1, 0.55f), vx(i, 0.55f), vy(i, 0.55f)), fade(tone, a))
        if (fine) fill(poly(vx(i, 1f), vy(i, 1f), vx(i + 0.5f, 0.86f), vy(i + 0.5f, 0.86f), vx(i, 0.55f), vy(i, 0.55f)), fade(if (n % 2 == 0) light(tone, 0.28f) else dark(tone, 0.24f), 0.75f * a))
    }
    val top = ScenePath()
    for (n in 0 until sides) if (n == 0) top.move(vx(0f, 0.56f), vy(0f, 0.56f)) else top.line(vx(n.toFloat(), 0.56f), vy(n.toFloat(), 0.56f))
    fill(top.close(), fade(light(color, 0.12f), a))
    if (!fine) return
    for (n in 0 until sides) if (n % 2 == 0) fill(poly(x, y, vx(n.toFloat(), 0.55f), vy(n.toFloat(), 0.55f), vx(n + 0.6f, 0.50f), vy(n + 0.6f, 0.50f)), fade(light(color, 0.55f), 0.42f * a))
    stroke(top, fade(light(color, 0.75f), 0.7f * a), maxOf(r * 0.03f, 0.5f))
}

/** Mosaïque de grains serrés, comme une lame de granite : chaque grain pousse depuis son germe. */
internal class Mosaic(x0: Float, y0: Float, x1: Float, y1: Float, count: Int, seed: Int, private val tones: IntArray) {
    private class Grain(val x: Float, val y: Float, val pts: FloatArray, val tone: Int)

    private val grains: List<Grain>
    private val reach = kotlin.math.sqrt((x1 - x0) * (y1 - y0) / count)

    init {
        val dice = Dice(seed)
        // Germes écartés les uns des autres : parmi quelques tirages, on garde le plus isolé.
        val sx = ArrayList<Float>(); val sy = ArrayList<Float>()
        repeat(count) {
            var bx = 0f; var by = 0f; var best = -1f
            repeat(8) {
                val x = dice.range(x0, x1); val y = dice.range(y0, y1)
                var d = Float.MAX_VALUE
                for (i in sx.indices) d = min(d, (sx[i] - x) * (sx[i] - x) + (sy[i] - y) * (sy[i] - y))
                if (d > best) { best = d; bx = x; by = y }
            }
            sx.add(bx); sy.add(by)
        }
        grains = sx.indices.map { i ->
            var p = floatArrayOf(x0, y0, x1, y0, x1, y1, x0, y1)
            for (j in sx.indices) if (j != i) p = cut(p, (sx[i] + sx[j]) / 2, (sy[i] + sy[j]) / 2, sx[j] - sx[i], sy[j] - sy[i])
            val base = tones[(dice.next() * tones.size).toInt()]
            Grain(sx[i], sy[i], p, if (dice.next() < 0.5f) light(base, dice.next() * 0.12f) else dark(base, dice.next() * 0.12f))
        }
    }

    private fun cut(p: FloatArray, mx: Float, my: Float, nx: Float, ny: Float): FloatArray {
        val out = ArrayList<Float>(p.size + 2)
        val n = p.size / 2
        for (i in 0 until n) {
            val ax = p[2 * i]; val ay = p[2 * i + 1]
            val bx = p[2 * ((i + 1) % n)]; val by = p[2 * ((i + 1) % n) + 1]
            val da = (ax - mx) * nx + (ay - my) * ny; val db = (bx - mx) * nx + (by - my) * ny
            if (da <= 0) { out.add(ax); out.add(ay) }
            if ((da < 0) != (db < 0) && da != db) { val u = da / (da - db); out.add(ax + (bx - ax) * u); out.add(ay + (by - ay) * u) }
        }
        return out.toFloatArray()
    }

    /** [grown] : taille de chaque grain, 0 à 1, selon la position de son germe. */
    fun draw(pen: ScenePen, a: Float = 1f, grown: (Float, Float) -> Float) = grains.forEach { g ->
        val k = grown(g.x, g.y) * 0.965f
        if (k > 0.02f) {
            val path = ScenePath()
            for (i in g.pts.indices step 2) {
                val x = g.x + (g.pts[i] - g.x) * k; val y = g.y + (g.pts[i + 1] - g.y) * k
                if (i == 0) path.move(x, y) else path.line(x, y)
            }
            pen.fill(path.close(), fade(dark(g.tone, 0.20f), a))
            // face éclairée, décalée vers la lumière : le grain prend du relief
            val lit = ScenePath(); val m = k * 0.80f; val dx = -k * reach * 0.05f; val dy = -k * reach * 0.07f
            for (i in g.pts.indices step 2) {
                val x = g.x + (g.pts[i] - g.x) * m + dx; val y = g.y + (g.pts[i + 1] - g.y) * m + dy
                if (i == 0) lit.move(x, y) else lit.line(x, y)
            }
            pen.fill(lit.close(), fade(light(g.tone, 0.10f), a))
        }
    }
}
