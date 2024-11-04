package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.NavigateCurrent.textStyle
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun PhoneTextField(
    modifier: Modifier = Modifier,
    phoneNumber: TextFieldValue,
    phoneNumberChange: (TextFieldValue) -> Unit,
    onClickNext: () -> Unit
) {
    val imeHelp = LocalFocusManager.current

    TextField(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape = ThemeHeronic.shape.smallAll),
        value = phoneNumber,
        onValueChange = phoneNumberChange,
        placeholder = {
            Text(
                color = ThemeHeronic.colors.onPrimaryVariant,
                text = "+7"
            )
        },
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Phone
        ),
        keyboardActions = KeyboardActions(
            onNext = {
                if (phoneNumber.text.isNotBlank()) onClickNext()
                imeHelp.clearFocus()
            }
        ),
        singleLine = true,
        textStyle = ThemeHeronic.typography.bodyMedium,
        colors = TextFieldDefaults.colors(
            unfocusedTextColor = ThemeHeronic.colors.onPrimaryVariant,
            disabledTextColor = ThemeHeronic.colors.onPrimaryVariant,
            focusedTextColor = ThemeHeronic.colors.onPrimaryVariant,
            focusedContainerColor = ThemeHeronic.colors.textFieldColor,
            unfocusedContainerColor = ThemeHeronic.colors.textFieldColor,
            disabledContainerColor = ThemeHeronic.colors.textFieldColor,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        )
    )
}

@Composable
fun InputTextField(
    modifier: Modifier = Modifier,
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    onClickNext: () -> Unit = {},
    placeholder: String = "",
    supportingText: String = "",
    singleLine: Boolean = true,
    placeholderColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    textColor: Color = ThemeHeronic.colors.onPrimary,
    containerColor: Color = ThemeHeronic.colors.textFieldColor,
    indicatorColor: Color = Color.Transparent,
    supportingColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    supportingStyle: TextStyle = ThemeHeronic.typography.caption,
    textStyle: TextStyle = ThemeHeronic.typography.bodyMedium,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val imeHelp = LocalFocusManager.current

    Column {
        TextField(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape = ThemeHeronic.shape.smallAll),
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                if (placeholder.isNotBlank()) {
                    Text(
                        color = placeholderColor,
                        text = placeholder,
                        style = textStyle
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
                keyboardType = keyboardType
            ),
            keyboardActions = KeyboardActions(
                onNext = {
                    if (value.text.isNotBlank()) onClickNext()
                    imeHelp.clearFocus()
                }
            ),
            singleLine = singleLine,
            textStyle = textStyle,
            colors = TextFieldDefaults.colors(
                unfocusedTextColor = textColor,
                disabledTextColor = textColor,
                focusedTextColor = textColor,
                focusedContainerColor = containerColor,
                unfocusedContainerColor = containerColor,
                disabledContainerColor = containerColor,
                focusedIndicatorColor = indicatorColor,
                unfocusedIndicatorColor = indicatorColor,
                disabledIndicatorColor = indicatorColor
            )
        )
        if (supportingText.isNotBlank()) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                text = supportingText,
                color = supportingColor,
                style = supportingStyle,
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun PasswordInputTextField(
    modifier: Modifier = Modifier,
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    onClickNext: () -> Unit = {},
    placeholder: String = "",
    placeholderColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    textColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    containerColor: Color = ThemeHeronic.colors.textFieldColor,
    indicatorColor: Color = Color.Transparent,
    keyboardType: KeyboardType = KeyboardType.Password,
    trailingIconColor: Color = ThemeHeronic.colors.onPrimaryVariant
) {
    val imeHelp = LocalFocusManager.current
    var showPassword by remember { mutableStateOf(false) }
    val passwordVisualTransformation = remember { PasswordVisualTransformation() }

    TextField(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape = ThemeHeronic.shape.smallAll),
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            if (placeholder.isNotBlank()) Text(
                color = placeholderColor,
                text = placeholder,
                style = textStyle
            )
        },
        visualTransformation = if (showPassword) {
            VisualTransformation.None
        } else passwordVisualTransformation,
        trailingIcon = {
            Icon(
                modifier = Modifier.clickable { showPassword = !showPassword },
                painter = if (showPassword) {
                    painterResource(R.drawable.ic_visibility_on)
                } else {
                    painterResource(R.drawable.ic_visibility_off)
                },
                contentDescription = stringResource(R.string.pas_vis_toggle),
                tint = trailingIconColor
            )
        },
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Next,
            keyboardType = keyboardType
        ),
        keyboardActions = KeyboardActions(
            onNext = {
                if (value.text.isNotBlank()) onClickNext()
                imeHelp.clearFocus()
            }
        ),
        singleLine = true,
        textStyle = ThemeHeronic.typography.bodyMedium,
        colors = TextFieldDefaults.colors(
            unfocusedTextColor = textColor,
            disabledTextColor = textColor,
            focusedTextColor = textColor,
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            disabledContainerColor = containerColor,
            focusedIndicatorColor = indicatorColor,
            unfocusedIndicatorColor = indicatorColor,
            disabledIndicatorColor = indicatorColor
        )
    )
}