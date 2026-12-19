package io.github.information89.solstice.weather

import java.time.Instant
import java.time.ZoneId

/** Signed difference between the destination and device clocks at the same instant. */
fun visitOffsetMinutes(at: Instant, destination: ZoneId, device: ZoneId): Int {
    val destinationSeconds = destination.rules.getOffset(at).totalSeconds
    val deviceSeconds = device.rules.getOffset(at).totalSeconds
    return (destinationSeconds - deviceSeconds) / 60
}
