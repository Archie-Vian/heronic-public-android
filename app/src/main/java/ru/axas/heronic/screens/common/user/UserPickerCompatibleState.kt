package ru.axas.heronic.screens.common.user

import androidx.compose.ui.text.input.TextFieldValue
import ru.axas.heronic.models.ui.User

interface UserPickerCompatibleState {

    val users: List<User>
    val searchUserValue: TextFieldValue
    val token: String

}