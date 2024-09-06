package ru.axas.heronic.screens.verification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.ui.theme.ThemeHeronic

@Preview(showBackground = true)
@Composable
fun VerificationScreen(
    gesturePhoto: Any? = ""
){

    val avatarPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(gesturePhoto)
            .crossfade(true)
            .build()
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeHeronic.colors.primary)
    ) {
        TopPanelBack(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.text_verification_title)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(
                    vertical = dimensionResource(R.dimen.default_padding),
                    horizontal = dimensionResource(R.dimen.default_padding) * 2
                )
        ) {
            
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.text_lets_intro),
                style = ThemeHeronic.typography.titleMedium,
                textAlign = TextAlign.Center
            )

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.text_take_selfie),
                style = ThemeHeronic.typography.titleSmall2,
                textAlign = TextAlign.Center
            )

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.default_padding))
                    .padding(bottom = dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.text_gesture_info),
                style = ThemeHeronic.typography.titleSmall2,
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.default_padding))
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Icon(
                    painter = painterResource(R.drawable.ic_image),
                    contentDescription = "add photo",
                    tint = ThemeHeronic.colors.secondary
                )

                Text(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.default_padding) / 2),
                    text = stringResource(R.string.text_add_photo),
                    style = ThemeHeronic.typography.button,
                    color = ThemeHeronic.colors.secondary
                )
            }
        }



        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_verify_later),
                onClick = { /*TODO*/ },
                backgroundColor = ThemeHeronic.colors.primary,
                contentColor = ThemeHeronic.colors.secondary
            )

            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_verify_next),
                onClick = { /*TODO*/ },
                backgroundDisableColor = ThemeHeronic.colors.secondaryVariant,
                contentDisableColor = ThemeHeronic.colors.primary,
                backgroundColor = ThemeHeronic.colors.secondary,
                contentColor = ThemeHeronic.colors.primary
            )
            
        }

    }
}