package ru.axas.heronic.data.api.meeting

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import ru.axas.heronic.models.api.CalendarMeeting
import ru.axas.heronic.models.api.FilterMeetingBody
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.RudApi

interface MeetingApi {
    @GET("meeting/calendar")
    suspend fun getMeetings(): Response<RudApi<List<CalendarMeeting>>>

    @POST("meeting/{meetingId}/leave")
    suspend fun leaveMeeting(@Path("meetingId") meetingId: String): Response<RudApi<Unit>>

    @POST("meeting")
    suspend fun filterMeetings(@Body body: FilterMeetingBody): Response<RudApi<List<Meeting>>>

//    @GET("meeting/self")
//    suspend fun getMyMeetings(): Response<RudApi<List<CalendarMeeting>>>

    @GET("meeting/recent/{userId}")
    suspend fun getRecentMeetings(@Path("userId") userId: String): Response<RudApi<List<CalendarMeeting>>>

    @GET("meeting/highlighted/{userId}")
    suspend fun getHighlightedMeetings(@Path("userId") userId: String): Response<RudApi<List<CalendarMeeting>>>
}