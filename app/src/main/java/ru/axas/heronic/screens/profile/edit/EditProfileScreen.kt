package ru.axas.heronic.screens.profile.edit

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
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
import ru.axas.heronic.base.extensions.asString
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
                EditProfileContent(
                    viewModel = viewModel,
                    onBackClick = viewModel::goBackStack,
                    updateNickname = viewModel::updateNickname,
                    updatePersonal = viewModel::updatePersonal,
                    updatePassword = viewModel::updatePassword,
                    user = state.userData,
                    bitmap = state.bitmap
                )
            }
        }
    }
}

@Composable
private fun EditProfileContent(
    viewModel: EditProfileViewModel,
    onBackClick: () -> Unit,
    user: UserData,
    bitmap: ImageBitmap?,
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
    val context = LocalContext.current

    var isCameraOpen by remember { mutableStateOf(false) }
    var nickNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(user.username))
    }
    var firstNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(user.firstname))
    }
    var lastNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(user.lastname))
    }
    var middleNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(user.middlename ?: ""))
    }
    var loginValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    var passwordValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    var confirmPasswordValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.backgroundPrimary,
        topBar = {
            TopPanelBack(
                text = R.string.edit_profile_screen_title.asString(),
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
                bitmap = bitmap,
            )

            //Ник
            NicknameSection(
                nickname = nickNameValue,
                onNicknameChange = { nickNameValue = it },
                onSaveClick = { updateNickname(nickNameValue.text) }
            )

            //Личные данные
            FioSection(
                firstName = firstNameValue,
                lastName = lastNameValue,
                middleName = middleNameValue,
                onFirstNameChange = { firstNameValue = it },
                onLastNameChange = { lastNameValue = it },
                onMiddleNameChange = { middleNameValue = it },
                onSaveClick = {
                    updatePersonal(
                        firstNameValue.text,
                        lastNameValue.text,
                        middleNameValue.text
                    )
                }
            )

            //Смена пароля
            PasswordSection(
                login = loginValue,
                password = passwordValue,
                confirmPassword = confirmPasswordValue,
                onLoginChange = { loginValue = it },
                onPasswordChange = { passwordValue = it },
                onConfirmPasswordChange = { confirmPasswordValue = it },
                onSaveClick = {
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
            onCropBitmap = {
//                avatarBitmap = it
            },
            onCropFilePath = { path ->
                viewModel.updateAvatar(
                    imagePath = path,
                    context = context,
                )
            },
            onDismiss = { isCameraOpen = false }
        )
    }
}

@Composable
private fun AvatarSection(
    onClick: () -> Unit,
    bitmap: ImageBitmap?
) {
    Box(
        modifier = Modifier
            .size(dimensionResource(R.dimen.avatar_background_size))
            .clip(CircleShape)
            .clickableRipple { onClick() }
            .background(color = ThemeHeronic.colors.pink100.copy(alpha = .15f))
    ) {
        if (bitmap != null) {
            Image(
                modifier = Modifier.fillMaxSize(),
                bitmap = bitmap,
                contentDescription = "Cropping image",
                contentScale = ContentScale.Crop
            )
        } else {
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
                            colorFilter = ColorFilter.tint(ThemeHeronic.colors.pink100)
                        )
                )
                Text(
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.default_padding) / 2),
                    text = R.string.edit_profile_screen_add_photo.asString(),
                    color = ThemeHeronic.colors.pink100,
                    textAlign = TextAlign.Center,
                    style = ThemeHeronic.typography.caption
                )
            }
        }
    }
}

@Composable
private fun NicknameSection(
    nickname: TextFieldValue,
    onNicknameChange: (TextFieldValue) -> Unit,
    onSaveClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = R.string.edit_profile_screen_nickname_long.asString(),
            color = ThemeHeronic.colors.textPrimary,
            style = ThemeHeronic.typography.titleMedium
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.backgroundSecondary,
            value = nickname,
            onValueChange = onNicknameChange,
            placeholder = { Text(text = R.string.edit_profile_screen_nickname_short.asString()) },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
            borderColor = ThemeHeronic.colors.pink100,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary
        )

        ButtonApp(
            modifier = Modifier.fillMaxWidth(),
            text = R.string.edit_profile_screen_save.asString(),
            onClick = onSaveClick,
            backgroundColor = ThemeHeronic.colors.pink100,
            contentColor = ThemeHeronic.colors.onPink100
        )
    }
}

@Composable
private fun FioSection(
    firstName: TextFieldValue,
    lastName: TextFieldValue,
    middleName: TextFieldValue,
    onFirstNameChange: (TextFieldValue) -> Unit,
    onLastNameChange: (TextFieldValue) -> Unit,
    onMiddleNameChange: (TextFieldValue) -> Unit,
    onSaveClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = R.string.edit_profile_screen_personal_data.asString(),
            color = ThemeHeronic.colors.textPrimary,
            style = ThemeHeronic.typography.titleMedium
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.backgroundSecondary,
            value = firstName,
            onValueChange = onFirstNameChange,
            placeholder = { Text(text = R.string.edit_profile_screen_first_name.asString()) },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
            borderColor = ThemeHeronic.colors.pink100,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.backgroundSecondary,
            value = lastName,
            onValueChange = onLastNameChange,
            placeholder = { Text(text = R.string.edit_profile_screen_last_name.asString()) },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
            borderColor = ThemeHeronic.colors.pink100,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.backgroundSecondary,
            value = middleName,
            onValueChange = onMiddleNameChange,
            placeholder = { Text(text = R.string.edit_profile_screen_middle_name.asString()) },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
            borderColor = ThemeHeronic.colors.pink100,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary
        )

        ButtonApp(
            modifier = Modifier.fillMaxWidth(),
            text = R.string.edit_profile_screen_save.asString(),
            onClick = onSaveClick,
            backgroundColor = ThemeHeronic.colors.pink100,
            contentColor = ThemeHeronic.colors.onPink100
        )
    }
}

@Composable
private fun PasswordSection(
    login: TextFieldValue,
    password: TextFieldValue,
    confirmPassword: TextFieldValue,
    onLoginChange: (TextFieldValue) -> Unit,
    onPasswordChange: (TextFieldValue) -> Unit,
    onConfirmPasswordChange: (TextFieldValue) -> Unit,
    onSaveClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = R.string.edit_profile_screen_change_password.asString(),
            color = ThemeHeronic.colors.textPrimary,
            style = ThemeHeronic.typography.titleMedium
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.backgroundSecondary,
            value = login,
            onValueChange = onLoginChange,
            placeholder = { Text(text = R.string.edit_profile_screen_login.asString()) },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
            borderColor = ThemeHeronic.colors.pink100,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.backgroundSecondary,
            value = password,
            onValueChange = onPasswordChange,
            placeholder = { Text(text = R.string.edit_profile_screen_password.asString()) },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
            borderColor = ThemeHeronic.colors.pink100,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary
        )

        OutlinedTextFieldApp(
            containerColor = ThemeHeronic.colors.backgroundSecondary,
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = { Text(text = R.string.edit_profile_screen_confirm_password.asString()) },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
            borderColor = ThemeHeronic.colors.pink100,
            maxLines = 1,
            placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary
        )

        ButtonApp(
            modifier = Modifier.fillMaxWidth(),
            text = R.string.edit_profile_screen_change.asString(),
            onClick = onSaveClick,
            backgroundColor = ThemeHeronic.colors.pink100,
            contentColor = ThemeHeronic.colors.onPink100
        )
    }
}