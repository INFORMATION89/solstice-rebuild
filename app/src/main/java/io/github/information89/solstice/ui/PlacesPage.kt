package io.github.information89.solstice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import io.github.information89.solstice.R
import io.github.information89.solstice.places.*

/** The saved places. The cards of docs/PLACES_AND_SEARCH.md replace the plain list later. */
@Composable
internal fun PlacesPage(state: PlacesState, model: PlacesViewModel, list: LazyListState) {
    val saved = state.saved ?: return
    val dark = isSystemInDarkTheme()
    val ink = if (dark) Color.White else plainInk
    val sides = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    val bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize().background(if (dark) Color.Black else Color.White), Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = Layout.readingMaxWidth).fillMaxSize().windowInsetsPadding(sides),
            state = list,
            contentPadding = PaddingValues(bottom = bottom + Layout.barClearance),
        ) {
            item {
                Box(Modifier.heightIn(min = Layout.titleRow).padding(horizontal = Layout.gutter), Alignment.CenterStart) {
                    Text(stringResource(R.string.places), Modifier.semantics { heading() },
                        color = ink, style = MaterialTheme.typography.headlineLarge)
                }
            }
            if (state.failed) item { SaveError() }
            items(model.source.places.filter { it.id in saved.ids }, key = { it.id }) { place ->
                ListItem(
                    content = { Text(place.name) },
                    supportingContent = { Text(stringResource(R.string.area, place.region, place.country)) },
                    trailingContent = { if (place == model.source.home) Text(stringResource(R.string.home)) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.fillMaxWidth(),
                    selected = saved.selected == place.id,
                    enabled = !state.busy,
                    onClick = { model.select(place) },
                )
            }
        }
    }
}

/** How far the page's title has scrolled away, 0 to 1. */
internal fun LazyListState.titleGone(): Float {
    if (firstVisibleItemIndex > 0) return 1f
    val title = layoutInfo.visibleItemsInfo.firstOrNull { it.index == 0 } ?: return 0f
    return (firstVisibleItemScrollOffset / title.size.toFloat()).coerceIn(0f, 1f)
}
