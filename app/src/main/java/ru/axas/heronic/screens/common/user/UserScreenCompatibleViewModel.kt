package ru.axas.heronic.screens.common.user

import androidx.compose.ui.text.input.TextFieldValue
import androidx.navigation.NavHostController

interface UserScreenCompatibleViewModel {

    fun prevState()

    fun updateSearchUserValue(newValue: TextFieldValue)

    fun selectUser(id: String)

    fun lookupUser(navController: NavHostController, userId: String)

}