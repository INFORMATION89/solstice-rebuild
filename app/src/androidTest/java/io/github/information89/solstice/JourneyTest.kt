package io.github.information89.solstice

import android.text.format.DateFormat
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.core.text.util.LocalePreferences
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import io.github.information89.solstice.weather.PlaceCatalog
import io.github.information89.solstice.places.PlaceStore
import io.github.information89.solstice.places.placeData
import io.github.information89.solstice.places.recentData
import io.github.information89.solstice.ui.Formatting
import io.github.information89.solstice.weather.Samples
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class JourneyTest {
    @get:Rule val ui = createEmptyComposeRule()
    private val device = InstrumentationRegistry.getInstrumentation()
    private val context = device.targetContext
    private fun text(id: Int) = hasText(context.getString(id))
    private val field = hasSetTextAction()

    private fun find(matcher: SemanticsMatcher): SemanticsNodeInteraction {
        ui.waitUntil(10_000) { ui.onAllNodes(matcher).fetchSemanticsNodes().size == 1 }
        return ui.onNode(matcher)
    }

    private fun click(id: Int) = find(text(id) and hasClickAction()).performClick()
    private fun tab(id: Int) = find(hasContentDescription(context.getString(id)) and hasClickAction()).performClick()
    // Search sits beside the tabs on Places.
    private fun search() {
        tab(R.string.places)
        find(hasContentDescription(context.getString(R.string.search)) and hasClickAction() and isEnabled() and !field)
            .performClick()
    }
    // The best match of a search says "Select" after its name.
    private fun row(name: String) =
        (hasText(name) or hasText("$name · ${context.getString(R.string.select)}")) and hasClickAction() and !field
    private fun result(name: String) = find(row(name))

    private fun ActivityScenario<MainActivity>.keyboardVisible(): Boolean {
        var visible = true
        onActivity {
            visible = ViewCompat.getRootWindowInsets(it.window.decorView)
                ?.isVisible(WindowInsetsCompat.Type.ime()) == true
        }
        return visible
    }

    // While the keyboard moves, it takes Back and the buttons move with it. Wait until it settles.
    private fun ActivityScenario<MainActivity>.preview(name: String) {
        ui.waitUntil(10_000) { keyboardVisible() }
        result(name).performClick()
        ui.waitUntil(10_000) { !keyboardVisible() }
    }

    @Test fun outlookShowsTheWeekAndBackReturnsToForecast() {
        ActivityScenario.launch(MainActivity::class.java).use {
            tab(R.string.outlook)
            find(hasText(context.getString(R.string.outlook)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
                .assertIsDisplayed()
            find(hasContentDescription(context.getString(R.string.today), substring = true)).assertIsDisplayed()
            device.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            // Places, on the other side, lists Tijuana as a button.
            find(hasText("Tijuana") and !hasClickAction()).assertIsDisplayed()
        }
    }

    @Test fun missingApparentTemperaturePromotesActualReading() {
        ActivityScenario.launch(MainActivity::class.java).use {
            search()
            find(field).performTextInput("Sao Paulo")
            result("São Paulo").performClick()
            find(text(R.string.visiting)).assertIsDisplayed()
            // Only TalkBack says which kind the big number is: actual here, not feels-like.
            val locale = context.resources.configuration.locales[0]
            val format = Formatting(locale, DateFormat.is24HourFormat(context),
                LocalePreferences.getTemperatureUnit(locale) == LocalePreferences.TemperatureUnit.FAHRENHEIT)
            val degrees = format.degrees(Samples.places.single { it.name == "São Paulo" }.let(Samples::forecast)!!.currentC!!)
            find(hasContentDescription(context.getString(R.string.current, degrees, format.unit))).assertIsDisplayed()
            ui.onNode(hasContentDescription(context.getString(R.string.feels, degrees, format.unit))).assertDoesNotExist()
        }
    }

    @Test fun editPlacesRemovesUndoesAndMovesWithButtons() {
        val data = context.placeData
        val original = runBlocking { data.data.first() }
        // The app fills an empty file from its second copy, so that is set aside too.
        val copy = File(context.noBackupFilesDir, "places")
        val originalCopy = copy.takeIf { it.exists() }?.readBytes()
        runBlocking { data.edit { it.clear() } }
        copy.delete()
        try {
            runBlocking {
                val store = PlaceStore(data, Samples, copy)
                store.load()
                store.select(PlaceCatalog.tokyo)
                store.select(PlaceCatalog.paris)
                store.select(Samples.home)
            }
            ActivityScenario.launch(MainActivity::class.java).use {
                fun described(id: Int, name: String) = find(hasContentDescription(context.getString(id, name)) and hasClickAction())
                fun order(vararg names: String) = ui.waitUntil(10_000) {
                    val tops = names.map { name -> ui.onAllNodes(hasText(name)).fetchSemanticsNodes().singleOrNull()?.positionInRoot?.y }
                    tops.all { it != null } && tops.filterNotNull().zipWithNext().all { (above, below) -> above < below }
                }
                tab(R.string.places)
                click(R.string.edit_places)
                order("Tijuana", "Tokyo", "Paris")
                described(R.string.remove_place, "Tokyo").performClick()
                ui.waitUntil(10_000) { ui.onAllNodes(hasText("Tokyo")).fetchSemanticsNodes().isEmpty() }
                click(R.string.undo)
                order("Tijuana", "Tokyo", "Paris")
                described(R.string.move_place, "Paris").performClick()
                click(R.string.move_up)
                order("Tijuana", "Paris", "Tokyo")
                click(R.string.done)
                find(text(R.string.edit_places) and hasClickAction()).assertExists()
            }
        } finally {
            runBlocking { data.updateData { original } }
            if (originalCopy == null) copy.delete() else copy.writeBytes(originalCopy)
        }
    }

    @Test fun previewBackCancelAddReopenAndColdActivityLaunch() {
        val data = context.placeData
        val original = runBlocking { data.data.first() }
        // The app fills an empty file from its second copy, so that is set aside too.
        val copy = File(context.noBackupFilesDir, "places")
        val originalCopy = copy.takeIf { it.exists() }?.readBytes()
        runBlocking { data.edit { it.clear() } }
        copy.delete()
        val recents = context.recentData
        val originalRecents = runBlocking { recents.data.first() }
        runBlocking { recents.edit { it.clear() } }
        try {
            ActivityScenario.launch(MainActivity::class.java).use { activity ->
                find(hasText("Tijuana")).assertIsDisplayed()
                search()
                find(field).assertIsFocused().performTextInput("Paris")
                find(hasText("Texas, United States")).assertExists()
                activity.preview("Texas, United States")
                find(text(R.string.visiting)).assertIsDisplayed()
                device.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                find(field).assertTextContains("Paris")
                ui.onNodeWithContentDescription(context.getString(R.string.clear_query)).performClick()
                // Before typing, the place just previewed is offered as recent.
                find(text(R.string.recent) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).assertExists()
                find(hasText("Texas, United States")).assertExists()
                find(field).performTextInput("Qqqq")
                // Each of the three empty messages starts this way, whatever the network answers.
                val none = context.getString(R.string.no_results_online, "Qqqq").substringBefore('.')
                find(hasText(none, substring = true)).assertExists()
                find(field).performTextReplacement("Seoul")
                activity.preview("Seoul")
                click(R.string.cancel)
                find(field).assertTextContains("Seoul")
                activity.recreate()
                find(field).assertTextContains("Seoul")
                activity.preview("Seoul")
                click(R.string.add)
                // The added place is open over Places. ✕ and Back both return there.
                find(hasText("Seoul")).assertIsDisplayed()
                tab(R.string.close)
                result("Tijuana").performClick()
                find(hasText("Tijuana") and !hasClickAction()).assertIsDisplayed()
                device.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                result("Seoul").performClick()
                find(hasText("Seoul") and !hasClickAction()).assertIsDisplayed()
            }
            ActivityScenario.launch(MainActivity::class.java).use {
                // A new start shows Home on Forecast, whatever was open last.
                find(hasText("Tijuana") and !hasClickAction()).assertIsDisplayed()
                ui.onNode(hasText("Seoul")).assertDoesNotExist()
                search()
                find(field).performTextInput("Seoul")
                // Places lists Seoul too, under the sheet.
                // A saved place opens at once, with no preview on the way.
                find(text(R.string.saved) and row("Seoul")).performClick()
                ui.waitUntil(10_000) { ui.onAllNodes(field).fetchSemanticsNodes().isEmpty() }
                find(hasText("Seoul") and !hasClickAction()).assertIsDisplayed()
                ui.onNode(text(R.string.open)).assertDoesNotExist()
                ui.onNode(text(R.string.visiting)).assertDoesNotExist()
                ui.onNode(text(R.string.add)).assertDoesNotExist()
            }
        } finally {
            runBlocking { data.updateData { original } }
            runBlocking { recents.updateData { originalRecents } }
            if (originalCopy == null) copy.delete() else copy.writeBytes(originalCopy)
        }
    }
}
