package ru.axas.heronic.screens.community

import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.domain.use_case.ProfileUseCase
import ru.axas.heronic.domain.use_case.RegionUseCase
import ru.axas.heronic.domain.use_case.SenseUseCase
import ru.axas.heronic.models.api.sense.MarketSense
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.models.ui.NextDirection
import ru.axas.heronic.screens.community.model.RegionHierarchy
import ru.axas.heronic.screens.community.model.User
import ru.axas.heronic.screens.profile.detail.ProfileScreen
import javax.inject.Inject

enum class CommunityContentState {
    CONTACTS, SENSES, IDEOLOGS
}

data class CommunityScreenState(
    val contentState: CommunityContentState = CommunityContentState.CONTACTS,
    val nextDirection: NextDirection = NextDirection.RIGHT,
    val contacts: List<User> = emptyList(),
    val senses: List<MarketSense> = emptyList(),
    val ideologs: List<User> = emptyList(),
    val regions: List<RegionHierarchy> = emptyList(),
    val selectedRegionInRegions: RegionHierarchy? = null,
    val selectedRegionInSenses: RegionHierarchy? = null,
)

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val profileUseCase: ProfileUseCase,
    private val senseUseCase: SenseUseCase,
    private val regionUseCase: RegionUseCase
) : BaseViewModel() {

    private var _viewState = MutableStateFlow(CommunityScreenState())
    val viewState = _viewState.asStateFlow()

    init {
        viewModelScope.launch {
            getContacts()
            getMarketSenses()
            getRegions()
        }
    }

    private suspend fun getContacts() {
        profileUseCase.getContacts(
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

    private suspend fun getMarketSenses() {
        senseUseCase.getMarketSenses(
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

    fun selectRegionInRegions(value: RegionHierarchy) {
        _viewState.update { it.copy(selectedRegionInRegions = value) }
    }

    fun selectRegionInSenses(value: RegionHierarchy?) {
        _viewState.update { it.copy(selectedRegionInSenses = value) }
    }

    fun goToProfile(userId: String, navController: NavHostController) {
        ProfileScreen.route(navController, userId)
    }
}