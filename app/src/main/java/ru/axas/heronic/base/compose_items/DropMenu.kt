package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.platform.LocalContext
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
import ru.axas.heronic.main.MainActivity
import ru.axas.heronic.ui.theme.AppTheme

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
    backgroundColor: Color = AppTheme.colors.backgroundPrimary,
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
                .background(AppTheme.colors.backgroundPrimary)
                .clip(AppTheme.shape.smallAll),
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
                            tint = AppTheme.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = if (!inWatches) R.string.profile_screen_track_events.asString()
                            else R.string.profile_screen_not_track_events.asString(),
                            color = AppTheme.colors.textPrimary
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
                            tint = AppTheme.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = if (!inContacts) R.string.profile_screen_add_to_contacts.asString()
                            else R.string.profile_screen_remove_from_contacts.asString(),
                            color = AppTheme.colors.textPrimary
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
    balance: Long?,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onNotification: () -> Unit,
    onProfileEdit: () -> Unit,
    onTracked: () -> Unit,
    onStatusEdit: () -> Unit,
    onSettings: () -> Unit,
    onShare: () -> Unit,
    content: @Composable (RowScope.() -> Unit),
) {
    Row(modifier = Modifier.then(modifier)) {
        Text(
            modifier = Modifier
                .align(Alignment.CenterVertically),
            color = AppTheme.colors.textPrimary,
            style = AppTheme.typography.titleMedium,
            text = balance?.toString() ?: "0"
        )
        Icon(
            modifier = Modifier
                .align(Alignment.CenterVertically)
                .padding(
                    start = dimensionResource(R.dimen.small_def_padding) / 2,
                    end = dimensionResource(R.dimen.default_padding)
                )
                .size(24.dp),
            painter = painterResource(R.drawable.ic_heronic_logo),
            contentDescription = "",
            tint = AppTheme.colors.pink100
        )
        content.invoke(this)
        DropdownMenu(
            modifier = Modifier
                .background(AppTheme.colors.backgroundPrimary)
                .clip(AppTheme.shape.smallAll),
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
                            tint = AppTheme.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_notifications.asString(),
                            color = AppTheme.colors.textPrimary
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
                            tint = AppTheme.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_edit_profile.asString(),
                            color = AppTheme.colors.textPrimary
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
                            tint = AppTheme.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_tracking.asString(),
                            color = AppTheme.colors.textPrimary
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
                            tint = AppTheme.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_edit_status.asString(),
                            color = AppTheme.colors.textPrimary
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
                            tint = AppTheme.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_settings.asString(),
                            color = AppTheme.colors.textPrimary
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
                            tint = AppTheme.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.profile_screen_share.asString(),
                            color = AppTheme.colors.textPrimary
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
                .background(AppTheme.colors.backgroundPrimary)
                .clip(AppTheme.shape.smallAll),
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
                            tint = AppTheme.colors.pink100
                        )
                        Text(
                            modifier = Modifier.padding(start = dimensionResource(R.dimen.default_padding)),
                            text = R.string.common_delete.asString(),
                            color = AppTheme.colors.textPrimary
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

@Composable
fun DropMenuLangSelect(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    languages: List<Pair<String, String>>, // Pair of language name and language code
    content: @Composable BoxScope.() -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? MainActivity
    Box(modifier = modifier) {
        content.invoke(this)
        DropdownMenu(
            modifier = Modifier
                .background(AppTheme.colors.backgroundPrimary)
                .clip(AppTheme.shape.smallAll),
            expanded = expanded,
            onDismissRequest = onDismiss,
            properties = PopupProperties(securePolicy = SecureFlagPolicy.SecureOff),
            offset = DpOffset(x = (-16).dp, y = 0.dp)
        ) {
            languages.forEach { (name, code) ->
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = dimensionResource(R.dimen.default_padding)),
                                text = name,
                                color = AppTheme.colors.textPrimary
                            )
                        }
                    },
                    onClick = {
                        onDismiss.invoke()
                        onSelect.invoke(code)
                        activity?.changeLanguage(code)
                    },
                    contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding))
                )
            }
        }
    }
}