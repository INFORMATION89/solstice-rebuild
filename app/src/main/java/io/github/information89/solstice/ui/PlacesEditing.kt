package io.github.information89.solstice.ui

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.Place

/**
 * The order Places shows while a card is dragged, and until the saved places catch up with what was asked.
 * So nothing jumps back while a change is being saved. Home is first in every list here and never moves.
 */
internal class Reorder(private val list: LazyListState) {
    private var asked by mutableStateOf<List<String>?>(null)
    private var leaving by mutableStateOf(emptySet<String>())
    /** The card being dragged, or settling after it was let go. */
    var id by mutableStateOf<String?>(null)
        private set
    var dragging by mutableStateOf(false)
        private set
    /** Where the finger has the card's top, in the list. */
    var top by mutableFloatStateOf(0f)
        private set
    private var settling by mutableFloatStateOf(0f)
    /** How fast the card is moving, -1 to 1. */
    var lean by mutableFloatStateOf(0f)
    private var askedBefore: List<String>? = null
    private var idsBefore = emptyList<String>()

    /** The saved places, as the page last got them. */
    var saved = emptyList<Place>()
    /** The places as they are shown now, which can be ahead of what the screen has drawn. */
    val current get() = shown(saved)
    private val ids get() = current.map { it.id }
    /** Saves a dragged card's position after Home, from 0. */
    var onDrop: (Place, Int) -> Unit = { _, _ -> }

    fun shown(saved: List<Place>): List<Place> {
        val kept = saved.filter { it.id !in leaving }
        val order = asked ?: return kept
        return kept.sortedBy { order.indexOf(it.id).takeIf { at -> at >= 0 } ?: Int.MAX_VALUE }
    }

    /** Called when the saved places change or a save fails. */
    fun caughtUp(saved: List<String>, failed: Boolean) {
        if (failed) {
            // A card under the finger keeps its place until it is let go.
            if (dragging) return
            // The page goes back to what is saved. The message says why.
            asked = null
            leaving = emptySet()
            return
        }
        leaving = leaving.filterTo(mutableSetOf()) { it in saved }
        val order = asked ?: return
        if (!dragging && saved.filter { it in order && it !in leaving } == order.filter { it in saved && it !in leaving }) {
            asked = null
        }
    }

    /** Nothing is left to undo, so a card that was hidden while leaving is shown again if it is still saved. */
    fun restored() {
        leaving = emptySet()
    }

    /** The card leaves the page at once, while its removal is saved. */
    fun removing(place: Place) {
        leaving = leaving + place.id
    }

    /** Puts [place] at [to] in the shown list, where Home is at 0. */
    fun ask(place: Place, to: Int) {
        asked = ids.toMutableList().apply {
            remove(place.id)
            add(to.coerceIn(1, size), place.id)
        }
    }

    private fun slot(key: String) = list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }

    /** Where the dragged card is drawn: under the finger, but never above Home. */
    private fun drawnTop(): Float {
        val home = current.firstOrNull()?.let { slot(it.id) } ?: return top
        return maxOf(top, (home.offset + home.size).toFloat())
    }

    /** How far from its slot the card [key] is drawn. */
    fun offset(key: String): Float {
        if (key != id) return 0f
        if (!dragging) return settling
        val slot = slot(key) ?: return 0f
        return drawnTop() - slot.offset
    }

    fun start(key: String): Boolean {
        val slot = slot(key)
        if (dragging || slot == null || ids.indexOf(key) < 1) return false
        top = slot.offset + offset(key)
        askedBefore = asked
        idsBefore = ids
        settling = 0f
        id = key
        dragging = true
        return true
    }

    fun drag(by: Float) {
        if (dragging) top += by
    }

    /** Moves the others out of the way once the dragged card's leading edge passes the middle of the next one. */
    fun makeRoom() {
        val key = id ?: return
        val mine = slot(key) ?: return
        val order = ids
        val at = order.indexOf(key)
        // The title is the list's first item. Wait until the list has laid out the last move.
        if (at < 1 || mine.index != at + 1) return
        fun middle(index: Int) = order.getOrNull(index)?.let(::slot)?.let { it.offset + it.size / 2f }
        val top = drawnTop()
        val after = middle(at + 1)
        val before = middle(at - 1)
        val to = if (after != null && top + mine.size > after) at + 1
            else if (at > 1 && before != null && top < before) at - 1
            else return
        // Keeps the list from following the card that was first on screen to its new spot.
        list.requestScrollToItem(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset)
        ask(current[at], to)
    }

    /** -1 or 1 while the dragged card is within [edge] of the list's top or bottom, else 0. */
    fun scrollWay(edge: Float): Int {
        val mine = id?.let(::slot) ?: return 0
        val layout = list.layoutInfo
        val top = drawnTop()
        return when {
            top < layout.viewportStartOffset + edge && ids.indexOf(id) > 1 -> -1
            top + mine.size > layout.viewportEndOffset - layout.afterContentPadding - edge -> 1
            else -> 0
        }
    }

    /** Lets go. The order is saved once, here. A [cancelled] drag puts the card back. */
    fun drop(key: String, cancelled: Boolean = false) {
        if (!dragging || id != key) return
        settling = offset(key)
        dragging = false
        lean = 0f
        val at = ids.indexOf(key)
        if (cancelled) asked = askedBefore
        else if (at >= 1 && ids != idsBefore) onDrop(current[at], at - 1)
    }

    /** Brings a card that was let go into its slot. */
    suspend fun settle(spec: AnimationSpec<Float>) {
        if (dragging || id == null) return
        animate(settling, 0f, animationSpec = spec) { value, _ -> settling = value }
        id = null
    }
}

/** While a card is dragged, makes room for it, scrolls near the edges and follows the finger's speed. */
@Composable
internal fun FollowDrag(reorder: Reorder, list: LazyListState) {
    val density = LocalDensity.current
    val settle = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(reorder.dragging) {
        if (!reorder.dragging) {
            reorder.settle(settle)
            return@LaunchedEffect
        }
        val edge = with(density) { Layout.dragScrollEdge.toPx() }
        val speed = with(density) { Layout.dragScrollSpeed.toPx() }
        val fullTilt = with(density) { Layout.dragTiltSpeed.toPx() }
        var then = withFrameNanos { it }
        var top = reorder.top
        while (reorder.dragging) {
            val now = withFrameNanos { it }
            val seconds = (now - then) / 1_000_000_000f
            then = now
            if (seconds <= 0f) continue
            reorder.lean = ((reorder.top - top) / seconds / fullTilt).coerceIn(-1f, 1f)
            top = reorder.top
            reorder.makeRoom()
            val way = reorder.scrollWay(edge)
            if (way != 0) list.scrollBy(way * speed * seconds)
        }
    }
}

/**
 * Holding the card and then dragging moves it. It takes the touches before the card's own tap does, so letting
 * go doesn't open the place.
 */
internal fun Modifier.holdToDrag(reorder: Reorder, id: String) = pointerInput(reorder, id) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val held = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
        if (!reorder.start(id)) return@awaitEachGesture
        var cancelled = true
        while (true) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == held.id } ?: break
            val up = change.changedToUp()
            val by = change.positionChange().y
            change.consume()
            if (up) cancelled = false
            if (up || !change.pressed) break
            reorder.drag(by)
        }
        reorder.drop(id, cancelled)
    }
}

/**
 * Swiping toward the start of the line. It takes a drag only when it begins that way, so a drag toward the end
 * still goes to the pages, and an upward or downward one to the list. [onMove] gets how far the card is,
 * and [onEnd] whether it was let go past [Layout.swipeRemove].
 */
internal fun Modifier.swipeToStart(rightToLeft: Boolean, onMove: (Float) -> Unit, onEnd: (Boolean) -> Unit) =
    pointerInput(rightToLeft) {
        val way = if (rightToLeft) 1 else -1
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var far = 0f
            val first = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                if (over * way > 0) {
                    change.consume()
                    far = over
                }
            } ?: return@awaitEachGesture
            onMove(far)
            val letGo = horizontalDrag(first.id) {
                far = (far + it.positionChange().x).let { x -> if (x * way > 0) x else 0f }
                it.consume()
                onMove(far)
            }
            onEnd(letGo && far * way >= Layout.swipeRemove.toPx())
        }
    }

/** A card as a row: remove, the name over its region, and the handle. Home has its icon and no buttons. */
@Composable
internal fun EditRow(
    name: String,
    under: String,
    home: Boolean,
    canUp: Boolean,
    canDown: Boolean,
    onRemove: () -> Unit,
    onUp: () -> Unit,
    onDown: () -> Unit,
    handle: Modifier = Modifier,
) {
    // The icons sit this far in, and this far from the text, inside buttons that are larger than they are.
    val spare = (Layout.linkRow - Layout.symbol) / 2
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = Layout.placeRow)
            .padding(horizontal = Layout.rowIconInset - spare),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (home) {
            Box(Modifier.size(Layout.linkRow), Alignment.Center) {
                Icon(painterResource(R.drawable.ic_home), contentDescription = null, Modifier.size(Layout.symbol))
            }
        } else {
            val label = stringResource(R.string.remove_place, name)
            IconButton(onClick = onRemove, Modifier.size(Layout.linkRow).semantics { contentDescription = label }) {
                Icon(painterResource(R.drawable.ic_do_not_disturb_on), contentDescription = null,
                    Modifier.size(Layout.symbol))
            }
        }
        Column(Modifier.weight(1f).padding(start = Layout.rowIconGap - spare, end = Layout.rowIconGap - spare,
            top = Layout.space, bottom = Layout.space)) {
            Text(name, style = MaterialTheme.typography.titleMedium)
            Text(under, style = MaterialTheme.typography.bodyMedium)
        }
        if (!home) {
            var menu by remember { mutableStateOf(false) }
            val label = stringResource(R.string.move_place, name)
            // As tall as the row, so the menu opens under the row and not under the icon.
            Box(Modifier.fillMaxHeight().width(Layout.linkRow), Alignment.Center) {
                Box(
                    Modifier.size(Layout.linkRow).clip(CircleShape)
                        .clickable(role = Role.Button) { menu = true }
                        .then(handle)
                        .semantics { contentDescription = label },
                    Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_drag_handle), contentDescription = null,
                        Modifier.size(Layout.symbol))
                }
                DropdownMenu(
                    menu, onDismissRequest = { menu = false },
                    offset = DpOffset(0.dp, Layout.menuGap),
                    shape = RoundedCornerShape(Layout.menuCorner),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = Layout.menuShadow,
                    border = BorderStroke(Layout.cardOutline, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    @Composable
                    fun item(text: Int, onClick: () -> Unit) = DropdownMenuItem(
                        text = { Text(stringResource(text), style = MaterialTheme.typography.labelLarge) },
                        onClick = {
                            menu = false
                            onClick()
                        },
                        contentPadding = PaddingValues(horizontal = Layout.menuInset),
                    )
                    if (canUp) item(R.string.move_up, onUp)
                    if (canDown) item(R.string.move_down, onDown)
                }
            }
        }
    }
}

/** Dragging the handle moves its card at once. The handle is on the card, so it measures in the card's [lift]ed size. */
internal fun Modifier.dragHandle(reorder: Reorder, id: String, lift: Float) = pointerInput(reorder, id, lift) {
    detectDragGestures(
        onDragStart = { reorder.start(id) },
        onDragEnd = { reorder.drop(id) },
        onDragCancel = { reorder.drop(id, cancelled = true) },
    ) { change, by ->
        change.consume()
        reorder.drag(by.y * lift)
    }
}
