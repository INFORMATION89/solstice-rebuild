package io.github.information89.solstice

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.information89.solstice.weather.*
import io.meridian.Cache
import io.meridian.Current
import io.meridian.Day as MeridianDay
import io.meridian.Outcome
import io.meridian.LatLon
import io.meridian.Place as MeridianPlace
import io.meridian.Problem
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import kotlin.time.Duration.Companion.days
import kotlin.time.toKotlinInstant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.toKotlinLocalDate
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

    @Test fun aSearchGivesThePlacesOrSaysWhetherThePhoneWasOffline() = runBlocking {
        fun source(find: suspend () -> Outcome<List<MeridianPlace>>) =
            MeridianSource(PastDays(Memory()), { true }, { _, _ -> find() }) { _, _ -> error("No forecast asked") }
        val hit = MeridianPlace("Tecolote", "Baja California", "México", "MX", LatLon(32.1, -116.9), "America/Tijuana", null)
        assertEquals(
            PlaceAnswer.Found(listOf(PlaceHit("Tecolote", "Baja California", "MX", 32.1, -116.9, "America/Tijuana"))),
            source { Outcome.Ok(listOf(hit), now.toKotlinInstant(), false, emptyList()) }.searchPlaces("tecolote", "en"),
        )
        assertEquals(PlaceAnswer.Failed(offline = true),
            source { Outcome.Failed(Problem.OFFLINE, emptyList()) }.searchPlaces("tecolote", "en"))
        assertEquals(PlaceAnswer.Failed(), source { Outcome.Failed(Problem.RATE_LIMITED, emptyList()) }.searchPlaces("tecolote", "en"))
        assertEquals(PlaceAnswer.Failed(), source { error("broken") }.searchPlaces("tecolote", "en"))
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

    private fun day(date: LocalDate) = Day(date, 25.0, 15.0, null, null, null)

    /** What Meridian says at [at], asked by a phone whose clock reads [clock]. */
    private suspend fun open(past: PastDays, place: Place, at: Instant, clock: Instant = at, withCurrent: Boolean = true) {
        val date = at.atZone(place.zone).toLocalDate().toKotlinLocalDate()
        val current = Current(at.toKotlinInstant(), 20.0, null, null, null, null, null, null, null, null, true)
        val data = MeridianForecast(
            place.zone.id, current.takeIf { withCurrent }, emptyList(),
            listOf(MeridianDay(date, 25.0, 15.0, null, null, null, null, null, null, null, null)),
        )
        MeridianSource(past, { true }) { _, _ -> Outcome.Ok(data, clock.toKotlinInstant(), false, emptyList()) }
            .forecast(place, clock)
    }

    private fun Memory.saved(place: Place) =
        decodeDays(data.value[stringPreferencesKey(place.id)] ?: "").map { it.date }

    /** A month already kept for home, and a day saved by a clock that ran ahead. */
    private suspend fun history(data: Memory, today: LocalDate) {
        val days = (-30L..-1L).map { day(today.plusDays(it)) } + day(today.plusDays(40))
        data.updateData {
            it.toMutablePreferences().apply { this[stringPreferencesKey(PlaceCatalog.home.id)] = encodeDays(days) }
        }
    }

    @Test fun aWrongPhoneDateSavesAndDropsNothing() = runBlocking {
        val home = PlaceCatalog.home
        val today = now.atZone(home.zone).toLocalDate()
        for (ahead in listOf(40L, 5L)) {
            val data = Memory()
            history(data, today)
            val before = data.saved(home)
            val past = PastDays(data)
            open(past, home, now, clock = now.plus(Duration.ofDays(ahead)))
            open(past, PlaceCatalog.tokyo, now, clock = now.plus(Duration.ofDays(ahead)))
            assertEquals(before, data.saved(home))
            assertEquals(emptyList<LocalDate>(), data.saved(PlaceCatalog.tokyo))

            // Once the clock is right, today is saved and the day still to come goes.
            open(past, home, now)
            assertEquals((-30L..0L).map { today.plusDays(it) }, data.saved(home))
        }
    }

    @Test fun withoutACurrentReadingNothingIsSavedOrDropped() = runBlocking {
        val home = PlaceCatalog.home
        val data = Memory()
        history(data, now.atZone(home.zone).toLocalDate())
        val before = data.saved(home)
        val later = now.plus(Duration.ofDays(10))
        open(PastDays(data), home, later, withCurrent = false)
        assertEquals(before, data.saved(home))
    }

    @Test fun aPlaceLookedAtOnceIsGoneAfter31Days() = runBlocking {
        val tokyo = PlaceCatalog.tokyo
        val data = Memory()
        val past = PastDays(data)
        open(past, tokyo, now)
        assertEquals(1, data.saved(tokyo).size)
        for (day in 1L..31L) open(past, PlaceCatalog.home, now.plus(Duration.ofDays(day)))
        assertTrue(data.data.value.asMap().keys.none { tokyo.id in it.name })
        assertEquals(31, data.saved(PlaceCatalog.home).size)
    }
}
