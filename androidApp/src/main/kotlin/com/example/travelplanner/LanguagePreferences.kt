package com.example.travelplanner

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.core.content.edit
import com.example.travelplanner.ui.screens.AppLanguage

private const val LanguageKey = "app_language"
private val Context.languagePreferences
    get() = getSharedPreferences("language", Context.MODE_PRIVATE)

private fun languageFromTag(tag: String?) =
    AppLanguage.entries.firstOrNull { it.tag == tag } ?: AppLanguage.SYSTEM

internal fun Context.withAppLanguage(): Context {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return this
    val selected = languageFromTag(languagePreferences.getString(LanguageKey, null))
    val locales = if (selected == AppLanguage.SYSTEM) resources.configuration.locales
    else LocaleList.forLanguageTags(selected.tag)

    // Compose resources also consult the process locale, independently of the Activity context.
    if (LocaleList.getDefault() != locales) LocaleList.setDefault(locales)
    if (selected == AppLanguage.SYSTEM) return this
    return createConfigurationContext(Configuration().apply { setLocales(locales) })
}

internal fun Context.selectedLanguage(): AppLanguage {
    val legacy = languageFromTag(languagePreferences.getString(LanguageKey, null))
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return legacy
    val manager = getSystemService(LocaleManager::class.java) ?: return AppLanguage.SYSTEM
    val current = manager.applicationLocales
    if (legacy != AppLanguage.SYSTEM) {
        // On an OS upgrade, respect any explicit choice made in Android Settings.
        if (current.isEmpty) manager.applicationLocales = LocaleList.forLanguageTags(legacy.tag)
        languagePreferences.edit { remove(LanguageKey) }
        if (current.isEmpty) return legacy
    }
    return languageFromTag(current[0]?.language)
}

internal fun Activity.selectLanguage(language: AppLanguage) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getSystemService(LocaleManager::class.java)?.applicationLocales = LocaleList.forLanguageTags(language.tag)
    } else {
        languagePreferences.edit { putString(LanguageKey, language.tag) }
        recreate()
    }
}
