package ru.axas.heronic.data.api.region

import retrofit2.Response
import retrofit2.http.GET
import ru.axas.heronic.models.api.Region
import ru.axas.heronic.models.api.RudApi

interface RegionApi {
    @GET("region")
    suspend fun getRegions(): Response<RudApi<List<Region>>>
}