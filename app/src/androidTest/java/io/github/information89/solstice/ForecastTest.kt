package io.github.information89.solstice

import android.text.format.DateFormat
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.core.text.util.LocalePreferences
import io.github.information89.solstice.ui.Formatting
import org.junit.Rule
import org.junit.Test

class ForecastScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun homeDisplaysSampleForecast() {
        compose.onNodeWithText(compose.activity.getString(R.string.sample)).assertIsDisplayed()
        compose.onNodeWithText("Tijuana").assertIsDisplayed()
        val activity = compose.activity
        val locale = activity.resources.configuration.locales[0]
        val format = Formatting(
            locale,
            DateFormat.is24HourFormat(activity),
            LocalePreferences.getTemperatureUnit(locale) == LocalePreferences.TemperatureUnit.FAHRENHEIT,
        )
        compose.onNodeWithText(activity.resources.getQuantityString(R.plurals.hourly_drop, 6, format.degrees(16.0), 6))
            .assertExists()
    }

    @Test fun homeDisplaysFeelsLikeHeroAndActualTemperature() {
        val activity = compose.activity
        val locale = activity.resources.configuration.locales[0]
        val format = Formatting(
            locale,
            DateFormat.is24HourFormat(activity),
            LocalePreferences.getTemperatureUnit(locale) == LocalePreferences.TemperatureUnit.FAHRENHEIT,
        )
        val feelsLike = activity.getString(R.string.feels, format.degrees(26.0), format.unit)
        val actual = activity.getString(R.string.current, format.degrees(24.0), format.unit)
        val dailyRange = activity.getString(R.string.range, format.degrees(27.0), format.degrees(15.0))
        compose.onNodeWithContentDescription(dailyRange).assertExists()
        compose.onNodeWithContentDescription(feelsLike).assertIsDisplayed()
        compose.onNodeWithText(actual).assertIsDisplayed()
    }
}
