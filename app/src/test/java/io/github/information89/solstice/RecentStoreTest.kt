package io.github.information89.solstice

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.*
import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.Place
import io.github.information89.solstice.weather.Samples
import java.io.File
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RecentStoreTest {
    @get:Rule val folder = TemporaryFolder()
    private val file by lazy { File(folder.root, "recents.preferences_pb") }

    /** One run of the app: the file is opened, used and let go. */
    private fun <T> run(block: suspend (RecentStore, DataStore<Preferences>) -> T): T = runBlocking {
        val job = Job()
        val data = PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = CoroutineScope(Dispatchers.IO + job),
        ) { file }
        try {
            block(RecentStore(data, Samples.places), data)
        } finally {
            job.cancelAndJoin()
        }
    }

    private fun read() = run { store, _ -> store.read() }
    private fun town(number: Int) =
        Place("gn:$number", "Town $number", "", "France", ZoneId.of("Europe/Paris"),
            latitude = 1.0, longitude = 2.0, countryCode = "FR")

    @Test fun theLastTenOpenedAreKeptNewestFirstAndOnceEach() {
        assertTrue(read().isEmpty())
        run { store, _ -> (1..12).forEach { store.add(town(it)) } }
        assertEquals((12 downTo 3).map(::town), read())
        // Opened again, it moves to the front.
        run { store, _ -> store.add(town(5)) }
        assertEquals(listOf(town(5), town(12)), read().take(2))
        assertEquals(10, read().map { it.id }.distinct().size)
        run { store, _ -> store.clear() }
        assertTrue(read().isEmpty())
    }

    @Test fun aDamagedFileMeansNoRecentPlaces() {
        run { store, _ -> store.add(town(1)) }
        file.writeBytes(file.readBytes().dropLast(5).toByteArray())
        assertTrue(read().isEmpty())
        file.writeText("not preferences")
        assertTrue(read().isEmpty())
        // A value of another kind, and lines that are no place.
        run { _, data -> data.edit { it[intPreferencesKey("opened")] = 7 } }
        assertTrue(read().isEmpty())
        run { _, data -> data.edit { it[stringPreferencesKey("opened")] = "gn:1|broken\n\n${town(2).stored()}" } }
        assertEquals(listOf(town(2)), read())
        // And it takes places again.
        run { store, _ -> store.add(town(3)) }
        assertEquals(listOf(town(3), town(2)), read())
    }
}
