package io.github.information89.solstice.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * What the screens know about one place's weather. No forecast and not loading means it failed.
 *
 * A card with no [forecast] has only its name while it loads or before it's first asked for, and says there's no
 * forecast once an attempt failed. A [Freshness.Stale] forecast is over an hour old, or of unknown age, so its
 * condition isn't shown as current; its age runs from [fetchedAt] to [readAt]. After 7 days the forecast is gone.
 */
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
// After Meridian refused, its minute only has to pass.
private val limitedWait = Duration.ofMinutes(1)

// As long as a forecast is kept on the phone.
private val keptFor = Duration.ofDays(7)

// How often the cards, and a place waiting for its turn, look again.
private const val LOOK_MS = 1_000L

class WeatherViewModel(
    private val source: WeatherSource,
    private val now: () -> Instant = Instant::now,
    /** For tests. */
    private val scope: CoroutineScope? = null,
    /** For tests. */
    private val look: Long = LOOK_MS,
) : ViewModel() {
    /** The last result with a forecast, by place id. */
    private val kept = mutableMapOf<String, WeatherResult>()
    /** The places asked for, or waiting to be. */
    private val running = mutableSetOf<String>()
    /** An opened place that was refused and goes again when there is room. */
    private val waiting = mutableMapOf<String, Job>()
    /** Cards ask one at a time. */
    private var cardOut = false
    /** The opened places that haven't been left. */
    private val onScreen = mutableSetOf<String>()
    /** The opened places that have had their one more try after a refusal when there was room. */
    private val retried = mutableSetOf<String>()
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

    /** The place is no longer on screen. What was sent may finish; what still waits for its turn isn't sent. */
    fun leave(place: Place) {
        val id = place.id
        onScreen -= id
        val job = waiting.remove(id) ?: return
        job.cancel()
        running -= id
        source.requests?.openWaits = waiting.isNotEmpty()
        val shown = mutable.value[id] ?: return
        // With nothing to show there's no entry, which doesn't read as a failure.
        if (shown.forecast == null) mutable.update { it - id }
        else mutable.update { it + (id to shown.copy(loading = false)) }
    }

    /** For the saved places while Places is on screen, until cancelled. [visible] holds the ids on screen. */
    suspend fun keepCards(places: () -> List<Place>, visible: () -> Set<String>) {
        while (true) {
            askCard(places(), visible())
            delay(look)
        }
    }

    /**
     * Brings the cards' ages up to now, and asks for one card if one is due and may. Places with no weather go
     * first, those on screen before the rest, then the oldest.
     */
    internal fun askCard(places: List<Place>, visible: Set<String>) {
        val time = now()
        places.forEach { age(it.id, time) }
        // Never ahead of an opened place.
        if (cardOut || waiting.isNotEmpty() || (source.requests?.cardWaitNanos() ?: 0) > 0) return
        val next = places.filter {
            it.latitude != null && it.longitude != null &&
                it.id !in running && !holdsBack(it.id, time) && !hasCurrent(it.id, time)
        }
            .minWithOrNull(compareBy(
                { kept[it.id] != null },
                { kept[it.id] == null && it.id !in visible },
                { kept[it.id]?.fetchedAt ?: Instant.MIN },
            )) ?: return
        val id = next.id
        running += id
        cardOut = true
        show(id, kept[id], kept[id]?.at?.invoke(time), time, loading = true)
        send(next, time, card = true)
    }

    /** Reads a card's kept weather again, once a minute, and drops it when it's too old to keep. */
    private fun age(id: String, time: Instant) {
        val last = kept[id] ?: return
        if (id in running) return
        if (tooOld(last, time)) {
            kept -= id
            show(id, null, null, time, loading = false)
        } else if (mutable.value[id]?.readAt?.let { it.epochSecond / 60 == time.epochSecond / 60 } != true) {
            show(id, last, last.at(time), time, loading = false)
        }
    }

    private fun tooOld(result: WeatherResult, time: Instant) =
        result.fetchedAt?.let { ageOf(it, time) }?.let { it >= keptFor } == true

    private fun hasCurrent(id: String, time: Instant): Boolean {
        val last = kept[id] ?: return false
        val forecast = last.at(time) ?: return false
        // Samples have no age.
        return forecast.freshness != Freshness.Stale && last.fetchedAt?.let { isFresh(it, time) } != false
    }

    private fun holdsBack(id: String, time: Instant) =
        failed[id]?.let { (at, wait) -> ageOf(at, time)?.let { it < wait } } == true

    private fun read(place: Place, timed: Boolean) {
        val id = place.id
        val time = now()
        onScreen += id
        if (kept[id]?.let { tooOld(it, time) } == true) kept -= id
        val last = kept[id]
        val forecast = last?.at?.invoke(time)
        val loading = mutable.value[id]?.loading == true
        show(id, last, forecast, time, loading = if (timed) loading else id in running)
        if (id in running) return
        val fetched = last?.fetchedAt
        if (forecast != null && forecast.freshness != Freshness.Stale && fetched != null && isFresh(fetched, time)) return
        if (timed && holdsBack(id, time)) return
        // Opening the place or "Try again" allows one more try after a refusal.
        if (!timed) retried -= id
        running += id
        // The timer asks quietly, so what's on screen doesn't blink every few minutes.
        show(id, last, forecast, time, loading = !timed)
        // An opened place is always asked at once. Meridian decides whether there's room.
        send(place, time, card = false)
    }

    private fun send(place: Place, time: Instant, card: Boolean) {
        val id = place.id
        // Without coordinates nothing is sent.
        val requests = source.requests?.takeIf { place.latitude != null && place.longitude != null }
        val spent = requests?.take(FORECAST_COST, card)
        (scope ?: viewModelScope).launch {
            var again = false
            try {
                val result = source.forecast(place, time)
                val done = now()
                // A failed refresh keeps what there was.
                val next = (if (result.forecast != null) result else kept[id]?.copy(offline = result.offline))
                    ?.takeUnless { tooOld(it, done) }
                if (next != null) kept[id] = next else kept -= id
                val new = result.forecast != null && result.fetchedAt?.let { isFresh(it, done) } != false
                // A limit was reached, or saved weather came back when there was no room to ask for more.
                val noRoom = spent?.hadRoom == false
                val refused = requests != null && !result.offline &&
                    (result.limited || noRoom && result.forecast != null && !new)
                // Without room nothing was sent. With room the service may have refused real requests.
                val unsent = refused && noRoom
                // Answered from what Meridian had saved.
                val stored = new && result.fetchedAt?.let { it < time } == true
                if (unsent || stored) spent?.let { requests?.giveBack(it) }
                if (new) {
                    failed -= id
                    retried -= id
                }
                // A refused opened place goes again by itself: as often as there's no room, else once.
                again = refused && id in onScreen && (unsent || retried.add(id))
                if (!new) failed[id] = done to when {
                    result.offline -> offlineWait
                    unsent || again -> limitedWait
                    else -> failureWait
                }
                if (unsent) requests?.holdCards()
                else if (!new || result.offline && !stored) requests?.failed(FORECAST_COST, result.offline)
                val forecast = if (next === result) result.forecast else next?.at?.invoke(done)
                when {
                    // A refusal isn't a failure, so a place left meanwhile doesn't look like one.
                    refused && id !in onScreen && forecast == null -> mutable.update { it - id }
                    else -> show(id, next, forecast, done, loading = again)
                }
                // Had there been room, a refusal gets a minute before the next try.
                if (again) queue(place, done, !unsent)
            } finally {
                if (!again) running -= id
                if (card) cardOut = false
            }
        }
    }

    /** Sends an opened place again by itself when there is room. */
    private fun queue(place: Place, since: Instant, holdBack: Boolean) {
        val id = place.id
        val requests = source.requests ?: return
        requests.openWaits = true
        // Stored before it can run, so that it can take itself out.
        val job = (scope ?: viewModelScope).launch(start = CoroutineStart.LAZY) {
            while (holdBack && ageOf(since, now())?.let { it < limitedWait } == true ||
                requests.waitNanos(FORECAST_COST) > 0
            ) delay(look)
            waiting -= id
            requests.openWaits = waiting.isNotEmpty()
            send(place, now(), card = false)
        }
        waiting[id] = job
        job.start()
    }

    private fun show(id: String, result: WeatherResult?, forecast: Forecast?, time: Instant, loading: Boolean) {
        // Whether the phone is offline isn't known again until the answer.
        val offline = !loading && result?.offline == true
        val weather = PlaceWeather(forecast, result?.credits.orEmpty(), result?.fetchedAt, offline, loading, time)
        mutable.update { it + (id to weather) }
    }
}
