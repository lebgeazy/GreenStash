package com.starry.greenstash

import com.starry.greenstash.database.goal.MonthlyCheckIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class MonthlyCheckInTest {
    @Test
    fun dayThirtyOneIsDueOnTheLastDayOfShortMonths() {
        assertEquals(
            LocalDate.of(2026, 2, 28),
            MonthlyCheckIn.dueDate(31, YearMonth.of(2026, 2))
        )
    }

    @Test
    fun checkInCanOnlyBeCompletedOncePerMonthAfterItsChosenDay() {
        val today = LocalDate.of(2026, 12, 15)
        assertFalse(MonthlyCheckIn.isDue(16, "", today))
        assertTrue(MonthlyCheckIn.isDue(15, "", today))
        assertFalse(MonthlyCheckIn.isDue(15, "2026-12", today))
    }

    @Test
    fun invalidCheckInDaysAreDisabled() {
        assertEquals(null, MonthlyCheckIn.dueDate(0, YearMonth.of(2026, 12)))
        assertFalse(MonthlyCheckIn.isDue(32, "", LocalDate.of(2026, 12, 31)))
    }
}
