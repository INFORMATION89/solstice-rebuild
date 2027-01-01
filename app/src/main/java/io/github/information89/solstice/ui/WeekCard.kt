package io.github.information89.solstice.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout as CustomLayout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import io.github.information89.solstice.R
import io.github.information89.solstice.weather.*
import java.time.LocalDate
import java.time.format.TextStyle as DayStyle
import java.util.Locale
import kotlin.math.roundToInt

/** Where a pill starts and ends, as shares of the scale from the coldest (0) to the warmest (1) day. */
internal fun pillSpan(highC: Double, lowC: Double, coldestC: Double, warmestC: Double, least: Float): Pair<Float, Float> {
    val range = warmestC - coldestC
    if (range <= 0) return (1 - least) / 2 to (1 + least) / 2
    val low = ((lowC - coldestC) / range).toFloat()
    val high = ((highC - coldestC) / range).toFloat()
    if (high - low >= least) return low to high
    val start = ((low + high - least) / 2).coerceIn(0f, 1 - least)
    return start to start + least
}

/** Everything a day shows, ready to draw. */
private class DayColumn(
    val name: String, val high: String?, val low: String?, val condition: Condition?, val description: String,
    /** Null without both temperatures. */
    val pill: ((least: Float) -> Pair<Float, Float>)?,
    /** Its high and name are bold. */
    val serious: Boolean,
) {
    val weight get() = if (serious) FontWeight.Bold else null
}

/** The week's temperatures and weather. Days 8 to 10 are a swipe to the side. */
@Composable
internal fun WeekCard(days: List<DayReading>, today: LocalDate, serious: Set<LocalDate>, shape: Shape = MaterialTheme.shapes.extraLarge) {
    val locale = LocalConfiguration.current.locales[0]
    val format = formatting()
    val warmest = days.mapNotNull { it.highC }.maxOrNull()
    val coldest = days.mapNotNull { it.lowC }.minOrNull()
    val columns = days.map { (day, high, low) ->
        fun name(style: DayStyle) = day.date.dayOfWeek.getDisplayName(style, locale)
        val isToday = day.date == today
        val shownHigh = high?.let { stringResource(R.string.temperature, format.degrees(it)) }
        val shownLow = low?.let { stringResource(R.string.temperature, format.degrees(it)) }
        DayColumn(
            if (isToday) stringResource(R.string.today) else name(DayStyle.SHORT_STANDALONE).capitalized(locale),
            shownHigh, shownLow, day.condition,
            listOfNotNull(
                if (isToday) stringResource(R.string.today) else name(DayStyle.FULL_STANDALONE).capitalized(locale),
                day.condition?.let { stringResource(it.label) },
                if (high != null && low != null) stringResource(R.string.range, format.degrees(high), format.degrees(low))
                else shownHigh ?: shownLow ?: stringResource(R.string.missing),
            ).joinToString(", "),
            if (high == null || low == null || coldest == null || warmest == null) null
            else { least -> pillSpan(high, low, coldest, warmest, least) },
            day.date in serious,
        )
    }
    val stretches = remember(days) { stretches(days.map { it.day.condition }) }
    GlassCard(shape = shape) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val density = LocalDensity.current
            val measurer = rememberTextMeasurer()
            val type = MaterialTheme.typography
            val column = maxWidth / columns.size.coerceIn(1, daysInWeek)
            val widest = with(density) {
                columns.maxOf { measurer.measure(it.name, type.bodyMedium.copy(fontWeight = it.weight ?: type.bodyMedium.fontWeight), maxLines = 1).size.width }.toDp()
            }
            if (density.fontScale >= Layout.dayRowsFontScale || widest > column) DayRows(columns, stretches)
            else DayColumns(columns, stretches, column)
        }
    }
}

/** The week card before there are values: its outline, as tall as with them. */
@Composable
internal fun WeekOutline() {
    val type = MaterialTheme.typography
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(Layout.tight)) {
            Text("", style = type.titleMedium)
            Spacer(Modifier.height(Layout.dayPillArea))
            Text("", style = type.bodyMedium)
            Spacer(Modifier.height(Layout.symbol))
            Text("", style = type.bodyMedium)
        }
    }
}

internal fun String.capitalized(locale: Locale) = replaceFirstChar { it.titlecase(locale) }

internal fun dayName(date: LocalDate, locale: Locale): String = date.dayOfWeek.getDisplayName(DayStyle.FULL, locale)

@Composable
private fun DayColumns(days: List<DayColumn>, stretches: List<Stretch>, column: Dp) {
    val type = MaterialTheme.typography
    val scroll = rememberScrollState()
    val more = days.size > daysInWeek
    // A flick goes all the way to that side. A slow drag stops on the nearest day.
    val columnPx = with(LocalDensity.current) { column.toPx() }
    val snap = remember(scroll, columnPx) {
        object : SnapLayoutInfoProvider {
            override fun calculateSnapOffset(velocity: Float) = when {
                velocity > 0 -> scroll.maxValue.toFloat()
                velocity < 0 -> 0f
                else -> ((scroll.value / columnPx).roundToInt() * columnPx).coerceAtMost(scroll.maxValue.toFloat())
            } - scroll.value
        }
    }
    // A swipe that starts on the days never changes the page.
    val keep = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) = available.copy(y = 0f)
            override suspend fun onPostFling(consumed: Velocity, available: Velocity) = available.copy(y = 0f)
        }
    }
    Box(
        if (more) Modifier.nestedScroll(keep).horizontalScroll(scroll, flingBehavior = rememberSnapFlingBehavior(snap))
        else Modifier,
    ) {
        Column(Modifier.clearAndSetSemantics {}) {
            Row {
                days.forEach { day ->
                    Column(Modifier.width(column), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Layout.tight)) {
                        Text(day.high.orEmpty(), fontWeight = day.weight, maxLines = 1, softWrap = false, style = type.titleMedium)
                        Spacer(Modifier.size(Layout.dayPill, Layout.dayPillArea).pill(day, upright = true))
                        Text(day.low.orEmpty(), color = secondaryContentColor, maxLines = 1, softWrap = false, style = type.bodyMedium)
                    }
                }
            }
            Spacer(Modifier.height(Layout.tight))
            Weather(stretches, column, days.size, seen = column * minOf(days.size, daysInWeek), scroll)
            Spacer(Modifier.height(Layout.tight))
            Row {
                days.forEach { Box(Modifier.width(column), Alignment.Center) {
                    Text(it.name, fontWeight = it.weight, maxLines = 1, softWrap = false, style = type.bodyMedium)
                } }
            }
        }
        // What TalkBack reads: a day at a time, as wide and as tall as its column.
        Row(Modifier.matchParentSize()) {
            days.forEach { day ->
                Box(Modifier.width(column).fillMaxHeight().semantics { contentDescription = day.description })
            }
        }
    }
}

/**
 * The weather of days or hours in columns: one icon for each stretch, centered on the part you can see,
 * with a line to both sides.
 */
@Composable
internal fun Weather(stretches: List<Stretch>, column: Dp, count: Int, seen: Dp, scroll: ScrollState) {
    val line = LocalContentColor.current.copy(alpha = Layout.timelineAlpha)
    fun center(stretch: Stretch, column: Float, seen: Float): Float {
        val start = stretch.first * column
        val end = (stretch.last + 1) * column
        val middle = (maxOf(start, scroll.value.toFloat()) + minOf(end, scroll.value + seen)) / 2
        return middle.coerceIn(start + column / 2, end - column / 2)
    }
    CustomLayout(
        content = {
            stretches.forEach {
                Icon(painterResource(it.condition.icon), contentDescription = null, Modifier.size(Layout.symbol))
            }
        },
        modifier = Modifier.drawBehind {
            val width = column.toPx()
            // As far out as an icon under the first and last day would reach.
            val reach = (Layout.symbol / 2).toPx()
            val gap = reach + Layout.space.toPx()
            fun piece(from: Float, to: Float) {
                if (to <= from) return
                fun x(at: Float) = if (layoutDirection == LayoutDirection.Ltr) at else size.width - at
                drawLine(line, Offset(x(from), size.height / 2), Offset(x(to), size.height / 2),
                    Layout.timeline.toPx(), StrokeCap.Round)
            }
            stretches.filter { it.last > it.first }.forEach {
                val middle = center(it, width, seen.toPx())
                piece((it.first + .5f) * width - reach, middle - gap)
                piece(middle + gap, (it.last + .5f) * width + reach)
            }
        },
    ) { icons, _ ->
        val width = column.toPx()
        val size = Layout.symbol.roundToPx()
        val placed = icons.map { it.measure(Constraints.fixed(size, size)) }
        layout((width * count).roundToInt(), size) {
            placed.forEachIndexed { index, icon ->
                icon.placeRelative((center(stretches[index], width, seen.toPx()) - size / 2f).roundToInt(), 0)
            }
        }
    }
}

/** A row for each day, for large text. The pill lies flat under it. */
@Composable
private fun DayRows(days: List<DayColumn>, stretches: List<Stretch>) {
    val type = MaterialTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(Layout.group)) {
        days.forEachIndexed { index, day ->
            Column(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = day.description },
                verticalArrangement = Arrangement.spacedBy(Layout.tight)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Layout.space), verticalAlignment = Alignment.CenterVertically) {
                    Text(day.name, Modifier.weight(1f), fontWeight = day.weight, style = type.bodyMedium)
                    // Once for each stretch, on its first day.
                    stretches.find { it.first == index }?.let {
                        Icon(painterResource(it.condition.icon), contentDescription = null, Modifier.size(Layout.symbol))
                    }
                    day.low?.let { Text(it, color = secondaryContentColor, style = type.bodyMedium) }
                    day.high?.let { Text(it, fontWeight = day.weight, style = type.titleMedium) }
                }
                Spacer(Modifier.fillMaxWidth().height(Layout.dayPill).pill(day, upright = false))
            }
        }
    }
}

/** The day's pill, colored by the week's own scale. Warm is at the top, or at the end when it lies flat. */
private fun Modifier.pill(day: DayColumn, upright: Boolean) = if (day.pill == null) this else drawBehind {
    val length = if (upright) size.height else size.width
    val (low, high) = day.pill(Layout.dayPillMin.toPx() / length)
    val warmFirst = upright || layoutDirection == LayoutDirection.Rtl
    val colors = if (warmFirst) listOf(dayWarm, dayCold) else listOf(dayCold, dayWarm)
    val from = (if (warmFirst) 1 - high else low) * length
    val long = (high - low) * length
    val round = CornerRadius(minOf(Layout.dayPill.toPx(), long) / 2)
    if (upright) drawRoundRect(Brush.verticalGradient(colors), Offset(0f, from), Size(size.width, long), round)
    else drawRoundRect(Brush.horizontalGradient(colors), Offset(from, 0f), Size(long, size.height), round)
}
