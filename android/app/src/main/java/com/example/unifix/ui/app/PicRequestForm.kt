package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.unifix.data.request.MaintenanceRequestDraft
import com.example.unifix.data.request.RequestMasterData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RequestForm(
    masterData: RequestMasterData,
    initialContactPerson: String,
    isSubmitting: Boolean,
    formMessage: String?,
    onSubmit: (MaintenanceRequestDraft) -> Unit,
) {
    var selectedOffice by remember { mutableStateOf(masterData.offices.firstOrNull()) }
    var selectedCategory by remember { mutableStateOf(masterData.categories.firstOrNull()) }
    var officeExpanded by rememberSaveable { mutableStateOf(false) }
    var categoryExpanded by rememberSaveable { mutableStateOf(false) }
    var urgency by rememberSaveable { mutableStateOf("normal") }
    var locationBuilding by rememberSaveable { mutableStateOf(selectedOffice?.building.orEmpty()) }
    var roomArea by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var preferredSchedule by rememberSaveable { mutableStateOf("") }
    var contactPerson by rememberSaveable { mutableStateOf(initialContactPerson) }
    var contactNumber by rememberSaveable { mutableStateOf("") }
    var photoPath by rememberSaveable { mutableStateOf("") }
    var additionalRemarks by rememberSaveable { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExposedDropdownMenuBox(
                expanded = officeExpanded,
                onExpandedChange = { officeExpanded = it },
            ) {
                OutlinedTextField(
                    value = selectedOffice?.name.orEmpty(),
                    onValueChange = {},
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                        .fillMaxWidth(),
                    readOnly = true,
                    label = { Text("Office / College") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = officeExpanded) },
                )
                ExposedDropdownMenu(
                    expanded = officeExpanded,
                    onDismissRequest = { officeExpanded = false },
                ) {
                    masterData.offices.forEach { office ->
                        DropdownMenuItem(
                            text = { Text(office.name) },
                            onClick = {
                                selectedOffice = office
                                locationBuilding = office.building.orEmpty()
                                officeExpanded = false
                            },
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it },
            ) {
                OutlinedTextField(
                    value = selectedCategory?.name.orEmpty(),
                    onValueChange = {},
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                        .fillMaxWidth(),
                    readOnly = true,
                    label = { Text("Maintenance Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false },
                ) {
                    masterData.categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.name) },
                            onClick = {
                                selectedCategory = category
                                categoryExpanded = false
                            },
                        )
                    }
                }
            }

            UrgencySelector(selected = urgency, onSelected = { urgency = it })
            FormTextField("Location / Building", locationBuilding, { locationBuilding = it })
            FormTextField("Room / Area", roomArea, { roomArea = it })
            FormTextField("Problem Description", description, { description = it }, singleLine = false)
            FormTextField("Preferred Schedule (optional)", preferredSchedule, { preferredSchedule = it })
            FormTextField("Contact Person", contactPerson, { contactPerson = it })
            FormTextField("Contact Number", contactNumber, { contactNumber = it })
            FormTextField("Photo Path (optional)", photoPath, { photoPath = it })
            FormTextField("Additional Remarks (optional)", additionalRemarks, { additionalRemarks = it }, singleLine = false)

            if (formMessage != null) {
                Text(
                    text = formMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (formMessage.contains("submitted", ignoreCase = true) ||
                        formMessage.contains("preview", ignoreCase = true)
                    ) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }

            Button(
                onClick = {
                    onSubmit(
                        MaintenanceRequestDraft(
                            officeId = selectedOffice?.id,
                            categoryId = selectedCategory?.id,
                            locationBuilding = locationBuilding,
                            roomArea = roomArea,
                            description = description,
                            urgencyLevel = urgency,
                            preferredSchedule = preferredSchedule,
                            contactPerson = contactPerson,
                            contactNumber = contactNumber,
                            photoPath = photoPath,
                            additionalRemarks = additionalRemarks,
                        ),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(vertical = 12.dp),
            ) {
                Text(if (isSubmitting) "Submitting..." else "Submit Request")
            }
        }
    }
}
