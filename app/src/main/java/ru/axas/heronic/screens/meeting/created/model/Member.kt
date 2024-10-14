package ru.axas.heronic.screens.meeting.created.model

data class Member(
    val id: String,
    val firstName: String,
    val lastName: String,
    val about: String? = null,
    val nickname: String,
    val isOrganizer: Boolean? = false
)