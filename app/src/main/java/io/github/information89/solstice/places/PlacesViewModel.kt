package io.github.information89.solstice.places

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.information89.solstice.weather.ForecastSource
import io.github.information89.solstice.weather.Place
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class Overlay { None, Search, Preview }

data class PlacesState(
    val overlay: Overlay,
    val query: String,
    val preview: Place?,
    val saved: SavedPlaces? = null,
    val busy: Boolean = false,
    val failed: Boolean = false,
    /** Goes up each time a place is opened, so the app can return to Forecast. */
    val opened: Int = 0,
)

class PlacesViewModel(
    val source: ForecastSource,
    private val store: PlaceStore,
    private val handle: SavedStateHandle,
) : ViewModel() {
    private val restoredPlace = source.places.find { it.id == handle.get<String>("preview") }
    private val mutable = MutableStateFlow(
        PlacesState(
            overlay = when {
                restoredPlace != null -> Overlay.Preview
                handle.get<Boolean>("search") == true -> Overlay.Search
                else -> Overlay.None
            },
            query = handle["query"] ?: "",
            preview = restoredPlace,
        ),
    )
    val state = mutable.asStateFlow()

    init { load() }

    fun load() = transact { store.load() }

    fun search() = show(Overlay.Search)
    fun preview(place: Place) = show(Overlay.Preview, place)
    fun back() = show(if (state.value.overlay == Overlay.Preview) Overlay.Search else Overlay.None)

    fun changeQuery(query: String) {
        // Bound pasted input and the saved-state bundle.
        if (query.length > 256) return
        handle["query"] = query
        mutable.value = state.value.copy(query = query)
    }

    private fun show(overlay: Overlay, preview: Place? = null) {
        if (state.value.busy) return
        handle["search"] = overlay == Overlay.Search
        handle["preview"] = preview?.id
        if (overlay == Overlay.None) changeQuery("")
        mutable.value = state.value.copy(overlay = overlay, preview = preview, failed = false)
    }

    fun select(place: Place) = transact(closeOnSuccess = true) { store.select(place.id) }

    private fun transact(closeOnSuccess: Boolean = false, action: suspend () -> SavedPlaces) {
        if (state.value.busy) return
        mutable.value = state.value.copy(busy = true, failed = false)
        viewModelScope.launch {
            try {
                val saved = action()
                val opened = state.value.opened + if (closeOnSuccess) 1 else 0
                mutable.value = state.value.copy(saved = saved, busy = false, opened = opened)
                if (closeOnSuccess) show(Overlay.None)
            } catch (_: IOException) {
                mutable.value = state.value.copy(busy = false, failed = true)
            }
        }
    }
}
