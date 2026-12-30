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
            stretches(days(Sunny, Rain, Rain, Rain, Sunny)))
        // A day without weather breaks a stretch.
        assertEquals(listOf(Stretch(0, 0, Snow), Stretch(2, 2, Snow)), stretches(days(Snow, null, Snow)))
    }

    @Test fun dryOnlyWhenEverySingleDayIsKnownToBe() {
        val dry = arrayOf<Condition?>(Sunny, Sunny, Cloudy, Fog, PartlyCloudy, Sunny, Sunny)
        assertTrue(staysDry(days(*dry)))
        // The eighth day is not this week.
        assertTrue(staysDry(days(*dry, Rain)))
        assertFalse(staysDry(days(*dry.copyOf(6))))
        assertFalse(staysDry(days(*dry, chance = .4)))
        assertFalse(staysDry(days(*dry, chance = null)))
        for (sky in listOf(Rain, Storm, Snow, null)) assertFalse(staysDry(days(*dry.copyOf().also { it[6] = sky })))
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
