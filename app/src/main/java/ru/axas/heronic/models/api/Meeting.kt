package ru.axas.heronic.models.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.axas.heronic.models.api.sense.Sense

@Serializable
data class CalendarMeeting(
    val id: String,
    val name: String,
    val description: String,
    val currentParticipants: Int,
    val maxParticipants: Int,
    val contactParticipants: Int,
    val isValidated: Boolean,
    val isContribution: Boolean,
    val coverUrl: String,
    @SerialName("promoUrlHLS")
    val promoUrl: String,
    val startDate: String,
    val endDate: String
)

@Serializable
data class Meeting(
    val id: String,
    val name: String,
    val description: String,
    val senseTags: List<Sense>,
    val author: Author,
    val startDate: String,
    val isValidated: Boolean,
    val isContribution: Boolean,
    val maxParticipants: Int,
    val currentParticipants: Int,
    val contactParticipants: Int,
    val latitude: Double,
    val longitude: Double,
    val coverId: String,
    val promoUrl: String
)

@Serializable
data class MeetingDetails(
    val id: String,
    val name: String,
    val description: String,
    val fee: Int,
    val senseTags: List<Sense>,
    val startDate: String,
    val endDate: String,
    val latitude: Double,
    val longitude: Double,
    val place: String,
    val coverUrl: String,
    val participants: List<Author>
)

@Serializable
data class Author(
    val id: String,
    @SerializedName("name")
    val fullName: String,
    @SerializedName("title")
    val status: String,
    val nickname: String,
    @SerializedName("avatarImageId")
    val avatarId: String
)
