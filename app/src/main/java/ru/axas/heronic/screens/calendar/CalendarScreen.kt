package ru.axas.heronic.screens.calendar

import android.content.ClipData
import android.content.ClipDescription
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.kizitonwose.calendar.compose.WeekCalendar
import com.kizitonwose.calendar.compose.weekcalendar.rememberWeekCalendarState
import com.kizitonwose.calendar.core.WeekDay
import com.kizitonwose.calendar.core.atStartOfMonth
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.DialogYesOrNo
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.getMinutesFromDateTime
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.extensions.transformToRu
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.api.Author
import ru.axas.heronic.models.api.CalendarMeeting
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.MeetingDetails
import ru.axas.heronic.models.local.MyDayOfWeek
import ru.axas.heronic.screens.main_home.map.MeetingShortInfo
import ru.axas.heronic.ui.theme.ThemeHeronic
import java.time.LocalDate
import java.time.YearMonth

class CalendarScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<CalendarViewModel>(navController, entry)
        val viewState by viewModel.viewState.collectAsState()

        CalendarContent(
            meetings = viewState.meetings,
            currentMeeting = viewState.currentMeeting,
            onDelete = viewModel::leaveMeeting,
            goToNew = viewModel::goToNewMeeting,
            onMeetingClick = viewModel::getMeetingDetails,
            onMeetingClose = viewModel::closeMeetingDetails
        )

        LaunchedEffect(key1 = Unit) {
            viewModel.getMeetings()
        }
    }
}

@Composable
private fun CalendarContent(
    meetings: List<CalendarMeeting>,
    currentMeeting: MeetingDetails?,
    onDelete: (String) -> Unit,
    goToNew: () -> Unit,
    onMeetingClick: (String) -> Unit,
    onMeetingClose: () -> Unit
) {
    Week(
        meetings = meetings,
        currentMeeting = currentMeeting,
        onDelete = onDelete,
        goToNew = goToNew,
        onMeetingClick = onMeetingClick,
        onMeetingClose = onMeetingClose
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Week(
    meetings: List<CalendarMeeting>,
    currentMeeting: MeetingDetails?,
    onDelete: (String) -> Unit,
    goToNew: () -> Unit,
    onMeetingClick: (String) -> Unit,
    onMeetingClose: () -> Unit
) {
    val currentDate = remember { LocalDate.now() }
    val currentMonth = remember { YearMonth.now() }
//    val startOfWeek = remember {
//        currentDate.minusDays((currentDate.dayOfWeek.value - DayOfWeek.MONDAY.value).toLong())
//    }
//    val endOfOneDay = remember { startOfWeek }
//    val endOfThreeDays = remember { startOfWeek.plusDays(2) }
//    val endOfWeek = remember { startOfWeek.plusDays(6) }
    val startDate = remember { currentMonth.minusMonths(100).atStartOfMonth() } // Adjust as needed
    val endDate = remember { currentMonth.plusMonths(100).atEndOfMonth() } // Adjust as needed
    val firstDayOfWeek = remember { firstDayOfWeekFromLocale() } // Available from the library

    val state = rememberWeekCalendarState(
        startDate = startDate,
        endDate = endDate,
        firstVisibleWeekDate = currentDate,
        firstDayOfWeek = firstDayOfWeek
    )

    val scope = rememberCoroutineScope()
    var isDragStart by rememberState { false }
    var meetingIdForDelete by rememberState<String?> { null }
    var currentTab by rememberState { 3 }

    val callback = remember {
        object : DragAndDropTarget {
            override fun onDrop(event: DragAndDropEvent): Boolean {
                meetingIdForDelete =
                    event.toAndroidDragEvent().clipData.getItemAt(0).text.toString()
                isDragStart = false
                return true
            }

            override fun onStarted(event: DragAndDropEvent) {
                super.onStarted(event)
                isDragStart = true
            }

            override fun onEnded(event: DragAndDropEvent) {
                super.onEnded(event)
                isDragStart = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .background(ThemeHeronic.colors.backgroundPrimary),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.small_def_padding))
                .padding(top = dimensionResource(R.dimen.default_padding))
                .height(50.dp)
                .fillMaxWidth(.9f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                modifier = Modifier
                    .padding(bottom = dimensionResource(R.dimen.default_padding))
                    .size(25.dp)
                    .clickable(onClick = goToNew),
                painter = painterResource(R.drawable.ic_new_meeting),
                contentDescription = "",
                tint = ThemeHeronic.colors.pink100
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.default_padding)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier
                            .size(18.dp)
                            .clickable {
                                scope.launch {
                                    state.animateScrollToWeek(
                                        state.firstVisibleWeek.days.first().date.minusWeeks(
                                            1
                                        )
                                    )
                                }
                            },
                        painter = painterResource(R.drawable.ic_arrow_long),
                        contentDescription = "",
                        tint = ThemeHeronic.colors.purple
                    )

                    Text(
                        modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.default_padding)),
                        text = "${state.firstVisibleWeek.days.first().date.transformToRu()} - ${state.firstVisibleWeek.days.last().date.transformToRu()}",
                        color = ThemeHeronic.colors.pink100,
                        style = ThemeHeronic.typography.titleSmall2
                    )

                    Icon(
                        modifier = Modifier
                            .rotate(180f)
                            .size(18.dp)
                            .clickable {
                                scope.launch {
                                    state.animateScrollToWeek(
                                        state.firstVisibleWeek.days.first().date.plusWeeks(
                                            1
                                        )
                                    )
                                }
                            },
                        painter = painterResource(R.drawable.ic_arrow_long),
                        contentDescription = "",
                        tint = ThemeHeronic.colors.purple
                    )
                }

                Row(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.small_def_padding) / 2)
                        .width(142.dp)
                        .height(24.dp)
                ) {
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (currentTab == 1) ThemeHeronic.colors.pink100
                                else ThemeHeronic.colors.backgroundSecondary
                            )
                            .clickableNoRipple { currentTab = 1 },
                        text = R.string.calendar_screen_tab_1.asString(),
                        textAlign = TextAlign.Center,
                        color = if (currentTab == 1) ThemeHeronic.colors.onPink100
                        else ThemeHeronic.colors.textPrimary
                    )

                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (currentTab == 2) ThemeHeronic.colors.pink100
                                else ThemeHeronic.colors.backgroundSecondary
                            )
                            .clickableNoRipple { currentTab = 2 },
                        text = R.string.calendar_screen_tab_2.asString(),
                        textAlign = TextAlign.Center,
                        color = if (currentTab == 1) ThemeHeronic.colors.onPink100
                        else ThemeHeronic.colors.textPrimary
                    )

                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (currentTab == 3) ThemeHeronic.colors.pink100
                                else ThemeHeronic.colors.backgroundSecondary
                            )
                            .clickableNoRipple { currentTab = 3 },
                        text = R.string.calendar_screen_tab_3.asString(),
                        textAlign = TextAlign.Center,
                        color = if (currentTab == 1) ThemeHeronic.colors.onPink100
                        else ThemeHeronic.colors.textPrimary
                    )
                }
            }

            Icon(
                modifier = Modifier
                    .padding(bottom = dimensionResource(R.dimen.default_padding))
                    .size(24.dp),
                painter = painterResource(R.drawable.ic_trashcan),
                contentDescription = "",
                tint = if (isDragStart) ThemeHeronic.colors.pink100 else ThemeHeronic.colors.purple
            )
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(.1f)
                    .fillMaxHeight()
                    .align(Alignment.TopStart)
                    .padding(top = dimensionResource(R.dimen.calendar_week_days_height)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (i in 2..24 step 2) {
                    Text(
                        modifier = Modifier
                            .padding(top = dimensionResource(R.dimen.calendar_week_cell_height))
                            .height(dimensionResource(R.dimen.calendar_week_hour_height)),
                        text = if (i < 10) "0$i" else i.toString(),
                        color = ThemeHeronic.colors.purple,
                        style = ThemeHeronic.typography.caption
                    )
                }
            }

            WeekCalendar(
                modifier = Modifier
                    .fillMaxWidth(.9f)
                    .align(Alignment.TopEnd),
                state = state,
                dayContent = { day ->
                    CustomWeekDay(
                        day = day,
                        meetings = meetings,
                        onMeetingClick = onMeetingClick
                    )
                },
                userScrollEnabled = false
            )
        }
    }

    // Затемняем фон при перетаскивании
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeHeronic.colors.backgroundPrimary.copy(alpha = .5f))
            .zIndex(if (isDragStart) 0f else -1f),
        contentAlignment = Alignment.TopCenter
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.small_def_padding))
                .padding(top = dimensionResource(R.dimen.default_padding))
                .height(50.dp)
                .fillMaxWidth(.9f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .padding(bottom = dimensionResource(R.dimen.default_padding))
                    .size(25.dp),
            )

            Spacer(Modifier.weight(1f))

            Icon(
                modifier = Modifier
                    .padding(bottom = dimensionResource(R.dimen.default_padding))
                    .size(24.dp)
                    .dragAndDropTarget(
                        shouldStartDragAndDrop = { event ->
                            event
                                .mimeTypes()
                                .contains(ClipDescription.MIMETYPE_TEXT_PLAIN)
                        },
                        target = callback
                    ),
                painter = painterResource(R.drawable.ic_trashcan),
                contentDescription = "",
                tint = ThemeHeronic.colors.pink100
            )
        }
    }

    meetingIdForDelete?.let { meetingId ->
        DialogYesOrNo(
            title = R.string.calendar_screen_dialog.asString(),
            onYesClick = {
                onDelete(meetingId)
                meetingIdForDelete = null
            },
            onNoClick = { meetingIdForDelete = null }
        )
    }

    // TODO - костыль, заменить параметр meeting на карточке на конкретные данные
//        Popup(
//            onDismissRequest = onMeetingClose,
//            properties = PopupProperties(
//                usePlatformDefaultWidth = false,
//                focusable = true,
//                excludeFromSystemGesture = false
//            ),
//            alignment = Alignment.BottomCenter
//        ) {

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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ThemeHeronic.colors.backgroundPrimary.copy(0.5f))
                .clickableNoRipple(onClick = onMeetingClose)
        ) {
            currentMeeting?.let {
                MeetingShortInfo(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.default_padding))
                        .align(Alignment.BottomCenter)
                        .clickable(null, null) {},
                    meeting = Meeting(
                        id = currentMeeting.id,
                        name = currentMeeting.name,
                        description = currentMeeting.description,
                        senseTags = currentMeeting.senseTags,
                        author = Author("", "", "", "", ""),
                        startDate = currentMeeting.startDate.transformToRu(),
                        maxParticipants = 0,
                        currentParticipants = 0,
                        contactParticipants = 0,
                        latitude = currentMeeting.latitude,
                        longitude = currentMeeting.longitude,
                        coverId = currentMeeting.coverUrl.split('/').last(),
                        promoUrl = ""
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BoxScope.CustomWeekDay(
    day: WeekDay,
    meetings: List<CalendarMeeting>,
    onMeetingClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.align(Alignment.TopCenter),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val borderSize = dimensionResource(R.dimen.line_height)
        Column(
            modifier = Modifier.height(dimensionResource(R.dimen.calendar_week_days_height)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day.date.dayOfMonth.toString(),
                color = ThemeHeronic.colors.purple,
                style = ThemeHeronic.typography.calendarDateNumber
            )
            Text(
                text = MyDayOfWeek().getDayText(day.date.dayOfWeek.toString()),
                color = ThemeHeronic.colors.purple,
                style = ThemeHeronic.typography.calendarDateName
            )
        }

        val drawLineColor = ThemeHeronic.colors.backgroundSecondary
        Box(
            modifier = Modifier
                .height(
                    dimensionResource(R.dimen.calendar_week_cell_height) * 12 + dimensionResource(R.dimen.calendar_week_hour_height) * 12
                )
                .fillMaxWidth()
                .drawBehind {
                    // horizontal borders
                    (0..24 step 2).forEach { i ->
                        drawLine(
                            color = drawLineColor,
                            start = Offset(
                                x = 0f,
                                y = (i * size.height / 24.dp.toPx()).dp.toPx() - borderSize.toPx() / 2
                            ),
                            end = Offset(
                                x = size.width,
                                y = (i * size.height / 24.dp.toPx()).dp.toPx() - borderSize.toPx() / 2
                            ),
                            strokeWidth = borderSize.toPx()
                        )
                    }

                    // vertical border
                    drawLine(
                        color = drawLineColor,
                        start = Offset(x = 0f + borderSize.toPx() / 2, y = 0f),
                        end = Offset(x = 0f + borderSize.toPx() / 2, y = size.height),
                        strokeWidth = borderSize.toPx()
                    )
                }
        ) {
            meetings
                .filter { (it.startDate.substringBefore(' ') == day.date.transformToRu()) }
                .sortedBy { meeting -> meeting.startDate.getMinutesFromDateTime() }
                .forEachIndexed { index, meeting ->
                    // top padding for card - (this / 2).dp
                    val minutesFromStartDate = meeting.startDate.getMinutesFromDateTime()
                    // height for card - (this / 2).dp
                    val differenceMinutesBetweenEndAndStartDate =
                        meeting.endDate.getMinutesFromDateTime() - minutesFromStartDate

                    Column(
                        modifier = Modifier
                            .padding(top = (minutesFromStartDate / 2).dp)
                            .padding(1.dp)
                            .dragAndDropSource {
                                detectTapGestures(
                                    onLongPress = { offset ->
                                        startTransfer(
                                            DragAndDropTransferData(
                                                ClipData.newPlainText(
                                                    "meeting id", meeting.id
                                                ),
                                                localState = offset
                                            )
                                        )
                                    },
                                    onTap = {
                                        onMeetingClick(meeting.id)
                                    }
                                )
                            }
                            .height((differenceMinutesBetweenEndAndStartDate / 2).run {
                                if (this < 60) 60.dp else this.dp
                            })
                            .fillMaxWidth()
                            .clip(ThemeHeronic.shape.smallAll)
                            .background(ThemeHeronic.colors.backgroundSecondary)
                            .border(
                                width = dimensionResource(R.dimen.line_height),
                                color = ThemeHeronic.colors.pink100,
                                shape = ThemeHeronic.shape.smallAll
                            )
                            .zIndex(index.toFloat())
                    ) {
                        Text(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .padding(top = 4.dp)
                                .weight(1f)
                                .fillMaxWidth(),
                            text = meeting.name,
                            color = ThemeHeronic.colors.textPrimary,
                            style = ThemeHeronic.typography.caption,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .padding(bottom = 4.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(
                                modifier = Modifier.size(12.dp),
                                painter = painterResource(R.drawable.ic_person),
                                contentDescription = null,
                                tint = ThemeHeronic.colors.pink100
                            )
                            Text(
                                text = meeting.currentParticipants.toString(),
                                color = ThemeHeronic.colors.purple,
                                style = ThemeHeronic.typography.caption
                            )
                        }
                    }
                }
        }
    }
}