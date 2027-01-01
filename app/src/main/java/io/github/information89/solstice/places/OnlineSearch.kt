package io.github.information89.solstice.places

import io.github.information89.solstice.weather.PlaceAnswer
import io.github.information89.solstice.weather.PlaceHit
import io.github.information89.solstice.weather.SEARCH_COST
import io.github.information89.solstice.weather.WeatherSource

private const val MOST_QUESTIONS = 2
private const val MINUTE_NANOS = 60_000_000_000L

/**
 * Asks online for what the list on the phone can't match. One lives as long as the process, so nothing
 * is asked twice, and at most two questions go out in any minute, so the
 * weather, which shares Meridian's limit, has room even when a question is sent again.
 * Each one also counts in the source's [WeatherSource.requests].
 * Used from the main thread only. The typed text is never logged.
 */
class OnlineSearch(private val source: WeatherSource, private val nanos: () -> Long = System::nanoTime) {
    private val answers = HashMap<Pair<String, String>, List<PlaceHit>>()
    private val asked = ArrayDeque<Long>()

    /** Whether [query], trimmed, says enough to be sent anywhere. */
    fun asksFor(query: String) = query.length in 3..100 && query.folded().isNotEmpty()

    /** The answer given before, if there is one. */
    fun known(query: String, language: String): List<PlaceHit>? = answers[query.folded() to language]

    /** How long until another question may be sent. Zero when one may be now. */
    fun waitNanos(): Long {
        val now = nanos()
        while (asked.isNotEmpty() && now - asked.first() >= MINUTE_NANOS) asked.removeFirst()
        val own = if (asked.size < MOST_QUESTIONS) 0 else MINUTE_NANOS - (now - asked.first())
        // The question also has to fit what the whole app may ask. Without a connection nothing is sent.
        val shared = source.requests?.takeIf { source.connected() }?.waitNanos(SEARCH_COST) ?: 0
        return maxOf(own, shared)
    }

    suspend fun ask(query: String, language: String): PlaceAnswer {
        known(query, language)?.let { return PlaceAnswer.Found(it) }
        if (waitNanos() > 0) return PlaceAnswer.Failed(!source.connected())
        val answer = run {
            asked.addLast(nanos())
            source.requests?.take(SEARCH_COST)
            source.searchPlaces(query, language)
        }
        return when (answer) {
            is PlaceAnswer.Found -> answer.also { answers[query.folded() to language] = it.hits }
            is PlaceAnswer.Failed -> PlaceAnswer.Failed(answer.offline || !source.connected())
                .also { source.requests?.failed(SEARCH_COST, it.offline) }
        }
    }
}
