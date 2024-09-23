package ru.axas.heronic.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ru.axas.heronic.R

object HeronicTypography {

    val Typography = TypographyScheme(
        titleLarge = TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_medium)),
            fontSize = 24.sp,
            fontWeight = FontWeight.W600),
        titleMedium = TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_medium)),
            fontSize = 20.sp,
            fontWeight = FontWeight.W500),
        titleSmall = TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_medium)),
            fontSize = 16.sp,
            fontWeight = FontWeight.W600),
        titleSmall2 = TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_medium)),
            fontSize = 16.sp,
            fontWeight = FontWeight.W500),
        bodyLarge = TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_regular)),
            fontSize = 16.sp,
            fontWeight = FontWeight.W500),
        bodyMedium = TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_regular)),
            fontSize = 14.sp,
            fontWeight = FontWeight.W400),
        button = TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_bold)),
            fontSize = 14.sp,
            fontWeight = FontWeight.W700),
        caption = TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_regular)),
            fontSize = 12.sp,
            fontWeight = FontWeight.W400),
        caption2 = TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_bold)),
            fontSize = 12.sp,
            fontWeight = FontWeight.W700),
        caption3 = TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_regular)),
            fontSize = 12.sp,
            fontWeight = FontWeight.W500),
        span = TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_regular)),
            fontSize = 13.sp,
            fontWeight = FontWeight.W400),
        calendarDateNumber =  TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_regular)),
            fontSize = 10.sp,
            fontWeight = FontWeight.W300),
        calendarDateName =  TextStyle(
            fontFamily = FontFamily(Font(R.font.roboto_regular)),
            fontSize = 8.sp,
            fontWeight = FontWeight.W200),

    )

}