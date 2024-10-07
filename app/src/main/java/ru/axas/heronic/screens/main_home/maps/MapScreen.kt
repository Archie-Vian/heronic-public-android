package ru.axas.heronic.screens.main_home.maps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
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
import ru.axas.heronic.base.compose_items.DropMenuProfileMy
import ru.axas.heronic.base.compose_items.utils.PermissionsModule
import ru.axas.heronic.base.compose_items.utils.bitmapDescriptorFromVector
import ru.axas.heronic.base.compose_items.utils.getLocationDevice
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.models.api.Author
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.TagWhenSearch
import ru.axas.heronic.models.local.GlobalDada
import ru.axas.heronic.models.local.gDCurrentPosition
import ru.axas.heronic.models.local.gDSetGeo
import ru.axas.heronic.ui.theme.ThemeHeronic


@Preview
@Composable
fun MapScreen(
    meetingsList: List<Meeting> = tempMeetings,
    currentMeeting: Meeting? = null,
    setNewInfo: (Meeting) -> Unit = {},
    releaseInfo: () -> Unit = {}
) {
    val context = LocalContext.current

    PermissionsModule.SetLocation(
        address = { address ->
            gDSetGeo(address)
        }
    ).let {
        getLocationDevice(context = context, localGeo = {
            gDCurrentPosition(LatLng(it.first, it.second))
        })
    }

    var isChoosed by rememberState { false }

    var coordinates by remember { mutableStateOf(LatLng(45.03, 38.98)) }
    val cameraPositionState = rememberCameraPositionState()

    LaunchedEffect(key1 = Unit) {
        GlobalDada.value?.currentPosition?.let { coordinates = it }
        cameraPositionState.position = CameraPosition.fromLatLngZoom(coordinates, 16f)
    }

    val uiSettings by remember {
        mutableStateOf(
            MapUiSettings(
                zoomControlsEnabled = false,
                mapToolbarEnabled = false,
                myLocationButtonEnabled = false,
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            cameraPositionState = cameraPositionState,
            uiSettings = uiSettings
        ) {
            meetingsList.forEach { meeting ->
                if (meeting.latitude != null && meeting.longitude != null) {
                    val markerState = rememberMarkerState(
                        null,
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
                                modifier = Modifier
                                    .background(Color.Transparent),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = ("@" + meeting.author?.nickname) ?: "",
                                    color = ThemeHeronic.colors.primary,
                                    style = ThemeHeronic.typography.caption2
                                )
                                Text(
                                    text = meeting.description ?: "",
                                    color = ThemeHeronic.colors.primary,
                                    style = ThemeHeronic.typography.caption2
                                )
                            }
                        },
                        onClick = {
                            if (isChoosed) {
                                isChoosed = false
                                releaseInfo()
                            } else {
                                isChoosed = true
                                setNewInfo(meeting)
                            }
                            false
                        }
                    )
                }
            }
        }

        if (currentMeeting != null) {
            MeetingShortInfo(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(dimensionResource(R.dimen.default_padding)),
                meeting = currentMeeting
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeetingShortInfo(
    modifier: Modifier = Modifier,
    meeting: Meeting = tempMeetings.first()
) {
    val avatarPainter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(meeting.author?.avatarImageId ?: R.drawable.ic_avatar)
            .crossfade(true)
            .build()
    )

    var isExpandDropMenu by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .height(dimensionResource(R.dimen.meeting_short_info_height))
            .fillMaxWidth()
            .clip(ThemeHeronic.shape.mediumAll)
            .background(ThemeHeronic.colors.primary)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(.35f)
                    .paint(
                        painterResource(R.drawable.dota_temp),
                        contentScale = ContentScale.FillBounds
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    //Заменить потом на нормальный подсчёт времени
                    Text(
                        text = stringResource(R.string.meet_short_info_time, "12"),
                        color = ThemeHeronic.colors.captionRed,
                        style = ThemeHeronic.typography.caption
                    )

                    Row(
                        modifier = Modifier.padding(end = dimensionResource(R.dimen.small_def_padding)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.small_def_padding)),
                            painter = painterResource(R.drawable.ic_eye),
                            contentDescription = "don't know",
                            tint = ThemeHeronic.colors.secondary
                        )

                        Icon(
                            painter = painterResource(R.drawable.ic_cash_dollar),
                            contentDescription = "cash",
                            tint = ThemeHeronic.colors.secondary
                        )
                    }
                }

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
                    text = meeting.name ?: "",
                    color = ThemeHeronic.colors.onPrimary,
                    style = ThemeHeronic.typography.titleMedium
                )

                //Добавить линку на тэг когда будет понятно куда направлять
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    meeting.senseTags?.forEach { tag ->
                        Text(
                            modifier = Modifier
                                .background(
                                    color = ThemeHeronic.colors.notificationsBackground,
                                    shape = CircleShape
                                )
                                .padding(
                                    vertical = 4.dp,
                                    horizontal = 12.dp
                                ),
                            text = tag.name ?: "null", // Имя тега не должно быть null
                            color = ThemeHeronic.colors.onPrimary,
                            style = ThemeHeronic.typography.caption,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                //Добавить аватарки участников, когда их можно будет получать
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = dimensionResource(R.dimen.small_def_padding)),
                ) {
                    Text(
                        text = stringResource(
                            R.string.meet_short_info_participants,
                            meeting.currentParticipants ?: "",
                            meeting.maxParticipants ?: ""
                        ),
                        color = ThemeHeronic.colors.onPrimary.copy(alpha = .5f),
                        style = ThemeHeronic.typography.caption
                    )
                }

                ButtonApp(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.meet_short_info_button_height)),
                    text = stringResource(R.string.button_i_will_go),
                    contentColor = ThemeHeronic.colors.secondary,
                    backgroundColor = ThemeHeronic.colors.secondary.copy(alpha = .15f),
                    onClick = { /*TODO*/ }
                )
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
                    .clip(ThemeHeronic.shape.largeAll)
                    .background(ThemeHeronic.colors.onPrimary.copy(alpha = .4f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.small_def_padding) / 2)
                        .padding(start = dimensionResource(R.dimen.small_def_padding))
                        .clip(CircleShape)
                        .clickableRipple { }
                        .background(color = ThemeHeronic.colors.secondary.copy(alpha = .4f))
                ) {
                    Box(
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.meet_short_info_avatar_size))
                            .paint(
                                painter = avatarPainter,
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(ThemeHeronic.colors.secondary)
                            )
                    )
                }
                Text(
                    modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.small_def_padding)),
                    text = meeting.author?.nickname ?: "",
                    color = ThemeHeronic.colors.primary,
                    style = ThemeHeronic.typography.caption
                )
            }

            DropMenuDeleteActivity(
                modifier = Modifier.clip(ThemeHeronic.shape.mediumAll),
                expanded = isExpandDropMenu,
                onDismiss = { isExpandDropMenu = false },
                onDelete = { /* TODO */ },
                content = {
                    FilledTonalIconButton(
                        modifier = Modifier.size(dimensionResource(R.dimen.profile_top_panel_button_size)),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = ThemeHeronic.colors.onPrimary.copy(.4f),
                            contentColor = ThemeHeronic.colors.primary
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

val tempMeetings: List<Meeting> = listOf(
    Meeting(
        id = "1",
        name = "Куку",
        description = "Описание",
        author = Author("1", name = "Alex", "Gooool", nickname = "Golovach Lena"),
        latitude = 60.064258,
        longitude = 30.465577,
        currentParticipants = 3,
        maxParticipants = 25,
        senseTags = listOf(
            TagWhenSearch(
                code = "qwe",
                name = "Пупупу",
                highlighted = false
            ),
            TagWhenSearch(
                code = "wer",
                name = "Тутуту",
                highlighted = false
            ),
            TagWhenSearch(
                code = "ert",
                name = "Лалала",
                highlighted = false
            )
        ),
        startDate = "23.09.2024",
        opennessType = "OPEN"
    ),
    Meeting(
        id = "2",
        name = "dsoa[oifhdfoidhfaoihfoishdfoid",
        description = "Описание",
        author = Author("1", name = "Alex", "Gooool", nickname = "Golovach Lena"),
        latitude = 60.064258,
        longitude = 30.465577,
        currentParticipants = 3,
        maxParticipants = 25,
        senseTags = listOf(
            TagWhenSearch(
                code = "qwe",
                name = "Пупупу",
                highlighted = false
            ),
            TagWhenSearch(
                code = "wer",
                name = "Тутуту",
                highlighted = false
            ),
            TagWhenSearch(
                code = "ert",
                name = "Лалала",
                highlighted = false
            )
        ),
        startDate = "26.09.2024",
        opennessType = "OPEN"
    )
)
