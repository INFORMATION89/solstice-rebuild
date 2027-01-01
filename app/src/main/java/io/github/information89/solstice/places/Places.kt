package io.github.information89.solstice.places

import io.github.information89.solstice.weather.Place
import io.github.information89.solstice.weather.PlaceHit
import java.text.Normalizer
import java.time.ZoneId
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt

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

// Zones added or renamed after some phones' time data (Android 10 to 12), each with an older one that has
// the same clock today. America/Nuuk has none: the older name for it still runs an hour behind on those phones.
internal val olderZones = mapOf(
    "America/Ciudad_Juarez" to "America/Denver",
    "America/Coyhaique" to "America/Punta_Arenas",
    "Europe/Kyiv" to "Europe/Kiev",
    "Pacific/Kanton" to "Pacific/Enderbury",
)

/** The zone called [name], or its older one on a phone that doesn't know it. Null when [read] knows neither. */
internal fun zoneOf(name: String, read: (String) -> ZoneId = ZoneId::of): ZoneId? {
    fun found(id: String) = runCatching { read(id) }.getOrNull()
    return found(name) ?: olderZones[name]?.let(::found)
}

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
    val zone = zoneOf(fields[6]) ?: return null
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

// GeoNames numbers of Paris, New York, Tokyo and London, which take turns under Popular.
private val worldCities = listOf("2988507", "5128581", "1850147", "2643743")

// Two popular cities of one country are at least this far apart, so one metro area shows once.
private const val POPULAR_APART_KM = 100.0

/** How far apart two places are, close enough for choosing what to suggest. */
private fun kilometers(a: Place, b: Place): Double {
    val latitude = a.latitude ?: return 0.0
    val other = b.latitude ?: return 0.0
    val east = ((b.longitude ?: 0.0) - (a.longitude ?: 0.0)).let { ((it + 540) % 360) - 180 }
    return 111.2 * hypot(other - latitude, east * cos(Math.toRadians((latitude + other) / 2)))
}

// How far apart, in degrees each way, two positions of one city can be.
private const val SAME_PLACE = 0.05

// How far apart, in hundredths of a degree each way, two spellings of one GeoNames position can be.
private const val SAME_SPOT = 1

private const val LONGEST_NAME = 200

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
    val number get() = line?.substringBefore(SEPARATOR)

    /** Null when this phone can't use the line. */
    fun place(catalog: List<Place>): Place? = known ?: line?.let { placeFrom("gn:$it", catalog) }

    /** [folded] is its name or one of its other names. */
    fun isNamed(folded: String) = key.startsWith(" $folded|") || key.indexOf("| $folded|") in 0 until regionAt

    /** By where the list puts it, or the catalog, which can differ a little. */
    fun isAt(latitude: Double, longitude: Double): Boolean {
        fun near(a: Double?, b: Double?) =
            a != null && b != null && abs(a - latitude) <= SAME_PLACE && abs(b - longitude) <= SAME_PLACE
        if (near(known?.latitude, known?.longitude)) return true
        val fields = line?.split(SEPARATOR) ?: return false
        return near(fields[4].toDoubleOrNull(), fields[5].toDoubleOrNull())
    }

    /** At the same point in the same time zone, so the same city however it is spelled. */
    fun isSpot(latitude: Double, longitude: Double, zone: ZoneId): Boolean {
        fun near(a: Double?, b: Double) = a != null && abs((a * 100).roundToInt() - (b * 100).roundToInt()) <= SAME_SPOT
        known?.let { if (it.zone == zone && near(it.latitude, latitude) && near(it.longitude, longitude)) return true }
        val fields = line?.split(SEPARATOR) ?: return false
        return near(fields[4].toDoubleOrNull(), latitude) && near(fields[5].toDoubleOrNull(), longitude) &&
            zoneOf(fields[6]) == zone
    }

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

private fun city(place: Place, others: List<String>, regions: List<String>, code: String?, line: String? = null): City {
    val name = place.name.folded()
    val more = others.map { it.folded() }.filter { it.isNotEmpty() && it != name }.distinct()
    val region = regions.map { it.folded() }.distinct().joinToString(" ")
    return city(code, name, more.joinToString("") { "| $it" }, region, line, place)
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

    /**
     * What Popular shows: the two biggest cities of [country], then two of the world's, which change with [day].
     * One in [taken] gives its spot to the next.
     */
    fun popular(country: String, day: Long, taken: Set<String>): List<Place> {
        val near = mutableListOf<Place>()
        for (city in cities) {
            if (near.size == 2) break
            if (city.code != country) continue
            val place = city.place(catalog) ?: continue
            if (place.id !in taken && near.all { kilometers(it, place) >= POPULAR_APART_KM }) near += place
        }
        val first = Math.floorMod(day, worldCities.size.toLong()).toInt()
        val world = worldCities.indices.asSequence()
            .mapNotNull { at -> cities.find { it.number == worldCities[(first + at) % worldCities.size] } }
            .filter { it.code != country }
            .mapNotNull { it.place(catalog) }
            .filter { it.id !in taken }
            .take(2)
        return near + world
    }

    /** The places an online answer means. One that is also in this list is the list's place, with its id. */
    fun online(hits: List<PlaceHit>): List<Place> = hits.mapNotNull(::online).distinctBy { it.id }

    private fun online(hit: PlaceHit): Place? {
        fun clean(text: String) = text.filterNot { it.isISOControl() }.trim()
        // A broken answer's endless name would overfill what Android and saved places can keep.
        val name = clean(hit.name).takeIf { it.length in 1..LONGEST_NAME } ?: return null
        val code = hit.countryCode?.uppercase(Locale.ROOT)?.takeIf { it.length == 2 && it.all(Char::isLetter) }
            ?: return null
        val zone = hit.zone?.let { zoneOf(it) } ?: return null
        val folded = name.folded()
        val listed = cities.firstOrNull { it.code == code && it.isNamed(folded) && it.isAt(hit.latitude, hit.longitude) }
            ?: cities.firstOrNull { it.code == code && it.isSpot(hit.latitude, hit.longitude, zone) }
        listed?.place(catalog)?.let { return it }
        val latitude = "%.2f".format(Locale.ROOT, hit.latitude)
        val longitude = "%.2f".format(Locale.ROOT, hit.longitude)
        val region = clean(hit.region.orEmpty()).takeIf { it.length <= LONGEST_NAME }.orEmpty()
        return Place("om:$latitude,$longitude:$folded", name, region, countryName(code, Locale.ENGLISH), zone, latitude = latitude.toDouble(), longitude = longitude.toDouble(), countryCode = code)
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
                    cities += city(known, others, listOf(known.region, region), code, line.substring(0, tabs[6]))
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
            cities.addAll(missing.values.map { city(it) })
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
        /**
         * [saved] and [selected] are stored strings, and [order] has short ids. Home is always there, and first.
         * Places that [order] lacks go last: the catalog's in its order, then the rest by name.
         */
        fun restore(
            home: Place, catalog: List<Place>, saved: Set<String>, selected: String?, order: List<String> = emptyList(),
        ): SavedPlaces {
            val read = saved.mapNotNull { placeFrom(it, catalog) }.associateBy { it.id } + (home.id to home)
            val known = catalog.mapNotNull { read[it.id] }
            val others = (read.values - known.toSet()).sortedWith(compareBy({ it.name.folded() }, { it.id }))
            val places = (listOf(home) + order.mapNotNull { read[it] } + known + others).distinctBy { it.id }
            val open = selected?.let(::shortId)?.takeIf { id -> places.any { it.id == id } }
            return SavedPlaces(places, open ?: home.id)
        }
    }
}
