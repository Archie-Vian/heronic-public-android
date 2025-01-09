package ru.axas.heronic.data.api.user

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import ru.axas.heronic.models.api.AddOrRemoveContactResult
import ru.axas.heronic.models.api.ContactUser
import ru.axas.heronic.models.api.NewAvatar
import ru.axas.heronic.models.api.NewNickname
import ru.axas.heronic.models.api.NewPassword
import ru.axas.heronic.models.api.NewPersonal
import ru.axas.heronic.models.api.NewTitle
import ru.axas.heronic.models.api.RudApi
import ru.axas.heronic.models.api.UserData
import ru.axas.heronic.models.api.WatchOrNoContactResult

interface ProfileApi {
    // Реноме
    @GET("user/{userId}/renomme")
    suspend fun getUserData(
        @Path("userId") userId: String?
    ): Response<RudApi<UserData>>

    // Обновление аватара
    @PATCH("user/avatar")
    suspend fun updateAvatar(
        @Body body: NewAvatar
    ): Response<RudApi<NewAvatar>>

    // Обновление никнейма
    @PATCH("user/nickname")
    suspend fun updateNickname(
        @Body body: NewNickname
    ): Response<RudApi<NewNickname>>

    // Обновление кредо
    @PATCH("user/title")
    suspend fun newTitle(
        @Body body: NewTitle
    ): Response<RudApi<NewTitle>>

    // Обновление имени
    @PATCH("user/profile")
    suspend fun updatePersonal(
        @Body body: NewPersonal
    ): Response<RudApi<NewPersonal>>

    // Обновление пароля
    @PUT("user/password")
    suspend fun newPassword(
        @Body body: NewPassword
    ): Response<RudApi<NewPassword>>

    // Добавить/удалить контакт
    @PATCH("user/{userId}/memorize")
    suspend fun addOrRemoveContact(
        @Path("userId") userId: String
    ): Response<RudApi<AddOrRemoveContactResult>>

    // Отслеживать/не отслеживать контакт
    @PATCH("user/{userId}/watch")
    suspend fun watchOrNoContact(
        @Path("userId") userId: String
    ): Response<RudApi<WatchOrNoContactResult>>

    // Контакты (пагинация)
    @GET("user/contacts")
    suspend fun getContacts(
        @Query("name") name: String
    ): Response<RudApi<List<ContactUser>>>
}