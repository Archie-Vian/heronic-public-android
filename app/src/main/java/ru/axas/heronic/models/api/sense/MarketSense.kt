package ru.axas.heronic.models.api.sense

data class MarketSense(
    val code: String,
    val name: String,
    val rating: Int,
    val dynamic: Double
)