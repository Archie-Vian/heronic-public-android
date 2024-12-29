package ru.axas.heronic.ui.theme

import androidx.compose.ui.graphics.Color

//val PinkCTA = Color(0xFFEF3779)
//val PinkCTATwenty = Color(0x33EF3779)
//val Black = Color(0xFF000000)
//val White = Color(0xFFFFFFFF)
//val Grey = Color(0xFF707070)
//val GreyDarker = Color(0xFF6B717B)
//val LightGrey = Color(0xFFA4AFBB)
//val GreyNotification = Color(0xFFACACAC)
//val Red100 = Color(0xFFFF4F50)
//val RedCaption = Color(0xFFC92626)
//val BorderWhite = Color(0xFFE8E8E8)
//val AboutDevGrey = Color(0xFF9F9F9F)
//val CalendarBorderWhite = Color(0xFFD1D7DF)
//val CalendarDatePurple = Color(0xFFA57DE7)
//val SwitchBackColor = Color(0xFFDEE0E3)
//val NotificationsBackground = Color(0xFFF8F8FB)
//val CalendarGrey = Color(0xFFF0F0F0)
//val ProfileTabsBackground = Color(0xFFF2F2F8)
//val TopBarIconBackground = Black.copy(0.05f)
//val MemberNameColor = Color(0xFF453D55)
//val MemberDescriptionColor = Color(0xFF8077A6)

val pinkLight100 = Color(0xFFEF3779)
val pinkDark100 = Color(0xFFEF3779)
//val pinkDark100 = Color(0xFFCE3C6D)

val pinkLight20 = pinkLight100.copy(0.2f)
val pinkDark20 = pinkDark100.copy(0.2f)
//val pinkDark20 = pinkDark100.copy(0.2f)

val pinkLight50 = pinkLight100.copy(0.5f)
val pinkDark50 = pinkDark100.copy(0.5f)
//val pinkDark50 = pinkDark100.copy(0.5f)

val purpleLight = Color(0xFFA57DE7)
val purpleDark = Color(0xFFA57DE7)

val green = Color(0xFF32EAAA)

val textPrimaryLight = Color(0xFF000000)
val textPrimaryDark = Color(0xFFFFFFFF)
//val textPrimaryDark = Color(0xFFD4EAFF)

val textSecondaryLight = Color(0xFF707070)
val textSecondaryDark = Color(0xFF9BAEB4)

val textFieldLight = Color(0xFFF6F6F6)
val textFieldDark = Color(0xFF40495F)

val backgroundPrimaryLight = Color(0xFFFFFFFF)
val backgroundPrimaryDark = Color(0xFF1F1F1F)

val backgroundSecondaryLight = Color(0xFFF7F7F7)
val backgroundSecondaryDark = Color(0xFF282828)

val backgroundTertiaryLight =
    Color(0xFFEBEBEB) // TODO потом попробовать заменить этим цветом topBackgroundIcon
val backgroundTertiaryDark = Color(0xFF404040)

val transparentBackgroundPrimaryLight = Color(0xFFFFFFFF).copy(0f)
val transparentBackgroundPrimaryDark = Color(0xFF373F45).copy(0f)

val transparentBackgroundSecondaryLight = Color(0xFFF8F8FB).copy(0f)
val transparentBackgroundSecondaryDark = Color(0xFF40495F).copy(0f)

val onPinkLight100 = Color(0xFFFFFFFF)
val onPinkDark100 = Color(0xFFFFFFFF)

val onPinkLight20 = Color(0xFF707070)
val onPinkDark20 = Color(0xFF707070)

val meetingCardIconBackgroundLight = Color(0xFF000000).copy(0.4f)
val meetingCardIconBackgroundDark = Color(0xFF000000).copy(0.4f)

val topIconBackgroundLight = Color(0xFFF0F0F0)

//val topIconBackgroundLight = Color(0xFF000000).copy(0.05f)
val topIconBackgroundDark = Color(0xFF343C41)

val topIconTintLight = Color(0xFF000000)
val topIconTintDark = Color(0xFFFFFFFF)
//val topIconTintDark = Color(0xFFD4EAFF)

val transparentTopIconBackgroundLight = Color(0xFFFFFFFF).copy(0.59f)
val transparentTopIconBackgroundDark = Color(0xFFFFFFFF).copy(0.59f)

val transparentTopIconTintLight = Color(0xFF000000).copy(0.7f)
val transparentTopIconTintDark = Color(0xFF000000).copy(0.7f)

val deleteIconBackgroundLight = Color(0xFFF0F0F0)
val deleteIconBackgroundDark = Color(0xFF373F45)

val deleteIconTintLight = Color(0xFF707070)
val deleteIconTintDark = Color(0xFFFFFFFF)
//val deleteIconTintDark = Color(0xFFD4EAFF)

val bottomIconTintSelectedLight = pinkLight100
val bottomIconTintSelectedDark = pinkDark100

val bottomIconTintUnselectedLight = Color(0xFFA4AFBB)
val bottomIconTintUnselectedDark = Color(0xFF9BAEB4)

val attentionRed = Color(0xFFFF4F50)
val captionRed = Color(0xFFC92626)

//val topCalendarUnselectedLight = Color(0xFFF0F0F0)
//val topCalendarUnselectedDark = Color(0xFFF0F0F0)

//val OldPalette = ColorsScheme(
//    primary = White,
//    onPrimary = Black,
//    primaryVariant = GreyDarker,
//    onPrimaryVariant = Grey,
//    secondary = PinkCTA,
//    secondaryVariant = PinkCTATwenty,
//    attentionContent = Red100,
//    lightGrey = LightGrey,
//    greyNotification = GreyNotification,
//    captionRed = RedCaption,
//    notificationsBackground = NotificationsBackground,
//    calendarGrey = CalendarGrey,
//    profileTabsBackground = ProfileTabsBackground,
//    topBarIconBackground = TopBarIconBackground,
//    memberNameColor = MemberNameColor,
//    memberDescriptionColor = MemberDescriptionColor,
//)

val LightColorSchemeImpl = ColorScheme(
    pink100 = pinkLight100,
    pink20 = pinkLight20,
    pink50 = pinkLight50,
    purple = purpleLight,
    green = green,
    textPrimary = textPrimaryLight,
    textSecondary = textSecondaryLight,
    textField = textFieldLight,
    backgroundPrimary = backgroundPrimaryLight,
    backgroundSecondary = backgroundSecondaryLight,
    backgroundTertiary = backgroundTertiaryLight,
    transparentBackgroundPrimary = transparentBackgroundPrimaryLight,
    transparentBackgroundSecondary = transparentBackgroundSecondaryLight,
    onPink100 = onPinkLight100,
    onPink20 = onPinkLight20,
    meetingCardIconBackground = meetingCardIconBackgroundLight,
    topIconBackground = topIconBackgroundLight,
    topIconTint = topIconTintLight,
    transparentTopIconBackground = transparentTopIconBackgroundLight,
    transparentTopIconTint = transparentTopIconTintLight,
    deleteIconBackground = deleteIconBackgroundLight,
    deleteIconTint = deleteIconTintLight,
    bottomIconTintSelected = bottomIconTintSelectedLight,
    bottomIconTintUnselected = bottomIconTintUnselectedLight,
    attentionRed = attentionRed,
    captionRed = captionRed
)

val DarkColorSchemeImpl = ColorScheme(
    pink100 = pinkDark100,
    pink20 = pinkDark20,
    pink50 = pinkDark50,
    purple = purpleDark,
    green = green,
    textPrimary = textPrimaryDark,
    textSecondary = textSecondaryDark,
    textField = textFieldDark,
    backgroundPrimary = backgroundPrimaryDark,
    backgroundSecondary = backgroundSecondaryDark,
    backgroundTertiary = backgroundTertiaryDark,
    transparentBackgroundPrimary = transparentBackgroundPrimaryDark,
    transparentBackgroundSecondary = transparentBackgroundSecondaryDark,
    onPink100 = onPinkDark100,
    onPink20 = onPinkDark20,
    meetingCardIconBackground = meetingCardIconBackgroundDark,
    topIconBackground = topIconBackgroundDark,
    topIconTint = topIconTintDark,
    transparentTopIconBackground = transparentTopIconBackgroundDark,
    transparentTopIconTint = transparentTopIconTintDark,
    deleteIconBackground = deleteIconBackgroundDark,
    deleteIconTint = deleteIconTintDark,
    bottomIconTintSelected = bottomIconTintSelectedDark,
    bottomIconTintUnselected = bottomIconTintUnselectedDark,
    attentionRed = attentionRed,
    captionRed = captionRed
)