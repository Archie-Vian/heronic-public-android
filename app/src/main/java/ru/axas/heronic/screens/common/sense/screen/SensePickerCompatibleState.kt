package ru.axas.heronic.screens.common.sense.screen

import androidx.compose.ui.text.input.TextFieldValue
import ru.axas.heronic.models.ui.SenseTag

interface SensePickerCompatibleState {
    val senseTags: List<SenseTag>
    val searchSenseTagValue: TextFieldValue
    val isSensesSearchResultEmpty: Boolean
}