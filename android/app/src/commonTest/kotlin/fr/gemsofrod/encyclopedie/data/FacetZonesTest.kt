package fr.gemsofrod.encyclopedie.data

import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Pierres à plusieurs couleurs : part de chaque zone sur un trajet, rendu et sauvegarde. */
class FacetZonesTest {
    private val stone = FacetGeometry.build(FacetPresets.brilliantRound)
    private val up = Vec3(0.0, 1.0, 0.0)

    /** La part calculée d'un trait égale un comptage fin le long du trajet, dans les trois dispositions. */
    @Test
    fun shareMatchesFineCounting() {
        val rnd = Random(7)
        val points = stone.faces.flatMap { it.points }
        for (layout in ZoneLayout.entries) for (width in listOf(ColorZones.SHARP, ColorZones.SOFT)) {
            val z = ColorZones(List(2) { StoneColor(40.0, 0.5, 0.5) }, ColorZones.evenCuts(3, layout), layout, 30.0, width)
            val f = ZoneField(z, points, ZoneField.axisOf(z), up)
            fun any() = Vec3(rnd.nextDouble(-0.6, 0.6), rnd.nextDouble(-0.4, 0.4), rnd.nextDouble(-0.6, 0.6))
            repeat(60) {
                val p = any(); val q = any()
                for (i in 0..1) {
                    val n = 4000
                    val fine = (0 until n).sumOf { k -> ((f.position(p + (q - p) * ((k + 0.5) / n)) - z.cuts[i]) / width + 0.5).coerceIn(0.0, 1.0) } / n
                    val tolerance = if (layout == ZoneLayout.CORE) 0.08 else 0.002
                    assertTrue(abs(fine - f.share(i, p, q)) < tolerance, "$layout $width : $fine / ${f.share(i, p, q)}")
                }
            }
        }
    }

    /** Deux zones de la même couleur : exactement la pierre unie. */
    @Test
    fun sameColourTwiceIsThePlainStone() {
        val plain = FacetRenderSettings.forMaterial(FacetMaterial.AMETHYSTE)
        val c = plain.colors[0]
        for (layout in ZoneLayout.entries) {
            val twice = plain.copy(zones = ColorZones(listOf(c, c), ColorZones.evenCuts(3, layout), layout))
            assertContentEquals(FacetRenderer.render(stone, plain, 40, 1).pixels, FacetRenderer.render(stone, twice, 40, 1).pixels)
        }
    }

    /** Rouge moins bleu, en moyenne, sur les pixels de l'image choisis par [where] (x et y de -1 à 1). */
    private fun warmth(s: FacetRenderSettings, stone: FacetStone = this.stone, where: (Double, Double) -> Boolean): Double {
        val n = 90
        val r = FacetRenderer.render(stone, s, n, 1, background = 0)
        var sum = 0.0; var count = 0
        for (y in 0 until n) for (x in 0 until n) {
            val p = r.pixels[y * n + x]
            if (p == 0xFF000000.toInt() || p == 0 || !where((x + 0.5) / n * 2 - 1, (y + 0.5) / n * 2 - 1)) continue
            sum += (p shr 16 and 0xFF) - (p and 0xFF); count++
        }
        return sum / max(1, count)
    }

    /**
     * Amétrine dans le rectangle à degrés : un côté violet, l'autre doré, et ils changent de
     * côté avec le demi-tour. Dans le brillant rond, la lumière traverse tout : ils se mélangent.
     */
    @Test
    fun ametrineShowsBothColoursWhereTheyAre() {
        val step = FacetGeometry.build(FacetPresets.stepRectangle)
        val a = FacetRenderSettings.forMaterial(FacetMaterial.AMETRINE)
        fun contrast(s: FacetRenderSettings, st: FacetStone) = warmth(s, st) { x, _ -> x > 0.3 } - warmth(s, st) { x, _ -> x < -0.3 }
        val straight = contrast(a, step)
        assertTrue(straight > 40, "écart doré / violet : $straight")
        contrast(a.copy(zones = a.zones!!.copy(angleDeg = 180.0)), step).let { assertTrue(it < -40, "retournée : $it") }
        contrast(a, stone).let { assertTrue(it < straight / 2, "le brillant rond doit mélanger : $it / $straight") }
    }

    /** La nouvelle taille de départ est une pierre finie, allongée, sans passe perdue. */
    @Test
    fun stepRectangleIsAFinishedStone() {
        val st = FacetGeometry.build(FacetPresets.stepRectangle)
        assertTrue(st.closed, "brut : ${st.issues} ${st.visibleCount} ${st.depths} ${st.faces.filter { it.plane == null }.map { it.points }}"); assertTrue(st.issues.isEmpty(), "${st.issues}")
        val p = st.faces.flatMap { it.points }
        val ratio = (p.maxOf { it.x } - p.minOf { it.x }) / (p.maxOf { it.z } - p.minOf { it.z })
        assertTrue(abs(ratio - 1.5) < 1e-6, "$ratio")
        assertEquals(33, st.visibleCount.values.sum(), "${st.visibleCount}")
    }

    @Test
    fun cutsNeverCrossNorLeaveTheStone() {
        var z = ColorZones(List(2) { StoneColor(0.0, 0.5, 0.5) }, listOf(-0.3, 0.3))
        z = z.withCut(0, 5.0)
        assertTrue(z.cuts[0] < z.cuts[1])
        z = z.withCut(1, -5.0)
        assertTrue(z.cuts[0] < z.cuts[1])
        assertEquals(0.9, z.withCut(1, 9.0).cuts[1])
        assertTrue(z.withLayout(ZoneLayout.CORE).withCut(0, -1.0).cuts[0] > 0)
    }

    @Test
    fun colourCountKeepsChosenColours() {
        val extra = listOf(StoneColor(10.0, 0.5, 0.5), StoneColor(200.0, 0.5, 0.5))
        val one = FacetRenderSettings.forMaterial(FacetMaterial.TOURMALINE)
        val three = one.withColorCount(3, extra)
        assertEquals(listOf(one.colors[0]) + extra, three.colors)
        val red = StoneColor(0.0, 0.9, 0.5)
        assertEquals(red, three.withColor(2, red).colors[2])
        assertEquals(three.colors.take(2), three.withColorCount(2, extra).colors)
        assertNull(three.withColorCount(1, extra).zones)
    }

    /** Les couleurs gardées avec une taille reviennent telles quelles ; les anciennes tailles se lisent toujours. */
    @Test
    fun looksSurviveSaving() {
        for (m in listOf(FacetMaterial.AMETRINE, FacetMaterial.TOURMALINE_TRICOLORE, FacetMaterial.TOURMALINE_MELON, FacetMaterial.RUBIS)) {
            val look = FacetRenderSettings.forMaterial(m).copy(lighting = FacetLighting.SUN)
            val d = FacetPresets.brilliantRound.copy(material = m, look = look)
            assertEquals(d, FacetDesignCodec.decode(FacetDesignCodec.encode(d)))
            assertTrue(!FacetPresets.isUntouched(d))
            assertNull(d.withMaterial(FacetMaterial.DIAMANT).look)
        }
        val plain = FacetDesignCodec.encode(FacetPresets.brilliantRound)
        assertEquals(5, plain.lineSequence().first().count { it == '|' })
        assertNull(FacetDesignCodec.decode(plain)!!.look)
    }
}
