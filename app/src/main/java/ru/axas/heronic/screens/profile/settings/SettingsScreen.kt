package ru.axas.heronic.screens.profile.settings

import android.content.Intent
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.DialogYesOrNo
import ru.axas.heronic.base.compose_items.SwitchRow
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.compose_items.utils.LifeScreen
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.router.ScreenCompanionRouter
import ru.axas.heronic.base.utils.ui.BaseScreen
import ru.axas.heronic.ui.theme.AppTheme

class SettingsScreen(
    navBuilder: NavGraphBuilder,
    navController: NavHostController,
    private val sendMessageToSnackbar: (message: String) -> Unit,
) : BaseScreen(navBuilder, navController) {

    companion object : ScreenCompanionRouter() {
        override fun route(host: NavHostController?) = host?.navigate(route)
    }

    fun addScreen() = addScreenWithAnimation(route) { entry ->
        val viewModel = hiltViewModelApp<SettingsViewModel>()
        var showDialog by rememberState { false }

        SettingsContent(
            onBackClick = { viewModel.popBackStack(navController) },
            onEditProfileClick = { viewModel.goToEditProfile(navController) },
            onVerifyProfileClick = { sendMessageToSnackbar("TODO - Подтвердить профиль") }, // TODO
            onEditPhoneClick = { sendMessageToSnackbar("TODO - Изменить номер телефона") }, // TODO
            onAboutAppClick = { sendMessageToSnackbar("TODO - О приложении") }, // TODO
            onUserAgreementClick = { sendMessageToSnackbar("TODO - Соглашение пользователей") }, // TODO
            onPolicyClick = { sendMessageToSnackbar("TODO - Политика конфиденциальности") }, // TODO
            onAboutDevClick = { viewModel.goToAboutDeveloper(navController) },
            onLeaveClick = { showDialog = true },
            onDeleteClick = { sendMessageToSnackbar("TODO - Удалить аккаунт") }, // TODO
        )

        if (showDialog) {
            DialogYesOrNo(
                title = R.string.common_text_exit.asString(),
                onYesClick = {
                    viewModel.executeExitUser(navController)
                    showDialog = false
                },
                onNoClick = {
                    showDialog = false
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsContent(
    onBackClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onVerifyProfileClick: () -> Unit = {},
    onEditPhoneClick: () -> Unit = {},
    onAboutAppClick: () -> Unit = {},
    onUserAgreementClick: () -> Unit = {},
    onPolicyClick: () -> Unit = {},
    onAboutDevClick: () -> Unit = {},
    onLeaveClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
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
        containerColor = AppTheme.colors.backgroundPrimary,
        topBar = {
            TopPanelBack(
                text = R.string.settings_screen_title.asString(),
                onBackClick = onBackClick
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
                text = R.string.settings_screen_edit_profile.asString(),
                onClick = onEditProfileClick,
            )

            RowButtonSetting(
                text = R.string.settings_screen_verify_profile.asString(),
                onClick = onVerifyProfileClick,
            )

            RowButtonSetting(
                text = R.string.settings_screen_change_phone_number.asString(),
                onClick = onEditPhoneClick,
            )

            RowButtonSetting(
                text = R.string.settings_screen_about_app.asString(),
                onClick = onAboutAppClick,
            )

            RowButtonSetting(
                text = R.string.settings_screen_user_agreement.asString(),
                onClick = onUserAgreementClick,
            )

            RowButtonSetting(
                text = R.string.settings_screen_privacy_policy.asString(),
                onClick = onPolicyClick,
            )

            RowButtonSetting(
                text = R.string.settings_screen_about_developer.asString(),
                onClick = onAboutDevClick,
            )

            SwitchRow(
                modifier = Modifier
                    .background(AppTheme.colors.backgroundPrimary)
                    .padding(16.dp),
                isCheck = isNotificationOn,
                text = R.string.settings_screen_notifications.asString(),
                onSwitch = { context.startActivity(notificationIntent) },
                style = AppTheme.typography.bodyMedium
            )

            HorizontalDivider(color = AppTheme.colors.backgroundSecondary)

            DestructAccountSetting(
                textResId = R.string.settings_screen_logout,
                onClick = onLeaveClick
            )

            HorizontalDivider(color = AppTheme.colors.backgroundSecondary)

            DestructAccountSetting(
                textResId = R.string.settings_screen_delete_account,
                onClick = onDeleteClick
            )
        }
    }
}

@Composable
private fun RowButtonSetting(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit,
    contentColor: Color = AppTheme.colors.textPrimary,
    containerColor: Color = AppTheme.colors.backgroundPrimary,
    shape: Shape = RectangleShape,
    styleContent: TextStyle = AppTheme.typography.bodyMedium,
) {
    Column {
        Row(
            modifier = modifier
                .clip(shape)
                .background(containerColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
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
                contentDescription = "",
                tint = contentColor
            )
        }
        HorizontalDivider(color = AppTheme.colors.backgroundSecondary)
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
                indication = ripple(),
                role = Role.Button,
                onClick = onClick
            )
            .background(AppTheme.colors.backgroundPrimary)
            .padding(16.dp),
        text = stringResource(textResId),
        style = AppTheme.typography.bodyMedium,
        color = AppTheme.colors.pink100
    )
}