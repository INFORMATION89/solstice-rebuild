package io.github.information89.solstice.ui

import android.icu.text.ListFormatter
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.*
import java.time.LocalDate
import java.time.format.TextStyle as DayStyle
import java.util.Locale

/** The days ahead (docs/OUTLOOK_SCREEN.md). [toForecast] is how far the swipe to Forecast is, 0 to 1. */
@Composable
internal fun OutlookPage(
    forecast: Forecast?, list: LazyListState, sky: Sky?, toForecast: () -> Float,
    about: PlaceWeather = PlaceWeather(), onRetry: () -> Unit = {},
    /** ✕, on an opened place. */
    close: (@Composable () -> Unit)? = null,
) {
    val ink = pageInk
    val page = pageColor
    val days = remember(forecast) { forecast?.week().orEmpty() }
    val haze = rememberHazeState()
    val image = remember { SkyImage(left = true) }
    val backdrop = remember(sky, page, ink) { sky?.let { SkyBackdrop(it.softened(page, ink), haze) } }
    PlainPage(stringResource(R.string.outlook), list, sky?.let { Modifier.hazeSource(haze).softSky(it, image, page, toForecast) },
        end = close) {
        item {
            CompositionLocalProvider(LocalContentColor provides ink, LocalSkyBackdrop provides backdrop) {
                Column(Modifier.fillMaxWidth().padding(horizontal = Layout.gutter)) {
                    val style = MaterialTheme.typography
                    if (forecast?.freshness == Freshness.Stale) {
                        Text(oldForecast(forecast, about), style = style.bodySmall)
                        Spacer(Modifier.height(Layout.ageGap))
                    }
                    if (forecast == null && about.loading) WeekOutline()
                    else if (days.isEmpty()) {
                        Text(stringResource(R.string.unavailable), style = style.bodyLarge)
                        if (forecast == null) RetryButton(onRetry)
                    } else {
                        val today = forecast!!.valid!!.atZone(forecast.place.zone).toLocalDate()
                        val outlook = remember(forecast) { forecast.outlook() }
                        val summary = remember(days, outlook) { weekSummary(days).without(outlook.cards) }.text(today)
                        // With advice to give, the summary comes after it.
                        if (outlook.cards.isEmpty() && summary.isNotEmpty()) {
                            Text(summary, style = style.bodyLarge)
                            Spacer(Modifier.height(Layout.group))
                        }
                        AdviceTimeline(outlook, summary, today, forecast.place.zone) { shape ->
                            WeekCard(days, today, outlook.seriousDays, shape)
                        }
                    }
                    if (forecast != null && about.credits.isNotEmpty()) {
                        Spacer(Modifier.height(Layout.ageGap))
                        DataCredits(minutes = null, about.credits)
                    }
                }
            }
        }
    }
}

/** The week in a few sentences: rain first, then temperature. */
@Composable
private fun WeekSummary.text(today: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    val format = formatting()
    val sentences = mutableListOf<String>()
    if (dry) sentences += stringResource(R.string.dry_week)
    wet[Condition.Rain]?.let { sentences += stringResource(R.string.week_rain, onDays(it, today, locale)) }
    wet[Condition.Snow]?.let { sentences += stringResource(R.string.week_snow, onDays(it, today, locale)) }
    wet[Condition.Storm]?.let { sentences += stringResource(R.string.week_storm, onDays(it, today, locale)) }
    if (restDry) sentences += stringResource(R.string.week_rest_dry)
    change?.let { (from, to) ->
        sentences += stringResource(if (from.highC!! > to.highC!!) R.string.week_cooler else R.string.week_warmer,
            format.degrees(from.highC), onDays(listOf(from.day), today, locale),
            format.degrees(to.highC), onDays(listOf(to.day), today, locale))
    }
    steadyC?.let { sentences += stringResource(R.string.week_steady, format.degrees(it)) }
    return sentences.joinToString(" ")
}

/** "on Monday", "today and on Thursday" or "from Monday to Wednesday". */
@Composable
internal fun onDays(days: List<Day>, today: LocalDate, locale: Locale): String {
    @Composable fun on(day: Day) =
        if (day.date == today) stringResource(R.string.on_today)
        else stringResource(R.string.on_day, day.date.dayOfWeek.getDisplayName(DayStyle.FULL, locale))
    val first = days.first()
    val last = days.last()
    val name = { day: Day -> day.date.dayOfWeek.getDisplayName(DayStyle.FULL, locale) }
    val inARow = days.size > 2 && first.date.plusDays(days.size - 1L) == last.date
    return when {
        !inARow -> ListFormatter.getInstance(locale).format(days.map { on(it) })
        first.date == today -> stringResource(R.string.from_today, name(last))
        else -> stringResource(R.string.from_day, name(first), name(last))
    }
}
