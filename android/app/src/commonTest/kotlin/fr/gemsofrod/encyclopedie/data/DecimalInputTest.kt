package fr.gemsofrod.encyclopedie.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class DecimalInputTest {
    @Test
    fun readsBothSeparators() {
        assertEquals(1.25, "1,25".toDecimalOrNull())
        assertEquals(1.25, " 1.25 ".toDecimalOrNull())
        assertEquals(-3.5, "-3,5".toDecimalOrNull())
        assertEquals(1250.5, "1 250,50".toDecimalOrNull())
        assertEquals(1250.5, "1\u202F250,50 €".toDecimalOrNull())
        assertEquals(1250.5, "1.250,50".toDecimalOrNull())
        assertEquals(1250.5, "1,250.50".toDecimalOrNull())
        assertEquals(1250000.0, "1.250.000".toDecimalOrNull())
        assertEquals(2.0, "2 ct".toDecimalOrNull())
    }

    @Test
    fun rejectsWhatIsNotANumber() {
        for (text in listOf("", " ", "€", "abc", "NaN", "Infinity", "1e400", "12a", "-", ",")) assertNull(text.toDecimalOrNull(), text)
    }

    @Test
    fun catalogIdsAreFoundByIndex() {
        val gems = GemsRepository.gems
        assertEquals(gems.size, gems.map { it.id }.distinct().size)
        gems.forEach { assertEquals(it, GemsRepository.byId(it.id)) }
        assertNull(GemsRepository.byId("inconnu"))
        for (day in 1..366) assertNotNull(GemsRepository.gemOfDay(day))
    }
}

class TextSearchTest {
    @Test
    fun ignoresAccentsCaseAndTrailingSpace() {
        assertEquals(true, "Émeraude".matchesSearch("emeraude "))
        assertEquals(true, "Tourmaline bleue".matchesSearch("BLEUE"))
        assertEquals(true, "Изумруд".matchesSearch("изум"))
        assertEquals(true, "祖母绿".matchesSearch("母"))
        assertEquals(false, "Rubis".matchesSearch("saphir"))
    }
}
