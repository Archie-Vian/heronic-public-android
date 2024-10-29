package ru.axas.heronic.data.api.sense

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import ru.axas.heronic.models.api.RudApi
import ru.axas.heronic.models.api.Sense

interface SenseApi {
    // Ценности
    @GET("sense?page=0")
    suspend fun getSenses(
        @Query("name") name: String
    ): Response<RudApi<List<Sense>>>
}