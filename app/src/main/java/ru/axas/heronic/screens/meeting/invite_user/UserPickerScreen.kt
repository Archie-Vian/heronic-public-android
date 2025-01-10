package ru.axas.heronic.screens.meeting.invite_user

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.screens.common.user.UserPickerCard
import ru.axas.heronic.screens.common.user.UserPickerCompatibleState
import ru.axas.heronic.screens.common.user.UserScreenCompatibleViewModel
import ru.axas.heronic.ui.theme.AppTheme

@Composable
fun UserPickerScreen(
    headerText: String,
    viewModel: UserScreenCompatibleViewModel,
    viewState: UserPickerCompatibleState,
    onLookupUser: (String) -> Unit
) {
    BackHandler(onBack = viewModel::prevState)
    val users by rememberUpdatedState(viewState.users)
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            Column {
                TopPanelBack(
                    modifier = Modifier,
                    text = headerText,
                    textStyle = AppTheme.typography.titleSmall,
                    onBackClick = viewModel::prevState
                )
                InputTextField(
                    modifier = Modifier.padding(16.dp),
                    value = viewState.searchUserValue,
                    onValueChange = viewModel::updateSearchUserValue,
                    placeholder = R.string.common_search.asString(),
                    textStyle = AppTheme.typography.bodyLarge,
                    containerColor = AppTheme.colors.backgroundSecondary,
                    leadingIcon = {
                        Icon(
                            modifier = Modifier.size(24.dp),
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = AppTheme.colors.textSecondary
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
                .background(AppTheme.colors.backgroundPrimary),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (users.isNotEmpty()) {
                items(users) { user ->
                    UserPickerCard(
                        user = user,
                        onUserSelect = viewModel::selectUser,
                        onLookupUser = { onLookupUser.invoke(user.id) },
                        token = viewState.token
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
                        color = AppTheme.colors.textSecondary,
                        style = AppTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}