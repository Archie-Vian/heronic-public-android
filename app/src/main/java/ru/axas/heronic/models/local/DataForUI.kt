package ru.axas.heronic.models.local

import androidx.annotation.DrawableRes
import kotlinx.serialization.Serializable
import ru.axas.heronic.models.api.User

enum class StatusCode {
    GO_SEND_AGAIN,
    NO_READY,
    SEND
}

@Serializable
data class LocalAppData(
    val user: User? = null,
    val hashCode: String? = null,
//    val token: String? = null,
//    val tokenFirebase: String? = null,
//    val isViewOnBoarding: Boolean = false,
    val route: Int? = null,
//    val refusalOfPolicy: Boolean = false,
//    val refusalOfNotifications: Boolean = false
)

data class LevelDestinationBar(
    val route: String?,
    @DrawableRes val iconIdOn: Int,
    val iconText: String
)


val regionsList: List<String> = listOf(
    "Российская федерация",
    "Северо-Западный федеральный округ",
    "Ленинградская область",
    "Новое Девяткино",
)

