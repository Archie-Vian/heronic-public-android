package ru.axas.heronic.data.api.sense

import retrofit2.Response
import retrofit2.http.GET
import ru.axas.heronic.models.api.RudApi
import ru.axas.heronic.models.api.Sense

interface SenseApi {
    // Ценности
    @GET("sense")
    suspend fun getSenses(): Response<RudApi<List<Sense>>>
}