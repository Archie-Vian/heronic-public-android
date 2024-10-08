package ru.axas.heronic.data.api.notification

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import ru.axas.heronic.models.api.Notification.NotificationInfo
import ru.axas.heronic.models.api.Notification.NotificationInvite
import ru.axas.heronic.models.api.RudApi

interface NotificationApi {
    @GET("meeting/notification")
    suspend fun getNotifications(): Response<RudApi<List<NotificationInfo>>>

    @GET("meeting/invite")
    suspend fun getInvites(): Response<RudApi<List<NotificationInvite>>>

    @PATCH("meeting/notification/dismiss/{notificationId}")
    suspend fun dismissNotification(@Path("notificationId") notificationId: String): Response<RudApi<Unit>>

    @PATCH("meeting/invite/dismiss/{inviteId}")
    suspend fun dismissInvite(@Path("inviteId") inviteId: String): Response<RudApi<Unit>>

    @PATCH("meeting/invite/accept/{inviteId}")
    suspend fun acceptInvite(@Path("inviteId") inviteId: String): Response<RudApi<Unit>>
}