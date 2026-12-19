package io.github.information89.solstice

import io.github.information89.solstice.weather.visitOffsetMinutes
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class VisitTimeTest {
    private fun offset(at: String, destination: String, device: String): Int =
        visitOffsetMinutes(Instant.parse(at), ZoneId.of(destination), ZoneId.of(device))

    @Test fun daylightSavingUsesTheSameInstantForBothZones() {
        assertEquals(480, offset("2026-01-15T12:00:00Z", "Europe/London", "America/Los_Angeles"))
        assertEquals(480, offset("2026-07-15T12:00:00Z", "Europe/London", "America/Los_Angeles"))
        assertEquals(420, offset("2026-03-15T12:00:00Z", "Europe/London", "America/Los_Angeles"))
    }

    @Test fun fractionalOffsetsAndDirectionArePreserved() {
        assertEquals(345, offset("2026-01-15T12:00:00Z", "Asia/Kathmandu", "UTC"))
        assertEquals(-345, offset("2026-01-15T12:00:00Z", "UTC", "Asia/Kathmandu"))
        assertEquals(0, offset("2026-01-15T12:00:00Z", "Europe/London", "UTC"))
    }
}
