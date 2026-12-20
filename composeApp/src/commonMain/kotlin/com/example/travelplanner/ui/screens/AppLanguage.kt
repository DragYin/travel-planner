package com.example.travelplanner.ui.screens

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val tag: String) {
    SYSTEM(""), ENGLISH("en"), VIETNAMESE("vi"),
}

class LanguageSelection(val current: AppLanguage, val select: (AppLanguage) -> Unit)

val LocalLanguageSelection = compositionLocalOf<LanguageSelection> { error("Missing language selection") }
