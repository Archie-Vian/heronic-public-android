package ru.axas.heronic.data.api.meeting

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import ru.axas.heronic.models.api.CalendarMeeting
import ru.axas.heronic.models.api.CreateMeetingBody
import ru.axas.heronic.models.api.FilterMeetingBody
import ru.axas.heronic.models.api.Meeting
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
    suspend fun filterMeetings(@Body body: FilterMeetingBody): Response<RudApi<List<Meeting>>>

    // Недавние встречи
    @GET("meeting/recent/{userId}")
    suspend fun getRecentMeetings(@Path("userId") userId: String): Response<RudApi<List<CalendarMeeting>>>

    // Избранные встречи
    @GET("meeting/highlighted/{userId}")
    suspend fun getHighlightedMeetings(@Path("userId") userId: String): Response<RudApi<List<CalendarMeeting>>>

    // Создать встречу
    @POST("meeting/create")
    suspend fun createMeeting(@Body body: CreateMeetingBody): Response<RudApi<Unit>>
}