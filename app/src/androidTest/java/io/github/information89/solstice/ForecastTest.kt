package io.github.information89.solstice

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class ForecastScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun homeDisplaysSampleForecast() {
        compose.onNodeWithText(compose.activity.getString(R.string.sample)).assertIsDisplayed()
        compose.onNodeWithText("Tijuana").assertIsDisplayed()
        compose.onNodeWithText(compose.activity.getString(R.string.next)).assertExists()
    }
}
