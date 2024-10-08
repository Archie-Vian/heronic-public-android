package ru.axas.heronic.models.api

import kotlinx.serialization.Serializable

sealed class Notification {
    @Serializable
    data class NotificationInfo(
        val id: String,
        val eventName: String,
        val message: String = "Скоро начнётся"
    ) : Notification()

    @Serializable
    data class NotificationInvite(
        val id: String,
        val userAvatar: Int? = null, // надо сделать url
        val userName: String,
//    val eventId: String,
        val eventName: String,
//    val timeStamp: Int? = null,
        val date: String,
//    val notificationType: NotificationType,
        val message: String = "Приглашает вас посетить мероприятие"
    ) : Notification()
}

//enum class NotificationType(message: String) {
//    INVITE("приглашает вас посетить мероприятие"),
//    MODERATION("приглашает вас стать модератором мероприятия"),
//    INFO("Скоро начнётся")
//}