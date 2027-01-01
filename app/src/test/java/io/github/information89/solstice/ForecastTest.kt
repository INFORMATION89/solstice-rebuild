package io.github.information89.solstice

import io.github.information89.solstice.ui.Change
import io.github.information89.solstice.ui.Formatting
import io.github.information89.solstice.ui.SkyName
import io.github.information89.solstice.ui.Trend
import io.github.information89.solstice.ui.chooseSky
import io.github.information89.solstice.ui.hourlyTrend
import io.github.information89.solstice.weather.*
import java.time.Instant
import java.util.Locale
import org.junit.Assert.*
import org.junit.Test

class ForecastTest {
    private val data = Samples.places.mapNotNull(Samples::forecast)
    private val format = Formatting(Locale.US, true, false)

    @Test fun snapshotsAreCoherent() {
        assertEquals(Samples.places.size, Samples.places.distinctBy { it.id }.size)
        assertEquals(
            setOf(SkyName.ClearDay, SkyName.CloudyDay, SkyName.Sunrise, SkyName.Sunset,
                SkyName.Twilight, SkyName.ClearNight),
            data.mapTo(mutableSetOf()) {
                val at = it.valid!!
                val sun = sunPosition(at, it.place.latitude!!, it.place.longitude!!)
                val choice = chooseSky(sun.elevation, sun.rising, it.condition)!!
                if (choice.mix < .5f) choice.from else choice.to
            },
        )
        data.forEach {
            assertEquals(Freshness.Sample, it.freshness)
            assertEquals(6, it.upcoming().size)
            assertTrue(it.upcoming().all { h -> h.time > it.valid })
        }
    }

    @Test fun missingIsNotZero() {
        assertTrue(data.any { it.apparentC == null })
        assertTrue(Samples.places.any { Samples.forecast(it) == null })
        assertTrue(data.first().copy(valid = null).upcoming().isEmpty())
    }

    @Test fun timesRespectLocalDayAndFractionalOffset() {
        val tokyo = data.single { it.place.name == "Tokyo" }
        assertEquals("00:00", format.time(tokyo.upcoming().first().time, tokyo.place.zone))
        val nepal = data.single { it.place.name == "Kathmandu" }
        assertEquals("05:45", format.time(Instant.parse("2026-01-01T00:00:00Z"), nepal.place.zone))
    }

    @Test fun offsetsPreserveSignAndMinutePrecision() {
        assertNull(format.signedOffset(0))
        assertEquals("+8", format.signedOffset(480))
        assertEquals("+5:45", format.signedOffset(345))
        assertEquals("−0:30", format.signedOffset(-30))
        assertEquals("−3:05", format.signedOffset(-185))
    }

    @Test fun hourlyTitleTakesTheLargerChangeFromNow() {
        fun hours(vararg temps: Double?) = temps.toList()
        assertEquals(Trend(Change.Drop, 18.0), hourlyTrend(24.0, hours(25.0, 18.0)))
        assertEquals(Trend(Change.Rise, 19.0), hourlyTrend(12.0, hours(11.0, 19.0)))
        assertEquals(Trend(Change.Steady, 17.0), hourlyTrend(17.0, hours(18.9, 15.1)))
        assertEquals(Trend(Change.Rise, 19.0), hourlyTrend(null, hours(null, 17.0, 19.0)))
        assertNull(hourlyTrend(17.0, hours(null, null)))
    }

    private fun at(name: String) = data.single { it.place.name == name }

    @Test fun everyTemperatureIsTheSameKind() {
        val home = at("Tijuana").readings()
        assertTrue(home.apparent)
        assertEquals(listOf(26.0, 27.0, 15.0), listOf(home.nowC, home.highC, home.lowC))
        assertEquals(listOf(26.0, 25.0, 24.0, 22.0, 19.0, 16.0), home.hours.map { it.celsius })

        val actual = at("São Paulo").readings()
        assertFalse(actual.apparent)
        assertEquals(listOf(19.0, 24.0, 15.0), listOf(actual.nowC, actual.highC, actual.lowC))
        assertEquals(20.0, actual.hours.first().celsius)

        // One hour without feels-like: never some hours of each.
        val gap = at("Tijuana").let { it.copy(hours = it.hours.dropLast(1) + it.hours.last().copy(apparentC = null)) }
        assertTrue(gap.readings().hours.isEmpty())
    }

    @Test fun adviceNamesWhatToTakeFirst() {
        val home = at("Tijuana")
        val last = home.hours.last()
        assertEquals(Advice.Jacket(16.0, last.time), home.advice())
        fun evening(feels: Double?) = home.copy(hours = listOf(last.copy(apparentC = feels))).advice()
        assertNull(evening(18.0))
        assertEquals(Advice.Jacket(8.0, last.time), evening(8.0))
        assertNull(evening(7.9))
        assertNull(evening(null))
        // Cool, but in the morning.
        assertNull(home.copy(hours = listOf(last.copy(time = home.valid!!.plusSeconds(20 * 3600)))).advice())

        // Rain and a cool evening together.
        val mexico = at("Ciudad de México")
        assertEquals(Advice.Umbrella(mexico.hours.first().time), mexico.advice())
        assertEquals(Advice.Umbrella(null), mexico.copy(condition = Condition.Rain).advice())
        fun rain(chance: Double?, mm: Double?) = home.copy(hours = listOf(
            home.hours.first().copy(condition = Condition.Rain, rainChance = chance, rainMm = mm))).advice()
        assertEquals(Advice.Umbrella(home.hours.first().time), rain(.4, .2))
        assertNull(rain(.39, .2))
        assertNull(rain(.4, .19))
        assertNull(rain(null, 1.0))
        assertNull(Samples.forecast(Samples.places.single { it.id == "fr-par" })!!.advice())
    }

    @Test fun unlikelyRainShowsAsACloud() {
        fun shown(condition: Condition, chance: Double?, mm: Double? = .2) =
            Hour(Instant.EPOCH, 20.0, condition, 20.0, chance, mm).likelyCondition
        assertEquals(Condition.Cloudy, shown(Condition.Rain, .39))
        assertEquals(Condition.Rain, shown(Condition.Rain, .4))
        assertEquals(Condition.Rain, shown(Condition.Rain, null))
        assertEquals(Condition.Storm, shown(Condition.Storm, .1))
    }

    @Test fun spokenHourFollowsTheClock() {
        val one = Instant.parse("2026-01-01T13:00:00Z")
        val utc = java.time.ZoneOffset.UTC
        assertEquals(1, Formatting(Locale.US, false, false).spokenHour(one, utc))
        assertEquals(13, format.spokenHour(one, utc))
        assertEquals(12, Formatting(Locale.US, false, false).spokenHour(one.minusSeconds(3600), utc))
    }

    @Test fun unitsAreExplicit() {
        assertEquals("32", Formatting(Locale.US, false, true).degrees(0.0))
        assertEquals("-3", format.degrees(-3.0))
    }
}
