package ru.axas.heronic.screens.calendar_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.mediacodec.MediaCodecAdapter.Configuration
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.kizitonwose.calendar.compose.WeekCalendar
import com.kizitonwose.calendar.compose.weekcalendar.rememberWeekCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.WeekDay
import com.kizitonwose.calendar.core.atStartOfMonth
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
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

        CalendarContent()
    }
}


@Composable
private fun CalendarContent(

){
    Week()
}

@Preview(showBackground = true)
@Composable
private fun Week(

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

    val cellheight: Dp = 45.dp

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
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
                .padding(top = dimensionResource(R.dimen.default_padding))
                .height(50.dp)
                .fillMaxWidth(.9f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                modifier = Modifier
                    .padding(bottom = dimensionResource(R.dimen.small_def_padding))
                    .size(23.dp),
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
                            .size(18.dp),
                        painter = painterResource(R.drawable.ic_arrow_long),
                        contentDescription = "",
                        tint = CalendarDatePurple
                    )

                    Text(
                        modifier = Modifier
                            .padding(horizontal = dimensionResource(R.dimen.default_padding)*2),
                        text = "${state.firstVisibleWeek.days.first().date.transformToRu()} - ${state.firstVisibleWeek .days.last().date.transformToRu()}",
                        color = ThemeHeronic.colors.secondary,
                        style = ThemeHeronic.typography.titleSmall2
                    )

                    Icon(
                        modifier = Modifier
                            .rotate(180f)
                            .size(18.dp),
                        painter = painterResource(R.drawable.ic_arrow_long),
                        contentDescription = "",
                        tint = CalendarDatePurple
                    )


                }

                Row(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.small_def_padding)/2)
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
                    .padding(bottom = dimensionResource(R.dimen.small_def_padding))
                    .size(19.dp),
                painter = painterResource(R.drawable.ic_trashcan),
                contentDescription = "",
                tint = CalendarDatePurple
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
                dayContent = { CustomWeekDay(it) },
                userScrollEnabled = false
            )
        }

    }
}

@Composable
private fun BoxScope.CustomWeekDay(
    day: WeekDay,
    meetingsList: List<Meeting> = tempMeetings
){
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
                .filter{it.startDate?.substring(0,2) == day.date.dayOfMonth.toString()}
                .forEach {
                    Column(
                        modifier = Modifier
                            .padding(
                                top = dimensionResource(R.dimen.calendar_week_cell_height) * Random.nextInt(
                                    0,
                                    6
                                )
                            )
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













