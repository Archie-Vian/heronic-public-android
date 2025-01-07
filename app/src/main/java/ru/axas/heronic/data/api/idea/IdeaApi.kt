package ru.axas.heronic.data.api.idea

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query
import ru.axas.heronic.models.api.RudApi
import ru.axas.heronic.models.api.idea.Idea
import ru.axas.heronic.models.api.idea.IdeaContact
import ru.axas.heronic.models.api.idea.IdeaContactRequestBody
import ru.axas.heronic.models.api.idea.IdeaPrinciple
import ru.axas.heronic.models.api.idea.IdeaPrincipleRequestBody
import ru.axas.heronic.models.api.idea.IdeaRequestBody
import ru.axas.heronic.models.api.idea.IdeaResource
import ru.axas.heronic.models.api.idea.IdeaResourceRequestBody
import java.util.UUID

interface IdeaApi {

    // Идея
    @GET("sense/idea/{id}")
    suspend fun getIdea(
        @Query("id") name: String
    ): Response<RudApi<Idea>>

    // Создать идею
    @POST("sense/idea")
    suspend fun createIdea(
        @Body body: IdeaRequestBody
    ): Response<RudApi<Idea>>

    // Обновить основую информацию идеи
    @POST("sense/idea/{id}")
    suspend fun updateIdea(
        @Query("id") id: String,
        @Body body: IdeaRequestBody
    ): Response<RudApi<Idea>>

    // ===============================
    //   Principles
    // ===============================

    // Добавить принцип идеи
    @POST("sense/idea/{id}/principles")
    suspend fun addPrinciple(
        @Query("id") id: String,
        @Body body: IdeaPrincipleRequestBody
    ): Response<RudApi<IdeaPrinciple>>

    // Обновить принцип идеи
    @PUT("sense/idea/{id}/principles/{principleId}")
    suspend fun updatePrinciple(
        @Query("id") id: String,
        @Query("principleId") principleId: UUID,
        @Body body: IdeaPrincipleRequestBody
    ): Response<RudApi<IdeaPrinciple>>

    // Удалить принцип идеи
    @DELETE("sense/idea/{id}/principles/{principleId}")
    suspend fun removePrinciple(
        @Query("id") id: String,
        @Query("principleId") principleId: UUID
    ): Response<RudApi<Unit>>

    // ===============================
    //   Resources
    // ===============================

    // Добавить связанный ресурс
    @POST("sense/idea/{id}/resources")
    suspend fun addResource(
        @Query("id") id: String,
        @Body body: IdeaResourceRequestBody
    ): Response<RudApi<IdeaResource>>

    // Обновить связанный ресурс
    @PUT("sense/idea/{id}/resources/{resourceId}")
    suspend fun updateResource(
        @Query("id") id: String,
        @Query("resourceId") resourceId: UUID,
        @Body body: IdeaResourceRequestBody
    ): Response<RudApi<IdeaResource>>

    // Удалить связанный ресурс
    @DELETE("sense/idea/{id}/resources/{resourceId}")
    suspend fun removeResource(
        @Query("id") id: String,
        @Query("resourceId") resourceId: UUID
    ): Response<RudApi<Unit>>

    // ===============================
    //   Contacts
    // ===============================

    // Добавить контактное лицо
    @POST("sense/idea/{id}/contacts")
    suspend fun addContact(
        @Query("id") id: String,
        @Body body: IdeaContactRequestBody
    ): Response<RudApi<IdeaContact>>

    // Обновить контактное лицо
    @PUT("sense/idea/{id}/contacts/{contactId}")
    suspend fun updateContact(
        @Query("id") id: String,
        @Query("contactId") contactId: UUID,
        @Body body: IdeaContactRequestBody
    ): Response<RudApi<IdeaContact>>

    // Удалить контактное лицо
    @DELETE("sense/idea/{id}/contacts/{contactId}")
    suspend fun removeContact(
        @Query("id") id: String,
        @Query("contactId") contactId: UUID
    ): Response<RudApi<Unit>>

}