package ru.axas.heronic.screens.community.model

data class User(
    val id: String,
    val fullName: String,
    val status: String,
    val nickname: String,
    val avatarId: String
)