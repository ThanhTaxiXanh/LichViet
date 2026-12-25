package com.lichviet.calendar.feature.weather

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.common.Formatters
import com.lichviet.calendar.data.weather.DailyForecast
import com.lichviet.calendar.data.weather.HourlyForecast
import com.lichviet.calendar.data.weather.WeatherSnapshot
import com.lichviet.calendar.ui.AppViewModelFactory
import com.lichviet.calendar.ui.components.EmptyState
import com.lichviet.calendar.ui.components.ErrorBox
import com.lichviet.calendar.ui.components.LoadingBox
import com.lichviet.calendar.ui.components.SectionCard
import com.lichviet.calendar.ui.components.StatChip

@Composable
fun WeatherScreen(container: AppContainer) {
    val viewModel: WeatherViewModel = viewModel(
        factory = remember(container) { AppViewModelFactory { WeatherViewModel(container) } },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) viewModel.useCurrentLocation(forceRefresh = true)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        item {
            SectionCard(title = "Tìm địa điểm") {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::updateQuery,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = { Text("Nhập tên thành phố, ví dụ Hà Nội") },
                )
                if (state.searching) LoadingBox(text = "Đang tìm…")
                if (state.searchResults.isNotEmpty()) {
                    Column {
                        state.searchResults.forEach { result ->
                            TextButton(
                                onClick = { viewModel.selectPlace(result) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = listOfNotNull(result.name, result.admin1, result.country)
                                        .filter { it.isNotBlank() }
                                        .joinToString(", "),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (state.hasLocationPermission) {
                                viewModel.useCurrentLocation(forceRefresh = true)
                            } else {
                                permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        },
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Vị trí của tôi")
                    }
                    TextButton(onClick = { viewModel.clearSavedLocation() }) {
                        Text("Xóa địa điểm")
                    }
                }
            }
        }
        item {
            SectionCard(
                title = state.snapshot?.locationName?.ifBlank { "Thời tiết" } ?: "Thời tiết",
                trailing = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Làm mới")
                    }
                },
            ) {
                when {
                    state.loading -> LoadingBox()
                    state.error != null && state.snapshot == null -> ErrorBox(
                        message = state.error ?: "",
                        onRetry = viewModel::refresh,
                    )
                    state.snapshot != null -> CurrentWeather(state.snapshot!!, state.error)
                    else -> EmptyState("Chưa có dữ liệu thời tiết.")
                }
            }
        }
        val snapshot = state.snapshot
        if (snapshot != null) {
            item {
                SectionCard(title = "Dự báo theo giờ") {
                    if (snapshot.hourly.isEmpty()) {
                        EmptyState("Chưa có dữ liệu theo giờ.")
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(snapshot.hourly) { hour -> HourItem(hour) }
                        }
                    }
                }
            }
            item {
                SectionCard(title = "Dự báo 7 ngày") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        snapshot.daily.forEach { day -> DayRow(day) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrentWeather(snapshot: WeatherSnapshot, error: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(snapshot.icon, style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = Formatters.temperature(snapshot.temperature),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(snapshot.description, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Cảm giác như ${Formatters.temperature(snapshot.apparentTemperature)} · " +
                        "Cao ${Formatters.temperature(snapshot.high)} / Thấp ${Formatters.temperature(snapshot.low)}",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatChip("Độ ẩm", "${snapshot.humidity ?: "--"}%")
            StatChip("Gió", "${snapshot.windSpeed?.toInt() ?: "--"} km/h")
            StatChip("UV", snapshot.uvIndex?.toInt()?.toString() ?: "--")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatChip("AQI", snapshot.aqi?.toString() ?: "--")
            StatChip("Chất lượng", snapshot.aqiLabel ?: "--")
        }
        Text(
            text = if (snapshot.fromCache) {
                "Đang dùng dữ liệu đã lưu · ${Formatters.updatedAt(snapshot.updatedAtMillis)}"
            } else {
                "Cập nhật ${Formatters.updatedAt(snapshot.updatedAtMillis)}"
            },
            style = MaterialTheme.typography.labelMedium,
        )
        if (error != null) ErrorBox(message = error, onRetry = null)
    }
}

@Composable
private fun HourItem(hour: HourlyForecast) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = hour.time.takeLast(5),
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = com.lichviet.calendar.data.weather.WeatherCode.icon(hour.weatherCode),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = Formatters.temperature(hour.temperature),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun DayRow(day: DailyForecast) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(day.icon, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(day.date, style = MaterialTheme.typography.bodyMedium)
            Text(day.description, style = MaterialTheme.typography.labelMedium)
        }
        Text(
            text = "${Formatters.temperature(day.high)} / ${Formatters.temperature(day.low)}",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
