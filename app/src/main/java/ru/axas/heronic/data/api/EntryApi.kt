package ru.axas.heronic.data.api

import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query
import ru.axas.heronic.models.api.CreatingUser
import ru.axas.heronic.models.api.GettingHashCode
import ru.axas.heronic.models.api.GettingUsername
import ru.axas.heronic.models.api.RequestEnterTel
import ru.axas.heronic.models.api.RequestEnterTelCode
import ru.axas.heronic.models.api.RudApi
import ru.axas.heronic.models.api.User

interface EntryApi {

    /**  Запросить смс с кодом*/
    @Multipart
    @POST("user/registration/init")
    suspend fun smsRequest(
        @Part("phone") phone: RequestBody
    ): Response<RudApi<GettingHashCode>>

    /** Ввод кода из смс*/
    @Multipart
    @POST("user/registration/proceed")
    suspend fun smsCodeInput(
        @Part("phone") phone: RequestBody,
        @Part("code") code: RequestBody
    ): Response<RudApi<GettingHashCode>>

    /**  Создание пользователя (завершение регистрации)*/
    @POST("user/registration/proceed")
    suspend fun creatingUser(
        @Body body: CreatingUser
    ): Response<RudApi<GettingUsername>>


    /**  Войти По Email И Постоянному Паролю*/
    @POST("auth/")
    suspend fun logIn(
       @Query("username") username: String?,
       @Query("password") password: String?,
    ): Response<RudApi<User>>




}