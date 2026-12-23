package fr.gemsofrod.cad

import org.junit.Assert.assertTrue
import org.junit.Test

/** Version gratuite (12/12/2026) : ce qui reste ouvert doit exister, et les points de départ gratuits n'utiliser que du gratuit. */
class FreeTierTest {
    @Test fun openCreationsAndTemplatesExist() {
        val creations = Ring.CREATIONS.map { it.first }.toSet(); val templates = Ring.TEMPLATES.map { it.first }.toSet()
        assertTrue(creations.containsAll(Free.creations)); assertTrue(templates.containsAll(Free.templates))
        assertTrue("création libre et dessin sont Pro", "libre" !in Free.creations && "dessin" !in Free.creations && "collier-libre" !in Free.creations)
    }

    @Test fun freeStartsUseOnlyFreeChoices() {
        val starts = Ring.TEMPLATES.filter { it.first in Free.templates }.map { it.third } + Ring.default()
        for (r in starts) {
            assertTrue(Free.allows("gem", r.str("gem", "diamant"))); assertTrue(Free.allows("cut", r.str("cut", "rond")))
            assertTrue(Free.allows("shank", r.str("shankStyle", "fendu"))); assertTrue(Free.allows("setting", r.str("setting", "griffes")))
        }
    }
}
