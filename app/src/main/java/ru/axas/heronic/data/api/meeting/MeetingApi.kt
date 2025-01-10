package ru.axas.heronic.data.api.meeting

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import ru.axas.heronic.models.api.CalendarMeeting
import ru.axas.heronic.models.api.CreateMeetingBody
import ru.axas.heronic.models.api.FilterMeetingBody
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.MeetingCount
import ru.axas.heronic.models.api.MeetingDetails
import ru.axas.heronic.models.api.RudApi

interface MeetingApi {
    // Календарь встреч
    @GET("meeting/calendar")
    suspend fun getMeetings(): Response<RudApi<List<CalendarMeeting>>>

    // Покинуть встречу
    @POST("meeting/leave/{meetingId}")
    suspend fun leaveMeeting(@Path("meetingId") meetingId: String): Response<RudApi<Unit>>

    // Отфильтрованные встречи
    @POST("meeting")
    suspend fun filterMeetings(
        @Body body: FilterMeetingBody,
        @Query("page") page: Int
    ): Response<RudApi<List<Meeting>>>

    // Подсчет встреч
    @POST("meeting/count")
    suspend fun countMeetings(@Body body: FilterMeetingBody): Response<RudApi<MeetingCount>>

    // Создать встречу
    @POST("meeting/create")
    suspend fun createMeeting(@Body body: CreateMeetingBody): Response<RudApi<Unit>>

    // Недавние встречи (пагинация)
    @GET("meeting/recent/{userId}")
    suspend fun getRecentMeetings(@Path("userId") userId: String): Response<RudApi<List<Meeting>>>

    // Избранные встречи (пагинация)
    @GET("meeting/highlighted/{userId}")
    suspend fun getFavoriteMeetings(@Path("userId") userId: String): Response<RudApi<List<Meeting>>>

    // Мои встречи (пагинация)
    @GET("meeting/self")
    suspend fun getMyMeetings(): Response<RudApi<List<Meeting>>>

    // Детали встречи
    @GET("meeting/{meetingId}")
    suspend fun getMeetingDetails(@Path("meetingId") meetingId: String): Response<RudApi<MeetingDetails>>
}