package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import ru.axas.heronic.R
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun OtpTextField(
    modifier: Modifier = Modifier,
    otpText: String,
    otpCount: Int,
    onOtpTextChange: (String) -> Unit,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    background: Color = ThemeHeronic.colors.primary,
    contentColor: Color = ThemeHeronic.colors.onPrimary,
    border: Dp = 0.dp,
    shape: Shape = RoundedCornerShape(percent = 8),
    indicatorUnFocusedColor: Color = ThemeHeronic.colors.secondary.copy(.8f),
    indicatorFocusedColor: Color = ThemeHeronic.colors.secondary,
) {
    LaunchedEffect(Unit) {
        if (otpText.length > otpCount) {
            throw IllegalArgumentException("Otp text value must not have more than otpCount: $otpCount characters")
        }
    }

    BasicTextField(
        modifier = modifier,
        value = TextFieldValue(otpText, selection = TextRange(otpText.length)),
        onValueChange = {
            if (it.text.length <= otpCount) {
                onOtpTextChange.invoke(it.text)
            }
        },
        keyboardActions = keyboardActions,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Send,
            keyboardType = KeyboardType.NumberPassword
        ),
        decorationBox = {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                repeat(otpCount) { index ->
                    CodeFieldBoxChar(
                        index = index,
                        text = otpText,
                        background = background,
                        border = border,
                        shape = shape,
                        contentColor = contentColor,
                        indicatorUnFocusedColor = indicatorUnFocusedColor,
                        indicatorFocusedColor = indicatorFocusedColor,
                    )
                    Box(modifier = Modifier.width(10.dp))
                }
            }
        }
    )
}

@Composable
private fun CodeFieldBoxChar(
    modifier: Modifier = Modifier,
    text: String,
    index: Int,
    background: Color = ThemeHeronic.colors.primary,
    indicatorUnFocusedColor: Color = ThemeHeronic.colors.secondary.copy(.8f),
    indicatorFocusedColor: Color = ThemeHeronic.colors.secondary,
    contentColor: Color = ThemeHeronic.colors.onPrimary,
    style: TextStyle = ThemeHeronic.typography.titleLarge,
    shape: Shape = RoundedCornerShape(8.dp),
    sizeBoxHeight: Dp = dimensionResource(R.dimen.aut_code_height),
    sizeBoxWidth: Dp = dimensionResource(R.dimen.aut_code_width),
    border: Dp = dimensionResource(R.dimen.line_height),
) {

    val isFocused = text.length == index
    val char = when {
        index == text.length -> "|"
        index > text.length -> ""
        else -> text.getOrNull(index).toString()
    }
    var alpha by remember { mutableStateOf(0.5f) }

    LaunchedEffect(key1 = Unit, block = {
        while (true) {
            delay(500)
            alpha = if (alpha > 0.1f) 0f else 0.5f
        }
    })

    Box(
        modifier = modifier
            .size(
                width = sizeBoxHeight,
                height = sizeBoxWidth
            )
            .clip(shape)
            .border(
                border = BorderStroke(border, ThemeHeronic.colors.primary)
            )
            .background(background)
            .padding(border * 3),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char,
            style = style,
            color = contentColor,
            textAlign = TextAlign.Center
        )
    }
}