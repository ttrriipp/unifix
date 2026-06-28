package com.example.unifix.ui.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.unifix.data.auth.AuthSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AdminOffice(
    val id: Long,
    val name: String,
    val building: String?,
    val contactPerson: String?,
    val contactNumber: String?,
    val status: String,
)

@Composable
fun AdminOfficesScreen(
    session: AuthSession?,
    modifier: Modifier = Modifier,
) {
    val token = session?.token
    val coroutineScope = rememberCoroutineScope()
    val offices = remember { mutableStateListOf<AdminOffice>() }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var showForm by rememberSaveable { mutableStateOf(false) }
    var editingOffice by remember { mutableStateOf<AdminOffice?>(null) }
    var formMessage by rememberSaveable { mutableStateOf<String?>(null) }

    fun loadOffices() {
        if (token == null) return
        coroutineScope.launch {
            isLoading = true
            withContext(Dispatchers.IO) {
                try {
                    val conn = java.net.URL("$DefaultApiBaseUrl/offices").openConnection() as java.net.HttpURLConnection
                    conn.setRequestProperty("Authorization", "Bearer $token")
                    conn.setRequestProperty("Accept", "application/json")
                    val response = conn.inputStream.bufferedReader().readText()
                    conn.disconnect()
                    val parsed = parseOfficesResponse(response)
                    withContext(Dispatchers.Main) {
                        offices.clear()
                        offices.addAll(parsed)
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) { errorMessage = e.message }
                }
            }
            isLoading = false
        }
    }

    LaunchedEffect(token) { loadOffices() }

    if (showForm) {
        OfficeForm(
            existingOffice = editingOffice,
            token = token,
            onSuccess = { msg ->
                formMessage = msg
                showForm = false
                editingOffice = null
                loadOffices()
            },
            onCancel = { showForm = false; editingOffice = null },
        )
    } else {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { editingOffice = null; showForm = true },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("  Add Office")
            }

            if (formMessage != null) {
                InfoBanner(formMessage.orEmpty(), type = BannerType.Success)
            }
            if (isLoading) { LoadingContent("Loading offices…") }
            if (errorMessage != null) { InfoBanner(errorMessage.orEmpty(), type = BannerType.Error) }

            Text("${offices.size} office${if (offices.size != 1) "s" else ""}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (offices.isEmpty() && !isLoading) {
                EmptyState(icon = Icons.Outlined.Inbox, title = "No offices", subtitle = "Add offices/departments here.")
            }

            offices.forEach { office ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { editingOffice = office; showForm = true },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(office.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            StatusChip(status = office.status)
                        }
                        if (!office.building.isNullOrBlank()) {
                            Text(office.building, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!office.contactPerson.isNullOrBlank()) {
                            Text("${office.contactPerson} • ${office.contactNumber.orEmpty()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficeForm(
    existingOffice: AdminOffice?,
    token: String?,
    onSuccess: (String) -> Unit,
    onCancel: () -> Unit,
) {
    val isEditing = existingOffice != null
    var name by rememberSaveable { mutableStateOf(existingOffice?.name.orEmpty()) }
    var building by rememberSaveable { mutableStateOf(existingOffice?.building.orEmpty()) }
    var contactPerson by rememberSaveable { mutableStateOf(existingOffice?.contactPerson.orEmpty()) }
    var contactNumber by rememberSaveable { mutableStateOf(existingOffice?.contactNumber.orEmpty()) }
    var selectedStatus by rememberSaveable { mutableStateOf(existingOffice?.status ?: "active") }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(if (isEditing) "Edit Office" else "Create Office", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        FormTextField("Office Name", name, { name = it }, required = true)
        FormTextField("Building", building, { building = it })
        FormTextField("Contact Person", contactPerson, { contactPerson = it })
        FormTextField("Contact Number", contactNumber, { contactNumber = it })

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Status", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("active", "inactive").forEach { status ->
                    FilterChip(selected = selectedStatus == status, onClick = { selectedStatus = status }, label = { Text(status.replaceFirstChar { it.titlecase() }) })
                }
            }
        }

        if (errorMessage != null) { InfoBanner(errorMessage.orEmpty(), type = BannerType.Error) }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f).height(48.dp), shape = MaterialTheme.shapes.medium) { Text("Cancel") }
            Button(
                onClick = {
                    if (token == null) return@Button
                    isSaving = true
                    coroutineScope.launch {
                        withContext(Dispatchers.IO) {
                            try {
                                val apiUrl = if (isEditing) "$DefaultApiBaseUrl/admin/offices/${existingOffice!!.id}" else "$DefaultApiBaseUrl/admin/offices"
                                val conn = java.net.URL(apiUrl).openConnection() as java.net.HttpURLConnection
                                conn.requestMethod = if (isEditing) "PATCH" else "POST"
                                conn.doOutput = true
                                conn.setRequestProperty("Authorization", "Bearer $token")
                                conn.setRequestProperty("Content-Type", "application/json")
                                conn.setRequestProperty("Accept", "application/json")
                                val body = """{"name":"${name.trim()}","building":"${building.trim()}","contact_person":"${contactPerson.trim()}","contact_number":"${contactNumber.trim()}","status":"$selectedStatus"}"""
                                conn.outputStream.write(body.toByteArray())
                                if (conn.responseCode in 200..299) {
                                    withContext(Dispatchers.Main) { onSuccess(if (isEditing) "Office updated." else "Office created.") }
                                } else {
                                    val err = conn.errorStream?.bufferedReader()?.readText().orEmpty()
                                    val msg = Regex(""""message"\s*:\s*"([^"]+)"""").find(err)?.groupValues?.get(1) ?: "Failed."
                                    withContext(Dispatchers.Main) { errorMessage = msg }
                                }
                                conn.disconnect()
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) { errorMessage = e.message }
                            }
                        }
                        isSaving = false
                    }
                },
                modifier = Modifier.weight(2f).height(48.dp),
                enabled = !isSaving && name.isNotBlank(),
                shape = MaterialTheme.shapes.medium,
            ) { Text(if (isSaving) "Saving…" else if (isEditing) "Update" else "Create") }
        }
    }
}

private fun parseOfficesResponse(json: String): List<AdminOffice> {
    val dataBlock = json.substringAfter("\"data\"").substringAfter("[").substringBeforeLast("]")
    if (dataBlock.isBlank()) return emptyList()
    return dataBlock.split(Regex("\\},\\s*\\{")).map { raw ->
        val item = if (!raw.startsWith("{")) "{$raw" else raw
        val cleaned = if (!item.endsWith("}")) "$item}" else item
        AdminOffice(
            id = extractOfficeLong(cleaned, "id"),
            name = extractOfficeString(cleaned, "name"),
            building = extractOfficeStringOrNull(cleaned, "building"),
            contactPerson = extractOfficeStringOrNull(cleaned, "contact_person"),
            contactNumber = extractOfficeStringOrNull(cleaned, "contact_number"),
            status = extractOfficeString(cleaned, "status"),
        )
    }
}

private fun extractOfficeString(json: String, key: String): String {
    return Regex(""""$key"\s*:\s*"((?:\\.|[^"\\])*)"""").find(json)?.groupValues?.get(1).orEmpty()
}
private fun extractOfficeStringOrNull(json: String, key: String): String? {
    val match = Regex(""""$key"\s*:\s*(?:"((?:\\.|[^"\\])*)"|null)""").find(json) ?: return null
    return match.groupValues.getOrNull(1)?.ifEmpty { null }
}
private fun extractOfficeLong(json: String, key: String): Long {
    return Regex(""""$key"\s*:\s*(\d+)""").find(json)?.groupValues?.get(1)?.toLong() ?: 0
}
