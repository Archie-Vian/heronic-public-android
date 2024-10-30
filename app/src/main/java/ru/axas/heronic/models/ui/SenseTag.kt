package ru.axas.heronic.models.ui

data class SenseTag(
    val code: String,
    val name: String,
    val highlighted: Boolean,
    val selected: Boolean = false
)