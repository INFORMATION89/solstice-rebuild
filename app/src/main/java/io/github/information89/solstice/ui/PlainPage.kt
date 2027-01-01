package io.github.information89.solstice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/** Text on a page without a sky. */
internal val pageInk: Color
    @Composable get() = if (isSystemInDarkTheme()) Color.White else plainInk

internal val pageColor: Color
    @Composable get() = if (isSystemInDarkTheme()) Color.Black else Color.White

/**
 * A page under its big title, white or black (docs/DESIGN.md). [behind] is drawn over that color, and [end] sits at
 * the end of the title's row.
 */
@Composable
internal fun PlainPage(
    title: String, list: LazyListState, behind: Modifier? = null, end: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    val page = pageColor
    val ink = pageInk
    val sides = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    val bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize().background(page), Alignment.TopCenter) {
        behind?.let { Spacer(it.fillMaxSize()) }
        LazyColumn(
            Modifier.widthIn(max = Layout.readingMaxWidth).fillMaxSize().windowInsetsPadding(sides),
            state = list,
            contentPadding = PaddingValues(bottom = bottom + Layout.barClearance),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = Layout.titleRow).padding(horizontal = Layout.gutter),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(title, Modifier.weight(1f).semantics { heading() }, color = ink,
                        style = MaterialTheme.typography.headlineLarge)
                    if (end != null) CompositionLocalProvider(LocalContentColor provides ink, end)
                }
            }
            content()
        }
    }
}

/** How far the page's title has scrolled away, 0 to 1. */
internal fun LazyListState.titleGone(): Float {
    if (firstVisibleItemIndex > 0) return 1f
    val title = layoutInfo.visibleItemsInfo.firstOrNull { it.index == 0 } ?: return 0f
    return (firstVisibleItemScrollOffset / title.size.toFloat()).coerceIn(0f, 1f)
}
