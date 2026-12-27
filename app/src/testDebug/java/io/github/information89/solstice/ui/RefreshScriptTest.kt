package io.github.information89.solstice.ui

import io.github.information89.solstice.ui.RefreshScript.Outcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RefreshScriptTest {
    @Test
    fun scriptStagesAndCompletesEveryOutcomeThenRepeats() {
        val script = RefreshScript()
        assertNull(script.temperature)
        assertNull(script.pending)
        script.finish()
        checkOutcome(script, Outcome.Warmer, 21, 23)
        checkOutcome(script, Outcome.Same, 23, 23)
        checkOutcome(script, Outcome.Failed, 23, 23)
        checkOutcome(script, Outcome.Slow, 23, 24)
        checkOutcome(script, Outcome.MoreDigits, 9, 10)
        checkOutcome(script, Outcome.SignChange, -1, 2)
        checkOutcome(script, Outcome.Offline, 2, 2)
        checkOutcome(script, Outcome.Warmer, 21, 23)
    }

    @Test
    fun slowOutcomeWaitsFourSecondsAndOfflineHasNoDelay() {
        assertEquals(4_000L, Outcome.Slow.delayMillis)
        assertEquals(0L, Outcome.Offline.delayMillis)
    }

    private fun checkOutcome(script: RefreshScript, outcome: Outcome, from: Int, to: Int) {
        assertEquals(outcome, script.start())
        assertEquals(outcome, script.pending)
        assertEquals(from, script.temperature)
        assertNull(script.start())
        assertEquals(outcome, script.pending)
        script.finish()
        assertNull(script.pending)
        assertEquals(to, script.temperature)
    }
}
