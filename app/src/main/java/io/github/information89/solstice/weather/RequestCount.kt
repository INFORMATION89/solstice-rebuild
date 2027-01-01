package io.github.information89.solstice.weather

// Meridian's limits and what requests cost there, in tenths of a unit so the sums are exact.
internal const val FORECAST_COST = 31
internal const val SEARCH_COST = 10
private const val MINUTE_MOST = 100
private const val HOUR_MOST = 1_000
private const val DAY_MOST = 10_000
private const val CARDS_A_MINUTE = 2
private const val CARDS_AN_HOUR = 21
private const val CARDS_A_DAY = 214
private const val SECOND = 1_000_000_000L
private const val MINUTE = 60 * SECOND
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR
// Meridian notes a request a little after this does, so a request counts here a second longer.
private const val LATE = SECOND

/**
 * The one count of what has been asked of Meridian. One lives beside the engine, as long as the process, like
 * Meridian's count. Meridian decides what is refused: this only says when cards and search may ask, and when a
 * refused place should try again. It counts each call once, and guesses at retries for cards alone.
 * [nanos] mustn't jump. Used from the main thread only.
 */
class RequestCount(private val nanos: () -> Long = System::nanoTime) {
    /** [cost] was certainly sent. [guess] may have been too, in retries. */
    class Spent(val at: Long, val cost: Int, val card: Boolean, val guess: Int = 0)

    private val spent = ArrayDeque<Spent>()
    private var cardsHeldUntil: Long? = null

    /** Set while an opened place waits for its turn, so search doesn't take the room first. */
    var openWaits = false

    /** How long until a request of [cost] fits. Zero when it does now. */
    fun waitNanos(cost: Int): Long {
        val now = nanos()
        while (spent.isNotEmpty() && now - spent.first().at >= DAY + LATE) spent.removeFirst()
        val needed = if (cost == SEARCH_COST && openWaits) cost + FORECAST_COST else cost
        return maxOf(
            over(now, MINUTE, MINUTE_MOST - needed) { it.cost },
            over(now, HOUR, HOUR_MOST - needed) { it.cost },
            over(now, DAY, DAY_MOST - needed) { it.cost },
        )
    }

    /**
     * How long until a card may ask. One more forecast has to fit after it, for the open place. Only here do
     * the guessed retries count, and only in the minute.
     */
    fun cardWaitNanos(): Long {
        val now = nanos()
        fun cards(length: Long, most: Int) = over(now, length, most - 1) { if (it.card) 1 else 0 }
        return maxOf(
            waitNanos(2 * FORECAST_COST), (cardsHeldUntil ?: now) - now,
            over(now, MINUTE, MINUTE_MOST - 2 * FORECAST_COST) { it.cost + it.guess },
            cards(MINUTE, CARDS_A_MINUTE), cards(HOUR, CARDS_AN_HOUR), cards(DAY, CARDS_A_DAY),
        )
    }

    /** How long until what was spent in the last [length] adds up to [room] or less. */
    private fun over(now: Long, length: Long, room: Int, weight: (Spent) -> Int): Long {
        val recent = spent.filter { now - it.at < length + LATE }
        var sum = recent.sumOf(weight)
        var wait = 0L
        for (one in recent) {
            if (sum <= room) break
            sum -= weight(one)
            wait = one.at + length + LATE - now
        }
        return wait
    }

    fun take(cost: Int, card: Boolean = false) = Spent(nanos(), cost, card).also { spent.addLast(it) }

    /** Nothing was sent after all: Meridian refused, or answered from what it had saved. */
    fun giveBack(one: Spent) {
        spent.remove(one)
    }

    /** As [giveBack], for the last search. */
    fun giveBackSearch() {
        val last = spent.indexOfLast { it.cost == SEARCH_COST }
        if (last >= 0) spent.removeAt(last)
    }

    fun holdCards(length: Long = MINUTE) {
        val until = nanos() + length
        cardsHeldUntil = maxOf(until, cardsHeldUntil ?: until)
    }

    /**
     * A request of [cost] brought nothing new. Meridian doesn't say how many retries there were: without a
     * connection it sends twice, and otherwise up to three times fit in its minute. Cards hold back for a while.
     */
    fun failed(cost: Int, offline: Boolean) {
        spent.addLast(Spent(nanos(), 0, card = false, guess = cost * if (offline) 1 else 2))
        holdCards(if (offline) 5 * MINUTE else MINUTE)
    }
}
