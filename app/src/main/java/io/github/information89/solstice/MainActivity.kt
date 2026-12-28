package io.github.information89.solstice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.information89.solstice.places.*
import io.github.information89.solstice.ui.*
import io.github.information89.solstice.weather.Samples

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val model = viewModel {
                PlacesViewModel(Samples, PlaceStore(applicationContext.placeData, Samples), createSavedStateHandle())
            }
            SolsticeTheme { Solstice(model) }
        }
    }
}

@Composable
private fun Solstice(model: PlacesViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val saved = state.saved
    if (saved == null) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Text(stringResource(R.string.sample))
                if (state.failed) {
                    Text(stringResource(R.string.load_error))
                    Button(onClick = model::load) { Text(stringResource(R.string.retry)) }
                } else CircularProgressIndicator()
            }
        }
        return
    }
    val source = model.source
    val place = state.preview ?: source.places.first { it.id == saved.selected }
    BackHandler(enabled = state.overlay == Overlay.Preview, onBack = model::back)
    ForecastRefreshPrototype(source.forecast(place), enabled = state.overlay == Overlay.None) { forecast, pull ->
        ForecastScreen(place, forecast, visiting = place.id !in saved.ids, pull = pull) {
            Toolbar(state, model)
        }
    }
    if (state.overlay == Overlay.Search || state.overlay == Overlay.Places) {
        PlacesSheet(state, model)
    }
}

@Preview
@Preview(fontScale = 1.8f, widthDp = 320)
@Preview(uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ForecastPreview() {
    SolsticeTheme { ForecastScreen(Samples.home, Samples.forecast(Samples.home)) }
}
