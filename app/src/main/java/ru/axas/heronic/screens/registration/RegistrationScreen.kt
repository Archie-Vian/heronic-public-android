package ru.axas.heronic.screens.registration

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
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
import ru.axas.heronic.ui.theme.ThemeHeronic

class RegistrationScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()

        fun route(host: NavHostController?) = host?.navigate(route) {
            popUpTo(host.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        } ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<RegistrationViewModel>(navController, entry)

//        val avatar by model.avatar.collectAsState()

        RegistrationContent(
//            avatar = avatar,
//            onChangeAvatar = model::setAvatar,
//            uploadAvatar = { /*Сделать когда будет понятно откуда брать ссылку*/ },
//            gesturePhoto = gesturePhoto,
//            changeGesture = model::setGesture,
//            uploadGesture = {/*Сделать когда будет понятно откуда брать ссылку*/},
//            deleteGesture = model::clearGesture,
//            goToVerification = model::goToVerification,
            onBackClick = viewModel::goBackStack,
//            goToPrev = model::goBackPrev,
            onSendData = viewModel::finishRegistration
        )
    }
}

@Preview
@Composable
private fun RegistrationContent(
//    avatar: Any? = "",
//    onChangeAvatar: (Bitmap) -> Unit = {},
//    uploadAvatar: (Uri) -> Unit = {},
    onClickButton: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onSendData: (
        avatarUrl: String,
        nickname: String,
        firstName: String,
        lastName: String,
        middleName: String,
        aboutMyself: String,
        login: String,
        password: String,
        confirmPassword: String,
        context: Context
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> }
) {
    var nickNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    var firstNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    var lastNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    var middleNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    var aboutMyselfValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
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
    var alertGetImage by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var avatarBitmap: ImageBitmap? by remember { mutableStateOf(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.backgroundPrimary,
        topBar = {
            TopPanelBack(
                text = R.string.registration_screen_title.asString(),
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
                .padding(top = innerPadding.calculateTopPadding(), bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.padding(vertical = dimensionResource(R.dimen.default_padding)),
                text = R.string.registration_screen_provide_your_data.asString(),
                style = ThemeHeronic.typography.titleMedium,
                color = ThemeHeronic.colors.textPrimary
            )

            Box(
                modifier = Modifier
                    .padding(vertical = dimensionResource(R.dimen.default_padding))
                    .size(dimensionResource(R.dimen.avatar_background_size))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .clickableRipple { alertGetImage = true }
                        .background(color = ThemeHeronic.colors.pink100.copy(alpha = .15f))
                ) {
                    avatarBitmap?.let {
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
                                        colorFilter = ColorFilter.tint(ThemeHeronic.colors.pink100)
                                    )
                            )
                            Text(
                                modifier = Modifier.padding(top = dimensionResource(R.dimen.default_padding) / 2),
                                text = R.string.registration_screen_add_photo.asString(),
                                color = ThemeHeronic.colors.pink100,
                                textAlign = TextAlign.Center,
                                style = ThemeHeronic.typography.caption
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Ник
                OutlinedTextFieldApp(
                    value = nickNameValue,
                    onValueChange = { nickNameValue = it },
                    placeholder = {
                        Text(text = R.string.registration_screen_nickname.asString())
                    },
                    minLinesForeHeight = 2,
                    noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
                    placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary,
                    containerColor = ThemeHeronic.colors.backgroundSecondary,
                    borderColor = ThemeHeronic.colors.pink100,
                    maxLines = 1
                )

                // Имя
                OutlinedTextFieldApp(
                    value = firstNameValue,
                    onValueChange = { firstNameValue = it },
                    placeholder = {
                        Text(text = R.string.registration_screen_first_name.asString())
                    },
                    minLinesForeHeight = 2,
                    noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
                    placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary,
                    containerColor = ThemeHeronic.colors.backgroundSecondary,
                    borderColor = ThemeHeronic.colors.pink100,
                    maxLines = 1
                )

                // Фамилия
                OutlinedTextFieldApp(
                    value = lastNameValue,
                    onValueChange = { lastNameValue = it },
                    placeholder = {
                        Text(text = R.string.registration_screen_last_name.asString())
                    },
                    minLinesForeHeight = 2,
                    noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
                    placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary,
                    containerColor = ThemeHeronic.colors.backgroundSecondary,
                    borderColor = ThemeHeronic.colors.pink100,
                    maxLines = 1
                )

                // Отчество
                OutlinedTextFieldApp(
                    value = middleNameValue,
                    onValueChange = { middleNameValue = it },
                    placeholder = {
                        Text(text = R.string.registration_screen_middle_name.asString())
                    },
                    minLinesForeHeight = 2,
                    noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
                    placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary,
                    containerColor = ThemeHeronic.colors.backgroundSecondary,
                    borderColor = ThemeHeronic.colors.pink100,
                    maxLines = 1
                )

                // Расскажите о себе
                OutlinedTextFieldApp(
                    value = aboutMyselfValue,
                    onValueChange = { aboutMyselfValue = it },
                    placeholder = {
                        Text(text = R.string.registration_screen_tell_about_yourself.asString())
                    },
                    minLinesForeHeight = 6,
                    noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
                    placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary,
                    containerColor = ThemeHeronic.colors.backgroundSecondary,
                    borderColor = ThemeHeronic.colors.pink100
                )

                // Логин
                OutlinedTextFieldApp(
                    value = loginValue,
                    onValueChange = { loginValue = it },
                    placeholder = {
                        Text(text = R.string.registration_screen_login.asString())
                    },
                    minLinesForeHeight = 2,
                    noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
                    placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary,
                    containerColor = ThemeHeronic.colors.backgroundSecondary,
                    borderColor = ThemeHeronic.colors.pink100,
                    maxLines = 1
                )

                // Пароль
                OutlinedTextFieldApp(
                    value = passwordValue,
                    onValueChange = { passwordValue = it },
                    placeholder = {
                        Text(text = R.string.registration_screen_password.asString())
                    },
                    minLinesForeHeight = 2,
                    noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
                    placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary,
                    containerColor = ThemeHeronic.colors.backgroundSecondary,
                    borderColor = ThemeHeronic.colors.pink100,
                    maxLines = 1
                )

                // Подтвердить пароль
                OutlinedTextFieldApp(
                    value = confirmPasswordValue,
                    onValueChange = { confirmPasswordValue = it },
                    placeholder = {
                        Text(text = R.string.registration_screen_confirm_password.asString())
                    },
                    minLinesForeHeight = 2,
                    noActiveBorderColor = ThemeHeronic.colors.backgroundPrimary,
                    placeholderContainerColor = ThemeHeronic.colors.backgroundSecondary,
                    containerColor = ThemeHeronic.colors.backgroundSecondary,
                    borderColor = ThemeHeronic.colors.pink100,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(16.dp))

            // Замокал строку из постмэна
            ButtonApp(
                modifier = Modifier.fillMaxWidth(),
                text = R.string.registration_screen_continue.asString(),
                onClick = {
                    onSendData(
                        "f5122fd4-274b-42c7-8708-02415bdceaa2",
                        nickNameValue.text,
                        firstNameValue.text,
                        lastNameValue.text,
                        middleNameValue.text,
                        aboutMyselfValue.text,
                        loginValue.text,
                        passwordValue.text,
                        confirmPasswordValue.text,
                        context
                    )
                },
                backgroundColor = ThemeHeronic.colors.pink100,
                contentColor = ThemeHeronic.colors.onPink100,
            )
        }
    }

    if (alertGetImage) {
        CropCamera(
            onCropBitmap = { avatarBitmap = it },
            onCropFilePath = { /*TODO*/ },
            onDismiss = { alertGetImage = false }
        )
    }
}