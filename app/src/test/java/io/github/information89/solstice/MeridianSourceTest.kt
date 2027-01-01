package io.github.information89.solstice

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import io.github.information89.solstice.weather.*
import io.meridian.Cache
import io.meridian.Current
import io.meridian.Outcome
import io.meridian.Problem
import java.time.Instant
import kotlin.time.Duration.Companion.days
import kotlin.time.toKotlinInstant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import io.meridian.Forecast as MeridianForecast

/** A DataStore kept in memory. */
internal class Memory : DataStore<Preferences> {
    override val data = MutableStateFlow(emptyPreferences())
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences) =
        transform(data.value).also { data.value = it }
}

class MeridianSourceTest {
    private val now = Instant.parse("2026-09-15T19:00:00Z")
    private val stale = Cache.AllowStale(7.days)

    @Test fun savedDataIsPreferredOnlyRightAfterAFetch() {
        assertEquals(stale, cacheFor(null, now))
        assertEquals(Cache.PreferFresh, cacheFor(now.minusSeconds(14 * 60), now))
        assertEquals(stale, cacheFor(now.minusSeconds(15 * 60), now))
        // A minute ahead is allowed. More means the clock changed.
        assertEquals(Cache.PreferFresh, cacheFor(now.plusSeconds(60), now))
        assertEquals(stale, cacheFor(now.plusSeconds(61), now))
    }

    @Test fun aRefreshAsksOnceAndRemembersOnlyAFreshAnswer() = runBlocking {
        val asked = mutableListOf<Cache>()
        var answer: Outcome<MeridianForecast> = Outcome.Failed(Problem.OFFLINE, emptyList())
        val past = PastDays(Memory())
        val source = MeridianSource(past, { true }) { _, cache -> answer.also { asked += cache } }
        val place = PlaceCatalog.home
        fun ok(fetched: Instant, stale: Boolean) =
            Outcome.Ok(MeridianForecast(place.zone.id, null, emptyList(), emptyList()), fetched.toKotlinInstant(), stale, emptyList())

        assertTrue(source.forecast(place, now).offline)
        assertEquals(listOf<Cache>(stale), asked)
        assertNull(past.lastSuccess(place.id))

        // With a connection, why the data is old isn't known, so it isn't called offline.
        answer = ok(now.minusSeconds(3600), stale = true)
        assertFalse(source.forecast(place, now).offline)
        assertNull(past.lastSuccess(place.id))

        answer = ok(now, stale = false)
        source.forecast(place, now)
        assertEquals(now, past.lastSuccess(place.id))
        source.forecast(place, now.plusSeconds(60))
        assertEquals(listOf(stale, stale, stale, Cache.PreferFresh), asked)
    }

    @Test fun offlineNeedsAnUnansweredRequestAndNoConnection() = runBlocking {
        val place = PlaceCatalog.home
        fun ok(stale: Boolean) = Outcome.Ok(
            MeridianForecast(place.zone.id, null, emptyList(), emptyList()), now.toKotlinInstant(), stale, emptyList(),
        )
        suspend fun offline(answer: Outcome<MeridianForecast>, connected: () -> Boolean) =
            MeridianSource(PastDays(Memory()), connected) { _, _ -> answer }.forecast(place, now).offline
        val failed = Outcome.Failed(Problem.TIMEOUT, emptyList())

        assertTrue(offline(ok(stale = true)) { false })
        assertFalse(offline(ok(stale = true)) { true })
        assertFalse(offline(ok(stale = false)) { false })
        assertTrue(offline(failed) { false })
        assertFalse(offline(failed) { true })
        assertFalse(offline(failed) { throw SecurityException() })
    }

    @Test fun aStaleAnswerIsOldOnlyByItsAge() = runBlocking {
        val place = PlaceCatalog.home
        val current = Current(now.toKotlinInstant(), 20.0, null, null, null, null, null, null, null, null, true)
        val data = MeridianForecast(place.zone.id, current, emptyList(), emptyList())
        suspend fun freshness(age: Long) = MeridianSource(PastDays(Memory()), { true }) { _, _ ->
            Outcome.Ok(data, now.minusSeconds(age).toKotlinInstant(), true, emptyList())
        }.forecast(place, now).forecast!!.freshness

        assertEquals(Freshness.Live, freshness(6 * 60))
        assertEquals(Freshness.Stale, freshness(3601))
    }
}
