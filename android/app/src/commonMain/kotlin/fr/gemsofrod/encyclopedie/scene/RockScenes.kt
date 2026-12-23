package fr.gemsofrod.encyclopedie.scene

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val MAGMA = rgb(0xF2742B)
private val MAGMA_HOT = rgb(0xFFC25A)
private val MAGMA_DEEP = rgb(0x8E2A17)
private val DIAMOND = rgb(0xBFE3EE)
private val GRANITE = intArrayOf(rgb(0xB9A79A), rgb(0xD8CEC2), rgb(0x8E8A86), rgb(0xC79C8C), rgb(0x55524F))
private val WATER = rgb(0x5FA8C4)

/** Comment naît chaque famille de roches ; mêmes sujets et même ordre que RochesMeresInfo. */
object RockScenes {
    val magmatique = ArticleScene("roche_magmatique", 4) { t -> igneous(t) }
    val pegmatite = ArticleScene("roche_pegmatite", 4) { t -> pegmatite(t) }
    val metamorphique = ArticleScene("roche_metamorphique", 4) { t -> metamorphic(t) }
    val sedimentaire = ArticleScene("roche_sedimentaire", 4) { t -> sedimentary(t) }
    val all = listOf(magmatique, pegmatite, metamorphique, sedimentaire)
}

// ---- 1. Roche magmatique : coupe de la croûte, pluton, volcan et cheminée de kimberlite ------

private const val GROUND = 74f
private const val MANTLE = 158f
private const val VOLCANO = 196f
private const val PIPE = 306f

private val pluton = blob(84f, 118f, 62f, 27f, 5, 0.10f)
private val coarse by lazy { Mosaic(16f, 84f, 152f, 152f, 34, 11, GRANITE) }
private val fine by lazy { Mosaic(84f, 4f, 148f, 68f, 190, 3, intArrayOf(rgb(0x4A4443), rgb(0x5C5451), rgb(0x37322F), rgb(0x6A615C))) }

private fun ScenePen.igneous(t: Float) {
    vertical(rect(0f, 0f, SCENE_W, GROUND + 4), 0f, GROUND, rgb(0x101C28), rgb(0x34464C), rgb(0xD09A5E))
    duskDetails(GROUND, t)
    // croûte en couches
    val strata = intArrayOf(rgb(0x5B4A3A), rgb(0x4C3E33), rgb(0x43372F), rgb(0x382E29))
    for (i in strata.indices) {
        val y = GROUND + i * 21f
        val band = ScenePath().move(0f, y)
        for (k in 1..12) band.line(k * 30f, y + if (i == 0) 0f else 3f * wave(k * 0.21f + i * 0.4f))
        fill(band.line(SCENE_W, SCENE_H).line(0f, SCENE_H).close(), strata[i])
        rockTexture({ x -> y + if (i == 0) 0f else 3f * wave(x / 30f * 0.21f + i * 0.4f) }, 19f, strata[i], 40 + i)
    }
    // manteau
    val roof = ScenePath().move(0f, MANTLE)
    for (k in 1..24) roof.line(k * 15f, MANTLE + 3f * wave(k * 0.13f + t * 0.10f))
    vertical(roof.line(SCENE_W, SCENE_H).line(0f, SCENE_H).close(), MANTLE - 4, SCENE_H, rgb(0x7A2413), rgb(0xC24A1E), rgb(0xF08A35))
    for (n in 0 until 9) { val x = 20f + n * 41f + 6f * wave(t * 0.2f + n * .3f); val y = 178f + 9f * wave(n * 0.37f); stroke(ScenePath().move(x - 17f, y).quad(x - 5f, y - 8f, x + 4f, y).quad(x + 12f, y + 6f, x + 20f, y - 1f), fade(rgb(0xFFC46A), 0.32f + 0.14f * wave(t * 0.4f + n * .21f)), 1.7f) }

    // volcan
    val cone = ScenePath().move(VOLCANO - 52f, GROUND + 1).quad(VOLCANO - 20f, GROUND - 8f, VOLCANO - 8f, 34f)
        .line(VOLCANO + 8f, 34f).quad(VOLCANO + 20f, GROUND - 8f, VOLCANO + 52f, GROUND + 1).close()
    fill(cone, rgb(0x46392F))
    fill(ScenePath().move(VOLCANO, 34f).line(VOLCANO + 8f, 34f).quad(VOLCANO + 20f, GROUND - 8f, VOLCANO + 52f, GROUND + 1).line(VOLCANO, GROUND + 1).close(), rgb(0x382D26))

    // ravines du cône et panache de fumée
    for (k in -3..3) line(VOLCANO + k * 2f, 37f, VOLCANO + k * 13f, GROUND - 3f, fade(if (k < 0) rgb(0x6A5644) else rgb(0x241C17), 0.45f), 1.2f)
    for (n in 0 until 7) { val u = (t * 0.32f + n / 7f) % 1f; disc(VOLCANO + 34f * u * u + 4f * wave(u * 1.4f + n), 31f - 31f * u, 3f + 8f * u, fade(rgb(0xB8A898), 0.20f * (1f - u) * wave(u / 2 + 0.05f))) }
    // étape 1 : le magma monte
    val rise = ease(t, 0.05f, 0.85f)
    val cooled = ease(t, 1.05f, 1.9f)
    val feeder = lerp(MANTLE + 6f, 126f, ease(t, 0.05f, 0.45f))
    fill(ScenePath().move(78f, MANTLE + 6).quad(84f, 146f, 82f, feeder).line(94f, feeder).quad(92f, 146f, 100f, MANTLE + 6).close(), mix(MAGMA, rgb(0x6A5A52), cooled))
    lavaCore(88f, MANTLE + 6f, 88f, feeder, 9f, t, 1f - cooled)
    val fillUp = ease(t, 0.35f, 0.95f)
    glow(84f, 118f, 82f, rgb(0xFF7A2A), 0.42f * fillUp * (1f - cooled))
    if (fillUp > 0) clip(pluton) {
        val top = lerp(150f, 86f, fillUp)
        fill(rect(16f, top, 152f, 152f), mix(MAGMA, rgb(0x8A5A44), cooled))
        glow(84f, 128f, 60f, MAGMA_HOT, 0.8f * (1f - cooled) * ease(fillUp, 0.5f, 1f))
        // étape 2 : refroidissement lent, gros cristaux
        if (t > 1f) coarse.draw(this) { x, _ -> ease(t, 1.05f + abs(x - 84f) * -0.003f + 0.2f, 1.95f - abs(x - 84f) * 0.003f) }
    }
    stroke(pluton, fade(rgb(0x2A211C), 0.55f * fillUp), 1.2f)

    val conduit = lerp(MANTLE + 6f, 36f, rise)
    val spent = ease(t, 2.6f, 3f)
    fill(ScenePath().move(VOLCANO - 10f, MANTLE + 6).quad(VOLCANO - 3f, 130f, VOLCANO - 3.5f, conduit).line(VOLCANO + 3.5f, conduit).quad(VOLCANO + 3f, 130f, VOLCANO + 10f, MANTLE + 6).close(), mix(MAGMA, rgb(0x5A2A1E), spent))
    lavaCore(VOLCANO, MANTLE + 6f, VOLCANO, conduit, 7f, t, 1f - spent)

    // étape 3 : la lave sort et fige vite
    val flow = ease(t, 2.02f, 2.55f)
    val frozen = ease(t, 2.4f, 2.85f)
    if (flow > 0) {
        val lava = mix(MAGMA_HOT, rgb(0x2F2A28), frozen)
        val x = VOLCANO + 8f + 40f * flow
        val y = 34f + (GROUND - 34f) * (flow * flow * 0.35f + flow * 0.62f)
        stroke(ScenePath().move(VOLCANO, 35f).line(VOLCANO + 7f, 36f).quad(VOLCANO + 8f + 13f * flow, 34f + 26f * flow, x, y), lava, 7f)
        stroke(ScenePath().move(VOLCANO, 35f).line(VOLCANO - 7f, 36f).quad(VOLCANO - 8f - 9f * flow, 34f + 22f * flow, VOLCANO - 8f - 28f * flow, 34f + 33f * flow), lava, 5f)
        val burst = during(t, 2f, 2.1f, 2.4f, 2.6f)
        glow(VOLCANO, 30f, 34f, MAGMA_HOT, burst)
        for (i in 0 until 12) {
            val u = ((t - 2f) * 2.6f + i * 0.083f) % 1f
            val a = -PI / 2 + (i - 5.5) * 0.13
            val d = 34f * u
            disc(VOLCANO + (cos(a) * d).toFloat(), 34f + (sin(a) * d).toFloat() + 22f * u * u, 1.7f, fade(MAGMA_HOT, burst * (1f - u)))
        }
        // loupe : grains fins
        val lens = ease(t, 2.5f, 2.75f)
        if (lens > 0) {
            line(VOLCANO - 34f, 62f, 141f, 48f, fade(rgb(0xD6B872), lens), 1f)
            clip(oval(116f, 36f, 28f * lens, 28f * lens)) {
                fill(rect(84f, 4f, 148f, 68f), rgb(0x8C2F18))
                fine.draw(this) { gx, gy -> ease(t, 2.55f + ((gx * 7 + gy * 3) % 10) * 0.012f, 2.8f + ((gx * 7 + gy * 3) % 10) * 0.012f) }
            }
            stroke(oval(116f, 36f, 28f * lens, 28f * lens), rgb(0xD6B872), 2f)
        }
    }

    // étape 4 : les diamants du manteau remontent par une cheminée étroite
    val seen = ease(t, 0.1f, 0.6f)
    val up = ease(t, 3.05f, 3.6f)
    if (up > 0) {
        val y = lerp(MANTLE + 8f, GROUND - 1f, up)
        val w = lerp(3f, 15f, up)
        val old = ease(t, 3.65f, 3.95f)
        fill(ScenePath().move(PIPE - 5f, MANTLE + 8).quad(PIPE - 4f, 120f, PIPE - w, y).line(PIPE + w, y).quad(PIPE + 4f, 120f, PIPE + 5f, MANTLE + 8).close(), mix(MAGMA, rgb(0x4F6A66), old))
        lavaCore(PIPE, MANTLE + 8f, PIPE, y, 9f, t, 1f - old)
        glow(PIPE, y, 26f, MAGMA_HOT, 0.8f * (1f - old))
        for (i in 0 until 9) {
            val u = ((t - 3.45f) * 2.4f).coerceIn(0f, 1f)
            val a = -PI / 2 + (i - 4) * 0.22
            if (u > 0f && u < 1f) disc(PIPE + (cos(a) * 30 * u).toFloat(), GROUND + (sin(a) * 30 * u).toFloat() + 16f * u * u, 2f, fade(rgb(0xC9B79A), 1f - u))
        }
    }
    val dice = Dice(21)
    for (i in 0 until 7) {
        val x0 = PIPE - 39f + i * 13f + dice.range(-3f, 3f); val y0 = (if (i % 2 == 0) 178f else 194f) + dice.range(-4f, 4f)
        val go = if (i < 5) ease(t, 3.08f + i * 0.05f, 3.62f + i * 0.05f) else 0f
        val yEnd = 82f + i * 15f
        val xEnd = PIPE + dice.range(-1f, 1f) * lerp(9f, 2.5f, i / 5f)
        val x = lerp(x0, if (go > 0) xEnd else x0, ease(go, 0f, 0.35f)); val y = lerp(y0, yEnd, go)
        octahedron(x, y, 5.6f * seen, DIAMOND)
        if (go >= 1f) sparkle(x + 2, y - 3, 7f, maxOf(0f, wave(t * 1.6f + i * 0.31f)))
    }
}

// ---- 2. Pegmatite : la dernière poche de magma --------------------------------------------

private val pocket = blob(180f, 108f, 142f, 80f, 9, 0.07f, 18)
private val wall by lazy { Mosaic(0f, 0f, SCENE_W, SCENE_H, 150, 41, GRANITE) }

private class Growth(val x: Float, val y: Float, val len: Float, val w: Float, val angle: Float, val color: Int, val flat: Boolean, val at: Float)

private val frame = listOf(
    Growth(58f, 164f, 58f, 19f, 38f, rgb(0xD9D2C6), false, 2.02f), Growth(92f, 186f, 50f, 17f, 14f, rgb(0xC7BFB4), false, 2.10f),
    Growth(292f, 168f, 56f, 20f, -42f, rgb(0xD9C3B4), false, 2.06f), Growth(258f, 188f, 44f, 16f, -16f, rgb(0xCFC8BE), false, 2.14f),
    Growth(70f, 50f, 44f, 15f, 142f, rgb(0xCFC6BB), false, 2.12f), Growth(288f, 48f, 48f, 16f, 216f, rgb(0xD8D0C4), false, 2.04f),
    Growth(180f, 30f, 32f, 13f, 178f, rgb(0xC2B8AC), false, 2.18f)
)
private val gems = listOf(
    Growth(150f, 188f, 104f, 25f, -4f, rgb(0x6FC6D2), true, 3.02f), Growth(196f, 189f, 76f, 21f, 10f, rgb(0x2FA36B), true, 3.10f),
    Growth(118f, 186f, 58f, 15f, -20f, rgb(0xE0739C), false, 3.14f), Growth(232f, 187f, 62f, 17f, 21f, rgb(0xF0A9A0), true, 3.18f),
    Growth(222f, 33f, 50f, 13f, 188f, rgb(0x3E8F5A), false, 3.12f), Growth(132f, 34f, 42f, 12f, 168f, rgb(0xC46AA8), false, 3.2f)
)

private fun ScenePen.pegmatite(t: Float) {
    vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, SCENE_H, mix(rgb(0xE0702C), rgb(0x4A3F3A), ease(t, 0.9f, 1.5f)), mix(rgb(0xB6431F), rgb(0x3D3430), ease(t, 0.9f, 1.5f)))
    if (t < 1f) for (i in 0 until 7) glow(30f + i * 52f, 105f + 50f * wave(i * 0.37f + t * 0.3f), 46f, MAGMA_HOT, 0.5f * (1f - ease(t, 0.5f, 1f)))
    if (t < 1.2f) for (n in 0 until 16) { val x = 40f + (n * 83 % 280); val y = 36f + (n * 57 % 140) + 5f * wave(t * 0.5f + n * .2f); stroke(ScenePath().move(x - 20f, y).quad(x - 6f, y - 10f, x + 5f, y).quad(x + 14f, y + 8f, x + 24f, y - 2f), fade(rgb(0xFFD98A), 0.40f * (1f - ease(t, 0.8f, 1.2f))), 2f) }
    // étape 1 : le granite fige depuis les bords, il reste une poche
    wall.draw(this) { x, y ->
        val dx = (x - 180f) / 180f; val dy = (y - 105f) / 105f
        val edge = maxOf(abs(dx), abs(dy))
        ease(t, 0.95f - edge * 0.9f, 1.15f - edge * 0.75f).coerceAtMost(1f)
    }
    val open = ease(t, 0.72f, 1f)
    if (open <= 0f) return
    clip(pocket) {
        val calm = ease(t, 1f, 1.7f)
        vertical(rect(0f, 0f, SCENE_W, SCENE_H), 28f, 188f, fade(mix(rgb(0xD9652A), rgb(0x1B3A44), calm), open), fade(mix(rgb(0xF29A45), rgb(0x2D5C63), calm), open))
        glow(180f, 108f, 120f, mix(MAGMA_HOT, rgb(0x6FB6BE), calm), 0.45f * open)
        // étape 2 : eau et éléments rares
        val rare = intArrayOf(rgb(0x8BE0E6), rgb(0xF08CB4), rgb(0x7CD992), rgb(0xE8C35E))
        val dice = Dice(77)
        val shown = ease(t, 1.05f, 1.5f)
        for (i in 0 until 54) {
            val bx = dice.range(52f, 308f); val by = dice.range(42f, 176f); val k = dice.next()
            val g = gems[i % gems.size]
            val pull = ease(t, 3f + k * 0.35f, 3.4f + k * 0.4f)
            val x = lerp(bx + 7f * wave(t * 0.35f + k), g.x, pull); val y = lerp(by + 6f * wave(t * 0.28f + k * 3), g.y + if (g.y > 100) -g.len * 0.4f else g.len * 0.4f, pull)
            disc(x, y, 2.3f, fade(rare[i % 4], shown * (1f - ease(pull, 0.6f, 1f))))
        }
        for (i in 0 until 16) {
            val u = (t * 0.45f + i * 0.137f) % 1f
            stroke(oval(60f + (i * 53 % 240), lerp(184f, 34f, u), 2.6f + i % 3, 2.6f + i % 3), fade(rgb(0xDDF3F5), 0.55f * calm * wave(u / 2) * (1f - ease(t, 3.3f, 3.8f))), 0.9f)
        }
        // étape 3 : gros cristaux le long des parois ; étape 4 : les pierres fines
        for (g in frame) { val u = ease(t, g.at, g.at + 0.75f); prism(g.x, g.y, g.len * u, g.w * (0.4f + 0.6f * u), g.angle, g.color, g.flat) }
        for (g in gems) { val u = ease(t, g.at, g.at + 0.68f); prism(g.x, g.y, g.len * u, g.w * (0.35f + 0.65f * u), g.angle, g.color, g.flat) }
        if (t > 3.6f) { sparkle(146f, 96f, 9f, wave((t - 3.6f) * 1.2f)); sparkle(209f, 120f, 7f, wave((t - 3.7f) * 1.5f)); sparkle(222f, 74f, 6f, wave((t - 3.65f) * 1.3f)) }
    }
    stroke(pocket, fade(rgb(0x3A2C25), 0.7f * open), 2f)
}

// ---- 3. Roche métamorphique : chaleur, pression, réorganisation -------------------------------

private val BANDS = intArrayOf(rgb(0x6D6A5E), rgb(0xE4DDD0), rgb(0x59625C), rgb(0x8A7762), rgb(0xD9D0C2), rgb(0x4B5450))

private fun ScenePen.metamorphic(t: Float) {
    val buried = ease(t, 0.05f, 0.9f)
    val fold = ease(t, 1.1f, 1.95f)
    val order = ease(t, 2.05f, 2.8f)
    val heat = ease(t, 0.9f, 1.5f) * (1f - 0.65f * ease(t, 3.2f, 3.9f))
    fill(rect(0f, 0f, SCENE_W, SCENE_H), rgb(0x2B2622))
    vertical(rect(0f, 0f, SCENE_W, 60f), 0f, 56f, rgb(0x16262A), rgb(0x9A7F58))

    // les couches descendent sous le poids de celles qui s'empilent au-dessus
    val shift = lerp(-6f, 34f, buried)
    val cover = Dice(4)
    fun top(i: Int, x: Float): Float {
        val u = (x - 180f) / 180f
        return shift + 14f + i * 25f - fold * (17f * cos(u * 2.6f * PI.toFloat()) * (0.55f + i * 0.11f)) + 1.6f * wave(x * 0.012f + i * 0.3f)
    }
    fun band(from: (Float) -> Float, to: (Float) -> Float): ScenePath {
        val p = ScenePath().move(0f, from(0f))
        for (k in 1..36) p.line(k * 10f, from(k * 10f))
        for (k in 36 downTo 0) p.line(k * 10f, to(k * 10f))
        return p.close()
    }
    if (buried > 0) {
        val y0 = lerp(16f, 2f, buried)
        fill(band({ y0 + 2f * wave(it * 0.006f) }, { top(0, it) + 1 }), rgb(0x77684F))
        for (i in 0 until 40) { val x = cover.range(0f, SCENE_W); val y = lerp(y0 + 4, top(0, x) - 3, cover.next()); disc(x, y, 1.1f, fade(rgb(0xB39F78), buried)) }
    }
    val warm = rgb(0xE2571F)
    for (i in BANDS.indices) {
        val tone = mix(BANDS[i], warm, heat * (0.05f + 0.06f * i))
        fill(band({ top(i, it) }, { if (i == BANDS.lastIndex) SCENE_H else top(i + 1, it) + 0.6f }), tone)
        rockTexture({ top(i, it) }, 21f, tone, 60 + i, 0.8f, 14)
    }
    // les minéraux : en désordre, puis couchés le long des plis
    val dice = Dice(19)
    for (n in 0 until 170) {
        val i = n % BANDS.size
        val x = dice.range(2f, 358f); val d = dice.range(4f, if (i == BANDS.lastIndex) 40f else 21f)
        val y = top(i, x) + d
        val slope = kotlin.math.atan2(top(i, x + 3) - top(i, x - 3), 6f)
        val a = lerp(dice.range(-1.5f, 1.5f), slope, order)
        val l = lerp(2.4f, 6.4f, order); val h = lerp(1.7f, 1f, order)
        val c = cos(a); val s = sin(a)
        val color = if (BANDS[i] == rgb(0xE4DDD0) || BANDS[i] == rgb(0xD9D0C2)) rgb(0xA99F8E) else if (n % 3 == 0) rgb(0xC8BFA8) else rgb(0x2F3632)
        fill(poly(x - c * l, y - s * l, x - s * h, y + c * h, x + c * l, y + s * l, x + s * h, y - c * h), fade(color, 0.72f))
    }
    glow(180f, 236f, 190f, rgb(0xFF7A2A), 0.62f * heat)
    // pression des deux côtés
    val push = during(t, 1.02f, 1.2f, 2.6f, 3f)
    if (push > 0) {
        val d = 5f * wave(t * 1.1f)
        for (y in floatArrayOf(84f, 124f, 164f)) {
            arrow(6f + d, y, 46f + d, y, fade(rgb(0xF3E3B4), push), 9f)
            arrow(354f - d, y, 314f - d, y, fade(rgb(0xF3E3B4), push), 9f)
        }
        for (i in 0 until 5) { val x = 76f + i * 52f; val u = (t * 0.9f + i * 0.2f) % 1f; arrow(x, 204f - 10f * u, x, 178f - 10f * u, fade(rgb(0xFFB35C), push * wave(u / 2)), 6f) }
    }
    // étape 4 : rubis dans le marbre, grenats dans le schiste
    val spots = arrayOf(floatArrayOf(96f, 1f, 9f), floatArrayOf(172f, 1f, 11f), floatArrayOf(262f, 1f, 9.5f), floatArrayOf(132f, 4f, 9f), floatArrayOf(232f, 4f, 10f), floatArrayOf(60f, 2f, 7f), floatArrayOf(206f, 2f, 7.5f), floatArrayOf(302f, 2f, 7f), floatArrayOf(300f, 4f, 7.5f))
    spots.forEachIndexed { k, s ->
        val i = s[1].toInt(); val u = ease(t, 3.02f + k * 0.045f, 3.45f + k * 0.045f)
        val y = top(i, s[0]) + 12.5f
        facetedGrain(s[0], y, s[2] * u, if (i == 2) rgb(0x8E2B2B) else rgb(0xD8143C), if (i == 2) 8 else 6, k * 0.5f)
        if (u >= 1f) sparkle(s[0] - 2, y - 4, 7f, maxOf(0f, wave(t * 1.4f + k * 0.27f)) * 0.9f)
    }
}

// ---- 4. Roche sédimentaire : dépôt, cimentation, eau chargée de silice, opale ---------------------

private val SAND = intArrayOf(rgb(0xB9966A), rgb(0xC9AC7E), rgb(0xA07C55), rgb(0xD6BE93), rgb(0x8F6E4E))
// fissure qui descend de la surface et s'élargit en veines horizontales, comme dans les grès d'Australie
private val vein = ScenePath().move(172f, 72f).line(184f, 72f).line(180f, 92f).line(188f, 108f)
    .quad(222f, 103f, 252f, 110f).quad(288f, 112f, 312f, 121f).quad(284f, 126f, 254f, 126f).quad(222f, 131f, 190f, 127f)
    .line(184f, 146f).quad(214f, 147f, 240f, 156f).quad(212f, 164f, 184f, 162f).quad(150f, 170f, 118f, 160f).quad(146f, 150f, 172f, 147f)
    .line(176f, 128f).quad(132f, 134f, 104f, 126f).quad(76f, 124f, 50f, 114f).quad(84f, 108f, 112f, 111f).quad(146f, 106f, 175f, 109f)
    .line(169f, 93f).close()
private val opalTiles by lazy {
    Mosaic(48f, 70f, 314f, 172f, 260, 8, intArrayOf(rgb(0x4FC3D9), rgb(0x6BE08A), rgb(0xF2A65A), rgb(0xE86A8A), rgb(0x7C8CF0), rgb(0xF4E285), rgb(0xDFF1EE)))
}

private fun ScenePen.sedimentary(t: Float) {
    val dry = ease(t, 1.95f, 2.25f)
    val climate = ease(t, 3f, 3.4f)
    vertical(rect(0f, 0f, SCENE_W, 80f), 0f, 74f, mix(rgb(0x1B3038), rgb(0x3A4A48), climate), mix(rgb(0x54757A), rgb(0xD9A35E), climate))
    if (climate > 0.5f) duskDetails(74f, t, climate)
    glow(300f, 26f, 40f, rgb(0xFFE0A0), 0.75f * climate); disc(300f, 26f, 10f, fade(rgb(0xFFE9BE), climate))

    // le lit monte à mesure que les grains se déposent, puis se tasse
    val settle = ease(t, 0.05f, 1.35f)
    val pressed = ease(t, 1.3f, 1.9f)
    val bed = lerp(206f, 60f, settle) + 14f * pressed
    // eau
    val sea = lerp(20f, 74f, dry)
    if (dry < 1f) {
        fill(rect(0f, sea, SCENE_W, SCENE_H), fade(rgb(0x2E6677), 1f - dry))
        vertical(rect(0f, sea, SCENE_W, SCENE_H), sea, SCENE_H, fade(rgb(0x4E95A8), 0.9f * (1f - dry)), fade(rgb(0x1D4A5A), 0.95f * (1f - dry)))
        clip(rect(0f, sea, SCENE_W, maxOf(bed, sea + 1f))) { seaLight(t, SCENE_H, 1f - dry) }
        val ripple = ScenePath().move(0f, sea)
        for (k in 1..36) ripple.line(k * 10f, sea + 1.6f * wave(k * 0.14f + t * 0.8f))
        stroke(ripple, fade(rgb(0xCDE9EC), 0.7f * (1f - dry)), 1.4f)
    }
    val layers = 7
    val step = (SCENE_H - bed) / layers
    for (i in 0 until layers) {
        val y = SCENE_H - (i + 1) * step
        val p = ScenePath().move(0f, y)
        for (k in 1..18) p.line(k * 20f, y + 2.2f * (1f - pressed * 0.6f) * wave(k * 0.17f + i * 0.31f))
        fill(p.line(SCENE_W, y + step + 3).line(0f, y + step + 3).close(), mix(SAND[i % SAND.size], dark(SAND[i % SAND.size], 0.35f), 0.35f + 0.4f * pressed))
        rockTexture({ x -> y + 2.2f * (1f - pressed * 0.6f) * wave(x / 20f * 0.17f + i * 0.31f) }, step, SAND[i % SAND.size], 20 + i, 0.7f, 7)
    }
    // grains : serrés et cimentés à la fin
    val dice = Dice(63)
    for (n in 0 until 210) {
        val x = dice.range(0f, SCENE_W); val v = dice.next(); val r = dice.range(1.3f, 2.9f)
        val y = lerp(SCENE_H, bed + 3, v)
        if (y < SCENE_H - 1) disc(x, y, r, fade(light(SAND[n % SAND.size], 0.12f), 0.85f - 0.45f * pressed))
    }
    // étape 1 : les grains tombent
    val fall = during(t, 0f, 0.1f, 1.1f, 1.4f)
    val drop = Dice(5)
    if (fall > 0) for (n in 0 until 60) {
        val x0 = drop.range(0f, SCENE_W); val u = (t * 0.8f + drop.next()) % 1f
        val y = lerp(sea + 2, bed, u)
        disc(x0 + 5f * wave(u + n * 0.1f), y, 1.3f + n % 3 * 0.6f, fade(SAND[n % SAND.size], fall))
    }
    val weight = during(t, 1.2f, 1.4f, 1.75f, 1.95f)
    if (weight > 0) for (i in 0 until 5) { val x = 50f + i * 65f; val d = 8f * pressed; arrow(x, 28f + d, x, 54f + d, fade(rgb(0xF3E3B4), weight), 7f) }

    // étape 3 : l'eau s'infiltre, chargée de silice
    val crack = ease(t, 2f, 2.3f)
    if (crack > 0) clip(vein) {
        fill(rect(40f, 60f, 320f, lerp(72f, 176f, crack)), rgb(0x241C18))
        val level = lerp(174f, 106f, ease(t, 2.35f, 2.98f))
        vertical(rect(40f, level, 320f, 176f), level, 176f, fade(rgb(0x8CC9D6), 0.95f), WATER)
        val opal = ease(t, 3.05f, 3.75f)
        if (opal > 0) {
            fill(rect(40f, lerp(174f, 70f, opal), 320f, 176f), rgb(0xCFE6E4))
            opalTiles.draw(this, 0.9f) { x, y -> ease(opal, (172f - y) / 132f, (172f - y) / 132f + 0.22f) * (0.55f + 0.45f * abs(wave(t * 0.45f + x * 0.013f + y * 0.021f))) }
        }
    }
    val rain = during(t, 2.02f, 2.15f, 2.8f, 3f)
    if (rain > 0) {
        for (n in 0 until 34) { val u = (t * 2.2f + n * 0.381f) % 1f; val x = n * 61 % 360f; line(x, 72f * u, x - 1.5f, 72f * u + 7f, fade(rgb(0xBFE2EA), rain * 0.8f), 1.2f) }
        for (n in 0 until 9) { val u = (t * 1.1f + n * 0.111f) % 1f; disc(178f + 3f * wave(u * 2 + n), lerp(74f, 152f, u), 2f, fade(rgb(0xDDF6FA), rain)) }
    }
    if (crack > 0) stroke(vein, fade(rgb(0x3A2A20), 0.75f * crack), 1.4f)
    if (t > 3f) for (n in 0 until 5) { val u = (t * 0.7f + n * 0.2f) % 1f; stroke(ScenePath().move(168f + n * 8f, 70f - 26f * u).quad(172f + n * 8f, 65f - 26f * u, 168f + n * 8f, 60f - 26f * u), fade(rgb(0xF4EAD2), 0.6f * wave(u / 2) * (1f - ease(t, 3.5f, 3.9f))), 1.3f) }
    if (t > 3.6f) { sparkle(112f, 119f, 8f, maxOf(0f, wave(t * 1.3f))); sparkle(246f, 116f, 7f, maxOf(0f, wave(t * 1.3f + 0.4f))) }
}
