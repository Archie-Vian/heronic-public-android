package ru.axas.heronic.screens.contacts

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import ru.axas.heronic.base.compose_items.CommonTopBar
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.screens.contacts.model.User
import ru.axas.heronic.ui.theme.CalendarDatePurple
import ru.axas.heronic.ui.theme.ThemeHeronic

@Preview
@Composable
private fun PrevContactsScreen() {
    ContactsScreen(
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
        searchSenseTag = TextFieldValue(),
        onSearchSenseTagChange = {}
    )
}

@Composable
fun ContactsScreen(
    users: List<User>,
    onBackClick: () -> Unit,
    searchSenseTag: TextFieldValue,
    onSearchSenseTagChange: (TextFieldValue) -> Unit
) {
    BackHandler(onBack = onBackClick)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            Column {
                CommonTopBar(
                    textTitle = "Контакты",
                    textStyle = ThemeHeronic.typography.titleSmall,
                    rightContent = {
                        Icon(
                            modifier=Modifier.size(24.dp),
                            painter = painterResource(R.drawable.ic_add_in_contacts),
                            contentDescription = null,
                            tint = CalendarDatePurple
                        )
                    }
                )
                InputTextField(
                    modifier = Modifier.padding(16.dp),
                    value = searchSenseTag,
                    onValueChange = onSearchSenseTagChange,
                    placeholder = "Поиск",
                    textStyle = ThemeHeronic.typography.bodyLarge,
                    focusedTextColor = ThemeHeronic.colors.onPrimary,
                    unfocusedTextColor = ThemeHeronic.colors.onPrimary,
                    focusedContainerColor = ThemeHeronic.colors.textFieldColor,
                    unfocusedContainerColor = ThemeHeronic.colors.textFieldColor,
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
                .background(ThemeHeronic.colors.textFieldColor),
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
                        text = "Пользователи не найдены",
                        textAlign = TextAlign.Center,
                        color = ThemeHeronic.colors.onPrimaryVariant,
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
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ThemeHeronic.colors.primary)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
            painter = painterResource(R.drawable.ic_avatar),
            contentDescription = null
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = fullName,
                style = ThemeHeronic.typography.titleSmall,
                color = ThemeHeronic.colors.memberNameColor,
                maxLines = 1
            )
            if (about.isNotBlank()) {
                Text(
                    text = about,
                    style = ThemeHeronic.typography.caption,
                    color = ThemeHeronic.colors.memberDescriptionColor,
                    maxLines = 3
                )
            }
            Text(
                text = "@$nickname",
                style = ThemeHeronic.typography.caption2,
                color = ThemeHeronic.colors.secondary,
                maxLines = 1
            )
        }
    }
}