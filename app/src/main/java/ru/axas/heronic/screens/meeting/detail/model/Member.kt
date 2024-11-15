package ru.axas.heronic.screens.meeting.detail.model

data class Member(
    val id: String,
    val firstName: String,
    val lastName: String,
    val about: String,
    val nickname: String,
    val isOrganizer: Boolean = false
)