package io.github.information89.solstice

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.Samples
import java.io.IOException
import kotlinx.coroutines.flow.flow
import org.junit.Assert.*
import org.junit.Test

class PlaceRecoveryTest {
    @Test fun retryReadAndKeepPreviewOnWriteFailure() {
        val store = object : DataStore<Preferences> {
            var offline = true
            override val data = flow {
                if (offline) throw IOException()
                emit(preferencesOf(stringPreferencesKey("saved") to "wrong type"))
            }
            override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
                throw IOException()
            }
        }
        val place = Samples.places.single { it.name == "Tokyo" }
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val handle = SavedStateHandle(mapOf("preview" to place.id, "query" to "tok"))
            val model = PlacesViewModel(Samples, PlaceStore(store, Samples), handle)
            assertTrue(model.state.value.failed)
            store.offline = false
            model.load()
            assertEquals(Samples.home.id, model.state.value.saved?.selected)
            assertEquals(place, model.state.value.preview)
            model.select(place)
            assertTrue(model.state.value.failed)
            assertEquals(Overlay.Preview, model.state.value.overlay)
            assertEquals(Samples.home.id, model.state.value.saved?.selected)
            model.back()
            assertEquals(Overlay.Search, model.state.value.overlay)
            assertEquals("tok", model.state.value.query)
        }
    }
}
