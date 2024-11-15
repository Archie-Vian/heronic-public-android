package ru.axas.heronic.screens.contacts.model

data class User(
    val id: String,
    val fullName: String,
    val status: String,
    val nickname: String,
    val avatarId: String
)