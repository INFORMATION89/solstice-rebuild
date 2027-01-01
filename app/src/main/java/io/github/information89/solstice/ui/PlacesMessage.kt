package io.github.information89.solstice.ui

import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import dev.chrisbanes.haze.HazeState
import io.github.information89.solstice.R
import io.github.information89.solstice.places.PlacesState
import io.github.information89.solstice.places.PlacesViewModel
import kotlinx.coroutines.delay

private data class Message(val failed: Boolean, val text: String)

/**
 * The message above the toolbar on Places: a change that couldn't be saved, or what Undo puts back.
 * Its time runs even while another page hides it.
 */
@Composable
internal fun PlacesMessage(
    state: PlacesState, model: PlacesViewModel, visible: Boolean, haze: HazeState, colors: ToolbarColors,
) {
    // The person let the message about a failed save go. The changes still wait in the model.
    var dropped by remember { mutableStateOf(false) }
    LaunchedEffect(state.failed) { if (!state.failed) dropped = false }
    val removed = state.removed
    val message = when {
        state.failed && !dropped -> Message(true, stringResource(R.string.places_failed))
        removed.size == 1 -> Message(false, stringResource(R.string.place_removed, removed.single().place.name))
        removed.size > 1 -> Message(false, pluralStringResource(R.plurals.places_removed, removed.size, removed.size))
        else -> null
    }
    val gone by rememberUpdatedState({ if (message?.failed == true) dropped = true else model.forgetRemoved() })

    val accessibility = LocalAccessibilityManager.current
    val talkBack = LocalContext.current.getSystemService(AccessibilityManager::class.java)
    // Each removal starts the time over.
    LaunchedEffect(message?.failed, removed) {
        // With TalkBack on, a message with an action waits.
        if (message == null || talkBack?.isTouchExplorationEnabled == true) return@LaunchedEffect
        delay(accessibility?.calculateRecommendedTimeoutMillis(Layout.messageMillis,
            containsIcons = !message.failed, containsText = true, containsControls = true) ?: Layout.messageMillis)
        gone()
    }

    val slide = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val appear = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val leave = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    AnimatedContent(
        message.takeIf { visible },
        transitionSpec = {
            // Up from behind the toolbar and back. One message changes into the next in place.
            val enter = if (initialState == null) slideInVertically(slide) { it * 2 } + fadeIn(appear) else fadeIn(appear)
            val exit = if (targetState == null) slideOutVertically(slide) { it * 2 } + fadeOut(leave) else fadeOut(leave)
            enter togetherWith exit using SizeTransform(clip = false)
        },
        contentAlignment = Alignment.BottomCenter,
        contentKey = { it?.failed },
        label = "message",
    ) { shown ->
        if (shown != null) {
            SwipeToDismissBox(
                rememberSwipeToDismissBoxState(),
                backgroundContent = {},
                Modifier.padding(horizontal = Layout.gutter),
                onDismiss = { gone() },
            ) {
                FlowRow(
                    Modifier.toolbarGlass(haze, colors, Layout.messageCorner).heightIn(min = Layout.messageMin)
                        .padding(horizontal = Layout.gutter),
                    horizontalArrangement = Arrangement.spacedBy(Layout.space),
                    verticalArrangement = Arrangement.Center,
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!shown.failed) {
                            Icon(painterResource(R.drawable.ic_delete), contentDescription = null,
                                Modifier.size(Layout.symbol), tint = colors.ink)
                            Spacer(Modifier.width(Layout.space))
                        }
                        Text(
                            shown.text,
                            Modifier.padding(vertical = Layout.space).semantics { liveRegion = LiveRegionMode.Polite },
                            color = colors.ink, style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    TextButton(onClick = { if (shown.failed) model.retry() else model.undo() }) {
                        Text(stringResource(if (shown.failed) R.string.retry else R.string.undo))
                    }
                }
            }
        }
    }
}
