package fr.gemsofrod.encyclopedie.scene

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Des axes de la maille au cristal entier ; même ordre que CrystalSystemsInfo. */
object CrystalScenes {
    private val square = floatArrayOf(-.5f, -.5f, .5f, -.5f, .5f, .5f, -.5f, .5f)
    private val hexagon = FloatArray(12) { val a = PI / 3 * (it / 2); (if (it % 2 == 0) cos(a) else sin(a)).toFloat() * 0.62f }

    // Axes de la maille (longueurs a, b, c et angles α, β, γ), puis forme du cristal :
    // base, demi-hauteur du prisme, hauteur des pointes et largeur en haut des pointes.
    private val systems = listOf(
        System("cristal_cubique", 1f, 1f, 1f, 90f, 90f, 90f, square, square, 0f, .707f, 0f, rgb(0xBFE3EE), intArrayOf(0, 0, 0)),
        System("cristal_quadratique", .85f, .85f, 1.35f, 90f, 90f, 90f, square, square, .62f, .62f, 0f, rgb(0xD98A4A), intArrayOf(0, 0, 1)),
        System("cristal_hexagonal", .95f, .95f, 1.05f, 90f, 90f, 90f, hexagon, hexagon, .85f, .5f, 0f, rgb(0x57C08E), intArrayOf(0, 0, 1)),
        System("cristal_monoclinique", 1.15f, .8f, 1.3f, 90f, 114f, 90f, square, square, .8f, 0f, 1f, rgb(0x3F6FC4), intArrayOf(0, 1, 2)),
        System("cristal_orthorhombique", .75f, 1.1f, 1.4f, 90f, 90f, 90f, square, square, .62f, .38f, .42f, rgb(0xEBB45A), intArrayOf(0, 1, 2)),
        System("cristal_triclinique", 1.15f, .85f, 1.25f, 78f, 112f, 104f, square, square, .8f, 0f, 1f, rgb(0x57B7B4), intArrayOf(0, 1, 2))
    )
    val all = systems.map { s -> ArticleScene(s.id, 3) { t -> s.draw(this, t) } }

    fun byIndex(i: Int) = all[i]

    private class System(
        val id: String, a: Float, b: Float, c: Float, alpha: Float, beta: Float, gamma: Float,
        val cell: FloatArray, val base: FloatArray, val half: Float, val tip: Float, val top: Float, val color: Int, val axis: IntArray
    ) {
        // vecteurs de la maille : x vers la droite, y vers le fond, z vers le haut
        private val va: FloatArray; private val vb: FloatArray; private val vc: FloatArray
        private val hex = cell.size == 12

        init {
            val r = PI.toFloat() / 180f
            va = floatArrayOf(a, 0f, 0f); vb = floatArrayOf(b * cos(gamma * r), b * sin(gamma * r), 0f)
            val cx = cos(beta * r); val cy = (cos(alpha * r) - cos(beta * r) * cos(gamma * r)) / sin(gamma * r)
            vc = floatArrayOf(c * cx, c * cy, c * sqrt(1f - cx * cx - cy * cy))
        }

        private fun at(u: Float, v: Float, w: Float) = if (hex) floatArrayOf(u, v, w * vc[2])
        else floatArrayOf(u * va[0] + v * vb[0] + w * vc[0], v * vb[1] + w * vc[1], w * vc[2])

        private class Face(val depth: Float, val path: ScenePath, val shade: Float)

        fun draw(pen: ScenePen, t: Float) {
            pen.studio()
            val turn = 0.42f + t * 0.52f; val ct = cos(turn); val st = sin(turn)
            val tilt = 0.36f; val cl = cos(tilt); val sl = sin(tilt)
            var zoom = 1f; val cx = 180f; val cy = 106f
            fun turned(p: FloatArray) = floatArrayOf(p[0] * ct - p[1] * st, (p[0] * st + p[1] * ct) * cl - p[2] * sl, p[2] * cl + (p[0] * st + p[1] * ct) * sl)
            fun sx(q: FloatArray) = cx + q[0] * zoom
            fun sy(q: FloatArray) = cy - q[2] * zoom
            fun face(points: List<FloatArray>): Face? {
                val q = points.map(::turned)
                var area = 0f
                for (i in q.indices) { val j = (i + 1) % q.size; area += sx(q[i]) * sy(q[j]) - sx(q[j]) * sy(q[i]) }
                if (kotlin.math.abs(area) < 0.5f) return null
                val ux = q[1][0] - q[0][0]; val uy = q[1][1] - q[0][1]; val uz = q[1][2] - q[0][2]
                val m = q[q.size - 1]
                val wx = m[0] - q[0][0]; val wy = m[1] - q[0][1]; val wz = m[2] - q[0][2]
                var nx = uy * wz - uz * wy; var ny = uz * wx - ux * wz; var nz = ux * wy - uy * wx
                val l = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-6f)
                if (ny > 0) { nx = -nx; ny = -ny; nz = -nz }
                val path = ScenePath()
                q.forEachIndexed { i, p -> if (i == 0) path.move(sx(p), sy(p)) else path.line(sx(p), sy(p)) }
                return Face(q.sumOf { it[1].toDouble() }.toFloat() / q.size, path.close(), (-0.45f * nx - 0.35f * ny + 0.75f * nz) / l)
            }
            fun solid(center: FloatArray, polygon: FloatArray, h: Float, tipH: Float, topK: Float, k: Float): List<Face> {
                val n = polygon.size / 2
                fun p(i: Int, w: Float, m: Float): FloatArray {
                    val q = at(polygon[2 * (i % n)] * m * k, polygon[2 * (i % n) + 1] * m * k, w * k)
                    return floatArrayOf(q[0] + center[0], q[1] + center[1], q[2] + center[2])
                }
                val out = ArrayList<Face?>()
                for (i in 0 until n) {
                    if (h > 0) out += face(listOf(p(i, -h, 1f), p(i + 1, -h, 1f), p(i + 1, h, 1f), p(i, h, 1f)))
                    if (tipH > 0) for (s in floatArrayOf(-1f, 1f)) out += if (topK > 0) face(listOf(p(i, s * h, 1f), p(i + 1, s * h, 1f), p(i + 1, s * (h + tipH), topK), p(i, s * (h + tipH), topK)))
                    else face(listOf(p(i, s * h, 1f), p(i + 1, s * h, 1f), p(0, s * (h + tipH), 0f)))
                }
                if (topK > 0 || tipH == 0f) for (s in floatArrayOf(-1f, 1f)) out += face(List(n) { p(it, s * (h + tipH), if (tipH == 0f) 1f else topK) })
                return out.filterNotNull()
            }

            val single = 1f - ease(t, 0.95f, 1.25f)
            val stack = ease(t, 0.95f, 1.2f) * (1f - ease(t, 2.35f, 2.8f))
            val crystal = ease(t, 2.05f, 2.7f)
            zoom = lerp(80f, 30f, ease(t, 0.9f, 1.4f))

            // étape 1 : une maille, ses axes (mêmes couleurs = mêmes longueurs)
            if (single > 0f) {
                val open = ease(t, 0.05f, 0.5f)
                val origin = at(0f, 0f, 0f)
                solid(origin, cell, .5f, 0f, 1f, 1f).sortedByDescending { it.depth }.forEach {
                    pen.fill(it.path, fade(light(color, 0.1f + 0.2f * it.shade.coerceAtLeast(0f)), 0.17f * single)); pen.stroke(it.path, fade(IVORY, 0.75f * single), 1.1f)
                }
                val tones = intArrayOf(GOLD, rgb(0xE77B8C), rgb(0x7CC7E8))
                val ends = if (hex) listOf(0 to at(.62f, 0f, 0f), 0 to at(-.31f, .537f, 0f), 0 to at(-.31f, -.537f, 0f), 1 to at(0f, 0f, .5f))
                else listOf(axis[0] to at(.5f, 0f, 0f), axis[1] to at(0f, .5f, 0f), axis[2] to at(0f, 0f, .5f))
                ends.forEach { (tone, e) ->
                    val q = turned(floatArrayOf(e[0] * 1.45f * open, e[1] * 1.45f * open, e[2] * 1.45f * open)); val o = turned(origin)
                    pen.arrow(sx(o), sy(o), sx(q), sy(q), fade(tones[tone], single), 4.2f)
                    if (!hex) { val m = turned(floatArrayOf(-e[0] * open, -e[1] * open, -e[2] * open)); pen.line(sx(o), sy(o), sx(m), sy(m), fade(tones[tone], 0.6f * single), 1.6f) }
                }
                val n = cell.size / 2
                for (i in 0 until n) for (s in floatArrayOf(-.5f, .5f)) {
                    val q = turned(at(cell[2 * i], cell[2 * i + 1], s))
                    pen.disc(sx(q), sy(q), 5.2f, fade(dark(color, 0.3f), single)); pen.disc(sx(q) - 1f, sy(q) - 1.2f, 3f, fade(light(color, 0.45f), single))
                }
            }
            // étape 2 : la même maille, répétée dans les trois sens
            if (stack > 0f) {
                val cells = ArrayList<Triple<Float, FloatArray, Float>>()
                if (hex) {
                    val s3 = 0.62f * sqrt(3f)
                    for (k in -1..1) for (i in 0..6) {
                        val x = if (i == 0) 0f else (s3 * cos(PI / 3 * i + PI / 6)).toFloat(); val y = if (i == 0) 0f else (s3 * sin(PI / 3 * i + PI / 6)).toFloat()
                        cells += Triple(0f, at(x, y, k.toFloat()), (k + 1) * 7f + i)
                    }
                } else for (k in -1..1) for (j in -1..1) for (i in -1..1) cells += Triple(0f, at(i.toFloat(), j.toFloat(), k.toFloat()), (if (i == 0 && j == 0 && k == 0) 0f else (k + 1) * 9f + (j + 1) * 3f + i + 1f))
                val total = cells.size.toFloat()
                cells.sortedByDescending { turned(it.second)[1] }.forEach { (_, c, order) ->
                    val u = ease(t, 1.05f + 0.62f * order / total, 1.2f + 0.62f * order / total)
                    if (u > 0.02f) solid(c, cell, .5f, 0f, 1f, 0.94f * u).sortedByDescending { it.depth }.takeLast(if (hex) 4 else 3).forEach {
                        pen.fill(it.path, fade(shaded(it.shade), 0.92f * stack)); pen.stroke(it.path, fade(dark(color, 0.55f), 0.6f * stack), 0.6f)
                    }
                }
            }
            // étape 3 : le cristal
            if (crystal > 0f) {
                zoom *= lerp(0.9f, 1f, crystal)
                val k = minOf(3.9f, 88f / (30f * ((half + tip) * vc[2] * 0.94f + 0.22f)))
                pen.glow(cx, cy, 110f, color, 0.35f * crystal)
                val faces = solid(at(0f, 0f, 0f), base, half, tip, top, k).sortedByDescending { it.depth }
                faces.forEach { pen.fill(it.path, fade(shaded(it.shade), 0.55f * crystal)) }
                faces.takeLast((faces.size + 1) / 2).forEach { pen.fill(it.path, fade(shaded(it.shade), 0.6f * crystal)); pen.stroke(it.path, fade(light(color, 0.75f), 0.8f * crystal), 1f) }
                pen.sparkle(158f, 72f, 10f, maxOf(0f, wave((t - 2.5f) * 1.5f)))
            }
        }

        private fun shaded(s: Float) = if (s > 0) light(color, 0.55f * s) else dark(color, -0.6f * s)
    }
}
