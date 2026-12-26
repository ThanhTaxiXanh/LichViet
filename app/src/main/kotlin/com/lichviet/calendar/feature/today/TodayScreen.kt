package com.lichviet.calendar.feature.today

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.common.Formatters
import com.lichviet.calendar.data.weather.WeatherSnapshot
import com.lichviet.calendar.engine.DayInfo
import com.lichviet.calendar.engine.Ganzhi
import com.lichviet.calendar.ui.AppViewModelFactory
import com.lichviet.calendar.ui.components.EmptyState
import com.lichviet.calendar.ui.components.ErrorBox
import com.lichviet.calendar.ui.components.InfoRow
import com.lichviet.calendar.ui.components.LoadingBox
import com.lichviet.calendar.ui.components.SectionCard

@Composable
fun TodayScreen(
    container: AppContainer,
    onOpenCalendar: () -> Unit,
    onOpenEvents: () -> Unit,
) {
    val viewModel: TodayViewModel = viewModel(
        factory = remember(container) { AppViewModelFactory { TodayViewModel(container) } },
    )
    val dayInfo by viewModel.dayInfo.collectAsStateWithLifecycle()
    val weather by viewModel.weather.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val holidays by viewModel.holidays.collectAsStateWithLifecycle()
    val upcoming by viewModel.upcoming.collectAsStateWithLifecycle()
    val date by viewModel.date.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            DateHeaderCard(
                info = dayInfo,
                onPrevious = viewModel::previousDay,
                onNext = viewModel::nextDay,
                onToday = viewModel::goToToday,
                onSwipeLeft = viewModel::nextDay,
                onSwipeRight = viewModel::previousDay,
            )
        }
        item {
            WeatherCard(
                state = weather,
                onRetry = viewModel::refreshWeather,
            )
        }
        item {
            AuspiciousHoursCard(info = dayInfo)
        }
        item {
            CanChiCard(info = dayInfo)
        }
        item {
            SectionCard(
                title = "Sự kiện sắp tới",
                trailing = {
                    TextButton(onClick = onOpenEvents) { Text("Tất cả") }
                },
            ) {
                if (upcoming.isEmpty()) {
                    EmptyState("Chưa có sự kiện nào. Thêm sự kiện trong tab Sự kiện.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        upcoming.take(5).forEach { item ->
                            UpcomingRow(
                                title = item.title,
                                subtitle = "${Formatters.solarShort(item.date)} · " +
                                    Formatters.countdown(item.date, date),
                                highlight = item.isHoliday,
                            )
                        }
                    }
                }
            }
        }
        item {
            SectionCard(title = "Ngày lễ và ngày đặc biệt") {
                if (holidays.isEmpty()) {
                    EmptyState("Hôm nay không có ngày lễ.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        holidays.forEach { name -> Text("• $name", style = MaterialTheme.typography.bodyMedium) }
                    }
                }
            }
        }
        item {
            SectionCard(title = "Sự kiện của ngày đã chọn") {
                if (events.isEmpty()) {
                    EmptyState("Không có sự kiện riêng cho ngày này.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        events.forEach { event ->
                            UpcomingRow(
                                title = event.title,
                                subtitle = buildString {
                                    append(if (event.calendarType.name == "LUNAR") "Âm lịch" else "Dương lịch")
                                    if (event.note.isNotBlank()) append(" · ${event.note}")
                                },
                                highlight = false,
                            )
                        }
                    }
                }
            }
        }
        item {
            TextButton(onClick = onOpenCalendar, modifier = Modifier.fillMaxWidth()) {
                Text("Mở lịch tháng")
            }
        }
    }
}

@Composable
private fun DateHeaderCard(
    info: DayInfo,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {},
                        onHorizontalDrag = { _, dragAmount ->
                            if (dragAmount > 40f) onSwipeRight()
                            if (dragAmount < -40f) onSwipeLeft()
                        },
                    )
                },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = info.weekdayLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Text(
                        text = "${info.solar.day} tháng ${info.solar.month}, ${info.solar.year}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                IconButton(onClick = onPrevious) {
                    Icon(
                        Icons.Filled.ChevronLeft,
                        contentDescription = "Ngày trước",
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = "Ngày sau",
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = info.lunar.day.toString(),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Âm lịch: ${info.lunar.monthLabel}, năm ${info.yearCanChi}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoPill("Ngày ${info.dayCanChi}")
                InfoPill(info.solarTerm)
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onToday) {
                Text("Về hôm nay", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
private fun InfoPill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

@Composable
private fun WeatherCard(state: WeatherUiState, onRetry: () -> Unit) {
    SectionCard(
        title = "Thời tiết",
        trailing = {
            IconButton(onClick = onRetry) {
                Icon(Icons.Filled.Refresh, contentDescription = "Làm mới")
            }
        },
    ) {
        when (state) {
            WeatherUiState.Idle -> EmptyState("Chưa tải dữ liệu thời tiết.")
            WeatherUiState.Loading -> LoadingBox()
            is WeatherUiState.Error -> ErrorBox(state.message, onRetry = onRetry)
            is WeatherUiState.Ready -> WeatherContent(state.snapshot)
        }
    }
}

@Composable
private fun WeatherContent(snapshot: WeatherSnapshot) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(snapshot.icon, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = Formatters.temperature(snapshot.temperature),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(snapshot.locationName, style = MaterialTheme.typography.labelMedium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(snapshot.description, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "${Formatters.temperature(snapshot.high)} / ${Formatters.temperature(snapshot.low)}",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = {}, label = { Text("AQI: ${snapshot.aqi ?: "--"}") })
            AssistChip(onClick = {}, label = { Text("Độ ẩm: ${snapshot.humidity ?: "--"}%") })
            AssistChip(onClick = {}, label = { Text("Gió: ${snapshot.windSpeed?.toInt() ?: "--"} km/h") })
        }
        Text(
            text = if (snapshot.fromCache) {
                "Dữ liệu đã lưu · ${Formatters.updatedAt(snapshot.updatedAtMillis)}"
            } else {
                "Cập nhật ${Formatters.updatedAt(snapshot.updatedAtMillis)}"
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AuspiciousHoursCard(info: DayInfo) {
    SectionCard(
        title = "Giờ hoàng đạo",
        trailing = { Text("Ngày ${info.dayBranch}", style = MaterialTheme.typography.labelMedium) },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            info.hours.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { hour ->
                        val isCurrent = info.currentHour?.branchIndex == hour.branchIndex
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                hour.isAuspicious -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = hour.branchName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isCurrent) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                Text(
                                    text = hour.rangeLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                Text(
                                    text = if (hour.isAuspicious) "Hoàng đạo" else "Hắc đạo",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }
            info.nextAuspiciousHour?.let { next ->
                InfoRow(
                    label = "Giờ hoàng đạo tiếp theo",
                    value = "${next.branchName} (${next.rangeLabel})",
                )
            }
        }
    }
}

@Composable
private fun CanChiCard(info: DayInfo) {
    val branch = Ganzhi.branchIndex(info.dayBranch)
    SectionCard(title = "Can Chi và tiết khí") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            InfoRow("Can Chi ngày", info.dayCanChi)
            InfoRow("Can Chi tháng", info.monthCanChi)
            InfoRow("Can Chi năm", info.yearCanChi)
            InfoRow("Con giáp", info.animal)
            InfoRow("Tiết khí", info.solarTerm)
            InfoRow("Tháng âm", "${info.lunar.monthLabel} · ${info.monthLength} ngày")
            InfoRow("Tuổi hợp (tam hợp)", Ganzhi.tamHop(branch).joinToString(", "))
            InfoRow("Tuổi lục hợp", Ganzhi.lucHop(branch))
            InfoRow("Tuổi xung", Ganzhi.lucXung(branch))
            InfoRow("Tuổi hại", Ganzhi.lucHai(branch))
        }
    }
}

@Composable
private fun UpcomingRow(title: String, subtitle: String, highlight: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .padding(end = 0.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (highlight) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                },
                modifier = Modifier.size(8.dp),
            ) {}
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Normal,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
