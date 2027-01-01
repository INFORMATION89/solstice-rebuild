package io.github.information89.solstice.ui

import android.icu.text.ListFormatter
import androidx.annotation.DrawableRes
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.information89.solstice.weather.Condition
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.*
import java.time.LocalDate
import java.time.ZoneId

/** Everything a card shows, ready to draw. */
private class AdviceText(
    @param:DrawableRes val icon: Int, val title: String,
    /** The title as one short sentence, for when bigger advice has the title. */
    val action: String,
    val reason: String, val chance: Double? = null,
    /** The chance is the highest of several days. */
    val upTo: Boolean = false,
    val bold: Boolean = false,
    /** The one part of joined days that needs more, in bold. */
    val extreme: String? = null,
)

/** The color of the weather's own sky on Forecast. Orange and red are for official warnings. */
private val DayAdvice.tint get() = when (this) {
    is DayAdvice.Storm -> SkyName.StormDay.colors.side
    is DayAdvice.Rain -> SkyName.RainDay.colors.side
    is DayAdvice.Snow, is DayAdvice.Colder -> SkyName.SnowDay.colors.low
    is DayAdvice.Evening -> SkyName.ClearNight.colors.side
    is DayAdvice.DangerousHeat, is DayAdvice.Hot, is DayAdvice.Warmer, is DayAdvice.GettingWarmer -> SkyName.ClearDay.colors.side
}

/**
 * The advice cards, the line beside the text between them, and the week (docs/OUTLOOK_SCREEN.md).
 * [summary] is what the cards leave out.
 */
@Composable
internal fun AdviceTimeline(
    outlook: Outlook, summary: String, today: LocalDate, zone: ZoneId, week: @Composable (Shape) -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    val cards = outlook.cards
    val format = formatting()
    // What goes above each card, then above the week.
    val gaps = cards.map { card ->
        card.before?.let {
            val time = it.at.atZone(zone)
            val part = when (partOf(time.hour)) {
                DayPart.Morning -> R.string.dry_until_morning
                DayPart.Afternoon -> R.string.dry_until_afternoon
                DayPart.Evening -> R.string.dry_until_evening
            }
            val detail = if (it.sky == null || it.highC == null) null
                else stringResource(R.string.dry_weather, stringResource(it.sky.label), format.degrees(it.highC))
            Gap(stringResource(part, dayName(time.toLocalDate(), locale)), detail, it.sky)
        } ?: card.mayRain.takeIf { it.isNotEmpty() }?.let {
            Gap(stringResource(R.string.may_rain, onDays(it, today, locale)), null, it.first().condition)
        }
    } + if (cards.isEmpty()) null else {
        val dry = outlook.dryAgain?.let { stringResource(R.string.dry_again, dayName(it, locale)) }
        val sky = outlook.skyAfter?.let { stringResource(it.label) }
        val detail = if (sky != null && summary.isNotEmpty()) "$sky. $summary" else sky ?: summary.ifEmpty { null }
        if (dry == null && detail == null) null else Gap(dry, detail, outlook.skyAfter)
    }
    val corners = MaterialTheme.shapes.extraLarge
    Column {
        cards.forEachIndexed { index, card ->
            if (index > 0) Between(gaps[index])
            AdviceCard(card, today, zone, NotchedShape(corners, top = gaps[index] != null, bottom = gaps[index + 1] != null))
        }
        if (cards.isNotEmpty()) Between(gaps.last())
        week(NotchedShape(corners, top = gaps.last() != null, bottom = false))
    }
}

/** A card with room in its edge for the ring at the end of the line. */
private data class NotchedShape(val card: Shape, val top: Boolean, val bottom: Boolean) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val outline = card.createOutline(size, layoutDirection, density)
        if (!top && !bottom) return outline
        val radius = with(density) { (Layout.timelineRing / 2 + Layout.timelineRingGap).toPx() }
        val x = with(density) { timelineX(size.width, layoutDirection) }
        val notches = Path().apply {
            if (top) addOval(Rect(Offset(x, 0f), radius))
            if (bottom) addOval(Rect(Offset(x, size.height), radius))
        }
        return Outline.Generic(Path.combine(PathOperation.Difference, Path().apply { addOutline(outline) }, notches))
    }
}

/** The line runs under the center of the icons. */
private fun Density.timelineX(width: Float, direction: LayoutDirection): Float {
    val center = (Layout.cardInset + Layout.symbol / 2).toPx()
    return if (direction == LayoutDirection.Ltr) center else width - center
}

/** What the time between two cards is like. */
private data class Gap(val title: String?, val detail: String?, val sky: Condition?)

/** The space between two cards. The line is only there beside a text, and stops around its weather icon. */
@Composable
private fun Between(gap: Gap?) {
    if (gap == null) {
        Spacer(Modifier.height(Layout.cardGap))
        return
    }
    val line = LocalContentColor.current.copy(alpha = Layout.timelineLinkAlpha)
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.drawBehind {
            val x = timelineX(size.width, layoutDirection)
            val stroke = Layout.timeline.toPx()
            val ring = Layout.timelineRing.toPx() / 2
            val icon = if (gap.sky == null) 0f else (Layout.symbol / 2 + Layout.tight).toPx()
            drawLine(line, Offset(x, ring), Offset(x, center.y - icon), stroke)
            drawLine(line, Offset(x, center.y + icon), Offset(x, size.height - ring), stroke)
            // Centered on the cards' edges.
            for (y in listOf(0f, size.height)) drawCircle(line, ring - stroke / 2, Offset(x, y), style = Stroke(stroke))
        }.padding(horizontal = Layout.cardInset, vertical = Layout.section),
        Arrangement.spacedBy(Layout.group), Alignment.CenterVertically,
    ) {
        // The text names the weather.
        if (gap.sky != null) Icon(painterResource(gap.sky.icon), contentDescription = null, Modifier.size(Layout.symbol))
        else Spacer(Modifier.width(Layout.symbol))
        Column(Modifier.weight(1f)) {
            val type = MaterialTheme.typography
            gap.title?.let { Text(it, style = type.titleMedium) }
            gap.detail?.let { Text(it, color = secondaryContentColor, style = type.bodyMedium) }
        }
    }
}

@Composable
private fun AdviceCard(card: DayCard, today: LocalDate, zone: ZoneId, shape: Shape) {
    val format = formatting()
    val main = if (card.days.size > 1) card.joinedText(today, zone) else card.main.text(today, zone)
    val also = card.also?.text(today, zone)
    GlassCard(Modifier.semantics(mergeDescendants = true) { heading() }, shape, card.main.tint) {
        Row(horizontalArrangement = Arrangement.spacedBy(Layout.group)) {
            Icon(painterResource(main.icon), contentDescription = null, Modifier.size(Layout.symbol))
            // Full strength, because the glass has a color.
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Layout.tight)) {
                val type = MaterialTheme.typography
                Text(card.days.name(today), style = type.labelLarge)
                Text(main.title, style = conditionLine, fontWeight = if (main.bold || card.days.size == 1 && card.main.serious) FontWeight.Bold else null)
                // In Spanish, "p.m." already ends a sentence.
                Text(listOfNotNull(also?.action, main.reason).joinToString(" ").replace("..", "."), style = type.bodyMedium)
                main.extreme?.let { Text(it, fontWeight = FontWeight.Bold, style = type.bodyMedium) }
                main.chance?.let {
                    Text(stringResource(if (main.upTo) R.string.chance_up_to else R.string.chance, format.percent(it.toFloat())),
                        style = type.bodyMedium)
                }
            }
        }
    }
}

/** "Today", "Today and Wednesday" or "Monday through Wednesday". */
@Composable
private fun List<Day>.name(today: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    val fromToday = first().date == today
    val from = dayName(first().date, locale)
    val to = dayName(last().date, locale)
    return when {
        size == 1 -> if (fromToday) stringResource(R.string.today) else from.capitalized(locale)
        size == 2 -> if (fromToday) stringResource(R.string.today_and, to) else stringResource(R.string.days_and, from, to)
        else -> if (fromToday) stringResource(R.string.today_through, to) else stringResource(R.string.days_through, from, to)
    }
}

private enum class DayPart { Morning, Afternoon, Evening }
private fun partOf(hour: Int) = if (hour < 12) DayPart.Morning else if (hour < 18) DayPart.Afternoon else DayPart.Evening

/** What a card says about rain, snow or storms on days in a row. */
@Composable
private fun DayCard.joinedText(today: LocalDate, zone: ZoneId): AdviceText {
    val locale = LocalConfiguration.current.locales[0]
    val format = formatting()
    val spans = each.map {
        when (it) {
            is DayAdvice.Storm -> it.span
            is DayAdvice.Snow -> it.span
            is DayAdvice.Rain -> it.span
            else -> error("Only wet days are joined")
        }
    }
    val chances = each.map {
        when (it) {
            is DayAdvice.Storm -> it.chance
            is DayAdvice.Snow -> it.chance
            is DayAdvice.Rain -> it.chance
            else -> 0.0
        }
    }
    val named = ListFormatter.getInstance(locale).format(days.zip(spans).map { (day, span) ->
        val (from, to) = format.hours(span, zone)
        if (day.date == today) stringResource(R.string.span_today, from, to)
        else stringResource(R.string.span_day, dayName(day.date, locale), from, to)
    })
    // The part of the day that has more than half of the hours.
    val hours = spans.flatMap { span -> generateSequence(span.from) { it.plusSeconds(3600) }.takeWhile { it < span.to } }
        .map { partOf(it.atZone(zone).hour) }
    val mostly = DayPart.entries.find { part -> hours.count { it == part } * 2 > hours.size }
    @Composable fun daily(two: Int, every: Int, morning: Int, afternoon: Int, evening: Int) =
        if (days.size == 2) stringResource(two, named) else stringResource(when (mostly) {
            DayPart.Morning -> morning
            DayPart.Afternoon -> afternoon
            DayPart.Evening -> evening
            null -> every
        })
    val chance = chances.max()
    val upTo = format.percent(chances.min().toFloat()) != format.percent(chance.toFloat())
    return when (main) {
        is DayAdvice.Storm -> stringResource(R.string.card_storms).let {
            AdviceText(R.drawable.ic_home, it, "$it.", named.capitalized(locale) + ".", chance, upTo, bold = true)
        }
        is DayAdvice.Snow -> stringResource(R.string.card_boots).let {
            AdviceText(R.drawable.ic_checkroom, it, "$it.", daily(R.string.card_snow_two, R.string.card_snow_daily,
                R.string.card_snow_mornings, R.string.card_snow_afternoons, R.string.card_snow_evenings), chance, upTo)
        }
        else -> stringResource(R.string.advice_umbrella).let { title ->
            val heaviest = days.zip(each).filter { it.second.serious }.maxByOrNull { (day) -> day.hours.maxOf { it.rainMm ?: 0.0 } }?.first
            AdviceText(R.drawable.ic_beach_access, title, "$title.", daily(R.string.card_rain_two, R.string.card_rain_daily,
                R.string.card_rain_mornings, R.string.card_rain_afternoons, R.string.card_rain_evenings), chance, upTo,
                extreme = heaviest?.let {
                    if (it.date == today) stringResource(R.string.card_heaviest_today)
                    else stringResource(R.string.card_heaviest, dayName(it.date, locale))
                })
        }
    }
}

@Composable
private fun DayAdvice.text(today: LocalDate, zone: ZoneId): AdviceText {
    val locale = LocalConfiguration.current.locales[0]
    val format = formatting()
    @Composable fun than(date: LocalDate) = when (date) {
        today -> stringResource(R.string.on_today)
        today.minusDays(1) -> stringResource(R.string.yesterday)
        else -> stringResource(R.string.than_day, dayName(date, locale))
    }
    @Composable fun span(id: Int, span: Span) = format.hours(span, zone).let { (from, to) -> stringResource(id, from, to) }
    return when (this) {
        is DayAdvice.Storm -> AdviceText(R.drawable.ic_home, span(R.string.card_storm, span),
            span(R.string.card_storm, span) + ".", stringResource(R.string.card_storm_reason), chance)
        is DayAdvice.DangerousHeat -> {
            val alone = until == null
            AdviceText(R.drawable.ic_water_bottle,
                if (alone && hottest != null) span(R.string.card_sun_hours, hottest) else stringResource(R.string.card_sun_afternoon),
                stringResource(R.string.card_sun_afternoon) + ".",
                if (alone) stringResource(R.string.card_heat_reason, format.degrees(highC))
                else stringResource(R.string.card_heat_run, format.degrees(dangerousHeatC), dayName(until, locale)))
        }
        is DayAdvice.Colder -> {
            val title = stringResource(if (coat) R.string.card_coat else R.string.card_jacket)
            AdviceText(R.drawable.ic_checkroom, title, "$title.",
                stringResource(R.string.card_colder, format.difference(byC), than(than)))
        }
        is DayAdvice.Rain -> {
            val title = stringResource(R.string.advice_umbrella)
            val from = span.from.atZone(zone)
            // Going out before only helps when it starts later in the day.
            val before = heavy && from.hour >= LEAVE_BEFORE_FROM
            val rain = if (before) format.hours(span, zone).let { (first, last) ->
                pluralStringResource(R.plurals.card_heavy_rain_before, format.spokenHour(span.from, zone), first, last)
            } else span(if (heavy) R.string.card_heavy_rain else R.string.card_rain, span)
            AdviceText(R.drawable.ic_beach_access, title, "$title.",
                if (heavy) stringResource(R.string.card_boots) + ". " + rain else rain, chance)
        }
        is DayAdvice.Snow -> {
            val title = stringResource(R.string.card_boots)
            AdviceText(R.drawable.ic_checkroom, title, "$title.", span(R.string.card_snow, span), chance)
        }
        is DayAdvice.Hot -> {
            val title = stringResource(R.string.card_light)
            AdviceText(R.drawable.ic_checkroom, title, "$title.", stringResource(R.string.card_hot, format.degrees(highC)))
        }
        is DayAdvice.Warmer -> {
            val title = stringResource(R.string.card_light)
            AdviceText(R.drawable.ic_checkroom, title, "$title.",
                stringResource(R.string.card_warmer, format.difference(byC), than(than)))
        }
        is DayAdvice.GettingWarmer -> {
            val title = stringResource(R.string.card_sleeves)
            AdviceText(R.drawable.ic_checkroom, title, "$title.", stringResource(R.string.card_getting_warmer, format.degrees(highC)))
        }
        is DayAdvice.Evening -> AdviceText(R.drawable.ic_checkroom,
            stringResource(if (coat) R.string.card_coat_out else R.string.advice_jacket),
            stringResource(if (coat) R.string.card_coat else R.string.card_jacket) + ".",
            stringResource(R.string.advice_jacket_reason, format.degrees(celsius), format.time(by, zone, compact = true)) + ".")
    }
}

private const val LEAVE_BEFORE_FROM = 10
