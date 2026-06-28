package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.unifix.data.request.PersonnelTaskItem
import com.example.unifix.data.request.WorkUpdateDraft

@Composable
internal fun PersonnelWorkPanel(
    task: PersonnelTaskItem,
    hasRecordedAction: Boolean,
    isSaving: Boolean,
    onStart: (String) -> Unit,
    onRecordUpdate: (WorkUpdateDraft) -> Unit,
    onComplete: (String) -> Unit,
) {
    var startRemarks by rememberSaveable(task.id) { mutableStateOf("") }
    var actionTaken by rememberSaveable(task.id) { mutableStateOf("") }
    var workRemarks by rememberSaveable(task.id) { mutableStateOf("") }
    var materialName by rememberSaveable(task.id) { mutableStateOf("") }
    var materialQuantity by rememberSaveable(task.id) { mutableStateOf("") }
    var materialUnit by rememberSaveable(task.id) { mutableStateOf("") }
    var materialRemarks by rememberSaveable(task.id) { mutableStateOf("") }
    var completionRemarks by rememberSaveable(task.id) { mutableStateOf("") }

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
                text = "Work Update",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${task.requestNumber} / ${task.currentStatus.replaceFirstChar { it.titlecase() }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StartControls(
                remarks = startRemarks,
                onRemarksChange = { startRemarks = it },
                enabled = !isSaving && task.currentStatus == "scheduled",
                onStart = { onStart(startRemarks) },
            )
            WorkUpdateInputs(
                actionTaken = actionTaken,
                onActionTakenChange = { actionTaken = it },
                workRemarks = workRemarks,
                onWorkRemarksChange = { workRemarks = it },
                materialName = materialName,
                onMaterialNameChange = { materialName = it },
                materialQuantity = materialQuantity,
                onMaterialQuantityChange = { materialQuantity = it },
                materialUnit = materialUnit,
                onMaterialUnitChange = { materialUnit = it },
                materialRemarks = materialRemarks,
                onMaterialRemarksChange = { materialRemarks = it },
            )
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
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving && task.currentStatus == "in_progress",
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text("Record Work Update")
            }
            OutlinedTextField(
                value = completionRemarks,
                onValueChange = { completionRemarks = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Completion Remarks") },
                minLines = 2,
            )
            Button(
                onClick = { onComplete(completionRemarks) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving && task.currentStatus == "in_progress" && hasRecordedAction,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text("Mark Completed")
            }
        }
    }
}

@Composable
private fun StartControls(
    remarks: String,
    onRemarksChange: (String) -> Unit,
    enabled: Boolean,
    onStart: () -> Unit,
) {
    OutlinedTextField(
        value = remarks,
        onValueChange = onRemarksChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Start Remarks") },
        minLines = 2,
    )
    Button(
        onClick = onStart,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
    ) {
        Text("Start Work")
    }
}
