package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.errorBodyToMap
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.data.api.user.ProfileApi
import ru.axas.heronic.models.api.ContactUser
import ru.axas.heronic.models.api.NewAvatar
import ru.axas.heronic.models.api.NewNickname
import ru.axas.heronic.models.api.NewPassword
import ru.axas.heronic.models.api.NewPersonal
import ru.axas.heronic.models.api.NewTitle
import ru.axas.heronic.models.api.UserData
import javax.inject.Inject

class ProfileUseCase @Inject constructor(
    private val profileApi: ProfileApi,
    @ApplicationContext private val context: Context
) {
    private val getFunctionName get() = Throwable().stackTrace[0].methodName

    // Реноме
    suspend fun getUserData(
        userId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (UserData) -> Unit,
    ) {
        val functionName = ::getUserData.name
        startFlow.invoke()
        val response = try {
            profileApi.getUserData(userId)
        } catch (e: Exception) {
            logE("$functionName 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("$functionName 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("$functionName 3", response.body()?.description)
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

    // Новый аватар
    suspend fun updateAvatar(
        avatarId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (NewAvatar) -> Unit,
    ) {
        val functionName = ::updateAvatar.name
        startFlow.invoke()
        val response = try {
            profileApi.updateAvatar(body = NewAvatar(avatarId))
        } catch (e: Exception) {
            logE("$functionName 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("$functionName 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("$functionName 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            response.body()?.data?.let(successFlow)
        }
    }

    // Новый никнейм
    suspend fun updateNickname(
        nickname: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            profileApi.updateNickname(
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

    // Новый статус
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

    // Новые персональные данные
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
            profileApi.updatePersonal(
                body = NewPersonal(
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

    // Новый пароль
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

    // Добавить/удалить контакт TODO
    suspend fun addOrRemoveContact(
        username: String,
        password: String,
        passwordConfirmation: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        val functionName = ::addOrRemoveContact.name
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
            logE("$functionName 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("$functionName 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("$functionName 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            successFlow()
        }
    }

    // Отслеживать контакт TODO
    suspend fun watchOrNoContact(
        username: String,
        password: String,
        passwordConfirmation: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        val functionName = ::watchOrNoContact.name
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
            logE("$functionName 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("$functionName 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("$functionName 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            successFlow()
        }
    }

    // Все контакты
    suspend fun getContacts(
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<ContactUser>) -> Unit,
    ) {
        val functionName = getFunctionName
        startFlow.invoke()
        val response = try {
            profileApi.getContacts()
        } catch (e: Exception) {
            logE("$functionName 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("$functionName 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("$functionName 3", response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            logE("$functionName Всё с кайфом 444444", response.body()?.description)
            response.body()?.data?.let {
                successFlow(it)
            }
        }
    }
}