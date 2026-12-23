package fr.gemsofrod.encyclopedie.data

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Partie professionnelle de l'Atelier : ces chiffres servent sur de vraies pierres. */
class FacetProTest {
    private val round = FacetPresets.brilliantRound
    private fun optics(pavilion: Double, ri: Double) =
        FacetOptics.analyse(FacetGeometry.build(FacetPro.withMainAngles(round, pavilion, null)), ri, size = 160)

    /** Valeurs d'un second programme écrit à part (tirage au hasard de 157 000 rayons par pierre). */
    @Test
    fun opticsMatchIndependentMonteCarlo() {
        val expected = listOf(
            Triple(33.0, 1.762, doubleArrayOf(0.722, 0.090, 0.176, 0.012)),
            Triple(36.0, 1.762, doubleArrayOf(0.176, 0.095, 0.467, 0.262)),
            Triple(41.0, 1.762, doubleArrayOf(0.033, 0.039, 0.438, 0.490)),
            Triple(41.0, 1.544, doubleArrayOf(0.039, 0.016, 0.450, 0.494)),
            Triple(40.75, 2.417, doubleArrayOf(0.075, 0.079, 0.496, 0.349))
        )
        for ((angle, ri, v) in expected) {
            val m = optics(angle, ri)
            assertEquals(v[0], m.leak, 0.015, "fuite $angle $ri")
            assertEquals(v[1], m.low, 0.015, "bas $angle $ri")
            assertEquals(v[2], m.high, 0.015, "haut $angle $ri")
            assertEquals(v[3], m.head, 0.015, "tête $angle $ri")
            assertEquals(1.0, m.leak + m.low + m.high + m.head, 1e-9)
        }
    }

    @Test
    fun belowCriticalAngleTheStoneIsAWindow() {
        for (m in listOf(FacetMaterial.CORINDON, FacetMaterial.QUARTZ, FacetMaterial.TOPAZE)) {
            // le basculement se joue en quelques degrés autour de l'angle critique
            val below = optics(m.criticalAngleDeg - 3, m.ri).window
            val above = optics(m.criticalAngleDeg + 3, m.ri).window
            assertTrue(below > 0.3, "$m sous l'angle critique : $below")
            assertTrue(above < 0.08, "$m au-dessus : $above")
        }
    }

    /** Usages du métier : diamant vers 41°, quartz vers 42-43°. */
    @Test
    fun suggestedAnglesMatchPractice() {
        for ((m, range) in listOf(FacetMaterial.DIAMANT to 40.0..42.5, FacetMaterial.QUARTZ to 41.5..44.0, FacetMaterial.TOPAZE to 41.0..44.5, FacetMaterial.CORINDON to 40.0..44.5)) {
            val best = assertNotNull(FacetPro.bestOf(FacetPro.pavilionCurve(round.copy(material = m)), m))
            assertTrue(best in range, "$m : $best")
            assertTrue(best > m.criticalAngleDeg)
        }
    }

    /** Rapport des tangentes : mêmes facettes, mêmes rencontres, même vue de dessus. */
    @Test
    fun newAnglesKeepEveryMeetPoint() {
        for (design in FacetPresets.all) for (byDepth in listOf(false, true)) {
            val s0 = FacetGeometry.build(design)
            // la même taille, toutes ses profondeurs réglées au curseur (coins à profondeur unique seulement)
            val source = if (!byDepth) design else design.copy(tiers = design.tiers.mapIndexed { i, t ->
                if (t.side == FacetSide.GIRDLE) t else t.copy(rule = FacetRule.VALUE, value = s0.depths.getValue(i))
            })
            val before = FacetGeometry.build(source)
            val after = FacetGeometry.build(FacetPro.withMainAngles(source, 43.7, 30.5))
            assertEquals(before.faces.size, after.faces.size, "${design.name} $byDepth")
            assertEquals(before.visibleCount, after.visibleCount)
            fun plan(s: FacetStone) = s.faces.flatMap { it.points }.map { (it.x * 1e5).toLong() / 10 to (it.z * 1e5).toLong() / 10 }
            val b = plan(before); val a = plan(after)
            assertTrue(a.all { p -> b.any { q -> abs(p.first - q.first) <= 2 && abs(p.second - q.second) <= 2 } }, "vue de dessus modifiée : ${design.name} $byDepth")
        }
    }

    @Test
    fun tangentRatioIsExact() {
        val d = FacetPro.withMainAngles(round, 43.0, 32.0)
        fun t(a: Double) = tan(a * PI / 180)
        val k = t(43.0) / t(41.0); val c = t(32.0) / t(34.5)
        for ((o, n) in round.tiers.zip(d.tiers)) when (o.side) {
            FacetSide.PAVILION -> assertEquals(t(o.angleDeg) * k, t(n.angleDeg), 1e-9)
            FacetSide.CROWN -> assertEquals(t(o.angleDeg) * c, t(n.angleDeg), 1e-9)
            FacetSide.GIRDLE -> assertEquals(o, n)
        }
        assertEquals(43.0, d.tiers[0].angleDeg, 1e-9)
    }

    @Test
    fun planFillsTheRoughWithoutLeavingIt() {
        val cases = listOf(
            RoughStone(12.0, 9.0, 7.0, 11.0, 5.0) to LimitingSide.WIDTH,
            RoughStone(12.0, 12.0, 4.0, null, 0.0) to LimitingSide.HEIGHT,
            RoughStone(6.0, 14.0, 14.0, 20.0, 10.0) to LimitingSide.WIDTH
        )
        for ((rough, side) in cases) {
            val plan = assertNotNull(FacetPro.planFor(round.copy(material = FacetMaterial.CORINDON), rough))
            val keep = 1 - rough.allowancePercent / 100
            assertEquals(side, plan.limiting)
            assertTrue(plan.finished.lengthMm <= maxOf(rough.lengthMm, rough.widthMm) * keep + 1e-9)
            assertTrue(plan.finished.widthMm <= minOf(rough.lengthMm, rough.widthMm) * keep + 1e-9)
            assertTrue(plan.finished.heightMm <= rough.heightMm * keep + 1e-9)
            // une des dimensions est atteinte : pas de matière perdue pour rien
            assertTrue(abs(plan.finished.widthMm - minOf(rough.lengthMm, rough.widthMm) * keep) < 1e-9 || abs(plan.finished.heightMm - rough.heightMm * keep) < 1e-9)
            if (rough.weightCt == null) assertNull(plan.yieldPercent) else assertEquals(plan.finished.carats / rough.weightCt * 100, plan.yieldPercent!!, 1e-9)
        }
        assertNull(FacetPro.planFor(FacetPresets.blank("x"), RoughStone(10.0, 10.0, 10.0)), "un cube non taillé n'a pas de plan")
        assertNull(FacetPro.planFor(round, RoughStone(0.0, 10.0, 10.0)))
    }

    @Test
    fun checksEndAtTheFinishedStone() {
        for (design in FacetPresets.all) {
            val checks = FacetPro.checks(design)
            val m = FacetGeometry.metrics(design, FacetGeometry.build(design))!!
            assertEquals(design.tiers.size, checks.size)
            assertEquals(m.lengthMm, checks.last().lengthMm, 1e-9); assertEquals(m.widthMm, checks.last().widthMm, 1e-9); assertEquals(m.heightMm, checks.last().heightMm, 1e-9)
            for ((a, b) in checks.zipWithNext()) assertTrue(b.heightMm <= a.heightMm + 1e-9 && b.widthMm <= a.widthMm + 1e-9, "la pierre ne peut que diminuer")
            checks.forEach { c -> assertEquals(design.tiers[c.tier].side == FacetSide.PAVILION, c.criticalMarginDeg != null) }
        }
    }

    /** Coussin : rondiste à 1, 1,12 et 1,07 fois la demi-largeur, soit autant de cotes entre plats. */
    @Test
    fun girdleTiersGiveTheCaliperWidth() {
        val c = FacetPro.checks(FacetPresets.cushionGor).associateBy { FacetPresets.cushionGor.tiers[it.tier].name }
        val half = c.getValue("G1").acrossFlatsMm!! / 2
        assertEquals(8.0 / 2.4, half, 1e-9)
        assertEquals(2 * 1.12 * half, c.getValue("G2").acrossFlatsMm!!, 1e-9)
        assertEquals(2 * 1.07 * half, c.getValue("G3").acrossFlatsMm!!, 1e-9)
        assertNull(c.getValue("P1").acrossFlatsMm)
    }

    @Test
    fun machineOffsetIsAddedToTheDial() {
        assertEquals(41.4, MachineSetup(0.4).dial(41.0), 1e-12)
        assertEquals(40.7, MachineSetup(-0.3).dial(41.0), 1e-12)
    }

    @Test
    fun enginePlanesDescribeTheStone() {
        val stone = FacetGeometry.build(round)
        val rows = enginePlanes(stone).removeSurrounding("[[", "]]").split("],[").map { r -> r.split(",").map { it.toDouble() } }
        assertEquals(stone.faces.size, rows.size)
        for (r in rows) { assertEquals(1.0, r[0] * r[0] + r[1] * r[1] + r[2] * r[2], 1e-5); assertTrue(r[3] >= -1e-6, "le centre du rondiste est dans la pierre") }
    }
}
