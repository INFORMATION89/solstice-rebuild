package io.github.information89.solstice.places

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.information89.solstice.weather.WeatherSource
import io.github.information89.solstice.weather.Place
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class Overlay { None, Search, Preview }

data class PlacesState(
    val overlay: Overlay,
    val query: String,
    val preview: Place?,
    val saved: SavedPlaces? = null,
    /** What [results] were found for. While it isn't [query], they are the last ones, still shown. */
    val searched: String = "",
    val results: List<Place> = emptyList(),
    val busy: Boolean = false,
    val failed: Boolean = false,
    /** Goes up each time a place is opened, so the app can return to Forecast. */
    val opened: Int = 0,
)

class PlacesViewModel(
    val source: WeatherSource,
    private val store: PlaceStore,
    private val handle: SavedStateHandle,
    /** The city list inside the app. Without it, search finds the catalog's places. */
    private val openList: (() -> InputStream)? = null,
) : ViewModel() {
    private val restoredPlace = handle.get<String>("preview")?.let { placeFrom(it, source.places) }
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

    // Read once, when Places is first shown or search first needs it.
    private val cities by lazy {
        viewModelScope.async(Dispatchers.Default) {
            val list = try {
                openList?.invoke()?.bufferedReader()?.useLines { CityList.of(source.places, it) }
            } catch (_: IOException) {
                null
            } ?: CityList.of(source.places)
            // A search for nothing folds the country names now, so the first real one is as quick as the rest.
            list.also { it.matching("qqqq") }
        }
    }
    private var matching: Job? = null

    init {
        load()
        if (state.value.overlay == Overlay.Search) openSearch()
    }

    fun load() = transact { store.load() }

    /** Starts reading the city list, so it is there by the time someone searches. */
    fun readList() {
        cities.start()
    }

    fun search() = show(Overlay.Search)
    fun preview(place: Place) = show(Overlay.Preview, place)
    fun back() = show(if (state.value.overlay == Overlay.Preview) Overlay.Search else Overlay.None)

    fun changeQuery(query: String) {
        // Bound pasted input and the saved-state bundle.
        if (query.length > 256) return
        handle["query"] = query
        mutable.value = state.value.copy(query = query)
        if (query.isBlank()) {
            matching?.cancel()
            mutable.value = state.value.copy(searched = query, results = emptyList())
        } else if (state.value.overlay == Overlay.Search) {
            match(query)
        }
    }

    private fun openSearch() {
        cities.start()
        val query = state.value.query
        if (query.isNotBlank() && query != state.value.searched) match(query)
    }

    private fun match(query: String) {
        // A cancelled match never reaches the screen, so an older one can't replace a newer one.
        matching?.cancel()
        matching = viewModelScope.launch {
            val list = cities.await()
            val found = withContext(Dispatchers.Default) { list.matching(query) }
            mutable.value = state.value.copy(searched = query, results = found)
        }
    }

    private fun show(overlay: Overlay, preview: Place? = null) {
        if (state.value.busy) return
        handle["search"] = overlay == Overlay.Search
        handle["preview"] = preview?.stored()
        if (overlay == Overlay.None) changeQuery("")
        mutable.value = state.value.copy(overlay = overlay, preview = preview, failed = false)
        if (overlay == Overlay.Search) openSearch()
    }

    fun select(place: Place) = transact(closeOnSuccess = true) { store.select(place) }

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
