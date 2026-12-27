package io.github.information89.solstice.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForecastPullTest {
    @Test
    fun pageAndLightCurvesAreMonotonicAndBounded() {
        checkCurve(RefreshMotion::pageOffset, 300f)
        checkCurve(RefreshMotion::lightDrop, 260f)
        assertEquals(54f, RefreshMotion.pageOffset(120f), 0.2f)
        assertEquals(82f, RefreshMotion.lightDrop(120f), 0.2f)
        assertEquals(1f, RefreshMotion.lightIntensity(0f), 0f)
        assertEquals(0.89f, RefreshMotion.lightIntensity(120f), 0.01f)
    }

    private fun checkCurve(curve: (Float) -> Float, limit: Float) {
        assertEquals(0f, curve(-1f), 0f)
        var previous = 0f
        for (travel in 0..10_000) {
            val offset = curve(travel.toFloat())
            assertTrue(offset >= previous)
            assertTrue(offset <= limit)
            previous = offset
        }
        assertEquals(limit, curve(Float.MAX_VALUE), 0.01f)
    }

    @Test
    fun armsAtThresholdAndDisarmsOnlyBelow85Percent() {
        val arming = PullArming()
        assertFalse(arming.update(119.9f, 0L, false))
        assertFalse(arming.armed)
        assertTrue(arming.update(120f, 10L, false))
        assertTrue(arming.armed)

        assertFalse(arming.update(102f, 20L, false))
        assertTrue(arming.armed)
        assertFalse(arming.update(101.9f, 30L, false))
        assertFalse(arming.armed)
        assertFalse(arming.update(119.9f, 40L, false))
        assertFalse(arming.armed)
    }

    @Test
    fun ticksOnlyOnArmingAndRespectsCooldownAndActiveRefresh() {
        val arming = PullArming()
        assertTrue(arming.update(120f, 0L, false))
        assertFalse(arming.update(160f, 50L, false))
        arming.reset()
        assertFalse(arming.update(120f, 149L, false))
        arming.reset()
        assertTrue(arming.update(120f, 150L, false))
        arming.reset()
        assertFalse(arming.update(120f, 300L, true))
        assertFalse(arming.update(120f, 500L, false))
    }
}
