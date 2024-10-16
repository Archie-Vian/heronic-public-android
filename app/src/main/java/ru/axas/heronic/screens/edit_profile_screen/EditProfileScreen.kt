package ru.axas.heronic.screens.edit_profile_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CropCamera
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.api.UserData
import ru.axas.heronic.ui.theme.ThemeHeronic

class EditProfileScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<EditProfileViewModel>(navController, entry)
        val viewState by viewModel.viewState.collectAsState()

        LaunchedEffect(key1 = Unit) {
            viewModel.getUserData()
        }

        when (val state = viewState) {
            EditProfileScreenState.Init -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is EditProfileScreenState.Success -> {
                val user = state.userData
                EditProfileContent(
                    onBackClick = viewModel::goBackStack,
                    updateNickname = viewModel::updateNickname,
                    updatePersonal = viewModel::updatePersonal,
                    updatePassword = viewModel::updatePassword,
                    user = user
                )
            }
        }
    }
}

@Composable
private fun EditProfileContent(
    onBackClick: () -> Unit,
    user: UserData,
//    onChangeAvatar: (Bitmap) -> Unit = {},
//    uploadAvatar: (Uri) -> Unit = {},
    updateNickname: (String) -> Unit,
    updatePersonal: (
        firstName: String,
        lastName: String,
        middleName: String
    ) -> Unit,
    updatePassword: (
        login: String,
        password: String,
        confirmPassword: String
    ) -> Unit
) {
    var isCameraOpen by remember { mutableStateOf(false) }
    var nickNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue(user.username ?: "")
        )
    }
    var firstNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue(user.firstname ?: "")
        )
    }
    var lastNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue(user.lastname ?: "")
        )
    }
    var middleNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue(user.middlename ?: "")
        )
    }
    var loginValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue()
        )
    }
    var passwordValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue()
        )
    }
    var confirmPasswordValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue()
        )
    }
    var avatarBitmap: ImageBitmap? by remember { mutableStateOf(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.notificationsBackground,
        topBar = {
            TopPanelBack(
                text = stringResource(R.string.text_edit_profile_title),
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
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.default_padding)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            //Аватар
            AvatarSection(
                onClick = { isCameraOpen = true },
                bitmap = avatarBitmap,
                user = user
            )

            //Ник
            NicknameSection(
                nickNameValue = nickNameValue,
                onValueChange = { nickNameValue = it },
                onButtonClick = { updateNickname(nickNameValue.text) }
            )

            //Личные данные
            FioSection(
                firstNameValue = firstNameValue,
                lastNameValue = lastNameValue,
                middleNameValue = middleNameValue,
                onFirstNameValueChange = { firstNameValue = it },
                onLastNameValueChange = { lastNameValue = it },
                onMiddleNameValueChange = { middleNameValue = it },
                onButtonClick = {
                    updatePersonal(
                        firstNameValue.text,
                        lastNameValue.text,
                        middleNameValue.text
                    )
                }
            )

            //Смена пароля
            PasswordSection(
                loginValue = loginValue,
                passwordValue = passwordValue,
                confirmPasswordValue = confirmPasswordValue,
                onLoginValueChange = { loginValue = it },
                onPasswordValueChange = { passwordValue = it },
                onConfirmPasswordValueChange = { confirmPasswordValue = it },
                onButtonClick = {
                    updatePassword(
                        loginValue.text,
                        passwordValue.text,
                        confirmPasswordValue.text
                    )
                }
            )
        }
    }

    if (isCameraOpen) {
        CropCamera(
            onCropResult = { avatarBitmap = it },
            onDismiss = { isCameraOpen = false }
        )
    }
}

@Composable
private fun AvatarSection(
    onClick: () -> Unit,
    bitmap: ImageBitmap?,
    user: UserData
) {
    // TODO вместо bitmap использовать user.avatarUrl
    Box(
        modifier = Modifier
            .size(dimensionResource(R.dimen.avatar_background_size))
            .clip(CircleShape)
            .clickableRipple { onClick() }
            .background(color = ThemeHeronic.colors.secondary.copy(alpha = .15f))
    ) {
        bitmap?.let {
            Image(
                modifier = Modifier.fillMaxSize(),
                bitmap = it,
                contentDescription = "Cropping image",
                contentScale = ContentScale.Crop
            )
        } ?: run {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .paint(
                            painter = painterResource(R.drawable.ic_photo),
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.tint(ThemeHeronic.colors.secondary)
                        )
                )
                Text(
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.default_padding) / 2),
                    text = stringResource(R.string.text_add_avatar),
                    color = ThemeHeronic.colors.secondary,
                    textAlign = TextAlign.Center,
                    style = ThemeHeronic.typography.caption
                )
            }
        }
    }
}

@Composable
private fun NicknameSection(
    nickNameValue: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    onButtonClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.text_edit_profile_nickname),
            color = ThemeHeronic.colors.onPrimary,
            style = ThemeHeronic.typography.titleMedium
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.primary,
            value = nickNameValue,
            onValueChange = onValueChange,
            placeholder = { Text(text = stringResource(R.string.placeholder_nickname)) },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.primary,
            borderColor = ThemeHeronic.colors.secondary,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.notificationsBackground
        )

        ButtonApp(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.button_save),
            onClick = onButtonClick,
            backgroundColor = ThemeHeronic.colors.secondary
        )
    }
}

@Composable
private fun FioSection(
    firstNameValue: TextFieldValue,
    lastNameValue: TextFieldValue,
    middleNameValue: TextFieldValue,
    onFirstNameValueChange: (TextFieldValue) -> Unit,
    onLastNameValueChange: (TextFieldValue) -> Unit,
    onMiddleNameValueChange: (TextFieldValue) -> Unit,
    onButtonClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.text_edit_profile_personal),
            color = ThemeHeronic.colors.onPrimary,
            style = ThemeHeronic.typography.titleMedium
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.primary,
            value = firstNameValue,
            onValueChange = onFirstNameValueChange,
            placeholder = {
                Text(text = stringResource(R.string.placeholder_first_name))
            },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.primary,
            borderColor = ThemeHeronic.colors.secondary,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.notificationsBackground
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.primary,
            value = lastNameValue,
            onValueChange = onLastNameValueChange,
            placeholder = {
                Text(text = stringResource(R.string.placeholder_last_name))
            },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.primary,
            borderColor = ThemeHeronic.colors.secondary,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.notificationsBackground
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.primary,
            value = middleNameValue,
            onValueChange = onMiddleNameValueChange,
            placeholder = {
                Text(text = stringResource(R.string.placeholder_middle_name))
            },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.primary,
            borderColor = ThemeHeronic.colors.secondary,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.notificationsBackground
        )

        ButtonApp(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.button_save),
            onClick = onButtonClick,
            backgroundColor = ThemeHeronic.colors.secondary
        )
    }
}

@Composable
private fun PasswordSection(
    loginValue: TextFieldValue,
    passwordValue: TextFieldValue,
    confirmPasswordValue: TextFieldValue,
    onLoginValueChange: (TextFieldValue) -> Unit,
    onPasswordValueChange: (TextFieldValue) -> Unit,
    onConfirmPasswordValueChange: (TextFieldValue) -> Unit,
    onButtonClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.text_edit_profile_change),
            color = ThemeHeronic.colors.onPrimary,
            style = ThemeHeronic.typography.titleMedium
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.primary,
            value = loginValue,
            onValueChange = onLoginValueChange,
            placeholder = {
                Text(text = stringResource(R.string.placeholder_login))
            },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.primary,
            borderColor = ThemeHeronic.colors.secondary,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.notificationsBackground
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.primary,
            value = passwordValue,
            onValueChange = onPasswordValueChange,
            placeholder = {
                Text(text = stringResource(R.string.placeholder_password))
            },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.primary,
            borderColor = ThemeHeronic.colors.secondary,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.notificationsBackground
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.primary,
            value = confirmPasswordValue,
            onValueChange = onConfirmPasswordValueChange,
            placeholder = {
                Text(text = stringResource(R.string.placeholder_confirm_password))
            },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.primary,
            borderColor = ThemeHeronic.colors.secondary,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.notificationsBackground
        )

        ButtonApp(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.button_save),
            onClick = onButtonClick,
            backgroundColor = ThemeHeronic.colors.secondary
        )
    }
}