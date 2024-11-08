package ru.axas.heronic.ui.theme

import androidx.compose.ui.graphics.Color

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

val pinkLight100 = Color(0xFFEF3779)
val pinkDark100 = Color(0xFFCE3C6D)

val pinkLight20 = pinkLight100.copy(0.2f)
val pinkDark20 = pinkDark100.copy(0.2f)

val pinkLight50 = pinkLight100.copy(0.5f)
val pinkDark50 = pinkDark100.copy(0.5 f)

val purpleLight = Color(0xFFA57DE7)
val purpleDark = Color(0xFFA57DE7)

val textPrimaryLight = Color(0xFF000000)
val textPrimaryDark = Color(0xFFD4EAFF)

val textSecondaryLight = Color(0xFF707070)
val textSecondaryDark = Color(0xFF9BAEB4)

val textFieldLight = Color(0xFFF6F6F6)
val textFieldDark = Color(0xFF40495F)

val backgroundPrimaryLight = Color(0xFFFFFFFF)
val backgroundPrimaryDark = Color(0xFF373F45)

val backgroundSecondaryLight = Color(0xFFF8F8FB)
val backgroundSecondaryDark = Color(0xFF40495F)

val buttonTextEnabledLight = Color(0xFFFFFFFF)
val buttonTextEnabledDark = Color(0xFFFFFFFF)

val buttonTextDisabledLight = Color(0xFF707070)
val buttonTextDisabledDark = Color(0xFF707070)

val meetingCardIconBackground = Color(0xFF000000).copy(0.4f)

val topIconBackgroundLight = Color(0xFF000000).copy(0.05f)
val topIconBackgroundDark = Color(0xFF343C41)

val topIconTintLight = Color(0xFF000000)
val topIconTintDark  = Color(0xFFD4EAFF)

val deleteIconBackgroundLight = Color(0xFFF0F0F0)
val deleteIconBackgroundDark = Color(0xFF373F45)

val deleteIconTintLight = Color(0xFF707070)
val deleteIconTintDark = Color(0xFF9BAEB4)

val bottomIconTintSelectedLight = pinkLight100
val bottomIconTintSelectedDark = pinkDark100

val bottomIconTintUnselectedLight = Color(0xFFA4AFBB)
val bottomIconTintUnselectedDark = Color(0xFF9BAEB4)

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
    textField = textFieldLight,
    notificationsBackground = NotificationsBackground,
    calendarGrey = CalendarGrey,
    profileTabsBackground = ProfileTabsBackground,
    topBarIconBackground = TopBarIconBackground,
    memberNameColor = MemberNameColor,
    memberDescriptionColor = MemberDescriptionColor
)

val DarkPalette = ColorsScheme(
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
    textField = textFieldDark,
    notificationsBackground = NotificationsBackground,
    calendarGrey = CalendarGrey,
    profileTabsBackground = ProfileTabsBackground,
    topBarIconBackground = TopBarIconBackground,
    memberNameColor = MemberNameColor,
    memberDescriptionColor = MemberDescriptionColor
)