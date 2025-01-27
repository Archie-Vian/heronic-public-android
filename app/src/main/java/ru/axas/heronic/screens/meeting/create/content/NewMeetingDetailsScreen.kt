package ru.axas.heronic.screens.meeting.create.content

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.ItemForeInterData
import ru.axas.heronic.base.compose_items.ItemForeInterTime
import ru.axas.heronic.base.compose_items.ItemInterMap
import ru.axas.heronic.base.compose_items.MapAddress
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.base.compose_items.SwitchRow
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.compose_items.utils.PermissionsModule
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.models.ui.SenseTag
import ru.axas.heronic.screens.meeting.create.NewMeetingScreenState
import ru.axas.heronic.screens.meeting.create.NewMeetingViewModel
import ru.axas.heronic.ui.theme.AppTheme

@Composable
fun NewMeetingDetailsScreen(
    viewModel: NewMeetingViewModel,
    viewState: NewMeetingScreenState,
    onBackClick: () -> Unit = {},
    onNextClick: () -> Unit = {},
    makeMessage: (String) -> Unit = {}
) {
    var isOpenMap by rememberState { false }
    val context = LocalContext.current

    // if-else, чтобы не было наложения
    // по-другому можно сплюснуть и перехватывать карту через clickable(null, null, {})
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
                makeMessage("Ошибка: предоставьте доступ к местоположению в настройках приложения")
                isOpenMap = false
            }
        }
    } else {
        LaunchedEffect(viewState) {
            logE("MeetingDetailsScreen [dateMillis] = ${viewState.startDateMillis}")
            logE("MeetingDetailsScreen [timeMillis] = ${viewState.startTimeMillis}")
        }

        BackHandler(onBack = onBackClick)

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = AppTheme.colors.backgroundPrimary,
            topBar = {
                TopPanelBack(
                    modifier = Modifier,
                    text = R.string.new_meeting_screen_title.asString(),
                    textStyle = AppTheme.typography.titleSmall,
                    onBackClick = onBackClick
                )
            },
            bottomBar = {
                ButtonApp(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    text = R.string.new_meeting_screen_save.asString(),
                    onClick = onNextClick,
                    backgroundColor = AppTheme.colors.pink100,
                    contentColor = AppTheme.colors.onPink100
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
                    text = R.string.new_meeting_screen_meeting_with_check.asString(),
                    style = AppTheme.typography.bodyLarge
                )

                InputTextField(
                    value = viewState.maxParticipants,
                    onValueChange = { viewModel.updateMaxParticipants(it) },
                    placeholder = R.string.new_meeting_screen_max_members.asString(),
                    textStyle = AppTheme.typography.bodyLarge,
                    textColor = AppTheme.colors.textPrimary,
                    keyboardType = KeyboardType.Number,
                    containerColor = AppTheme.colors.backgroundSecondary,
                )

                // Мероприятие со взносом
                SwitchRow(
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.small_def_padding)),
                    isCheck = viewState.hasFee,
                    onSwitch = viewModel::updateHasFee,
                    text = R.string.new_meeting_screen_meeting_with_fee.asString(),
                    style = AppTheme.typography.bodyLarge
                )

                // Закрытое мероприятие
                SwitchRow(
                    isCheck = viewState.isClosed,
                    onSwitch = viewModel::updateIsClosed,
                    text = R.string.new_meeting_screen_private_meeting.asString(),
                    style = AppTheme.typography.bodyLarge
                )

                AnimatedVisibility(visible = viewState.hasFee) {
                    Column {
                        Row(
                            modifier = Modifier.padding(top = 16.dp, bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = R.string.new_meeting_screen_fee_for_party.asString(),
                                color = AppTheme.colors.textSecondary,
                                style = AppTheme.typography.bodyMedium
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(
                                        color = AppTheme.colors.topIconBackground,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "i",
                                    color = AppTheme.colors.textPrimary,
                                    style = AppTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        InputTextField(
                            value = viewState.fee,
                            onValueChange = { viewModel.updateFee(it) },
                            placeholder = R.string.new_meeting_screen_fee_amount.asString(),
                            textStyle = AppTheme.typography.bodyLarge,
                            keyboardType = KeyboardType.Number,
                            containerColor = AppTheme.colors.backgroundSecondary,
                        )
                    }
                }

                // Ценности
                SensesSection(
                    senseTags = viewState.senseTags.filter { it.selected },
                    onSelectSenseTag = viewModel::selectSenseTag,
                    onOpenSenses = viewModel::nextState
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StartSection(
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
        text = R.string.new_meeting_screen_start.asString(),
        color = AppTheme.colors.textPrimary,
        style = AppTheme.typography.bodyMedium
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ItemForeInterData(
            modifier = Modifier.weight(1f),
            textPlaceholder = R.string.new_meeting_screen_start_date.asString(),
            dataB = startDateMillis,
            interDataB = onUpdateStartDateMillis,
            trailingIcon = painterResource(R.drawable.ic_arrow),
            backgroundColor = AppTheme.colors.backgroundSecondary
        )
        ItemForeInterTime(
            modifier = Modifier.weight(1f),
            textPlaceholder = R.string.new_meeting_screen_start_time.asString(),
            timeB = startTimeMillis,
            interTimeB = onUpdateStartTimeMillis,
            trailingIcon = painterResource(R.drawable.ic_arrow),
            backgroundColor = AppTheme.colors.backgroundSecondary
        )
    }
}

@Composable
private fun EndSection(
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
        text = R.string.new_meeting_screen_end.asString(),
        color = AppTheme.colors.textPrimary,
        style = AppTheme.typography.bodyMedium
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ItemForeInterData(
            modifier = Modifier.weight(1f),
            textPlaceholder = R.string.new_meeting_screen_end_date.asString(),
            dataB = endDateMillis,
            interDataB = onUpdateEndDateMillis,
            trailingIcon = painterResource(R.drawable.ic_arrow),
            backgroundColor = AppTheme.colors.backgroundSecondary
        )
        ItemForeInterTime(
            modifier = Modifier.weight(1f),
            textPlaceholder = R.string.new_meeting_screen_end_time.asString(),
            timeB = endTimeMillis,
            interTimeB = onUpdateEndTimeMillis,
            trailingIcon = painterResource(R.drawable.ic_arrow),
            backgroundColor = AppTheme.colors.backgroundSecondary
        )
    }
}

@Composable
private fun LocationSection(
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
        text = R.string.new_meeting_screen_location.asString(),
        color = AppTheme.colors.textPrimary,
        style = AppTheme.typography.bodyMedium
    )

    ItemInterMap(
        value = markerPlace,
        onClick = onMarkerPlaceClick,
        textPlaceholder = R.string.new_meeting_screen_address.asString(),
        style = AppTheme.typography.bodyLarge,
        backgroundColor = AppTheme.colors.backgroundSecondary
    )

    Spacer(Modifier.height(16.dp))

    InputTextField(
        value = customPlace,
        onValueChange = onUpdateCustomPlace,
        placeholder = R.string.new_meeting_screen_place.asString(),
        textStyle = AppTheme.typography.bodyLarge,
        containerColor = AppTheme.colors.backgroundSecondary,
    )
}

@Composable
private fun SensesSection(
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
            text = R.string.new_meeting_screen_senses.asString(),
            color = AppTheme.colors.textPrimary,
            style = AppTheme.typography.titleMedium
        )

        if (senseTags.isNotEmpty()) {
            senseTags.forEach { sense ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedTextFieldApp(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = AppTheme.colors.backgroundSecondary,
                        value = TextFieldValue(sense.name),
                        readOnly = true,
                        onValueChange = {},
                        isEnabledBorder = false,
                        minLinesForeHeight = 2,
                        textColor = AppTheme.colors.textPrimary,
                        trailingIcon = {
                            Icon(
                                modifier = Modifier
                                    .background(
                                        color = AppTheme.colors.topIconBackground,
                                        shape = CircleShape
                                    )
                                    .clip(CircleShape)
                                    .clickableRipple { onSelectSenseTag(sense.code) }
                                    .padding(8.dp)
                                    .size(16.dp),
                                painter = painterResource(R.drawable.ic_cross),
                                contentDescription = "",
                                tint = AppTheme.colors.topIconTint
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
                text = R.string.new_meeting_screen_empty_senses.asString(),
                textAlign = TextAlign.Center,
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge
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
            tint = AppTheme.colors.pink100
        )

        Text(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.small_def_padding)),
            text = R.string.new_meeting_screen_add_sense.asString(),
            color = AppTheme.colors.pink100,
            style = AppTheme.typography.button
        )
    }
}