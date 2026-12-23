package fr.gemsofrod.encyclopedie.scene

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/** Atelier du lapidaire, diamant, choix d'une pierre, couleur et lithothérapie. */
object WorkshopScenes {
    val machine = ArticleScene("lapidaire_machine", 3) { t -> machine(t) }
    val disques = ArticleScene("lapidaire_disques", 4) { t -> discs(t) }
    val index = ArticleScene("lapidaire_index", 3) { t -> indexWheel(t) }
    val optique = ArticleScene("lapidaire_optique", 3) { t -> lightPath(t) }
    val conservation = ArticleScene("lapidaire_conservation", 3) { t -> care(t) }
    val couleurDiamant = ArticleScene("diamant_couleur", 3) { t -> diamondColour(t) }
    val pureteDiamant = ArticleScene("diamant_purete", 3) { t -> diamondClarity(t) }
    val achat = ArticleScene("achat_examen", 4) { t -> buying(t) }
    val nuancier = ArticleScene("nuancier_couleur", 3) { t -> colourSpace(t) }
    val rechargement = ArticleScene("litho_rechargement", 3) { t -> recharge(t) }
    val associations = ArticleScene("litho_associations", 2) { t -> pairing(t) }
    val all = listOf(machine, disques, index, optique, conservation, couleurDiamant, pureteDiamant, achat, nuancier, rechargement, associations)
}

private fun rad(deg: Float) = deg * PI.toFloat() / 180f

/** Couleur d'après teinte (0–360), saturation et luminosité (0–1). */
internal fun hsv(h: Float, s: Float, v: Float): Int {
    fun f(n: Float): Int { val k = (n + h / 60f) % 6f; return ((v - v * s * maxOf(0f, minOf(k, 4f - k, 1f))) * 255f).toInt() }
    return rgb((f(5f) shl 16) or (f(3f) shl 8) or f(1f))
}

private fun ScenePen.machine(t: Float) {
    studio()
    val lift = during(t, 1.05f, 1.2f, 1.4f, 1.55f); val turn = ease(t, 1.15f, 1.45f); val steep = ease(t, 2.1f, 2.6f)
    metalBar(18f, 184f, 342f, 202f, rgb(0x5E6E72))
    // plateau qui tourne
    metalBar(118f, 170f, 132f, 186f, STEEL); val spin = t * 1.5f
    fill(oval(125f, 164f, 104f, 15f), rgb(0xA9762F)); fill(oval(125f, 160f, 104f, 15f), rgb(0xD29A48)); for (k in 1..5) stroke(oval(125f, 160f, 104f - k * 17f, 15f - k * 2.4f), fade(rgb(0x8A5A1E), 0.35f), 0.8f); clip(oval(125f, 160f, 104f, 15f)) { fill(poly(40f, 140f, 78f, 140f, 122f, 160f, 60f, 180f, 20f, 180f), fade(rgb(0xFFF0C8), 0.28f)) }; stroke(oval(125f, 160f, 104f, 15f), fade(rgb(0xFFE6B0), 0.7f), 1.1f)
    for (i in 0 until 7) { val a = (spin + i / 7f) * 2 * PI.toFloat(); disc(125f + 90f * cos(a), 160f + 12f * sin(a), 2.2f, rgb(0x8A5A1E)) }
    // mât, chariot et quille réglée en angle
    metalBar(252f, 8f, 264f, 186f, STEEL); metalBar(236f, 176f, 280f, 188f, STEEL)
    val angle = lerp(41f, 58f, steep) // angle de la facette : écart entre la quille et la verticale
    val gx = 158f + 9f * wave(t * 0.7f) * (1f - lift); val gy = 146f - 12f * lift
    val a = rad(90f - angle); val ux = cos(a); val uy = -sin(a)
    val hx = 258f; val l = (hx - gx) / ux; val hy = gy + uy * l
    val top = maxOf(hy, 30f); val k = if (hy < 30f) (gy - 30f) / (gy - hy) else 1f
    val ex = gx + (hx - gx) * k
    line(gx + ux * 22f, gy + uy * 22f, ex, top, dark(STEEL, 0.15f), 7.4f); line(gx + ux * 22f - 1f, gy + uy * 22f - 1f, ex - 1f, top - 1f, light(STEEL, 0.75f), 2.2f)
    metalBar(244f, top - 13f, 272f, top + 13f, GOLD)
    // tête d'index : une roue dentée sur la quille
    val ix = gx + ux * 78f; val iy = gy + uy * 78f; val vx = -uy; val vy = ux
    line(ix - vx * 26f, iy - vy * 26f, ix + vx * 26f, iy + vy * 26f, rgb(0xB08A3E), 11f)
    for (n in -4..4) { val p = n * 6f + 6f * ((turn * 3f) % 1f); line(ix + vx * p - ux * 5f, iy + vy * p - uy * 5f, ix + vx * p + ux * 5f, iy + vy * p + uy * 5f, rgb(0x5E441A), 1.4f) }
    // dop et pierre
    line(gx + ux * 12f, gy + uy * 12f, gx + ux * 30f, gy + uy * 30f, rgb(0xC9A24E), 10f)
    fill(poly(gx + vx * 17f + ux * 13f, gy + vy * 17f + uy * 13f, gx - vx * 17f + ux * 13f, gy - vy * 17f + uy * 13f, gx - vx * 19f + ux * 4f, gy - vy * 19f + uy * 4f, gx - 6f, gy + 9f, gx + 12f, gy + 9f, gx + vx * 19f + ux * 4f, gy + vy * 19f + uy * 4f), rgb(0x3AA58C))
    fill(poly(gx - 6f, gy + 9f, gx + 12f, gy + 9f, gx + vx * 8f + ux * 10f, gy + vy * 8f + uy * 10f, gx - vx * 8f + ux * 10f, gy - vy * 8f + uy * 10f), rgb(0x7CD8C0))
    if (lift < 0.1f) for (i in 0 until 10) { val u = (t * 3f + i * 0.382f) % 1f; disc(gx - 6f - 30f * u, 155f - 13f * sin(u * PI.toFloat()) + i % 3, 1.5f, fade(rgb(0xDDF4FA), 1f - u)) }
    // arc de l'angle
    val arc = ScenePath(); for (n in 0..12) { val b = rad(90f - angle * (1f - n / 12f)); val x = gx + 58f * cos(b); val y = gy - 58f * sin(b); if (n == 0) arc.move(x, y) else arc.line(x, y) }
    stroke(arc, fade(IVORY, 0.35f + 0.65f * maxOf(during(t, 0.2f, 0.4f, 0.8f, 1f), ease(t, 2f, 2.2f))), 2.2f)
    if (turn > 0 && turn < 1) arrow(ix + 26f, iy - 4f, ix + 34f, iy + 22f, IVORY, 6f)
    line(gx, gy, gx, gy - 74f, fade(IVORY, 0.5f), 1f)
}

private fun ScenePen.discs(t: Float) {
    studio()
    val i = t.coerceAtMost(3.999f).toInt(); val u = t - i
    val rough = floatArrayOf(16f, 8f, 3.2f, 1.2f, 0f); val grain = floatArrayOf(8.5f, 5f, 2.4f, 1.1f); val lap = intArrayOf(0x9A7A48, 0xB0905A, 0xB98A6E, 0xD9D2C4)
    val swept = ease(u, 0.08f, 0.85f)
    // surface très grossie de la pierre, vue en coupe : les creux s'effacent disque après disque
    val x0 = lerp(16f, 230f, swept)
    val d = Dice(33); val hs = FloatArray(72) { d.next() }
    val p = ScenePath().move(16f, 100f + i * 5f)
    for (k in 0 until 72) { val x = 16f + k * 3f; val done = x < x0; val r = if (done) rough[i + 1] else rough[i]; val base = 100f + i * 6f + if (done) 6f else 0f; p.line(x, base + r * (if (k % 2 == 0) hs[k] else -hs[k] * 0.5f)) }
    p.line(230f, 200f).line(16f, 200f).close()
    clip(rect(16f, 40f, 230f, 200f)) {
        val stone = rgb(0x3AA58C)
        vertical(p, 90f, 200f, light(stone, 0.35f + 0.08f * i), stone, dark(stone, 0.45f)); stroke(p, fade(rgb(0xE4FFF6), 0.8f), 1.3f)
        // disque et ses grains
        val r = grain[i]; val y = 101f + i * 6f - 0.5f * rough[i] - 1.35f * r
        fill(rect(16f, 40f, 230f, y), rgb(lap[i])); line(16f, y, 230f, y, dark(rgb(lap[i]), 0.35f), 2f)
        val n = (214f / (r * 2.1f)).toInt() + 2
        for (k in 0 until n) { val x = 16f + (k * r * 2.1f + t * 160f) % (n * r * 2.1f) - r; facetedGrain(x, y + r * 0.4f, r, rgb(0xE9F0EE), 5, k * 0.7f) }
        if (u < 0.88f) for (k in 0 until 8) { val v = (t * 4f + k * 0.382f) % 1f; disc(x0 + 26f * v, 96f + i * 6f - 16f * v, 1.7f, fade(rgb(0xDDF4FA), 1f - v)) }
    }
    stroke(rect(16f, 40f, 230f, 200f), GOLD, 2f)
    // la pierre elle-même : mate, puis de plus en plus vive
    val shine = (i + swept) / 4f
    brilliant(298f, 112f, 46f, mix(rgb(0x7E9A92), rgb(0x1FA588), shine), 0.1f + t * 0.06f)
    fill(oval(298f, 112f, 48f, 48f), fade(rgb(0x93A8A0), 0.85f * (1f - shine)))
    if (i == 3 && u > 0.8f) sparkle(282f, 92f, 13f, wave((u - 0.8f) * 2.4f))
}

private fun ScenePen.indexWheel(t: Float) {
    studio()
    // roue de 96 dents : 96 ÷ 8 = 12 dents d'une facette à l'autre
    val cuts = ease(t, 1f, 1.95f) * 8f; val done = kotlin.math.floor(cuts); val frac = cuts - done
    val step = if (t < 1f) 0f else done + ease(frac, 0.55f, 1f)
    val turn = -step * PI.toFloat() / 4
    val cx = 118f; val cy = 104f
    val wheel = ScenePath()
    for (k in 0 until 192) { val a = turn + k * PI.toFloat() / 96; val r = if (k % 2 == 0) 86f else 80f; val x = cx + r * sin(a); val y = cy - r * cos(a); if (k == 0) wheel.move(x, y) else wheel.line(x, y) }
    fill(wheel.close(), rgb(0xB08A3E)); fill(oval(cx, cy, 70f, 70f), rgb(0x23352A))
    for (k in 0 until 8) { val a = turn + k * PI.toFloat() / 4; val on = ease(t, 0.25f + k * 0.07f, 0.4f + k * 0.07f); line(cx + 71f * sin(a), cy - 71f * cos(a), cx + 84f * sin(a), cy - 84f * cos(a), fade(rgb(0xFFF3C8), on), 3.4f) }
    fill(poly(cx, cy - 78f, cx - 7f, cy - 98f, cx + 7f, cy - 98f), rgb(0xE2412B))
    // la pierre tourne avec la roue : une facette par arrêt
    val pts = (0 until 8).map { val a = turn + (it - 0.5f) * PI.toFloat() / 4; floatArrayOf(sin(a), -cos(a)) }
    for (k in 0 until 8) {
        val on = if (k < done || (k.toFloat() == done && frac > 0.35f) || t >= 2f) 1f else 0f
        val p = pts[k]; val q = pts[(k + 1) % 8]; val s = 0.5f + 0.5f * cos(turn + k * PI.toFloat() / 4 - 0.7f)
        if (on > 0) { fill(poly(cx, cy, cx + p[0] * 58f, cy + p[1] * 58f, cx + q[0] * 58f, cy + q[1] * 58f), mix(dark(SAPPHIRE, 0.25f), light(SAPPHIRE, 0.6f), s)) }
        else { val r = ScenePath().move(cx, cy); for (n in 0..5) { val a = turn + (k - 0.5f + n / 5f) * PI.toFloat() / 4; r.line(cx + 60f * sin(a), cy - 60f * cos(a)) }; fill(r.close(), rgb(0x8FA0B8)) }
    }
    // étape 3 : autres symétries avec la même roue
    val shapes = intArrayOf(4, 6, 8, 3)
    for (n in 0..3) {
        val on = ease(t, 2.02f + n * 0.14f, 2.25f + n * 0.14f); val x = 248f + (n % 2) * 72f; val y = 62f + (n / 2) * 86f
        val m = shapes[n]
        for (k in 0 until m) { val a = (k - 0.5f) * 2 * PI.toFloat() / m; val b = (k + 0.5f) * 2 * PI.toFloat() / m; val s = 0.5f + 0.5f * cos((a + b) / 2 - 0.7f); fill(poly(x, y, x + 32f * on * sin(a), y - 32f * on * cos(a), x + 32f * on * sin(b), y - 32f * on * cos(b)), fade(mix(dark(EMERALD, 0.3f), light(EMERALD, 0.55f), s), on)) }
    }
}

private const val STONE_INDEX = 1.54f

private fun ScenePen.lightPath(t: Float) {
    studio()
    // trois pavillons pour un quartz (angle critique 40,5°) : juste, trop plat, trop profond
    val i = t.coerceAtMost(2.999f).toInt(); val u = t - i
    val deg = floatArrayOf(43f, 30f, 58f)
    val from = if (i == 0) deg[0] else deg[i - 1]; val morph = ease(u, 0f, 0.22f)
    val pav = lerp(from, deg[i], morph)
    val r = 96f; val cy = 62f; val depth = r * tan(rad(pav))
    val k = minOf(1f, 138f / depth); val rr = r * k; val dd = depth * k
    val shape = poly(180f - rr * .58f, cy - rr * .26f, 180f + rr * .58f, cy - rr * .26f, 180f + rr, cy, 180f, cy + dd, 180f - rr, cy)
    fill(shape, fade(rgb(0xB9DDE2), 0.4f)); stroke(shape, fade(IVORY, 0.85f), 1.6f)
    val go = ease(u, 0.25f, 0.8f)
    if (morph < 1f) return
    for (n in 0 until 4) {
        val x0 = 180f - rr * (0.16f + n * 0.11f)
        val a = rad(pav)
        // premier choc : la paroi gauche descend vers la pointe, inclinée de `pav`
        val y1 = cy + (x0 - (180f - rr)) * tan(a)
        val top = cy - rr * .26f
        ray(x0, 2f, x0, top, rgb(0xFFE9A8), 1f, go * 5f, 1.6f)
        ray(x0, top, x0, y1, rgb(0xFFE9A8), 1f, go * 3f - 0.4f, 1.6f)
        if (sin(a) * STONE_INDEX < 1f) { // sous l'angle critique : la lumière sort par-dessous
            val out = asin(sin(a) * STONE_INDEX); val dir = out - a // écart avec la verticale
            ray(x0, y1, x0 - 64f * sin(dir), y1 + 64f * cos(dir), rgb(0xFF7A5A), 1f, go * 3f - 1.6f, 1.6f)
        } else {
            // réflexion totale : la direction tourne de deux fois l'inclinaison
            val dx = sin(2 * a); val dy = cos(2 * a)
            // rencontre avec la paroi droite : y = cy + (180 + rr − x)·tan a
            val s = (cy + (180f + rr - x0) * tan(a) - y1) / (dy + dx * tan(a))
            val x2 = x0 + dx * s; val y2 = y1 + dy * s
            ray(x0, y1, x2, y2, rgb(0xFFE9A8), 1f, go * 3f - 1.4f, 1.6f)
            val inc = PI.toFloat() - 3 * a
            if (sin(abs(inc)) * STONE_INDEX < 1f) {
                val out = asin(sin(inc) * STONE_INDEX); val normal = a // normale extérieure : à droite et vers le bas
                val b = PI.toFloat() / 2 - normal + out
                ray(x2, y2, x2 + 60f * cos(b), y2 + 60f * sin(b), rgb(0xFF7A5A), 1f, go * 3f - 2.1f, 1.6f)
            } else {
                val ex = 2 * PI.toFloat() - 4 * a // direction après le second rebond, mesurée depuis la verticale
                val ox = sin(ex) * -1f; val oy = cos(ex)
                val rx = -ox; val h = (y2 - top) / -oy
                ray(x2, y2, x2 + rx * h, top, rgb(0xFFE9A8), 1f, go * 3f - 2f, 1.6f)
                val bent = asin((rx * STONE_INDEX).coerceIn(-1f, 1f))
                ray(x2 + rx * h, top, x2 + rx * h + sin(bent) * 42f, top - cos(bent) * 42f, rgb(0xFFF6D0), 1f, go * 3f - 2.5f, 1.8f)
            }
        }
    }
    // vue de dessus : vive, fenêtre au centre, ou centre noir
    val seen = ease(u, 0.72f, 0.92f)
    if (seen > 0) {
        val x = 318f; val y = 150f; val g = 34f * seen
        brilliant(x, y, g, rgb(0xA9D8DE), 0.1f + t * 0.1f)
        if (i == 1) { fill(oval(x, y, g * .6f, g * .6f), rgb(0x2B4335)); for (n in -2..2) line(x - g * .4f, y + n * 6f, x + g * .4f, y + n * 6f, fade(IVORY, 0.7f), 1.4f) }
        if (i == 2) fill(oval(x, y, g * .62f, g * .62f), fade(rgb(0x0A0E0C), 0.86f))
        stroke(oval(x, y, 37f * seen, 37f * seen), GOLD, 2f)
    }
}

private fun ScenePen.care(t: Float) {
    studio()
    val i = t.coerceAtMost(2.999f).toInt(); val u = t - i
    when (i) {
        0 -> { // eau tiède, savon doux, brosse souple
            brilliant(180f, 112f, 56f, SAPPHIRE, 0.1f + t * 0.08f)
            fill(oval(180f, 112f, 58f, 58f), fade(rgb(0x8C8468), 0.62f * (1f - ease(u, 0.25f, 0.8f))))
            vertical(rect(70f, 74f, 290f, 196f), 74f, 196f, fade(rgb(0x9ADCF2), 0.22f), fade(rgb(0x3C8FB0), 0.42f)); stroke(ScenePath().move(68f, 60f).line(68f, 197f).line(292f, 197f).line(292f, 60f), IVORY, 2.5f)
            val x = 180f + 44f * wave(t * 2.4f)
            for (k in -4..4) line(x + k * 4f, 66f, x + k * 5.4f, 92f, rgb(0xF0E8D4), 1.8f); fill(poly(x - 20f, 54f, x + 20f, 54f, x + 20f, 68f, x - 20f, 68f), rgb(0x9A6B34)); line(x + 14f, 58f, x + 74f, 18f, rgb(0x9A6B34), 9f)
            for (k in 0 until 15) { val v = (t * 0.9f + k * 0.382f) % 1f; stroke(oval(90f + (k * 53 % 180), lerp(180f, 70f, v), 3f + k % 4, 3f + k % 4), fade(rgb(0xFFFFFF), 0.8f * wave(v / 2)), 1.1f) }
        }
        1 -> { // un diamant raye ses voisines : une pochette par pierre
            val apart = ease(u, 0.5f, 0.85f); val rub = (1f - ease(u, 0.42f, 0.5f)) * wave(u * 6f)
            val xs = floatArrayOf(lerp(136f, 76f, apart), lerp(196f + 7f * rub, 180f, apart), lerp(248f, 284f, apart))
            for (k in 0..2) { val a = apart; fill(ScenePath().move(xs[k] - 42f, 66f).line(xs[k] + 42f, 66f).quad(xs[k] + 52f, 160f, xs[k] + 34f, 172f).line(xs[k] - 34f, 172f).quad(xs[k] - 52f, 160f, xs[k] - 42f, 66f).close(), fade(rgb(0x7A2036), a)); line(xs[k] - 42f, 76f, xs[k] + 42f, 76f, fade(GOLD, a), 2.5f) }
            brilliant(xs[0], 118f, 32f, rgb(0x57B08A), 0.1f); brilliant(xs[1], 118f, 30f, rgb(0xDDEBEF), 0.1f + t * 0.1f); brilliant(xs[2], 118f, 32f, rgb(0x9A5FC0), 0.2f)
            val sc = ease(u, 0.05f, 0.4f)
            for (k in 0 until 5) { line(xs[0] + 6f, 102f + k * 7f, xs[0] + 6f + 20f * sc, 105f + k * 7f, fade(rgb(0xFFFFFF), 0.85f * sc), 1.6f); line(xs[2] - 24f, 102f + k * 7f, xs[2] - 24f + 18f * sc, 99f + k * 7f, fade(rgb(0xFFFFFF), 0.85f * sc), 1.6f) }
        }
        else -> { // du chaud au froid d'un coup : la pierre se fend
            val cold = ease(u, 0.4f, 0.6f)
            fill(rect(0f, 0f, 180f, SCENE_H), fade(rgb(0xB84A1E), 0.35f)); fill(rect(180f, 0f, SCENE_W, SCENE_H), fade(rgb(0x3C8FC0), 0.35f))
            val x = lerp(94f, 266f, ease(u, 0.3f, 0.55f))
            for (k in 0 until 6) { val v = (t * 1.3f + k * 0.17f) % 1f; stroke(ScenePath().move(34f + k * 24f, 196f - 40f * v).quad(42f + k * 24f, 186f - 40f * v, 34f + k * 24f, 176f - 40f * v), fade(rgb(0xFFC48A), wave(v / 2)), 3f) }
            for (k in 0 until 8) { val a = t * 0.4f; val fx = 204f + (k * 43 % 146); val fy = 20f + (k * 67 % 170); for (m in 0..2) { val b = a + m * PI.toFloat() / 3; line(fx - 6f * cos(b), fy - 6f * sin(b), fx + 6f * cos(b), fy + 6f * sin(b), fade(rgb(0xE8F8FF), 0.75f), 1.3f) } }
            val gap = 8f * ease(u, 0.66f, 0.74f)
            glow(x, 104f, 78f, rgb(0xFF8A3A), 0.6f * (1f - cold))
            clip(poly(x - 90f, 20f, x + 6f, 20f, x - 8f, 90f, x + 8f, 120f, x - 4f, 190f, x - 90f, 190f)) { brilliant(x - gap, 104f, 54f, rgb(0x57C2C8), 0.1f) }
            if (gap > 0f) stroke(crack(x + 6f, 50f, x - 8f, 90f, x + 8f, 120f, x - 4f, 158f), rgb(0xFFFFFF), 3f)
            clip(poly(x + 90f, 20f, x + 6f, 20f, x - 8f, 90f, x + 8f, 120f, x - 4f, 190f, x + 90f, 190f)) { brilliant(x + gap, 104f, 54f, rgb(0x57C2C8), 0.1f) }
        }
    }
}

private val YELLOW = rgb(0xEFD25E)

private fun ScenePen.diamondColour(t: Float) {
    studio()
    // une pierre posée table en bas sur papier blanc, puis les pierres étalons à côté
    val paper = ease(t, 0.05f, 0.35f)
    fill(poly(30f, 168f, 330f, 168f, 352f, 204f, 8f, 204f), fade(rgb(0xF7F6F2), paper)); fill(rect(30f, 60f, 330f, 169f), fade(rgb(0xFCFBF8), paper))
    fun down(x: Float, y: Float, r: Float, c: Int, a: Float) { // brillant retourné
        val shape = poly(x - r * .55f, y, x + r * .55f, y, x + r, y - r * .33f, x, y - r * 1.18f, x - r, y - r * .33f)
        fill(shape, fade(c, a)); fill(poly(x - r * .3f, y - r * .33f, x, y - r * 1.18f, x + r * .35f, y - r * .33f), fade(light(c, 0.55f), a)); fill(poly(x + r * .35f, y - r * .33f, x, y - r * 1.18f, x + r, y - r * .33f), fade(dark(c, 0.14f), a))
        fill(poly(x - r * .55f, y, x + r * .55f, y, x + r, y - r * .33f, x - r, y - r * .33f), fade(dark(c, 0.07f), a)); stroke(shape, fade(dark(c, 0.35f), 0.8f * a), 1f)
    }
    val row = ease(t, 1f, 1.4f)
    val tested = mix(rgb(0xF4F7F8), YELLOW, 0.38f)
    // étape 3 : on glisse la pierre jusqu'à l'étalon de même teinte
    val slide = ease(t, 2.05f, 2.7f)
    if (row > 0) for (k in 0 until 6) down(62f + k * 47f, 118f, 19f, mix(rgb(0xF4F7F8), YELLOW, k * 0.19f), ease(t, 1.05f + k * 0.09f, 1.3f + k * 0.09f))
    val x = lerp(180f, lerp(62f, 156f, slide), row); val r = lerp(56f, 19f, row)
    down(x, lerp(158f, 166f, row), r, tested, ease(t, 0.15f, 0.45f))
    if (t > 2.65f) stroke(rect(132f, 86f, 180f, 174f), fade(rgb(0x7A2036), ease(t, 2.65f, 2.8f)), 2.6f)
    // échelle, de l'incolore au jaune
    val scale = ease(t, 1.5f, 1.9f)
    if (scale > 0) fill(rect(42f, 28f, lerp(42f, 318f, scale), 42f), Ink.Linear(42f, 0f, 318f, 0f, intArrayOf(rgb(0xF4F7F8), YELLOW)))
}

private fun ScenePen.diamondClarity(t: Float) {
    studio()
    brilliant(116f, 104f, 74f, rgb(0xD4E4E9), 0.1f + t * 0.03f)
    val i = t.coerceAtMost(2.999f).toInt(); val u = t - i; val a = ease(u, 0.15f, 0.5f)
    // rien, puis de minuscules points, puis plumes et cristaux visibles à l'œil nu
    fun flaws(x: Float, y: Float, s: Float, eye: Boolean) {
        val d = Dice(9)
        if (i == 1 && !eye) for (n in 0 until 9) disc(x + d.range(-40f, 40f) * s, y + d.range(-36f, 36f) * s, 1.6f * s * a, rgb(0x2B3338))
        if (i == 2) {
            fill(blob(x - 14f * s, y - 8f * s, 9f * s * a, 7f * s * a, 4, 0.3f, 9), rgb(0x1C2226)); fill(blob(x + 20f * s, y + 18f * s, 6f * s * a, 8f * s * a, 7, 0.3f, 9), rgb(0x30383C))
            stroke(partOf(floatArrayOf(x - 34f * s, y + 26f * s, x - 20f * s, y + 14f * s, x - 12f * s, y + 20f * s, x + 6f * s, y + 6f * s), a), rgb(0xFFFFFF), 2.6f * s)
            stroke(partOf(floatArrayOf(x + 8f * s, y - 34f * s, x + 18f * s, y - 20f * s, x + 34f * s, y - 16f * s), a), rgb(0xFFFFFF), 2.2f * s)
        }
    }
    flaws(116f, 104f, 0.9f, true)
    val on = ease(t, 0.1f, 0.4f)
    line(272f + 40f, 104f + 44f, 272f + 66f, 104f + 76f, fade(rgb(0x7A5B2A), on), 9f)
    clip(oval(272f, 100f, 66f * on, 66f * on)) { fill(rect(200f, 30f, 345f, 170f), rgb(0xBCD3DA)); brilliant(262f, 106f, 128f, rgb(0xD4E4E9), 0.1f + t * 0.03f); flaws(272f, 100f, 1.25f, false) }
    stroke(oval(272f, 100f, 66f * on, 66f * on), GOLD, 4f)
    line(190f, 100f, 206f, 100f, fade(GOLD, on), 1.4f)
    if (i == 0 && u > 0.5f) sparkle(252f, 76f, 14f, wave((u - 0.5f)))
}

private fun ScenePen.buying(t: Float) {
    studio()
    val i = t.coerceAtMost(3.999f).toInt(); val u = t - i
    when (i) {
        0 -> { // couleur : trop pâle, idéale, trop sombre
            val tones = intArrayOf(0xE9A0AC, 0xD0123C, 0x4A0C1A)
            for (k in 0..2) { val a = ease(u, 0.05f + k * 0.12f, 0.3f + k * 0.12f); val best = if (k == 1) ease(u, 0.55f, 0.8f) else 0f; glow(74f + k * 106f, 108f, 80f, RUBY, 0.55f * best); brilliant(74f + k * 106f, 108f, (40f + 8f * best) * a, rgb(tones[k]), 0.1f + t * 0.1f); if (k == 1) stroke(oval(180f, 108f, 56f * best, 56f * best), GOLD, 2.5f) }
        }
        1 -> { // pureté : la loupe parcourt la pierre
            brilliant(180f, 108f, 74f, RUBY, 0.1f + t * 0.03f)
            val x = 180f + 38f * cos(u * 6.28f - 2f); val y = 104f + 30f * sin(u * 6.28f - 2f)
            line(x + 24f, y + 24f, x + 60f, y + 62f, rgb(0x7A5B2A), 9f)
            clip(oval(x, y, 33f, 33f)) {
                fill(rect(x - 34f, y - 34f, x + 34f, y + 34f), mix(RUBY, rgb(0xFFFFFF), 0.12f)); glow(x - 8f, y - 10f, 34f, rgb(0xFF9AAC), 0.7f)
                for (k in 0 until 26) { val a = (k % 3) * PI.toFloat() / 3; val sx = 110f + (k * 47 % 140); val sy = 60f + (k * 71 % 96); line(sx - 11f * cos(a), sy - 11f * sin(a), sx + 11f * cos(a), sy + 11f * sin(a), fade(rgb(0xFFF2F0), 0.8f), 1f) }
            }
            stroke(oval(x, y, 33f, 33f), GOLD, 3.5f)
        }
        2 -> { // origine et traitements : écrits noir sur blanc sur le certificat
            val a = ease(u, 0.02f, 0.25f); val y = lerp(230f, 22f, a)
            fill(rect(112f, y, 248f, y + 172f), rgb(0xF6F1E4)); stroke(rect(118f, y + 6f, 242f, y + 166f), GOLD, 1.5f)
            brilliant(180f, y + 46f, 25f, RUBY, 0.1f + t * 0.1f)
            for (k in 0 until 5) { val w = ease(u, 0.3f + k * 0.08f, 0.42f + k * 0.08f); line(132f, y + 88f + k * 12f, 132f + (if (k % 2 == 0) 94f else 72f) * w, y + 88f + k * 12f, fade(rgb(0x6A6254), if (w > 0) 1f else 0f), 3f) }
            val s = ease(u, 0.76f, 0.86f); if (s > 0) { disc(222f, y + 148f, 15f / s.coerceAtLeast(0.5f), rgb(0x7A2036)); stroke(crack(215f, y + 148f, 220f, y + 154f, 230f, y + 142f), rgb(0xF6E7B4), 3f) }
        }
        else -> { // entretien : la dureté décide de l'usage
            val h = floatArrayOf(0.62f, 0.78f, 0.9f, 1f); val c = intArrayOf(rgb(0xE9D8F0), EMERALD, RUBY, rgb(0xDDEBEF))
            for (k in 0..3) { val a = ease(u, 0.05f + k * 0.1f, 0.3f + k * 0.1f); val x = 66f + k * 76f; brilliant(x, 72f, 27f * a, c[k], 0.1f + t * 0.1f); fill(rect(x - 9f, 116f, x + 9f, 190f), rgb(0x2A3E32)); fill(rect(x - 9f, 190f - 74f * h[k] * a * (if (k == 0) 0.55f else 1f), x + 9f, 190f), mix(rgb(0xD0562E), rgb(0x5BB87A), (h[k] - 0.6f) / 0.4f)) }
        }
    }
}

private fun ScenePen.colourSpace(t: Float) {
    studio()
    val h = 220f; val i = t.coerceAtMost(2.999f).toInt(); val u = t - i
    val swing = 0.5f - 0.5f * cos(u * 2 * PI.toFloat())
    val hue = if (i == 0) h + 360f * ease(u, 0.05f, 0.95f) else h
    val sat = if (i == 1) lerp(0.75f, 0.08f, swing) else 0.75f; val value = if (i == 2) lerp(0.82f, 0.16f, swing) else 0.82f
    val c = hsv(hue % 360f, sat, value)
    glow(104f, 104f, 104f, c, 0.45f); brilliant(104f, 104f, 64f, c, 0.1f + t * 0.05f)
    // roue des teintes, puis deux règles : saturation et luminosité
    val cx = 270f; val cy = 76f
    for (k in 0 until 48) { val a = rad(k * 7.5f - 90f); val b = rad((k + 1.06f) * 7.5f - 90f); fill(poly(cx + 38f * cos(a), cy + 38f * sin(a), cx + 58f * cos(a), cy + 58f * sin(a), cx + 58f * cos(b), cy + 58f * sin(b), cx + 38f * cos(b), cy + 38f * sin(b)), fade(hsv(k * 7.5f, 0.8f, 0.9f), if (i == 0) 1f else 0.45f)) }
    val a = rad(hue - 90f); disc(cx + 48f * cos(a), cy + 48f * sin(a), 8f, IVORY); disc(cx + 48f * cos(a), cy + 48f * sin(a), 6f, hsv(hue % 360f, 0.8f, 0.9f))
    fun rule(y: Float, from: Int, to: Int, p: Float, on: Boolean) { fill(rect(212f, y, 328f, y + 13f), Ink.Linear(212f, 0f, 328f, 0f, intArrayOf(fade(from, if (on) 1f else 0.45f), fade(to, if (on) 1f else 0.45f)))); disc(212f + 116f * p, y + 6.5f, 9f, IVORY); disc(212f + 116f * p, y + 6.5f, 6.5f, c) }
    rule(152f, hsv(hue % 360f, 0f, 0.82f), hsv(hue % 360f, 1f, 0.82f), sat, i == 1); rule(180f, hsv(hue % 360f, 0.75f, 0f), hsv(hue % 360f, 0.75f, 1f), value, i == 2)
}

private fun ScenePen.recharge(t: Float) {
    val i = t.coerceAtMost(2.999f).toInt(); val u = t - i
    when (i) {
        0 -> { // rinçage à l'eau claire
            studio(rgb(0x2F4F52))
            fill(poly(150f, 0f, 210f, 0f, 204f, 16f, 156f, 16f), STEEL)
            val on = during(u, 0.1f, 0.2f, 0.85f, 0.97f)
            for (k in 0 until 7) { val x = 162f + k * 6f; line(x, 16f, x + 1.4f * wave(t * 3f + k * .3f), 88f, fade(rgb(0xBFE8F6), 0.75f * on), 3f) }
            dome(180f, 122f, 56f, 36f, rgb(0x9A6BC8))
            for (k in 0 until 14) { val v = (t * 2f + k * 0.382f) % 1f; val s = if (k % 2 == 0) 1 else -1; disc(180f + s * (14f + 74f * v), 90f - 22f * v + 90f * v * v, 2.3f, fade(rgb(0xDDF4FA), on * (1f - v))) }
            fill(ScenePath().move(70f, 160f).quad(180f, 214f, 290f, 160f).quad(180f, 178f, 70f, 160f).close(), rgb(0xD8CFBE))
        }
        1 -> { // une nuit de pleine lune
            vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, SCENE_H, rgb(0x0E1626), rgb(0x2A3A52))
            val d = Dice(3); for (k in 0 until 40) { val x = d.range(0f, 360f); val y = d.range(0f, 130f); disc(x, y, 0.9f + d.next(), fade(rgb(0xFFFFFF), 0.4f + 0.5f * abs(wave(t * 0.4f + d.next())))) }
            val a = rad(200f + 140f * u); val x = 180f + 140f * cos(a); val y = 150f + 118f * sin(a)
            glow(x, y, 62f, rgb(0xF4EFD0), 0.75f); disc(x, y, 18f, rgb(0xF6F1D8)); disc(x - 5f, y - 4f, 3.6f, rgb(0xDDD6B4)); disc(x + 6f, y + 5f, 2.6f, rgb(0xDDD6B4))
            fill(poly(x - 12f, y + 8f, x + 12f, y + 8f, 226f, 168f, 134f, 168f), fade(rgb(0xF4EFD0), 0.12f))
            fill(rect(0f, 172f, SCENE_W, SCENE_H), rgb(0x3A2E28)); glow(180f, 152f, 76f, rgb(0xCDB6F4), 0.5f * ease(u, 0.2f, 0.8f)); dome(180f, 152f, 46f, 28f, rgb(0x9A6BC8))
        }
        else -> { // sur un amas de quartz
            studio(rgb(0x3D3A52))
            val d = Dice(28)
            for (k in 0 until 15) prism(52f + k * 18.3f, 196f, d.range(34f, 74f), d.range(15f, 23f), (k - 7) * 5.5f + d.range(-6f, 6f), rgb(0xC9CEDA))
            val y = lerp(30f, 104f, ease(u, 0.05f, 0.4f)); val g = ease(u, 0.4f, 0.8f)
            glow(180f, y, 90f, rgb(0xE8DCFF), 0.6f * g * (0.75f + 0.25f * wave(t * 1.4f))); dome(180f, y, 44f, 27f, rgb(0x9A6BC8))
            for (k in 0 until 9) sparkle(70f + k * 28f, 140f - 18f * (k % 3), 7f, g * maxOf(0f, wave(t * 1.5f + k * 0.23f)))
        }
    }
}

private fun ScenePen.pairing(t: Float) {
    studio(rgb(0x4A3A52))
    val c = intArrayOf(rgb(0x9A6BC8), rgb(0xE79AB0), rgb(0xE8E6E0), rgb(0x3F62B8), rgb(0xE0A23C))
    val join = ease(t, 1.05f, 1.7f)
    for (k in 0..4) {
        val a = ease(t, 0.05f + k * 0.1f, 0.3f + k * 0.1f); val chosen = k == 0 || k == 1
        val x0 = 52f + k * 64f; val x = if (chosen) lerp(x0, 146f + k * 68f, join) else x0; val y = if (chosen) lerp(108f, 100f, join) else lerp(108f, 176f, join)
        val s = if (chosen) lerp(1f, 1.45f, join) else lerp(1f, 0.62f, join)
        if (chosen) glow(x, y, 70f, c[k], 0.7f * maxOf(join, ease(t, 0.65f, 0.9f)) * (0.8f + 0.2f * wave(t * 1.3f + k * .5f)))
        dome(x, y, 26f * s * a, 19f * s * a, fade(c[k], if (chosen) 1f else 1f - 0.5f * join))
    }
    if (join > 0.9f) stroke(ScenePath().move(146f, 58f).quad(180f, 34f, 214f, 58f), fade(GOLD, ease(t, 1.65f, 1.9f)), 2f)
}
