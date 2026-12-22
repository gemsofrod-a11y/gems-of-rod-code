package fr.gemsofrod.encyclopedie.data

import java.io.File
import kotlin.math.PI
import kotlin.math.acos
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobeAndBirthTest {
    private val shapes = WorldOutlines.parse(File("src/androidMain/assets/world/outlines.txt").readText())

    private fun degrees(a: GeoPoint, b: GeoPoint): Double {
        val p = a.vector()
        val q = b.vector()
        return acos((p[0] * q[0] + p[1] * q[1] + p[2] * q[2]).toDouble().coerceIn(-1.0, 1.0)) * 180 / PI
    }

    @Test
    fun everySiteLiesInItsCountryAndHasGems() {
        val lost = MiningSites.all.filter { site ->
            val place = OriginPlaces.of(site.country)!!
            val centre = place.pin ?: shapes.getValue(place.key!!).centre
            val radius = if (place.pin != null) place.radius else shapes.getValue(place.key!!).radius
            degrees(site.point, centre) > radius + 1
        }.map { it.name("fr") }
        assertEquals("gisements hors de leur pays", emptyList<String>(), lost)
        val empty = MiningSites.all.filter { site -> MiningSites.of(site.country).none { it.first === site } }.map { it.name("fr") }
        assertEquals("gisements sans gemme", emptyList<String>(), empty)
    }

    @Test
    fun signsFollowTheCalendar() {
        val expected = mapOf(
            (1 to 1) to "Capricorne", (1 to 19) to "Capricorne", (1 to 20) to "Verseau", (2 to 18) to "Verseau",
            (2 to 29) to "Poissons", (3 to 20) to "Poissons", (3 to 21) to "Bélier", (6 to 20) to "Gémeaux",
            (7 to 23) to "Lion", (10 to 22) to "Balance", (10 to 23) to "Scorpion", (11 to 21) to "Scorpion",
            (12 to 21) to "Sagittaire", (12 to 22) to "Capricorne", (12 to 31) to "Capricorne"
        )
        for ((date, sign) in expected) assertEquals("$date", sign, BirthStones.sign(date.first, date.second))
        for (month in 1..12) for (day in 1..BirthStones.daysIn(month)) {
            val (start, end) = BirthStones.period(BirthStones.sign(month, day))
            val inside = (month == start.first && day >= start.second) || (month == end.first && day <= end.second)
            assertTrue("$day/$month", inside)
        }
    }

    @Test
    fun everyDateHasStones() {
        for (month in 1..12) assertTrue("mois $month", BirthStones.monthStones(month).isNotEmpty())
        for (sign in ZodiacSigns.labels) assertTrue(sign, BirthStones.signStones(sign, 4).size >= 3)
    }

    @Test
    fun gameIsAlwaysWinnable() {
        repeat(200) { seed ->
            val game = GlobeGame.create(Random(seed))
            assertEquals(GlobeGame.ROUNDS, game.questions.size)
            while (true) {
                val question = game.question ?: break
                assertTrue(question.gem.id, question.answers.keys.all { it in shapes })
                assertEquals(GlobeGuess.RIGHT, game.guess(question.answers.keys.first()))
                game.next()
            }
            assertEquals(game.maxScore, game.score)
        }
    }

    @Test
    fun aMissGivesAHintThenEndsTheRound() {
        val game = GlobeGame.create(Random(1))
        val question = game.question!!
        assertEquals(GlobeGuess.SECOND_CHANCE, game.guess("mongolia"))
        assertEquals(4, game.candidates.size)
        assertEquals(1, game.candidates.count { it in question.answers })
        assertEquals(GlobeGuess.WRONG, game.guess("mongolia"))
        assertEquals(0, game.score)
        game.next()
        assertTrue(game.candidates.isEmpty())
    }
}
