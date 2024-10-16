package ru.axas.heronic.models.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class CalendarMeeting(
    val id: String,
    val name: String,
    val description: String,
    val startDate: String,
    val endDate: String
)

@Serializable
data class Meeting(
    val id: String? = null,
    val name: String? = null,
    val description: String? = null,
    val senseTags: List<TagWhenSearch>? = null,
    val author: Author? = null,
    val startDate: String? = null,
    val opennessType: String? = null,
    val maxParticipants: Int? = null,
    val currentParticipants: Int? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val promoUrl: String? = null
)

@Serializable
data class Author(
    val id: String,
    @SerializedName("name")
    val fullName: String,
    @SerializedName("title")
    val status: String,
    val nickname: String,
    val avatarUrl: String? = null
)

@Serializable
data class TagWhenSearch(
    val code: String? = null,
    val name: String? = null,
    val highlighted: Boolean? = null
)