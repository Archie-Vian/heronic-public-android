package ru.axas.heronic.data.api.sense

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import ru.axas.heronic.models.api.RudApi
import ru.axas.heronic.models.api.sense.CreateSenseBody
import ru.axas.heronic.models.api.sense.Ideolog
import ru.axas.heronic.models.api.sense.MarketSense
import ru.axas.heronic.models.api.sense.Sense

interface SenseApi {
    // Ценности
    @GET("sense")
    suspend fun getSenses(
        @Query("name") name: String,
        @Query("page") page: Int?
    ): Response<RudApi<List<Sense>>>

    // Создать ценность
    @POST("sense")
    suspend fun createSense(
        @Body body: CreateSenseBody
    ): Response<RudApi<Sense>>

    // Рынок ценностей
    @GET("sense/market/snapshot?page=0")
    suspend fun getMarketSenses(
        @Query("name") name: String,
        @Query("region") region: String
    ): Response<RudApi<List<MarketSense>>>

    /**
     * Рейтинг идеологов
     *
     * region=SRZPD:RUSSIA:
     *
     * code=DNSRS
     */
    @GET("sense/market/rating?page=0")
    suspend fun getIdeologs(
        @Query("region") region: String,
        @Query("code") code: String
    ): Response<RudApi<List<Ideolog>>>
}