package fr.gemsofrod.encyclopedie.scene

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Naissance du diamant, de l'émeraude, du rubis et du saphir (écran Formation des minéraux). */
object FormationScenes {
    val diamant = ArticleScene("formation_diamant", 3) { t -> diamond(t) }
    val emeraude = ArticleScene("formation_emeraude", 3) { t -> emerald(t) }
    val corindon = ArticleScene("formation_corindon", 3) { t -> corundum(t) }
    val all = listOf(diamant, emeraude, corindon)
}

private fun ScenePen.diamond(t: Float) {
    // la caméra suit le diamant : le manteau, puis la croûte défilent pendant la remontée
    val climb = ease(t, 2.1f, 2.85f)
    val depth = lerp(0f, 520f, climb)
    vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, SCENE_H, mix(rgb(0x7E2513), rgb(0x3F5A5E), ease(climb, 0.75f, 1f)), mix(rgb(0xD9601F), rgb(0x5B4A3A), ease(climb, 0.25f, 0.6f)))
    if (climb > 0.05f) {
        val tones = intArrayOf(rgb(0x382E29), rgb(0x43372F), rgb(0x4C3E33), rgb(0x57473A))
        for (i in tones.indices) { val y = 330f - 520f + i * -45f + depth; fill(rect(0f, y - 45f + 145f, SCENE_W, y + 146f), tones[i]) }
        val ground = depth - 520f + 120f
        vertical(rect(0f, ground - 140f, SCENE_W, ground), ground - 140f, ground, rgb(0x16262A), rgb(0xB08B5A))
        val w = 27f + 16f * climb
        fill(poly(180f - w, maxOf(ground, 0f), 180f + w, maxOf(ground, 0f), 180f + 20f, SCENE_H, 180f - 20f, SCENE_H), mix(rgb(0xF2742B), rgb(0x4F6A66), ease(t, 2.8f, 2.98f)))
        val dash = Dice(8)
        for (i in 0 until 16) { val x = 180f + dash.range(-26f, 26f); val y = (dash.next() * 210f + depth * 1.6f) % 210f; if (y > ground) line(x, y, x, y + 14f, fade(rgb(0xFFD08A), 0.6f * wave(climb / 2)), 1.4f) }
    }
    // atomes de carbone, d'abord libres puis rangés
    val bind = ease(t, 1.02f, 1.6f); val press = during(t, 0.15f, 0.4f, 1.6f, 1.95f)
    val grown = ease(t, 1.45f, 1.95f)
    val dice = Dice(31)
    val spacing = 13f
    if (grown < 1f) for (n in 0 until 41) {
        val row = intArrayOf(1, 3, 5, 7, 9, 7, 5, 3, 1); var k = n; var j = 0
        while (k >= row[j]) { k -= row[j]; j++ }
        val gx = 180f + (k - (row[j] - 1) / 2f) * spacing; val gy = 105f + (j - 4) * spacing
        val fx = dice.range(30f, 330f) + 6f * wave(t * 0.9f + n * 0.13f); val fy = dice.range(20f, 190f) + 6f * wave(t * 0.8f + n * 0.21f)
        val x = lerp(fx, gx, bind); val y = lerp(fy, gy, bind)
        if (bind > 0.95f) { if (k < row[j] - 1) line(x, y, x + spacing, y, fade(IVORY, 0.6f * (1f - grown)), 1.4f); if (j < 4) line(x, y, x, y + spacing, fade(IVORY, 0.6f * (1f - grown)), 1.4f) }
        disc(x, y, 4.4f, fade(rgb(0x1E1A18), 1f - grown)); disc(x - 1.2f, y - 1.3f, 1.6f, fade(rgb(0xB8AEA4), 1f - grown))
    }
    if (press > 0) {
        val d = 6f * wave(t * 1.2f)
        arrow(24f + d, 105f, 74f + d, 105f, fade(IVORY, press), 11f); arrow(336f - d, 105f, 286f - d, 105f, fade(IVORY, press), 11f)
        arrow(180f, 4f + d * 0.6f, 180f, 36f + d * 0.6f, fade(IVORY, press), 11f); arrow(180f, 206f - d * 0.6f, 180f, 174f - d * 0.6f, fade(rgb(0xFFB35C), press), 11f)
    }
    glow(180f, 105f, 80f, rgb(0xFFFFFF), 0.35f * grown)
    octahedron(180f, 105f, 52f * lerp(0.75f, 1f, grown) * lerp(1f, 0.62f, climb), rgb(0xBFE3EE), grown)
    if (grown >= 1f) { sparkle(172f, 90f, 13f, maxOf(0f, wave(t * 1.4f))); sparkle(193f, 116f, 8f, maxOf(0f, wave(t * 1.4f + 0.5f))) }
}

private fun ScenePen.emerald(t: Float) {
    fill(rect(0f, 0f, SCENE_W, SCENE_H), rgb(0x2C2E30))
    // schiste noir à gauche, roche à béryllium à droite
    for (i in 0 until 15) line(0f, 8f + i * 15f, 176f, 2f + i * 15f + 5f * wave(i * 0.3f), rgb(if (i % 2 == 0) 0x3A3D3F else 0x232527), 5f)
    fill(poly(196f, 0f, SCENE_W, 0f, SCENE_W, SCENE_H, 182f, SCENE_H), rgb(0x8A7C70))
    val dice = Dice(14)
    for (i in 0 until 90) { val x = dice.range(200f, 360f); val y = dice.range(0f, 210f); disc(x, y, dice.range(1.5f, 4f), rgb(intArrayOf(0xA5978A, 0x6E6259, 0xC0B2A2)[i % 3])) }
    // la fracture s'ouvre
    val open = ease(t, 0.05f, 0.55f)
    val w = 4f + 46f * open
    val left = ScenePath().move(188f - w, 0f).quad(176f - w, 60f, 190f - w * 0.95f, 105f).quad(200f - w, 150f, 180f - w * 0.9f, 210f)
    val vein = left.line(186f + w * 0.9f, 210f).quad(204f + w, 150f, 190f + w, 105f).quad(180f + w, 50f, 194f + w * 0.95f, 0f).close()
    clip(vein) {
        vertical(rect(80f, 0f, 300f, SCENE_H), 0f, SCENE_H, rgb(0x2E5A62), rgb(0x8A4A2A))
        glow(188f, 220f, 110f, rgb(0xFF8A3A), 0.6f * (1f - 0.6f * ease(t, 2f, 2.8f)))
        for (i in 0 until 14) { val u = (t * 0.55f + i * 0.0714f) % 1f; stroke(oval(150f + (i * 37 % 78), 214f - 220f * u, 2.4f + i % 3, 2.4f + i % 3), fade(rgb(0xDDF3F5), 0.5f * open * (1f - ease(t, 2.4f, 2.9f))), 0.9f) }
        val calcite = ease(t, 1.9f, 2.5f)
        val c = Dice(6)
        for (i in 0 until 26) { val s = if (i % 2 == 0) -1 else 1; val y = 4f + i * 8.2f; facetedGrain(188f + s * (w - 2f) + c.range(-3f, 3f), y, c.range(6f, 13f) * calcite, rgb(0xE6E0D4), 4, c.range(0f, 1.5f)) }
    }
    // les éléments viennent chacun de sa roche et se rencontrent dans la veine
    val free = Dice(52)
    for (i in 0 until 46) {
        val chrome = i % 2 == 0
        val x0 = if (chrome) free.range(8f, 118f) else free.range(256f, 352f); val y0 = free.range(12f, 198f); val k = free.next()
        val go = ease(t, 0.45f + k * 0.35f, 1.15f + k * 0.45f); val gone = ease(t, 2.05f + k * 0.4f, 2.35f + k * 0.4f)
        val x = lerp(x0, 188f + free.range(-26f, 26f), go); val y = lerp(y0, 105f + free.range(-84f, 84f), go) + 4f * wave(t * 0.7f + k)
        val shown = ease(t, 0.1f + k * 0.3f, 0.35f + k * 0.3f) * (1f - gone)
        disc(x, y, 3.4f, fade(if (chrome) rgb(0x52E08A) else rgb(0x8FD4FF), shown))
        disc(x - 1f, y - 1f, 1.2f, fade(rgb(0xFFFFFF), 0.8f * shown))
    }
    // étape 3 : prismes à six pans d'émeraude
    val gems = arrayOf(floatArrayOf(142f, 176f, 74f, 25f, 38f), floatArrayOf(236f, 128f, 66f, 23f, -52f), floatArrayOf(143f, 80f, 50f, 19f, 64f), floatArrayOf(232f, 42f, 40f, 16f, -104f), floatArrayOf(222f, 196f, 46f, 18f, -20f))
    gems.forEachIndexed { i, g -> val u = ease(t, 2.05f + i * 0.09f, 2.65f + i * 0.07f); prism(g[0], g[1], g[2] * u, g[3] * (0.4f + 0.6f * u), g[4], EMERALD, true) }
    if (t > 2.65f) { sparkle(182f, 126f, 10f, maxOf(0f, wave((t - 2.65f) * 1.5f))); sparkle(196f, 98f, 8f, maxOf(0f, wave((t - 2.75f) * 1.6f))) }
}

private fun ScenePen.corundum(t: Float) {
    val erode = ease(t, 2f, 2.35f)
    if (erode < 1f) {
        fill(rect(0f, 0f, SCENE_W, SCENE_H), rgb(0xCFC5B6))
        fill(poly(180f, 0f, SCENE_W, 0f, SCENE_W, SCENE_H, 180f, SCENE_H), rgb(0x8D8478))
        val m = Dice(3)
        for (i in 0 until 46) { val x = m.range(0f, 360f); val y = m.range(0f, 210f); val l = m.range(8f, 26f); line(x, y, x + l, y + m.range(-5f, 5f), fade(if (x < 172f) rgb(0x9F9486) else rgb(0x5E574E), 0.55f), m.range(1f, 3f)) }
        val heat = ease(t, 0.1f, 0.6f) * (1f - ease(t, 1.5f, 2f))
        glow(180f, 232f, 210f, rgb(0xFF6A22), 0.75f * heat)
        for (i in 0 until 6) { val u = (t * 0.8f + i * 0.17f) % 1f; arrow(40f + i * 56f, 208f - 14f * u, 40f + i * 56f, 180f - 14f * u, fade(rgb(0xFFC27A), heat * wave(u / 2)), 6f) }
        val dice = Dice(88)
        for (i in 0 until 84) {
            val side = i % 2; val cx = 90f + side * 180f
            val x0 = side * 180f + dice.range(8f, 172f); val y0 = dice.range(10f, 172f); val k = dice.next()
            val tint = i % 7 == side // trace colorante : chrome à gauche, fer et titane à droite
            val go = ease(t, 0.95f + k * 0.4f, 1.35f + k * 0.45f)
            val shown = ease(t, k * 0.35f, 0.2f + k * 0.35f) * (1f - ease(go, 0.75f, 1f))
            disc(lerp(x0, cx, go) + 3f * wave(t * 0.8f + k), lerp(y0, 98f, go), if (tint) 4.4f else 3f, fade(if (tint) (if (side == 0) rgb(0xFF2E55) else rgb(0x2E62E8)) else rgb(0xF7F3EA), shown))
        }
        val grow = ease(t, 1.1f, 1.8f)
        facetedGrain(90f, 98f, 50f * grow, RUBY, 6, 0.52f); prism(270f, 98f + 46f * grow, 92f * grow, 46f * grow, 0f, SAPPHIRE)
        if (grow >= 1f) { sparkle(76f, 78f, 12f, maxOf(0f, wave(t * 1.6f))); sparkle(262f, 82f, 11f, maxOf(0f, wave(t * 1.6f + 0.4f))) }
        line(180f, 0f, 180f, SCENE_H, fade(rgb(0x2A2420), 0.5f), 2f)
    }
    if (erode <= 0f) return
    // étape 3 : la montagne s'use, la rivière trie, les gemmes lourdes restent au fond
    vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, 110f, fade(rgb(0x2B4A50), erode), fade(rgb(0xC9A870), erode))
    fill(poly(0f, 120f, 0f, 44f, 34f, 26f, 60f, 50f, 88f, 40f, 150f, 120f), fade(rgb(0x5C5349), erode)); fill(poly(34f, 26f, 60f, 50f, 88f, 40f, 150f, 120f, 70f, 120f), fade(rgb(0x4A433B), erode))
    fill(poly(34f, 26f, 47f, 38f, 38f, 48f, 26f, 40f, 20f, 34f), fade(rgb(0xE8E4DA), erode))
    fill(ScenePath().move(0f, 118f).line(150f, 118f).quad(250f, 104f, 360f, 112f).line(360f, 210f).line(0f, 210f).close(), fade(rgb(0x4F6B4B), erode))
    val river = ScenePath().move(74f, 96f).quad(96f, 118f, 150f, 124f).quad(250f, 128f, 360f, 122f).line(360f, 176f).quad(240f, 178f, 130f, 160f).quad(76f, 140f, 68f, 96f).close()
    vertical(river, 96f, 178f, fade(rgb(0x7FC3D2), erode), fade(rgb(0x2C6D80), erode))
    val bed = ScenePath().move(66f, 128f).quad(120f, 160f, 240f, 172f).line(360f, 172f).line(360f, 210f).line(0f, 210f).line(0f, 150f).close()
    fill(bed, fade(rgb(0x7A664C), erode))
    val g = Dice(9)
    for (i in 0 until 120) { val x = g.range(70f, 360f); val y = maxOf(150f + (x - 100f) * 0.09f, 150f) + g.range(6f, 44f); if (y < 208f) disc(x, y, g.range(2f, 5.5f), fade(rgb(intArrayOf(0x9A8769, 0xB7A585, 0x6B5B47, 0x877A68)[i % 4]), erode)) }
    for (i in 0 until 10) { val u = (t * 0.9f + i * 0.1f) % 1f; val x = 90f + 270f * u; line(x, 130f + 6f * (i % 4), x + 16f, 130f + 6f * (i % 4), fade(rgb(0xE4F6F8), 0.6f * erode * wave(u / 2)), 1.3f) }
    for (i in 0 until 9) {
        val u = ease(t, 2.18f + i * 0.045f, 2.62f + i * 0.045f)
        val x = lerp(60f, 150f + i * 23f, u); val y = if (u < 0.35f) lerp(66f, 122f, u / 0.35f) else lerp(122f, 176f + (i % 3) * 8f, ease(u, 0.35f, 1f))
        val c = if (i % 2 == 0) RUBY else SAPPHIRE
        facetedGrain(x, y, 7.5f, c, 6, u * 5f + i, if (u > 0f) 1f else 0f)
        if (u >= 1f) sparkle(x - 1, y - 2, 7f, maxOf(0f, wave(t * 1.5f + i * 0.23f)))
    }
}
