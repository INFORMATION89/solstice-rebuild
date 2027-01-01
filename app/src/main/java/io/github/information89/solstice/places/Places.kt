package io.github.information89.solstice.places

import io.github.information89.solstice.weather.Place
import io.github.information89.solstice.weather.PlaceHit
import java.text.Normalizer
import java.time.ZoneId
import java.util.Locale
import kotlin.math.abs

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

// How far apart, in degrees each way, two positions of one city can be.
private const val SAME_PLACE = 0.05

/** A place with its names folded: " name", "|other|other", and " every word" to look in. */
private class City(val place: Place, val code: String?, val name: String, val others: String, val words: String) {
    /** Where the list puts it, which for a catalog city can differ a little from the catalog. */
    var listed: Pair<Double, Double>? = null

    fun isNamed(folded: String) = name == " $folded" || "|$folded|" in "$others|"

    fun isAt(latitude: Double, longitude: Double): Boolean {
        fun near(a: Double?, b: Double?) =
            a != null && b != null && abs(a - latitude) <= SAME_PLACE && abs(b - longitude) <= SAME_PLACE
        return near(place.latitude, place.longitude) || near(listed?.first, listed?.second)
    }
}

private fun city(place: Place, others: List<String>, regions: List<String>, code: String?): City {
    val name = place.name.folded()
    val more = others.map { it.folded() }.filter { it.isNotEmpty() && it != name }.distinct()
    val words = (listOf(name) + more + regions.map { it.folded() }.distinct()).joinToString(" ")
    return City(place, code, " $name", more.joinToString("") { "|$it" }, " $words")
}

private fun city(place: Place) = city(place, place.aliases, listOf(place.region), place.countryCode)

/** The places search can find, biggest first. */
class CityList private constructor(private val cities: List<City>) {
    val places get() = cities.map { it.place }

    /**
     * Every word typed has to start a word of a name, the region or the country, in [locale] or English.
     * First the names that start with what was typed, then other names, then later words of the name.
     */
    fun matching(query: String, locale: Locale = Locale.getDefault()): List<Place> {
        val typed = query.folded()
        if (typed.isEmpty()) return emptyList()
        val words = typed.split(' ').map { " $it" }
        val countries = HashMap<String, String>()
        val found = List(4) { mutableListOf<Place>() }
        for (city in cities) {
            val place = city.place
            // Each country's names are folded once a search, in the language of that moment.
            val country = countries.getOrPut(city.code ?: place.country) {
                val names = city.code?.let { listOf(countryName(it, Locale.ENGLISH), countryName(it, locale)) }.orEmpty()
                " " + (names + place.country).joinToString(" ") { it.folded() }
            }
            if (!words.all { it in city.words || it in country }) continue
            val rank = when {
                city.name.startsWith(" $typed") -> 0
                "|$typed" in city.others -> 1
                " $typed" in city.name -> 2
                else -> 3
            }
            if (found[rank].size < MOST_RESULTS) found[rank] += place
        }
        return found.flatten().take(MOST_RESULTS)
    }

    /** The places an online answer means. One that is also in this list is the list's place, with its id. */
    fun online(hits: List<PlaceHit>): List<Place> = hits.mapNotNull(::online).distinctBy { it.id }

    private fun online(hit: PlaceHit): Place? {
        fun clean(text: String) = text.filterNot { it.isISOControl() }.trim()
        val name = clean(hit.name).ifEmpty { return null }
        val code = hit.countryCode?.uppercase(Locale.ROOT)?.takeIf { it.length == 2 && it.all(Char::isLetter) }
            ?: return null
        val zone = runCatching { ZoneId.of(hit.zone!!) }.getOrNull() ?: return null
        val folded = name.folded()
        cities.firstOrNull { it.code == code && it.isNamed(folded) && it.isAt(hit.latitude, hit.longitude) }
            ?.let { return it.place }
        val latitude = "%.2f".format(Locale.ROOT, hit.latitude)
        val longitude = "%.2f".format(Locale.ROOT, hit.longitude)
        return Place("om:$latitude,$longitude:$folded", name, clean(hit.region.orEmpty()), countryName(code, Locale.ENGLISH),
            zone, latitude = latitude.toDouble(), longitude = longitude.toDouble(), countryCode = code)
    }

    companion object {
        /** [lines] of the city list (scripts/cities.py), joined with the [catalog]. A line that can't be read is left out. */
        fun of(catalog: List<Place>, lines: Sequence<String> = emptySequence()): CityList {
            val missing = catalog.associateBy { it.id }.toMutableMap()
            val cities = lines.mapNotNull { line ->
                val fields = line.split(SEPARATOR)
                if (fields.size != 8) return@mapNotNull null
                val others = fields[7].split('|')
                val known = catalogNumbers[fields[0]]?.let(missing::remove)
                val city = if (known != null) {
                    city(known, known.aliases + fields[1] + others, listOf(known.region, fields[2]), fields[3])
                } else {
                    // A catalog number that isn't in this catalog, or is listed twice, is left out.
                    if (fields[0] in catalogNumbers) return@mapNotNull null
                    placeFrom("gn:" + line.substringBeforeLast(SEPARATOR), catalog)
                        ?.let { city(it, others, listOf(it.region), it.countryCode) }
                }
                city?.also {
                    val latitude = fields[4].toDoubleOrNull()
                    val longitude = fields[5].toDoubleOrNull()
                    if (latitude != null && longitude != null) it.listed = latitude to longitude
                }
            }.toList()
            return CityList(cities + missing.values.map(::city))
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
