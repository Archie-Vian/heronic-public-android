package ru.axas.heronic.screens.edit_profile_screen

import android.content.Context
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.UseCaseProfile
import ru.axas.heronic.models.api.UserData
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import javax.inject.Inject

sealed class EditProfileScreenState {
    data object Init : EditProfileScreenState()
    data class Success(val userData: UserData) : EditProfileScreenState()
}

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val prefs: DataStorePrefs,
    private val profileApi: UseCaseProfile,
    @ApplicationContext private val context: Context
) : BaseViewModel() {
    private var _viewState = MutableStateFlow<EditProfileScreenState>(EditProfileScreenState.Init)
    val viewState = _viewState.asStateFlow()

    fun updateNickname(newNickname: String) {
        val showMessage = { message(context.getString(R.string.successful_nickname)) }
        viewModelScope.launch {
            profileApi.updateNickname(
                nickname = newNickname,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    getUserData()
                }
            )
            showMessage()
        }
    }

    fun updatePersonal(
        newFirstName: String,
        newLastName: String,
        newMiddleName: String
    ) {
        val showMessage: () -> Unit
        val isSuccess = when {
            newFirstName.isBlank() -> {
                showMessage = { message(context.getString(R.string.error_empty_first_name)) }
                false
            }

            newLastName.isBlank() -> {
                showMessage = { message(context.getString(R.string.error_empty_last_name)) }
                false
            }

            else -> {
                showMessage = { message(context.getString(R.string.successful_personal)) }
                true
            }
        }
        if (isSuccess) {
            viewModelScope.launch {
                profileApi.updateNames(
                    firstname = newFirstName,
                    lastname = newLastName,
                    middlename = newMiddleName,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = {
                        getUserData()
                    }
                )
                showMessage()
            }
        } else {
            showMessage()
        }
    }

    fun updatePassword(login: String, newPassword: String, confirmPassword: String) {
        val showMessage: () -> Unit
        val isSuccess = when {
            login.isBlank() -> {
                showMessage = { message(context.getString(R.string.error_empty_login)) }
                false
            }

            newPassword.isBlank() -> {
                showMessage = { message(context.getString(R.string.error_empty_password)) }
                false
            }

            confirmPassword.isBlank() -> {
                showMessage = { message(context.getString(R.string.error_empty_confirm_password)) }
                false
            }

            newPassword != confirmPassword -> {
                showMessage = { message(context.getString(R.string.error_password_match)) }
                false
            }

            else -> {
                showMessage = { message(context.getString(R.string.successful_password)) }
                true
            }
        }

        if (isSuccess) {
            viewModelScope.launch {
                profileApi.newPassword(
                    username = login,
                    password = newPassword,
                    passwordConfirmation = confirmPassword,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = {
                        getUserData()
                    }
                )
                showMessage()
            }
        } else {
            showMessage()
        }
    }

    fun getUserData() {
        viewModelScope.launch {
            profileApi.getUserData(
                prefs.UserData().get().id ?: "",
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { value ->
                    _viewState.update { EditProfileScreenState.Success(value) }
                }
            )
        }
    }
}