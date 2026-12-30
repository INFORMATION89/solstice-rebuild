package io.github.information89.solstice.weather

data class HourReading(val hour: Hour, val celsius: Double?)

/**
 * The big number with the hours, high and low of the same kind (docs/FORECAST_SCREEN.md).
 * A kind that is only partly there is left out, never mixed with the other one.
 */
data class Readings(
    /** True for feels-like, false for the actual temperature. */
    val apparent: Boolean,
    val nowC: Double?,
    val highC: Double?,
    val lowC: Double?,
    val hours: List<HourReading>,
)

fun Forecast.readings(): Readings {
    val hours = upcoming()
    if (apparentC == null) {
        return Readings(false, currentC, highC, lowC, hours.map { HourReading(it, it.temperatureC) })
    }
    // The design wants actual temperatures here, with words that say so. Marco hasn't
    // approved those words, so the hours stay hidden until then.
    val complete = hours.none { it.apparentC == null && it.temperatureC != null }
    return Readings(true, apparentC, apparentHighC, apparentLowC,
        if (complete) hours.map { HourReading(it, it.apparentC) } else emptyList())
}
