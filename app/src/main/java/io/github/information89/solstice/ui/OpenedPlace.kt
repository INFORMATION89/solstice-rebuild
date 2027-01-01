package io.github.information89.solstice.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.*
import kotlinx.coroutines.launch

/** What the Places page knows about its cards, so a place's page can grow out of its card and shrink back. */
internal class Cards {
    /** Kept here, so scrolling a card away and back doesn't draw its sky again. */
    val skies = mutableMapOf<String, CardSky>()
    /** Where each card is on the screen. */
    val spots = mutableStateMapOf<String, Rect>()
    /** The card whose page was closed last. It takes the focus back once. */
    var focus by mutableStateOf<String?>(null)
        private set
    var focusWaits = false
        private set

    fun closed(id: String?) {
        focus = id
        focusWaits = id != null
    }

    fun focused() {
        focusWaits = false
    }
}

/** Takes the focus once, so TalkBack goes back to the card. */
@Composable
internal fun Modifier.takesFocusBack(cards: Cards): Modifier {
    val requester = remember { FocusRequester() }
    LaunchedEffect(cards.focus) {
        if (cards.focusWaits) {
            cards.focused()
            requester.requestFocus()
        }
    }
    return focusRequester(requester).focusable()
}

/** Brings the card of the place at [index] in the saved places on screen, if it isn't all there. */
internal suspend fun LazyListState.bringCard(id: String, index: Int) {
    val card = layoutInfo.visibleItemsInfo.firstOrNull { it.key == id }
    val end = layoutInfo.viewportEndOffset - layoutInfo.afterContentPadding
    // The title is the list's first item. Home's card shows under it.
    if (card == null || card.offset < 0 || card.offset + card.size > end) {
        scrollToItem(if (index == 0) 0 else index + 1)
    }
}

/** Outlook or Forecast for one place, on the main pages or on an opened place. */
@Composable
internal fun PlacePage(
    page: Page, place: Place, about: PlaceWeather, sky: Sky?, outlookList: LazyListState, position: () -> Float,
    underToolbar: HazeState, onRetry: () -> Unit, close: (@Composable () -> Unit)? = null,
    skyImage: SkyImage = remember { SkyImage() },
) {
    if (page == Page.Outlook) Box(Modifier.hazeSource(underToolbar)) {
        OutlookPage(about.forecast, outlookList, sky, toForecast = position, about = about, onRetry = onRetry,
            close = close)
    } else ForecastScreen(place, about.forecast, sky = sky, underToolbar = underToolbar, about = about,
        onRetry = onRetry, close = close, skyImage = skyImage)
}

/** The toolbar over [pages]. An opened place has no [placesList], so no Places tab and no Search. */
@Composable
internal fun PagesToolbar(
    pages: PagerState, condition: Condition?, outlookList: LazyListState, haze: HazeState, colors: ToolbarColors,
    placesList: LazyListState? = null, onSearch: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    val page = Page.entries[pages.currentPage]
    val tabs = listOfNotNull(
        ToolbarTab(stringResource(R.string.outlook), R.drawable.ic_calendar, R.drawable.ic_calendar_filled),
        ToolbarTab(stringResource(R.string.forecast), condition?.icon ?: R.drawable.ic_thermometer,
            condition?.selectedIcon ?: R.drawable.ic_thermometer_filled),
        placesList?.let { ToolbarTab(stringResource(R.string.places), R.drawable.ic_map, R.drawable.ic_map_filled) },
    )
    Toolbar(
        tabs, page, { pages.currentPage + pages.currentPageOffsetFraction },
        // The big title already names the other pages until it scrolls away.
        nameShown = {
            when (it) {
                Page.Outlook -> outlookList.titleGone()
                Page.Forecast -> 1f
                Page.Places -> placesList?.titleGone() ?: 0f
            }
        },
        haze, colors,
        onPage = {
            scope.launch {
                if (it == page && it == Page.Outlook) outlookList.animateScrollToItem(0)
                else pages.animateScrollToPage(it.ordinal)
            }
        },
        onSearch = onSearch,
    )
}

@Composable
internal fun CloseButton(onClick: () -> Unit) {
    // The button is wider than its icon. Moved out, the icon lines up with the edge of the cards.
    IconButton(onClick, Modifier.offset(x = (Layout.linkRow - Layout.symbol) / 2)) {
        Icon(painterResource(R.drawable.ic_close), stringResource(R.string.close), Modifier.size(Layout.symbol))
    }
}

/** The part of the screen an opened place covers, on its way between its card and the whole screen. */
private class Grown(private val card: Rect?, private val corner: Shape, private val grown: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val rect = lerp(card ?: size.toRect(), size.toRect(), grown)
        return Outline.Rounded(RoundRect(rect, CornerRadius(cornerOf(corner, size, layoutDirection, density) * (1 - grown))))
    }
}

private fun cornerOf(shape: Shape, size: Size, layoutDirection: LayoutDirection, density: Density) =
    (shape.createOutline(size, layoutDirection, density) as? Outline.Rounded)?.roundRect?.topLeftCornerRadius?.x ?: 0f

/**
 * A place's page over Places. At [growth] 0 it is the card and at 1 the whole screen. The card's sky becomes the
 * page's sky as it grows, then [content] fades in. With [still], it only fades. While it isn't [open] it is on its
 * way out, and a tap on it brings it back.
 */
@Composable
internal fun OpenedPlace(
    place: Place, open: Boolean, growth: Animatable<Float, AnimationVector1D>, still: Boolean, cards: Cards,
    sky: Sky?, forecast: Forecast?, pageImage: SkyImage, onReopen: () -> Unit, content: @Composable () -> Unit,
) {
    val corner = MaterialTheme.shapes.extraLarge
    val colors = MaterialTheme.colorScheme
    val filled by remember(growth) { derivedStateOf { growth.value > Layout.openForecastFrom } }
    val shown by animateFloatAsState(if (still || open && filled) 1f else 0f,
        MaterialTheme.motionScheme.defaultEffectsSpec(), label = "forecast")
    val cardSky = cards.skies[place.id]
    Box(
        Modifier.fillMaxSize()
            .graphicsLayer {
                val grown = growth.value.coerceIn(0f, 1f)
                if (still) alpha = grown else {
                    alpha = (grown / Layout.openSkyBy).coerceAtMost(1f)
                    clip = grown < 1f
                    shape = Grown(cards.spots[place.id], corner, grown)
                }
            }
            // Nothing under the page is touched through it.
            .pointerInput(Unit) {}
            .then(if (open) Modifier.semantics { paneTitle = place.name } else Modifier.clearAndSetSemantics {}),
    ) {
        content()
        // Only the sky, over the page, until the forecast fades in. With no weather, the plain colors of both.
        Spacer(
            Modifier.fillMaxSize().graphicsLayer { alpha = 1 - shown }
                .then(if (sky != null) Modifier.forecastSky(sky, pageImage)
                    else Modifier.drawBehind { drawRect(colors.surface) })
                .drawBehind {
                    val grown = growth.value.coerceIn(0f, 1f)
                    val spot = cards.spots[place.id] ?: return@drawBehind
                    val rect = lerp(spot, size.toRect(), grown)
                    val old = forecast?.let { cardSky?.of(it) }
                    if (old != null && cardSky != null && cardSky.full.width > 0) {
                        drawCardSky(old, cardSky.image, cardSky.full, rect, 1 - grown)
                    } else drawRect(colors.surfaceContainerLow, rect.topLeft, rect.size, 1 - grown)
                    // The card's outline. Half of the stroke is cut off by the shape.
                    drawRoundRect(colors.outlineVariant, rect.topLeft, rect.size,
                        CornerRadius(cornerOf(corner, size, layoutDirection, this) * (1 - grown)),
                        Stroke(Layout.cardOutline.toPx() * 2), alpha = 1 - grown)
                },
        )
        if (!open) Box(Modifier.fillMaxSize().clickable(interactionSource = null, indication = null, onClick = onReopen))
    }
}
