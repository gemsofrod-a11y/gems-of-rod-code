package fr.gemsofrod.encyclopedie.scene

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// Matières de décor communes : roche, lave, ciel, mer. Tout est tiré au hasard mais toujours pareil.

/** Une couche de roche : liseré éclairé en haut, ombre dessous, cailloux et veines. */
internal fun ScenePen.rockTexture(top: (Float) -> Float, depth: Float, color: Int, seed: Int, a: Float = 1f, count: Int = 26) {
    if (a <= 0.02f || depth < 3f) return
    val edge = ScenePath().move(0f, top(0f) + 0.8f); for (k in 1..24) edge.line(k * 15f, top(k * 15f) + 0.8f)
    stroke(edge, fade(light(color, 0.45f), 0.55f * a), 1.3f)
    val under = ScenePath().move(0f, top(0f) + 3.2f); for (k in 1..24) under.line(k * 15f, top(k * 15f) + 3.2f)
    stroke(under, fade(dark(color, 0.6f), 0.28f * a), 3.4f)
    val d = Dice(seed)
    for (n in 0 until count) {
        val x = d.range(0f, SCENE_W); val y = top(x) + d.range(5f, depth); val r = d.range(0.8f, 2.8f); val k = d.next()
        if (k < 0.62f) { fill(oval(x + 0.5f, y + 0.6f, r * 1.4f, r), fade(dark(color, 0.55f), 0.55f * a)); fill(oval(x, y, r * 1.3f, r * 0.9f), fade(light(color, 0.10f + k * 0.3f), 0.8f * a)) }
        else line(x, y, x + r * 7f, y + d.range(-2f, 2f), fade(if (k < 0.8f) dark(color, 0.5f) else light(color, 0.3f), 0.35f * a), 0.8f)
    }
}

/** Colonne de lave : halo, corps, cœur incandescent et bulles qui montent. */
internal fun ScenePen.lavaCore(x0: Float, y0: Float, x1: Float, y1: Float, width: Float, t: Float, a: Float) {
    if (a <= 0.02f || abs(y1 - y0) < 2f) return
    for (k in 0..5) line(x0, y0, x1, y1, fade(rgb(0xFF8A2A), 0.045f * a), width * (1.5f + k * 0.5f))
    line(x0, y0, x1, y1, fade(rgb(0xFFB44A), 0.65f * a), width * 0.55f)
    line(x0, y0, x1, y1, fade(rgb(0xFFF0B0), 0.75f * a), width * 0.2f)
    for (n in 0 until 6) { val u = (t * 1.3f + n * 0.381f) % 1f; disc(lerp(x0, x1, u) + width * 0.22f * wave(n * 0.37f + t), lerp(y0, y1, u), width * 0.10f, fade(rgb(0xFFF6D0), 0.8f * a * wave(u / 2))) }
}

/** Ciel du soir : étoiles, brume et deux rangs de reliefs lointains. */
internal fun ScenePen.duskDetails(horizon: Float, t: Float, a: Float = 1f) {
    val d = Dice(77)
    for (n in 0 until 26) { val x = d.range(0f, SCENE_W); val y = d.range(2f, horizon * 0.55f); disc(x, y, d.range(0.4f, 1f), fade(rgb(0xFFF6E0), a * (0.25f + 0.45f * abs(wave(t * 0.35f + d.next()))))) }
    for (row in 0..1) {
        val p = ScenePath().move(0f, horizon + 1f); val h = if (row == 0) 20f else 11f
        for (k in 0..18) p.line(k * 20f, horizon - h * (0.45f + 0.55f * abs(wave(k * (0.137f + row * 0.06f) + row * 0.3f))))
        fill(p.line(SCENE_W, horizon + 1f).close(), fade(if (row == 0) rgb(0x5E6458) else rgb(0x4A463C), 0.75f * a))
    }
}

/** Sous l'eau : rais de lumière qui ondulent et particules en suspension. */
internal fun ScenePen.seaLight(t: Float, bottom: Float, a: Float = 1f) {
    if (a <= 0.02f) return
    for (k in 0 until 6) { val x = 14f + k * 66f + 9f * wave(t * 0.22f + k * 0.21f); val w = 13f + 7f * wave(k * 0.37f); fill(poly(x, 0f, x + w, 0f, x + w - 44f, bottom, x - 62f, bottom), fade(rgb(0xD8F6F8), a * (0.055f + 0.035f * wave(t * 0.3f + k * 0.29f)))) }
    val d = Dice(15)
    for (n in 0 until 28) { val x = d.range(0f, SCENE_W) + 5f * wave(t * 0.25f + n * 0.17f); val y = d.range(4f, bottom); disc(x, y, d.range(0.5f, 1.3f), fade(rgb(0xE8FBFA), 0.38f * a)) }
}

/** Sable : dune éclairée, rides et grains. */
internal fun ScenePen.sandTexture(top: (Float) -> Float, color: Int, a: Float = 1f) {
    val edge = ScenePath().move(0f, top(0f)); for (k in 1..24) edge.line(k * 15f, top(k * 15f)); stroke(edge, fade(light(color, 0.55f), 0.7f * a), 1.6f)
    val d = Dice(49)
    for (n in 0 until 34) { val x = d.range(0f, SCENE_W); val y = top(x) + d.range(4f, 40f); if (n % 3 == 0) stroke(ScenePath().move(x, y).quad(x + 11f, y - 3f, x + 22f, y), fade(dark(color, 0.4f), 0.35f * a), 1f) else disc(x, y, d.range(0.6f, 1.5f), fade(if (n % 2 == 0) light(color, 0.4f) else dark(color, 0.35f), 0.6f * a)) }
}

/** Bloc de roche ou de métal éclairé du haut à gauche, creusé de petits cratères. */
internal fun ScenePen.boulder(x: Float, y: Float, rx: Float, ry: Float, seed: Int, rough: Float, count: Int, color: Int, a: Float = 1f, craters: Int = 0) {
    if (a <= 0.02f || rx < 1f || ry < 1f) return
    val shape = blob(x, y, rx, ry, seed, rough, count)
    fill(shape, Ink.Radial(x - rx * 0.4f, y - ry * 0.45f, rx * 1.65f, intArrayOf(fade(light(color, 0.38f), a), fade(color, a), fade(dark(color, 0.66f), a))))
    val d = Dice(seed * 7 + 3)
    if (craters > 0) clip(shape) {
        for (n in 0 until craters) {
            val b = d.next() * 6.28f; val k = 0.22f + 0.68f * d.next(); val r = min(rx, ry) * d.range(0.05f, 0.15f)
            val cx = x + rx * k * cos(b); val cy = y + ry * k * sin(b)
            fill(oval(cx + r * 0.16f, cy + r * 0.18f, r * 1.08f, r * 0.94f), fade(light(color, 0.35f), 0.45f * a)); fill(oval(cx, cy, r, r * 0.84f), fade(dark(color, 0.42f), 0.6f * a))
        }
    }
    stroke(shape, fade(dark(color, 0.6f), 0.55f * a), 0.9f)
}
