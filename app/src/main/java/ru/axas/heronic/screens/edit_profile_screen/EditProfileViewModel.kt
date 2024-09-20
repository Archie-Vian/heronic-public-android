package ru.axas.heronic.screens.edit_profile_screen

import android.content.res.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import ru.axas.heronic.R
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.models.api.User
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val prefs: DataStorePrefs
): BaseViewModel() {

    //Сделать загрузку аватарки когда будет бэк для этого
    val user = prefs.UserData().get()

    fun newNickname(new: String){
        //сделать отправку на сервер, когда будет бэк
        if (new.isNotBlank()){
            prefs.UserData().update{
                User(
                    id = user.id,
                    nickname = new,
                    phoneNumber = user.phoneNumber,
                    firstname = user.firstname,
                    lastname = user.lastname,
                    middlename = user.middlename,
                    title =  user.title,
                    avatarImageId = user.avatarImageId
                )
            }
        } else{
            message(Resources.getSystem().getString(R.string.error_empty_nick_name))
        }

    }

    fun newPersonal(newFirst: String, newLast: String, newMiddle: String){
        //сделать отправку на сервер, когда будет бэк
        val isSuccess = when{
            newFirst.isBlank() ->{
                message(Resources.getSystem().getString(R.string.error_empty_first_name))
                false
            }
            newLast.isBlank() ->{
                message(Resources.getSystem().getString(R.string.error_empty_last_name))
                false
            }

            else -> true
        }
        if (isSuccess){
            prefs.UserData().update{
                User(
                    id = user.id,
                    nickname = user.nickname,
                    phoneNumber = user.phoneNumber,
                    firstname = newFirst,
                    lastname = newLast,
                    middlename = newMiddle,
                    title =  user.title,
                    avatarImageId = user.avatarImageId
                )
            }
        }
    }

    fun newPassword(login: String, newPassword: String, confirmPassword: String){
        //сделать отправку на сервер, когда будет бэк
        val isSuccess = when{
            login.isBlank() ->{
                message(Resources.getSystem().getString(R.string.error_empty_login))
                false
            }
            newPassword.isBlank() ->{
                message(Resources.getSystem().getString(R.string.error_empty_password))
                false
            }
            confirmPassword.isBlank()->{
                message(Resources.getSystem().getString(R.string.error_empty_confirm_password))
                false
            }
            newPassword != confirmPassword ->{
                message(Resources.getSystem().getString(R.string.error_password_match))
                false
            }
            else -> true
        }
        if (isSuccess){
            message("Как-будто пароль обновлён")
        }
    }


}

