package io.github.information89.solstice.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.information89.solstice.R
import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.PlaceWeather

/** The saved places as cards, Home first. */
@Composable
internal fun PlacesPage(
    state: PlacesState, model: PlacesViewModel, weather: Map<String, PlaceWeather>, list: LazyListState,
) {
    val saved = state.saved ?: return
    // Kept by the page, so scrolling a card away and back doesn't draw its sky again.
    val skies = remember { mutableMapOf<String, CardSky>() }
    val now = minuteClock()
    PlainPage(stringResource(R.string.places), list) {
        if (state.failed) item { SaveError() }
        items(saved.places, key = { it.id }) { place ->
            val home = place == model.source.home
            PlaceCard(
                place,
                under = if (home) stringResource(R.string.home)
                    else whereIs(place, sameName = saved.places.filter { it.id != place.id && it.name == place.name }),
                weather[place.id], now, skies.getOrPut(place.id) { CardSky() },
                Modifier.padding(start = Layout.gutter, end = Layout.gutter, bottom = Layout.cardGap),
                enabled = !state.busy,
                onClick = { model.select(place) },
            )
        }
    }
}
