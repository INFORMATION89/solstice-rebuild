package io.github.information89.solstice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw

/** The sky behind the screen, for the cards on it. */
internal data class SkyBackdrop(val sky: Sky, val image: SkyImage)

/** Null off the sky. */
internal val LocalSkyBackdrop = staticCompositionLocalOf<SkyBackdrop?> { null }

/** For secondary text on a card. */
internal val secondaryContentColor: Color
    @Composable get() = LocalContentColor.current.copy(alpha = Layout.secondaryTextAlpha)

/** The one card of the app (docs/GLASS_AND_CARDS.md). */
@Composable
internal fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val backdrop = LocalSkyBackdrop.current
    val ink = backdrop?.sky?.foreground ?: MaterialTheme.colorScheme.onSurface
    CompositionLocalProvider(LocalContentColor provides ink) {
        Column(
            modifier.fillMaxWidth().glass(backdrop, MaterialTheme.shapes.extraLarge).padding(Layout.cardInset),
            verticalArrangement = Arrangement.spacedBy(Layout.space),
            content = content,
        )
    }
}

/** The card's glass: the sky behind, its tint and a white outline, cut to [shape]. Plain off the sky. */
@Composable
internal fun Modifier.glass(backdrop: SkyBackdrop?, shape: Shape): Modifier {
    val colors = MaterialTheme.colorScheme
    val outline = when {
        backdrop == null -> colors.outlineVariant
        backdrop.sky.foreground.luminance() > .5f -> Color.White.copy(alpha = Layout.outlineOnLightText)
        else -> Color.White.copy(alpha = Layout.outlineOnDarkText)
    }
    val fill = if (backdrop != null) Modifier.then(SkyGlassElement(backdrop))
        else Modifier.background(colors.surfaceContainer)
    return clip(shape).then(fill).border(Layout.cardOutline, outline, shape)
}

private data class SkyGlassElement(val backdrop: SkyBackdrop) : ModifierNodeElement<SkyGlassNode>() {
    override fun create() = SkyGlassNode(backdrop)
    override fun update(node: SkyGlassNode) {
        node.backdrop = backdrop
        node.invalidateDraw()
    }
}

/**
 * Draws the part of the sky that is behind the card, then the tint. A scroll moves
 * the card, which only redraws it. Positioning runs before drawing in a frame.
 */
private class SkyGlassNode(var backdrop: SkyBackdrop) :
    Modifier.Node(), DrawModifierNode, GlobalPositionAwareModifierNode {
    private var offset = Offset.Zero

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val area = backdrop.image.area?.takeIf { it.isAttached } ?: return
        val next = area.localPositionOf(coordinates, Offset.Zero)
        if (next != offset) {
            offset = next
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        val (sky, image) = backdrop
        val size = image.areaSize
        // The same call as the background's, so the sky renders once.
        image.render(sky, size.width, size.height, Layout.readingMaxWidth.toPx())?.let {
            translate(-offset.x, -offset.y) { drawSkyImage(it, size) }
        }
        drawRect(sky.base, alpha = Layout.cardTintAlpha)
        drawContent()
    }
}
