package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Schedule and Assignment",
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
            )
            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Schedule Remarks") },
                minLines = 2,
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
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving && item.currentStatus == "assessed",
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(vertical = 12.dp),
            ) {
                Text("Schedule Request")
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
        )
        if (personnelOptions.isEmpty()) {
            StatusBand("No active maintenance personnel available.")
        } else {
            personnelOptions.forEach { option ->
                TextButton(
                    onClick = { onSelect(option) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = if (selectedPersonnelId == option.id) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = option.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = option.contactNumber.orEmpty(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private fun assignmentSummary(item: GesuQueueItem): String {
    return if (item.assignedToName == null) {
        "${item.requestNumber} / ${item.currentStatus.replaceFirstChar { it.titlecase() }}"
    } else {
        "${item.requestNumber} / ${item.assignedToName} / ${item.scheduledAt.orEmpty()}"
    }
}
