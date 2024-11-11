package ru.axas.heronic.models.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class UserData(
    val id: String,
    @SerializedName("title")
    val status: String,
    val username: String,
    val firstname: String,
    val lastname: String,
    val middlename: String? = null,
    val senseTags: List<UserSenseTag>,
    @SerializedName("avatarImageId")
    val avatarId: String,
    val meetings: List<Meeting>? = null
)

@Serializable
data class UserSenseTag(
    val code: String,
    val name: String,
    val rating: Int
)

data class NewNickname(
    val nickname: String
)

data class NewTitle(
    val title: String
)

data class NewPersonal(
    val firstname: String,
    val lastname: String,
    val middlename: String?
)

data class NewPassword(
    val username: String,
    val password: String,
    val passwordConfirmation: String
)

data class NewAvatar(
    val avatarId: String
)

@Serializable
data class ContactUser(
    val id: String,
    @SerializedName("name")
    val fullName: String,
    @SerializedName("title")
    val status: String,
    val nickname: String,
    @SerializedName("avatarImageId")
    val avatarId: String,
)