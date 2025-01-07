package ru.axas.heronic.screens.common.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.asPainter
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableRipple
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