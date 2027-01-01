package io.github.information89.solstice.weather

import io.meridian.WeatherCondition
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.toJavaInstant
import kotlinx.datetime.toJavaLocalDate
import io.meridian.Forecast as MeridianForecast
import io.meridian.Hour as MeridianHour

internal val anHour = Duration.ofHours(1)

/**
 * Meridian's data as the screens read it at [now], in the place's own zone. Null when it has nothing for this hour.
 * [Forecast.past] is left empty, as Meridian keeps no past days.
 */
fun toSolstice(place: Place, data: MeridianForecast, fetchedAt: Instant, now: Instant): Forecast? {
    val zone = place.zone
    val today = now.atZone(zone).toLocalDate()
    val byTime = data.hourly.associateBy { it.time.toJavaInstant() }
    val hours = data.hourly.map { it.toHour(byTime[it.time.toJavaInstant() + anHour]) }.sortedBy { it.time }
    val thisHour = hours.lastOrNull { it.time <= now && now < it.time + anHour }

    val current = data.current?.takeIf { Duration.between(it.time.toJavaInstant(), now).abs() <= anHour }
    if (current == null && thisHour == null) return null
    val currentC = if (current != null) current.temperatureC else thisHour?.temperatureC
    val apparentC = if (current != null) current.apparentTemperatureC else thisHour?.apparentC
    val condition = if (current != null) current.condition?.toCondition(current.isDay) else thisHour?.condition

    val byDate = hours.groupBy { it.time.atZone(zone).toLocalDate() }
    var days = data.daily.mapNotNull { day ->
        val date = day.date.toJavaLocalDate()
        if (date < today) return@mapNotNull null
        val own = byDate[date].orEmpty()
        // A part of a day would give a wrong high or low. Days have 23 or 25 hours when the clock changes.
        val apparent = own.mapNotNull { it.apparentC }
            .takeIf { it.size == own.size && own.size.toLong() == hoursIn(date, zone) }
        // The provider counts the day's sky and rain an hour off from the hours here, so a whole day is read from its own.
        val whole = own.size.toLong() == hoursIn(date, zone) && own.all { it.condition != null }
        val chances = own.mapNotNull { it.rainChance }
        // Nothing follows the last hour of the forecast, so its chance is never known.
        val allChances = chances.size == own.size || own.lastOrNull() == hours.lastOrNull()
        Day(date, day.maxTemperatureC, day.minTemperatureC,
            if (whole) dayCondition(own, zone) else day.condition?.toCondition(isDay = true),
            apparent?.maxOrNull(), apparent?.minOrNull(),
            if (whole && allChances) chances.maxOrNull() else day.precipitationProbabilityPercent?.div(100.0), own)
    }.sortedBy { it.date }
    val todays = days.firstOrNull { it.date == today }
    // One day without feels-like highs hides the whole week, and the far end is where they run out.
    if (apparentC != null) days = days.dropLastWhile { it.apparentHighC == null || it.apparentLowC == null }

    return Forecast(
        // Data of unknown age is old.
        place, "Meridian", if (ageOf(fetchedAt, now)?.let { it <= anHour } == true) Freshness.Live else Freshness.Stale,
        issued = fetchedAt, valid = now, currentC, apparentC, todays?.highC, todays?.lowC, condition,
        sunPath(place, data, today, now), hours.filter { it.time.atZone(zone).toLocalDate() >= today },
        uv = thisHour?.let { byTime[it.time]?.uvIndex }, moonPhase = moonPhase(now),
        apparentHighC = todays?.apparentHighC, apparentLowC = todays?.apparentLowC, days = days,
    )
}

private fun hoursIn(date: LocalDate, zone: ZoneId) =
    Duration.between(date.atStartOfDay(zone), date.plusDays(1).atStartOfDay(zone)).toHours()

// Less rain than this in an hour is a trace, which doesn't make a day a wet one.
private const val wetHourMm = .2

/** The most serious wet weather that brings real rain or snow, however unlikely, or else the usual daytime sky. */
private fun dayCondition(hours: List<Hour>, zone: ZoneId): Condition {
    val wet = hours.filter { (it.rainMm ?: 0.0) >= wetHourMm }.map { it.condition }
    return listOf(Condition.Storm, Condition.Snow, Condition.Rain).firstOrNull { it in wet }
        ?: hours.filter { it.time.atZone(zone).hour in daytime }.mapNotNull { it.condition }
            .filter { it !in wetWeather }.map { if (it == Condition.ClearNight) Condition.Sunny else it }.usual()
        ?: Condition.Cloudy
}

/**
 * Meridian's temperature is at its hour, but its rain is for the hour before. An hour here starts at its time,
 * so its rain and the wet weather that goes with it come from the [next] entry.
 */
private fun MeridianHour.toHour(next: MeridianHour?): Hour {
    val own = condition
    val after = next?.condition
    val code = when {
        after != null && after.isWet -> after
        own != null && own.isWet && after != null -> after
        else -> own
    }
    return Hour(
        time.toJavaInstant(), temperatureC, code?.toCondition(isDay), apparentTemperatureC,
        next?.precipitationProbabilityPercent?.div(100.0), next?.precipitationMm,
    )
}

private val WeatherCondition.isWet get() = toCondition(isDay = true) in wetWeather

private fun WeatherCondition.toCondition(isDay: Boolean?): Condition = when (this) {
    WeatherCondition.CLEAR, WeatherCondition.MAINLY_CLEAR -> if (isDay == false) Condition.ClearNight else Condition.Sunny
    WeatherCondition.PARTLY_CLOUDY -> Condition.PartlyCloudy
    WeatherCondition.OVERCAST -> Condition.Cloudy
    WeatherCondition.FOG, WeatherCondition.RIME_FOG -> Condition.Fog
    WeatherCondition.DRIZZLE_LIGHT, WeatherCondition.DRIZZLE_MODERATE, WeatherCondition.DRIZZLE_DENSE,
    WeatherCondition.FREEZING_DRIZZLE_LIGHT, WeatherCondition.FREEZING_DRIZZLE_DENSE, WeatherCondition.RAIN_LIGHT,
    WeatherCondition.RAIN_MODERATE, WeatherCondition.RAIN_HEAVY, WeatherCondition.FREEZING_RAIN_LIGHT,
    WeatherCondition.FREEZING_RAIN_HEAVY, WeatherCondition.RAIN_SHOWERS_LIGHT, WeatherCondition.RAIN_SHOWERS_MODERATE,
    WeatherCondition.RAIN_SHOWERS_VIOLENT -> Condition.Rain
    WeatherCondition.SNOW_LIGHT, WeatherCondition.SNOW_MODERATE, WeatherCondition.SNOW_HEAVY, WeatherCondition.SNOW_GRAINS,
    WeatherCondition.SNOW_SHOWERS_LIGHT, WeatherCondition.SNOW_SHOWERS_HEAVY -> Condition.Snow
    WeatherCondition.THUNDERSTORM, WeatherCondition.THUNDERSTORM_HAIL_LIGHT, WeatherCondition.THUNDERSTORM_HEAVY,
    WeatherCondition.THUNDERSTORM_HAIL_HEAVY -> Condition.Storm
}

private fun sunPath(place: Place, data: MeridianForecast, today: LocalDate, now: Instant): SunPath? {
    fun day(date: LocalDate) = data.daily.firstOrNull { it.date.toJavaLocalDate() == date }
    val sunrise = day(today)?.sunrise?.toJavaInstant() ?: return null
    val sunset = day(today)?.sunset?.toJavaInstant() ?: return null
    return when {
        now > sunset -> day(today.plusDays(1))?.sunrise?.toJavaInstant()?.let { SunPath(sunset, it, day = false) }
        now < sunrise -> sunsetBefore(place, sunset)?.let { SunPath(it, sunrise, day = false) }
        else -> SunPath(sunrise, sunset, day = true)
    }
}

/** Yesterday's sunset, which Meridian doesn't give: found near the same time a day before [sunset]. */
private fun sunsetBefore(place: Place, sunset: Instant): Instant? {
    val latitude = place.latitude ?: return null
    val longitude = place.longitude ?: return null
    fun up(at: Instant) = sunPosition(at, latitude, longitude).elevation > -.833
    val near = sunset - Duration.ofDays(1)
    var before = near - Duration.ofHours(2)
    var after = near + Duration.ofHours(2)
    // Near the poles the sun may not set then.
    if (!up(before) || up(after)) return null
    while (Duration.between(before, after).seconds > 30) {
        val middle = before + Duration.between(before, after).dividedBy(2)
        if (up(middle)) before = middle else after = middle
    }
    return before
}
