package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.errorBodyToMap
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.data.api.user.ProfileApi
import ru.axas.heronic.models.api.NewAvatar
import ru.axas.heronic.models.api.NewNames
import ru.axas.heronic.models.api.NewNickname
import ru.axas.heronic.models.api.NewPassword
import ru.axas.heronic.models.api.NewTitle
import ru.axas.heronic.models.api.UserData
import ru.axas.heronic.models.api.UserSenseTag
import ru.axas.heronic.screens.main_home.maps.tempMeetings
import javax.inject.Inject

class UseCaseProfile @Inject constructor(
    private val api: ProfileApi,
    @ApplicationContext private val context: Context
) {
    //Реноме
    suspend fun getUserData(
        userId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (UserData) -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            api.getUserData(userId)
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
                successFlow(
                    it
//                    it.copy(
//                        meetings = tempMeetings, senseTags = listOf(
//                            UserSenseTag(
//                                code = "111",
//                                name = "Музыка",
//                                rating = 1
//                            ),
//                            UserSenseTag(
//                                code = "222",
//                                name = "Танцы",
//                                rating = 2
//                            ),
//                            UserSenseTag(
//                                code = "333",
//                                name = "Литература",
//                                rating = 3
//                            ),
//                            UserSenseTag(
//                                code = "222",
//                                name = "Танцы",
//                                rating = 2
//                            ),
//                            UserSenseTag(
//                                code = "333",
//                                name = "Литература",
//                                rating = 3
//                            ),
//                            UserSenseTag(
//                                code = "222",
//                                name = "Танцы",
//                                rating = 2
//                            ),
//                            UserSenseTag(
//                                code = "333",
//                                name = "Литература",
//                                rating = 3
//                            ),
//                            UserSenseTag(
//                                code = "333",
//                                name = "Литература",
//                                rating = 3
//                            ),
//                            UserSenseTag(
//                                code = "222",
//                                name = "Танцы",
//                                rating = 2
//                            ),
//                            UserSenseTag(
//                                code = "333",
//                                name = "Литература",
//                                rating = 3
//                            ),
//                            UserSenseTag(
//                                code = "222",
//                                name = "Танцы",
//                                rating = 2
//                            ),
//                            UserSenseTag(
//                                code = "333",
//                                name = "Литература",
//                                rating = 3
//                            ),
//                            UserSenseTag(
//                                code = "333",
//                                name = "Литература",
//                                rating = 3
//                            ),
//                            UserSenseTag(
//                                code = "222",
//                                name = "Танцы",
//                                rating = 2
//                            ),
//                            UserSenseTag(
//                                code = "333",
//                                name = "Литература",
//                                rating = 3
//                            ),
//                            UserSenseTag(
//                                code = "222",
//                                name = "Танцы",
//                                rating = 2
//                            ),
//                            UserSenseTag(
//                                code = "333",
//                                name = "Литература",
//                                rating = 3
//                            ),
//                        )
//                    )
                ) // TODO потом добавить настоящие встречи
            }
        }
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
            api.newNickname(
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
    suspend fun newTitle(
        title: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            api.newTitle(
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
            api.newAvatar(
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
            api.newNames(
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
    suspend fun newPassword(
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
            api.newPassword(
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