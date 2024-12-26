package ru.axas.heronic.base.extensions

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.Locale
import kotlin.math.abs

fun TextFieldValue.getFormattedNumberRu(): TextFieldValue {
    var answer = text.onlyDigit()
    val lengthChange = text.length - answer.length
    var rangeStart = selection.start
    var rangeEnd = selection.end
    var outF = ""

    return try {
        if (answer.isNotEmpty() && ('7' == answer[0] || '8' == answer[0] || '9' == answer[0]) && answer.length < 12) {
            if (answer[0] == '9') answer = "7$answer"
            if (answer[0] == '8') answer = "7${answer.substring(1)}"
            outF += "+${answer[0]}"
            if (answer.length > 1) outF += " (" + answer.substring(1, 4.coerceAtMost(answer.length))
            if (answer.length >= 5) outF += ") " + answer.substring(
                4,
                7.coerceAtMost(answer.length)
            )
            if (answer.length >= 8) outF += "-" + answer.substring(7, 9.coerceAtMost(answer.length))
            if (answer.length >= 10) outF += "-" + answer.substring(9, answer.length)
        } else if (answer.isNotEmpty()) {
            outF += "+$answer"
        }
        when {
            lengthChange == 0 || (lengthChange == 1 && rangeStart == 12) -> {
                rangeStart += outF.length
                rangeEnd += outF.length
            }

            lengthChange == 1 && rangeStart == 3 -> {
                rangeStart += outF.length
                rangeEnd += outF.length
            }

            selection.end == text.length -> {
                rangeStart += lengthChange
                rangeEnd += lengthChange
            }
        }
        TextFieldValue(text = outF, selection = TextRange(rangeStart, rangeEnd), this.composition)
    } catch (e: Exception) {
        this
    }
}

fun String.onlyDigit() = Regex("[^0-9]").replace(this, "")

val LocaleRu = Locale("ru", "RU")

fun Date.toTimeStringForeFile(): String =
    SimpleDateFormat("yyyyMMdd_HHmmss", LocaleRu).format(this)

fun Long.toTimeStringForeFile(): String =
    SimpleDateFormat("yyyyMMdd_HHmmss", LocaleRu).format(this)

fun Long.getYear(): Int = SimpleDateFormat("yyyy", LocaleRu).format(this).toIntOrNull() ?: 0
fun Long.getMonth(): Int = SimpleDateFormat("MM", LocaleRu).format(this).toIntOrNull() ?: 0
fun Long.getDay(): Int = SimpleDateFormat("dd", LocaleRu).format(this).toIntOrNull() ?: 0
fun LocalDate.dateToMillis(): Long =
    this.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun Long.toDateString(): String = SimpleDateFormat("dd.MM.yyyy", LocaleRu).format(this)
fun Long.toTimeString(): String = SimpleDateFormat("HH:mm", LocaleRu).format(this)
fun Long.unixToDateTimeString(): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", LocaleRu).format(this)

fun Long.toDateWithGmtString(): String {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm:ss XXX", LocaleRu)
    val date = Date(this)
    return dateFormat.format(date)
}

fun Long.unixToTimeString(): String = SimpleDateFormat("HH:mm", LocaleRu).format(Date(this * 1000))
fun Int.unixToDateString(): String = SimpleDateFormat("dd.MM.yyyy", LocaleRu).format(this * 1000L)
fun Int.unixToDateTimeString(): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", LocaleRu).format(this * 1000L)

fun Int.unixToTimeString(): String = SimpleDateFormat("HH:mm", LocaleRu).format(this * 1000L)
fun Int.getYear(): Int = SimpleDateFormat("yyyy", LocaleRu).format(this * 1000L).toInt()
fun Int.getMonth(): Int = SimpleDateFormat("MM", LocaleRu).format(this * 1000L).toInt()
fun Int.getDay(): Int = SimpleDateFormat("dd", LocaleRu).format(this * 1000L).toInt()
fun Int.unixToDateMMMMString(): String =
    SimpleDateFormat("MMMM yyyy", LocaleRu).format(this * 1000L)

fun Int.unixToDateDDMMMMString(): String =
    SimpleDateFormat("dd MMMM", LocaleRu).format(this * 1000L)

fun LocalDate.transformToRu(): String = this.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))

fun String.transformToRu(): String = LocalDate
    .parse(this, DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    .transformToRu()

//fun String.transformToRu(): String {
//    return LocalDate
//        .parse(this, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"))
//        .transformToRu()
//}

/**
 * 0L - это значит, что не удалось преобразовать дату
 */
fun String.dateToMillisForMeetingCard(): Long {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy", LocaleRu)
    val date = dateFormat.parse(this)
    return date?.time ?: 0L
}

/**
 * Для получения разницы 2-х дат в днях
 *
 * Даты передаются в миллисекундах
 *
 * -1L - это значит, что время истекло
 */
fun Long.subtractMillis(other: Long): Long {
    // TODO - убрать abs, он нужен пока временно
    val differenceInMillis = abs(this - other)
    if (differenceInMillis < 0L) return -1L
    val differenceInDays = differenceInMillis / (1000 * 60 * 60 * 24)
    return differenceInDays
}

/**
 * Для получения количества минут из формата
 *
 * 15.11.2024 14:30:00
 */
fun String.getMinutesFromDateTime(): Int {
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
    val localDateTime = LocalDateTime.parse(this, formatter)
    return localDateTime.hour * 60 + localDateTime.minute
}

/**
 * Количество дней до даты
 */
fun String.daysUntilNextDate(): Int {
    val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    val currentMillis = LocalDate.now()
    val nextMillis = LocalDate.parse(this, dateFormat)
    return ChronoUnit.DAYS.between(currentMillis, nextMillis).toInt()
}
