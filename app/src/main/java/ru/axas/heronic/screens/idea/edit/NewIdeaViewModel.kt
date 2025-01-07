package ru.axas.heronic.screens.idea.edit

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.domain.use_case.IdeaUseCase
import ru.axas.heronic.domain.use_case.MediaUseCase
import ru.axas.heronic.domain.use_case.SenseUseCase
import ru.axas.heronic.models.api.idea.Idea
import ru.axas.heronic.models.api.idea.IdeaContact
import ru.axas.heronic.models.api.idea.IdeaPrinciple
import ru.axas.heronic.models.api.idea.IdeaResource
import ru.axas.heronic.models.api.sense.CreateSenseBody
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.models.ui.SenseTag
import ru.axas.heronic.screens.meeting.create.NewMeetingContentState
import javax.inject.Inject

enum class NewIdeaContentState {
    DESCRIPTION, DETAILS, SENSES;

    companion object {
        private var currentIndex = 0

        private fun current() = entries[currentIndex]

        fun init(): NewIdeaContentState {
            return current()
        }

        fun next(): NewIdeaContentState {
            if (currentIndex + 1 < entries.size) currentIndex++ else currentIndex = 0
            return current()
        }

        fun prev(): NewIdeaContentState {
            if (currentIndex - 1 >= 0) currentIndex-- else currentIndex = entries.size - 1
            return current()
        }

        fun clear() {
            currentIndex = 0
        }
    }
}

data class NewIdeaScreenState(
    val contentState: NewMeetingContentState = NewMeetingContentState.DESCRIPTION,
    val searchSenseTagValue: TextFieldValue = TextFieldValue(),
    val title: TextFieldValue = TextFieldValue(),
    val description: TextFieldValue = TextFieldValue(),
    val senseTags: List<SenseTag> = emptyList(),
    val principles: List<IdeaPrinciple> = emptyList(),
    val resources: List<IdeaResource> = emptyList(),
    val contacts: List<IdeaContact> = emptyList(),
    val isSensesSearchResultEmpty: Boolean = false,
    val coverOriginalPath: String = "",
    val coverId: String = ""
)

@HiltViewModel
class NewIdeaViewModel @Inject constructor(
    private val ideaUseCase: IdeaUseCase,
    private val senseUseCase: SenseUseCase,
    private val mediaUseCase: MediaUseCase,
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(NewIdeaScreenState())
    val viewState = _viewState.asStateFlow()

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
                    val selectedSenses = state.senseTags.filter { it.selected }.toMutableList()
                    val selectedSensesCodes = selectedSenses.map { it.code }
                    selectedSenses.addAll(
                        newValue
                            .filter { !selectedSensesCodes.contains(it.code) }
                            .map { SenseTag(it.code, it.name) }
                    )
                    state.copy(
                        senseTags = selectedSenses,
                        isSensesSearchResultEmpty = newValue.isEmpty()
                    )
                }
            }
        )
    }

    fun createSense(name: String) {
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
                        it.copy(senseTags = senses, isSensesSearchResultEmpty = false)
                    }
                })
        }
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

}