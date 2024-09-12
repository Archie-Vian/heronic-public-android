package ru.axas.heronic.screens.registration

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.DialogGetImageNew
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun InterUserDataScreen(
    nickName: String = "",
    firstName: String = "",
    lastName: String = "",
    middleName: String = "",
    aboutMyself: String = "",
    login: String = "",
    password: String = "",
    confirmPassword: String = "",
    avatar: Any? = "",
    onChangeAvatar: (Bitmap) -> Unit = {},
    uploadAvatar: (Uri) -> Unit = {},
    onClickButton: () -> Unit = {},
    onClickBack: () -> Unit = {},
    onSaveInputs: (
            nickname: String,
            firstName: String,
            lastName: String,
            middleName: String,
            aboutMyself: String,
            login: String,
            password: String,
            confirmPassword: String
            ) -> Unit
){

    var nickNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(nickName)) }
    var firstNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(firstName)) }
    var lastNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(lastName)) }
    var middleNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(middleName)) }
    var aboutMyselfValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(aboutMyself)) }
    var loginValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(login)) }
    var passwordValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(password)) }
    var confirmPasswordValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(confirmPassword)) }

    var alertGetImage by remember { mutableStateOf(false) }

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
                .padding(dimensionResource(R.dimen.default_padding)),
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
                if(avatar == null){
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

        //Ник
        OutlinedTextFieldApp(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            value = nickNameValue,
            onValueChange = {nickNameValue = it},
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
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            value = firstNameValue,
            onValueChange = {firstNameValue = it},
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
            modifier = Modifier
                .padding(vertical = dimensionResource(R.dimen.default_padding) / 2, horizontal = dimensionResource(R.dimen.default_padding)),
            value = lastNameValue,
            onValueChange = {lastNameValue = it},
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
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            value = middleNameValue,
            onValueChange = {middleNameValue = it},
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
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            value = aboutMyselfValue,
            onValueChange = {aboutMyselfValue = it},
            placeholder = {
                Text(text = stringResource(R.string.placeholder_tell_about_yourself))
            },
            minLinesForeHeight = 6,
            noActiveBorderColor = ThemeHeronic.colors.primary,
            borderColor = ThemeHeronic.colors.secondary
        )

        //Логин
        OutlinedTextFieldApp(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            value = loginValue,
            onValueChange = {loginValue = it},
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
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            value = passwordValue,
            onValueChange = {passwordValue = it},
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
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            value = confirmPasswordValue,
            onValueChange = {confirmPasswordValue = it},
            placeholder = {
                Text(text = stringResource(R.string.placeholder_confirm_password))
            },
            minLinesForeHeight = 2,
            noActiveBorderColor = ThemeHeronic.colors.primary,
            borderColor = ThemeHeronic.colors.secondary,
            maxLines = 1
        )

        ButtonApp(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.default_padding)),
            text =  stringResource(R.string.button_code_continue),
            onClick = {
                onSaveInputs(
                    nickNameValue.text,
                    firstNameValue.text,
                    lastNameValue.text,
                    middleNameValue.text,
                    aboutMyselfValue.text,
                    loginValue.text,
                    passwordValue.text,
                    confirmPasswordValue.text,
                )
                onClickButton()
                      },
            backgroundColor = ThemeHeronic.colors.secondary,
            contentColor = ThemeHeronic.colors.primary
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