package io.github.information89.solstice

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class SearchJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun searchOpensCityForecastAndKeepsQueryWhenReturning() {
        compose.onNodeWithText("Search").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("seou")
        compose.onNodeWithText("Seoul").performClick()
        compose.onNodeWithText("Forecast preview").assertIsDisplayed()
        compose.onNodeWithText("8°C").assertIsDisplayed()
        compose.onNodeWithText("Back to search").performClick()
        compose.onNodeWithText("seou").assertIsDisplayed()
        compose.onNodeWithText("Seoul").assertIsDisplayed()
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithText("Mexico City").assertIsDisplayed()
    }
}
