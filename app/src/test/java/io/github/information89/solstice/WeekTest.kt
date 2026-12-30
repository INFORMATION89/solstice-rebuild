package io.github.information89.solstice

import io.github.information89.solstice.ui.pillSpan
import io.github.information89.solstice.weather.*
import io.github.information89.solstice.weather.Condition.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class WeekTest {
    private val home = Samples.forecast(Samples.home)!!

    private fun days(vararg skies: Condition?, chance: Double? = .1) = skies.mapIndexed { index, sky ->
        Day(LocalDate.parse("2026-09-15").plusDays(index.toLong()), 20.0, 10.0, sky, 18.0, 8.0, rainChance = chance)
    }

    @Test fun theWeekHasTheBigNumbersKindOfTemperature() {
        Samples.places.mapNotNull(Samples::forecast).forEach {
            val today = it.week().first()
            val readings = it.readings()
            assertEquals(it.place.name, readings.highC, today.highC)
            assertEquals(it.place.name, readings.lowC, today.lowC)
        }
        val mixed = home.copy(days = home.days.mapIndexed { i, day -> if (i == 3) day.copy(apparentHighC = null) else day })
        assertTrue(mixed.week().isEmpty())
    }

    @Test fun daysAlreadyGoneAreLeftOut() {
        val yesterday = home.days.first().let { it.copy(date = it.date.minusDays(1)) }
        assertEquals(home.week(), home.copy(days = listOf(yesterday) + home.days).week())
    }

    @Test fun oneIconForEachStretch() {
        assertEquals(listOf(Stretch(0, 0, Sunny), Stretch(1, 3, Rain), Stretch(4, 4, Sunny)),
            stretches(listOf(Sunny, Rain, Rain, Rain, Sunny)))
        // A day without weather breaks a stretch.
        assertEquals(listOf(Stretch(0, 0, Snow), Stretch(2, 2, Snow)), stretches(listOf(Snow, null, Snow)))
    }

    private fun summary(days: List<Day>) = weekSummary(days.map { DayReading(it, it.highC, it.lowC) })
    private val dryWeek = arrayOf<Condition?>(Sunny, Sunny, Cloudy, Fog, PartlyCloudy, Sunny, Sunny)

    @Test fun dryOnlyWhenEverySingleDayIsKnownToBe() {
        assertTrue(summary(days(*dryWeek)).dry)
        // The eighth day is not this week.
        assertTrue(summary(days(*dryWeek, Rain)).dry)
        assertFalse(summary(days(*dryWeek.copyOf(6))).dry)
        assertFalse(summary(days(*dryWeek, chance = .4)).dry)
        assertFalse(summary(days(*dryWeek, chance = null)).dry)
        for (sky in listOf(Rain, Storm, Snow, null)) assertFalse(summary(days(*dryWeek.copyOf().also { it[6] = sky })).dry)
    }

    @Test fun wetDaysAreNamedAndTheRestIsDryOnlyWhenKnown() {
        val week = days(*dryWeek).toMutableList()
        week[2] = week[2].copy(condition = Rain, rainChance = .8)
        week[4] = week[4].copy(condition = Storm, rainChance = .5)
        val said = summary(week)
        assertEquals(mapOf(Rain to listOf(week[2]), Storm to listOf(week[4])), said.wet)
        assertTrue(said.restDry)
        // Rain in the icon with little or no known chance is neither likely nor dry.
        for (chance in listOf(.2, null)) {
            week[5] = week[5].copy(condition = Rain, rainChance = chance)
            assertEquals(said.wet, summary(week).wet)
            assertFalse(summary(week).restDry)
        }
    }

    @Test fun theHighsChangeInTheOrderOfTheDays() {
        fun highs(vararg highs: Double?) = summary(days(*dryWeek).take(highs.size).mapIndexed { i, day -> day.copy(highC = highs[i]) })
        val drop = highs(27.0, 26.0, 24.0, 20.0).change!!
        assertEquals(27.0 to 20.0, drop.from.highC to drop.to.highC)
        val climb = highs(19.0, 18.0, 23.0).change!!
        assertEquals(18.0 to 23.0, climb.from.highC to climb.to.highC)
        assertNull(highs(20.0, 22.0, 21.0).change)
        assertEquals(21.0, highs(20.0, 22.0, 21.0).steadyC!!, .001)
        for (unknown in listOf(highs(20.0, 27.0), highs(20.0, null, 27.0, 28.0))) {
            assertNull(unknown.change)
            assertNull(unknown.steadyC)
        }
    }

    @Test fun pillsShareOneScale() {
        assertEquals(0f to 1f, pillSpan(20.0, -10.0, -10.0, 20.0, .1f))
        assertEquals(.5f to 1f, pillSpan(20.0, 5.0, -10.0, 20.0, .1f))
        // One steady temperature still shows, inside the scale.
        assertEquals(.9f, pillSpan(20.0, 20.0, -10.0, 20.0, .1f).first, .001f)
        assertEquals(0f, pillSpan(-10.0, -10.0, -10.0, 20.0, .1f).first, .001f)
        assertEquals(.45f, pillSpan(5.0, 5.0, 5.0, 5.0, .1f).first, .001f)
    }
}
