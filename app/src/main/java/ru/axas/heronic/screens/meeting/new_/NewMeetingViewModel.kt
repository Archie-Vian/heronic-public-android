package ru.axas.heronic.screens.meeting.new_

import android.content.Context
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.compose_items.utils.getMarkerAddressDetails
import ru.axas.heronic.base.extensions.toDateWithGmtString
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.domain.use_case.MeetingUseCase
import ru.axas.heronic.models.api.CreateMeetingBody
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import javax.inject.Inject

data class NewMeetingScreenState(
    val title: String = "",
    val description: String = "",
    val startDateMillis: Long? = null,
    val endDateMillis: Long? = null,
    val startTimeMillis: Long? = null,
    val endTimeMillis: Long? = null,
    val latitude: Double = .0,
    val longitude: Double = .0,
    val markerPlace: String = "",
    val customPlace: String = "",
    val isValidated: Boolean = false,
    val isClosed: Boolean = false,
    val hasFee: Boolean = false,
    val fee: String = "",
    val maxParticipants: String = "",
    val senseTags: List<String> = emptyList(),
    val invitations: List<String> = emptyList(),
    val coverId: String = "c190f0c8-0d52-46be-a340-7af54b855ab4",
    val promoId: String = "c190f0c8-0d52-46be-a340-7af54b855ab4"
)

@HiltViewModel
class NewMeetingViewModel @Inject constructor(
    private val useCase: MeetingUseCase
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(NewMeetingScreenState())
    val viewState = _viewState.asStateFlow()

    fun makeMessage(message: String) {
        message(message)
    }

    fun updateTitle(newValue: String) {
        _viewState.update { it.copy(title = newValue) }
    }

    fun updateDescription(newValue: String) {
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

    fun updateCustomPlace(newValue: String) {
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

    fun updateMaxParticipants(newValue: String) {
        _viewState.update { it.copy(maxParticipants = newValue) }
    }

    fun updateFee(newValue: String) {
        _viewState.update { it.copy(fee = newValue) }
    }

    fun updateSenseTag(index: Int, newValue: String) {
        _viewState.update { state ->
            val senseTags = state.senseTags.mapIndexed { senseTagIndex, senseTagValue ->
                if (senseTagIndex == index) newValue else senseTagValue
            }
            state.copy(senseTags = senseTags)
        }
    }

    fun removeSenseTag(index: Int) {
        _viewState.update { state ->
            val senseTags = state.senseTags.filterIndexed { senseTagIndex, _ ->
                (senseTagIndex != index)
            }
            state.copy(senseTags = senseTags)
        }
    }

    fun addSenseTag() {
        _viewState.update { state ->
            val senseTags = state.senseTags.toMutableList().apply { add("") }
            state.copy(senseTags = senseTags)
        }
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

    fun createMeeting(onDone: () -> Unit) {
        // TODO запрос на картинку, видео и создание встречи с их ID
        viewModelScope.launch {
            val value = viewState.value
            useCase.createMeeting(
                body = CreateMeetingBody(
                    name = value.title,
                    description = value.description,
                    startDate = value.run {
                        ((startDateMillis ?: 0) + (startTimeMillis ?: 0) % (60 * 60 * 24) * 1000)
                            .toDateWithGmtString()
                    },
                    endDate = value.run {
                        ((endDateMillis ?: 0L) + (endTimeMillis ?: 0) % (60 * 60 * 24) * 1000)
                            .toDateWithGmtString()
                    },
                    latitude = value.latitude,
                    longitude = value.longitude,
                    place = value.customPlace,
                    isValidated = value.isValidated,
                    isClosed = value.isClosed,
                    fee = if (value.hasFee) value.fee.toInt() else null,
                    maxParticipants = value.maxParticipants.toInt(),
                    senseTags = listOf("DNSRS", "PRTY"), // TODO value.senseTags
                    invitations = value.invitations,
                    coverId = value.coverId,
                    promoId = value.promoId
                ),
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { /* TODO пример post запроса successFlow */ }
            )
            onDone()
        }
    }
}