package ru.axas.heronic.domain.use_case

import android.content.Context
import retrofit2.Response
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.errorBodyToMap
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.models.api.RudApi

suspend fun <T> getRequest(
    tag: String,
    context: Context,
    result: suspend () -> Response<RudApi<T>>,
    startFlow: () -> Unit,
    messageFlow: (String) -> Unit,
    errorFlow: () -> Unit,
    successFlow: (T) -> Unit,
) {
    startFlow.invoke()
    val response = try {
        result()
    } catch (e: Exception) {
        logE(tag, e.message.toString())
        e.printStackTrace()
        errorFlow.invoke()
        messageFlow.invoke(context.getString(R.string.text_something_wrong))
        return
    }

    if (!response.isSuccessful) {
        val errorMessage = response.errorBodyToMap()
        logE(tag, errorMessage.toString())
        val errorFlowMessage = errorMessage.description ?: response.code().toString()
        errorFlow.invoke()
        messageFlow.invoke(errorFlowMessage)
        return
    }

    if (response.body()?.status != "SUCCESS") {
        logE(tag, response.body()?.description)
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

suspend fun <T> patchRequest(
    tag: String,
    context: Context,
    result: suspend () -> Response<RudApi<T>>,
    startFlow: () -> Unit,
    messageFlow: (String) -> Unit,
    errorFlow: () -> Unit,
    successFlow: () -> Unit,
) {
    startFlow.invoke()
    val response = try {
        result()
    } catch (e: Exception) {
        logE(tag, e.message.toString())
        e.printStackTrace()
        errorFlow.invoke()
        messageFlow.invoke(context.getString(R.string.text_something_wrong))
        return
    }

    if (!response.isSuccessful) {
        val errorMessage = response.errorBodyToMap()
        logE(tag, errorMessage.toString())
        val errorFlowMessage = errorMessage.description ?: response.code().toString()
        errorFlow.invoke()
        messageFlow.invoke(errorFlowMessage)
        return
    }

    if (response.body()?.status != "SUCCESS") {
        logE(tag, response.body()?.description)
        errorFlow.invoke()
        messageFlow.invoke(
            response.body()?.description ?: context.getString(R.string.text_something_wrong)
        )
    } else {
        successFlow()
    }
}

suspend fun <T> postRequest(
    tag: String,
    context: Context,
    result: suspend () -> Response<RudApi<T>>,
    startFlow: () -> Unit,
    messageFlow: (String) -> Unit,
    errorFlow: () -> Unit,
    successFlow: () -> Unit,
) {
    startFlow.invoke()
    val response = try {
        result()
    } catch (e: Exception) {
        logE(tag, e.message.toString())
        e.printStackTrace()
        errorFlow.invoke()
        messageFlow.invoke(context.getString(R.string.text_something_wrong))
        return
    }

    if (!response.isSuccessful) {
        val errorMessage = response.errorBodyToMap()
        logE(tag, errorMessage.toString())
        val errorFlowMessage = errorMessage.description ?: response.code().toString()
        errorFlow.invoke()
        messageFlow.invoke(errorFlowMessage)
        return
    }

    if (response.body()?.status != "SUCCESS") {
        logE(tag, response.body()?.description)
        errorFlow.invoke()
        messageFlow.invoke(
            response.body()?.description ?: context.getString(R.string.text_something_wrong)
        )
    } else {
        successFlow()
    }
}

suspend fun <T> postRequest(
    tag: String,
    context: Context,
    result: suspend () -> Response<RudApi<T>>,
    startFlow: () -> Unit,
    messageFlow: (String) -> Unit,
    errorFlow: () -> Unit,
    successFlow: (T) -> Unit,
) {
    startFlow.invoke()
    val response = try {
        result()
    } catch (e: Exception) {
        logE(tag, e.message.toString())
        e.printStackTrace()
        errorFlow.invoke()
        messageFlow.invoke(context.getString(R.string.text_something_wrong))
        return
    }

    if (!response.isSuccessful) {
        val errorMessage = response.errorBodyToMap()
        logE(tag, errorMessage.toString())
        val errorFlowMessage = errorMessage.description ?: response.code().toString()
        errorFlow.invoke()
        messageFlow.invoke(errorFlowMessage)
        return
    }

    if (response.body()?.status != "SUCCESS") {
        logE(tag, response.body()?.description)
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

suspend fun <T> postRequestApi(
    tag: String,
    context: Context,
    result: suspend () -> Response<RudApi<T>>,
    startFlow: () -> Unit,
    messageFlow: (String) -> Unit,
    errorFlow: () -> Unit,
    successFlow: (RudApi<T>) -> Unit,
) {
    startFlow.invoke()
    val response = try {
        result()
    } catch (e: Exception) {
        logE(tag, e.message.toString())
        e.printStackTrace()
        errorFlow.invoke()
        messageFlow.invoke(context.getString(R.string.text_something_wrong))
        return
    }

    if (!response.isSuccessful) {
        val errorMessage = response.errorBodyToMap()
        logE(tag, errorMessage.toString())
        val errorFlowMessage = errorMessage.description ?: response.code().toString()
        errorFlow.invoke()
        messageFlow.invoke(errorFlowMessage)
        return
    }

    if (response.body()?.status != "SUCCESS") {
        logE(tag, response.body()?.description)
        errorFlow.invoke()
        messageFlow.invoke(
            response.body()?.description ?: context.getString(R.string.text_something_wrong)
        )
    } else {
        response.body()?.let(successFlow)
    }
}