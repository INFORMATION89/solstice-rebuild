package io.github.information89.solstice.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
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
)

/** A card for each day that needs something, and the line beside the text between them (docs/OUTLOOK_SCREEN.md). */
@Composable
internal fun AdviceTimeline(outlook: Outlook, today: LocalDate, zone: ZoneId) {
    val locale = LocalConfiguration.current.locales[0]
    Column {
        outlook.cards.forEachIndexed { index, card ->
            if (index > 0) Between(card.before?.let {
                val time = it.at.atZone(zone)
                val part = when {
                    time.hour < 12 -> R.string.dry_until_morning
                    time.hour < 18 -> R.string.dry_until_afternoon
                    else -> R.string.dry_until_evening
                }
                stringResource(part, dayName(time.toLocalDate(), locale))
            })
            AdviceCard(card, today, zone)
        }
        if (outlook.cards.isNotEmpty()) Between(outlook.dryAgain?.let { stringResource(R.string.dry_again, dayName(it, locale)) })
    }
}

/** The space between two cards. The line is only there beside a text. */
@Composable
private fun Between(text: String?) {
    if (text == null) {
        Spacer(Modifier.height(Layout.cardGap))
        return
    }
    val line = LocalContentColor.current.copy(alpha = Layout.timelineAlpha)
    Text(text, Modifier.fillMaxWidth().drawBehind {
        val center = (Layout.cardInset + Layout.symbol / 2).toPx()
        val x = if (layoutDirection == LayoutDirection.Ltr) center else size.width - center
        // The round ends stay inside the gap to the cards.
        val end = (Layout.tight + Layout.timeline / 2).toPx()
        drawLine(line, Offset(x, end), Offset(x, size.height - end), Layout.timeline.toPx(), StrokeCap.Round)
    }.padding(start = Layout.cardInset + Layout.symbol + Layout.group, top = Layout.group, bottom = Layout.group),
        style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun AdviceCard(card: DayCard, today: LocalDate, zone: ZoneId) {
    val locale = LocalConfiguration.current.locales[0]
    val format = formatting()
    val main = card.main.text(today, zone)
    val also = card.also?.text(today, zone)
    GlassCard(Modifier.semantics(mergeDescendants = true) { heading() }) {
        Row(horizontalArrangement = Arrangement.spacedBy(Layout.group)) {
            Icon(painterResource(main.icon), contentDescription = null, Modifier.size(Layout.symbol))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Layout.tight)) {
                val type = MaterialTheme.typography
                Text(if (card.day.date == today) stringResource(R.string.today) else dayName(card.day.date, locale).capitalized(locale),
                    color = secondaryContentColor, style = type.labelLarge)
                Text(main.title, style = conditionLine, fontWeight = if (card.main.serious) FontWeight.Bold else null)
                // In Spanish, "p.m." already ends a sentence.
                Text(listOfNotNull(also?.action, main.reason).joinToString(" ").replace("..", "."),
                    color = secondaryContentColor, style = type.bodyMedium)
                main.chance?.let {
                    Text(stringResource(R.string.chance, format.percent(it.toFloat())),
                        color = secondaryContentColor, style = type.bodyMedium)
                }
            }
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
