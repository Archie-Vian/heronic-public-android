package ru.axas.heronic.models.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
sealed class Notification {
    abstract val id: String
    abstract val eventName: String

    @Serializable
    data class Info(
        override val id: String,
        @SerializedName("name")
        override val eventName: String
    ) : Notification() {
        companion object {
            const val message = "Скоро начнется"
        }
    }

    @Serializable
    data class Invite(
        override val id: String,
        @SerializedName("name")
        override val eventName: String,
        val author: Author,
        @SerializedName("startDate")
        val date: String,
    ) : Notification() {
        companion object {
            const val message = "Приглашает вас посетить мероприятие"
        }
    }
}


//enum class NotificationType(message: String) {
//    INVITE("приглашает вас посетить мероприятие"),
//    MODERATION("приглашает вас стать модератором мероприятия"),
//    INFO("Скоро начнётся")
//}