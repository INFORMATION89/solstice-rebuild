package io.github.information89.solstice.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.ui.graphics.Paint as GraphicsPaint
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.toIntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import io.github.information89.solstice.weather.Condition
import io.github.information89.solstice.weather.Forecast
import io.github.information89.solstice.weather.SunPath
import io.github.information89.solstice.weather.sunPosition
import java.time.Instant
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

// Sun elevations in degrees, from "Time of day" in docs/BACKGROUND.md.
private const val goldenHourStart = 6.0
private const val twilightStart = -4.0
private const val nauticalStart = -6.0
private const val nightStart = -12.0

/** A sky, or a position-based mix of two that share a text color. */
internal data class SkyChoice(val from: SkyName, val to: SkyName = from, val mix: Float = 0f)

/** A light's center as shares of width and height, and its radius as a share of the width. */
internal data class Light(val x: Float, val y: Float, val color: Color, val strength: Float, val size: Float)

internal data class Sky(
    val base: Color,
    val upper: Color,
    val side: Color,
    val low: Color,
    val foreground: Color,
    /** The part of the sun or moon path already gone. */
    val gone: Color,
    val lights: List<Light>,
    /** How visible the stars are, 0 to 1. */
    val stars: Float,
    /** How far the grain has moved from its day strength to its night strength, 0 to 1. */
    val night: Float,
)

internal fun chooseSky(elevation: Double?, rising: Boolean, condition: Condition?): SkyChoice? {
    if (elevation == null || condition == null) return null
    val aboveStep = elevation > twilightStart
    fun step(day: SkyName, night: SkyName) = SkyChoice(if (aboveStep) day else night)
    return when (condition) {
        Condition.Sunny, Condition.ClearNight -> clearFamily(elevation, rising, SkyName.ClearDay, SkyName.ClearNight)
        Condition.PartlyCloudy ->
            clearFamily(elevation, rising, SkyName.PartlyCloudyDay, SkyName.PartlyCloudyNight)
        Condition.Cloudy -> step(SkyName.CloudyDay, SkyName.CloudyNight)
        Condition.Rain -> step(SkyName.RainDay, SkyName.RainNight)
        Condition.Storm -> step(SkyName.StormDay, SkyName.StormNight)
        Condition.Snow -> step(SkyName.SnowDay, SkyName.SnowNight)
        Condition.Fog -> step(SkyName.FogDay, SkyName.FogNight)
    }
}

private fun clearFamily(elevation: Double, rising: Boolean, day: SkyName, night: SkyName): SkyChoice {
    val golden = if (rising) SkyName.Sunrise else SkyName.Sunset
    fun share(start: Double, end: Double) = ((start - elevation) / (start - end)).toFloat()
    return when {
        elevation >= goldenHourStart -> SkyChoice(day)
        elevation > 0 -> SkyChoice(day, golden, share(goldenHourStart, 0.0))
        elevation > twilightStart -> SkyChoice(golden)
        elevation >= nauticalStart -> SkyChoice(SkyName.Twilight)
        elevation > nightStart -> SkyChoice(SkyName.Twilight, night, share(nauticalStart, nightStart))
        else -> SkyChoice(night)
    }
}

/** Null when the time, the place's coordinates or the weather is unknown. */
internal fun resolveSky(forecast: Forecast): Sky? {
    val at = forecast.valid ?: return null
    val latitude = forecast.place.latitude ?: return null
    val longitude = forecast.place.longitude ?: return null
    val position = sunPosition(at, latitude, longitude)
    val choice = chooseSky(position.elevation, position.rising, forecast.condition) ?: return null
    return composeSky(choice, position.elevation, position.rising, forecast.sun, at)
}

internal fun composeSky(
    choice: SkyChoice, elevation: Double, rising: Boolean, path: SunPath?, at: Instant,
): Sky {
    val (from, to, mix) = choice
    val a = from.colors
    val b = to.colors
    // A straight mix in sRGB, as in docs/SKY_PALETTES.md.
    fun blend(x: Color, y: Color) =
        Color(lerp(x.red, y.red, mix), lerp(x.green, y.green, mix), lerp(x.blue, y.blue, mix))
    val light = blend(a.light, b.light)
    val strength = lerp(a.strength, b.strength, mix)
    val size = lerp(a.lightSize, b.lightSize, mix)
    // Half the screen at the horizon, rising by half the height times the sine of the elevation.
    fun height(degrees: Double) = (.5 - .5 * sin(degrees.coerceAtLeast(0.0) * PI / 180)).toFloat()
    // The share of civil-to-nautical twilight gone, when the sun's light hands over to the moon glow.
    val handover = ((nauticalStart - elevation) / (nauticalStart - nightStart)).toFloat().coerceIn(0f, 1f)
    val lights = when {
        path == null -> listOf(Light(.5f, .5f, light, strength, size))
        path.day -> listOf(Light(path.progress(at), height(elevation), light, strength, size))
        else -> {
            // Where the sun set, or where it will rise.
            val x = if (rising) 0f else 1f
            if (handover == 0f) listOf(Light(x, .5f, light, strength, size))
            else listOf(
                Light(x, .5f, a.light, a.strength * (1 - handover), a.lightSize),
                Light(path.progress(at), height(-elevation), b.light, b.strength * handover, b.lightSize),
            )
        }
    }
    fun flag(value: Boolean) = if (value) 1f else 0f
    return Sky(
        blend(a.base, b.base), blend(a.upper, b.upper), blend(a.side, b.side), blend(a.low, b.low),
        a.ink, blend(a.gone, b.gone), lights,
        stars = lerp(flag(from == SkyName.ClearNight), flag(to == SkyName.ClearNight), mix),
        night = lerp(flag(from.night), flag(to.night), mix),
    )
}

private const val falloffStops = 16
private val falloffPositions = FloatArray(falloffStops) { it / (falloffStops - 1f) }

/**
 * The fields and lights at half size, without grain or stars. The bitmap is kept
 * until the sky or the size changes.
 */
internal class SkyImage(
    /** The part of the sky to the left of Forecast, for Outlook. */
    private val left: Boolean = false,
) {
    private var bitmap: Bitmap? = null
    private var image: ImageBitmap? = null
    private var drawn: Sky? = null
    private var width = 0
    private var height = 0
    private var lightWidth = 0f

    fun render(sky: Sky, width: Int, height: Int, maxLightWidth: Float): ImageBitmap? {
        if (width <= 0 || height <= 0) return null
        val capped = minOf(width.toFloat(), maxLightWidth)
        if (sky == drawn && width == this.width && height == this.height && capped == lightWidth) return image
        var target = bitmap
        if (target == null || width != this.width || height != this.height) {
            target = Bitmap.createBitmap((width + 1) / 2, (height + 1) / 2, Bitmap.Config.ARGB_8888)
            bitmap = target
            image = target.asImageBitmap()
        }
        drawn = sky
        this.width = width
        this.height = height
        lightWidth = capped

        val canvas = Canvas(target)
        canvas.scale(target.width / width.toFloat(), target.height / height.toFloat())
        canvas.drawColor(sky.base.toArgb())
        val w = width.toFloat()
        val h = height.toFloat()
        if (left) canvas.translate(w, 0f)
        canvas.field(sky.upper, 1f, 0f, 0f, w, h * .75f)
        canvas.field(sky.side, 1f, w, h * .5f, w, h * .5f)
        canvas.field(sky.low, 1f, 0f, h, w * 1.25f, h * .5f)
        sky.lights.forEach {
            canvas.field(it.color, it.strength, w * it.x, h * it.y, capped * it.size, capped * it.size)
        }
        return image
    }

    // An ellipse fading from its center as (1 - d²)².
    private fun Canvas.field(color: Color, strength: Float, x: Float, y: Float, rx: Float, ry: Float) {
        val colors = IntArray(falloffStops) {
            val d = falloffPositions[it]
            val fade = (1 - d * d) * (1 - d * d)
            color.copy(alpha = strength * fade).toArgb()
        }
        val paint = Paint(Paint.DITHER_FLAG)
        paint.shader = RadialGradient(0f, 0f, 1f, colors, falloffPositions, Shader.TileMode.CLAMP)
        save()
        translate(x, y)
        scale(rx, ry)
        drawRect(-1f, -1f, 1f, 1f, paint)
        restore()
    }
}

// Standard deviation of the grain, as a share of full brightness.
private const val grainDay = .03f
private const val grainNight = .06f
private const val grainSide = 256

private class Grain(val lighter: ShaderBrush, val darker: ShaderBrush)

// One tile at physical pixel resolution, split into the pixels that lighten and
// those that darken. Generated once, never on scroll.
private val grain by lazy {
    val random = Random(17)
    val tones = IntArray(grainSide * grainSide) { random.nextInt(-255, 256) }
    fun brush(pixels: IntArray) = ShaderBrush(ImageShader(
        Bitmap.createBitmap(pixels, grainSide, grainSide, Bitmap.Config.ARGB_8888).asImageBitmap(),
        TileMode.Repeated, TileMode.Repeated,
    ))
    Grain(
        brush(IntArray(tones.size) { if (tones[it] > 0) (tones[it] shl 24) or 0x00ffffff else 0 }),
        brush(IntArray(tones.size) { if (tones[it] < 0) -tones[it] shl 24 else 0 }),
    )
}

private const val starCount = 40
// The rest sit lower, inside the screen gutter.
private const val upperStarCount = 34
private const val upperStarEdge = .18f
private const val lowerStarEdge = .035f
private val starMinRadius = .5.dp
private val starMaxRadius = 1.1.dp
private const val starMinAlpha = .25f
private const val starMaxAlpha = .7f

private class Star(val x: Float, val y: Float, val size: Float, val alpha: Float)

private val stars = Random(31).let { random ->
    fun between(start: Float, end: Float) = start + random.nextFloat() * (end - start)
    List(starCount) {
        val upper = it < upperStarCount
        val inset = random.nextFloat() * if (upper) upperStarEdge else lowerStarEdge
        Star(
            x = if (it % 2 == 0) inset else 1 - inset,
            y = if (upper) between(0f, .5f) else between(.5f, .9f),
            size = random.nextFloat(),
            alpha = between(starMinAlpha, starMaxAlpha),
        )
    }
}

/** How much of the sky shows on a page of the theme's color. */
internal fun softness(sky: Sky, page: Color) =
    if ((sky.foreground.luminance() < .5f) == (page.luminance() >= .5f)) Layout.softSky else Layout.softSkyAgainstTheme

/** The sky's colors faded into [page], with the page's own text color. */
internal fun Sky.softened(page: Color, ink: Color): Sky {
    val strength = softness(this, page)
    // A straight mix in sRGB, as the sky itself.
    fun soft(color: Color) = color.copy(alpha = strength).compositeOver(page)
    return copy(base = soft(base), upper = soft(upper), side = soft(side), low = soft(low), foreground = ink,
        lights = lights.map { it.copy(color = soft(it.color)) }, stars = 0f)
}

/**
 * The sky to the left of Forecast, faded into [page], without stars or grain. [toForecast] is how far the swipe
 * to Forecast is, 0 to 1. The right side gets its full color as the two pages meet, so they show one sky.
 */
internal fun Modifier.softSky(sky: Sky, image: SkyImage, page: Color, toForecast: () -> Float) = drawWithCache {
    val width = size.width.toInt()
    val height = size.height.toInt()
    val fields = image.render(sky, width, height, Layout.readingMaxWidth.toPx())
    val cover = 1 - softness(sky, page)
    val grain = grainOf(sky)
    onDrawBehind {
        if (fields != null) drawSkyImage(fields, IntSize(width, height))
        val meeting = (toForecast() * swipeToFullSky).coerceIn(0f, 1f)
        drawRect(Brush.horizontalGradient(.5f to page.copy(alpha = cover), 1f to page.copy(alpha = cover * (1 - meeting))))
        // Forecast's grain fades in with the color.
        if (meeting > 0f) drawContext.canvas.run {
            val half = Offset(size.width / 2, 0f)
            saveLayer(Rect(half, Size(size.width / 2, size.height)), GraphicsPaint())
            drawGrain(grain)
            drawRect(Brush.horizontalGradient(0f to Color.Transparent, 1f to Color.Black.copy(alpha = meeting), startX = half.x, endX = size.width),
                topLeft = half, blendMode = BlendMode.DstIn)
            restore()
        }
    }
}

// The sky is full at the edge after a tenth of the swipe, before much of Forecast shows.
private const val swipeToFullSky = 10f

internal fun Modifier.forecastSky(sky: Sky, image: SkyImage) = drawWithCache {
    val width = size.width.toInt()
    val height = size.height.toInt()
    val fields = image.render(sky, width, height, Layout.readingMaxWidth.toPx())
    val grain = grainOf(sky)
    onDrawBehind {
        if (fields != null) drawSkyImage(fields, IntSize(width, height))
        if (sky.stars > 0f) drawStars(sky)
        drawGrain(grain)
    }
}

/** The grain over [sky] and how strong its light and dark dots are. */
private class SkyGrain(val texture: Grain, val lighten: Float, val darken: Float)

private fun grainOf(sky: Sky): SkyGrain {
    val (lighten, darken) = grainStrengths(sky)
    return SkyGrain(grain, lighten, darken)
}

/** How strong the light and the dark dots are. */
private fun grainStrengths(sky: Sky): Pair<Float, Float> {
    // Grain lightens or darkens by the same amount around the sky's average level.
    val level = listOf(sky.base, sky.upper, sky.side, sky.low)
        .map { (it.red + it.green + it.blue) / 3 }.average().toFloat()
    // Half the range of an even spread is √3 standard deviations.
    val reach = sqrt(3f) * lerp(grainDay, grainNight, sky.night)
    val lighten = (reach / (1 - level)).coerceAtMost(1f)
    val darken = (reach / level).coerceAtMost(1f)
    return lighten to darken
}

/**
 * The grain on a place's card only moves away from the text color, so small text stays readable
 * (docs/PLACES_AND_SEARCH.md): the color the dots are, and how strong they are.
 */
internal fun cardGrain(sky: Sky): Pair<Color, Float> {
    val (lighten, darken) = grainStrengths(sky)
    return if (sky.foreground.luminance() > .5f) Color.Black to darken else Color.White to lighten
}

/** A card's sky, which stands still. Stars are left off, because they would sit behind the text. */
internal fun Modifier.cardSky(sky: Sky, image: SkyImage, full: () -> IntSize) = drawWithCache {
    val width = size.width.toInt()
    val height = size.height.toInt()
    // Drawn once at the card's own size and stretched to the size it has now, so shrinking to a row draws no new picture.
    val drawn = full().takeIf { it != IntSize.Zero } ?: IntSize(width, height)
    val fields = image.render(sky, drawn.width, drawn.height, Layout.readingMaxWidth.toPx())
    val (color, strength) = cardGrain(sky)
    val dots = if (color == Color.Black) grain.darker else grain.lighter
    onDrawBehind {
        if (fields != null) drawSkyImage(fields, IntSize(width, height))
        drawRect(dots, alpha = strength)
    }
}

/**
 * The card's own picture over [rect], while its page grows out of it or shrinks into it. [full] is the size the
 * card's picture was drawn at, so this draws no new one.
 */
internal fun DrawScope.drawCardSky(
    sky: Sky, image: SkyImage, full: IntSize, rect: Rect, alpha: Float,
) {
    val fields = image.render(sky, full.width, full.height, Layout.readingMaxWidth.toPx()) ?: return
    val (color, strength) = cardGrain(sky)
    drawImage(fields, dstOffset = rect.topLeft.round(), dstSize = rect.size.toIntSize(), alpha = alpha,
        filterQuality = FilterQuality.Low)
    drawRect(if (color == Color.Black) grain.darker else grain.lighter, rect.topLeft, rect.size, strength * alpha)
}

private fun DrawScope.drawGrain(grain: SkyGrain) {
    drawRect(grain.texture.lighter, alpha = grain.lighten)
    drawRect(grain.texture.darker, alpha = grain.darken)
}

private fun DrawScope.drawSkyImage(image: ImageBitmap, size: IntSize) =
    drawImage(image, dstSize = size, filterQuality = FilterQuality.Low)

private fun DrawScope.drawStars(sky: Sky) {
    val min = starMinRadius.toPx()
    val max = starMaxRadius.toPx()
    for (index in stars.indices) {
        val star = stars[index]
        drawCircle(sky.foreground, radius = lerp(min, max, star.size),
            center = Offset(star.x * size.width, star.y * size.height), alpha = star.alpha * sky.stars)
    }
}
