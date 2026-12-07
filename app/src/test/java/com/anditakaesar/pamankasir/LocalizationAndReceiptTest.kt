package com.anditakaesar.pamankasir

import com.anditakaesar.pamankasir.data.printer.ReceiptChargeLine
import com.anditakaesar.pamankasir.data.printer.ReceiptData
import com.anditakaesar.pamankasir.data.printer.ReceiptFormatter
import com.anditakaesar.pamankasir.data.printer.ReceiptLabels
import com.anditakaesar.pamankasir.data.printer.ReceiptLineItem
import com.anditakaesar.pamankasir.ui.state.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalizationAndReceiptTest {

    @Test
    fun appLanguageDefaultsToIndonesianAndParsesTags() {
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromTag(null))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromTag("id"))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromTag("id-ID"))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromTag("in"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("en"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("en-US"))
    }

    @Test
    fun formatsIndonesianReceiptAndWhatsAppTextWithLocalizedLabels() {
        val receipt = ReceiptData(
            storeName = "Kopi & Co.",
            orderDate = "2026-12-07 13:50",
            orderNumber = "#ORD-101",
            customerName = "Budi",
            note = "Es sedikit",
            statusLabel = "BELUM LUNAS",
            subtotalIdr = 50_000,
            discountIdr = 5_000,
            charges = listOf(ReceiptChargeLine("Pajak (10%)", 4_500)),
            items = listOf(ReceiptLineItem("Es Kopi Susu", 2, 50_000, note = "Gula aren")),
            grandTotalIdr = 49_500,
        )
        val idLabels = ReceiptLabels(
            customer = "Pelanggan",
            note = "Catatan",
            subtotal = "Subtotal",
            discount = "Diskon",
            grandTotal = "Total Akhir",
            total = "Total",
            orderPrefix = "Pesanan",
            thankYou = "Terima kasih!",
            footerBrand = "oleh PamanKasir",
        )

        val receiptText = ReceiptFormatter.formatReceiptText(receipt, idLabels)
        assertTrue(receiptText.contains("*** BELUM LUNAS ***"))
        assertTrue(receiptText.contains("Pelanggan: Budi"))
        assertTrue(receiptText.contains("Catatan: Es sedikit"))
        assertTrue(receiptText.contains("  Catatan: Gula aren"))
        assertTrue(receiptText.contains("Diskon:"))
        assertTrue(receiptText.contains("Total Akhir:"))
        assertTrue(receiptText.contains("Terima kasih!"))
        assertTrue(receiptText.contains("oleh PamanKasir"))

        val waText = ReceiptFormatter.formatWhatsAppText(receipt, extraInfo = null, labels = idLabels)
        assertTrue(waText.contains("*Pesanan #ORD-101* (BELUM LUNAS)"))
        assertTrue(waText.contains("Pelanggan: Budi"))
        assertTrue(waText.contains("Diskon: -Rp 5.000"))
        assertTrue(waText.contains("Terima kasih!"))
    }
}
