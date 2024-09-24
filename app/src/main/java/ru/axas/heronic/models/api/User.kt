package ru.axas.heronic.models.api

import android.icu.text.CaseMap.Title
import kotlinx.serialization.Serializable

@Serializable
data class  User(
    val id: String? = null,
    val nickname: String? = null,
    val phoneNumber: String? = null,
    val firstname: String? = null,
    val lastname: String? = null,
    val middlename: String? = null,
    val title: String? = null,
    val avatarImageId: String? = null,
)
@Serializable
data class CreatingUser(
    val phoneNumber: String? = null,
    val hashKey: String? = null,
    val login: String? = null,
    val nickname: String? = null,
    val password: String? = null,
    val firstname: String? = null,
    val lastname: String? = null,
    val middlename: String? = null,
    val title: String? = null,
    val avatarImageId: String? = null
)
@Serializable
data class RequestEnterTel(
    val phone: String
)

data class GettingHashCode(
    val code: String
)

data class GettingUsername(
    val username: String
)
data class RequestEnterTelCode(
    val tel: String,
    val code: String,
)

data class RequestEnterEmilePassword(
    val email: String,
    val password: String,
)
