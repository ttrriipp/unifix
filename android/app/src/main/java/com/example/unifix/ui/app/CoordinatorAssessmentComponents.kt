package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
                text = "Assessment",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = item.requestNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                )
                StatusChip(status = item.currentStatus)
            }
            PrioritySelector(selected = priority, onSelected = { priority = it })
            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Assessment Remarks") },
                minLines = 3,
                shape = MaterialTheme.shapes.medium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onReceive,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    enabled = !isSaving && item.currentStatus == "submitted",
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("Receive")
                }
                Button(
                    onClick = { onAssess(GesuAssessmentDraft(priority, remarks)) },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    enabled = !isSaving && item.currentStatus == "received",
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("Assess")
                }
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
