package com.anditakaesar.pamankasir

import com.anditakaesar.pamankasir.data.printer.ReceiptChargeLine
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

        assertEquals("           Kopi & Co.", lines[0])
        assertEquals("2026-12-06 06:48 | #ORD-018", lines[1])
        assertEquals("Customer: Alex", lines[2])
        assertEquals("Note: Less ice, extra shot", lines[3])
        assertEquals("-".repeat(32), lines[4])
        assertEquals("Iced Oat Latte", lines[5])
        assertEquals(32, lines[6].length)
        assertTrue(lines[6].startsWith("  x2"))
        assertTrue(lines[6].endsWith("Rp 70.000"))
        assertEquals("  Regular , Oat Milk , Normal", lines[7])
        assertEquals("Espresso", lines[8])
        assertEquals(32, lines[9].length)
        assertTrue(lines[9].startsWith("  x1"))
        assertTrue(lines[9].endsWith("Rp 25.000"))
        assertEquals(32, lines[11].length)
        assertTrue(lines[11].startsWith("Grand Total:"))
        assertTrue(lines[11].endsWith("Rp 95.000"))
        assertEquals("", lines[12])
        assertEquals("           Thank you!", lines[13])
        assertEquals("         by PamanKasir", lines[14])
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
        assertEquals(10, text.trimEnd().lines().size)
    }

    @Test
    fun formatsUnsettledPrintPreviewWithAddressPhoneAndItemNotes() {
        val receipt = ReceiptData(
            storeName = "Kopi & Co.",
            storeAddress = "Jl. Senopati No. 45",
            storePhone = "+62 812-3456-7890",
            orderDate = "2026-12-06 08:30",
            orderNumber = "#ORD-020",
            statusLabel = "UNSETTLED",
            items = listOf(
                ReceiptLineItem(
                    name = "Iced Oat Latte",
                    quantity = 1,
                    lineTotalIdr = 35_000,
                    variantSummary = "Regular",
                    note = "Less ice",
                ),
            ),
            grandTotalIdr = 35_000,
        )

        val text = ReceiptFormatter.formatReceiptText(receipt)
        val lines = text.trimEnd().lines()
        assertEquals("           Kopi & Co.", lines[0])
        assertEquals("      Jl. Senopati No. 45", lines[1])
        assertEquals("       +62 812-3456-7890", lines[2])
        assertEquals("       *** UNSETTLED ***", lines[3])
        assertTrue(text.contains("  Note: Less ice"))
        assertEquals("           Thank you!", lines[lines.size - 2])
        assertEquals("         by PamanKasir", lines.last())
    }

    @Test
    fun formatsDiscountAndAdditionalChargesBreakdown() {
        val receipt = ReceiptData(
            storeName = "Kopi & Co.",
            orderDate = "2026-12-06 08:40",
            orderNumber = "#ORD-021",
            subtotalIdr = 100_000,
            discountIdr = 10_000,
            charges = listOf(
                ReceiptChargeLine("Tax (10%)", 10_000),
                ReceiptChargeLine("Packaging Fee", 2_000),
            ),
            items = listOf(
                ReceiptLineItem("Iced Oat Latte", 2, 100_000, null),
            ),
            grandTotalIdr = 102_000,
        )

        val text = ReceiptFormatter.formatReceiptText(receipt)
        assertTrue(text.contains("Subtotal:"))
        assertTrue(text.contains("-Rp 10.000"))
        assertTrue(text.contains("Tax (10%):"))
        assertTrue(text.contains("Packaging Fee:"))
        assertTrue(text.contains("Grand Total:"))
    }

    @Test
    fun formatsWhatsAppMessageWithChargesAndNotes() {
        val receipt = ReceiptData(
            storeName = "Kopi & Co.",
            orderDate = "2026-12-06 12:00",
            orderNumber = "#ORD-022",
            customerName = "Alex",
            statusLabel = "UNSETTLED",
            subtotalIdr = 70_000,
            charges = listOf(ReceiptChargeLine("Ongkir", 15_000)),
            items = listOf(
                ReceiptLineItem(
                    name = "Iced Oat Latte",
                    quantity = 2,
                    lineTotalIdr = 70_000,
                    variantSummary = "Large • Oat Milk",
                    note = "Less ice",
                ),
            ),
            grandTotalIdr = 85_000,
        )

        val wa = ReceiptFormatter.formatWhatsAppText(
            receipt,
            extraInfo = "Transfer BCA 1234567890\na/n Kopi & Co.",
        )
        assertTrue(wa.contains("*Kopi & Co.*"))
        assertTrue(wa.contains("*Order #ORD-022* (UNSETTLED)"))
        assertTrue(wa.contains("Customer: Alex"))
        assertTrue(wa.contains("• 2x Iced Oat Latte — Rp 70.000"))
        assertTrue(wa.contains("  _Large • Oat Milk_"))
        assertTrue(wa.contains("  _Note: Less ice_"))
        assertTrue(wa.contains("Ongkir: Rp 15.000"))
        assertTrue(wa.contains("*Total: Rp 85.000*"))
        assertTrue(wa.contains("Transfer BCA 1234567890\na/n Kopi & Co."))
    }

    @Test
    fun wrapsLongMenuNameVariantsNotesAndChargesWithin32Columns() {
        val receipt = ReceiptData(
            storeName = "Kopi & Co.",
            orderDate = "2026-12-06 18:15",
            orderNumber = "#ORD-023",
            subtotalIdr = 120_000,
            charges = listOf(
                ReceiptChargeLine("Service & Packaging Charge (10%)", 12_000),
            ),
            items = listOf(
                ReceiptLineItem(
                    name = "Signature Matcha Strawberry Cheese Latte",
                    quantity = 2,
                    lineTotalIdr = 120_000,
                    variantSummary = "Extra Large • Oat Milk • Less Sugar • Extra Cheese Foam",
                    note = "Separate ice and pack carefully",
                ),
            ),
            grandTotalIdr = 132_000,
        )

        val text = ReceiptFormatter.formatReceiptText(receipt)
        val lines = text.trimEnd().lines()

        lines.forEach { line ->
            assertTrue("Line exceeds 32 chars: '$line' (${line.length})", line.length <= 32)
        }
        assertTrue(lines.contains("Signature Matcha Strawberry"))
        assertTrue(lines.contains("Cheese Latte"))
        val qtyPriceLine = lines.first { it.startsWith("  x2") }
        assertEquals(32, qtyPriceLine.length)
        assertTrue(qtyPriceLine.endsWith("Rp 120.000"))

        val escPosText = ReceiptFormatter.buildEscPosBytes(receipt).toString(Charsets.US_ASCII)
        assertTrue(escPosText.contains("Signature Matcha Strawberry\nCheese Latte\n"))
        assertTrue(escPosText.contains(qtyPriceLine))
    }
}
