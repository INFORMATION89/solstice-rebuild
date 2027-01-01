package io.github.information89.solstice.places

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import io.github.information89.solstice.weather.Place
import io.github.information89.solstice.weather.WeatherSource
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

val Context.placeData by preferencesDataStore(
    name = "places",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

// Raised when the file changes in a way an older version would damage by writing to it.
// Every later version must sign its own number in the checksum: one that matches ours means the number is damaged.
private const val FORMAT = 1

/** What removing [place] took out of the file, for Undo to put back. */
class Removed internal constructor(
    val place: Place,
    internal val stored: List<String>,
    /** Where it was among all the saved ids, known to this version or not. */
    internal val spot: Int,
    /** The selected string, if this was the open place. */
    internal val selected: String?,
)

class PlaceStore(
    private val data: DataStore<Preferences>,
    private val source: WeatherSource,
    /** Where the second copy is kept. Null keeps none. */
    private val copy: File? = null,
) {
    private val saved = stringSetPreferencesKey("saved")
    private val selected = stringPreferencesKey("selected")
    private val checksum = longPreferencesKey("checksum")
    private val format = intPreferencesKey("format")
    // A checksum, then every short id in the order the person picked, a line each. Older versions leave it as it is.
    private val order = stringPreferencesKey("order")

    // Even valid protobuf can contain values with unexpected key types.
    private fun ids(prefs: Preferences) =
        (prefs.asMap()[saved] as? Set<*>)?.filterIsInstance<String>().orEmpty().toSet()

    private fun chosen(prefs: Preferences) = prefs.asMap()[selected] as? String

    /** The order line. Null when it is missing or damaged. */
    private fun line(prefs: Preferences): List<String>? {
        val lines = (prefs.asMap()[order] as? String)?.split("\n") ?: return null
        return lines.drop(1).takeIf { lines[0] == checksumOf(it).toString() }
    }

    private fun picked(prefs: Preferences, spare: StoredPlaces?) = line(prefs) ?: spare?.order.orEmpty()

    /** The short id of everything in [ids], in the [picked] order. What that lacks goes last, as [SavedPlaces] sorts it. */
    private fun ordered(ids: Set<String>, picked: List<String>): List<String> {
        val sorted = SavedPlaces.restore(source.home, source.places, ids, null).places.map { it.id }
        val all = sorted + ids.map(::shortId).sorted()
        return (listOf(source.home.id) + picked.filter { it in all } + all).distinct()
    }

    private fun newer(prefs: Preferences) =
        ((prefs.asMap()[format] as? Number)?.toLong() ?: 0) > FORMAT && !signed(prefs)

    /** Saved by this format, whatever the number now says. */
    private fun signed(prefs: Preferences) = prefs.asMap()[checksum] != null && !mismatched(prefs)

    /** Files saved before there was a checksum have none, and are taken as they are. */
    private fun mismatched(prefs: Preferences): Boolean {
        val sum = prefs.asMap()[checksum] ?: return false
        val chosen = chosen(prefs) ?: return true
        return sum != StoredPlaces(ids(prefs), chosen).checksum(FORMAT)
    }

    /** Every save writes both values, so a file that lacks either isn't whole. */
    private fun stored(prefs: Preferences): StoredPlaces? {
        val ids = ids(prefs)
        val chosen = chosen(prefs)
        return if (newer(prefs) || mismatched(prefs) || ids.isEmpty() || chosen == null) null
        else StoredPlaces(ids + chosen, chosen)
    }

    private fun MutablePreferences.save(ids: Set<String>, chosen: String, picked: List<String>) {
        val places = ordered(ids, picked)
        this[saved] = ids
        this[selected] = chosen
        this[checksum] = StoredPlaces(ids, chosen).checksum(FORMAT)
        this[order] = (listOf(checksumOf(places).toString()) + places).joinToString("\n")
        this[format] = FORMAT
    }

    // Damage leaves the file empty, once the corruption handler has replaced it, short of a value, or
    // with a list that doesn't match its checksum. Only that last one holds ids that can't be trusted.
    private fun MutablePreferences.restore(spare: StoredPlaces?) {
        if (spare == null || newer(this) || stored(this) != null) return
        if (mismatched(this)) return save(spare.ids, spare.selected, picked(this, spare))
        val all = merged(spare.ids, ids(this) + listOfNotNull(chosen(this)))
        save(all.values.toSet(), chosen(this) ?: all.getValue(shortId(spare.selected)), picked(this, spare))
    }

    // Two stored strings with one short id are one place, and the later one stays.
    private fun merged(older: Collection<String>, newer: Collection<String>) = (older + newer).associateBy(::shortId)

    private fun damagedNumber(prefs: Preferences) = signed(prefs) && prefs.asMap()[format] != FORMAT

    /** The list may be whole while only the copy still knows its order. */
    private fun lostOrder(prefs: Preferences, spare: StoredPlaces?) =
        !newer(prefs) && line(prefs) == null && spare?.order != null

    private fun MutablePreferences.repair(spare: StoredPlaces?) {
        restore(spare)
        if (damagedNumber(this)) this[format] = FORMAT
        if (lostOrder(this, spare)) stored(this)?.let { save(it.ids, it.selected, picked(this, spare)) }
    }

    private fun decode(prefs: Preferences, spare: StoredPlaces?) =
        SavedPlaces.restore(source.home, source.places, ids(prefs), chosen(prefs), picked(prefs, spare))

    private suspend fun readCopy() = copy?.let { withContext(Dispatchers.IO) { it.readPlaces() } }

    // Only a whole list is copied, so what damage left behind never replaces a good copy.
    private suspend fun keepCopy(prefs: Preferences, spare: StoredPlaces?) {
        val file = copy ?: return
        val places = stored(prefs) ?: return
        val order = ordered(places.ids, picked(prefs, spare))
        val ids = places.ids.sortedBy { order.indexOf(shortId(it)) }
        withContext(Dispatchers.IO) {
            file.writePlaces(StoredPlaces(ids.toSet(), places.selected, ids.map(::shortId).distinct()))
        }
    }

    suspend fun load(): SavedPlaces {
        var prefs = data.data.first()
        val spare = readCopy()
        if (damagedNumber(prefs) || lostOrder(prefs, spare) || spare != null && !newer(prefs) && stored(prefs) == null) {
            prefs = try {
                data.edit { it.repair(spare) }
            } catch (_: IOException) {
                // The places still show, and the next save puts them back in the file.
                prefs.toMutablePreferences().apply { repair(spare) }
            }
        }
        keepCopy(prefs, spare)
        // A newer version may keep the list in a form this one can't read.
        return if (spare != null && newer(prefs) && ids(prefs).isEmpty()) {
            SavedPlaces.restore(source.home, source.places, spare.ids, spare.selected, spare.order.orEmpty())
        } else {
            decode(prefs, spare)
        }
    }

    /** One write of the file, then the copy. [change] gets every stored string, the selected one and the order. */
    private suspend fun edit(
        change: MutablePreferences.(ids: Set<String>, chosen: String, order: List<String>) -> Unit,
    ): SavedPlaces {
        val spare = readCopy()
        val prefs = data.edit { prefs ->
            // Thrown from in here, nothing is written, and the app says the save failed.
            if (newer(prefs)) throw IOException("The saved places are from a newer version")
            // Also for a change that turns out to change nothing, so no damage waits for the next one.
            prefs.repair(spare)
            val chosen = chosen(prefs) ?: source.home.id
            val ids = ids(prefs) + source.home.id + chosen
            prefs.change(ids, chosen, ordered(ids, picked(prefs, spare)))
        }
        keepCopy(prefs, spare)
        return decode(prefs, spare)
    }

    suspend fun select(place: Place): SavedPlaces {
        val next = place.stored()
        // Nothing is saved that couldn't be shown again.
        require(placeFrom(next, source.places) != null)
        return edit { ids, chosen, order ->
            // Ids this version doesn't know stay in the file, for a version that does.
            save(merged(ids, listOf(chosen, next)).values.toSet(), next, order)
        }
    }

    /** Removing the open place opens Home. Without a [Removed], the place was already gone. */
    suspend fun remove(place: Place): Pair<SavedPlaces, Removed?> {
        require(place.id != source.home.id)
        var removed: Removed? = null
        val saved = edit { ids, chosen, order ->
            // Two stored strings can have one short id, and both are this place.
            val gone = ids.filter { shortId(it) == place.id }
            if (gone.isEmpty()) return@edit
            val open = shortId(chosen) == place.id
            removed = Removed(place, gone, order.indexOf(place.id), chosen.takeIf { open })
            save(ids - gone.toSet(), if (open) source.home.id else chosen, order)
        }
        return saved to removed
    }

    /** Puts back what was removed, given in the order it went, and opens the one that was open. */
    suspend fun undo(removed: List<Removed>) = edit { ids, chosen, order ->
        val all = ids.toMutableSet()
        val spots = order.toMutableList()
        var open = chosen
        // The last one removed goes back first, so each finds its spot as it left it.
        for (gone in removed.asReversed()) {
            // Added again since then.
            if (gone.place.id in spots) continue
            all += gone.stored
            spots.add(gone.spot.coerceAtMost(spots.size), gone.place.id)
            // A place opened after the removal stays open.
            if (gone.selected != null && shortId(open) == source.home.id) open = gone.selected
        }
        save(all, open, spots)
    }

    /** [to] gets the place's position among the shown places after Home, from 0, and gives the new one. */
    suspend fun move(place: Place, to: (Int) -> Int) = edit { ids, chosen, order ->
        val shown = SavedPlaces.restore(source.home, source.places, ids, null, order).places.drop(1).map { it.id }
        val from = shown.indexOf(place.id)
        if (from < 0) return@edit
        val moved = (shown - place.id).toMutableList()
        moved.add(to(from).coerceIn(0, moved.size), place.id)
        // Only the spots of shown places change hands, so ids this version doesn't know keep theirs.
        val next = moved.iterator()
        save(ids, chosen, order.map { if (it in shown) next.next() else it })
    }
}
