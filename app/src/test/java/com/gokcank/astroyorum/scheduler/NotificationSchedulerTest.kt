package com.gokcank.astroyorum.scheduler

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class NotificationSchedulerTest {

    private val istanbulTz = TimeZone.getTimeZone("Europe/Istanbul")

    private fun epochMillis(year: Int, monthZeroBased: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance(istanbulTz).apply {
            set(year, monthZeroBased, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun `schedules same morning at 09_00 when current time is before 09_00`() {
        val now = epochMillis(2026, Calendar.DECEMBER, 6, 8, 30)
        val expected = epochMillis(2026, Calendar.DECEMBER, 6, 9, 0)

        assertEquals(expected, NotificationScheduler.computeNextTriggerMillis(now, istanbulTz))
    }

    @Test
    fun `schedules tomorrow at 09_00 when current time is at or after 09_00`() {
        val atNine = epochMillis(2026, Calendar.DECEMBER, 6, 9, 0)
        val evening = epochMillis(2026, Calendar.DECEMBER, 6, 20, 45)
        val expectedTomorrow = epochMillis(2026, Calendar.DECEMBER, 7, 9, 0)

        assertEquals(expectedTomorrow, NotificationScheduler.computeNextTriggerMillis(atNine, istanbulTz))
        assertEquals(expectedTomorrow, NotificationScheduler.computeNextTriggerMillis(evening, istanbulTz))
    }

    @Test
    fun `forceNextDay advances to tomorrow even before 09_00`() {
        val beforeNine = epochMillis(2026, Calendar.DECEMBER, 6, 8, 59)
        val expectedTomorrow = epochMillis(2026, Calendar.DECEMBER, 7, 9, 0)

        assertEquals(
            expectedTomorrow,
            NotificationScheduler.computeNextTriggerMillis(beforeNine, istanbulTz, forceNextDay = true)
        )
    }

    @Test
    fun `notification window stays 30 minutes`() {
        assertEquals(30L * 60L * 1000L, NotificationScheduler.WINDOW_LENGTH_MILLIS)
    }
}
