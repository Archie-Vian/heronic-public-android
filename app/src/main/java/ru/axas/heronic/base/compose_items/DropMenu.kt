package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun <T> TextDropMenu(
    items: List<T>,
    fieldHolder: @Composable ((T?, expanded: Boolean) -> Unit),
    itemDropMenu: @Composable ((T) -> Unit),
    modifier: Modifier = Modifier,
    paddingHorizontal: Dp = 0.dp,
    expandedOut: Boolean = false,
    itemTarget: T? = null,
    take: Int = Int.MAX_VALUE,
    ratioHeightDrop: Float = .4f,
    checkItem: (T) -> Unit = { _ -> }
) {
    val maxHeight = LocalConfiguration.current.screenHeightDp * ratioHeightDrop
    val focus = LocalFocusManager.current
    var expanded by remember(expandedOut) { mutableStateOf(expandedOut) }
    var checkValue by remember(itemTarget) { mutableStateOf(itemTarget) }
    var dropDownWidth by remember { mutableStateOf(0) }

    Box(modifier = modifier.wrapContentSize()) {
        Box(
            modifier = Modifier
                .padding(paddingHorizontal)
                .onFocusChanged {
                    expanded = it.hasFocus
                }
                .onSizeChanged { dropDownWidth = it.width },
        ) {
            fieldHolder(checkValue, expanded)
        }
        DropdownMenu(
            modifier = Modifier
                .background(ThemeHeronic.colors.primary)
                .heightIn(max = maxHeight.dp)
                .width(with(LocalDensity.current) { dropDownWidth.toDp() }),
            properties = PopupProperties(focusable = false),
            expanded = expanded,
            onDismissRequest = {
                expanded = false
                focus.clearFocus()
            }
        ) {
            items.take(take).forEach { item ->
                DropdownMenuItem(
                    onClick = {
                        checkItem(item)
                        checkValue = item
                        expanded = false
                        focus.clearFocus()
                    },
                    text = { itemDropMenu(item) })
            }
        }
    }
}