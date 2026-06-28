package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.unifix.data.request.PersonnelTaskItem
import com.example.unifix.data.request.WorkUpdateDraft

@Composable
internal fun TechnicianWorkPanel(
    task: PersonnelTaskItem,
    hasRecordedAction: Boolean,
    isSaving: Boolean,
    onStart: (String) -> Unit,
    onRecordUpdate: (WorkUpdateDraft) -> Unit,
    onComplete: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Task info header
        TaskInfoHeader(task)

        // Contextual action based on status
        when (task.currentStatus) {
            "scheduled" -> StartWorkSection(isSaving = isSaving, onStart = onStart)
            "in_progress" -> {
                WorkUpdateSection(
                    task = task,
                    hasRecordedAction = hasRecordedAction,
                    isSaving = isSaving,
                    onRecordUpdate = onRecordUpdate,
                    onComplete = onComplete,
                )
            }
            "completed" -> {
                InfoBanner("This task has been completed.", type = BannerType.Success)
            }
            else -> {
                InfoBanner("Task status: ${task.currentStatus}", type = BannerType.Info)
            }
        }
    }
}

@Composable
private fun TaskInfoHeader(task: PersonnelTaskItem) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = task.requestNumber,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                StatusChip(status = task.currentStatus)
            }

            Text(
                text = task.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Photo
            if (!task.photoPath.isNullOrBlank()) {
                coil.compose.AsyncImage(
                    model = buildTechnicianPhotoUrl(task.photoPath),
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
                    text = "${task.office.orEmpty()} • ${task.locationBuilding} • ${task.roomArea}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Schedule
            if (!task.scheduledAt.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatScheduleDisplay(task.scheduledAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Priority badge
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PriorityBadge(priority = task.priorityLevel.orEmpty())
                if (!task.category.isNullOrBlank()) {
                    Text(
                        text = task.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun StartWorkSection(isSaving: Boolean, onStart: (String) -> Unit) {
    var remarks by rememberSaveable { mutableStateOf("") }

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
                text = "Start Work",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Begin working on this task. Add any initial remarks below.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Remarks (optional)") },
                minLines = 2,
                shape = MaterialTheme.shapes.medium,
            )
            Button(
                onClick = { onStart(remarks) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isSaving,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text("Start Work", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun WorkUpdateSection(
    task: PersonnelTaskItem,
    hasRecordedAction: Boolean,
    isSaving: Boolean,
    onRecordUpdate: (WorkUpdateDraft) -> Unit,
    onComplete: (String) -> Unit,
) {
    var actionTaken by rememberSaveable(task.id) { mutableStateOf("") }
    var workRemarks by rememberSaveable(task.id) { mutableStateOf("") }
    var materialName by rememberSaveable(task.id) { mutableStateOf("") }
    var materialQuantity by rememberSaveable(task.id) { mutableStateOf("") }
    var materialUnit by rememberSaveable(task.id) { mutableStateOf("") }
    var materialRemarks by rememberSaveable(task.id) { mutableStateOf("") }
    var completionRemarks by rememberSaveable(task.id) { mutableStateOf("") }

    // Work update card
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
                text = "Record Work Update",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Describe the work performed and any materials used.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = actionTaken,
                onValueChange = { actionTaken = it },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Row {
                        Text("Action Taken")
                        Text(" *", color = MaterialTheme.colorScheme.error)
                    }
                },
                minLines = 3,
                shape = MaterialTheme.shapes.medium,
            )
            OutlinedTextField(
                value = workRemarks,
                onValueChange = { workRemarks = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Work Remarks (optional)") },
                minLines = 2,
                shape = MaterialTheme.shapes.medium,
            )

            // Materials section
            Text(
                text = "Materials Used",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = materialName,
                    onValueChange = { materialName = it },
                    modifier = Modifier.weight(2f),
                    label = { Text("Material") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                )
                OutlinedTextField(
                    value = materialQuantity,
                    onValueChange = { materialQuantity = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Qty") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = materialUnit,
                    onValueChange = { materialUnit = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Unit") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                )
                OutlinedTextField(
                    value = materialRemarks,
                    onValueChange = { materialRemarks = it },
                    modifier = Modifier.weight(2f),
                    label = { Text("Notes") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                )
            }

            Button(
                onClick = {
                    onRecordUpdate(
                        WorkUpdateDraft(
                            actionTaken = actionTaken,
                            remarks = workRemarks,
                            materials = materialDrafts(materialName, materialQuantity, materialUnit, materialRemarks),
                        ),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                enabled = !isSaving && actionTaken.isNotBlank(),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text("Save Update")
            }
        }
    }

    // Completion card (separate from update)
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
                text = "Complete Task",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (!hasRecordedAction) {
                InfoBanner(
                    "Record at least one work update before marking complete.",
                    type = BannerType.Warning,
                )
            } else {
                Text(
                    text = "Work update recorded. You can now mark this task as completed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedTextField(
                value = completionRemarks,
                onValueChange = { completionRemarks = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Completion Remarks (optional)") },
                minLines = 2,
                shape = MaterialTheme.shapes.medium,
            )
            Button(
                onClick = { onComplete(completionRemarks) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isSaving && hasRecordedAction,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                ),
            ) {
                Text("Mark Completed", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private fun formatScheduleDisplay(raw: String): String {
    return try {
        val input = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
            .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
        val output = java.text.SimpleDateFormat("MMM d, yyyy • h:mm a", java.util.Locale.US)
        val date = input.parse(raw.take(19)) ?: return raw
        output.format(date)
    } catch (_: Exception) {
        raw.take(16).replace("T", " ")
    }
}

private fun buildTechnicianPhotoUrl(photoPath: String): String {
    val baseUrl = DefaultApiBaseUrl.removeSuffix("/api/v1").removeSuffix("/api")
    return "$baseUrl/storage/$photoPath"
}
