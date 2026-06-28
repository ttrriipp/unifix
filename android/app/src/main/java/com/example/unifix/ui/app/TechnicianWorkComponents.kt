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
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Work Update",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = task.requestNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                )
                StatusChip(status = task.currentStatus)
            }

            // Start section
            OutlinedTextField(
                value = startRemarks,
                onValueChange = { startRemarks = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Start Remarks") },
                minLines = 2,
                shape = MaterialTheme.shapes.medium,
            )
            OutlinedButton(
                onClick = { onStart(startRemarks) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                enabled = !isSaving && task.currentStatus == "scheduled",
                shape = MaterialTheme.shapes.medium,
            ) {
                Text("Start Work")
            }

            // Work update inputs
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                enabled = !isSaving && task.currentStatus == "in_progress",
                shape = MaterialTheme.shapes.medium,
            ) {
                Text("Record Work Update")
            }

            // Completion
            OutlinedTextField(
                value = completionRemarks,
                onValueChange = { completionRemarks = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Completion Remarks") },
                minLines = 2,
                shape = MaterialTheme.shapes.medium,
            )
            Button(
                onClick = { onComplete(completionRemarks) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isSaving && task.currentStatus == "in_progress" && hasRecordedAction,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text("Mark Completed", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
