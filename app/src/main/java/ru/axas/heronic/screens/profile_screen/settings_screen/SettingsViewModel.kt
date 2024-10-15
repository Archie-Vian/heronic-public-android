package ru.axas.heronic.screens.profile_screen.settings_screen

import dagger.hilt.android.lifecycle.HiltViewModel
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.screens.about_dev.AboutDeveloperScreen
import ru.axas.heronic.screens.edit_profile_screen.EditProfileScreen
import ru.axas.heronic.screens.splash.Splash
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: DataStorePrefs
): BaseViewModel() {

    fun goToEditProfile(){
        EditProfileScreen.route(navController)
    }

    fun goToAboutDeveloper(){
        AboutDeveloperScreen.route(navController)
    }

    fun executeExitUser() {
        prefs.deleteLocalData()
        navController.popBackStack(Splash.route, false)
    }
}