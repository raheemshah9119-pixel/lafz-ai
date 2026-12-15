package com.lafzai.app

import org.junit.Assert.assertEquals
import org.junit.Test

class WordNormalizationTest {
    private fun normalize(raw: String): String =
        raw.trim().lowercase().replace(Regex("[^a-z-]"), "")

    @Test
    fun normalizesPunctuationAndCase() {
        assertEquals("revolution", normalize("  Revolution! "))
        assertEquals("resilient", normalize("Resilient."))
    }
}
