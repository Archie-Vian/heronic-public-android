package ru.axas.heronic.screens.community

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.CommonTopBar
import ru.axas.heronic.base.compose_items.IconButton
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.asVector
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.slideInTransition
import ru.axas.heronic.base.extensions.slideOutTransition
import ru.axas.heronic.base.utils.router.ScreenCompanionRouter
import ru.axas.heronic.base.utils.ui.BaseScreen
import ru.axas.heronic.models.api.sense.MarketSense
import ru.axas.heronic.screens.community.model.User
import ru.axas.heronic.ui.theme.AppTheme

class CommunityScreen(
    navBuilder: NavGraphBuilder,
    navController: NavHostController
) : BaseScreen(navBuilder, navController) {

    companion object : ScreenCompanionRouter() {
        override fun route(host: NavHostController?) = host?.navigate(route)
    }

    fun addScreen() = addScreenWithAnimation(route) { entry ->
        val viewModel = hiltViewModelApp<CommunityViewModel>()
        val viewState by viewModel.viewState.collectAsState()
        val contentState = viewState.contentState
        val nextDirection = viewState.nextDirection
        val enterTransition = slideInTransition(nextDirection)
        val exitTransition = slideOutTransition(nextDirection)

        AnimatedVisibility(
            visible = contentState == CommunityContentState.CONTACTS,
            enter = enterTransition,
            exit = exitTransition,
        ) {
            ContactsScreenContent(
                viewModel = viewModel,
                users = viewState.contacts,
                search = TextFieldValue(),
                onSearchChange = {}, // TODO
                navController = navController
            )
        }

        AnimatedVisibility(
            visible = contentState == CommunityContentState.SENSES,
            enter = enterTransition,
            exit = exitTransition,
        ) {
            SensesScreenContent(
                viewModel = viewModel,
                senses = viewState.senses,
                search = TextFieldValue(),
                onSearchChange = {}, // TODO
            )
        }

        AnimatedVisibility(
            visible = contentState == CommunityContentState.IDEOLOGS,
            enter = enterTransition,
            exit = exitTransition,
        ) {
            // TODO
        }
    }
}

@Composable
fun ContactsScreenContent(
    viewModel: CommunityViewModel,
    users: List<User>,
    search: TextFieldValue,
    onSearchChange: (TextFieldValue) -> Unit,
    navController: NavHostController
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            Column {
                CommonTopBar(
                    textTitle = R.string.contacts_screen_title.asString(),
                    textStyle = AppTheme.typography.titleSmall,
                    rightContent = {
                        IconButton(
                            imageVector = R.drawable.ic_communities.asVector(),
                            tint = AppTheme.colors.topIconTint,
                            backgroundColor = AppTheme.colors.topIconBackground,
                            hasRipple = true,
                            contentPadding = PaddingValues(8.dp),
                            onClick = {
                                viewModel.setNextDirectionRight()
                                viewModel.setContentStateSenses()
                            }
                        )
                    }
                )
                InputTextField(
                    modifier = Modifier.padding(16.dp),
                    value = search,
                    onValueChange = onSearchChange,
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
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (users.isNotEmpty()) {
                items(users) { user ->
                    UserCard(
                        fullName = user.fullName,
                        status = user.status,
                        nickname = user.nickname,
                        onCardClick = { viewModel.goToProfile(user.id, navController) }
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
                        color = AppTheme.colors.textSecondary,
                        style = AppTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
fun SensesScreenContent(
    viewModel: CommunityViewModel,
    senses: List<MarketSense>,
    search: TextFieldValue,
    onSearchChange: (TextFieldValue) -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            Column {
                CommonTopBar(
                    textTitle = R.string.senses_screen_title.asString(),
                    textStyle = AppTheme.typography.titleSmall,
                    leftContent = {
                        IconButton(
                            modifier = Modifier.rotate(180f),
                            imageVector = R.drawable.ic_arrow.asVector(),
                            tint = AppTheme.colors.topIconTint,
                            backgroundColor = AppTheme.colors.topIconBackground,
                            hasRipple = true,
                            contentPadding = PaddingValues(8.dp),
                            onClick = {
                                viewModel.setNextDirectionLeft()
                                viewModel.setContentStateContacts()
                            }
                        )
                    }
                )
                InputTextField(
                    modifier = Modifier.padding(16.dp),
                    value = search,
                    onValueChange = onSearchChange,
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
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (senses.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            modifier = Modifier.weight(2f),
                            text = R.string.senses_screen_sense.asString(),
                            style = AppTheme.typography.caption,
                            color = AppTheme.colors.textSecondary,
                            maxLines = 1
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = R.string.senses_screen_score.asString(),
                            style = AppTheme.typography.caption,
                            color = AppTheme.colors.textSecondary,
                            maxLines = 1
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = R.string.senses_screen_dynamic.asString(),
                            style = AppTheme.typography.caption,
                            color = AppTheme.colors.textSecondary,
                            maxLines = 1,
                            textAlign = TextAlign.End
                        )
                    }
                }
                items(senses) { sense ->
                    SenseCard(
                        code = sense.code,
                        name = sense.name,
                        rating = sense.rating,
                        dynamic = sense.dynamic,
                        onCardClick = {} // TODO
                    )
                }
            } else {
                item {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.default_padding)),
                        text = R.string.senses_screen_not_found.asString(),
                        textAlign = TextAlign.Center,
                        color = AppTheme.colors.textSecondary,
                        style = AppTheme.typography.bodyLarge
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
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AppTheme.colors.backgroundSecondary)
            .clickableRipple(onCardClick)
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
                style = AppTheme.typography.titleSmall,
                color = AppTheme.colors.textPrimary,
                maxLines = 1
            )
            if (status.isNotBlank()) {
                Text(
                    text = status,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textSecondary,
                    maxLines = 3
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

@Composable
private fun SenseCard(
    code: String,
    name: String,
    rating: Int,
    dynamic: Double,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AppTheme.colors.backgroundSecondary)
            .clickableRipple(onCardClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.weight(2f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = code,
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colors.pink100,
                maxLines = 1
            )
            Text(
                text = name,
                style = AppTheme.typography.caption,
                color = AppTheme.colors.textPrimary,
                maxLines = 1
            )
        }
        Text(
            modifier = Modifier.weight(1f),
            text = rating.toString(),
            style = AppTheme.typography.titleMedium,
            color = AppTheme.colors.textPrimary,
            maxLines = 1
        )
        Text(
            modifier = Modifier.weight(1f),
            text = "${dynamic.toString().format("%.1f")}%",
            style = AppTheme.typography.titleMedium,
            color = if (dynamic >= 0.0) AppTheme.colors.green
            else AppTheme.colors.textSecondary,
            maxLines = 1,
            textAlign = TextAlign.End
        )
    }
}