package io.github.information89.solstice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.information89.solstice.ui.ForecastScreen
import io.github.information89.solstice.ui.SolsticeTheme
import io.github.information89.solstice.weather.Samples

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SolsticeTheme { ForecastScreen(Samples.home, Samples.forecast(Samples.home)) }
        }
    }
}

@Preview
@Preview(fontScale = 1.8f, widthDp = 320)
@Preview(uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ForecastPreview() {
    SolsticeTheme { ForecastScreen(Samples.home, Samples.forecast(Samples.home)) }
}
