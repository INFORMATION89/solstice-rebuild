package io.github.information89.solstice

import androidx.compose.ui.graphics.Color
import io.github.information89.solstice.ui.Layout
import io.github.information89.solstice.ui.Sky
import io.github.information89.solstice.ui.SkyChoice
import io.github.information89.solstice.ui.SkyName
import io.github.information89.solstice.ui.SkyName.*
import io.github.information89.solstice.ui.chooseSky
import io.github.information89.solstice.ui.composeSky
import io.github.information89.solstice.ui.resolveSky
import io.github.information89.solstice.weather.Condition
import io.github.information89.solstice.weather.Samples
import io.github.information89.solstice.weather.SunPath
import io.github.information89.solstice.weather.sunPosition
import java.time.Instant
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkyTest {
    private fun clear(elevation: Double, rising: Boolean = false) =
        chooseSky(elevation, rising, Condition.Sunny)!!

    @Test fun eachSideOfEveryAngle() {
        assertEquals(SkyChoice(ClearDay), clear(6.01))
        assertEquals(Sunset, clear(5.99).to)
        assertEquals(ClearDay, clear(5.99).from)
        assertEquals(.5f, clear(3.0, rising = true).mix, .001f)
        assertEquals(Sunrise, clear(3.0, rising = true).to)
        assertTrue(clear(.01).mix > .99f)
        assertEquals(SkyChoice(Sunset), clear(-.01))
        assertEquals(SkyChoice(Sunrise), clear(-3.99, rising = true))
        assertEquals(SkyChoice(Twilight), clear(-4.01))
        assertEquals(SkyChoice(Twilight), clear(-5.99))
        assertEquals(Twilight, clear(-6.01).from)
        assertEquals(ClearNight, clear(-6.01).to)
        assertTrue(clear(-6.01).mix < .01f)
        assertTrue(clear(-11.99).mix > .99f)
        assertEquals(SkyChoice(ClearNight), clear(-12.01))
        assertEquals(clear(-30.0), chooseSky(-30.0, false, Condition.ClearNight))
    }

    @Test fun grayWeatherStepsAtMinusFour() {
        for (elevation in listOf(30.0, 3.0, -3.99)) {
            assertEquals(SkyChoice(RainDay), chooseSky(elevation, false, Condition.Rain))
        }
        for (elevation in listOf(-4.01, -9.0, -30.0)) {
            assertEquals(SkyChoice(RainNight), chooseSky(elevation, false, Condition.Rain))
        }
    }

    @Test fun allSkiesAreReachable() {
        val reached = Condition.entries.flatMap { condition ->
            listOf(true, false).flatMap { rising ->
                listOf(30.0, 3.0, -2.0, -5.0, -9.0, -30.0).flatMap { elevation ->
                    chooseSky(elevation, rising, condition)!!.let { listOf(it.from, it.to) }
                }
            }
        }
        assertEquals(SkyName.entries.toSet(), reached.toSet())
    }

    @Test fun unknownStaysUnknown() {
        assertNull(chooseSky(null, false, Condition.Sunny))
        assertNull(chooseSky(10.0, false, null))
        val forecast = Samples.forecast(Samples.home)!!
        assertNull(resolveSky(forecast.copy(valid = null)))
        assertNull(resolveSky(forecast.copy(condition = null)))
        assertNull(resolveSky(forecast.copy(place = forecast.place.copy(latitude = null))))
        assertNull(resolveSky(forecast.copy(place = forecast.place.copy(longitude = null))))
    }

    @Test fun elevationMatchesKnownNoons() {
        // At Greenwich the noon elevation is 90° - latitude + declination.
        fun noon(at: String) = sunPosition(Instant.parse(at), 51.4779, 0.0).elevation
        assertEquals(38.52 + 23.44, noon("2026-06-21T12:02:00Z"), .5)
        assertEquals(38.52 - 23.44, noon("2026-12-21T11:58:00Z"), .5)
        assertEquals(38.52, noon("2026-03-20T12:07:00Z"), .5)
    }

    @Test fun sampleSunPathsStartAndEndAtTheHorizon() {
        Samples.places.mapNotNull(Samples::forecast).forEach {
            val sun = it.sun!!
            for (time in listOf(sun.start, sun.end)) {
                assertEquals(it.place.name, -.833,
                    sunPosition(time, it.place.latitude!!, it.place.longitude!!).elevation, .5)
            }
            assertTrue(it.valid!! in sun.start..sun.end)
        }
    }

    @Test fun pathProgressIsClamped() {
        val path = SunPath(Instant.ofEpochSecond(100), Instant.ofEpochSecond(200), day = true)
        assertEquals(0f, path.progress(Instant.ofEpochSecond(0)), 0f)
        assertEquals(.25f, path.progress(Instant.ofEpochSecond(125)), 0f)
        assertEquals(1f, path.progress(Instant.ofEpochSecond(300)), 0f)
    }

    // The "Contrast" column of docs/BACKGROUND.md.
    private val documented = mapOf(
        ClearDay to 8.05, PartlyCloudyDay to 8.06, CloudyDay to 9.04, RainDay to 5.01, StormDay to 7.11,
        SnowDay to 12.08, FogDay to 11.81, Sunrise to 8.04, Sunset to 7.52, Twilight to 4.79,
        ClearNight to 4.49, PartlyCloudyNight to 7.73, CloudyNight to 9.22, RainNight to 6.42,
        StormNight to 13.43, SnowNight to 5.58, FogNight to 6.4,
    )

    @Test fun textStaysReadableOnEverySky() {
        documented.forEach { (name, expected) ->
            val elevation = if (name.night) -30.0 else 30.0
            val worst = worstContrast(composeSky(SkyChoice(name), elevation, false, null, Instant.EPOCH))
            println("contrast $name %.2f page %.2f".format(worst, expected))
            assertEquals(name.name, expected, worst, .15)
            assertTrue("$name $worst", worst >= 4.45)
        }
    }

    // How much of the sky's Base lies over it in Haze 2.2.0's HazeMaterials.ultraThin.
    private val glassOnLight = .35f
    private val glassOnDark = .55f

    @Test fun cardTextStaysReadableOnEverySky() {
        val lowest = listOf(1f, Layout.secondaryTextAlpha).map { alpha ->
            SkyName.entries.map { name ->
                val elevation = if (name.night) -30.0 else 30.0
                val sky = composeSky(SkyChoice(name), elevation, false, null, Instant.EPOCH)
                val base = luminance(sky.base.red, sky.base.green, sky.base.blue)
                name to worstContrast(sky, if (base >= .5) glassOnLight else glassOnDark, alpha)
            }.minBy { it.second }
        }
        lowest.forEach { (name, worst) ->
            println("card lowest $name %.2f".format(worst))
            assertTrue("$name $worst", worst >= 4.5)
        }
    }

    @Test fun textStaysReadableHalfwayThroughEveryBlend() {
        val path = SunPath(Instant.EPOCH, Instant.ofEpochSecond(100), day = false)
        for (rising in listOf(true, false)) {
            val golden = if (rising) Sunrise else Sunset
            val blends = listOf(ClearDay, PartlyCloudyDay).map { Triple(SkyChoice(it, golden, .5f), 3.0, null) } +
                listOf(ClearNight, PartlyCloudyNight).map { Triple(SkyChoice(Twilight, it, .5f), -9.0, path) }
            blends.forEach { (choice, elevation, sunPath) ->
                val worst = worstContrast(composeSky(choice, elevation, rising, sunPath, Instant.EPOCH))
                println("blend ${choice.from}-${choice.to} rising=$rising %.2f".format(worst))
                assertTrue("$choice $worst", worst >= 4.45)
            }
        }
    }

    /**
     * The lowest contrast 16 dp in from the edges of a 412 x 915 dp screen, without
     * grain or stars. The first light (the only one, or the moon when there are two)
     * visits every position it can take. A set or unrisen sun stays on either edge.
     *
     * [tint] is how much of the sky's Base lies over it, as on a card, and
     * [textAlpha] how solid the text is.
     */
    private fun worstContrast(sky: Sky, tint: Float = 0f, textAlpha: Float = 1f): Double {
        val width = 412f
        val height = 915f
        val moving = sky.lights.last()
        val resting = sky.lights.dropLast(1).singleOrNull()
        val text = floatArrayOf(sky.foreground.red, sky.foreground.green, sky.foreground.blue)
        val base = floatArrayOf(sky.base.red, sky.base.green, sky.base.blue)
        var worst = 21.0
        fun over(under: FloatArray, color: Color, strength: Float, dx: Float, dy: Float) {
            val d2 = dx * dx + dy * dy
            if (d2 >= 1) return
            val a = strength * (1 - d2) * (1 - d2)
            under[0] += (color.red - under[0]) * a
            under[1] += (color.green - under[1]) * a
            under[2] += (color.blue - under[2]) * a
        }
        val pixel = FloatArray(3)
        val fields = FloatArray(3)
        for (y in steps(16f, height - 16, 100)) for (x in steps(16f, width - 16, 40)) {
            fields[0] = sky.base.red
            fields[1] = sky.base.green
            fields[2] = sky.base.blue
            over(fields, sky.upper, 1f, x / width, y / (height * .75f))
            over(fields, sky.side, 1f, (x - width) / width, (y - height * .5f) / (height * .5f))
            over(fields, sky.low, 1f, x / (width * 1.25f), (y - height) / (height * .5f))
            for (restX in if (resting == null) floatArrayOf(0f) else floatArrayOf(0f, 1f)) {
                for (row in 0..10) for (column in 0..20) {
                    fields.copyInto(pixel)
                    resting?.let {
                        val r = width * it.size
                        over(pixel, it.color, it.strength, (x - restX * width) / r, (y - it.y * height) / r)
                    }
                    val r = width * moving.size
                    over(pixel, moving.color, moving.strength,
                        (x - column / 20f * width) / r, (y - row / 20f * height) / r)
                    for (i in 0..2) pixel[i] += (base[i] - pixel[i]) * tint
                    val sample = luminance(pixel[0], pixel[1], pixel[2])
                    fun drawn(i: Int) = pixel[i] + (text[i] - pixel[i]) * textAlpha
                    val ink = luminance(drawn(0), drawn(1), drawn(2))
                    val ratio = (maxOf(ink, sample) + .05) / (minOf(ink, sample) + .05)
                    if (ratio < worst) worst = ratio
                }
            }
        }
        return worst
    }

    private fun steps(start: Float, end: Float, count: Int) =
        List(count + 1) { start + (end - start) * it / count }

    private val linear = DoubleArray(4096) {
        val channel = it / 4095.0
        if (channel <= .04045) channel / 12.92 else ((channel + .055) / 1.055).pow(2.4)
    }

    private fun luminance(red: Float, green: Float, blue: Float): Double {
        fun at(channel: Float) = linear[(channel * 4095 + .5f).toInt()]
        return .2126 * at(red) + .7152 * at(green) + .0722 * at(blue)
    }
}
