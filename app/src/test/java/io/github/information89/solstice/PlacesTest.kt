package io.github.information89.solstice

import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.Samples
import java.time.ZoneId
import java.time.Instant
import java.time.Duration
import java.io.File
import java.util.Locale
import org.junit.Assert.*
import org.junit.Test

class PlacesTest {
    private val catalog = Samples.places
    private val home = Samples.home

    @Test fun matchesAccentsCountryAndMultipleWords() {
        assertEquals("São Paulo", catalog.matching("  SAO paUlo ").single().name)
        assertTrue(home in catalog.matching("Mexico"))
        assertEquals("Seoul", catalog.matching("Seúl").single().name)
        assertTrue(catalog.matching("  ").isEmpty())
        assertTrue(catalog.matching("Atlantis").isEmpty())
    }

    @Test fun homonymsHaveDistinctIdsAndRegions() {
        val matches = catalog.matching("parís")
        assertEquals(2, matches.distinctBy { it.id }.size)
        assertEquals(setOf("Texas", "Île-de-France"), matches.map { it.region }.toSet())
        assertEquals("France", catalog.matching("paris france").single().country)
    }

    @Test fun missingAndUnknownIdsFallBackToHome() {
        val restored = SavedPlaces.restore(home, catalog, setOf("obsolete"), "obsolete")
        assertEquals(SavedPlaces(listOf(home), home.id), restored)
        assertEquals(restored, SavedPlaces.restore(home, catalog, emptySet(), null))
    }

    @Test fun repeatSelectionPreservesHomeAndOtherPlaces() {
        val seoul = catalog.matching("Seoul").single()
        val id = seoul.id
        val initial = SavedPlaces.restore(home, catalog, emptySet(), null)
        val saved = initial.select(seoul).select(seoul)
        assertEquals(setOf(home.id, id), saved.ids)
        assertEquals(id, saved.selected)
        assertEquals(saved.ids, saved.select(home).ids)
    }

    private val list by lazy { File("src/main/assets/cities.tsv").readLines() }
    private val cities by lazy { CityList.of(catalog, list.asSequence()) }
    private fun first(query: String) = cities.matching(query, Locale.forLanguageTag("es")).first()

    @Test fun theListInTheAppReadsWholeWithRealZonesAndOneIdEach() {
        val start = System.nanoTime()
        val places = cities.places
        println("City list read in ${(System.nanoTime() - start) / 1_000_000} ms")
        // Every line gives a place, and the catalog's places are among them.
        assertEquals(list.size, places.size)
        assertEquals(places.size, places.distinctBy { it.id }.size)
        assertTrue(places.containsAll(catalog))
        // What is saved for each comes back as it was.
        places.forEach { assertEquals(it, placeFrom(it.stored(), catalog)) }
    }

    @Test fun theFoldedTextInTheListIsWhatTheAppWouldFold() {
        for (line in list) {
            val fields = line.split('\t')
            assertEquals(line, 9, fields.size)
            val (name, region) = fields.subList(1, 3)
            val names = fields[7].split("| ")
            assertEquals(line, name.folded(), names.first().ifEmpty { name.lowercase(Locale.ROOT) })
            for (other in names.drop(1)) {
                assertTrue(line, other.isNotEmpty() && other != name.folded())
                assertEquals(line, other.folded(), other)
            }
            assertEquals(line, region.folded(), fields[8].ifEmpty { region.lowercase(Locale.ROOT) })
        }
    }

    @Test fun aZoneThePhoneDoesNotKnowIsReadAsAnOlderOneWithTheSameClock() {
        val oldPhone = { name: String -> ZoneId.of(name.also { require(it !in olderZones) }) }
        val end = Instant.parse("2028-01-01T00:00:00Z")
        for ((newer, older) in olderZones) {
            assertEquals(ZoneId.of(older), zoneOf(newer, oldPhone))
            assertEquals(ZoneId.of(newer), zoneOf(newer))
            var at = Instant.parse("2026-01-01T00:00:00Z")
            while (at < end) {
                assertEquals("$newer $at", ZoneId.of(newer).rules.getOffset(at), ZoneId.of(older).rules.getOffset(at))
                at = at.plus(Duration.ofMinutes(15))
            }
        }
        assertNull(zoneOf("Europe/Atlantis", oldPhone))
    }

    // The journey on a phone looks for one of each, by these exact texts.
    @Test fun theJourneysSearchesFindOneCityEach() {
        assertEquals(1, cities.matching("Sao Paulo").count { it.name == "São Paulo" })
        assertEquals(1, cities.matching("Paris").count { it.region == "Texas" && it.country == "United States" })
    }

    @Test fun findsACityByAStartOfItsWordsInAnotherLanguageToo() {
        assertEquals("London", first("londres").name)
        assertEquals("New York City", first("nueva york").name)
        assertEquals("São Paulo", first("sao pau").name)
        assertEquals("Tromsø", first("tromso").name)
        // The country, by its local name or its English one.
        assertEquals("London", first("london reino unido").name)
        assertEquals("London", first("london united kingdom").name)
        // Only the start of a word counts.
        assertTrue(cities.matching("ondon").none { it.name == "London" })
        assertTrue(cities.matching(" - ").isEmpty())
        assertEquals(20, cities.matching("san").size)
    }

    @Test fun popularIsTwoBigCitiesOfTheCountryApartThenTwoOfTheWorld() {
        fun popular(country: String, day: Long, taken: Set<String> = emptySet()) =
            cities.popular(country, day, taken)
        val mexico = popular("MX", 0)
        assertEquals(listOf("México", "México"), mexico.take(2).map { it.country })
        assertEquals("Ciudad de México", mexico.first().name)
        // Not a neighbor of the first, which the second biggest line of Mexico's would be.
        assertTrue(mexico[1].latitude!! - mexico[0].latitude!! > 1 || mexico[0].longitude!! - mexico[1].longitude!! > 1)
        assertEquals(listOf("Paris", "New York City"), mexico.drop(2).map { it.name })
        // The world's two change with the date, and come round again.
        assertEquals(listOf("New York City", "Tokyo"), popular("MX", 1).drop(2).map { it.name })
        assertEquals(mexico, popular("MX", 4))
        // None from the person's own country.
        assertEquals(listOf("New York City", "Tokyo"), popular("FR", 0).drop(2).map { it.name })
        // A saved or recent one gives its spot to the next.
        val taken = popular("MX", 0, setOf(mexico[0].id, mexico[2].id))
        assertEquals(4, taken.size)
        assertTrue(taken.none { it.id == mexico[0].id || it.id == mexico[2].id })
        assertEquals(mexico[1], taken.first())
        // A phone with no region set still has the world's.
        assertEquals(listOf("Paris", "New York City"), popular("", 0).map { it.name })
    }

    @Test fun twoCitiesWithOneNameStayApart() {
        val paris = cities.matching("paris")
        assertEquals("fr-par", paris.first().id)
        assertTrue(paris.take(5).any { it.id == "us-prx" })
    }

    @Test fun districtsFiledAsTownsAreNotInTheList() {
        val district = Regex("""^(Paris|Marseille) \d\d\b|\(Kreis \d+\)|http""")
        assertTrue(cities.places.none { district.containsMatchIn(it.name) })
        // Real places with digits in their names stay.
        for (name in listOf("6th of October City", "Mile 91", "Seremban 2")) assertTrue(name, cities.places.any { it.name == name })
    }

    @Test fun aCatalogCityIsNeverFoundTwice() {
        for (place in catalog) {
            for (query in listOf(place.name) + place.aliases) {
                val found = cities.matching(query)
                assertEquals(query, found.size, found.distinctBy { it.id }.size)
            }
            assertEquals(place.name, 1, cities.matching("${place.name} ${place.region}").count { it.name == place.name && it.region == place.region })
        }
        assertEquals("mx-cdmx", first("mexico city").id)
    }

    @Test fun namesThatStartWithWhatWasTypedComeBeforeOtherNamesAndLaterWords() {
        fun line(id: Int, name: String, others: String = "") = "$id\t$name\t\tGB\t1.00\t2.00\tEurope/London\t$others\t"
        val lines = sequenceOf(line(1, "Upper Tamar"), line(2, "Other", "| tamarind"), line(3, "Tamar"), line(4, "Else", "| old tamar"))
        assertEquals(listOf("gn:3", "gn:2", "gn:1", "gn:4"), CityList.of(catalog, lines).matching("tamar").map { it.id })
    }

    @Test fun aLineThatCannotBeReadIsLeftOutAndTheCatalogIsAlwaysThere() {
        val lines = sequenceOf("", "nonsense", "9\tNowhere\t\tGB\t99.00\t2.00\tEurope/London\t\t")
        assertEquals(catalog, CityList.of(catalog, lines).places)
    }

    @Test fun aDescribedPlaceIsReadStrictly() {
        val good = "gn:1\tTown\t\tGB\t1.5\t-2.0\tEurope/London"
        assertEquals("gn:1", placeFrom(good, catalog)?.id)
        assertEquals(good, placeFrom(good, catalog)?.stored())
        for (bad in listOf(
            good.replace("Town", " "), good.replace("1.5", "NaN"), good.replace("1.5", "91.0"), good.replace("-2.0", "-181"),
            good.replace("Europe/London", "Europe/Nowhere"), "$good\tmore", good.substringBeforeLast('\t'),
            good.replace("gn:1", home.id),
        )) assertNull(bad, placeFrom(bad, catalog))
        // Control characters never reach the files.
        assertEquals(good, placeFrom(good, catalog)!!.copy(name = "To\nw\tn").stored())
    }
}
