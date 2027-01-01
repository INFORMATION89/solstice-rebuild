package io.github.information89.solstice.weather

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import io.meridian.Cache
import io.meridian.Forecast as MeridianForecast
import io.meridian.LatLon
import io.meridian.Meridian
import io.meridian.Outcome
import io.meridian.Place as MeridianPlace
import io.meridian.Problem
import io.meridian.Storage
import io.meridian.storage.sqlite.sqlite
import java.time.Duration
import java.time.Instant
import kotlin.time.Duration.Companion.days
import kotlin.time.toJavaInstant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Saved data when the last fetch is that recent, else the network, with saved data to fall back on. */
internal fun cacheFor(lastSuccess: Instant?, now: Instant): Cache =
    if (lastSuccess != null && isFresh(lastSuccess, now)) Cache.PreferFresh
    else Cache.AllowStale(7.days)

// The most one search returns.
private const val MOST_PLACES = 10

// Validated too, because a network behind a sign-in page is set up for the internet but doesn't reach it.
// Android gives no active network when there is none, or when this app is blocked from it.
private fun connectionIn(context: Context): () -> Boolean = {
    val manager = context.getSystemService(ConnectivityManager::class.java)
    val network = manager.getNetworkCapabilities(manager.activeNetwork)
    network != null && network.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        network.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

/** Real weather, through Meridian. It saves what it fetches for up to 7 days. */
class MeridianSource(
    private val past: PastDays,
    private val reachable: () -> Boolean,
    private val find: suspend (String, String) -> Outcome<List<MeridianPlace>> =
        { _, _ -> Outcome.Failed(Problem.SOURCE_ERROR, emptyList()) },
    override val requests: RequestCount = RequestCount(),
    private val ask: suspend (LatLon, Cache) -> Outcome<MeridianForecast>,
) : WeatherSource {
    constructor(context: Context, past: PastDays) :
        this(context, past, lazy { Meridian.create(Storage.sqlite(context)) })

    // Forecasts and searches share one engine, because its limit of requests a minute is kept per engine.
    private constructor(context: Context, past: PastDays, meridian: Lazy<Meridian>) : this(
        past, connectionIn(context),
        { query, language -> meridian.value.searchPlaces(query, language, MOST_PLACES) },
        // Unlike System.nanoTime, this one also runs while the phone sleeps.
        RequestCount(SystemClock::elapsedRealtimeNanos),
        { location, cache -> meridian.value.forecast(location, cache) },
    )

    override val home = PlaceCatalog.home
    override val places = PlaceCatalog.places

    override suspend fun forecast(place: Place, now: Instant): WeatherResult = withContext(Dispatchers.IO) {
        try {
            fetch(place, now)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            WeatherResult(null)
        }
    }

    override fun connected(): Boolean = runCatching(reachable).getOrDefault(true)

    override suspend fun searchPlaces(query: String, language: String): PlaceAnswer {
        var refused = false
        val answer = withContext(Dispatchers.IO) { search(query, language) { refused = true } }
        if (refused) requests.giveBackSearch()
        return answer
    }

    private suspend fun search(query: String, language: String, refused: () -> Unit): PlaceAnswer =
        try {
            when (val outcome = find(query, language)) {
                is Outcome.Ok -> PlaceAnswer.Found(outcome.value.map {
                    PlaceHit(it.name, it.admin1, it.countryCode, it.location.latitude, it.location.longitude, it.timeZone)
                })
                is Outcome.Failed -> {
                    if (outcome.problem == Problem.RATE_LIMITED) refused()
                    PlaceAnswer.Failed(offline = outcome.problem == Problem.OFFLINE)
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            PlaceAnswer.Failed()
        }

    private suspend fun fetch(place: Place, now: Instant): WeatherResult {
        val location = LatLon(place.latitude ?: return WeatherResult(null), place.longitude ?: return WeatherResult(null))
        // One call only: failed attempts count against Meridian's few requests a minute too.
        val outcome = ask(location, cacheFor(past.lastSuccess(place.id), now))
        // Meridian doesn't say why it fell back on stale data, so the phone is asked. A check that fails knows nothing.
        val offline = (outcome as? Outcome.Failed)?.problem == Problem.OFFLINE ||
            (outcome !is Outcome.Ok || outcome.stale) && !connected()
        if (outcome !is Outcome.Ok) {
            val limited = (outcome as Outcome.Failed).problem == Problem.RATE_LIMITED
            return WeatherResult(null, offline = offline, limited = limited)
        }

        val data = outcome.value
        val fetchedAt = outcome.fetchedAt.toJavaInstant()
        fun map(at: Instant) = toSolstice(place, data, fetchedAt, at)
        val first = map(now)
        val today = now.atZone(place.zone).toLocalDate()
        // Only a new answer with a current reading for about now shows the phone's clock is right.
        val confirmed = now.takeIf {
            !outcome.stale && data.current?.let { Duration.between(it.time.toJavaInstant(), now).abs() <= anHour } == true
        }
        val record = first?.takeIf { it.freshness == Freshness.Live }?.days?.firstOrNull { it.date == today }
        val kept = past.days(place.id, today, record, fetchedAt.takeUnless { outcome.stale }, confirmed)
        fun read(at: Instant, mapped: Forecast? = map(at)) =
            mapped?.copy(past = keepDays(kept, record = null, at.atZone(place.zone).toLocalDate())
                .filter { it.date < at.atZone(place.zone).toLocalDate() })
        return WeatherResult(
            read(now, first),
            outcome.attributions.map { Credit(it.text, it.url, it.licence, it.licenceUrl) },
            fetchedAt, offline = offline, at = ::read,
        )
    }
}
