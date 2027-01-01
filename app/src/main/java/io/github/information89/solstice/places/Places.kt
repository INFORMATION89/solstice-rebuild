package io.github.information89.solstice.places

import io.github.information89.solstice.weather.Place
import java.text.Normalizer
import java.time.ZoneId
import java.util.Locale

// A saved place outside the catalog describes itself in one string, its fields joined by tabs:
// id, name, region, country code, latitude, longitude, time zone. The files keep it where an id goes,
// so the checksum and the second copy protect it, and an older version keeps it as an id it doesn't know.
private const val SEPARATOR = '\t'

/** The string the saved places keep: for a catalog place, only its id. */
fun Place.stored(): String {
    val code = countryCode ?: return id
    return listOf(id, name, region, code, latitude, longitude, zone.id)
        .joinToString("$SEPARATOR") { field -> field?.toString().orEmpty().filterNot { it.isISOControl() } }
}

/** The part of a stored string that says which place it is. */
internal fun shortId(stored: String) = stored.substringBefore(SEPARATOR)

/** The place a stored string means. Null when this version can't tell. */
fun placeFrom(stored: String, catalog: List<Place>): Place? {
    if (SEPARATOR !in stored) return catalog.find { it.id == stored }
    val fields = stored.split(SEPARATOR)
    if (fields.size != 7) return null
    val (id, name, region, code) = fields
    // Catalog places are never described, so none shows twice.
    if (id.isBlank() || name.isBlank() || catalog.any { it.id == id }) return null
    val latitude = fields[4].toDoubleOrNull()?.takeIf { it in -90.0..90.0 } ?: return null
    val longitude = fields[5].toDoubleOrNull()?.takeIf { it in -180.0..180.0 } ?: return null
    val zone = runCatching { ZoneId.of(fields[6]) }.getOrNull() ?: return null
    return Place(id, name, region, countryName(code, Locale.ENGLISH), zone,
        latitude = latitude, longitude = longitude, countryCode = code)
}

internal fun countryName(code: String, locale: Locale): String = Locale("", code).getDisplayCountry(locale)

private val marks = Regex("\\p{M}+")
private val apostrophes = Regex("['\u2019\u2018\u02BC`]")
private val between = Regex("[^\\p{L}\\p{N}]+")

/** Lowercase words without accents, one space apart. */
internal fun String.folded(): String {
    var text = lowercase(Locale.ROOT)
    if (text.any { it > '\u007F' }) {
        text = Normalizer.normalize(text, Normalizer.Form.NFD).replace(marks, "")
            // Letters a keyboard without them writes plain, which don't come apart like accented ones.
            .replace('ø', 'o').replace('ł', 'l').replace('đ', 'd').replace('ı', 'i')
    }
    return text.replace(apostrophes, "").replace(between, " ").trim()
}

// GeoNames numbers of the catalog's places, which keep their own ids.
private val catalogNumbers = mapOf(
    "3981609" to "mx-tij", "1835848" to "kr-sel", "3530597" to "mx-cdmx", "1850147" to "jp-tyo",
    "2988507" to "fr-par", "4717560" to "us-prx", "3448439" to "br-sao", "1283240" to "np-ktm",
    "3519537" to "mx-scl",
)

private const val MOST_RESULTS = 20

/**
 * A city as search reads it: folded text, " name| other| other| region", and the [line] of the list it
 * comes from, or the catalog's place [known]. A Place, with its zone, is made only when one is asked for.
 */
private class City(
    val code: String?,
    val key: String,
    private val nameEnd: Int,
    private val regionAt: Int,
    private val line: String?,
    val known: Place? = null,
) {
    /** Null when this phone can't use the line. */
    fun place(catalog: List<Place>): Place? = known ?: line?.let { placeFrom("gn:$it", catalog) }

    fun rank(typed: String): Int {
        if (key.startsWith(typed)) return 0
        val other = key.indexOf("|$typed")
        if (other in 0 until regionAt) return 1
        return if (key.indexOf(typed) in 0 until nameEnd) 2 else 3
    }
}

/** [others] is "| other| other", or nothing. */
private fun city(code: String?, name: String, others: String, region: String, line: String?, known: Place? = null): City {
    val named = " $name$others"
    return City(code, "$named| $region", name.length + 1, named.length, line, known)
}

private fun city(place: Place, others: List<String>, regions: List<String>, code: String?): City {
    val name = place.name.folded()
    val more = others.map { it.folded() }.filter { it.isNotEmpty() && it != name }.distinct()
    val region = regions.map { it.folded() }.distinct().joinToString(" ")
    return city(code, name, more.joinToString("") { "| $it" }, region, null, place)
}

private fun city(place: Place) = city(place, place.aliases, listOf(place.region), place.countryCode)

/** The places search can find, biggest first. */
class CityList private constructor(private val catalog: List<Place>, private val cities: List<City>) {
    val places get() = cities.mapNotNull { it.place(catalog) }

    // Each country's names, folded once a language.
    private val countries = HashMap<Locale, HashMap<String, String>>()

    // A country also answers to what its first city calls it, as the catalog's "Brasil".
    private val calledByCode by lazy {
        cities.filter { it.known != null && it.code != null }.associate { it.code to it.known?.country }
    }

    private fun country(city: City, locale: Locale): String {
        val code = city.code
        val known = countries.getOrPut(locale) { HashMap() }
        return known.getOrPut(code ?: city.known?.country.orEmpty()) {
            if (code == null) return@getOrPut " " + city.known?.country.orEmpty().folded()
            val english = countryName(code, Locale.ENGLISH)
            val names = listOf(english, countryName(code, locale), calledByCode[code] ?: english)
            " " + names.joinToString(" ") { it.folded() }
        }
    }

    /**
     * Every word typed has to start a word of a name, the region or the country, in [locale] or English.
     * First the names that start with what was typed, then other names, then later words of the name.
     */
    @Synchronized
    fun matching(query: String, locale: Locale = Locale.getDefault()): List<Place> {
        val typed = query.folded()
        if (typed.isEmpty()) return emptyList()
        val words = typed.split(' ').map { " $it" }.toTypedArray()
        val spaced = " $typed"
        val found = List(4) { mutableListOf<Place>() }
        for (city in cities) {
            var country: String? = null
            var all = true
            for (word in words) {
                if (city.key.contains(word)) continue
                if (country == null) country = country(city, locale)
                if (!country.contains(word)) {
                    all = false
                    break
                }
            }
            if (!all) continue
            val rank = city.rank(spaced)
            if (found[rank].size < MOST_RESULTS) found[rank] += city.place(catalog) ?: continue
            if (found[0].size == MOST_RESULTS) break
        }
        return found.flatten().take(MOST_RESULTS)
    }

    companion object {
        /** [lines] of the city list (scripts/cities.py), joined with the [catalog]. A line that can't be read is left out. */
        fun of(catalog: List<Place>, lines: Sequence<String> = emptySequence()): CityList {
            val missing = catalog.associateBy { it.id }.toMutableMap()
            val cities = ArrayList<City>(32_000)
            val tabs = IntArray(8)
            for (line in lines) {
                // Nine fields: the seven of a stored place, then the names and the region to look in.
                var at = -1
                var count = 0
                while (count < tabs.size) {
                    at = line.indexOf(SEPARATOR, at + 1)
                    if (at < 0) break
                    tabs[count++] = at
                }
                if (count < tabs.size || line.indexOf(SEPARATOR, at + 1) >= 0) continue
                val name = line.substring(tabs[0] + 1, tabs[1])
                val region = line.substring(tabs[1] + 1, tabs[2])
                val code = line.substring(tabs[2] + 1, tabs[3])
                val names = line.substring(tabs[6] + 1, tabs[7])
                val bar = names.indexOf('|').let { if (it < 0) names.length else it }
                val number = line.substring(0, tabs[0])
                val catalogId = catalogNumbers[number]
                if (catalogId != null) {
                    // A catalog number that isn't in this catalog, or is listed twice, is left out.
                    val known = missing.remove(catalogId) ?: continue
                    val others = known.aliases + name + names.substring(bar).split('|')
                    cities += city(known, others, listOf(known.region, region), code)
                } else {
                    cities += city(
                        code,
                        if (bar == 0) name.lowercase(Locale.ROOT) else names.substring(0, bar),
                        names.substring(bar),
                        line.substring(tabs[7] + 1).ifEmpty { region.lowercase(Locale.ROOT) },
                        line.substring(0, tabs[6]),
                    )
                }
            }
            cities.addAll(missing.values.map(::city))
            return CityList(catalog, cities)
        }
    }
}

fun List<Place>.matching(query: String) = CityList.of(this).matching(query)

/** The saved places in the order Places shows them, and the id of the one open. */
data class SavedPlaces(val places: List<Place>, val selected: String) {
    val ids get() = places.map { it.id }.toSet()
    val current get() = places.first { it.id == selected }

    fun select(place: Place) = SavedPlaces(if (place.id in ids) places else places + place, place.id)

    companion object {
        /** [saved] and [selected] are stored strings. Home is always there, and first. */
        fun restore(home: Place, catalog: List<Place>, saved: Set<String>, selected: String?): SavedPlaces {
            val read = saved.mapNotNull { placeFrom(it, catalog) }.associateBy { it.id } + (home.id to home)
            val known = catalog.mapNotNull { read[it.id] }
            val others = (read.values - known.toSet()).sortedWith(compareBy({ it.name.folded() }, { it.id }))
            val places = listOf(home) + (known - home) + others
            val open = selected?.let(::shortId)?.takeIf { id -> places.any { it.id == id } }
            return SavedPlaces(places, open ?: home.id)
        }
    }
}
