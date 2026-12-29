package io.github.information89.solstice.weather

import java.time.Instant
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** The sun's geometric elevation in degrees, and whether it is on its way up. */
data class SunPosition(val elevation: Double, val rising: Boolean)

/** The low-precision solar formula of the Astronomical Almanac, also used by NOAA. */
fun sunPosition(at: Instant, latitude: Double, longitude: Double): SunPosition {
    val days = at.toEpochMilli() / 86_400_000.0 + 2440587.5 - 2451545.0
    val meanLongitude = 280.460 + 0.9856474 * days
    val anomaly = Math.toRadians(357.528 + 0.9856003 * days)
    val ecliptic = Math.toRadians(meanLongitude + 1.915 * sin(anomaly) + 0.020 * sin(2 * anomaly))
    val obliquity = Math.toRadians(23.439 - 0.0000004 * days)
    val rightAscension = atan2(cos(obliquity) * sin(ecliptic), cos(ecliptic))
    val declination = asin(sin(obliquity) * sin(ecliptic))
    val siderealDegrees = (18.697374558 + 24.06570982441908 * days) * 15
    val hourAngle = Math.toRadians(siderealDegrees + longitude) - rightAscension
    val phi = Math.toRadians(latitude)
    val elevation = asin(sin(phi) * sin(declination) + cos(phi) * cos(declination) * cos(hourAngle))
    // Morning while the hour angle is negative.
    return SunPosition(Math.toDegrees(elevation), rising = sin(hourAngle) < 0)
}
