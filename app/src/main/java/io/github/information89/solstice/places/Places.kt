package io.github.information89.solstice.places

import io.github.information89.solstice.weather.Place
import java.text.Normalizer
import java.util.Locale

private val marks = Regex("\\p{M}+")
private val spaces = Regex("\\s+")

private fun String.folded() = Normalizer.normalize(lowercase(Locale.ROOT), Normalizer.Form.NFD)
    .replace(marks, "")

fun List<Place>.matching(query: String): List<Place> {
    val text = query.folded().trim()
    if (text.isBlank()) return emptyList()
    val words = text.split(spaces)
    return filter { place ->
        val name = "${place.name} ${place.region} ${place.country} ${place.aliases.joinToString(" ")}".folded()
        words.all { it in name }
    }
}

data class SavedPlaces(val ids: Set<String>, val selected: String) {
    fun select(id: String) = SavedPlaces(ids + id, id)

    companion object {
        fun restore(home: Place, catalog: List<Place>, saved: Set<String>, selected: String?): SavedPlaces {
            val ids = setOf(home.id) + saved.intersect(catalog.map { it.id }.toSet())
            return SavedPlaces(ids, selected?.takeIf { it in ids } ?: home.id)
        }
    }
}
