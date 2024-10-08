package ru.axas.heronic.data.api.video

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import ru.axas.heronic.models.api.RedditResponse

interface RedditApi {
    @GET("https://old.reddit.com/r/tiktokcringe/{sort}.json?raw_json=1")
    suspend fun tikTokCringe(
        @Path("sort") sort: String? = "top",
        @Query("t") top: String? = "today"
    ): RedditResponse
}