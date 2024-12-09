package ru.axas.heronic.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun HeronicTheme(
    colors: ColorScheme = if (isSystemInDarkTheme()) DarkColorSchemeImpl else LightColorSchemeImpl,
    typography: TypographyScheme = TypographySchemeImpl,
    shape: ShapeScheme = ShapeSchemeImpl,
    content: @Composable () -> Unit
) {
//    var globalData by rememberState { GlobalDada.value ?: DataSingleLive() }
//    GlobalDataObserver { globalData = it }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.backgroundPrimary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    CompositionLocalProvider(
        LocalColor provides colors,
        LocalTypography provides typography,
        LocalShape provides shape,
//        LocalGlobalData provides globalData,
        content = content
    )
}