package io.github.information89.solstice

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.*
import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.Place
import io.github.information89.solstice.weather.Samples
import java.io.File
import java.io.IOException
import java.time.ZoneId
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
    /** What is shown: places of the catalog, in its order. */
    private fun saved(selected: String, vararg ids: String) =
        SavedPlaces(Samples.places.filter { it.id in ids }, selected)
    private suspend fun PlaceStore.select(id: String) = select(Samples.places.single { it.id == id })
    private val both = saved(paris, home, tokyo, paris)
    private val onlyHome = saved(home, home)

    @Test fun anUnknownIdSurvivesOpeningAnotherPlace() {
        run { _, data ->
            data.edit {
                it[saved] = setOf(home, "later-city")
                it[selected] = "later-city"
            }
        }
        assertEquals(onlyHome, load())
        run { store, data ->
            assertEquals(saved(tokyo, home, tokyo), store.select(tokyo))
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
        run { store, _ -> assertEquals(both.copy(selected = tokyo), store.select(tokyo)) }
        assertEquals(both.copy(selected = tokyo), load())
    }

    private val checksum = longPreferencesKey("checksum")
    private val format = intPreferencesKey("format")
    private fun inFile() = run { _, data -> data.data.first()[saved] }

    /** The file once for each byte inside each id, with only that byte changed. */
    private fun damagedIds(file: File): Sequence<ByteArray> {
        val whole = file.readBytes()
        val offsets = both.ids.flatMap { id ->
            val bytes = id.toByteArray()
            val starts = (0..whole.size - bytes.size).filter { at -> bytes.indices.all { whole[at + it] == bytes[it] } }
            assertTrue(id, starts.isNotEmpty())
            starts.flatMap { at -> at until at + bytes.size }
        }
        return offsets.asSequence().flatMap { at ->
            listOf(1, 0x20, 0x80).map { bit -> whole.clone().also { it[at] = (it[at].toInt() xor bit).toByte() } }
        }
    }

    @Test fun aChangedByteInAnIdOfTheFileLosesNoPlace() {
        saveTwo()
        val spare = copy.readBytes()
        for (bytes in damagedIds(main)) {
            main.writeBytes(bytes)
            assertEquals(both, load())
            assertEquals(both.ids, inFile())
            assertArrayEquals(spare, copy.readBytes())
        }
    }

    @Test fun aChangedByteInAnIdOfTheCopyLosesNoPlace() {
        saveTwo()
        val spare = copy.readBytes()
        for (bytes in damagedIds(copy)) {
            copy.writeBytes(bytes)
            assertEquals(both, load())
            assertEquals(both.ids, inFile())
            assertArrayEquals(spare, copy.readBytes())
            // The damaged copy is never used, even with nothing else to go on.
            val whole = main.readBytes()
            copy.writeBytes(bytes)
            main.writeBytes(ByteArray(0))
            assertEquals(onlyHome, load())
            main.writeBytes(whole)
            copy.writeBytes(spare)
        }
    }

    @Test fun aFileFromBeforeTheChecksumLoadsAndGetsOneOnTheNextSave() {
        run { _, data ->
            data.edit {
                it[saved] = both.ids
                it[selected] = both.selected
            }
        }
        assertEquals(both, load())
        run { store, data ->
            store.select(tokyo)
            assertNotNull(data.data.first()[checksum])
            assertEquals(1, data.data.first()[format])
        }
    }

    private fun assertLeftAlone(shown: SavedPlaces) {
        val file = main.readBytes()
        val spare = copy.readBytes()
        assertEquals(shown, load())
        run { store, _ -> assertThrows(IOException::class.java) { runBlocking { store.select(tokyo) } } }
        assertArrayEquals(file, main.readBytes())
        assertArrayEquals(spare, copy.readBytes())
    }

    @Test fun aNewerFileIsNeverWritten() {
        saveTwo()
        // It can still be read, and holds less than the copy.
        run { _, data ->
            data.edit {
                it[format] = 2
                it[saved] = setOf(home, tokyo)
                it[selected] = tokyo
            }
        }
        assertLeftAlone(saved(tokyo, home, tokyo))
        // It keeps the list in a way this version can't read.
        run { _, data -> data.edit { it[stringPreferencesKey("saved")] = "$home,$tokyo" } }
        assertLeftAlone(both)
        copy.writeText("not a whole list")
        assertLeftAlone(saved(home, home))
    }

    @Test fun twoDamagedFilesStillShowWhatCanBeRead() {
        saveTwo()
        run { _, data -> data.edit { it[saved] = setOf(home, tokyo, "damaged") } }
        copy.writeText("not a whole list")
        assertEquals(saved(home, home, tokyo), load())
        assertEquals("not a whole list", copy.readText())
    }

    @Test fun aDamagedFormatNumberIsRepairedAndSavingWorks() {
        saveTwo()
        val whole = main.readBytes()
        // The number is the last byte of the file.
        assertEquals(1, whole.last().toInt())
        for (value in 0..255) {
            main.writeBytes(whole.clone().also { it[it.lastIndex] = value.toByte() })
            assertEquals(both, load())
            run { store, data ->
                assertEquals(1, data.data.first()[format])
                assertEquals(tokyo, store.select(tokyo).selected)
                store.select(paris)
            }
        }
    }

    @Test fun aNumberThatIsMissingOrHigherIsRepairedByLoadOrSave() {
        saveTwo()
        for (number in listOf(null, -1, 2, Int.MAX_VALUE)) {
            fun damage() = run { _, data ->
                data.edit { if (number == null) it.remove(format) else it[format] = number }
            }
            damage()
            assertEquals(both, load())
            run { _, data -> assertEquals(1, data.data.first()[format]) }
            damage()
            run { store, data ->
                store.select(paris)
                assertEquals(1, data.data.first()[format])
            }
        }
    }

    @Test fun aNewerFileThatListsTheSamePlacesIsNeverWritten() {
        saveTwo()
        run { _, data ->
            data.edit {
                it[format] = 2
                it[checksum] = StoredPlaces(both.ids, both.selected).checksum(2)
            }
        }
        assertLeftAlone(both)
    }

    // A city of the list in the app, as search would give it.
    private val lima = Place("gn:3936456", "Lima", "Lima Province", "Peru", ZoneId.of("America/Lima"),
        latitude = -12.04, longitude = -77.03, countryCode = "PE")

    @Test fun placesSavedByAnOlderVersionStayWhenAListedCityIsAdded() {
        val tijuana = "mx-tij"
        val paris = "fr-par"
        // As the version before the list wrote it.
        run { _, data ->
            data.edit {
                it[saved] = setOf(tijuana, paris)
                it[selected] = paris
                it[checksum] = StoredPlaces(setOf(tijuana, paris), paris).checksum(1)
                it[format] = 1
            }
        }
        assertEquals(saved(paris, tijuana, paris), load())
        run { store, _ -> store.select(lima) }
        val shown = load()
        assertEquals(listOf(tijuana, paris, lima.id), shown.places.map { it.id })
        assertEquals(lima.id, shown.selected)
        // What an older version knows is still there for it.
        assertTrue(inFile()!!.containsAll(setOf(tijuana, paris)))
    }

    @Test fun aListedCitySurvivesAReloadAndADamagedFileThroughTheCopy() {
        run { store, _ -> store.select(lima) }
        assertEquals(lima, load().current)
        cut()
        assertEquals(lima, load().current)
        main.writeBytes(ByteArray(0))
        assertEquals(lima, load().current)
        // A changed byte in its description is found by the checksum.
        val whole = main.readBytes()
        val at = String(whole, Charsets.ISO_8859_1).indexOf("-12.04")
        main.writeBytes(whole.clone().also { it[at + 1] = '3'.code.toByte() })
        assertEquals(lima, load().current)
    }

    @Test fun choosingASavedCityAgainReplacesItsDescription() {
        run { store, _ -> store.select(lima) }
        val moved = lima.copy(name = "Lima Centro")
        run { store, _ ->
            store.select(tokyo)
            assertEquals(listOf(home, tokyo, lima.id), store.select(moved).places.map { it.id })
        }
        assertEquals(moved, load().current)
        assertEquals(setOf(home, tokyo, moved.stored()), inFile())
        assertTrue(moved.stored() in copy.readText())
    }

    @Test fun aBrokenDescriptionStaysInTheFileAndIsNotShown() {
        val broken = "gn:1\tTown\t\tGB\tnowhere\t2.0\tEurope/London"
        run { _, data ->
            data.edit {
                it[saved] = setOf(home, broken)
                it[selected] = broken
            }
        }
        assertEquals(onlyHome, load())
        run { store, _ -> assertEquals(listOf(home, tokyo), store.select(tokyo).places.map { it.id }) }
        assertTrue(broken in inFile()!!)
        assertTrue(broken in copy.readText().split("\n"))
    }
}
