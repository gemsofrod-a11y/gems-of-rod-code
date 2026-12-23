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
    vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, SCENE_H, dark(tint, 0.58f), dark(tint, 0.46f), dark(tint, 0.64f), dark(tint, 0.84f))
    glow(180f, 84f, 190f, light(tint, 0.05f), 0.70f)
}

/** Barre de métal poli, droite : corps, face éclairée et filet sombre. */
internal fun ScenePen.metalBar(x0: Float, y0: Float, x1: Float, y1: Float, color: Int) {
    fill(rect(x0, y0, x1, y1), dark(color, 0.18f)); val w = x1 - x0; val h = y1 - y0
    if (h > w) { fill(rect(x0 + w * .16f, y0, x0 + w * .46f, y1), light(color, 0.45f)); fill(rect(x0 + w * .24f, y0, x0 + w * .34f, y1), light(color, 0.8f)); fill(rect(x0 + w * .82f, y0, x1, y1), dark(color, 0.5f)) }
    else { fill(rect(x0, y0 + h * .14f, x1, y0 + h * .42f), light(color, 0.45f)); fill(rect(x0, y0 + h * .20f, x1, y0 + h * .30f), light(color, 0.8f)); fill(rect(x0, y0 + h * .82f, x1, y1), dark(color, 0.5f)) }
}

/** Ombre douce sous une pierre posée ou suspendue. */
internal fun ScenePen.shadow(x: Float, y: Float, rx: Float, ry: Float, a: Float = 0.5f) {
    val black = 0xFF shl 24
    for (k in 0..7) fill(oval(x, y, rx * (1.12f - k * 0.11f), ry * (1.25f - k * 0.14f)), fade(black, a * 0.13f))
}

/** Brillant vu de dessus ; [spin] fait courir la lumière sur les facettes. */
internal fun ScenePen.brilliant(cx: Float, cy: Float, r: Float, color: Int, spin: Float, a: Float = 1f) {
    if (r < 1f) return
    fun px(k: Float, d: Float) = cx + (r * d * cos(k * PI / 4)).toFloat()
    fun py(k: Float, d: Float) = cy + (r * d * sin(k * PI / 4)).toFloat()
    fun tone(k: Float, base: Float, contrast: Float = 1f): Int {
        val v = base + contrast * (0.36f * cos((k / 8f - spin) * 2 * PI).toFloat() + 0.24f * cos((k * 3 / 8f + spin * 2) * 2 * PI).toFloat())
        return fade(if (v > 0) light(color, v.coerceAtMost(0.92f)) else dark(color, (-v).coerceAtMost(0.80f)), a)
    }
    val fine = r > 22f
    if (fine) shadow(cx + r * 0.05f, cy + r * 0.93f, r * 0.92f, r * 0.24f, 0.75f * a)
    disc(cx, cy, r * 1.02f, fade(dark(color, 0.55f), a))
    for (i in 0 until 8) {
        val k = i.toFloat()
        // couronne : demi-facettes du rondiste, huit losanges, huit étoiles
        fill(poly(px(k + .5f, .76f), py(k + .5f, .76f), px(k, 1f), py(k, 1f), px(k + .26f, 1.02f), py(k + .26f, 1.02f), px(k + .5f, 1.02f), py(k + .5f, 1.02f)), tone(k * 1.7f + 1, -0.22f))
        fill(poly(px(k + .5f, .76f), py(k + .5f, .76f), px(k + .5f, 1.02f), py(k + .5f, 1.02f), px(k + .74f, 1.02f), py(k + .74f, 1.02f), px(k + 1, 1f), py(k + 1, 1f)), tone(k * 1.7f + 3.4f, -0.10f))
        fill(poly(px(k, .56f), py(k, .56f), px(k - .5f, .76f), py(k - .5f, .76f), px(k, 1f), py(k, 1f)), tone(k + 0.4f, -0.02f))
        fill(poly(px(k, .56f), py(k, .56f), px(k + .5f, .76f), py(k + .5f, .76f), px(k, 1f), py(k, 1f)), tone(k + 2.6f, 0.14f))
        fill(poly(px(k, .56f), py(k, .56f), px(k + .5f, .76f), py(k + .5f, .76f), px(k + 1, .56f), py(k + 1, .56f)), tone(k + 4, 0.30f))
        // culasse vue à travers la table : huit flèches entre des éclats clairs
        fill(poly(cx, cy, px(k, .56f), py(k, .56f), px(k + .5f, .52f), py(k + .5f, .52f)), tone(k * 3, 0.02f))
        fill(poly(cx, cy, px(k + .5f, .52f), py(k + .5f, .52f), px(k + 1, .56f), py(k + 1, .56f)), tone(k * 3 + 4, 0.16f))
        if (fine) {
            fill(poly(cx, cy, px(k + .5f, .20f), py(k + .5f, .20f), px(k + .28f, .50f), py(k + .28f, .50f)), tone(k * 5 + 2, 0.34f, 1.2f))
            fill(poly(px(k, .14f), py(k, .14f), px(k + .13f, .40f), py(k + .13f, .40f), px(k, .54f), py(k, .54f), px(k - .13f, .40f), py(k - .13f, .40f)), fade(dark(color, 0.62f), 0.62f * a))
        }
    }
    if (!fine) return
    // arêtes fines, reflet de la lampe sur la table, éclats de feu qui tournent
    val table = ScenePath(); for (i in 0 until 8) if (i == 0) table.move(px(0f, .56f), py(0f, .56f)) else table.line(px(i.toFloat(), .56f), py(i.toFloat(), .56f)); table.close()
    stroke(table, fade(light(color, 0.85f), 0.55f * a), maxOf(r * 0.010f, 0.5f))
    clip(table) { fill(poly(cx - r * .62f, cy - r * .10f, cx - r * .10f, cy - r * .62f, cx + r * .16f, cy - r * .62f, cx - r * .62f, cy + r * .16f), fade(rgb(0xFFFFFF), 0.16f * a)) }
    for (n in 0 until 6) {
        val k = ((n * 3) % 8).toFloat(); val pulse = sin((spin * 9f + n * 0.31f) * 2 * PI).toFloat()
        if (pulse > 0.2f) fill(poly(px(k, .56f), py(k, .56f), px(k + .5f, .76f), py(k + .5f, .76f), px(k + 1, .56f), py(k + 1, .56f)), fade(FIRE[n % 3], (pulse - 0.2f) * 0.85f * a))
    }
    stroke(oval(cx, cy, r * 1.01f, r * 1.01f), fade(light(color, 0.7f), 0.45f * a), maxOf(r * 0.014f, 0.6f))
}

private val FIRE = intArrayOf(rgb(0xFFE7B0), rgb(0xBFE4FF), rgb(0xFFFFFF))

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
    // reflets internes et table brillante
    fill(poly(cx - r * .97f, cy + r * .05f, cx - r * .62f, cy + r * .05f, cx - r * .06f, cy + r * pavilion * .92f), fade(rgb(0xFFFFFF), 0.13f * a))
    fill(poly(cx + r * .24f, cy + r * .05f, cx + r * .44f, cy + r * .05f, cx + r * .05f, cy + r * pavilion * .86f), fade(rgb(0xFFFFFF), 0.20f * a))
    fill(poly(cx - r * .18f, cy + r * .05f, cx + r * .02f, cy + r * .05f, cx - r * .01f, cy + r * pavilion * .72f), fade(dark(color, 0.6f), 0.30f * a))
    line(cx - r * .55f, cy - r * .33f, cx + r * .55f, cy - r * .33f, fade(rgb(0xFFFFFF), 0.85f * a), 1.6f)
    line(cx - r * .98f, cy + r * .025f, cx + r * .98f, cy + r * .025f, fade(light(color, 0.6f), 0.6f * a), 1.2f)
    stroke(profile(cx, cy, r, pavilion), fade(light(color, 0.6f), 0.7f * a), 1f)
}

/** Cabochon ou galet poli. */
internal fun ScenePen.dome(cx: Float, cy: Float, rx: Float, ry: Float, color: Int, a: Float = 1f) {
    if (rx < 0.5f || ry < 0.5f) return
    val o = oval(cx, cy, rx, ry)
    fill(o, Ink.Radial(cx - rx * 0.3f, cy - ry * 0.4f, rx * 1.5f, intArrayOf(fade(light(color, 0.35f), a), fade(color, a), fade(dark(color, 0.45f), a))))
    if (rx > 14f && a > 0.5f) {
        fill(oval(cx - rx * 0.30f, cy - ry * 0.48f, rx * 0.30f, ry * 0.17f), fade(rgb(0xFFFFFF), 0.34f * a))
        fill(oval(cx - rx * 0.36f, cy - ry * 0.52f, rx * 0.14f, ry * 0.08f), fade(rgb(0xFFFFFF), 0.45f * a))
        stroke(ScenePath().move(cx - rx * .55f, cy + ry * .74f).quad(cx, cy + ry * 1.02f, cx + rx * .55f, cy + ry * .74f), fade(light(color, 0.6f), 0.38f * a), maxOf(ry * 0.035f, 0.7f))
    }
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
