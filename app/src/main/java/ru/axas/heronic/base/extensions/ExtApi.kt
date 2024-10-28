package ru.axas.heronic.base.extensions

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.gson.Gson
import okhttp3.ResponseBody
import retrofit2.Response
import ru.axas.heronic.models.api.ErrorApi
import ru.axas.heronic.models.api.RudApi

fun <T> Response<T>.errorBodyToMap(): RudApi<Any> {
    val str = "UNKNOWN ERROR"
    val responseError = this.errorBody()?.string() ?: str
    return responseError.jsonToObject() ?: RudApi(
        errors = listOf(ErrorApi(code = 0, message = str)),
        status = str
    )
}

inline fun <reified T> String.jsonToObject(): T? = try {
    Gson().fromJson(this, T::class.java) ?: null
} catch (e: Exception) {
    e.printStackTrace()
    null
}

fun Any.objectToJson(): String = Gson().toJson(this)

fun <T> Response<T>.toMapResponseData(): RudApi<T> {
    val responseError = this.errorBody()?.string() ?: "UNKNOWN ERROR"
    return responseError.jsonToObject() ?: RudApi(
        data = null,
        description = responseError,
        errors = listOf(
            ErrorApi(
                additional = null,
                code = 508,
                message = responseError,
                path = null
            )
        ),
        status = responseError,
        meta = null
    )
}

fun <T> Response<RudApi<T>>.errorBodyParsing(): RudApi<T>? {
    return this.errorBody()?.string()?.jsonToObject<RudApi<T>>()
}

fun ResponseBody.toImageBitmap(): ImageBitmap {
    val bytes = this.bytes()
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    val imageBitmap = bitmap.asImageBitmap()
    return imageBitmap
}