package com.anditakaesar.pamankasir

import com.anditakaesar.pamankasir.data.printer.WhatsAppApp
import com.anditakaesar.pamankasir.data.printer.resolveWhatsAppPackageOrder
import org.junit.Assert.assertEquals
import org.junit.Test

class WhatsAppShareHelperTest {

    @Test
    fun resolvePackageOrderPrioritizesWhatsAppBusinessWhenSelected() {
        assertEquals(
            listOf("com.whatsapp.w4b", "com.whatsapp"),
            resolveWhatsAppPackageOrder(WhatsAppApp.WHATSAPP_BUSINESS),
        )
    }

    @Test
    fun resolvePackageOrderPrioritizesRegularWhatsAppWhenSelected() {
        assertEquals(
            listOf("com.whatsapp", "com.whatsapp.w4b"),
            resolveWhatsAppPackageOrder(WhatsAppApp.WHATSAPP),
        )
    }

    @Test
    fun fromStorageKeyFallsBackToAskOnUnknownOrNull() {
        assertEquals(WhatsAppApp.ASK, WhatsAppApp.fromStorageKey(null))
        assertEquals(WhatsAppApp.ASK, WhatsAppApp.fromStorageKey("UNKNOWN"))
        assertEquals(WhatsAppApp.WHATSAPP_BUSINESS, WhatsAppApp.fromStorageKey("WHATSAPP_BUSINESS"))
        assertEquals(WhatsAppApp.WHATSAPP, WhatsAppApp.fromStorageKey("WHATSAPP"))
    }
}
