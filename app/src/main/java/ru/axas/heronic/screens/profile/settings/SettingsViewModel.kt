package ru.axas.heronic.screens.profile.settings

import androidx.navigation.NavHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.screens.about_dev.AboutDeveloperScreen
import ru.axas.heronic.screens.profile.edit.EditProfileScreen
import ru.axas.heronic.screens.splash.SplashScreen
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: DataStorePrefs
) : BaseViewModel() {

    fun goToEditProfile(navController: NavHostController) {
        EditProfileScreen.route(navController)
    }

    fun goToAboutDeveloper(navController: NavHostController) {
        AboutDeveloperScreen.route(navController)
    }

    fun executeExitUser(navController: NavHostController) {
        prefs.deleteLocalData()
        navController.popBackStack(SplashScreen.route, false)
    }
}