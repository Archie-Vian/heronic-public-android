package ru.axas.heronic.screens.main_home.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.api.Notification
import ru.axas.heronic.ui.theme.ThemeHeronic

class NotificationScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<NotificationViewModel>(navController, entry)
        val viewState by viewModel.viewState.collectAsState()

        NotificationContent(
            viewModel = viewModel,
            onBackClick = viewModel::goBackStack,
            notifications = buildList {
                addAll(viewState.notifications)
                addAll(viewState.invites)
            }
        )

        LaunchedEffect(key1 = Unit) {
            viewModel.getNotifications()
        }
    }
}

@Composable
private fun NotificationContent(
    viewModel: NotificationViewModel,
    notifications: List<Notification>,
    onBackClick: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.backgroundPrimary,
        topBar = {
            TopPanelBack(
                text = R.string.notification_screen_title.asString(),
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        if (notifications.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding()
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(notifications, key = { item -> item.id }) { item ->
                    NotificationItem(viewModel = viewModel, notification = item)
                }
            }
        } else {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding()
                    )
                    .padding(top = 12.dp),
                text = R.string.notification_screen_empty.asString(),
                textAlign = TextAlign.Center,
                color = ThemeHeronic.colors.textSecondary,
                style = ThemeHeronic.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun NotificationItem(
    viewModel: NotificationViewModel,
    notification: Notification
) {
    val avatarPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(R.drawable.ic_avatar)
            .crossfade(true)
            .build()
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = ThemeHeronic.colors.backgroundSecondary,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(dimensionResource(R.dimen.default_padding))
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.notification_avatar_size))
                .clip(CircleShape)
                .background(ThemeHeronic.colors.pink100)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .paint(
                        painter = avatarPainter,
                        alignment = Alignment.Center,
                        contentScale = ContentScale.Fit
                    )
            )
        }

        Column(
            modifier = Modifier
                .padding(start = dimensionResource(R.dimen.default_padding))
                .fillMaxWidth()
        ) {
            when (notification) {
                is Notification.Invite -> {
                    var isGo by rememberState { false }
                    // Заголовок
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = notification.author.nickname,
                        color = ThemeHeronic.colors.pink100,
                        style = ThemeHeronic.typography.titleSmall2
                    )
                    // Сообщение
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = Notification.Invite.message,
                        color = ThemeHeronic.colors.textSecondary,
                        style = ThemeHeronic.typography.span
                    )
                    // Название мероприятия
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = notification.eventName,
                        color = ThemeHeronic.colors.textPrimary,
                        style = ThemeHeronic.typography.titleSmall
                    )
                    // Через сколько времени
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = "через ${notification.date} дней", // TODO - заменить на timestamp
                        color = ThemeHeronic.colors.textSecondary,
                        style = ThemeHeronic.typography.span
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
                            backgroundColor = ThemeHeronic.colors.textSecondary,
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
                            backgroundColor = ThemeHeronic.colors.pink100,
                            contentColor = ThemeHeronic.colors.onPink100,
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
                        color = ThemeHeronic.colors.textPrimary,
                        style = ThemeHeronic.typography.titleSmall2
                    )
                    // Сообщение
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = Notification.Info.message,
                        color = ThemeHeronic.colors.textPrimary,
                        style = ThemeHeronic.typography.span
                    )
                }
            }
        }
    }
}

//val tempNotificationList: List<Notification> = listOf(
//    Notification(
//        id = 1,
//        user_avatar = R.drawable.ic_avatar,
//        user_name = "@TheRealSlimShady",
//        event_name = "Собираю команду на турнир по DOTA2",
//        event_id = 2,
//        message = "приглашает вас посетить мероприятие",
//        timeStamp = 300,
//        notification_type = NotificationType.INVITE
//    ),
//    Notification(
//        id = 12,
//        user_avatar = R.drawable.ic_avatar,
//        user_name = "@ItIsNotEnd",
//        event_name = "Дегустация вин",
//        event_id = 3,
//        message = "приглашает вас стать модератором мероприятия",
//        timeStamp = 300,
//        notification_type = NotificationType.MODERATION
//    ),
//    Notification(
//        id = 122,
//        user_avatar = R.drawable.ic_avatar,
//        user_name = "@ItIsNotEnd",
//        event_name = "Дегустация вин",
//        event_id = 3,
//        message = "приглашает вас стать модератором мероприятия",
//        timeStamp = 300,
//        notification_type = NotificationType.MODERATION
//    ),
//    Notification(
//        id = 123,
//        user_avatar = R.drawable.ic_avatar,
//        user_name = "@ItIsNotEnd",
//        event_name = "Дегустация вин",
//        event_id = 3,
//        message = "приглашает вас стать модератором мероприятия",
//        timeStamp = 300,
//        notification_type = NotificationType.MODERATION
//    ),
//    Notification(
//        id = 124,
//        user_avatar = R.drawable.ic_avatar,
//        user_name = "@ItIsNotEnd",
//        event_name = "Дегустация вин",
//        event_id = 3,
//        message = "приглашает вас стать модератором мероприятия",
//        timeStamp = 300,
//        notification_type = NotificationType.MODERATION
//    ),
//    Notification(
//        id = 22,
//        event_name = "Дегустация вин",
//        event_id = 3,
//        message = "Вы больше не являетесь участником встречи",
//        notification_type = NotificationType.INFO
//    ),
//    Notification(
//        id = 21,
//        user_name = "Обновление приложения",
//        message = "Версия 1.0.12 доступа для загрузки в GooglePlay и AppStore",
//        notification_type = NotificationType.INFO
//    )
//)