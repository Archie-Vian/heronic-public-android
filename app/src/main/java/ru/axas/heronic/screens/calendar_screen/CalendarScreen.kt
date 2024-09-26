package ru.axas.heronic.screens.calendar_screen

import android.content.ClipData
import android.content.ClipDescription
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.exoplayer.mediacodec.MediaCodecAdapter.Configuration
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import coil.compose.AsyncImagePainter.State.Empty.painter
import com.kizitonwose.calendar.compose.WeekCalendar
import com.kizitonwose.calendar.compose.weekcalendar.rememberWeekCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.WeekDay
import com.kizitonwose.calendar.core.atStartOfMonth
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.extensions.transformToRu
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.local.MyDayOfWeek
import ru.axas.heronic.screens.main_home.maps.tempMeetings
import ru.axas.heronic.ui.theme.CalendarBorderWhite
import ru.axas.heronic.ui.theme.CalendarDatePurple
import ru.axas.heronic.ui.theme.ThemeHeronic
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

class CalendarScreen(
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
        val model = hiltViewModelApp<CalendarViewModel>(navController, entry)

        val meetings by model.meetingList.collectAsState()

        CalendarContent(
            meetingsList = meetings ?: listOf(),
            onDelete = model::deleteMeeting,
            goToNew = model::goToNewMeeting
        )
    }
}


@Composable
private fun CalendarContent(
    meetingsList: List<Meeting>,
    onDelete: (String) -> Unit = {},
    goToNew: () -> Unit
){
    Week(
        meetingsList,
        onDelete = onDelete,
        goToNew = goToNew
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Preview(showBackground = true)
@Composable
private fun Week(
    meetingsList: List<Meeting> = listOf(),
    onDelete: (String) -> Unit = {},
    goToNew: () -> Unit = {}
){
    val currentDate = remember { LocalDate.now() }
    val currentMonth = remember { YearMonth.now() }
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
    var isDragStart by rememberState {false}

    val callback = remember {
        object: DragAndDropTarget{
            override fun onDrop(event: DragAndDropEvent): Boolean {
                onDelete(event.toAndroidDragEvent().clipData.getItemAt(0).text.toString() )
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
            .padding(bottom = dimensionResource(R.dimen.nav_bottom_bar_height))
            .verticalScroll(rememberScrollState())
            .background(ThemeHeronic.colors.primary),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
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
                tint = ThemeHeronic.colors.secondary
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Icon(
                        modifier = Modifier
                            .size(18.dp)
                            .clickable {
                                scope.launch {
                                    state.animateScrollToWeek(state.firstVisibleWeek.days.first().date.minusWeeks(1))
                                }
                            },
                        painter = painterResource(R.drawable.ic_arrow_long),
                        contentDescription = "",
                        tint = CalendarDatePurple
                    )

                    Text(
                        modifier = Modifier
                            .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                        text = "${state.firstVisibleWeek.days.first().date.transformToRu()} - ${state.firstVisibleWeek .days.last().date.transformToRu()}",
                        color = ThemeHeronic.colors.secondary,
                        style = ThemeHeronic.typography.titleSmall2
                    )

                    Icon(
                        modifier = Modifier
                            .rotate(180f)
                            .size(18.dp)
                            .clickable {
                                scope.launch {
                                    state.animateScrollToWeek(state.firstVisibleWeek.days.first().date.plusWeeks(1))
                                }
                            },
                        painter = painterResource(R.drawable.ic_arrow_long),
                        contentDescription = "",
                        tint = CalendarDatePurple
                    )


                }

                Row(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.small_def_padding) / 2)
                        .width(130.dp)
                        .height(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(ThemeHeronic.colors.primary)
                    ) {
                        Text(
                            modifier = Modifier
                                .align(Alignment.Center),
                            text = "Д",
                            color = ThemeHeronic.colors.onPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(ThemeHeronic.colors.secondary)
                    ) {
                        Text(
                            modifier = Modifier
                                .align(Alignment.Center),
                            text = "Н",
                            color = ThemeHeronic.colors.primary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(ThemeHeronic.colors.primary)
                    ) {
                        Text(
                            modifier = Modifier
                                .align(Alignment.Center),
                            text = "M",
                            color = ThemeHeronic.colors.onPrimary
                        )
                    }
                }
            }


            Icon(
                modifier = Modifier
                    .padding(bottom = dimensionResource(R.dimen.default_padding))
                    .size(24.dp)
                    .zIndex(if (isDragStart) 5f else 0f)
                    .dragAndDropTarget(
                        shouldStartDragAndDrop = { event ->
                            event
                                .mimeTypes()
                                .contains(ClipDescription.MIMETYPE_TEXT_PLAIN)
                        }, target = callback
                    ),
                painter = painterResource(R.drawable.ic_trashcan),
                contentDescription = "",
                tint = if (isDragStart) ThemeHeronic.colors.secondary else CalendarDatePurple
            )


        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
        ){
            Column(
                modifier = Modifier
                    .fillMaxWidth(.1f)
                    .fillMaxHeight()
                    .align(Alignment.TopStart)
                    .padding(top = dimensionResource(R.dimen.calendar_week_days_height)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (i in 2..24 step 2){
                    Text(
                        modifier = Modifier
                            .padding(top = dimensionResource(R.dimen.calendar_week_cell_height))
                            .height(dimensionResource(R.dimen.calendar_week_hour_height)),
                        text = if (i<10) "0$i" else i.toString(),
                        color = CalendarDatePurple,
                        style = ThemeHeronic.typography.caption
                    )
                }

            }

            WeekCalendar(
                modifier = Modifier
                    .fillMaxWidth(.9f)
                    .align(Alignment.TopEnd),
                state = state,
                dayContent = { CustomWeekDay(it, meetingsList = meetingsList) },
                userScrollEnabled = false
            )
        }

    }

//    if (isDragStart)
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .background(ThemeHeronic.colors.primary.copy(alpha = .5f))
//        )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BoxScope.CustomWeekDay(
    day: WeekDay,
    meetingsList: List<Meeting> = tempMeetings
){
    var offsetX by remember { mutableStateOf(0f)}
    var offsetY by remember { mutableStateOf(0f)}

    Column(
        modifier = Modifier.align(Alignment.TopCenter),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        val borderSize = dimensionResource(R.dimen.line_height)
        Column(
            modifier = Modifier
                .height(dimensionResource(R.dimen.calendar_week_days_height)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ){
            Text(
                text = day.date.dayOfMonth.toString(),
                color = CalendarDatePurple,
                style = ThemeHeronic.typography.calendarDateNumber
            )
            Text(
                text = MyDayOfWeek().getDayText(day.date.dayOfWeek.toString()),
                color = CalendarDatePurple,
                style = ThemeHeronic.typography.calendarDateName
            )
        }

        Box(
            modifier = Modifier
                .height(
                    dimensionResource(R.dimen.calendar_week_cell_height) * 12 + dimensionResource(R.dimen.calendar_week_hour_height) * 12
                )
                .fillMaxWidth()
                .drawBehind {
                    //border bottom
                    drawLine(
                        color = CalendarBorderWhite,
                        start = Offset(x = 0f, size.height - borderSize.toPx() / 2),
                        end = Offset(size.width, size.height - borderSize.toPx() / 2),
                        strokeWidth = borderSize.toPx()
                    )
                    //border top
                    drawLine(
                        color = CalendarBorderWhite,
                        start = Offset(x = 0f, y = 0f + borderSize.toPx() / 2),
                        end = Offset(size.width, 0f + borderSize.toPx() / 2),
                        strokeWidth = borderSize.toPx()
                    )
                    //border right
                    drawLine(
                        color = CalendarBorderWhite,
                        start = Offset(x = 0f + borderSize.toPx() / 2, 0f),
                        end = Offset(x = 0f + borderSize.toPx() / 2, size.height),
                        strokeWidth = borderSize.toPx()
                    )
                }
        ) {
            meetingsList
                .filter{
                    (it.startDate == day.date.transformToRu())
                }
                .forEach {
                    val meetingId = it.id
                    Column(
                        modifier = Modifier
                            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                            .padding(
                                top = dimensionResource(R.dimen.calendar_week_cell_height) * Random.nextInt(
                                    0,
                                    6
                                )
                            )
                            .dragAndDropSource {
                                detectTapGestures(
                                    onLongPress = {
                                        startTransfer(
                                            DragAndDropTransferData(
                                                ClipData.newPlainText(
                                                    "meeteng id", meetingId
                                                )
                                            )
                                        )
                                    }
                                )
                            }
                            .height(Random.nextInt(77, 122).dp)
                            .fillMaxWidth()
                            .border(
                                width = dimensionResource(R.dimen.line_height),
                                color = ThemeHeronic.colors.secondary,
                                shape = ThemeHeronic.shape.smallAll
                            )
                    ){
                        Text(
                            modifier = Modifier
                                .padding(
                                    horizontal = dimensionResource(R.dimen.line_height) * 2
                                )
                                .padding(top = dimensionResource(R.dimen.small_def_padding) / 2,)
                                .weight(1f)
                                .fillMaxWidth(),
                            text = it.name ?: "",
                            maxLines = 4,
                            color = ThemeHeronic.colors.onPrimary,
                            style = ThemeHeronic.typography.caption
                        )

                        Text(
                            modifier = Modifier
                                .padding(
                                    horizontal = dimensionResource(R.dimen.line_height) * 2
                                )
                                .padding(bottom = dimensionResource(R.dimen.small_def_padding) / 2,)
                                .fillMaxWidth(),
                            text = Random.nextInt(5, 60).toString(),
                            color = CalendarDatePurple,
                            style = ThemeHeronic.typography.caption,
                            textAlign = TextAlign.End
                        )
                    }
                }

        }
    }

}













