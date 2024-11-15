package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.window.SecureFlagPolicy
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.ui.theme.ThemeHeronic

//@Composable
//private fun DropMenuItemLocal(
//    onAction: () -> Unit,
//    onDismiss: () -> Unit
//) {
//    DropdownMenuItem(
//        text = {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically,
//            ) {
//                Icon(
//                    painter = painterResource(R.drawable.ic_bell),
//                    contentDescription = "",
//                    tint = ThemeHeronic.colors.pink100
//                )
//                Text(
//                    modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
//                    text = stringResource(R.string.text_profile_track_activity)
//                )
//            }
//        },
//        onClick = {
//            onAction.invoke()
//            onDismiss.invoke()
//        },
//        contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
//    )
//}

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
    checkItem: (T) -> Unit = { _ -> },
    backgroundColor: Color = ThemeHeronic.colors.backgroundPrimary,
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
                .background(backgroundColor)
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

// TODO - после преобразования в CommonDropMenu убрать R.string отсюда
@Composable
fun DropMenuProfileNotMy(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onTrack: () -> Unit,
    onAdd: () -> Unit,
    inContacts: Boolean,
    inWatches: Boolean,
    content: @Composable() (BoxScope.() -> Unit),
) {
    Box(modifier = Modifier.then(modifier)) {
        content.invoke(this)
        DropdownMenu(
            modifier = Modifier
                .background(ThemeHeronic.colors.backgroundPrimary)
                .clip(ThemeHeronic.shape.smallAll),
            expanded = expanded,
            onDismissRequest = onDismiss,
            properties = PopupProperties(securePolicy = SecureFlagPolicy.SecureOff),
            offset = DpOffset(x = (-16).dp, y = 0.dp)
        ) {
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_bell),
                            contentDescription = "",
                            tint = ThemeHeronic.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = if (!inWatches) R.string.profile_screen_track_events.asString()
                            else R.string.profile_screen_not_track_events.asString(),
                            color = ThemeHeronic.colors.textPrimary
                        )
                    }
                },
                onClick = {
                    onTrack.invoke()
                    onDismiss.invoke()
                },
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
            )
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_person),
                            contentDescription = "",
                            tint = ThemeHeronic.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = if (!inContacts) R.string.profile_screen_add_to_contacts.asString()
                            else R.string.profile_screen_remove_from_contacts.asString(),
                            color = ThemeHeronic.colors.textPrimary
                        )
                    }
                },
                onClick = {
                    onAdd.invoke()
                    onDismiss.invoke()
                },
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
            )
        }
    }
}

@Composable
fun DropMenuProfileMy(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onNotification: () -> Unit,
    onProfileEdit: () -> Unit,
    onTracked: () -> Unit,
    onStatusEdit: () -> Unit,
    onSettings: () -> Unit,
    onShare: () -> Unit,
    content: @Composable() (BoxScope.() -> Unit),
) {
    Box(modifier = Modifier.then(modifier)) {
        content.invoke(this)
        DropdownMenu(
            modifier = Modifier
                .background(ThemeHeronic.colors.backgroundPrimary)
                .clip(ThemeHeronic.shape.smallAll),
            expanded = expanded,
            onDismissRequest = onDismiss,
            properties = PopupProperties(securePolicy = SecureFlagPolicy.SecureOff),
            offset = DpOffset(x = (-16).dp, y = 0.dp)
        ) {
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_bell),
                            contentDescription = "",
                            tint = ThemeHeronic.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_notifications.asString(),
                            color = ThemeHeronic.colors.textPrimary
                        )
                    }
                },
                onClick = {
                    onNotification.invoke()
                    onDismiss.invoke()
                },
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
            )
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_person),
                            contentDescription = "",
                            tint = ThemeHeronic.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_edit_profile.asString(),
                            color = ThemeHeronic.colors.textPrimary
                        )
                    }
                },
                onClick = {
                    onProfileEdit.invoke()
                    onDismiss.invoke()
                },
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
            )
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_person),
                            contentDescription = "",
                            tint = ThemeHeronic.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_tracking.asString(),
                            color = ThemeHeronic.colors.textPrimary
                        )
                    }
                },
                onClick = {
                    onTracked.invoke()
                    onDismiss.invoke()
                },
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
            )
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_edit),
                            contentDescription = "",
                            tint = ThemeHeronic.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_edit_status.asString(),
                            color = ThemeHeronic.colors.textPrimary
                        )
                    }
                },
                onClick = {
                    onStatusEdit.invoke()
                    onDismiss.invoke()
                },
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
            )
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings),
                            contentDescription = "",
                            tint = ThemeHeronic.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_settings.asString(),
                            color = ThemeHeronic.colors.textPrimary
                        )
                    }
                },
                onClick = {
                    onSettings.invoke()
                    onDismiss.invoke()
                },
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
            )
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_share),
                            contentDescription = "",
                            tint = ThemeHeronic.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_share.asString(),
                            color = ThemeHeronic.colors.textPrimary
                        )
                    }
                },
                onClick = {
                    onShare.invoke()
                    onDismiss.invoke()
                },
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
            )
        }
    }
}

@Composable
fun DropMenuDeleteActivity(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    content: @Composable() (BoxScope.() -> Unit),
) {
    Box(modifier = modifier) {
        content.invoke(this)
        DropdownMenu(
            modifier = Modifier
                .background(ThemeHeronic.colors.backgroundPrimary)
                .clip(ThemeHeronic.shape.smallAll),
            expanded = expanded,
            onDismissRequest = onDismiss,
            properties = PopupProperties(securePolicy = SecureFlagPolicy.SecureOff),
            offset = DpOffset(x = (-16).dp, y = 0.dp)
        ) {
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_person),
                            contentDescription = "",
                            tint = ThemeHeronic.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.common_delete.asString(),
                            color = ThemeHeronic.colors.textPrimary
                        )
                    }
                },
                onClick = {
                    onDelete.invoke()
                    onDismiss.invoke()
                },
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
            )
        }
    }
}