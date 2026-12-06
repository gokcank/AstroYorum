package com.gokcank.astroyorum.ui.birthchart

import com.gokcank.astroyorum.data.BirthChartData
import com.gokcank.astroyorum.data.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BirthChartTest {

    @Test
    fun `buildChartPlacements maps all 11 bodies and spreads colliding signs`() {
        val chart = BirthChartData(
            sunSign = "Koç",
            moonSign = "Koç",
            risingSign = "Koç",
            mercury = "Koç",
            venus = "Boğa",
            mars = "İkizler",
            jupiter = "Yengeç",
            saturn = "Aslan",
            uranus = "Başak",
            neptune = "Terazi",
            pluto = "Akrep"
        )

        val placements = buildChartPlacements(chart)
        assertEquals(11, placements.size)

        val ariesBodies = placements.filter { it.signIndex == 0 }
        assertEquals(4, ariesBodies.size)
        // Fractions inside Aries must all be strictly distinct and within (0, 1)
        val fractions = ariesBodies.map { it.slotFraction }.toSet()
        assertEquals(4, fractions.size)
        assertTrue(fractions.all { it > 0f && it < 1f })
        assertTrue(ariesBodies.any { it.radialTier == 0 } && ariesBodies.any { it.radialTier == 1 })
    }

    @Test
    fun `computeChartAspects detects square trine and opposition accurately`() {
        val chart = BirthChartData(
            sunSign = "Koç",      // 0
            moonSign = "Yengeç",   // 3 -> square (90°) to Sun, square to Libra
            risingSign = "Aslan",  // 4 -> trine (120°) to Sun
            mercury = "Terazi",    // 6 -> opposition (180°) to Sun
            venus = "Koç",
            mars = "Koç",
            jupiter = "Boğa",
            saturn = "Boğa",
            uranus = "Boğa",
            neptune = "Boğa",
            pluto = "Boğa"
        )

        val placements = buildChartPlacements(chart)
        val aspects = computeChartAspects(placements)

        assertTrue(aspects.any { it.fromSymbol == "☉" && it.toSymbol == "☽" && it.type == AspectType.SQUARE })
        assertTrue(aspects.any { it.fromSymbol == "☉" && it.toSymbol == "ASC" && it.type == AspectType.TRINE })
        assertTrue(aspects.any { it.fromSymbol == "☉" && it.toSymbol == "☿" && it.type == AspectType.OPPOSITION })
    }

    @Test
    fun `calculateSimpleChart handles extreme profile inputs safely`() {
        val profile = UserProfile(birthDay = 99, birthMonth = -3, birthYear = 1995, birthHour = 25)
        val chart = calculateSimpleChart(profile)
        assertTrue(chart.sunSign.isNotBlank())
        assertTrue(chart.risingSign.isNotBlank())
    }
}
