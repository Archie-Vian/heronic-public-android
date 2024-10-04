package ru.axas.heronic.screens.registration

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.DialogGetImageNew
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.TopPanelBack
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
        val rote = keyName.setNameNavArguments()

        fun rote(host: NavHostController?) {
            host ?: return
            host.navigate(rote) {
                popUpTo(host.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun addRoute() = navBuilder.composable(route = rote) { entry ->
        val model = hiltViewModelApp<RegistrationViewModel>(navController, entry)

        val avatar by model.avatar.collectAsState()

        RegistrationContent(
            avatar = avatar,
            onChangeAvatar = model::setAvatar,
            uploadAvatar = { /*Сделать когда будет понятно откуда брать ссылку*/ },
//            gesturePhoto = gesturePhoto,
//            changeGesture = model::setGesture,
//            uploadGesture = {/*Сделать когда будет понятно откуда брать ссылку*/},
//            deleteGesture = model::clearGesture,
//            goToVerification = model::goToVerification,
            onClickBack = model::goBackStack,
//            goToPrev = model::goBackPrev,
            onSendData = model::finishRegistration
        )

    }
}

@Composable
private fun RegistrationContent(
    avatar: Any? = "",
    onChangeAvatar: (Bitmap) -> Unit = {},
    uploadAvatar: (Uri) -> Unit = {},
    onClickButton: () -> Unit = {},
    onClickBack: () -> Unit = {},
    onSendData: (
        avatarImageId: String,
        nickname: String,
        firstName: String,
        lastName: String,
        middleName: String,
        aboutMyself: String,
        login: String,
        password: String,
        confirmPassword: String,
        context: Context
    ) -> Unit
) {

    var nickNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue()
        )
    }

    var firstNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue()
        )
    }

    var lastNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue()
        )
    }

    var middleNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue()
        )
    }

    var aboutMyselfValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue()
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

    var alertGetImage by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val avatarPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(avatar)
            .crossfade(true)
            .build()
    )
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ThemeHeronic.colors.primary)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopPanelBack(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.text_registration_title),
            onClick = onClickBack
        )

        Text(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.text_user_data_title),
            style = ThemeHeronic.typography.titleMedium
        )

        Box(
            modifier = Modifier
                .padding(vertical = dimensionResource(R.dimen.default_padding))
                .size(dimensionResource(R.dimen.avatar_background_size))
                .background(ThemeHeronic.colors.primary)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .clickableRipple { alertGetImage = true }
                    .background(color = ThemeHeronic.colors.secondary.copy(alpha = .15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .paint(
                            painter = avatarPainter,
                            sizeToIntrinsics = true,
                            alignment = Alignment.Center,
                            contentScale = ContentScale.Crop,
                        )
                )
                if (avatar == null) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center),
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
                            modifier = Modifier
                                .padding(top = dimensionResource(R.dimen.default_padding) / 2),
                            text = stringResource(R.string.text_add_avatar),
                            color = ThemeHeronic.colors.secondary,
                            textAlign = TextAlign.Center,
                            style = ThemeHeronic.typography.caption
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.default_padding)),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            //Ник
            OutlinedTextFieldApp(
                value = nickNameValue,
                onValueChange = { nickNameValue = it },
                placeholder = {
                    Text(text = stringResource(R.string.placeholder_nickname))
                },
                minLinesForeHeight = 2,
                noActiveBorderColor = ThemeHeronic.colors.primary,
                borderColor = ThemeHeronic.colors.secondary,
                maxLines = 1
            )

            //Имя
            OutlinedTextFieldApp(
                value = firstNameValue,
                onValueChange = { firstNameValue = it },
                placeholder = {
                    Text(text = stringResource(R.string.placeholder_first_name))
                },
                minLinesForeHeight = 2,
                noActiveBorderColor = ThemeHeronic.colors.primary,
                borderColor = ThemeHeronic.colors.secondary,
                maxLines = 1
            )

            //Фамилия
            OutlinedTextFieldApp(
                value = lastNameValue,
                onValueChange = { lastNameValue = it },
                placeholder = {
                    Text(text = stringResource(R.string.placeholder_last_name))
                },
                minLinesForeHeight = 2,
                noActiveBorderColor = ThemeHeronic.colors.primary,
                borderColor = ThemeHeronic.colors.secondary,
                maxLines = 1
            )

            //Отчество
            OutlinedTextFieldApp(
                value = middleNameValue,
                onValueChange = { middleNameValue = it },
                placeholder = {
                    Text(text = stringResource(R.string.placeholder_middle_name))
                },
                minLinesForeHeight = 2,
                noActiveBorderColor = ThemeHeronic.colors.primary,
                borderColor = ThemeHeronic.colors.secondary,
                maxLines = 1
            )

            //Расскажите о себе
            OutlinedTextFieldApp(
                value = aboutMyselfValue,
                onValueChange = { aboutMyselfValue = it },
                placeholder = {
                    Text(text = stringResource(R.string.placeholder_tell_about_yourself))
                },
                minLinesForeHeight = 6,
                noActiveBorderColor = ThemeHeronic.colors.primary,
                borderColor = ThemeHeronic.colors.secondary
            )

            //Логин
            OutlinedTextFieldApp(
                value = loginValue,
                onValueChange = { loginValue = it },
                placeholder = {
                    Text(text = stringResource(R.string.placeholder_login))
                },
                minLinesForeHeight = 2,
                noActiveBorderColor = ThemeHeronic.colors.primary,
                borderColor = ThemeHeronic.colors.secondary,
                maxLines = 1
            )

            //Пароль
            OutlinedTextFieldApp(
                value = passwordValue,
                onValueChange = { passwordValue = it },
                placeholder = {
                    Text(text = stringResource(R.string.placeholder_password))
                },
                minLinesForeHeight = 2,
                noActiveBorderColor = ThemeHeronic.colors.primary,
                borderColor = ThemeHeronic.colors.secondary,
                maxLines = 1
            )

            //Подтвердить пароль
            OutlinedTextFieldApp(
                value = confirmPasswordValue,
                onValueChange = { confirmPasswordValue = it },
                placeholder = {
                    Text(text = stringResource(R.string.placeholder_confirm_password))
                },
                minLinesForeHeight = 2,
                noActiveBorderColor = ThemeHeronic.colors.primary,
                borderColor = ThemeHeronic.colors.secondary,
                maxLines = 1
            )
        }

        Spacer(Modifier.height(16.dp))

        //замокал строку из постмэна
        ButtonApp(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.button_code_continue),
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
            backgroundColor = ThemeHeronic.colors.secondary,
            contentColor = ThemeHeronic.colors.primary,
        )
    }

    if (alertGetImage) {
        DialogGetImageNew(
            onDismiss = { alertGetImage = false },
            uploadPhoto = { bitmap, uri ->
                onChangeAvatar(bitmap)
                uploadAvatar(uri)
            }
        )
    }
}