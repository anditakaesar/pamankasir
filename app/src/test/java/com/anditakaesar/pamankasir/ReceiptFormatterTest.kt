package com.anditakaesar.pamankasir

import com.anditakaesar.pamankasir.data.printer.ReceiptData
import com.anditakaesar.pamankasir.data.printer.ReceiptFormatter
import com.anditakaesar.pamankasir.data.printer.ReceiptLineItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReceiptFormatterTest {

    @Test
    fun formats32ColumnReceiptWithCustomerNotesAndVariants() {
        val receipt = ReceiptData(
            storeName = "Kopi & Co.",
            orderDate = "2026-12-06 06:48",
            orderNumber = "#ORD-018",
            customerName = "Alex",
            note = "Less ice, extra shot",
            items = listOf(
                ReceiptLineItem("Iced Oat Latte", 2, 70_000, "Regular • Oat Milk • Normal"),
                ReceiptLineItem("Espresso", 1, 25_000, null),
            ),
            grandTotalIdr = 95_000,
        )

        val text = ReceiptFormatter.formatReceiptText(receipt)
        val lines = text.trimEnd().lines()

        assertEquals("Kopi & Co.", lines[0])
        assertEquals("2026-12-06 06:48 | #ORD-018", lines[1])
        assertEquals("Customer: Alex", lines[2])
        assertEquals("Note: Less ice, extra shot", lines[3])
        assertEquals("-".repeat(32), lines[4])
        assertEquals(32, lines[5].length)
        assertTrue(lines[5].startsWith("Iced Oat Latte x2"))
        assertTrue(lines[5].endsWith("Rp 70.000"))
        assertEquals("  Regular , Oat Milk , Normal", lines[6])
        assertEquals(32, lines[7].length)
        assertEquals(32, lines[9].length)
        assertTrue(lines[9].startsWith("Grand Total:"))
        assertTrue(lines[9].endsWith("Rp 95.000"))
    }

    @Test
    fun omitsBlankCustomerNoteAndVariants() {
        val receipt = ReceiptData(
            storeName = "Kopi & Co.",
            orderDate = "2026-12-06 06:48",
            orderNumber = "#ORD-019",
            customerName = "   ",
            note = null,
            items = listOf(ReceiptLineItem("Butter Croissant", 1, 28_000, "")),
            grandTotalIdr = 28_000,
        )

        val text = ReceiptFormatter.formatReceiptText(receipt)
        assertFalse(text.contains("Customer:"))
        assertFalse(text.contains("Note:"))
        assertEquals(6, text.trimEnd().lines().size)
    }
}
