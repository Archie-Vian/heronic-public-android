package ru.axas.heronic.data.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import ru.axas.heronic.models.api.RudApi
import ru.axas.heronic.models.api.UserRenomme

interface NotificationsApi {
    @GET("meeting/notification")
    suspend fun getNotifications(
        @Path("id") id: String?,
        @Path("name") name: String?
    ): Response<RudApi<UserRenomme>>
}