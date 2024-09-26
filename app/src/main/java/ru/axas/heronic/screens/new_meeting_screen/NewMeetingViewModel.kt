package ru.axas.heronic.screens.new_meeting_screen

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.axas.heronic.base.compose_items.utils.getMarkerAddressDetails
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.UseCaseEntry
import javax.inject.Inject


@HiltViewModel
class NewMeetingViewModel@Inject constructor(

): BaseViewModel(){

    //Заголовок мероприятия
    private var _meetingTitle = MutableStateFlow<String?>(null)
    val meetingTitle = _meetingTitle.asStateFlow()

    //Описание мероприятия
    private var _meetingDescription = MutableStateFlow<String?>(null)
    val meetingDescription= _meetingDescription.asStateFlow()

    //Шапка мероприятия
    private var _meetingHeader = MutableStateFlow<Bitmap?>(null)
    val meetingHeader = _meetingHeader.asStateFlow()

    private val _markerAddressDetail =
        MutableStateFlow<String>("")
    val markerAddressDetail = _markerAddressDetail.asStateFlow()

    fun getMarkerAddress(lat: Double, long: Double, context: Context) = viewModelScope.launch {
        getMarkerAddressDetails(
            lat = lat,
            long = long,
            context = context,
            isLoading = {},
            isError = {},
            isSuccess = { address ->
                _markerAddressDetail.value = address.getAddressLine(0)
            })
    }

    fun saveMeetingDescription(title: String, description: String){
        _meetingTitle.value = title
        _meetingDescription.value = description
    }

    fun makeMessage (message:String){
        message(message)
    }
}