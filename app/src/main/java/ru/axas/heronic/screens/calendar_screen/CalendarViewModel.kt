package ru.axas.heronic.screens.calendar_screen

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.domain.use_case.UseCaseCalendar
import ru.axas.heronic.models.api.CalendarMeeting
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.main_home.maps.tempMeetings
import ru.axas.heronic.screens.new_meeting_screen.NewMeetingScreen
import javax.inject.Inject

sealed class CalendarScreenState {
    data object Init : CalendarScreenState()
    data class Success(val meetings: List<CalendarMeeting>) : CalendarScreenState()
}

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val calendarUseCase: UseCaseCalendar
) : BaseViewModel() {
    private var _viewState = MutableStateFlow<CalendarScreenState>(CalendarScreenState.Init)
    val viewState = _viewState.asStateFlow()

    fun getMeetings() {
        viewModelScope.launch {
//            calendarUseCase.getMeetings(
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = { value ->
//                    _viewState.update { CalendarScreenState.Success(value) }
//                }
//            )
            _viewState.update {
                CalendarScreenState.Success(
                    tempMeetings.map {
                        CalendarMeeting(
                            id = it.id ?: "",
                            name = it.name ?: "",
                            description = it.description ?: "",
                            startDate = it.startDate ?: "",
                            endDate = ""
                        )
                    }
                )
            }
        }
    }

    fun deleteMeeting(meetingId: String) {
        val currentState = _viewState.value
        if (currentState is CalendarScreenState.Success) {
            val newMeetings = currentState.meetings.filter { it.id != meetingId }
            _viewState.value = CalendarScreenState.Success(meetings = newMeetings)
        }
        // можно тут делать запрос на получение обновленных данных (getMeetings)
        // либо удалять локально + Launched effect на список
    }

    fun goToNewMeeting() {
        NewMeetingScreen.rote(navController)
    }
}