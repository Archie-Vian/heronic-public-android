package ru.axas.heronic.models.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FilterMeetingBody(
    @SerialName("region")
    val regionCode: String? = null,
    val minDate: String? = null,
    val maxDate: String? = null,
    val minTime: String? = null,
    val maxTime: String? = null,
    val minFee: Int? = null,
    val maxFee: Int? = null,
    val validated: Boolean? = null,
    val restricted: Boolean? = null,
    val senseTagCodes: List<String>? = null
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