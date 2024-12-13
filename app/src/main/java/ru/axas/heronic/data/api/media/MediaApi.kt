package ru.axas.heronic.data.api.media

import kotlinx.serialization.Serializable
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import ru.axas.heronic.models.api.RudApi

interface MediaApi {
    @Multipart
    // TODO аа вот откуда ошибка с типом image (возможно)
    @POST("file")
    // TODO uploadImage вместо uploadAvatar
    suspend fun uploadAvatar(
        @Part body: MultipartBody.Part?
    ): Response<RudApi<MediaResult>>

    @Multipart
    @POST("video") // @POST("file")
    suspend fun uploadVideo(
        @Part body: MultipartBody.Part?
    ): Response<RudApi<MediaResult>>

    @GET("file/{avatarId}")
    suspend fun getAvatar(
        @Path("avatarId") avatarId: String?
    ): Response<ResponseBody>
}

@Serializable
data class MediaResult(
    val id: String
)