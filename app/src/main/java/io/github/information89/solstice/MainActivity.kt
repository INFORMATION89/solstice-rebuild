package io.github.information89.solstice

import android.animation.ValueAnimator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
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
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

/** Runs an animation at its own speed with "Remove animations" on, for the fade that takes a movement's place. */
private object FullSpeed : MotionDurationScale {
    override val scaleFactor = 1f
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
    // Outlook and Forecast on the main pages are always Home's.
    val place = source.home
    val preview = state.preview

    // The place opened over Places. It is screen state only: nothing about it is saved with the places.
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    // The place whose page is drawn, which stays a moment after it is closed.
    var drawnId by remember { mutableStateOf(openId) }
    // 0 is its card and 1 the whole screen.
    var growth by remember { mutableStateOf(Animatable(if (openId == null) 0f else 1f)) }
    var moving by remember { mutableStateOf<Job?>(null) }
    val cards = remember { Cards() }
    // Editing places ends with Done or Back, on leaving the page, and when only Home is left with nothing to undo.
    var editing by rememberSaveable { mutableStateOf(false) }
    // Adding a place or choosing a saved one in search opens it. Its preview is already the whole page, so it
    // doesn't grow.
    var opened by rememberSaveable { mutableIntStateOf(state.opened) }
    var arrived by remember { mutableStateOf<String?>(null) }
    if (state.opened != opened) {
        if (state.opened > opened) {
            moving?.cancel()
            editing = false
            openId = saved.current.id
            drawnId = openId
            growth = Animatable(1f)
            cards.closed(null)
            arrived = openId
        }
        opened = state.opened
    }
    // A place that is no longer saved can't be open.
    if (openId != null && saved.places.none { it.id == openId }) {
        openId = null
        drawnId = null
    }
    val asked = preview ?: saved.places.firstOrNull { it.id == openId } ?: place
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
    val onPlaces = preview == null && openId == null && page == Page.Places && state.overlay == Overlay.None
    LifecycleResumeEffect(onPlaces) {
        val asking = if (onPlaces) lifecycleScope.launch {
            weather.keepCards({ model.state.value.saved?.places.orEmpty() }) {
                placesList.layoutInfo.visibleItemsInfo.mapNotNullTo(mutableSetOf()) { it.key as? String }
            }
        } else null
        onPauseOrDispose { asking?.cancel() }
    }
    // What the toolbar and the search sheet blur.
    val underSheet = rememberHazeState()

    LaunchedEffect(page, preview, saved.places.size, state.removed) {
        if (page != Page.Places || preview != null || saved.places.size == 1 && state.removed.isEmpty()) editing = false
    }
    // Behind the page that was opened without growing, Places comes up with its card on screen.
    LaunchedEffect(arrived) {
        val id = arrived ?: return@LaunchedEffect
        pages.scrollToPage(Page.Places.ordinal)
        placesList.bringCard(id, saved.places.indexOfFirst { it.id == id })
        arrived = null
    }

    // Android's "Remove animations". The page then fades, so that fade still runs.
    val still = !ValueAnimator.areAnimatorsEnabled()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    // Grows or shrinks from wherever it is now, after bringing the card [to] on screen.
    fun move(target: Float, to: String? = null) {
        val page = growth
        val velocity = page.velocity
        moving?.cancel()
        moving = scope.launch {
            if (to != null) placesList.bringCard(to, saved.places.indexOfFirst { it.id == to })
            withContext(if (still) FullSpeed else EmptyCoroutineContext) {
                page.animateTo(target, if (still) effects else spatial, velocity)
            }
            if (target == 0f) drawnId = null
        }
    }
    fun open(id: String) {
        editing = false
        if (drawnId != id) growth = Animatable(0f)
        drawnId = id
        openId = id
        cards.closed(null)
        move(1f)
    }
    fun close() {
        val id = openId ?: return
        openId = null
        cards.closed(id)
        move(0f, to = id)
    }

    // The page being moved to counts, so Back just after a tap doesn't leave the app.
    BackHandler(enabled = preview == null && openId == null && pages.targetPage != Page.Forecast.ordinal) {
        scope.launch { pages.animateScrollToPage(Page.Forecast.ordinal) }
    }
    BackHandler(enabled = state.overlay == Overlay.Preview, onBack = model::back)
    // Added last, so it goes before the page's own Back.
    BackHandler(enabled = editing) { editing = false }

    if (preview == null) {
        if (openId == null) {
            SystemBarIcons(if (page == Page.Forecast && sky != null) sky.foreground else MaterialTheme.colorScheme.onSurface)
        }
        val underToolbar = underSheet
        val position = { pages.currentPage + pages.currentPageOffsetFraction }
        // Under an opened place, TalkBack can't reach the pages.
        Box(Modifier.fillMaxSize().then(if (openId != null) Modifier.clearAndSetSemantics {} else Modifier)) {
            HorizontalPager(pages, Modifier.fillMaxSize(), userScrollEnabled = !editing) { index ->
                when (val shown = Page.entries[index]) {
                    Page.Outlook, Page.Forecast -> PlacePage(shown, place, current, sky, outlookList, position,
                        underToolbar, onRetry = { weather.refresh(place) })
                    Page.Places -> Box(Modifier.hazeSource(underToolbar)) {
                        LaunchedEffect(Unit) { model.readList() }
                        PlacesPage(state, model, places, placesList, editing, onEdit = { editing = true }, cards,
                            onOpen = { open(it.id) })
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
                    else PagesToolbar(pages, forecast?.condition, outlookList, underToolbar, colors, placesList,
                        onSearch = model::search)
                }
            }
        }

        val drawn = saved.places.firstOrNull { it.id == drawnId }
        if (drawn != null) key(drawn.id) {
            val open = openId == drawn.id
            val about = places[drawn.id] ?: PlaceWeather(loading = true)
            val found = about.forecast
            val openSky = remember(found) { found?.let(::resolveSky) }
            val skyImage = remember { SkyImage() }
            val inner = rememberPagerState(initialPage = Page.Forecast.ordinal) { Page.Places.ordinal }
            val innerList = rememberLazyListState()
            val underInner = rememberHazeState()
            val innerPosition = { inner.currentPage + inner.currentPageOffsetFraction }
            if (open) {
                SystemBarIcons(if (inner.currentPage == Page.Forecast.ordinal && openSky != null) openSky.foreground
                    else MaterialTheme.colorScheme.onSurface)
            }
            BackHandler(enabled = open && inner.targetPage != Page.Forecast.ordinal) {
                scope.launch { inner.animateScrollToPage(Page.Forecast.ordinal) }
            }
            // The page shrinks toward its card with the finger. Letting go early grows it back from there.
            PredictiveBackHandler(enabled = open && inner.targetPage == Page.Forecast.ordinal) { events ->
                moving?.cancel()
                val from = growth.value.coerceIn(0f, 1f)
                var brought = false
                try {
                    events.collect {
                        if (!brought) placesList.bringCard(drawn.id, saved.places.indexOf(drawn))
                        brought = true
                        // ✕ during the gesture has already sent the page back to its card.
                        if (openId == drawn.id) growth.snapTo(from * (1 - it.progress))
                    }
                    close()
                } catch (cancelled: CancellationException) {
                    // ✕ during the gesture closes the place, which also ends up here.
                    if (openId == drawn.id) move(1f)
                    throw cancelled
                }
            }
            OpenedPlace(drawn, open, growth, still, cards, openSky, found, skyImage, onReopen = { open(drawn.id) }) {
                HorizontalPager(inner, Modifier.fillMaxSize()) { index ->
                    PlacePage(Page.entries[index], drawn, about, openSky, innerList, innerPosition, underInner,
                        onRetry = { weather.refresh(drawn) }, close = { CloseButton(::close) }, skyImage = skyImage)
                }
                val colors = rememberToolbarColors(openSky,
                    plain = { 1 - selection(innerPosition(), Page.Forecast.ordinal) })
                Box(Modifier.fillMaxSize(), Alignment.BottomCenter) {
                    PagesToolbar(inner, found?.condition, innerList, underInner, colors)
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
