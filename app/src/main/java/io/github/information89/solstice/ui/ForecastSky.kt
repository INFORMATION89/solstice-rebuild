package io.github.information89.solstice.ui

import android.graphics.Bitmap
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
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

internal fun Modifier.forecastSky(sky: Sky, phase: Phase, condition: Condition?) = drawWithCache {
    val base = Brush.verticalGradient(sky.stops)
    // Art direction for the fixed snapshots, independent of device time.
    val center = when (phase) {
        Phase.Sunrise -> Offset(.12f, .55f)
        Phase.Sunset -> Offset(.88f, .55f)
        Phase.Day -> Offset(.78f, .29f)
        Phase.Twilight, Phase.Night -> Offset(.46f, .24f)
    }
    val dark = phase == Phase.Night || phase == Phase.Twilight
    val light = if (dark) sky.stops[1] else sky.stops.last()
    val strength = when (condition) {
        Condition.Cloudy, Condition.Rain -> .28f
        Condition.PartlyCloudy -> .56f
        else -> 1f
    }
    val field = Brush.radialGradient(
        0f to light, .28f to light.copy(alpha = .94f), 1f to light.copy(alpha = 0f),
        center = Offset(size.width * center.x, size.height * center.y),
        radius = size.minDimension * 1.12f,
    )
    val texture = grain
    onDrawBehind {
        drawRect(base)
        drawRect(field, alpha = strength)
        drawRect(texture, alpha = if (dark) .65f else 1f)
    }
}
