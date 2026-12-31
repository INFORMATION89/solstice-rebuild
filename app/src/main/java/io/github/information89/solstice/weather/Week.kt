package io.github.information89.solstice.weather

data class DayReading(val day: Day, val highC: Double?, val lowC: Double?)

/** Neighboring days or hours with the same weather, as places in the list. */
data class Stretch(val first: Int, val last: Int, val condition: Condition)

const val daysInWeek = 7

/** Today and the days ahead, with the kind of temperature the big number has (docs/OUTLOOK_SCREEN.md). */
fun Forecast.week(): List<DayReading> {
    val today = valid?.atZone(place.zone)?.toLocalDate() ?: return emptyList()
    val ahead = days.filter { it.date >= today }.sortedBy { it.date }
    if (apparentC == null) return ahead.map { DayReading(it, it.highC, it.lowC) }
    // As for the hours: never some days of each kind, and the words for a card of actual ones aren't approved.
    val complete = ahead.none {
        (it.apparentHighC == null && it.highC != null) || (it.apparentLowC == null && it.lowC != null)
    }
    return if (complete) ahead.map { DayReading(it, it.apparentHighC, it.apparentLowC) } else emptyList()
}

fun stretches(weather: List<Condition?>): List<Stretch> = buildList {
    weather.forEachIndexed { index, condition ->
        if (condition == null) return@forEachIndexed
        val before = lastOrNull()
        if (before?.last == index - 1 && before.condition == condition) {
            this[lastIndex] = before.copy(last = index)
        } else add(Stretch(index, index, condition))
    }
}

internal val wetWeather = setOf(Condition.Rain, Condition.Storm, Condition.Snow)

internal val Day.isDry get() =
    condition != null && condition !in wetWeather && rainChance != null && rainChance < rainChanceMin
private val Day.isWet get() = condition in wetWeather && rainChance != null && rainChance >= rainChanceMin

/** The warmest and the coldest high, in the order they come. */
data class HighChange(val from: DayReading, val to: DayReading)

/** What the paragraph above the week says. Anything unknown is left out. */
data class WeekSummary(
    /** All seven days are known and none is likely to be wet. */
    val dry: Boolean,
    /** Days that are likely to be wet, by kind. */
    val wet: Map<Condition, List<Day>>,
    /** Some days are wet and every other one is known to be dry. */
    val restDry: Boolean,
    /** Null when the highs hardly change or too few are known. */
    val change: HighChange?,
    /** The usual high when it hardly changes. */
    val steadyC: Double?,
)

// A smaller change in the highs than this reads as steady.
private const val highChangeC = 4.0
private const val highsNeeded = 3

fun weekSummary(ahead: List<DayReading>): WeekSummary {
    val week = ahead.take(daysInWeek)
    val days = week.map { it.day }
    val wetDays = days.filter { it.isWet }
    val whole = week.size == daysInWeek
    val highs = week.filter { it.highC != null }
    val warmest = highs.maxByOrNull { it.highC!! }
    val coldest = highs.minByOrNull { it.highC!! }
    val enough = highs.size >= highsNeeded && highs.size == week.size
    val changes = enough && warmest!!.highC!! - coldest!!.highC!! >= highChangeC
    return WeekSummary(
        dry = whole && days.all { it.isDry },
        wet = wetDays.groupBy { it.condition!! },
        restDry = whole && wetDays.isNotEmpty() && days.all { it.isDry || it.isWet } && wetDays.size < days.size,
        change = if (!changes) null
            else if (warmest.day.date < coldest.day.date) HighChange(warmest, coldest) else HighChange(coldest, warmest),
        steadyC = if (enough && !changes) highs.map { it.highC!! }.average() else null,
    )
}
