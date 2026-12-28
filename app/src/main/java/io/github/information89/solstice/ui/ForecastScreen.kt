package io.github.information89.solstice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.core.view.WindowCompat
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import java.time.ZoneId
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.*

@Composable
fun ForecastScreen(
    place: Place,
    forecast: Forecast?,
    visiting: Boolean = false,
    deviceZone: ZoneId = ZoneId.systemDefault(),
    toolbar: @Composable () -> Unit = {},
) {
    val sky = remember(forecast) { forecast?.let(::resolveSky) }
    val skyImage = remember { SkyImage() }
    val colors = MaterialTheme.colorScheme
    val background = if (sky != null) {
        Modifier.forecastSky(sky, skyImage)
    } else Modifier.background(colors.surface)
    val view = LocalView.current
    val activity = LocalActivity.current
    if (activity != null) SideEffect {
        val darkIcons = (sky?.foreground ?: colors.onSurface).luminance() < .5f
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = darkIcons
            isAppearanceLightNavigationBars = darkIcons
        }
    }
    Surface(contentColor = sky?.foreground ?: colors.onSurface) {
        Column(
            background.fillMaxSize().safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val label = if (forecast?.freshness == Freshness.Stale) R.string.stale else R.string.sample
            Text(stringResource(label), Modifier.padding(top = Layout.sampleGap), style = MaterialTheme.typography.labelLarge)
            key(place.id) {
                CompositionLocalProvider(LocalSkyBackdrop provides sky?.let { SkyBackdrop(it, skyImage) }) {
                    ForecastBody(place, forecast, visiting, deviceZone, Modifier.weight(1f))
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
    visiting: Boolean,
    deviceZone: ZoneId,
    modifier: Modifier,
) {
    val format = formatting()
    val type = MaterialTheme.typography
    Column(
        modifier.widthIn(max = Layout.readingMaxWidth).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(start = Layout.gutter, end = Layout.gutter, bottom = Layout.space),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val time = forecast?.valid
        val clock = time?.let { instant ->
            format.signedOffset(visitOffsetMinutes(instant, place.zone, deviceZone))?.let { offset ->
                stringResource(R.string.visit_time, format.time(instant, place.zone), offset)
            }
        }
        if (visiting || clock != null) {
            Spacer(Modifier.height(Layout.visitingGap))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Layout.space, Alignment.CenterHorizontally),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                if (visiting) Text(stringResource(R.string.visiting), style = type.titleMedium)
                clock?.let { Text(it, style = type.titleMedium, textAlign = TextAlign.Center) }
            }
        }
        Spacer(Modifier.height(Layout.placeGap))
        Text(place.name, Modifier.semantics { heading() }, style = type.headlineLarge, textAlign = TextAlign.Center)
        val region = place.region.takeUnless { it.isBlank() || it.equals(place.name, ignoreCase = true) }
        region?.let {
            Spacer(Modifier.height(Layout.regionGap))
            Text(it, textAlign = TextAlign.Center, style = type.bodyLarge)
        }
        if (forecast == null || time == null) {
            Text(stringResource(R.string.unavailable), Modifier.padding(Layout.section), textAlign = TextAlign.Center)
            return@Column
        }
        Spacer(Modifier.height(Layout.feelsGap))
        TemperatureHero(forecast, format)
        if (forecast.highC != null && forecast.lowC != null) {
            Spacer(Modifier.height(Layout.rangeGap))
            val high = format.degrees(forecast.highC)
            val low = format.degrees(forecast.lowC)
            val range = stringResource(R.string.range, high, low)
            Row(Modifier.clearAndSetSemantics { contentDescription = range },
                horizontalArrangement = Arrangement.spacedBy(Layout.highLowGap)) {
                Text(stringResource(R.string.daily_high, high), style = type.bodyLarge)
                Text(stringResource(R.string.daily_low, low), style = type.bodyLarge)
            }
        }
        forecast.sun?.let { sun ->
            Spacer(Modifier.height(Layout.pathGap))
            SkyPath(night = !sun.day)
        }
        val hours = forecast.upcoming()
        val trend = hourlyTrend(forecast.currentC, hours)
        // A summary never repeats a card: a rise title already says it will warm up.
        val outlook = forecast.outlook.takeUnless { it == Outlook.Warming && trend?.change == Change.Rise }
        outlook?.summaryLabel?.let {
            Spacer(Modifier.height(Layout.summaryGap))
            Text(stringResource(it), style = type.bodyLarge, textAlign = TextAlign.Center)
        }
        if (hours.isNotEmpty()) {
            Spacer(Modifier.height(Layout.cardsGap))
            Hourly(hours, trend, forecast.place.zone, format)
        }
    }
}

@Composable
private fun TemperatureHero(forecast: Forecast, format: Formatting) {
    val type = MaterialTheme.typography
    val apparent = forecast.apparentC != null
    val value = forecast.apparentC ?: forecast.currentC
    if (value == null) {
        Text(stringResource(R.string.missing))
    } else {
        val degrees = format.degrees(value)
        val description = stringResource(
            if (apparent) R.string.feels else R.string.current, degrees, format.unit,
        )
        Column(
            Modifier.clearAndSetSemantics { contentDescription = description },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(if (apparent) R.string.feels_label else R.string.actual_label),
                style = type.titleMedium, textAlign = TextAlign.Center)
            BasicText(stringResource(R.string.temperature, degrees),
                style = hero.copy(color = LocalContentColor.current),
                maxLines = 1, autoSize = TextAutoSize.StepBased(heroMinSize, hero.fontSize))
        }
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Layout.actualConditionGap, Alignment.CenterHorizontally),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (apparent && forecast.currentC != null) {
            Text(stringResource(R.string.current, format.degrees(forecast.currentC), format.unit),
                style = type.titleMedium, textAlign = TextAlign.Center)
        }
        forecast.condition?.let {
            Text(stringResource(it.label), style = type.titleMedium, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SkyPath(night: Boolean) {
    val ink = LocalContentColor.current
    // A low 5:1 silhouette. Bound the height independently on wide windows.
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val height = (maxWidth / Layout.pathAspect).coerceIn(Layout.orbitMin, Layout.orbitMax)
        SkyCurve(height, ink, night)
    }
}

@Composable
private fun SkyCurve(height: Dp, ink: Color, night: Boolean) {
    Box(Modifier.fillMaxWidth().height(height).drawBehind {
        val w = size.width
        val base = size.height - Layout.pathStroke.toPx()
        val peak = Layout.tight.toPx()
        val curve = Path().apply {
            moveTo(0f, base)
            lineTo(w * .12f, base)
            cubicTo(w * .27f, base, w * .36f, peak, center.x, peak)
            cubicTo(w * .64f, peak, w * .73f, base, w * .88f, base)
            lineTo(w, base)
        }
        drawLine(ink.copy(alpha = .24f), Offset(0f, base), Offset(w, base),
            strokeWidth = Layout.horizonStroke.toPx())
        drawPath(curve, ink.copy(alpha = .55f), style = Stroke(Layout.pathStroke.toPx()))
        curve.close()
        drawPath(curve, Brush.verticalGradient(listOf(ink.copy(alpha = .12f), ink.copy(alpha = 0f))))
    }, contentAlignment = Alignment.Center) {
        Icon(painterResource(if (night) R.drawable.ic_dark_mode else R.drawable.ic_sunny),
            null, Modifier.size(Layout.symbol))
    }
}

@Composable
private fun Hourly(hours: List<Hour>, trend: Trend?, zone: ZoneId, format: Formatting) {
    val type = MaterialTheme.typography
    GlassCard {
        val secondary = secondaryContentColor
        if (trend != null) {
            Text(pluralStringResource(trend.change.title, hours.size, format.degrees(trend.celsius), hours.size),
                Modifier.semantics { heading() }, style = type.titleMedium)
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // Round each share down to a whole pixel so the last reading fits.
            val share = with(LocalDensity.current) {
                val gaps = Layout.tight.roundToPx() * (hours.size - 1)
                ((constraints.maxWidth - gaps).coerceAtLeast(0) / hours.size).toDp()
            }
            val width = maxWidth
            Row(Modifier.horizontalScroll(rememberScrollState()).widthIn(min = width),
                horizontalArrangement = Arrangement.spacedBy(Layout.tight, Alignment.CenterHorizontally)) {
                hours.forEach { hour ->
                    Column(Modifier.widthIn(min = share)
                        .semantics(mergeDescendants = true) {},
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Layout.tight)) {
                        Text(hour.temperatureC?.let { stringResource(R.string.temperature, format.degrees(it)) }
                            ?: stringResource(R.string.missing), style = type.titleMedium)
                        val condition = hour.condition
                        if (condition != null) {
                            Icon(painterResource(condition.icon), stringResource(condition.label), Modifier.size(Layout.symbol))
                        } else Spacer(Modifier.size(Layout.symbol))
                        Text(format.time(hour.time, zone, compact = true), color = secondary, style = type.labelMedium)
                    }
                }
            }
        }
    }
}

internal enum class Change { Drop, Rise, Steady }

/** What the hourly title says: the change and the temperature it names. */
internal data class Trend(val change: Change, val celsius: Double)

// A smaller change than this reads as steady.
private const val trendStepC = 2.0

/** The larger of the drop and the rise from now. Null when no hour has a temperature. */
internal fun hourlyTrend(currentC: Double?, hours: List<Hour>): Trend? {
    val ahead = hours.mapNotNull { it.temperatureC }
    if (ahead.isEmpty()) return null
    val now = currentC ?: ahead.first()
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

private val Condition.label get() = when (this) {
    Condition.Sunny -> R.string.sunny
    Condition.ClearNight -> R.string.clear
    Condition.Cloudy -> R.string.cloudy
    Condition.PartlyCloudy -> R.string.partly
    Condition.Rain -> R.string.rain
    Condition.Storm -> R.string.storm
    Condition.Snow -> R.string.snow
    Condition.Fog -> R.string.fog
}

private val Condition.icon get() = when (this) {
    Condition.Sunny -> R.drawable.ic_sunny
    Condition.ClearNight -> R.drawable.ic_dark_mode
    Condition.Cloudy -> R.drawable.ic_cloudy
    Condition.PartlyCloudy -> R.drawable.ic_partly_cloudy_day
    Condition.Rain -> R.drawable.ic_rainy
    Condition.Storm, Condition.Snow, Condition.Fog -> R.drawable.ic_cloudy
}

private val Outlook.summaryLabel get() = when (this) {
    Outlook.Cooling -> R.string.cooling
    Outlook.Showers -> R.string.showers
    Outlook.Steady -> null
    Outlook.Warming -> R.string.warming
}
