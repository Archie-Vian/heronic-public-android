package ru.axas.heronic.screens.profile.detail

import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.MediaUseCase
import ru.axas.heronic.domain.use_case.MeetingUseCase
import ru.axas.heronic.domain.use_case.ProfileUseCase
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.UserData
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.main_home.notification.NotificationScreen
import ru.axas.heronic.screens.meeting.detail.MeetingScreen
import ru.axas.heronic.screens.profile.edit.EditProfileScreen
import ru.axas.heronic.screens.profile.settings.SettingsScreen

data class ProfileScreenState(
    val userData: UserData? = null,
//    val bitmap: ImageBitmap? = null,
    val favoriteMeetings: List<Meeting> = emptyList(),
    val recentMeetings: List<Meeting> = emptyList(),
    val myMeetings: List<Meeting> = emptyList(),
    val token: String = ""
)

@HiltViewModel(assistedFactory = ProfileViewModel.Factory::class)
class ProfileViewModel @AssistedInject constructor(
    @Assisted userId: String,
    private val prefs: DataStorePrefs,
    private val profileUseCase: ProfileUseCase,
    private val mediaUseCase: MediaUseCase,
    private val meetingUseCase: MeetingUseCase
) : BaseViewModel() {

    private var _viewState = MutableStateFlow(
        ProfileScreenState(
            token = prefs.TokenData().getToken() ?: ""
        )
    )
    val viewState = _viewState.asStateFlow()

    init {
        viewModelScope.launch {
            getScreenData(userId)
        }
    }

    fun updateStatus(newStatus: String) {
        viewModelScope.launch {
            profileUseCase.updateTitle(
                title = newStatus,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    launch {
                        getUserData(prefs.UserData().get().id ?: "")
                    }
                }
            )
        }
    }

    private suspend fun getUserData(userId: String) {
//        if (userId.isNotBlank()) {
//            profileUseCase.getUserData(
//                userId = userId,
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = { value ->
//                    _viewState.update { state ->
//                        when (state) {
//                            ProfileScreenState.Init -> ProfileScreenState.Success(value)
//                            is ProfileScreenState.Success -> state.copy(value)
//                        }
//                    }
//                }
//            )
//        } else {
//            val myId = prefs.UserData().get().id
//            logE("User ID = $myId")
//            myId?.let {
//            }
//        }
        profileUseCase.getUserData(
            userId = getTrueUserId(userId),
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { value ->
                _viewState.update { state ->
                    state.copy(userData = value)
                }
            }
        )
    }

//    private suspend fun getAvatar() {
//        viewState.value.userData?.let { user ->
//            mediaUseCase.getAvatar(
//                avatarId = user.avatarId,
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = { body ->
//                    _viewState.update { state ->
//                        state.copy(bitmap = body.toImageBitmap())
//                    }
//                }
//            )
//        }
//    }

    private suspend fun getFavoriteMeetings() {
        viewState.value.userData?.let { user ->
            meetingUseCase.getFavoriteMeetings(
                userId = user.id,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { newValue ->
                    _viewState.update { state ->
                        state.copy(favoriteMeetings = newValue)
                    }
                }
            )
        }
    }

    private suspend fun getRecentMeetings() {
        viewState.value.userData?.let { user ->
            meetingUseCase.getRecentMeetings(
                userId = user.id,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { newValue ->
                    _viewState.update { state ->
                        state.copy(recentMeetings = newValue)
                    }
                }
            )
        }
    }

    private suspend fun getMyMeetings() {
        val state = viewState.value
        meetingUseCase.getMyMeetings(
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { newValue ->
                _viewState.update {
                    state.copy(myMeetings = newValue)
                }
            }
        )
    }

    private suspend fun getScreenData(userId: String) {
        getUserData(userId)
//        getAvatar()
        getFavoriteMeetings()
        getRecentMeetings()
        getMyMeetings()
    }

    fun addOrRemoveContact() {
        viewState.value.userData?.let { user ->
            viewModelScope.launch {
                profileUseCase.addOrRemoveContact(
                    userId = user.id,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = { newValue ->
                        _viewState.update { state ->
                            state.copy(
                                userData = user.copy(
                                    inContacts = newValue
                                )
                            )
                        }
                        message(
                            if (newValue) "Пользователь добавлен в контакты"
                            else "Пользователь удалён из контактов"
                        )
                    }
                )
            }
        }
    }

    fun watchOrNoContact() {
        viewState.value.userData?.let { user ->
            viewModelScope.launch {
                profileUseCase.watchOrNoContact(
                    userId = user.id,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = { newValue ->
                        _viewState.update { state ->
                            state.copy(
                                userData = user.copy(
                                    inWatchList = newValue
                                )
                            )
                        }
                        message(
                            if (newValue) "Вы подписались на события пользователя"
                            else "Вы отписались от событий пользователя"
                        )
                    }
                )
            }
        }
    }

    fun goToEditProfile(navController: NavHostController) {
        EditProfileScreen.route(navController)
    }

    fun goToSettings(navController: NavHostController) {
        SettingsScreen.route(navController)
    }

    fun goToNotification(navController: NavHostController) {
        NotificationScreen.route(navController)
    }

    fun goToMeetingScreen(navController: NavHostController, meetingId: String) {
        MeetingScreen.route(navController, meetingId)
    }

    fun goToProfileScreen(navController: NavHostController, userId: String) {
        ProfileScreen.route(navController, userId)
    }

    private fun getTrueUserId(userId: String) = userId.ifBlank {
//        logE("RECEIVE User ID = $userId")
        prefs.UserData().get().id.apply {
            logE("User ID = $this")
        } ?: ""
    }

    @AssistedFactory
    interface Factory {
        fun create(userId: String): ProfileViewModel
    }
}