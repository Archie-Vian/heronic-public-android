package ru.axas.heronic.screens.profile_screen

import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.screens.edit_profile_screen.EditProfileScreen
import javax.inject.Inject

class ProfileScreenViewModel @Inject constructor(

): BaseViewModel() {



    fun goToEditProfile(){
        EditProfileScreen.rote(navController)
    }
}