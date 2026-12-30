package io.github.information89.solstice.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.Forecast
import io.github.information89.solstice.weather.Freshness
import io.github.information89.solstice.weather.staysDry
import io.github.information89.solstice.weather.week

/** The days ahead (docs/OUTLOOK_SCREEN.md). The advice cards come later, above the week. */
@Composable
internal fun OutlookPage(forecast: Forecast?, list: LazyListState) {
    val ink = pageInk
    val days = remember(forecast) { forecast?.week().orEmpty() }
    val dry = remember(days) { staysDry(days.map { it.day }) }
    PlainPage(stringResource(R.string.outlook), list) {
        item {
            CompositionLocalProvider(LocalContentColor provides ink) {
                Column(Modifier.fillMaxWidth().padding(horizontal = Layout.gutter)) {
                    val style = MaterialTheme.typography
                    if (forecast?.freshness == Freshness.Stale) Text(stringResource(R.string.stale), style = style.bodySmall)
                    Spacer(Modifier.height(Layout.outlookTitleGap))
                    if (days.isEmpty()) Text(stringResource(R.string.unavailable), style = style.bodyLarge)
                    else {
                        if (dry) BesideLine(stringResource(R.string.dry_week))
                        WeekCard(days, forecast!!)
                    }
                }
            }
        }
    }
}

/** The weather in between, with the line that leads to the card under it. */
@Composable
private fun BesideLine(text: String) {
    val color = LocalContentColor.current.copy(alpha = Layout.timelineAlpha)
    Text(text, Modifier.fillMaxWidth().drawBehind {
        val width = Layout.timeline.toPx()
        // Under the center of the cards' icons.
        val start = (Layout.cardInset + Layout.symbol / 2).toPx()
        val x = if (layoutDirection == LayoutDirection.Ltr) start else size.width - start
        drawLine(color, Offset(x, width / 2), Offset(x, size.height - Layout.timelineGap.toPx() - width / 2), width, StrokeCap.Round)
    }.padding(start = Layout.timelineText, bottom = Layout.group), style = MaterialTheme.typography.bodyLarge)
}
