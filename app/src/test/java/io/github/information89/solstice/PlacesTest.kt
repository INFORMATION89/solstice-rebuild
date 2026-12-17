package io.github.information89.solstice

import io.github.information89.solstice.places.*
import io.github.information89.solstice.weather.Samples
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
        assertEquals(SavedPlaces(setOf(home.id), home.id), restored)
        assertEquals(restored, SavedPlaces.restore(home, catalog, emptySet(), null))
    }

    @Test fun repeatSelectionPreservesHomeAndOtherPlaces() {
        val id = catalog.matching("Seoul").single().id
        val initial = SavedPlaces.restore(home, catalog, emptySet(), null)
        val saved = initial.select(id).select(id)
        assertEquals(setOf(home.id, id), saved.ids)
        assertEquals(id, saved.selected)
        assertEquals(saved.ids, saved.select(home.id).ids)
    }
}
