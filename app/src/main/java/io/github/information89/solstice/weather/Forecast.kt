package io.github.information89.solstice.weather

import java.time.Instant
import java.time.ZoneId

data class Place(val id: String, val name: String, val region: String, val country: String, val zone: ZoneId, val aliases: List<String> = emptyList())

enum class Phase { Day, Sunrise, Sunset, Twilight, Night }
enum class Condition { Sunny, ClearNight, PartlyCloudy, Cloudy, Rain }
enum class Outlook { Cooling, Showers, Warming, Steady }
enum class Freshness { Sample, Stale }

data class Hour(val time: Instant, val temperatureC: Double?, val condition: Condition?)

data class Forecast(
    val place: Place,
    val source: String,
    val freshness: Freshness,
    val issued: Instant,
    val valid: Instant?,
    val currentC: Double?,
    val apparentC: Double?,
    val highC: Double?,
    val lowC: Double?,
    val condition: Condition?,
    val phase: Phase?,
    val outlook: Outlook?,
    val hours: List<Hour>,
) {
    fun upcoming(): List<Hour> {
        val start = valid ?: return emptyList()
        return hours.filter { it.time > start }.sortedBy { it.time }.take(6)
    }
}

interface ForecastSource {
    val places: List<Place>
    val home: Place
    fun forecast(place: Place): Forecast?
}
