package ru.axas.heronic.base.compose_items

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.DatePicker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import ru.axas.heronic.base.extensions.dateForMillis
import ru.axas.heronic.base.extensions.getDay
import ru.axas.heronic.base.extensions.getMonth
import ru.axas.heronic.base.extensions.getYear
import java.time.LocalDate
import java.util.Calendar

@Composable
fun AlertDatePicker(
    dateMillis: Long,
    onCancel: () -> Unit,
    onSelect: (dateMillis: Long) -> Unit
) {

    val year by remember { mutableStateOf(dateMillis.getYear()) }
    val month by remember { mutableStateOf(dateMillis.getMonth() - 1) }
    val day by remember { mutableStateOf(dateMillis.getDay()) }

    val datePicker = DatePickerDialog(
        LocalContext.current, { _: DatePicker, mYear: Int, mMonth: Int, mDayOfMonth: Int ->
            onSelect(LocalDate.of(mYear, mMonth + 1, mDayOfMonth).dateForMillis())
        }, year, month, day
    )

    datePicker.setOnCancelListener {
        onCancel()
    }
    datePicker.datePicker.setMaxDate(System.currentTimeMillis())
    datePicker.show()
}

@Composable
fun AlertTimePicker(
    dateMillis: Long,
    onCancel: () -> Unit,
    onSelect: (dateMillis: Long) -> Unit
) {

    var calendar = remember { Calendar.getInstance() }
    calendar.timeInMillis = dateMillis

    val context = LocalContext.current

    lateinit var timePicker: TimePickerDialog

    val hour by remember { mutableIntStateOf(calendar.get(Calendar.HOUR_OF_DAY)) }
    val minute by remember { mutableIntStateOf(calendar.get(Calendar.MINUTE)) }


    timePicker = TimePickerDialog(
        context, { _, hourOfDay, minute ->
            calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
            calendar.set(Calendar.MINUTE, minute)
            onSelect(calendar.timeInMillis.div(1000))
        }, hour, minute, true
    )
    timePicker.setOnCancelListener{
        onCancel()
    }
    timePicker.show()
}
