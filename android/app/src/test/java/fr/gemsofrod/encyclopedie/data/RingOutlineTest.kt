package fr.gemsofrod.encyclopedie.data

import androidx.compose.ui.geometry.Offset
import fr.gemsofrod.encyclopedie.ui.components.RingStoneGeometry
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Les tailles dessinées (quiz, compositeur de bague) ont la forme que leur nom annonce. */
class RingOutlineTest {
    /** Angle intérieur au sommet [i], pierre à ses proportions habituelles. */
    private fun angle(shape: RingCutShape, i: Int): Double {
        val r = RingStoneGeometry.usualRatio(shape)
        val o = RingStoneGeometry.outline(shape).map { Offset(it.x, it.y * r) }
        val p = o[i]; val a = o[(i - 1 + o.size) % o.size] - p; val b = o[(i + 1) % o.size] - p
        return acos(((a.x * b.x + a.y * b.y) / (hypot(a.x, a.y) * hypot(b.x, b.y))).toDouble().coerceIn(-1.0, 1.0)) * 180 / PI
    }

    private fun corners(shape: RingCutShape) = RingStoneGeometry.outline(shape).indices.count { angle(shape, it) < 150 }

    @Test
    fun pointsAreWhereTheyShouldBe() {
        val expected = mapOf(
            RingCutShape.RONDE to 0, RingCutShape.OVALE to 0, RingCutShape.COUSSIN to 0,
            RingCutShape.MARQUISE to 2, RingCutShape.POIRE to 1, RingCutShape.BRIOLETTE to 1, RingCutShape.TRILLION to 3,
            RingCutShape.KITE to 4, RingCutShape.PRINCESSE to 4, RingCutShape.BAGUETTE to 4,
            RingCutShape.ASSCHER to 8, RingCutShape.EMERAUDE_CUT to 8, RingCutShape.RADIANT to 8,
            RingCutShape.COEUR to 2 // la pointe du bas et le creux du haut
        )
        assertEquals(RingCutShape.entries.toSet(), expected.keys)
        for ((shape, n) in expected) assertEquals(shape.name, n, corners(shape))
    }

    @Test
    fun outlinesFillTheirFrame() {
        for (shape in RingCutShape.entries) {
            val o = RingStoneGeometry.outline(shape)
            assertEquals(shape.name, -1f, o.minOf { it.y }, 1e-3f); assertEquals(shape.name, 1f, o.maxOf { it.y }, 2e-3f)
            assertTrue(shape.name, o.maxOf { abs(it.x) } in 0.84f..1.001f)
            assertEquals("${shape.name} symétrique", o.maxOf { it.x }, -o.minOf { it.x }, 1e-3f)
            assertEquals("${shape.name} sans doublon", o.size, o.map { (it.x * 1e4).toInt() to (it.y * 1e4).toInt() }.distinct().size)
        }
    }

    /** Vue de face, une ronde est ronde et les pierres allongées le sont vraiment. */
    @Test
    fun usualProportions() {
        assertEquals(1f, RingStoneGeometry.usualRatio(RingCutShape.RONDE), 0f)
        for (s in listOf(RingCutShape.OVALE, RingCutShape.POIRE, RingCutShape.MARQUISE, RingCutShape.BRIOLETTE)) assertTrue(RingStoneGeometry.usualRatio(s) > 1.3f)
    }
}
