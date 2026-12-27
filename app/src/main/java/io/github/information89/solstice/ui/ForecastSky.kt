package io.github.information89.solstice.ui

import android.graphics.Bitmap
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import io.github.information89.solstice.weather.Condition
import io.github.information89.solstice.weather.Phase
import kotlin.random.Random

// One shared 64 KiB tile at physical pixel resolution. Never regenerate on scroll.
private val grain by lazy {
    val side = 128
    val random = Random(17)
    val pixels = IntArray(side * side) {
        val tone = if (random.nextBoolean()) 0x00ffffff else 0
        (random.nextInt(18) shl 24) or tone
    }
    val tile = Bitmap.createBitmap(pixels, side, side, Bitmap.Config.ARGB_8888)
    ShaderBrush(ImageShader(tile.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
}

internal class ForecastLightMotion(
    val offsetDp: () -> Float,
    val intensity: () -> Float,
    val radius: () -> Float = { 1f },
)

internal class ForecastPullVisuals(
    val modifier: Modifier,
    val pageOffsetDp: () -> Float,
    val light: ForecastLightMotion,
)

internal fun Modifier.forecastSky(sky: Sky, phase: Phase, condition: Condition?) = drawWithCache {
    val base = Brush.verticalGradient(sky.stops)
    val field = glow(sky, phase, size.width, size.height, 0f)
    val texture = grain
    onDrawBehind {
        drawRect(base)
        drawRect(field, alpha = glowStrength(condition))
        drawRect(texture, alpha = grainStrength(phase))
    }
}

internal fun Modifier.forecastSkyBackdrop(sky: Sky, phase: Phase) = drawWithCache {
    val base = Brush.verticalGradient(sky.stops)
    val texture = grain
    onDrawWithContent {
        drawRect(base)
        drawContent()
        drawRect(texture, alpha = grainStrength(phase))
    }
}

internal fun Modifier.forecastSkyLight(
    sky: Sky,
    phase: Phase,
    condition: Condition?,
    motion: ForecastLightMotion,
): Modifier = layout { measurable, constraints ->
    // Draw above the viewport so the moving glow has no visible top edge.
    val overscan = RefreshMotion.lightLimit.dp.roundToPx()
    val light = measurable.measure(constraints.copy(
        minHeight = constraints.maxHeight + overscan,
        maxHeight = constraints.maxHeight + overscan,
    ))
    layout(light.width, constraints.maxHeight) { light.place(0, -overscan) }
}.graphicsLayer {
    compositingStrategy = CompositingStrategy.ModulateAlpha
    val center = glowCenter(phase)
    val overscan = RefreshMotion.lightLimit.dp.roundToPx()
    val glowY = overscan + (size.height - overscan) * center.y
    transformOrigin = TransformOrigin(center.x, if (size.height > 0) glowY / size.height else center.y)
    translationY = motion.offsetDp().dp.toPx()
    alpha = motion.intensity()
    val scale = motion.radius()
    scaleX = scale
    scaleY = scale
}.drawWithCache {
    val overscan = RefreshMotion.lightLimit.dp.roundToPx().toFloat()
    val field = glow(sky, phase, size.width, size.height - overscan, overscan)
    val strength = glowStrength(condition)
    onDrawBehind { drawRect(field, alpha = strength) }
}

private fun glow(sky: Sky, phase: Phase, width: Float, height: Float, overhang: Float): Brush {
    val center = glowCenter(phase)
    val light = if (darkSky(phase)) sky.stops[1] else sky.stops.last()
    return Brush.radialGradient(
        0f to light, .28f to light.copy(alpha = .94f), 1f to light.copy(alpha = 0f),
        center = Offset(width * center.x, overhang + height * center.y),
        radius = (minOf(width, height) * 1.12f).coerceAtLeast(1f),
    )
}

// Art direction for the fixed snapshots, independent of device time.
private fun glowCenter(phase: Phase) = when (phase) {
    Phase.Sunrise -> Offset(.12f, .55f)
    Phase.Sunset -> Offset(.88f, .55f)
    Phase.Day -> Offset(.78f, .29f)
    Phase.Twilight, Phase.Night -> Offset(.46f, .24f)
}

private fun glowStrength(condition: Condition?) = when (condition) {
    Condition.Cloudy, Condition.Rain -> .28f
    Condition.PartlyCloudy -> .56f
    else -> 1f
}

private fun darkSky(phase: Phase) = phase == Phase.Night || phase == Phase.Twilight

private fun grainStrength(phase: Phase) = if (darkSky(phase)) .65f else 1f
