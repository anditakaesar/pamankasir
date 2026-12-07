package com.anditakaesar.pamankasir.ui.state

import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import java.util.Locale

private const val LOCALE_PREFS = "paman_kasir_locale_prefs"
private const val KEY_APP_LANGUAGE = "app_language"

enum class AppLanguage(
    val tag: String,
    val displayName: String,
) {
    INDONESIAN("in", "Bahasa Indonesia"),
    ENGLISH("en", "English"),
    ;

    fun toLocale(): Locale = when (this) {
        INDONESIAN -> Locale.Builder().setLanguage("in").build()
        ENGLISH -> Locale.ENGLISH
    }

    companion object {
        fun fromTag(tag: String?): AppLanguage = when {
            tag == null -> INDONESIAN
            tag.equals("en", ignoreCase = true) || tag.startsWith("en-", ignoreCase = true) -> ENGLISH
            else -> INDONESIAN
        }
    }
}

fun loadAppLanguage(context: Context): AppLanguage {
    val saved = context.getSharedPreferences(LOCALE_PREFS, Context.MODE_PRIVATE)
        .getString(KEY_APP_LANGUAGE, null)
    return AppLanguage.fromTag(saved)
}

fun saveAppLanguage(context: Context, language: AppLanguage) {
    context.getSharedPreferences(LOCALE_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_APP_LANGUAGE, language.tag)
        .apply()
}

fun Context.withAppLocale(language: AppLanguage): Context {
    val locale = language.toLocale()
    Locale.setDefault(locale)
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    config.setLocales(LocaleList(locale))
    config.setLayoutDirection(locale)
    return createConfigurationContext(config)
}

/**
 * Wraps [this] context (e.g., an Activity) so it retains its base context identity for
 * Activity-scoped lookups (such as ActivityResultRegistryOwner and startActivity) while
 * serving localized [Resources] and [AssetManager] for [language].
 */
fun Context.wrapWithAppLocale(language: AppLanguage): Context {
    val localized = withAppLocale(language)
    return object : ContextWrapper(this) {
        override fun getResources(): Resources = localized.resources
        override fun getAssets(): AssetManager = localized.assets
    }
}
