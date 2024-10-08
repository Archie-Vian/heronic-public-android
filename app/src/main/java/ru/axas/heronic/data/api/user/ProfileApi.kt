package ru.axas.heronic.data.api.user

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Path
import ru.axas.heronic.models.api.NewAvatar
import ru.axas.heronic.models.api.NewNames
import ru.axas.heronic.models.api.NewNickname
import ru.axas.heronic.models.api.NewPassword
import ru.axas.heronic.models.api.NewTitle
import ru.axas.heronic.models.api.RudApi
import ru.axas.heronic.models.api.UserRenomme

interface ProfileApi {
    /**Реноме*/
    @GET("user/{userId}/renomme")
    suspend fun getRenomme(
        @Path("userId") userId: String?
    ): Response<RudApi<UserRenomme>>

    /**Обновление никнейма*/
    @PATCH("user/nickname")
    suspend fun newNickname(
        @Body body: NewNickname
    ): Response<RudApi<NewNickname>>

    /**Обновление кредо*/
    @PATCH("user/title")
    suspend fun newTitle(
        @Body body: NewTitle
    ): Response<RudApi<NewTitle>>

    /**Обновление аватара*/
    @PATCH("user/avatar")
    suspend fun newAvatar(
        @Body body: NewAvatar
    ): Response<RudApi<NewAvatar>>

    /**Обновление имени*/
    @PATCH("user/profile")
    suspend fun newNames(
        @Body body: NewNames
    ): Response<RudApi<NewNames>>

    /**Обновление пароля*/
    @PUT("user/password")
    suspend fun newPassword(
        @Body body: NewPassword
    ): Response<RudApi<NewPassword>>

    // Добавить/удалить контакт
    @GET("user/{userId}/memorize")
    suspend fun addOrRemoveContact(
        @Path("userId") userId: String
    ): Response<RudApi<Unit>> // наверное не Unit

    // Отслеживать/не отслеживать контакт
    @GET("user/{userId}/watch")
    suspend fun watchOrNoContact(
        @Path("userId") userId: String
    ): Response<RudApi<Unit>>

    // Контакты (пагинация)
    @GET("user/contacts")
    suspend fun getContacts(
        @Path("userId") userId: String
    ): Response<RudApi<Unit>>
}