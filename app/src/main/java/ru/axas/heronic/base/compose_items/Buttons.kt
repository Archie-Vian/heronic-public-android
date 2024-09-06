package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun ButtonApp (
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    shape: Shape = ThemeHeronic.shape.smallAll,
    backgroundColor: Color = ThemeHeronic.colors.onPrimary,
    backgroundDisableColor: Color = ThemeHeronic.colors.primary,
    contentColor: Color = ThemeHeronic.colors.primary,
    contentDisableColor: Color = ThemeHeronic.colors.onPrimary,
    textStyle: TextStyle = ThemeHeronic.typography.button
){
    val contentColorFinal = if (enabled) contentColor else contentDisableColor

    Button(
        modifier = modifier
            .clip(shape),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            contentColor = contentColor,
            disabledContentColor = contentDisableColor,
            containerColor = backgroundColor,
            disabledContainerColor = backgroundDisableColor),
        onClick = onClick
    ){
        Text(
            text = text,
            maxLines = 1,
            textAlign = TextAlign.Center,
            style = textStyle,
            color = contentColorFinal
        )
    }
}

@Composable
fun ButtonCounter (
    textPrimary: String,
    textSecondary: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    shape: Shape = ThemeHeronic.shape.smallAll,
    backgroundColor: Color = ThemeHeronic.colors.onPrimary,
    contentPrimaryColor: Color = ThemeHeronic.colors.primary,
    contentSecondaryColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    textStyle: TextStyle = ThemeHeronic.typography.button
){

    Button(
        modifier = modifier
            .clip(shape),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            contentColor = contentPrimaryColor,
            disabledContentColor = contentPrimaryColor,
            containerColor = backgroundColor,
            disabledContainerColor = backgroundColor),
        onClick = onClick
    ){
        Text(
            text = textPrimary,
            maxLines = 1,
            textAlign = TextAlign.Center,
            style = textStyle,
            color = contentPrimaryColor
        )

        Text(
            text = textSecondary,
            maxLines = 1,
            textAlign = TextAlign.Center,
            style = textStyle,
            color = contentSecondaryColor
        )
    }
}