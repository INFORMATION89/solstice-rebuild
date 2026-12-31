package io.github.information89.solstice.weather

import java.time.Instant
import kotlin.math.PI
import kotlin.math.sin

/**
 * How far the moon is through its month: 0 new, .25 first quarter, .5 full.
 * Meeus, Astronomical Algorithms, phase angle (48.4) with the mean elements of chapter 47.
 */
fun moonPhase(at: Instant): Double {
    val julianDay = at.epochSecond / 86_400.0 + 2_440_587.5
    val t = (julianDay - 2_451_545.0) / 36_525
    fun radians(degrees: Double) = degrees % 360 * PI / 180
    // Mean elongation, the sun's mean anomaly and the moon's mean anomaly.
    val elongation = 297.8501921 + 445267.1114034 * t - .0018819 * t * t + t * t * t / 545_868 - t * t * t * t / 113_065_000
    val d = radians(elongation)
    val m = radians(357.5291092 + 35999.0502909 * t - .0001536 * t * t + t * t * t / 24_490_000)
    val moon = radians(134.9633964 + 477198.8675055 * t + .0087414 * t * t + t * t * t / 69_699 - t * t * t * t / 14_712_000)
    val phaseAngle = 180 - elongation % 360 - 6.289 * sin(moon) + 2.100 * sin(m) - 1.274 * sin(2 * d - moon) -
        .658 * sin(2 * d) - .214 * sin(2 * moon) - .110 * sin(d)
    return ((180 - phaseAngle) / 360).mod(1.0)
}
