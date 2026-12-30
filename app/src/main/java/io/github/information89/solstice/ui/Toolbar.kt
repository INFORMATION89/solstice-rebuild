package io.github.information89.solstice.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import io.github.information89.solstice.R
import io.github.information89.solstice.places.*

@Composable
fun Toolbar(state: PlacesState, model: PlacesViewModel) {
    val preview = state.preview
    val saved = preview?.id in state.saved?.ids.orEmpty()
    val primaryLabel = stringResource(if (preview == null) R.string.places else R.string.cancel)
    val secondaryLabel = stringResource(when {
        preview == null -> R.string.search
        saved -> R.string.open
        else -> R.string.add
    })
    val colors = MaterialTheme.colorScheme
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelLarge
    val direction = LocalLayoutDirection.current
    val density = LocalDensity.current
    val buttonPadding = ButtonDefaults.ContentPadding
    val horizontalPadding = buttonPadding.calculateStartPadding(direction) +
        buttonPadding.calculateEndPadding(direction)
    val iconWidth = ButtonDefaults.IconSize + ButtonDefaults.IconSpacing
    val primaryWidth = with(density) {
        textMeasurer.measure(primaryLabel, style = labelStyle, maxLines = 1).size.width.toDp()
    }
    val secondaryWidth = with(density) {
        textMeasurer.measure(secondaryLabel, style = labelStyle, maxLines = 1).size.width.toDp()
    }
    val primaryWithIcon = primaryWidth + horizontalPadding + if (preview == null) iconWidth else 0.dp
    val secondaryWithIcon = secondaryWidth + horizontalPadding + if (!saved) iconWidth else 0.dp
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val buttonsWidth = maxOf(primaryWithIcon, ButtonDefaults.MinWidth) +
            maxOf(secondaryWithIcon, ButtonDefaults.MinWidth)
        val showIcons = buttonsWidth + Layout.space + Layout.gutter * 2 <= maxWidth
        // Large text on a small screen: less space inside keeps both buttons on one row.
        val padding = if (showIcons) buttonPadding else PaddingValues(horizontal = Layout.group, vertical = Layout.space)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (state.failed && preview != null) Surface { SaveError() }
            FlowRow(
                Modifier.padding(horizontal = Layout.gutter, vertical = Layout.space),
                horizontalArrangement = Arrangement.spacedBy(Layout.space, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(Layout.space),
            ) {
                // Protect the translucent toolbar from the sky with a themed backing.
                Surface(shape = CircleShape, color = colors.surface) {
                    FilledTonalButton(
                        onClick = if (preview == null) model::places else model::back,
                        enabled = !state.busy,
                        contentPadding = padding,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.surfaceContainerHigh.copy(alpha = Layout.glassAlpha),
                            contentColor = colors.onSurface,
                        ),
                    ) {
                        if (preview == null && showIcons) {
                            ToolbarButtonIcon(R.drawable.ic_location_on)
                        }
                        Text(primaryLabel)
                    }
                }
                if (preview == null) {
                    Button(onClick = model::search, contentPadding = padding) {
                        if (showIcons) ToolbarButtonIcon(R.drawable.ic_search)
                        Text(secondaryLabel)
                    }
                } else {
                    Button(onClick = { model.select(preview) }, enabled = !state.busy, contentPadding = padding) {
                        if (!saved && showIcons) ToolbarButtonIcon(R.drawable.ic_add)
                        Text(secondaryLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbarButtonIcon(icon: Int) {
    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
}
