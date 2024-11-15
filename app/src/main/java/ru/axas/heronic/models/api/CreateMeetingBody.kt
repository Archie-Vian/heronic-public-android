package ru.axas.heronic.models.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class CreateMeetingBody(
    val name: String,
    val description: String,
    @SerializedName("startDt")
    val startDate: String,
    @SerializedName("endDt")
    val endDate: String,
    val latitude: Double,
    val longitude: Double,
    val place: String,
    val isValidated: Boolean = false,
    val isClosed: Boolean = false,
    val fee: Int? = null,
    val maxParticipants: Int = 0,
    val senseTags: List<String>,
    val invitations: List<String> = emptyList(),
    val coverId: String = "",
    val promoId: String = ""
) {
    companion object {
        val mock = CreateMeetingBody(
            name = "За получкой",
            description = "Как хорошо иметь стабильный доход!",
            startDate = "28.10.2024 12:30:00 +01:00",
            endDate = "28.10.2024 15:30:00 +01:00",
            latitude = 60.0463354,
            longitude = 30.3805301,
            place = "Санкт-петербург, Новое Девяткино, ул. Главная, напротив входа Дикси",
            senseTags = listOf("DNSRS", "PRTY"),
            fee = 331,
            maxParticipants = 12
        )
    }
}