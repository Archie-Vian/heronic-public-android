package ru.axas.heronic.models.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable
import ru.axas.heronic.models.api.sense.Sense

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
        val senseTags: List<Sense>,
        val author: Participant,
        val startDate: String,
    ) : Notification() {
        companion object {
            const val message = "Приглашает вас посетить мероприятие"
        }
    }
}