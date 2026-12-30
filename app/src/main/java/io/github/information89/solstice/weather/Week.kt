package io.github.information89.solstice.weather

data class DayReading(val day: Day, val highC: Double?, val lowC: Double?)

/** Neighboring days with the same weather, as places in the list. */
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

fun stretches(days: List<Day>): List<Stretch> = buildList {
    days.forEachIndexed { index, day ->
        val condition = day.condition ?: return@forEachIndexed
        val before = lastOrNull()
        if (before?.last == index - 1 && before.condition == condition) {
            this[lastIndex] = before.copy(last = index)
        } else add(Stretch(index, index, condition))
    }
}

private val wet = setOf(Condition.Rain, Condition.Storm, Condition.Snow)

/** True only when all seven days are known and none is likely to be wet. */
fun staysDry(days: List<Day>): Boolean = days.size >= daysInWeek && days.take(daysInWeek).all {
    it.condition != null && it.condition !in wet && it.rainChance != null && it.rainChance < rainChanceMin
}
