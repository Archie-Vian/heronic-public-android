package ru.axas.heronic.di

import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import ru.axas.heronic.base.extensions.objectToJson
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.models.api.ErrorApi
import ru.axas.heronic.models.api.RudApi
import java.net.SocketTimeoutException

class RequestInterceptor(private val prefs: DataStorePrefs) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = prefs.TokenData().getToken()
//        val fakeToken =
//            "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ1c2VyIiwiZXhwIjo5NjM5MTkwMDgwMH0.NdZS9tS2KXlrCELmipPdncwtIF1_hKulvcssJP0bB3H8wOwSGf331PLl2O3JRow_RVVTKCWDfBOrNugAS5kMaQ"
        val newRequest = chain.request()
            .newBuilder().apply {
//                addHeader("Content-Type", "application/json")

                // TODO token раскомментировать
                if (token != null) {
                    logE("token = $token")
                    addHeader("Authorization", token)
                }

                // TODO а этот закомментировать
//                addHeader("Authorization", "Bearer $fakeToken")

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
