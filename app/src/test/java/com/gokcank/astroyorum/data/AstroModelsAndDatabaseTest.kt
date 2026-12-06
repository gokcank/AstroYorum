package com.gokcank.astroyorum.data

import com.gokcank.astroyorum.ui.birthchart.calculateSimpleChart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AstroModelsAndDatabaseTest {

    @Test
    fun calculateZodiacId_coversAllSignBoundaries() {
        assertEquals(0, calculateZodiacId(21, 3))  // Koç start
        assertEquals(0, calculateZodiacId(19, 4))  // Koç end
        assertEquals(1, calculateZodiacId(20, 4))  // Boğa start
        assertEquals(2, calculateZodiacId(21, 5))  // İkizler start
        assertEquals(3, calculateZodiacId(21, 6))  // Yengeç start
        assertEquals(4, calculateZodiacId(23, 7))  // Aslan start
        assertEquals(5, calculateZodiacId(23, 8))  // Başak start
        assertEquals(6, calculateZodiacId(23, 9))  // Terazi start
        assertEquals(7, calculateZodiacId(23, 10)) // Akrep start
        assertEquals(8, calculateZodiacId(22, 11)) // Yay start
        assertEquals(9, calculateZodiacId(22, 12)) // Oğlak start
        assertEquals(9, calculateZodiacId(19, 1))  // Oğlak end
        assertEquals(10, calculateZodiacId(20, 1)) // Kova start
        assertEquals(11, calculateZodiacId(19, 2)) // Balık start
        assertEquals(11, calculateZodiacId(20, 3)) // Balık end
    }

    @Test
    fun zodiacDatabase_has12UniqueSignsAndClampsBounds() {
        assertEquals(12, ZodiacDatabase.signs.size)
        assertEquals((0..11).toList(), ZodiacDatabase.signs.map { it.id })
        assertTrue(ZodiacDatabase.signs.all { it.englishName.isNotBlank() && it.name.isNotBlank() })
        assertEquals("Aries", ZodiacDatabase.getById(-5).englishName)
        assertEquals("Pisces", ZodiacDatabase.getById(99).englishName)
    }

    @Test
    fun tarotDatabase_provides32CardsAndDistinctThreeCardSpread() {
        val totalCards = TarotDatabase.majorArcana.size + TarotDatabase.minorKupalar.size
        assertEquals(32, totalCards)
        val daily = TarotDatabase.getDailyCard()
        assertTrue(daily.name.isNotBlank())

        val spread = TarotDatabase.getThreeCardSpread()
        val ids = setOf(spread.first.id, spread.second.id, spread.third.id)
        assertEquals(3, ids.size)
    }

    @Test
    fun calculateSimpleChart_handlesNormalAndExtremeInputsSafely() {
        val normal = calculateSimpleChart(UserProfile(birthDay = 15, birthMonth = 8, birthYear = 1995, birthHour = 10))
        assertEquals("Aslan", normal.sunSign)
        assertTrue(normal.risingSign.isNotBlank())

        val extreme = calculateSimpleChart(UserProfile(birthDay = -10, birthMonth = 99, birthYear = -1, birthHour = -5))
        assertTrue(extreme.sunSign.isNotBlank())
        assertTrue(extreme.moonSign.isNotBlank())
    }
}
