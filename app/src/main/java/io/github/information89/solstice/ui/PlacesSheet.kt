package io.github.information89.solstice.ui

import android.view.WindowManager.LayoutParams
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.window.DialogWindowProvider
import io.github.information89.solstice.R
import io.github.information89.solstice.places.*

// ModalBottomSheet and its state remain experimental in stable Material 3 1.5.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacesSheet(state: PlacesState, model: PlacesViewModel) {
    val saved = state.saved ?: return
    // Already on Preview, only waiting for the app window to take focus. See Solstice.
    val leaving = state.overlay == Overlay.Preview
    val search = state.overlay == Overlay.Search || leaving
    val catalog = model.source.places
    val results = remember(state.query, search, saved, catalog) {
        if (search) catalog.matching(state.query) else catalog.filter { it.id in saved.ids }
    }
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
    val sideBySide = search && compact && with(density) { window.width.toDp() >= Layout.searchSheetSideBySideMinWidth }
    ModalBottomSheet(
        onDismissRequest = model::back,
        sheetState = sheet,
        modifier = Modifier.imePadding(),
        dragHandle = if (compact) null else ({ BottomSheetDefaults.DragHandle() }),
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
        val resultsList: @Composable (Modifier) -> Unit = { modifier ->
            LazyColumn(modifier) {
                if (results.isEmpty()) {
                    item {
                        Text(stringResource(if (state.query.isBlank()) R.string.empty else R.string.no_results),
                            Modifier.padding(horizontal = Layout.gutter).semantics { liveRegion = LiveRegionMode.Polite })
                    }
                }
                items(results, key = { it.id }) { place ->
                    val current = saved.selected == place.id
                    ListItem(
                        content = { Text(place.name) },
                        supportingContent = { Text(stringResource(R.string.area, place.region, place.country)) },
                        trailingContent = {
                            when {
                                place == model.source.home -> Text(stringResource(R.string.home))
                                search && place.id in saved.ids -> Text(stringResource(R.string.saved))
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                        modifier = Modifier.fillMaxWidth(),
                        selected = current, enabled = !state.busy,
                        onClick = {
                            if (search) model.preview(place) else model.select(place)
                        },
                    )
                }
            }
        }
        val content = Modifier.fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        if (sideBySide) {
            Column(content) {
                if (state.failed) SaveError()
                Row(verticalAlignment = Alignment.Bottom) {
                    resultsList(Modifier.weight(1f))
                    SearchField(state.query, model::changeQuery, model::back, Modifier.weight(1f))
                }
            }
        } else {
            Column(
                content.padding(bottom = if (compact) 0.dp else Layout.space),
                verticalArrangement = Arrangement.spacedBy(if (compact) Layout.tight else Layout.space),
            ) {
                if (!search) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = Layout.gutter),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.places), Modifier.weight(1f).semantics { heading() },
                            style = MaterialTheme.typography.headlineSmall)
                        CloseButton(model::back)
                    }
                }
                if (state.failed) SaveError()
                resultsList(Modifier.weight(1f, fill = false))
                if (search) SearchField(state.query, model::changeQuery, model::back)
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    change: (String) -> Unit,
    close: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val label = stringResource(R.string.search)
    LaunchedEffect(Unit) { focus.requestFocus() }
    Row(modifier.fillMaxWidth().padding(horizontal = Layout.gutter), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = query,
            onValueChange = change,
            singleLine = true,
            modifier = Modifier.weight(1f).focusRequester(focus).semantics { contentDescription = label },
            shape = CircleShape,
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
                        Icon(painterResource(R.drawable.ic_backspace), stringResource(R.string.clear_query))
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
        )
        CloseButton(close)
    }
}

@Composable
private fun CloseButton(close: () -> Unit) {
    FilledTonalIconButton(onClick = close) {
        Icon(painterResource(R.drawable.ic_close), stringResource(R.string.close))
    }
}

@Composable
fun SaveError() {
    Text(stringResource(R.string.save_error), Modifier.padding(horizontal = Layout.gutter)
        .semantics { liveRegion = LiveRegionMode.Assertive }, color = MaterialTheme.colorScheme.error)
}
