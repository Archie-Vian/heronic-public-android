package ru.axas.heronic.models.api

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

// наверное занулить, т.к. можно использовать разное количество фильтров
@Serializable
data class FilterMeetingBody(
    @SerializedName("region")
    val regionCode: String,
    val minDate: String,
    val maxDate: String,
    val minTime: String,
    val maxTime: String,
    val minFee: Int,
    val maxFee: Int,
    val validated: Boolean,
    val senseTagCodes: List<String>
) {
    companion object {
        val mock = FilterMeetingBody(
            regionCode = "SRZPD",
            minDate = "30.08.2023",
            maxDate = "05.09.2027",
            minTime = "10:00",
            maxTime = "21:00",
            minFee = -1,
            maxFee = -1,
            validated = false,
            senseTagCodes = listOf("DNSRS")
        )
    }
}