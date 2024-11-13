package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ripple
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.minLinesHeight
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun ButtonApp(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    shape: Shape = ThemeHeronic.shape.smallAll,
    backgroundColor: Color = ThemeHeronic.colors.textPrimary,
    contentColor: Color = ThemeHeronic.colors.backgroundPrimary,
    backgroundDisableColor: Color = ThemeHeronic.colors.backgroundPrimary,
    contentDisableColor: Color = ThemeHeronic.colors.textPrimary,
    textStyle: TextStyle = ThemeHeronic.typography.button,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding
) {
    val contentColorFinal = if (enabled) contentColor else contentDisableColor

    Button(
        modifier = modifier.clip(shape),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            contentColor = contentColor,
            disabledContentColor = contentDisableColor,
            containerColor = backgroundColor,
            disabledContainerColor = backgroundDisableColor
        ),
        onClick = onClick,
        contentPadding = contentPadding
    ) {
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
fun ButtonCounter(
    textPrimary: String,
    textSecondary: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    shape: Shape = ThemeHeronic.shape.smallAll,
    backgroundColor: Color = ThemeHeronic.colors.backgroundPrimary,
    contentPrimaryColor: Color = ThemeHeronic.colors.textPrimary,
    contentSecondaryColor: Color = ThemeHeronic.colors.textSecondary,
    textStyle: TextStyle = ThemeHeronic.typography.button
) {
    Button(
        modifier = modifier.clip(shape),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            contentColor = contentPrimaryColor,
            disabledContentColor = contentPrimaryColor,
            containerColor = backgroundColor,
            disabledContainerColor = backgroundColor
        ),
        onClick = onClick,
        contentPadding = PaddingValues(dimensionResource(R.dimen.default_padding) / 4)
    ) {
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

@Composable
fun ButtonRowOutLine(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    isEnabled: Boolean = true,
    text: String,
    contentEnd: (@Composable () -> Unit)? = null,
    contentStart: (@Composable () -> Unit)? = null,
    contentColor: Color = ThemeHeronic.colors.textPrimary,
    borderColor: Color = contentColor,
    containerColor: Color = ThemeHeronic.colors.pink20,
    shape: Shape = ThemeHeronic.shape.smallAll,
    textAlign: TextAlign = TextAlign.Center,
    styleContent: TextStyle = ThemeHeronic.typography.button,
    minLinesForeHeight: Int = 3,
) {
    Row(
        modifier = modifier
            .clip(shape)
            .minLinesHeight(
                minLines = minLinesForeHeight,
                textStyle = styleContent
            )
            .background(containerColor)
            .border(
                width = dimensionResource(R.dimen.line_height),
                color = borderColor,
                shape = shape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                enabled = isEnabled,
                role = Role.Button,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (contentStart != null) {
            Box(modifier = Modifier.padding(start = dimensionResource(R.dimen.small_def_padding) / 2)) {
                contentStart()
            }
        }

        Text(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding))
                .fillMaxWidth()
                .weight(1f),
            textAlign = textAlign,
            style = styleContent,
            color = contentColor,
            text = text
        )

        if (contentEnd != null) {
            Box(modifier = Modifier.padding(end = dimensionResource(R.dimen.small_def_padding) / 2)) {
                contentEnd()
            }
        }
    }
}