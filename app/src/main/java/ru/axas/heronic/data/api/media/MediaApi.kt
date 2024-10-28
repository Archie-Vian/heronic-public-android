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
    @POST("file")
    suspend fun uploadAvatar(
        @Part body: MultipartBody.Part?
    ): Response<RudApi<MediaResult>> // avatarId

    @GET("file/{avatarId}")
    suspend fun getAvatar(
        @Path("avatarId") avatarId: String?
    ): Response<ResponseBody>
}

@Serializable
data class MediaResult(
    val id: String
)