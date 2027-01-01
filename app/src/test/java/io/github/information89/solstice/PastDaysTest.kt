package io.github.information89.solstice

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.information89.solstice.weather.*
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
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

    @Test fun aSaveDropsOldDaysOfEveryPlace() = runBlocking {
        val data = Memory()
        val past = PastDays(data)
        val tokyoDay = today.plusDays(1)
        past.days("tokyo", tokyoDay, day(tokyoDay), fetched = noon(tokyoDay))
        data.updateData {
            it.toMutablePreferences().apply {
                this[intPreferencesKey("wrong-type")] = 1
                this[stringPreferencesKey("damaged")] = "nonsense"
                this[stringPreferencesKey("fetched_at:damaged")] = "nonsense"
            }
        }
        // Another place a date ahead keeps its day.
        past.days("tijuana", today, day(today), fetched = noon(today))
        assertEquals(
            setOf("tokyo", "fetched_at:tokyo", "tijuana", "fetched_at:tijuana"),
            data.data.value.asMap().keys.map { it.name }.toSet(),
        )
        val later = today.plusDays(32)
        past.days("tijuana", later, day(later), fetched = noon(later))
        assertEquals(setOf("tijuana", "fetched_at:tijuana"), data.data.value.asMap().keys.map { it.name }.toSet())
    }

    private fun noon(date: LocalDate) = date.atTime(12, 0).toInstant(ZoneOffset.UTC)
}
