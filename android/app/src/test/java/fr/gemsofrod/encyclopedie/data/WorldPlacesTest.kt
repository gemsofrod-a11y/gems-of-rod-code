package fr.gemsofrod.encyclopedie.data

import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Les 261 lieux de la carte : complets, à leur place, traduits, et reliés à de vraies fiches. */
class WorldPlacesTest {
    private val shapes = WorldOutlines.parse(File("src/androidMain/assets/world/outlines.txt").readText())
    private val languages = listOf("en", "es", "it", "de", "pt", "ru", "nl", "zh")

    @Test
    fun everyPlaceIsThere() {
        val counts = WorldPlaces.all.groupingBy { it.kind }.eachCount()
        assertEquals(mapOf(PlaceKind.MINE to 213, PlaceKind.CUTTING to 22, PlaceKind.LABORATORY to 26), counts)
        assertEquals("identifiants en double", 261, WorldPlaces.all.map { it.id }.toSet().size)
    }

    /** Distance au contour en km, 0 à l'intérieur ; une ville côtière ou une île tolère un petit écart. */
    private fun distance(point: GeoPoint, shape: CountryShape): Double = shape.rings.minOf { ring ->
        val lonLat = (ring.indices step 3).map { i ->
            val lat = kotlin.math.asin(ring[i + 2].toDouble().coerceIn(-1.0, 1.0)) * 180 / PI
            // longitude comptée depuis le point : le contour de la Russie passe la ligne de changement de date
            val east = kotlin.math.atan2(ring[i + 1].toDouble(), ring[i].toDouble()) * 180 / PI - point.lon
            (if (east > 180) east - 360 else if (east < -180) east + 360 else east) to lat
        }
        val scale = cos(point.lat * PI / 180)
        var odd = false
        var nearest = Double.MAX_VALUE
        var j = lonLat.last()
        for (i in lonLat) {
            if ((i.second > point.lat) != (j.second > point.lat) &&
                0 < (j.first - i.first) * (point.lat - i.second) / (j.second - i.second) + i.first
            ) odd = !odd
            val ax = j.first * scale
            val ay = j.second - point.lat
            val dx = i.first * scale - ax
            val dy = i.second - point.lat - ay
            val length = dx * dx + dy * dy
            val t = if (length == 0.0) 0.0 else (-(ax * dx + ay * dy) / length).coerceIn(0.0, 1.0)
            nearest = minOf(nearest, hypot(ax + t * dx, ay + t * dy) * 111)
            j = i
        }
        if (odd) 0.0 else nearest
    }

    @Test
    fun everyPlaceLiesInItsCountry() {
        // île d'Elbe, Zabargad et Kaliningrad ne figurent pas dans les contours simplifiés
        val offMap = setOf("Île d'Elbe, San Piero", "Zabargad", "Iantarny, Kaliningrad")
        val lost = WorldPlaces.all.filter { it.name("fr") !in offMap }.mapNotNull { place ->
            val shape = shapes.getValue(OriginPlaces.of(place.country)!!.key!!)
            distance(place.point, shape).takeIf { it > 15 }?.let { "${place.id} : ${it.toInt()} km" }
        }
        assertEquals("lieux hors de leur pays", emptyList<String>(), lost)
    }

    @Test
    fun everythingIsTranslated() {
        for (place in WorldPlaces.all) {
            val label = place.country
            val names = languages.map { LabelLocalization.localize(label, it) }
            assertTrue("$label sans traduction russe ou chinoise", names[5] != label && names[7] != label)
            assertTrue(place.id, (languages + "fr").all { place.name(it).isNotBlank() && place.address(it).isNotBlank() })
            if (place.kind != PlaceKind.LABORATORY) {
                assertTrue(place.id, place.name("ru").any { it in 'А'..'я' } && place.name("ru").none { it in 'a'..'z' })
                assertTrue(place.id, place.name("zh").any { it in '一'..'鿿' })
            } else {
                assertTrue(place.id, "étage" !in place.address("en"))
            }
        }
        for (stone in PlaceStones.all) {
            assertTrue(stone.label, stone.name("ru").any { it in 'А'..'я' } && stone.name("zh").any { it in '一'..'鿿' })
        }
    }

    @Test
    fun stonesOpenRealPages() {
        val ids = GemsRepository.gems.map { it.id }.toSet()
        for (stone in PlaceStones.all) {
            stone.gemId?.let { assertTrue("fiche ${stone.label}", it in ids) }
            stone.family?.let { assertTrue("famille ${stone.label}", GemFamilies.gemsFor(it).isNotEmpty()) }
        }
        // même nom que la fiche ouverte, sauf quand la pierre citée est plus large qu'elle (saphir → saphir bleu)
        val wider = setOf("apatite", "corail", "jade", "saphir")
        for (stone in PlaceStones.all) if (stone.gemId != null && stone.label !in wider) {
            val gem = GemsRepository.gems.first { it.id == stone.gemId }
            for (language in languages) {
                assertEquals("${stone.label} $language", GemLocalization.localize(gem, language).nom.lowercase(), stone.name(language).lowercase())
            }
        }
        val used = WorldPlaces.all.flatMap { it.stones }.toSet()
        assertEquals("pierres jamais citées", emptyList<String>(), PlaceStones.all.filter { it !in used }.map { it.label })
    }

    @Test
    fun searchAndMaps() {
        fun find(query: String, language: String = "fr") = WorldPlaces.all.filter { it.matches(query, language) }.map { it.name("fr") }
        assertTrue("Muzo" in find("emeraude"))
        assertTrue("Muzo" in find("smaragd", "de"))
        assertTrue("Mererani" in find("tanzanie") && "Mererani" in find("Merelani", "en"))
        val dubai = WorldPlaces.all.first { it.name("fr") == "GIA Dubaï" }
        assertEquals(PlaceVisit.PROFESSIONALS, dubai.visit)
        assertEquals("Uptown Tower, 13th and 14th floors, First Al Khail Street, Dubai", dubai.address("en"))
        val aigs = WorldPlaces.all.first { it.name("fr") == "AIGS" }
        assertEquals("AIGS, Jewelry Trade Center, 48th floor, 919/539 Silom Road, Bang Rak, Bangkok 10500, Thailand", aigs.mapQuery)
        val muzo = WorldPlaces.all.first { it.name("fr") == "Muzo" }
        assertEquals("5.5352, -74.151", muzo.mapQuery)
        assertEquals(muzo.mapQuery, muzo.copyText("fr"))
    }
}
