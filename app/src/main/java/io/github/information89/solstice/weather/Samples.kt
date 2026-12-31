package io.github.information89.solstice.weather

import io.github.information89.solstice.weather.Condition.*
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.cos

/** Independent local snapshots. These timestamps do not follow the device clock. */
object Samples : ForecastSource {
    override val home = Place("mx-tij", "Tijuana", "Baja California", "México", ZoneId.of("America/Tijuana"),
        latitude = 32.5149, longitude = -117.0382)
    private val seoul = Place("kr-sel", "Seoul", "Seoul", "South Korea", ZoneId.of("Asia/Seoul"), listOf("Seúl", "Corea del Sur"),
        latitude = 37.5665, longitude = 126.978)
    private val mexico = Place("mx-cdmx", "Ciudad de México", "CDMX", "México", ZoneId.of("America/Mexico_City"), listOf("Mexico City"),
        latitude = 19.4326, longitude = -99.1332)
    private val tokyo = Place("jp-tyo", "Tokyo", "Kantō", "Japan", ZoneId.of("Asia/Tokyo"), listOf("Tokio", "Japón"),
        latitude = 35.6762, longitude = 139.6503)
    private val paris = Place("fr-par", "Paris", "Île-de-France", "France", ZoneId.of("Europe/Paris"), listOf("Francia"),
        latitude = 48.8566, longitude = 2.3522)
    private val texas = Place("us-prx", "Paris", "Texas", "United States", ZoneId.of("America/Chicago"), listOf("Estados Unidos"),
        latitude = 33.6609, longitude = -95.5555)
    private val sao = Place("br-sao", "São Paulo", "São Paulo", "Brasil", ZoneId.of("America/Sao_Paulo"),
        latitude = -23.5505, longitude = -46.6333)
    private val kathmandu = Place("np-ktm", "Kathmandu", "Bagmati", "Nepal", ZoneId.of("Asia/Kathmandu"),
        latitude = 27.7172, longitude = 85.324)
    private val missing = Place("mx-scl", "San Cristóbal de las Casas", "Chiapas", "México", mexico.zone,
        latitude = 16.737, longitude = -92.6376)

    override val places = listOf(home, seoul, mexico, tokyo, paris, texas, sao, kathmandu, missing)

    private val snapshots = listOf(
        sample(home, "14:20", daylight("2026-09-15T13:32:00Z", "2026-09-16T01:54:00Z"), Sunny, 24, 26, 25, 16, 27, 15,
            hour(25, Sunny, 26), hour(24, Sunny, 25), hour(23, PartlyCloudy, 24), hour(22, PartlyCloudy, 22), hour(20, Sunny, 19), hour(18, ClearNight, 16)).copy(uv = 6.0,
            days = week(day(25, 16, Sunny, 27, 15), day(24, 16, Sunny, 26, 15), day(24, 15, Sunny, 25, 14), day(23, 15, PartlyCloudy, 24, 14), day(22, 15, PartlyCloudy, 23, 14),
                day(21, 14, Cloudy, 21, 13), day(20, 14, Cloudy, 20, 13), day(22, 14, Sunny, 23, 13), day(24, 15, Sunny, 25, 14), day(26, 16, Sunny, 27, 15))),
        sample(seoul, "18:35", daylight("2026-09-14T21:14:00Z", "2026-09-15T09:41:00Z"), PartlyCloudy, 22, 23, 27, 15, 28, 14,
            hour(21, PartlyCloudy, 22), hour(20, ClearNight, 20), hour(19, ClearNight, 19), hour(18, ClearNight, 17), hour(17, Cloudy, 16), hour(16, Cloudy, 15)).copy(uv = 0.0,
            days = week(day(27, 15, PartlyCloudy, 28, 14), day(26, 15, Sunny, 27, 14), day(25, 14, Sunny, 26, 13), day(24, 14, Sunny, 24, 13), day(22, 15, Rain, 22, 14),
                day(20, 12, Cloudy, 19, 11), day(21, 11, Sunny, 21, 10), day(22, 11, Sunny, 22, 10), day(23, 12, Sunny, 23, 11), day(23, 13, PartlyCloudy, 23, 12))),
        sample(mexico, "18:55", night("2026-09-16T00:39:00Z", "2026-09-16T12:24:00Z"), PartlyCloudy, 17, 16, 23, 12, 23, 11,
            hour(16, Rain, 15), hour(15, Rain, 14), hour(14, Cloudy, 13), hour(14, Cloudy, 13), hour(13, ClearNight, 12), hour(13, ClearNight, 12)).copy(moonPhase = .158,
            days = week(day(23, 12, PartlyCloudy, 23, 11), day(21, 12, Rain, 21, 11), day(20, 12, Rain, 20, 11), day(20, 11, Storm, 19, 10), day(22, 11, PartlyCloudy, 22, 10),
                day(23, 11, PartlyCloudy, 23, 10), day(24, 12, PartlyCloudy, 24, 11), day(22, 12, Rain, 22, 11), day(21, 12, Rain, 21, 11), day(23, 11, Cloudy, 23, 10))),
        sample(tokyo, "23:50", night("2026-09-15T08:49:00Z", "2026-09-15T20:24:00Z"), ClearNight, 18, 18, 24, 16, 25, 15,
            hour(18, ClearNight, 18), hour(17, ClearNight, 17), hour(17, ClearNight, 17), hour(17, Cloudy, 16), hour(17, Cloudy, 16), hour(18, PartlyCloudy, 17)).copy(moonPhase = .145,
            days = week(day(24, 16, Cloudy, 25, 15), day(22, 17, Rain, 23, 17), day(21, 16, Fog, 21, 15), day(24, 15, PartlyCloudy, 24, 14), day(26, 16, Sunny, 27, 15),
                day(27, 17, Sunny, 28, 17), day(25, 18, Storm, 26, 18), day(23, 16, Cloudy, 23, 15), day(24, 15, PartlyCloudy, 24, 14), day(25, 15, Sunny, 25, 14))),
        sample(paris, "07:10", night("2026-09-14T18:06:00Z", "2026-09-15T05:27:00Z"), Sunny, 12, 10, 21, 9, 21, 8,
            hour(13, Sunny, 12), hour(14, Sunny, 13), hour(16, PartlyCloudy, 15), hour(17, PartlyCloudy, 17), hour(18, Sunny, 18), hour(19, Sunny, 19)).copy(moonPhase = .132,
            days = week(day(21, 9, Sunny, 21, 8), day(22, 10, Sunny, 22, 9), day(19, 11, Cloudy, 18, 10), day(16, 10, Rain, 14, 8), day(15, 8, Rain, 13, 6),
                day(17, 7, PartlyCloudy, 16, 5), day(18, 7, PartlyCloudy, 17, 6), day(19, 8, Sunny, 18, 7), day(18, 9, Cloudy, 17, 8), day(16, 9, Rain, 14, 7))),
        sample(texas, "12:15", daylight("2026-09-15T12:06:00Z", "2026-09-16T00:28:00Z"), Sunny, 31, 35, 34, 23, 38, 24,
            hour(32, Sunny, 36), hour(33, Sunny, 37), hour(34, Sunny, 38), hour(34, Sunny, 38), hour(33, Sunny, 37), hour(32, Sunny, 35)).copy(uv = 7.0,
            days = week(day(34, 23, Sunny, 38, 24), day(35, 24, Sunny, 39, 25), day(35, 24, Sunny, 40, 26), day(33, 23, PartlyCloudy, 37, 24), day(29, 20, Storm, 31, 20),
                day(26, 16, Sunny, 26, 15), day(28, 17, Sunny, 28, 16), day(30, 19, Sunny, 32, 19), day(32, 21, Sunny, 35, 21), day(33, 22, PartlyCloudy, 36, 23))),
        sample(sao, "09:45", daylight("2026-09-15T09:03:00Z", "2026-09-15T21:00:00Z"), Cloudy, 19, null, 24, 15, null, null,
            hour(20, Cloudy), hour(21, Rain), hour(21, Rain), hour(22, Cloudy), hour(23, PartlyCloudy), hour(24, PartlyCloudy)).copy(uv = 3.0,
            days = week(day(24, 15, Rain), day(25, 16, PartlyCloudy), day(27, 17, Sunny), day(28, 17, Sunny), day(24, 16, Rain),
                day(21, 14, Cloudy), day(20, 13, Cloudy), day(22, 13, PartlyCloudy), day(24, 14, Sunny), day(26, 15, Sunny))),
        sample(kathmandu, "05:50", daylight("2026-09-15T00:04:00Z", "2026-09-15T12:24:00Z"), Sunny, 14, 13, 24, 12, 24, 11,
            hour(15, Sunny, 14), hour(16, Sunny, 15), hour(18, Sunny, 18), hour(19, PartlyCloudy, 19), hour(21, PartlyCloudy, 21), hour(22, Sunny, 22)).copy(uv = 0.0,
            days = week(day(24, 12, PartlyCloudy, 24, 11), day(23, 12, PartlyCloudy, 23, 11), day(22, 13, Rain, 22, 13), day(21, 13, Rain, 21, 12), day(23, 12, Sunny, 23, 11))),
    ).map { it.withDayHours() }.associateBy { it.place.id }

    override fun forecast(place: Place) = snapshots[place.id]

    // Sunrise and sunset at -0.833° for each place, rounded to the minute.
    private fun daylight(start: String, end: String) = SunPath(Instant.parse(start), Instant.parse(end), day = true)
    private fun night(start: String, end: String) = SunPath(Instant.parse(start), Instant.parse(end), day = false)

    private fun day(high: Int, low: Int, sky: Condition, feelsHigh: Int? = null, feelsLow: Int? = null) =
        Day(LocalDate.ofEpochDay(0), high.toDouble(), low.toDouble(), sky, feelsHigh?.toDouble(), feelsLow?.toDouble(),
            rainChance = if (sky == Rain || sky == Storm) .8 else .1)

    /** Today has the forecast's own hours. The other days get made-up ones, coldest at 5 AM and warmest at 3 PM. */
    private fun Forecast.withDayHours() = copy(
        days = days.mapIndexed { index, day ->
            day.copy(hours = if (index == 0) hours else (0..23).map { hour ->
                val warmth = if (hour in 5..15) (1 - cos(PI * (hour - 5) / 10)) / 2 else (1 + cos(PI * ((hour + 9) % 24) / 14)) / 2
                fun at(low: Double?, high: Double?) = if (low == null || high == null) null else low + (high - low) * warmth
                val wet = day.condition == Rain && hour in 14..18 || day.condition == Storm && hour in 16..18
                Hour(day.date.atTime(hour, 0).atZone(place.zone).toInstant(), at(day.lowC, day.highC),
                    if (wet || day.condition !in setOf(Rain, Storm)) day.condition else Cloudy, at(day.apparentLowC, day.apparentHighC),
                    rainChance = if (wet) day.rainChance else .1,
                    // The second day of rain in a row is a heavy one.
                    rainMm = if (!wet) 0.0 else if (days[index - 1].condition == Rain) 8.0 else 1.0)
            })
        },
        // A month like today.
        past = (30L downTo 1).map { days.first().copy(date = days.first().date.minusDays(it)) },
    )

    /** Dates the days, from the samples' own day. */
    private fun week(vararg days: Day) =
        days.mapIndexed { index, day -> day.copy(date = LocalDate.parse("2026-09-15").plusDays(index.toLong())) }

    private data class SampleHour(val actual: Int, val sky: Condition, val feels: Int?)

    private fun hour(actual: Int, sky: Condition, feels: Int? = null) = SampleHour(actual, sky, feels)

    private fun sample(
        place: Place, time: String, sun: SunPath, condition: Condition,
        actual: Int, apparent: Int?, high: Int, low: Int, apparentHigh: Int?, apparentLow: Int?,
        vararg hours: SampleHour,
    ): Forecast {
        val local = LocalDateTime.parse("2026-09-15T$time").atZone(place.zone)
        val issued = local.truncatedTo(ChronoUnit.HOURS)
        return Forecast(
            place, "Solstice", Freshness.Sample, issued.toInstant(), local.toInstant(),
            actual.toDouble(), apparent?.toDouble(), high.toDouble(), low.toDouble(),
            condition, sun, hours.mapIndexed { index, hour ->
                val rain = hour.sky == Rain
                Hour(issued.plusHours(index + 1L).toInstant(), hour.actual.toDouble(), hour.sky,
                    hour.feels?.toDouble(), rainChance = if (rain) .8 else .1, rainMm = if (rain) 1.0 else 0.0)
            },
            apparentHighC = apparentHigh?.toDouble(), apparentLowC = apparentLow?.toDouble(),
        )
    }
}
