package ru.axas.heronic.screens.registration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.ui.theme.ThemeHeronic

@Preview(showBackground = true)
@Composable
fun InterUserDataScreen(
    avatar: Any? = "",
    onClickNewAvatar: () -> Unit = {}
){
    val avatarPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(avatar)
            .crossfade(true)
            .build()
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeHeronic.colors.primary),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopPanelBack(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.text_registration_title)
        )

        Text(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.text_user_data_title),
            style = ThemeHeronic.typography.titleMedium
        )

        Box(
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.default_padding))
                .size(dimensionResource(R.dimen.avatar_background_size))
                .background(ThemeHeronic.colors.primary)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .clickableRipple { onClickNewAvatar.invoke() }
                    .background(color = ThemeHeronic.colors.secondary.copy(alpha = .15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .paint(
                            painter = avatarPainter,
                            sizeToIntrinsics = true,
                            alignment = Alignment.Center,
                            contentScale = ContentScale.FillHeight,
                        )
                )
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
                        text = stringResource(R.string.text_add_photo),
                        color = ThemeHeronic.colors.secondary,
                        textAlign = TextAlign.Center,
                        style = ThemeHeronic.typography.caption
                    )
                }

            }
        }



    }

}