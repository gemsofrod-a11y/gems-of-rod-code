package fr.gemsofrod.cad

import androidx.compose.ui.geometry.Offset
import fr.gemsofrod.cad.ui.Node
import fr.gemsofrod.cad.ui.SHAPES
import fr.gemsofrod.cad.ui.Trace
import fr.gemsofrod.cad.ui.curveOf
import fr.gemsofrod.cad.ui.segmentsOf
import fr.gemsofrod.cad.ui.shapeTrace
import fr.gemsofrod.cad.ui.simplify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Mode Dessin (09/12/2026) : formes de base et courbes portées par des points. */
class DrawShapesTest {
    private fun near(a: Offset, b: Offset, e: Float = 1e-3f) = (a - b).getDistance() < e

    @Test fun everyShapeFitsItsFrame() {
        for ((id, _) in SHAPES) {
            val t = shapeTrace(id, Offset(-5f, -5f), Offset(5f, 5f), 1f, false)
            val c = curveOf(t)
            assertTrue("$id : courbe vide", c.size > 4)
            // la courbe reste à peu près dans le cadre tiré (les arrondis peuvent déborder un peu)
            assertTrue("$id déborde", c.all { Math.abs(it.x) < 6f && Math.abs(it.y) < 6f })
            // une forme fermée ne répète pas son premier point mais s'en approche assez pour que le moteur la ferme
            if (t.closed) assertTrue("$id mal fermée", (c.first() - c.last()).getDistance() < 1.2f)
        }
    }

    @Test fun curvePassesThroughEveryPoint() {
        val t = Trace(listOf(Node(Offset(0f, 0f), false), Node(Offset(4f, 3f), false), Node(Offset(8f, 0f), true), Node(Offset(12f, 5f), false)), false, 1f, false)
        val segs = segmentsOf(t)
        assertEquals(3, segs.size)
        segs.forEachIndexed { i, s -> assertTrue(near(s.first(), t.nodes[i].p)); assertTrue(near(s.last(), t.nodes[i + 1].p)) }
    }

    @Test fun cornersMakeStraightEdges() {
        // un carré : quatre angles, donc quatre côtés droits
        val t = shapeTrace("carre", Offset(0f, 0f), Offset(10f, 10f), 1f, false)
        assertEquals(4, t.nodes.size)
        assertTrue(segmentsOf(t)[0].all { Math.abs(it.y) < 1e-4f })
    }

    @Test fun addingAPointBendsTheLine() {
        val straight = shapeTrace("ligne", Offset(0f, 0f), Offset(10f, 0f), 1f, false)
        assertTrue(curveOf(straight).all { Math.abs(it.y) < 1e-4f })
        val bent = straight.copy(nodes = listOf(straight.nodes[0], Node(Offset(5f, 3f), false), straight.nodes[1]))
        assertTrue(curveOf(bent).maxOf { it.y } > 2.9f)
    }

    @Test fun regularShapesStayRegular() {
        val c = shapeTrace("cercle", Offset(0f, 0f), Offset(10f, 4f), 1f, false)
        val xs = c.nodes.map { it.p.x }; val ys = c.nodes.map { it.p.y }
        assertEquals(xs.max() - xs.min(), ys.max() - ys.min(), 1e-3f)
    }

    @Test fun freehandIsSimplified() {
        val pts = (0..200).map { Offset(it * 0.05f, 0f) }
        assertEquals(2, simplify(pts, 0.12f).size)
    }
}
