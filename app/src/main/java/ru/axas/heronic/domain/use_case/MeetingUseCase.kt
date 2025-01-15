package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.errorBodyToMap
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.data.api.meeting.MeetingApi
import ru.axas.heronic.models.api.CalendarMeeting
import ru.axas.heronic.models.api.CreateMeetingBody
import ru.axas.heronic.models.api.FilterMeetingBody
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.MeetingCount
import ru.axas.heronic.models.api.MeetingDetails
import ru.axas.heronic.models.api.MetaApi
import ru.axas.heronic.models.api.RudApi
import javax.inject.Inject

class MeetingUseCase @Inject constructor(
    private val api: MeetingApi,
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

    suspend fun filterMeetings(
        filterBody: FilterMeetingBody,
        page: Int,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (RudApi<List<Meeting>>) -> Unit,
    ) {
        postRequestApi(
            tag = TAG,
            context = context,
            result = { api.filterMeetings(filterBody, page) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
//        startFlow.invoke()
//        val response = try {
//            api.filterMeetings(filterBody, page)
//        } catch (e: Exception) {
//            logE(TAG, e.message.toString())
//            e.printStackTrace()
//            errorFlow.invoke()
//            messageFlow.invoke(context.getString(R.string.text_something_wrong))
//            return
//        }
//
//        if (!response.isSuccessful) {
//            val errorMessage = response.errorBodyToMap()
//            logE(TAG, errorMessage.toString())
//            val errorFlowMessage = errorMessage.description ?: response.code().toString()
//            errorFlow.invoke()
//            messageFlow.invoke(errorFlowMessage)
//            return
//        }
//
//        if (response.body()?.status != "SUCCESS") {
//            logE(TAG, response.body()?.description)
//            errorFlow.invoke()
//            messageFlow.invoke(
//                response.body()?.description ?: context.getString(R.string.text_something_wrong)
//            )
//        } else {
//            response.body()?.let(successFlow)
//        }
    }

    suspend fun countMeetings(
        filterBody: FilterMeetingBody,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (MeetingCount) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.countMeetings(filterBody) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun createMeeting(
        body: CreateMeetingBody,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (Unit) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.createMeeting(body) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun getFavoriteMeetings(
        userId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<Meeting>) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = { api.getFavoriteMeetings(userId) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun getRecentMeetings(
        userId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<Meeting>) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = { api.getRecentMeetings(userId) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun getMyMeetings(
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<Meeting>) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = api::getMyMeetings,
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun getMeetingDetails(
        meetingId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (MeetingDetails) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = { api.getMeetingDetails(meetingId) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }
}