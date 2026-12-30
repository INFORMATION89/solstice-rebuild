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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.*
import java.time.LocalDate
import java.time.format.TextStyle as DayStyle

/** The days ahead (docs/OUTLOOK_SCREEN.md). The advice cards come later, above the week. */
@Composable
internal fun OutlookPage(forecast: Forecast?, sky: Sky?, list: LazyListState) {
    val ink = pageInk
    val days = remember(forecast) { forecast?.week().orEmpty() }
    PlainPage(stringResource(R.string.outlook), list) {
        item {
            CompositionLocalProvider(LocalContentColor provides ink) {
                Column(Modifier.fillMaxWidth().padding(horizontal = Layout.gutter)) {
                    val style = MaterialTheme.typography
                    if (forecast?.freshness == Freshness.Stale) Text(stringResource(R.string.stale), style = style.bodySmall)
                    if (days.isEmpty()) Text(stringResource(R.string.unavailable), style = style.bodyLarge)
                    else {
                        val today = forecast!!.valid!!.atZone(forecast.place.zone).toLocalDate()
                        val summary = remember(days) { weekSummary(days) }.text(today)
                        if (summary.isNotEmpty()) {
                            Text(summary, style = style.bodyLarge)
                            Spacer(Modifier.height(Layout.group))
                        }
                        OnSky(sky) { WeekCard(days, today) }
                    }
                }
            }
        }
    }
}

/** A piece of the place's sky, so a card on a plain page has something to show through its glass. */
@Composable
private fun OnSky(sky: Sky?, card: @Composable () -> Unit) {
    if (sky == null) return card()
    val haze = rememberHazeState()
    val image = remember { SkyImage() }
    Box {
        Spacer(Modifier.matchParentSize().clip(MaterialTheme.shapes.extraLarge).hazeSource(haze).forecastSky(sky, image))
        CompositionLocalProvider(LocalSkyBackdrop provides SkyBackdrop(sky, haze), content = card)
    }
}

/** The week in a few sentences: rain first, then temperature. */
@Composable
private fun WeekSummary.text(today: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    val format = formatting()
    @Composable fun on(day: Day) =
        if (day.date == today) stringResource(R.string.on_today)
        else stringResource(R.string.on_day, day.date.dayOfWeek.getDisplayName(DayStyle.FULL, locale))
    @Composable fun on(days: List<Day>): String {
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
    val sentences = mutableListOf<String>()
    if (dry) sentences += stringResource(R.string.dry_week)
    wet[Condition.Rain]?.let { sentences += stringResource(R.string.week_rain, on(it)) }
    wet[Condition.Snow]?.let { sentences += stringResource(R.string.week_snow, on(it)) }
    wet[Condition.Storm]?.let { sentences += stringResource(R.string.week_storm, on(it)) }
    if (restDry) sentences += stringResource(R.string.week_rest_dry)
    change?.let { (from, to) ->
        sentences += stringResource(if (from.highC!! > to.highC!!) R.string.week_cooler else R.string.week_warmer,
            format.degrees(from.highC), on(from.day), format.degrees(to.highC), on(to.day))
    }
    steadyC?.let { sentences += stringResource(R.string.week_steady, format.degrees(it)) }
    return sentences.joinToString(" ")
}
