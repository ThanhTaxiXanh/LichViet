package com.lichviet.calendar.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.common.Formatters
import com.lichviet.calendar.ui.AppViewModelFactory
import com.lichviet.calendar.ui.components.EmptyState
import com.lichviet.calendar.ui.components.InfoRow
import com.lichviet.calendar.ui.components.SectionCard

@Composable
fun CalendarScreen(container: AppContainer, onOpenEvents: () -> Unit) {
    val viewModel: CalendarViewModel = viewModel(
        factory = remember(container) { AppViewModelFactory { CalendarViewModel(container) } },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        item {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = viewModel::previousMonth) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = "Tháng trước")
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Tháng ${state.month}, ${state.year}",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.testTag("calendar_month_title"),
                        )
                        if (state.leapMonth > 0) {
                            Text(
                                text = "Năm âm lịch có tháng ${state.leapMonth} nhuận",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = viewModel::nextMonth) {
                        Icon(Icons.Filled.ChevronRight, contentDescription = "Tháng sau")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    state.weeks.firstOrNull()?.forEach { day ->
                        Text(
                            text = Formatters.weekdayShort(day.date.dayOfWeek),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (day.date.dayOfWeek == 0) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.weeks.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            week.forEach { day ->
                                DayCell(day = day, onClick = { viewModel.selectDate(day.date) })
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = viewModel::goToToday, modifier = Modifier.fillMaxWidth()) {
                    Text("Hôm nay")
                }
            }
        }
        item {
            SectionCard(title = "Ngày ${state.selected.day}/${state.selected.month}/${state.selected.year}") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow("Âm lịch", Formatters.lunarShort(state.selectedInfo.lunar) + "/" + state.selectedInfo.lunar.year)
                    InfoRow("Can Chi ngày", state.selectedInfo.dayCanChi)
                    InfoRow("Can Chi tháng", state.selectedInfo.monthCanChi)
                    InfoRow("Can Chi năm", state.selectedInfo.yearCanChi)
                    InfoRow("Tiết khí", state.selectedInfo.solarTerm)
                    InfoRow("Ngày âm", "${state.selectedInfo.lunar.monthLabel} · ${state.selectedInfo.lunar.day}")
                    if (state.selectedInfo.isFirstDayOfLunarMonth) {
                        InfoRow("Đặc biệt", "Mùng 1 âm lịch")
                    }
                    if (state.selectedInfo.isFullMoon) {
                        InfoRow("Đặc biệt", "Ngày rằm")
                    }
                    if (state.selectedHolidays.isNotEmpty()) {
                        InfoRow("Ngày lễ", state.selectedHolidays.joinToString(", "))
                    }
                }
            }
        }
        item {
            SectionCard(title = "Sự kiện ngày này") {
                if (state.selectedEvents.isEmpty()) {
                    EmptyState("Chưa có sự kiện.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.selectedEvents.forEach { event ->
                            Text("• ${event.title}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                TextButton(onClick = onOpenEvents) { Text("Thêm sự kiện") }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.DayCell(day: CalendarDay, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val container = MaterialTheme.colorScheme.surfaceVariant
    val background = when {
        day.isSelected -> primary
        day.isToday -> container
        else -> MaterialTheme.colorScheme.surface
    }
    val contentColor = when {
        day.isSelected -> MaterialTheme.colorScheme.onPrimary
        day.inCurrentMonth -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    }
    Box(
        modifier = Modifier
            .weight(1f)
            .aspectRatio(0.82f),
    ) {
        Surface(
            modifier = Modifier
                .size(44.dp)
                .align(Alignment.Center)
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(12.dp),
            color = background,
        ) {
            Column(
                modifier = Modifier.padding(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = day.date.day.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (day.isToday || day.isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = contentColor,
                )
                Text(
                    text = when {
                        day.lunar.day == 1 -> "${day.lunar.day}/${day.lunar.month}"
                        else -> day.lunar.day.toString()
                    },
                    fontSize = 9.sp,
                    color = if (day.isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else if (day.lunar.day == 1 || day.lunar.day == 15) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
        if (day.holidays.isNotEmpty() || day.hasEvent) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        color = if (day.hasEvent) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                        shape = CircleShape,
                    ),
            )
        }
    }
}
