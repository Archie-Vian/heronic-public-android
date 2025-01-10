package ru.axas.heronic.screens.community

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.ProfileUseCase
import ru.axas.heronic.domain.use_case.RegionUseCase
import ru.axas.heronic.domain.use_case.SenseUseCase
import ru.axas.heronic.models.api.sense.Ideolog
import ru.axas.heronic.models.api.sense.MarketSense
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.models.ui.NextDirection
import ru.axas.heronic.models.ui.User
import ru.axas.heronic.screens.community.model.RegionHierarchy
import ru.axas.heronic.screens.profile.detail.ProfileScreen
import javax.inject.Inject

enum class CommunityContentState {
    CONTACTS, SENSES, IDEOLOGS
}

data class CommunityScreenState(
    val contentState: CommunityContentState = CommunityContentState.CONTACTS,
    val nextDirection: NextDirection = NextDirection.RIGHT,
    val searchUserValue: TextFieldValue = TextFieldValue(),
    val searchSenseValue: TextFieldValue = TextFieldValue(),
    val contacts: List<User> = emptyList(),
    val senses: List<MarketSense> = emptyList(),
    val ideologs: List<Ideolog> = emptyList(),
    val regions: List<RegionHierarchy> = emptyList(),
    val savedRegion: RegionHierarchy? = null,
    val ideologsRegionPath: String? = null,
    val ideologsSenseCode: String? = null,
    val token: String = ""
)

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val profileUseCase: ProfileUseCase,
    private val senseUseCase: SenseUseCase,
    private val regionUseCase: RegionUseCase,
    prefs: DataStorePrefs
) : BaseViewModel() {

    private var _viewState = MutableStateFlow(
        CommunityScreenState(
            token = prefs.TokenData().getToken() ?: ""
        )
    )
    val viewState = _viewState.asStateFlow()

    private var jobSearch: Job? = null

    init {
        viewModelScope.launch {
            getContacts("")
            getMarketSenses("", "ALL")
            getRegions()
        }
    }

    private suspend fun getContacts(name: String) {
        profileUseCase.getContacts(
            name = name,
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { value ->
                _viewState.update {
                    it.copy(contacts = value.map { user ->
                        User(
                            id = user.id,
                            fullName = user.fullName,
                            status = user.status,
                            nickname = user.nickname,
                            avatarId = user.avatarId
                        )
                    })
                }
            }
        )
    }

    fun updateSearchUserValue(newValue: TextFieldValue) {
        jobSearch?.cancel()
        jobSearch = viewModelScope.launch {
            _viewState.update { it.copy(searchUserValue = newValue) }
            delay(500L)
            getContacts(newValue.text)
        }
    }

    private suspend fun getMarketSenses(name: String, regionCode: String) {
        senseUseCase.getMarketSenses(
            name = name,
            regionCode = regionCode,
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { value ->
                _viewState.update {
                    it.copy(senses = value)
                }
            }
        )
    }

    private suspend fun getRegions() {
        regionUseCase.getRegionsInSenses(
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { regions ->
                _viewState.update { state ->
                    val flatRegions = regions.map { region ->
                        RegionHierarchy(
                            id = region.id,
                            code = region.code,
                            name = region.name,
                            path = region.path,
                            score = region.score ?: 0
                        )
                    }
                    state.copy(regions = RegionHierarchy.build(flatRegions))
                }
            }
        )
    }

    fun updateDataForContentStateIdeologs(regionPath: String, senseCode: String) {
        _viewState.update {
            it.copy(
                ideologsRegionPath = regionPath,
                ideologsSenseCode = senseCode
            )
        }
    }

    suspend fun getIdeologs() {
        val state = viewState.value
        senseUseCase.getIdeologs(
            region = state.ideologsRegionPath ?: "",
            code = state.ideologsSenseCode ?: "",
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { value ->
                _viewState.update {
                    it.copy(ideologs = value)
                }
            }
        )
    }

    fun setContentStateContacts() {
        _viewState.update { it.copy(contentState = CommunityContentState.CONTACTS) }
    }

    fun setContentStateSenses() {
        _viewState.update { it.copy(contentState = CommunityContentState.SENSES) }
    }

    fun setContentStateIdeologs() {
        _viewState.update { it.copy(contentState = CommunityContentState.IDEOLOGS) }
    }

    fun setNextDirectionRight() {
        _viewState.update { it.copy(nextDirection = NextDirection.RIGHT) }
    }

    fun setNextDirectionLeft() {
        _viewState.update { it.copy(nextDirection = NextDirection.LEFT) }
    }

    fun saveRegion(value: RegionHierarchy?) {
        _viewState.update {
            it.copy(savedRegion = value)
        }
        updateSearchSenseValue(
            textFieldValue = viewState.value.searchSenseValue,
            regionCode = value?.code ?: "ALL"
        )
    }

    fun goToProfile(userId: String, navController: NavHostController) {
        ProfileScreen.route(navController, userId)
    }

    fun updateSearchSenseValue(textFieldValue: TextFieldValue, regionCode: String) {
        jobSearch?.cancel()
        jobSearch = viewModelScope.launch {
            _viewState.update { it.copy(searchSenseValue = textFieldValue) }
            delay(500L)
            getMarketSenses(textFieldValue.text, regionCode)
        }
    }
}