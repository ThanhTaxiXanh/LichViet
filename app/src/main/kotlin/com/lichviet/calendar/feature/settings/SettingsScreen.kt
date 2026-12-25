package com.lichviet.calendar.feature.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.BuildConfig
import com.lichviet.calendar.data.preferences.StartTab
import com.lichviet.calendar.data.preferences.ThemeMode
import com.lichviet.calendar.notifications.NotificationHelper
import com.lichviet.calendar.ui.AppViewModelFactory
import com.lichviet.calendar.ui.components.InfoRow
import com.lichviet.calendar.ui.components.SectionCard
import com.lichviet.calendar.ui.theme.ThemeColorKey

@Composable
fun SettingsScreen(
    container: AppContainer,
    onOpenPrayers: () -> Unit,
    onOpenAstrology: () -> Unit,
) {
    val viewModel: SettingsViewModel = viewModel(
        factory = remember(container) { AppViewModelFactory { SettingsViewModel(container) } },
    )
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val ageProfile by viewModel.ageProfile.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showPrivacy by remember { mutableStateOf(false) }
    var birthdayError by remember { mutableStateOf<String?>(null) }
    var birthDay by remember(settings.birthDay) { mutableStateOf(if (settings.birthDay == 0) "" else settings.birthDay.toString()) }
    var birthMonth by remember(settings.birthMonth) { mutableStateOf(if (settings.birthMonth == 0) "" else settings.birthMonth.toString()) }
    var birthYear by remember(settings.birthYear) { mutableStateOf(if (settings.birthYear == 0) "" else settings.birthYear.toString()) }
    var prayerOfficiant by remember(settings.prayerOfficiant) { mutableStateOf(settings.prayerOfficiant) }
    var prayerAddress by remember(settings.prayerAddress) { mutableStateOf(settings.prayerAddress) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> if (granted) viewModel.rescheduleAll() }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        item {
            SectionCard(title = "Giao diện") {
                Text("Màu chủ đạo", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ThemeColorKey.entries.take(4).forEach { key ->
                        ColorDot(key, selected = settings.themeColor == key) {
                            viewModel.setThemeColor(key)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ThemeColorKey.entries.drop(4).forEach { key ->
                        ColorDot(key, selected = settings.themeColor == key) {
                            viewModel.setThemeColor(key)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Chế độ hiển thị", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.themeMode == ThemeMode.SYSTEM,
                        onClick = { viewModel.setThemeMode(ThemeMode.SYSTEM) },
                        label = { Text("Theo hệ thống") },
                    )
                    FilterChip(
                        selected = settings.themeMode == ThemeMode.LIGHT,
                        onClick = { viewModel.setThemeMode(ThemeMode.LIGHT) },
                        label = { Text("Sáng") },
                    )
                    FilterChip(
                        selected = settings.themeMode == ThemeMode.DARK,
                        onClick = { viewModel.setThemeMode(ThemeMode.DARK) },
                        label = { Text("Tối") },
                    )
                }
            }
        }
        item {
            SectionCard(title = "Cấu hình lịch") {
                SwitchRow(
                    label = "Bắt đầu tuần từ thứ Hai",
                    checked = settings.weekStartsOnMonday,
                    onCheckedChange = viewModel::setWeekStartsOnMonday,
                )
                SwitchRow(
                    label = "Dùng tên tháng cổ (Giêng, Chạp)",
                    checked = settings.useTraditionalMonthNames,
                    onCheckedChange = viewModel::setTraditionalMonthNames,
                )
                InfoRow("Múi giờ tính lịch", "Asia/Ho_Chi_Minh (UTC+7)")
                InfoRow("Ngôn ngữ", "Tiếng Việt")
            }
        }
        item {
            SectionCard(title = "Tuổi của bạn") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = birthDay,
                        onValueChange = { birthDay = it.filter(Char::isDigit).take(2) },
                        label = { Text("Ngày") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    OutlinedTextField(
                        value = birthMonth,
                        onValueChange = { birthMonth = it.filter(Char::isDigit).take(2) },
                        label = { Text("Tháng") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    OutlinedTextField(
                        value = birthYear,
                        onValueChange = { birthYear = it.filter(Char::isDigit).take(4) },
                        label = { Text("Năm") },
                        modifier = Modifier.weight(1.2f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = {
                            birthdayError = viewModel.setBirthday(
                                birthDay.toIntOrNull() ?: 0,
                                birthMonth.toIntOrNull() ?: 0,
                                birthYear.toIntOrNull() ?: 0,
                            )
                        },
                    ) { Text("Lưu tuổi") }
                    TextButton(onClick = onOpenAstrology) { Text("Xem chi tiết") }
                }
                if (birthdayError != null) {
                    Text(
                        text = birthdayError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                ageProfile?.let { profile ->
                    InfoRow("Can Chi", profile.canChi)
                    InfoRow("Con giáp", profile.animal)
                    InfoRow("Ngũ hành nạp âm", "${profile.element} · ${profile.napAm}")
                    InfoRow("Tuổi âm", profile.ageThisYear.toString())
                }
            }
        }
        item {
            SectionCard(title = "Mở ứng dụng vào") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StartTab.entries.forEach { tab ->
                        FilterChip(
                            selected = settings.startTab == tab,
                            onClick = { viewModel.setStartTab(tab) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        }
        item {
            SectionCard(title = "Thông báo") {
                InfoRow(
                    "Giờ nhắc mặc định",
                    String.format("%02d:%02d", settings.notificationReminderHour, settings.notificationReminderMinute),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7, 8, 9, 18, 20).forEach { hour ->
                        FilterChip(
                            selected = settings.notificationReminderHour == hour,
                            onClick = { viewModel.setReminderTime(hour, 0) },
                            label = { Text(String.format("%02d:00", hour)) },
                        )
                    }
                }
                SwitchRow(
                    label = "Nhắc mùng 1",
                    checked = settings.notifyFirstDay,
                    onCheckedChange = viewModel::setNotifyFirstDay,
                )
                SwitchRow(
                    label = "Nhắc ngày rằm",
                    checked = settings.notifyFullMoon,
                    onCheckedChange = viewModel::setNotifyFullMoon,
                )
                SwitchRow(
                    label = "Nhắc giao thừa",
                    checked = settings.notifyNewYear,
                    onCheckedChange = viewModel::setNotifyNewYear,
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
                    ) { Text("Cấp quyền thông báo") }
                    TextButton(onClick = { NotificationHelper.openNotificationSettings(context) }) {
                        Text("Cài đặt hệ thống")
                    }
                }
                Text(
                    text = if (viewModel.exactAlarmsAllowed()) {
                        "Báo thức chính xác: đã được phép."
                    } else {
                        "Báo thức chính xác: chưa được phép. Ứng dụng dùng nhắc gần đúng, " +
                            "có thể trễ vài phút. Trên Xiaomi, hãy bật Tự khởi động và tắt tối ưu pin nếu thông báo bị chặn."
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = viewModel::rescheduleAll) { Text("Đặt lại toàn bộ nhắc nhở") }
            }
        }
        item {
            SectionCard(title = "Văn khấn") {
                OutlinedTextField(
                    value = prayerOfficiant,
                    onValueChange = { prayerOfficiant = it },
                    label = { Text("Tên chủ lễ") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = prayerAddress,
                    onValueChange = { prayerAddress = it },
                    label = { Text("Địa chỉ") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Row {
                    TextButton(onClick = { viewModel.setPrayerInfo(prayerOfficiant, prayerAddress) }) {
                        Text("Lưu")
                    }
                    TextButton(onClick = onOpenPrayers) { Text("Mở văn khấn") }
                }
            }
        }
        item {
            SectionCard(title = "Thông tin ứng dụng") {
                InfoRow("Phiên bản", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                InfoRow("Gói ứng dụng", BuildConfig.APPLICATION_ID)
                InfoRow("Nhà phát triển", "LichViet")
                TextButton(onClick = { showPrivacy = true }) { Text("Chính sách riêng tư") }
                Text(
                    text = "Dữ liệu cá nhân chỉ lưu trên thiết bị. Ứng dụng dùng Open-Meteo cho thời tiết, " +
                        "không gửi ngày sinh hay địa chỉ của bạn lên máy chủ.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = { showPrivacy = true }) { Text("Giấy phép thư viện") }
            }
        }
    }

    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            title = { Text("Chính sách riêng tư") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "LichViet lưu sự kiện, cấu hình và thông tin văn khấn trong cơ sở dữ liệu Room " +
                            "trên máy. Ứng dụng không có tài khoản và không gửi dữ liệu cá nhân lên máy chủ. " +
                            "Dịch vụ thời tiết Open-Meteo nhận tọa độ để trả dự báo, không nhận thông tin cá nhân.\n\n" +
                            "Thư viện dùng trong ứng dụng: AndroidX, Kotlin, Jetpack Compose, Room, DataStore, " +
                            "Retrofit, OkHttp, kotlinx.serialization, WorkManager, Glance. Tất cả theo giấy phép " +
                            "Apache 2.0 hoặc MIT.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacy = false }) { Text("Đóng") }
            },
        )
    }
}

@Composable
private fun ColorDot(key: ThemeColorKey, selected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color = key.primary, shape = CircleShape)
                .border(
                    width = if (selected) 3.dp else 0.dp,
                    color = MaterialTheme.colorScheme.onSurface,
                    shape = CircleShape,
                )
                .clickable(onClick = onClick),
        )
        Text(
            text = key.label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.Unspecified,
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
