package io.github.information89.solstice.weather

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class Place(
    val id: String, val name: String, val region: String, val country: String, val zone: ZoneId,
    val aliases: List<String> = emptyList(),
    /** Degrees, north and east positive. Null when unknown. */
    val latitude: Double? = null,
    val longitude: Double? = null,
    /** Set for a place outside the catalog, so its country can be named in the app's language. */
    val countryCode: String? = null,
)

enum class Condition { Sunny, ClearNight, PartlyCloudy, Cloudy, Rain, Storm, Snow, Fog }
enum class Freshness { Sample, Live, Stale }

data class Hour(
    val time: Instant, val temperatureC: Double?, val condition: Condition?,
    val apparentC: Double? = null,
    /** 0 to 1. */
    val rainChance: Double? = null,
    val rainMm: Double? = null,
)

data class Day(
    val date: LocalDate, val highC: Double?, val lowC: Double?, val condition: Condition?,
    val apparentHighC: Double? = null,
    val apparentLowC: Double? = null,
    /** 0 to 1. */
    val rainChance: Double? = null,
    val hours: List<Hour> = emptyList(),
)

/** Sunrise to sunset when [day], otherwise sunset to the next sunrise. */
data class SunPath(val start: Instant, val end: Instant, val day: Boolean) {
    /** Share of the path already gone, 0 to 1. */
    fun progress(at: Instant): Float {
        val total = Duration.between(start, end).toMillis()
        if (total <= 0) return 0f
        return (Duration.between(start, at).toMillis().toFloat() / total).coerceIn(0f, 1f)
    }
}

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
    val sun: SunPath?,
    val hours: List<Hour>,
    val uv: Double? = null,
    /** 0 new, .25 first quarter, .5 full, .75 last quarter. */
    val moonPhase: Double? = null,
    val apparentHighC: Double? = null,
    val apparentLowC: Double? = null,
    /** Today first. */
    val days: List<Day> = emptyList(),
    /** The month before today, to compare with. */
    val past: List<Day> = emptyList(),
) {
    fun upcoming(): List<Hour> {
        val start = valid ?: return emptyList()
        return hours.filter { it.time > start }.sortedBy { it.time }.take(6)
    }
}

// As long as Meridian calls saved data fresh.
internal val freshFor: Duration = Duration.ofMinutes(15)

/**
 * How old something from [then] is at [now]. Null when [then] is more than a minute ahead: the phone's
 * clock has changed since, so the age isn't known.
 */
internal fun ageOf(then: Instant, now: Instant): Duration? =
    Duration.between(then, now).takeIf { it >= Duration.ofMinutes(-1) }

internal fun isFresh(fetched: Instant, now: Instant) = ageOf(fetched, now)?.let { it < freshFor } == true

/** The line a data source's licence asks for next to its data. */
data class Credit(val text: String, val url: String, val licence: String, val licenceUrl: String)

/** What a source had for a place. [forecast] is null when there was nothing to show. */
data class WeatherResult(
    val forecast: Forecast?,
    val credits: List<Credit> = emptyList(),
    /** Null for samples, which have no age. */
    val fetchedAt: Instant? = null,
    /** The refresh failed for lack of a connection. */
    val offline: Boolean = false,
    /** Refused because too much had been asked, by Meridian's own limit or by the service. */
    val limited: Boolean = false,
    /** The same data read at a later time, so an old hour never shows as now. */
    val at: (Instant) -> Forecast? = { forecast },
)

interface WeatherSource {
    val places: List<Place>
    val home: Place
    suspend fun forecast(place: Place, now: Instant): WeatherResult

    /** The count that forecasts and searches must fit in. Null for a source without limits. */
    val requests: RequestCount? get() = null

    /** Places found online by name. [query] has 2 to 100 characters, [language] is a BCP 47 tag. */
    suspend fun searchPlaces(query: String, language: String): PlaceAnswer = PlaceAnswer.Found(emptyList())

    /** False when the phone knows it has no connection. */
    fun connected(): Boolean = true
}

/** A place as an online search gives it, before the app has checked it. */
data class PlaceHit(
    val name: String,
    val region: String?,
    val countryCode: String?,
    val latitude: Double,
    val longitude: Double,
    val zone: String?,
)

sealed interface PlaceAnswer {
    data class Found(val hits: List<PlaceHit>) : PlaceAnswer
    data class Failed(val offline: Boolean = false) : PlaceAnswer
}
