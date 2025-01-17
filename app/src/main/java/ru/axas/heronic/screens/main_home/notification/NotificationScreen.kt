package ru.axas.heronic.screens.main_home.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import coil.request.ImageRequest
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.asPainter
import ru.axas.heronic.base.extensions.asPlural
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.daysUntilNextDate
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.router.ScreenCompanionRouter
import ru.axas.heronic.base.utils.ui.BaseScreen
import ru.axas.heronic.models.api.Notification
import ru.axas.heronic.ui.theme.AppTheme

// TODO - пакет notification вынести отдельно из main_home
class NotificationScreen(
    navBuilder: NavGraphBuilder,
    navController: NavHostController
) : BaseScreen(navBuilder, navController) {

    companion object : ScreenCompanionRouter() {
        override fun route(host: NavHostController?) = host?.navigate(route)
    }

    fun addScreen() = addScreenWithAnimation(route) { entry ->
        val viewModel = hiltViewModelApp<NotificationViewModel>()
        val viewState by viewModel.viewState.collectAsState()

        NotificationContent(
            viewModel = viewModel,
            onBackClick = { viewModel.popBackStack(navController) },
            inviteItems = viewModel.getInvitesFlow(),
//            notifications = buildList {
//                addAll(viewState.notifications)
//                addAll(viewState.invites)
//            },
            token = viewState.token
        )

//        LaunchedEffect(Unit) { viewModel.getNotifications() }
    }
}

@Composable
private fun NotificationContent(
    viewModel: NotificationViewModel,
    inviteItems: LazyPagingItems<Notification.Invite>,
//    notifications: List<Notification>,
    onBackClick: () -> Unit,
    token: String
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            TopPanelBack(
                text = R.string.notification_screen_title.asString(),
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        if (inviteItems.itemCount == 0) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = innerPadding.calculateTopPadding())
                    .padding(top = 12.dp),
                text = R.string.notification_screen_empty.asString(),
                textAlign = TextAlign.Center,
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
                contentPadding = PaddingValues(top = 12.dp)
            ) {
                items(
                    count = inviteItems.itemCount,
                    key = inviteItems.itemKey { item -> item.id }
                ) { index ->
                    val invite = inviteItems[index] ?: return@items
                    if (invite.id !in viewModel.removedInvites)
                        NotificationItem(
                            modifier = Modifier.padding(bottom = 12.dp),
                            viewModel = viewModel,
                            notification = invite,
                            token = token
                        )
                }
            }
        }
//        if (notifications.isNotEmpty()) {
//            LazyColumn(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .padding(top = innerPadding.calculateTopPadding()),
//                verticalArrangement = Arrangement.spacedBy(12.dp),
//                contentPadding = PaddingValues(vertical = 12.dp)
//            ) {
//                items(notifications, key = { item -> item.id }) { item ->
//                    NotificationItem(viewModel, item, token)
//                }
//            }
//        } else {
//            Text(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(top = innerPadding.calculateTopPadding())
//                    .padding(top = 12.dp),
//                text = R.string.notification_screen_empty.asString(),
//                textAlign = TextAlign.Center,
//                color = AppTheme.colors.textSecondary,
//                style = AppTheme.typography.bodyLarge
//            )
//        }
    }
}

@Composable
private fun NotificationItem(
    modifier: Modifier = Modifier,
    viewModel: NotificationViewModel,
    notification: Notification,
    token: String
) {
    val context = LocalContext.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = AppTheme.colors.backgroundSecondary,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        if (notification is Notification.Invite) {
            AsyncImage(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(AppTheme.colors.pink100)
                    .border(1.dp, AppTheme.colors.backgroundTertiary, CircleShape),
                model = ImageRequest.Builder(context).apply {
                    crossfade(true)
                    addHeader(
                        "Authorization",
                        "Bearer $token"
                    )
                    data(R.string.api_file.asString(notification.author.avatarId))
                }.build(),
                placeholder = R.drawable.ic_avatar.asPainter(),
                error = R.drawable.ic_avatar.asPainter(),
                contentDescription = null,
                contentScale = ContentScale.Crop
            )
        }

        Column(
            modifier = Modifier
                .padding(start = dimensionResource(R.dimen.default_padding))
                .fillMaxWidth()
        ) {
            when (notification) {
                is Notification.Invite -> {
                    // Заголовок
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = "@${notification.author.nickname}",
                        color = AppTheme.colors.pink100,
                        style = AppTheme.typography.titleSmall2
                    )
                    // Сообщение
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = R.string.notification_screen_message_invite.asString(),
                        color = AppTheme.colors.textSecondary,
                        style = AppTheme.typography.span
                    )
                    // Название мероприятия
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = notification.eventName,
                        color = AppTheme.colors.textPrimary,
                        style = AppTheme.typography.titleSmall
                    )
                    // Через сколько времени
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = notification.startDate.daysUntilNextDate().let { days ->
                            when {
                                days < 0 -> R.string.common_meeting_past.asString()
                                days == 0 -> R.string.common_meeting_today.asString()
                                days == 1 -> R.string.common_meeting_tomorrow.asString()
                                else -> R.plurals.common_meeting_days_count.asPlural(days)
                            }
                        }
//                        R.plurals.common_days_count.asPlural(notification.startDate.daysUntilNextDate())
                        ,
                        color = AppTheme.colors.textSecondary,
                        style = AppTheme.typography.span
                    )

                    // Пойду/не пойду
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ButtonApp(
                            text = R.string.notification_screen_not_go.asString(),
                            contentPadding = PaddingValues(
                                horizontal = dimensionResource(R.dimen.default_padding),
                                vertical = dimensionResource(R.dimen.small_def_padding) / 2
                            ),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
                            backgroundColor = AppTheme.colors.textSecondary,
                            contentColor = Color.White,
                            onClick = { viewModel.dismissInvite(notification.id) }
                        )
                        ButtonApp(
                            text = R.string.notification_screen_go.asString(),
                            contentPadding = PaddingValues(
                                horizontal = dimensionResource(R.dimen.default_padding),
                                vertical = dimensionResource(R.dimen.small_def_padding) / 2
                            ),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
                            backgroundColor = AppTheme.colors.pink100,
                            contentColor = AppTheme.colors.onPink100,
                            onClick = { viewModel.acceptInvite(notification.id) },
                        )
                    }
                }

//                NotificationType.MODERATION -> {
//                    var isAnswered by rememberState { false }
//                    //заголовок
//                    Text(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
//                        text = notification.userName ?: "",
//                        color = ThemeHeronic.colors.pink100,
//                        style = ThemeHeronic.typography.titleSmall2
//                    )
//                    //Сообщение
//                    Text(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
//                        text = notification.message ?: "",
//                        color = ThemeHeronic.colors.textPrimary,
//                        style = ThemeHeronic.typography.span
//                    )
//                    //Название мероприятия
//                    Text(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
//                        text = notification.eventName ?: "",
//                        color = ThemeHeronic.colors.textPrimary,
//                        style = ThemeHeronic.typography.titleSmall
//                    )
//                    //Через сколько времени
//                    Text(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
//                        text = "через ${notification.timeStamp} дней" ?: "",
//                        color = ThemeHeronic.colors.lightGrey,
//                        style = ThemeHeronic.typography.bodyLarge
//                    )
//                    //принять или отказаться от модерации
//                    if (!isAnswered) {
//                        Row {
//                            ButtonApp(
//                                modifier = Modifier.height(dimensionResource(R.dimen.button_details_height)),
//                                text = stringResource(R.string.button_accept),
//                                shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
//                                contentColor = ThemeHeronic.colors.backgroundPrimary,
//                                backgroundColor = ThemeHeronic.colors.pink100,
//                                contentPadding = PaddingValues(
//                                    horizontal = dimensionResource(R.dimen.default_padding),
//                                    vertical = dimensionResource(R.dimen.small_def_padding) / 2
//                                ),
//                                onClick = {
//                                    isAnswered = true
//                                    /*TODO Отправка ответа на сервер*/
//                                })
//
//                            ButtonApp(
//                                modifier = Modifier
//                                    .height(dimensionResource(R.dimen.button_details_height))
//                                    .padding(start = dimensionResource(R.dimen.small_def_padding)),
//                                text = stringResource(R.string.button_refuse),
//                                shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
//                                contentColor = ThemeHeronic.colors.backgroundPrimary,
//                                backgroundColor = ThemeHeronic.colors.greyNotification,
//                                contentPadding = PaddingValues(
//                                    horizontal = dimensionResource(R.dimen.default_padding),
//                                    vertical = dimensionResource(R.dimen.small_def_padding) / 2
//                                ),
//                                onClick = {
//                                    isAnswered = true
//                                    /*TODO Отправка ответа на сервер*/
//                                }
//                            )
//                        }
//                    }
//                }

                is Notification.Info -> {
                    // Заголовок
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = notification.eventName,
                        color = AppTheme.colors.textPrimary,
                        style = AppTheme.typography.titleSmall2
                    )
                    // Сообщение
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = R.string.notification_screen_message_notification.asString(),
                        color = AppTheme.colors.textPrimary,
                        style = AppTheme.typography.span
                    )
                }
            }
        }
    }
}