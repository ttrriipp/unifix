package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.unifix.data.request.MaterialDraft

@Composable
internal fun WorkUpdateInputs(
    actionTaken: String,
    onActionTakenChange: (String) -> Unit,
    workRemarks: String,
    onWorkRemarksChange: (String) -> Unit,
    materialName: String,
    onMaterialNameChange: (String) -> Unit,
    materialQuantity: String,
    onMaterialQuantityChange: (String) -> Unit,
    materialUnit: String,
    onMaterialUnitChange: (String) -> Unit,
    materialRemarks: String,
    onMaterialRemarksChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = actionTaken,
        onValueChange = onActionTakenChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Action Taken") },
        minLines = 3,
        shape = MaterialTheme.shapes.medium,
    )
    OutlinedTextField(
        value = workRemarks,
        onValueChange = onWorkRemarksChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Work Remarks") },
        minLines = 2,
        shape = MaterialTheme.shapes.medium,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = materialName,
            onValueChange = onMaterialNameChange,
            modifier = Modifier.weight(1f),
            label = { Text("Material") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
        )
        OutlinedTextField(
            value = materialQuantity,
            onValueChange = onMaterialQuantityChange,
            modifier = Modifier.weight(1f),
            label = { Text("Qty") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = materialUnit,
            onValueChange = onMaterialUnitChange,
            modifier = Modifier.weight(1f),
            label = { Text("Unit") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
        )
        OutlinedTextField(
            value = materialRemarks,
            onValueChange = onMaterialRemarksChange,
            modifier = Modifier.weight(1f),
            label = { Text("Material Remarks") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
        )
    }
}

internal fun materialDrafts(name: String, quantity: String, unit: String, remarks: String): List<MaterialDraft> {
    return if (name.isBlank() && quantity.isBlank() && unit.isBlank()) {
        emptyList()
    } else {
        listOf(MaterialDraft(materialName = name, quantity = quantity, unit = unit, remarks = remarks))
    }
}
