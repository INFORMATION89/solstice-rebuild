package io.github.information89.solstice

import io.github.information89.solstice.ui.minutesOld
import io.github.information89.solstice.weather.*
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.*
import org.junit.Test

class WeatherViewModelTest {
    private val place = PlaceCatalog.home
    private var time = Instant.parse("2026-09-15T19:00:00Z")
    private var asked = 0
    private val askedAt = mutableListOf<Instant>()
    /** Answers at once when set. */
    private var reply: ((Instant) -> WeatherResult)? = null
    private var answer = CompletableDeferred<WeatherResult>()

    private val source = object : WeatherSource {
        override val places = PlaceCatalog.places
        override val home = PlaceCatalog.home
        override var requests: RequestCount? = null
        override suspend fun forecast(place: Place, now: Instant): WeatherResult {
            asked++
            askedAt += now
            return reply?.invoke(now) ?: answer.await()
        }
    }
    private val model = WeatherViewModel(source, { time }, CoroutineScope(Dispatchers.Unconfined))

    private fun result(fetched: Instant): WeatherResult {
        fun read(at: Instant) = Samples.forecast(place)!!.copy(
            valid = at, freshness = if (at > fetched.plusSeconds(3600)) Freshness.Stale else Freshness.Live,
        )
        return WeatherResult(read(time), fetchedAt = fetched, at = ::read)
    }

    private val shown get() = model.state.value.getValue(place.id)

    private fun load() {
        model.refresh(place)
        answer.complete(result(time))
    }

    private val six = PlaceCatalog.places.take(6)

    /** A count on the test's own clock. */
    private fun count(): RequestCount {
        val start = time
        return RequestCount { Duration.between(start, time).toNanos() }.also { source.requests = it }
    }

    @Test fun cardsTakeTurnsInsideTheLimitsAndAnOpenedPlaceGoesFirst() = runBlocking {
        count()
        val sent = mutableListOf<Pair<Instant, String>>()
        var failing = false
        var refusing = false
        val cards = object : WeatherSource by source {
            override val requests get() = source.requests
            override suspend fun forecast(place: Place, now: Instant): WeatherResult {
                sent += now to place.id
                if (refusing) return WeatherResult(null, limited = true)
                return if (failing) WeatherResult(null) else result(now)
            }
        }
        val job = Job()
        val model = WeatherViewModel(cards, { time }, CoroutineScope(coroutineContext + job), look = 1)
        suspend fun settle() = delay(20)

        model.askCard(six, setOf(six[3].id))
        settle()
        model.askCard(six, setOf(six[3].id))
        settle()
        // The one on screen first, and one more: the minute keeps room for an opened place.
        assertEquals(listOf(six[3].id, six[0].id), sent.map { it.second })
        val opened = PlaceCatalog.places[6]
        model.refresh(opened)
        settle()
        assertEquals(opened.id, sent.last().second)
        // Meridian refuses: the next one waits, shows that it does, and isn't sent again once it's left.
        refusing = true
        val left = PlaceCatalog.places[7]
        model.refresh(left)
        settle()
        model.leave(left)
        // Nothing to show, so no entry that could read as a failure.
        assertNull(model.state.value[left.id])
        val next = PlaceCatalog.places[8]
        model.refresh(next)
        model.askCard(six, emptySet())
        settle()
        // Each was asked once, and no card went.
        assertEquals(5, sent.size)
        assertTrue(model.state.value.getValue(next.id).loading)
        refusing = false
        time = time.plusSeconds(62)
        settle()
        assertEquals(next.id, sent.last().second)
        assertNotNull(model.state.value.getValue(next.id).forecast)
        assertEquals(6, sent.size)

        // A day and a bit of Places staying open.
        val from = sent.size
        repeat(90_000) {
            time = time.plusSeconds(1)
            model.askCard(six, emptySet())
            if (it % 5 == 0) yield()
        }
        settle()
        val times = (sent.take(2) + sent.drop(from)).map { it.first.epochSecond }
        fun most(seconds: Long) = times.maxOf { end -> times.count { it > end - seconds && it <= end } }
        assertEquals(2, most(60))
        assertEquals(21, most(3600))
        assertEquals(214, most(86_400))
        assertTrue(sent.map { it.second }.containsAll(six.map { it.id }))

        // Over an hour old is marked old, and after 7 days it's gone.
        failing = true
        time = time.plusSeconds(2 * 3600)
        model.askCard(six, emptySet())
        settle()
        val old = model.state.value.getValue(six[5].id)
        assertEquals(Freshness.Stale, old.forecast!!.freshness)
        assertTrue(Duration.between(old.fetchedAt, old.readAt) > Duration.ofHours(1))
        time = time.plusSeconds(8 * 86_400)
        model.askCard(six, emptySet())
        settle()
        assertTrue(six.all { model.state.value.getValue(it.id).forecast == null })
        job.cancel()
    }

    @Test fun cardsStopForAMinuteAfterAFailureAndFiveWithoutAConnection() {
        val requests = count()
        reply = { WeatherResult(null) }
        model.askCard(six, emptySet())
        // The retries Meridian may have made hold cards back, and nothing else.
        assertTrue(requests.cardWaitNanos() > 0)
        assertEquals(0L, requests.waitNanos(FORECAST_COST))
        time = time.plusSeconds(59)
        model.askCard(six, emptySet())
        assertEquals(1, asked)
        time = time.plusSeconds(2)
        reply = { WeatherResult(null, offline = true) }
        model.askCard(six, emptySet())
        assertEquals(2, asked)
        time = time.plusSeconds(299)
        model.askCard(six, emptySet())
        assertEquals(2, asked)
        time = time.plusSeconds(1)
        model.askCard(six, emptySet())
        assertEquals(3, asked)
    }

    @Test fun anOpenedPlaceIsSentAtOnceAfterAnHourOfFailingCards() {
        count()
        reply = { WeatherResult(null) }
        repeat(2 * 3600) {
            time = time.plusSeconds(1)
            model.askCard(six, emptySet())
        }
        // Each failed card counts as 9.3 units, its send and the guess, and no hour holds over 100.
        val most = askedAt.maxOf { end -> askedAt.count { it > end.minusSeconds(3600) && it <= end } }
        assertTrue(most * 93 <= 1000)
        reply = ::result
        val before = asked
        val opened = PlaceCatalog.places[6]
        model.refresh(opened)
        assertEquals(before + 1, asked)
        assertFalse(model.state.value.getValue(opened.id).loading)
    }

    @Test fun withoutAConnectionEveryOpenedPlaceIsAnsweredAtOnce() {
        count()
        reply = { WeatherResult(null, offline = true) }
        PlaceCatalog.places.take(8).forEach {
            model.refresh(it)
            assertFalse(model.state.value.getValue(it.id).loading)
        }
        assertEquals(8, asked)
    }

    @Test fun aRefusedOpenedPlaceShowsItsSavedWeatherAndThenGoesByItself() = runBlocking {
        val requests = count()
        repeat(3) { requests.take(FORECAST_COST) }
        reply = { result(time.minusSeconds(4 * 3600)) }
        val job = Job()
        val model = WeatherViewModel(source, { time }, CoroutineScope(coroutineContext + job), look = 1)
        model.refresh(place)
        delay(20)
        val waiting = model.state.value.getValue(place.id)
        assertEquals(Freshness.Stale, waiting.forecast!!.freshness)
        assertTrue(waiting.loading)
        assertEquals(1, asked)
        reply = ::result
        time = time.plusSeconds(62)
        delay(20)
        assertEquals(2, asked)
        assertFalse(model.state.value.getValue(place.id).loading)
        assertEquals(Freshness.Live, model.state.value.getValue(place.id).forecast!!.freshness)
        job.cancel()
    }

    @Test fun aPlaceThatIsAlwaysRefusedStopsAfterOneMoreTry() = runBlocking {
        count()
        reply = { WeatherResult(null, limited = true) }
        val job = Job()
        val model = WeatherViewModel(source, { time }, CoroutineScope(coroutineContext + job), look = 1)
        val opened = PlaceCatalog.places[6]
        model.refresh(opened)
        delay(20)
        assertTrue(model.state.value.getValue(opened.id).loading)
        time = time.plusSeconds(62)
        delay(20)
        assertFalse(model.state.value.getValue(opened.id).loading)
        assertEquals(2, asked)
        // Each card asks once, and not again for 15 minutes.
        repeat(800) {
            time = time.plusSeconds(1)
            model.askCard(six, emptySet())
            yield()
        }
        delay(20)
        assertEquals(2 + six.size, asked)
        job.cancel()
    }

    @Test fun aPlaceThatIsACardAndOpenIsAskedOnce() {
        count()
        model.askCard(listOf(place), emptySet())
        model.refresh(place)
        model.askCard(listOf(place), emptySet())
        assertEquals(1, asked)
        assertTrue(shown.loading)
        answer.complete(result(time))
        assertFalse(shown.loading)
        assertNotNull(shown.forecast)
    }

    @Test fun oneRequestAtATime() {
        model.refresh(place)
        model.refresh(place)
        assertEquals(1, asked)
        assertTrue(shown.loading)
        answer.complete(result(time))
        assertFalse(shown.loading)
        assertNotNull(shown.forecast)
    }

    @Test fun asksAgainOnlyAfterFifteenMinutes() {
        load()
        time = time.plusSeconds(14 * 60)
        model.refresh(place)
        assertEquals(1, asked)
        assertEquals(time, shown.forecast!!.valid)
        time = time.plusSeconds(60)
        answer = CompletableDeferred()
        model.refresh(place)
        assertEquals(2, asked)
        // The old forecast stays while it asks.
        assertNotNull(shown.forecast)
        assertTrue(shown.loading)
    }

    @Test fun aFailureKeepsTheOldForecastAndSaysWhenItIsOld() {
        load()
        time = time.plusSeconds(4 * 3600)
        answer = CompletableDeferred()
        model.refresh(place)
        answer.complete(WeatherResult(null, offline = true))
        assertEquals(Freshness.Stale, shown.forecast!!.freshness)
        assertEquals(time, shown.forecast!!.valid)
        assertTrue(shown.offline)
        assertFalse(shown.loading)
    }

    @Test fun anOfflineAnswerSaysSoUntilARefreshSucceeds() {
        model.refresh(place)
        answer.complete(result(time.minusSeconds(4 * 3600)).copy(offline = true))
        assertTrue(shown.offline)
        assertEquals(Freshness.Stale, shown.forecast!!.freshness)
        answer = CompletableDeferred()
        load()
        assertFalse(shown.offline)
        assertEquals(Freshness.Live, shown.forecast!!.freshness)
    }

    @Test fun aFirstFailureShowsNothingAndCanBeRetried() {
        model.refresh(place)
        answer.complete(WeatherResult(null))
        assertNull(shown.forecast)
        assertFalse(shown.loading)
        answer = CompletableDeferred()
        model.refresh(place)
        assertEquals(2, asked)
    }

    /** The app stays open: a tick each minute until [end]. */
    private fun stayOpenUntil(end: Instant) {
        while (time < end) {
            time = time.plusSeconds(60)
            model.tick(place)
        }
    }

    private fun at(clock: String) = Instant.parse("2026-09-15T00:00:00Z")
        .plusSeconds(clock.split(":").let { (h, m) -> h.toLong() * 3600 + m.toLong() * 60 })

    @Test fun anOpenAppKeepsFetching() {
        time = at("15:02")
        reply = ::result
        model.refresh(place)
        stayOpenUntil(at("20:00"))
        assertEquals((0L..19L).map { at("15:02").plusSeconds(it * 15 * 60) }, askedAt)
        assertEquals(Freshness.Live, shown.forecast!!.freshness)
        assertEquals(time, shown.forecast!!.valid)
        assertEquals(13L, minutesOld(shown))
    }

    @Test fun anOpenAppShowsTheAgeAndThenThatItIsOld() {
        time = at("15:02")
        load()
        reply = { WeatherResult(null) }
        stayOpenUntil(at("15:46"))
        assertEquals(44L, minutesOld(shown))
        assertEquals(Freshness.Live, shown.forecast!!.freshness)
        stayOpenUntil(at("16:03"))
        assertNull(minutesOld(shown))
        assertEquals(Freshness.Stale, shown.forecast!!.freshness)
        stayOpenUntil(at("20:00"))
        // Every 15 minutes after a failure that wasn't for lack of a connection.
        assertEquals((0L..19L).map { at("15:02").plusSeconds(it * 15 * 60) }, askedAt)
    }

    @Test fun theTimerWaitsLessWhenOfflineAndNotAtAllForThePerson() {
        time = at("15:00")
        load()
        reply = { WeatherResult(null, offline = true) }
        stayOpenUntil(at("15:26"))
        assertEquals(listOf(at("15:00"), at("15:15"), at("15:20"), at("15:25")), askedAt)
        askedAt.clear()
        // Saved data that is no longer fresh is a failure too.
        reply = { result(at("15:00")) }
        stayOpenUntil(at("16:00"))
        assertEquals(listOf(at("15:30"), at("15:45"), at("16:00")), askedAt)
        askedAt.clear()
        // Opening the app and "Try again" don't wait.
        time = at("16:01")
        model.refresh(place)
        assertEquals(listOf(at("16:01")), askedAt)
    }

    @Test fun aClockSetBackMakesTheAgeUnknownAndAsksAgain() {
        load()
        time = time.minusSeconds(3 * 3600)
        answer = CompletableDeferred()
        model.refresh(place)
        assertEquals(2, asked)
        assertNull(minutesOld(shown))
    }

    @Test fun offlineIsNotSaidWhileAskingAndATickClearsIt() {
        time = at("15:00")
        load()
        time = at("17:00")
        reply = { WeatherResult(null, offline = true) }
        model.refresh(place)
        assertTrue(shown.offline)
        reply = null
        answer = CompletableDeferred()
        model.refresh(place)
        assertTrue(shown.loading)
        assertFalse(shown.offline)
        assertEquals(Freshness.Stale, shown.forecast!!.freshness)
        answer.complete(WeatherResult(null, offline = true))
        assertTrue(shown.offline)
        reply = ::result
        stayOpenUntil(at("17:05"))
        assertFalse(shown.offline)
        assertEquals(Freshness.Live, shown.forecast!!.freshness)
    }

    @Test fun theTimerLeavesTheOfflineSentenceUpWhileItAsks() {
        time = at("15:00")
        load()
        time = at("17:00")
        reply = { WeatherResult(null, offline = true) }
        model.refresh(place)
        reply = null
        answer = CompletableDeferred()
        stayOpenUntil(at("17:10"))
        assertEquals(3, asked)
        assertTrue(shown.offline)
        assertFalse(shown.loading)
        // The person asking during it hides the sentence until the answer, through later ticks too.
        model.refresh(place)
        stayOpenUntil(at("17:11"))
        assertTrue(shown.loading)
        assertFalse(shown.offline)
        answer.complete(WeatherResult(null, offline = true))
        assertTrue(shown.offline)
        // The connection is back: the next quiet attempt's answer clears it.
        answer = CompletableDeferred()
        stayOpenUntil(at("17:16"))
        assertEquals(4, asked)
        assertTrue(shown.offline)
        answer.complete(result(time))
        assertFalse(shown.offline)
        assertEquals(Freshness.Live, shown.forecast!!.freshness)
    }

    @Test fun theTimerAsksQuietlyWithNothingToShow() {
        model.refresh(place)
        answer.complete(WeatherResult(null))
        answer = CompletableDeferred()
        stayOpenUntil(time.plusSeconds(15 * 60))
        assertEquals(2, asked)
        assertFalse(shown.loading)
        // A tap while it asks shows that it does.
        model.refresh(place)
        assertEquals(2, asked)
        assertTrue(shown.loading)
    }
}
