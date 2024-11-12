package ru.axas.heronic.screens.contacts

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.CommonTopBar
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.screens.contacts.model.User
import ru.axas.heronic.ui.theme.HeronicTheme
import ru.axas.heronic.ui.theme.ThemeHeronic

class ContactsScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<ContactsViewModel>(navController, entry)
        val viewState by viewModel.viewState.collectAsState()

        ContactsScreenContent(
            users = viewState.users,
            search = TextFieldValue(),
            onSearchChange = {}
        )
    }
}

@Preview
@Composable
private fun PrevContactsScreen() {
    HeronicTheme {
        ContactsScreenContent(
            users = listOf(
                User(
                    id = "0",
                    fullName = "Аккордион Аккордион",
                    status = "Павел дуров ловит кур, вот такой он самодур!",
                    nickname = "OldFagggot",
                    avatarId = ""
                ),
                User(
                    id = "1",
                    fullName = "Российская Диана",
                    status = "Люблю Русь",
                    nickname = "Russia",
                    avatarId = ""
                )
            ),
            search = TextFieldValue(),
            onSearchChange = {}
        )
    }
}

@Composable
fun ContactsScreenContent(
    users: List<User>,
    search: TextFieldValue,
    onSearchChange: (TextFieldValue) -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.backgroundPrimary,
        topBar = {
            Column {
                CommonTopBar(
                    textTitle = R.string.contacts_screen_title.asString(),
                    textStyle = ThemeHeronic.typography.titleSmall,
                    rightContent = {
                        Icon(
                            modifier = Modifier.size(24.dp),
                            painter = painterResource(R.drawable.ic_add_in_contacts),
                            contentDescription = null,
                            tint = ThemeHeronic.colors.purple
                        )
                    }
                )
                InputTextField(
                    modifier = Modifier.padding(16.dp),
                    value = search,
                    onValueChange = onSearchChange,
                    placeholder = R.string.contacts_screen_search.asString(),
                    textStyle = ThemeHeronic.typography.bodyLarge,
                    containerColor = ThemeHeronic.colors.backgroundSecondary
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
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (users.isNotEmpty()) {
                items(users) { user ->
                    UserCard(
                        fullName = user.fullName,
                        status = user.status,
                        nickname = user.nickname
                    )
                }
            } else {
                item {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.default_padding)),
                        text = R.string.contacts_screen_not_found.asString(),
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
    status: String,
    fullName: String,
    nickname: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ThemeHeronic.colors.backgroundSecondary)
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
                color = ThemeHeronic.colors.textPrimary,
                maxLines = 1
            )
            if (status.isNotBlank()) {
                Text(
                    text = status,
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