package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.axas.heronic.ui.theme.AppTheme

@Composable
fun CheckerApp(
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    enabled: Boolean = true,
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
        Box {
            // Фейковый чекбокс как фон для второго чекбокса
            Checkbox(
                checked = false,
                enabled = false,
                onCheckedChange = {},
                colors = CheckboxDefaults.colors(
                    checkedColor = AppTheme.colors.backgroundPrimary,
                    uncheckedColor = AppTheme.colors.textSecondary,
                    disabledCheckedColor = AppTheme.colors.backgroundPrimary,
                    disabledUncheckedColor = AppTheme.colors.textSecondary,
                )
            )
            Checkbox(
                modifier = modifier,
                enabled = enabled,
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = Color.Transparent,
                    uncheckedColor = AppTheme.colors.textSecondary,
                    checkmarkColor = AppTheme.colors.pink100,
                ),
            )
        }
    }
}
