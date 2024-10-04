package ru.axas.heronic.base.compose_items

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter.State.Empty.painter
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.dateForMillis
import ru.axas.heronic.base.extensions.getDay
import ru.axas.heronic.base.extensions.getMonth
import ru.axas.heronic.base.extensions.getYear
import ru.axas.heronic.base.extensions.toDateString
import ru.axas.heronic.base.extensions.unixToDateTimeString
import ru.axas.heronic.base.extensions.unixToTimeString
import ru.axas.heronic.ui.theme.ThemeHeronic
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
    datePicker.datePicker.setMinDate(System.currentTimeMillis())
    datePicker.show()
}

@Composable
fun ItemForeInterData(
    modifier: Modifier = Modifier,
    textPlaceholder: String,
    placeholderColor: Color = ThemeHeronic.colors.onPrimary.copy(alpha = .4f),
    shape: CornerBasedShape = ThemeHeronic.shape.smallAll,
    dataB: Long?,
    interDataB: (Long) -> Unit,
    style: TextStyle = ThemeHeronic.typography.bodyLarge,
    backgroundColor: Color = ThemeHeronic.colors.primary,
    trailingIcon: Painter? = null,
    trailingIconColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    trailingIconRotation: Float = 90f
) {
    var alertBirthdate by remember { mutableStateOf(false) }
    val text = TextFieldValue(dataB?.toDateString() ?: "")
    val onDismiss: () -> Unit = { alertBirthdate = false }
    OutlinedTextFieldApp(
        modifier = modifier,
        alignmentPlaceholder = Alignment.Center,
        alignmentText = Alignment.CenterVertically,
        value = text,
        onValueChange = {},
        readOnly = true,
        onClickContainer = { alertBirthdate = true },
        placeholder = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = textPlaceholder,
                    color = placeholderColor,
                    style = style
                )
            }
        },
        trailingIcon = {
            if (trailingIcon != null) {
                Icon(
                    modifier = Modifier
                        .padding(bottom = dimensionResource(R.dimen.date_trailing_size))
                        .size(dimensionResource(R.dimen.date_trailing_size))
                        .rotate(trailingIconRotation),
                    painter = trailingIcon,
                    contentDescription = "",
                    tint = trailingIconColor
                )
            }
        },
        containerColor = backgroundColor,
        isPlaceholderCollapse = false,
        singleLine = true,
        shape = shape,
        textStyle = style,
        borderColor = ThemeHeronic.colors.primary,
        noActiveBorderColor = ThemeHeronic.colors.primary.copy(.0f),
        sizeStrokeWidthLoaderHomeScreen = dimensionResource(R.dimen.line_height)
    )

    if (alertBirthdate) {
        AlertDatePicker(
            dateMillis = dataB ?: System.currentTimeMillis(),
            onCancel = onDismiss,
            onSelect = {
                interDataB(it)
                onDismiss()
            })
    }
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
    timePicker.setOnCancelListener {
        onCancel()
    }
    timePicker.show()
}

@Composable
fun ItemForeInterTime(
    modifier: Modifier = Modifier,
    textPlaceholder: String,
    placeholderColor: Color = ThemeHeronic.colors.onPrimary.copy(alpha = .4f),
    shape: CornerBasedShape = ThemeHeronic.shape.smallAll,
    timeB: Long?,
    interTimeB: (Long) -> Unit,
    style: TextStyle = ThemeHeronic.typography.bodyLarge,
    backgroundColor: Color = ThemeHeronic.colors.primary,
    trailingIcon: Painter? = null,
    trailingIconColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    trailingIconRotation: Float = 90f
) {
    var alertTime by remember { mutableStateOf(false) }
    val text = TextFieldValue(timeB?.unixToTimeString() ?: "")
    val onDismiss: () -> Unit = { alertTime = false }
    OutlinedTextFieldApp(
        modifier = modifier,
        alignmentPlaceholder = Alignment.Center,
        alignmentText = Alignment.CenterVertically,
        value = text,
        onValueChange = {},
        readOnly = true,
        onClickContainer = { alertTime = true },
        placeholder = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = textPlaceholder,
                    color = placeholderColor,
                    style = style
                )
            }
        },
        trailingIcon = {
            if (trailingIcon != null) {
                Icon(
                    modifier = Modifier
                        .padding(bottom = dimensionResource(R.dimen.date_trailing_size))
                        .size(dimensionResource(R.dimen.date_trailing_size))
                        .rotate(trailingIconRotation),
                    painter = trailingIcon,
                    contentDescription = "",
                    tint = trailingIconColor
                )
            }
        },
        containerColor = backgroundColor,
        isPlaceholderCollapse = false,
        singleLine = true,
        shape = shape,
        textStyle = style,
        borderColor = ThemeHeronic.colors.primary,
        noActiveBorderColor = ThemeHeronic.colors.primary.copy(.0f),
        sizeStrokeWidthLoaderHomeScreen = dimensionResource(R.dimen.line_height)
    )

    if (alertTime) {
        AlertTimePicker(
            dateMillis = timeB ?: System.currentTimeMillis(),
            onCancel = onDismiss,
            onSelect = {
                interTimeB(it)
                onDismiss()
            }
        )
    }
}


