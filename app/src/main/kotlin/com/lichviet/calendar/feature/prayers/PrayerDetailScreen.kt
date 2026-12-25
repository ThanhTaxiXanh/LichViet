package com.lichviet.calendar.feature.prayers

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.data.prayers.Prayer
import com.lichviet.calendar.data.prayers.PrayerLibrary
import com.lichviet.calendar.ui.AppViewModelFactory
import com.lichviet.calendar.ui.components.EmptyState
import com.lichviet.calendar.ui.components.InfoRow
import com.lichviet.calendar.ui.components.SectionCard

@Composable
fun PrayerDetailScreen(container: AppContainer, prayerId: String, onBack: () -> Unit) {
    val viewModel: PrayersViewModel = viewModel(
        factory = remember(container) { AppViewModelFactory { PrayersViewModel(container) } },
    )
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val prayer: Prayer? = remember(prayerId) { PrayerLibrary.byId(prayerId) }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    val text = remember(prayer, settings) {
        prayer?.let { viewModel.render(it) }.orEmpty()
    }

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
                    text = prayer?.title ?: "Văn khấn",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        if (prayer == null) {
            item { SectionCard { EmptyState("Không tìm thấy bài văn khấn.") } }
        } else {
            item {
                SectionCard(title = "Thông tin bài khấn") {
                    InfoRow("Thời điểm dùng", prayer.whenToUse)
                    InfoRow("Chủ lễ", settings.prayerOfficiant.ifBlank { "Chưa nhập" })
                    InfoRow("Địa chỉ", settings.prayerAddress.ifBlank { "Chưa nhập" })
                }
            }
            item {
                SectionCard(title = "Nội dung") {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(text))
                            copied = true
                        },
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null)
                        Spacer(Modifier.height(0.dp))
                        Text(if (copied) "Đã sao chép" else "Sao chép")
                    }
                    TextButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, prayer.title)
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, "Chia sẻ văn khấn"))
                            }
                        },
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Text("Chia sẻ")
                    }
                }
            }
        }
    }
}
