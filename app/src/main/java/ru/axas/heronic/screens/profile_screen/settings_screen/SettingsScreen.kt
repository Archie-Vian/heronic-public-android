package ru.axas.heronic.screens.profile_screen.settings_screen

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.NotificationManagerCompat
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.SwitchRow
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.compose_items.utils.LifeScreen
import ru.axas.heronic.ui.theme.ThemeHeronic

@Preview(showBackground = true)
@Composable
fun SettingsScreen(
    isNotificationOn: Boolean = false,
    onClickBack: () -> Unit = {},
    onClickEditProfile: () -> Unit = {},
    onClickVerifyProfile: () -> Unit = {},
    onClickEditPhone: () -> Unit = {},
    onClickAboutApp: () -> Unit = {},
    onClickUserAgreement: () -> Unit = {},
    onClickPolicy: () -> Unit = {},
    onClickAboutDev: () -> Unit = {},
    onClickLeave: () -> Unit = {},
    onClickDelete: () -> Unit = {},
){
    val context = LocalContext.current
    val sendIntent: Intent = Intent().apply {
        action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    }
    val notificationIntent = Intent.createChooser(sendIntent, null)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeHeronic.colors.primary)
            .padding(bottom = dimensionResource(R.dimen.nav_bottom_bar_height))
    ) {
        Column(
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.top_panel_height))
                .align(Alignment.TopCenter)
                .fillMaxSize()
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.default_padding))
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {

                RowButtonSetting(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding)),
                    text = stringResource(R.string.text_profile_edit),
                    onClick = onClickEditProfile,
                )

                RowButtonSetting(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding)),
                    text = stringResource(R.string.text_settings_verify_profile),
                    onClick = onClickVerifyProfile,
                )

                RowButtonSetting(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding)),
                    text = stringResource(R.string.text_settings_edit_phone),
                    onClick = onClickEditPhone,
                )

                RowButtonSetting(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding)),
                    text = stringResource(R.string.text_settings_about_app),
                    onClick = onClickAboutApp,
                )

                RowButtonSetting(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding)),
                    text = stringResource(R.string.text_settings_user_agreement),
                    onClick = onClickUserAgreement,
                )

                RowButtonSetting(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding)),
                    text = stringResource(R.string.text_settings_policy),
                    onClick = onClickPolicy,
                )

                RowButtonSetting(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding)),
                    text = stringResource(R.string.text_settings_about_dev),
                    onClick = onClickAboutDev,
                )


                SwitchRow(
                    modifier = Modifier,
                    isCheck = isNotificationOn,
                    text = stringResource(R.string.button_notification),
                    onSwitch = {
                        context.startActivity(notificationIntent)
                    },
                    style = ThemeHeronic.typography.bodyMedium
                )

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.default_padding))
                        .clickable(
                            onClick = onClickLeave
                        ),
                    text = stringResource(R.string.text_leave_account),
                    style = ThemeHeronic.typography.bodyMedium,
                    color = ThemeHeronic.colors.secondary
                )

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.default_padding))
                        .clickable(
                            onClick = onClickDelete
                        ),
                    text = stringResource(R.string.text_delete_account),
                    style = ThemeHeronic.typography.bodyMedium,
                    color = ThemeHeronic.colors.secondary
                )
            }
        }

        TopPanelBack(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.text_settings_title),
            onClick = onClickBack
        )
    }
}


@Composable
private fun RowButtonSetting(
    modifier: Modifier = Modifier,
    text: String ,
    onClick: () -> Unit,
    contentColor: Color = ThemeHeronic.colors.onPrimary,
    containerColor: Color = ThemeHeronic.colors.primary,
    shape: Shape = RectangleShape,
    styleContent: TextStyle = ThemeHeronic.typography.bodyMedium,
) {

    Row(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        Text(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            style = styleContent,
            color = contentColor,
            text = text
        )

        Icon(
            modifier = Modifier
                .padding(start = dimensionResource(R.dimen.small_def_padding)),
            painter = painterResource(id = R.drawable.ic_arrow),
            contentDescription = "")

    }
}