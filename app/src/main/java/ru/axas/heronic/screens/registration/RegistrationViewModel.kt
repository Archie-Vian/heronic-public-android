package ru.axas.heronic.screens.registration

import android.graphics.Bitmap
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.UseCaseEntry
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val api: UseCaseEntry,
    private val prefs: DataStorePrefs
): BaseViewModel(){

    private var _viewModelScope: CoroutineScope? = null

    private var _avatar = MutableStateFlow<Bitmap?>(null)
    val avatar = _avatar.asStateFlow()

    private var _isVerification = MutableStateFlow(false)
    val isVerification = _isVerification.asStateFlow()

    private var _gesturePhoto = MutableStateFlow<Bitmap?>(null)
    val gesturePhoto = _gesturePhoto.asStateFlow()

    private fun getViewModelScope(): CoroutineScope {
        if (_viewModelScope == null) {
            _viewModelScope = viewModelScope
        }
        return _viewModelScope!!
    }

    fun goToVerification(){
        _isVerification.value = true
    }

    fun goBackPrev(){
        _isVerification.value = false
    }

    fun setAvatar(newAvatar: Bitmap){
        _avatar.value = newAvatar
    }

    fun setGesture(newGesture: Bitmap){
        _gesturePhoto.value = newGesture
    }

    fun clearGesture(){
        _gesturePhoto.value = null
    }

    fun finishRegistration(
        login: String,
        nickName: String,
        password: String,
        firstName: String,
        lastName: String,
        middleName: String,
        title: String,
        avatarImageId: String = ""
    ) {

        val isSuccess = when{
            login.isBlank() ->{
                message("Введите логин")
                false
            }
            nickName.isBlank() ->{
                message("Введите ник")
                false
            }
            password.isBlank() ->{
                message("Введите пароль")
                false
            }
            firstName.isBlank() ->{
                message("Введите имя")
                false
            }
            lastName.isBlank() ->{
                message("Введите фамилию")
                false
            }
            else -> true
        }
        val phone = prefs.UserData().get().phoneNumber
        val hash = prefs.getHash()
        if (isSuccess) getViewModelScope().launch{
            api.creatingUser(
                phoneNumber = phone!!,
                hashCode = hash!!,
                login =login,
                nickname = nickName,
                password = password,
                firstName = firstName,
                lastName = lastName,
                middleName = middleName,
                title = title,
                avatarImageId = avatarImageId,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    gDLoaderStop()
                    /*Что-то сделать с логином*/
                }
            )
        }
    }

   fun goToMain(){
       /*TODO*/
   }

}