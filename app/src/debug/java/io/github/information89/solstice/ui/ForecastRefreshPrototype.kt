package io.github.information89.solstice.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import io.github.information89.solstice.weather.Forecast
import io.github.information89.solstice.weather.Freshness
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun ForecastRefreshPrototype(
    forecast: Forecast?,
    enabled: Boolean,
    content: @Composable (Forecast?, ForecastPullVisuals?) -> Unit,
) {
    if (forecast?.valid == null || forecast.freshness != Freshness.Sample) {
        content(forecast, null)
        return
    }

    val script = remember(forecast.place.id) { RefreshScript() }
    var temperature by remember(script) { mutableStateOf(script.temperature) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density
    val haptics by rememberUpdatedState(LocalHapticFeedback.current)
    val pull = if (enabled) {
        remember(script, density) {
            ForecastPullConnection(
                density = density,
                refreshing = { script.pending != null },
                refresh = {
                    script.start()?.let { outcome ->
                        temperature = script.temperature
                        scope.launch {
                            delay(outcome.delayMillis)
                            script.finish()
                            temperature = script.temperature
                        }
                    }
                },
                tick = { haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) },
            ).visuals
        }
    } else null

    val sample = temperature?.toDouble()?.let { value ->
        if (forecast.apparentC != null) forecast.copy(apparentC = value)
        else forecast.copy(currentC = value)
    } ?: forecast
    content(sample, pull)
}
