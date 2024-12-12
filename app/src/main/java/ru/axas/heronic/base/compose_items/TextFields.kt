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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.NavigateCurrent.textStyle
import ru.axas.heronic.ui.theme.AppTheme

@Composable
fun PhoneTextField(
    modifier: Modifier = Modifier,
    phoneNumber: TextFieldValue,
    phoneNumberChange: (TextFieldValue) -> Unit,
    onNextClick: () -> Unit
) {
    val imeHelp = LocalFocusManager.current
    val colorPrimary = AppTheme.colors.textPrimary
    val colorSecondary = AppTheme.colors.textSecondary

    TextField(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape = AppTheme.shape.smallAll),
        value = phoneNumber,
        onValueChange = phoneNumberChange,
        placeholder = {
//            Text(
//                color = ThemeHeronic.colors.textSecondary,
//                text = "+7"
//            )
        },
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Phone
        ),
        keyboardActions = KeyboardActions(
            onNext = {
                if (phoneNumber.text.isNotBlank()) onNextClick()
                imeHelp.clearFocus()
            }
        ),
        singleLine = true,
        textStyle = AppTheme.typography.bodyMedium,
        colors = TextFieldDefaults.colors(
            unfocusedTextColor = AppTheme.colors.textPrimary,
            disabledTextColor = AppTheme.colors.textPrimary,
            focusedTextColor = AppTheme.colors.textPrimary,
            focusedContainerColor = AppTheme.colors.backgroundSecondary,
            unfocusedContainerColor = AppTheme.colors.backgroundSecondary,
            disabledContainerColor = AppTheme.colors.backgroundSecondary,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            cursorColor = AppTheme.colors.textPrimary
        ),
        visualTransformation = BaseVisualTransformation(
            colorPrimary = colorPrimary,
            colorSecondary = colorSecondary
        )
    )
}

// TODO - класс убрать в отдельный файл, а этот файл разбить на design/input/PhoneTextField.kt etc...
/**
 * Example for mask:
 *
 * `####` - pin code
 *
 * `(###) ###-##-##` - phone number
 */
class BaseVisualTransformation(
    private val mask: String = "+7 (###) ###-##-##",
    private val replaceChar: Char = '#',
    private val colorPrimary: Color = Color.Red,
    private val colorSecondary: Color = Color.Blue
) : VisualTransformation {

    private fun getMaskSpecialCharPositions(): List<Int> {
        var preCount = 0
        val positions = mutableListOf<Int>().apply {
            mask.forEachIndexed { index, char ->
                if (char != replaceChar) {
                    add(index - preCount)
                    preCount++
                }
            }
            add(mask.length - preCount)
        }
        return positions
    }

    override fun filter(text: AnnotatedString): TransformedText {
        val input = text.text

        val output = buildAnnotatedString {
            var inputIndex = 0

            mask.forEach { char ->
                if (inputIndex < input.length) {
                    if (char == replaceChar) {
                        withStyle(SpanStyle(color = colorPrimary)) {
                            append(input[inputIndex])
                        }
                        inputIndex++
                    } else {
                        withStyle(SpanStyle(color = colorPrimary)) {
                            append(char)
                        }
                    }
                } else {
                    withStyle(SpanStyle(color = colorSecondary)) {
                        append(char)
                    }
                }
            }
        }

        val offsetMapping = object : OffsetMapping {

            val positions = getMaskSpecialCharPositions()

            override fun originalToTransformed(offset: Int): Int {
                var postCount = 0
                positions.forEach { position ->
                    if (offset <= position) {
                        return offset + postCount
                    }
                    postCount++
                }
                return output.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                var preCount = 0
                positions.forEach { position ->
                    if (offset < input.length && offset <= position + preCount) {
                        return offset - preCount
                    }
                    preCount++
                }
                return input.length
            }
        }

        return TransformedText(
            output,
            offsetMapping
        )
    }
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
    placeholderColor: Color = AppTheme.colors.textSecondary,
    textColor: Color = AppTheme.colors.textPrimary,
    cursorColor: Color = textColor,
    containerColor: Color = AppTheme.colors.textField,
    indicatorColor: Color = Color.Transparent,
    supportingColor: Color = AppTheme.colors.textSecondary,
    supportingStyle: TextStyle = AppTheme.typography.caption,
    textStyle: TextStyle = AppTheme.typography.bodyMedium,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: @Composable() (() -> Unit)? = null
) {
    val imeHelp = LocalFocusManager.current

    Column {
        TextField(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape = AppTheme.shape.smallAll),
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
                disabledIndicatorColor = indicatorColor,
                cursorColor = cursorColor
            ),
            leadingIcon = leadingIcon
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
    onNextClick: () -> Unit = {},
    placeholder: String = "",
    placeholderColor: Color = AppTheme.colors.textSecondary,
    textColor: Color = AppTheme.colors.textPrimary,
    cursorColor: Color = textColor,
    containerColor: Color = AppTheme.colors.textField,
    indicatorColor: Color = Color.Transparent,
    keyboardType: KeyboardType = KeyboardType.Password,
    trailingIconColor: Color = AppTheme.colors.textSecondary
) {
    val imeHelp = LocalFocusManager.current
    var showPassword by remember { mutableStateOf(false) }
    val passwordVisualTransformation = remember { PasswordVisualTransformation() }

    TextField(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape = AppTheme.shape.smallAll),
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
                if (value.text.isNotBlank()) onNextClick()
                imeHelp.clearFocus()
            }
        ),
        singleLine = true,
        textStyle = AppTheme.typography.bodyMedium,
        colors = TextFieldDefaults.colors(
            unfocusedTextColor = textColor,
            disabledTextColor = textColor,
            focusedTextColor = textColor,
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            disabledContainerColor = containerColor,
            focusedIndicatorColor = indicatorColor,
            unfocusedIndicatorColor = indicatorColor,
            disabledIndicatorColor = indicatorColor,
            cursorColor = cursorColor
        )
    )
}