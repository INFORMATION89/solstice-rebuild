package io.github.information89.solstice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private val LightColors = lightColorScheme(
    primary = Color(0xFF514674),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE8DFFF),
    onPrimaryContainer = Color(0xFF251C44),
    background = Color(0xFFF9F6FF),
    onBackground = Color(0xFF201C2B),
    surface = Color(0xFFF9F6FF),
    onSurface = Color(0xFF201C2B),
    surfaceContainer = Color(0xFFF0EAF7),
    surfaceContainerHigh = Color(0xFFE9E2F2),
    onSurfaceVariant = Color(0xFF4C4559),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD2C2F6),
    onPrimary = Color(0xFF352A56),
    primaryContainer = Color(0xFF4A3E6D),
    onPrimaryContainer = Color(0xFFEBDDFF),
    background = Color(0xFF161322),
    onBackground = Color(0xFFF2EAF9),
    surface = Color(0xFF1D192A),
    onSurface = Color(0xFFF2EAF9),
    surfaceContainer = Color(0xFF292338),
    surfaceContainerHigh = Color(0xFF342D45),
    onSurfaceVariant = Color(0xFFCCC0D9),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
                SolsticeScreen()
            }
        }
    }
}

@Composable
private fun SolsticeScreen() {
    var searchOpen by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            BottomAppBar(
                containerColor = Color.Transparent,
            ) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    HorizontalFloatingToolbar(expanded = true) {
                        TextButton(onClick = { searchOpen = true }) {
                            Icon(painterResource(R.drawable.ic_search), contentDescription = null)
                            Text(stringResource(R.string.search), Modifier.padding(start = 8.dp))
                        }
                    }
                }
            }
        },
    ) { contentPadding ->
        val colors = MaterialTheme.colorScheme
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.background)))
                .padding(contentPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier.widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 36.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Text(
                    stringResource(R.string.forecast),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
                ForecastSummary(ForecastFixtures.home)
            }
        }
    }

    if (searchOpen) {
        CitySearchSheet(onDismiss = { searchOpen = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CitySearchSheet(onDismiss: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCity by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = ForecastFixtures.cities.firstOrNull { it.city == selectedCity }
    val keyboard = LocalSoftwareKeyboardController.current
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    val close: () -> Unit = {
        scope.launch {
            keyboard?.hide()
            sheetState.hide()
            if (!sheetState.isVisible) onDismiss()
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        AnimatedContent(
            targetState = selected,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "Search and city preview",
        ) { forecast ->
            if (forecast == null) {
                SearchResults(
                    query = query,
                    onQueryChange = { query = it },
                    onSelect = {
                        keyboard?.hide()
                        selectedCity = it.city
                    },
                    onClose = close,
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SheetHeading(stringResource(R.string.forecast_preview), close)
                    ForecastSummary(forecast)
                    TextButton(onClick = { selectedCity = null }) {
                        Text(stringResource(R.string.back_to_search))
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResults(
    query: String,
    onQueryChange: (String) -> Unit,
    onSelect: (Forecast) -> Unit,
    onClose: () -> Unit,
) {
    val results = remember(query) { ForecastFixtures.search(query) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 440.dp)
            .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SheetHeading(stringResource(R.string.search_title), onClose)
        LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
            if (results.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.no_cities),
                        Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(results, key = { it.city }) { forecast ->
                Surface(onClick = { onSelect(forecast) }, shape = MaterialTheme.shapes.medium) {
                    ListItem(
                        headlineContent = { Text(forecast.city) },
                        supportingContent = { Text(forecast.country) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    )
                }
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.search_label)) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) {
                { TextButton(onClick = { onQueryChange("") }) { Text(stringResource(R.string.clear_search)) } }
            } else {
                null
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { results.firstOrNull()?.let(onSelect) }),
        )
    }
}

@Composable
private fun SheetHeading(title: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        TextButton(onClick = onClose) { Text(stringResource(R.string.close)) }
    }
}

@Composable
private fun ForecastSummary(forecast: Forecast) {
    val condition = when (forecast.condition) {
        Condition.Clear -> R.string.condition_clear
        Condition.PartlyCloudy -> R.string.condition_partly_cloudy
        Condition.LightRain -> R.string.condition_light_rain
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(forecast.country, style = MaterialTheme.typography.labelLarge)
        Text(
            forecast.city,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            stringResource(R.string.temperature_celsius, forecast.temperature),
            style = MaterialTheme.typography.displayLarge,
        )
        Text(stringResource(condition), style = MaterialTheme.typography.titleMedium)
        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(stringResource(R.string.today), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.high_low, forecast.high, forecast.low))
                Text(
                    stringResource(R.string.sample_forecast),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
