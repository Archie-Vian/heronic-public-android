package ru.axas.heronic.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.models.api.RudApi
import ru.axas.heronic.base.extensions.objectToJson
import ru.axas.heronic.base.extensions.objectToJson
import ru.axas.heronic.models.api.ErrorApi
import java.net.SocketTimeoutException

class RequestInterceptor(private val prefs: DataStorePrefs) : Interceptor {

    private data class Tokens(
        val token: String? = null,
        val tokenFirebase: String? = null
    )

    override fun intercept(chain: Interceptor.Chain): Response {
//        val token = Tokens(prefs.TokenData().getToken(), prefs.TokenData().getTokenFirebase())
        val newRequest = chain.request()
            .newBuilder().apply {
//                addHeader("Content-Type", "application/json")
//                if (token.token != null && token.token.length > 10)
//                    addHeader("Authorization", "Bearer ${token.token}")
//                if (token.tokenFirebase != null && token.tokenFirebase.length > 10)
//                    addHeader("x-firebase-token", "${token.tokenFirebase}")
            }.build()

        try {
            return chain.proceed(newRequest)
        } catch (e: Exception) {
            val message: String
            val code = 508
            val interceptorCode: RudApi<String> = when (e) {
                is SocketTimeoutException -> {
                    message = e.message.toString()
                    RudApi(
                        description = message,
                        errors = listOf(
                            ErrorApi(
                                code = code,
                                message = message,
                            )
                        ),
                        status = message,
                    )
                }

                else -> {
                    message = e.message.toString()
                    RudApi(
                        description = message,
                        errors = listOf(
                            ErrorApi(
                                code = code,
                                message = message,
                            )
                        ),
                        status = message,
                    )
                }
            }
            return Response.Builder()
                .request(newRequest)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message(message)
                .body(interceptorCode.objectToJson().toResponseBody()).build()
        }
    }

//    private suspend fun getToken(): Tokens {
//        var token: String? = null
//        var tokenFirebase: String? = null
//        val waitFor = CoroutineScope(Dispatchers.IO).async {
//            token = prefs.TokenData().getToken()
//            tokenFirebase = prefs.TokenData().getTokenFirebase()
//        }
//        waitFor.await()
//        return Tokens(token, tokenFirebase)
//    }
}
