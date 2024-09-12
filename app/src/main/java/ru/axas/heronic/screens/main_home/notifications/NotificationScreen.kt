package ru.axas.heronic.screens.main_home.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.models.api.Notification
import ru.axas.heronic.models.api.NotificationType
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun NotificationScreen(

){

}


@Preview(showBackground = true)
@Composable
fun NotificationItem(
    notification: Notification = Notification(
        user_avatar = R.drawable.ic_avatar,
        user_name = "@ItIsNotEnd",
        event_name = "Дегустация вин",
        event_id = 2,
        message = "приглашает вас посетить мероприятие",
        timeStamp = 300,
        notification_type = NotificationType.MODERATION
    )
){

    val avatarPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(
                when (notification.notification_type){
                    NotificationType.INVITE -> {notification.user_avatar ?: R.drawable.ic_avatar}
                    NotificationType.MODERATION -> {notification.user_avatar ?: R.drawable.ic_avatar}
                    NotificationType.INFO -> {if (notification.event_id != null) R.drawable.ic_event_placeholder else R.drawable.ic_system_message}
                }
            )
            .crossfade(true)
            .build()
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.default_padding))
    ) {

        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.notification_avatar_size))
                .clip(CircleShape)
                .background(ThemeHeronic.colors.secondary)
        ){
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .paint(
                        painter = avatarPainter,
                        sizeToIntrinsics = true,
                        alignment = Alignment.Center,
                        contentScale = ContentScale.Fit
                    )
            )
        }

        Column(
            modifier = Modifier
                .padding(start = dimensionResource(R.dimen.default_padding))
        ) {

           when(notification.notification_type){
               NotificationType.INVITE -> {
                   var isGo by rememberState {false}
                   //заголовок
                   Text(
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                       text = notification.user_name ?: "",
                       color = ThemeHeronic.colors.secondary,
                       style = ThemeHeronic.typography.titleSmall2
                   )
                   //Сообщение
                   Text(
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                       text = notification.message ?: "",
                       color = ThemeHeronic.colors.onPrimary,
                       style = ThemeHeronic.typography.span
                   )
                   //Название мероприятия
                   Text(
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                       text = notification.event_name ?: "",
                       color = ThemeHeronic.colors.onPrimary,
                       style = ThemeHeronic.typography.titleSmall
                   )
                   //Через сколько времени
                   Text(
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                       text = "через ${notification.timeStamp} дней" ?: "",
                       color = ThemeHeronic.colors.lightGrey,
                       style = ThemeHeronic.typography.bodyLarge
                   )
                   //Кнопка "пойду"
                   ButtonApp(
                       modifier = Modifier
                           .height(dimensionResource(R.dimen.button_details_height)),
                       text = if (!isGo) stringResource(R.string.button_i_will_go) else stringResource(R.string.button_i_wont_go),
                       shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
                       contentColor = ThemeHeronic.colors.primary,
                       backgroundColor = ThemeHeronic.colors.secondary,
                       contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding), vertical = dimensionResource(R.dimen.small_def_padding) / 2),
                       onClick = { isGo = !isGo }
                   )

               }
               NotificationType.MODERATION -> {
                   var isAnswered by rememberState { false }
                   //заголовок
                   Text(
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                       text = notification.user_name ?: "",
                       color = ThemeHeronic.colors.secondary,
                       style = ThemeHeronic.typography.titleSmall2
                   )
                   //Сообщение
                   Text(
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                       text = notification.message ?: "",
                       color = ThemeHeronic.colors.onPrimary,
                       style = ThemeHeronic.typography.span
                   )
                   //Название мероприятия
                   Text(
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                       text = notification.event_name ?: "",
                       color = ThemeHeronic.colors.onPrimary,
                       style = ThemeHeronic.typography.titleSmall
                   )
                   //Через сколько времени
                   Text(
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                       text = "через ${notification.timeStamp} дней" ?: "",
                       color = ThemeHeronic.colors.lightGrey,
                       style = ThemeHeronic.typography.bodyLarge
                   )
                   //принять или отказаться от модерации
                   if (!isAnswered){
                       Row{
                           ButtonApp(
                               modifier = Modifier
                                   .height(dimensionResource(R.dimen.button_details_height)),
                               text = stringResource(R.string.button_accept),
                               shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
                               contentColor = ThemeHeronic.colors.primary,
                               backgroundColor = ThemeHeronic.colors.secondary,
                               contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding), vertical = dimensionResource(R.dimen.small_def_padding) / 2),
                               onClick = { /*TODO*/ })

                           ButtonApp(
                               modifier = Modifier
                                   .height(dimensionResource(R.dimen.button_details_height))
                                   .padding(start = dimensionResource(R.dimen.small_def_padding)),
                               text = stringResource(R.string.button_refuse),
                               shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
                               contentColor = ThemeHeronic.colors.primary,
                               backgroundColor = ThemeHeronic.colors.greyNotification,
                               contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.default_padding), vertical = dimensionResource(R.dimen.small_def_padding) / 2),
                               onClick = { /*TODO*/ })
                       }

                   }

               }
               NotificationType.INFO -> TODO()
           }
        }

    }



}