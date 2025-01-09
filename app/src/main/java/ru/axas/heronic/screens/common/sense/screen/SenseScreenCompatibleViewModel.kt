package ru.axas.heronic.screens.common.sense.screen

import androidx.compose.ui.text.input.TextFieldValue

interface SenseScreenCompatibleViewModel {

    fun prevState()

    fun updateSearchSenseValue(newValue: TextFieldValue)

    fun selectSenseTag(code: String)

    fun createSense(name: String)

}