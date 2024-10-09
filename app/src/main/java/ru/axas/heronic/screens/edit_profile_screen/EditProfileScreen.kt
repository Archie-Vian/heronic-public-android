package ru.axas.heronic.screens.edit_profile_screen

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.Painter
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
import com.canhub.cropper.CropImage.CancelledResult.bitmap
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.api.TagUserRenomme
import ru.axas.heronic.models.api.UserRenomme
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
        val model = hiltViewModelApp<EditProfileViewModel>(navController, entry)
        val user by model.user.collectAsState()

        LaunchedEffect(key1 = user) {
            model.getUser()
        }

        user?.let {
            EditProfileContent(
                onClickBack = model::goBackStack,
                saveNickname = model::newNickname,
                savePersonal = model::newPersonal,
                savePassword = model::newPassword,
                user = it
            )
        }
    }
}

@Preview
@Composable
private fun EditProfileContent(
    onClickBack: () -> Unit = {},
    user: UserRenomme = UserRenomme(
        username = "TestUsername",
        firstname = "TestFirstname",
        lastname = "TestLastname",
        senseTags = List(10) {
            TagUserRenomme(name = "tag $it")
        }
    ),
//    onChangeAvatar: (Bitmap) -> Unit = {},
//    uploadAvatar: (Uri) -> Unit = {},
    saveNickname: (String) -> Unit = {},
    savePersonal: (
        firstName: String,
        lastName: String,
        middleName: String
    ) -> Unit = { _, _, _ -> },
    savePassword: (
        login: String,
        password: String,
        confirmPassword: String
    ) -> Unit = { _, _, _ -> }
) {
    var alertGetImage by remember { mutableStateOf(false) }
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
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.default_padding)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            //Аватар
            AvatarSection(
                onClick = { alertGetImage = true },
                bitmap = avatarBitmap,
                user = user
            )

            //Ник
            NicknameSection(
                nickNameValue = nickNameValue,
                onValueChange = { nickNameValue = it },
                onButtonClick = { saveNickname(nickNameValue.text) }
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
                    savePersonal(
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
                    savePassword(
                        loginValue.text,
                        passwordValue.text,
                        confirmPasswordValue.text
                    )
                }
            )
        }
    }

    if (alertGetImage) {
        CropCamera(
            onCropResult = { avatarBitmap = it },
            onDismiss = { alertGetImage = false }
        )
    }
}

@Composable
fun CropCamera(
    onCropResult: (ImageBitmap?) -> Unit,
    onDismiss: () -> Unit
) {
    var bitmap: Bitmap? by remember { mutableStateOf(null) }
    val context = LocalContext.current

    val imageCropLauncher =
        rememberLauncherForActivityResult(contract = CropImageContract()) { result ->
            if (result.isSuccessful) {
                result.uriContent?.let { uri ->
                    //getBitmap method is deprecated in Android SDK 29 or above so we need to do this check here
                    bitmap = if (Build.VERSION.SDK_INT < 28) {
                        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                    } else {
                        val source = ImageDecoder.createSource(context.contentResolver, uri)
                        ImageDecoder.decodeBitmap(source)
                    }
                    onCropResult(bitmap?.asImageBitmap())
                    onDismiss()
                }
            } else {
                //If something went wrong you can handle the error here
                logE("EditProfileScreen", "${result.error}")
                onDismiss()
            }
        }

    SideEffect {
        val cropOptions = CropImageContractOptions(
            null,
            CropImageOptions(imageSourceIncludeGallery = false)
        )
        imageCropLauncher.launch(cropOptions)
    }
}

@Composable
private fun AvatarSection(
    onClick: () -> Unit,
    bitmap: ImageBitmap?,
    user: UserRenomme
) {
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
        }
        if (user.avatarImageId == null) {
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