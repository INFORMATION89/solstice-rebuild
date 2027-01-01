package io.github.information89.solstice

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.*
import java.io.File
import java.io.IOException
import java.io.InputStream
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
        override var requests: RequestCount? = null
    }
    private var time = 0L
    private val search = OnlineSearch(source) { time }

    // Stands in for the main thread.
    private val main = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    @After fun close() = main.close()

    private val list by lazy { File("src/main/assets/cities.tsv").readBytes() }

    private fun run(
        pause: Long = PAUSE,
        open: () -> InputStream = { list.inputStream() },
        block: suspend (PlacesViewModel, PlaceStore) -> Unit,
    ) = runBlocking {
        val job = Job()
        val data = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) {
            File(folder.root, "places.preferences_pb")
        }
        val store = PlaceStore(data, source)
        try {
            withTimeout(20_000) {
                withContext(main) {
                    val model = PlacesViewModel(source, store, SavedStateHandle(), search, pause,
                        CoroutineScope(main + job), openList = open)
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

    @Test fun atMostTwoQuestionsAMinute(): Unit = runBlocking {
        for (query in listOf("one", "two")) assertTrue(search.ask(query, "en") is PlaceAnswer.Found)
        time = 59_000_000_000
        assertEquals(1_000_000_000, search.waitNanos())
        assertEquals(PlaceAnswer.Failed(), search.ask("three", "en"))
        // A kept answer costs nothing.
        assertTrue(search.ask("one", "en") is PlaceAnswer.Found)
        connection = false
        assertEquals(PlaceAnswer.Failed(offline = true), search.ask("three", "en"))
        assertEquals(2, asked.size)
        time = 60_000_000_000
        assertEquals(0, search.waitNanos())
        assertTrue(search.ask("three", "en") is PlaceAnswer.Found)
        assertEquals(3, asked.size)
    }

    @Test fun theQuestionWaitsASecondForTypingToStop() = run(PAUSE_MS) { model, _ ->
        model.changeQuery("Tecolote")
        delay(850)
        assertEquals(emptyList<String>(), asked)
        model.answered()
        assertEquals(listOf("Tecolote"), asked)
    }

    // Two questions at 0, and the next one shortly before the minute is over.
    private suspend fun spendBoth(model: PlacesViewModel) {
        model.type("qqqq")
        model.type("qqqj")
        time = 59_900_000_000
    }

    @Test fun aQuestionPastTheLimitGoesByItselfWhenOneIsFree() = run { model, _ ->
        spendBoth(model)
        assertEquals(Online.Waiting, model.type("Tecolote").online)
        delay(PAUSE * 2)
        assertEquals(2, asked.size)
        time = 60_000_000_000
        val state = model.state.first { it.online !in listOf(Online.Waiting, Online.Asking) }
        assertEquals("Tecolote", asked.last())
        assertEquals("Tecolote", state.results.single().name)
    }

    @Test fun aQuestionAlsoWaitsForRoomInTheWholeAppsCount() {
        val requests = RequestCount { time }.also { source.requests = it }
        repeat(2) { requests.take(FORECAST_COST) }
        assertEquals(0L, search.waitNanos())
        requests.take(FORECAST_COST)
        assertTrue(search.waitNanos() > 0)
        time = 61_000_000_000
        assertEquals(0L, search.waitNanos())
    }

    @Test fun aWaitingQuestionIsGivenUpForNewTextAPreviewOrBack() = run { model, _ ->
        spendBoth(model)
        model.type("Tecolote")
        model.type("Paris")
        model.type("Tecolote")
        model.preview(model.state.value.results.firstOrNull() ?: Samples.places.last())
        time = 60_000_000_000
        delay(PAUSE * 3)
        assertEquals(2, asked.size)
        // Back in search, the text is still there and now goes out.
        model.back()
        model.state.first { it.online == Online.NotAsked && it.results.isNotEmpty() }
        assertEquals(3, asked.size)
    }

    @Test fun aQuestionThatFailedIsNotRepeated() = run { model, _ ->
        reply = { PlaceAnswer.Failed() }
        assertEquals(Online.Failed, model.type("Tecolote").online)
        time = 60_000_000_000
        delay(PAUSE * 3)
        assertEquals(1, asked.size)
    }

    @Test fun withoutTheCityListNothingIsAsked() = run(open = { throw IOException() }) { model, _ ->
        val state = model.type("Tecolote")
        assertEquals(Online.NotAsked, state.online)
        assertTrue(state.results.isEmpty())
        delay(PAUSE * 2)
        assertEquals(emptyList<String>(), asked)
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

    @Test fun aCitySpelledAnotherWayAtTheSamePointIsTheListedOne() {
        val pompeya = PlaceHit("Pompeya", null, "IT", 40.7461, 14.4989, "Europe/Rome")
        assertEquals("gn:3170335", cities.online(listOf(pompeya)).single().id)
        assertEquals("gn:3170335", cities.online(listOf(pompeya.copy(latitude = 40.759))).single().id)
        for (other in listOf(pompeya.copy(latitude = 40.77), pompeya.copy(zone = "Europe/London"), pompeya.copy(countryCode = "FR"))) {
            assertTrue(cities.online(listOf(other)).single().id.startsWith("om:"))
        }
    }

    @Test fun endlessNamesAreNotKept() {
        assertEquals(emptyList<Place>(), cities.online(listOf(tecolote.copy(name = "a".repeat(201)))))
        assertEquals(200, cities.online(listOf(tecolote.copy(name = "a".repeat(200)))).single().name.length)
        assertEquals("", cities.online(listOf(tecolote.copy(region = "a".repeat(201)))).single().region)
        assertEquals(200, cities.online(listOf(tecolote.copy(region = "a".repeat(200)))).single().region.length)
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
