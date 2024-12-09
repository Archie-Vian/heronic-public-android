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
import ru.axas.heronic.ui.theme.AppTheme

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
            checkedThumbColor = AppTheme.colors.backgroundPrimary,
            checkedTrackColor = AppTheme.colors.pink100,
            uncheckedThumbColor = AppTheme.colors.textSecondary,
            uncheckedTrackColor = AppTheme.colors.backgroundSecondary,
            disabledCheckedThumbColor = AppTheme.colors.backgroundPrimary.copy(.5f),
            disabledCheckedTrackColor = AppTheme.colors.textSecondary,
            disabledUncheckedThumbColor = AppTheme.colors.textSecondary.copy(.5f),
            disabledUncheckedTrackColor = AppTheme.colors.attentionRed,
            uncheckedBorderColor = AppTheme.colors.textPrimary.copy(.0f)
        )
    )
}

@Composable
fun SwitchRow(
    modifier: Modifier = Modifier,
    isCheck: Boolean,
    style: TextStyle = AppTheme.typography.bodyLarge,
    onSwitch: (Boolean) -> Unit,
    text: String,
) {
    val contentColor = AppTheme.colors.textPrimary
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