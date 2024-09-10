package ru.axas.heronic.base.extensions

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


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
            if (answer.length >= 5) outF += ") " + answer.substring(4,
                7.coerceAtMost(answer.length))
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

fun String.onlyDigit()= Regex("[^0-9]").replace(this, "")

val LocaleRu = Locale("ru", "RU")

fun Date.toTimeStringForeFile(): String =
    SimpleDateFormat("yyyyMMdd_HHmmss", LocaleRu).format(this)

fun Long.toTimeStringForeFile(): String =
    SimpleDateFormat("yyyyMMdd_HHmmss", LocaleRu).format(this)