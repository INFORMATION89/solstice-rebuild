package io.github.information89.solstice

import io.github.information89.solstice.ui.minutesOld
import io.github.information89.solstice.weather.*
import java.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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
