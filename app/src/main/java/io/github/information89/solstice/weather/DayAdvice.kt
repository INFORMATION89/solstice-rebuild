package io.github.information89.solstice.weather

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/** From the start of the first hour to the end of the last one. */
data class Span(val from: Instant, val to: Instant)

/** One thing to do on a day ahead. The limits are in docs/RECOMMENDATIONS.md, under Outlook's first cards. */
sealed interface DayAdvice {
    /** Bold on the card and in the week. */
    val serious: Boolean get() = false

    data class Storm(val span: Span, val chance: Double) : DayAdvice { override val serious get() = true }
    /** [hottest] is null when the hours aren't known. [until] is the last day of a run of two or more. */
    data class DangerousHeat(val highC: Double, val hottest: Span?, val until: LocalDate?) : DayAdvice {
        override val serious get() = true
    }
    /** A cold snap when [serious], otherwise a big change. */
    data class Colder(val byC: Double, val than: LocalDate, val coat: Boolean, override val serious: Boolean) : DayAdvice
    data class Rain(val span: Span, val chance: Double, val heavy: Boolean) : DayAdvice { override val serious get() = heavy }
    data class Snow(val span: Span, val chance: Double) : DayAdvice
    data class Hot(val highC: Double) : DayAdvice
    data class Warmer(val byC: Double, val than: LocalDate) : DayAdvice
    data class GettingWarmer(val highC: Double) : DayAdvice
    /** [celsius] is how it feels at its coldest that evening, at [by]. */
    data class Evening(val celsius: Double, val by: Instant, val coat: Boolean) : DayAdvice

    val isWet get() = this is Storm || this is Rain || this is Snow
}

/** What to do on [days], one after the other, with the advice for each in [each]. [also] is a second piece of advice. */
data class DayCard(
    val days: List<Day>, val each: List<DayAdvice>, val also: DayAdvice? = null, val before: DryUntil? = null,
    /** Days since the card before that may have a little rain. Set only when the others are dry. */
    val mayRain: List<Day> = emptyList(),
) {
    val day get() = days.first()
    val main get() = each.first()
    val isWet get() = main.isWet || also?.isWet == true

    /** Rain, snow or storms on the day right after, with nothing else to say. */
    fun joins(next: DayCard) = main.isWet && main::class == next.main::class && also == null && next.also == null &&
        next.day.date == days.last().date.plusDays(1)
}

/**
 * It stays dry from the card before until this one, which starts at [at]. [sky] and [highC] are for the daytime in
 * between, the usual weather and how warm it gets. Null when an hour isn't known or it's only dry overnight.
 */
data class DryUntil(val at: Instant, val sky: Condition? = null, val highC: Double? = null)

data class Outlook(
    val cards: List<DayCard>,
    /** Every day from this one on is known to be dry. Set after a last card with rain. */
    val dryAgain: LocalDate?,
    /** The usual weather from [dryAgain] on. */
    val skyAfter: Condition?,
    val seriousDays: Set<LocalDate>,
)

private const val daysWithCards = 5
private const val daysBefore = 3
internal val daytime = 7..18
private const val heavyRainMm = 7.6
internal const val dangerousHeatC = 39.0
private const val hotC = 28.0
private const val warmC = 25.0
private const val coolerPlaceC = 20.0
private const val coolerPlaceDays = 30
private const val coldSnapC = 10.0
private const val bigChangeC = 6.0
// Hours this close to the day's high are its hottest.
private const val hottestWithinC = 2.0
// How warm the clothes are, by the day's high.
private val clothesC = listOf(coatBelowC, jacketBelowC, 24.0)
private fun clothes(highC: Double) = clothesC.count { highC >= it }

private val Hour.isWet get() = isRainy || (condition == Condition.Snow && isLikelyWet)
private fun List<Hour>.span() =
    if (isEmpty()) null else Span(first().time, last().time + Duration.ofHours(1))
private fun List<Hour>.chance() = maxOf { it.rainChance ?: 0.0 }

/** The most common one, or the first of a tie. */
internal fun List<Condition>.usual() = groupingBy { it }.eachCount().maxByOrNull { it.value }?.key

/** Advice for the next five days, one card a day at most. A rule without the numbers it needs says nothing. */
fun Forecast.outlook(): Outlook {
    val start = valid ?: return Outlook(emptyList(), null, null, emptySet())
    val week = week().take(daysInWeek)
    val apparent = apparentC != null
    val known = (past.map { DayReading(it, if (apparent) it.apparentHighC else it.highC, if (apparent) it.apparentLowC else it.lowC) } + week)
        .associateBy { it.day.date }
    fun high(date: LocalDate) = known[date]?.highC
    fun low(date: LocalDate) = known[date]?.lowC
    fun LocalDate.daysBefore(count: Int) = (1L..count).map { minusDays(it) }
    fun allBefore(date: LocalDate, value: (LocalDate) -> Double?, test: (Double) -> Boolean) =
        date.daysBefore(daysBefore).all { value(it)?.let(test) == true }
    val hours = week.associate { (day) -> day.date to day.hours.filter { it.time > start }.sortedBy { it.time } }

    // Null when there isn't a full month to tell whether the place is a cooler one.
    val hotFrom = week.firstOrNull()?.day?.date?.daysBefore(coolerPlaceDays)?.map(::high)
        ?.takeIf { null !in it }?.let { highs -> if (highs.filterNotNull().average() < coolerPlaceC) warmC else hotC }
    fun reachesDanger(date: LocalDate) = apparent && (high(date) ?: 0.0) >= dangerousHeatC
    // Today's heat is over once none of the hours left, the one under way included, feels that hot.
    val today = start.atZone(place.zone).toLocalDate()
    val left = week.firstOrNull()?.day?.takeIf { it.date == today }?.hours.orEmpty()
        .filter { it.time + Duration.ofHours(1) > start }
    val heatOver = left.isNotEmpty() && left.all { it.apparentC != null && it.apparentC < dangerousHeatC }
    fun isDangerous(date: LocalDate) = reachesDanger(date) && !(date == today && heatOver)

    fun advice(date: LocalDate): List<DayAdvice> = buildList {
        val ahead = hours[date].orEmpty()
        val storm = ahead.filter { it.condition == Condition.Storm && (it.rainChance ?: 0.0) >= rainChanceMin }
        val rain = ahead.filter { it.condition == Condition.Rain && it.isRainy }
        val snow = ahead.filter { it.condition == Condition.Snow && it.isWet }
        storm.span()?.let { add(DayAdvice.Storm(it, storm.chance())) }

        // The words for these say how it feels, so they need feels-like temperatures.
        val temperature = if (apparent) temperatureAdvice(date, ahead, ::high, ::low, ::allBefore, hotFrom) else emptyList()
        if (isDangerous(date) && (date == week.first().day.date || !isDangerous(date.minusDays(1)))) {
            val last = generateSequence(date) { it.plusDays(1) }.takeWhile(::isDangerous).last()
            val top = high(date)!!
            val hottest = ahead.filter { it.apparentC != null && it.apparentC >= top - hottestWithinC }
            add(DayAdvice.DangerousHeat(top, hottest.span(), last.takeIf { it > date }))
        }
        temperature.filter { it.serious }.let(::addAll)
        val rainAdvice = rain.span()?.let { DayAdvice.Rain(it, rain.chance(), rain.any { hour -> hour.rainMm!! >= heavyRainMm }) }
        rainAdvice?.let(::add)
        snow.span()?.let { add(DayAdvice.Snow(it, snow.chance())) }
        // Dangerous heat already says what to do about a warm day, also once it has passed.
        if (!reachesDanger(date)) addAll(temperature.filter { !it.serious })
    }

    val wetFrom = hours.mapValues { (_, hours) -> hours.filter { it.isWet }.span()?.from }
    fun isDry(day: Day) = day.isDry && wetFrom[day.date] == null
    fun dryUntil(previous: Day, at: Instant): DryUntil {
        val lastWet = hours[previous.date].orEmpty().lastOrNull { it.isWet }?.time
        val from = lastWet?.plus(Duration.ofHours(1)) ?: previous.date.plusDays(1).atStartOfDay(place.zone).toInstant()
        val known = hours.values.flatten().associateBy { it.time }
        val between = generateSequence(from) { it + Duration.ofHours(1) }.takeWhile { it < at }
            .filter { it.atZone(place.zone).hour in daytime }.map { known[it] }.toList()
        val skies = between.mapNotNull { it?.condition }
        val highs = between.mapNotNull { if (apparent) it?.apparentC else it?.temperatureC }
        val sky = skies.usual()?.takeUnless { it in wetWeather }
        return if (sky == null || skies.size < between.size || highs.size < between.size) DryUntil(at)
            else DryUntil(at, if (sky == Condition.ClearNight) Condition.Sunny else sky, highs.max())
    }
    // Too unlikely for a card, but not dry either. Snow, storms and heavy rain aren't "a little rain".
    fun mayRain(day: Day) = day.condition != null && day.rainChance != null && !isDry(day) && wetFrom[day.date] == null &&
        (listOf(day.condition) + day.hours.map { it.condition }).none { it == Condition.Storm || it == Condition.Snow } &&
        day.hours.none { (it.rainMm ?: 0.0) >= heavyRainMm }
    val cards = mutableListOf<DayCard>()
    week.take(daysWithCards).forEachIndexed { index, (day) ->
        val advice = advice(day.date)
        if (advice.isEmpty()) return@forEachIndexed
        val previous = cards.lastOrNull()
        val wet = wetFrom[day.date]
        val between = if (previous == null) emptyList()
            else week.subList(week.indexOfFirst { it.day == previous.day } + 1, index).map { it.day }
        val dry = previous != null && wet != null && (previous.isWet || isDry(previous.day)) && between.all { isDry(it) }
        val maybe = between.filter(::mayRain).takeIf { maybe -> between.all { it in maybe || isDry(it) } }.orEmpty()
        // Heavy rain already asks for two things: an umbrella and boots.
        val also = advice.getOrNull(1).takeUnless { (advice[0] as? DayAdvice.Rain)?.heavy == true }
        cards += DayCard(listOf(day), listOf(advice[0]), also, if (dry) dryUntil(previous.day, wet) else null, maybe)
    }
    val rest = cards.lastOrNull()?.takeIf { it.isWet }
        ?.let { last -> week.filter { it.day.date > last.day.date } }.orEmpty()
    val joined = cards.fold(emptyList<DayCard>()) { done, card ->
        val last = done.lastOrNull()
        if (last?.joins(card) != true) done + card
        else done.dropLast(1) + last.copy(days = last.days + card.days, each = last.each + card.each)
    }
    val dryAgain = rest.firstOrNull()?.day?.date?.takeIf { week.size == daysInWeek && rest.all { isDry(it.day) } }
    return Outlook(
        joined,
        dryAgain,
        skyAfter = if (dryAgain == null) null else rest.mapNotNull { it.day.condition }.usual(),
        seriousDays = (cards.filter { it.main.serious }.map { it.day.date } + week.take(daysWithCards).map { it.day.date }.filter(::isDangerous)).toSet(),
    )
}

/** The most important first. */
private fun Forecast.temperatureAdvice(
    date: LocalDate, ahead: List<Hour>, high: (LocalDate) -> Double?, low: (LocalDate) -> Double?,
    allBefore: (LocalDate, (LocalDate) -> Double?, (Double) -> Boolean) -> Boolean, hotFrom: Double?,
): List<DayAdvice> = buildList {
    val top = high(date) ?: return@buildList
    val bottom = low(date)
    val yesterday = date.minusDays(1)
    val before = high(yesterday)
    val change = before?.let { top - it } ?: 0.0
    if (bottom != null && bottom < coatBelowC && change <= -coldSnapC) {
        add(DayAdvice.Colder(-change, yesterday, coat = true, serious = true))
        return@buildList
    }
    // Without a month of highs, 25 to 27° could be either hot or warm, so neither is said.
    if (top >= (hotFrom ?: hotC) && allBefore(date, high) { it < (hotFrom ?: warmC) }) add(DayAdvice.Hot(top))
    else if (before != null && clothes(top) != clothes(before) && change >= bigChangeC && clothes(top) == clothesC.size)
        add(DayAdvice.Warmer(change, yesterday))
    else if (before != null && clothes(top) != clothes(before) && change <= -bigChangeC && bottom != null && bottom < jacketBelowC)
        add(DayAdvice.Colder(-change, yesterday, coat = bottom < coatBelowC, serious = false))
    else if (hotFrom == hotC && top >= warmC && top < hotC && allBefore(date, high) { it < warmC }) add(DayAdvice.GettingWarmer(top))
    else {
        val coldest = ahead
            .filter { it.apparentC != null && it.time.atZone(place.zone).hour >= eveningStartHour }
            .minByOrNull { it.apparentC!! }
        val feels = coldest?.apparentC
        if (feels == null || bottom == null) return@buildList
        val coat = bottom < coatBelowC && feels < coatBelowC && allBefore(date, low) { it >= coatBelowC }
        val jacket = feels >= coatBelowC && feels < jacketBelowC && allBefore(date, low) { it >= jacketBelowC }
        if (coat || jacket) add(DayAdvice.Evening(feels, coldest.time, coat))
    }
}

/** The summary without what the cards already say. */
fun WeekSummary.without(cards: List<DayCard>): WeekSummary {
    val told = cards.filter { it.isWet }.flatMap { it.days }.map { it.date }.toSet()
    val left = wet.mapValues { (_, days) -> days.filter { it.date !in told } }.filterValues { it.isNotEmpty() }
    val temperatures = cards.filter { !it.main.isWet || it.also?.isWet == false }.map { it.day.date }
    return copy(
        wet = left,
        // "The rest" would count the days with a card as dry.
        restDry = restDry && left == wet,
        change = change?.takeIf { it.to.day.date !in temperatures },
    )
}
