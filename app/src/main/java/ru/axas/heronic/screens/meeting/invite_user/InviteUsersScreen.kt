package ru.axas.heronic.screens.meeting.invite_user

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.screens.meeting.invite_user.model.User
import ru.axas.heronic.ui.theme.HeronicTheme
import ru.axas.heronic.ui.theme.ThemeHeronic

@Preview
@Composable
private fun PrevInviteUsersScreen() {
    HeronicTheme {
        InviteUsersScreen(
            users = listOf(
                User(
                    id = "0",
                    firstName = "Родион",
                    lastName = "Аккордион",
                    about = "Павел дуров ловит кур, вот такой он самодур!",
                    nickname = "OldFagggot"
                ),
                User(
                    id = "1",
                    firstName = "Диана",
                    lastName = "Российская",
                    about = "Люблю Русь",
                    nickname = "Russia"
                )
            ),
            onBackClick = {},
            onAddUserClick = {},
            onDeleteUserClick = {},
            searchSenseTag = TextFieldValue(),
            onSearchSenseTagChange = {}
        )
    }
}

@Composable
fun InviteUsersScreen(
    users: List<User>,
    onBackClick: () -> Unit,
    onAddUserClick: () -> Unit,
    onDeleteUserClick: () -> Unit,
    searchSenseTag: TextFieldValue,
    onSearchSenseTagChange: (TextFieldValue) -> Unit
) {
    BackHandler(onBack = onBackClick)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.backgroundPrimary,
        topBar = {
            Column {
                TopPanelBack(
                    modifier = Modifier,
                    text = R.string.invite_users_screen_title.asString(),
                    textStyle = ThemeHeronic.typography.titleSmall,
                    onBackClick = onBackClick
                )
                InputTextField(
                    modifier = Modifier.padding(16.dp),
                    value = searchSenseTag,
                    onValueChange = onSearchSenseTagChange,
                    placeholder = R.string.invite_users_screen_search.asString(),
                    textStyle = ThemeHeronic.typography.bodyLarge,
                    containerColor = ThemeHeronic.colors.backgroundSecondary,
                    leadingIcon = {
                        Icon(
                            modifier = Modifier.size(24.dp),
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = ThemeHeronic.colors.textSecondary
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
                .background(ThemeHeronic.colors.backgroundPrimary),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (users.isNotEmpty()) {
                items(users) { user ->
                    UserCard(
                        fullName = user.run { "$lastName $firstName" },
                        about = user.about,
                        nickname = user.nickname
                    )
                }
            } else {
                item {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.default_padding)),
                        text = R.string.invite_users_screen_not_found.asString(),
                        textAlign = TextAlign.Center,
                        color = ThemeHeronic.colors.textSecondary,
                        style = ThemeHeronic.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun UserCard(
    about: String,
    fullName: String,
    nickname: String,
    modifier: Modifier = Modifier,
) {
    var added by rememberState { false }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ThemeHeronic.colors.backgroundSecondary)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .clickableNoRipple { added = !added },
            painter = painterResource(
                if (added) R.drawable.ic_add_in_invite_users
                else R.drawable.ic_delete_in_invite_users
            ),
            tint = if (added) ThemeHeronic.colors.pink100
            else ThemeHeronic.colors.textPrimary,
            contentDescription = null
        )
        Image(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
            painter = painterResource(R.drawable.ic_avatar),
            contentDescription = null
        )
        Spacer(Modifier.width(8.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = fullName,
                style = ThemeHeronic.typography.titleSmall,
                color = ThemeHeronic.colors.textPrimary,
                maxLines = 1
            )
            if (about.isNotBlank()) {
                Text(
                    text = about,
                    style = ThemeHeronic.typography.caption,
                    color = ThemeHeronic.colors.textSecondary,
                    maxLines = 3
                )
            }
            Text(
                text = "@$nickname",
                style = ThemeHeronic.typography.caption2,
                color = ThemeHeronic.colors.pink100,
                maxLines = 1
            )
        }
    }
}