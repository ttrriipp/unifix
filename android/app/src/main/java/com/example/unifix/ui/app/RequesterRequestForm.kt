package com.example.unifix.ui.app

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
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
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var additionalRemarks by rememberSaveable { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        selectedPhotoUri = uri
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Office dropdown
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
                    label = {
                        Row {
                            Text("Office / College")
                            Text(" *", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = officeExpanded) },
                    shape = MaterialTheme.shapes.medium,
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

            // Category dropdown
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
                    label = {
                        Row {
                            Text("Maintenance Category")
                            Text(" *", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    shape = MaterialTheme.shapes.medium,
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
            FormTextField("Location / Building", locationBuilding, { locationBuilding = it }, required = true)
            FormTextField("Room / Area", roomArea, { roomArea = it }, required = true)
            FormTextField("Problem Description", description, { description = it }, singleLine = false, required = true)

            // Photo attachment section
            PhotoAttachmentSection(
                selectedUri = selectedPhotoUri,
                onPickPhoto = { photoPickerLauncher.launch("image/*") },
                onRemovePhoto = { selectedPhotoUri = null },
            )

            // Preferred schedule with date picker
            PreferredSchedulePicker(
                value = preferredSchedule,
                onValueChange = { preferredSchedule = it },
            )
            FormTextField("Contact Person", contactPerson, { contactPerson = it }, required = true)
            FormTextField("Contact Number", contactNumber, { contactNumber = it }, required = true)
            FormTextField("Additional Remarks (optional)", additionalRemarks, { additionalRemarks = it }, singleLine = false)

            if (formMessage != null) {
                InfoBanner(
                    message = formMessage,
                    type = if (formMessage.contains("submitted", ignoreCase = true) ||
                        formMessage.contains("preview", ignoreCase = true)
                    ) {
                        BannerType.Success
                    } else {
                        BannerType.Error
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
                            photoPath = selectedPhotoUri?.toString().orEmpty(),
                            additionalRemarks = additionalRemarks,
                        ),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isSubmitting,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(
                    text = if (isSubmitting) "Submitting…" else "Submit Request",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun PreferredSchedulePicker(
    value: String,
    onValueChange: (String) -> Unit,
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val datePickerState = androidx.compose.material3.rememberDatePickerState(
        selectableDates = object : androidx.compose.material3.SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val todayStart = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                    set(java.util.Calendar.MINUTE, 0)
                    set(java.util.Calendar.SECOND, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }.timeInMillis
                return utcTimeMillis >= todayStart
            }
        },
    )

    if (showPicker) {
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                            .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
                            .format(java.util.Date(millis))
                        onValueChange("$date 08:00:00")
                    }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            },
        ) {
            androidx.compose.material3.DatePicker(state = datePickerState)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Preferred Schedule (optional)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = { showPicker = true },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(
                    text = if (value.isBlank()) "Pick date" else value.take(10),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (value.isNotBlank()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Outlined.Close, contentDescription = "Clear")
                }
            }
        }
    }
}

@Composable
private fun PhotoAttachmentSection(
    selectedUri: Uri?,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Photo (optional)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
        )

        if (selectedUri != null) {
            // Show preview
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = selectedUri,
                    contentDescription = "Attached photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = MaterialTheme.shapes.medium,
                        ),
                    contentScale = ContentScale.Crop,
                )
                IconButton(
                    onClick = onRemovePhoto,
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "Remove photo",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        } else {
            OutlinedButton(
                onClick = onPickPhoto,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                Icon(
                    Icons.Outlined.AddAPhoto,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text("  Add Photo", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
