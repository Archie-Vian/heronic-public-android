package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.errorBodyToMap
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.data.api.media.MediaApi
import ru.axas.heronic.data.api.media.MediaResult
import ru.axas.heronic.models.api.RudApi
import javax.inject.Inject

class MediaUseCase @Inject constructor(
    private val mediaApi: MediaApi,
    @ApplicationContext private val context: Context
) {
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
            logE("${::uploadAvatar.name} 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("${::uploadAvatar.name} 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("${::uploadAvatar.name} 3", response.body()?.description)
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

    suspend fun uploadVideo(
        body: MultipartBody.Part,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (MediaResult) -> Unit,
    ) {
        startFlow.invoke()
        val response = try {
            mediaApi.uploadVideo(body = body)
        } catch (e: Exception) {
            logE("${::uploadVideo.name} 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("${::uploadVideo.name} 2", errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE("${::uploadVideo.name} 3", response.body()?.description)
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
            logE("${::getAvatar.name} 1 ${e.message.toString()}")
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE("${::getAvatar.name} 2", errorMessage.toString())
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
                        logE("${::getAvatar.name} 3", result.description)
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
    }
}