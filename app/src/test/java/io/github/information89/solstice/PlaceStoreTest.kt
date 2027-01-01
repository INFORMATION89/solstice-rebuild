package io.github.information89.solstice

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.*
import androidx.lifecycle.SavedStateHandle
import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.Place
import io.github.information89.solstice.weather.Samples
import java.io.File
import java.io.IOException
import java.time.ZoneId
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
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
        val removed = Removed(Samples.places.single { it.id == paris }, listOf(paris), 1, null)
        for (change in listOf<suspend (PlaceStore) -> Unit>(
            { it.select(tokyo) }, { it.remove(place(tokyo)) }, { it.undo(listOf(removed)) }, { it.move(place(tokyo)) { 0 } },
        )) run { store, _ -> assertThrows(IOException::class.java) { runBlocking { change(store) } } }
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
            // It keeps its spot, and the place added after it goes last.
            assertEquals(listOf(home, lima.id, tokyo), store.select(moved).places.map { it.id })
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

    private val order = stringPreferencesKey("order")
    private val seoul = Samples.places.single { it.name == "Seoul" }.id
    private fun place(id: String) = Samples.places.single { it.id == id }
    private val SavedPlaces.order get() = places.map { it.id }
    private fun shown() = load().order

    /** Saved in an order that no sorting gives: Paris, Lima, Tokyo, Seoul. Seoul is open. */
    private fun saveFour() = run { store, _ ->
        store.select(paris)
        store.select(lima)
        store.select(tokyo)
        store.select(seoul)
    }
    private val four = listOf(home, paris, lima.id, tokyo, seoul)

    @Test fun anOldFileKeepsTodaysOrderAndNewPlacesGoLast() {
        val ids = linkedSetOf(seoul, lima.stored(), "later-city", paris, home)
        val old = StoredPlaces(ids, paris)
        val today = SavedPlaces.restore(Samples.home, Samples.places, ids, paris).order
        // As the version before the order wrote both files. Its copy has no order that means anything.
        fun update() {
            main.delete()
            run { _, data ->
                data.edit {
                    it[saved] = ids
                    it[selected] = paris
                    it[checksum] = old.checksum(1)
                    it[format] = 1
                }
            }
            copy.writeText((listOf(old.checksum().toString(), paris) + ids).joinToString("") { "$it\n" })
        }
        update()
        cut()
        assertEquals(today, shown())
        update()
        assertEquals(today, shown())
        assertEquals(today, shown())
        run { store, _ -> assertEquals(today + tokyo, store.select(tokyo).order) }
        assertEquals(today + tokyo, shown())
        // The list is still signed the way an older version checks it, and that version keeps the order line.
        run { _, data ->
            val prefs = data.data.first()
            assertEquals(StoredPlaces(ids + tokyo, tokyo).checksum(1), prefs[checksum])
            assertEquals(1, prefs[format])
        }
    }

    @Test fun aDamagedOrderLineTakesTheOrderOfTheCopyThenTodays() {
        saveFour()
        val spare = copy.readBytes()
        val line = run { _, data -> data.data.first()[order]!! }
        val damage = listOf<(MutablePreferences) -> Unit>(
            { it.remove(order) },
            { it[intPreferencesKey("order")] = 3 },
            { it[order] = "" },
            { it[order] = line.replace(tokyo, "x") },
            { it[order] = line.lines().let { lines -> lines.take(1) + lines.drop(1).reversed() }.joinToString("\n") },
        )
        for (change in damage) {
            run { _, data -> data.edit { change(it) } }
            assertEquals(four, shown())
            assertArrayEquals(spare, copy.readBytes())
            // It is whole again, without the copy.
            assertEquals(line, run { _, data -> data.data.first()[order] })
        }
        for (change in damage) {
            run { _, data -> data.edit { change(it) } }
            copy.writeText("not a whole list")
            val places = load()
            assertEquals(SavedPlaces.restore(Samples.home, Samples.places, inFile()!!, seoul), places)
            assertEquals(four.toSet(), places.ids)
        }
    }

    @Test fun anOrderAloneReachesTheCopyAndOutlivesADamagedFile() {
        saveFour()
        val moved = listOf(home, seoul, paris, lima.id, tokyo)
        run { store, _ -> assertEquals(moved, store.move(place(seoul)) { 0 }.order) }
        assertEquals(moved, copy.readPlaces()!!.order)
        cut()
        assertEquals(moved, shown())
        // Past either end, a place stays at that end, and Home can't be moved.
        run { store, _ ->
            assertEquals(moved, store.move(place(seoul)) { it - 1 }.order)
            assertEquals(moved, store.move(place(tokyo)) { it + 1 }.order)
            assertEquals(moved, store.move(Samples.home) { 2 }.order)
        }
    }

    @Test fun aRemovedPlaceStaysAwayAfterDamageAndTheRestStay() {
        saveFour()
        val left = four - tokyo
        // The file is damaged when the place is removed, and again after it.
        cut()
        run { store, _ -> assertEquals(left, store.remove(place(tokyo)).first.order) }
        assertEquals(left, shown())
        cut()
        assertEquals(left, shown())
        run { store, _ -> assertEquals(left, store.select(paris).order) }
    }

    @Test fun undoPutsEveryRemovedPlaceBackInItsSpot() {
        // One id is from a later version, and Tokyo has two strings.
        val twice = "$tokyo\tTokyo"
        saveFour()
        run { _, data ->
            data.edit {
                val line = listOf(home, paris, "later-city", lima.id, tokyo, seoul)
                it[saved] = it[saved]!! + "later-city" + twice
                it[checksum] = StoredPlaces(it[saved]!!, seoul).checksum(1)
                it[order] = (listOf(checksumOf(line).toString()) + line).joinToString("\n")
            }
        }
        val file = inFile()
        val line = run { _, data -> data.data.first()[order] }
        run { store, data ->
            val removed = listOf(tokyo, paris).map { store.remove(place(it)).second!! }
            assertEquals(setOf(home, "later-city", lima.stored(), seoul), data.data.first()[saved])
            // Removing it again finds nothing to remove.
            assertNull(store.remove(place(paris)).second)
            // Moving a place leaves the unknown id in its spot.
            store.move(place(seoul)) { 0 }
            assertEquals(listOf(home, "later-city", seoul, lima.id), data.data.first()[order]!!.lines().drop(1))
            store.move(place(seoul)) { 1 }
            assertEquals(four, store.undo(removed).order)
        }
        assertEquals(file, inFile())
        assertEquals(line, run { _, data -> data.data.first()[order] })
        assertEquals(four, shown())
    }

    @Test fun removingTheOpenPlaceOpensHomeAndUndoOpensItAgain() {
        saveFour()
        run { store, _ ->
            val (left, removed) = store.remove(place(seoul))
            assertEquals(home, left.selected)
            assertEquals(four - seoul, left.order)
            assertEquals(four - seoul, store.select(paris).order)
            store.select(home)
            val back = store.undo(listOf(removed!!))
            assertEquals(seoul, back.selected)
            assertEquals(four, back.order)
        }
        run { store, _ -> store.remove(place(seoul)) }
        assertEquals(home, load().selected)
        assertEquals(four - seoul, shown())
    }

    private class Disk(val file: DataStore<Preferences>) : DataStore<Preferences> by file {
        /** How many more saves work. The rest fail. */
        var room = Int.MAX_VALUE
        override suspend fun updateData(transform: suspend (Preferences) -> Preferences) =
            if (room-- <= 0) throw IOException() else file.updateData(transform)
    }

    private suspend fun PlacesViewModel.until(done: (PlacesState) -> Boolean) = state.first(done)

    /** The four places in the app, once they are read. */
    private fun inApp(block: suspend (PlacesViewModel, Disk) -> Unit) {
        saveFour()
        run { _, data ->
            val disk = Disk(data)
            // Stands in for the main thread.
            val thread = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
            val job = Job()
            try {
                withTimeout(20_000) {
                    withContext(thread) {
                        val model = PlacesViewModel(Samples, PlaceStore(disk, Samples, copy), SavedStateHandle(),
                            testScope = CoroutineScope(thread + job))
                        model.until { it.saved != null }
                        block(model, disk)
                    }
                }
            } finally {
                job.cancelAndJoin()
                thread.close()
            }
        }
    }

    @Test fun quickRemovalsAllWaitTheirTurnEvenWhenASaveFails() {
        inApp { model, disk ->
            for (id in listOf(seoul, paris, home, tokyo)) model.remove(place(id))
            var now = model.until { it.removed.size == 3 && it.saved!!.places.size == 2 }
            assertEquals(listOf(home, lima.id), now.saved!!.order)
            assertEquals(home, now.saved.selected)
            model.undo()
            // The message going away doesn't take the Undo with it.
            model.forgetRemoved()
            now = model.until { it.saved!!.places.size == 5 }
            assertEquals(four, now.saved!!.order)
            assertEquals(seoul, now.saved.selected)
            assertEquals(emptyList<Removed>(), now.removed)

            disk.room = 0
            model.remove(place(tokyo))
            model.moveDown(place(paris))
            now = model.until { it.failed }
            assertEquals(four, now.saved!!.order)
            assertEquals(emptyList<Removed>(), now.removed)
            disk.room = Int.MAX_VALUE
            model.retry()
            now = model.until { it.saved!!.order == listOf(home, lima.id, paris, seoul) }
            assertEquals(tokyo, now.removed.single().place.id)
            assertFalse(now.failed)
            // None of this sends the app to Forecast.
            assertEquals(0, now.opened)
        }
        assertEquals(listOf(home, lima.id, paris, seoul), shown())
    }

    @Test fun anUndoThatFailedIsKeptUntilItsPlacesAreBack() {
        inApp { model, disk ->
            model.remove(place(tokyo))
            model.until { it.removed.size == 1 }
            // Paris is still waiting to go when Undo is tapped. It goes, and then the Undo fails.
            disk.room = 1
            model.remove(place(paris))
            model.undo()
            model.forgetRemoved()
            assertEquals(listOf(home, lima.id, seoul), model.until { it.failed }.saved!!.order)
            model.search()
            model.until { it.failed && it.overlay == Overlay.Search }
            disk.room = Int.MAX_VALUE
            model.back()
            val now = model.until { it.saved!!.places.size == 5 }
            assertEquals(four, now.saved!!.order)
            assertFalse(now.failed)
        }
        assertEquals(four, shown())
    }

    @Test fun aRemovalAfterAFailedOpenDoesNotOpenIt() = inApp { model, disk ->
        disk.room = 0
        model.select(place(paris))
        model.until { it.failed }
        disk.room = Int.MAX_VALUE
        model.remove(place(tokyo))
        val now = model.until { it.saved!!.places.size == 4 }
        assertEquals(0, now.opened)
        assertEquals(seoul, now.saved!!.selected)
    }
}
