package fr.gemsofrod.encyclopedie.scene

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Fond sombre et pierres taillées, communs aux scènes d'atelier et de laboratoire.

internal val GOLD = rgb(0xD6B872)
internal val IVORY = rgb(0xEAE2CE)
internal val RUBY = rgb(0xC8143C)
internal val EMERALD = rgb(0x1F9A5E)
internal val SAPPHIRE = rgb(0x2450B8)
internal val STEEL = rgb(0x8C9A9B)

internal fun ScenePen.studio(tint: Int = rgb(0x35503F)) {
    vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, SCENE_H, dark(tint, 0.35f), dark(tint, 0.72f))
    glow(180f, 100f, 170f, tint, 0.55f)
}

/** Brillant vu de dessus ; [spin] fait courir la lumière sur les facettes. */
internal fun ScenePen.brilliant(cx: Float, cy: Float, r: Float, color: Int, spin: Float, a: Float = 1f) {
    fun px(k: Float, d: Float) = cx + (r * d * cos(k * PI / 4)).toFloat()
    fun py(k: Float, d: Float) = cy + (r * d * sin(k * PI / 4)).toFloat()
    fun tone(k: Float, base: Float): Int {
        val v = base + 0.34f * cos((k / 8f - spin) * 2 * PI).toFloat() + 0.16f * cos((k * 3 / 8f + spin * 2) * 2 * PI).toFloat()
        return fade(if (v > 0) light(color, v.coerceAtMost(0.85f)) else dark(color, (-v).coerceAtMost(0.7f)), a)
    }
    for (i in 0 until 8) {
        val k = i.toFloat()
        fill(poly(px(k + .5f, .74f), py(k + .5f, .74f), px(k, 1f), py(k, 1f), px(k + .26f, 1.02f), py(k + .26f, 1.02f), px(k + .5f, 1.02f), py(k + .5f, 1.02f)), tone(k * 1.7f + 1, -0.12f))
        fill(poly(px(k + .5f, .74f), py(k + .5f, .74f), px(k + .5f, 1.02f), py(k + .5f, 1.02f), px(k + .74f, 1.02f), py(k + .74f, 1.02f), px(k + 1, 1f), py(k + 1, 1f)), tone(k * 1.7f + 3, -0.06f))
        fill(poly(px(k, .54f), py(k, .54f), px(k - .5f, .74f), py(k - .5f, .74f), px(k, 1f), py(k, 1f), px(k + .5f, .74f), py(k + .5f, .74f)), tone(k, 0.10f))
        fill(poly(px(k, .54f), py(k, .54f), px(k + .5f, .74f), py(k + .5f, .74f), px(k + 1, .54f), py(k + 1, .54f)), tone(k + 4, 0.26f))
        fill(poly(cx, cy, px(k, .54f), py(k, .54f), px(k + .5f, .5f), py(k + .5f, .5f)), tone(k * 3, 0.04f))
        fill(poly(cx, cy, px(k + .5f, .5f), py(k + .5f, .5f), px(k + 1, .54f), py(k + 1, .54f)), tone(k * 3 + 4, 0.18f))
    }
}

/** Contour du brillant de profil ; la table est en haut. */
internal fun profile(cx: Float, cy: Float, r: Float, pavilion: Float = 0.86f) =
    poly(cx - r * .55f, cy - r * .33f, cx + r * .55f, cy - r * .33f, cx + r, cy, cx + r * .97f, cy + r * .05f, cx, cy + r * pavilion, cx - r * .97f, cy + r * .05f, cx - r, cy)

/** Brillant de profil. */
internal fun ScenePen.sideGem(cx: Float, cy: Float, r: Float, color: Int, pavilion: Float = 0.86f, a: Float = 1f) {
    fill(profile(cx, cy, r, pavilion), fade(color, a))
    val e = floatArrayOf(-0.97f, -0.45f, 0.1f, 0.6f, 0.97f)
    val s = floatArrayOf(0.25f, -0.10f, 0.32f, -0.28f)
    for (i in 0..3) fill(poly(cx + e[i] * r, cy + r * .05f, cx + e[i + 1] * r, cy + r * .05f, cx, cy + r * pavilion), fade(if (s[i] > 0) light(color, s[i]) else dark(color, -s[i]), a))
    val tb = floatArrayOf(-0.55f, -0.18f, 0.22f, 0.55f); val g = floatArrayOf(-1f, -0.4f, 0.35f, 1f); val c = floatArrayOf(0.15f, 0.5f, -0.12f)
    for (i in 0..2) fill(poly(cx + tb[i] * r, cy - r * .33f, cx + tb[i + 1] * r, cy - r * .33f, cx + g[i + 1] * r, cy, cx + g[i] * r, cy), fade(if (c[i] > 0) light(color, c[i]) else dark(color, -c[i]), a))
    stroke(profile(cx, cy, r, pavilion), fade(light(color, 0.6f), 0.7f * a), 1f)
}

/** Cabochon ou galet poli. */
internal fun ScenePen.dome(cx: Float, cy: Float, rx: Float, ry: Float, color: Int, a: Float = 1f) {
    if (rx < 0.5f || ry < 0.5f) return
    val o = oval(cx, cy, rx, ry)
    fill(o, Ink.Radial(cx - rx * 0.3f, cy - ry * 0.4f, rx * 1.5f, intArrayOf(fade(light(color, 0.35f), a), fade(color, a), fade(dark(color, 0.45f), a))))
}

/** Rai lumineux : trait large et doux, cœur clair. */
internal fun ScenePen.ray(x0: Float, y0: Float, x1: Float, y1: Float, color: Int, a: Float, u: Float = 1f, width: Float = 2f) {
    if (a <= 0.01f || u <= 0f) return
    val x = lerp(x0, x1, u.coerceAtMost(1f)); val y = lerp(y0, y1, u.coerceAtMost(1f))
    line(x0, y0, x, y, fade(color, 0.28f * a), width * 3.2f)
    line(x0, y0, x, y, fade(light(color, 0.45f), a), width)
}

/** Fissure en ligne brisée. */
internal fun crack(vararg v: Float) = ScenePath().apply { for (i in v.indices step 2) if (i == 0) move(v[0], v[1]) else line(v[i], v[i + 1]) }

/** Partie [u] (0 à 1) d'une ligne brisée, pour la voir s'avancer. */
internal fun partOf(v: FloatArray, u: Float): ScenePath {
    val p = ScenePath().move(v[0], v[1]); val n = v.size / 2 - 1; val end = u.coerceIn(0f, 1f) * n
    for (i in 1..n) {
        if (end >= i) p.line(v[2 * i], v[2 * i + 1])
        else { val k = end - (i - 1); if (k > 0) p.line(lerp(v[2 * i - 2], v[2 * i], k), lerp(v[2 * i - 1], v[2 * i + 1], k)); break }
    }
    return p
}
