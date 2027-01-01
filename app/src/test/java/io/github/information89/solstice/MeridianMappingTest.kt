package io.github.information89.solstice

import io.github.information89.solstice.ui.minutesOld
import io.github.information89.solstice.weather.*
import io.meridian.WeatherCondition
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs
import kotlin.time.toKotlinInstant
import kotlinx.datetime.toKotlinLocalDate
import org.junit.Assert.*
import org.junit.Test
import io.meridian.Current as MeridianCurrent
import io.meridian.Day as MeridianDay
import io.meridian.Forecast as MeridianForecast
import io.meridian.Hour as MeridianHour

class MeridianMappingTest {
    private val place = PlaceCatalog.home // Tijuana, UTC-7 in September.
    private val date = LocalDate.parse("2026-09-15")
    private val noon = Instant.parse("2026-09-15T19:00:00Z")

    private fun start(day: LocalDate, zone: ZoneId) = day.atStartOfDay(zone).toInstant()

    private fun hour(
        at: Instant, temperature: Double? = 20.0, apparent: Double? = temperature, rain: Double? = 0.0,
        chance: Double? = 0.0, condition: WeatherCondition? = WeatherCondition.CLEAR, isDay: Boolean? = true,
        uv: Double? = 3.0,
    ) = MeridianHour(at.toKotlinInstant(), temperature, apparent, chance, rain, null, null, null, null, uv, condition, isDay)

    private fun hours(from: LocalDate, days: Long, zone: ZoneId = place.zone, each: (Instant) -> MeridianHour = { hour(it) }) =
        generateSequence(start(from, zone)) { it.plusSeconds(3600) }
            .takeWhile { it < start(from.plusDays(days), zone) }.map(each).toList()

    private fun day(on: LocalDate, high: Double? = 25.0, sunrise: String? = "13:32", sunset: Long? = 1) = MeridianDay(
        on.toKotlinLocalDate(), high, 15.0, 0.0, 30.0, null, null, null, WeatherCondition.CLEAR,
        sunrise?.let { Instant.parse("${on}T$it:00Z").toKotlinInstant() },
        sunset?.let { Instant.parse("${on.plusDays(it)}T01:54:00Z").toKotlinInstant() },
    )

    private fun current(at: Instant, temperature: Double = 30.0, apparent: Double? = 31.0) = MeridianCurrent(
        at.toKotlinInstant(), temperature, apparent, null, null, null, null, null, null, WeatherCondition.OVERCAST, true,
    )

    private fun data(
        current: MeridianCurrent? = null, hourly: List<MeridianHour> = hours(date.minusDays(1), 4),
        daily: List<MeridianDay> = (-1L..2L).map { day(date.plusDays(it)) },
    ) = MeridianForecast(place.zone.id, current, hourly, daily)

    private fun map(data: MeridianForecast, now: Instant = noon, fetched: Instant = now, at: Place = place) =
        toSolstice(at, data, fetched, now)

    @Test fun dataFromTheFutureIsOldAndHasNoAge() {
        val ahead = noon.plusSeconds(3 * 3600)
        assertEquals(Freshness.Stale, map(data(current(noon)), fetched = ahead)!!.freshness)
        assertEquals(Freshness.Live, map(data(current(noon)), fetched = noon.plusSeconds(60))!!.freshness)
        assertNull(minutesOld(PlaceWeather(fetchedAt = ahead, readAt = noon)))
        assertEquals(0L, minutesOld(PlaceWeather(fetchedAt = noon.plusSeconds(60), readAt = noon)))
    }

    @Test fun aRecentCurrentIsUsedAndAnOldOneGivesWayToTheHour() {
        val data = data(current(noon.minusSeconds(3600)))
        assertEquals(30.0, map(data)!!.currentC!!, 0.0)
        assertEquals(Condition.Cloudy, map(data)!!.condition)
        val later = map(data, now = noon.plusSeconds(1), fetched = noon)!!
        assertEquals(20.0, later.currentC!!, 0.0)
        assertEquals(Condition.Sunny, later.condition)
        assertNull(map(data(hourly = emptyList())))
    }

    @Test fun missingValuesStayMissing() {
        val gap = data(hourly = hours(date, 1) { hour(it, temperature = null, rain = null, chance = null, condition = null, uv = null) })
        val forecast = map(gap)!!
        assertNull(forecast.currentC)
        assertNull(forecast.condition)
        assertNull(forecast.uv)
        assertNull(forecast.hours.first().rainMm)
        assertNull(forecast.hours.first().rainChance)
        // Nothing after the last hour, so its rain is unknown.
        assertNull(map(data())!!.hours.last().rainMm)
    }

    @Test fun rainAndItsConditionMoveToTheHourItFallsIn() {
        val wet = noon.plusSeconds(2 * 3600)
        val forecast = map(data(hourly = hours(date, 1) {
            if (it == wet) hour(it, rain = 2.0, chance = 80.0, condition = WeatherCondition.RAIN_LIGHT) else hour(it)
        }))!!
        fun at(time: Instant) = forecast.hours.single { it.time == time }
        val falling = at(wet.minusSeconds(3600))
        assertEquals(2.0, falling.rainMm!!, 0.0)
        assertEquals(.8, falling.rainChance!!, 1e-9)
        assertEquals(Condition.Rain, falling.condition)
        // The rain is over by the time Meridian stamped it.
        assertEquals(0.0, at(wet).rainMm!!, 0.0)
        assertEquals(Condition.Sunny, at(wet).condition)
    }

    @Test fun clearNightsAreNight() {
        val forecast = map(data(hourly = hours(date, 1) { hour(it, isDay = false) }))!!
        assertEquals(Condition.ClearNight, forecast.hours.first().condition)
        assertEquals(Condition.Sunny, forecast.days.first().condition)
    }

    @Test fun todayIsThePlacesDate() {
        val tokyo = PlaceCatalog.tokyo
        // Still the 15th in UTC, already the 16th in Tokyo.
        val now = Instant.parse("2026-09-15T20:00:00Z")
        val forecast = map(data(hourly = hours(date, 3, tokyo.zone)), now, at = tokyo)!!
        assertEquals(date.plusDays(1), forecast.days.first().date)
        assertEquals(date.plusDays(1), forecast.hours.first().time.atZone(tokyo.zone).toLocalDate())
    }

    @Test fun feelsLikeNeedsEveryHourOfTheDay() {
        val long = LocalDate.parse("2026-11-01") // Clocks go back: 25 hours.
        val daily = listOf(day(long))
        val now = start(long, place.zone).plusSeconds(3600)
        val all = hours(long, 1)
        assertEquals(25, all.size)
        assertEquals(20.0, map(data(hourly = all, daily = daily), now)!!.apparentHighC!!, 0.0)
        val short = map(data(hourly = all.dropLast(1), daily = daily), now)!!
        assertNull(short.apparentHighC)
        assertEquals(25.0, short.highC!!, 0.0)
    }

    @Test fun trailingDaysWithoutFeelsLikeAreDropped() {
        val daily = (0L..3L).map { day(date.plusDays(it)) }
        val forecast = map(data(hourly = hours(date, 2), daily = daily))!!
        assertEquals(listOf(date, date.plusDays(1)), forecast.days.map { it.date })
        // Without a current feels-like, none are needed.
        val bare = map(data(hourly = hours(date, 2) { hour(it, apparent = null) }, daily = daily))!!
        assertEquals(4, bare.days.size)
    }

    @Test fun rainAtMidnightBelongsToTheDayBefore() {
        val midnight = start(date.plusDays(1), place.zone)
        val daily = listOf(day(date), day(date.plusDays(1)).copy(
            condition = WeatherCondition.DRIZZLE_LIGHT, precipitationProbabilityPercent = 84.0))
        val forecast = map(data(daily = daily, hourly = hours(date, 3) {
            if (it == midnight) hour(it, rain = .3, chance = 84.0, condition = WeatherCondition.DRIZZLE_LIGHT) else hour(it)
        }))!!
        assertEquals(Condition.Rain, forecast.days[0].condition)
        assertEquals(.84, forecast.days[0].rainChance!!, 1e-9)
        assertEquals(Condition.Sunny, forecast.days[1].condition)
        assertEquals(0.0, forecast.days[1].rainChance!!, 0.0)
    }

    @Test fun oneFoggyHourLeavesASunnyDay() {
        val foggy = start(date, place.zone).plusSeconds(8 * 3600)
        val daily = listOf(day(date).copy(condition = WeatherCondition.FOG))
        val forecast = map(data(daily = daily, hourly = hours(date, 2) {
            if (it == foggy) hour(it, condition = WeatherCondition.FOG) else hour(it)
        }))!!
        assertEquals(Condition.Sunny, forecast.days.single().condition)
    }

    @Test fun realRainMakesAWetDayHoweverUnlikely() {
        val wet = noon.plusSeconds(2 * 3600)
        val forecast = map(data(daily = listOf(day(date)), hourly = hours(date, 2) {
            if (it == wet) hour(it, rain = 12.0, chance = 37.0, condition = WeatherCondition.RAIN_HEAVY) else hour(it)
        }))!!
        assertEquals(Condition.Rain, forecast.days.single().condition)
        assertEquals(.37, forecast.days.single().rainChance!!, 1e-9)
    }

    @Test fun aDayWithAMissingHourKeepsTheProvidersValues() {
        val daily = listOf(day(date).copy(condition = WeatherCondition.FOG, precipitationProbabilityPercent = 84.0))
        val all = hours(date, 2)
        // A complete day follows, or the one with the gap would be dropped for having no feels-like high.
        val both = daily + day(date.plusDays(1))
        val gap = map(data(daily = both, hourly = all.filterIndexed { index, _ -> index != 5 }))!!.days.first()
        assertEquals(Condition.Fog, gap.condition)
        assertEquals(.84, gap.rainChance!!, 1e-9)
        // The forecast's last day has no chance for its final hour and still counts.
        val last = map(data(daily = daily, hourly = hours(date, 1)))!!.days.single()
        assertEquals(Condition.Sunny, last.condition)
        assertEquals(0.0, last.rainChance!!, 0.0)
    }

    @Test fun dataFetchedOverAnHourAgoIsStale() {
        assertEquals(Freshness.Live, map(data(), fetched = noon.minusSeconds(3600))!!.freshness)
        assertEquals(Freshness.Stale, map(data(), fetched = noon.minusSeconds(3601))!!.freshness)
    }

    @Test fun theSunsPathCoversNow() {
        val day = map(data())!!.sun!!
        assertTrue(day.day)
        assertEquals(Instant.parse("2026-09-15T13:32:00Z"), day.start)
        val evening = map(data(), Instant.parse("2026-09-16T03:00:00Z"))!!.sun!!
        assertFalse(evening.day)
        assertEquals(Instant.parse("2026-09-16T01:54:00Z"), evening.start)
        assertEquals(Instant.parse("2026-09-16T13:32:00Z"), evening.end)
        val dawn = map(data(), Instant.parse("2026-09-15T10:00:00Z"))!!.sun!!
        assertFalse(dawn.day)
        assertEquals(Instant.parse("2026-09-15T13:32:00Z"), dawn.end)
        // Yesterday's sunset, about a day before today's and a minute or so later.
        assertTrue(Duration.between(Instant.parse("2026-09-15T01:55:00Z"), dawn.start).abs() < Duration.ofMinutes(5))
        assertNull(map(data(daily = listOf(day(date, sunset = null))))!!.sun)
    }

    @Test fun moonPhaseMatchesKnownMoons() {
        for ((at, phase) in listOf("2024-04-08T18:21:00Z" to 0.0, "2024-01-25T17:54:00Z" to .5, "2000-01-06T18:14:00Z" to 0.0)) {
            val off = abs(moonPhase(Instant.parse(at)) - phase)
            assertTrue(at, minOf(off, 1 - off) < .01)
        }
    }
}
