package fr.gemsofrod.encyclopedie.scene

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/** Météorites, fossiles et coquillages ; mêmes familles et même ordre que leurs pages de classification. */
object ClassificationScenes {
    val meteorites = listOf(
        ArticleScene("meteorite_siderite", 3) { t -> iron(t) }, ArticleScene("meteorite_siderolithe", 3) { t -> pallasite(t) },
        ArticleScene("meteorite_chondrite", 3) { t -> chondrite(t) }, ArticleScene("meteorite_achondrite", 3) { t -> achondrite(t) }
    )
    val fossiles = listOf(
        ArticleScene("fossile_ammonite", 3) { t -> ammonite(t) }, ArticleScene("fossile_trilobite", 3) { t -> trilobite(t) },
        ArticleScene("fossile_vertebre", 3) { t -> bone(t) }, ArticleScene("fossile_vegetal", 3) { t -> wood(t) },
        ArticleScene("fossile_ambre", 3) { t -> amber(t) }, ArticleScene("fossile_corail", 3) { t -> coral(t) }
    )
    val coquillages = listOf(
        ArticleScene("coquillage_gasteropode", 3) { t -> gastropod(t) }, ArticleScene("coquillage_bivalve", 3) { t -> bivalve(t) },
        ArticleScene("coquillage_nautile", 3) { t -> nautilus(t) }
    )
    val all = meteorites + fossiles + coquillages
}

private fun ScenePen.space(t: Float) {
    vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, SCENE_H, rgb(0x070A16), rgb(0x1A1F34))
    glow(292f, 40f, 150f, rgb(0x5A3A7A), 0.34f); glow(50f, 176f, 150f, rgb(0x1F5A74), 0.32f)
    val d = Dice(2)
    for (i in 0 until 90) { val x = d.range(0f, 360f); val y = d.range(0f, 210f); disc(x, y, 0.35f + 1.1f * d.next().let { it * it * it }, fade(rgb(0xFFFFFF), 0.35f + 0.4f * abs(wave(t * 0.3f + d.next())))) }
}

private fun ScenePen.sea(t: Float, top: Int = rgb(0x4AA3B4), low: Int = rgb(0x0E2C40)) {
    vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, SCENE_H, top, mix(top, low, 0.62f), low); seaLight(t, SCENE_H)
}

private fun ScenePen.floor(y: Float, color: Int) {
    val p = ScenePath().move(0f, y); for (k in 1..18) p.line(k * 20f, y + 3f * wave(k * 0.17f)); fill(p.line(SCENE_W, SCENE_H).line(0f, SCENE_H).close(), color)
    sandTexture({ y + 3f * wave(it / 20f * 0.17f) }, color)
}

/** Couches qui recouvrent peu à peu ; [a] de 0 à 1. */
private fun ScenePen.burial(a: Float, y0: Float, y1: Float) {
    val tones = intArrayOf(rgb(0xA08A66), rgb(0x8A7352), rgb(0x9C825C), rgb(0x76613F))
    for (i in 0 until 4) { val u = ease(a, i * 0.2f, i * 0.2f + 0.4f); if (u <= 0) continue; val h = (y0 - y1) / 4; val b = y0 - i * h; val p = ScenePath().move(0f, b - h * u); for (k in 1..18) p.line(k * 20f, b - h * u + 2.5f * wave(k * 0.13f + i * 0.4f)); fill(p.line(SCENE_W, b + 4f).line(0f, b + 4f).close(), tones[i]); rockTexture({ b - h * u + 2.5f * wave(it / 20f * 0.13f + i * 0.4f) }, h * u, tones[i], 80 + i, u, 16) }
}

/** Eau chargée de silice qui descend à travers la roche. */
private fun ScenePen.seep(t: Float, a: Float, color: Int = rgb(0xBFEFF6)) {
    if (a <= 0.01f) return
    for (i in 0 until 34) { val u = (t * 0.9f + i * 0.618f) % 1f; val x = i * 61 % 360f + 6f * wave(u + i * .1f); val y = 210f * u; line(x, y, x, y + 7f, fade(color, 0.75f * a * wave(u / 2)), 2f) }
}

// ---- météorites ---------------------------------------------------------------------------

private val IRON = rgb(0xA9B0B4)

private fun ScenePen.iron(t: Float) {
    space(t)
    val crash = ease(t, 1.1f, 1.5f); val slice = ease(t, 2.05f, 2.35f)
    if (slice < 1f) {
        // étape 1 : le métal, plus lourd, coule au centre de l'astéroïde encore fondu
        val sort = ease(t, 0.15f, 0.9f); val a = 1f - slice
        val apart = 95f * ease(t, 1.3f, 2f)
        val d = Dice(8)
        for (k in 0 until 7) { val b = k * 2 * PI.toFloat() / 7 + 0.4f; val x = 180f + cos(b) * (46f + apart); val y = 105f + sin(b) * (46f + apart); if (crash > 0) boulder(x, y, 32f, 27f, k + 2, 0.22f, 9, mix(rgb(0x7C6A5C), rgb(0x5D4F45), k / 7f), a * ease(crash, 0.4f, 0.6f), 3) }
        if (crash < 0.6f) { boulder(180f, 105f, 80f, 76f, 3, 0.05f, 18, mix(rgb(0xC0562A), rgb(0x85705F), sort), a); glow(180f, 105f, 78f, rgb(0xFFB45A), 0.6f * (1f - sort)) }
        for (n in 0 until 46) { val b = d.next() * 6.28f; val r = 72f * kotlin.math.sqrt(d.next()); val u = ease(t, 0.12f + d.next() * 0.3f, 0.6f + d.next() * 0.3f); val rr = lerp(r, r * 0.28f, u); if (crash <= 0f) disc(180f + rr * cos(b), 105f + rr * sin(b), 3.2f, fade(rgb(0xE8ECEE), 1f - 0.6f * ease(t, 0.8f, 1f))) }
        val core = ease(t, 0.55f, 0.95f)
        if (core > 0) for (k in 0..2) { val b = k * 2.09f + 0.3f; boulder(180f + cos(b) * (0.42f * apart + 4f * crash), 105f + sin(b) * (0.42f * apart + 4f * crash), lerp(28f, 17f, crash) * core, lerp(27f, 14f, crash) * core, 4 + k, 0.13f, 10, IRON, a) }
        // un autre corps le percute
        val hit = ease(t, 0.95f, 1.25f); if (hit > 0 && hit < 1) boulder(lerp(390f, 262f, hit), lerp(-20f, 74f, hit), 22f, 20f, 9, 0.15f, 10, rgb(0x8C7A6A), 1f, 5)
        glow(238f, 84f, 100f, rgb(0xFFD98A), during(t, 1.2f, 1.3f, 1.4f, 1.7f))
    }
    if (slice > 0f) {
        // étape 3 : tranche polie, puis l'acide révèle les lamelles
        val shape = blob(180f, 105f, 132f * slice, 86f * slice, 12, 0.10f, 16)
        vertical(shape, 19f, 191f, rgb(0xDDE2E4), rgb(0xB4BBBF), rgb(0xC9CFD2), rgb(0x8D969B)); val etch = ease(t, 2.4f, 2.85f)
        clip(shape) {
            val d = Dice(44)
            for (k in 0 until 96) { val b = (k % 3) * PI.toFloat() / 3 + 0.25f; val x = d.range(40f, 320f); val y = d.range(15f, 195f); val l = d.range(18f, 62f) * ease(etch, d.next() * 0.5f, 0.5f + d.next() * 0.4f); val w = d.range(2.5f, 6f); if (l > 2f) { line(x - l * cos(b), y - l * sin(b), x + l * cos(b), y + l * sin(b), rgb(0x6E777B), w + 1.4f); line(x - l * cos(b), y - l * sin(b), x + l * cos(b), y + l * sin(b), mix(rgb(0xC9CED0), rgb(0x9BA4A8), d.next()), w) } }
            val g = lerp(-60f, 420f, (t * 0.8f) % 1f); fill(poly(g, 0f, g + 30f, 0f, g - 20f, 210f, g - 50f, 210f), fade(rgb(0xFFFFFF), 0.22f))
        }
        stroke(shape, rgb(0x4A4440), 3f)
    }
}

private val OLIVINE = rgb(0xC6C23E)
private val olivines by lazy { Mosaic(30f, 10f, 330f, 200f, 46, 15, intArrayOf(rgb(0xC6C23E), rgb(0xA9B03A), rgb(0xD9C64A), rgb(0x9A9A34))) }

private fun ScenePen.pallasite(t: Float) {
    space(t)
    val cut = ease(t, 2f, 2.3f)
    if (cut < 1f) {
        // frontière entre le manteau d'olivine (haut) et le noyau de métal fondu (bas)
        val mixUp = ease(t, 1f, 1.8f); val cool = ease(t, 1.6f, 2f)
        fill(rect(0f, 0f, SCENE_W, SCENE_H), mix(rgb(0x6A5A2C), rgb(0x8F979B), cool))
        val edge = lerp(100f, 30f, mixUp)
        val metal = ScenePath().move(0f, edge); for (k in 1..24) metal.line(k * 15f, edge + 6f * wave(k * 0.11f + t * 0.3f)); metal.line(SCENE_W, SCENE_H).line(0f, SCENE_H).close()
        vertical(metal, 90f, 210f, mix(rgb(0xF0A050), IRON, cool), mix(rgb(0xD86A2C), rgb(0x868E92), cool))
        if (cool < 1) glow(180f, 210f, 160f, rgb(0xFFD08A), 0.6f * (1f - cool))
        val d = Dice(26)
        for (n in 0 until 44) { val x = d.range(0f, 360f); val y0 = d.range(-4f, 96f); val sink = (d.next()) * 116f * mixUp; val r = d.range(10f, 16f); facetedGrain(x + 5f * wave(t * 0.3f + n * .1f), y0 + sink, r, mix(OLIVINE, rgb(0x8F9A2E), d.next()), 6 + n % 3, d.next() * 2f) }
        if (mixUp > 0 && mixUp < 1) for (k in 0 until 5) arrow(48f + k * 66f, 92f + 6f * wave(t * 1.5f), 48f + k * 66f, 122f + 6f * wave(t * 1.5f), fade(IVORY, wave(mixUp / 2)), 7f)
    }
    if (cut > 0f) {
        // tranche fine éclairée par derrière : les cristaux s'allument
        space(t)
        val on = ease(t, 2.35f, 2.75f); val shape = blob(180f, 105f, 138f * cut, 90f * cut, 21, 0.09f, 16)
        glow(180f, 105f, 175f, rgb(0xFFE9A0), 0.75f * on)
        fill(shape, rgb(0xAEB5B9))
        clip(shape) { olivines.draw(this) { _, _ -> 0.84f * cut }; if (on > 0) { val d = Dice(4); for (n in 0 until 9) glow(d.range(60f, 300f), d.range(30f, 180f), 46f, rgb(0xFFF3A0), 0.42f * on * (0.7f + 0.3f * wave(t * 0.6f + n * .2f))) } }
        stroke(shape, rgb(0x4A4440), 3f)
    }
}

private fun ScenePen.chondrite(t: Float) {
    space(t)
    val melt = ease(t, 0.35f, 0.9f); val gather = ease(t, 1.05f, 1.85f); val cut = ease(t, 2.05f, 2.35f)
    glow(-30f, 105f, 200f, rgb(0xFFC26A), 0.75f * (1f - gather))
    val flash = during(t, 0.3f, 0.4f, 0.5f, 0.8f); if (flash > 0) for (k in 0 until 5) stroke(partOf(floatArrayOf(20f, 30f + k * 38f, 90f, 44f + k * 30f, 140f, 24f + k * 40f, 230f, 50f + k * 32f, 350f, 30f + k * 38f), 1f), fade(rgb(0xFFF0C8), 0.75f * flash), 1.6f)
    // poussières fondues en gouttes, puis agglomérées
    val d = Dice(90)
    if (cut < 1f) {
        if (gather > 0) boulder(190f, 105f, 82f * gather, 68f * gather, 14, 0.12f, 14, rgb(0x4E4640), 1f - cut)
        for (n in 0 until 110) {
            val x0 = d.range(0f, 360f); val y0 = d.range(0f, 210f); val k = d.next(); val a = d.next() * 6.28f; val r = 74f * kotlin.math.sqrt(d.next())
            val go = ease(gather, k * 0.4f, 0.55f + k * 0.45f)
            val x = lerp((x0 + t * 14f) % 360f, 190f + r * cos(a), go); val y = lerp(y0 + 5f * wave(t * 0.4f + k), 105f + r * 0.8f * sin(a), go)
            val size = lerp(1.1f, 2.2f + 3.6f * k, melt)
            disc(x, y, size, fade(mix(mix(rgb(0xB9A88E), rgb(0xFFB45A), during(t, 0.35f, 0.6f, 0.9f, 1.3f)), rgb(intArrayOf(0xC9B28E, 0x9A8A74, 0xB58A60)[n % 3]), ease(t, 1f, 1.4f)), 1f - cut))
        }
    }
    if (cut > 0) {
        val shape = blob(180f, 105f, 134f * cut, 88f * cut, 31, 0.09f, 16); fill(shape, rgb(0x3E3833))
        clip(shape) {
            val c = Dice(7)
            for (n in 0 until 130) { val x = c.range(44f, 316f); val y = c.range(14f, 196f); val r = c.range(3f, 10f); val tone = rgb(intArrayOf(0xB79C78, 0x8C7C6A, 0xC9B79A, 0x9A6E4C, 0x7A8074)[n % 5]); disc(x, y, r + 1f, rgb(0x2A2521)); disc(x, y, r, tone); if (n % 3 == 0) for (k in -1..1) line(x - r * .6f, y + k * r * .4f, x + r * .6f, y + k * r * .4f, dark(tone, 0.35f), 1f) else if (n % 3 == 1) disc(x - r * .2f, y - r * .2f, r * .45f, light(tone, 0.25f)) }
            for (n in 0 until 40) fill(blob(c.range(44f, 316f), c.range(14f, 196f), 3f, 2f, n, 0.4f, 6), fade(rgb(0xE6EAEC), 0.55f + 0.4f * wave(t * 0.7f + n * .13f)))
        }
        stroke(shape, rgb(0x15110E), 5f)
    }
}

private fun ScenePen.achondrite(t: Float) {
    space(t)
    // corps assez gros pour fondre : noyau, manteau, croûte de lave
    val sort = ease(t, 0.2f, 0.9f); val fly = ease(t, 2.1f, 2.8f)
    val cx = lerp(180f, 78f, ease(t, 1.95f, 2.25f)); val cy = lerp(106f, 128f, ease(t, 1.95f, 2.25f)); val r = lerp(88f, 60f, ease(t, 1.95f, 2.25f))
    disc(cx, cy, r, mix(rgb(0xD86A2C), rgb(0x6E655E), sort)); disc(cx, cy, r * 0.93f, mix(rgb(0xD86A2C), rgb(0x8C7A4E), sort)); disc(cx, cy, r * 0.42f, mix(rgb(0xE88A3C), rgb(0xD4DADC), sort))
    fill(oval(cx, cy, r, r), Ink.Radial(cx - r * .35f, cy - r * .4f, r * 1.7f, intArrayOf(fade(rgb(0xFFFFFF), 0.18f), 0, fade(0xFF shl 24, 0.62f))))
    glow(cx, cy, r * 1.05f, rgb(0xFFB45A), 0.65f * (1f - sort) + 0.12f)
    if (t < 1.1f) { val d = Dice(5); for (n in 0 until 40) { val a = d.next() * 6.28f; val k = d.next(); val heavy = n % 2 == 0; val rr = lerp(r * 0.88f * k, if (heavy) r * 0.4f * k else r * (0.6f + 0.3f * k), sort); disc(cx + rr * cos(a), cy + rr * sin(a), 3f, fade(if (heavy) rgb(0xEEF2F4) else rgb(0xB9B060), 1f - ease(t, 0.9f, 1.1f))) } }
    // étape 2 : la lave monte et s'étale en croûte
    val lava = ease(t, 1.05f, 1.6f); val cold = ease(t, 1.6f, 1.95f)
    if (lava > 0) for (k in 0 until 5) {
        val a = -2.7f + k * 0.55f; val e = lerp(0.5f, 0.97f, lava)
        line(cx + r * 0.5f * cos(a), cy + r * 0.5f * sin(a), cx + r * e * cos(a), cy + r * e * sin(a), fade(rgb(0xFF9A3C), 1f - cold), 4f)
        val s = ease(t, 1.45f, 1.85f) * 0.24f; val p = ScenePath(); for (n in 0..8) { val b = a - s + 2 * s * n / 8; val x = cx + r * cos(b); val y = cy + r * sin(b); if (n == 0) p.move(x, y) else p.line(x, y) }; if (s > 0.01f) stroke(p, mix(rgb(0xFFB04A), rgb(0x3C3835), cold), 7f)
    }
    // étape 3 : un choc arrache un éclat, qui finit sur la Terre
    if (fly > 0 || t > 2.02f) {
        glow(cx + r * 0.7f, cy - r * 0.7f, 54f, rgb(0xFFE2A0), during(t, 2.05f, 2.14f, 2.25f, 2.5f))
        val ex = 304f; val ey = 60f; val e = ease(t, 2.02f, 2.3f)
        glow(ex, ey, 54f * e, rgb(0x7CC4FF), 0.6f); disc(ex, ey, 34f * e, rgb(0x2E6FA8)); clip(oval(ex, ey, 34f * e, 34f * e)) { fill(blob(ex - 12f, ey - 8f, 15f, 11f, 4, 0.3f), rgb(0x4F8A4E)); fill(blob(ex + 14f, ey + 12f, 12f, 13f, 6, 0.3f), rgb(0x6A9A54)); fill(blob(ex + 2f, ey - 26f, 22f, 6f, 8, 0.3f), rgb(0xF2F6F8)); fill(oval(ex, ey, 34f * e + 0.6f, 34f * e + 0.6f), Ink.Radial(ex - 12f, ey - 12f, 58f, intArrayOf(fade(rgb(0xFFFFFF), 0.22f), 0, fade(rgb(0x000814), 0.75f)))) }
        val x = lerp(cx + r * 0.7f, ex - 22f, fly); val y = lerp(cy - r * 0.7f, ey + 16f, fly) - 34f * sin(fly * PI.toFloat())
        val near = ease(fly, 0.75f, 0.92f) * (1f - ease(t, 2.82f, 2.95f)); if (near > 0) line(x - 30f, y - 6f, x, y, fade(rgb(0xFFB04A), 0.85f * near), 5f)
        boulder(x, y, 8f, 6.5f, 5, 0.25f, 8, rgb(0x5A524C)); for (k in 1..3) disc(cx + r * 0.7f + fly * 40f * k * 0.6f, cy - r * 0.7f - fly * 30f + k * 13f, 2.4f, fade(rgb(0x8C7A6A), 1f - fly))
    }
}

// ---- spirales ------------------------------------------------------------------------------

/** Coquille enroulée : [turns] tours visibles, du centre vers l'ouverture ; renvoie le rayon par angle. */
private class Coil(val cx: Float, val cy: Float, val r: Float, val growth: Float, val start: Float) {
    fun radius(a: Float) = r * exp(-growth * a) // a = 0 à l'ouverture, augmente vers le centre
    fun x(a: Float, k: Float = 1f) = cx + radius(a) * k * cos(start - a)
    fun y(a: Float, k: Float = 1f) = cy + radius(a) * k * sin(start - a)
    /** Ruban entre le bord extérieur et le tour précédent. */
    fun ribbon(a0: Float, a1: Float, inner: Float): ScenePath {
        val p = ScenePath(); val n = 10 + ((a1 - a0) * 8).toInt()
        for (i in 0..n) { val a = a0 + (a1 - a0) * i / n; if (i == 0) p.move(x(a), y(a)) else p.line(x(a), y(a)) }
        for (i in n downTo 0) { val a = a0 + (a1 - a0) * i / n; p.line(x(a, inner), y(a, inner)) }
        return p.close()
    }
}

private const val TAU = 6.2832f

private fun ScenePen.coilShell(c: Coil, color: Int, turns: Float, ribs: Int, inner: Float) {
    val n = (turns * 20).toInt()
    for (i in n - 1 downTo 0) { val a = i * TAU / 20; val s = 0.5f + 0.5f * cos(c.start - a + 2.2f); fill(c.ribbon(a, a + TAU / 20 + 0.02f, inner), mix(dark(color, 0.4f), light(color, 0.35f), s)) }
    if (ribs > 0) for (i in 0 until (turns * ribs).toInt()) { val a = i * TAU / ribs; line(c.x(a), c.y(a), c.x(a, inner + 0.03f), c.y(a, inner + 0.03f), dark(color, 0.55f), maxOf(0.6f, 1.8f * c.radius(a) / c.r)) }
    val e = ScenePath(); for (i in 0..n * 2) { val a = i * TAU / 40; if (i == 0) e.move(c.x(a), c.y(a)) else e.line(c.x(a), c.y(a)) }; stroke(e, dark(color, 0.6f), 1.3f)
}

private val PRECIOUS = intArrayOf(rgb(0xD8402E), rgb(0xE8902C), rgb(0x4CB85A), rgb(0x2E9AC0), rgb(0x8A4CC0))

private val ammolite by lazy { Mosaic(180f, 20f, 354f, 196f, 230, 27, PRECIOUS) }

private fun ScenePen.ammonite(t: Float) {
    val sunk = ease(t, 0.75f, 1f); val buried = ease(t, 1.05f, 1.75f); val open = ease(t, 2.05f, 2.4f)
    sea(t)
    for (k in 0 until 9) { val u = (t * 0.5f + k * .37f) % 1f; stroke(oval(k * 43 % 360f, 200f - 190f * u, 2.5f, 2.5f), fade(rgb(0xDDF3F5), 0.4f * (1f - buried)), 1f) }
    floor(178f, rgb(0xA08A66))
    val x = lerp(118f, 180f, ease(t, 0f, 0.8f)); val y = lerp(66f + 7f * wave(t * 1.2f), 128f, sunk)
    val c = Coil(x, y, 50f, 0.165f, 0.35f + 0.8f * sunk)
    if (sunk < 1f) for (k in 0 until 7) { val s = ScenePath().move(c.x(0f, 0.8f), c.y(0f, 0.8f)); s.quad(c.x(0f) + 24f, c.y(0f) + (k - 3) * 5f, c.x(0f) + 40f, c.y(0f) + (k - 3) * 9f + 6f * wave(t * 1.8f + k * .15f)); stroke(s, fade(rgb(0xE0A088), 1f - sunk), 3.2f) }
    if (open < 1f) coilShell(c, mix(rgb(0xD9B98C), rgb(0x9A8260), buried), 3.4f, 24, 0.36f)
    if (buried > 0) { burial(buried, 200f, 34f); clip(oval(180f, 128f, 62f, 58f)) { coilShell(c, mix(rgb(0xD9B98C), rgb(0x8C98A0), ease(t, 1.5f, 1.95f)), 3.4f, 24, 0.36f) }; seep(t, during(t, 1.45f, 1.6f, 1.95f, 2.1f)) }
    if (open > 0) {
        // coupe polie : cloisons, loges remplies de minéraux, et nacre irisée de l'ammolite
        fill(rect(0f, 0f, SCENE_W, SCENE_H), fade(rgb(0x1E2E24), open)); glow(180f, 105f, 160f, rgb(0x35503F), 0.6f * open)
        val g = Coil(108f, 108f, 82f * open, 0.165f, 0.5f)
        for (i in 47 downTo 0) { val a = i * TAU / 14; if (a > 3.3f * TAU) continue; val tone = intArrayOf(rgb(0xE9DCC0), rgb(0xC98A4A), rgb(0xF2EBDC), rgb(0xA86A3C))[i % 4]; fill(g.ribbon(a, a + TAU / 14 + 0.01f, 0.36f), tone); val m = a; stroke(ScenePath().move(g.x(m, .98f), g.y(m, .98f)).quad(g.x(m + .22f, .68f), g.y(m + .22f, .68f), g.x(m, .38f), g.y(m, .38f)), rgb(0x5A3A20), 1.8f * g.radius(a) / 82f + 0.5f) }
        val e = ScenePath(); for (i in 0..136) { val a = i * TAU / 40; if (i == 0) e.move(g.x(a), g.y(a)) else e.line(g.x(a), g.y(a)) }; stroke(e, rgb(0x5A3A20), 2.6f)
        val h = Coil(268f, 108f, 74f * ease(t, 2.35f, 2.65f), 0.165f, 0.5f)
        if (h.r > 2f) { fill(h.ribbon(0f, TAU, 0f), rgb(0x3A2A1C)); clip(h.ribbon(0f, TAU, 0f)) { ammolite.draw(this) { x, y -> 0.94f + 0.05f * wave(t * 0.7f + x * 0.021f + y * 0.017f) } }; for (i in 65 downTo 0) { val a = i * TAU / 20; line(h.x(a), h.y(a), h.x(a, .38f), h.y(a, .38f), fade(rgb(0x2A1C14), 0.55f), 1f) } }
    }
}

private fun ScenePen.trilobiteBody(x: Float, y: Float, s: Float, color: Int, walk: Float) {
    if (walk > 0) for (k in 0 until 9) for (m in intArrayOf(-1, 1)) line(x - 26f * s + k * 7f * s, y, x - 28f * s + k * 7f * s + 5f * s * wave(walk + k * 0.12f), y + m * 30f * s, dark(color, 0.35f), 1.6f * s)
    shadow(x + 2f * s, y + 7f * s, 52f * s, 27f * s, 0.6f)
    fill(oval(x, y, 48f * s, 25f * s), dark(color, 0.35f)); fill(oval(x, y - 3f * s, 45f * s, 20f * s), dark(color, 0.10f))
    fill(ScenePath().move(x + 20f * s, y - 26f * s).quad(x + 58f * s, y - 20f * s, x + 56f * s, y).quad(x + 58f * s, y + 20f * s, x + 20f * s, y + 26f * s).quad(x + 28f * s, y, x + 20f * s, y - 26f * s).close(), light(color, 0.12f))
    for (k in 0 until 11) { val u = k / 10f; val px = x + 18f * s - k * 5.6f * s; val h = 24f * s * kotlin.math.sqrt(1f - u * u * 0.78f); stroke(ScenePath().move(px - 4f * s, y - h).quad(px + 4f * s, y - h * .4f, px, y).quad(px + 4f * s, y + h * .4f, px - 4f * s, y + h), light(color, 0.28f), 2.6f * s) }
    fill(ScenePath().move(x + 48f * s, y).quad(x + 44f * s, y - 12f * s, x + 24f * s, y - 9f * s).quad(x - 20f * s, y - 8f * s, x - 44f * s, y).quad(x - 20f * s, y + 8f * s, x + 24f * s, y + 9f * s).quad(x + 44f * s, y + 12f * s, x + 48f * s, y).close(), fade(light(color, 0.4f), 0.75f))
    for (m in intArrayOf(-1, 1)) { fill(oval(x + 34f * s, y + m * 14f * s, 6f * s, 4.4f * s), dark(color, 0.6f)); disc(x + 35f * s, y + m * 14f * s - 1f, 1.4f * s, fade(rgb(0xFFFFFF), 0.7f)) }
}

private fun ScenePen.trilobite(t: Float) {
    val mud = ease(t, 1.05f, 1.7f); val split = ease(t, 2.1f, 2.6f)
    sea(t, rgb(0x4A8C96), rgb(0x2A5560)); fill(rect(0f, 30f, SCENE_W, SCENE_H), rgb(0x8C7A5C)); vertical(rect(0f, 0f, SCENE_W, 62f), 0f, 62f, rgb(0x4A8C96), rgb(0x7A8468))
    val d = Dice(3); for (n in 0 until 80) disc(d.range(0f, 360f), d.range(60f, 210f), d.range(1f, 3f), fade(rgb(0x6A5A42), 0.7f))
    val x = lerp(56f, 180f, ease(t, 0f, 0.95f))
    if (t < 1f) for (k in 0 until 10) { val px = x - 52f - k * 12f; if (px > 0) { line(px, 92f, px + 5f, 96f, fade(rgb(0x5E4F3A), 0.8f), 2f); line(px, 130f, px + 5f, 126f, fade(rgb(0x5E4F3A), 0.8f), 2f) } }
    trilobiteBody(x, 111f, 1.25f, rgb(0xA0683C), if (t < 1f) t * 5f + 0.01f else 0f)
    if (mud > 0) { // la vase recouvre, puis durcit en schiste
        fill(rect(0f, 0f, SCENE_W, SCENE_H), fade(mix(rgb(0x8C7A5C), rgb(0x4A4E52), ease(t, 1.5f, 2f)), mud))
        val mist = Dice(11); for (n in 0 until 50) { val x0 = mist.range(0f, 360f); val u = (t * 1.5f + mist.next()) % 1f; disc(x0, 210f * u, 2.4f, fade(rgb(0xB09A74), 0.8f * during(t, 1.05f, 1.15f, 1.5f, 1.7f))) }
        val hard = ease(t, 1.6f, 2f); for (k in 0 until 14) line(0f, 8f + k * 15f, SCENE_W, 11f + k * 15f, fade(rgb(0x363A3E), 0.7f * hard), 1.6f)
    }
    if (split > 0) { // la plaque s'ouvre en deux : le fossile et son empreinte
        fill(rect(0f, 0f, SCENE_W, SCENE_H), rgb(0x22342A))
        val gap = 96f * split
        for (s in intArrayOf(-1, 1)) { val cx = 180f + s * gap * 0.96f; val w = 84f; val p = poly(cx - w, 34f, cx - w * .3f, 24f, cx + w * .95f, 32f, cx + w, 176f, cx + w * .2f, 188f, cx - w * .96f, 178f); if (s < 0 || split > 0.05f) { fill(p, if (s < 0) rgb(0x62686C) else rgb(0x575D61)); stroke(p, rgb(0x2E3236), 2f); if (s < 0) trilobiteBody(cx, 105f, 1.2f, rgb(0x33302E), 0f) else { clip(p) { fill(oval(cx, 105f, 60f, 32f), rgb(0x43484C)); for (k in 0 until 11) line(cx + 22f - k * 6.6f, 80f + k * .8f, cx + 22f - k * 6.6f, 130f - k * .8f, rgb(0x363A3D), 2f); fill(oval(cx, 105f, 50f, 9f), rgb(0x383C40)) } } } }
    }
}

private val AGATE = intArrayOf(rgb(0xC8442E), rgb(0xE8A03C), rgb(0x3C5AA0), rgb(0xEDE4D0), rgb(0x7A3A5E), rgb(0xD9702E))
private val cells by lazy { Mosaic(40f, 10f, 320f, 200f, 150, 19, AGATE) }

private fun bonePath(cx: Float, cy: Float, l: Float, w: Float) = ScenePath().move(cx - l, cy - w * 1.5f).quad(cx - l * .72f, cy - w * 1.9f, cx - l * .62f, cy - w * .8f).line(cx + l * .62f, cy - w * .8f).quad(cx + l * .72f, cy - w * 1.9f, cx + l, cy - w * 1.5f)
    .quad(cx + l * 1.22f, cy - w * .6f, cx + l * 1.02f, cy).quad(cx + l * 1.22f, cy + w * .6f, cx + l, cy + w * 1.5f).quad(cx + l * .72f, cy + w * 1.9f, cx + l * .62f, cy + w * .8f).line(cx - l * .62f, cy + w * .8f)
    .quad(cx - l * .72f, cy + w * 1.9f, cx - l, cy + w * 1.5f).quad(cx - l * 1.22f, cy + w * .6f, cx - l * 1.02f, cy).quad(cx - l * 1.22f, cy - w * .6f, cx - l, cy - w * 1.5f).close()

private fun ScenePen.bone(t: Float) {
    val buried = ease(t, 0.25f, 0.95f); val zoom = ease(t, 1.02f, 1.35f); val gem = ease(t, 2.1f, 2.45f)
    if (zoom < 1f) {
        vertical(rect(0f, 0f, SCENE_W, 130f), 0f, 120f, rgb(0x4A7A86), rgb(0xD9B98C)); floor(126f, rgb(0x7E8A58)); fill(rect(0f, 146f, SCENE_W, SCENE_H), rgb(0x8A7352))
        burial(buried, 206f, 78f)
        clip(rect(0f, 0f, SCENE_W, SCENE_H)) { val p = bonePath(180f, 140f, 76f, 14f); fill(p, rgb(0xEFE6D0)); stroke(p, rgb(0xB9A880), 1.6f); line(136f, 134f, 222f, 134f, rgb(0xFFFFFF), 2.5f) }
        if (buried > 0.05f) for (k in 0 until 9) line(k * 42f, 96f + (k * 31 % 100), k * 42f + 26f, 98f + (k * 31 % 100), fade(rgb(0x5E4C32), 0.5f * buried), 2f)
    }
    if (zoom > 0f && gem < 1f) { // au microscope : la silice colorée remplit les cellules une à une
        fill(rect(0f, 0f, SCENE_W, SCENE_H), fade(rgb(0xE4D8BC), zoom))
        val d = Dice(77)
        for (n in 0 until 77) { val x = 12f + (n % 11) * 34f + (n / 11 % 2) * 17f; val y = 10f + (n / 11) * 32f; val u = ease(t, 1.3f + d.next() * 0.45f, 1.55f + d.next() * 0.45f); fill(blob(x, y, 14f, 12.5f, n % 13, 0.12f, 9), fade(rgb(0x5E4A34), zoom)); if (u > 0) { fill(blob(x, y, 14f * u, 12.5f * u, n % 13, 0.12f, 9), AGATE[n % 6]); fill(blob(x, y, 7f * u, 6f * u, n % 11, 0.12f, 8), light(AGATE[(n + 2) % 6], 0.25f)) } }
        seep(t, during(t, 1.2f, 1.35f, 1.9f, 2.05f))
    }
    if (gem > 0f) { // poli en cabochon
        studio(); val o = oval(180f, 105f, 112f * gem, 76f * gem)
        clip(o) { fill(rect(40f, 10f, 320f, 200f), rgb(0x4A2A20)); cells.draw(this) { _, _ -> 0.94f }; fill(oval(150f, 66f, 60f, 22f), fade(rgb(0xFFFFFF), 0.20f)) }
        stroke(o, fade(rgb(0xFFFFFF), 0.35f), 2f); sparkle(132f, 62f, 12f, maxOf(0f, wave((t - 2.4f) * 1.4f)))
    }
}

private fun ScenePen.wood(t: Float) {
    val fall = ease(t, 0.3f, 0.65f); val ash = ease(t, 0.65f, 1f); val zoom = ease(t, 1.02f, 1.3f); val slab = ease(t, 2.05f, 2.4f)
    if (zoom < 1f) {
        vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, 170f, mix(rgb(0x5A8C96), rgb(0x5A5450), ash), mix(rgb(0xE0C894), rgb(0x8A7A6A), ash)); floor(164f, rgb(0x5E7A46))
        for (k in 0..2) { // forêt, puis troncs couchés
            val bx = 70f + k * 92f; val a = fall * 1.45f; val ux = sin(a); val uy = -cos(a); val h = 128f - k * 8f
            fun at(l: Float, s: Float) = floatArrayOf(bx + ux * l + s * cos(a), 164f + uy * l + s * sin(a))
            shadow(bx + 6f, 167f, 24f, 4f, 0.5f)
            line(bx, 164f, bx + ux * h, 164f + uy * h, rgb(0x5A3A22), 12f); line(bx - 2.4f, 163f, bx + ux * h - 2.4f, 163f + uy * h, rgb(0x9A6C40), 3.4f)
            for (n in 0 until 6) { val p = at(h * (0.1f + n * 0.14f), 1.5f); val q = at(h * (0.17f + n * 0.14f), 2.6f); line(p[0], p[1], q[0], q[1], rgb(0x3A2414), 1.2f) }
            if (fall < 1f) for (m in 0 until 5) { // étages de branches, côté clair et côté sombre
                val l = h * (0.36f + m * 0.14f); val w = 33f - m * 5f; val tip = at(l + 34f - m * 2f, 0f); val g = at(l, -w); val o = at(l, w); val c = at(l + 5f, 0f)
                fill(poly(tip[0], tip[1], g[0], g[1], c[0], c[1]), fade(mix(rgb(0x4F8A4A), rgb(0x8FB05A), m * 0.09f), 1f - fall)); fill(poly(tip[0], tip[1], o[0], o[1], c[0], c[1]), fade(rgb(0x2C5534), 1f - fall))
            }
        }
        burial(ash, 208f, 96f); val dust = Dice(12); for (n in 0 until 50) { val x0 = dust.range(0f, 360f); val u = (t * 1.1f + dust.next()) % 1f; disc(x0 + 8f * wave(u + n * .1f), 200f * u, 2f, fade(rgb(0xD0C8BE), 0.8f * during(t, 0.6f, 0.7f, 0.95f, 1.1f))) }
    }
    if (zoom > 0f && slab < 1f) { // cellules du bois remplies de silice, la structure reste
        fill(rect(0f, 0f, SCENE_W, SCENE_H), fade(rgb(0x7A5230), zoom))
        for (r in 0 until 8) for (c in 0 until 16) { val n = r * 16 + c; val x = c * 23.4f + 2f; val y = r * 26.5f + 2f; val u = ease(t, 1.3f + (r + (n * 7 % 5)) * 0.045f, 1.5f + (r + (n * 7 % 5)) * 0.045f); fill(rect(x, y, x + 19f, y + 22f), fade(rgb(0x3A2614), zoom)); if (u > 0) { val tone = AGATE[(c / 2 + r / 3) % 6]; fill(rect(x, y + 22f * (1f - u), x + 19f, y + 22f), tone); line(x + 4f, y + 22f - 16f * u, x + 4f, y + 19f, fade(rgb(0xFFFFFF), 0.4f), 2f) } }
        seep(t, during(t, 1.15f, 1.3f, 1.85f, 2f))
    }
    if (slab > 0f) { // tranche polie : écorce, cernes, couleurs des oxydes
        studio(); val k = 88f * slab
        fill(blob(180f, 105f, k * 1.12f, k * 1.02f, 6, 0.05f, 16), rgb(0x3A2A20))
        for (n in 0 until 13) { val r = k * (1f - n * 0.075f); fill(blob(180f + n * 1.2f, 105f + n * .6f, r * 1.04f, r * .94f, 6, 0.045f, 16), mix(AGATE[(n * 5) % 6], AGATE[(n * 5 + 3) % 6], 0.35f)) }
        for (n in 0 until 9) { val a = n * 0.7f + 0.3f; line(192f, 110f, 192f + k * 0.86f * cos(a), 110f + k * 0.8f * sin(a), fade(rgb(0xF4EBDA), 0.45f), 1.4f) }
        val g = lerp(40f, 330f, (t * 0.9f) % 1f); clip(blob(180f, 105f, k, k * .92f, 6, 0.05f, 16)) { fill(poly(g, 0f, g + 26f, 0f, g - 26f, 210f, g - 52f, 210f), fade(rgb(0xFFFFFF), 0.2f)) }
    }
}

private fun ScenePen.insect(x: Float, y: Float, s: Float, a: Float, flap: Float) {
    val c = fade(rgb(0x1E1410), a)
    for (k in -1..1) for (m in intArrayOf(-1, 1)) stroke(crack(x + k * 5f * s, y, x + k * 9f * s, y + m * 9f * s, x + k * 13f * s, y + m * 15f * s), c, 1.2f * s)
    for (m in intArrayOf(-1, 1)) fill(oval(x - 7f * s, y + m * (5f + 3f * flap) * s, 14f * s, 4.6f * s), fade(rgb(0xF4EFD8), 0.55f * a))
    fill(oval(x - 9f * s, y, 11f * s, 4.4f * s), c); fill(oval(x + 3f * s, y, 5.5f * s, 4.2f * s), c); disc(x + 11f * s, y, 3.8f * s, c)
}

private fun ScenePen.amber(t: Float) {
    val gem = ease(t, 2.1f, 2.45f); val old = ease(t, 1.4f, 1.95f)
    if (gem < 1f) {
        studio(rgb(0x3E5A3A)); fill(rect(60f, 0f, 236f, SCENE_H), rgb(0x5E4028))
        for (k in 0 until 12) { val p = ScenePath().move(68f + k * 14.5f, 0f); for (n in 1..7) p.line(68f + k * 14.5f + 5f * wave(n * .23f + k * .4f), n * 30f); stroke(p, if (k % 2 == 0) rgb(0x472E1B) else rgb(0x765234), 4f) }
        // la résine coule, l'insecte s'y pose et s'y englue
        val run = ease(t, 0.05f, 1.35f); val y = lerp(30f, 150f, run)
        val lx = lerp(330f, 158f, ease(t, 0.3f, 0.85f)); val ly = lerp(30f, 112f, ease(t, 0.3f, 0.85f)) + 6f * wave(t * 2f) * (1f - ease(t, 0.75f, 0.85f))
        insect(lx, ly, 1.25f, 1f, if (t < 0.9f) wave(t * 9f) else 0f)
        val p = ScenePath().move(134f, 24f).quad(122f, y * .6f, 122f, y).quad(124f, y + 32f, 154f, y + 34f).quad(186f, y + 32f, 188f, y).quad(186f, y * .6f, 168f, 24f).close()
        fill(p, fade(rgb(0xF0A62C), 0.72f)); stroke(p, fade(rgb(0xFFE29A), 0.8f), 1.6f); line(136f, 46f, 132f, y, fade(rgb(0xFFF6D8), 0.8f), 4f); fill(oval(150f, 22f, 26f, 8f), rgb(0x2E1C10))
        if (old > 0) { // des millions d'années sous les sédiments
            fill(rect(0f, 0f, SCENE_W, SCENE_H), fade(rgb(0x3E5A62), old)); burial(old, 210f, 24f)
            val e = ease(old, 0.3f, 0.9f); dome(180f, 122f, 56f * e, 36f * e, rgb(0xC8741C)); insect(180f, 122f, 1f * e, 0.75f * e, 0f)
        }
    }
    if (gem > 0) {
        studio(); glow(180f, 105f, 150f, rgb(0xFFB43C), 0.6f * gem * (0.85f + 0.15f * wave(t))); dome(180f, 105f, 104f * gem, 72f * gem, rgb(0xE8921E), 0.95f)
        insect(184f, 108f, 2f * gem, 0.9f * gem, 0.3f); for (k in 0 until 7) stroke(oval(120f + k * 21f, 70f + (k * 37 % 66), 2.5f + k % 3, 2.5f + k % 3), fade(rgb(0xFFF2C8), 0.8f * gem), 1f)
        fill(oval(146f, 66f, 44f * gem, 14f * gem), fade(rgb(0xFFFFFF), 0.4f))
    }
}

private fun ScenePen.flower(x: Float, y: Float, r: Float, a: Int, b: Int, k: Float) {
    fill(blob(x, y, r, r * .95f, (x + y).toInt() % 17, 0.06f, 12), a)
    for (n in 0 until 16) { val c = n * TAU / 16; line(x + r * .3f * cos(c), y + r * .3f * sin(c), x + r * .9f * k * cos(c), y + r * .86f * k * sin(c), b, r * 0.075f) }
    disc(x, y, r * .24f, b)
}

private fun ScenePen.coral(t: Float) {
    val alive = 1f - ease(t, 0.95f, 1.25f); val buried = ease(t, 1.05f, 1.6f); val gem = ease(t, 2.1f, 2.45f)
    sea(t, rgb(0x4CB4C2), rgb(0x123E54)); floor(176f, rgb(0xC0A878))
    fun stem(x: Float, y: Float, a: Float, l: Float, w: Float, n: Int) { val g = ease(t, 0.05f + (4 - n) * 0.14f, 0.35f + (4 - n) * 0.14f); if (g <= 0f || n == 0) return; val ex = x + l * g * sin(a); val ey = y - l * g * cos(a); line(x, y, ex, ey, mix(rgb(0xE8705A), rgb(0xD9CDB4), 1f - alive), w); if (n == 1) for (k in 0 until 5) line(ex, ey, ex + 6f * sin(a + (k - 2) * .5f + .3f * wave(t * 1.4f + x * .01f)) * g, ey - 6f * cos(a + (k - 2) * .5f), fade(rgb(0xFFE4C0), alive), 1.5f); stem(ex, ey, a - 0.42f, l * .78f, w * .74f, n - 1); stem(ex, ey, a + 0.38f, l * .74f, w * .74f, n - 1) }
    stem(112f, 182f, -0.12f, 46f, 13f, 4); stem(248f, 184f, 0.14f, 42f, 12f, 4)
    if (buried > 0) { fill(rect(0f, 0f, SCENE_W, SCENE_H), fade(rgb(0x8A7352), buried * 0.5f)); burial(buried, 208f, 4f)
        val s = ease(t, 1.55f, 2f); for (n in 0 until 12) { val x = 52f + (n % 4) * 86f; val y = 46f + (n / 4) * 58f; flower(x, y, 25f * ease(buried, 0.4f, 1f), mix(rgb(0xD9CDB4), rgb(intArrayOf(0xC87A4A, 0xE0A86A, 0xB85A48)[n % 3]), s), mix(rgb(0x8A7A5E), rgb(0xF6EAD2), s), 1f) }
        seep(t, during(t, 1.5f, 1.65f, 1.95f, 2.1f)) }
    if (gem > 0) { studio(); val o = oval(180f, 105f, 118f * gem, 78f * gem)
        clip(o) { fill(rect(40f, 10f, 320f, 200f), rgb(0x8A3E2C)); for (n in 0 until 28) { val x = 50f + (n % 7) * 44f + (n / 7 % 2) * 22f; val y = 28f + (n / 7) * 51f; flower(x, y, 25f, rgb(intArrayOf(0xD08A52, 0xE8B880, 0xC06048)[n % 3]), rgb(0xFBF0DA), 1f) }; fill(oval(150f, 62f, 62f, 20f), fade(rgb(0xFFFFFF), 0.18f)) }
        stroke(o, fade(rgb(0xFFFFFF), 0.4f), 2f); sparkle(128f, 62f, 12f, maxOf(0f, wave((t - 2.4f) * 1.4f))) }
}

// ---- coquillages ---------------------------------------------------------------------------

private fun ScenePen.nacre(path: ScenePath, x: Float, y: Float, r: Float, t: Float, a: Float) {
    clip(path) { for (k in 0 until 6) { val b = k * 1.05f + t * 0.5f; glow(x + r * .55f * cos(b), y + r * .5f * sin(b), r * .8f, intArrayOf(rgb(0xF6C4DC), rgb(0xB8E8E0), rgb(0xD8CCF4), rgb(0xF6E8C0), rgb(0xBCD8F4), rgb(0xCDEFC8))[k], 0.75f * a) } }
}

private fun ScenePen.gastropod(t: Float) {
    val inside = ease(t, 1.05f, 1.35f); val polish = ease(t, 2.05f, 2.5f)
    sea(t); floor(164f, rgb(0xC0A878)); val grow = ease(t, 0.05f, 0.95f)
    if (inside < 1f) { // l'animal rampe et sa coquille s'enroule en grandissant
        val x = 150f + 40f * grow; val s = 0.35f + 0.65f * grow
        fill(ScenePath().move(x - 78f * s, 168f).quad(x - 30f * s, 142f, x + 34f * s, 146f).quad(x + 84f * s, 132f, x + 90f * s, 152f).quad(x + 88f * s, 168f, x + 60f * s, 168f).close(), rgb(0xB99A7A))
        for (k in 0..1) line(x + 76f * s, 144f, x + (84f + k * 14f) * s, (144f - (24f + 4f * wave(t * 1.4f + k * .3f)) * s), rgb(0xB99A7A), 3.4f * s)
        coilShell(Coil(x, 150f - 56f * s, 58f * s, 0.15f, 1.35f), rgb(0xB06A4A), 1f + 2.6f * grow, 16, 0.39f)
    }
    if (inside > 0) { // sous la surface rugueuse, la nacre se dépose en fines plaquettes
        studio(rgb(0x35505A)); val a = inside
        fill(rect(0f, 24f, SCENE_W, 66f), fade(rgb(0x7A4A34), a)); val rough = ScenePath().move(0f, 26f); val d = Dice(6); for (k in 1..40) rough.line(k * 9f, 24f + d.range(-9f, 5f)); fill(rough.line(SCENE_W, 60f).line(0f, 60f).close(), fade(rgb(0x7A4A34), a))
        for (r in 0 until 9) { val u = ease(t, 1.25f + r * 0.07f, 1.45f + r * 0.07f); for (c in -1 until 9) { val x = c * 44f + (r % 2) * 22f + 4f; val y = 66f + r * 14.5f; val k = ((c * 0.17f + r * 0.13f + t * 0.35f) % 1f + 1f) % 1f; val h = hsv(k * 360f, 0.22f, 0.97f); if (u > 0) fill(rect(x, y, x + 41f * u, y + 12.5f), fade(h, a)) } }
        val l = ease(t, 1.75f, 1.95f) * (1f - polish); if (l > 0) for (k in 0 until 4) { ray(50f + k * 74f, 0f, 76f + k * 74f, 70f + k % 2 * 14f, rgb(0xFFF6DC), l, 1f, 1.8f); ray(76f + k * 74f, 70f + k % 2 * 14f, 106f + k * 74f, 0f, intArrayOf(rgb(0xF29ABF), rgb(0x8AE0C0), rgb(0x9AB4F4), rgb(0xF4D27A))[k], l, 1f, 1.8f) }
    }
    if (polish > 0) { studio(); val g = Coil(180f, 112f, 88f * polish, 0.15f, 1.35f); coilShell(g, rgb(0xE6E4E0), 3.4f, 0, 0.39f); nacre(g.ribbon(0f, TAU, 0f), 180f, 108f, 96f * polish, t, 0.85f)
        val e = ScenePath(); for (i in 0..136) { val a = i * TAU / 40; if (i == 0) e.move(g.x(a), g.y(a)) else e.line(g.x(a), g.y(a)) }; stroke(e, fade(rgb(0x8A7A8C), 0.8f), 1.6f); sparkle(150f, 72f, 13f, maxOf(0f, wave((t - 2.4f) * 1.4f))) }
}

private fun ScenePen.valve(cx: Float, cy: Float, r: Float, up: Boolean, open: Float, t: Float) {
    val s = if (up) -1f else 1f; val h = r * lerp(0.28f, 0.62f, if (up) open else 0.75f)
    val p = ScenePath().move(cx - r, cy).quad(cx - r * .9f, cy + s * h * 1.6f, cx, cy + s * h * 1.7f).quad(cx + r * .9f, cy + s * h * 1.6f, cx + r, cy).quad(cx, cy + s * r * .1f, cx - r, cy).close()
    fill(p, rgb(0x5E5850)); for (k in 1..4) { val m = 1f - k * .13f; stroke(ScenePath().move(cx - r * m, cy + s * 4f).quad(cx, cy + s * h * 3.1f * m, cx + r * m, cy + s * 4f), rgb(if (k % 2 == 0) 0x8A8072 else 0x46403A), 2.6f) }
    if (open > 0.3f) { val n = ScenePath().move(cx - r * .9f, cy).quad(cx, cy + s * h * (if (up) 2.3f else 1.7f), cx + r * .9f, cy).quad(cx, cy + s * 3f, cx - r * .9f, cy).close(); fill(n, rgb(0xDDE2E2)); nacre(n, cx, cy + s * h * .6f, r * .8f, t, open) }
}

private fun ScenePen.pearl(x: Float, y: Float, r: Float, t: Float, a: Float = 1f) {
    if (r < 0.6f) return
    dome(x, y, r, r, rgb(0xE6E0E6), a); nacre(oval(x, y, r, r), x, y, r, t, 0.55f * a); fill(oval(x - r * .34f, y - r * .4f, r * .24f, r * .17f), fade(rgb(0xFFFFFF), 0.95f * a))
}

private fun ScenePen.bivalve(t: Float) {
    val zoom = ease(t, 1.02f, 1.3f) * (1f - ease(t, 2.02f, 2.25f)); val open = ease(t, 0.1f, 0.4f) * (1f - ease(t, 0.75f, 0.95f)) + ease(t, 2.1f, 2.5f)
    sea(t); floor(166f, rgb(0xC0A878))
    valve(180f, 122f, 90f, false, 1f, t); val pr = 17f * ease(t, 2f, 2.1f)
    if (open > 0.1f) { fill(ScenePath().move(104f, 122f).quad(180f, 156f, 256f, 122f).quad(180f, 112f, 104f, 122f).close(), rgb(0xE0B49A)); if (pr > 1f) { glow(180f, 118f, 60f, rgb(0xFFFFFF), 0.5f * open); pearl(180f, 118f, pr * 1.25f, t) } }
    valve(180f, 116f - 26f * open, 90f, true, open, t)
    val go = ease(t, 0.3f, 0.7f); if (t < 1f) { val x = lerp(330f, 184f, go); val y = lerp(50f, 118f, go); fill(blob(x, y, 5f, 4f, 3, .3f, 7), fade(rgb(0x6A4A2A), 1f - ease(t, 0.8f, 0.95f))) }
    if (zoom > 0) { // en coupe : le noyau, puis une couche de nacre après l'autre
        fill(rect(0f, 0f, SCENE_W, SCENE_H), fade(rgb(0xC89A84), zoom)); for (k in 0 until 9) { val p = ScenePath().move(0f, 10f + k * 24f); for (n in 1..12) p.line(n * 30f, 10f + k * 24f + 4f * wave(n * .15f + k * .3f + t * .3f)); stroke(p, fade(rgb(0xB4826C), 0.6f * zoom), 5f) }
        val layers = ease(t, 1.25f, 1.95f) * 9f
        for (n in 8 downTo 0) { val u = (layers - n).coerceIn(0f, 1f); if (u > 0) { val r = 18f + (n + u) * 7.4f; disc(180f, 105f, r, fade(hsv((n * 47f + 300f) % 360f, 0.16f, 0.97f), zoom)); stroke(oval(180f, 105f, r, r), fade(rgb(0xA89AA8), 0.8f * zoom), 1f) } }
        fill(blob(180f, 105f, 17f, 14f, 3, .22f, 9), fade(rgb(0x6A4A2A), zoom))
    }
}

private fun ScenePen.nautilus(t: Float) {
    val cut = ease(t, 0.95f, 1.2f); val dive = t - 2f
    sea(t, rgb(0x3A8EA8), rgb(0x081C2E))
    val s = if (t < 2f) 1f else lerp(1f, 0.56f, ease(t, 2f, 2.2f)); val y = if (t < 2f) 104f else 104f - 52f * sin((dive - 0.2f).coerceAtLeast(0f) * TAU * 1.15f)
    val x = if (t < 1f) lerp(130f, 168f, ease(t, 0f, 0.8f)) else lerp(168f, 180f, ease(t, 2f, 2.2f)); val c = Coil(x, y, 88f * s, 0.18f, 0.35f)
    for (k in 0 until 11) { val p = ScenePath().move(c.x(0.1f, 0.75f), c.y(0.1f, 0.75f)); p.quad(c.x(0f) + 22f * s, c.y(0f) + (k - 5) * 5f * s, c.x(0f) + (38f + 6f * wave(t * 1.5f + k * .13f)) * s, c.y(0f) + (k - 5) * 9f * s); stroke(p, rgb(0xE8B08A), 3.6f * s) }
    coilShell(c, rgb(0xF0E6D8), 2.6f, 0, 0.32f)
    if (cut < 1f) for (k in 0 until 11) { val a = 0.8f + k * 0.36f; val w = c.radius(a); val p = ScenePath().move(c.x(a), c.y(a)).quad(c.x(a + .14f, .72f), c.y(a + .14f, .72f), c.x(a + .05f, .45f), c.y(a + .05f, .45f)).quad(c.x(a + .30f, .72f), c.y(a + .30f, .72f), c.x(a + .2f), c.y(a + .2f)).close(); if (w > 14f) fill(p, fade(rgb(0xB0522E), 1f - cut)) }
    disc(c.x(0.42f, 0.62f), c.y(0.42f, 0.62f), 7.5f * s, rgb(0xF6EEDC)); disc(c.x(0.42f, 0.62f), c.y(0.42f, 0.62f), 3.4f * s, rgb(0x1A1412))
    if (cut > 0) { // coupe : loges fermées l'une après l'autre, reliées par le siphon
        val n = 26; val shown = ease(t, 1.05f, 1.75f) * n; val fillW = if (t > 2f) 0.5f + 0.5f * cos((dive - 0.2f).coerceAtLeast(0f) * TAU * 1.15f + 1.57f) else 0f
        for (i in n - 1 downTo 0) { val a = 1.35f + i * 0.46f; val on = (shown - (n - 1 - i)).coerceIn(0f, 1f); if (on <= 0f) continue
            val q = c.ribbon(a, a + 0.45f, 0.36f); fill(q, fade(rgb(0xDCEEF0), cut * on)); if (t > 2f) fill(q, fade(rgb(0x3C8FC0), 0.8f * (1f - fillW)))
            stroke(ScenePath().move(c.x(a, .97f), c.y(a, .97f)).quad(c.x(a + .3f, .68f), c.y(a + .3f, .68f), c.x(a, .37f), c.y(a, .37f)), fade(rgb(0x8A6A50), cut * on), 2.4f * c.radius(a) / c.r + 0.5f) }
        val p = ScenePath(); for (i in 0..80) { val a = 1.1f + i * 0.14f; if (i == 0) p.move(c.x(a, .66f), c.y(a, .66f)) else p.line(c.x(a, .66f), c.y(a, .66f)) }; stroke(p, fade(rgb(0xD0562E), cut * ease(t, 1.6f, 1.85f)), 1.8f * s + .4f)
        if (t > 2.2f) { val v = cos((dive - 0.2f) * TAU * 1.15f); arrow(312f, 105f + 24f * v, 312f, 105f - 34f * v, IVORY, 9f) }
    }
}
