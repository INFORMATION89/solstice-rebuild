package io.github.information89.solstice.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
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

private val freshFor = Duration.ofMinutes(15)

class WeatherViewModel(
    private val source: WeatherSource,
    private val now: () -> Instant = Instant::now,
    /** For tests. */
    private val scope: CoroutineScope? = null,
) : ViewModel() {
    /** The last result with a forecast, by place id. */
    private val kept = mutableMapOf<String, WeatherResult>()
    private val running = mutableSetOf<String>()
    private val mutable = MutableStateFlow(emptyMap<String, PlaceWeather>())
    val state = mutable.asStateFlow()

    /** Reads what's kept at the time it is now, and asks again when that is old or missing. */
    fun refresh(place: Place) {
        val id = place.id
        val time = now()
        val last = kept[id]
        val forecast = last?.at?.invoke(time)
        show(id, last, forecast, time, loading = id in running)
        if (id in running) return
        val fetched = last?.fetchedAt
        if (forecast != null && forecast.freshness != Freshness.Stale && fetched != null &&
            Duration.between(fetched, time) < freshFor
        ) return
        running += id
        show(id, last, forecast, time, loading = true)
        (scope ?: viewModelScope).launch {
            try {
                val result = source.forecast(place, time)
                // A failed refresh keeps what there was.
                val next = if (result.forecast != null) result else kept[id]?.copy(offline = result.offline)
                if (next != null) kept[id] = next
                val done = now()
                show(id, next, if (next === result) result.forecast else next?.at?.invoke(done), done, loading = false)
            } finally {
                running -= id
            }
        }
    }

    private fun show(id: String, result: WeatherResult?, forecast: Forecast?, time: Instant, loading: Boolean) {
        val weather = PlaceWeather(
            forecast, result?.credits.orEmpty(), result?.fetchedAt, result?.offline == true, loading, time,
        )
        mutable.update { it + (id to weather) }
    }
}
