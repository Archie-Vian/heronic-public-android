package ru.axas.heronic.models.api

import com.google.gson.annotations.SerializedName

// наверное занулить, т.к. можно использовать разное количество фильтров
data class FilterMeetingBody(
    val opennessType: List<String>,
    @SerializedName("region")
    val regionCode: String,
    val minDate: String,
    val maxDate: String,
    val minTime: String,
    val maxTime: String,
    val senseTagCodes: List<String>
)