package ru.axas.heronic.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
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
    @POST("user/registration/init")
    suspend fun smsRequest(
        @Body body: RequestEnterTel
    ): Response<RudApi<GettingHashCode>>

    /**  Регистрация По Номеру Телефона И Коду Подтверждения*/
    @POST("user/registration/proceed")
    suspend fun smsCodeInput(
        @Body body: RequestEnterTelCode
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