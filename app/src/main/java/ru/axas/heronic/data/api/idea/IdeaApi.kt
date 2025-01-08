package ru.axas.heronic.data.api.idea

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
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
        @Path("id") name: String
    ): Response<RudApi<Idea>>

    // Создать идею
    @POST("sense/idea")
    suspend fun createIdea(
        @Body body: IdeaRequestBody
    ): Response<RudApi<Idea>>

    // Обновить основую информацию идеи
    @POST("sense/idea/{id}")
    suspend fun updateIdea(
        @Path("id") id: String,
        @Body body: IdeaRequestBody
    ): Response<RudApi<Idea>>

    // ===============================
    //   Principles
    // ===============================

    // Добавить принцип идеи
    @POST("sense/idea/{id}/principles")
    suspend fun addPrinciple(
        @Path("id") id: String,
        @Body body: IdeaPrincipleRequestBody
    ): Response<RudApi<IdeaPrinciple>>

    // Обновить принцип идеи
    @PUT("sense/idea/{id}/principles/{principleId}")
    suspend fun updatePrinciple(
        @Path("id") id: String,
        @Path("principleId") principleId: UUID,
        @Body body: IdeaPrincipleRequestBody
    ): Response<RudApi<IdeaPrinciple>>

    // Удалить принцип идеи
    @DELETE("sense/idea/{id}/principles/{principleId}")
    suspend fun removePrinciple(
        @Path("id") id: String,
        @Path("principleId") principleId: UUID
    ): Response<RudApi<Unit>>

    // ===============================
    //   Resources
    // ===============================

    // Добавить связанный ресурс
    @POST("sense/idea/{id}/resources")
    suspend fun addResource(
        @Path("id") id: String,
        @Body body: IdeaResourceRequestBody
    ): Response<RudApi<IdeaResource>>

    // Обновить связанный ресурс
    @PUT("sense/idea/{id}/resources/{resourceId}")
    suspend fun updateResource(
        @Path("id") id: String,
        @Path("resourceId") resourceId: UUID,
        @Body body: IdeaResourceRequestBody
    ): Response<RudApi<IdeaResource>>

    // Удалить связанный ресурс
    @DELETE("sense/idea/{id}/resources/{resourceId}")
    suspend fun removeResource(
        @Path("id") id: String,
        @Path("resourceId") resourceId: UUID
    ): Response<RudApi<Unit>>

    // ===============================
    //   Contacts
    // ===============================

    // Добавить контактное лицо
    @POST("sense/idea/{id}/contacts")
    suspend fun addContact(
        @Path("id") id: String,
        @Body body: IdeaContactRequestBody
    ): Response<RudApi<IdeaContact>>

    // Обновить контактное лицо
    @PUT("sense/idea/{id}/contacts/{contactId}")
    suspend fun updateContact(
        @Path("id") id: String,
        @Path("contactId") contactId: UUID,
        @Body body: IdeaContactRequestBody
    ): Response<RudApi<IdeaContact>>

    // Удалить контактное лицо
    @DELETE("sense/idea/{id}/contacts/{contactId}")
    suspend fun removeContact(
        @Path("id") id: String,
        @Path("contactId") contactId: UUID
    ): Response<RudApi<Unit>>

}