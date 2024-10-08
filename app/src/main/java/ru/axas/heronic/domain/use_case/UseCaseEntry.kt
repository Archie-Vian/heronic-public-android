package ru.axas.heronic.domain.use_case

import android.content.res.Resources
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.errorBodyToMap
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.data.api.auth.EntryApi
import ru.axas.heronic.models.api.CreatingUser
import ru.axas.heronic.models.api.GettingHashCode
import ru.axas.heronic.models.api.GettingUsername
import ru.axas.heronic.models.api.User
import javax.inject.Inject

class UseCaseEntry @Inject constructor(
    private val api: EntryApi
) {
    /**  Запросить смс с кодом*/
    suspend fun smsRequest(
        tel: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            api.smsRequest(tel.toRequestBody("text/plain".toMediaTypeOrNull()))
        } catch (e: Exception) {
            logE("sms request 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(Resources.getSystem().getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("sms request 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("sms request 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: Resources.getSystem()
                    .getString(R.string.text_something_wrong)
            )
        } else {
            successFlow.invoke()
        }
    }

    /**  Регистрация По Номеру Телефона И Коду Подтверждения*/
    suspend fun smsCodeInput(
        tel: String,
        code: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (GettingHashCode) -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            api.smsCodeInput(
                phone = tel.toRequestBody("text/plain".toMediaTypeOrNull()),
                code = code.toRequestBody("text/plain".toMediaTypeOrNull())
            )
        } catch (e: Exception) {
            logE("smsCodeInput 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(Resources.getSystem().getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("smsCodeInput 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("smsCodeInput 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: Resources.getSystem()
                    .getString(R.string.text_something_wrong)
            )
        } else {
            response.body()?.data?.let { hashCode ->
                successFlow.invoke(hashCode)
            }
        }
    }

    /**  Создание пользователя (завершение регистрации)*/
    suspend fun creatingUser(
        phoneNumber: String,
        hashCode: String,
        login: String,
        nickname: String,
        password: String,
        firstName: String,
        lastName: String,
        middleName: String,
        title: String,
        avatarImageId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (GettingUsername) -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            api.creatingUser(
                body = CreatingUser(
                    phoneNumber = phoneNumber,
                    hashKey = hashCode,
                    login = login,
                    nickname = nickname,
                    password = password,
                    firstname = firstName,
                    lastname = lastName,
                    middlename = middleName,
                    title = title,
                    avatarImageId = avatarImageId
                )
            )
        } catch (e: Exception) {
            logE("creating User ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(Resources.getSystem().getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("creating User", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("creating User", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: Resources.getSystem()
                    .getString(R.string.text_something_wrong)
            )
        } else {
            response.body()?.data?.let { username ->
                successFlow.invoke(username)
            }
        }
    }

    /**  Войти По Email И Постоянному Паролю*/
    suspend fun logIn(
        login: String,
        password: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (String, User) -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            api.logIn(login, password)
        } catch (e: Exception) {
            logE("logIn 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(Resources.getSystem().getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("logIn 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("logIn 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: Resources.getSystem()
                    .getString(R.string.text_something_wrong)
            )
        } else {
            if (response.headers()["Authorization"] != null && response.body()?.data != null)
                successFlow.invoke(response.headers()["Authorization"]!!, response.body()?.data!!)
        }
    }
}