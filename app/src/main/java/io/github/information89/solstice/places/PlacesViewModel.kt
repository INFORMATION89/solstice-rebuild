package io.github.information89.solstice.places

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.information89.solstice.weather.WeatherSource
import io.github.information89.solstice.weather.Place
import io.github.information89.solstice.weather.PlaceAnswer
import java.io.IOException
import java.io.InputStream
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class Overlay { None, Search, Preview }

/** What came of asking online about a query the list has nothing for. [Asking] includes the pause first. */
enum class Online { NotAsked, Asking, Waiting, Nothing, Offline, Failed }

// Rows search shows before typing. Each recent place takes one from Popular.
private const val SPOTS = 4

// How long a query stays unchanged before it is sent.
internal const val PAUSE_MS = 1_000L

data class PlacesState(
    val overlay: Overlay,
    val query: String,
    val preview: Place?,
    val saved: SavedPlaces? = null,
    /** What [results] were found for. While it isn't [query], they are the last ones, still shown. */
    val searched: String = "",
    val results: List<Place> = emptyList(),
    /** About [searched]. */
    val online: Online = Online.NotAsked,
    /** Shown before typing: the places last opened from search, newest first, and some to fill the spots left. */
    val recents: List<Place> = emptyList(),
    val popular: List<Place> = emptyList(),
    /** The places are being read, or one is being opened. Removing, moving and Undo don't count. */
    val busy: Boolean = false,
    /** A change couldn't be saved. It and those after it wait for [PlacesViewModel.retry]. */
    val failed: Boolean = false,
    /** What Undo would put back, in the order it was removed. */
    val removed: List<Removed> = emptyList(),
    /** Goes up each time a place is opened, so the app can return to Forecast. */
    val opened: Int = 0,
)

class PlacesViewModel(
    val source: WeatherSource,
    private val store: PlaceStore,
    private val handle: SavedStateHandle,
    /** Asked when the list has no match. Without it, nothing leaves the phone. */
    private val online: OnlineSearch? = null,
    private val pause: Long = PAUSE_MS,
    /** For tests. */
    private val testScope: CoroutineScope? = null,
    /** What was opened from search before. Without it, none are kept. */
    private val recents: RecentStore? = null,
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
    private val scope get() = testScope ?: viewModelScope

    // Without the whole list, a city it has could be taken for one found only online.
    @Volatile private var listUnread = false
    // Read once, when Places is first shown or search first needs it.
    private val cities by lazy {
        scope.async(Dispatchers.Default) {
            val list = try {
                openList?.invoke()?.bufferedReader()?.useLines { CityList.of(source.places, it) }
            } catch (_: IOException) {
                listUnread = true
                null
            } ?: CityList.of(source.places)
            // A search for nothing folds the country names now, so the first real one is as quick as the rest.
            list.also { it.matching("qqqq") }
        }
    }
    private var matching: Job? = null
    private var suggesting: Job? = null
    private var remembering: Job? = null

    private class Change(
        val blocks: Boolean,
        val opens: Boolean,
        /** For an Undo, what it puts back. Removals still waiting when it was tapped add theirs. */
        val undoes: MutableList<Removed>?,
        val save: suspend () -> SavedPlaces,
    )
    // Changes to the saved places, oldest first. One leaves when it is saved, so a failed one is still here.
    private val waiting = ArrayDeque<Change>()
    private var saving = false

    init {
        load()
        if (state.value.overlay == Overlay.Search) openSearch()
    }

    fun load() = transact(blocks = true) { store.load() }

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
            mutable.value = state.value.copy(searched = query, results = emptyList(), online = Online.NotAsked)
        } else if (state.value.overlay == Overlay.Search) {
            match(query)
        }
    }

    /** A row of search. A saved place opens at once, another is previewed, and either becomes recent. */
    fun choose(place: Place) {
        if (state.value.busy) return
        recents?.let { remember { it.add(place) } }
        if (place.id in state.value.saved?.ids.orEmpty()) select(place) else preview(place)
    }

    /** The keyboard's Done. It opens the best match, once what is typed has its answer. */
    fun chooseBest() {
        val now = state.value
        if (now.searched == now.query) now.results.firstOrNull()?.let(::choose)
    }

    fun clearRecents() {
        recents?.let {
            remember { it.clear() }
            suggest()
        }
    }

    private fun remember(change: suspend () -> Unit) {
        val earlier = remembering
        remembering = scope.launch {
            earlier?.join()
            change()
        }
    }

    private fun suggest() {
        suggesting?.cancel()
        suggesting = scope.launch {
            val list = cities.await()
            remembering?.join()
            val recent = recents?.read().orEmpty()
            val taken = state.value.saved?.ids.orEmpty() + recent.map { it.id }
            val popular = withContext(Dispatchers.Default) {
                list.popular(Locale.getDefault().country, LocalDate.now().toEpochDay(), taken)
            }
            mutable.value = state.value.copy(recents = recent, popular = popular.take((SPOTS - recent.size).coerceAtLeast(0)))
        }
    }

    private fun openSearch() {
        cities.start()
        suggest()
        val query = state.value.query
        // An ask that a preview cancelled starts over.
        val unfinished = query != state.value.searched || state.value.online in listOf(Online.Asking, Online.Waiting)
        if (query.isNotBlank() && unfinished) match(query)
    }

    private fun match(query: String) {
        // A cancelled match never reaches the screen, so an older one can't replace a newer one.
        matching?.cancel()
        matching = scope.launch {
            val list = cities.await()
            val found = withContext(Dispatchers.Default) { list.matching(query) }
            val text = query.trim()
            if (found.isNotEmpty() || online == null || listUnread || !online.asksFor(text)) {
                answer(query, found)
                return@launch
            }
            // The app's own language, which is English unless the phone is in Spanish.
            val language = if (Locale.getDefault().language == "es") "es" else "en"
            val hits = online.known(text, language) ?: run {
                answer(query, emptyList(), Online.Asking)
                delay(pause)
                // No question is free yet, so this one goes by itself when one is. Typing or leaving cancels it.
                while (online.waitNanos() > 0) {
                    answer(query, emptyList(), Online.Waiting)
                    // The whole app's count can free up sooner than it says.
                    delay(minOf(online.waitNanos() / 1_000_000 + 1, 1_000))
                }
                answer(query, emptyList(), Online.Asking)
                when (val reply = online.ask(text, language)) {
                    is PlaceAnswer.Found -> reply.hits
                    is PlaceAnswer.Failed -> {
                        answer(query, emptyList(), if (reply.offline) Online.Offline else Online.Failed)
                        return@launch
                    }
                }
            }
            val places = withContext(Dispatchers.Default) { list.online(hits) }
            answer(query, places, if (places.isEmpty()) Online.Nothing else Online.NotAsked)
        }
    }

    private fun answer(query: String, results: List<Place>, online: Online = Online.NotAsked) {
        mutable.value = state.value.copy(searched = query, results = results, online = online)
    }

    private fun show(overlay: Overlay, preview: Place? = null) {
        if (state.value.busy) return
        // The message about the failed changes goes away here, and they go with it. The list shows what is saved.
        // An Undo stays, or its places would be gone for good. A removal it waited for never happened.
        if (state.value.failed) waiting.retainAll { it.undoes != null }
        handle["search"] = overlay == Overlay.Search
        handle["preview"] = preview?.stored()
        if (overlay != Overlay.Search) matching?.cancel()
        if (overlay == Overlay.None) changeQuery("")
        mutable.value = state.value.copy(overlay = overlay, preview = preview, failed = false)
        if (overlay == Overlay.Search) openSearch()
        // Tries an Undo that stayed again. If that fails too, the message is back.
        if (waiting.isNotEmpty()) retry()
    }

    fun select(place: Place) = transact(blocks = true, opens = true) { store.select(place) }

    /** Home can't be removed. */
    fun remove(place: Place) {
        if (place.id == source.home.id) return
        transact {
            val (saved, gone) = store.remove(place)
            if (gone != null) {
                // An Undo tapped while this waited puts it back too, so there is no message to show for it.
                val undo = waiting.firstNotNullOfOrNull { it.undoes }
                if (undo != null) undo += gone
                else mutable.value = state.value.copy(removed = state.value.removed + gone)
            }
            saved
        }
    }

    /** Puts back every place in [PlacesState.removed], and any whose removal is still waiting. */
    fun undo() {
        val gone = state.value.removed.toMutableList()
        transact(undoes = gone) {
            val saved = store.undo(gone)
            mutable.value = state.value.copy(removed = state.value.removed - gone.toSet())
            saved
        }
    }

    /** The message with Undo went away. The next removal starts a new one. */
    fun forgetRemoved() {
        mutable.value = state.value.copy(removed = emptyList())
    }

    fun moveUp(place: Place) = transact { store.move(place) { it - 1 } }
    fun moveDown(place: Place) = transact { store.move(place) { it + 1 } }
    /** [position] counts from 0, after Home. */
    fun moveTo(place: Place, position: Int) = transact { store.move(place) { position } }

    private fun transact(
        blocks: Boolean = false, opens: Boolean = false, undoes: MutableList<Removed>? = null, save: suspend () -> SavedPlaces,
    ) {
        // A second tap while a place opens is the same tap, so it is the one thing that doesn't wait.
        if (blocks && state.value.busy) return
        // Only Try again opens a place that failed to open. Any other change would send the person to Forecast.
        if (state.value.failed) waiting.removeAll { it.blocks }
        waiting += Change(blocks, opens, undoes, save)
        retry()
    }

    /** Saves what is waiting, in order. After a failure, this is Try again. */
    fun retry() {
        mutable.value = state.value.copy(busy = waiting.any { it.blocks }, failed = false)
        if (saving || waiting.isEmpty()) return
        saving = true
        scope.launch {
            // Leaving the app doesn't drop the changes that haven't had their turn.
            withContext(NonCancellable) {
                try {
                    while (waiting.isNotEmpty()) {
                        val change = waiting.first()
                        val saved = change.save()
                        waiting.removeFirst()
                        val opened = state.value.opened + if (change.opens) 1 else 0
                        mutable.value = state.value.copy(saved = saved, busy = waiting.any { it.blocks }, opened = opened)
                        if (change.opens) show(Overlay.None)
                        // Search restored before the places were read doesn't know yet which are saved.
                        else if (state.value.overlay == Overlay.Search) suggest()
                    }
                } catch (_: IOException) {
                    mutable.value = state.value.copy(busy = false, failed = true)
                }
                saving = false
            }
        }
    }
}
