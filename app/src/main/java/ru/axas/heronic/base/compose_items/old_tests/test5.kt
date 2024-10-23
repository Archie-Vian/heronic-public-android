package ru.axas.heronic.base.compose_items.old_tests

import java.text.SimpleDateFormat
import java.util.*

fun Long.toFormattedDateString(): String {
    // Устанавливаем формат вывода: день.месяц.год часы:минуты:секунды смещение от UTC
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm:ss XXX", Locale.getDefault())
    // Создаем объект Date на основе времени в миллисекундах
    val date = Date(this)
    // Возвращаем строку в нужном формате
    return dateFormat.format(date)
}

fun main() {
    val millisDate = 1729890000000L
    val millisTime = 1729687114L
    val millis = millisDate + millisTime % (60 * 60 * 24) * 1000
    println(Date(millis))
}