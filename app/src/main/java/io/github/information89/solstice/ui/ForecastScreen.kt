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
import androidx.core.view.WindowCompat
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.*

@Composable
fun ForecastScreen(
    place: Place,
    forecast: Forecast?,
    visiting: Boolean = false,
    toolbar: @Composable () -> Unit = {},
) {
    val sky = forecast?.takeIf { it.valid != null }?.phase?.let(skies::get)
    val colors = MaterialTheme.colorScheme
    val background = sky?.let { Modifier.background(Brush.verticalGradient(it.stops)) }
        ?: Modifier.background(colors.surface)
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
            Text(stringResource(label), Modifier.padding(vertical = Layout.gap), style = MaterialTheme.typography.labelLarge)
            key(place.id) {
                ForecastBody(place, forecast, visiting, Modifier.weight(1f))
            }
            toolbar()
        }
    }
}

@Composable
private fun ForecastBody(place: Place, forecast: Forecast?, visiting: Boolean, modifier: Modifier) {
    val format = formatting()
    val type = MaterialTheme.typography
    Column(
        modifier.widthIn(max = Layout.maxWidth).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = Layout.gutter, vertical = Layout.gap),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Layout.tight),
    ) {
        if (visiting) Text(stringResource(R.string.visiting), style = type.titleMedium)
        Text(place.name, Modifier.semantics { heading() }, style = type.headlineLarge, textAlign = TextAlign.Center)
        val time = forecast?.valid
        if (forecast == null || time == null) {
            Text(place.region)
            Text(stringResource(R.string.unavailable), Modifier.padding(Layout.section), textAlign = TextAlign.Center)
            return@Column
        }
        Text(stringResource(R.string.place_time, place.region, format.time(time, place.zone)),
            textAlign = TextAlign.Center, style = type.bodyLarge)
        Spacer(Modifier.height(Layout.gap))
        TemperaturePath(forecast, format)
        val feels = forecast.apparentC?.let { stringResource(R.string.feels, format.degrees(it), format.unit) }
            ?: stringResource(R.string.no_apparent, format.unit)
        Text(feels, style = type.headlineSmall, textAlign = TextAlign.Center)
        forecast.condition?.let {
            Text(stringResource(it.label), style = type.titleLarge, textAlign = TextAlign.Center)
        }
        if (forecast.highC != null && forecast.lowC != null) {
            Text(stringResource(R.string.range, format.degrees(forecast.highC), format.degrees(forecast.lowC)),
                style = type.bodyLarge, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(Layout.section))
        Hourly(forecast, format)
    }
}

@Composable
private fun TemperaturePath(forecast: Forecast, format: Formatting) {
    val ink = LocalContentColor.current
    val phase = forecast.phase
    val arc = if (phase == null) Modifier else Modifier.drawBehind {
        val edge = Layout.symbol.toPx() / 2
        val base = size.height * .78f
        val path = Path().apply {
            moveTo(edge, base)
            cubicTo(size.width * .15f, -base / 4, size.width * .85f, -base / 4, size.width - edge, base)
        }
        val gap = Layout.symbol.toPx() * .7f
        fun drawArcSegment(left: Float, right: Float) {
            clipRect(left = left, right = right) {
                drawPath(path, ink.copy(alpha = .55f), style = Stroke(1.5.dp.toPx()))
            }
        }
        drawArcSegment(0f, center.x - gap)
        drawArcSegment(center.x + gap, size.width)
        drawCircle(ink, 3.dp.toPx(), Offset(size.width - edge, base))
        drawCircle(ink, 3.dp.toPx(), Offset(edge, base))
    }
    Box(Modifier.fillMaxWidth().heightIn(min = Layout.orbit).then(arc), contentAlignment = Alignment.Center) {
        phase?.let {
            val night = phase == Phase.Night || phase == Phase.Twilight
            val icon = if (night) R.drawable.ic_dark_mode else R.drawable.ic_sunny
            Icon(painterResource(icon), null, Modifier.align(Alignment.TopCenter).size(Layout.symbol))
        }
        val value = forecast.currentC
        if (value == null) {
            Text(stringResource(R.string.missing))
        } else {
            val degrees = format.degrees(value)
            val description = stringResource(R.string.current, degrees, format.unit)
            BasicText(stringResource(R.string.temperature, degrees), style = hero.copy(color = ink),
                maxLines = 1, autoSize = TextAutoSize.StepBased(36.sp, hero.fontSize),
                modifier = Modifier.padding(horizontal = Layout.section).padding(top = Layout.section).clearAndSetSemantics { contentDescription = description })
        }
    }
}

@Composable
private fun Hourly(forecast: Forecast, format: Formatting) {
    val hours = forecast.upcoming()
    val type = MaterialTheme.typography
    if (hours.isEmpty() && forecast.outlook == null) return
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = Layout.cardAlpha),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(Modifier.fillMaxWidth().padding(vertical = Layout.gutter),
            verticalArrangement = Arrangement.spacedBy(Layout.gap)) {
            if (hours.isNotEmpty()) {
                Text(stringResource(R.string.next), Modifier.padding(horizontal = Layout.gutter).semantics { heading() },
                    style = type.titleMedium)
                BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = Layout.gap)) {
                    val width = maxWidth
                    Row(Modifier.horizontalScroll(rememberScrollState()).widthIn(min = width),
                        horizontalArrangement = Arrangement.SpaceEvenly) {
                        hours.forEach { hour ->
                            Column(Modifier.widthIn(min = Layout.hourWidth).padding(horizontal = Layout.tight)
                                .semantics(mergeDescendants = true) {},
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(Layout.tight)) {
                                Text(format.time(hour.time, forecast.place.zone, compact = true), style = type.labelMedium)
                                val condition = hour.condition
                                if (condition != null) {
                                    Icon(painterResource(condition.icon), stringResource(condition.label), Modifier.size(Layout.symbol))
                                } else Spacer(Modifier.size(Layout.symbol))
                                Text(hour.temperatureC?.let { stringResource(R.string.temperature, format.degrees(it)) }
                                    ?: stringResource(R.string.missing), style = type.titleMedium)
                            }
                        }
                    }
                }
            }
            forecast.outlook?.let {
                HorizontalDivider(Modifier.padding(horizontal = Layout.gutter))
                Text(stringResource(it.label), Modifier.padding(horizontal = Layout.gutter), style = type.bodyLarge)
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
