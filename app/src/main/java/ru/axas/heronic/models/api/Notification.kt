package ru.axas.heronic.models.api


data class Notification(
    val id: Int? = null,
    val user_avatar: Any? = null,
    val user_name: String? = null,
    val event_name: String? = null,
    val event_id: Int? = null,
    val message: String? = null,
    val timeStamp: Int? = null,
    val notification_type: NotificationType
)

enum class NotificationType{
    INVITE,
    MODERATION,
    INFO
}