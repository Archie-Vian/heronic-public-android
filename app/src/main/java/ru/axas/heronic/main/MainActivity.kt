package ru.axas.heronic.main

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import dagger.hilt.android.AndroidEntryPoint
import ru.axas.heronic.main.LocaleHelper.setAppLocale
import ru.axas.heronic.ui.theme.AppTheme
import java.util.Locale

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        LocalDensity.current.density,
                        1.1f
                    )
                ) {
                    NavGraph()
                }
            }
        }
    }
    override fun attachBaseContext(newBase: Context?) {
        val language = LocaleHelper.getSavedLanguage(newBase!!)
        val context = newBase.setAppLocale(language)
        super.attachBaseContext(context)
    }

    fun changeLanguage(language: String) {
        LocaleHelper.saveLanguage(this, language)
        val configuration = resources.configuration
        configuration.setLocale(Locale(language))
        Handler(Looper.getMainLooper()).postDelayed({
            resources.updateConfiguration(configuration, resources.displayMetrics)
        }, 500)
    }
}

