package io.github.information89.solstice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials

/** How much of a card's color to mix in. Light text needs less of a light color. */
internal fun tintStrength(tint: Color, ink: Color) =
    if (ink.luminance() >= .5f && tint.luminance() >= .5f) Layout.cardTintLightOnDark else Layout.cardTint

/** What tints the glass over a sky: white by day, the sky's own color on dark skies. */
internal val Sky.glass get() = if (base.luminance() >= .5f) Color.White else base

/** The sky behind the screen, for the cards on it. */
internal data class SkyBackdrop(val sky: Sky, val haze: HazeState)

/** Null off the sky. */
internal val LocalSkyBackdrop = staticCompositionLocalOf<SkyBackdrop?> { null }

/** For secondary text on a card. */
internal val secondaryContentColor: Color
    @Composable get() = LocalContentColor.current.copy(alpha = Layout.secondaryTextAlpha)

/** The one card of the app (docs/GLASS_AND_CARDS.md). [tint] is mixed into the glass, on advice cards. */
@Composable
internal fun GlassCard(
    modifier: Modifier = Modifier, shape: Shape = MaterialTheme.shapes.extraLarge, tint: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val backdrop = LocalSkyBackdrop.current
    val ink = backdrop?.sky?.foreground ?: pageInk
    CompositionLocalProvider(LocalContentColor provides ink) {
        Column(
            modifier.fillMaxWidth().glass(backdrop, shape, tint).padding(Layout.cardInset),
            verticalArrangement = Arrangement.spacedBy(Layout.space),
            content = content,
        )
    }
}

/**
 * The card's glass, cut to [shape]: Haze's blur of the sky with a light tint, and a white outline.
 * Off the sky it's the same white by day and dark at night, but a plain page has nothing to blur, so the outline
 * shows the card.
 */
@Composable
internal fun Modifier.glass(backdrop: SkyBackdrop?, shape: Shape, tint: Color? = null): Modifier {
    val outline = when {
        backdrop == null && isSystemInDarkTheme() -> Color.White.copy(alpha = Layout.outlineOnLightText)
        backdrop == null -> pageInk.copy(alpha = Layout.outlineOnPage)
        backdrop.sky.foreground.luminance() > .5f -> Color.White.copy(alpha = Layout.outlineOnLightText)
        else -> Color.White.copy(alpha = Layout.outlineOnDarkText)
    }
    val fill = if (backdrop != null) {
        val glass = backdrop.sky.glass
        // Android 10 and 11 don't blur, so they get a stronger tint.
        val material = HazeMaterials.ultraThin(containerColor = backdrop.sky.base).then {
            colorEffects(listOf(HazeColorEffect.tint(glass.copy(alpha = Layout.glassTint))))
            fallbackColorEffect(HazeColorEffect.tint(glass.copy(alpha = Layout.glassWithoutBlurAlpha)))
        }
        Modifier.hazeBlur(HazeInput.Sources(backdrop.haze), material)
    } else Modifier.background(pageColor)
    val color = if (tint == null) Modifier else Modifier.background(tint.copy(alpha = tintStrength(tint, backdrop?.sky?.foreground ?: pageInk)))
    return clip(shape).then(fill).then(color).border(Layout.cardOutline, outline, shape)
}
