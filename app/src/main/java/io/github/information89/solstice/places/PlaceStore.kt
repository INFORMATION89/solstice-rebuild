package io.github.information89.solstice.places

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import io.github.information89.solstice.weather.ForecastSource
import kotlinx.coroutines.flow.first

val Context.placeData by preferencesDataStore(
    name = "places",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class PlaceStore(private val data: DataStore<Preferences>, private val source: ForecastSource) {
    private val saved = stringSetPreferencesKey("saved")
    private val selected = stringPreferencesKey("selected")

    private fun decode(prefs: Preferences): SavedPlaces {
        // Even valid protobuf can contain values with unexpected key types.
        val values = prefs.asMap()
        val ids = (values[saved] as? Set<*>)?.filterIsInstance<String>().orEmpty()
        return SavedPlaces.restore(source.home, source.places, ids.toSet(), values[selected] as? String)
    }

    suspend fun load() = decode(data.data.first())

    suspend fun select(id: String): SavedPlaces {
        require(source.places.any { it.id == id })
        return decode(data.edit { prefs ->
            val next = decode(prefs).select(id)
            prefs[saved] = next.ids
            prefs[selected] = next.selected
        })
    }
}
