package io.github.information89.solstice.weather

import java.time.Instant

/** What to take. More kinds come later (docs/RECOMMENDATIONS.md). */
sealed interface Advice {
    /** [from] is null when it is already raining. */
    data class Umbrella(val from: Instant?) : Advice
    /** [celsius] is how it feels at its coldest this evening, at [by]. */
    data class Jacket(val celsius: Double, val by: Instant) : Advice
}

// The rain rule for hourly data (docs/FORECAST.md).
internal const val rainChanceMin = .4
private const val rainMmMin = .2
// Feels-like limits (docs/RECOMMENDATIONS.md). A coat's advice has no approved words yet.
private const val jacketBelowC = 18.0
private const val coatBelowC = 8.0
// The summary's evening switch (docs/FORECAST.md).
private const val eveningStartHour = 18

private val Condition?.isRain get() = this == Condition.Rain || this == Condition.Storm

private val Hour.isRainy get() =
    condition.isRain && (rainChance ?: 0.0) >= rainChanceMin && (rainMm ?: 0.0) >= rainMmMin

/** The one piece of advice that matters most, or null. What to take comes before what to wear. */
fun Forecast.advice(): Advice? {
    val hours = upcoming()
    if (hours.isNotEmpty() && condition.isRain) return Advice.Umbrella(from = null)
    hours.firstOrNull { it.isRainy }?.let { return Advice.Umbrella(it.time) }
    val now = apparentC ?: return null
    val coldest = hours
        .filter { it.apparentC != null && it.time.atZone(place.zone).hour >= eveningStartHour }
        .minByOrNull { it.apparentC!! } ?: return null
    val feels = coldest.apparentC!!
    return if (feels < now && feels < jacketBelowC && feels >= coatBelowC) Advice.Jacket(feels, coldest.time) else null
}
