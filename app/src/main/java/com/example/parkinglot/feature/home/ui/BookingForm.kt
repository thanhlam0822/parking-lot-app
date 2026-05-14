package com.example.parkinglot.feature.home.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.parkinglot.R
import com.example.parkinglot.components.Section
import com.example.parkinglot.feature.home.ui.view_model.ParkingLotDetailDialogViewModel
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun BookingForm(
    licensePlate: String,
    onLicensePlateChange: (String) -> Unit,
    duration: Int?,
    onDurationChange: (Int?) -> Unit,
    selectedDate: Long?,
    onDateChange: (Long?) -> Unit,
    selectedTime: LocalTime?,
    onTimeChange: (LocalTime?) -> Unit,
    viewModel: ParkingLotDetailDialogViewModel
) {
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            viewModel.resetBookingForm()
        }
    }
    Section(title = stringResource(R.string.section_confirm_booking)) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                LicensePlateField(
                    value = licensePlate,
                    onValueChange = onLicensePlateChange,
                    viewModel = viewModel
                )

                DatePickerField(
                    value = selectedDate,
                    onValueChange = onDateChange,
                    viewModel = viewModel
                )

                TimePickerField(
                    label = stringResource(R.string.label_start_time),
                    value = selectedTime,
                    onValueChange = onTimeChange,
                    selectedDateMillis = selectedDate,
                    viewModel = viewModel
                )

                DurationField(
                    value = duration,
                    onValueChange = onDurationChange,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun LicensePlateField(
    value: String,
    onValueChange: (String) -> Unit,
    viewModel: ParkingLotDetailDialogViewModel
) {
    val formattedValue = remember(value) {
        value.uppercase().filterNot(Char::isWhitespace).take(9)
    }
    val isLicensePlateValid by viewModel.isLicensePlateValid.collectAsState()

    OutlinedTextField(
        value = formattedValue,
        onValueChange = {
            val newValue = it.uppercase().filterNot(Char::isWhitespace).take(9)
            onValueChange(newValue)
        },
        label = { Text(stringResource(R.string.label_license_plate)) },
        leadingIcon = { Icon(Icons.Default.DirectionsCar, contentDescription = null) },
        singleLine = true,
        placeholder = { Text("VD: 29B12345") },
        isError = !isLicensePlateValid,
        supportingText = {
            if (!isLicensePlateValid)
                Text("Biển số không hợp lệ", color = Color.Red)
        },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            keyboardType = KeyboardType.Ascii
        )
    )
}

@Composable
fun DurationField(
    value: Int?,
    onValueChange: (Int?) -> Unit,
    viewModel: ParkingLotDetailDialogViewModel
) {
    val isDurationValid by viewModel.isDurationValid.collectAsState()
    OutlinedTextField(
        value = value?.toString().orEmpty(),
        onValueChange = { newText -> onValueChange(newText.toIntOrNull()) },
        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
        label = { Text(stringResource(R.string.label_booking_duration)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        isError = !isDurationValid,
        supportingText = {
            if (!isDurationValid)
                Text("Thời lượng không dược để trống và lớn hơn 0", color = Color.Red)
        },
    )
}

@Composable
fun DatePickerField(
    value: Long?,
    onValueChange: (Long?) -> Unit,
    viewModel: ParkingLotDetailDialogViewModel
) {
    var showModal by remember { mutableStateOf(false) }
    val isDateValid by viewModel.isDateValid.collectAsState()
    OutlinedTextField(
        value = value?.let { convertMillisToDate(it) } ?: "",
        onValueChange = {},
        label = { Text(stringResource(R.string.label_booking_date)) },
        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
        readOnly = true,
        modifier = Modifier.pointerInput(value) {
            awaitEachGesture {
                awaitFirstDown(pass = PointerEventPass.Initial)
                val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                if (upEvent != null) showModal = true
            }
        },
        isError = !isDateValid,
        supportingText = {
            if (!isDateValid)
                Text("Ngày bắt đầu không được để trống", color = Color.Red)
        },
    )

    if (showModal) {
        DatePickerModal(
            onDateSelected = {
                onValueChange(it)
                showModal = false
            },
            onDismiss = { showModal = false }
        )
    }
}

@Composable
fun DatePickerModal(onDateSelected: (Long?) -> Unit, onDismiss: () -> Unit) {
    val utcTodayMillis = remember {
        val localCalendar = java.util.Calendar.getInstance()

        val utcCalendar = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        utcCalendar.clear()
        utcCalendar.set(
            localCalendar.get(java.util.Calendar.YEAR),
            localCalendar.get(java.util.Calendar.MONTH),
            localCalendar.get(java.util.Calendar.DAY_OF_MONTH),
            0, 0, 0
        )
        utcCalendar.set(java.util.Calendar.MILLISECOND, 0)
        utcCalendar.timeInMillis
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = utcTodayMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis == utcTodayMillis
            }

            override fun isSelectableYear(year: Int): Boolean {
                val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                return year >= currentYear
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.selectedDateMillis)
            }) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerField(
    label: String,
    value: LocalTime?,
    onValueChange: (LocalTime?) -> Unit,
    selectedDateMillis: Long?,
    viewModel: ParkingLotDetailDialogViewModel
) {
    var showPicker by remember { mutableStateOf(false) }
    val timeState = rememberTimePickerState(is24Hour = true)
    val isTimeValid by viewModel.isTimeValid.collectAsState()
    var localError by remember { mutableStateOf<String?>(null) }

    androidx.compose.runtime.LaunchedEffect(value) {
        if (value == null) {
            localError = null
        }
    }

    fun isToday(millis: Long?): Boolean {
        if (millis == null) return false
        val formatter = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val dateStr = formatter.format(Date(millis))
        val todayStr = formatter.format(Date(System.currentTimeMillis()))
        return dateStr == todayStr
    }

    OutlinedTextField(
        value = value?.let { "%02d:%02d".format(it.hour, it.minute) } ?: "",
        onValueChange = {},
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Default.AccessTime, contentDescription = null) },
        readOnly = true,
        modifier = Modifier.pointerInput(value) {
            awaitEachGesture {
                awaitFirstDown(pass = PointerEventPass.Initial)
                val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                if (upEvent != null) showPicker = true
            }
        },
        isError = !isTimeValid || localError != null,
        supportingText = {
            if (localError != null) {
                Text(localError!!, color = Color.Red)
            } else if (!isTimeValid)
                Text("Thời gian bắt đầu không được để trống", color = Color.Red)
        },

        )

    if (showPicker) {
        TimePickerDialog(
            title = {},
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val picked = LocalTime.of(timeState.hour, timeState.minute)
                    if (isToday(selectedDateMillis) && picked.isBefore(LocalTime.now())) {
                        localError = "Giờ bắt đầu phải từ thời điểm hiện tại trở đi"
                        return@TextButton
                    }
                    localError = null
                    onValueChange(picked)
                    showPicker = false
                }) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            TimePicker(state = timeState)
        }
    }
}


@Composable
fun PriceRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

fun convertMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}