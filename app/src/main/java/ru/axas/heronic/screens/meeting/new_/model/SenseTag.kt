package ru.axas.heronic.screens.meeting.new_.model

data class SenseTag(
    val code: String,
    val name: String,
    val highlighted: Boolean,
    val selected: Boolean = false
)