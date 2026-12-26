package com.lichviet.calendar.feature.events

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.text.KeyboardOptions
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.common.Formatters
import com.lichviet.calendar.data.local.CalendarType
import com.lichviet.calendar.data.local.RecurrenceType
import com.lichviet.calendar.domain.events.CalendarEvent
import com.lichviet.calendar.domain.events.EventOccurrence
import com.lichviet.calendar.engine.SolarDate
import com.lichviet.calendar.notifications.NotificationHelper
import com.lichviet.calendar.notifications.ReminderScheduler
import com.lichviet.calendar.ui.AppViewModelFactory
import com.lichviet.calendar.ui.components.EmptyState
import com.lichviet.calendar.ui.components.SectionCard

@Composable
fun EventsScreen(container: AppContainer) {
    val viewModel: EventsViewModel = viewModel(
        factory = remember(container) { AppViewModelFactory { EventsViewModel(container) } },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var editorEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf(0) }
    var notificationAllowed by remember { mutableStateOf(NotificationHelper.canPostNotifications(context)) }
    var deleteTarget by remember { mutableStateOf<CalendarEvent?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> notificationAllowed = granted }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (!notificationAllowed) {
                item {
                    SectionCard(title = "Quyền thông báo") {
                        Text(
                            text = "Ứng dụng cần quyền thông báo để nhắc sự kiện. " +
                                "Trên Android 13, hãy cấp quyền khi được hỏi.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Row {
                            TextButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        NotificationHelper.openNotificationSettings(context)
                                    }
                                },
                            ) {
                                Icon(Icons.Filled.Notifications, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Cấp quyền")
                            }
                            TextButton(onClick = { NotificationHelper.openNotificationSettings(context) }) {
                                Text("Mở cài đặt")
                            }
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        label = { Text("Sắp tới (${state.upcoming.size})") },
                    )
                    FilterChip(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        label = { Text("Đã qua (${state.past.size})") },
                    )
                }
            }
            val list = if (tab == 0) state.upcoming else state.past
            if (list.isEmpty()) {
                item { SectionCard { EmptyState("Chưa có sự kiện nào.") } }
            } else {
                items(list, key = { "${it.event.id}-${it.date.julianDay}" }) { occurrence ->
                    EventRow(
                        occurrence = occurrence,
                        onEdit = {
                            editorEvent = occurrence.event
                            showEditor = true
                        },
                        onDelete = { deleteTarget = occurrence.event },
                    )
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }

        FloatingActionButton(
            onClick = {
                editorEvent = null
                showEditor = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_event_fab"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Thêm sự kiện")
        }
    }

    if (showEditor) {
        EventEditorDialog(
            initial = editorEvent ?: CalendarEvent(
                title = "",
                calendarType = CalendarType.LUNAR,
                day = 1,
                month = 1,
                year = null,
                recurrence = RecurrenceType.YEARLY,
            ),
            onDismiss = { showEditor = false },
            onSave = { event ->
                viewModel.save(event) { error ->
                    if (error == null) showEditor = false
                }
            },
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Xóa sự kiện") },
            text = { Text("Bạn có chắc muốn xóa \"${target.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(target) { deleteTarget = null }
                }) { Text("Xóa") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Hủy") }
            },
        )
    }
}

@Composable
private fun EventRow(
    occurrence: EventOccurrence,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val today = ReminderScheduler.today()
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = occurrence.event.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${Formatters.solarShort(occurrence.date)} · " +
                        Formatters.countdown(occurrence.date, today),
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = "Âm lịch ${occurrence.lunar.day}/${occurrence.lunar.month}" +
                        (if (occurrence.lunar.isLeapMonth) " nhuận" else ""),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (occurrence.event.note.isNotBlank()) {
                    Text(occurrence.event.note, style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                when (occurrence.event.recurrence) {
                                    RecurrenceType.NONE -> "Không lặp"
                                    RecurrenceType.DAILY -> "Hằng ngày"
                                    RecurrenceType.WEEKLY -> "Hằng tuần"
                                    RecurrenceType.MONTHLY -> "Hằng tháng"
                                    RecurrenceType.YEARLY -> "Hằng năm"
                                },
                            )
                        },
                    )
                    if (occurrence.event.reminderEnabled) {
                        AssistChip(
                            onClick = {},
                            label = {
                                Text(
                                    if (occurrence.event.reminderDaysBefore == 0) {
                                        "Nhắc ${Formatters.hourMinute(occurrence.event.reminderHour, occurrence.event.reminderMinute)}"
                                    } else {
                                        "Nhắc trước ${occurrence.event.reminderDaysBefore} ngày"
                                    },
                                )
                            },
                        )
                    }
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Sửa")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Xóa")
            }
        }
    }
}

@Composable
private fun EventEditorDialog(
    initial: CalendarEvent,
    onDismiss: () -> Unit,
    onSave: (CalendarEvent) -> Unit,
) {
    var title by remember { mutableStateOf(initial.title) }
    var calendarType by remember { mutableStateOf(initial.calendarType) }
    var day by remember { mutableStateOf(initial.day.toString()) }
    var month by remember { mutableStateOf(initial.month.toString()) }
    var year by remember { mutableStateOf(initial.year?.toString() ?: "") }
    var isLeap by remember { mutableStateOf(initial.isLeapMonth) }
    var recurrence by remember { mutableStateOf(initial.recurrence) }
    var reminderDays by remember { mutableStateOf(initial.reminderDaysBefore.toString()) }
    var hour by remember { mutableStateOf(initial.reminderHour.toString()) }
    var minute by remember { mutableStateOf(initial.reminderMinute.toString()) }
    var reminderEnabled by remember { mutableStateOf(initial.reminderEnabled) }
    var note by remember { mutableStateOf(initial.note) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id == 0L) "Thêm sự kiện" else "Sửa sự kiện") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên sự kiện") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_title"),
                )
                Text("Loại lịch", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = calendarType == CalendarType.LUNAR,
                        onClick = { calendarType = CalendarType.LUNAR },
                        label = { Text("Âm lịch") },
                    )
                    FilterChip(
                        selected = calendarType == CalendarType.SOLAR,
                        onClick = { calendarType = CalendarType.SOLAR },
                        label = { Text("Dương lịch") },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = day,
                        onValueChange = { day = it.filter(Char::isDigit).take(2) },
                        label = { Text("Ngày") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = month,
                        onValueChange = { month = it.filter(Char::isDigit).take(2) },
                        label = { Text("Tháng") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it.filter(Char::isDigit).take(4) },
                        label = { Text("Năm") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.3f),
                        singleLine = true,
                    )
                }
                if (calendarType == CalendarType.LUNAR) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(
                            selected = isLeap,
                            onClick = { isLeap = !isLeap },
                            label = { Text("Tháng nhuận") },
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Để trống năm nếu lặp hằng năm",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                } else {
                    Text(
                        text = "Để trống năm nếu lặp hằng năm",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                Text("Lặp lại", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RecurrenceType.entries.forEach { type ->
                        FilterChip(
                            selected = recurrence == type,
                            onClick = { recurrence = type },
                            label = {
                                Text(
                                    when (type) {
                                        RecurrenceType.NONE -> "Không"
                                        RecurrenceType.DAILY -> "Ngày"
                                        RecurrenceType.WEEKLY -> "Tuần"
                                        RecurrenceType.MONTHLY -> "Tháng"
                                        RecurrenceType.YEARLY -> "Năm"
                                    },
                                )
                            },
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = reminderEnabled,
                        onClick = { reminderEnabled = !reminderEnabled },
                        label = { Text("Nhắc nhở") },
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = reminderDays,
                        onValueChange = { reminderDays = it.filter(Char::isDigit).take(2) },
                        label = { Text("Trước (ngày)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hour,
                        onValueChange = { hour = it.filter(Char::isDigit).take(2) },
                        label = { Text("Giờ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = minute,
                        onValueChange = { minute = it.filter(Char::isDigit).take(2) },
                        label = { Text("Phút") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
                if (error != null) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Start,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.testTag("save_event"),
                onClick = {
                    val parsedDay = day.toIntOrNull() ?: 0
                    val parsedMonth = month.toIntOrNull() ?: 0
                    val parsedYear = year.toIntOrNull()
                    val event = initial.copy(
                        title = title.trim(),
                        calendarType = calendarType,
                        day = parsedDay,
                        month = parsedMonth,
                        year = parsedYear,
                        isLeapMonth = isLeap,
                        recurrence = recurrence,
                        reminderDaysBefore = reminderDays.toIntOrNull() ?: 0,
                        reminderHour = hour.toIntOrNull() ?: 8,
                        reminderMinute = minute.toIntOrNull() ?: 0,
                        reminderEnabled = reminderEnabled,
                        note = note.trim(),
                    )
                    val validation = validateLocally(event)
                    if (validation != null) {
                        error = validation
                    } else {
                        onSave(event)
                    }
                },
            ) { Text("Lưu") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}

private fun validateLocally(event: CalendarEvent): String? = when {
    event.title.isBlank() -> "Vui lòng nhập tên sự kiện."
    event.day !in 1..31 -> "Ngày phải từ 1 đến 31."
    event.month !in 1..12 -> "Tháng phải từ 1 đến 12."
    event.recurrence == RecurrenceType.NONE && event.year == null ->
        "Sự kiện không lặp cần có năm."
    event.year != null && event.year !in 1900..2200 -> "Năm phải từ 1900 đến 2200."
    event.calendarType == CalendarType.SOLAR &&
        event.year != null &&
        event.day > com.lichviet.calendar.engine.VietnameseCalendar.solarMonthLength(
            event.year,
            event.month.coerceIn(1, 12),
        ) -> "Ngày không có trong tháng đã chọn."
    event.reminderHour !in 0..23 -> "Giờ phải từ 0 đến 23."
    event.reminderMinute !in 0..59 -> "Phút phải từ 0 đến 59."
    event.reminderDaysBefore !in 0..30 -> "Số ngày nhắc phải từ 0 đến 30."
    else -> null
}
