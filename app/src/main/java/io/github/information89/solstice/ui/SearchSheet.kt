package io.github.information89.solstice.ui

import android.view.WindowManager.LayoutParams
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import io.github.information89.solstice.R
import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.Place
import io.github.information89.solstice.weather.visitOffsetMinutes
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ModalBottomSheet and its state remain experimental in stable Material 3 1.5.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchSheet(state: PlacesState, model: PlacesViewModel, behind: HazeState) {
    val saved = state.saved ?: return
    // Already on Preview, only waiting for the app window to take focus. See Solstice.
    val leaving = state.overlay == Overlay.Preview
    val sheet = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    // A Back press that reached the leaving sheet hides it before returning to search.
    var left by remember { mutableStateOf(false) }
    LaunchedEffect(leaving) {
        if (leaving) left = true else if (left) sheet.show()
    }
    val window = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val compact = with(density) { window.height.toDp() < Layout.compactHeight }
    // Share the space above the IME horizontally when a short window is wide enough.
    val sideBySide = compact && with(density) { window.width.toDp() >= Layout.searchSheetSideBySideMinWidth }
    val scope = rememberCoroutineScope()
    fun close() {
        // Back does nothing while a place is being saved, so the sheet must not hide either.
        if (state.busy) return
        scope.launch {
            sheet.hide()
            model.back()
        }
    }
    val glass = MaterialTheme.colorScheme.surfaceContainerHigh
    val style = HazeBlurStyle {
        blurRadius(Layout.sheetBlur)
        backgroundColor(glass)
        colorEffects(listOf(HazeColorEffect.tint(glass.copy(alpha = Layout.sheetTint))))
        fallbackColorEffect(HazeColorEffect.tint(glass.copy(alpha = Layout.glassWithoutBlurAlpha)))
    }
    ModalBottomSheet(
        onDismissRequest = model::back,
        sheetState = sheet,
        modifier = Modifier.imePadding(),
        shape = RoundedCornerShape(topStart = Layout.sheetCorner, topEnd = Layout.sheetCorner),
        // The content draws the glass, so that it reaches every edge of the sheet.
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        contentWindowInsets = { WindowInsets(0.dp) },
        dragHandle = null,
    ) {
        val view = LocalView.current
        val keyboard = LocalSoftwareKeyboardController.current
        SideEffect {
            if (leaving) keyboard?.hide()
            val dialog = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
            val flags = LayoutParams.FLAG_NOT_FOCUSABLE or LayoutParams.FLAG_NOT_TOUCHABLE
            if (leaving) dialog.addFlags(flags) else dialog.clearFlags(flags)
            dialog.decorView.alpha = if (leaving) 0f else 1f
        }
        val focused = LocalWindowInfo.current.isWindowFocused
        LaunchedEffect(leaving, focused) {
            if (left && !leaving && focused) keyboard?.show()
        }
        val field: @Composable (Modifier) -> Unit = { modifier ->
            SearchField(state.query, model::changeQuery, model::chooseBest, ::close, modifier)
        }
        Column(
            Modifier.fillMaxWidth()
                .hazeBlur(HazeInput.Sources(behind), style)
                .windowInsetsPadding(BottomSheetDefaults.modalWindowInsets)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        ) {
            if (!compact) Handle(::close)
            if (state.failed) SaveError()
            if (sideBySide) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Rows(state, model, saved, Modifier.weight(1f))
                    field(Modifier.weight(1f).padding(bottom = Layout.gutter))
                }
            } else {
                Rows(state, model, saved, Modifier.weight(1f, fill = false))
                field(Modifier.padding(bottom = if (compact) Layout.space else Layout.gutter))
            }
        }
    }
}

/** A tap or TalkBack's dismiss closes the sheet. A drag moves it, as anywhere on the sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Handle(close: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) { dismiss { close(); true } }
            .clickable(interactionSource = null, indication = null, onClick = close),
        Alignment.Center,
    ) {
        BottomSheetDefaults.DragHandle(width = Layout.handleWidth, height = Layout.handleHeight)
    }
}

/** Results, or what to try before typing. The first item sits right above the field. */
@Composable
private fun Rows(state: PlacesState, model: PlacesViewModel, saved: SavedPlaces, modifier: Modifier) {
    val list = rememberLazyListState()
    // Until the first answer, what was there before typing stays.
    val suggest = state.query.isBlank() || state.searched.isBlank()
    val shown = if (suggest) state.recents + state.popular else state.results
    // New results or a new recent place start at the field.
    val ids = shown.map { it.id }
    LaunchedEffect(ids) { list.scrollToItem(0) }
    // The rows on screen already, so only new ones rise.
    val seen = remember { mutableSetOf<String>() }
    SideEffect { seen.retainAll(ids.toSet()) }
    // The rows' clocks, moved on as each minute starts.
    val now = minuteClock()
    // [upward] puts the first place at the bottom of the group. [best] marks that one.
    fun LazyListScope.group(places: List<Place>, upward: Boolean = true, best: Boolean = false) {
        val ordered = if (upward) places else places.asReversed()
        items(ordered.size, key = { ordered[it].id }) { index ->
            val place = ordered[index]
            PlaceRow(
                place, now,
                note = when {
                    place.id == model.source.home.id -> stringResource(R.string.home)
                    place.id in saved.ids -> stringResource(R.string.saved)
                    else -> null
                },
                // The list runs upward, so a group's first item is its bottom.
                top = index == ordered.lastIndex,
                bottom = index == 0,
                best = best && index == 0,
                seen = seen,
                enabled = !state.busy,
                onClick = { model.choose(place) },
            )
        }
    }
    LazyColumn(
        modifier.fillMaxWidth()
            .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())
            .fadingEdges(),
        state = list,
        reverseLayout = true,
        contentPadding = PaddingValues(horizontal = Layout.gutter, vertical = Layout.searchFade),
        verticalArrangement = Arrangement.spacedBy(Layout.searchRowGap, Alignment.Bottom),
    ) {
        if (suggest) {
            if (state.recents.isNotEmpty()) {
                group(state.recents)
                item(key = "recent") {
                    Header(R.string.recent) {
                        TextButton(onClick = model::clearRecents) { Text(stringResource(R.string.clear_recent)) }
                    }
                }
            }
            if (state.popular.isNotEmpty()) {
                item(key = "credit") { CityCredit() }
                // Popular reads from the top: the country's own cities first.
                group(state.popular, upward = false)
                item(key = "popular") { Header(R.string.popular) }
            } else {
                // The list's licence wants the credit seen, so without Popular it goes on top.
                item(key = "credit") { CityCredit() }
            }
        } else {
            // The last results stay while the next are found, so only an answered query says there are none.
            if (state.results.isEmpty() && state.searched == state.query && state.online != Online.Asking) {
                item(key = "none") {
                    val message = when (state.online) {
                        Online.Nothing -> R.string.no_results_online
                        Online.Offline -> R.string.no_results_offline
                        else -> R.string.no_results
                    }
                    Text(stringResource(message, state.query.trim()),
                        Modifier.animateItem().semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
            group(state.results, best = true)
        }
    }
}

@Composable
private fun LazyItemScope.PlaceRow(
    place: Place,
    now: Instant,
    note: String?,
    top: Boolean,
    bottom: Boolean,
    best: Boolean,
    seen: MutableSet<String>,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val format = formatting()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val rise = remember { Animatable(if (place.id in seen) 0f else 1f) }
    LaunchedEffect(Unit) {
        seen += place.id
        rise.animateTo(0f, spatial)
    }
    val upper = if (top) Layout.searchGroupCorner else Layout.searchRowCorner
    val lower = if (bottom) Layout.searchGroupCorner else Layout.searchRowCorner
    val clock = format.time(now, place.zone)
    val difference = note ?: format.signedOffset(visitOffsetMinutes(now, place.zone, ZoneId.systemDefault()))
        ?.let { stringResource(R.string.hours_apart, it) }
    val ownLine = LocalDensity.current.fontScale > Layout.searchRowsFontScale
    val type = MaterialTheme.typography
    val select = stringResource(R.string.select)
    val name = buildAnnotatedString {
        append(place.name)
        if (best) withStyle(type.bodyMedium.toSpanStyle()) { append(" · $select") }
    }
    // A region named as its city says nothing more.
    val area = area(if (place.region.equals(place.name, ignoreCase = true)) place.copy(region = "") else place)
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(upper, upper, lower, lower),
        color = if (best) MaterialTheme.colorScheme.secondaryContainer else pageColor,
        contentColor = if (best) MaterialTheme.colorScheme.onSecondaryContainer else pageInk,
        modifier = Modifier.animateItem(
            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        ).graphicsLayer { translationY = rise.value * Layout.searchRowRise.toPx() }.fillMaxWidth(),
    ) {
        Row(
            Modifier.heightIn(min = Layout.searchRow).padding(Layout.cardInset),
            horizontalArrangement = Arrangement.spacedBy(Layout.gutter),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(name, style = type.titleMedium)
                Text(area, style = type.bodyMedium, color = secondaryContentColor)
                if (ownLine) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Layout.space)) {
                        Text(clock, style = type.labelLarge)
                        difference?.let { Text(it, style = type.bodyMedium, color = secondaryContentColor) }
                    }
                }
            }
            if (!ownLine) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(clock, style = type.labelLarge)
                    difference?.let { Text(it, style = type.bodyMedium, color = secondaryContentColor) }
                }
            }
        }
    }
}

@Composable
private fun Header(title: Int, end: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = Layout.linkRow).padding(start = Layout.cardInset),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(title), Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        end()
    }
}

/** Who the city list is from, as its licence asks. */
@Composable
private fun CityCredit() {
    val text = stringResource(R.string.city_credit)
    val styles = TextLinkStyles(SpanStyle(color = LocalContentColor.current, textDecoration = TextDecoration.Underline))
    val uri = LocalUriHandler.current
    val linked = buildAnnotatedString {
        append(text)
        // Neither name is translated.
        listOf("GeoNames" to "https://www.geonames.org", "CC BY 4.0" to "https://creativecommons.org/licenses/by/4.0/")
            .forEach { (name, url) ->
                val at = text.indexOf(name)
                // Without a browser the link does nothing.
                if (at >= 0) addLink(LinkAnnotation.Url(url, styles) { runCatching { uri.openUri(url) } }, at, at + name.length)
            }
    }
    Box(Modifier.fillMaxWidth().heightIn(min = Layout.linkRow), Alignment.Center) {
        Text(linked, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}

/** Fades what scrolls under the handle and under the field. */
private fun Modifier.fadingEdges() = drawWithContent {
    val edge = Layout.searchFade.toPx().coerceAtMost(size.height / 2)
    // Nothing to fade while the list has no height yet.
    if (edge < 1f) return@drawWithContent drawContent()
    drawIntoCanvas { canvas ->
        canvas.saveLayer(size.toRect(), Paint())
        drawContent()
        // One mask over the whole list crashed the emulator when results appeared, so only the edges have one.
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black), startY = 0f, endY = edge),
            size = Size(size.width, edge), blendMode = BlendMode.DstIn)
        drawRect(Brush.verticalGradient(listOf(Color.Black, Color.Transparent), startY = size.height - edge, endY = size.height),
            topLeft = Offset(0f, size.height - edge), size = Size(size.width, edge), blendMode = BlendMode.DstIn)
        canvas.restore()
    }
}

@Composable
private fun SearchField(
    query: String,
    change: (String) -> Unit,
    done: () -> Unit,
    close: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val label = stringResource(R.string.search)
    LaunchedEffect(Unit) { focus.requestFocus() }
    TextField(
        value = query,
        onValueChange = change,
        singleLine = true,
        modifier = modifier.fillMaxWidth().padding(horizontal = Layout.gutter).heightIn(min = Layout.searchField)
            .focusRequester(focus)
            // A short window has no handle, so the field offers TalkBack the way out too.
            .semantics {
                contentDescription = label
                dismiss { close(); true }
            },
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = pageColor,
            unfocusedContainerColor = pageColor,
            focusedTextColor = pageInk,
            unfocusedTextColor = pageInk,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        placeholder = {
            BoxWithConstraints {
                val hint = stringResource(R.string.hint)
                val style = LocalTextStyle.current
                val width = rememberTextMeasurer().measure(hint, style, softWrap = false).size.width
                Text(if (width <= constraints.maxWidth) hint else label, style = style, maxLines = 1)
            }
        },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
        trailingIcon = if (query.isEmpty()) null else {
            {
                IconButton(onClick = { change(""); focus.requestFocus(); keyboard?.show() }) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.clear_query))
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { done() }),
    )
}

/** The time now, brought up to date on each minute. */
@Composable
internal fun minuteClock(): Instant {
    val now by produceState(Instant.now()) {
        while (true) {
            delay(60_000 - System.currentTimeMillis() % 60_000)
            value = Instant.now()
        }
    }
    return now
}

/** Region and country, the country in the app's language. */
@Composable
internal fun area(place: Place): String {
    val country = place.countryCode?.let { countryName(it, LocalConfiguration.current.locales[0]) } ?: place.country
    return if (place.region.isBlank()) country else stringResource(R.string.area, place.region, country)
}

@Composable
fun SaveError() {
    Text(stringResource(R.string.save_error), Modifier.padding(horizontal = Layout.gutter)
        .semantics { liveRegion = LiveRegionMode.Assertive }, color = MaterialTheme.colorScheme.error)
}
