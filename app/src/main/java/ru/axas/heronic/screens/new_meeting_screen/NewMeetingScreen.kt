package ru.axas.heronic.screens.new_meeting_screen

import android.Manifest
import android.content.res.Resources
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.google.android.gms.maps.model.LatLng
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CropCamera
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.ItemForeInterData
import ru.axas.heronic.base.compose_items.ItemForeInterTime
import ru.axas.heronic.base.compose_items.ItemInterMap
import ru.axas.heronic.base.compose_items.MapAddress
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.SwitchRow
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.compose_items.TrimVideo
import ru.axas.heronic.base.compose_items.utils.PermissionsModule
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.ui.theme.ThemeHeronic

class NewMeetingScreen(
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
        val model = hiltViewModelApp<NewMeetingViewModel>(navController, entry)

        val meetingTitle by model.meetingTitle.collectAsState()
        val meetingDescription by model.meetingDescription.collectAsState()
        val markerAddressDetail by model.markerAddressDetail.collectAsState()

        val context = LocalContext.current

        NewMeetingContent(
            title = meetingTitle ?: "",
            description = meetingDescription ?: "",
            makeMessage = model::makeMessage,
            imageHeader = null,
            onDeleteHeader = {},
            changeHeader = {},
            uploadHeader = {},
            onClickBack = {},
            onLatLng = {
                model.getMarkerAddress(
                    lat = it.latitude,
                    long = it.longitude,
                    context = context
                )
            },
            markerAddressDetail = markerAddressDetail,
            saveDescription = model::saveMeetingDescription
        )
    }
}

private enum class NewMeetingContentState {
    DESCRIPTION, PROMO, DETAILS
}

@Preview
@Composable
private fun NewMeetingContent(
    title: String = "",
    description: String = "",
    makeMessage: (String) -> Unit = {},
    imageHeader: Any? = null,
    onDeleteHeader: () -> Unit = {},
    changeHeader: (Bitmap) -> Unit = {},
    uploadHeader: (Uri) -> Unit = {},
    onClickBack: () -> Unit = {},
    onLatLng: (LatLng) -> Unit = {},
    markerAddressDetail: String = "",
    saveDescription: (String, String) -> Unit = { a, b -> },
) {
    var contentState by rememberState { NewMeetingContentState.DESCRIPTION }

    when (contentState) {
        NewMeetingContentState.DESCRIPTION -> {
            MeetingDescriptionScreen(
                titleValue = title,
                descriptionValue = description,
                makeMessage = makeMessage,
                imageHeader = imageHeader,
                onDeleteHeader = onDeleteHeader,
                changeHeader = changeHeader,
                uploadHeader = uploadHeader,
                onClickBack = onClickBack,
                onClickNext = { tempTitle, tempDescription ->
                    saveDescription(tempTitle, tempDescription)
                    contentState = NewMeetingContentState.PROMO
                }
            )
        }

        NewMeetingContentState.PROMO -> {
            MeetingPromoScreen(
                onNext = {
                    contentState = NewMeetingContentState.DETAILS
                },
                onDismiss = {
                    contentState = NewMeetingContentState.DESCRIPTION
                }
            )
        }

        NewMeetingContentState.DETAILS -> {
            MeetingDetailsScreen(
                onClickBack = { contentState = NewMeetingContentState.PROMO },
                onClickNext = { },
                onLatLng = onLatLng,
                markerAddressDetail = markerAddressDetail,
                makeMessage = makeMessage
            )
        }
    }
}

@Preview
@Composable
private fun MeetingDescriptionScreen(
    titleValue: String = "",
    descriptionValue: String = "",
    makeMessage: (String) -> Unit = {},
    imageHeader: Any? = null,
    onDeleteHeader: () -> Unit = {},
    changeHeader: (Bitmap) -> Unit = {},
    uploadHeader: (Uri) -> Unit = {},
    onClickBack: () -> Unit = {},
    onClickNext: (String, String) -> Unit = { _, _ -> }
) {
    val descriptionLimiter = 500
    var alertGetImage by remember { mutableStateOf(false) }
    var tempTitle by rememberState { TextFieldValue(titleValue) }
    var tempDescription by rememberState { TextFieldValue(descriptionValue) }
    var headerBitmap: ImageBitmap? by remember { mutableStateOf(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = stringResource(R.string.title_new_meeting),
                textStyle = ThemeHeronic.typography.titleSmall,
                onClick = onClickBack
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_record_promo),
                backgroundColor = ThemeHeronic.colors.secondary,
                onClick = { onClickNext(tempTitle.text, tempDescription.text) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
                .background(ThemeHeronic.colors.notificationsBackground)
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
                value = tempTitle,
                onValueChange = { tempTitle = it },
                placeholder = stringResource(R.string.holder_title),
                placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                focusedContainerColor = ThemeHeronic.colors.primary,
                disabledContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary,
                textStyle = ThemeHeronic.typography.bodyLarge.copy(fontWeight = FontWeight.W400)
            )

            InputTextField(
                value = tempDescription,
                onValueChange = {
                    if (it.text.length <= descriptionLimiter) {
                        tempDescription = it
                    } else
                        makeMessage(Resources.getSystem().getString(R.string.holder_symbol_limit))
                },
                supportingText = "${tempDescription.text.length}/$descriptionLimiter",
                placeholder = stringResource(R.string.holder_description),
                placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                focusedContainerColor = ThemeHeronic.colors.primary,
                disabledContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary,
                textStyle = ThemeHeronic.typography.bodyLarge.copy(fontWeight = FontWeight.W400)
            )

            if (headerBitmap != null) {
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
                    headerBitmap?.let {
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
                            .size(20.dp)
                            .background(
                                color = ThemeHeronic.colors.primary.copy(alpha = 0.8f),
                                shape = CircleShape
                            )
                            .clip(CircleShape)
                            .clickable {
                                onDeleteHeader()
                                headerBitmap = null
                            }
                            .padding(4.dp),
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
                            color = ThemeHeronic.colors.primary,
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
                        text = stringResource(R.string.text_card_header),
                        style = ThemeHeronic.typography.button,
                        color = ThemeHeronic.colors.secondary
                    )
                }
            }
        }
    }

    if (alertGetImage) {
        CropCamera(
            onCropResult = { headerBitmap = it },
            onDismiss = { alertGetImage = false }
        )
    }
}

@Preview
@Composable
private fun MeetingPromoScreen(
    onNext: () -> Unit = { },
    onDismiss: () -> Unit = {}
) {
    TrimVideo(onNext = onNext, onDismiss = onDismiss)
}

@Preview(showBackground = true)
@Composable
private fun MeetingDetailsScreen(
    onClickBack: () -> Unit = {},
    onClickNext: () -> Unit = {},
    onLatLng: (LatLng) -> Unit = {},
    markerAddressDetail: String = "",
    makeMessage: (String) -> Unit = {}
) {
    var dateStart by rememberState<Long?> { null }
    var dateEnd by rememberState<Long?> { null }
    var timeStart by rememberState<Long?> { null }
    var timeEnd by rememberState<Long?> { null }

    val valuesList = remember { mutableStateListOf(TextFieldValue("sadq"), TextFieldValue("1234")) }

    var isEventCheck by rememberState { false }
    var isEventContr by rememberState { false }

    var address by rememberState { TextFieldValue() }
    var place by rememberState { TextFieldValue() }
    var contribution by rememberState { TextFieldValue() }

    var isOpenMap by rememberState { false }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = stringResource(R.string.title_new_meeting),
                textStyle = ThemeHeronic.typography.titleSmall,
                onClick = onClickBack
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                text = stringResource(R.string.button_record_promo),
                backgroundColor = ThemeHeronic.colors.secondary,
                onClick = onClickNext
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
                .background(ThemeHeronic.colors.notificationsBackground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
        ) {

            /*Начало*/
            Text(
                modifier = Modifier.padding(
                    top = 16.dp,
                    bottom = 8.dp
                ),
                text = stringResource(R.string.title_event_dates_start),
                color = ThemeHeronic.colors.onPrimaryVariant,
                style = ThemeHeronic.typography.bodyMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ItemForeInterData(
                    modifier = Modifier.weight(1f),
                    textPlaceholder = stringResource(R.string.holder_filters_start_date),
                    placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                    dataB = dateStart,
                    interDataB = { dateStart = it },
                    trailingIcon = painterResource(R.drawable.ic_arrow)
                )
                ItemForeInterTime(
                    modifier = Modifier.weight(1f),
                    textPlaceholder = stringResource(R.string.holder_filters_start_time),
                    placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                    timeB = timeStart,
                    interTimeB = { timeStart = it },
                    trailingIcon = painterResource(R.drawable.ic_arrow)
                )
            }

            /*Окончание*/
            Text(
                modifier = Modifier.padding(
                    top = 16.dp,
                    bottom = 8.dp
                ),
                text = stringResource(R.string.title_event_dates_end),
                color = ThemeHeronic.colors.onPrimaryVariant,
                style = ThemeHeronic.typography.bodyMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ItemForeInterData(
                    modifier = Modifier.weight(1f),
                    textPlaceholder = stringResource(R.string.holder_filters_start_date),
                    placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                    dataB = dateEnd,
                    interDataB = { dateEnd = it },
                    trailingIcon = painterResource(R.drawable.ic_arrow)
                )
                ItemForeInterTime(
                    modifier = Modifier.weight(1f),
                    textPlaceholder = stringResource(R.string.holder_filters_end_time),
                    placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                    timeB = timeEnd,
                    interTimeB = { timeEnd = it },
                    trailingIcon = painterResource(R.drawable.ic_arrow)
                )
            }

            //Локация
            Text(
                modifier = Modifier.padding(
                    top = 16.dp,
                    bottom = 8.dp
                ),
                text = stringResource(R.string.title_event_location),
                color = ThemeHeronic.colors.onPrimaryVariant,
                style = ThemeHeronic.typography.bodyMedium
            )

            ItemInterMap(
                textValue = address,
                onClick = { isOpenMap = true },
                textPlaceholder = stringResource(R.string.holder_address),
                placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                style = ThemeHeronic.typography.bodyLarge
            )

            Spacer(Modifier.height(16.dp))

            InputTextField(
                value = place,
                onValueChange = { place = it },
                placeholder = stringResource(R.string.holder_place),
                textStyle = ThemeHeronic.typography.bodyLarge,
                focusedTextColor = ThemeHeronic.colors.onPrimary,
                unfocusedTextColor = ThemeHeronic.colors.onPrimary,
                focusedContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary
            )

            Spacer(Modifier.height(16.dp))

            /*Мероприятие с проверкой*/
            SwitchRow(
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                isCheck = isEventCheck,
                onSwitch = { isEventCheck = it },
                text = stringResource(R.string.text_filters_open),
                style = ThemeHeronic.typography.bodyLarge
            )

            /*Мероприятие со взносом*/
            SwitchRow(
                isCheck = isEventContr,
                onSwitch = { isEventContr = it },
                text = stringResource(R.string.text_filters_examination),
                style = ThemeHeronic.typography.bodyLarge
            )

            Text(
                modifier = Modifier.padding(
                    top = 16.dp,
                    bottom = 8.dp
                ),
                text = stringResource(R.string.title_event_contribution),
                color = ThemeHeronic.colors.onPrimaryVariant,
                style = ThemeHeronic.typography.bodyMedium
            )
            InputTextField(
                value = contribution,
                onValueChange = { contribution = it },
                placeholder = stringResource(R.string.holder_sum),
                textStyle = ThemeHeronic.typography.bodyLarge,
                focusedTextColor = ThemeHeronic.colors.onPrimary,
                unfocusedTextColor = ThemeHeronic.colors.onPrimary,
                keyboardType = KeyboardType.Number,
                focusedContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary,
            )

            /*Ценности*/
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.text_filters_values),
                    color = ThemeHeronic.colors.onPrimary,
                    style = ThemeHeronic.typography.titleMedium
                )

                if (valuesList.isNotEmpty()) {
                    valuesList.forEachIndexed { index, value ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedTextFieldApp(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = ThemeHeronic.colors.primary,
                                value = value,
                                onValueChange = { currentValue ->
                                    valuesList[index] = currentValue
                                },
                                isEnabledBorder = false,
                                minLinesForeHeight = 2,
                                textColor = ThemeHeronic.colors.onPrimaryVariant,
                                trailingIcon = {
                                    Icon(
                                        modifier = Modifier
                                            .background(
                                                color = ThemeHeronic.colors.arrowIconBackground,
                                                shape = CircleShape
                                            )
                                            .clip(CircleShape)
                                            .clickableRipple {
                                                valuesList.remove(value)
                                            }
                                            .padding(8.dp)
                                            .size(16.dp),
                                        painter = painterResource(R.drawable.ic_cross),
                                        contentDescription = "",
                                        tint = ThemeHeronic.colors.onPrimaryVariant
                                    )
                                },
                            )
                        }
                    }
                } else {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.default_padding)),
                        text = stringResource(R.string.text_empty_values),
                        textAlign = TextAlign.Center,
                        color = ThemeHeronic.colors.onPrimaryVariant,
                        style = ThemeHeronic.typography.bodyLarge
                    )
                }
            }

            /*Добавить ценность.*/
            if (valuesList.size < 11) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimensionResource(R.dimen.default_padding))
                        .clip(RoundedCornerShape(8.dp))
                        .clickableRipple {
                            valuesList.add(TextFieldValue())
                        }
                        .padding(vertical = 12.dp, horizontal = 16.dp),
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

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (isOpenMap) {
        Box(modifier = Modifier.fillMaxSize()) {
            val courseLoc = PermissionsModule(context = LocalContext.current).checkPermission(
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
            if (courseLoc == 0) {
                MapAddress(
                    modifier = Modifier
                        .fillMaxSize(),
                    markerAddressDetail = markerAddressDetail,
                    onLatLng = onLatLng,
                    onClickBack = { isOpenMap = false },
                    onNext = {
                        address = TextFieldValue(markerAddressDetail)
                        isOpenMap = false
                    },
                )
            } else {
                makeMessage("Нет прав для этого")
                isOpenMap = false
            }
        }
    }
}