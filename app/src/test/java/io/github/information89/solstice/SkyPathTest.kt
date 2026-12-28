package io.github.information89.solstice

import io.github.information89.solstice.ui.MoonName
import io.github.information89.solstice.ui.PathNote
import io.github.information89.solstice.ui.UvLevel
import io.github.information89.solstice.ui.pathHeight
import io.github.information89.solstice.ui.pathNote
import io.github.information89.solstice.weather.SunPath
import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SkyPathTest {
    private val day = SunPath(Instant.EPOCH, Instant.ofEpochSecond(36_000), day = true)
    private val night = day.copy(day = false)

    private fun note(path: SunPath, minutesLeft: Long, uv: Double? = null, moon: Double? = null) =
        pathNote(path, path.end - Duration.ofMinutes(minutesLeft), uv, moon)

    @Test fun flatAtTheEndsAndHighestInTheMiddle() {
        for (x in listOf(0f, .12f, .88f, 1f)) assertEquals(0f, pathHeight(x), 0f)
        assertEquals(1f, pathHeight(.5f), .001f)
        assertEquals(.5f, pathHeight(.31f), .001f)
    }

    @Test fun markerProgressAtStartMiddleAndEnd() {
        assertEquals(0f, day.progress(day.start), 0f)
        assertEquals(.5f, day.progress(Instant.ofEpochSecond(18_000)), 0f)
        assertEquals(1f, day.progress(day.end), 0f)
    }

    @Test fun theLastHourCountsDown() {
        assertEquals(PathNote.Uv(3, UvLevel.Moderate), note(day, 61, uv = 3.0))
        assertEquals(PathNote.Ending(60, sunset = true), note(day, 60, uv = 3.0))
        assertEquals(PathNote.Ending(12, sunset = false), note(night, 12))
        assertEquals(PathNote.Ending(1, sunset = true), note(day, 0))
        assertEquals(PathNote.Ending(12, sunset = true),
            pathNote(day, day.end - Duration.ofSeconds(661), null, null))
    }

    @Test fun uvLevelsFollowTheRoundedIndex() {
        fun level(uv: Double) = (note(day, 120, uv = uv) as PathNote.Uv).level
        assertEquals(UvLevel.Low, level(2.4))
        assertEquals(UvLevel.Moderate, level(2.5))
        assertEquals(UvLevel.Moderate, level(5.4))
        assertEquals(UvLevel.High, level(5.5))
        assertEquals(UvLevel.High, level(7.4))
        assertEquals(UvLevel.VeryHigh, level(7.5))
    }

    @Test fun missingDataSaysNothing() {
        assertNull(note(day, 120, moon = .5))
        assertNull(note(night, 120, uv = 3.0))
    }

    @Test fun mainMoonPhasesLastHalfADayEitherSide() {
        fun name(phase: Double) = (note(night, 120, moon = phase) as PathNote.Moon).name
        val inside = .49 / 29.53
        val outside = .51 / 29.53
        listOf(MoonName.New, MoonName.FirstQuarter, MoonName.Full, MoonName.LastQuarter)
            .forEachIndexed { quarter, main ->
                val phase = quarter / 4.0
                assertEquals(main, name((phase - inside).mod(1.0)))
                assertEquals(main, name(phase + inside))
                assertEquals(MoonName.entries[quarter * 2 + 1], name(phase + outside))
                assertEquals(MoonName.entries[(quarter * 2 + 7) % 8], name((phase - outside).mod(1.0)))
            }
    }
}
