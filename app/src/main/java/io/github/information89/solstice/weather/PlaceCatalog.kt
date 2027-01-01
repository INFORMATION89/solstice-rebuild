package io.github.information89.solstice.weather

import java.time.ZoneId

/** The places the app knows. Their ids are what gets saved, so they never change. */
object PlaceCatalog {
    val home = Place("mx-tij", "Tijuana", "Baja California", "México", ZoneId.of("America/Tijuana"),
        latitude = 32.5149, longitude = -117.0382)
    val seoul = Place("kr-sel", "Seoul", "Seoul", "South Korea", ZoneId.of("Asia/Seoul"), listOf("Seúl", "Corea del Sur"),
        latitude = 37.5665, longitude = 126.978)
    val mexico = Place("mx-cdmx", "Ciudad de México", "CDMX", "México", ZoneId.of("America/Mexico_City"), listOf("Mexico City"),
        latitude = 19.4326, longitude = -99.1332)
    val tokyo = Place("jp-tyo", "Tokyo", "Kantō", "Japan", ZoneId.of("Asia/Tokyo"), listOf("Tokio", "Japón"),
        latitude = 35.6762, longitude = 139.6503)
    val paris = Place("fr-par", "Paris", "Île-de-France", "France", ZoneId.of("Europe/Paris"), listOf("Francia"),
        latitude = 48.8566, longitude = 2.3522)
    val texas = Place("us-prx", "Paris", "Texas", "United States", ZoneId.of("America/Chicago"), listOf("Estados Unidos"),
        latitude = 33.6609, longitude = -95.5555)
    val sao = Place("br-sao", "São Paulo", "São Paulo", "Brasil", ZoneId.of("America/Sao_Paulo"),
        latitude = -23.5505, longitude = -46.6333)
    val kathmandu = Place("np-ktm", "Kathmandu", "Bagmati", "Nepal", ZoneId.of("Asia/Kathmandu"),
        latitude = 27.7172, longitude = 85.324)
    val missing = Place("mx-scl", "San Cristóbal de las Casas", "Chiapas", "México", mexico.zone,
        latitude = 16.737, longitude = -92.6376)

    val places = listOf(home, seoul, mexico, tokyo, paris, texas, sao, kathmandu, missing)
}
