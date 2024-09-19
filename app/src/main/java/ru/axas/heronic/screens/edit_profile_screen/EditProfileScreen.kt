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
import ru.axas.heronic.base.compose_items.DialogGetImageNew
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.models.api.User
import ru.axas.heronic.models.local.tempUser
import ru.axas.heronic.ui.theme.ThemeHeronic


@Preview(showBackground = true)
@Composable
private fun EditProfileContent(
    onClickBack: () -> Unit = {},
    user: User = tempUser,
    onChangeAvatar: (Bitmap) -> Unit = {},
    uploadAvatar: (Uri) -> Unit = {},
){

    var alertGetImage by remember { mutableStateOf(false) }
    var nickNameValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(
        TextFieldValue(user.nickname ?: "")
    ) }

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
                    .padding(vertical = dimensionResource(R.dimen.top_panel_height))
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