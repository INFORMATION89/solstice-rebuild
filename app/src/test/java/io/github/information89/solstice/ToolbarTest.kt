package io.github.information89.solstice

import io.github.information89.solstice.ui.selectedShape
import io.github.information89.solstice.ui.selection
import org.junit.Assert.assertEquals
import org.junit.Test

class ToolbarTest {
    private val starts = intArrayOf(8, 60, 200)
    private val widths = intArrayOf(48, 136, 48)

    @Test fun theShapeFollowsThePagesAndStaysOnATab() {
        assertEquals(8f to 48f, selectedShape(0f, starts, widths))
        assertEquals(34f to 92f, selectedShape(.5f, starts, widths))
        assertEquals(60f to 136f, selectedShape(1f, starts, widths))
        assertEquals(130f to 92f, selectedShape(1.5f, starts, widths))
        // Pulling past the first or last page.
        assertEquals(8f to 48f, selectedShape(-.2f, starts, widths))
        assertEquals(200f to 48f, selectedShape(2.3f, starts, widths))
    }

    @Test fun twoTabsShareTheSelectionDuringASwipe() {
        assertEquals(listOf(.75f, .25f, 0f), (0..2).map { selection(.25f, it) })
        assertEquals(listOf(0f, 0f, 1f), (0..2).map { selection(2f, it) })
    }
}
