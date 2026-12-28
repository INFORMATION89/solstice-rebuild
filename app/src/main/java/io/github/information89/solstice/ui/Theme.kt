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
import io.github.information89.solstice.weather.Phase

object Layout {
    val maxWidth = 600.dp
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
    val cardInset = 16.dp
    const val glassAlpha = .40f
}

internal object RefreshMotion {
    const val threshold = 120f
    const val disarmFraction = .85f
    const val hapticIntervalMillis = 150L
    private const val pageLimit = 300f
    private const val pageResistance = .55f
    const val lightLimit = 260f
    private const val lightResistance = 1f
    private const val maxLightDimming = .35f

    private fun rubberBand(travelDp: Float, limit: Float, resistance: Float) =
        (1f - 1f / (1f + travelDp.coerceAtLeast(0f) * resistance / limit)) * limit

    fun pageOffset(travelDp: Float) = rubberBand(travelDp, pageLimit, pageResistance)
    fun lightDrop(travelDp: Float) = rubberBand(travelDp, lightLimit, lightResistance)
    fun lightIntensity(travelDp: Float) = 1f - maxLightDimming * lightDrop(travelDp) / lightLimit
}

private val ink = Color(0xff111314)

data class Sky(val stops: List<Color>, val foreground: Color)

// Three equidistant stops per docs/SKY_PALETTES.md. MIT notice in assets/licenses.
val skies = mapOf(
    Phase.Day to Sky(listOf(Color(0xff96b3d3), Color(0xffc0e0ec), Color(0xfff8f2d4)), ink),
    Phase.Sunrise to Sky(listOf(Color(0xff8999c6), Color(0xfff7c877), Color(0xfff5ecc2)), ink),
    Phase.Sunset to Sky(listOf(Color(0xff7994ad), Color(0xfff68c50), Color(0xfff4c082)), ink),
    Phase.Twilight to Sky(listOf(Color(0xff333755), Color(0xff40456a), Color(0xff556282)), Color.White),
    Phase.Night to Sky(listOf(Color(0xff081823), Color(0xff2a2d45), Color(0xff24475e)), Color.White),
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
