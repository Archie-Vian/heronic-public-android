package ru.axas.heronic.screens.main_home.maps

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.models.api.Meeting
import javax.inject.Inject

data class MapViewState(
    val meeting: Meeting? = null
)

@HiltViewModel
class MapScreenViewModel @Inject constructor(

) : BaseViewModel() {
    private var _meetingShortInfo = MutableStateFlow<Meeting?>(null)
    val meetingShortInfo = _meetingShortInfo.asStateFlow()

    fun setNewMeetingInfo(meeting: Meeting) {
        _meetingShortInfo.value = meeting
        logE("Show meeting")
    }

    fun releaseMeetingInfo() {
        _meetingShortInfo.value = null
        logE("Release meeting")
    }
}