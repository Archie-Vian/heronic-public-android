package ru.axas.heronic.models.api.sense

import com.google.gson.annotations.SerializedName

data class Ideolog(
    val id: String,
    val name: String,
    @SerializedName("title")
    val status: String,
    val nickname: String,
    @SerializedName("avatarImageId")
    val avatarId: String,
    val rating: Int
)