package io.github.information89.solstice.ui

import androidx.compose.runtime.Composable
import io.github.information89.solstice.weather.Forecast

@Suppress("UNUSED_PARAMETER")
@Composable
internal fun ForecastRefreshPrototype(
    forecast: Forecast?,
    enabled: Boolean,
    content: @Composable (Forecast?, ForecastPullVisuals?) -> Unit,
) {
    content(forecast, null)
}
