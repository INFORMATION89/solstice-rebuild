package io.github.information89.solstice

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.information89.solstice.ui.ForecastScreen
import io.github.information89.solstice.ui.SolsticeTheme
import io.github.information89.solstice.weather.Samples

@Preview
@Preview(fontScale = 1.8f, widthDp = 320)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ForecastPreview() {
    SolsticeTheme { ForecastScreen(Samples.home, Samples.forecast(Samples.home)) }
}
