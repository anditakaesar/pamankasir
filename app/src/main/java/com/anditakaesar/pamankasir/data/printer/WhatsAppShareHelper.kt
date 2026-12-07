package com.anditakaesar.pamankasir.data.printer

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import com.anditakaesar.pamankasir.R

private const val WHATSAPP_PREFS = "paman_kasir_whatsapp_prefs"
private const val KEY_EXTRA_INFO = "extra_info"
private const val KEY_PREFERRED_APP = "preferred_app"

enum class WhatsAppApp(
    val packageName: String?,
    val label: String,
    @param:StringRes val labelRes: Int,
) {
    ASK(null, "Ask when both installed", R.string.whatsapp_app_ask),
    WHATSAPP("com.whatsapp", "WhatsApp", R.string.whatsapp_app_standard),
    WHATSAPP_BUSINESS("com.whatsapp.w4b", "WhatsApp Business", R.string.whatsapp_app_business),
    ;

    fun localizedLabel(context: Context): String = context.getString(labelRes)

    companion object {
        fun fromStorageKey(key: String?): WhatsAppApp =
            entries.firstOrNull { it.name == key } ?: ASK
    }
}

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

fun loadPreferredWhatsAppApp(context: Context): WhatsAppApp =
    WhatsAppApp.fromStorageKey(
        context.getSharedPreferences(WHATSAPP_PREFS, Context.MODE_PRIVATE)
            .getString(KEY_PREFERRED_APP, WhatsAppApp.ASK.name),
    )

fun savePreferredWhatsAppApp(context: Context, app: WhatsAppApp) {
    context.getSharedPreferences(WHATSAPP_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_PREFERRED_APP, app.name)
        .apply()
}

fun getInstalledWhatsAppApps(context: Context): List<WhatsAppApp> {
    val pm = context.packageManager
    val probeIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
    }
    return listOf(WhatsAppApp.WHATSAPP, WhatsAppApp.WHATSAPP_BUSINESS).filter { app ->
        val pkg = app.packageName ?: return@filter false
        Intent(probeIntent).setPackage(pkg).resolveActivity(pm) != null
    }
}

internal fun resolveWhatsAppPackageOrder(preferred: WhatsAppApp): List<String> =
    when (preferred) {
        WhatsAppApp.WHATSAPP_BUSINESS -> listOf(
            WhatsAppApp.WHATSAPP_BUSINESS.packageName!!,
            WhatsAppApp.WHATSAPP.packageName!!,
        )
        WhatsAppApp.WHATSAPP,
        WhatsAppApp.ASK,
        -> listOf(
            WhatsAppApp.WHATSAPP.packageName!!,
            WhatsAppApp.WHATSAPP_BUSINESS.packageName!!,
        )
    }

fun shareReceiptViaWhatsApp(
    context: Context,
    receipt: ReceiptData,
    targetApp: WhatsAppApp? = null,
) {
    val template = loadWhatsAppTemplate(context)
    val message = ReceiptFormatter.formatWhatsAppText(
        receipt = receipt,
        extraInfo = template,
        labels = ReceiptLabels.fromContext(context),
    )
    val baseIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }

    val preferred = targetApp ?: loadPreferredWhatsAppApp(context)
    for (pkg in resolveWhatsAppPackageOrder(preferred)) {
        try {
            val targeted = Intent(baseIntent).setPackage(pkg)
            context.startActivity(targeted)
            return
        } catch (_: ActivityNotFoundException) {
            // Try next WhatsApp package or fall back to system chooser.
        }
    }

    val chooser = Intent.createChooser(baseIntent, context.getString(R.string.whatsapp_chooser_title))
    context.startActivity(chooser)
}
