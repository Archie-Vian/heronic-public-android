package ru.axas.heronic.screens.edit_profile_screen

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.default
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.toImageBitmap
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.MediaUseCase
import ru.axas.heronic.domain.use_case.ProfileUseCase
import ru.axas.heronic.models.api.UserData
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import java.io.File
import javax.inject.Inject

sealed class EditProfileScreenState {
    data object Init : EditProfileScreenState()
    data class Success(
        val userData: UserData,
        val bitmap: ImageBitmap? = null
    ) : EditProfileScreenState()
}

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val prefs: DataStorePrefs,
    private val profileUseCase: ProfileUseCase,
    private val mediaUseCase: MediaUseCase,
    @ApplicationContext private val context: Context
) : BaseViewModel() {

    private var _viewState = MutableStateFlow<EditProfileScreenState>(EditProfileScreenState.Init)
    val viewState = _viewState.asStateFlow()

    init {
        viewModelScope.launch {
            getUserData()
            getAvatar()
        }
    }

    fun updateNickname(newNickname: String) {
        val showMessage = { message(context.getString(R.string.successful_nickname)) }
        viewModelScope.launch {
            profileUseCase.updateNickname(
                nickname = newNickname,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    launch {
                        getUserData()
                        showMessage()
                    }
                }
            )
        }
    }

    fun updateAvatar(imagePath: String, context: Context) {
        viewModelScope.launch {
            val type = "image/jpeg"
            val file = File(imagePath)
            val compressedImageFile = Compressor.compress(context, file) {
                default(quality = 100)
            }
            val imagePart: MultipartBody.Part = compressedImageFile.path.let { path ->
                val pictureFile = File(path)
                logE("path = ${pictureFile.path}")
                logE("size = ${pictureFile.length() / 1024} KB")
                val requestBody: RequestBody = pictureFile.asRequestBody(type.toMediaTypeOrNull())

                MultipartBody.Part.createFormData(
                    "file",
                    pictureFile.name,
                    requestBody
                )
            }
            var avatarId: String? = null
            mediaUseCase.uploadAvatar(
                body = imagePart,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { result -> avatarId = result.id }
            )

            avatarId?.let { id ->
                profileUseCase.updateAvatar(
                    avatarId = id,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = { newValue ->
                        message("Фото добавлено (${compressedImageFile.length() / 1024} KB)\nID = ${newValue.avatarId}")
                        _viewState.update { state ->
                            when (state) {
                                EditProfileScreenState.Init -> state
                                is EditProfileScreenState.Success -> {
                                    state.copy(userData = state.userData.copy(avatarId = newValue.avatarId))
                                }
                            }
                        }
                        launch { getAvatar() }
                    }
                )
            }
        }
    }

    private suspend fun getAvatar() {
        when (val state = viewState.value) {
            EditProfileScreenState.Init -> return
            is EditProfileScreenState.Success -> {
                logE("Avatar = ${state.userData.avatarId}")
                mediaUseCase.getAvatar(
//                    avatarId = "2b1f11df-bcfc-4c00-ae20-efc78aa9d1ea",
                    avatarId = state.userData.avatarId,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = { body ->
                        _viewState.update {
                            state.copy(bitmap = body.toImageBitmap())
                        }
                    }
                )
            }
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
                profileUseCase.updateNames(
                    firstname = newFirstName,
                    lastname = newLastName,
                    middlename = newMiddleName,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = {
                        launch {
                            getUserData()
                            showMessage()
                        }
                    }
                )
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
                profileUseCase.updatePassword(
                    username = login,
                    password = newPassword,
                    passwordConfirmation = confirmPassword,
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = {
                        launch {
                            getUserData()
                            showMessage()
                        }
                    }
                )
            }
        } else {
            showMessage()
        }
    }

    private suspend fun getUserData() {
        profileUseCase.getUserData(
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