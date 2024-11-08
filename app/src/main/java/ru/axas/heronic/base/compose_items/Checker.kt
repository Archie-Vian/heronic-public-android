package ru.axas.heronic.base.compose_items

import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import ru.axas.heronic.ui.theme.ThemeHeronic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckerApp(
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    enabled: Boolean = true,
    colors: CheckboxColors = CheckboxDefaults.colors(
        checkedColor = ThemeHeronic.colors.backgroundPrimary,
        uncheckedColor = ThemeHeronic.colors.textSecondary,
        checkmarkColor = ThemeHeronic.colors.pink100,
        disabledIndeterminateColor = ThemeHeronic.colors.textSecondary,
        disabledUncheckedColor = ThemeHeronic.colors.textSecondary,
        disabledCheckedColor = ThemeHeronic.colors.textSecondary
    ),
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentEnforcement provides false) {
        Checkbox(
            modifier = modifier,
            enabled = enabled,
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = colors
        )
    }
}
