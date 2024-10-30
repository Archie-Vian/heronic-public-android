package ru.axas.heronic.screens.filters_screen.model

data class SenseTag(
    val code: String,
    val name: String,
    val highlighted: Boolean,
    val selected: Boolean = false
)