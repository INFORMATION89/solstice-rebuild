package io.github.information89.solstice.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.Layout as CustomLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import io.github.information89.solstice.R
import kotlin.math.abs
import kotlin.math.roundToInt

/** The app's pages, in the toolbar's order. */
internal enum class Page { Outlook, Forecast, Places }

internal class ToolbarTab(val name: String, val icon: Int, val selectedIcon: Int)

/** How much a tab is selected, 0 to 1, when the pages are at [position]. */
internal fun selection(position: Float, index: Int) = (1 - abs(position - index)).coerceIn(0f, 1f)

/** The start and width of the selected shape when the pages are at [position]. */
internal fun selectedShape(position: Float, starts: IntArray, widths: IntArray): Pair<Float, Float> {
    val from = position.toInt().coerceIn(starts.indices)
    val to = (from + 1).coerceAtMost(starts.lastIndex)
    val share = (position - from).coerceIn(0f, 1f)
    return lerp(starts[from].toFloat(), starts[to].toFloat(), share) to
        lerp(widths[from].toFloat(), widths[to].toFloat(), share)
}

/** The toolbar's colors between the sky (0) and a plain page (1). Read while drawing, so a swipe only redraws. */
internal class ToolbarColors(sky: Sky?, scheme: ColorScheme, private val plain: () -> Float) {
    private val skyInk = sky?.foreground ?: scheme.onSurface
    private val skySelected = sky?.side ?: scheme.secondaryContainer
    private val skySelectedInk = sky?.foreground ?: scheme.onSecondaryContainer
    private val skyGlass = sky?.glass ?: scheme.surfaceContainerHigh
    private val skyTint = if (sky == null) Layout.barTintPlain else Layout.glassTint
    private val skyOutline = when {
        sky == null -> scheme.outlineVariant
        sky.foreground.luminance() > .5f -> Color.White.copy(alpha = Layout.outlineOnLightText)
        else -> Color.White.copy(alpha = Layout.outlineOnDarkText)
    }
    private val plainInk = scheme.onSurface
    private val plainSelected = scheme.secondaryContainer
    private val plainSelectedInk = scheme.onSecondaryContainer
    private val plainGlass = scheme.surfaceContainerHigh
    private val plainOutline = scheme.outlineVariant

    val ink get() = lerp(skyInk, plainInk, plain())
    val selected get() = lerp(skySelected, plainSelected, plain())
    val selectedInk get() = lerp(skySelectedInk, plainSelectedInk, plain())
    val outline get() = lerp(skyOutline, plainOutline, plain())

    val glass = HazeBlurStyle {
        val color = lerp(skyGlass, plainGlass, plain())
        blurRadius(Layout.barBlur)
        backgroundColor(color)
        colorEffects(listOf(HazeColorEffect.tint(color.copy(alpha = lerp(skyTint, Layout.barTintPlain, plain())))))
        // Android 10 and 11 don't blur.
        fallbackColorEffect(HazeColorEffect.tint(color.copy(alpha = Layout.glassWithoutBlurAlpha)))
    }
}

@Composable
internal fun rememberToolbarColors(sky: Sky?, plain: () -> Float = { 0f }): ToolbarColors {
    val scheme = MaterialTheme.colorScheme
    val position by rememberUpdatedState(plain)
    return remember(sky, scheme) { ToolbarColors(sky, scheme) { position() } }
}

/** The toolbar's glass, with round ends or, for a message, with corners of [corner]. */
internal fun Modifier.toolbarGlass(haze: HazeState, colors: ToolbarColors, corner: Dp? = null) =
    clip(if (corner == null) CircleShape else RoundedCornerShape(corner))
    .hazeBlur(HazeInput.Sources(haze), colors.glass)
    .drawBehind {
        val line = Layout.cardOutline.toPx()
        drawRoundRect(colors.outline, topLeft = androidx.compose.ui.geometry.Offset(line / 2, line / 2),
            size = androidx.compose.ui.geometry.Size(size.width - line, size.height - line),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner?.toPx() ?: (size.height / 2)),
            style = androidx.compose.ui.graphics.drawscope.Stroke(line))
    }

/**
 * The pages, and Search beside them on Places. [position] is where the pages are, such as .5 halfway
 * through a swipe. The tabs, the shape and Search are all placed from it in one layout step, so they
 * never trail each other. The moving shape follows Marco's Motion UI toolbar.
 */
@Composable
internal fun Toolbar(
    tabs: List<ToolbarTab>,
    current: Page,
    position: () -> Float,
    /** How much of a selected tab's name shows, 0 to 1. */
    nameShown: (Page) -> Float,
    haze: HazeState,
    colors: ToolbarColors,
    onPage: (Page) -> Unit,
    /** The button beside the tabs on Places. A row of tabs without it has no button. */
    onSearch: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val style = MaterialTheme.typography.labelLarge
    val measurer = rememberTextMeasurer()
    val searchLabel = stringResource(R.string.search)
    BoxWithConstraints(modifier.toolbarPlace(), Alignment.Center) {
        val density = LocalDensity.current
        val room = maxWidth
        // Large text on a small screen: the name goes first.
        val fits = remember(tabs, style, density, room) {
            tabs.mapIndexed { index, tab ->
                val name = with(density) { measurer.measure(tab.name, style, maxLines = 1).size.width.toDp() }
                val pill = Layout.barInset * 2 + Layout.barTab * (tabs.size - 1) + Layout.barTabGap * (tabs.size - 1) +
                    Layout.barTabPadding * 2 + Layout.symbol + Layout.barNameGap + name
                val button = if (onSearch != null && Page.entries[index] == Page.Places) Layout.barButtonGap + Layout.barHeight else 0.dp
                pill + button <= room
            }
        }
        fun shown(index: Int) =
            if (fits[index]) selection(position(), index) * nameShown(Page.entries[index]) else 0f
        // How far the button is out.
        fun out() = if (onSearch == null) 0f else selection(position(), Page.Places.ordinal)
        CustomLayout(
            content = {
                Spacer(Modifier.toolbarGlass(haze, colors))
                Spacer(Modifier.clip(CircleShape).drawBehind { drawRect(colors.selected) })
                tabs.forEachIndexed { index, tab ->
                    TabButton(tab, selected = current.ordinal == index, share = { selection(position(), index) },
                        name = { shown(index) }, colors, onClick = { onPage(Page.entries[index]) })
                }
                if (onSearch != null) Box(
                    Modifier.graphicsLayer {
                        val out = out()
                        scaleX = out
                        scaleY = out
                    }.toolbarGlass(haze, colors)
                        .clickable(enabled = current == Page.Places, role = Role.Button, onClick = onSearch)
                        .semantics { contentDescription = searchLabel },
                    Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_search), tint = { colors.ink }, contentDescription = null,
                        modifier = Modifier.size(Layout.symbol))
                }
            },
            modifier = Modifier.selectableGroup(),
        ) { measurables, _ ->
            val height = Layout.barHeight.roundToPx()
            val inset = Layout.barInset.roundToPx()
            val tabHeight = Layout.barTab.roundToPx()
            val placed = measurables.subList(2, 2 + tabs.size)
                .map { it.measure(Constraints(minHeight = tabHeight, maxHeight = tabHeight)) }
            val starts = IntArray(placed.size)
            var end = inset
            placed.forEachIndexed { index, tab ->
                starts[index] = end
                end += tab.width + if (index < placed.lastIndex) Layout.barTabGap.roundToPx() else 0
            }
            val pillWidth = end + inset
            val (start, width) = selectedShape(position(), starts, IntArray(placed.size) { placed[it].width })
            val pill = measurables[0].measure(Constraints.fixed(pillWidth, height))
            val shape = measurables[1].measure(Constraints.fixed(width.roundToInt(), tabHeight))
            val out = out()
            val button = if (out > 0f) measurables.last().measure(Constraints.fixed(height, height)) else null
            // The button takes room only as it comes out, so the group stays centered.
            val extra = ((Layout.barButtonGap.toPx() + height) * out).roundToInt()
            layout(pillWidth + extra, height) {
                pill.placeRelative(0, 0)
                shape.placeRelative(start.roundToInt(), (height - tabHeight) / 2)
                placed.forEachIndexed { index, tab -> tab.placeRelative(starts[index], (height - tabHeight) / 2) }
                // Scaled from its center, which moves out from the end of the pill.
                button?.placeRelative(pillWidth + extra - (height * (1 + out) / 2).roundToInt(), 0)
            }
        }
    }
}

@Composable
private fun TabButton(
    tab: ToolbarTab, selected: Boolean, share: () -> Float, name: () -> Float, colors: ToolbarColors, onClick: () -> Unit,
) {
    val tint = { lerp(colors.ink, colors.selectedInk, share()) }
    val outlined = painterResource(tab.icon)
    val solid = painterResource(tab.selectedIcon)
    CustomLayout(
        content = {
            // Drawn in one piece, without layers of their own: a layer blinks for a frame when a tap's ripple starts.
            Spacer(Modifier.size(Layout.symbol).drawBehind {
                val filled = share()
                val color = ColorFilter.tint(tint())
                // The filled icon fades in over the outlined one, which leaves in the second half, so the pair never dims.
                with(outlined) { draw(size, alpha = (2 - 2 * filled).coerceAtMost(1f), colorFilter = color) }
                with(solid) { draw(size, alpha = filled, colorFilter = color) }
            })
            BasicText(tab.name, Modifier.graphicsLayer { alpha = name() }.clearAndSetSemantics {},
                style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false, color = tint)
        },
        modifier = Modifier.clip(CircleShape)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = tab.name },
    ) { (icon, label), constraints ->
        val picture = icon.measure(Constraints())
        val text = label.measure(Constraints())
        val narrow = (Layout.barTab.toPx() - picture.width) / 2
        val padding = lerp(narrow, Layout.barTabPadding.toPx(), share())
        val beside = Layout.barNameGap.toPx()
        val width = (padding * 2 + picture.width + (beside + text.width) * name()).roundToInt()
        layout(width, constraints.minHeight) {
            picture.placeRelative(padding.roundToInt(), (constraints.minHeight - picture.height) / 2)
            text.placeRelative((padding + picture.width + beside).roundToInt(), (constraints.minHeight - text.height) / 2)
        }
    }
}

/** What the toolbar becomes while places are edited. */
@Composable
internal fun DoneToolbar(haze: HazeState, colors: ToolbarColors, onDone: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.toolbarPlace(), Alignment.Center) {
        PreviewButton(stringResource(R.string.done), icon = null, colors.selected, enabled = true, haze, colors, onDone)
    }
}

/** Cancel, and Add or Open, while previewing a place. */
@Composable
internal fun PreviewToolbar(
    saved: Boolean, busy: Boolean, failed: Boolean, haze: HazeState, colors: ToolbarColors,
    onCancel: () -> Unit, onOpen: () -> Unit, modifier: Modifier = Modifier,
) {
    Column(modifier.toolbarPlace(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Layout.space)) {
        if (failed) Surface { SaveError() }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Layout.barButtonGap, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Layout.space)) {
            PreviewButton(stringResource(R.string.cancel), icon = null, fill = null, !busy, haze, colors, onCancel)
            PreviewButton(stringResource(if (saved) R.string.open else R.string.add),
                R.drawable.ic_add.takeUnless { saved }, colors.selected, !busy, haze, colors, onOpen)
        }
    }
}

@Composable
private fun PreviewButton(
    text: String, icon: Int?, fill: Color?, enabled: Boolean, haze: HazeState, colors: ToolbarColors, onClick: () -> Unit,
) {
    Box(Modifier.toolbarGlass(haze, colors).padding(Layout.barInset)) {
        Row(
            Modifier.heightIn(min = Layout.barTab).clip(CircleShape)
                .then(if (fill == null) Modifier else Modifier.drawBehind { drawRect(fill) })
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .padding(horizontal = Layout.barTabPadding),
            horizontalArrangement = Arrangement.spacedBy(Layout.barNameGap, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val ink = if (fill == null) colors.ink else colors.selectedInk
            icon?.let { Icon(painterResource(it), contentDescription = null, Modifier.size(Layout.symbol), tint = ink) }
            Text(text, color = ink, style = MaterialTheme.typography.labelLarge)
        }
    }
}

// The keyboard covers the toolbar instead of pushing it up.
@Composable
private fun Modifier.toolbarPlace() = fillMaxWidth()
    .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
    .padding(start = Layout.gutter, end = Layout.gutter, bottom = Layout.gutter)
