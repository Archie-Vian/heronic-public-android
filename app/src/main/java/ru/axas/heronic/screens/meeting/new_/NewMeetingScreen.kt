package ru.axas.heronic.screens.meeting.new_

import android.Manifest
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.screens.meeting.new_.model.SenseTag
import ru.axas.heronic.ui.theme.ThemeHeronic

class NewMeetingScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<NewMeetingViewModel>(navController, entry)
        val viewState by viewModel.viewState.collectAsState()

        NewMeetingContent(
            viewModel = viewModel,
            viewState = viewState,
            makeMessage = viewModel::makeMessage,
            imageHeader = null,
            onDeleteHeader = {},
            changeHeader = {},
            uploadHeader = {}
        )
    }
}

@Composable
private fun NewMeetingContent(
    viewModel: NewMeetingViewModel,
    viewState: NewMeetingScreenState,
    makeMessage: (String) -> Unit = {},
    imageHeader: Any? = null,
    onDeleteHeader: () -> Unit = {},
    changeHeader: (Bitmap) -> Unit = {},
    uploadHeader: (Uri) -> Unit = {},
) {
    when (viewState.contentState) {
        NewMeetingContentState.DESCRIPTION -> {
            MeetingDescriptionScreen(
                viewModel = viewModel,
                viewState = viewState,
                makeMessage = makeMessage,
                imageHeader = imageHeader,
                onDeleteHeader = onDeleteHeader,
                changeHeader = changeHeader,
                uploadHeader = uploadHeader,
                onBackClick = viewModel::backToCalendar,
                onNextClick = viewModel::goToPromo
            )
        }

        NewMeetingContentState.PROMO -> {
            BackHandler(onBack = viewModel::prevState)

            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Видео",
                        style = ThemeHeronic.typography.titleLarge,
                        color = ThemeHeronic.colors.onPrimary
                    )
                }
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ButtonApp(
                        modifier = Modifier.weight(1f),
                        text = "<-",
                        onClick = viewModel::prevState
                    )
                    ButtonApp(
                        modifier = Modifier.weight(1f),
                        text = "->",
                        onClick = viewModel::nextState
                    )
                }
            }
//            MeetingPromoScreen(
//                onNext = {
//                    contentState = NewMeetingContentState.next()
//                },
//                onDismiss = {
//                    contentState = NewMeetingContentState.prev()
//                }
//            )
        }

        NewMeetingContentState.DETAILS -> {
            MeetingDetailsScreen(
                viewModel = viewModel,
                viewState = viewState,
                onBackClick = viewModel::prevState,
                onNextClick = viewModel::createMeeting,
                makeMessage = makeMessage
            )
        }

        NewMeetingContentState.SENSES -> {
            MeetingSensesScreen(
                senseTags = viewState.senseTags,
                onDeleteSenseTag = viewModel::selectSenseTag,
                onBackClick = viewModel::prevState,
                onSaveClick = viewModel::prevState,
                searchSenseTag = viewState.searchSenseTagValue,
                onSearchSenseTagChange = viewModel::updateSearchValue
            )
        }
    }
}

@Composable
private fun MeetingDescriptionScreen(
    viewModel: NewMeetingViewModel,
    viewState: NewMeetingScreenState,
    makeMessage: (String) -> Unit = {},
    imageHeader: Any? = null,
    onDeleteHeader: () -> Unit = {},
    changeHeader: (Bitmap) -> Unit = {},
    uploadHeader: (Uri) -> Unit = {},
    onBackClick: () -> Unit = {},
    onNextClick: () -> Unit = {}
) {
    val descriptionLimiter = 500
    var alertGetImage by remember { mutableStateOf(false) }
    var headerBitmap: ImageBitmap? by remember { mutableStateOf(null) }
    val context = LocalContext.current

    BackHandler(onBack = onBackClick)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = stringResource(R.string.title_new_meeting),
                textStyle = ThemeHeronic.typography.titleSmall,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_record_promo),
                backgroundColor = ThemeHeronic.colors.secondary,
                onClick = onNextClick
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
                value = viewState.title,
                onValueChange = viewModel::updateTitle,
                placeholder = stringResource(R.string.holder_title),
                placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
                focusedContainerColor = ThemeHeronic.colors.primary,
                disabledContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary,
                textStyle = ThemeHeronic.typography.bodyLarge.copy(fontWeight = FontWeight.W400)
            )

            InputTextField(
                value = viewState.description,
                onValueChange = {
                    if (it.text.length <= descriptionLimiter) {
                        viewModel.updateDescription(it)
                    } else {
                        makeMessage(context.getString(R.string.holder_symbol_limit))
                    }
                },
                singleLine = false,
                supportingText = "${viewState.description.text.length}/$descriptionLimiter",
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
            onCropBitmap = { headerBitmap = it },
            onCropFilePath = { /*TODO*/ },
            onDismiss = { alertGetImage = false }
        )
    }
}

@Preview
@Composable
private fun MeetingPromoScreen(
    onNext: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    TrimVideo(onNext = onNext, onDismiss = onDismiss)
}

@Composable
private fun MeetingDetailsScreen(
    viewModel: NewMeetingViewModel,
    viewState: NewMeetingScreenState,
    onBackClick: () -> Unit = {},
    onNextClick: () -> Unit = {},
    makeMessage: (String) -> Unit = {}
) {
    LaunchedEffect(viewState) {
        logE("MeetingDetailsScreen [dateMillis] = ${viewState.startDateMillis}")
        logE("MeetingDetailsScreen [timeMillis] = ${viewState.startTimeMillis}")
    }

    var isOpenMap by rememberState { false }
    val context = LocalContext.current

    BackHandler(onBack = onBackClick)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = stringResource(R.string.title_new_meeting),
                textStyle = ThemeHeronic.typography.titleSmall,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                text = stringResource(R.string.button_save),
                backgroundColor = ThemeHeronic.colors.secondary,
                onClick = onNextClick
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
            // Начало
            StartSection(
                startDateMillis = viewState.startDateMillis,
                startTimeMillis = viewState.startTimeMillis,
                onUpdateStartDateMillis = viewModel::updateStartDateMillis,
                onUpdateStartTimeMillis = viewModel::updateStartTimeMillis
            )

            // Окончание
            EndSection(
                endDateMillis = viewState.endDateMillis,
                endTimeMillis = viewState.endTimeMillis,
                onUpdateEndDateMillis = viewModel::updateEndDateMillis,
                onUpdateEndTimeMillis = viewModel::updateEndTimeMillis
            )

            // Локация
            LocationSection(
                markerPlace = TextFieldValue(viewState.markerPlace),
                customPlace = viewState.customPlace,
                onMarkerPlaceClick = { isOpenMap = true },
                onUpdateCustomPlace = viewModel::updateCustomPlace
            )

            Spacer(Modifier.height(16.dp))

            // Мероприятие с проверкой
            SwitchRow(
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.small_def_padding)),
                isCheck = viewState.isValidated,
                onSwitch = viewModel::updateIsValidated,
                text = "Мероприятие с проверкой",
                style = ThemeHeronic.typography.bodyLarge
            )

            InputTextField(
                value = viewState.maxParticipants,
                onValueChange = { viewModel.updateMaxParticipants(it) },
                placeholder = "Максимальное количество участников",
                textStyle = ThemeHeronic.typography.bodyLarge,
                focusedTextColor = ThemeHeronic.colors.onPrimary,
                unfocusedTextColor = ThemeHeronic.colors.onPrimary,
                keyboardType = KeyboardType.Number,
                focusedContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary,
            )

            // Мероприятие со взносом
            SwitchRow(
                modifier = Modifier.padding(top = dimensionResource(R.dimen.small_def_padding)),
                isCheck = viewState.hasFee,
                onSwitch = viewModel::updateHasFee,
                text = "Мероприятие со взносом",
                style = ThemeHeronic.typography.bodyLarge
            )

            // Закрытое мероприятие
            SwitchRow(
                isCheck = viewState.isClosed,
                onSwitch = viewModel::updateIsClosed,
                text = "Закрытое мероприятие",
                style = ThemeHeronic.typography.bodyLarge
            )

            Row(
                modifier = Modifier.padding(top = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.title_event_contribution),
                    color = ThemeHeronic.colors.onPrimaryVariant,
                    style = ThemeHeronic.typography.bodyMedium
                )
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(
                            color = ThemeHeronic.colors.topBarIconBackground,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "i",
                        color = ThemeHeronic.colors.onPrimary,
                        style = ThemeHeronic.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            InputTextField(
                value = viewState.fee,
                onValueChange = { viewModel.updateFee(it) },
                placeholder = stringResource(R.string.holder_sum),
                textStyle = ThemeHeronic.typography.bodyLarge,
                focusedTextColor = ThemeHeronic.colors.onPrimary,
                unfocusedTextColor = ThemeHeronic.colors.onPrimary,
                keyboardType = KeyboardType.Number,
                focusedContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary,
            )

            // Ценности
            SensesSection(
                senseTags = viewState.senseTags.filter { it.selected },
                onSelectSenseTag = viewModel::selectSenseTag,
                onOpenSenses = viewModel::nextState
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (isOpenMap) {
        Box(modifier = Modifier.fillMaxSize()) {
            val courseLoc = PermissionsModule(context = context).checkPermission(
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
            if (courseLoc == 0) {
                MapAddress(
                    modifier = Modifier.fillMaxSize(),
                    markerAddressDetail = viewState.markerPlace,
                    onLatLng = { viewModel.updateLocation(it.latitude, it.longitude, context) },
                    onBackClick = { isOpenMap = false },
                    onNext = { isOpenMap = false },
                )
            } else {
                makeMessage("Нет прав для этого")
                isOpenMap = false
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MeetingSensesScreen(
    senseTags: List<SenseTag>,
    onDeleteSenseTag: (code: String) -> Unit,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    searchSenseTag: TextFieldValue,
    onSearchSenseTagChange: (TextFieldValue) -> Unit
) {
    BackHandler(onBack = onBackClick)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ThemeHeronic.colors.primary,
        topBar = {
            TopPanelBack(
                modifier = Modifier,
                text = stringResource(R.string.title_senses),
                textStyle = ThemeHeronic.typography.titleSmall,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            ButtonApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                text = stringResource(R.string.button_save),
                backgroundColor = ThemeHeronic.colors.secondary,
                onClick = onSaveClick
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
            InputTextField(
                modifier = Modifier.padding(top = 16.dp),
                value = searchSenseTag,
                onValueChange = onSearchSenseTagChange,
                placeholder = "Поиск",
                textStyle = ThemeHeronic.typography.bodyLarge,
                focusedTextColor = ThemeHeronic.colors.onPrimary,
                unfocusedTextColor = ThemeHeronic.colors.onPrimary,
                focusedContainerColor = ThemeHeronic.colors.primary,
                unfocusedContainerColor = ThemeHeronic.colors.primary,
            )
            if (senseTags.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding))
                        .fillMaxWidth()
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    senseTags.forEach { value ->
                        Text(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (value.selected) ThemeHeronic.colors.secondary else ThemeHeronic.colors.secondaryVariant)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .clickableNoRipple { onDeleteSenseTag(value.code) },
                            text = value.name,
                            color = if (value.selected) ThemeHeronic.colors.primary else ThemeHeronic.colors.primaryVariant
                        )
                    }
                }
            } else {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.default_padding)),
                    text = "Ценности не найдены",
                    textAlign = TextAlign.Center,
                    color = ThemeHeronic.colors.onPrimaryVariant,
                    style = ThemeHeronic.typography.bodyLarge
                )
//                CircularProgressIndicator(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(16.dp)
//                )
            }
        }
    }
}

@Composable
fun StartSection(
    startDateMillis: Long?,
    startTimeMillis: Long?,
    onUpdateStartDateMillis: (Long) -> Unit,
    onUpdateStartTimeMillis: (Long) -> Unit
) {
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
            dataB = startDateMillis,
            interDataB = onUpdateStartDateMillis,
            trailingIcon = painterResource(R.drawable.ic_arrow)
        )
        ItemForeInterTime(
            modifier = Modifier.weight(1f),
            textPlaceholder = stringResource(R.string.holder_filters_start_time),
            placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
            timeB = startTimeMillis,
            interTimeB = onUpdateStartTimeMillis,
            trailingIcon = painterResource(R.drawable.ic_arrow)
        )
    }
}

@Composable
fun EndSection(
    endDateMillis: Long?,
    endTimeMillis: Long?,
    onUpdateEndDateMillis: (Long) -> Unit,
    onUpdateEndTimeMillis: (Long) -> Unit
) {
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
            textPlaceholder = stringResource(R.string.holder_filters_end_date),
            placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
            dataB = endDateMillis,
            interDataB = onUpdateEndDateMillis,
            trailingIcon = painterResource(R.drawable.ic_arrow)
        )
        ItemForeInterTime(
            modifier = Modifier.weight(1f),
            textPlaceholder = stringResource(R.string.holder_filters_end_time),
            placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
            timeB = endTimeMillis,
            interTimeB = onUpdateEndTimeMillis,
            trailingIcon = painterResource(R.drawable.ic_arrow)
        )
    }
}

@Composable
fun LocationSection(
    markerPlace: TextFieldValue,
    customPlace: TextFieldValue,
    onMarkerPlaceClick: () -> Unit,
    onUpdateCustomPlace: (TextFieldValue) -> Unit
) {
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
        value = markerPlace,
        onClick = onMarkerPlaceClick,
        textPlaceholder = stringResource(R.string.holder_address),
        placeholderColor = ThemeHeronic.colors.onPrimaryVariant,
        style = ThemeHeronic.typography.bodyLarge
    )

    Spacer(Modifier.height(16.dp))

    InputTextField(
        value = customPlace,
        onValueChange = onUpdateCustomPlace,
        placeholder = stringResource(R.string.holder_place),
        textStyle = ThemeHeronic.typography.bodyLarge,
        focusedTextColor = ThemeHeronic.colors.onPrimary,
        unfocusedTextColor = ThemeHeronic.colors.onPrimary,
        focusedContainerColor = ThemeHeronic.colors.primary,
        unfocusedContainerColor = ThemeHeronic.colors.primary
    )
}

@Composable
fun SensesSection(
    onOpenSenses: () -> Unit,
    senseTags: List<SenseTag>,
    onSelectSenseTag: (code: String) -> Unit
) {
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

        if (senseTags.isNotEmpty()) {
            senseTags.forEach { value ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedTextFieldApp(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = ThemeHeronic.colors.primary,
                        value = TextFieldValue(value.name),
                        readOnly = true,
                        onValueChange = {},
                        isEnabledBorder = false,
                        minLinesForeHeight = 2,
                        textColor = ThemeHeronic.colors.onPrimary,
                        trailingIcon = {
                            Icon(
                                modifier = Modifier
                                    .background(
                                        color = ThemeHeronic.colors.topBarIconBackground,
                                        shape = CircleShape
                                    )
                                    .clip(CircleShape)
                                    .clickableRipple { onSelectSenseTag(value.code) }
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.default_padding))
            .clip(RoundedCornerShape(8.dp))
            .clickableRipple(onClick = onOpenSenses)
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
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.small_def_padding)),
            text = stringResource(R.string.button_add_value),
            color = ThemeHeronic.colors.secondary,
            style = ThemeHeronic.typography.button
        )
    }
}