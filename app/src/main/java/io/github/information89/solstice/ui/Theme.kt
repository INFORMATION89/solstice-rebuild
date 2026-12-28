package io.github.information89.solstice.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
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
    val orbitMin = 56.dp
    val orbitMax = 88.dp
    val pathStroke = 2.dp
    val horizonStroke = 1.dp
    // The sun and moon path is this many times as wide as it is tall.
    const val pathAspect = 5f
    // Forecast, top to bottom (docs/FORECAST_SCREEN.md). A gap is the space above its row.
    val sampleGap = space
    val visitingGap = space
    val placeGap = space
    val regionGap = tight
    val feelsGap = group
    val actualConditionGap = group
    val rangeGap = tight
    val highLowGap = space
    val pathGap = group
    val summaryGap = group
    val cardsGap = group
    val cardInset = 16.dp
    val cardOutline = 1.dp
    // Glass cards (docs/GLASS_AND_CARDS.md): the sky's Base over the sky, and a white outline.
    const val cardTintAlpha = .50f
    const val outlineOnDarkText = .50f
    const val outlineOnLightText = .25f
    const val secondaryTextAlpha = .75f
    const val glassAlpha = .40f
}

private const val darkInk = 0xff111314
private const val lightInk = 0xffffffff

// The 17 skies of docs/BACKGROUND.md: base, upper field, side field, low field, light.
// Wada colors. MIT notice in assets/licenses.
enum class SkyName(
    base: Long, upper: Long, side: Long, low: Long, light: Long,
    strength: Float, lightSize: Float, ink: Long,
    val night: Boolean = false,
) {
    ClearDay(0xffcbd6e4, 0xff97acc8, 0xfff9d695, 0xfffaf6e1, 0xfff8f1d1,
        strength = 0.75f, lightSize = 1.0f, ink = darkInk),
    PartlyCloudyDay(0xffe5eaf1, 0xff97acc8, 0xffd5c0aa, 0xfffaf6e1, 0xfffaf6e1,
        strength = 0.5f, lightSize = 1.25f, ink = darkInk),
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
        strength = 0.25f, lightSize = 1.0f, ink = lightInk, night = true),
    PartlyCloudyNight(0xff0f0720, 0xff40456a, 0xff2f2a55, 0xff080410, 0xff70748f,
        strength = 0.25f, lightSize = 1.25f, ink = lightInk, night = true),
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
        strength, lightSize, Color(ink))
}

/** [lightSize] is the light's radius as a share of the width. */
data class SkyColors(
    val base: Color, val upper: Color, val side: Color, val low: Color, val light: Color,
    val strength: Float, val lightSize: Float, val ink: Color,
)

private val sans = FontFamily(
    Font(R.font.google_sans_flex),
    Font(R.font.google_sans_flex, FontWeight.Light, variationSettings = FontVariation.Settings(FontVariation.weight(300))),
    Font(R.font.google_sans_flex, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
)
// Double the Material display size for short readings. Relative tracking scales
// with the numeral when auto-sizing long or negative temperatures.
val hero = Typography().displayLarge.let { display ->
    TextStyle(fontFamily = sans, fontWeight = FontWeight.Light,
        fontSize = display.fontSize * 2, lineHeight = 1.em, letterSpacing = (-0.03).em)
}
// The big number never shrinks below this.
val heroMinSize = Typography().displaySmall.fontSize
private val type = Typography().run {
    copy(
        headlineLarge = headlineLarge.copy(fontFamily = sans, fontWeight = FontWeight.Medium),
        headlineSmall = headlineSmall.copy(fontFamily = sans),
        titleLarge = titleLarge.copy(fontFamily = sans),
        titleMedium = titleMedium.copy(fontFamily = sans),
        bodyLarge = bodyLarge.copy(fontFamily = sans),
        bodyMedium = bodyMedium.copy(fontFamily = sans),
        labelLarge = labelLarge.copy(fontFamily = sans),
        labelMedium = labelMedium.copy(fontFamily = sans),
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
