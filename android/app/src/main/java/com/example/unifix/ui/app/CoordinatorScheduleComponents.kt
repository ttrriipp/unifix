package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.unifix.data.request.GesuQueueItem
import com.example.unifix.data.request.GesuScheduleDraft
import com.example.unifix.data.request.PersonnelOption

@Composable
internal fun SchedulePanel(
    item: GesuQueueItem,
    personnelOptions: List<PersonnelOption>,
    isSaving: Boolean,
    onSchedule: (GesuScheduleDraft) -> Unit,
) {
    var selectedPersonnelId by rememberSaveable(item.id) { mutableStateOf(item.assignedToId) }
    var scheduledAt by rememberSaveable(item.id) { mutableStateOf(item.scheduledAt.orEmpty()) }
    var remarks by rememberSaveable(item.id) { mutableStateOf("") }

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
                text = "Schedule & Assignment",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = assignmentSummary(item),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PersonnelSelector(
                personnelOptions = personnelOptions,
                selectedPersonnelId = selectedPersonnelId,
                onSelect = { selectedPersonnelId = it.id },
            )
            OutlinedTextField(
                value = scheduledAt,
                onValueChange = { scheduledAt = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Schedule Date/Time") },
                placeholder = { Text("2026-06-28 09:30:00") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
            )
            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Schedule Remarks") },
                minLines = 2,
                shape = MaterialTheme.shapes.medium,
            )
            Button(
                onClick = {
                    onSchedule(
                        GesuScheduleDraft(
                            assignedToUserId = selectedPersonnelId,
                            scheduledAt = scheduledAt,
                            scheduleRemarks = remarks,
                        ),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isSaving && item.currentStatus == "assessed",
                shape = MaterialTheme.shapes.medium,
            ) {
                Text("Schedule Request", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun PersonnelSelector(
    personnelOptions: List<PersonnelOption>,
    selectedPersonnelId: Long?,
    onSelect: (PersonnelOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Assigned Personnel",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
        )
        if (personnelOptions.isEmpty()) {
            InfoBanner("No active maintenance personnel available.", type = BannerType.Warning)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                personnelOptions.forEach { option ->
                    FilterChip(
                        selected = selectedPersonnelId == option.id,
                        onClick = { onSelect(option) },
                        label = {
                            Column {
                                Text(
                                    text = option.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (!option.contactNumber.isNullOrBlank()) {
                                    Text(
                                        text = option.contactNumber,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }
        }
    }
}

private fun assignmentSummary(item: GesuQueueItem): String {
    return if (item.assignedToName == null) {
        "${item.requestNumber} • ${item.currentStatus.replaceFirstChar { it.titlecase() }}"
    } else {
        "${item.requestNumber} • ${item.assignedToName} • ${item.scheduledAt.orEmpty()}"
    }
}
