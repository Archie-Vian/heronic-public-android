package ru.axas.heronic.screens.profile_screen

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.extensions.toImageBitmap
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.MediaUseCase
import ru.axas.heronic.domain.use_case.ProfileUseCase
import ru.axas.heronic.models.api.UserData
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.edit_profile_screen.EditProfileScreen
import ru.axas.heronic.screens.main_home.notifications.NotificationScreen
import ru.axas.heronic.screens.profile_screen.settings_screen.SettingsScreen
import javax.inject.Inject

sealed class ProfileScreenState {
    data object Init : ProfileScreenState()
    data class Success(
        val userData: UserData,
        val bitmap: ImageBitmap? = null
    ) : ProfileScreenState()
}

@HiltViewModel
class ProfileScreenViewModel @Inject constructor(
    private val prefs: DataStorePrefs,
    private val profileUseCase: ProfileUseCase,
    private val mediaUseCase: MediaUseCase
) : BaseViewModel() {

    private var _viewState = MutableStateFlow<ProfileScreenState>(ProfileScreenState.Init)
    val viewState = _viewState.asStateFlow()

    fun updateStatus(newStatus: String) {
        viewModelScope.launch {
            profileUseCase.updateTitle(
                title = newStatus,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    launch { getUserData(prefs.UserData().get().id ?: "") }
                }
            )
        }
    }

    suspend fun getUserData(userId: String) {
        if (userId.isNotBlank()) {
            profileUseCase.getUserData(
                userId = userId,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { value ->
                    _viewState.update { state ->
                        when (state) {
                            ProfileScreenState.Init -> ProfileScreenState.Success(value)
                            is ProfileScreenState.Success -> state.copy(value)
                        }
                    }
                }
            )
        } else {
            val myId = prefs.UserData().get().id
            logE(myId)
            myId?.let {
                profileUseCase.getUserData(
                    userId = it,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = { value ->
                        _viewState.update { state ->
                            when (state) {
                                ProfileScreenState.Init -> ProfileScreenState.Success(value)
                                is ProfileScreenState.Success -> state.copy(value)
                            }
                        }
                    }
                )
            }
        }
    }

    suspend fun getAvatar() {
        when (val state = viewState.value) {
            ProfileScreenState.Init -> return
            is ProfileScreenState.Success -> {
                logE("Avatar = ${state.userData.avatarId}")
                mediaUseCase.getAvatar(
                    avatarId = state.userData.avatarId,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = { body ->
                        _viewState.update {
                            state.copy(bitmap = body.toImageBitmap())
                        }
                    }
                )
            }
        }
    }

    fun goToEditProfile() {
        EditProfileScreen.route(navController)
    }

    fun goToSettings() {
        SettingsScreen.route(navController)
    }

    fun goToNotification() {
        NotificationScreen.route(navController)
    }
}