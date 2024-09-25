package ru.axas.heronic.screens.new_meeting_screen

import android.graphics.Bitmap
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    private var _meetingDescr = MutableStateFlow<String?>(null)
    val meetingDescr= _meetingDescr.asStateFlow()

    //Шапка мероприятия
    private var _meetingHeader = MutableStateFlow<Bitmap?>(null)
    val meetingHeader = _meetingHeader.asStateFlow()


}