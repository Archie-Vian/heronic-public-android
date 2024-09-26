package ru.axas.heronic.screens.new_meeting_screen

import android.content.res.Resources
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.paint
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.google.android.gms.maps.model.LatLng
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.DialogGetImageNew
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.ItemForeInterData
import ru.axas.heronic.base.compose_items.ItemForeInterTime
import ru.axas.heronic.base.compose_items.ItemInterMap
import ru.axas.heronic.base.compose_items.MapAddress
import ru.axas.heronic.base.compose_items.NavigateCurrent.textStyle
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.ui.theme.ThemeHeronic



@Composable
private fun NewMeetingContent(
    titleValue: TextFieldValue = TextFieldValue(),
    onTitleChange: (TextFieldValue) -> Unit = {},
    descriptionValue: TextFieldValue = TextFieldValue(),
    onDescriptionChange: (TextFieldValue) -> Unit = {},
    makeMessage: (String) -> Unit = {},
    imageHeader: Any? = null,
    onDeleteHeader: () -> Unit = {},
    changeHeader: (Bitmap) -> Unit = {},
    uploadHeader: (Uri) -> Unit = {},
    onClickBack: () -> Unit = {},

){

    var isDescription by rememberState {false}

    if (isDescription){
        MeetingDescriptionScreen(
            titleValue = titleValue,
            onTitleChange = onTitleChange,
            descriptionValue = descriptionValue,
            onDescriptionChange = onDescriptionChange,
            makeMessage = makeMessage,
            imageHeader = imageHeader,
            onDeleteHeader = onDeleteHeader,
            changeHeader = changeHeader,
            uploadHeader = uploadHeader,
            onClickBack = onClickBack,
            onClickNext = {isDescription = false}
        )
    }


}

@Composable
private fun MeetingDescriptionScreen(
    titleValue: TextFieldValue = TextFieldValue(),
    onTitleChange: (TextFieldValue) -> Unit = {},
    descriptionValue: TextFieldValue = TextFieldValue(),
    onDescriptionChange: (TextFieldValue) -> Unit = {},
    makeMessage: (String) -> Unit = {},
    imageHeader: Any? = null,
    onDeleteHeader: () -> Unit = {},
    changeHeader: (Bitmap) -> Unit = {},
    uploadHeader: (Uri) -> Unit = {},
    onClickBack: () -> Unit = {},
    onClickNext: () -> Unit = {}
){

    val descriptionLimiter = 500

    var alertGetImage by remember { mutableStateOf(false) }

    val headerPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(imageHeader)
            .crossfade(true)
            .build()
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeHeronic.colors.primary)
            .padding(horizontal = dimensionResource(R.dimen.default_padding))
    ) {
        TopPanelBack(
            modifier = Modifier,
            text = stringResource(R.string.title_new_meeting),
            textStyle = ThemeHeronic.typography.titleSmall,
            onClick = onClickBack
        )

        Column(
            modifier = Modifier
                .padding(top = dimensionResource(R.dimen.top_panel_height))
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.title_new_meeting_desc),
                textAlign = TextAlign.Center,
                style = ThemeHeronic.typography.titleMedium
            )

            InputTextField(
                value = titleValue,
                onValueChange = onTitleChange,
                placeholder = stringResource(R.string.holder_title),
                placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                textStyle = ThemeHeronic.typography.bodyLarge.copy(fontWeight = FontWeight.W400)
            )

            InputTextField(
                value = descriptionValue,
                onValueChange = {
                    if (it.text.length <= descriptionLimiter)
                        onDescriptionChange(it)
                    else
                        makeMessage(Resources.getSystem().getString(R.string.holder_symbol_limit))
                },
                supportingText = "${titleValue.text.length}/$descriptionLimiter",
                placeholder = stringResource(R.string.holder_description),
                placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                textStyle = ThemeHeronic.typography.bodyLarge.copy(fontWeight = FontWeight.W400)
            )

            if (imageHeader != null && imageHeader != "") {
                Box(
                    modifier = Modifier
                        .height(dimensionResource(R.dimen.gesture_photo_height))
                        .fillMaxWidth()
                        .clip(ThemeHeronic.shape.smallAll)
                        .border(
                            dimensionResource(R.dimen.line_height),
                            color = ThemeHeronic.colors.secondary,
                            ThemeHeronic.shape.smallAll
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .paint(
                                painter = headerPainter,
                                sizeToIntrinsics = true,
                                alignment = Alignment.Center,
                                contentScale = ContentScale.Crop,
                            )
                    )
                    Icon(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(dimensionResource(R.dimen.default_padding) / 2)
                            .clickable(onClick = { onDeleteHeader() }),
                        painter = painterResource(R.drawable.ic_cross),
                        tint = ThemeHeronic.colors.onPrimaryVariant,
                        contentDescription = "remove gesture photo")
                }

            } else{
                Column(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.default_padding))
                        .fillMaxWidth()
                        .clickable { alertGetImage = true },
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
                        text = stringResource(R.string.text_card_header),
                        style = ThemeHeronic.typography.button,
                        color = ThemeHeronic.colors.secondary
                    )
                }
            }
        }

        ButtonApp(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(vertical = dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.button_record_promo),
            backgroundColor = ThemeHeronic.colors.secondary,
            onClick = onClickNext
        )
    }

    if (alertGetImage) {
        DialogGetImageNew(
            onDismiss = { alertGetImage = false },
            uploadPhoto = { bitmap, uri ->
                changeHeader(bitmap)
                uploadHeader(uri)
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MeetingDetailsScreen(
    onClickBack: () -> Unit = {},
    onClickNext: () -> Unit = {},
    onLatLng: (LatLng) -> Unit = {},
    markerAddressDetail: String = "",
){
    var dateStart by rememberState<Long?> { null }
    var dateEnd by rememberState<Long?> { null }
    var timeStart by rememberState<Long?> { null }
    var timeEnd by rememberState<Long?> { null }

    var valuesList by rememberState<List<String>?> { listOf() }

    var address by rememberState { TextFieldValue() }
    var place by rememberState {TextFieldValue()}

    var isOpenMap by rememberState { false }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeHeronic.colors.primary)
            .padding(horizontal = dimensionResource(R.dimen.default_padding))
    ) {
        TopPanelBack(
            modifier = Modifier,
            text = stringResource(R.string.title_new_meeting),
            textStyle = ThemeHeronic.typography.titleSmall,
            onClick = onClickBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = dimensionResource(R.dimen.top_panel_height))
                .background(ThemeHeronic.colors.primary)
        ) {

            /*Начало*/
            Text(
                text = stringResource(R.string.title_event_dates_start),
                color = ThemeHeronic.colors.onPrimaryVariant,
                style = ThemeHeronic.typography.bodyMedium
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                ItemForeInterData(
                    modifier = Modifier
                        .padding(end = dimensionResource(R.dimen.small_def_padding))
                        .weight(1f),
                    textPlaceholder = stringResource(R.string.holder_filters_start_date),
                    placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                    dataB = dateStart,
                    interDataB = {dateStart = it},
                    trailingIcon = painterResource(R.drawable.ic_arrow)
                )
                ItemForeInterTime(
                    modifier = Modifier
                        .padding(end = dimensionResource(R.dimen.small_def_padding))
                        .weight(1f),
                    textPlaceholder = stringResource(R.string.holder_filters_start_time),
                    placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                    timeB = timeStart,
                    interTimeB = {timeStart = it},
                    trailingIcon = painterResource(R.drawable.ic_arrow)
                )


            }

            /*Окончание*/
            Text(
                text = stringResource(R.string.title_event_dates_end),
                color = ThemeHeronic.colors.onPrimaryVariant,
                style = ThemeHeronic.typography.bodyMedium
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                ItemForeInterData(
                    modifier = Modifier
                        .padding(end = dimensionResource(R.dimen.small_def_padding))
                        .weight(1f),
                    textPlaceholder = stringResource(R.string.holder_filters_start_date),
                    placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                    dataB = dateEnd,
                    interDataB = {dateEnd = it},
                    trailingIcon = painterResource(R.drawable.ic_arrow)
                )

                ItemForeInterTime(
                    modifier = Modifier
                        .padding(end = dimensionResource(R.dimen.small_def_padding))
                        .weight(1f),
                    textPlaceholder = stringResource(R.string.holder_filters_end_time),
                    placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                    timeB = timeEnd,
                    interTimeB = {timeEnd = it},
                    trailingIcon = painterResource(R.drawable.ic_arrow)
                )
            }

            //Локация
            Text(
                text = stringResource(R.string.title_event_location),
                color = ThemeHeronic.colors.onPrimaryVariant,
                style = ThemeHeronic.typography.bodyMedium
            )

            ItemInterMap(
                textValue = address,
                onClick = { /*TODO*/ },
                textPlaceholder = stringResource(R.string.holder_address),
                placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                style = ThemeHeronic.typography.bodyLarge
            )

            InputTextField(
                value = place,
                onValueChange = {place = it},
                placeholder = stringResource(R.string.holder_place),
                textStyle = ThemeHeronic.typography.bodyLarge
            )



            /*Добавить ценность. Пока поставил размер списка в 10*/
            if ((valuesList?.size ?: 0) < 10){
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.default_padding))
                        .clickableRipple { }
                    ,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.values_cross_size))
                            .rotate(45f),
                        painter = painterResource(R.drawable.ic_cross),
                        contentDescription = "",
                        tint = ThemeHeronic.colors.secondary
                    )

                    Text(
                        modifier = Modifier
                            .padding(horizontal = dimensionResource(R.dimen.small_def_padding)),
                        text = stringResource(R.string.button_add_value),
                        color = ThemeHeronic.colors.secondary,
                        style = ThemeHeronic.typography.button
                    )
                }
            }

        }

        ButtonApp(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(vertical = dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.button_record_promo),
            backgroundColor = ThemeHeronic.colors.secondary,
            onClick = onClickNext
        )
    }



    if (isOpenMap) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ){
            MapAddress(
                modifier = Modifier
                    .fillMaxSize(),
                markerAddressDetail = markerAddressDetail,
                onLatLng = onLatLng,
                onClickBack = {isOpenMap = false},
                onNext = {
                    address = TextFieldValue(markerAddressDetail)
                    isOpenMap = false
                }
            )
        }
    }


}











