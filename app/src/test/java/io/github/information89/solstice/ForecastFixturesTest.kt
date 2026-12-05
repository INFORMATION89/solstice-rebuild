package io.github.information89.solstice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ForecastFixturesTest {
    @Test
    fun blankQueryShowsAllSampleCities() {
        assertEquals(ForecastFixtures.cities, ForecastFixtures.search("  "))
    }

    @Test
    fun searchMatchesCityAndCountryRegardlessOfCaseAndAccents() {
        val match = ForecastFixtures.search("  BRAZIL   sao ")
        assertEquals(listOf("São Paulo"), match.map { it.city })
    }

    @Test
    fun unknownCityReturnsNoResults() {
        assertTrue(ForecastFixtures.search("Atlantis").isEmpty())
    }
}
