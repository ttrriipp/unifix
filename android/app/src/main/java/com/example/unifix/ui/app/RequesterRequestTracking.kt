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
import com.example.unifix.data.request.MaintenanceRequestSummary

@Composable
internal fun StatusBand(message: String, isError: Boolean = false) {
    InfoBanner(
        message = message,
        type = if (isError) BannerType.Error else BannerType.Info,
    )
}

@Composable
internal fun EmptyRequestList() {
    EmptyState(
        icon = Icons.Outlined.Inbox,
        title = "No requests yet",
        subtitle = "Submitted requests will appear here.",
    )
}

@Composable
internal fun RecentRequestRow(
    request: MaintenanceRequestSummary,
    isSelected: Boolean = false,
    actionLabel: String = "Give Feedback",
    onSelect: (() -> Unit)? = null,
) {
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
                    text = request.requestNumber,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                StatusChip(status = request.currentStatus)
            }
            Text(
                text = request.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${request.locationBuilding} • ${request.roomArea}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (onSelect != null) {
                TextButton(onClick = onSelect) {
                    Text(if (isSelected) "Selected" else actionLabel)
                }
            }
        }
    }
}

@Composable
internal fun RequestDetailPanel(
    request: MaintenanceRequestSummary,
    onFeedback: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = request.requestNumber,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                StatusChip(status = request.currentStatus)
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailField("Location", "${request.locationBuilding} / ${request.roomArea}")
                DetailField("Urgency", request.urgencyLevel.replaceFirstChar { it.titlecase() })
                DetailField("Contact", "${request.contactPerson} / ${request.contactNumber}")
            }

            Text(
                text = request.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            TextButton(
                onClick = onFeedback,
                enabled = request.currentStatus == "completed",
            ) {
                Text("Give Feedback")
            }
        }
    }
}
