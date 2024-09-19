package ru.axas.heronic.screens.registration

import android.content.res.Resources
import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.UseCaseEntry
import ru.axas.heronic.models.api.User
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.main_home.MainHomeScreen
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val api: UseCaseEntry,
    private val prefs: DataStorePrefs
): BaseViewModel(){

    private var _viewModelScope: CoroutineScope? = null

    private var _avatar = MutableStateFlow<Bitmap?>(null)
    val avatar = _avatar.asStateFlow()

    private var _nickName = MutableStateFlow("")
    val nickName = _nickName.asStateFlow()

    private var _firstName = MutableStateFlow("")
    val firstName = _firstName.asStateFlow()

    private var _lastName = MutableStateFlow("")
    val lastName = _lastName.asStateFlow()

    private var _middleName = MutableStateFlow("")
    val middleName = _middleName.asStateFlow()

    private var _aboutMyself = MutableStateFlow("")
    val aboutMyself = _aboutMyself.asStateFlow()

    private var _login = MutableStateFlow("")
    val login = _login.asStateFlow()

    private var _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private var _confirmPassword = MutableStateFlow("")
    val confirmPassword = _confirmPassword.asStateFlow()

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

    fun saveInputs(
        nickname: String = "",
        firstName: String = "",
        lastName: String = "",
        middleName: String = "",
        aboutMyself: String = "",
        login: String = "",
        password: String = "",
        confirmPassword: String = ""){
        _nickName.value = nickname
        _firstName.value = firstName
        _lastName.value = lastName
        _middleName.value = middleName
        _aboutMyself.value = aboutMyself
        _login.value = login
        _password.value = password
        _confirmPassword.value = confirmPassword
    }

    fun finishRegistration(
        avatarImageId: String = ""
    ) {

        val isSuccess = when{
            _nickName.value.isBlank() ->{
                message(Resources.getSystem().getString(R.string.error_empty_nick_name))
                false
            }
            _firstName.value.isBlank() ->{
                message(Resources.getSystem().getString(R.string.error_empty_first_name))
                false
            }
            _lastName.value.isBlank() ->{
                message(Resources.getSystem().getString(R.string.error_empty_last_name))
                false
            }
            _login.value.isBlank() ->{
                message(Resources.getSystem().getString(R.string.error_empty_login))
                false
            }
            _password.value.isBlank() ->{
                message(Resources.getSystem().getString(R.string.error_empty_password))
                false
            }
            _confirmPassword.value.isBlank()->{
                message(Resources.getSystem().getString(R.string.error_empty_confirm_password))
                false
            }
            _confirmPassword.value != _password.value->{
                message(Resources.getSystem().getString(R.string.error_password_match))
                false
            }
            else -> true
        }
        val phone = prefs.UserData().get().phoneNumber
        val hash = prefs.getHash()
        /*Пока нет норм запросов*/
        if (isSuccess) getViewModelScope().launch{
            prefs.UserData().update{
                User(
                    id = "1",
                    nickname = _nickName.value,
                    phoneNumber = phone,
                    firstname = _firstName.value,
                    lastname = _lastName.value,
                    middlename = _middleName.value,
                    title =  _aboutMyself.value,
                    avatarImageId = avatarImageId
                )
            }
            goToMain()
//            api.creatingUser(
//                phoneNumber = phone!!,
//                hashCode = hash!!,
//                login =login,
//                nickname = nickName,
//                password = password,
//                firstName = firstName,
//                lastName = lastName,
//                middleName = middleName,
//                title = title,
//                avatarImageId = avatarImageId,
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = {
//                    gDLoaderStop()
//                    /*Что-то сделать с логином*/
//                }
//            )
        }
    }

   fun goToMain(){
       MainHomeScreen.rote(navController)
   }

}