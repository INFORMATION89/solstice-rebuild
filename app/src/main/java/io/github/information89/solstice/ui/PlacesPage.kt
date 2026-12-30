package io.github.information89.solstice.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import io.github.information89.solstice.R
import io.github.information89.solstice.places.*

/** The saved places. The cards of docs/PLACES_AND_SEARCH.md replace the plain list later. */
@Composable
internal fun PlacesPage(state: PlacesState, model: PlacesViewModel, list: LazyListState) {
    val saved = state.saved ?: return
    PlainPage(stringResource(R.string.places), list) {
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
