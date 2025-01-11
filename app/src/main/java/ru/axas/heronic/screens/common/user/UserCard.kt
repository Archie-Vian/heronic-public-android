package ru.axas.heronic.screens.common.user

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.asPainter
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.models.ui.User
import ru.axas.heronic.screens.common.BottomSheet
import ru.axas.heronic.ui.theme.AppTheme

@Composable
fun UserCard(
    status: String,
    fullName: String,
    nickname: String,
    avatarId: String,
    token: String,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier,
    rating: Int? = null,
) {
    val context = LocalContext.current

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AppTheme.colors.backgroundSecondary)
            .clickableRipple(onCardClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AsyncImage(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
            model = ImageRequest.Builder(context).apply {
                crossfade(true)
                addHeader(
                    "Authorization",
                    "Bearer $token"
                )
                data(R.string.api_file.asString(avatarId))
            }.build(),
            placeholder = R.drawable.ic_avatar.asPainter(),
            error = R.drawable.ic_avatar.asPainter(),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row {
                Text(
                    modifier = Modifier.weight(8f),
                    text = fullName,
                    style = AppTheme.typography.titleSmall,
                    color = AppTheme.colors.textPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                rating?.let {
                    Text(
                        modifier = Modifier.weight(2f),
                        text = rating.toString(),
                        style = AppTheme.typography.titleSmall,
                        color = AppTheme.colors.pink100,
                        maxLines = 1,
                        textAlign = TextAlign.End
                    )
                }
            }
            if (status.isNotBlank()) {
                Text(
                    text = status,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "@$nickname",
                style = AppTheme.typography.caption2,
                color = AppTheme.colors.pink100,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun UserCardWithEditableTitle(
    status: String,
    fullName: String,
    nickname: String,
    avatarId: String,
    token: String,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier,
    rating: Int? = null,
    assignNewTitle: (String) -> Unit
) {
    val context = LocalContext.current
    var showBottomSheet by rememberState { false }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AppTheme.colors.backgroundSecondary)
            .combinedClickable(
                onClick = {
                    onCardClick.invoke()
                },
                onLongClick = {
                    scope.launch {
                        sheetState.show()
                        showBottomSheet = true
                    }
                }
            )
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AsyncImage(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
            model = ImageRequest.Builder(context).apply {
                crossfade(true)
                addHeader(
                    "Authorization",
                    "Bearer $token"
                )
                data(R.string.api_file.asString(avatarId))
            }.build(),
            placeholder = R.drawable.ic_avatar.asPainter(),
            error = R.drawable.ic_avatar.asPainter(),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row {
                Text(
                    modifier = Modifier.weight(8f),
                    text = fullName,
                    style = AppTheme.typography.titleSmall,
                    color = AppTheme.colors.textPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                rating?.let {
                    Text(
                        modifier = Modifier.weight(2f),
                        text = rating.toString(),
                        style = AppTheme.typography.titleSmall,
                        color = AppTheme.colors.pink100,
                        maxLines = 1,
                        textAlign = TextAlign.End
                    )
                }
            }
            if (status.isNotBlank()) {
                Text(
                    text = status,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "@$nickname",
                style = AppTheme.typography.caption2,
                color = AppTheme.colors.pink100,
                maxLines = 1
            )
        }
    }
    BottomSheet(
        show = showBottomSheet,
        sheetState = sheetState,
        headerText = R.string.profile_screen_edit_status.asString(),
        placeholderText = R.string.profile_screen_input_new_status.asString(),
        doneButtonText = R.string.profile_screen_done_status.asString(),
        onDismiss = {
            scope.launch {
                sheetState.hide()
                showBottomSheet = false
            }
        },
        onSave = assignNewTitle,
        currentContent = status
    )
}

@Composable
fun UserPickerCard(
    modifier: Modifier = Modifier,
    user: User,
    token: String,
    onUserSelect: (String) -> Unit,
    onLookupUser: (String) -> Unit,
) {
    val context = LocalContext.current

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AppTheme.colors.backgroundSecondary)
            .padding(8.dp)
            .clickableNoRipple {
                onUserSelect.invoke(user.id)
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape),
            painter = painterResource(
                if (user.selected) R.drawable.ic_add
                else R.drawable.ic_delete_in_invite_users
            ),
            tint = if (user.selected) AppTheme.colors.pink100
            else AppTheme.colors.textSecondary,
            contentDescription = null
        )
        AsyncImage(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
            model = ImageRequest.Builder(context).apply {
                crossfade(true)
                addHeader(
                    "Authorization",
                    "Bearer $token"
                )
                data(R.string.api_file.asString(user.avatarId))
            }.build(),
            placeholder = R.drawable.ic_avatar.asPainter(),
            error = R.drawable.ic_avatar.asPainter(),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(8.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = user.fullName,
                style = AppTheme.typography.titleSmall,
                color = AppTheme.colors.textPrimary
            )
            if (user.status.isNotBlank()) {
                Text(
                    text = user.status,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                    maxLines = 3
                )
            }
            Text(
                text = user.run { "@$nickname" },
                modifier = modifier.clickableNoRipple { onLookupUser.invoke(user.id) },
                style = AppTheme.typography.caption2,
                color = AppTheme.colors.pink100,
                maxLines = 1
            )
        }
    }
}