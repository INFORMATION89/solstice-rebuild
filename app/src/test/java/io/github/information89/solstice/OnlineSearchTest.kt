package io.github.information89.solstice

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.*
import java.io.File
import java.util.concurrent.Executors
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

private const val PAUSE = 150L

class OnlineSearchTest {
    @get:Rule val folder = TemporaryFolder()

    private val tecolote = PlaceHit("Tecolote", "Baja California", "MX", 32.4712, -117.1089, "America/Tijuana")
    private var connection = true
    private val asked = mutableListOf<String>()
    private var reply: suspend (String) -> PlaceAnswer = { PlaceAnswer.Found(listOf(tecolote)) }
    private val source = object : WeatherSource {
        override val places = Samples.places
        override val home = Samples.home
        override suspend fun forecast(place: Place, now: java.time.Instant) = WeatherResult(null)
        override suspend fun searchPlaces(query: String, language: String): PlaceAnswer {
            asked += query
            return reply(query)
        }
        override fun connected() = connection
    }
    private var time = 0L
    private val search = OnlineSearch(source) { time }

    // Stands in for the main thread.
    private val main = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    @After fun close() = main.close()

    private val list by lazy { File("src/main/assets/cities.tsv").readBytes() }

    private fun run(block: suspend (PlacesViewModel, PlaceStore) -> Unit) = runBlocking {
        val job = Job()
        val data = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) {
            File(folder.root, "places.preferences_pb")
        }
        val store = PlaceStore(data, source)
        try {
            withTimeout(20_000) {
                withContext(main) {
                    val model = PlacesViewModel(source, store, SavedStateHandle(), search, PAUSE,
                        CoroutineScope(main + job)) { list.inputStream() }
                    model.state.first { !it.busy }
                    model.search()
                    block(model, store)
                }
            }
        } finally {
            job.cancelAndJoin()
        }
    }

    private suspend fun PlacesViewModel.type(query: String) = apply { changeQuery(query) }.answered()
    private suspend fun PlacesViewModel.answered() =
        state.first { it.searched == it.query && it.online != Online.Asking }

    @Test fun nothingIsSentWhenTheListMatchesOrLittleIsTyped() = run { model, _ ->
        assertTrue(model.type("paris").results.isNotEmpty())
        for (query in listOf("qj", "  qj  ", "   ", "???", "q".repeat(101))) {
            val state = model.type(query)
            assertTrue(state.results.isEmpty())
            assertEquals(Online.NotAsked, state.online)
        }
        delay(PAUSE * 2)
        assertEquals(emptyList<String>(), asked)
    }

    @Test fun severalQuickLettersAskOnceAfterThePauseAndTheAnswerIsKept() = run { model, _ ->
        for (query in listOf("Tecol", "Tecolo", "Tecolot")) {
            model.changeQuery(query)
            delay(PAUSE / 5)
        }
        model.changeQuery(" Tecolote ")
        val asking = model.state.first { it.searched == it.query }
        assertEquals(Online.Asking, asking.online)
        assertTrue(asked.isEmpty())
        val state = model.answered()
        assertEquals(listOf("Tecolote"), asked)
        assertEquals("om:32.47,-117.11:tecolote", state.results.single().id)
        assertEquals(Online.NotAsked, state.online)
        model.type("")
        assertEquals(state.results, model.type("TECOLOTE").results)
        assertEquals(1, asked.size)
    }

    @Test fun anAnswerWithNothingIsKeptToo() = run { model, _ ->
        reply = { PlaceAnswer.Found(emptyList()) }
        assertEquals(Online.Nothing, model.type("qqqq").online)
        model.type("")
        assertEquals(Online.Nothing, model.type("qqqq").online)
        assertEquals(1, asked.size)
    }

    @Test fun anOldAnswerNeverReplacesANewerQuery() = run { model, _ ->
        val late = CompletableDeferred<Unit>()
        reply = {
            // An answer that arrives even though the question was given up.
            if (it == "Tecolote") withContext(NonCancellable) { late.await() }
            PlaceAnswer.Found(listOf(tecolote))
        }
        model.changeQuery("Tecolote")
        while (asked.isEmpty()) delay(10)
        assertEquals("Paris", model.type("Paris").results.first().name)
        late.complete(Unit)
        delay(PAUSE)
        assertEquals("Paris", model.state.value.searched)
        assertEquals("fr-par", model.state.value.results.first().id)
    }

    @Test fun leavingSearchGivesTheQuestionUp() = run { model, _ ->
        model.changeQuery("Tecolote")
        model.state.first { it.online == Online.Asking }
        model.back()
        delay(PAUSE * 2)
        assertTrue(asked.isEmpty())
    }

    @Test fun offlineAndOtherFailuresAreToldApartAndNotKept() = run { model, _ ->
        reply = { PlaceAnswer.Failed() }
        assertEquals(Online.Failed, model.type("Tecolote").online)
        connection = false
        model.type("")
        assertEquals(Online.Offline, model.type("Tecolote").online)
        assertEquals(2, asked.size)
    }

    @Test fun atMostFourQuestionsAMinute(): Unit = runBlocking {
        for (query in listOf("one", "two", "three", "four")) assertTrue(search.ask(query, "en") is PlaceAnswer.Found)
        time = 59_000_000_000
        assertEquals(PlaceAnswer.Failed(), search.ask("five", "en"))
        // A kept answer costs nothing.
        assertTrue(search.ask("one", "en") is PlaceAnswer.Found)
        connection = false
        assertEquals(PlaceAnswer.Failed(offline = true), search.ask("five", "en"))
        assertEquals(4, asked.size)
        time = 60_000_000_000
        assertTrue(search.ask("five", "en") is PlaceAnswer.Found)
        assertEquals(5, asked.size)
    }

    private val cities by lazy { CityList.of(Samples.places, String(list).lineSequence()) }

    @Test fun anOnlineResultThatIsAListedCityIsThatCity() {
        fun hit(name: String, code: String, latitude: Double, longitude: Double) =
            PlaceHit(name, null, code, latitude, longitude, "Europe/London")
        val ids = cities.online(listOf(
            hit("Paris", "fr", 48.85341, 2.3488),
            hit("Londres", "GB", 51.50853, -0.12574),
            hit("London", "GB", 51.50853, -0.12574),
        )).map { it.id }
        assertEquals(listOf("fr-par", "gn:2643743"), ids)
        // Another country, another position or another name is another place.
        for (other in listOf(hit("Paris", "BE", 48.85, 2.35), hit("Paris", "FR", 48.95, 2.35), hit("Parigi Bis", "FR", 48.85, 2.35))) {
            assertTrue(cities.online(listOf(other)).single().id.startsWith("om:"))
        }
    }

    @Test fun aResultTheAppCantUseIsDropped() {
        assertEquals(emptyList<Place>(), cities.online(listOf(
            tecolote.copy(zone = null), tecolote.copy(zone = "Mars/Olympus"), tecolote.copy(countryCode = null),
            tecolote.copy(countryCode = " "), tecolote.copy(name = " \n "),
        )))
        assertEquals(1, cities.online(listOf(tecolote, tecolote.copy(latitude = 32.4699))).size)
    }

    @Test fun aSavedOnlinePlaceSurvivesAReload() {
        var saved: Place? = null
        run { model, store ->
            val found = model.type("Tecolote").results.single()
            assertEquals(found, placeFrom(found.stored(), Samples.places))
            store.select(found)
            saved = found
        }
        run { _, store -> assertEquals(saved, store.load().current) }
    }
}
