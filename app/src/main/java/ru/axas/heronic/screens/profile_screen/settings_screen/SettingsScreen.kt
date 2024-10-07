package ru.axas.heronic.screens.profile_screen.settings_screen

import android.content.Intent
import android.provider.Settings
import androidx.annotation.StringRes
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.SwitchRow
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.compose_items.utils.LifeScreen
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.ui.theme.ThemeHeronic

class SettingsScreen(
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
        val model = hiltViewModelApp<SettingsViewModel>(navController, entry)
        SettingsContent(
            onClickBack = model::goBackStack,
            onClickEditProfile = model::goToEditProfile,
            onClickVerifyProfile = {},
            onClickEditPhone = {},
            onClickAboutApp = {},
            onClickUserAgreement = {},
            onClickPolicy = {},
            onClickAboutDev = model::goToAboutDeveloper,
            onClickLeave = model::executeExitUser,
            onClickDelete = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsContent(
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
) {
    val context = LocalContext.current
    val sendIntent: Intent = Intent().apply {
        action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    }
    val notificationIntent = Intent.createChooser(sendIntent, null)

    var isNotificationOn by rememberState {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    LifeScreen(
        onResume = {
            isNotificationOn = NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.notificationsBackground,
        topBar = {
            TopPanelBack(
                text = stringResource(R.string.text_settings_title),
                onClick = onClickBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            RowButtonSetting(
                text = stringResource(R.string.text_profile_edit),
                onClick = onClickEditProfile,
            )

            RowButtonSetting(
                text = stringResource(R.string.text_settings_verify_profile),
                onClick = onClickVerifyProfile,
            )

            RowButtonSetting(
                text = stringResource(R.string.text_settings_edit_phone),
                onClick = onClickEditPhone,
            )

            RowButtonSetting(
                text = stringResource(R.string.text_settings_about_app),
                onClick = onClickAboutApp,
            )

            RowButtonSetting(
                text = stringResource(R.string.text_settings_user_agreement),
                onClick = onClickUserAgreement,
            )

            RowButtonSetting(
                text = stringResource(R.string.text_settings_policy),
                onClick = onClickPolicy,
            )

            RowButtonSetting(
                text = stringResource(R.string.text_settings_about_dev),
                onClick = onClickAboutDev,
            )

            SwitchRow(
                modifier = Modifier
                    .background(ThemeHeronic.colors.primary)
                    .padding(16.dp),
                isCheck = isNotificationOn,
                text = stringResource(R.string.button_notification),
                onSwitch = { context.startActivity(notificationIntent) },
                style = ThemeHeronic.typography.bodyMedium
            )

            DestructAccountSetting(
                textResId = R.string.text_leave_account,
                onClick = onClickLeave
            )

            DestructAccountSetting(
                textResId = R.string.text_delete_account,
                onClick = onClickDelete
            )
        }
    }
}

@Composable
private fun RowButtonSetting(
    modifier: Modifier = Modifier,
    text: String,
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
                indication = rememberRipple(),
                role = Role.Button,
                onClick = onClick
            )
            .padding(16.dp),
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
            modifier = Modifier.padding(start = dimensionResource(R.dimen.small_def_padding)),
            painter = painterResource(id = R.drawable.ic_arrow),
            contentDescription = ""
        )
    }
}

@Composable
fun DestructAccountSetting(
    @StringRes textResId: Int,
    onClick: () -> Unit
) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberRipple(),
                role = Role.Button,
                onClick = onClick
            )
            .background(ThemeHeronic.colors.primary)
            .padding(16.dp),
        text = stringResource(textResId),
        style = ThemeHeronic.typography.bodyMedium,
        color = ThemeHeronic.colors.secondary
    )
}