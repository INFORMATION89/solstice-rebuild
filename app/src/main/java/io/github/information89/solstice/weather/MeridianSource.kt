package io.github.information89.solstice.weather

import android.content.Context
import io.meridian.Cache
import io.meridian.LatLon
import io.meridian.Meridian
import io.meridian.Outcome
import io.meridian.Problem
import io.meridian.Storage
import io.meridian.storage.sqlite.sqlite
import java.time.Instant
import kotlin.time.Duration.Companion.days
import kotlin.time.toJavaInstant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Real weather, through Meridian. It saves what it fetches for up to 7 days. */
class MeridianSource(private val context: Context, private val past: PastDays) : WeatherSource {
    override val home = PlaceCatalog.home
    override val places = PlaceCatalog.places

    private val meridian by lazy { Meridian.create(Storage.sqlite(context)) }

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
        var outcome = meridian.forecast(location, Cache.PreferFresh)
        var offline = false
        if (outcome is Outcome.Failed) {
            offline = outcome.problem == Problem.OFFLINE
            outcome = meridian.forecast(location, Cache.AllowStale(7.days))
        }
        if (outcome !is Outcome.Ok) return WeatherResult(null, offline = offline)

        val data = outcome.value
        val fetchedAt = outcome.fetchedAt.toJavaInstant()
        val stale = outcome.stale
        fun map(at: Instant) = toSolstice(place, data, fetchedAt, stale, at)
        val first = map(now)
        val today = now.atZone(place.zone).toLocalDate()
        val record = first?.takeIf { it.freshness == Freshness.Live }?.days?.firstOrNull { it.date == today }
        val kept = past.days(place.id, today, record)
        fun read(at: Instant, mapped: Forecast? = map(at)) =
            mapped?.copy(past = keepDays(kept, record = null, at.atZone(place.zone).toLocalDate())
                .filter { it.date < at.atZone(place.zone).toLocalDate() })
        return WeatherResult(
            read(now, first),
            outcome.attributions.map { Credit(it.text, it.url, it.licence, it.licenceUrl) },
            fetchedAt, offline && stale, ::read,
        )
    }
}
