package io.github.information89.solstice.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.information89.solstice.R

object Layout {
    val readingMaxWidth = 600.dp
    val searchSheetSideBySideMinWidth = 600.dp
    val compactHeight = 480.dp
    val gutter = 16.dp
    val group = 16.dp
    val section = 24.dp
    val space = 8.dp
    val tight = 4.dp
    val symbol = 24.dp
    // Material's list avatar.
    val iconCircle = 40.dp
    // Sun and moon path (docs/FORECAST_SCREEN.md).
    val pathMinHeight = 56.dp
    val pathMaxHeight = 88.dp
    // The path is this many times as wide as it is tall.
    const val pathAspect = 5f
    // The path's line fades in over this share of the width at both ends. Marco's pick, 2027-01-01.
    const val pathEndFade = .16f
    val pathAheadStroke = 2.dp
    val pathGoneStroke = 3.dp
    // 3:1 against every sky, as Android asks of lines and icons.
    const val pathAheadAlpha = .70f
    const val pathFillAlpha = .25f
    val pathMarker = 16.dp
    // The line's distance from the marker's center, where it's gone and where it's back to full.
    val pathFadeStart = 10.dp
    val pathFadeEnd = 32.dp
    val moonRim = 1.dp
    const val moonRimAlpha = .50f
    const val moonDarkAlpha = .15f
    val pathTimesGap = space
    val pillMinHeight = 32.dp
    val pillInset = 16.dp
    // Forecast, top to bottom (docs/FORECAST_SCREEN.md). A gap is the space above its row.
    // The clock and Visiting. Kept free when there's neither, so the place never jumps.
    val topRowMinHeight = 20.dp
    val clock = 16.dp
    val clockStroke = 1.5.dp
    val placeGap = section
    val regionGap = tight
    // The big number's own line already leaves room above it, so it sits as far from the region as from the condition.
    val heroGap = tight
    // Closes the space the big number's own line leaves below it.
    val conditionGap = (-4).dp
    val conditionRangeGap = group
    val highLowGap = space
    val actualGap = tight
    val pathGap = section
    val adviceGap = section
    val cardsGap = section
    val arrow = 16.dp
    // The space between cards.
    val cardGap = space
    val ageGap = group
    val cardInset = 16.dp
    val cardOutline = 1.dp
    // Glass cards (docs/GLASS_AND_CARDS.md).
    // White on skies with a light base, the sky's own base on the others. Marco's pick, 2026-12-30.
    const val glassTint = .30f
    const val glassWithoutBlurAlpha = .75f
    const val outlineOnDarkText = .50f
    const val outlineOnLightText = .25f
    // On a white page, where a white outline wouldn't show.
    const val outlineOnPage = .12f
    const val secondaryTextAlpha = .85f
    // The toolbar (docs/TOOLBAR.md).
    val barHeight = 64.dp
    val barInset = space
    val barTab = 48.dp
    /** Android accessibility: a touch target is at least 48 dp. */
    val linkRow = 48.dp
    val barTabGap = tight
    val barTabPadding = 16.dp
    val barNameGap = space
    val barButtonGap = space
    // The bar, its space to the system bar, and the space above it that keeps the last row clear.
    val barClearance = gutter + barHeight + gutter
    val barBlur = 24.dp
    // More than over a sky, because cards of any color can pass under.
    const val barTintPlain = .75f
    // The title on a plain page.
    val titleRow = 72.dp
    // Outlook (docs/OUTLOOK_SCREEN.md).
    val outlookTitleGap = space
    val timeline = 2.dp
    const val timelineAlpha = .25f
    // The rings at the ends of the line sit in a cutout of the card's edge.
    val timelineRing = 12.dp
    val timelineRingGap = tight
    const val timelineLinkAlpha = .5f
    // Forecast's sky behind Outlook. Less of it when its brightness goes against the theme's, so text stays readable.
    const val softSky = .5f
    const val softSkyAgainstTheme = .25f
    // The one color of an advice card. Half as strong as on alerts, so the sky shows through (Marco, 2026-12-31).
    const val cardTint = .25f
    val dayPill = 22.dp
    val dayPillArea = 56.dp
    // A day with one steady temperature still shows.
    val dayPillMin = dayPill / 2
    // From larger text than this, each day is a row.
    const val dayRowsFontScale = 1.5f
    // Place cards (docs/PLACES_AND_SEARCH.md).
    val placeClock = 20.dp
    val placeCondition = 20.dp
    // From larger text than this, the temperature goes under the name, and the time and condition get their own lines.
    const val placeCardsFontScale = dayRowsFontScale
    // A place's page growing from its card (docs/PLACES_AND_SEARCH.md). Shares of the way: the page is fully there
    // over its card by the first, and the forecast starts to fade in at the second. Our values, no guideline gives
    // one. Waiting for Marco's phone.
    const val openSkyBy = .2f
    const val openForecastFrom = .9f
    // Editing places (docs/PLACES_AND_SEARCH.md).
    val placeRow = 56.dp
    val rowIconInset = 16.dp
    val rowIconGap = 16.dp
    val menuGap = tight
    val menuCorner = 16.dp
    val menuInset = 16.dp
    val menuShadow = 0.dp
    // How far a card is swiped to remove it. Material's SwipeToDismissBox default. Waiting for Marco's phone.
    val swipeRemove = 56.dp
    // How a dragged card looks: its size, its most tilt in degrees, and the speed that gives that tilt.
    // Our starting values, no guideline gives one. Waiting for Marco's phone.
    const val dragLift = 1.04f
    const val dragTilt = 3f
    val dragTiltSpeed = 1000.dp
    // The list scrolls while a dragged card is this close to an edge, this far each second. Our values.
    val dragScrollEdge = linkRow
    val dragScrollSpeed = 400.dp
    // Messages (docs/ALERTS_AND_MESSAGES.md).
    val messageCorner = 24.dp
    val messageMin = 48.dp
    // Material's long snackbar, before Android's accessibility timeout lengthens it.
    const val messageMillis = 10_000L
    // Search (docs/PLACES_AND_SEARCH.md).
    val sheetCorner = 28.dp
    // "Theme glass at 75%", blurred as much as the toolbar.
    const val sheetTint = .75f
    val sheetBlur = barBlur
    // Material's drag handle.
    val handleWidth = 32.dp
    val handleHeight = 4.dp
    val searchField = 56.dp
    val searchRow = 72.dp
    val searchRowGap = 2.dp
    // Material's extra small corner between rows, and the sheet's at a group's ends.
    val searchRowCorner = 4.dp
    val searchGroupCorner = sheetCorner
    // Rows fade out over the list's own padding, so at rest none is faded. Marco's picture.
    val searchFade = group
    // How far below its spot a new row starts.
    val searchRowRise = space
    // From larger text than this, the clock goes on its own line, as the days do.
    const val searchRowsFontScale = dayRowsFontScale
}

private const val darkInk = 0xff111314
private const val lightInk = 0xffffffff
// Text on the plain white page. On black it's white.
val plainInk = Color(darkInk)
// The week's warmest and coldest temperature. Wada 272.
val dayWarm = Color(0xfff37420)
val dayCold = Color(0xff97acc8)
// The part of the sun or moon path already gone, on clear and partly cloudy skies.
private const val dayPath = 0xfff68c50
private const val nightPath = 0xffa7d4e4

// The 17 skies of docs/BACKGROUND.md: base, upper field, side field, low field, light.
// Wada colors. MIT notice in assets/licenses.
enum class SkyName(
    base: Long, upper: Long, side: Long, low: Long, light: Long,
    strength: Float, lightSize: Float, ink: Long,
    val night: Boolean = false, gone: Long = ink,
) {
    ClearDay(0xffcbd6e4, 0xff97acc8, 0xfff9d695, 0xfffaf6e1, 0xfff8f1d1,
        strength = 0.75f, lightSize = 1.0f, ink = darkInk, gone = dayPath),
    PartlyCloudyDay(0xffe5eaf1, 0xff97acc8, 0xffd5c0aa, 0xfffaf6e1, 0xfffaf6e1,
        strength = 0.5f, lightSize = 1.25f, ink = darkInk, gone = dayPath),
    CloudyDay(0xffdbdfe0, 0xffa7b6c5, 0xffedeff0, 0xffaebac3, 0xffffffff,
        strength = 0.25f, lightSize = 1.5f, ink = darkInk),
    RainDay(0xff2d415a, 0xff17212d, 0xff446286, 0xff2d415a, 0xff88a1ba,
        strength = 0.25f, lightSize = 1.5f, ink = lightInk),
    StormDay(0xff38393e, 0xff1c1d1f, 0xff5f386f, 0xff54565d, 0xff70727c,
        strength = 0.25f, lightSize = 1.5f, ink = lightInk),
    SnowDay(0xffeef8f9, 0xffcbd6e4, 0xffffffff, 0xffb3d6de, 0xffffffff,
        strength = 0.25f, lightSize = 1.5f, ink = darkInk),
    FogDay(0xffdbdfe0, 0xffc8cfd1, 0xfffffbeb, 0xffc8cfd1, 0xfffffbeb,
        strength = 0.25f, lightSize = 1.5f, ink = darkInk),
    Sunrise(0xfffdc57e, 0xff97acc8, 0xfff8b6ba, 0xfff5ecc2, 0xfffdc57e,
        strength = 0.75f, lightSize = 1.0f, ink = darkInk),
    Sunset(0xfff6b981, 0xffa7a0c3, 0xfff68c50, 0xfff6b981, 0xfff3a257,
        strength = 0.75f, lightSize = 1.0f, ink = darkInk),
    Twilight(0xff3b3065, 0xff282043, 0xff775a88, 0xff775a88, 0xff9f7489,
        strength = 0.5f, lightSize = 1.0f, ink = lightInk, night = true),
    ClearNight(0xff282043, 0xff7b70a4, 0xff364186, 0xff080410, 0xff7b70a4,
        strength = 0.25f, lightSize = 1.0f, ink = lightInk, night = true, gone = nightPath),
    PartlyCloudyNight(0xff0f0720, 0xff40456a, 0xff2f2a55, 0xff080410, 0xff70748f,
        strength = 0.25f, lightSize = 1.25f, ink = lightInk, night = true, gone = nightPath),
    CloudyNight(0xff2a3956, 0xff313d54, 0xff313d54, 0xff051230, 0xff5e6979,
        strength = 0.25f, lightSize = 1.5f, ink = lightInk, night = true),
    RainNight(0xff091b27, 0xff0e283b, 0xff375a6f, 0xff050d14, 0xff5c7f90,
        strength = 0.25f, lightSize = 1.5f, ink = lightInk, night = true),
    StormNight(0xff16091b, 0xff000000, 0xff431c50, 0xff1c1d1f, 0xff38393e,
        strength = 0.25f, lightSize = 1.5f, ink = lightInk, night = true),
    SnowNight(0xff2a3956, 0xff4e5f7c, 0xff5e6979, 0xff2a3956, 0xff5e6979,
        strength = 0.25f, lightSize = 1.5f, ink = lightInk, night = true),
    FogNight(0xff2e3030, 0xff2e3030, 0xff5b6061, 0xff2e3030, 0xff5b6061,
        strength = 0.25f, lightSize = 1.5f, ink = lightInk, night = true);

    val colors = SkyColors(Color(base), Color(upper), Color(side), Color(low), Color(light),
        strength, lightSize, Color(ink), Color(gone))
}

/** [lightSize] is the light's radius as a share of the width. */
data class SkyColors(
    val base: Color, val upper: Color, val side: Color, val low: Color, val light: Color,
    val strength: Float, val lightSize: Float, val ink: Color,
    /** The part of the sun or moon path already gone. */
    val gone: Color,
)

// Google Sans Flex drawn for its size: large text gets finer strokes, small text sturdier ones.
private fun sans(size: TextUnit): FontFamily {
    fun font(weight: FontWeight) = Font(R.font.google_sans_flex, weight, variationSettings =
        FontVariation.Settings(FontVariation.weight(weight.weight), FontVariation.opticalSizing(size)))
    return FontFamily(font(FontWeight.Light), font(FontWeight.Normal), font(FontWeight.Medium),
        font(FontWeight.Bold))
}
// The design uses the font's own spacing, not the extra spacing Material adds for Roboto.
private fun TextStyle.solstice(weight: FontWeight? = fontWeight) =
    copy(fontFamily = sans(fontSize), fontWeight = weight, letterSpacing = 0.sp)

// Double the Material display size for short readings. Relative tracking scales
// with the numeral when auto-sizing long or negative temperatures.
val hero = (Typography().displayLarge.fontSize * 2).let { size ->
    TextStyle(fontFamily = sans(size), fontWeight = FontWeight.Light,
        fontSize = size, lineHeight = 1.em, letterSpacing = (-0.03).em)
}
// The big number never shrinks below this.
val heroMinSize = Typography().displaySmall.fontSize
// The sizes below are from docs/DESIGN.md.
val placeName = Typography().headlineSmall.solstice(FontWeight.Medium)
// The condition, high and low are one line of equal weight. Between Material's title sizes.
val conditionLine = Typography().titleLarge.copy(fontSize = 20.sp, lineHeight = 28.sp).solstice(FontWeight.Medium)
// A place's name and temperature on its card. The name shrinks once to titleMedium.
val cardName = conditionLine
val cardTemperature = Typography().headlineLarge.solstice(FontWeight.Normal)
private val type = Typography().run {
    copy(
        headlineLarge = headlineLarge.solstice(FontWeight.Bold),
        headlineSmall = headlineSmall.solstice(),
        titleLarge = titleLarge.solstice(),
        titleMedium = titleMedium.solstice(),
        bodyLarge = bodyLarge.solstice(),
        bodyMedium = bodyMedium.solstice(),
        bodySmall = bodySmall.solstice(),
        labelLarge = labelLarge.solstice(),
        labelMedium = labelMedium.solstice(),
    )
}

@Composable
fun SolsticeTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val context = LocalContext.current
    val colors = when {
        Build.VERSION.SDK_INT >= 31 && dark -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= 31 -> dynamicLightColorScheme(context)
        dark -> darkColorScheme(primary = Color(0xff9acbff), onPrimary = Color(0xff003353),
            surface = Color(0xff101418), surfaceContainerHigh = Color(0xff272d33))
        else -> lightColorScheme(primary = Color(0xff00639a), onPrimary = Color.White,
            surface = Color(0xfff7f9ff), surfaceContainerHigh = Color(0xffe6eef7))
    }
    MaterialTheme(colorScheme = colors, typography = type, content = content)
}
