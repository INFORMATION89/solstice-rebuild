package io.github.information89.solstice.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import io.github.information89.solstice.R
import io.github.information89.solstice.places.*

@Composable
fun Toolbar(state: PlacesState, model: PlacesViewModel) {
    val preview = state.preview
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val showIcons = maxWidth >= Layout.maxWidth || LocalDensity.current.fontScale <= 1f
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
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.surfaceContainerHigh.copy(alpha = Layout.glassAlpha),
                            contentColor = colors.onSurface,
                        ),
                    ) {
                        if (preview == null && showIcons) {
                            ToolbarButtonIcon(R.drawable.ic_location_on)
                        }
                        Text(stringResource(if (preview == null) R.string.places else R.string.cancel))
                    }
                }
                if (preview == null) {
                    Button(onClick = model::search) {
                        if (showIcons) ToolbarButtonIcon(R.drawable.ic_search)
                        Text(stringResource(R.string.search))
                    }
                } else {
                    val saved = preview.id in state.saved?.ids.orEmpty()
                    Button(onClick = { model.select(preview) }, enabled = !state.busy) {
                        if (!saved && showIcons) ToolbarButtonIcon(R.drawable.ic_add)
                        Text(stringResource(if (saved) R.string.open else R.string.add))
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
