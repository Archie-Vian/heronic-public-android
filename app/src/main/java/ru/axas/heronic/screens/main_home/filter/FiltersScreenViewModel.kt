package ru.axas.heronic.screens.main_home.filter

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.extensions.toDateString
import ru.axas.heronic.base.extensions.toTimeString
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.domain.use_case.MeetingUseCase
import ru.axas.heronic.domain.use_case.RegionUseCase
import ru.axas.heronic.domain.use_case.SenseUseCase
import ru.axas.heronic.models.api.FilterMeetingBody
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.Region
import ru.axas.heronic.models.api.sense.CreateSenseBody
import ru.axas.heronic.models.api.sense.Sense
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.models.ui.SenseTag
import ru.axas.heronic.screens.common.sense.screen.SensePickerCompatibleState
import ru.axas.heronic.screens.common.sense.screen.SenseScreenCompatibleViewModel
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

data class FiltersScreenState(
    val contentState: FiltersContentState = FiltersContentState.init(),
    override val searchSenseTagValue: TextFieldValue = TextFieldValue(),
    val regions: List<Region> = emptyList(),
    val currentRegion: Region? = null,
    val startDate: Long? = null,
    val startTime: Long? = null,
    val endDate: Long? = null,
    val endTime: Long? = null,
    val startPrice: TextFieldValue = TextFieldValue(),
    val endPrice: TextFieldValue = TextFieldValue(),
    val isMeetingsOpen: Boolean = false,
    val isMeetingsCheck: Boolean = false,
    override val senseTags: List<SenseTag> = emptyList(),
    override val isSensesSearchResultEmpty: Boolean = false, // Deprecated
    val meetings: List<Meeting> = emptyList(),
    val meetingCount: Int? = null
) : SensePickerCompatibleState

private data class MeetingCountingKey(
    val regions: List<Region>,
    val currentRegion: Region?,
    val startDate: Long?,
    val startTime: Long?,
    val endDate: Long?,
    val endTime: Long?,
    val startPrice: TextFieldValue,
    val endPrice: TextFieldValue,
    val isMeetingsOpen: Boolean,
    val isMeetingsCheck: Boolean,
    val senses: List<SenseTag>
)

private fun FiltersScreenState.toMeetingCountingKey(): MeetingCountingKey {
    return MeetingCountingKey(
        regions = regions,
        currentRegion = currentRegion,
        startDate = startDate,
        startTime = startTime,
        endDate = endDate,
        endTime = endTime,
        startPrice = startPrice,
        endPrice = endPrice,
        isMeetingsOpen = isMeetingsOpen,
        isMeetingsCheck = isMeetingsCheck,
        senses = senseTags
    )
}

@OptIn(FlowPreview::class)
@HiltViewModel
class FiltersScreenViewModel @Inject constructor(
    private val regionUseCase: RegionUseCase,
    private val senseUseCase: SenseUseCase,
    private val meetingUseCase: MeetingUseCase
) : BaseViewModel(), SenseScreenCompatibleViewModel {

    private var _viewState = MutableStateFlow(FiltersScreenState())
    val viewState = _viewState.asStateFlow()

    init {
        viewModelScope.launch {
            viewState
                .debounce(300L)
                .map { it.toMeetingCountingKey() }
                .distinctUntilChanged()
                .collect {
                    countMeetings()
                }
        }

        viewModelScope.launch {
            viewState
                .debounce(500L)
                .map { it.searchSenseTagValue.text }
                .distinctUntilChanged()
                .collect {
                    getSenses(it)
                }
        }

        viewModelScope.launch {
            countMeetings()
            getRegions()
            // TODO
            // мб делать запрос по state.searchSenseTagValue в LaunchedEffect(Unit) на экране Sense?
            // иначе значения остаются при переходе на экран Sense, если их удалять из списка на предыдущем экране
            getSenses("")
        }
    }

    private suspend fun getRegions() {
        regionUseCase.getRegionsInFilter(
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { newValue ->
                _viewState.update { it.copy(regions = newValue) }
            }
        )
    }

    private suspend fun getSenses(name: String) {
        var page = 0
        var newSenses: List<Sense>?
        do {
            newSenses = senseUseCase.getSenses(
                name = name,
                page = page,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop
            )
            if (newSenses != null) {
                _viewState.update { state ->
                    val selectedSenses = state.senseTags.filter { it.selected }.toMutableList()
                    val selectedSensesCodes = selectedSenses.map { it.code }
                    selectedSenses.apply {
                        if (page != 0) {
                            addAll(state.senseTags
                                .filter { it.code !in selectedSensesCodes }
                                .map { SenseTag(it.code, it.name) })
                        }
                        addAll(newSenses
                            .filter { it.code !in selectedSensesCodes }
                            .map { SenseTag(it.code, it.name) })
                    }
                    state.copy(senseTags = selectedSenses)
                }
            }
            page++
        } while (!newSenses.isNullOrEmpty())
    }

    fun clearScreenState() {
        _viewState.update {
            it.copy(
                currentRegion = null,
                startDate = null,
                startTime = null,
                endDate = null,
                endTime = null,
                startPrice = TextFieldValue(),
                endPrice = TextFieldValue(),
                isMeetingsOpen = false,
                isMeetingsCheck = false,
                senseTags = it.senseTags.map { sense -> sense.copy(selected = false) }
            )
        }
    }

    fun updateCurrentRegion(newValue: Region) {
        _viewState.update { it.copy(currentRegion = newValue) }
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

    override fun selectSenseTag(code: String) {
        _viewState.update { state ->
            val senses = state.senseTags.map { sense ->
                if (sense.code == code) {
                    sense.copy(selected = !sense.selected)
                } else {
                    sense
                }
            }
            state.copy(senseTags = senses)
        }
    }

    override fun createSense(name: String) {
        val senses = viewState.value.senseTags.toMutableList()
        viewModelScope.launch {
            senseUseCase.createSense(
                CreateSenseBody(name),
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { newValue ->
                    _viewState.update {
                        senses.add(SenseTag(newValue.code, newValue.name))
                        it.copy(senseTags = senses)
                    }
                })
        }
    }


    fun nextState() {
        _viewState.update {
            it.copy(contentState = FiltersContentState.next())
        }
    }

    override fun prevState() {
        _viewState.update {
            it.copy(contentState = FiltersContentState.prev())
        }
    }

    override fun updateSearchSenseValue(newValue: TextFieldValue) {
        _viewState.update { it.copy(searchSenseTagValue = newValue) }
    }

    override fun onCleared() {
        FiltersContentState.clear()
        super.onCleared()
    }

    fun getFilterBody() = viewState.value.run {
        FilterMeetingBody(
            regionCode = currentRegion?.code,
            minDate = startDate?.toDateString(),
            maxDate = endDate?.toDateString(),
            minTime = startTime?.toTimeString(),
            maxTime = endTime?.toTimeString(),
            minFee = if (startPrice.text.isEmpty()) null else startPrice.text.toInt(),
            maxFee = if (endPrice.text.isEmpty()) null else endPrice.text.toInt(),
            validated = isMeetingsCheck,
            restricted = isMeetingsOpen,
            senseTagCodes = senseTags.filter { it.selected }.map { it.code }
        )
    }

    fun filterMeetings(onSuccess: (hasNext: Boolean) -> Unit) {
        viewModelScope.launch {
            meetingUseCase.filterMeetings(
                filterBody = getFilterBody(),
                page = 0,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { api ->
                    val meetings = api.data
                    val hasNext = api.meta?.paginator?.hasNext ?: false
                    if (meetings != null) {
                        _viewState.update { it.copy(meetings = meetings) }
                        onSuccess(hasNext)
                    }
                    // закрыть экран и установить значение в датастор
                    // value -> datastore.save(value)
                }
            )
        }
    }

    fun countMeetings() {
        val state = viewState.value
        viewModelScope.launch {
            meetingUseCase.countMeetings(
                filterBody = FilterMeetingBody(
                    regionCode = state.currentRegion?.code,
                    minDate = state.startDate?.toDateString(),
                    maxDate = state.endDate?.toDateString(),
                    minTime = state.startTime?.toTimeString(),
                    maxTime = state.endTime?.toTimeString(),
                    minFee = if (state.startPrice.text.isEmpty()) null else state.startPrice.text.toInt(),
                    maxFee = if (state.endPrice.text.isEmpty()) null else state.endPrice.text.toInt(),
                    validated = state.isMeetingsCheck,
                    restricted = state.isMeetingsOpen,
                    senseTagCodes = state.senseTags.filter { it.selected }.map { it.code }
                ),
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { result ->
                    _viewState.update { it.copy(meetingCount = result.count) }
                }
            )
        }
    }

//    fun clearSenseScreenState() {
//        val emptyTextFieldValue = TextFieldValue()
//        jobSearch?.cancel()
//        jobSearch = viewModelScope.launch {
//            _viewState.update {
//                it.copy(
//                    searchSenseTagValue = emptyTextFieldValue,
//                    senseTags = emptyList()
//                )
//            }
//            getSenses(emptyTextFieldValue.text)
//        }
//    }

    fun updateMeetings(meetings: List<Meeting>) {
        _viewState.update {
            it.copy(meetings = meetings)
        }
    }
}