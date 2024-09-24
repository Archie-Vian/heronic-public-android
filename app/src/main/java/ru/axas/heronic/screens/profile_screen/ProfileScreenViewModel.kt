package ru.axas.heronic.screens.profile_screen

import android.content.res.Resources
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.data.api.ProfileApi
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.UseCaseProfile
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.User
import ru.axas.heronic.models.api.UserRenomme
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.edit_profile_screen.EditProfileScreen
import ru.axas.heronic.screens.main_home.notifications.NotificationItem
import ru.axas.heronic.screens.main_home.notifications.NotificationScreen
import ru.axas.heronic.screens.profile_screen.settings_screen.SettingsScreen
import javax.inject.Inject
@HiltViewModel
class ProfileScreenViewModel @Inject constructor(
    private val prefs: DataStorePrefs,
    private val profileApi: UseCaseProfile
): BaseViewModel() {

    private var _viewModelScope: CoroutineScope? = null

    private var _user = MutableStateFlow<UserRenomme?>(null)
    val user = _user.asStateFlow()

    private fun getViewModelScope(): CoroutineScope {
        if (_viewModelScope == null) {
            _viewModelScope = viewModelScope
        }
        return _viewModelScope!!
    }

    fun newStatus(new: String){
        getViewModelScope().launch {
            profileApi.newTitle(
                title = new,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    getUser(prefs.UserData().get().id ?: "")
                }
            )
        }
    }


    fun getUser(userId: String){
        getViewModelScope().launch{
            if (userId.isNotBlank()){
                profileApi.getRenomme(
                    userId,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = {
                        _user.value= it
                    }
                )
            } else{
                val myId = prefs.UserData().get().id
                if ( myId != null)
                    profileApi.getRenomme(
                    myId,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = {
                        _user.value= it
                    }
                )
            }
        }
    }

    fun goToEditProfile(){
        EditProfileScreen.rote(navController)
    }

    fun goToSettings(){
        SettingsScreen.rote(navController)
    }

    fun goToNotification(){
        NotificationScreen.rote(navController)
    }

}