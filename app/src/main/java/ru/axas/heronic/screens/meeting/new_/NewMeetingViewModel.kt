package ru.axas.heronic.screens.meeting.new_

import android.content.Context
import androidx.compose.ui.text.input.TextFieldValue
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.compose_items.utils.getMarkerAddressDetails
import ru.axas.heronic.base.extensions.toDateWithGmtString
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.domain.use_case.MeetingUseCase
import ru.axas.heronic.domain.use_case.SenseUseCase
import ru.axas.heronic.models.api.CreateMeetingBody
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.filters_screen.model.SenseTag
import javax.inject.Inject

enum class NewMeetingContentState {
    DESCRIPTION, PROMO, DETAILS, SENSES;

    companion object {
        private var currentIndex = 0

        private fun current() = entries[currentIndex]

        fun init(): NewMeetingContentState {
            return current()
        }

        fun next(): NewMeetingContentState {
            if (currentIndex + 1 < entries.size) currentIndex++ else currentIndex = 0
            return current()
        }

        fun prev(): NewMeetingContentState {
            if (currentIndex - 1 >= 0) currentIndex-- else currentIndex = entries.size - 1
            return current()
        }

        fun clear() {
            currentIndex = 0
        }
    }
}

data class NewMeetingScreenState(
    val contentState: NewMeetingContentState = NewMeetingContentState.DESCRIPTION,
    val searchSenseTagValue: TextFieldValue = TextFieldValue(),
    val title: TextFieldValue = TextFieldValue(),
    val description: TextFieldValue = TextFieldValue(),
    val startDateMillis: Long? = null,
    val endDateMillis: Long? = null,
    val startTimeMillis: Long? = null,
    val endTimeMillis: Long? = null,
    val latitude: Double = .0,
    val longitude: Double = .0,
    val markerPlace: String = "",
    val customPlace: TextFieldValue = TextFieldValue(),
    val isValidated: Boolean = false,
    val isClosed: Boolean = false,
    val hasFee: Boolean = false,
    val fee: TextFieldValue = TextFieldValue(),
    val maxParticipants: TextFieldValue = TextFieldValue(),
    val senseTags: List<SenseTag> = emptyList(),
    val invitations: List<String> = emptyList(),
    val coverId: String = "c190f0c8-0d52-46be-a340-7af54b855ab4", // TODO
    val promoId: String = "c190f0c8-0d52-46be-a340-7af54b855ab4" // TODO
)

@HiltViewModel
class NewMeetingViewModel @Inject constructor(
    private val meetingUseCase: MeetingUseCase,
    private val senseUseCase: SenseUseCase
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(NewMeetingScreenState())
    val viewState = _viewState.asStateFlow()

    private var jobSearch: Job? = null

    init {
        viewModelScope.launch {
            getSenses("")
        }
    }

    suspend fun getSenses(name: String) {
        senseUseCase.getSenses(
            name = name,
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { newValue ->
                _viewState.update { state ->
                    state.copy(senseTags = newValue.map {
                        SenseTag(
                            it.code,
                            it.name,
                            it.highlighted
                        )
                    })
                }
            }
        )
    }

    fun makeMessage(message: String) {
        message(message)
    }

    fun updateTitle(newValue: TextFieldValue) {
        _viewState.update { it.copy(title = newValue) }
    }

    fun updateDescription(newValue: TextFieldValue) {
        _viewState.update { it.copy(description = newValue) }
    }

    fun updateStartDateMillis(newValue: Long) {
        _viewState.update { it.copy(startDateMillis = newValue) }
    }

    fun updateStartTimeMillis(newValue: Long) {
        _viewState.update { it.copy(startTimeMillis = newValue) }
    }

    fun updateEndDateMillis(newValue: Long) {
        _viewState.update { it.copy(endDateMillis = newValue) }
    }

    fun updateEndTimeMillis(newValue: Long) {
        _viewState.update { it.copy(endTimeMillis = newValue) }
    }

    fun updateCustomPlace(newValue: TextFieldValue) {
        _viewState.update { it.copy(customPlace = newValue) }
    }

    fun updateIsValidated(newValue: Boolean) {
        _viewState.update { it.copy(isValidated = newValue) }
    }

    fun updateIsClosed(newValue: Boolean) {
        _viewState.update { it.copy(isClosed = newValue) }
    }

    fun updateHasFee(newValue: Boolean) {
        _viewState.update { it.copy(hasFee = newValue) }
    }

    fun updateMaxParticipants(newValue: TextFieldValue) {
        _viewState.update { it.copy(maxParticipants = newValue) }
    }

    fun updateFee(newValue: TextFieldValue) {
        _viewState.update { it.copy(fee = newValue) }
    }

    fun updateLocation(newLatitude: Double, newLongitude: Double, context: Context) {
        viewModelScope.launch {
            getMarkerAddressDetails(
                lat = newLatitude,
                long = newLongitude,
                context = context,
                isLoading = {},
                isError = {},
                isSuccess = { address ->
                    _viewState.update {
                        it.copy(
                            latitude = newLatitude,
                            longitude = newLongitude,
                            markerPlace = address.getAddressLine(0)
                        )
                    }
                }
            )
        }
    }

    fun goToPromo() {
        val showMessage: () -> Unit
        val value = viewState.value
        val isSuccess = when {
            value.title.text.isBlank() -> {
                showMessage = { message("Введите заголовок") }
                false
            }

            value.description.text.isBlank() -> {
                showMessage = { message("Введите описание") }
                false
            }

            else -> {
                showMessage = {}
                true
            }
        }

        if (isSuccess) {
            nextState()
        } else {
            showMessage()
        }
    }

    fun createMeeting() {
        val showMessage: () -> Unit
        val value = viewState.value
        val isSuccess = when {
            value.startDateMillis == null -> {
                showMessage = { message("Укажите дату начала") }
                false
            }

            value.startTimeMillis == null -> {
                showMessage = { message("Укажите время начала") }
                false
            }

            value.endDateMillis == null -> {
                showMessage = { message("Укажите дату окончания") }
                false
            }

            value.endTimeMillis == null -> {
                showMessage = { message("Укажите время окончания") }
                false
            }

            value.markerPlace.isBlank() -> {
                showMessage = { message("Укажите адрес") }
                false
            }

            value.customPlace.text.isBlank() -> {
                showMessage = { message("Введите место") }
                false
            }

            value.maxParticipants.text.isBlank() -> {
                showMessage = { message("Введите максимальное количество участников") }
                false
            }

            !value.maxParticipants.text.isDigitsOnly() -> {
                showMessage = { message("Для участников используйте только цифры") }
                false
            }

            value.hasFee && value.fee.text.isBlank() -> {
                showMessage = { message("Введите сумму") }
                false
            }

            !value.fee.text.isDigitsOnly() -> {
                showMessage = { message("Для суммы используйте только цифры") }
                false
            }

            else -> {
                showMessage = { message("Встреча создана") }
                true
            }
        }

        if (isSuccess) {
            // TODO запрос на картинку, видео и создание встречи с их ID
            viewModelScope.launch {
                val startDate = value.run {
                    (startDateMillis!! + startTimeMillis!! % (60 * 60 * 24) * 1000)
                        .toDateWithGmtString()
                }
                val endDate = value.run {
                    (endDateMillis!! + endTimeMillis!! % (60 * 60 * 24) * 1000)
                        .toDateWithGmtString()
                }
                val fee = if (value.hasFee) value.fee.text.toInt() else null
                val maxParticipants = value.maxParticipants.text.toInt()
                meetingUseCase.createMeeting(
                    body = CreateMeetingBody(
                        name = value.title.text,
                        description = value.description.text,
                        startDate = startDate,
                        endDate = endDate,
                        latitude = value.latitude,
                        longitude = value.longitude,
                        place = value.customPlace.text,
                        isValidated = value.isValidated,
                        isClosed = value.isClosed,
                        fee = fee,
                        maxParticipants = maxParticipants,
                        senseTags = value.senseTags.filter { it.selected }.map { it.code },
                        invitations = value.invitations,
                        coverId = value.coverId,
                        promoId = value.promoId
                    ),
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = {
                        showMessage()
//                        NewMeetingContentState.clear()
                        goBackStack()
                    }
                )
            }
        } else {
            showMessage()
        }
    }

    fun selectSenseTag(code: String) {
        _viewState.update { state ->
            val senseTags = state.senseTags.map { value ->
                if (value.code == code) {
                    value.copy(selected = !value.selected)
                } else {
                    value
                }
            }
            state.copy(senseTags = senseTags)
        }
    }

    fun nextState() {
        _viewState.update {
            it.copy(contentState = NewMeetingContentState.next())
        }
    }

    fun prevState() {
        _viewState.update {
            it.copy(contentState = NewMeetingContentState.prev())
        }
    }

    fun backToCalendar() {
//        NewMeetingContentState.clear()
        goBackStack()
    }

    fun updateSearchValue(newValue: TextFieldValue) {
        jobSearch?.cancel()
        jobSearch = viewModelScope.launch {
            _viewState.update { it.copy(searchSenseTagValue = newValue) }
            delay(500L)
            getSenses(newValue.text)
        }
    }

    override fun onCleared() {
        NewMeetingContentState.clear()
        super.onCleared()
    }
}