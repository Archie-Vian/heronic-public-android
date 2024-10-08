package ru.axas.heronic.data.api.meeting.calendar

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import ru.axas.heronic.models.api.CalendarMeeting
import ru.axas.heronic.models.api.RudApi

interface CalendarApi {
    @GET("meeting/calendar")
    suspend fun getMeetings(): Response<RudApi<List<CalendarMeeting>>>

    @POST("meeting/{meetingId}/leave")
    suspend fun leaveMeeting(@Path("meetingId") meetingId: String): Response<RudApi<Unit>>
}