package ru.axas.heronic.screens.calendar_screen

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.take
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.User
import ru.axas.heronic.screens.main_home.maps.tempMeetings
import ru.axas.heronic.screens.new_meeting_screen.NewMeetingScreen
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(

): BaseViewModel() {


    private var _meetingList = MutableStateFlow<List<Meeting>?>(tempMeetings)
    val meetingList = _meetingList.asStateFlow()

    fun deleteMeeting(meetingId: String){
        _meetingList.value = _meetingList.value?.filter { it.id != meetingId}
    }

    fun goToNewMeeting(){
        NewMeetingScreen.rote(navController)
    }
}