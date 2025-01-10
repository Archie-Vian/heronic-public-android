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
    val token: String? = null,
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

enum class ActivitiesType {
    FAVORITE,
    RECENT,
    MY
}

enum class IdeaDetailsType {
    PRINCIPLES,
    RESOURCES,
    CONTACTS
}

class MyDayOfWeek() {
    fun getDayText(day: String): String {
        return when (day) {
            "MONDAY" -> "пн"
            "TUESDAY" -> "вт"
            "WEDNESDAY" -> "ср"
            "THURSDAY" -> "чт"
            "FRIDAY" -> "пт"
            "SATURDAY" -> "сб"
            "SUNDAY" -> "вс"
            else -> ""
        }
    }
}

//val regionsList: List<String> = listOf(
//    "Российская федерация",
//    "Северо-Западный федеральный округ",
//    "Ленинградская область",
//    "Новое Девяткино",
//)
//
//val tempUser: User = User(
//    id = "1243523",
//    nickname = "Путурытукрфа",
//    phoneNumber = "88005553535",
//    firstname = "ASOIKFS{I",
//    lastname = "OIASHDFio",
//    middlename = "AFIidsh[o",
//    title = "aksgsskhg dfdj ; idashf iohd af",
//    avatarImageId = null
//)