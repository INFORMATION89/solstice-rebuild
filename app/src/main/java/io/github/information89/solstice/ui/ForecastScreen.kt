package io.github.information89.solstice.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.core.view.WindowCompat
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import java.time.LocalTime
import java.time.ZoneId
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.*

/** Dark or light status and navigation bar icons, to match the page's text. */
@Composable
internal fun SystemBarIcons(ink: Color) {
    val view = LocalView.current
    val activity = LocalActivity.current ?: return
    SideEffect {
        val dark = ink.luminance() < .5f
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = dark
            isAppearanceLightNavigationBars = dark
        }
    }
}

@Composable
internal fun ForecastScreen(
    place: Place,
    forecast: Forecast?,
    visiting: Boolean = false,
    deviceZone: ZoneId = ZoneId.systemDefault(),
    sky: Sky? = remember(forecast) { forecast?.let(::resolveSky) },
    /** What passes under the toolbar. */
    underToolbar: HazeState = rememberHazeState(),
    /** Where the forecast stands: loading or failed, its age and its credits. */
    about: PlaceWeather = PlaceWeather(),
    onRetry: () -> Unit = {},
    /** ✕, on an opened place. It sits at the end of the header. */
    close: (@Composable () -> Unit)? = null,
    skyImage: SkyImage = remember { SkyImage() },
    /** Covers the bottom of the screen. The last row scrolls clear of it. */
    toolbar: @Composable BoxScope.() -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val haze = rememberHazeState()
    val background = if (sky != null) {
        Modifier.hazeSource(haze).forecastSky(sky, skyImage)
    } else Modifier.background(colors.surface)
    Surface(contentColor = sky?.foreground ?: colors.onSurface) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().hazeSource(underToolbar), Alignment.TopCenter) {
                // The sky is its own layer, so the cards can blur it without blurring themselves.
                Spacer(background.fillMaxSize())
                key(place.id) {
                    CompositionLocalProvider(LocalSkyBackdrop provides sky?.let { SkyBackdrop(it, haze) }) {
                        ForecastBody(place, forecast, about, onRetry, close, visiting, deviceZone, Modifier.windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)))
                    }
                }
            }
            toolbar()
        }
    }
}

@Composable
private fun ForecastBody(
    place: Place,
    forecast: Forecast?,
    about: PlaceWeather,
    onRetry: () -> Unit,
    close: (@Composable () -> Unit)?,
    visiting: Boolean,
    deviceZone: ZoneId,
    modifier: Modifier,
) {
    val format = formatting()
    val type = MaterialTheme.typography
    Column(
        modifier.widthIn(max = Layout.readingMaxWidth).fillMaxWidth().verticalScroll(rememberScrollState())
            
            .padding(start = Layout.gutter, end = Layout.gutter, bottom = Layout.barClearance +
                WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val time = forecast?.valid
        val clock = time?.let { instant ->
            format.signedOffset(visitOffsetMinutes(instant, place.zone, deviceZone))?.let { offset ->
                stringResource(R.string.visit_time, format.time(instant, place.zone), offset)
            }
        }
        // The header. ✕ lies over its end. Both sides leave its room, so the place stays in the middle and clear of it.
        Box(Modifier.fillMaxWidth()) {
            val room = if (close == null) 0.dp else Layout.linkRow - (Layout.linkRow - Layout.symbol) / 2
            Column(Modifier.fillMaxWidth().padding(horizontal = room), horizontalAlignment = Alignment.CenterHorizontally) {
                FlowRow(
                    Modifier.heightIn(min = Layout.topRowMinHeight),
                    horizontalArrangement = Arrangement.spacedBy(Layout.space, Alignment.CenterHorizontally),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    if (visiting) Text(stringResource(R.string.visiting), style = type.labelLarge)
                    if (clock != null) Row(
                        horizontalArrangement = Arrangement.spacedBy(Layout.tight), verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SmallClock(time.atZone(place.zone).toLocalTime())
                        Text(clock, style = type.labelLarge, textAlign = TextAlign.Center)
                    }
                }
                Spacer(Modifier.height(Layout.placeGap))
                Text(place.name, Modifier.semantics { heading() }, style = placeName, textAlign = TextAlign.Center)
                val region = place.region.takeUnless { it.isBlank() || it.equals(place.name, ignoreCase = true) }
                region?.let {
                    Spacer(Modifier.height(Layout.regionGap))
                    Text(it, textAlign = TextAlign.Center, style = type.bodyMedium)
                }
            }
            if (close != null) Box(Modifier.align(Alignment.TopEnd)) { close() }
        }
        if (forecast == null || time == null) {
            // While it loads the place stands alone.
            if (!about.loading) {
                Text(stringResource(R.string.unavailable), Modifier.padding(Layout.section), textAlign = TextAlign.Center)
                RetryButton(onRetry)
            }
            return@Column
        }
        Spacer(Modifier.height(Layout.heroGap))
        val readings = remember(forecast) { forecast.readings() }
        TemperatureHero(forecast, readings, format)
        forecast.sun?.let { sun ->
            Spacer(Modifier.height(Layout.pathGap))
            SkyPath(forecast, sun, time, format)
        }
        val advice = remember(forecast) { forecast.advice() }
        advice?.let {
            Spacer(Modifier.height(Layout.adviceGap))
            AdviceCard(it, place.zone, format)
        }
        if (readings.hours.isNotEmpty()) {
            Spacer(Modifier.height(if (advice == null) Layout.cardsGap else Layout.cardGap))
            Hourly(readings, place.zone, format)
        }
        if (forecast.freshness == Freshness.Stale) {
            Spacer(Modifier.height(Layout.ageGap))
            Text(oldForecast(forecast, about), style = type.bodySmall, textAlign = TextAlign.Center)
        }
        // Always the last row.
        val minutes = minutesOld(about)
        if (minutes != null || about.credits.isNotEmpty()) {
            Spacer(Modifier.height(Layout.ageGap))
            DataCredits(minutes, about.credits)
        }
    }
}

@Composable
private fun TemperatureHero(forecast: Forecast, readings: Readings, format: Formatting) {
    val type = MaterialTheme.typography
    val value = readings.nowC
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (value == null) Layout.tight else Layout.conditionGap),
    ) {
        if (value == null) {
            Text(stringResource(R.string.missing))
        } else {
            val degrees = format.degrees(value)
            val description = stringResource(
                if (readings.apparent) R.string.feels else R.string.current, degrees, format.unit,
            )
            BasicText(stringResource(R.string.temperature, degrees),
                Modifier.clearAndSetSemantics { contentDescription = description },
                style = hero.copy(color = LocalContentColor.current),
                maxLines = 1, autoSize = TextAutoSize.StepBased(heroMinSize, hero.fontSize))
        }
        ConditionAndRange(forecast.condition, readings, format)
    }
    if (readings.apparent && forecast.currentC != null) {
        Spacer(Modifier.height(Layout.actualGap))
        Text(stringResource(R.string.current, format.degrees(forecast.currentC), format.unit),
            style = type.bodyMedium, textAlign = TextAlign.Center)
    }
}

/** The high and low move to their own row together when they don't fit beside the condition. */
@Composable
private fun ConditionAndRange(condition: Condition?, readings: Readings, format: Formatting) {
    val hasRange = readings.highC != null && readings.lowC != null
    if (condition == null && !hasRange) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Layout.conditionRangeGap, Alignment.CenterHorizontally)) {
        condition?.let {
            Text(stringResource(it.label), style = conditionLine, textAlign = TextAlign.Center)
        }
        if (readings.highC != null && readings.lowC != null) {
            val high = format.degrees(readings.highC)
            val low = format.degrees(readings.lowC)
            val range = stringResource(R.string.range, high, low)
            Row(Modifier.clearAndSetSemantics { contentDescription = range },
                horizontalArrangement = Arrangement.spacedBy(Layout.highLowGap)) {
                Extreme(R.drawable.ic_arrow_up, high)
                Extreme(R.drawable.ic_arrow_down, low)
            }
        }
    }
}

@Composable
private fun Extreme(arrow: Int, degrees: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(arrow), contentDescription = null, Modifier.size(Layout.arrow))
        Text(stringResource(R.string.temperature, degrees), style = conditionLine)
    }
}

/** A clock whose hands show [time]. TalkBack reads the time beside it instead. */
@Composable
internal fun SmallClock(time: LocalTime, across: Dp = Layout.clock) {
    val ink = LocalContentColor.current
    Canvas(Modifier.size(across)) {
        val stroke = Layout.clockStroke.toPx()
        val radius = (size.minDimension - stroke) / 2
        drawCircle(ink, radius, style = Stroke(stroke))
        fun hand(turn: Float, length: Float) = rotate(turn * 360) {
            drawLine(ink, center, center.copy(y = center.y - radius * length), stroke, StrokeCap.Round)
        }
        hand((time.hour % 12 + time.minute / 60f) / 12, length = .45f)
        hand(time.minute / 60f, length = .65f)
    }
}

/** Each kind of advice supplies its icon, title and reason. The card stays the same. */
@Composable
private fun AdviceCard(advice: Advice, zone: ZoneId, format: Formatting) {
    val icon: Int
    val title: String
    val reason: String?
    when (advice) {
        is Advice.Jacket -> {
            icon = R.drawable.ic_checkroom
            title = stringResource(R.string.advice_jacket)
            reason = stringResource(R.string.advice_jacket_reason,
                format.degrees(advice.celsius), format.time(advice.by, zone, compact = true))
        }
        is Advice.Umbrella -> {
            icon = R.drawable.ic_beach_access
            title = stringResource(R.string.advice_umbrella)
            reason = advice.from?.let {
                pluralStringResource(R.plurals.advice_umbrella_reason, format.spokenHour(it, zone),
                    format.time(it, zone, compact = true))
            }
        }
    }
    GlassCard {
        Row(horizontalArrangement = Arrangement.spacedBy(Layout.group), verticalAlignment = Alignment.CenterVertically) {
            // The sky's accent, as on the toolbar's selected tab.
            val sky = LocalSkyBackdrop.current?.sky
            Box(Modifier.size(Layout.iconCircle).background(sky?.side ?: MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                Alignment.Center) {
                Icon(painterResource(icon), contentDescription = null, Modifier.size(Layout.symbol),
                    tint = sky?.foreground ?: MaterialTheme.colorScheme.onSecondaryContainer)
            }
            Column(Modifier.weight(1f)) {
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                reason?.let { Text(it, color = secondaryContentColor, style = MaterialTheme.typography.bodyMedium) }
            }
        }
    }
}

@Composable
private fun Hourly(readings: Readings, zone: ZoneId, format: Formatting) {
    val type = MaterialTheme.typography
    val hours = readings.hours
    val trend = hourlyTrend(readings.nowC, hours.map { it.celsius })
    GlassCard {
        val secondary = secondaryContentColor
        if (trend != null) {
            Text(pluralStringResource(trend.change.title, hours.size, format.degrees(trend.celsius), hours.size),
                Modifier.semantics { heading() }, style = type.titleMedium)
        }
        val temperatures = hours.map { (_, celsius) ->
            celsius?.let { stringResource(R.string.temperature, format.degrees(it)) } ?: stringResource(R.string.missing)
        }
        val times = hours.map { format.time(it.hour.time, zone, compact = true) }
        // The path above says which half of the day it is. TalkBack still reads AM and PM.
        val shownTimes = hours.map { format.bareHour(it.hour.time, zone) }
        val stretches = remember(hours) { stretches(hours.map { it.hour.likelyCondition }) }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val measurer = rememberTextMeasurer()
            // The digits are centered over the icon and the hour, and the degree sign hangs outside.
            // A minus sign already balances it.
            val degree = measurer.measure("°", type.titleMedium, maxLines = 1).size.width
            fun hang(celsius: Double?) = if (celsius == null || !format.degrees(celsius).first().isDigit()) 0 else degree
            // Equal columns that fill the card, or scroll when the text needs more room.
            val column = with(LocalDensity.current) {
                val widest = maxOf(
                    temperatures.indices.maxOf {
                        measurer.measure(temperatures[it], type.titleMedium, maxLines = 1).size.width + hang(hours[it].celsius)
                    },
                    shownTimes.maxOf { measurer.measure(it, type.labelMedium, maxLines = 1).size.width },
                ) + Layout.space.roundToPx()
                maxOf(constraints.maxWidth / hours.size, widest).toDp()
            }
            val width = maxWidth
            val scroll = rememberScrollState()
            Box(Modifier.horizontalScroll(scroll)) {
                Column(Modifier.clearAndSetSemantics {}, verticalArrangement = Arrangement.spacedBy(Layout.tight)) {
                    Row { temperatures.forEachIndexed { index, it ->
                        InColumn(column) {
                            Text(it, Modifier.padding(start = with(LocalDensity.current) { hang(hours[index].celsius).toDp() }),
                                maxLines = 1, softWrap = false, style = type.titleMedium)
                        }
                    } }
                    Weather(stretches, column, hours.size, seen = width, scroll)
                    Row { shownTimes.forEach {
                        InColumn(column) { Text(it, color = secondary, maxLines = 1, softWrap = false, style = type.labelMedium) }
                    } }
                }
                // What TalkBack reads: an hour at a time, even where the icon is shared.
                Row(Modifier.matchParentSize()) {
                    hours.forEachIndexed { index, (hour, _) ->
                        val sky = hour.likelyCondition?.let { stringResource(it.label) }
                        Box(Modifier.width(column).fillMaxHeight().semantics {
                            this[SemanticsProperties.Text] =
                                listOfNotNull(temperatures[index], sky, times[index]).map(::AnnotatedString)
                        })
                    }
                }
            }
        }
    }
}

@Composable
private fun InColumn(width: Dp, content: @Composable () -> Unit) =
    Box(Modifier.width(width), Alignment.Center) { content() }

internal enum class Change { Drop, Rise, Steady }

/** What the hourly title says: the change and the temperature it names. */
internal data class Trend(val change: Change, val celsius: Double)

// A smaller change than this reads as steady.
private const val trendStepC = 2.0

/** The larger of the drop and the rise from now. Null when no hour has a temperature. */
internal fun hourlyTrend(nowC: Double?, hours: List<Double?>): Trend? {
    val ahead = hours.filterNotNull()
    if (ahead.isEmpty()) return null
    val now = nowC ?: ahead.first()
    val drop = now - ahead.min()
    val rise = ahead.max() - now
    return when {
        maxOf(drop, rise) < trendStepC -> Trend(Change.Steady, now)
        drop >= rise -> Trend(Change.Drop, ahead.min())
        else -> Trend(Change.Rise, ahead.max())
    }
}

internal val Change.title get() = when (this) {
    Change.Drop -> R.plurals.hourly_drop
    Change.Rise -> R.plurals.hourly_rise
    Change.Steady -> R.plurals.hourly_steady
}

internal val Condition.label get() = when (this) {
    Condition.Sunny -> R.string.sunny
    Condition.ClearNight -> R.string.clear
    Condition.Cloudy -> R.string.cloudy
    Condition.PartlyCloudy -> R.string.partly
    Condition.Rain -> R.string.rain
    Condition.Storm -> R.string.storm
    Condition.Snow -> R.string.snow
    Condition.Fog -> R.string.fog
}

internal val Condition.selectedIcon get() = when (this) {
    Condition.Sunny -> R.drawable.ic_sunny_filled
    Condition.ClearNight -> R.drawable.ic_dark_mode_filled
    Condition.PartlyCloudy -> R.drawable.ic_partly_cloudy_day_filled
    Condition.Rain -> R.drawable.ic_rainy_filled
    Condition.Cloudy -> R.drawable.ic_cloudy_filled
    Condition.Storm -> R.drawable.ic_storm_filled
    Condition.Snow -> R.drawable.ic_snowy_filled
    Condition.Fog -> R.drawable.ic_foggy_filled
}

internal val Condition.icon get() = when (this) {
    Condition.Sunny -> R.drawable.ic_sunny
    Condition.ClearNight -> R.drawable.ic_dark_mode
    Condition.Cloudy -> R.drawable.ic_cloudy
    Condition.PartlyCloudy -> R.drawable.ic_partly_cloudy_day
    Condition.Rain -> R.drawable.ic_rainy
    Condition.Storm -> R.drawable.ic_storm
    Condition.Snow -> R.drawable.ic_snowy
    Condition.Fog -> R.drawable.ic_foggy
}
