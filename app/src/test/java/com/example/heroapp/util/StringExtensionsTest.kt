package com.example.heroapp.util

import org.junit.Assert.assertEquals
import org.junit.Test

class StringExtensionsTest {

    @Test
    fun capitalizeFirst_handlesNormalAndEmptyStrings() {
        assertEquals("Batman", "batman".capitalizeFirst())
        assertEquals("Human", "Human".capitalizeFirst())
        assertEquals("", "".capitalizeFirst())
    }

    @Test
    fun displayOrUnknown_normalizesPlaceholderValues() {
        assertEquals("Unknown", null.displayOrUnknown())
        assertEquals("Unknown", "".displayOrUnknown())
        assertEquals("Unknown", "   ".displayOrUnknown())
        assertEquals("Unknown", "null".displayOrUnknown())
        assertEquals("Unknown", "-".displayOrUnknown())
        assertEquals("Gotham City", " Gotham City ".displayOrUnknown())
    }
}
