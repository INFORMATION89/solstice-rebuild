package io.github.information89.solstice

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.information89.solstice.ui.*
import io.github.information89.solstice.weather.*
import java.time.Duration
import java.time.Instant

// 2:20 PM in Tijuana, whose clock stands for the phone's.
private val now = Instant.parse("2026-09-15T21:20:00Z")

@Preview(heightDp = 1400)
@Preview(heightDp = 1400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(heightDp = 2400, fontScale = 2f)
@Preview(heightDp = 1600, widthDp = 320)
@Preview(heightDp = 1400, locale = "ar")
@Composable
private fun PlaceCardPreview() {
    val phone = Samples.home.zone
    val long = PlaceCatalog.missing
    // The same time and Home, a next day with a half-hour difference, a next day, two places with one name,
    // a long name, old weather, no data and loading.
    val cards = listOf(
        Triple(Samples.home, "Home", sample(Samples.home)),
        Triple(PlaceCatalog.kathmandu, "Nepal", sample(PlaceCatalog.kathmandu)),
        Triple(PlaceCatalog.tokyo, "Japan", sample(PlaceCatalog.tokyo)),
        Triple(PlaceCatalog.paris, "France", sample(PlaceCatalog.paris)),
        Triple(PlaceCatalog.texas, "United States", sample(PlaceCatalog.texas)),
        Triple(long, "México", PlaceWeather(Samples.forecast(Samples.home)!!.copy(place = long))),
        Triple(PlaceCatalog.mexico, "México", old(PlaceCatalog.mexico)),
        Triple(PlaceCatalog.seoul, "South Korea", PlaceWeather()),
        Triple(PlaceCatalog.sao, "Brasil", PlaceWeather(loading = true)),
    )
    Cards {
        cards.forEach { (place, under, weather) -> Card(place, under, weather, phone) }
        // The day before, as seen from Tokyo.
        Card(Samples.home, "México", sample(Samples.home), PlaceCatalog.tokyo.zone)
    }
}

private fun sample(place: Place) = PlaceWeather(Samples.forecast(place))

private fun old(place: Place) = PlaceWeather(
    Samples.forecast(place)!!.copy(freshness = Freshness.Stale),
    fetchedAt = now - Duration.ofHours(3), readAt = now,
)

@Composable
private fun Cards(content: @Composable ColumnScope.() -> Unit) {
    SolsticeTheme {
        CompositionLocalProvider(LocalContentColor provides pageInk) {
            Column(
                Modifier.fillMaxSize().background(pageColor).padding(Layout.gutter),
                verticalArrangement = Arrangement.spacedBy(Layout.cardGap),
                content = content,
            )
        }
    }
}

@Composable
private fun Card(place: Place, under: String, weather: PlaceWeather, phone: java.time.ZoneId) =
    PlaceCard(place, under, weather, now, CardSky(), phone = phone)

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(heightDp = 900, fontScale = 2f)
@Preview(locale = "ar")
@Composable
private fun PlaceEditingPreview() {
    val rows = listOf(Samples.home to "Home", PlaceCatalog.tokyo to "Japan", PlaceCatalog.paris to "France")
    Cards {
        rows.forEachIndexed { index, (place, under) ->
            PlaceCard(place, under, sample(place), now, CardSky(), editing = true, row = {
                EditRow(place.name, under, home = index == 0, canUp = index > 1, canDown = index < rows.lastIndex,
                    onRemove = {}, onUp = {}, onDown = {})
            })
        }
    }
}
