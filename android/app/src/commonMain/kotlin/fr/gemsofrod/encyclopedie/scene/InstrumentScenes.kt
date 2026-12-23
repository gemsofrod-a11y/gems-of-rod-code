package fr.gemsofrod.encyclopedie.scene

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Principe de chaque instrument ; même ordre que GemInstrumentsInfo. */
object InstrumentScenes {
    val all = listOf(
        ArticleScene("instrument_refractometre", 3) { t -> refractometer(t) },
        ArticleScene("instrument_balance", 3) { t -> hydrostatic(t) },
        ArticleScene("instrument_dichroscope", 3) { t -> dichroscope(t) },
        ArticleScene("instrument_polariscope", 3) { t -> polariscope(t) },
        ArticleScene("instrument_spectroscope", 3) { t -> spectroscope(t) },
        ArticleScene("instrument_loupe", 3) { t -> loupe(t) },
        ArticleScene("instrument_uv", 3) { t -> ultraviolet(t) },
        ArticleScene("instrument_chelsea", 3) { t -> chelsea(t) },
        ArticleScene("instrument_mohs", 3) { t -> mohs(t) },
        ArticleScene("instrument_conductivite", 3) { t -> conductivity(t) }
    )
}

private val LIGHT = rgb(0xFFE9A8)
internal val SPECTRUM = intArrayOf(rgb(0xD62A3C), rgb(0xF07A2E), rgb(0xF4D24A), rgb(0x4CC26A), rgb(0x3AA0E0), rgb(0x3B4FD0), rgb(0x7A3CC0))

private fun ScenePen.lamp(x: Float, y: Float, a: Float, color: Int = LIGHT) {
    glow(x, y, 42f, color, a); disc(x, y, 11f, mix(rgb(0x6A6A60), color, a)); fill(rect(x - 7f, y + 9f, x + 7f, y + 20f), STEEL)
}

private fun ScenePen.refractometer(t: Float) {
    studio()
    // prisme de verre très réfringent, goutte de liquide, pierre posée table en bas
    val dome = ScenePath().move(98f, 96f).line(262f, 96f).quad(258f, 178f, 180f, 180f).quad(102f, 178f, 98f, 96f).close()
    fill(dome, fade(rgb(0x7FB4BE), 0.55f)); stroke(dome, fade(IVORY, 0.7f), 1.5f)
    val down = ease(t, 0.05f, 0.5f)
    val y = lerp(20f, 80f, down)
    fill(oval(180f, 95f, 44f * down, 3.5f), rgb(0xE8D26A))
    fill(poly(180f - 34f, y + 14f, 180f + 34f, y + 14f, 180f + 52f, y - 2f, 180f, y - 48f, 180f - 52f, y - 2f), SAPPHIRE)
    fill(poly(180f - 52f, y - 2f, 180f - 10f, y - 2f, 180f, y - 48f), light(SAPPHIRE, 0.3f)); fill(poly(180f + 20f, y - 2f, 180f + 52f, y - 2f, 180f, y - 48f), dark(SAPPHIRE, 0.3f))
    val on = ease(t, 0.75f, 0.95f)
    lamp(28f, 186f, on)
    // rayons : les plus droits entrent dans la pierre, les plus couchés sont tous renvoyés
    for (i in 0 until 6) {
        val a = (62f - i * 9f) * PI.toFloat() / 180f // angle avec la verticale
        val u = ease(t, 0.95f + i * 0.1f, 1.35f + i * 0.1f)
        val x0 = 180f - 80f * sin(a); val y0 = 96f + 80f * cos(a)
        val total = i < 3
        ray(x0, y0, 180f, 96f, LIGHT, on, u * 1.6f, 1.6f)
        if (total) ray(180f, 96f, 180f + 118f * sin(a), 96f + 118f * cos(a), LIGHT, on, (u - 0.6f) / 0.4f, 1.6f)
        else ray(180f, 96f, 180f + 44f * sin(a * 1.2f), 96f - 34f * cos(a), rgb(0x9CC2FF), 0.8f * on, (u - 0.6f) / 0.4f, 1.6f)
    }
    // échelle : la limite clair-ombre donne l'indice
    val read = ease(t, 2.05f, 2.35f)
    if (read > 0) {
        val x = 318f
        clip(oval(x, 104f, 36f, 70f * read)) {
            fill(rect(270f, 20f, 360f, 190f), rgb(0xF6E7AE))
            val limit = lerp(40f, 98f, ease(t, 2.3f, 2.8f)); fill(rect(270f, 20f, 360f, limit), rgb(0x3A3524))
            for (k in 0 until 15) line(x - 30f, 42f + k * 9f, x - if (k % 5 == 0) 8f else 18f, 42f + k * 9f, rgb(0x8A7A40), 1.4f)
            line(270f, limit, 360f, limit, rgb(0xD23B2E), 1.8f)
        }
        stroke(oval(x, 104f, 36f, 70f * read), GOLD, 3f)
    }
}

private fun ScenePen.hydrostatic(t: Float) {
    studio()
    val wet = ease(t, 1.1f, 1.75f); val swing = during(t, 1.7f, 1.8f, 2.05f, 2.4f)
    val tilt = 9f * ease(t, 1.45f, 1.9f) - 9f * ease(t, 2.2f, 2.65f) + 2.5f * swing * wave(t * 3f)
    val a = tilt * PI.toFloat() / 180f
    val lx = 180f - 92f * cos(a); val ly = 44f - 92f * sin(a); val rx = 180f + 92f * cos(a); val ry = 44f + 92f * sin(a)
    fill(poly(174f, 44f, 186f, 44f, 191f, 194f, 169f, 194f), rgb(0x9A7B3C)); fill(poly(176f, 48f, 180f, 48f, 179f, 192f, 173f, 192f), light(GOLD, 0.45f)); metalBar(130f, 190f, 230f, 200f, rgb(0xA88440))
    // bras : la pierre pend à droite et devient plus légère dans l'eau
    line(lx, 2 * 44f - ly, rx, 2 * 44f - ry, GOLD, 6f); disc(180f, 44f, 7f, light(GOLD, 0.4f))
    val sy = 2 * 44f - ry; val wy = 2 * 44f - ly
    line(lx, wy, lx - 26f, wy + 72f, IVORY, 1f); line(lx, wy, lx + 26f, wy + 72f, IVORY, 1f)
    fill(ScenePath().move(lx - 32f, wy + 72f).line(lx + 32f, wy + 72f).quad(lx, wy + 92f, lx - 32f, wy + 72f).close(), GOLD)
    // poids : un petit retiré quand l'équilibre revient
    val off = ease(t, 2.1f, 2.4f)
    fill(rect(lx - 18f, wy + 48f, lx + 2f, wy + 72f), rgb(0xB9A05A)); fill(rect(lx + 5f, wy + 56f - 60f * off, lx + 19f, wy + 72f - 60f * off), fade(rgb(0xE0C880), 1f - off))
    // récipient, qui monte autour de la pierre
    val top = lerp(196f, 104f, wet)
    val gy = sy + 96f
    line(rx, sy, rx, gy - 14f, IVORY, 1f)
    facetedGrain(rx, gy, 18f, RUBY, 6, 0.52f)
    val by = top + 84f
    vertical(rect(rx - 40f, top + 6f, rx + 40f, by), top, by, fade(rgb(0x9ADCF2), 0.45f), fade(rgb(0x3C8FB0), 0.6f))
    stroke(ScenePath().move(rx - 42f, top - 6f).line(rx - 42f, by).line(rx + 42f, by).line(rx + 42f, top - 6f), fade(rgb(0xE4F2F4), 0.9f), 2.5f)
    val push = during(t, 1.65f, 1.85f, 2.8f, 2.97f)
    for (i in -1..1) arrow(rx + i * 15f, gy + 46f + 3f * wave(t * 1.2f), rx + i * 15f, gy + 22f + 3f * wave(t * 1.2f), fade(rgb(0xF4FBFF), push), 5f)
}

private fun ScenePen.dichroscope(t: Float) {
    studio()
    lamp(26f, 96f, 1f)
    brilliant(92f, 104f, 32f, rgb(0x5B4FC8), 0.1f + t * 0.08f)
    // tube et cristal de calcite
    shadow(211f, 140f, 60f, 8f, 0.7f); metalBar(160f, 76f, 262f, 132f, rgb(0x66757A)); fill(rect(178f, 83f, 250f, 125f), rgb(0x141C1A)); metalBar(154f, 80f, 162f, 128f, GOLD); metalBar(260f, 80f, 268f, 128f, GOLD)
    fill(poly(186f, 86f, 232f, 86f, 242f, 122f, 196f, 122f), fade(rgb(0xDCEFF2), 0.85f)); stroke(poly(186f, 86f, 232f, 86f, 242f, 122f, 196f, 122f), rgb(0xFFFFFF), 1f)
    ray(40f, 96f, 62f, 101f, LIGHT, 1f, ease(t, 0.1f, 0.3f)); ray(122f, 104f, 192f, 104f, rgb(0x8E7CE8), 1f, ease(t, 0.35f, 0.7f))
    val split = ease(t, 1.05f, 1.45f)
    ray(192f, 104f, 266f, 92f, rgb(0x3F6BFF), 1f, split); ray(192f, 104f, 266f, 116f, rgb(0xA070E0), 1f, split)
    // les deux fenêtres ; en tournant, les couleurs s'échangent
    val seen = ease(t, 1.45f, 1.8f)
    if (seen > 0) {
        val turn = ease(t, 2.05f, 2.85f); val k = (1f - cos(turn * PI.toFloat() * 2)) / 2
        clip(oval(312f, 104f, 36f * seen, 36f * seen)) {
            fill(rect(270f, 60f, 350f, 150f), rgb(0x141A17))
            fill(rect(288f, 82f, 311f, 126f), mix(rgb(0x2C55E6), rgb(0x8E6AD0), k)); fill(rect(313f, 82f, 336f, 126f), mix(rgb(0x8E6AD0), rgb(0x2C55E6), k))
        }
        stroke(oval(312f, 104f, 36f * seen, 36f * seen), GOLD, 3f)
        if (turn > 0 && turn < 1) { val a = turn * 6.28f; arrow(211f + 40f * sin(a - 0.5f), 104f - 40f * cos(a - 0.5f), 211f + 40f * sin(a), 104f - 40f * cos(a), IVORY, 6f) }
    }
}

private fun ScenePen.polariscope(t: Float) {
    studio()
    lamp(180f, 184f, 1f)
    // deux filtres croisés : lignes perpendiculaires
    fun filter(y: Float, x: Float, vertical: Boolean, a: Float) {
        fill(oval(x, y, 46f, 13f), fade(rgb(0x6E8579), 0.75f * a)); stroke(oval(x, y, 46f, 13f), fade(GOLD, a), 2f)
        clip(oval(x, y, 45f, 12f)) { for (i in -5..5) if (vertical) line(x + i * 9f, y - 13f, x + i * 9f, y + 13f, fade(rgb(0x18231D), a), 1.6f) else line(x - 46f, y + i * 2.6f, x + 46f, y + i * 2.6f, fade(rgb(0x18231D), a), 1.1f) }
    }
    val put = ease(t, 0.9f, 1.15f)
    for (s in 0..1) {
        val x = 92f + s * 176f
        val angle = t * 2.1f
        val bright = if (s == 0) 0f else abs(sin(angle * PI.toFloat())) * put
        ray(180f, 176f, x, 148f, LIGHT, 0.8f, 1f, 5f); ray(x, 142f, x, 108f, LIGHT, 0.75f, ease(t, 0.1f, 0.5f), 12f)
        filter(146f, x, true, 1f)
        if (put > 0) ray(x, 96f, x, 56f, if (s == 0) LIGHT else rgb(0xBFE0FF), 0.75f, 1f, 9f)
        filter(50f, x, false, 1f)
        if (bright > 0.05f) ray(x, 44f, x, 4f, rgb(0xE6F4FF), bright, 1f, 9f)
        // grenat (isotrope) à gauche, saphir (anisotrope) à droite, tournés d'un tour
        if (put > 0) facetedGrain(x, lerp(196f, 98f, put), 21f, if (s == 0) rgb(0xA0283A) else rgb(0x4F86E0), 6, angle)
        val show = ease(t, 1.95f, 2.15f)
        glow(x, 22f, 34f, rgb(0xFFFFFF), 0.5f * bright)
        if (show > 0) { stroke(oval(x + 64f, 98f, 15f * show, 15f * show), GOLD, 2f); fill(oval(x + 64f, 98f, 14f * show, 14f * show), mix(rgb(0x0E1411), if (s == 0) rgb(0x16201A) else rgb(0xCFE4FF), bright)) }
    }
}

private fun ScenePen.spectroscope(t: Float) {
    studio()
    lamp(24f, 78f, 1f)
    ray(38f, 80f, 66f, 86f, LIGHT, 1f, ease(t, 0.05f, 0.25f), 4f)
    brilliant(94f, 90f, 30f, RUBY, 0.1f + t * 0.07f)
    ray(124f, 92f, 176f, 98f, rgb(0xFFC0B0), 1f, ease(t, 0.3f, 0.6f), 4f)
    fill(poly(172f, 124f, 206f, 58f, 240f, 124f), fade(rgb(0xCFE4E8), 0.6f)); stroke(poly(172f, 124f, 206f, 58f, 240f, 124f), IVORY, 1.6f)
    val open = ease(t, 0.75f, 1.3f)
    val dark = ease(t, 1.5f, 1.9f)
    for (i in SPECTRUM.indices) {
        val y0 = 60f + i * 13f
        val a = if (i == 2 || i == 3) 1f - 0.8f * dark else if (i == 6) 1f - 0.85f * dark else 1f
        line(188f, 98f, 224f, 92f + i * 3.2f, fade(SPECTRUM[i], 0.8f * open), 2.6f)
        fill(poly(224f, 90.5f + i * 3.2f, lerp(224f, 330f, open), lerp(90.5f + i * 3.2f, y0, open), lerp(224f, 330f, open), lerp(93.7f + i * 3.2f, y0 + 13f, open), 224f, 93.7f + i * 3.2f), fade(SPECTRUM[i], 0.85f * a))
    }
    // le spectre lu à l'oculaire, avec les raies du chrome
    val read = ease(t, 1.95f, 2.3f)
    if (read > 0) {
        val x0 = 180f - 150f * read; val x1 = 180f + 150f * read
        fill(rect(x0 - 3f, 155f, x1 + 3f, 199f), GOLD)
        for (i in SPECTRUM.indices) {
            val a = lerp(x0, x1, i / 7f); val b = lerp(x0, x1, (i + 1) / 7f)
            fill(rect(a, 158f, b, 196f), Ink.Linear(a, 0f, b, 0f, intArrayOf(if (i == 0) SPECTRUM[0] else mix(SPECTRUM[i - 1], SPECTRUM[i], 0.5f), SPECTRUM[i], if (i == 6) SPECTRUM[6] else mix(SPECTRUM[i], SPECTRUM[i + 1], 0.5f))))
        }
        val s = ease(t, 2.3f, 2.7f)
        fun band(p: Float, w: Float, a: Float) = fill(rect(maxOf(lerp(x0, x1, p) - w / 2, x0), 158f, minOf(lerp(x0, x1, p) + w / 2, x1), 196f), fade(rgb(0x0A0A0C), a * s))
        band(0.03f, 3.4f, 1f); band(0.09f, 1.8f, 0.8f); band(0.12f, 1.8f, 0.7f); band(0.41f, 62f, 0.72f); band(0.655f, 2.4f, 0.95f); band(0.69f, 2.4f, 0.9f); band(0.95f, 28f, 0.85f)
    }
}

private fun ScenePen.loupe(t: Float) {
    studio()
    brilliant(118f, 112f, 66f, EMERALD, 0.1f + t * 0.04f)
    val spots = arrayOf(floatArrayOf(96f, 92f), floatArrayOf(142f, 94f), floatArrayOf(116f, 140f))
    // la loupe se pose sur trois points : cristal, voile de fluides, bulles de verre
    val k = t.coerceAtMost(2.999f); val i = k.toInt(); val u = ease(k - i, 0f, 0.3f)
    val from = if (i == 0) floatArrayOf(210f, 40f) else spots[i - 1]; val x = lerp(from[0], spots[i][0], u); val y = lerp(from[1], spots[i][1], u)
    line(x + 18f, y + 18f, x + 44f, y + 44f, rgb(0x7A5B2A), 8f); stroke(oval(x, y, 24f, 24f), GOLD, 3.5f); fill(oval(x, y, 22f, 22f), fade(rgb(0xFFFFFF), 0.14f))
    line(x + 24f, y, 214f, 96f, fade(GOLD, 0.6f), 1.2f)
    val r = 66f
    clip(oval(276f, 100f, r, r)) {
        fill(rect(200f, 30f, 350f, 170f), mix(EMERALD, rgb(0x0E4A2C), 0.35f)); glow(262f, 78f, 90f, light(EMERALD, 0.5f), 0.6f)
        val a = ease(k - i, 0.2f, 0.5f)
        when (i) {
            0 -> { prism(258f, 146f, 74f * a, 28f, 18f, rgb(0xD8E6C4), true, a); facetedGrain(310f, 84f, 14f * a, rgb(0x33383A), 6, 0.3f) }
            1 -> { val d = Dice(5); for (n in 0 until 70) { val s = d.next(); val px = lerp(222f, 332f, s); val py = 100f + 30f * wave(s * 0.5f + 0.1f) - 20f + d.range(-16f, 16f); stroke(oval(px, py, 1.5f + n % 4, 1.2f + n % 3), fade(rgb(0xE9FFF2), 0.85f * ease(a, s * 0.7f, s * 0.7f + 0.3f)), 1f) } }
            else -> { stroke(crack(214f, 66f, 240f, 88f, 262f, 84f, 288f, 110f, 312f, 108f, 340f, 134f), fade(rgb(0xF3E9A0), 0.75f * a), 13f); for (n in 0 until 9) { stroke(oval(228f + n * 12f, 78f + n * 6f + 3f * wave(n * .3f), 4.4f * a, 4.4f * a), rgb(0xFFFFFF), 1.4f) } }
        }
    }
    stroke(oval(276f, 100f, r, r), GOLD, 4f)
}

private fun ScenePen.ultraviolet(t: Float) {
    val night = ease(t, 0.8f, 1.05f); val long = ease(t, 1.05f, 1.35f); val swap = ease(t, 2f, 2.25f)
    studio(mix(rgb(0x35503F), rgb(0x1C1636), night))
    // tube UV : ondes longues puis courtes
    val uv = mix(rgb(0x7A4CFF), rgb(0x4C7CFF), swap)
    metalBar(60f, 14f, 300f, 34f, rgb(0x7A868A)); fill(rect(72f, 28f, 288f, 38f), mix(rgb(0x6A6A74), uv, night))
    if (night > 0) for (i in 0 until 4) vertical(poly(76f + i * 54f, 38f, 122f + i * 54f, 38f, 134f + i * 54f, 170f, 64f + i * 54f, 170f), 38f, 170f, fade(uv, 0.30f * night), fade(uv, 0f))
    if (night > 0) for (i in 0 until 6) { // vagues plus serrées en ondes courtes
        val x = 84f + i * 38f; val p = ScenePath(); val f = lerp(0.045f, 0.10f, swap)
        for (k in 0..24) { val y = 40f + k * 2.6f; val xx = x + 4f * wave(k * 2.6f * f - t * 1.6f); if (k == 0) p.move(xx, y) else p.line(xx, y) }
        stroke(p, fade(light(uv, 0.4f), 0.7f * night), 1.2f)
    }
    // rubis, diamant, grenat : tous ne répondent pas
    val base = intArrayOf(rgb(0xA81838), rgb(0xCFDDE2), rgb(0x7A1E2C)); val shine = intArrayOf(rgb(0xFF2A48), rgb(0x6FB6FF), rgb(0x7A1E2C)); val power = floatArrayOf(lerp(1f, 0.5f, swap), lerp(0.9f, 0.35f, swap), 0f)
    for (i in 0..2) {
        val x = 84f + i * 96f; val p = power[i] * long
        glow(x, 142f, 62f, shine[i], 0.85f * p)
        brilliant(x, 142f, 34f, mix(mix(base[i], dark(base[i], 0.62f), night), light(shine[i], 0.1f), p), 0.1f + t * 0.05f)
    }
}

private fun ScenePen.chelsea(t: Float) {
    studio()
    val gems = intArrayOf(rgb(0x1F9A5E), rgb(0x2E9A56), rgb(0x23925A)) // émeraude au chrome, tourmaline, verre
    for (i in 0..2) brilliant(76f + i * 104f, 116f, 40f, gems[i], 0.1f + t * 0.05f + i * 0.1f)
    // le filtre passe d'une pierre à l'autre ; il ne laisse passer que le rouge et le jaune-vert
    val x = lerp(lerp(-70f, 76f, ease(t, 0.85f, 1.25f)), 284f, ease(t, 2f, 2.8f)); val y = 116f
    if (x > -60f) {
        clip(rect(x - 46f, y - 50f, x + 46f, y + 50f)) {
            fill(rect(0f, 0f, SCENE_W, SCENE_H), rgb(0x2A2F16))
            val seen = intArrayOf(rgb(0xE0304A), rgb(0x55662A), rgb(0x55662A))
            for (i in 0..2) brilliant(76f + i * 104f, 116f, 40f, seen[i], 0.1f + t * 0.05f + i * 0.1f)
        }
        stroke(rect(x - 46f, y - 50f, x + 46f, y + 50f), rgb(0x1A1A18), 7f); stroke(rect(x - 46f, y - 50f, x + 46f, y + 50f), GOLD, 2f)
        line(x, y + 53f, x, y + 90f, rgb(0x1A1A18), 12f)
    }
    val lit = ease(t, 0.1f, 0.4f)
    glow(180f, -10f, 110f, LIGHT, 0.7f * lit); disc(180f, 4f, 13f, mix(STEEL, LIGHT, lit))
}

private fun ScenePen.mohs(t: Float) {
    studio()
    val i = t.coerceAtMost(2.999f).toInt(); val u = t - i
    // trois essais : pointe plus tendre, pointe égale ou plus dure, puis l'échelle
    if (i < 2) {
        val stone = rgb(0x6FB6C4)
        fill(poly(40f, 138f, 320f, 138f, 344f, 206f, 16f, 206f), stone); fill(poly(40f, 138f, 320f, 138f, 326f, 156f, 34f, 156f), light(stone, 0.4f))
        val run = ease(u, 0.15f, 0.7f); val x = lerp(84f, 274f, run); val hard = i == 1
        if (hard) { line(84f, 147f, x, 147f, rgb(0x2C5660), 4f); line(84f, 148.6f, x, 148.6f, rgb(0xE8FAFC), 1.4f); for (k in 0 until 10) { val v = (t * 3f + k * 0.1f) % 1f; if (run in 0.02f..0.98f) disc(x + 5f + 18f * v, 145f - 24f * v + 28f * v * v + k % 3 * 3, 1.6f, fade(rgb(0xE8FAFC), 1f - v)) } }
        else { line(84f, 147f, x, 147f, fade(rgb(0xF2EFE4), 0.75f), 3f) }
        val worn = if (hard) 0f else 7f * run
        val c = if (hard) rgb(0xDCEBF0) else rgb(0xE3CFA0)
        fill(poly(x - 9f + 22f, 96f, x + 9f + 22f, 104f, x + 3f + worn * 0.5f, 146f - worn * 0.2f, x - 2f, 146f - worn), c)
        fill(poly(x + 13f, 96f, x + 31f, 104f, x + 74f, 20f, x + 54f, 10f), rgb(0x8A6430)); fill(poly(x + 11f, 98f, x + 32f, 107f, x + 36f, 97f, x + 16f, 88f), GOLD)
        if (!hard) { val wipe = ease(u, 0.75f, 0.95f); if (wipe > 0) fill(rect(80f, 141f, lerp(80f, 290f, wipe), 154f), light(stone, 0.4f)) }
    } else {
        // échelle de 1 à 10 : hauteurs d'après la dureté absolue, comprimées pour rester lisibles
        val tones = intArrayOf(0xDAD6C8, 0xE8E2D4, 0xF0D9A8, 0x8E7CC8, 0x6CB8A0, 0xE4B8A0, 0xD8DDE0, 0xF0B75A, 0xC8143C, 0xCDEBF4)
        val h = floatArrayOf(12f, 18f, 26f, 32f, 40f, 48f, 58f, 72f, 96f, 164f)
        for (k in 0 until 10) { val g = ease(u, 0.05f + k * 0.055f, 0.3f + k * 0.055f); val x = 22f + k * 32f; vertical(rect(x, 194f - h[k] * g, x + 26f, 194f), 194f - h[k], 194f, light(rgb(tones[k]), 0.25f), dark(rgb(tones[k]), 0.25f)) }
        line(14f, 195f, 346f, 195f, GOLD, 2f)
        if (u > 0.75f) sparkle(324f, 34f, 12f, wave((u - 0.75f) * 2f))
    }
}

private fun ScenePen.conductivity(t: Float) {
    studio()
    val warm = ease(t, 0.1f, 0.6f); val touch = ease(t, 0.9f, 1.15f); val flow = ease(t, 1.15f, 2f)
    for (s in 0..1) {
        val x = 96f + s * 168f; val c = if (s == 0) rgb(0xD2E6EA) else rgb(0xE6E2EC)
        sideGem(x, 128f, 60f, c)
        // le diamant emporte la chaleur d'un coup, l'imitation la garde sous la pointe
        clip(profile(x, 128f, 60f)) { glow(x, 108f, if (s == 0) 100f * flow else 26f * flow, rgb(0xFF6A2A), (if (s == 0) 0.75f * (1f - 0.55f * ease(t, 1.9f, 2.6f)) else 0.95f) * touch) }
        if (s == 0 && flow > 0) for (k in 0 until 7) { val a = (20f + k * 23f) * PI.toFloat() / 180f; val u = (t * 1.3f + k * 0.05f) % 1f; val r = 12f + 38f * u; arrow(x + r * cos(a), 110f + r * sin(a) * 0.9f, x + (r + 11f) * cos(a), 110f + (r + 11f) * sin(a) * 0.9f, fade(rgb(0xFFD9A0), flow * wave(u / 2) * (1f - ease(t, 2.5f, 2.9f))), 3f) }
        // sonde
        val y = lerp(70f, 107f, touch)
        metalBar(x - 9f, y - 78f, x + 9f, y - 30f, rgb(0x73848A)); fill(poly(x - 7f, y - 30f, x + 7f, y - 30f, x + 2f, y, x - 2f, y), mix(rgb(0xB87A4A), rgb(0xFF7A3A), warm * (if (s == 0) 1f - 0.7f * flow else 1f)))
        glow(x, y - 4f, 16f, rgb(0xFF9A4A), 0.8f * warm * (if (s == 0) 1f - 0.8f * flow else 1f))
        // voyants : plein pour le diamant, deux barres pour l'imitation
        val lit = ease(t, 2.05f, 2.6f) * (if (s == 0) 8f else 2f)
        for (k in 0 until 8) { val on = (lit - k).coerceIn(0f, 1f); fill(rect(x + 18f + k * 7f, 34f - k * 2.4f, x + 23f + k * 7f, 48f), mix(rgb(0x44524B), if (k < 3) rgb(0xE8B84A) else rgb(0x5BD07E), on)) }
    }
}
