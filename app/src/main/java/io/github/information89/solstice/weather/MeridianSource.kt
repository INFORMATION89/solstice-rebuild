package io.github.information89.solstice.weather

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import io.meridian.Cache
import io.meridian.Forecast as MeridianForecast
import io.meridian.LatLon
import io.meridian.Meridian
import io.meridian.Outcome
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

private fun meridianIn(context: Context): suspend (LatLon, Cache) -> Outcome<MeridianForecast> {
    val meridian by lazy { Meridian.create(Storage.sqlite(context)) }
    return { location, cache -> meridian.forecast(location, cache) }
}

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
    private val connected: () -> Boolean,
    private val ask: suspend (LatLon, Cache) -> Outcome<MeridianForecast>,
) : WeatherSource {
    constructor(context: Context, past: PastDays) : this(past, connectionIn(context), meridianIn(context))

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

    private suspend fun fetch(place: Place, now: Instant): WeatherResult {
        val location = LatLon(place.latitude ?: return WeatherResult(null), place.longitude ?: return WeatherResult(null))
        // One call only: failed attempts count against Meridian's few requests a minute too.
        val outcome = ask(location, cacheFor(past.lastSuccess(place.id), now))
        // Meridian doesn't say why it fell back on stale data, so the phone is asked. A check that fails knows nothing.
        val offline = (outcome as? Outcome.Failed)?.problem == Problem.OFFLINE ||
            (outcome !is Outcome.Ok || outcome.stale) && !runCatching(connected).getOrDefault(true)
        if (outcome !is Outcome.Ok) return WeatherResult(null, offline = offline)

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
