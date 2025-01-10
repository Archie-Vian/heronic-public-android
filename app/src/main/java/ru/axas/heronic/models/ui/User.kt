package ru.axas.heronic.models.ui

data class User(
    val id: String,
    val fullName: String,
    val status: String,
    val nickname: String,
    val avatarId: String,

    val selected: Boolean = false
)