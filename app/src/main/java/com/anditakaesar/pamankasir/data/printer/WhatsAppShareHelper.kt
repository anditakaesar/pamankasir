package com.anditakaesar.pamankasir.data.printer

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent

private const val WHATSAPP_PREFS = "paman_kasir_whatsapp_prefs"
private const val KEY_EXTRA_INFO = "extra_info"

fun loadWhatsAppTemplate(context: Context): String =
    context.getSharedPreferences(WHATSAPP_PREFS, Context.MODE_PRIVATE)
        .getString(KEY_EXTRA_INFO, "")
        .orEmpty()

fun saveWhatsAppTemplate(context: Context, template: String) {
    context.getSharedPreferences(WHATSAPP_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_EXTRA_INFO, template.trim())
        .apply()
}

fun shareReceiptViaWhatsApp(context: Context, receipt: ReceiptData) {
    val template = loadWhatsAppTemplate(context)
    val message = ReceiptFormatter.formatWhatsAppText(receipt, template)
    val baseIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }

    for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
        try {
            val targeted = Intent(baseIntent).setPackage(pkg)
            context.startActivity(targeted)
            return
        } catch (_: ActivityNotFoundException) {
            // Try next WhatsApp package or fall back to system chooser.
        }
    }

    val chooser = Intent.createChooser(baseIntent, "Share Order via")
    context.startActivity(chooser)
}
