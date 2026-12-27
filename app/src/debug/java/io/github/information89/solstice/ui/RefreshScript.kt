package io.github.information89.solstice.ui

internal class RefreshScript {
    enum class Outcome(val before: Int? = null, val after: Int? = null, val delayMillis: Long = 0) {
        Warmer(before = 21, after = 23, delayMillis = STAGING_MILLIS),
        Same,
        Failed,
        Slow(after = 24, delayMillis = 4_000),
        MoreDigits(before = 9, after = 10, delayMillis = STAGING_MILLIS),
        SignChange(before = -1, after = 2, delayMillis = STAGING_MILLIS),
        Offline,
    }

    private var next = 0
    var pending: Outcome? = null
        private set
    var temperature: Int? = null
        private set

    fun start(): Outcome? {
        if (pending != null) return null
        val outcome = Outcome.entries[next]
        pending = outcome
        if (outcome.before != null) temperature = outcome.before
        return outcome
    }

    fun finish() {
        val outcome = pending ?: return
        if (outcome.after != null) temperature = outcome.after
        pending = null
        next = (next + 1) % Outcome.entries.size
    }
}

// Give the starting value of a scripted transition time to appear on screen.
private const val STAGING_MILLIS = 350L
