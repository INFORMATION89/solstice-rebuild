package io.github.information89.solstice

import io.github.information89.solstice.weather.*
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class PastDaysTest {
    private val today = LocalDate.parse("2026-09-15")
    private fun day(date: LocalDate, high: Double? = 25.0) = Day(date, high, 15.0, null, apparentHighC = 26.0, apparentLowC = null)

    @Test fun whatIsSavedReadsBack() {
        val days = listOf(day(today.minusDays(1), high = null), day(today))
        assertEquals(days, decodeDays(encodeDays(days)))
        assertEquals(emptyList<Day>(), decodeDays(""))
    }

    @Test fun damagedLinesAreLeftOut() {
        val text = "nonsense\n2026-13-40,1,2,3,4\n2026-09-13,1,2,3\n2026-09-13,x,2,3,4\n2026-09-13,NaN,2,3,4\n2026-09-14,25.0,15.0,26.0,"
        assertEquals(listOf(day(today.minusDays(1))), decodeDays(text))
    }

    @Test fun aMonthIsKeptAndTodayIsReplaced() {
        val kept = listOf(day(today.minusDays(31)), day(today.minusDays(30)), day(today), day(today.plusDays(1)))
        assertEquals(
            listOf(day(today.minusDays(30)), day(today, high = 30.0)),
            keepDays(kept, day(today, high = 30.0), today),
        )
    }
}
