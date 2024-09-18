package ru.axas.heronic.screens.profile_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import ru.axas.heronic.base.compose_items.TopPanelWithButton
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.ui.theme.ThemeHeronic
import kotlin.random.Random


@OptIn(ExperimentalLayoutApi::class)
@Preview(showBackground = true)
@Composable
private fun ProfileContent(
    isMy: Boolean = false,
    onClickBack: () -> Unit = {},
    avatar: Any? = null,
    nickname: String = "БлаБлаБЛА",
    profileFullName: String = "Туз Бубновый Шестёрович",
    status: String = "Владимирский централ, ветер северный!",
    valueList: List<String> = listOf("Музыка", "Дети", "Спорт","Танцы","Литература","Пушкин","Пиво","Синхрофазатрон",)
){

    val avatarPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(avatar ?: R.drawable.ic_avatar)
            .crossfade(true)
            .build()
    )

    var valueListLimit = 7

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeHeronic.colors.primary)
    ){
        TopPanelWithButton(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.default_padding)),
            onClickBack = onClickBack,
            icon = if (isMy) painterResource(R.drawable.ic_horiz) else painterResource(R.drawable.ic_plus),
            onClickButton = {/*TODO*/}
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.profile_top_panel_button_size))
                .padding(dimensionResource(R.dimen.default_padding)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            //Аватар
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.profile_avatar_size))
                    .clip(CircleShape)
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
            }

            //Ник, полное имя и статус
            Column(
                modifier = Modifier
                    .padding(vertical = dimensionResource(R.dimen.default_padding))
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    modifier = Modifier
                        .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                    text = "@$nickname",
                    color = ThemeHeronic.colors.secondary,
                    style = ThemeHeronic.typography.titleLarge,
                    textAlign = TextAlign.Center
                )

                Text(
                    modifier = Modifier
                        .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                    text = profileFullName,
                    color = ThemeHeronic.colors.onPrimary.copy(alpha = .5f),
                    style = ThemeHeronic.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )

                Text(
                    modifier = Modifier
                        .padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                    text = status,
                    color = ThemeHeronic.colors.onPrimary.copy(alpha = .5f),
                    style = ThemeHeronic.typography.titleSmall,
                    textAlign = TextAlign.Center
                )
            }


            //Ценности (вставить конкретные значения вместо рандомных, когда будет понятно откуда их брать)
            if (valueList.isNotEmpty()){
                Text(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = stringResource(R.string.text_filters_values),
                    style = ThemeHeronic.typography.titleMedium
                )
                FlowRow(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding))
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.small_def_padding) /2 )
                ) {
                    valueList.take(valueListLimit).forEach {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = dimensionResource(R.dimen.small_def_padding) / 2)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ThemeHeronic.colors.secondary)
                        ){
                            Text(
                                modifier = Modifier
                                    .padding(horizontal = dimensionResource(R.dimen.small_def_padding), vertical = dimensionResource(R.dimen.small_def_padding) /2),
                                text = "${Random.nextInt(2,30)} $it",
                                color = ThemeHeronic.colors.primary
                            )
                        }
                    }
                }

                if (valueListLimit < valueList.size){
                    Text(
                        modifier = Modifier
                            .padding(bottom = dimensionResource(R.dimen.default_padding))
                            .fillMaxWidth()
                            .clickableRipple(onClick = { valueListLimit = valueList.size }),
                        text = stringResource(R.string.button_profile_see_all),
                        color = ThemeHeronic.colors.secondary.copy(alpha = .5f),
                        style = ThemeHeronic.typography.button

                    )
                }
            }

            //Активность
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.tetx_profile_activity),
                color = ThemeHeronic.colors.onPrimary,
                style = ThemeHeronic.typography.titleMedium
            )

        }




    }


}