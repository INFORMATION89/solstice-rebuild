package io.github.information89.solstice

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.Build
import android.os.LocaleList
import android.text.format.DateFormat
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.text.util.LocalePreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import io.github.information89.solstice.places.Overlay
import io.github.information89.solstice.places.PlaceStore
import io.github.information89.solstice.places.PlacesViewModel
import io.github.information89.solstice.ui.ForecastScreen
import io.github.information89.solstice.ui.SkyName
import io.github.information89.solstice.ui.chooseSky
import io.github.information89.solstice.ui.hourlyTrend
import io.github.information89.solstice.ui.title
import io.github.information89.solstice.ui.Formatting
import io.github.information89.solstice.ui.SolsticeTheme
import io.github.information89.solstice.ui.Page
import io.github.information89.solstice.ui.PreviewToolbar
import io.github.information89.solstice.ui.Toolbar
import io.github.information89.solstice.ui.ToolbarTab
import io.github.information89.solstice.ui.rememberToolbarColors
import io.github.information89.solstice.ui.resolveSky
import io.github.information89.solstice.weather.Advice
import io.github.information89.solstice.weather.Condition
import io.github.information89.solstice.weather.Forecast
import io.github.information89.solstice.weather.Place
import io.github.information89.solstice.weather.Samples
import io.github.information89.solstice.weather.SunPath
import io.github.information89.solstice.weather.advice
import io.github.information89.solstice.weather.readings
import io.github.information89.solstice.weather.sunPosition
import io.github.information89.solstice.weather.visitOffsetMinutes
import dev.chrisbanes.haze.rememberHazeState
import java.io.File
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.flow.flowOf
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ForecastLayoutTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    private val english = Locale.US
    private val spanish = Locale.forLanguageTag("es-MX")
    private val selectedPlace = mutableStateOf(Samples.home)
    private val visiting = mutableStateOf(false)
    private lateinit var captureContext: Context
    private lateinit var captureZone: ZoneId
    private var captureRtl = false
    private val model by lazy {
        val data = object : DataStore<Preferences> {
            override val data = flowOf(emptyPreferences())
            override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
                error("Forecast layout tests do not save places")
        }
        PlacesViewModel(Samples, PlaceStore(data, Samples), SavedStateHandle())
    }

    @Test fun compactAtDefaultScaleShowsAllSixHours() {
        show(width = 320, height = 640)
        val row = hourlyRow()
        row.performScrollTo()
        val hours = Samples.forecast(Samples.home)!!.upcoming()
        hours.forEach { hour ->
            ui.onNodeWithText(format(english).time(hour.time, Samples.home.zone, compact = true),
                useUnmergedTree = true).assertIsDisplayed()
        }
        val range = row.fetchSemanticsNode().config[SemanticsProperties.HorizontalScrollAxisRange]
        assertEquals(0f, range.maxValue(), 0f)
        assertHomeActions("Forecast", "Places", rtl = false)
    }

    @Test fun compactSpanishAtDoubleScaleKeepsReadingAndSummaryReachable() {
        show(width = 320, height = 640, fontScale = 2f, locale = spanish)
        hero(Samples.home, spanish).performScrollTo().assertIsDisplayed()
        ui.onNodeWithText(captureContext.getString(R.string.advice_jacket),
            useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        reachLastHour(spanish)
        assertHomeActions("Pronóstico", "Lugares", rtl = false)
    }

    @Test fun shortRtlLandscapeKeepsActionsAndLastHourReachable() {
        show(width = 640, height = 320, fontScale = 2f, locale = spanish, rtl = true)
        assertHomeActions("Pronóstico", "Lugares", rtl = true)
        hero(Samples.home, spanish).performScrollTo().assertIsDisplayed()
        reachLastHour(spanish)
    }

    @Test fun wideToolbarFitsBothActionsAtDoubleScale() {
        show(width = 720, height = 480, fontScale = 2f, locale = spanish, page = Page.Places)
        assertHomeActions("Pronóstico", "Lugares", rtl = false)
        action("Buscar").performClick()
        ui.runOnIdle { assertEquals(Overlay.Search, model.state.value.overlay) }
    }

    @Test fun equalOffsetsOmitClockForSavedAndUnsavedPlaces() {
        val home = Samples.home
        val snapshot = Samples.forecast(home)!!
        show(deviceZone = ZoneId.of("America/Phoenix"))
        val bareClock = format(english).time(snapshot.valid!!, home.zone)
        val place = ui.onNodeWithText(home.name)
        val original = place.getUnclippedBoundsInRoot()
        ui.onNodeWithText("Baja California").assertIsDisplayed()
        ui.onNodeWithText(bareClock, substring = true).assertDoesNotExist()
        ui.onNodeWithText("Visiting").assertDoesNotExist()

        ui.runOnIdle { visiting.value = true }
        ui.onNodeWithText("Visiting").assertIsDisplayed()
        ui.onNodeWithText(bareClock, substring = true).assertDoesNotExist()
        assertEquals(original, place.getUnclippedBoundsInRoot())

        ui.runOnIdle { visiting.value = false }
        assertEquals(original, place.getUnclippedBoundsInRoot())
        val first = snapshot.upcoming().first()
        hourlyRow().performScrollTo()
        ui.onNodeWithText(format(english).time(first.time, home.zone, compact = true), useUnmergedTree = true)
            .performScrollTo().assertIsDisplayed()
    }

    @Test fun clockUsesForecastInstantOnBothSidesOfDaylightSaving() {
        val home = Samples.home
        val winter = Instant.parse("2026-01-15T20:23:00Z")
        val summer = Instant.parse("2026-07-15T20:23:00Z")
        val instant = mutableStateOf(winter)
        show(deviceZone = ZoneId.of("America/Phoenix"), snapshot = { it.copy(valid = instant.value) })
        val winterClock = format(english).time(winter, home.zone)
        ui.onNodeWithText("$winterClock, −1 h").assertIsDisplayed()
        ui.onNodeWithText("Visiting").assertDoesNotExist()
        ui.runOnIdle { instant.value = summer }
        ui.onNodeWithText(format(english).time(summer, home.zone), substring = true).assertDoesNotExist()
    }

    @Test fun fractionalClockAndVisitingAreIndependentAndMissingTimeSuppressesClock() {
        val kathmandu = Samples.places.single { it.name == "Kathmandu" }
        val snapshot = Samples.forecast(kathmandu)!!
        val missing = mutableStateOf(false)
        selectedPlace.value = kathmandu
        show(deviceZone = ZoneId.of("UTC"),
            snapshot = { if (missing.value) it.copy(valid = null) else it })
        val clock = format(english).time(snapshot.valid!!, kathmandu.zone)
        ui.onNodeWithText("$clock, +5:45 h").assertIsDisplayed()
        ui.onNodeWithText("Visiting").assertDoesNotExist()
        ui.runOnIdle { visiting.value = true }
        ui.onNodeWithText("Visiting").assertIsDisplayed()
        ui.onNodeWithText("$clock, +5:45 h").assertIsDisplayed()
        ui.runOnIdle { missing.value = true }
        ui.onNodeWithText("Visiting").assertIsDisplayed()
        ui.onNodeWithText(clock, substring = true).assertDoesNotExist()
        ui.onNodeWithText(ui.activity.getString(R.string.unavailable)).assertIsDisplayed()

        ui.runOnIdle {
            visiting.value = false
            selectedPlace.value = Samples.places.single { it.name == "Seoul" }
        }
        ui.onAllNodesWithText("Seoul", useUnmergedTree = true).assertCountEquals(1)
        ui.onNodeWithText("Visiting").assertDoesNotExist()
    }

    @Test fun usefulSummaryPrecedesHourlyHeadingInLayoutAndSemantics() {
        show()
        val summary = ui.activity.getString(R.string.advice_jacket)
        val heading = homeTitle()
        val summaryNode = ui.onNodeWithText(summary).performScrollTo().assertIsDisplayed()
        val headingNode = ui.onNodeWithText(heading).performScrollTo().assertIsDisplayed()
        assertTrue(summaryNode.getUnclippedBoundsInRoot().bottom < headingNode.getUnclippedBoundsInRoot().top)
        val ordered = ui.onAllNodes(hasText(summary) or hasText(heading)).fetchSemanticsNodes()
        assertEquals(listOf(summary, heading), ordered.map { it.config[SemanticsProperties.Text].single().text })
    }

    @Test fun adviceAndHoursCanBeOmitted() {
        val cool = mutableStateOf(true)
        val withHours = mutableStateOf(true)
        show(snapshot = { forecast ->
            forecast.copy(hours = when {
                !withHours.value -> emptyList()
                cool.value -> forecast.hours
                // Mild enough for no jacket, with the same title.
                else -> forecast.hours.map { it.copy(time = it.time.minusSeconds(3 * 3600)) }
            }, valid = if (cool.value) forecast.valid else forecast.valid!!.minusSeconds(3 * 3600))
        })
        val advice = ui.onNodeWithText(ui.activity.getString(R.string.advice_jacket))
        val heading = ui.onNodeWithText(homeTitle())
        advice.assertExists()
        heading.assertExists()

        ui.runOnIdle { cool.value = false }
        advice.assertDoesNotExist()
        heading.assertExists()

        ui.runOnIdle { withHours.value = false }
        advice.assertDoesNotExist()
        heading.assertDoesNotExist()
        hourlyRow().assertDoesNotExist()
    }

    @Test fun captureCompactAndRtlForecastAtDoubleScale() {
        show(width = 320, height = 640, fontScale = 2f, locale = spanish, rtl = true,
            deviceZone = Samples.home.zone)
        assertHomeActions("Pronóstico", "Lugares", rtl = true)
        capture("forecast-compact-rtl.png")
        ui.onNodeWithText(captureContext.getString(R.string.advice_jacket))
            .performScrollTo().assertIsDisplayed()
        capture("forecast-compact-rtl-summary.png", scrolled = true)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test fun captureMatchedForecastPhases() {
        ui.runOnUiThread { ui.activity.enableEdgeToEdge() }
        show()
        for ((placeName, filename) in listOf(
            "Tijuana" to "forecast-day.png",
            "Seoul" to "forecast-sunset.png",
            "Tokyo" to "forecast-night.png",
        )) {
            val place = Samples.places.single { it.name == placeName }
            ui.runOnIdle { selectedPlace.value = place }
            ui.onNodeWithText(placeName).assertIsDisplayed()
            hero(place, english).assertIsDisplayed()
            capture(filename)
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test fun capturePreviewExamples() {
        ui.runOnUiThread { ui.activity.enableEdgeToEdge() }
        show(deviceZone = Samples.home.zone)
        for ((place, filename) in listOf(
            Samples.home to "preview-same-time.png",
            Samples.places.single { it.name == "Tokyo" } to "preview-distant.png",
        )) {
            ui.runOnIdle {
                selectedPlace.value = place
                visiting.value = true
            }
            ui.onNodeWithText(place.name).assertIsDisplayed()
            capture(filename)
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test fun captureEverySky() {
        val name = mutableStateOf(SkyName.ClearDay)
        ui.runOnUiThread { ui.activity.enableEdgeToEdge() }
        show(deviceZone = Samples.home.zone, snapshot = { skyVariant(it, name.value) })
        for (sky in SkyName.entries) {
            ui.runOnIdle { name.value = sky }
            ui.onNodeWithText(Samples.home.name).assertIsDisplayed()
            val shown = skyVariant(Samples.forecast(Samples.home)!!, sky)
            val sun = sunPosition(shown.valid!!, shown.place.latitude!!, shown.place.longitude!!)
            assertEquals(sky, chooseSky(sun.elevation, sun.rising, shown.condition)!!.from)
            val image = ui.onNodeWithTag("forecast").captureToImage().asAndroidBitmap()
            val directory = auditDirectory() ?: continue
            File(directory, "sky-${sky.name}.png").outputStream().use {
                assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
    }

    // Tijuana on 2026-09-15, at a time and weather that give the wanted sky.
    private fun skyVariant(forecast: Forecast, sky: SkyName): Forecast {
        val time = when (sky) {
            SkyName.Sunrise -> "06:20"
            SkyName.Sunset -> "19:00"
            SkyName.Twilight -> "19:15"
            else -> if (sky.night) "23:00" else "14:20"
        }
        fun at(day: Int, clock: String) = OffsetDateTime.parse("2026-09-${day}T$clock:00-07:00").toInstant()
        val valid = at(15, time)
        val path = when {
            sky == SkyName.Sunrise -> SunPath(at(14, "18:55"), at(15, "06:32"), day = false)
            sky == SkyName.Sunset || sky.night -> SunPath(at(15, "18:54"), at(16, "06:33"), day = false)
            else -> SunPath(at(15, "06:32"), at(15, "18:54"), day = true)
        }
        val condition = when (sky) {
            SkyName.ClearDay, SkyName.Sunrise, SkyName.Sunset, SkyName.Twilight -> Condition.Sunny
            SkyName.ClearNight -> Condition.ClearNight
            SkyName.PartlyCloudyDay, SkyName.PartlyCloudyNight -> Condition.PartlyCloudy
            SkyName.CloudyDay, SkyName.CloudyNight -> Condition.Cloudy
            SkyName.RainDay, SkyName.RainNight -> Condition.Rain
            SkyName.StormDay, SkyName.StormNight -> Condition.Storm
            SkyName.SnowDay, SkyName.SnowNight -> Condition.Snow
            SkyName.FogDay, SkyName.FogNight -> Condition.Fog
        }
        return forecast.copy(valid = valid, sun = path, condition = condition,
            hours = forecast.hours.mapIndexed { index, hour ->
                hour.copy(time = valid.plusSeconds(3600L * (index + 1)))
            })
    }

    private fun auditDirectory(): File? {
        val run = InstrumentationRegistry.getArguments().getString("forecastAuditRun") ?: return null
        require(run.matches(Regex("[a-zA-Z0-9-]{8,80}")))
        val directory = File(ui.activity.cacheDir, "forecast-audit-$run")
        check(directory.isDirectory || directory.mkdir())
        return directory
    }

    private fun show(
        width: Int? = null,
        height: Int? = null,
        fontScale: Float = 1f,
        locale: Locale = english,
        rtl: Boolean = false,
        page: Page = Page.Forecast,
        deviceZone: ZoneId = ZoneId.systemDefault(),
        snapshot: (Forecast) -> Forecast = { it },
    ) {
        val configuration = Configuration(ui.activity.resources.configuration).apply {
            setLocales(LocaleList(locale))
            width?.let { screenWidthDp = it }
            height?.let { screenHeightDp = it }
            if (width != null && height != null) {
                orientation = if (width > height) Configuration.ORIENTATION_LANDSCAPE
                    else Configuration.ORIENTATION_PORTRAIT
            }
            this.fontScale = fontScale
        }
        val localized = ui.activity.createConfigurationContext(configuration)
        captureContext = localized
        captureZone = deviceZone
        captureRtl = rtl
        ui.setContent {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val physicalDensity = LocalDensity.current.density
                val density = if (width != null && height != null) {
                    minOf(constraints.maxWidth.toFloat() / width, constraints.maxHeight.toFloat() / height)
                } else physicalDensity
                CompositionLocalProvider(
                    LocalConfiguration provides configuration,
                    LocalContext provides localized,
                    LocalDensity provides Density(density, fontScale),
                    LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                ) {
                    val size = if (width != null && height != null) Modifier.size(width.dp, height.dp)
                        else Modifier.fillMaxSize()
                    Box(size.testTag("forecast")) {
                        SolsticeTheme {
                            val place = selectedPlace.value
                            val forecast = Samples.forecast(place)?.let(snapshot)
                            val sky = remember(forecast) { forecast?.let(::resolveSky) }
                            val haze = rememberHazeState()
                            ForecastScreen(place, forecast, visiting = visiting.value,
                                deviceZone = deviceZone, sky = sky, underToolbar = haze) {
                                val colors = rememberToolbarColors(sky)
                                val bottom = Modifier.align(Alignment.BottomCenter)
                                if (visiting.value) PreviewToolbar(saved = false, busy = false, failed = false, haze, colors,
                                    onCancel = {}, onOpen = {}, bottom)
                                else Toolbar(
                                    listOf(
                                        ToolbarTab(stringResource(R.string.outlook), R.drawable.ic_calendar, R.drawable.ic_calendar_filled),
                                        ToolbarTab(stringResource(R.string.forecast), R.drawable.ic_sunny, R.drawable.ic_sunny_filled),
                                        ToolbarTab(stringResource(R.string.places), R.drawable.ic_map, R.drawable.ic_map_filled),
                                    ),
                                    page, position = { page.ordinal.toFloat() }, nameShown = { 1f }, haze, colors,
                                    onPage = {}, onSearch = model::search, bottom,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalTestApi::class)
    private fun capture(filename: String, scrolled: Boolean = false) {
        val root = ui.onNodeWithTag("forecast")
        val bitmap = root.captureToImage().asAndroidBitmap()
        val directory = auditDirectory()
        if (directory == null) {
            File(ui.activity.cacheDir, filename).outputStream().use {
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            return
        }
        val run = requireNotNull(InstrumentationRegistry.getArguments().getString("forecastAuditRun"))
        val (place, isVisiting) = ui.runOnIdle { selectedPlace.value to visiting.value }
        val forecast = requireNotNull(Samples.forecast(place))
        val valid = requireNotNull(forecast.valid)
        val config = captureContext.resources.configuration
        val locale = config.locales[0]
        val format = format(locale)
        val offset = visitOffsetMinutes(valid, place.zone, captureZone)
        fun label(id: Int, vararg args: Any) = captureContext.getString(id, *args)
        val hours = forecast.upcoming()
        val current = format.degrees(requireNotNull(forecast.currentC))
        val apparent = format.degrees(requireNotNull(forecast.apparentC))
        val readings = forecast.readings()
        val summaryId = when (forecast.advice()) {
            is Advice.Jacket -> R.string.advice_jacket
            is Advice.Umbrella -> R.string.advice_umbrella
            null -> null
        }
        val matchers = mutableMapOf(
            "visiting" to hasText(label(R.string.visiting)),
            "clock" to hasText(label(R.string.visit_time, format.time(valid, place.zone), format.signedOffset(offset).orEmpty())),
            "city" to hasText(place.name),
            "region" to hasText(place.region),
            "heroLabel" to hasText(label(R.string.feels_label)),
            "numeral" to hasText(label(R.string.temperature, apparent)),
            "hero" to hasContentDescription(label(R.string.feels, apparent, format.unit)),
            "actual" to hasText(label(R.string.current, current, format.unit)),
            "range" to hasContentDescription(label(R.string.range, format.degrees(requireNotNull(readings.highC)),
                format.degrees(requireNotNull(readings.lowC)))),
            "hourlyHeading" to hasText(requireNotNull(hourlyTrend(readings.nowC, readings.hours.map { it.celsius })).let {
                captureContext.resources.getQuantityString(
                    it.change.title, hours.size, format.degrees(it.celsius), hours.size)
            }),
            "hourlyStrip" to SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange),
            "firstHour" to hasText(format.time(hours.first().time, place.zone, compact = true)),
            "lastHour" to hasText(format.time(hours.last().time, place.zone, compact = true)),
        )
        if (summaryId != null) matchers["summary"] = hasText(label(summaryId))
        if (offset == 0) matchers.remove("clock")
        if (place.region.isBlank() || place.region.equals(place.name, ignoreCase = true)) matchers.remove("region")
        val elements = matchers.mapNotNull { (name, matcher) ->
            ui.onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes()
                .firstOrNull { !it.boundsInRoot.isEmpty }?.let { name to it }
        }.toMap().toMutableMap()
        val actionLabels = if (isVisiting) listOf(R.string.cancel, R.string.add) else listOf(R.string.forecast, R.string.places)
        val actions = actionLabels.map { label(it) }.associateBy { "action:$it" }
        actions.forEach { (name, text) -> elements[name] = action(text).fetchSemanticsNode() }

        val metadata = JSONObject().put("run", run)
            .put("place", place.name).put("condition", forecast.condition?.name)
            .put("visiting", isVisiting).put("validInstant", valid.toString())
            .put("placeZone", place.zone.id).put("deviceZone", captureZone.id).put("offsetMinutes", offset)
            .put("locale", locale.toLanguageTag()).put("direction", if (captureRtl) "RTL" else "LTR")
            .put("fontScale", config.fontScale.toDouble()).put("scrolled", scrolled)
            .put("deviceModel", Build.MODEL).put("androidApi", Build.VERSION.SDK_INT)
            .put("theme", if (config.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES)
                "dark" else "light")
        val skyCheck = filename in setOf("forecast-day.png", "forecast-sunset.png", "forecast-night.png")
        writeForecastSnapshot(directory, filename, bitmap.copy(Bitmap.Config.ARGB_8888, false),
            root.fetchSemanticsNode(), elements, actions.keys, metadata,
            if (skyCheck) resolveSky(forecast)?.foreground?.toArgb() else null)
    }

    private fun format(locale: Locale) = Formatting(locale, DateFormat.is24HourFormat(ui.activity),
        LocalePreferences.getTemperatureUnit(locale) == LocalePreferences.TemperatureUnit.FAHRENHEIT)

    private fun hero(place: Place, locale: Locale): SemanticsNodeInteraction {
        val context = ui.activity.createConfigurationContext(Configuration().apply { setLocale(locale) })
        val format = format(locale)
        val forecast = Samples.forecast(place)!!
        return ui.onNodeWithContentDescription(
            context.getString(R.string.feels, format.degrees(forecast.apparentC!!), format.unit)
        )
    }

    private fun action(label: String) =
        ui.onNode((hasText(label) or hasContentDescription(label)) and hasClickAction())

    private fun assertHomeActions(first: String, second: String, rtl: Boolean) {
        val nodes = listOf(first, second).map { label ->
            action(label).assertIsDisplayed().assertIsEnabled().fetchSemanticsNode()
        }
        val (leading, trailing) = nodes.map { node ->
            val target = node.touchBoundsInRoot
            val minimum = with(node.layoutInfo.density) { 48.dp.roundToPx() }
            assertTrue("Action width ${target.width}, expected at least $minimum px", target.width >= minimum)
            assertTrue("Action height ${target.height}, expected at least $minimum px", target.height >= minimum)
            target
        }
        assertEquals(leading.top, trailing.top, 1f)
        assertTrue(if (rtl) leading.left >= trailing.right else trailing.left >= leading.right)
    }

    private fun homeTitle() = ui.activity.resources.getQuantityString(
        R.plurals.hourly_drop, 6, format(english).degrees(16.0), 6)

    private fun hourlyRow() = ui.onNode(
        SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange), useUnmergedTree = true
    )

    private fun reachLastHour(locale: Locale) {
        val forecast = Samples.forecast(Samples.home)!!
        val last = format(locale).time(forecast.upcoming().last().time, Samples.home.zone, compact = true)
        hourlyRow().performScrollTo()
        ui.onNodeWithText(last, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
    }
}
