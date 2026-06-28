package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.unifix.data.request.GesuQueueItem

@Composable
internal fun GesuSectionHeader(title: String, subtitle: String) {
    SectionHeader(title = title, subtitle = subtitle)
}

@Composable
internal fun GesuQueueList(
    queue: List<GesuQueueItem>,
    selectedRequest: GesuQueueItem?,
    onSelect: (GesuQueueItem) -> Unit,
) {
    if (queue.isEmpty()) {
        EmptyState(
            icon = Icons.Outlined.Inbox,
            title = "Queue is empty",
            subtitle = "No submitted or active requests are waiting.",
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            queue.forEach { item ->
                QueueItemCard(
                    item = item,
                    isSelected = item.id == selectedRequest?.id,
                    onSelect = { onSelect(item) },
                )
            }
        }
    }
}

@Composable
private fun QueueItemCard(item: GesuQueueItem, isSelected: Boolean, onSelect: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 0.dp else 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.requestNumber,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PriorityBadge(priority = item.effectivePriority())
                    StatusChip(status = item.currentStatus)
                }
            }
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${item.office.orEmpty()} • ${item.locationBuilding} • ${item.roomArea}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            TextButton(onClick = onSelect) {
                Text(if (isSelected) "Selected" else "Review")
            }
        }
    }
}

internal fun GesuQueueItem.effectivePriority(): String {
    return priorityLevel ?: urgencyLevel
}
