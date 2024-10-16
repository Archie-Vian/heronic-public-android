package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import ru.axas.heronic.ui.theme.SwitchBackColor
import ru.axas.heronic.ui.theme.ThemeHeronic

@Preview(showBackground = true)
@Composable
fun SwitchApp(
    modifier: Modifier = Modifier,
    isCheck: Boolean = false,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    isEnabled: Boolean = true,
) {
    Switch(
        checked = isCheck,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = isEnabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = ThemeHeronic.colors.primary,
            checkedTrackColor = ThemeHeronic.colors.secondary,
            uncheckedThumbColor = ThemeHeronic.colors.onPrimaryVariant,
            uncheckedTrackColor = SwitchBackColor,
            disabledCheckedThumbColor = ThemeHeronic.colors.primary.copy(.5f),
            disabledCheckedTrackColor = ThemeHeronic.colors.onPrimaryVariant,
            disabledUncheckedThumbColor = ThemeHeronic.colors.primaryVariant.copy(.5f),
            disabledUncheckedTrackColor = ThemeHeronic.colors.attentionContent,
            uncheckedBorderColor = ThemeHeronic.colors.onPrimary.copy(.0f)

        )
    )
}

@Composable
fun SwitchRow(
    modifier: Modifier = Modifier,
    isCheck: Boolean,
    style: TextStyle = ThemeHeronic.typography.bodyLarge,
    onSwitch: (Boolean) -> Unit,
    text: String,
) {
    val contentColor = ThemeHeronic.colors.onPrimary
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            style = style,
            color = contentColor,
            text = text
        )

        SwitchApp(
            isCheck = isCheck,
            onCheckedChange = { onSwitch(it) },
        )
    }
}