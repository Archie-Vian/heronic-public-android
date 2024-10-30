package ru.axas.heronic.screens.filters_screen

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.domain.use_case.SenseUseCase
import ru.axas.heronic.domain.use_case.UseCaseRegion
import ru.axas.heronic.models.api.Region
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.filters_screen.model.SenseTag
import javax.inject.Inject

enum class FiltersContentState {
    FILTERS, SENSES;

    companion object {
        private var currentIndex = 0

        private fun current() = entries[currentIndex]

        fun init(): FiltersContentState {
            return current()
        }

        fun next(): FiltersContentState {
            if (currentIndex + 1 < entries.size) currentIndex++ else currentIndex = 0
            return current()
        }

        fun prev(): FiltersContentState {
            if (currentIndex - 1 >= 0) currentIndex-- else currentIndex = entries.size - 1
            return current()
        }

        fun clear() {
            currentIndex = 0
        }
    }
}

//class FiltersContentState {
//    private var currentIndex = 0
//
//    private fun currentState() = Value.entries[currentIndex]
//
//    fun nextState() {
//        if (currentIndex + 1 < Value.entries.size) currentIndex++ else currentIndex = 0
//    }
//
//    fun prevState() {
//        if (currentIndex - 1 >= 0) currentIndex-- else currentIndex = Value.entries.size - 1
//    }
//
//    enum class Value {
//        FILTERS, SENSES
//    }
//}

data class FiltersScreenState(
    val contentState: FiltersContentState = FiltersContentState.init(),
    val searchSenseValue: TextFieldValue = TextFieldValue(),
    val regions: List<Region> = emptyList(),
    val currentRegion: TextFieldValue = TextFieldValue(),
    val startDate: Long? = null,
    val startTime: Long? = null,
    val endDate: Long? = null,
    val endTime: Long? = null,
    val startPrice: TextFieldValue = TextFieldValue(),
    val endPrice: TextFieldValue = TextFieldValue(),
    val isMeetingsOpen: Boolean = false,
    val isMeetingsCheck: Boolean = false,
    val senses: List<SenseTag> = emptyList()
)

@HiltViewModel
class FiltersScreenViewModel @Inject constructor(
    private val regionUseCase: UseCaseRegion,
    private val senseUseCase: SenseUseCase
) : BaseViewModel() {

    private var _viewState = MutableStateFlow(FiltersScreenState())
    val viewState = _viewState.asStateFlow()

    private var jobSearch: Job? = null

    init {
        viewModelScope.launch {
            getRegions()
            getSenses("")
        }
    }

    suspend fun getRegions() {
        regionUseCase.getRegions(
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { newValue ->
                _viewState.update { it.copy(regions = newValue) }
            }
        )
    }

    suspend fun getSenses(name: String) {
        senseUseCase.getSenses(
            name = name,
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { newValue ->
                _viewState.update { state ->
                    state.copy(senses = newValue.map {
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

    fun clearScreenState() {
        _viewState.update {
            it.copy(
                currentRegion = TextFieldValue(),
                startDate = null,
                startTime = null,
                endDate = null,
                endTime = null,
                startPrice = TextFieldValue(),
                endPrice = TextFieldValue(),
                isMeetingsOpen = false,
                isMeetingsCheck = false,
                senses = it.senses.map { sense -> sense.copy(selected = false) }
            )
        }
    }

    fun updateCurrentRegion(newValue: String) {
        _viewState.update { it.copy(currentRegion = TextFieldValue(newValue)) }
    }

    fun updateStartDate(newValue: Long) {
        _viewState.update { it.copy(startDate = newValue) }
    }

    fun updateEndDate(newValue: Long) {
        _viewState.update { it.copy(endDate = newValue) }
    }

    fun updateStartTime(newValue: Long) {
        _viewState.update { it.copy(startTime = newValue) }
    }

    fun updateEndTime(newValue: Long) {
        _viewState.update { it.copy(endTime = newValue) }
    }

    fun updateStartPrice(newValue: TextFieldValue) {
        _viewState.update { it.copy(startPrice = newValue) }
    }

    fun updateEndPrice(newValue: TextFieldValue) {
        _viewState.update { it.copy(endPrice = newValue) }
    }

    fun updateIsMeetingOpen(newValue: Boolean) {
        _viewState.update { it.copy(isMeetingsOpen = newValue) }
    }

    fun updateIsMeetingCheck(newValue: Boolean) {
        _viewState.update { it.copy(isMeetingsCheck = newValue) }
    }

    fun selectSense(code: String) {
        _viewState.update { state ->
            val senses = state.senses.map { sense ->
                if (sense.code == code) {
                    sense.copy(selected = !sense.selected)
                } else {
                    sense
                }
            }
            state.copy(senses = senses)
        }
    }

    fun nextState() {
        _viewState.update {
            it.copy(contentState = FiltersContentState.next())
        }
    }

    fun prevState() {
        _viewState.update {
            it.copy(contentState = FiltersContentState.prev())
        }
    }

    fun updateSearchSenseValue(newValue: TextFieldValue) {
        jobSearch?.cancel()
        jobSearch = viewModelScope.launch {
            _viewState.update { it.copy(searchSenseValue = newValue) }
            delay(500L)
            getSenses(newValue.text)
        }
    }

    override fun onCleared() {
        FiltersContentState.clear()
        super.onCleared()
    }

//    fun filterMeetings(filterBody: FilterMeetingBody) {
//        viewModelScope.launch {
//            meetingUseCase.filterMeetings(
//                filterBody = filterBody,
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = {
//                    // закрыть экран и установить значение в датастор
//                    // value -> datastore.save(value)
//                }
//            )
//        }
//    }
}