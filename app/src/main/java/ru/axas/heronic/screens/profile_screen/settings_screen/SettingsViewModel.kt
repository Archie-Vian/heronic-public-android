package ru.axas.heronic.screens.profile_screen.settings_screen

import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.screens.about_dev.AboutDeveloperScreen
import ru.axas.heronic.screens.edit_profile_screen.EditProfileScreen
import javax.inject.Inject

class SettingsViewModel @Inject constructor(

): BaseViewModel() {

    fun goToEditProfile(){
        EditProfileScreen.rote(navController)
    }

    fun goToAboutDeveloper(){
        AboutDeveloperScreen.rote(navController)
    }
}