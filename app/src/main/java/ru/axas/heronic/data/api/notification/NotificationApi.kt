package ru.axas.heronic.data.api.notification

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query
import ru.axas.heronic.models.api.Notification.Info
import ru.axas.heronic.models.api.Notification.Invite
import ru.axas.heronic.models.api.RudApi

interface NotificationApi {

    @GET("meeting/notification")
    suspend fun getNotifications(
        @Query("page") page: Int?
    ): Response<RudApi<List<Info>>>

    @GET("meeting/invite")
    suspend fun getInvites(
        @Query("page") page: Int?
    ): Response<RudApi<List<Invite>>>

    @PATCH("meeting/notification/dismiss/{notificationId}")
    suspend fun dismissNotification(
        @Path("notificationId") notificationId: String
    ): Response<RudApi<Unit>>

    @PATCH("meeting/invite/dismiss/{inviteId}")
    suspend fun dismissInvite(
        @Path("inviteId") inviteId: String
    ): Response<RudApi<Unit>>

    @PATCH("meeting/invite/accept/{inviteId}")
    suspend fun acceptInvite(
        @Path("inviteId") inviteId: String
    ): Response<RudApi<Unit>>
}