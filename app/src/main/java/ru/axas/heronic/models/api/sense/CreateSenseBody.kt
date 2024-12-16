package ru.axas.heronic.models.api.sense

import kotlinx.serialization.Serializable

@Serializable
data class CreateSenseBody(val name: String)