package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.errorBodyToMap
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.data.api.media.MediaApi
import ru.axas.heronic.data.api.media.MediaResult
import ru.axas.heronic.data.api.user.ProfileApi
import ru.axas.heronic.models.api.NewAvatar
import ru.axas.heronic.models.api.NewNames
import ru.axas.heronic.models.api.NewNickname
import ru.axas.heronic.models.api.NewPassword
import ru.axas.heronic.models.api.NewTitle
import ru.axas.heronic.models.api.RudApi
import ru.axas.heronic.models.api.UserData
import javax.inject.Inject

class ProfileUseCase @Inject constructor(
    private val profileApi: ProfileApi,
    private val mediaApi: MediaApi,
    @ApplicationContext private val context: Context
) {
    // Реноме
    suspend fun getUserData(
        userId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (UserData) -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            profileApi.getUserData(userId)
        } catch (e: Exception) {
            logE("user renomme 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("user renomme 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("user renomme 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            response.body()?.data?.let {
                successFlow(it) // TODO потом добавить настоящие встречи
            }
        }
    }

    // TODO - Загрузка картинки (убрать в MediaUseCase)
    suspend fun uploadAvatar(
        body: MultipartBody.Part,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (MediaResult) -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            mediaApi.uploadAvatar(body = body)
        } catch (e: Exception) {
            logE("newAvatar 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("newAvatar 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("newAvatar 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            response.body()?.data?.let {
                successFlow(it)
            }
        }
    }

    // TODO - получение картинки (убрать в MediaUseCase)
    suspend fun getAvatar(
        avatarId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (ResponseBody) -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            mediaApi.getAvatar(avatarId)
        } catch (e: Exception) {
            logE("getAvatar 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("getAvatar 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        response.body()?.let { body ->
            when {
                body.contentType()?.subtype == "json" -> {
                    val json = body.string()
                    val type = serializer<RudApi<Unit>>()
                    val result = Json.decodeFromString(type, json)
                    if (result.status != "SUCCESS") {
                        logE("getAvatar 3", result.description)
                        errorFlow.invoke()
                        messageFlow.invoke(
                            result.description ?: context.getString(R.string.text_something_wrong)
                        )
                    } else {
//                        result.data?.let { successFlow(it) }
                    }
                }

                body.contentType()?.type == "image" -> {
                    body.let(successFlow)
                }

                else -> {
                    errorFlow.invoke()
                    messageFlow.invoke(context.getString(R.string.text_something_wrong))
                }
            }
        }

//        response.body()?.let(successFlow)
//        if (response.body()?.status != "SUCCESS") {
//            logE("getAvatar 3", response.body()?.description)
//            errorFlow.invoke()
//            messageFlow.invoke(
//                response.body()?.description ?: context.getString(R.string.text_something_wrong)
//            )
//        } else {
//            response.body()?.data?.let {
//                successFlow(it)
//            }
//        }
    }

    //Новый никнейм
    suspend fun updateNickname(
        nickname: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            profileApi.newNickname(
                body = NewNickname(nickname)
            )
        } catch (e: Exception) {
            logE("newNickname 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("newNickname 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("newNickname 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            successFlow()
        }
    }

    //Новый статус
    suspend fun updateTitle(
        title: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            profileApi.newTitle(
                body = NewTitle(title)
            )
        } catch (e: Exception) {
            logE("newTitle 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("newTitle 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("newTitle 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            successFlow()
        }
    }

    //Новый аватар
    suspend fun newAvatar(
        avatarId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            profileApi.newAvatar(
                body = NewAvatar(avatarId)
            )
        } catch (e: Exception) {
            logE("newAvatar 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("newAvatar 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("newAvatar 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            successFlow()
        }
    }

    //Новый аватар
    suspend fun updateNames(
        firstname: String,
        lastname: String,
        middlename: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            profileApi.newNames(
                body = NewNames(
                    firstname = firstname,
                    lastname = lastname,
                    middlename = middlename
                )
            )
        } catch (e: Exception) {
            logE("newNames 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("newNames 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("newNames 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            successFlow()
        }
    }

    //Новый пароль
    suspend fun updatePassword(
        username: String,
        password: String,
        passwordConfirmation: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            profileApi.newPassword(
                body = NewPassword(
                    username = username,
                    password = password,
                    passwordConfirmation = passwordConfirmation
                )
            )
        } catch (e: Exception) {
            logE("newPassword 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("newPassword 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("newPassword 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            successFlow()
        }
    }
}