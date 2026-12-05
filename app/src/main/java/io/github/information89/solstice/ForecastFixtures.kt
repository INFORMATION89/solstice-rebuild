package io.github.information89.solstice

import java.text.Normalizer
import java.util.Locale

internal enum class Condition {
    Clear,
    PartlyCloudy,
    LightRain,
}

internal data class Forecast(
    val city: String,
    val country: String,
    val temperature: Int,
    val high: Int,
    val low: Int,
    val condition: Condition,
)

internal object ForecastFixtures {
    val cities = listOf(
        Forecast("Mexico City", "Mexico", 23, 25, 13, Condition.PartlyCloudy),
        Forecast("Guadalajara", "Mexico", 26, 28, 14, Condition.Clear),
        Forecast("Monterrey", "Mexico", 28, 30, 18, Condition.Clear),
        Forecast("Tijuana", "Mexico", 18, 20, 12, Condition.PartlyCloudy),
        Forecast("São Paulo", "Brazil", 22, 25, 18, Condition.LightRain),
        Forecast("Seoul", "South Korea", 8, 10, 1, Condition.Clear),
        Forecast("Tokyo", "Japan", 14, 16, 8, Condition.PartlyCloudy),
        Forecast("Vancouver", "Canada", 9, 10, 5, Condition.LightRain),
    )
    val home = cities.first()

    private val accents = Regex("\\p{M}+")
    private val whitespace = Regex("\\s+")

    fun search(query: String): List<Forecast> {
        val normalizedQuery = normalize(query).trim()
        if (normalizedQuery.isEmpty()) return cities

        val terms = normalizedQuery.split(whitespace)
        return cities.filter { forecast ->
            val place = normalize("${forecast.city} ${forecast.country}")
            terms.all { term -> term in place }
        }
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(accents, "")
            .lowercase(Locale.ROOT)
}
