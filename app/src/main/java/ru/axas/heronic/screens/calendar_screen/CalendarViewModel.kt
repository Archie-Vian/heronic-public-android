package ru.axas.heronic.screens.calendar_screen

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.domain.use_case.MeetingUseCase
import ru.axas.heronic.models.api.CalendarMeeting
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.meeting.new_.NewMeetingScreen
import javax.inject.Inject

data class CalendarScreenState(val meetings: List<CalendarMeeting> = emptyList())

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val calendarUseCase: MeetingUseCase
) : BaseViewModel() {
    private var _viewState = MutableStateFlow(CalendarScreenState())
    val viewState = _viewState.asStateFlow()

    fun getMeetings() {
        viewModelScope.launch {
            calendarUseCase.getMeetings(
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { value ->
                    _viewState.update { CalendarScreenState(value) }
                }
            )
        }
    }

    fun leaveMeeting(meetingId: String) {
        viewModelScope.launch {
            calendarUseCase.leaveMeeting(
                meetingId = meetingId,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    message("Встреча удалена из календаря")
                }
            )

            calendarUseCase.getMeetings(
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { newValue ->
                    _viewState.update { state ->
                        CalendarScreenState(meetings = newValue)
                    }
                }
            )
        }

        // можно тут делать запрос на получение обновленных данных (getMeetings)
        // либо удалять локально + Launched effect на список
    }

    fun goToNewMeeting() {
        NewMeetingScreen.route(navController)
    }
}