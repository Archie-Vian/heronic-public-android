package ru.axas.heronic.models.api

import kotlinx.serialization.Serializable

@Serializable
data class Region(
    val id: String,
    val code: String,
    val name: String,
    val path: String,
    val score: Int?
)