package ru.axas.heronic.screens.verification_screen

import android.graphics.Bitmap
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.screens.about_dev.AboutDeveloperScreen
import ru.axas.heronic.screens.edit_profile_screen.EditProfileScreen
import javax.inject.Inject

@HiltViewModel
class VerificationViewModel @Inject constructor(

): BaseViewModel() {

    private var _gesturePhoto = MutableStateFlow<Bitmap?>(null)
    val gesturePhoto = _gesturePhoto.asStateFlow()

    fun setGesture(newGesture: Bitmap){
        _gesturePhoto.value = newGesture
    }

    fun clearGesture(){
        _gesturePhoto.value = null
    }


}