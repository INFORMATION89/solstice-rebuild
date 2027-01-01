package io.github.information89.solstice.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout as Arrange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import io.github.information89.solstice.R
import io.github.information89.solstice.places.countryName
import io.github.information89.solstice.weather.*
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/**
 * A card's sky, drawn once as a picture. It's drawn again only when the weather, the hour or the size changes.
 */
internal class CardSky {
    val image = SkyImage()
    /** The size of the card when it isn't a row. Its sky is drawn for this size. */
    var full by mutableStateOf(IntSize.Zero)
    private var drawnFor: List<Any?>? = null
    private var sky: Sky? = null

    fun of(forecast: Forecast): Sky? {
        val hour = forecast.valid?.atZone(forecast.place.zone)?.truncatedTo(ChronoUnit.HOURS)
        val key = listOf(forecast.place, forecast.condition, forecast.sun, hour)
        if (key != drawnFor) {
            drawnFor = key
            sky = resolveSky(forecast)
        }
        return sky
    }
}

/** The country, as on the design's picture. The region tells apart two places of one name in one country. */
@Composable
internal fun whereIs(place: Place, sameName: List<Place>): String {
    val country = place.countryCode?.let { countryName(it, LocalConfiguration.current.locales[0]) } ?: place.country
    val twin = sameName.any { it.countryCode == place.countryCode && it.country == place.country }
    return if (country.isBlank() || twin && place.region.isNotBlank()) place.region else country
}

/**
 * One saved place. [under] is the line under its name. With no [weather], or while it loads, the card has only
 * those two. [now] and [phone] are the time and the phone's zone, which the place's own time is compared with.
 * While [editing], the card shrinks to [row]. [actions] are what TalkBack can do with it besides opening it.
 */
@Composable
internal fun PlaceCard(
    place: Place,
    under: String,
    weather: PlaceWeather?,
    now: Instant,
    cardSky: CardSky,
    modifier: Modifier = Modifier,
    phone: ZoneId = ZoneId.systemDefault(),
    enabled: Boolean = true,
    editing: Boolean = false,
    actions: List<CustomAccessibilityAction> = emptyList(),
    row: @Composable () -> Unit = {},
    onClick: () -> Unit = {},
) {
    val format = formatting()
    val forecast = weather?.forecast
    val failed = weather != null && forecast == null && !weather.loading
    val readings = forecast?.readings()
    val temperature = readings?.nowC?.let { stringResource(R.string.temperature, format.degrees(it)) }
    val high = readings?.highC
    val low = readings?.lowC
    val range = if (high != null && low != null) format.degrees(high) to format.degrees(low) else null
    val old = forecast?.freshness == Freshness.Stale
    val condition = forecast?.condition.takeUnless { old }
    val age = if (!old) null else {
        val hours = weather.fetchedAt?.let { from -> weather.readAt?.let { ageOf(from, it) } }?.toHours()
        if (hours != null && hours > 0) stringResource(R.string.updated_hours, format.whole(hours.toInt()))
        else stringResource(R.string.stale)
    }

    // The time, only with weather and only where it differs from the phone's.
    val offset = visitOffsetMinutes(now, place.zone, phone)
    val signed = format.signedOffset(offset).takeIf { forecast != null }
    var shownTime: String? = null
    var spokenTime = emptyList<String>()
    if (signed != null) {
        val time = format.time(now, place.zone)
        val days = ChronoUnit.DAYS.between(now.atZone(phone).toLocalDate(), now.atZone(place.zone).toLocalDate())
        shownTime = stringResource(
            if (days > 0) R.string.visit_time_tomorrow else if (days < 0) R.string.visit_time_yesterday
            else R.string.visit_time,
            time, signed,
        )
        val day = if (days > 0) stringResource(R.string.spoken_tomorrow, time)
            else if (days < 0) stringResource(R.string.spoken_yesterday, time) else time
        spokenTime = listOf(day, spokenApart(offset, format))
    }

    val noForecast = if (failed) stringResource(R.string.unavailable) else null
    val spoken = (listOf(place.name, under) + spokenTime + listOfNotNull(
        temperature,
        range?.let { stringResource(R.string.range, it.first, it.second) },
        age ?: condition?.let { stringResource(it.label) },
        noForecast,
    )).filter { it.isNotBlank() }.joinToString()

    val sky = forecast?.let(cardSky::of)
    val shape = MaterialTheme.shapes.extraLarge
    val ink = sky?.foreground ?: MaterialTheme.colorScheme.onSurface
    Box(
        modifier.fillMaxWidth().clip(shape)
            .then(if (sky != null) Modifier.cardSky(sky, cardSky.image) { cardSky.full }
                else Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow))
            .border(Layout.cardOutline, MaterialTheme.colorScheme.outlineVariant, shape)
            .then(
                // A row's text and its buttons speak for themselves.
                if (editing) Modifier.semantics(mergeDescendants = true) { customActions = actions }
                // One item for TalkBack. The name stays as its text, so the card can be found by it.
                else Modifier.clickable(enabled = enabled, onClick = onClick).semantics {
                    contentDescription = spoken
                    text = AnnotatedString(place.name)
                    customActions = actions
                },
            ),
    ) {
        CompositionLocalProvider(LocalContentColor provides ink) {
            val size = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
            val appear = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
            val leave = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
            AnimatedContent(
                editing,
                transitionSpec = {
                    (fadeIn(appear) togetherWith fadeOut(leave)) using SizeTransform { _, _ -> size }
                },
                label = "card",
            ) { asRow ->
                if (asRow) row() else {
                val large = LocalDensity.current.fontScale > Layout.placeCardsFontScale
                Column(Modifier.fillMaxWidth().onSizeChanged { cardSky.full = it }.clearAndSetSemantics {}
                    .padding(Layout.cardInset)) {
                    val names = @Composable { modifier: Modifier ->
                        Column(modifier) {
                            PlaceName(place.name)
                            Text(under, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    val reading = @Composable { temperature?.let { Text(it, style = cardTemperature) } }
                    val extremes = @Composable {
                        range?.let {
                            Column {
                                Extreme(R.drawable.ic_arrow_up, it.first)
                                Extreme(R.drawable.ic_arrow_down, it.second)
                            }
                        }
                    }
                    val time: (@Composable () -> Unit)? = shownTime?.let { shown ->
                        {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SmallClock(now.atZone(place.zone).toLocalTime(), Layout.placeClock)
                                Spacer(Modifier.width(Layout.space))
                                Text(shown, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    val sight: (@Composable () -> Unit)? = when {
                        age != null -> {
                            { Text(age, style = MaterialTheme.typography.bodyMedium) }
                        }
                        condition != null -> {
                            {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(painterResource(condition.icon), contentDescription = null,
                                        Modifier.size(Layout.placeCondition))
                                    Spacer(Modifier.width(Layout.space))
                                    Text(stringResource(condition.label), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        else -> null
                    }

                    if (large) {
                        names(Modifier.fillMaxWidth())
                        if (temperature != null || range != null) {
                            Spacer(Modifier.height(Layout.space))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(Layout.group),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                reading()
                                extremes()
                            }
                        }
                        for (line in listOfNotNull(time, sight)) {
                            Spacer(Modifier.height(Layout.space))
                            line()
                        }
                    } else {
                        Row {
                            names(Modifier.weight(1f))
                            if (range != null) {
                                Spacer(Modifier.width(Layout.space))
                                extremes()
                            }
                            if (temperature != null) {
                                Spacer(Modifier.width(Layout.group))
                                reading()
                            }
                        }
                        if (time != null || sight != null) {
                            Spacer(Modifier.height(Layout.space))
                            Ends(time, sight)
                        }
                    }
                    noForecast?.let {
                        Spacer(Modifier.height(Layout.space))
                        Text(it, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                }
            }
        }
    }
}

/** How far the place's clock is from the phone's, in words. */
@Composable
private fun spokenApart(minutes: Int, format: Formatting): String {
    val hours = abs(minutes) / 60
    val rest = abs(minutes) % 60
    val apart = listOfNotNull(
        if (hours > 0) pluralStringResource(R.plurals.spoken_hours, hours, format.whole(hours)) else null,
        if (rest > 0) pluralStringResource(R.plurals.spoken_minutes, rest, format.whole(rest)) else null,
    ).joinToString(" ")
    return stringResource(if (minutes < 0) R.string.spoken_behind else R.string.spoken_ahead, apart)
}

/** A long name shrinks once, then ends in "…". */
@Composable
private fun PlaceName(name: String) {
    val measurer = rememberTextMeasurer()
    val full = cardName
    val smaller = MaterialTheme.typography.titleMedium
    BoxWithConstraints {
        val width = constraints.maxWidth
        val fits = remember(measurer, name, width) {
            measurer.measure(name, full, softWrap = false, maxLines = 1).size.width <= width
        }
        Text(name, style = if (fits) full else smaller, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Extreme(arrow: Int, degrees: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(arrow), contentDescription = null, Modifier.size(Layout.arrow))
        Text(stringResource(R.string.temperature, degrees), style = MaterialTheme.typography.bodyMedium)
    }
}

/** [start] and [end] at the two ends of one line, or [end] under [start] when they don't fit. */
@Composable
private fun Ends(start: (@Composable () -> Unit)?, end: (@Composable () -> Unit)?) {
    Arrange(listOf<@Composable () -> Unit>({ start?.invoke() }, { end?.invoke() }), Modifier.fillMaxWidth()) { (first, second), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val a = first.firstOrNull()?.measure(loose)
        val b = second.firstOrNull()?.measure(loose)
        val stacked = a != null && b != null && a.width + Layout.space.roundToPx() + b.width > constraints.maxWidth
        val under = if (stacked) a.height + Layout.tight.roundToPx() else 0
        layout(constraints.maxWidth, maxOf(a?.height ?: 0, under + (b?.height ?: 0))) {
            a?.placeRelative(0, 0)
            b?.placeRelative(if (stacked) 0 else constraints.maxWidth - b.width, under)
        }
    }
}
