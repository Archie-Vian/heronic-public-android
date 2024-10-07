package ru.axas.heronic.screens.edit_profile_screen

import android.content.Context
import android.content.res.Resources
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.UseCaseProfile
import ru.axas.heronic.models.api.UserRenomme
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val prefs: DataStorePrefs,
    private val profileApi: UseCaseProfile,
    @ApplicationContext private val context: Context
) : BaseViewModel() {

    private var _viewModelScope: CoroutineScope? = null

    private var _user = MutableStateFlow<UserRenomme?>(null)
    val user = _user.asStateFlow()

    private fun getViewModelScope(): CoroutineScope {
        if (_viewModelScope == null) {
            _viewModelScope = viewModelScope
        }
        return _viewModelScope!!
    }

    fun newNickname(new: String) {
        getViewModelScope().launch {
            profileApi.newNickname(
                nickname = new,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    getUser()
                }
            )
        }
    }

    fun newPersonal(
        newFirst: String,
        newLast: String,
        newMiddle: String
    ) {
        // TODO() - ГОТОВО? сделать отправку на сервер, когда будет бэк
        val isSuccess = when {
            newFirst.isBlank() -> {
                message(context.getString(R.string.error_empty_first_name))
                false
            }

            newLast.isBlank() -> {
                message(context.getString(R.string.error_empty_last_name))
                false
            }

            else -> true
        }
        if (isSuccess) {
            getViewModelScope().launch {
                profileApi.newNames(
                    firstname = newFirst,
                    lastname = newLast,
                    middlename = newMiddle,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = {
                        getUser()
                    }
                )
            }
        }
    }

    fun newPassword(login: String, newPassword: String, confirmPassword: String) {
        //сделать отправку на сервер, когда будет бэк
        val isSuccess = when {
            login.isBlank() -> {
                message(context.getString(R.string.error_empty_login))
                false
            }

            newPassword.isBlank() -> {
                message(context.getString(R.string.error_empty_password))
                false
            }

            confirmPassword.isBlank() -> {
                message(context.getString(R.string.error_empty_confirm_password))
                false
            }

            newPassword != confirmPassword -> {
                message(context.getString(R.string.error_password_match))
                false
            }

            else -> true
        }

        if (isSuccess) {
            getViewModelScope().launch {
                profileApi.newPassword(
                    username = login,
                    password = newPassword,
                    passwordConfirmation = confirmPassword,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = {
                        getUser()
                    }
                )
            }
        }
    }

    fun getUser() {
        getViewModelScope().launch {
            profileApi.getRenomme(
                prefs.UserData().get().id ?: "",
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    _user.value = it
                }
            )
        }
    }
}
