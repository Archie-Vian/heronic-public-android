package ru.axas.heronic.screens.calendar_screen

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.mediacodec.MediaCodecAdapter.Configuration
import com.kizitonwose.calendar.compose.WeekCalendar
import com.kizitonwose.calendar.compose.weekcalendar.rememberWeekCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.WeekDay
import com.kizitonwose.calendar.core.atStartOfMonth
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import ru.axas.heronic.R
import ru.axas.heronic.models.local.MyDayOfWeek
import ru.axas.heronic.ui.theme.ThemeHeronic
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale


@Composable
private fun CalendarContent(

){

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

    val cellheight: Dp = (((LocalConfiguration.current.screenHeightDp - 40 - (16*12))  / 12) ).dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth(.1f)
                .fillMaxHeight()
                .align(Alignment.CenterStart)
                .padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (i in 2..24 step 2){
                Text(
                    modifier = Modifier
                        .padding(top = cellheight)
                        .height(16.dp),
                    text = i.toString()
                )
            }

        }

        WeekCalendar(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(.9f)
                .align(Alignment.CenterEnd),
            state = state,
            dayContent = { WeekDay(it) }
        )
    }
}

@Composable
private fun BoxScope.WeekDay(day: WeekDay){
    Column(
        modifier = Modifier.align(Alignment.TopCenter),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Column(
            modifier = Modifier
                .height(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Text(text = day.date.dayOfMonth.toString())
            Text(text = MyDayOfWeek().getDayText(day.date.dayOfWeek.toString()))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .border(width = 1.dp, ThemeHeronic.colors.onPrimary.copy(.1f))
        ) {

        }
    }

}













