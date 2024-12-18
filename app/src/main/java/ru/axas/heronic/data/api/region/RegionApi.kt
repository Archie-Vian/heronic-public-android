package ru.axas.heronic.data.api.region

import retrofit2.Response
import retrofit2.http.GET
import ru.axas.heronic.models.api.Region
import ru.axas.heronic.models.api.RudApi

interface RegionApi {
    // Регионы (фильтр)
    @GET("region")
    suspend fun getRegionsInFilter(): Response<RudApi<List<Region>>>

    // Регионы (рынок смыслов)
    @GET("region/score")
    suspend fun getRegionsInSenses(): Response<RudApi<List<Region>>>
}