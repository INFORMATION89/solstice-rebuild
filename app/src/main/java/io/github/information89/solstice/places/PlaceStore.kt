package io.github.information89.solstice.places

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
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

class PlaceStore(
    private val data: DataStore<Preferences>,
    private val source: WeatherSource,
    /** Where the second copy is kept. Null keeps none. */
    private val copy: File? = null,
) {
    private val saved = stringSetPreferencesKey("saved")
    private val selected = stringPreferencesKey("selected")

    // Even valid protobuf can contain values with unexpected key types.
    private fun ids(prefs: Preferences) =
        (prefs.asMap()[saved] as? Set<*>)?.filterIsInstance<String>().orEmpty().toSet()

    private fun chosen(prefs: Preferences) = prefs.asMap()[selected] as? String

    /** Every save writes both values, so a file that lacks either isn't whole. */
    private fun stored(prefs: Preferences): StoredPlaces? {
        val ids = ids(prefs)
        val chosen = chosen(prefs)
        return if (ids.isEmpty() || chosen == null) null else StoredPlaces(ids + chosen, chosen)
    }

    // Damage leaves the file empty, once the corruption handler has replaced it, or short of a value.
    private fun MutablePreferences.restore(spare: StoredPlaces?) {
        if (spare == null || stored(this) != null) return
        this[saved] = ids(this) + spare.ids
        this[selected] = chosen(this) ?: spare.selected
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
        if (spare != null && stored(prefs) == null) {
            prefs = try {
                data.edit { it.restore(spare) }
            } catch (_: IOException) {
                // The places still show, and the next save puts them back in the file.
                prefs.toMutablePreferences().apply { restore(spare) }
            }
        }
        keepCopy(prefs)
        return decode(prefs)
    }

    suspend fun select(id: String): SavedPlaces {
        require(source.places.any { it.id == id })
        val spare = readCopy()
        val prefs = data.edit { prefs ->
            prefs.restore(spare)
            // Ids this version doesn't know stay in the file, for a version that does.
            prefs[saved] = ids(prefs) + listOfNotNull(source.home.id, chosen(prefs), id)
            prefs[selected] = id
        }
        keepCopy(prefs)
        return decode(prefs)
    }
}
