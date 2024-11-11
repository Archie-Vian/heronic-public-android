package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.axas.heronic.ui.theme.ThemeHeronic

@OptIn(ExperimentalMaterial3Api::class)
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
                    checkedColor = ThemeHeronic.colors.backgroundPrimary,
                    uncheckedColor = ThemeHeronic.colors.textSecondary,
                    disabledCheckedColor = ThemeHeronic.colors.backgroundPrimary,
                    disabledUncheckedColor = ThemeHeronic.colors.textSecondary,
                )
            )
            Checkbox(
                modifier = modifier,
                enabled = enabled,
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = Color.Transparent,
                    uncheckedColor = ThemeHeronic.colors.textSecondary,
                    checkmarkColor = ThemeHeronic.colors.pink100,
                ),
            )
        }
    }
}
