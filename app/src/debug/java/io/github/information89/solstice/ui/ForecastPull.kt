package io.github.information89.solstice.ui

import android.os.SystemClock
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Velocity

internal class PullArming {
    var armed = false
        private set
    private var lastTick: Long? = null

    fun update(travel: Float, now: Long, refreshing: Boolean): Boolean {
        if (armed && travel < RefreshMotion.threshold * RefreshMotion.disarmFraction) armed = false
        if (armed || travel < RefreshMotion.threshold) return false

        armed = true
        if (refreshing || lastTick?.let { now - it < RefreshMotion.hapticIntervalMillis } == true) {
            return false
        }
        lastTick = now
        return true
    }

    fun reset() {
        armed = false
    }
}

internal class ForecastPullConnection(
    private val density: Float,
    private val refreshing: () -> Boolean,
    private val refresh: () -> Unit,
    private val tick: () -> Unit,
) : NestedScrollConnection {
    private val arming = PullArming()
    private val travel = mutableFloatStateOf(0f)
    private var touching = false
    private var released = false
    private var startedWhileRefreshing: Boolean? = null

    val visuals = ForecastPullVisuals(
        modifier = Modifier.nestedScroll(this).pointerInput(this) {
            // Observe touch lifetime without taking the scrollable's gesture.
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                touching = down.type == PointerType.Touch
                released = false
                startedWhileRefreshing = null
                var event: PointerEvent
                do {
                    event = awaitPointerEvent(PointerEventPass.Initial)
                } while (event.changes.any { it.pressed })
                released = touching && event.changes.any { it.changedToUp() }
                touching = false
                if (!released) reset()
            }
        },
        pageOffsetDp = { RefreshMotion.pageOffset(travel.floatValue) },
        light = ForecastLightMotion(
            offsetDp = { RefreshMotion.lightDrop(travel.floatValue) },
            intensity = { RefreshMotion.lightIntensity(travel.floatValue) },
        ),
    )

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
        if (touching && source == NestedScrollSource.UserInput && available.y < 0f) {
            move(available.y)
        } else Offset.Zero

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        if (touching && source == NestedScrollSource.UserInput && available.y > 0f) {
            move(available.y)
        } else Offset.Zero

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (travel.floatValue == 0f) return Velocity.Zero
        val trigger = released && arming.armed && !refreshSuppressed()
        reset()
        if (trigger) refresh()
        return Velocity(0f, available.y.coerceAtLeast(0f))
    }

    private fun move(deltaPx: Float): Offset {
        val previous = travel.floatValue
        val next = (previous + deltaPx / density).coerceAtLeast(0f)
        if (next > 0f && startedWhileRefreshing == null) startedWhileRefreshing = refreshing()
        travel.floatValue = next
        if (arming.update(next, SystemClock.uptimeMillis(), refreshSuppressed())) tick()
        return Offset(0f, if (next == 0f) -previous * density else deltaPx)
    }

    private fun refreshSuppressed() = startedWhileRefreshing == true || refreshing()

    private fun reset() {
        travel.floatValue = 0f
        arming.reset()
    }
}
