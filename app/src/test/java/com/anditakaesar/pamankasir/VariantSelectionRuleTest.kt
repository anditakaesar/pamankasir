package com.anditakaesar.pamankasir

import com.anditakaesar.pamankasir.data.model.VariantGroupWithOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VariantSelectionRuleTest {
    private fun group(minSelect: Int, maxSelect: Int?) = VariantGroupWithOptions(
        id = 1L,
        storeId = 1L,
        name = "Test",
        minSelect = minSelect,
        maxSelect = maxSelect,
        options = emptyList(),
    )

    @Test
    fun optionalSingleRuleFlagsAndSummary() {
        val g = group(minSelect = 0, maxSelect = 1)
        assertFalse(g.isRequired)
        assertFalse(g.allowMultiple)
        assertEquals("Optional • 0–1", g.selectionRuleSummary())
    }

    @Test
    fun requiredSingleRuleFlagsAndSummary() {
        val g = group(minSelect = 1, maxSelect = 1)
        assertTrue(g.isRequired)
        assertFalse(g.allowMultiple)
        assertEquals("Required • 1", g.selectionRuleSummary())
    }

    @Test
    fun unlimitedMultipleRuleFlagsAndSummary() {
        val g = group(minSelect = 0, maxSelect = null)
        assertFalse(g.isRequired)
        assertTrue(g.allowMultiple)
        assertEquals("Optional • Multiple", g.selectionRuleSummary())
    }

    @Test
    fun definedRangeAndExactCountSummaries() {
        val exact = group(minSelect = 2, maxSelect = 2)
        assertTrue(exact.isRequired)
        assertTrue(exact.allowMultiple)
        assertEquals("Required • Pick 2", exact.selectionRuleSummary())

        val range = group(minSelect = 1, maxSelect = 3)
        assertTrue(range.isRequired)
        assertTrue(range.allowMultiple)
        assertEquals("Pick 1–3", range.selectionRuleSummary())

        val upTo = group(minSelect = 0, maxSelect = 3)
        assertFalse(upTo.isRequired)
        assertTrue(upTo.allowMultiple)
        assertEquals("Optional • Up to 3", upTo.selectionRuleSummary())
    }
}
