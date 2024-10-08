package ru.axas.heronic.screens.filters_screen

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.domain.use_case.UseCaseMeeting
import ru.axas.heronic.domain.use_case.UseCaseRegion
import ru.axas.heronic.models.api.FilterMeetingBody
import ru.axas.heronic.models.api.Region
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import javax.inject.Inject

sealed class FiltersScreenState {
    data object Init : FiltersScreenState()
    data class Success(val regions: List<Region>) : FiltersScreenState()
}

@HiltViewModel
class FiltersScreenViewModel @Inject constructor(
    private val regionUseCase: UseCaseRegion,
    private val meetingUseCase: UseCaseMeeting
) : BaseViewModel() {

    private var _viewState = MutableStateFlow<FiltersScreenState>(FiltersScreenState.Init)
    val viewState = _viewState.asStateFlow()

    fun getRegions() {
        viewModelScope.launch {
            regionUseCase.getRegions(
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { value ->
                    _viewState.update { FiltersScreenState.Success(value) }
                }
            )
        }
    }

    fun filterMeetings(filterBody: FilterMeetingBody) {
        viewModelScope.launch {
            meetingUseCase.filterMeetings(
                filterBody = filterBody,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    // закрыть экран и установить значение в датастор
                    // value -> datastore.save(value)
                }
            )
        }
    }
}