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
import io.github.information89.solstice.places.placeData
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
    private fun result(name: String) = find(hasText(name) and hasClickAction() and !field)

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

    @Test fun previewBackCancelAddReopenAndColdActivityLaunch() {
        val data = context.placeData
        val original = runBlocking { data.data.first() }
        // The app fills an empty file from its second copy, so that is set aside too.
        val copy = File(context.noBackupFilesDir, "places")
        val originalCopy = copy.takeIf { it.exists() }?.readBytes()
        runBlocking { data.edit { it.clear() } }
        copy.delete()
        try {
            ActivityScenario.launch(MainActivity::class.java).use { activity ->
                find(hasText("Tijuana")).assertIsDisplayed()
                search()
                // The parts of Paris, France push the one in Texas far down the list for "Paris" alone.
                find(field).assertIsFocused().performTextInput("Paris Texas")
                find(hasText("Texas, United States")).assertExists()
                activity.preview("Texas, United States")
                find(text(R.string.visiting)).assertIsDisplayed()
                device.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
                find(field).assertTextContains("Paris Texas")
                ui.onNodeWithContentDescription(context.getString(R.string.clear_query)).performClick()
                find(text(R.string.empty)).assertExists()
                find(field).performTextInput("Qqqq")
                find(text(R.string.no_results)).assertExists()
                find(field).performTextReplacement("Seoul")
                activity.preview("Seoul")
                click(R.string.cancel)
                find(field).assertTextContains("Seoul")
                activity.recreate()
                find(field).assertTextContains("Seoul")
                activity.preview("Seoul")
                click(R.string.add)
                find(hasText("Seoul")).assertIsDisplayed()
                tab(R.string.places)
                result("Tijuana").performClick()
                find(hasText("Tijuana") and !hasClickAction()).assertIsDisplayed()
                tab(R.string.places)
                result("Seoul").performClick()
                find(hasText("Seoul") and !hasClickAction()).assertIsDisplayed()
            }
            ActivityScenario.launch(MainActivity::class.java).use {
                find(hasText("Seoul")).assertIsDisplayed()
                search()
                find(field).performTextInput("Seoul")
                // Places lists Seoul too, under the sheet.
                find(text(R.string.saved) and hasText("Seoul") and hasClickAction()).performClick()
                find(text(R.string.open)).assertIsDisplayed()
                ui.onNode(text(R.string.visiting)).assertDoesNotExist()
                ui.onNode(text(R.string.add)).assertDoesNotExist()
            }
        } finally {
            runBlocking { data.updateData { original } }
            if (originalCopy == null) copy.delete() else copy.writeBytes(originalCopy)
        }
    }
}
