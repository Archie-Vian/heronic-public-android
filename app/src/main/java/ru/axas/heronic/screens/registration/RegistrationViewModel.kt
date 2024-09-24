package ru.axas.heronic.screens.registration

import android.content.Context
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


    private fun getViewModelScope(): CoroutineScope {
        if (_viewModelScope == null) {
            _viewModelScope = viewModelScope
        }
        return _viewModelScope!!
    }

    fun setAvatar(newAvatar: Bitmap){
        _avatar.value = newAvatar
    }

    fun finishRegistration(
        avatarImageId: String = "",
        nickname: String = "",
        firstName: String = "",
        lastName: String = "",
        middleName: String = "",
        aboutMyself: String = "",
        login: String = "",
        password: String = "",
        confirmPassword: String = "",
        context: Context
    ) {

        val isSuccess = when{
            nickname.isBlank() ->{
                message(context.getString(R.string.error_empty_nick_name))
                false
            }
            firstName.isBlank() ->{
                message(context.getString(R.string.error_empty_first_name))
                false
            }
            lastName.isBlank() ->{
                message(context.getString(R.string.error_empty_last_name))
                false
            }
            login.isBlank() ->{
                message(context.getString(R.string.error_empty_login))
                false
            }
            password.isBlank() ->{
                message(context.getString(R.string.error_empty_password))
                false
            }
            confirmPassword.isBlank() ->{
                message(context.getString(R.string.error_empty_confirm_password))
                false
            }
            password != confirmPassword ->{
                message(context.getString(R.string.error_password_match))
                false
            }
            else -> true
        }
        val phone = prefs.UserData().get().phoneNumber
        val hash = prefs.getHash()
        if (isSuccess) getViewModelScope().launch{
//            prefs.UserData().update{
//                User(
//                    id = "1",
//                    nickname = _nickName.value,
//                    phoneNumber = phone,
//                    firstname = _firstName.value,
//                    lastname = _lastName.value,
//                    middlename = _middleName.value,
//                    title =  _aboutMyself.value,
//                    avatarImageId = avatarImageId
//                )
//            }
            api.creatingUser(
                phoneNumber = phone!!,
                hashCode = hash!!,
                login =login,
                nickname = nickname,
                password = password,
                firstName = firstName,
                lastName = lastName,
                middleName = middleName,
                title = aboutMyself,
                avatarImageId = avatarImageId,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    gDLoaderStop()
                    getViewModelScope().launch{
                        api.logIn(
                            login = login,
                            password = password,
                            startFlow = ::gDLoaderStart,
                            messageFlow = ::message,
                            errorFlow = ::gDLoaderStop,
                            successFlow = { token, user ->
                                prefs.TokenData().putToken(token)
                                prefs.UserData().update { user }
                                goToMain()
                            }
                        )
                    }
                }
            )
        }
    }

   fun goToMain(){
       MainHomeScreen.rote(navController)
   }

}