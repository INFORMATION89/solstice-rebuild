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
        fun hours(vararg temps: Double?) = temps.map { Hour(Instant.EPOCH, it, null) }
        assertEquals(Trend(Change.Drop, 18.0), hourlyTrend(24.0, hours(25.0, 18.0)))
        assertEquals(Trend(Change.Rise, 19.0), hourlyTrend(12.0, hours(11.0, 19.0)))
        assertEquals(Trend(Change.Steady, 17.0), hourlyTrend(17.0, hours(18.9, 15.1)))
        assertEquals(Trend(Change.Rise, 19.0), hourlyTrend(null, hours(null, 17.0, 19.0)))
        assertNull(hourlyTrend(17.0, hours(null, null)))
    }

    @Test fun unitsAreExplicit() {
        assertEquals("32", Formatting(Locale.US, false, true).degrees(0.0))
        assertEquals("-3", format.degrees(-3.0))
    }
}
