package io.github.information89.solstice.ui

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.text.util.LocalePreferences
import io.github.information89.solstice.weather.Span
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class Formatting(private val locale: Locale, private val use24h: Boolean, private val fahrenheit: Boolean) {
    private val number = NumberFormat.getIntegerInstance(locale)
    private val share = NumberFormat.getPercentInstance(locale)
    private val clock = DateTimeFormatter.ofPattern(if (use24h) "HH:mm" else "h:mm a", locale)
    private val hour = DateTimeFormatter.ofPattern(if (use24h) "HH:mm" else "h a", locale)

    // For the sun and moon path, where Sunrise and Sunset already say which half of the day it is.
    private val bareClock = DateTimeFormatter.ofPattern(if (use24h) "HH:mm" else "h:mm", locale)

    fun bareTime(time: Instant, zone: ZoneId): String = bareClock.format(time.atZone(zone))

    fun time(time: Instant, zone: ZoneId, compact: Boolean = false): String =
        (if (compact && time.atZone(zone).minute == 0) hour else clock).format(time.atZone(zone))

    /** The first and last hour. "2" and "7 PM" when both are in the same half of the day. */
    fun hours(span: Span, zone: ZoneId): Pair<String, String> {
        val sameHalf = span.from.atZone(zone).hour / 12 == span.to.atZone(zone).hour / 12
        return (if (sameHalf) bareHour(span.from, zone) else time(span.from, zone, compact = true)) to time(span.to, zone, compact = true)
    }

    /** Without AM or PM. */
    fun bareHour(time: Instant, zone: ZoneId): String =
        if (use24h || time.atZone(zone).minute != 0) bareTime(time, zone) else whole(spokenHour(time, zone))

    /** The hour as people say it, for "la 1" and "las 2" in Spanish. */
    fun spokenHour(time: Instant, zone: ZoneId): Int =
        time.atZone(zone).let { if (use24h) it.hour else (it.hour + 11) % 12 + 1 }

    fun signedOffset(minutes: Int): String? {
        if (minutes == 0) return null
        val magnitude = kotlin.math.abs(minutes)
        val hours = number.format(magnitude / 60)
        val remainder = magnitude % 60
        val suffix = if (remainder == 0) "" else String.format(locale, ":%02d", remainder)
        return (if (minutes < 0) "−" else "+") + hours + suffix
    }

    fun whole(value: Int): String = number.format(value)
    fun percent(fraction: Float): String = share.format(fraction.toDouble())
    fun degrees(celsius: Double): String = number.format(if (fahrenheit) celsius * 1.8 + 32 else celsius)
    /** How many degrees apart two temperatures are. */
    fun difference(celsius: Double): String = number.format(if (fahrenheit) celsius * 1.8 else celsius)
    val unit get() = if (fahrenheit) "°F" else "°C"
}

@Composable
fun formatting(): Formatting {
    val locale = LocalConfiguration.current.locales[0]
    val use24h = DateFormat.is24HourFormat(LocalContext.current)
    return remember(locale, use24h) {
        Formatting(locale, use24h,
            LocalePreferences.getTemperatureUnit(locale) == LocalePreferences.TemperatureUnit.FAHRENHEIT)
    }
}
