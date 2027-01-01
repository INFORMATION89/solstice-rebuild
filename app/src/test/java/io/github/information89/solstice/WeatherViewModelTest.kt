package io.github.information89.solstice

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
    private var answer = CompletableDeferred<WeatherResult>()

    private val source = object : WeatherSource {
        override val places = PlaceCatalog.places
        override val home = PlaceCatalog.home
        override suspend fun forecast(place: Place, now: Instant): WeatherResult {
            asked++
            return answer.await()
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
}
