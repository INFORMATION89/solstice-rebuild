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

    // Even valid protobuf can contain values with unexpected key types.
    private fun ids(prefs: Preferences) =
        (prefs.asMap()[saved] as? Set<*>)?.filterIsInstance<String>().orEmpty().toSet()

    private fun chosen(prefs: Preferences) = prefs.asMap()[selected] as? String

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

    private fun MutablePreferences.save(ids: Set<String>, chosen: String) {
        this[saved] = ids
        this[selected] = chosen
        this[checksum] = StoredPlaces(ids, chosen).checksum(FORMAT)
        this[format] = FORMAT
    }

    // Damage leaves the file empty, once the corruption handler has replaced it, short of a value, or
    // with a list that doesn't match its checksum. Only that last one holds ids that can't be trusted.
    private fun MutablePreferences.restore(spare: StoredPlaces?) {
        if (spare == null || newer(this) || stored(this) != null) return
        if (mismatched(this)) return save(spare.ids, spare.selected)
        val all = merged(spare.ids, ids(this) + listOfNotNull(chosen(this)))
        save(all.values.toSet(), chosen(this) ?: all.getValue(shortId(spare.selected)))
    }

    // Two stored strings with one short id are one place, and the later one stays.
    private fun merged(older: Collection<String>, newer: Collection<String>) = (older + newer).associateBy(::shortId)

    private fun damagedNumber(prefs: Preferences) = signed(prefs) && prefs.asMap()[format] != FORMAT

    private fun MutablePreferences.repair(spare: StoredPlaces?) {
        restore(spare)
        if (damagedNumber(this)) this[format] = FORMAT
    }

    private fun decode(prefs: Preferences) =
        SavedPlaces.restore(source.home, source.places, ids(prefs), chosen(prefs))

    private suspend fun readCopy() = copy?.let { withContext(Dispatchers.IO) { it.readPlaces() } }

    // Only a whole list is copied, so what damage left behind never replaces a good copy.
    private suspend fun keepCopy(prefs: Preferences) {
        val file = copy ?: return
        val places = stored(prefs) ?: return
        withContext(Dispatchers.IO) { file.writePlaces(places) }
    }

    suspend fun load(): SavedPlaces {
        var prefs = data.data.first()
        val spare = readCopy()
        if (damagedNumber(prefs) || spare != null && !newer(prefs) && stored(prefs) == null) {
            prefs = try {
                data.edit { it.repair(spare) }
            } catch (_: IOException) {
                // The places still show, and the next save puts them back in the file.
                prefs.toMutablePreferences().apply { repair(spare) }
            }
        }
        keepCopy(prefs)
        // A newer version may keep the list in a form this one can't read.
        return if (spare != null && newer(prefs) && ids(prefs).isEmpty()) {
            SavedPlaces.restore(source.home, source.places, spare.ids, spare.selected)
        } else {
            decode(prefs)
        }
    }

    suspend fun select(place: Place): SavedPlaces {
        val next = place.stored()
        // Nothing is saved that couldn't be shown again.
        require(placeFrom(next, source.places) != null)
        val spare = readCopy()
        val prefs = data.edit { prefs ->
            // Thrown from in here, nothing is written, and the app says the save failed.
            if (newer(prefs)) throw IOException("The saved places are from a newer version")
            prefs.restore(spare)
            // Ids this version doesn't know stay in the file, for a version that does.
            prefs.save(merged(ids(prefs), listOfNotNull(source.home.id, chosen(prefs), next)).values.toSet(), next)
        }
        keepCopy(prefs)
        return decode(prefs)
    }
}
