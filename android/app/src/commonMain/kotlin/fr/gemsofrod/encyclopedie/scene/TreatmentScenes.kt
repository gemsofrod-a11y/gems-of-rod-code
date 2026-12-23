package fr.gemsofrod.encyclopedie.scene

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Ce que chaque traitement fait à la pierre ; même ordre que TreatmentsInfo. */
object TreatmentScenes {
    val all = listOf(
        ArticleScene("traitement_chauffage", 3) { t -> heating(t) },
        ArticleScene("traitement_huilage", 3) { t -> oiling(t) },
        ArticleScene("traitement_irradiation", 3) { t -> irradiation(t) },
        ArticleScene("traitement_diffusion", 3) { t -> diffusion(t) },
        ArticleScene("traitement_verre", 3) { t -> leadGlass(t) },
        ArticleScene("traitement_teinture", 3) { t -> dyeing(t) },
        ArticleScene("traitement_blanchiment", 3) { t -> bleaching(t) },
        ArticleScene("traitement_hpht", 3) { t -> hpht(t) },
        ArticleScene("traitement_enrobage", 3) { t -> coating(t) },
        ArticleScene("traitement_stabilisation", 3) { t -> stabilising(t) },
        ArticleScene("traitement_laser", 3) { t -> laser(t) }
    )
}

private const val GX = 180f
private const val GY = 104f
private val round = oval(GX, GY, 78f, 78f)

private fun ScenePen.flames(y: Float, a: Float, t: Float) {
    if (a <= 0.01f) return
    for (i in 0 until 9) {
        val x = 84f + i * 24f; val h = (24f + 12f * wave(t * 2.3f + i * 0.31f)) * a
        fill(ScenePath().move(x - 11f, y).quad(x - 10f, y - h * 0.6f, x + 3f * wave(t * 1.7f + i * .2f), y - h).quad(x + 10f, y - h * 0.6f, x + 11f, y).close(), fade(rgb(0xF2742B), 0.9f * a))
        fill(ScenePath().move(x - 5f, y).quad(x - 5f, y - h * 0.4f, x, y - h * 0.62f).quad(x + 5f, y - h * 0.4f, x + 5f, y).close(), fade(rgb(0xFFD36E), a))
    }
}

/** Réseau de fissures d'une pierre ronde. */
private val cracks = listOf(
    floatArrayOf(112f, 66f, 132f, 78f, 146f, 74f, 168f, 92f, 180f, 90f), floatArrayOf(252f, 78f, 232f, 90f, 222f, 88f, 202f, 108f),
    floatArrayOf(196f, 180f, 190f, 158f, 200f, 146f, 192f, 128f), floatArrayOf(124f, 156f, 144f, 144f, 150f, 130f, 166f, 124f), floatArrayOf(206f, 32f, 200f, 50f, 208f, 62f, 200f, 78f)
)

private fun ScenePen.heating(t: Float) {
    val hot = during(t, 0.6f, 1.1f, 2.05f, 2.45f); val done = ease(t, 1.2f, 2.1f)
    studio(mix(rgb(0x35503F), rgb(0x6A3318), hot))
    glow(GX, GY, 150f, rgb(0xFF8A3A), 0.7f * hot)
    val c = mix(rgb(0x8FA6C2), rgb(0x1F4FC4), done)
    brilliant(GX, 96f, 74f, mix(c, rgb(0xF08A4A), 0.45f * hot), 0.1f + t * 0.06f)
    // aiguilles de rutile qui se dissolvent
    val d = Dice(12)
    clip(oval(GX, 96f, 70f, 70f)) {
        for (i in 0 until 48) {
            val x = d.range(118f, 242f); val y = d.range(36f, 156f); val a = (i % 3) * PI.toFloat() / 3f + 0.2f; val k = d.next()
            val l = 9f * (1f - ease(t, 1.1f + k * 0.5f, 1.5f + k * 0.55f))
            if (l > 0.4f) line(x - l * cos(a), y - l * sin(a), x + l * cos(a), y + l * sin(a), fade(rgb(0xF4F1E4), 0.75f), 0.9f)
        }
    }
    flames(206f, hot, t)
    // thermomètre
    val u = ease(t, 0.55f, 1.4f) * (1f - ease(t, 2.1f, 2.8f))
    line(318f, 40f, 318f, 160f, rgb(0xDCE3DC), 11f); line(318f, 158f, 318f, 158f - 112f * maxOf(u, 0.06f), rgb(0xE2412B), 6f); disc(318f, 168f, 11f, rgb(0xDCE3DC)); disc(318f, 168f, 8f, rgb(0xE2412B))
    if (t > 2.4f) { sparkle(156f, 66f, 13f, wave((t - 2.4f) * 0.9f)); sparkle(208f, 116f, 9f, maxOf(0f, wave((t - 2.5f) * 1.1f))) }
}

private fun ScenePen.oiling(t: Float) {
    studio()
    val oil = ease(t, 1.15f, 1.95f)
    brilliant(GX, GY, 78f, mix(rgb(0x3E8F68), EMERALD, oil), 0.1f + t * 0.05f)
    val open = ease(t, 0.1f, 0.6f)
    cracks.forEachIndexed { i, v ->
        val fill = ease(t, 1.1f + i * 0.08f, 1.5f + i * 0.1f)
        stroke(partOf(v, open), fade(rgb(0xF2F7EE), 0.95f * (1f - fill) + 0.13f), 3.2f)
        if (fill > 0) stroke(partOf(v, fill), fade(rgb(0xD9C24A), 0.75f * (1f - ease(t, 1.9f, 2.4f))), 3f)
    }
    // gouttes d'huile
    for (i in 0 until 7) {
        val u = ease(t, 0.85f + i * 0.09f, 1.15f + i * 0.09f); val gone = ease(t, 1.15f + i * 0.09f, 1.3f + i * 0.09f)
        if (u > 0 && gone < 1) { val x = 118f + i * 21f; val y = lerp(-8f, 40f + 12f * abs(i - 3), u); fill(ScenePath().move(x, y - 9f).quad(x + 8f, y + 2f, x, y + 6f).quad(x - 8f, y + 2f, x, y - 9f).close(), fade(rgb(0xE8CF57), 1f - gone)) }
    }
    // loupe : l'huile se voit encore de près
    val lens = ease(t, 2.35f, 2.65f)
    if (lens > 0) {
        val r = 40f * lens; val x = 268f; val y = 62f
        line(x + 26f * lens, y + 28f * lens, x + 56f * lens, y + 60f * lens, rgb(0x7A5B2A), 9f)
        clip(oval(x, y, r, r)) {
            fill(rect(220f, 10f, 320f, 110f), rgb(0x1B7E4E))
            stroke(crack(222f, 40f, 250f, 58f, 268f, 52f, 292f, 76f, 316f, 78f), fade(rgb(0xE8CF57), 0.85f), 7f)
            stroke(crack(222f, 40f, 250f, 58f, 268f, 52f, 292f, 76f, 316f, 78f), rgb(0xF7EDB0), 1.4f)
            for (k in 0 until 4) stroke(oval(246f + k * 14f, 56f + (k % 2) * 8f + k * 3f, 2.6f, 2.6f), rgb(0xFFFFFF), 1f)
        }
        stroke(oval(x, y, r, r), GOLD, 3.5f)
    }
}

private fun ScenePen.irradiation(t: Float) {
    val beam = during(t, 0.7f, 0.9f, 1.75f, 1.95f); val brown = ease(t, 0.9f, 1.8f); val heat = during(t, 2.05f, 2.25f, 2.65f, 2.95f); val blue = ease(t, 2.2f, 2.75f)
    studio(mix(rgb(0x35503F), rgb(0x5B4B6E), beam * 0.7f))
    val c = mix(mix(rgb(0xE4ECEC), rgb(0x8A6A3E), brown), rgb(0x2E8FCB), blue)
    brilliant(GX, GY, 76f, c, 0.1f + t * 0.06f)
    // faisceau
    fill(poly(0f, 78f, 34f, 84f, 34f, 124f, 0f, 130f), STEEL); fill(rect(32f, 88f, 42f, 120f), GOLD)
    if (beam > 0) for (i in 0 until 5) {
        val y = 88f + i * 8f; line(42f, y, 104f, y, fade(rgb(0xC79BFF), 0.35f * beam), 5f)
        for (k in 0 until 4) { val u = (t * 2.2f + k * 0.25f + i * 0.11f) % 1f; disc(lerp(42f, 250f, u), y, 2.6f, fade(rgb(0xF1E3FF), beam * (1f - ease(u, 0.75f, 1f)))) }
    }
    // centres colorés créés dans la matière
    val d = Dice(41)
    clip(round) { for (i in 0 until 40) { val x = d.range(108f, 252f); val y = d.range(32f, 176f); val u = ease(t, 0.9f + (x - 108f) / 220f, 1.1f + (x - 108f) / 220f); disc(x, y, 3f * u, fade(mix(rgb(0x4E3617), rgb(0xBFE9FF), blue), 0.65f * (1f - ease(t, 2.6f, 2.9f)))) } }
    flames(208f, heat, t)
    if (t > 2.7f) sparkle(158f, 74f, 13f, wave((t - 2.7f) * 1.6f))
}

private fun ScenePen.diffusion(t: Float) {
    val heat = during(t, 0.35f, 0.7f, 1.8f, 2f)
    studio(mix(rgb(0x35503F), rgb(0x6A3318), heat))
    glow(GX, 96f, 150f, rgb(0xFF8A3A), 0.6f * heat)
    val cutLine = lerp(50f, 64f, ease(t, 2.1f, 2.7f))
    // coupe de deux pierres : diffusion classique (en surface) et au béryllium (dans la masse)
    val soak = ease(t, 0.8f, 1.85f)
    for (s in 0..1) {
        val x = 98f + s * 164f; val shape = profile(x, 76f, 68f)
        // repolir abaisse la table : tout ce qui dépasse la ligne a disparu
        shadow(x, 150f, 46f, 9f, 0.7f)
        clip(rect(0f, if (t > 2.1f) cutLine else 0f, SCENE_W, SCENE_H)) { clip(shape) {
            fill(rect(x - 70f, 40f, x + 70f, 150f), rgb(0xE9E6E2))
            val c = if (s == 0) rgb(0x2050C0) else rgb(0xF08A3C)
            if (s == 0) for (k in 0 until 4) stroke(shape, fade(c, 0.32f * soak), (5f + k * 6f) * soak)
            else for (k in 0 until 9) stroke(shape, fade(c, 0.20f * soak), (6f + k * 15f) * soak)
            val e = floatArrayOf(-0.97f, -0.45f, 0.1f, 0.6f, 0.97f)
            for (i in 0..3) fill(poly(x + e[i] * 68f, 79f, x + e[i + 1] * 68f, 79f, x, 135f), fade(if (i % 2 == 0) rgb(0xFFFFFF) else (0xFF shl 24), 0.13f))
        }
        stroke(shape, fade(IVORY, 0.8f), 1.2f); line(x - 68f, 77f, x + 68f, 77f, fade(IVORY, 0.45f), 1f) }
        val d = Dice(61 + s)
        for (i in 0 until 34) {
            val a = d.next() * 2 * PI.toFloat(); val k = d.next()
            val u = ease(t, 0.15f + k * 1.1f, 0.7f + k * 1.2f)
            val r0 = 96f; val r1 = if (s == 0) 60f else 60f * k
            val r = lerp(r0, r1, u)
            disc(x + r * cos(a) * 0.86f, 84f + r * sin(a) * 0.62f, 2.7f, fade(if (s == 0) rgb(0x6E9BFF) else rgb(0xFFC48A), ease(t, 0.05f, 0.25f) * (1f - ease(u, 0.8f, 1f))))
        }
    }
    flames(208f, heat, t)
    // étape 3 : repolir enlève la couleur de surface
    if (t > 2.05f) for (s in 0..1) {
        val x = 98f + s * 164f; val w = x + 34f * wave(t * 1.6f); val a = 1f - ease(t, 2.75f, 2.95f)
        line(x - 50f, cutLine, x + 50f, cutLine, IVORY, 1.6f)
        fill(rect(w - 34f, cutLine - 14f, w + 34f, cutLine - 1f), fade(STEEL, a)); fill(rect(w - 34f, cutLine - 14f, w + 34f, cutLine - 11f), fade(light(STEEL, 0.5f), a))
        for (n in 0 until 6) { val u = (t * 3f + n * .381f) % 1f; disc(w + 36f + 20f * u, cutLine - 8f * u + n % 3, 1.3f, fade(rgb(0xDDF4FA), a * (1f - u))) }
    }
}

private fun ScenePen.leadGlass(t: Float) {
    studio()
    val fillUp = ease(t, 1.1f, 1.9f); val clear = ease(t, 1.5f, 2f)
    brilliant(GX, GY, 78f, mix(rgb(0x9A5560), RUBY, clear), 0.1f + t * 0.05f)
    clip(round) {
        (cracks + listOf(floatArrayOf(108f, 110f, 132f, 108f, 150f, 116f, 172f, 108f, 196f, 116f, 226f, 110f, 252f, 122f), floatArrayOf(150f, 30f, 156f, 52f, 148f, 72f, 158f, 96f, 150f, 116f))).forEachIndexed { i, v ->
            stroke(partOf(v, ease(t, 0.05f, 0.6f)), fade(rgb(0xF3E4E2), 0.95f * (1f - fillUp) + 0.08f), 5f)
            val u = ease(t, 1.05f + i * 0.05f, 1.6f + i * 0.05f)
            if (u > 0) stroke(partOf(v, u), fade(mix(rgb(0xFFB040), rgb(0xF0A8B4), clear), 0.55f - 0.32f * clear), 5f)
        }
        // éclair bleu et bulles : la signature du verre
        val flash = ease(t, 2.05f, 2.3f)
        if (flash > 0) {
            val f = maxOf(0f, wave(t * 1.4f)); cracks.forEach { stroke(partOf(it, 1f), fade(rgb(0x5FA8FF), 0.95f * f * flash), 4.5f) }
            stroke(partOf(floatArrayOf(108f, 110f, 132f, 108f, 150f, 116f, 172f, 108f, 196f, 116f, 226f, 110f, 252f, 122f), 1f), fade(rgb(0xFF9A3C), 0.9f * maxOf(0f, wave(t * 1.4f + .5f)) * flash), 4.5f)
            for (i in 0 until 11) stroke(oval(122f + i * 12f, 110f + 5f * wave(i * 0.37f), 2.6f, 2.6f), fade(rgb(0xFFFFFF), 0.9f * flash), 1f)
        }
    }
    // creuset qui verse le verre fondu
    val pour = during(t, 0.7f, 0.95f, 1.6f, 1.85f)
    if (pour > 0) {
        fill(ScenePath().move(96f, 4f).line(142f, 14f).quad(140f, 40f, 112f, 34f).quad(92f, 28f, 96f, 4f).close(), fade(rgb(0x7C7F80), pour))
        line(141f, 16f, 146f, 36f, fade(rgb(0xFFB040), pour), 6f); glow(146f, 36f, 26f, rgb(0xFFB040), 0.8f * pour)
    }
}

private val pores by lazy { val d = Dice(17); List(70) { floatArrayOf(d.range(96f, 264f), d.range(34f, 176f), d.range(2f, 5.5f)) } }

private fun ScenePen.dyeing(t: Float) {
    studio()
    val c = rgb(0xE0DDD0); val dye = rgb(0x1FA05A)
    dome(GX, GY, 92f, 74f, c)
    val body = oval(GX, GY, 91f, 73f)
    val soak = ease(t, 1f, 1.95f)
    val veins = listOf(floatArrayOf(92f, 84f, 128f, 92f, 150f, 80f, 188f, 96f, 224f, 86f, 268f, 98f), floatArrayOf(120f, 158f, 146f, 138f, 178f, 144f, 210f, 126f, 256f, 136f), floatArrayOf(164f, 32f, 170f, 58f, 160f, 82f, 172f, 110f, 162f, 144f, 170f, 176f))
    clip(body) {
        if (soak > 0) fill(body, fade(dye, 0.42f * soak))
        veins.forEach { v ->
            for (k in 3 downTo 1) if (soak > 0) stroke(partOf(v, 1f), fade(dye, 0.2f * soak), 6f * k * soak)
            stroke(partOf(v, ease(t, 0.05f, 0.5f)), mix(rgb(0x9C9582), rgb(0x0C5A30), soak), 1.8f)
        }
        pores.forEachIndexed { i, p -> val u = ease(t, i * 0.006f, 0.3f + i * 0.006f); disc(p[0], p[1], p[2] * u * 0.8f, mix(rgb(0xA8A18E), rgb(0x0F7A42), soak)) }
    }
    // pinceau de colorant
    val brush = during(t, 0.7f, 0.95f, 1.75f, 2f)
    if (brush > 0) {
        val x = GX + 62f * wave(t * 1.1f); val y = 44f
        line(x + 6f, y - 10f, x + 40f, y - 66f, fade(rgb(0x9A6B34), brush), 7f)
        fill(ScenePath().move(x - 2f, y - 16f).quad(x - 14f, y - 2f, x - 6f, y + 10f).quad(x + 10f, y + 4f, x + 14f, y - 8f).close(), fade(dye, brush))
    }
    // coton : la couleur part
    val swab = ease(t, 2.15f, 2.4f)
    if (swab > 0) {
        val x = lerp(330f, 226f, swab) + 9f * wave(t * 2.2f); val y = 78f
        line(x + 8f, y - 6f, x + 96f, y - 62f, rgb(0xE7DEC8), 4f)
        dome(x, y, 20f, 15f, mix(rgb(0xFBFAF4), dye, 0.75f * ease(t, 2.45f, 2.9f)))
    }
}

private fun ScenePen.bleaching(t: Float) {
    studio()
    val act = ease(t, 1.05f, 1.95f); val fix = ease(t, 2.15f, 2.85f)
    val c = mix(mix(rgb(0x8FA876), rgb(0xE6EADC), act), rgb(0xA5D9A4), fix)
    dome(GX, 100f, 90f, 62f, c)
    clip(oval(GX, 100f, 89f, 61f)) {
        val d = Dice(23)
        for (i in 0 until 22) { val x = d.range(98f, 262f); val y = d.range(44f, 156f); fill(blob(x, y, d.range(8f, 20f), d.range(5f, 12f), i + 3, 0.25f), fade(rgb(0x7A4A22), 0.55f * (1f - ease(t, 1f + d.next() * 0.4f, 1.55f + d.next() * 0.35f)))) }
        // la matière sort poreuse, puis la résine comble
        pores.forEachIndexed { i, p -> val y = 100f + (p[1] - 105f) * 0.85f; val u = ease(t, 1.4f + i * 0.005f, 1.8f + i * 0.005f); if (u > 0) disc(p[0], y, p[2] * 0.75f * u, mix(rgb(0x8E9484), rgb(0xD6F0C8), fix)) }
    }
    // bain
    val bath = during(t, 0.65f, 0.95f, 1.85f, 2.1f)
    if (bath > 0) {
        val y = lerp(214f, 46f, bath)
        vertical(rect(52f, y, 308f, 196f), 40f, 196f, fade(rgb(0xBFE8E4), 0.42f), fade(rgb(0x5FB0B8), 0.5f))
        for (i in 0 until 16) { val u = (t * 1.1f + i * 0.382f) % 1f; stroke(oval(66f + i * 15f, lerp(190f, y + 5f, u), 3f, 3f), fade(rgb(0xF2FFFF), 0.8f * bath * wave(u / 2)), 1f) }
    }
    stroke(ScenePath().move(48f, 34f).line(48f, 198f).line(312f, 198f).line(312f, 34f), fade(rgb(0xDDE8E6), 0.75f), 3f)
    if (fix > 0 && fix < 1) for (i in 0 until 6) { val u = (t * 1.3f + i * 0.17f) % 1f; disc(110f + i * 28f, lerp(8f, 50f, u), 4f, fade(rgb(0xE9D98C), wave(u / 2))) }
}

private fun ScenePen.hpht(t: Float) {
    val press = ease(t, 0.55f, 1f) * (1f - ease(t, 2.2f, 2.6f)); val hot = during(t, 0.9f, 1.3f, 1.95f, 2.3f); val white = ease(t, 1.25f, 2f)
    studio(mix(rgb(0x35503F), rgb(0x6A3318), hot))
    glow(GX, GY, 130f, rgb(0xFF9A4A), 0.9f * hot)
    val gap = lerp(98f, 50f, press)
    brilliant(GX, GY, 46f, mix(mix(rgb(0x8A5A30), rgb(0xE6F0F2), white), rgb(0xFFC27A), 0.35f * hot), 0.1f + t * 0.08f)
    // enclumes
    for (k in 0..3) {
        val a = k * PI.toFloat() / 2; val c = cos(a); val s = sin(a)
        fun p(l: Float, w: Float) = floatArrayOf(GX + c * l - s * w, GY + s * l + c * w)
        val q = listOf(p(gap, -30f), p(gap, 30f), p(gap + 34f, 54f), p(gap + 190f, 54f), p(gap + 190f, -54f), p(gap + 34f, -54f))
        val path = ScenePath(); q.forEachIndexed { i, v -> if (i == 0) path.move(v[0], v[1]) else path.line(v[0], v[1]) }
        fill(path.close(), mix(rgb(intArrayOf(0x7C8A8C, 0x647274, 0x5A6769, 0x8C9A9B)[k]), rgb(0xD8703A), 0.35f * hot)); stroke(path, fade(rgb(0xDDE6E4), 0.5f), 1.2f)
        val m = p(gap + 60f - 8f * wave(t * 1.1f), 0f); val n = p(gap + 26f - 8f * wave(t * 1.1f), 0f)
        arrow(m[0], m[1], n[0], n[1], fade(IVORY, press), 10f)
    }
    if (t > 2.5f) { sparkle(168f, 86f, 13f, wave((t - 2.5f) * 1f)); sparkle(198f, 116f, 9f, maxOf(0f, wave((t - 2.6f) * 1.2f))) }
}

private val RAINBOW = intArrayOf(rgb(0xE86AA8), rgb(0x7C6CF0), rgb(0x3FB8E8), rgb(0x54D69A), rgb(0xF2D85A), rgb(0xF08A4A))

private fun ScenePen.coating(t: Float) {
    studio()
    val laid = ease(t, 0.75f, 1.6f); val worn = ease(t, 2.1f, 2.85f)
    brilliant(GX, 112f, 74f, rgb(0xDDE6E6), 0.1f + t * 0.06f)
    // couche irisée : une couleur par secteur, qui glisse avec la lumière
    if (laid > 0) for (i in 0 until 24) {
        val a = i * PI.toFloat() / 12; val b = (i + 1) * PI.toFloat() / 12
        val k = ((i / 24f * 2f + t * 0.35f) % 1f) * RAINBOW.size; val c = mix(RAINBOW[k.toInt() % 6], RAINBOW[(k.toInt() + 1) % 6], k - k.toInt())
        val r = 74f
        fill(poly(GX, 112f, GX + r * cos(a), 112f + r * sin(a), GX + r * cos(b), 112f + r * sin(b)), fade(c, 0.5f * laid))
    }
    // vapeur de métal
    val vapour = during(t, 0.25f, 0.5f, 1.5f, 1.8f)
    if (vapour > 0) {
        fill(poly(120f, 0f, 240f, 0f, 226f, 14f, 134f, 14f), fade(STEEL, vapour))
        for (i in 0 until 46) { val u = (t * 1.2f + i * 0.618f) % 1f; val x = 132f + (i * 41 % 96); disc(lerp(x, 180f + (x - 180f) * 1.6f, u), lerp(16f, 40f + abs(x - 180f) * 0.55f, u), 2.1f, fade(RAINBOW[i % 6], vapour * (1f - ease(u, 0.85f, 1f)))) }
    }
    // usure : rayures et arêtes blanchies
    if (worn > 0) {
        val d = Dice(71)
        clip(oval(GX, 112f, 74f, 74f)) { for (i in 0 until 22) { val x = d.range(112f, 236f); val y = d.range(46f, 176f); val u = ease(worn, i / 26f, i / 26f + 0.15f); line(x, y, x + d.range(10f, 30f) * u, y + d.range(-14f, 14f) * u, fade(rgb(0xF6F8F4), if (u > 0) 0.95f else 0f), 1.8f) } }
        for (k in 0 until 8) { val a = k * PI.toFloat() / 4; disc(GX + 40f * cos(a), 112f + 40f * sin(a), 5.5f * worn, rgb(0xEEF2EE)) }
    }
}

private fun ScenePen.stabilising(t: Float) {
    studio()
    val set = ease(t, 1f, 1.8f); val c = mix(rgb(0xA6CFCB), rgb(0x33AFAE), set)
    dome(GX, 122f, 100f, 62f, c)
    clip(oval(GX, 122f, 99f, 61f)) {
        listOf(floatArrayOf(84f, 118f, 120f, 108f, 142f, 122f, 176f, 112f), floatArrayOf(200f, 176f, 212f, 152f, 236f, 146f, 250f, 122f, 276f, 118f), floatArrayOf(168f, 60f, 176f, 84f, 198f, 92f, 204f, 116f)).forEach { stroke(partOf(it, 1f), rgb(0x5A4632), 2.2f) }
        pores.forEachIndexed { i, p ->
            val y = 122f + (p[1] - 105f) * 0.8f; val u = ease(t, 1f + (y - 62f) / 220f, 1.2f + (y - 62f) / 220f)
            disc(p[0], y, p[2], mix(rgb(0x587A78), light(c, 0.12f), u))
        }
    }
    // résine
    val pour = during(t, 0.5f, 0.75f, 1.35f, 1.6f)
    for (i in 0 until 9) { val u = (t * 1.5f + i * 0.618f) % 1f; val x = 108f + i * 18f; val y = lerp(4f, 72f, u); fill(ScenePath().move(x, y - 9f).quad(x + 7f, y + 2f, x, y + 6f).quad(x - 7f, y + 2f, x, y - 9f).close(), fade(rgb(0xF0DFA0), pour * (1f - ease(u, 0.85f, 1f)))) }
    // la goutte d'eau perle au lieu d'être bue
    val fall = ease(t, 2.05f, 2.35f); val spread = ease(t, 2.35f, 2.5f)
    if (fall > 0) {
        val y = lerp(-10f, 55f, fall)
        if (spread < 1f) fill(ScenePath().move(180f, y - 12f).quad(191f, y + 3f, 180f, y + 8f).quad(169f, y + 3f, 180f, y - 12f).close(), fade(rgb(0xBFE8F6), 1f - spread))
        if (spread > 0) { val w = 17f + 2f * wave(t * 2f) * (1f - ease(t, 2.5f, 2.9f)); dome(180f, 52f, w, 12f, rgb(0x9ADCF2), 0.92f * spread); disc(174f, 47f, 3f, fade(rgb(0xFFFFFF), 0.95f * spread)) }
    }
}

private fun ScenePen.laser(t: Float) {
    studio()
    val shape = profile(GX, 72f, 112f)
    sideGem(GX, 72f, 112f, rgb(0xC9DDE2), a = 0.75f)
    val drill = ease(t, 0.75f, 1.6f); val acid = ease(t, 2.05f, 2.8f)
    // inclusion noire, percée puis blanchie
    fill(blob(200f, 112f, 13f, 10f, 6, 0.28f, 9), mix(rgb(0x16120F), rgb(0xDCE9EB), acid))
    val x0 = 176f; val y0 = 35f; val x1 = 198f; val y1 = 108f
    val tx = lerp(x0, x1, drill); val ty = lerp(y0, y1, drill)
    if (drill > 0) line(x0, y0, tx, ty, fade(rgb(0xF7FBFB), 0.95f), 2.2f)
    val on = during(t, 0.65f, 0.75f, 1.62f, 1.75f)
    if (on > 0) {
        ray(154f, -38f, x0, y0, rgb(0xFF3B4E), on, 1f, 2.4f); line(x0, y0, tx, ty, fade(rgb(0xFF6A78), on), 1.6f)
        glow(tx, ty, 18f, rgb(0xFF9A6A), on); sparkle(tx, ty, 10f + 4f * wave(t * 5f), on)
    }
    clip(shape) {
        val flow = during(t, 1.95f, 2.1f, 2.7f, 2.95f)
        if (flow > 0) for (i in 0 until 6) { val u = (t * 1.8f + i / 6f) % 1f; disc(lerp(x0, x1, u), lerp(y0, y1, u), 2.4f, fade(rgb(0x9EE86A), flow)) }
    }
    // loupe : le tunnel reste visible
    val lens = ease(t, 2.6f, 2.85f)
    if (lens > 0) {
        val r = 34f * lens; line(256f, 74f, 282f, 100f, fade(rgb(0x7A5B2A), lens), 8f)
        clip(oval(232f, 50f, r, r)) { fill(rect(190f, 10f, 270f, 90f), rgb(0xA9C5CC)); line(220f, 14f, 238f, 78f, rgb(0xFFFFFF), 7f); line(220f, 14f, 238f, 78f, rgb(0x7FA0A8), 1.5f) }
        stroke(oval(232f, 50f, r, r), GOLD, 3.5f)
    }
}
