package com.lichviet.calendar.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.lichviet.calendar.engine.Ganzhi
import com.lichviet.calendar.ui.AppViewModelFactory
import com.lichviet.calendar.ui.components.EmptyState
import com.lichviet.calendar.ui.components.InfoRow
import com.lichviet.calendar.ui.components.SectionCard

@Composable
fun AstrologyScreen(container: AppContainer, onBack: () -> Unit) {
    val viewModel: SettingsViewModel = viewModel(
        factory = remember(container) { AppViewModelFactory { SettingsViewModel(container) } },
    )
    val profile by viewModel.ageProfile.collectAsStateWithLifecycle()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                }
                Text(
                    text = "Tuổi và phong thủy",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        item {
            SectionCard(title = "Hồ sơ tuổi") {
                if (profile == null) {
                    EmptyState("Nhập ngày sinh trong Cài đặt để xem thông tin tuổi.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoRow("Năm sinh âm lịch", profile!!.lunarBirthYear.toString())
                        InfoRow("Can Chi", profile!!.canChi)
                        InfoRow("Con giáp", profile!!.animal)
                        InfoRow("Ngũ hành nạp âm", profile!!.element)
                        InfoRow("Tên nạp âm", profile!!.napAm)
                        InfoRow("Tuổi âm năm nay", profile!!.ageThisYear.toString())
                    }
                }
            }
        }
        item {
            SectionCard(title = "Quan hệ tuổi") {
                if (profile == null) {
                    EmptyState("Chưa có dữ liệu.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoRow("Tam hợp", profile!!.tamHop.joinToString(", "))
                        InfoRow("Lục hợp", profile!!.lucHop)
                        InfoRow("Tương xung", profile!!.xung)
                        InfoRow("Tương hại", profile!!.hai)
                        val branch = Ganzhi.branchIndex(profile!!.canChi.substringAfter(' '))
                        InfoRow("Chi của tuổi", Ganzhi.branches[branch])
                    }
                }
            }
        }
        item {
            SectionCard(title = "Quy tắc tính") {
                Text(
                    text = "Ứng dụng dùng quy tắc lịch Việt Nam: tuổi âm tính theo năm âm lịch của ngày sinh " +
                        "(sinh trước Tết thuộc năm trước). Tam hợp, lục hợp, lục xung và lục hại theo bảng " +
                        "12 địa chi cổ điển. Ngũ hành là nạp âm của năm sinh (bảng 60 năm). " +
                        "Các trường phái khác có thể cho kết quả khác nhau.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
