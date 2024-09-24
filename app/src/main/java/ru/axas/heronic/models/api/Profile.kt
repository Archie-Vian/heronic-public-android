package ru.axas.heronic.models.api

import kotlinx.serialization.Serializable

@Serializable
data class UserRenomme(
    val id: String? = null,
    val title: String? = null,
    val username: String,
    val firstname: String,
    val lastname: String,
    val middlename: String? = null,
    val senseTags: List<TagUserRenomme>,
    val avatarImageId: String? = null
)

@Serializable
data class TagUserRenomme(
    val code: String? = null,
    val name: String? = null,
    val rating: Boolean? = null
)

data class NewNickname(
    val nickname: String
)

data class NewTitle(
    val title: String
)

data class NewNames(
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