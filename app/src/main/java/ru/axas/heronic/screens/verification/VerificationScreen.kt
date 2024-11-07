package ru.axas.heronic.screens.verification

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CropCamera
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.ui.theme.ThemeHeronic

class VerificationScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<VerificationViewModel>(navController, entry)

        VerificationContent(
            onGestureDelete = viewModel::clearGesture,
            changeGesture = viewModel::setGesture,
            uploadGesture = {/*TODO*/ },
            nextWithGesture = {/*TODO*/ },
            newtWithoutGesture = {/*TODO*/ },
            onBackClick = viewModel::goBackStack
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VerificationContent(
    onGestureDelete: () -> Unit = {},
    changeGesture: (Bitmap) -> Unit = {},
    uploadGesture: (Uri) -> Unit = {},
    nextWithGesture: () -> Unit = {},
    newtWithoutGesture: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    var alertGetImage by remember { mutableStateOf(false) }
    var gestureBitmap: ImageBitmap? by remember { mutableStateOf(null) }

    Box {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = dimensionResource(R.dimen.top_panel_height))
                .background(ThemeHeronic.colors.primary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = dimensionResource(R.dimen.default_padding),
                        horizontal = dimensionResource(R.dimen.default_padding) * 2
                    )
            ) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.default_padding)),
                    text = R.string.verification_screen_lets_intro.asString(),
                    style = ThemeHeronic.typography.titleMedium,
                    textAlign = TextAlign.Center
                )

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.default_padding)),
                    text = R.string.verification_screen_take_selfie.asString(),
                    style = ThemeHeronic.typography.titleSmall2,
                    textAlign = TextAlign.Center
                )

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding))
                        .padding(bottom = dimensionResource(R.dimen.default_padding)),
                    text = R.string.verification_screen_gesture_info.asString(),
                    style = ThemeHeronic.typography.titleSmall2,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                if (gestureBitmap != null) {
                    Box(
                        modifier = Modifier
                            .height(dimensionResource(R.dimen.gesture_photo_height))
                            .fillMaxWidth()
                            .clip(ThemeHeronic.shape.smallAll)
                            .border(
                                width = dimensionResource(R.dimen.line_height),
                                color = ThemeHeronic.colors.secondary,
                                shape = ThemeHeronic.shape.smallAll
                            )
                    ) {
                        gestureBitmap?.let {
                            Image(
                                modifier = Modifier.fillMaxSize(),
                                bitmap = it,
                                contentDescription = "Cropping image",
                                contentScale = ContentScale.Crop
                            )
                        }
                        Icon(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(dimensionResource(R.dimen.default_padding) / 2)
                                .clickable {
                                    onGestureDelete()
                                    gestureBitmap = null
                                },
                            painter = painterResource(R.drawable.ic_cross),
                            tint = ThemeHeronic.colors.onPrimaryVariant,
                            contentDescription = "remove gesture photo"
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = ThemeHeronic.colors.notificationsBackground,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clip(RoundedCornerShape(8.dp))
                            .clickableRipple { alertGetImage = true }
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_image),
                            contentDescription = "add photo",
                            tint = ThemeHeronic.colors.secondary
                        )

                        Text(
                            modifier = Modifier.padding(top = dimensionResource(R.dimen.default_padding) / 2),
                            text = R.string.verification_screen_add_photo.asString(),
                            style = ThemeHeronic.typography.button,
                            color = ThemeHeronic.colors.secondary
                        )
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                ButtonApp(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                    text = R.string.verification_screen_verify_later.asString(),
                    onClick = newtWithoutGesture,
                    backgroundColor = ThemeHeronic.colors.primary,
                    contentColor = ThemeHeronic.colors.secondary
                )

                ButtonApp(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.default_padding)),
                    text = R.string.verification_screen_verify_next.asString(),
                    onClick = nextWithGesture,
                    enabled = gestureBitmap != null,
                    backgroundDisableColor = ThemeHeronic.colors.secondaryVariant,
                    contentDisableColor = ThemeHeronic.colors.primary,
                    backgroundColor = ThemeHeronic.colors.secondary,
                    contentColor = ThemeHeronic.colors.primary
                )
            }
        }

        TopPanelBack(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.default_padding)),
            text = R.string.verification_screen_title.asString(),
            onBackClick = onBackClick
        )
    }

    if (alertGetImage) {
        CropCamera(
            onCropBitmap = { gestureBitmap = it },
            onCropFilePath = { /*TODO*/ },
            onDismiss = { alertGetImage = false }
        )
    }
}