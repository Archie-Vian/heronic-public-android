package ru.axas.heronic.screens.edit_profile_screen

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
import ru.axas.heronic.models.api.User
import ru.axas.heronic.models.api.UserRenomme
import ru.axas.heronic.models.local.tempUser
import ru.axas.heronic.screens.profile_screen.ProfileScreen
import ru.axas.heronic.ui.theme.ThemeHeronic


class EditProfileScreen(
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
        val model = hiltViewModelApp<EditProfileViewModel>(navController, entry )
        val user by model.user.collectAsState()

        LaunchedEffect(key1 = user) {
            model.getUser()
        }

        if (user != null){
            EditProfileContent(
                onClickBack = model::goBackStack,
                saveNickname = model::newNickname,
                savePersonal = model::newPersonal,
                savePassword = model::newPassword,
                user = user!!
            )
        }
    }
}



@Composable
private fun EditProfileContent(
    onClickBack: () -> Unit = {},
    user: UserRenomme,
    onChangeAvatar: (Bitmap) -> Unit = {},
    uploadAvatar: (Uri) -> Unit = {},
    saveNickname: (String) -> Unit = {},
    savePersonal: (
            firstName: String,
            lastName: String,
            middleName: String
            ) -> Unit,
    savePassword: (
        login: String,
        password: String,
        confirmPassword: String
            ) -> Unit
){

    var alertGetImage by remember { mutableStateOf(false) }
    var nickNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(user.username ?: "")) }
    var firstNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(user.firstname ?: "")) }
    var lastNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(user.lastname ?: "")) }
    var middleNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(user.middlename ?: "")) }
    var loginValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    var passwordValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    var confirmPasswordValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }

    val avatarPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(user.avatarImageId)
            .crossfade(true)
            .build()
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ThemeHeronic.colors.primary)
    ){

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            //Аватар
            Box(
                modifier = Modifier
                    .padding(
                        top = dimensionResource(R.dimen.top_panel_height),
                        bottom = dimensionResource(R.dimen.default_padding)
                    )
                    .size(dimensionResource(R.dimen.avatar_background_size))
                    .background(ThemeHeronic.colors.primary)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .clickableRipple { alertGetImage = true }
                        .background(color = ThemeHeronic.colors.secondary.copy(alpha = .15f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .align(Alignment.Center)
                            .paint(
                                painter = avatarPainter,
                                sizeToIntrinsics = true,
                                alignment = Alignment.Center,
                                contentScale = ContentScale.Crop,
                            )
                    )
                    if(user.avatarImageId == null){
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
            Text(
                modifier = Modifier
                    .padding(top = dimensionResource(R.dimen.default_padding))
                    .fillMaxWidth(),
                text = stringResource(R.string.text_edit_profile_nickname),
                color = ThemeHeronic.colors.onPrimary,
                style = ThemeHeronic.typography.titleMedium
            )

            OutlinedTextFieldApp(
                modifier = Modifier
                    .padding(bottom = dimensionResource(R.dimen.default_padding), top = dimensionResource(R.dimen.small_def_padding)),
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

            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_save),
                onClick = {saveNickname(nickNameValue.text)},
                backgroundColor = ThemeHeronic.colors.secondary
            )

            //Личные данные
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = dimensionResource(R.dimen.default_padding),
                        bottom = dimensionResource(R.dimen.small_def_padding)
                    ),
                text = stringResource(R.string.text_edit_profile_personal),
                color = ThemeHeronic.colors.onPrimary,
                style = ThemeHeronic.typography.titleMedium
            )

            OutlinedTextFieldApp(
                modifier = Modifier
                    .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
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

            OutlinedTextFieldApp(
                modifier = Modifier
                    .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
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

            OutlinedTextFieldApp(
                modifier = Modifier
                    .padding(bottom = dimensionResource(R.dimen.default_padding), top = dimensionResource(R.dimen.small_def_padding)),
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

            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_save),
                onClick = { savePersonal(firstNameValue.text, lastNameValue.text, middleNameValue.text) },
                backgroundColor = ThemeHeronic.colors.secondary
            )

            //Смена пароля
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = dimensionResource(R.dimen.default_padding),
                        bottom = dimensionResource(R.dimen.small_def_padding)
                    ),
                text = stringResource(R.string.text_edit_profile_change),
                color = ThemeHeronic.colors.onPrimary,
                style = ThemeHeronic.typography.titleMedium
            )

            OutlinedTextFieldApp(
                modifier = Modifier
                    .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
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

            OutlinedTextFieldApp(
                modifier = Modifier
                    .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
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

            OutlinedTextFieldApp(
                modifier = Modifier
                    .padding(bottom = dimensionResource(R.dimen.default_padding), top = dimensionResource(R.dimen.small_def_padding)),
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
                    .padding(bottom = dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_save),
                onClick = { savePassword(loginValue.text, passwordValue.text, confirmPasswordValue.text) },
                backgroundColor = ThemeHeronic.colors.secondary
            )
        }

        TopPanelBack(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.text_edit_profile_title),
            onClick = onClickBack
        )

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
}