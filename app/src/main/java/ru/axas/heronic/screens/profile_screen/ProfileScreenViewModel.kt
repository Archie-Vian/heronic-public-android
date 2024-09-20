package ru.axas.heronic.screens.profile_screen

import android.content.res.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.axas.heronic.R
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.User
import ru.axas.heronic.screens.edit_profile_screen.EditProfileScreen
import ru.axas.heronic.screens.main_home.notifications.NotificationItem
import ru.axas.heronic.screens.main_home.notifications.NotificationScreen
import ru.axas.heronic.screens.profile_screen.settings_screen.SettingsScreen
import javax.inject.Inject
@HiltViewModel
class ProfileScreenViewModel @Inject constructor(
    private val prefs: DataStorePrefs
): BaseViewModel() {


    private var _user = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    fun newStatus(new: String){
        //сделать отправку на сервер, когда будет бэк
        prefs.UserData().update{
            User(
                id = user.value?.id,
                nickname = user.value?.nickname,
                phoneNumber = user.value?.phoneNumber,
                firstname = user.value?.firstname,
                lastname = user.value?.lastname,
                middlename = user.value?.middlename,
                title =  new,
                avatarImageId = user.value?.avatarImageId
            )
        }
        getUser()
    }

    fun getUser(){
        _user.value = prefs.UserData().get()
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