package io.github.information89.solstice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.information89.solstice.places.*
import io.github.information89.solstice.ui.*
import io.github.information89.solstice.weather.PlaceWeather
import io.github.information89.solstice.weather.WeatherViewModel
import java.io.File
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as SolsticeApp
        val source = app.weather
        setContent {
            val model = viewModel {
                val copy = File(applicationContext.noBackupFilesDir, "places")
                PlacesViewModel(source, PlaceStore(applicationContext.placeData, source, copy), createSavedStateHandle(), app.placeSearch,
                    openList = { applicationContext.assets.open("cities.tsv") },
                    recents = RecentStore(applicationContext.recentData, source.places))
            }
            val weather = viewModel { WeatherViewModel(source) }
            SolsticeTheme { Solstice(model, weather) }
        }
    }
}

@Composable
private fun Solstice(model: PlacesViewModel, weather: WeatherViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val saved = state.saved
    if (saved == null) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                if (state.failed) {
                    Text(stringResource(R.string.load_error))
                    Button(onClick = model::load) { Text(stringResource(R.string.retry)) }
                } else CircularProgressIndicator()
            }
        }
        return
    }
    val source = model.source
    val place = saved.current
    val preview = state.preview
    val asked = preview ?: place
    // On every resume and then each minute until paused, so an old hour never stays on screen.
    LifecycleResumeEffect(asked.id) {
        weather.refresh(asked)
        val ticking = lifecycleScope.launch { weather.keepCurrent(asked) }
        onPauseOrDispose {
            ticking.cancel()
            weather.leave(asked)
        }
    }
    val places by weather.state.collectAsStateWithLifecycle()
    // Nothing is known before the first ask.
    val current = places[place.id] ?: PlaceWeather(loading = true)
    val forecast = current.forecast
    val sky = remember(forecast) { forecast?.let(::resolveSky) }
    val pages = rememberPagerState(initialPage = Page.Forecast.ordinal) { Page.entries.size }
    val page = Page.entries[pages.currentPage]
    val outlookList = rememberLazyListState()
    val placesList = rememberLazyListState()
    val scope = rememberCoroutineScope()
    // The cards ask for weather only while Places is the page showing and nothing covers it.
    val onPlaces = preview == null && page == Page.Places && state.overlay == Overlay.None
    LifecycleResumeEffect(onPlaces) {
        val cards = if (onPlaces) lifecycleScope.launch {
            weather.keepCards({ model.state.value.saved?.places.orEmpty() }) {
                placesList.layoutInfo.visibleItemsInfo.mapNotNullTo(mutableSetOf()) { it.key as? String }
            }
        } else null
        onPauseOrDispose { cards?.cancel() }
    }
    // What the toolbar and the search sheet blur.
    val underSheet = rememberHazeState()

    // Editing places ends with Done or Back, on leaving the page, and when only Home is left with nothing to undo.
    var editing by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(page, preview, saved.places.size, state.removed) {
        if (page != Page.Places || preview != null || saved.places.size == 1 && state.removed.isEmpty()) editing = false
    }

    // Opening a place shows it on Forecast.
    var opened by rememberSaveable { mutableIntStateOf(state.opened) }
    LaunchedEffect(state.opened) {
        if (state.opened > opened) pages.scrollToPage(Page.Forecast.ordinal)
        opened = state.opened
    }
    // The page being moved to counts, so Back just after a tap doesn't leave the app.
    BackHandler(enabled = preview == null && pages.targetPage != Page.Forecast.ordinal) {
        scope.launch { pages.animateScrollToPage(Page.Forecast.ordinal) }
    }
    BackHandler(enabled = state.overlay == Overlay.Preview, onBack = model::back)
    // Added last, so it goes before the page's own Back.
    BackHandler(enabled = editing) { editing = false }

    if (preview == null) {
        SystemBarIcons(if (page == Page.Forecast && sky != null) sky.foreground else MaterialTheme.colorScheme.onSurface)
        val underToolbar = underSheet
        val position = { pages.currentPage + pages.currentPageOffsetFraction }
        val condition = forecast?.condition
        val tabs = listOf(
            ToolbarTab(stringResource(R.string.outlook), R.drawable.ic_calendar, R.drawable.ic_calendar_filled),
            ToolbarTab(stringResource(R.string.forecast), condition?.icon ?: R.drawable.ic_thermometer,
                condition?.selectedIcon ?: R.drawable.ic_thermometer_filled),
            ToolbarTab(stringResource(R.string.places), R.drawable.ic_map, R.drawable.ic_map_filled),
        )
        Box(Modifier.fillMaxSize()) {
            HorizontalPager(pages, Modifier.fillMaxSize(), userScrollEnabled = !editing) { index ->
                when (Page.entries[index]) {
                    Page.Outlook -> Box(Modifier.hazeSource(underToolbar)) { OutlookPage(forecast, outlookList, sky, toForecast = position,
                        about = current, onRetry = { weather.refresh(place) }) }
                    Page.Forecast -> ForecastScreen(place, forecast, sky = sky, underToolbar = underToolbar,
                        about = current, onRetry = { weather.refresh(place) })
                    Page.Places -> Box(Modifier.hazeSource(underToolbar)) {
                        LaunchedEffect(Unit) { model.readList() }
                        PlacesPage(state, model, places, placesList, editing, onEdit = { editing = true })
                    }
                }
            }
            val colors = rememberToolbarColors(sky, plain = { 1 - selection(position(), Page.Forecast.ordinal) })
            Column(Modifier.align(Alignment.BottomCenter), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Layout.space)) {
                // Before the toolbar, so a message comes up from behind it.
                PlacesMessage(state, model, visible = page == Page.Places, underToolbar, colors)
                Crossfade(editing, animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(), label = "toolbar") { done ->
                    if (done) DoneToolbar(underToolbar, colors, onDone = { editing = false })
                    else Toolbar(
                        tabs, page, position,
                        // The big title already names the other pages until it scrolls away.
                        nameShown = {
                            when (it) {
                                Page.Outlook -> outlookList.titleGone()
                                Page.Forecast -> 1f
                                Page.Places -> placesList.titleGone()
                            }
                        },
                        underToolbar, colors,
                        onPage = {
                            scope.launch {
                                if (it == page && it == Page.Outlook) outlookList.animateScrollToItem(0)
                                else pages.animateScrollToPage(it.ordinal)
                            }
                        },
                        onSearch = model::search,
                    )
                }
            }
        }
    } else {
        val about = places[preview.id] ?: PlaceWeather(loading = true)
        val previewed = about.forecast
        val previewSky = remember(previewed) { previewed?.let(::resolveSky) }
        val underToolbar = rememberHazeState()
        val known = preview.id in saved.ids
        SystemBarIcons(previewSky?.foreground ?: MaterialTheme.colorScheme.onSurface)
        ForecastScreen(preview, previewed, visiting = !known, sky = previewSky, underToolbar = underToolbar,
            about = about, onRetry = { weather.refresh(preview) }) {
            PreviewToolbar(known, state.busy, state.failed, underToolbar, rememberToolbarColors(previewSky),
                onCancel = model::back, onOpen = { model.select(preview) }, Modifier.align(Alignment.BottomCenter))
        }
    }

    // The sheet has its own window. If it closes before this window has focus again, a Back press
    // in that gap is lost, so keep the sheet (hidden) until focus is back.
    var fromSearch by remember { mutableStateOf(false) }
    val leaving = state.overlay == Overlay.Preview && fromSearch && !LocalWindowInfo.current.isWindowFocused
    SideEffect { fromSearch = state.overlay == Overlay.Search || leaving }
    if (state.overlay == Overlay.Search || leaving) {
        SearchSheet(state, model, underSheet)
    }
}
