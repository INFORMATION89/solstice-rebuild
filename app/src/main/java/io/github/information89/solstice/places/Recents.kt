package io.github.information89.solstice.places

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import android.content.Context
import io.github.information89.solstice.weather.Place
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first

// Its own file, so nothing that happens to it can touch the saved places.
val Context.recentData by preferencesDataStore(
    name = "recents",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

// The stored strings of the saved places, one a line, newest first. stored() leaves no line breaks in them.
private val opened = stringPreferencesKey("opened")
private const val MOST_RECENTS = 10

/** The places last opened from search. Losing them is harmless, so a file that can't be used means none. */
class RecentStore(private val data: DataStore<Preferences>, private val catalog: List<Place>) {
    suspend fun read(): List<Place> = lines(data.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }.first())
        .mapNotNull { placeFrom(it, catalog) }.distinctBy { it.id }.take(MOST_RECENTS)

    suspend fun add(place: Place) = write { earlier ->
        (listOf(place.stored()) + earlier.filter { shortId(it) != place.id }).take(MOST_RECENTS)
    }

    suspend fun clear() = write { emptyList() }

    // Read as whatever is there, so another kind of value is nothing rather than a crash.
    private fun lines(preferences: Preferences) =
        (preferences.asMap()[opened] as? String)?.split('\n').orEmpty()

    private suspend fun write(change: (List<String>) -> List<String>) {
        try {
            data.edit { it[opened] = change(lines(it)).joinToString("\n") }
        } catch (_: IOException) {
            // The list stays as it was.
        }
    }
}
