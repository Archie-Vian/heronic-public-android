package ru.axas.heronic.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

@Immutable
data class ColorsScheme(
//    val primary: Color,
//    val onPrimary: Color,
//    val primaryVariant: Color,
//    val onPrimaryVariant: Color,
//    val secondary: Color,
//    val secondaryVariant: Color,
//    val attentionContent: Color,
//    val lightGrey: Color,
//    val greyNotification: Color,
//    val captionRed: Color,
//    val notificationsBackground: Color,
//    val calendarGrey: Color,
//    val profileTabsBackground: Color,
//    val topBarIconBackground: Color,
//    val memberNameColor: Color,
//    val memberDescriptionColor: Color,
    val pink100: Color,
    val pink20: Color,
    val pink50: Color,
    val purple: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textField: Color,
    val backgroundPrimary: Color,
    val backgroundSecondary: Color,
    val backgroundTertiary: Color,
    val transparentBackgroundPrimary: Color,
    val transparentBackgroundSecondary: Color,
    val onPink100: Color,
    val onPink20: Color,
    val meetingCardIconBackground: Color,
    val topIconBackground: Color,
    val topIconTint: Color,
    val transparentTopIconBackground: Color,
    val transparentTopIconTint: Color,
    val deleteIconBackground: Color,
    val deleteIconTint: Color,
    val bottomIconTintSelected: Color,
    val bottomIconTintUnselected: Color,
    val attentionRed: Color,
    val captionRed: Color
)

@Immutable
data class ShapeScheme(
    val smallTop: CornerBasedShape,
    val smallAll: CornerBasedShape,
    val smallRight: CornerBasedShape,
    val mediumTop: CornerBasedShape,
    val mediumBottom: CornerBasedShape,
    val mediumLeft: CornerBasedShape,
    val mediumRight: CornerBasedShape,
    val mediumAll: CornerBasedShape,
    val largeAll: CornerBasedShape,
    val mapControlsAll: CornerBasedShape
)

@Immutable
data class TypographyScheme(
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val titleSmall: TextStyle,
    val titleSmall2: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val button: TextStyle,
    val caption: TextStyle,
    val caption2: TextStyle,
    val caption3: TextStyle,
    val span: TextStyle,
    val calendarDateNumber: TextStyle,
    val calendarDateName: TextStyle
)

val LocalColors = staticCompositionLocalOf { LightPalette }
val LocalTypography = staticCompositionLocalOf { HeronicTypography.Typography }
val LocalShape = staticCompositionLocalOf { HeronicShapes.Shapes }

object ThemeHeronic {
    val colors: ColorsScheme
        @Composable
        get() = LocalColors.current
    val typography: TypographyScheme
        @Composable
        get() = LocalTypography.current
    val shape: ShapeScheme
        @Composable
        get() = LocalShape.current
}