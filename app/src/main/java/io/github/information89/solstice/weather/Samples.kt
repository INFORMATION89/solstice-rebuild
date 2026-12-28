package io.github.information89.solstice.weather

import io.github.information89.solstice.weather.Condition.*
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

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
        sample(home, "14:20", daylight("2026-09-15T13:32:00Z", "2026-09-16T01:54:00Z"), Sunny, 24, 26, 25, 16, Outlook.Cooling,
            25 to Sunny, 24 to Sunny, 23 to PartlyCloudy, 22 to PartlyCloudy, 20 to Sunny, 18 to ClearNight).copy(uv = 6.0),
        sample(seoul, "18:35", daylight("2026-09-14T21:14:00Z", "2026-09-15T09:41:00Z"), PartlyCloudy, 22, 23, 27, 15, Outlook.Cooling,
            21 to PartlyCloudy, 20 to ClearNight, 19 to ClearNight, 18 to ClearNight, 17 to Cloudy, 16 to Cloudy).copy(uv = 0.0),
        sample(mexico, "18:55", night("2026-09-16T00:39:00Z", "2026-09-16T12:24:00Z"), PartlyCloudy, 17, 16, 23, 12, Outlook.Showers,
            16 to Rain, 15 to Rain, 14 to Cloudy, 14 to Cloudy, 13 to ClearNight, 13 to ClearNight).copy(moonPhase = .158),
        sample(tokyo, "23:50", night("2026-09-15T08:49:00Z", "2026-09-15T20:24:00Z"), ClearNight, 18, 18, 24, 16, Outlook.Steady,
            18 to ClearNight, 17 to ClearNight, 17 to ClearNight, 17 to Cloudy, 17 to Cloudy, 18 to PartlyCloudy).copy(moonPhase = .145),
        sample(paris, "07:10", night("2026-09-14T18:06:00Z", "2026-09-15T05:27:00Z"), Sunny, 12, 10, 21, 9, Outlook.Warming,
            13 to Sunny, 14 to Sunny, 16 to PartlyCloudy, 17 to PartlyCloudy, 18 to Sunny, 19 to Sunny).copy(moonPhase = .132),
        sample(texas, "12:15", daylight("2026-09-15T12:06:00Z", "2026-09-16T00:28:00Z"), Sunny, 31, 35, 34, 23, Outlook.Steady,
            32 to Sunny, 33 to Sunny, 34 to Sunny, 34 to Sunny, 33 to Sunny, 32 to Sunny).copy(uv = 7.0),
        sample(sao, "09:45", daylight("2026-09-15T09:03:00Z", "2026-09-15T21:00:00Z"), Cloudy, 19, null, 24, 15, Outlook.Showers,
            20 to Cloudy, 21 to Rain, 21 to Rain, 22 to Cloudy, 23 to PartlyCloudy, 24 to PartlyCloudy).copy(uv = 3.0),
        sample(kathmandu, "05:50", daylight("2026-09-15T00:04:00Z", "2026-09-15T12:24:00Z"), Sunny, 14, 13, 24, 12, Outlook.Warming,
            15 to Sunny, 16 to Sunny, 18 to Sunny, 19 to PartlyCloudy, 21 to PartlyCloudy, 22 to Sunny).copy(uv = 0.0),
    ).associateBy { it.place.id }

    override fun forecast(place: Place) = snapshots[place.id]

    // Sunrise and sunset at -0.833° for each place, rounded to the minute.
    private fun daylight(start: String, end: String) = SunPath(Instant.parse(start), Instant.parse(end), day = true)
    private fun night(start: String, end: String) = SunPath(Instant.parse(start), Instant.parse(end), day = false)

    private fun sample(
        place: Place, time: String, sun: SunPath, condition: Condition,
        actual: Int, apparent: Int?, high: Int, low: Int, outlook: Outlook,
        vararg hours: Pair<Int, Condition>,
    ): Forecast {
        val local = LocalDateTime.parse("2026-09-15T$time").atZone(place.zone)
        val issued = local.truncatedTo(ChronoUnit.HOURS)
        return Forecast(
            place, "Solstice", Freshness.Sample, issued.toInstant(), local.toInstant(),
            actual.toDouble(), apparent?.toDouble(), high.toDouble(), low.toDouble(),
            condition, sun, outlook, hours.mapIndexed { index, (temp, sky) ->
                Hour(issued.plusHours(index + 1L).toInstant(), temp.toDouble(), sky)
            },
        )
    }
}
