package ru.axas.heronic.screens.main_home.map

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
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
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.daysUntilNextDate
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.extensions.transformToRu
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.local.GlobalDada
import ru.axas.heronic.models.local.gDCurrentPosition
import ru.axas.heronic.models.local.gDSetGeo
import ru.axas.heronic.models.ui.MeetingModelUi
import ru.axas.heronic.ui.theme.AppTheme

@Composable
fun MapScreen(
    meetings: List<Meeting> = emptyList(),
    currentMeeting: Meeting? = null,
    setNewInfo: (Meeting) -> Unit = {},
    releaseInfo: () -> Unit = {},
    onBackClick: () -> Unit = {},
    token: String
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

    var chosen by rememberState { false }
    val cameraPositionState = rememberCameraPositionState()
//    var coordinates by rememberState { LatLng(45.03, 38.98) }

//    LaunchedEffect(Unit) {
//        GlobalDada.value?.currentPosition?.let { coordinates = it }
//        cameraPositionState.position = CameraPosition.fromLatLngZoom(coordinates, 16f)
//    }

    LaunchedEffect(meetings) {
        val boundsBuilder = LatLngBounds.builder()
        val coordinates = meetings.map { LatLng(it.latitude, it.longitude) }
        coordinates.forEach(boundsBuilder::include)
        val bounds = boundsBuilder.build()
        cameraPositionState.animate(update = CameraUpdateFactory.newLatLngBounds(bounds, 100))
    }

    val uiSettings by rememberState {
        MapUiSettings(
            zoomControlsEnabled = false,
            mapToolbarEnabled = false,
            myLocationButtonEnabled = false,
        )
    }

    Box(Modifier.fillMaxSize()) {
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
                                color = AppTheme.colors.pink100,
                                style = AppTheme.typography.caption2
                            )
                            Text(
                                text = R.string.map_screen_participants_count.asString(meeting.currentParticipants),
                                color = AppTheme.colors.onPink100,
                                style = AppTheme.typography.caption2
                            )
                        }
                    },
                    onClick = {
                        if (chosen) {
                            chosen = false
                            releaseInfo()
                        } else {
                            chosen = true
                            setNewInfo(meeting)
                        }
                        false
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = currentMeeting != null,
            enter = fadeIn(animationSpec = tween(300)) + scaleIn(
                initialScale = 0.8f,
                animationSpec = tween(300)
            ),
            exit = fadeOut(animationSpec = tween(300)) + scaleOut(
                targetScale = 0.8f,
                animationSpec = tween(300)
            )
        ) {
            Box(Modifier.fillMaxSize()) {
                currentMeeting?.let {
                    MeetingShortInfo(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(dimensionResource(R.dimen.default_padding)),
                        meeting = MeetingModelUi(
                            id = currentMeeting.id,
                            name = currentMeeting.name,
                            description = currentMeeting.description,
                            senseTags = currentMeeting.senseTags,
                            author = currentMeeting.author,
                            startDate = currentMeeting.startDate.transformToRu(),
                            maxParticipants = currentMeeting.maxParticipants,
                            currentParticipants = currentMeeting.currentParticipants,
                            contactParticipants = currentMeeting.contactParticipants,
                            isValidated = currentMeeting.isValidated,
                            isContribution = currentMeeting.isContribution,
                            coverUrl = currentMeeting.coverUrl,
                            promoUrl = currentMeeting.promoUrl,
                            avatarPreviewUrls = currentMeeting.avatarPreviewUrls
                        ),
                        token = token
                    )
                }
            }
        }
    }
}

// TODO убрать как отдельный компонент
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeetingShortInfo(
    modifier: Modifier = Modifier,
    meeting: MeetingModelUi,
    isMy: Boolean = false,
    isGo: Boolean = false,
    onGoClick: () -> Unit = {},
    onCardClick: () -> Unit = {},
    token: String
) {
    var isExpandDropMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
//    val meetingDays = remember {
//        val currentDateMillis = LocalDate.now().dateToMillis()
//        val meetingDateMillis = meeting.startDate.dateToMillisForMeetingCard()
//        val days = meetingDateMillis.subtractMillis(currentDateMillis)
////        logE("Card days $days check recompose")
//        return@remember days
//    }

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
                    data(meeting.coverUrl)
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
                    Text(
                        text = meeting.startDate.daysUntilNextDate().let { days ->
                            when {
                                days < 0 -> R.string.meeting_short_info_past.asString()
                                days == 0 -> R.string.meeting_short_info_today.asString()
                                days == 1 -> R.string.meeting_short_info_tomorrow.asString()
                                else -> R.plurals.meeting_short_info_days_count.asPlural(days)
                            }
                        },
//                        if (meetingDays > 1L) R.plurals.meeting_short_info_days_count.asPlural(
//                            meetingDays.toInt()
//                        )
//                        else if (meetingDays > 0L) R.string.meeting_short_info_today.asString()
//                        else R.string.meeting_short_info_past.asString(),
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
                                contentDescription = "is validated",
                                tint = AppTheme.colors.pink100
                            )
                        }
                        if (meeting.isContribution) {
                            Icon(
                                painter = R.drawable.ic_cash_dollar.asPainter(),
                                contentDescription = "is contribution",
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
                    meeting.avatarPreviewUrls.forEachIndexed { index, avatarPreviewUrl ->
                        AsyncImage(
                            modifier = Modifier
                                .zIndex(index.toFloat())
                                .offset((-8 * index).dp)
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
                                data(avatarPreviewUrl)
                            }.build(),
                            placeholder = R.drawable.ic_avatar.asPainter(),
                            error = R.drawable.ic_avatar.asPainter(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop
                        )
                    }
                    Text(
                        modifier = Modifier.offset((-8 * (meeting.avatarPreviewUrls.size - 2)).dp),
                        text = R.plurals.meeting_short_info_contacts_participants_count.asPlural(
                            meeting.contactParticipants
                        ) + R.plurals.meeting_short_info_current_participants_count.asPlural(
                            meeting.currentParticipants
                        ) + R.string.meeting_short_info_max_participants_count.asString(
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
                horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                        data(R.string.api_file.asString(meeting.author.avatarId))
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
                                painter = R.drawable.ic_horiz.asPainter(),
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