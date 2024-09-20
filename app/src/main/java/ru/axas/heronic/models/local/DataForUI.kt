package ru.axas.heronic.models.local

import android.content.res.Resources
import androidx.annotation.DrawableRes
import kotlinx.serialization.Serializable
import ru.axas.heronic.R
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

enum class ActivitiesType{
    CHOSEN,
    RECENT,
    MY
}

class MyDayOfWeek(){
    fun getDayText(day: String): String {
        return when (day){
            "MONDAY" -> Resources.getSystem().getString(R.string.holder_week_day_mon)
            "TUESDAY" -> Resources.getSystem().getString(R.string.holder_week_day_tue)
            "WEDNESDAY" -> Resources.getSystem().getString(R.string.holder_week_day_wed)
            "THURSDAY" -> Resources.getSystem().getString(R.string.holder_week_day_thu)
            "FRIDAY" -> Resources.getSystem().getString(R.string.holder_week_day_fri)
            "SATURDAY" -> Resources.getSystem().getString(R.string.holder_week_day_sat)
            "SUNDAY" -> Resources.getSystem().getString(R.string.holder_week_day_sun)
            else -> ""
        }
    }

}


val regionsList: List<String> = listOf(
    "Российская федерация",
    "Северо-Западный федеральный округ",
    "Ленинградская область",
    "Новое Девяткино",
)


val tempUser: User = User(
    id = "1243523",
    nickname = "Путурытукрфа",
    phoneNumber = "88005553535",
    firstname = "ASOIKFS{I",
    lastname = "OIASHDFio",
    middlename = "AFIidsh[o",
    title = "aksgsskhg dfdj ; idashf iohd af",
    avatarImageId = null
)



