package ru.axas.heronic.screens.main_home.map

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerInfoWindow
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.DropMenuDeleteActivity
import ru.axas.heronic.base.compose_items.utils.PermissionsModule
import ru.axas.heronic.base.compose_items.utils.bitmapDescriptorFromVector
import ru.axas.heronic.base.compose_items.utils.getLocationDevice
import ru.axas.heronic.base.extensions.asPainter
import ru.axas.heronic.base.extensions.asPlural
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.dateToMillis
import ru.axas.heronic.base.extensions.dateToMillisForMeetingCard
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.extensions.subtractMillis
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.local.GlobalDada
import ru.axas.heronic.models.local.gDCurrentPosition
import ru.axas.heronic.models.local.gDSetGeo
import ru.axas.heronic.ui.theme.AppTheme
import java.time.LocalDate

@Composable
fun MapScreen(
    meetings: List<Meeting> = emptyList(),
    currentMeeting: Meeting? = null,
    setNewInfo: (Meeting) -> Unit = {},
    releaseInfo: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current

    BackHandler(onBack = onBackClick)

    PermissionsModule.SetLocation(
        address = { address ->
            gDSetGeo(address)
        }
    ).let {
        getLocationDevice(
            context = context,
            localGeo = { gDCurrentPosition(LatLng(it.first, it.second)) }
        )
    }

    var choosen by rememberState { false }

    var coordinates by remember { mutableStateOf(LatLng(45.03, 38.98)) }
    val cameraPositionState = rememberCameraPositionState()

    LaunchedEffect(Unit) {
        GlobalDada.value?.currentPosition?.let { coordinates = it }
        cameraPositionState.position = CameraPosition.fromLatLngZoom(coordinates, 16f)
    }

    val uiSettings by rememberState {
        MapUiSettings(
            zoomControlsEnabled = false,
            mapToolbarEnabled = false,
            myLocationButtonEnabled = false,
        )
    }

    if (meetings.isEmpty()) {
        Box(
            modifier = Modifier
                .background(AppTheme.colors.backgroundPrimary)
                .statusBarsPadding()
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(0.8f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxWidth(),
                    model = R.drawable.heronic_not_found,
                    contentDescription = null,
                    contentScale = ContentScale.FillWidth
                )
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = R.string.video_screen_meetings_not_found_1.asString(),
                    color = AppTheme.colors.textSecondary,
                    style = AppTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = R.string.video_screen_meetings_not_found_2.asString(),
                    color = AppTheme.colors.textSecondary,
                    style = AppTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                cameraPositionState = cameraPositionState,
                uiSettings = uiSettings
            ) {
                meetings.forEach { meeting ->
                    val markerState = rememberMarkerState(
                        key = null,
                        position = LatLng(meeting.latitude, meeting.longitude)
                    )
                    MarkerInfoWindow(
                        state = markerState,
                        icon = if (currentMeeting == meeting)
                            bitmapDescriptorFromVector(context, R.drawable.ic_marker, 1.5)
                        else
                            bitmapDescriptorFromVector(context, R.drawable.ic_marker),
                        infoWindowAnchor = Offset(0.5f, 1.5f),
                        content = {
                            Column(
                                modifier = Modifier.background(Color.Transparent),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = ("@" + meeting.author.nickname),
                                    color = AppTheme.colors.backgroundPrimary,
                                    style = AppTheme.typography.caption2
                                )
                                Text(
                                    text = meeting.description,
                                    color = AppTheme.colors.backgroundPrimary,
                                    style = AppTheme.typography.caption2
                                )
                            }
                        },
                        onClick = {
                            if (choosen) {
                                choosen = false
                                releaseInfo()
                            } else {
                                choosen = true
                                setNewInfo(meeting)
                            }
                            false
                        }
                    )
                }
            }

            if (currentMeeting != null) {
                MeetingShortInfo(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(dimensionResource(R.dimen.default_padding)),
                    meeting = currentMeeting,
                    token = "" // TODO
                )
            }
        }
    }
}

// TODO убрать как отдельный компонент
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeetingShortInfo(
    modifier: Modifier = Modifier,
    meeting: Meeting,
    isMy: Boolean = false,
    isGo: Boolean = false,
    onGoClick: () -> Unit = {},
    onCardClick: () -> Unit = {},
    token: String
) {
    var isExpandDropMenu by remember { mutableStateOf(false) }
    val meetingDays = remember {
        val currentDateMillis = LocalDate.now().dateToMillis()
        val meetingDateMillis = meeting.startDate.dateToMillisForMeetingCard()
        val days = meetingDateMillis.subtractMillis(currentDateMillis)
//        logE("Card days $days check recompose")
        return@remember days
    }

    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppTheme.shape.mediumAll)
            .background(AppTheme.colors.backgroundSecondary)
            .clickableRipple(onCardClick)
    ) {
        Column {
            AsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp),
                model = ImageRequest.Builder(context).apply {
                    crossfade(true)
                    addHeader(
                        "Authorization",
                        "Bearer $token"
                    )
                    data(R.string.api_file.asString(meeting.coverId))
                }.build(),
                placeholder = R.drawable.placeholder.asPainter(),
                error = R.drawable.placeholder.asPainter(),
                contentDescription = null,
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // TODO - вот здесь разница между endDate и startDate
                    Text(
                        text = if (meetingDays > 1L) R.plurals.meeting_short_info_days_count.asPlural(
                            meetingDays.toInt()
                        )
                        else if (meetingDays > 0L) R.string.meeting_short_info_today.asString()
                        else R.string.meeting_short_info_past.asString(),
                        color = AppTheme.colors.pink100,
                        style = AppTheme.typography.caption
                    )

                    Row(
                        modifier = Modifier.padding(end = dimensionResource(R.dimen.small_def_padding)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (meeting.isValidated) {
                            Icon(
                                painter = R.drawable.ic_eye.asPainter(),
                                contentDescription = "don't know",
                                tint = AppTheme.colors.pink100
                            )
                        }
                        if (meeting.isContribution) {
                            Icon(
                                painter = R.drawable.ic_cash_dollar.asPainter(),
                                contentDescription = "cash",
                                tint = AppTheme.colors.pink100
                            )
                        }
                    }
                }

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
                    text = meeting.name,
                    color = AppTheme.colors.textPrimary,
                    style = AppTheme.typography.titleMedium
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    meeting.senseTags.forEach { tag ->
                        Text(
                            modifier = Modifier
                                .background(
                                    color = AppTheme.colors.backgroundTertiary,
                                    shape = CircleShape
                                )
                                .padding(
                                    vertical = 4.dp,
                                    horizontal = 12.dp
                                ),
                            text = tag.name,
                            color = AppTheme.colors.textPrimary,
                            style = AppTheme.typography.caption,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(top = 16.dp),
                    color = AppTheme.colors.backgroundTertiary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // TODO - добавить forEach для участников и аватарки
                    AsyncImage(
                        modifier = Modifier
                            .zIndex(2f)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(AppTheme.colors.pink100)
                            .border(1.dp, AppTheme.colors.backgroundTertiary, CircleShape),
                        model = ImageRequest.Builder(context).apply {
                            crossfade(true)
                            addHeader(
                                "Authorization",
                                "Bearer $token"
                            )
                            data("http://api.heronic.io/api/file/${meeting.author.avatarId}")
                        }.build(),
                        placeholder = R.drawable.ic_avatar.asPainter(),
                        error = R.drawable.ic_avatar.asPainter(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop
                    )
                    Image(
                        modifier = Modifier
                            .zIndex(1f)
                            .offset((-8).dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color.Green)
                            .border(1.dp, AppTheme.colors.backgroundTertiary, CircleShape),
                        painter = painterResource(R.drawable.ic_photo),
                        contentDescription = null,
                        contentScale = ContentScale.Crop
                    )
                    Image(
                        modifier = Modifier
                            .zIndex(0f)
                            .offset((-16).dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color.Blue)
                            .border(1.dp, AppTheme.colors.backgroundTertiary, CircleShape),
                        painter = painterResource(R.drawable.ic_settings),
                        contentDescription = null,
                        contentScale = ContentScale.Crop
                    )
                    // TODO - друзей и человек
                    Text(
                        modifier = Modifier.offset((-8).dp),
                        text = R.string.meeting_short_info_members.asString(
                            meeting.currentParticipants,
                            meeting.maxParticipants
                        ),
                        color = AppTheme.colors.textSecondary,
                        style = AppTheme.typography.caption
                    )
                }

                if (!isMy) {
                    ButtonApp(
                        modifier = Modifier.fillMaxWidth(),
                        text = if (isGo) R.string.meeting_short_info_not_go.asString()
                        else R.string.meeting_short_info_go.asString(),
                        contentColor = if (isGo) AppTheme.colors.onPink20
                        else AppTheme.colors.onPink100,
                        backgroundColor = if (isGo) AppTheme.colors.pink20
                        else AppTheme.colors.pink100,
                        contentPadding = PaddingValues(vertical = 12.dp),
                        onClick = onGoClick
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(AppTheme.shape.largeAll)
                    .background(AppTheme.colors.topIconBackground)
                    .clickableRipple { } // TODO
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(color = AppTheme.colors.pink20),
                    model = ImageRequest.Builder(context).apply {
                        crossfade(true)
                        addHeader(
                            "Authorization",
                            "Bearer $token"
                        )
                        data(R.string.api_file.asString(meeting.coverId))
                    }.build(),
                    placeholder = R.drawable.ic_avatar.asPainter(),
                    error = R.drawable.ic_avatar.asPainter(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = "@${meeting.author.nickname}",
                    color = AppTheme.colors.pink100,
                    style = AppTheme.typography.caption
                )
            }

            if (isMy) {
                DropMenuDeleteActivity(
                    modifier = Modifier.clip(AppTheme.shape.mediumAll),
                    expanded = isExpandDropMenu,
                    onDismiss = { isExpandDropMenu = false },
                    onDelete = { }, // TODO
                    content = {
                        FilledTonalIconButton(
                            modifier = Modifier.size(dimensionResource(R.dimen.profile_top_panel_button_size)),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = AppTheme.colors.topIconBackground,
                                contentColor = AppTheme.colors.topIconTint
                            ),
                            onClick = { isExpandDropMenu = !isExpandDropMenu }
                        ) {
                            Icon(
                                modifier = Modifier.size(dimensionResource(R.dimen.profile_plus_size)),
                                painter = painterResource(R.drawable.ic_horiz),
                                contentDescription = ""
                            )
                        }
                    }
                )
            }
        }
    }
}

//val tempMeetings: List<Meeting> = listOf(
//    Meeting(
//        id = "1",
//        name = "Всем приветик",
//        description = "Описание",
//        author = Author(
//            id = "1",
//            fullName = "Alex",
//            status = "Gooool",
//            nickname = "Alex228",
//            avatarId = ""
//        ),
//        latitude = 60.064258,
//        longitude = 30.467577,
//        currentParticipants = 3,
//        maxParticipants = 25,
//        contactParticipants = 0,
//        senseTags = listOf(
//            Sense(
//                code = "qwe",
//                name = "всем",
//            ),
//            Sense(
//                code = "wer",
//                name = "привет",
//            ),
//            Sense(
//                code = "ert",
//                name = "ранетки",
//            )
//        ),
//        startDate = "23.09.2024",
//        coverId = "",
//        promoUrl = ""
//    ),
//    Meeting(
//        id = "2",
//        name = "Катаем в дотку",
//        description = "Описание",
//        author = Author(
//            id = "1",
//            fullName = "Alex",
//            status = "Gooool",
//            nickname = "SteLeNa",
//            avatarId = ""
//        ),
//        latitude = 60.064258,
//        longitude = 30.465577,
//        currentParticipants = 3,
//        maxParticipants = 25,
//        contactParticipants = 0,
//        senseTags = listOf(
//            Sense(
//                code = "qwe",
//                name = "dota",
//            ),
//            Sense(
//                code = "wer",
//                name = "game",
//            ),
//            Sense(
//                code = "ert",
//                name = "FreeDurov",
//            )
//        ),
//        startDate = "26.09.2024",
//        coverId = "",
//        promoUrl = ""
//    )
//)