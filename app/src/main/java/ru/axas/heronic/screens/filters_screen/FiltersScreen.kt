package ru.axas.heronic.screens.filters_screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.TextDropMenu
import ru.axas.heronic.base.compose_items.TopPanelBackWithReset
import ru.axas.heronic.models.local.regionsList
import ru.axas.heronic.ui.theme.ThemeHeronic


@Composable
fun FiltersScreenContent(

){

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.default_padding))
    ){

        TopPanelBackWithReset(
            modifier = Modifier
                .padding(vertical = dimensionResource(R.dimen.default_padding)),
            titleText = stringResource(R.string.text_filters_title)
        )

        Text(
            text = stringResource(R.string.text_filters_params),
            color = ThemeHeronic.colors.onPrimary,
            style = ThemeHeronic.typography.titleMedium
        )

        /*Регионы*/
        TextDropMenu(
            items = regionsList,
            fieldHolder = { item, expanded ->
                OutlinedTextFieldApp(
                    modifier = Modifier,
                    value = TextFieldValue(item ?: ""),
                    onValueChange = {},
                    readOnly = true,
                    minLinesForeHeight = 1,
                    maxLines = 1,
                    placeholder = {
                                  Text(
                                      text = stringResource(R.string.holder_filters_region),
                                      color = ThemeHeronic.colors.onPrimary.copy(alpha = .4f),
                                      style = ThemeHeronic.typography.bodyLarge
                                  )
                    },
                    containerColor = ThemeHeronic.colors.primary,
                    isPlaceholderCollapse = false,
                    singleLine = true,
                    shape = ThemeHeronic.shape.smallAll,
                    textStyle = ThemeHeronic.typography.bodyLarge,
                    borderColor = ThemeHeronic.colors.primary,
                    noActiveBorderColor = ThemeHeronic.colors.primary.copy(.0f),
                    sizeStrokeWidthLoaderHomeScreen = dimensionResource(R.dimen.line_height)
                )
            },
            checkItem = {  },
            itemDropMenu = {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start,
                    softWrap = false,
                    style = ThemeHeronic.typography.bodyLarge,
                    color = ThemeHeronic.colors.onPrimary,
                    text = it
                )
            }
        )

        /*Даты начала и конца*/
        Row(

        ) {

        }



    }

}


