package ru.axas.heronic.models.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable
import ru.axas.heronic.models.api.sense.Sense

@Serializable
data class CalendarMeeting(
    val id: String,
    val name: String,
    val description: String,
    val author: Participant,
    val currentParticipants: Int,
    val maxParticipants: Int,
    val contactParticipants: Int,
    val isValidated: Boolean,
    val isContribution: Boolean,
    val senseTags: List<Sense>,
    val coverUrl: String,
    @SerializedName("promoUrlHLS")
    val promoUrl: String,
    val startDate: String,
    val endDate: String,
    @SerializedName("avatarPreviews")
    val avatarPreviewUrls: List<String>
)

@Serializable
data class Meeting(
    val id: String,
    val name: String,
    val description: String,
    val senseTags: List<Sense>,
    val author: Participant,
    val startDate: String,
    val isValidated: Boolean,
    val isContribution: Boolean,
    val maxParticipants: Int,
    val currentParticipants: Int,
    val contactParticipants: Int,
    val latitude: Double,
    val longitude: Double,
    val coverUrl: String,
    @SerializedName("promoUrlHLS")
    val promoUrl: String,
    @SerializedName("avatarPreviews")
    val avatarPreviewUrls: List<String>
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
    val author: Participant,
    val participants: List<Participant>,
    val validators: List<Participant>,
    val invited: List<Participant>
)

@Serializable
data class Participant(
    val id: String,
    @SerializedName("name")
    val fullName: String,
    @SerializedName("title")
    val status: String,
    val nickname: String,
    @SerializedName("avatarImageId")
    val avatarId: String
)

@Serializable
data class MeetingCount(val count: Int)
