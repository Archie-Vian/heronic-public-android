package ru.axas.heronic.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

val PinkCTA = Color(0xFFEF3779)
val PinkCTATwenty = Color(0x33EF3779)
val Black = Color(0xFF000000)
val White = Color(0xFFFFFFFF)
val Grey = Color(0xFF707070)
val GreyDarker = Color(0xFF6B717B)
val LightGrey = Color(0xFFA4AFBB)
val GreyNotification = Color(0xFFACACAC)
val Red100 = Color(0xFFFF4F50)
val RedCaption = Color(0xFFC92626)
val BorderWhite = Color(0xFFE8E8E8)
val AboutDevGrey = Color(0xFF9F9F9F)
val CalendarBorderWhite = Color(0xFFD1D7DF)
val CalendarDatePurple = Color(0xFFA57DE7)
val SwitchBackColor = Color(0xFFDEE0E3)
val TextFieldColor = Color(0xFFF6F6F6)
val NotificationsBackground = Color(0xFFF8F8FB)
val CalendarGrey = Color(0xFFF0F0F0)
val ProfileTabsBackground = Color(0xFFF2F2F8)
val TopBarIconBackground = Black.copy(0.05f)
val MemberNameColor = Color(0xFF453D55)
val MemberDescriptionColor = Color(0xFF8077A6)

val LightPalette = ColorsScheme(
    primary = White,
    onPrimary = Black,
    primaryVariant = GreyDarker,
    onPrimaryVariant = Grey,
    secondary = PinkCTA,
    secondaryVariant = PinkCTATwenty,
    attentionContent = Red100,
    lightGrey = LightGrey,
    greyNotification = GreyNotification,
    captionRed = RedCaption,
    textFieldColor = TextFieldColor,
    notificationsBackground = NotificationsBackground,
    calendarGrey = CalendarGrey,
    profileTabsBackground = ProfileTabsBackground,
    topBarIconBackground = TopBarIconBackground,
    memberNameColor = MemberNameColor,
    memberDescriptionColor = MemberDescriptionColor
)