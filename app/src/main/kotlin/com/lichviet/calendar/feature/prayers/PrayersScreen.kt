package com.lichviet.calendar.feature.prayers

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.lichviet.calendar.data.prayers.Prayer
import com.lichviet.calendar.data.prayers.PrayerCategory
import com.lichviet.calendar.ui.AppViewModelFactory
import com.lichviet.calendar.ui.components.EmptyState
import com.lichviet.calendar.ui.components.SectionCard

@Composable
fun PrayersScreen(
    container: AppContainer,
    onOpenPrayer: (String) -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: PrayersViewModel = viewModel(
        factory = remember(container) { AppViewModelFactory { PrayersViewModel(container) } },
    )
    val query by viewModel.query.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()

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
                    text = "Văn khấn",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::updateQuery,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Tìm bài văn khấn") },
            )
        }
        PrayerCategory.entries.forEach { category ->
            val categoryPrayers = results.filter { it.category == category }
            if (categoryPrayers.isNotEmpty()) {
                item(key = "header-${category.name}") {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                items(categoryPrayers, key = { it.id }) { prayer ->
                    PrayerRow(prayer = prayer, onClick = { onOpenPrayer(prayer.id) })
                }
            }
        }
        if (results.isEmpty()) {
            item { SectionCard { EmptyState("Không tìm thấy bài văn khấn phù hợp.") } }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun PrayerRow(prayer: Prayer, onClick: () -> Unit) {
    SectionCard(modifier = Modifier.clickable(onClick = onClick)) {
        Column {
            Text(
                text = prayer.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = prayer.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            AssistChip(onClick = onClick, label = { Text(prayer.whenToUse) })
        }
    }
}
