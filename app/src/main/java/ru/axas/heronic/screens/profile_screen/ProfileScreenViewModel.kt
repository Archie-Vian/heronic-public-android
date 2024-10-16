package ru.axas.heronic.screens.profile_screen

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.UseCaseProfile
import ru.axas.heronic.models.api.UserData
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.edit_profile_screen.EditProfileScreen
import ru.axas.heronic.screens.main_home.notifications.NotificationScreen
import ru.axas.heronic.screens.profile_screen.settings_screen.SettingsScreen
import javax.inject.Inject

sealed class ProfileScreenState {
    data object Init : ProfileScreenState()
    data class Success(val userData: UserData) : ProfileScreenState()
}

@HiltViewModel
class ProfileScreenViewModel @Inject constructor(
    private val prefs: DataStorePrefs,
    private val profileApi: UseCaseProfile
) : BaseViewModel() {
    private var _viewState = MutableStateFlow<ProfileScreenState>(ProfileScreenState.Init)
    val viewState = _viewState.asStateFlow()

    private val myId = "37abbc9c-099f-4133-948c-cdfc27e05dec"

//    fun newStatus(new: String) {
//        viewModelScope.launch {
//            profileApi.newTitle(
//                title = new,
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = {
//                    getUserData(prefs.UserData().get().id ?: "")
//                }
//            )
//        }
//    }

    fun newStatus(new: String) {
        viewModelScope.launch {
            profileApi.newTitle(
                title = new,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    getUserData(myId)
                }
            )
        }
    }

//    fun getUserData(userId: String) {
//        viewModelScope.launch {
//            if (userId.isNotBlank()) {
//                profileApi.getUserData(
//                    userId = userId,
//                    startFlow = ::gDLoaderStart,
//                    messageFlow = ::message,
//                    errorFlow = ::gDLoaderStop,
//                    successFlow = { value ->
//                        _viewState.update {
//                            ProfileScreenState.Success(value)
//                        }
//                    }
//                )
//            } else {
//                val myId = prefs.UserData().get().id
////                val myId = "37abbc9c-099f-4133-948c-cdfc27e05dec"
//                if (myId != null)
//                    profileApi.getUserData(
//                        userId = myId,
//                        startFlow = ::gDLoaderStart,
//                        messageFlow = ::message,
//                        errorFlow = ::gDLoaderStop,
//                        successFlow = { value ->
//                            _viewState.update { ProfileScreenState.Success(value) }
//                        }
//                    )
//            }
//        }
//    }

    fun getUserData(userId: String) {
        viewModelScope.launch {
            if (userId.isNotBlank()) {
                profileApi.getUserData(
                    userId = userId,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = { value ->
                        _viewState.update {
                            ProfileScreenState.Success(value)
                        }
                    }
                )
            } else {
                profileApi.getUserData(
                    userId = myId,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = { value ->
                        _viewState.update { ProfileScreenState.Success(value) }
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