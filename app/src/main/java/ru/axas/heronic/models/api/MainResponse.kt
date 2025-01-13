package ru.axas.heronic.models.api

import android.content.res.Resources
import kotlinx.serialization.Serializable
import ru.axas.heronic.R
import ru.axas.heronic.base.utils.log.logE

@Serializable
data class RudApi<T>(
    val status: String? = null,
    val data: T? = null,
    val description: String? = null,
    val errors: List<ErrorApi>? = null,
    val meta: MetaApi? = null,
) {
    companion object {
        fun <T> getError(
            description: String? = null,
            errors: List<ErrorApi>? = null,
            errorCode: Int? = null
        ): RudApi<T> {
            val str = Resources.getSystem().getString(R.string.text_something_wrong)
            return RudApi(
                data = null,
                description = description ?: str,
                errors = if (errors.isNullOrEmpty()) listOf(
                    ErrorApi(
                        message = description ?: str,
                        code = errorCode ?: 508
                    )
                ) else errors,
                meta = null
            )
        }
    }

    fun formattedErrors(): String {
        logE("formattedErrors", errors?.toList().toString())
        var errors = ""
        this.errors?.forEach { error ->
            errors += "${error.message.toString()}\n"
        }
        return errors.trim()
    }

    fun getCodeError(): Int {
        if (this.data != null) return 200
        val firstError = this.errors?.firstOrNull()
        return firstError?.code ?: 508
    }

    fun getCodeResponse(): Int {
        if (this.data != null) return 200
        val firstError = this.errors?.firstOrNull()
        return firstError?.code ?: 508
    }
}

@Serializable
data class ErrorApi(
    val additional: String? = null,
    val code: Int? = null,
    val message: String? = null,
    val path: String? = null
)

@Serializable
data class MetaApi(
    val paginator: PaginationApi? = null
)

@Serializable
data class PaginationApi(
    val hasNext: Boolean? = null,
    val hasPrev: Boolean? = null,
    val page: Int? = null,
    val total: Int? = null,
    val isFirst: Boolean? = null
)