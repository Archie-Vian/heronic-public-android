package ru.axas.heronic.ui.theme

import android.app.Activity
import android.os.Build
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = White,
    onPrimary = Black,
    secondary = PinkCTA,
    onSecondary = Grey,
    surface = PinkCTA,
    surfaceVariant = PinkCTATwenty,
    onSurface = GreyDarker

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)


@Composable
fun HeronicTheme(
    colors: ColorsScheme = LightPalette,
    typography: TypographyScheme = HeronicTypography.Typography,
    shape: ShapeScheme = HeronicShapes.Shapes,
    content: @Composable () -> Unit
) {

//    var globalData by rememberState { GlobalDada.value ?: DataSingleLive() }
//    GlobalDataObserver { globalData = it }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }


    CompositionLocalProvider(
        LocalColors provides colors,
        LocalTypography provides typography,
        LocalShape provides shape,
//        LocalGlobalData provides globalData,
        content = content
    )
}