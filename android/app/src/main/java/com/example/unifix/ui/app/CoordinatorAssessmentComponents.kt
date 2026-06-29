package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.unifix.data.request.GesuAssessmentDraft
import com.example.unifix.data.request.GesuQueueItem

@Composable
internal fun AssessmentPanel(
    item: GesuQueueItem,
    isSaving: Boolean,
    onReceive: () -> Unit,
    onAssess: (GesuAssessmentDraft) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Request info header
        RequestInfoHeader(item)

        // Status-based action section
        when (item.currentStatus) {
            "submitted" -> ReceiveSection(isSaving = isSaving, onReceive = onReceive)
            "received", "reopened" -> AssessSection(item = item, isSaving = isSaving, onAssess = onAssess)
            "assessed" -> {
                InfoBanner("Request has been assessed. Ready to schedule.", type = BannerType.Success)
            }
            "scheduled" -> {
                InfoBanner("Request is scheduled and assigned.", type = BannerType.Success)
            }
            else -> {
                InfoBanner("Status: ${item.currentStatus.replaceFirstChar { it.titlecase() }}", type = BannerType.Info)
            }
        }
    }
}

@Composable
private fun RequestInfoHeader(item: GesuQueueItem) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Request number + status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.requestNumber,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                StatusChip(status = item.currentStatus)
            }

            // Description
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Photo
            if (!item.photoPath.isNullOrBlank()) {
                coil.compose.AsyncImage(
                    model = buildCoordinatorPhotoUrl(item.photoPath),
                    contentDescription = "Request photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(MaterialTheme.shapes.medium),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Location
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    Icons.Outlined.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${item.locationBuilding} • ${item.roomArea}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Office + Requester
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    Icons.Outlined.Person,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${item.office.orEmpty()} • ${item.requestedBy.orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Priority + category
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PriorityBadge(priority = item.effectivePriority())
                if (!item.category.isNullOrBlank()) {
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceiveSection(isSaving: Boolean, onReceive: () -> Unit) {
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
            Text(
                text = "Receive Request",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Acknowledge this request to begin assessment.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onReceive,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isSaving,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text("Mark as Received", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun AssessSection(
    item: GesuQueueItem,
    isSaving: Boolean,
    onAssess: (GesuAssessmentDraft) -> Unit,
) {
    var priority by rememberSaveable(item.id) { mutableStateOf(item.effectivePriority()) }
    var remarks by rememberSaveable(item.id) { mutableStateOf(item.assessmentRemarks.orEmpty()) }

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
            Text(
                text = "Assess Request",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Set the priority level and add assessment remarks.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PrioritySelector(selected = priority, onSelected = { priority = it })
            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Assessment Remarks") },
                minLines = 3,
                shape = MaterialTheme.shapes.medium,
            )
            Button(
                onClick = { onAssess(GesuAssessmentDraft(priority, remarks)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isSaving,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text("Submit Assessment", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun PrioritySelector(selected: String, onSelected: (String) -> Unit) {
    val options = listOf("low", "normal", "high", "emergency")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Priority Level",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selected == option,
                    onClick = { onSelected(option) },
                    label = {
                        Text(
                            text = option.replaceFirstChar { it.titlecase() },
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = priorityColor(option).copy(alpha = 0.12f),
                        selectedLabelColor = priorityColor(option),
                    ),
                )
            }
        }
    }
}

private fun buildCoordinatorPhotoUrl(photoPath: String): String {
    val baseUrl = DefaultApiBaseUrl.removeSuffix("/api/v1").removeSuffix("/api")
    return "$baseUrl/storage/$photoPath"
}
