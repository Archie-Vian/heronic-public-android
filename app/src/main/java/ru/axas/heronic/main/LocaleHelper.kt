package ru.axas.heronic.main

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    val languages = listOf(
        "English" to "en",
        "Русский" to "ru",
        "Deutsch" to "de",
        "中文" to "zh"
    )

    fun Context.setAppLocale(language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = Configuration(resources.configuration)
        config.setLocale(locale)

        return createConfigurationContext(config)
    }

    fun saveLanguage(context: Context, language: String) {
        val sharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        sharedPreferences.edit().putString("language", language).apply()
    }

    fun getSavedLanguage(context: Context): String {
        val sharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        return sharedPreferences.getString("language", Locale.getDefault().language) ?: "en"
    }
}