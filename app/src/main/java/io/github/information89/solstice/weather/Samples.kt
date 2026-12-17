package io.github.information89.solstice.weather

import io.github.information89.solstice.weather.Condition.*
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Independent local snapshots. These timestamps do not follow the device clock. */
object Samples : ForecastSource {
    override val home = Place("mx-tij", "Tijuana", "Baja California", "México", ZoneId.of("America/Tijuana"))
    private val seoul = Place("kr-sel", "Seoul", "Seoul", "South Korea", ZoneId.of("Asia/Seoul"), listOf("Seúl", "Corea del Sur"))
    private val mexico = Place("mx-cdmx", "Ciudad de México", "CDMX", "México", ZoneId.of("America/Mexico_City"), listOf("Mexico City"))
    private val tokyo = Place("jp-tyo", "Tokyo", "Kantō", "Japan", ZoneId.of("Asia/Tokyo"), listOf("Tokio", "Japón"))
    private val paris = Place("fr-par", "Paris", "Île-de-France", "France", ZoneId.of("Europe/Paris"), listOf("Francia"))
    private val texas = Place("us-prx", "Paris", "Texas", "United States", ZoneId.of("America/Chicago"), listOf("Estados Unidos"))
    private val sao = Place("br-sao", "São Paulo", "São Paulo", "Brasil", ZoneId.of("America/Sao_Paulo"))
    private val kathmandu = Place("np-ktm", "Kathmandu", "Bagmati", "Nepal", ZoneId.of("Asia/Kathmandu"))
    private val missing = Place("mx-scl", "San Cristóbal de las Casas", "Chiapas", "México", mexico.zone)

    override val places = listOf(home, seoul, mexico, tokyo, paris, texas, sao, kathmandu, missing)

    private val snapshots = listOf(
        sample(home, "14:20", Phase.Day, Sunny, 24, 26, 25, 16, Outlook.Cooling,
            25 to Sunny, 24 to Sunny, 23 to PartlyCloudy, 22 to PartlyCloudy, 20 to Sunny, 18 to ClearNight),
        sample(seoul, "18:35", Phase.Sunset, PartlyCloudy, 22, 23, 27, 15, Outlook.Cooling,
            21 to PartlyCloudy, 20 to ClearNight, 19 to ClearNight, 18 to ClearNight, 17 to Cloudy, 16 to Cloudy),
        sample(mexico, "19:05", Phase.Twilight, Cloudy, 17, 16, 23, 12, Outlook.Showers,
            16 to Rain, 15 to Rain, 14 to Cloudy, 14 to Cloudy, 13 to ClearNight, 13 to ClearNight),
        sample(tokyo, "23:50", Phase.Night, ClearNight, 18, 18, 24, 16, Outlook.Steady,
            18 to ClearNight, 17 to ClearNight, 17 to ClearNight, 17 to Cloudy, 17 to Cloudy, 18 to PartlyCloudy),
        sample(paris, "07:10", Phase.Sunrise, Sunny, 12, 10, 21, 9, Outlook.Warming,
            13 to Sunny, 14 to Sunny, 16 to PartlyCloudy, 17 to PartlyCloudy, 18 to Sunny, 19 to Sunny),
        sample(texas, "12:15", Phase.Day, Sunny, 31, 35, 34, 23, Outlook.Steady,
            32 to Sunny, 33 to Sunny, 34 to Sunny, 34 to Sunny, 33 to Sunny, 32 to Sunny),
        sample(sao, "09:45", Phase.Day, Cloudy, 19, null, 24, 15, Outlook.Showers,
            20 to Cloudy, 21 to Rain, 21 to Rain, 22 to Cloudy, 23 to PartlyCloudy, 24 to PartlyCloudy),
        sample(kathmandu, "05:50", Phase.Sunrise, Sunny, 14, 13, 24, 12, Outlook.Warming,
            15 to Sunny, 16 to Sunny, 18 to Sunny, 19 to PartlyCloudy, 21 to PartlyCloudy, 22 to Sunny),
    ).associateBy { it.place.id }

    override fun forecast(place: Place) = snapshots[place.id]

    private fun sample(
        place: Place, time: String, phase: Phase, condition: Condition,
        actual: Int, apparent: Int?, high: Int, low: Int, outlook: Outlook,
        vararg hours: Pair<Int, Condition>,
    ): Forecast {
        val local = LocalDateTime.parse("2026-09-15T$time").atZone(place.zone)
        val issued = local.truncatedTo(ChronoUnit.HOURS)
        return Forecast(
            place, "Solstice", Freshness.Sample, issued.toInstant(), local.toInstant(),
            actual.toDouble(), apparent?.toDouble(), high.toDouble(), low.toDouble(),
            condition, phase, outlook, hours.mapIndexed { index, (temp, sky) ->
                Hour(issued.plusHours(index + 1L).toInstant(), temp.toDouble(), sky)
            },
        )
    }
}
