package io.github.information89.solstice

import io.github.information89.solstice.weather.*
import io.github.information89.solstice.weather.Condition.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class DayAdviceTest {
    private val home = Samples.forecast(Samples.home)!!
    private val today = LocalDate.parse("2026-09-15")
    private fun at(date: LocalDate, hour: Int) = date.atTime(hour, 0).atZone(home.place.zone).toInstant()

    private fun day(index: Int, high: Double?, low: Double? = 19.0) =
        Day(today.plusDays(index.toLong()), high, low, Sunny, high, low, rainChance = .1)

    /** Highs from today on, after a month of [before]. The lows ask for no jacket. */
    private fun highs(vararg highs: Double?, before: Double? = 22.0, low: Double = 19.0, lowBefore: Double = 19.0) = home.copy(
        days = highs.mapIndexed { i, high -> day(i, high, low) },
        past = (-30..-1).map { day(it, before, lowBefore) },
    )

    private fun Forecast.wet(index: Int, sky: Condition, hours: IntRange, chance: Double? = .4, mm: Double? = .2) = copy(
        days = days.mapIndexed { i, day ->
            if (i != index) day else day.copy(condition = sky, rainChance = chance,
                hours = day.hours + hours.map { Hour(at(day.date, it), 20.0, sky, 20.0, chance, mm) })
        })

    private fun Forecast.main(index: Int) = outlook().cards.find { it.day.date == today.plusDays(index.toLong()) }?.main
    private val mild = arrayOfNulls<Double>(7).also { it.fill(22.0) }

    @Test fun hotAndWarmStartAtTheirLimitsAfterThreeOtherDays() {
        assertNull(highs(22.0, 24.9).main(1))
        assertEquals(DayAdvice.GettingWarmer(25.0), highs(22.0, 25.0).main(1))
        assertEquals(DayAdvice.GettingWarmer(27.9), highs(22.0, 27.9).main(1))
        assertEquals(DayAdvice.Hot(28.0), highs(22.0, 28.0).main(1))
        // A cooler place is hot from 25°.
        assertEquals(DayAdvice.Hot(25.0), highs(22.0, 25.0, before = 19.9).main(1))
        assertEquals(DayAdvice.GettingWarmer(25.0), highs(22.0, 25.0, before = 20.0).main(1))
        // Only the first day, and again after three others.
        val twice = highs(28.0, 22.0, 22.0, 28.0, 22.0)
        assertTrue(twice.main(0) is DayAdvice.Hot)
        assertFalse(twice.main(3) is DayAdvice.Hot)
        assertTrue(highs(28.0, 22.0, 22.0, 22.0, 28.0).main(4) is DayAdvice.Hot)
        assertNull(highs(28.0, before = 28.0).main(0))
    }

    @Test fun dangerousHeatIsOneCardForDaysInARow() {
        assertFalse(highs(38.9, before = 38.0).outlook().cards.any { it.main is DayAdvice.DangerousHeat })
        assertEquals(DayAdvice.DangerousHeat(39.0, null, null), highs(39.0, 38.0, before = 38.0).main(0))
        val run = highs(38.0, 39.0, 41.0, 40.0, 38.0, before = 38.0).outlook()
        assertEquals(listOf(DayAdvice.DangerousHeat(39.0, null, today.plusDays(3))), run.cards.map { it.main })
        assertEquals((1L..3).map(today::plusDays).toSet(), run.seriousDays)
        // A run that started before today still shows.
        assertTrue(highs(40.0, before = 40.0).main(0) is DayAdvice.DangerousHeat)
    }

    @Test fun dangerousHeatLeavesTodayOnceItHasPassed() {
        fun heat(now: Int, tomorrow: Double) = highs(40.0, tomorrow, before = 38.0).let { forecast ->
            val hours = listOf(14 to 40.0, 19 to 33.0, 20 to 31.0).map { (hour, feels) -> Hour(at(today, hour), feels, Sunny, feels) }
            forecast.copy(valid = at(today, now),
                days = forecast.days.mapIndexed { i, day -> if (i == 0) day.copy(hours = hours) else day })
        }
        assertTrue(heat(now = 8, tomorrow = 30.0).main(0) is DayAdvice.DangerousHeat)
        val evening = heat(now = 18, tomorrow = 30.0).outlook()
        assertFalse(evening.cards.any { it.day.date == today })
        assertTrue(evening.seriousDays.isEmpty())
        val again = heat(now = 18, tomorrow = 41.0).outlook()
        assertEquals(listOf(today.plusDays(1)), again.cards.map { it.day.date })
        assertTrue(again.cards.single().main is DayAdvice.DangerousHeat)
        assertEquals(setOf(today.plusDays(1)), again.seriousDays)
    }

    @Test fun colderAndWarmerDays() {
        val monday = today
        assertEquals(DayAdvice.Colder(10.0, monday, coat = true, serious = true), highs(20.0, 10.0, low = 7.9, lowBefore = 7.0).main(1))
        assertEquals(DayAdvice.Colder(9.9, monday, coat = true, serious = false), highs(20.0, 10.1, low = 7.9, lowBefore = 7.0).main(1)
            .let { (it as DayAdvice.Colder).copy(byC = Math.round(it.byC * 10) / 10.0) })
        assertEquals(DayAdvice.Colder(10.0, monday, coat = false, serious = false), highs(20.0, 10.0, low = 8.0, lowBefore = 8.0).main(1))
        assertEquals(DayAdvice.Colder(6.0, monday, coat = false, serious = false), highs(22.0, 16.0, low = 12.0, lowBefore = 12.0).main(1))
        assertNull(highs(22.0, 16.1, low = 12.0, lowBefore = 12.0).main(1))
        // The same clothes, so no card.
        assertNull(highs(38.0, 30.0, before = 38.0).main(1))
        assertEquals(DayAdvice.Warmer(6.0, monday), highs(18.0, 24.0).main(1))
        assertNull(highs(18.1, 24.0).main(1))
    }

    @Test fun aJacketOrCoatOnTheFirstEveningThatNeedsIt() {
        fun evening(feels: Double, lowBefore: Double) = highs(*mild, low = minOf(feels, 19.0), lowBefore = lowBefore).let { forecast ->
            forecast.copy(days = forecast.days.mapIndexed { i, day ->
                if (i == 0) day.copy(hours = listOf(Hour(at(today, 21), feels, Sunny, feels))) else day
            })
        }.main(0)
        assertEquals(DayAdvice.Evening(17.9, at(today, 21), coat = false), evening(17.9, 18.0))
        assertNull(evening(18.0, 19.0))
        assertNull(evening(17.0, 17.9))
        assertEquals(DayAdvice.Evening(8.0, at(today, 21), coat = false), evening(8.0, 18.0))
        assertEquals(DayAdvice.Evening(7.9, at(today, 21), coat = true), evening(7.9, 8.0))
        assertNull(evening(7.9, 7.0))
    }

    @Test fun rainSnowAndStorms() {
        val span = Span(at(today.plusDays(1), 14), at(today.plusDays(1), 19))
        fun rain(sky: Condition, chance: Double? = .4, mm: Double? = .2) = highs(*mild).wet(1, sky, 14..18, chance, mm).main(1)
        assertEquals(DayAdvice.Rain(span, .4, heavy = false), rain(Rain))
        assertEquals(DayAdvice.Rain(span, .4, heavy = false), rain(Rain, mm = 7.5))
        assertEquals(DayAdvice.Rain(span, .4, heavy = true), rain(Rain, mm = 7.6))
        assertEquals(DayAdvice.Snow(span, .4), rain(Snow))
        // A storm needs the chance only.
        assertEquals(DayAdvice.Storm(span, .4), rain(Storm, mm = null))
        for (sky in listOf(Rain, Snow, Storm)) for (chance in listOf(.39, null)) assertNull(rain(sky, chance))
        for (sky in listOf(Rain, Snow)) for (mm in listOf(.1, null)) assertNull(rain(sky, mm = mm))
        // Hours already gone don't count.
        assertNull(highs(*mild).wet(0, Rain, 8..10).main(0))
        assertNotNull(highs(*mild).wet(4, Rain, 14..18).main(4))
        assertNull(highs(*mild).wet(5, Rain, 14..18).main(5))
    }

    @Test fun oneCardADayWithTheBiggerAdviceFirst() {
        val hot = highs(22.0, 30.0, 30.0, 30.0, 30.0, 30.0, 30.0)
        val both = hot.wet(1, Rain, 14..18).outlook().cards.single()
        assertTrue(both.main is DayAdvice.Rain)
        assertEquals(DayAdvice.Hot(30.0), both.also)
        // Heavy rain already asks for an umbrella and boots.
        assertNull(hot.wet(1, Rain, 14..18, mm = 8.0).outlook().cards.single().also)
        val storm = hot.wet(1, Rain, 10..12).wet(1, Storm, 16..18).outlook().cards.single()
        assertTrue(storm.main is DayAdvice.Storm)
        assertTrue(storm.also is DayAdvice.Rain)
    }

    @Test fun daysInARowWithTheSameAdviceShareACard() {
        fun days(forecast: Forecast) = forecast.outlook().cards.map { card -> card.days.map { it.date.dayOfMonth - today.dayOfMonth } }
        val rain = highs(*mild).wet(0, Rain, 14..18).wet(1, Rain, 14..18, mm = 8.0).wet(2, Rain, 14..18)
        val card = rain.outlook().cards.single()
        assertEquals(listOf(false, true, false), card.each.map { it.serious })
        assertEquals(setOf(today.plusDays(1)), rain.outlook().seriousDays)
        assertEquals(today.plusDays(3), rain.outlook().dryAgain)
        // A storm asks for something else, and a dry day ends the row.
        assertEquals(listOf(listOf(0, 1), listOf(2), listOf(4)),
            days(highs(*mild).wet(0, Rain, 14..18).wet(1, Rain, 14..18).wet(2, Storm, 14..18).wet(4, Rain, 14..18)))
        assertEquals(listOf(listOf(1, 2)), days(highs(*mild).wet(1, Storm, 14..18).wet(2, Storm, 14..18)))
        assertEquals(listOf(listOf(1, 2)), days(highs(*mild).wet(1, Snow, 14..18).wet(2, Snow, 14..18)))
        // A day with more to say keeps its own card.
        assertEquals(listOf(listOf(0), listOf(1)),
            days(highs(22.0, 30.0, 30.0, 30.0, 30.0, 30.0, 30.0).wet(0, Rain, 14..18).wet(1, Rain, 14..18)))
        // Every joined day is left out of the summary.
        assertTrue(weekSummary(rain.week()).without(rain.outlook().cards).wet.isEmpty())
    }

    @Test fun theLineSaysHowTheDryHoursAre() {
        fun Forecast.dry(index: Int, sky: Condition?, hours: IntRange, feels: Double) = copy(
            days = days.mapIndexed { i, day ->
                if (i != index) day else day.copy(hours = (day.hours + hours.map { Hour(at(day.date, it), 20.0, sky, feels, 0.0, 0.0) }))
            })
        fun between(sky: Condition?) = highs(*mild).wet(1, Rain, 10..15).wet(3, Storm, 14..18)
            .dry(1, Cloudy, 16..23, 18.0).dry(2, sky, 0..23, 21.0).dry(3, Sunny, 0..13, 19.0).outlook().cards.last().before
        val until = at(today.plusDays(3), 14)
        assertEquals(DryUntil(until, Sunny, 21.0), between(Sunny))
        // Neither an unknown hour nor rain that is unlikely gets a name.
        assertEquals(DryUntil(until), between(null))
        assertEquals(DryUntil(until), between(Rain))
        // Only the nights in between.
        assertNull(highs(*mild).wet(1, Rain, 10..18).wet(2, Storm, 7..9).outlook().cards.last().before!!.sky)
        // After the last wet day, the usual weather. Without one there's nothing to say.
        val dryAgain = highs(*mild).wet(1, Rain, 14..18)
        assertEquals(dryAgain.days[2].condition, dryAgain.outlook().skyAfter)
        assertNull(highs(*mild).outlook().skyAfter)
    }

    @Test fun missingNumbersSayNothing() {
        assertNull(highs(22.0, null, 28.0).main(2))
        // Without a full month, 25 to 27° could be hot or warm.
        val short = highs(22.0, 26.0).let { it.copy(past = it.past.takeLast(29)) }
        assertNull(short.main(1))
        assertTrue(highs(22.0, 28.0).let { it.copy(past = it.past.takeLast(29)) }.main(1) is DayAdvice.Hot)
        assertNull(highs(30.0).copy(past = emptyList()).main(0))
        assertTrue(home.copy(valid = null).outlook().cards.isEmpty())
        // The words say how it feels, so actual temperatures get none.
        assertNull(highs(22.0, 40.0).copy(apparentC = null).main(1))
    }

    @Test fun dryTextOnlyWhenEveryDayBetweenIsKnownToBeDry() {
        val rainy = highs(*mild).wet(0, Rain, 16..17).wet(3, Rain, 14..18)
        val said = rainy.outlook()
        assertEquals(listOf(null, DryUntil(at(today.plusDays(3), 14))), said.cards.map { it.before })
        assertEquals(today.plusDays(4), said.dryAgain)
        for (chance in listOf(.4, null)) {
            fun unsure(index: Int) = rainy.copy(days = rainy.days.mapIndexed { i, day -> if (i == index) day.copy(rainChance = chance) else day }).outlook()
            assertNull(unsure(1).cards.last().before)
            assertNull(unsure(6).dryAgain)
        }
        assertNull(rainy.copy(days = rainy.days.take(6)).outlook().dryAgain)
    }

    @Test fun aLittleRainBetweenCardsIsNamedOnlyWhenTheRestIsDry() {
        // Friday and Saturday bring likely rain, Sunday a small chance, Monday likely rain again.
        val rainy = highs(*mild).wet(0, Rain, 16..17).wet(1, Rain, 14..18).wet(3, Rain, 14..18)
        fun sunday(sky: Condition, chance: Double? = .2) = rainy.copy(days = rainy.days.mapIndexed { i, day ->
            if (i == 2) day.copy(condition = sky, rainChance = chance) else day
        }).outlook().cards.last()
        assertEquals(listOf(today.plusDays(2)), sunday(Rain).mayRain.map { it.date })
        assertNull(sunday(Rain).before)
        for (sky in listOf(Snow, Storm)) assertTrue(sunday(sky).mayRain.isEmpty())
        assertTrue(sunday(Rain, chance = null).mayRain.isEmpty())
        val dry = rainy.outlook().cards.last()
        assertTrue(dry.mayRain.isEmpty())
        assertNotNull(dry.before)
    }

    @Test fun theSummaryLeavesOutWhatACardSays() {
        val forecast = highs(*mild).wet(1, Rain, 14..18).wet(6, Rain, 14..18)
        val summary = weekSummary(forecast.week()).without(forecast.outlook().cards)
        assertEquals(listOf(today.plusDays(6)), summary.wet[Rain]!!.map { it.date })
        assertFalse(summary.restDry)
        val warmer = highs(22.0, 22.0, 30.0, 30.0, 30.0, 30.0, 30.0)
        assertNotNull(weekSummary(warmer.week()).change)
        assertNull(weekSummary(warmer.week()).without(warmer.outlook().cards).change)
    }

    @Test fun theSamplesShowARainyAHotAndAQuietWeek() {
        fun cards(id: String) = Samples.forecast(Samples.places.single { it.id == id })!!.outlook().cards
        assertTrue(cards("mx-tij").isEmpty())
        assertTrue(cards("mx-cdmx").any { it.main is DayAdvice.Rain } && cards("mx-cdmx").any { it.main is DayAdvice.Storm })
        assertTrue(cards("us-prx").any { it.main is DayAdvice.DangerousHeat })
    }
}
