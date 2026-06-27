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
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Assessment",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${item.requestNumber} / ${item.currentStatus.replaceFirstChar { it.titlecase() }}",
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
            )
            AssessmentActions(
                isSaving = isSaving,
                currentStatus = item.currentStatus,
                onReceive = onReceive,
                onAssess = { onAssess(GesuAssessmentDraft(priority, remarks)) },
            )
        }
    }
}

@Composable
private fun AssessmentActions(
    isSaving: Boolean,
    currentStatus: String,
    onReceive: () -> Unit,
    onAssess: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onReceive,
            modifier = Modifier.weight(1f),
            enabled = !isSaving && currentStatus == "submitted",
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
        ) {
            Text("Receive")
        }
        Button(
            onClick = onAssess,
            modifier = Modifier.weight(1f),
            enabled = !isSaving && currentStatus == "received",
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            Text("Assess")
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
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            options.forEach { option ->
                TextButton(
                    onClick = { onSelected(option) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = if (selected == option) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                    ),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = option.replaceFirstChar { it.titlecase() },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
