package io.github.information89.solstice.places

import io.github.information89.solstice.weather.PlaceAnswer
import io.github.information89.solstice.weather.PlaceHit
import io.github.information89.solstice.weather.WeatherSource

private const val MOST_QUESTIONS = 4
private const val MINUTE_NANOS = 60_000_000_000L

/**
 * Asks online for what the list on the phone can't match. One lives as long as the process, so nothing
 * is asked twice, and questions stay few enough that the weather, which shares Meridian's limit, has room.
 * Used from the main thread only. The typed text is never logged.
 */
class OnlineSearch(private val source: WeatherSource, private val nanos: () -> Long = System::nanoTime) {
    private val answers = HashMap<Pair<String, String>, List<PlaceHit>>()
    private val asked = ArrayDeque<Long>()

    /** Whether [query], trimmed, says enough to be sent anywhere. */
    fun asksFor(query: String) = query.length in 3..100 && query.folded().isNotEmpty()

    /** The answer given before, if there is one. */
    fun known(query: String, language: String): List<PlaceHit>? = answers[query.folded() to language]

    suspend fun ask(query: String, language: String): PlaceAnswer {
        known(query, language)?.let { return PlaceAnswer.Found(it) }
        val now = nanos()
        while (asked.isNotEmpty() && now - asked.first() >= MINUTE_NANOS) asked.removeFirst()
        val answer = if (asked.size >= MOST_QUESTIONS) PlaceAnswer.Failed() else {
            asked.addLast(now)
            source.searchPlaces(query, language)
        }
        return when (answer) {
            is PlaceAnswer.Found -> answer.also { answers[query.folded() to language] = it.hits }
            is PlaceAnswer.Failed -> PlaceAnswer.Failed(answer.offline || !source.connected())
        }
    }
}
