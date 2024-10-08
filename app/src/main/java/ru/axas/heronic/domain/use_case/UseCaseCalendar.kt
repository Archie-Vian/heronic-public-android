package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.axas.heronic.data.api.meeting.calendar.CalendarApi
import ru.axas.heronic.models.api.CalendarMeeting
import javax.inject.Inject

class UseCaseCalendar @Inject constructor(
    private val api: CalendarApi,
    @ApplicationContext private val context: Context
) {
    private val TAG = javaClass.simpleName

    suspend fun getMeetings(
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<CalendarMeeting>) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = api::getMeetings,
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun leaveMeeting(
        meetingId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.leaveMeeting(meetingId) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }
}