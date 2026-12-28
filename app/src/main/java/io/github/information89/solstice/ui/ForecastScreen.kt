package io.github.information89.solstice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import java.time.ZoneId
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.*

@Composable
internal fun ForecastScreen(
    place: Place,
    forecast: Forecast?,
    visiting: Boolean = false,
    pull: ForecastPullVisuals? = null,
    toolbar: @Composable () -> Unit = {},
) {
    val phase = forecast?.takeIf { it.valid != null }?.phase
    val sky = phase?.let(skies::get)
    val colors = MaterialTheme.colorScheme
    val movingLight = pull?.light
    val background = if (sky == null) {
        Modifier.background(colors.surface)
    } else if (movingLight == null) {
        Modifier.forecastSky(sky, phase, forecast.condition)
    } else Modifier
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
        Box(Modifier.fillMaxSize().then(background)) {
            if (sky != null && movingLight != null) {
                Box(Modifier.matchParentSize().forecastSkyBackdrop(sky, phase)) {
                    Box(Modifier.matchParentSize().forecastSkyLight(sky, phase, forecast.condition, movingLight))
                }
            }
            Column(
                Modifier.fillMaxSize().safeDrawingPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val label = if (forecast?.freshness == Freshness.Stale) R.string.stale else R.string.sample
                Text(stringResource(label), Modifier.padding(vertical = Layout.space), style = MaterialTheme.typography.labelLarge)
                key(place.id) {
                    val gesture = if (pull == null) Modifier else Modifier.clipToBounds().then(pull.modifier)
                    Box(Modifier.weight(1f).fillMaxWidth().then(gesture),
                        contentAlignment = Alignment.TopCenter) {
                        val foreground = if (pull == null) Modifier else Modifier.graphicsLayer {
                            translationY = pull.pageOffsetDp().dp.toPx()
                        }
                        ForecastBody(place, forecast, visiting, foreground.fillMaxHeight())
                    }
                }
                toolbar()
            }
        }
    }
}

@Composable
private fun ForecastBody(place: Place, forecast: Forecast?, visiting: Boolean, modifier: Modifier) {
    val format = formatting()
    val type = MaterialTheme.typography
    Column(
        modifier.widthIn(max = Layout.maxWidth).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = Layout.gutter, vertical = Layout.space),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val time = forecast?.valid
        val offset = time?.let {
            format.signedOffset(visitOffsetMinutes(it, place.zone, ZoneId.systemDefault()))
        }
        val showClock = visiting || offset != null
        if (showClock) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Layout.space, Alignment.CenterHorizontally),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                if (visiting) Text(stringResource(R.string.visiting), style = type.titleMedium)
                if (time != null) {
                    val clock = format.time(time, place.zone)
                    Text(if (offset == null) clock else stringResource(R.string.visit_time, clock, offset),
                        style = type.titleMedium, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(Layout.space))
        }
        Text(place.name, Modifier.semantics { heading() }, style = type.headlineLarge, textAlign = TextAlign.Center)
        if (forecast == null || time == null) {
            Text(place.region)
            Text(stringResource(R.string.unavailable), Modifier.padding(Layout.section), textAlign = TextAlign.Center)
            return@Column
        }
        val region = place.region.takeUnless { it.isBlank() || it.equals(place.name, ignoreCase = true) }
        if (!showClock || region != null) {
            Spacer(Modifier.height(Layout.tight))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Layout.space, Alignment.CenterHorizontally)) {
                region?.let { Text(it, textAlign = TextAlign.Center, style = type.bodyLarge) }
                if (!showClock) {
                    Text(stringResource(R.string.place_time, format.time(time, place.zone)),
                        textAlign = TextAlign.Center, style = type.bodyLarge)
                }
            }
        }
        Spacer(Modifier.height(Layout.group))
        TemperatureHero(forecast, format)
        if (forecast.highC != null && forecast.lowC != null) {
            Spacer(Modifier.height(Layout.tight))
            val high = format.degrees(forecast.highC)
            val low = format.degrees(forecast.lowC)
            val range = stringResource(R.string.range, high, low)
            Row(Modifier.clearAndSetSemantics { contentDescription = range },
                horizontalArrangement = Arrangement.spacedBy(Layout.space)) {
                Text(stringResource(R.string.daily_high, high), style = type.bodyLarge)
                Text(stringResource(R.string.daily_low, low), style = type.bodyLarge)
            }
        }
        forecast.phase?.let { phase ->
            Spacer(Modifier.height(Layout.group))
            SkyPath(phase)
        }
        Spacer(Modifier.height(Layout.group))
        Hourly(forecast, format)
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
                maxLines = 1, autoSize = TextAutoSize.StepBased(type.displaySmall.fontSize, hero.fontSize))
        }
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Layout.group, Alignment.CenterHorizontally),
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
private fun SkyPath(phase: Phase) {
    val ink = LocalContentColor.current
    val night = phase == Phase.Night || phase == Phase.Twilight
    // A low 5:1 silhouette. Bound the height independently on wide windows.
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val height = (maxWidth / 5).coerceIn(Layout.orbitMin, Layout.orbitMax)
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
            strokeWidth = Layout.pathStroke.toPx() / 2)
        drawPath(curve, ink.copy(alpha = .55f), style = Stroke(Layout.pathStroke.toPx()))
        curve.close()
        drawPath(curve, Brush.verticalGradient(listOf(ink.copy(alpha = .12f), ink.copy(alpha = 0f))))
    }, contentAlignment = Alignment.Center) {
        Icon(painterResource(if (night) R.drawable.ic_dark_mode else R.drawable.ic_sunny),
            null, Modifier.size(Layout.symbol))
    }
}

@Composable
private fun Hourly(forecast: Forecast, format: Formatting) {
    val hours = forecast.upcoming()
    val type = MaterialTheme.typography
    if (hours.isEmpty() && forecast.outlook == null) return
    val colors = MaterialTheme.colorScheme
    val night = forecast.phase == Phase.Night || forecast.phase == Phase.Twilight
    val invert = night && colors.surface.luminance() > colors.inverseSurface.luminance()
    val container = if (invert) colors.inverseSurface else colors.surfaceContainerHigh
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = if (invert) colors.inverseOnSurface else colors.onSurface,
    ) {
        Column(Modifier.fillMaxWidth().padding(Layout.cardInset),
            verticalArrangement = Arrangement.spacedBy(Layout.space)) {
            if (hours.isNotEmpty()) {
                Text(stringResource(R.string.next), Modifier.semantics { heading() },
                    style = type.titleMedium)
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
                                Text(format.time(hour.time, forecast.place.zone, compact = true), style = type.labelMedium)
                            }
                        }
                    }
                }
            }
            forecast.outlook?.let {
                HorizontalDivider()
                Text(stringResource(it.label), style = type.bodyLarge)
            }
        }
    }
}

private val Condition.label get() = when (this) {
    Condition.Sunny -> R.string.sunny
    Condition.ClearNight -> R.string.clear
    Condition.Cloudy -> R.string.cloudy
    Condition.PartlyCloudy -> R.string.partly
    Condition.Rain -> R.string.rain
}

private val Condition.icon get() = when (this) {
    Condition.Sunny -> R.drawable.ic_sunny
    Condition.ClearNight -> R.drawable.ic_dark_mode
    Condition.Cloudy -> R.drawable.ic_cloudy
    Condition.PartlyCloudy -> R.drawable.ic_partly_cloudy_day
    Condition.Rain -> R.drawable.ic_rainy
}

private val Outlook.label get() = when (this) {
    Outlook.Cooling -> R.string.cooling
    Outlook.Showers -> R.string.showers
    Outlook.Steady -> R.string.steady
    Outlook.Warming -> R.string.warming
}
