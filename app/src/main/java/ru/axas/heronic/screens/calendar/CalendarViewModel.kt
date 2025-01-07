package ru.axas.heronic.screens.calendar

import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.MeetingUseCase
import ru.axas.heronic.models.api.CalendarMeeting
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.idea.edit.NewIdeaScreen
import ru.axas.heronic.screens.meeting.create.NewMeetingScreen
import javax.inject.Inject

data class CalendarScreenState(
    val meetings: List<CalendarMeeting> = emptyList(),
    val currentMeeting: CalendarMeeting? = null,
    val token: String = ""
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val meetingUseCase: MeetingUseCase,
    prefs: DataStorePrefs
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(
        CalendarScreenState(
            token = prefs.TokenData().getToken() ?: ""
        )
    )
    val viewState = _viewState.asStateFlow()

    fun getMeetings() {
        viewModelScope.launch {
            meetingUseCase.getMeetings(
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { value ->
                    _viewState.update { it.copy(meetings = value) }
                }
            )
        }
    }

    fun leaveMeeting(meetingId: String) {
        viewModelScope.launch {
            meetingUseCase.leaveMeeting(
                meetingId = meetingId,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    message("Встреча удалена из календаря")
                }
            )

            meetingUseCase.getMeetings(
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { newValue ->
                    _viewState.update { it.copy(meetings = newValue) }
                }
            )
        }

        // можно тут делать запрос на получение обновленных данных (getMeetings)
        // либо удалять локально + Launched effect на список
    }

    // TODO - потом убрать к хуям, поменяют на беке
    //     ( ͡° ͜ʖ ͡°)
    fun getMeetingDetails(meetingId: String) {
        _viewState.update { state ->
            state.copy(currentMeeting = state.meetings.find { it.id == meetingId })
        }
//        viewModelScope.launch {
//            meetingUseCase.getMeetingDetails(
//                meetingId = meetingId,
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = { meeting ->
//                    _viewState.update {
//                        it.copy(currentMeeting = meeting)
//                    }
//                }
//            )
//        }
    }

    fun closeMeetingDetails() {
        _viewState.update { it.copy(currentMeeting = null) }
    }

    fun goToNewMeeting(navController: NavHostController) {
        NewMeetingScreen.route(navController)
    }

    fun goToNewIdea(navController: NavHostController) {
        NewIdeaScreen.route(navController)
    }
}