package io.github.information89.solstice.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.Layout as CustomLayout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.Forecast
import io.github.information89.solstice.weather.SunPath
import io.github.information89.solstice.weather.sunPosition
import java.time.Duration
import java.time.Instant
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// Straight lines in the curve.
private const val curveSteps = 100
// The sun's center at sunrise and sunset, in degrees. Air bends its light, and it shows by its upper edge.
private const val horizon = -.833

/**
 * How high the sun is above the horizon along [path], or how low it is below at night, at evenly spaced
 * times. It's the sine of the angle, as for the sky's light, so 1 is straight overhead and winter days
 * are lower. An equinox day at the equator when the place is unknown.
 */
internal fun pathHeights(path: SunPath, latitude: Double?, longitude: Double?): List<Float> {
    val length = Duration.between(path.start, path.end).toMillis()
    return List(curveSteps + 1) { step ->
        val share = step.toDouble() / curveSteps
        val height = if (latitude == null || longitude == null) sin(PI * share) else {
            val at = path.start.plusMillis((length * share).toLong())
            val above = sin(Math.toRadians(sunPosition(at, latitude, longitude).elevation)) - sin(Math.toRadians(horizon))
            if (path.day) above else -above
        }
        height.toFloat().coerceIn(0f, 1f)
    }
}

/** The height at [x], from 0 to 1, between the two nearest of [heights]. */
internal fun heightAt(heights: List<Float>, x: Float): Float {
    val at = x.coerceIn(0f, 1f) * heights.lastIndex
    val before = at.toInt().coerceAtMost(heights.lastIndex - 1)
    return lerp(heights[before], heights[before + 1], at - before)
}

internal enum class UvLevel(val label: Int) {
    Low(R.string.uv_low), Moderate(R.string.uv_moderate), High(R.string.uv_high), VeryHigh(R.string.uv_very_high)
}

internal enum class MoonName(val label: Int) {
    New(R.string.moon_new), WaxingCrescent(R.string.moon_waxing_crescent),
    FirstQuarter(R.string.moon_first_quarter), WaxingGibbous(R.string.moon_waxing_gibbous),
    Full(R.string.moon_full), WaningGibbous(R.string.moon_waning_gibbous),
    LastQuarter(R.string.moon_last_quarter), WaningCrescent(R.string.moon_waning_crescent),
}

/** What the pill between the two times says. */
internal sealed interface PathNote {
    data class Ending(val minutes: Int, val sunset: Boolean) : PathNote
    data class Uv(val index: Int, val level: UvLevel) : PathNote
    data class Moon(val name: MoonName, val light: Float) : PathNote
}

private val endingSoon = Duration.ofMinutes(60)
// Half a day either side of a main phase, as a share of the 29.53-day month.
private const val mainPhaseWindow = .5 / 29.53

/** The share of the moon's face that is lit, 0 to 1. */
private fun moonLight(phase: Double) = ((1 - cos(2 * PI * phase)) / 2).toFloat()

private fun moonName(phase: Double): MoonName {
    val quarters = phase.mod(1.0) * 4
    val nearest = quarters.roundToInt()
    // The names alternate: a main phase, then the stretch after it.
    val index = if (abs(quarters - nearest) <= mainPhaseWindow * 4) nearest % 4 * 2
        else quarters.toInt() * 2 + 1
    return MoonName.entries[index]
}

/** Null when there is nothing to say. */
internal fun pathNote(path: SunPath, at: Instant, uv: Double?, moonPhase: Double?): PathNote? {
    val left = Duration.between(at, path.end)
    if (!left.isNegative && left <= endingSoon) {
        val minutes = ((left.seconds + 59) / 60).toInt().coerceAtLeast(1)
        return PathNote.Ending(minutes, sunset = path.day)
    }
    if (!path.day) return moonPhase?.let { PathNote.Moon(moonName(it), moonLight(it)) }
    val index = uv?.roundToInt() ?: return null
    val level = when {
        index < 3 -> UvLevel.Low
        index < 6 -> UvLevel.Moderate
        index < 8 -> UvLevel.High
        else -> UvLevel.VeryHigh
    }
    return PathNote.Uv(index, level)
}

@Composable
private fun PathNote.text(format: Formatting) = when (this) {
    is PathNote.Ending ->
        stringResource(if (sunset) R.string.sunset_in else R.string.sunrise_in, format.whole(minutes))
    is PathNote.Uv -> stringResource(R.string.uv_note, format.whole(index), stringResource(level.label))
    is PathNote.Moon -> stringResource(R.string.moon_note, stringResource(name.label), format.percent(light))
}

/** The sun or moon path with its times and pill (docs/FORECAST_SCREEN.md). Read as one item. */
@Composable
internal fun SkyPath(forecast: Forecast, path: SunPath, at: Instant, format: Formatting) {
    val progress = path.progress(at)
    val zone = forecast.place.zone
    val start = format.time(path.start, zone)
    val end = format.time(path.end, zone)
    val note = pathNote(path, at, forecast.uv, forecast.moonPhase)?.text(format)
    val summary = stringResource(
        if (path.day) R.string.path_day else R.string.path_night, start, end, format.percent(progress),
    )
    val description = note?.let { stringResource(R.string.path_with_note, summary, it) } ?: summary
    // Time runs left to right in every language.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
            verticalArrangement = Arrangement.spacedBy(Layout.pathTimesGap),
        ) {
            val heights = remember(path, forecast.place) {
                pathHeights(path, forecast.place.latitude, forecast.place.longitude)
            }
            Curve(heights, progress, moonPhase = forecast.moonPhase.takeUnless { path.day },
                southern = (forecast.place.latitude ?: 0.0) < 0)
            val sunrise = R.string.sunrise
            val sunset = R.string.sunset
            Times(
                start = { PathTime(format.bareTime(path.start, zone), stringResource(if (path.day) sunrise else sunset), Alignment.Start) },
                end = { PathTime(format.bareTime(path.end, zone), stringResource(if (path.day) sunset else sunrise), Alignment.End) },
                pill = note?.let { { Pill(it) } },
            )
        }
    }
}

/** [moonPhase] is null for a plain dot. */
@Composable
private fun Curve(heights: List<Float>, progress: Float, moonPhase: Double?, southern: Boolean) {
    val ink = LocalContentColor.current
    val backdrop = LocalSkyBackdrop.current
    val gone = backdrop?.sky?.gone ?: ink
    val behind = backdrop?.sky?.base ?: MaterialTheme.colorScheme.surface
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val height = (maxWidth / Layout.pathAspect).coerceIn(Layout.pathMinHeight, Layout.pathMaxHeight)
        Spacer(Modifier.fillMaxWidth().height(height).drawWithCache {
            val radius = Layout.pathMarker.toPx() / 2
            // The marker's radius is left free above the top and below the horizon.
            val base = size.height - radius
            fun y(x: Float) = base - heightAt(heights, x) * (base - radius)
            val inset = Layout.pathInset.toPx()
            val span = size.width - 2 * inset
            fun x(share: Float) = inset + share * span
            val bend = Layout.pathBend.toPx()
            val curve = Path().apply {
                moveTo(inset - bend, base)
                val share = bend / span
                quadraticTo(inset, base, x(share), y(share))
                for (step in 1..<curveSteps) {
                    val at = step.toFloat() / curveSteps
                    if (at > share && at < 1 - share) lineTo(x(at), y(at))
                }
                lineTo(x(1 - share), y(1 - share))
                quadraticTo(x(1f), base, x(1f) + bend, base)
            }
            val area = Path().apply { addPath(curve); close() }
            val fill = Brush.verticalGradient(
                listOf(gone.copy(alpha = Layout.pathFillAlpha), gone.copy(alpha = 0f)),
                startY = radius, endY = base,
            )
            val marker = Offset(x(progress), y(progress))
            // The line fades out toward the marker on both sides.
            val fadeEnd = Layout.pathFadeEnd.toPx()
            fun faded(color: Color) = Brush.radialGradient(
                Layout.pathFadeStart / Layout.pathFadeEnd to color.copy(alpha = 0f), 1f to color,
                center = marker, radius = fadeEnd,
            )
            val aheadLine = faded(ink.copy(alpha = Layout.pathAheadAlpha))
            val goneLine = faded(gone)
            // From the curve to the screen's edge, past this column's own.
            val out = Layout.gutter.toPx()
            val fadeStart = Layout.pathFadeStart.toPx()
            fun DrawScope.tail(from: Float, to: Float, color: Color, stroke: Dp) {
                val clear = ((abs(from - marker.x) - fadeStart) / (fadeEnd - fadeStart)).coerceIn(0f, 1f)
                drawLine(
                    Brush.horizontalGradient(0f to color.copy(alpha = color.alpha * clear), 1f to color.copy(alpha = 0f),
                        startX = from, endX = to),
                    Offset(from, base), Offset(to, base), stroke.toPx(),
                )
            }
            onDrawBehind {
                drawPath(area, fill)
                tail(inset - bend, -out, gone, Layout.pathGoneStroke)
                tail(x(1f) + bend, size.width + out, ink.copy(alpha = Layout.pathAheadAlpha), Layout.pathAheadStroke)
                clipRect(left = marker.x) {
                    drawPath(curve, aheadLine,
                        style = Stroke(Layout.pathAheadStroke.toPx()))
                }
                clipRect(right = marker.x) {
                    drawPath(curve, goneLine, style = Stroke(Layout.pathGoneStroke.toPx()))
                }
                if (moonPhase == null) drawCircle(gone, radius, marker)
                else drawMoon(marker, radius, moonPhase, southern, ink, behind)
            }
        })
    }
}

private fun DrawScope.drawMoon(
    center: Offset, radius: Float, phase: Double, southern: Boolean, ink: Color, behind: Color,
) {
    // Hides the path behind the dark part.
    drawCircle(behind, radius, center)
    drawCircle(ink, radius, center, alpha = Layout.moonDarkAlpha)
    val rim = Layout.moonRim.toPx()
    drawCircle(ink, radius - rim / 2, center, alpha = Layout.moonRimAlpha, style = Stroke(rim))
    // The edge between light and dark is half an ellipse, bulging toward the lit side until half moon.
    val edge = cos(2 * PI * phase).toFloat()
    val disc = Rect(center, radius)
    val lit = Path().apply {
        arcTo(disc, -90f, 180f, true)
        arcTo(Rect(center.x - radius * abs(edge), disc.top, center.x + radius * abs(edge), disc.bottom),
            90f, if (edge > 0) -180f else 180f, false)
        close()
    }
    // Waxing is lit on the right in the north and on the left in the south.
    val right = (phase.mod(1.0) < .5) != southern
    scale(if (right) 1f else -1f, 1f, center) { drawPath(lit, ink) }
}

@Composable
private fun PathTime(time: String, label: String, alignment: Alignment.Horizontal) {
    val type = MaterialTheme.typography
    Column(horizontalAlignment = alignment) {
        Text(time, style = type.bodyLarge)
        Text(label, style = type.bodySmall)
    }
}

@Composable
private fun Pill(text: String) {
    Box(
        Modifier.heightIn(min = Layout.pillMinHeight)
            .glass(LocalSkyBackdrop.current, MaterialTheme.shapes.extraLarge)
            .padding(horizontal = Layout.pillInset, vertical = Layout.tight),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

/** The times at both ends, with the pill between them when it fits and below them when it doesn't. */
@Composable
private fun Times(
    start: @Composable () -> Unit,
    end: @Composable () -> Unit,
    pill: (@Composable () -> Unit)?,
) {
    CustomLayout(listOf(start, end, pill ?: {}), Modifier.fillMaxWidth()) { (starts, ends, pills), constraints ->
        val width = constraints.maxWidth
        val gap = Layout.pathTimesGap.roundToPx()
        val half = Constraints(maxWidth = ((width - gap) / 2).coerceAtLeast(0))
        val first = starts.single().measure(half)
        val last = ends.single().measure(half)
        val middle = pills.singleOrNull()?.measure(Constraints(maxWidth = width))
        val times = maxOf(first.height, last.height)
        // Centered on the screen, so the wider time sets the room on both sides.
        val between = middle != null && middle.width + 2 * (maxOf(first.width, last.width) + gap) <= width
        val height = when {
            middle == null -> times
            between -> maxOf(times, middle.height)
            else -> times + gap + middle.height
        }
        layout(width, height) {
            first.place(0, 0)
            last.place(width - last.width, 0)
            middle?.place((width - middle.width) / 2, if (between) (height - middle.height) / 2 else times + gap)
        }
    }
}
