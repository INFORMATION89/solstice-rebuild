package io.github.information89.solstice.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the screens know about one place's weather. No forecast and not loading means it failed. */
data class PlaceWeather(
    val forecast: Forecast? = null,
    val credits: List<Credit> = emptyList(),
    val fetchedAt: Instant? = null,
    val offline: Boolean = false,
    val loading: Boolean = false,
    /** When it was last read, to say how old it is. */
    val readAt: Instant? = null,
)

private const val MINUTE_MS = 60_000L

// How long the timer leaves a place after an attempt that brought nothing new. Failed attempts count against
// Meridian's few requests a minute, and a connection that comes back should be noticed soon.
private val offlineWait = Duration.ofMinutes(5)
private val failureWait = Duration.ofMinutes(15)

class WeatherViewModel(
    private val source: WeatherSource,
    private val now: () -> Instant = Instant::now,
    /** For tests. */
    private val scope: CoroutineScope? = null,
) : ViewModel() {
    /** The last result with a forecast, by place id. */
    private val kept = mutableMapOf<String, WeatherResult>()
    private val running = mutableSetOf<String>()
    /** When the last attempt that brought nothing new ended, and how long the timer waits after it. */
    private val failed = mutableMapOf<String, Pair<Instant, Duration>>()
    private val mutable = MutableStateFlow(emptyMap<String, PlaceWeather>())
    val state = mutable.asStateFlow()

    /** Reads what's kept at the time it is now, and asks again when that is old or missing. */
    fun refresh(place: Place) = read(place, timed = false)

    /** As [refresh], from the timer: it holds back after a failure. */
    fun tick(place: Place) = read(place, timed = true)

    /** For the place on screen, until cancelled: a tick each minute, on the minute. */
    suspend fun keepCurrent(place: Place) {
        while (true) {
            delay(MINUTE_MS - now().toEpochMilli().mod(MINUTE_MS))
            tick(place)
        }
    }

    private fun read(place: Place, timed: Boolean) {
        val id = place.id
        val time = now()
        val last = kept[id]
        val forecast = last?.at?.invoke(time)
        val loading = mutable.value[id]?.loading == true
        show(id, last, forecast, time, loading = if (timed) loading else id in running)
        if (id in running) return
        val fetched = last?.fetchedAt
        if (forecast != null && forecast.freshness != Freshness.Stale && fetched != null && isFresh(fetched, time)) return
        if (timed && failed[id]?.let { (at, wait) -> ageOf(at, time)?.let { it < wait } } == true) return
        running += id
        // With nothing to show, the timer asks quietly, so the message and "Try again" don't blink.
        show(id, last, forecast, time, loading = !timed || forecast != null)
        (scope ?: viewModelScope).launch {
            try {
                val result = source.forecast(place, time)
                // A failed refresh keeps what there was.
                val next = if (result.forecast != null) result else kept[id]?.copy(offline = result.offline)
                if (next != null) kept[id] = next
                val done = now()
                if (result.forecast != null && result.fetchedAt?.let { isFresh(it, done) } != false) failed -= id
                else failed[id] = done to if (result.offline) offlineWait else failureWait
                show(id, next, if (next === result) result.forecast else next?.at?.invoke(done), done, loading = false)
            } finally {
                running -= id
            }
        }
    }

    private fun show(id: String, result: WeatherResult?, forecast: Forecast?, time: Instant, loading: Boolean) {
        // Whether the phone is offline isn't known again until the answer.
        val offline = !loading && result?.offline == true
        val weather = PlaceWeather(forecast, result?.credits.orEmpty(), result?.fetchedAt, offline, loading, time)
        mutable.update { it + (id to weather) }
    }
}
