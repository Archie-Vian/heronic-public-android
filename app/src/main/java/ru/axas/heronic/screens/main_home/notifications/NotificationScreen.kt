package ru.axas.heronic.screens.main_home.notifications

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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.api.Notification
import ru.axas.heronic.models.api.Notification.NotificationInfo
import ru.axas.heronic.models.api.Notification.NotificationInvite
import ru.axas.heronic.ui.theme.ThemeHeronic

class NotificationScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val rote = keyName.setNameNavArguments()
        fun rote(host: NavHostController?) {
            host ?: return
            host.navigate(rote)
        }
    }

    fun addRoute() = navBuilder.composable(route = rote) { entry ->
        val viewModel = hiltViewModelApp<NotificationViewModel>(navController, entry)
        val viewState by viewModel.viewState.collectAsState()

        when (val state = viewState) {
            NotificationScreenState.Init -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is NotificationScreenState.Success -> {
                NotificationContent(
                    onClickBack = viewModel::goBackStack,
                    notifications = state.notifications,
                    invites = state.invites
                )
            }
        }

        LaunchedEffect(key1 = viewState) {
            viewModel.getNotifications()
        }
    }
}

@Preview
@Composable
private fun NotificationContent(
    notifications: List<NotificationInfo> = emptyList(),
    invites: List<NotificationInvite> = emptyList(),
    onClickBack: () -> Unit = {}
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.notificationsBackground,
        topBar = {
            TopPanelBack(
                text = stringResource(R.string.button_notification),
                onClick = onClickBack
            )
        }
    ) { innerPadding ->
        /*Сделать пагинацию, если изменят бэк*/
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
                NotificationItem(item)
            }
        }
    }
}

@Composable
fun NotificationItem(notification: Notification) {
    val avatarPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(
                R.drawable.ic_avatar
//                when (notification) {
//                    is NotificationInfo -> {
//                        notification.userAvatar ?: R.drawable.ic_avatar
//                    }
//
//                    NotificationType.MODERATION -> {
//                        notification.userAvatar ?: R.drawable.ic_avatar
//                    }
//
//                    NotificationType.INFO -> {
//                        if (notification.eventId != null) R.drawable.ic_event_placeholder else R.drawable.ic_system_message
//                    }
//                }
            )
            .crossfade(true)
            .build()
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = ThemeHeronic.colors.primary,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(dimensionResource(R.dimen.default_padding))
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.notification_avatar_size))
                .clip(CircleShape)
                .background(ThemeHeronic.colors.secondary)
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
                is NotificationInvite -> {
                    var isGo by rememberState { false }
                    //заголовок
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = notification.userName,
                        color = ThemeHeronic.colors.secondary,
                        style = ThemeHeronic.typography.titleSmall2
                    )
                    //Сообщение
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = notification.message,
                        color = ThemeHeronic.colors.onPrimary,
                        style = ThemeHeronic.typography.span
                    )
                    //Название мероприятия
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = notification.eventName,
                        color = ThemeHeronic.colors.onPrimary,
                        style = ThemeHeronic.typography.titleSmall
                    )
                    //Через сколько времени
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = "через ${notification.date} дней", // заменить на timestamp
                        color = ThemeHeronic.colors.lightGrey,
                        style = ThemeHeronic.typography.bodyLarge
                    )
                    //Кнопка "пойду"
                    ButtonApp(
                        modifier = Modifier
                            .height(dimensionResource(R.dimen.button_details_height)),
                        text = if (!isGo) stringResource(R.string.button_i_will_go) else stringResource(
                            R.string.button_i_wont_go
                        ),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
                        contentColor = ThemeHeronic.colors.primary,
                        backgroundColor = ThemeHeronic.colors.secondary,
                        contentPadding = PaddingValues(
                            horizontal = dimensionResource(R.dimen.default_padding),
                            vertical = dimensionResource(R.dimen.small_def_padding) / 2
                        ),
                        onClick = { isGo = !isGo }
                    )
                }

//                NotificationType.MODERATION -> {
//                    var isAnswered by rememberState { false }
//                    //заголовок
//                    Text(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
//                        text = notification.userName ?: "",
//                        color = ThemeHeronic.colors.secondary,
//                        style = ThemeHeronic.typography.titleSmall2
//                    )
//                    //Сообщение
//                    Text(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
//                        text = notification.message ?: "",
//                        color = ThemeHeronic.colors.onPrimary,
//                        style = ThemeHeronic.typography.span
//                    )
//                    //Название мероприятия
//                    Text(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
//                        text = notification.eventName ?: "",
//                        color = ThemeHeronic.colors.onPrimary,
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
//                                modifier = Modifier
//                                    .height(dimensionResource(R.dimen.button_details_height)),
//                                text = stringResource(R.string.button_accept),
//                                shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
//                                contentColor = ThemeHeronic.colors.primary,
//                                backgroundColor = ThemeHeronic.colors.secondary,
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
//                                contentColor = ThemeHeronic.colors.primary,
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

                is NotificationInfo -> {
                    //заголовок
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = notification.eventName,
                        color = ThemeHeronic.colors.onPrimary,
                        style = ThemeHeronic.typography.titleSmall2
                    )
                    //Сообщение
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                        text = notification.message,
                        color = ThemeHeronic.colors.onPrimary,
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