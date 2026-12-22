package fr.gemsofrod.encyclopedie

import fr.gemsofrod.encyclopedie.data.GemOrigins
import fr.gemsofrod.encyclopedie.data.OriginPlaces
import fr.gemsofrod.encyclopedie.data.WorldOutlines
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Chaque pays d'origine du catalogue doit avoir sa place sur le globe. */
class WorldOutlinesTest {
    private val shapes = WorldOutlines.parse(File("src/androidMain/assets/world/outlines.txt").readText())

    @Test
    fun everyOriginIsOnTheGlobe() {
        val missing = GemOrigins.groups().map { it.first }.filter { label ->
            val place = OriginPlaces.of(label)
            place == null || (place.key == null && place.pin == null) || (place.key != null && place.key !in shapes)
        }
        assertEquals("origines sans emplacement", emptyList<String>(), missing)
    }

    @Test
    fun outlinesAreUsable() {
        for (shape in shapes.values) {
            assertTrue(shape.key, shape.radius > 0f && shape.rings.isNotEmpty())
            assertTrue(shape.key, shape.rings.all { it.size >= 9 })
        }
    }
}
