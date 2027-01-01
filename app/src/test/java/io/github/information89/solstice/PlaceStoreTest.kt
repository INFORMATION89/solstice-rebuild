package io.github.information89.solstice

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.*
import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.Samples
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PlaceStoreTest {
    @get:Rule val folder = TemporaryFolder()
    private val main by lazy { File(folder.root, "places.preferences_pb") }
    private val copy by lazy { File(folder.root, "places") }
    private val saved = stringSetPreferencesKey("saved")
    private val selected = stringPreferencesKey("selected")
    private val home = Samples.home.id
    private val tokyo = Samples.places.single { it.name == "Tokyo" }.id
    private val paris = Samples.places.first { it.name == "Paris" }.id

    /** One run of the app: the files are opened, used and let go. */
    private fun <T> run(spare: File = copy, block: suspend (PlaceStore, DataStore<Preferences>) -> T): T = runBlocking {
        val job = Job()
        val data = PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = CoroutineScope(Dispatchers.IO + job),
        ) { main }
        try {
            block(PlaceStore(data, Samples, spare), data)
        } finally {
            job.cancelAndJoin()
        }
    }

    private fun saveTwo() = run { store, _ ->
        store.select(tokyo)
        store.select(paris)
    }
    private fun load() = run { store, _ -> store.load() }
    private fun cut() = main.writeBytes(main.readBytes().dropLast(5).toByteArray())
    private val both = SavedPlaces(setOf(home, tokyo, paris), paris)
    private val onlyHome = SavedPlaces(setOf(home), home)

    @Test fun anUnknownIdSurvivesOpeningAnotherPlace() {
        run { _, data ->
            data.edit {
                it[saved] = setOf(home, "later-city")
                it[selected] = "later-city"
            }
        }
        assertEquals(onlyHome, load())
        run { store, data ->
            assertEquals(SavedPlaces(setOf(home, tokyo), tokyo), store.select(tokyo))
            assertEquals(setOf(home, tokyo, "later-city"), data.data.first()[saved])
        }
        assertTrue("later-city" in copy.readText().lines())
    }

    @Test fun aCutFileBringsThePlacesBack() {
        saveTwo()
        cut()
        assertEquals(both, load())
        assertEquals(both, load())
    }

    @Test fun anEmptyOrMissingFileBringsThePlacesBack() {
        saveTwo()
        main.writeBytes(ByteArray(0))
        assertEquals(both, load())
        assertTrue(main.delete())
        assertEquals(both, load())
    }

    @Test fun aFileThatLostAWholeValueBringsThePlacesBack() {
        saveTwo()
        run { _, data -> data.edit { it.remove(saved) } }
        assertEquals(both, load())
        run { _, data -> data.edit { it.remove(selected) } }
        assertEquals(both, load())
    }

    @Test fun twoDamagedFilesGiveHome() {
        saveTwo()
        cut()
        copy.writeText("not a whole list")
        assertEquals(onlyHome, load())
        // Nothing that damage left behind is written over the copy.
        assertEquals("not a whole list", copy.readText())
    }

    @Test fun aCopyThatCannotBeWrittenDoesNotFailASave() {
        val nowhere = File(folder.root, "missing/places")
        run(nowhere) { store, _ -> assertEquals(tokyo, store.select(tokyo).selected) }
        run(nowhere) { store, _ -> assertEquals(tokyo, store.load().selected) }
    }

    @Test fun placesSavedBeforeThereWasACopyGetOneOnLoad() {
        saveTwo()
        assertTrue(copy.delete())
        assertEquals(both, load())
        cut()
        assertEquals(both, load())
    }

    @Test fun aSaveAfterACutFileKeepsTheRestoredPlaces() {
        saveTwo()
        cut()
        run { store, _ -> assertEquals(SavedPlaces(both.ids, tokyo), store.select(tokyo)) }
        assertEquals(SavedPlaces(both.ids, tokyo), load())
    }
}
