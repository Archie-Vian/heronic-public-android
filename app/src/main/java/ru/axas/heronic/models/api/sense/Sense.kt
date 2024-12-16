package ru.axas.heronic.models.api.sense

import kotlinx.serialization.Serializable

@Serializable
data class Sense(
    val code: String,
    val name: String
)