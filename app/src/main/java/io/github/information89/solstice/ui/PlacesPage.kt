package io.github.information89.solstice.ui

import android.animation.ValueAnimator
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
import io.github.information89.solstice.R
import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.Place
import io.github.information89.solstice.weather.PlaceWeather
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** The saved places as cards, Home first. While [editing], they are rows that can be removed and moved. */
@Composable
internal fun PlacesPage(
    state: PlacesState, model: PlacesViewModel, weather: Map<String, PlaceWeather>, list: LazyListState,
    editing: Boolean, onEdit: () -> Unit, cards: Cards, onOpen: (Place) -> Unit,
) {
    val saved = state.saved ?: return
    val now = minuteClock()
    val reorder = remember(list) { Reorder(list) }
    val shown = reorder.shown(saved.places)
    // What TalkBack says about a change it can't see.
    var said by remember { mutableStateOf("") }
    val resources = LocalResources.current
    val editPlaces = stringResource(R.string.edit_places)
    LaunchedEffect(editing) { said = if (editing) editPlaces else "" }
    // What is shown counts too: a change that fails at once leaves the saved places and the failure as they were.
    LaunchedEffect(saved, state.failed, reorder.dragging, shown) { reorder.caughtUp(saved.places.map { it.id }, state.failed) }

    fun say(place: Place, at: Int) {
        said = resources.getString(R.string.place_position, place.name, at + 1, reorder.current.size)
    }
    // Undo puts back a place whose removal was still being saved, so nothing is left hidden.
    LaunchedEffect(state.removed.isEmpty()) { if (state.removed.isEmpty()) reorder.restored() }
    SideEffect {
        reorder.saved = saved.places
        reorder.onDrop = { place, position ->
            model.moveTo(place, position)
            say(place, position + 1)
        }
    }
    fun remove(place: Place) {
        reorder.removing(place)
        model.remove(place)
    }
    fun step(place: Place, by: Int) {
        val to = reorder.current.indexOfFirst { it.id == place.id } + by
        if (to < 1 || to >= reorder.current.size) return
        reorder.ask(place, to)
        if (by < 0) model.moveUp(place) else model.moveDown(place)
        say(place, to)
    }

    // Android's "Remove animations". Compose's own movements are then instant, and nothing tilts or lifts.
    val still = !ValueAnimator.areAnimatorsEnabled()
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    val place = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val appear = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val leave = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    FollowDrag(reorder, list)

    Box {
        PlainPage(stringResource(R.string.places), list) {
            items(shown, key = { it.id }) { item ->
                val home = item == model.source.home
                val index = shown.indexOf(item)
                val canUp = index > 1
                val canDown = !home && index < shown.lastIndex
                val under = if (home) stringResource(R.string.home)
                    else whereIs(item, sameName = saved.places.filter { it.id != item.id && it.name == item.name })
                val actions = if (home) emptyList() else listOfNotNull(
                    CustomAccessibilityAction(stringResource(R.string.move_up)) { step(item, -1); true }.takeIf { canUp },
                    CustomAccessibilityAction(stringResource(R.string.move_down)) { step(item, 1); true }.takeIf { canDown },
                    CustomAccessibilityAction(stringResource(R.string.remove)) { remove(item); true },
                )
                val held = reorder.id == item.id
                val lift by animateFloatAsState(
                    if (held && reorder.dragging && !still) Layout.dragLift else 1f, spring, label = "lift")
                val tilt by animateFloatAsState(
                    if (held && !still) reorder.lean * Layout.dragTilt else 0f, spring, label = "tilt")
                var swipe by remember { mutableFloatStateOf(0f) }
                var springing by remember { mutableStateOf<Job?>(null) }
                val scope = rememberCoroutineScope()
                fun back() {
                    springing = scope.launch { animate(swipe, 0f, animationSpec = spring) { value, _ -> swipe = value } }
                }
                DisposableEffect(item.id) { onDispose { reorder.drop(item.id, cancelled = true) } }
                PlaceCard(
                    item, under, weather[item.id], now, cards.skies.getOrPut(item.id) { CardSky() },
                    Modifier.animateItem(appear, if (held) null else place, leave)
                        .zIndex(if (held) 1f else 0f)
                        .padding(start = Layout.gutter, end = Layout.gutter, bottom = Layout.cardGap)
                        // Where its page grows from and shrinks back to.
                        .onGloballyPositioned { cards.spots[item.id] = Rect(it.positionInRoot(), it.size.toSize()) }
                        .then(if (cards.focus == item.id) Modifier.takesFocusBack(cards) else Modifier)
                        // Before the layer, so a lifted or swiped card doesn't change how far the finger moved.
                        .then(if (home) Modifier else Modifier.holdToDrag(reorder, item.id))
                        .then(if (home || editing) Modifier else Modifier.swipeToStart(
                            rightToLeft,
                            onMove = {
                                springing?.cancel()
                                swipe = it
                            },
                            onEnd = { far -> if (far) remove(item) else back() },
                        ))
                        .graphicsLayer {
                            translationX = swipe
                            translationY = reorder.offset(item.id)
                            scaleX = lift
                            scaleY = lift
                            rotationZ = if (rightToLeft) -tilt else tilt
                        },
                    enabled = !state.busy,
                    editing = editing,
                    actions = actions,
                    row = {
                        EditRow(
                            item.name, under, home, canUp, canDown,
                            onRemove = { remove(item) }, onUp = { step(item, -1) }, onDown = { step(item, 1) },
                            handle = Modifier.dragHandle(reorder, item.id, if (still) 1f else Layout.dragLift),
                        )
                    },
                    onClick = { onOpen(item) },
                )
            }
            if (!editing && shown.size > 1) item {
                Box(Modifier.fillMaxWidth(), Alignment.Center) {
                    TextButton(onClick = onEdit) { Text(editPlaces, color = pageInk) }
                }
            }
        }
        Box(Modifier.size(1.dp).semantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = said
        })
    }
}
