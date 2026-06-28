package com.example.unifix.ui.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.unifix.data.auth.AuthSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AdminUser(
    val id: Long,
    val name: String,
    val email: String,
    val employeeId: String?,
    val username: String,
    val role: String?,
    val roleId: Long?,
    val office: String?,
    val officeId: Long?,
    val contactNumber: String?,
    val specialization: String?,
    val status: String,
)

@Composable
fun AdminUsersScreen(
    session: AuthSession?,
    modifier: Modifier = Modifier,
) {
    val token = session?.token
    val coroutineScope = rememberCoroutineScope()
    val users = remember { mutableStateListOf<AdminUser>() }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedRoleFilter by rememberSaveable { mutableStateOf("") }
    var selectedOfficeFilter by rememberSaveable { mutableStateOf("") }
    var showForm by rememberSaveable { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<AdminUser?>(null) }
    var formMessage by rememberSaveable { mutableStateOf<String?>(null) }

    fun loadUsers() {
        if (token == null) return
        coroutineScope.launch {
            isLoading = true
            errorMessage = null
            withContext(Dispatchers.IO) {
                try {
                    val url = java.net.URL("$DefaultApiBaseUrl/admin/users")
                    val conn = url.openConnection() as java.net.HttpURLConnection
                    conn.requestMethod = "GET"
                    conn.setRequestProperty("Authorization", "Bearer $token")
                    conn.setRequestProperty("Accept", "application/json")
                    val response = conn.inputStream.bufferedReader().readText()
                    conn.disconnect()
                    val parsed = parseAdminUsersResponse(response)
                    withContext(Dispatchers.Main) {
                        users.clear()
                        users.addAll(parsed)
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        errorMessage = e.message ?: "Unable to load users."
                    }
                }
            }
            isLoading = false
        }
    }

    LaunchedEffect(token) { loadUsers() }

    if (showForm) {
        // Create/Edit form
        AdminUserForm(
            existingUser = editingUser,
            token = token,
            onSuccess = { message ->
                formMessage = message
                showForm = false
                editingUser = null
                loadUsers()
            },
            onCancel = {
                showForm = false
                editingUser = null
            },
        )
    } else {
        // User list
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // FAB-style add button
            Button(
                onClick = { editingUser = null; showForm = true },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("  Add User")
            }

            if (formMessage != null) {
                InfoBanner(formMessage.orEmpty(), type = BannerType.Success)
            }

            // Role filter chips
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("" to "All", "admin" to "System Admin", "gesu" to "GESU", "personnel" to "Personnel", "pic" to "PIC").forEach { (value, label) ->
                    FilterChip(
                        selected = selectedRoleFilter == value,
                        onClick = { selectedRoleFilter = value },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search users") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
            )

            // Office filter
            val officeNames = users.mapNotNull { it.office }.distinct().sorted()
            if (officeNames.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedOfficeFilter.isBlank(),
                        onClick = { selectedOfficeFilter = "" },
                        label = { Text("All Depts", style = MaterialTheme.typography.labelSmall) },
                    )
                    officeNames.forEach { office ->
                        FilterChip(
                            selected = selectedOfficeFilter == office,
                            onClick = { selectedOfficeFilter = office },
                            label = { Text(office.take(15), style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }

            if (isLoading) {
                LoadingContent("Loading users…")
            }
            if (errorMessage != null) {
                InfoBanner(errorMessage.orEmpty(), type = BannerType.Error)
            }

            val filteredUsers = users.filter { user ->
                val matchesSearch = searchQuery.isBlank() ||
                    user.name.contains(searchQuery, ignoreCase = true) ||
                    user.username.contains(searchQuery, ignoreCase = true) ||
                    user.office.orEmpty().contains(searchQuery, ignoreCase = true)
                val matchesRole = selectedRoleFilter.isBlank() || user.role == selectedRoleFilter
                val matchesOffice = selectedOfficeFilter.isBlank() || user.office == selectedOfficeFilter
                matchesSearch && matchesRole && matchesOffice
            }

            if (!isLoading && users.isNotEmpty()) {
                Text(
                    "${filteredUsers.size} user${if (filteredUsers.size != 1) "s" else ""}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (!isLoading && filteredUsers.isEmpty() && users.isEmpty()) {
                EmptyState(icon = Icons.Outlined.Inbox, title = "No users", subtitle = "User accounts will appear here.")
            }

            filteredUsers.forEach { user ->
                UserCard(user = user, onClick = { editingUser = user; showForm = true })
            }
        }
    }
}

@Composable
private fun UserCard(user: AdminUser, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(user.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                StatusChip(status = user.status)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                user.role?.let { role ->
                    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
                        Text(role.replaceFirstChar { it.titlecase() }, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                    }
                }
                user.specialization?.let { spec ->
                    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)) {
                        Text(spec.replaceFirstChar { it.titlecase() }, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
            Text("${user.office.orEmpty()} • ${user.username}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ─── Admin User Form ─────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminUserForm(
    existingUser: AdminUser?,
    token: String?,
    onSuccess: (String) -> Unit,
    onCancel: () -> Unit,
) {
    val isEditing = existingUser != null
    var name by rememberSaveable { mutableStateOf(existingUser?.name.orEmpty()) }
    var email by rememberSaveable { mutableStateOf(existingUser?.email.orEmpty()) }
    var employeeId by rememberSaveable { mutableStateOf(existingUser?.employeeId.orEmpty()) }
    var username by rememberSaveable { mutableStateOf(existingUser?.username.orEmpty()) }
    var password by rememberSaveable { mutableStateOf("") }
    var contactNumber by rememberSaveable { mutableStateOf(existingUser?.contactNumber.orEmpty()) }
    var selectedRole by rememberSaveable { mutableStateOf(existingUser?.role.orEmpty()) }
    var selectedSpecialization by rememberSaveable { mutableStateOf(existingUser?.specialization.orEmpty()) }
    var selectedStatus by rememberSaveable { mutableStateOf(existingUser?.status ?: "active") }
    var selectedOfficeId by rememberSaveable { mutableStateOf(existingUser?.officeId ?: 1L) }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var offices by remember { mutableStateOf<List<AdminOffice>>(emptyList()) }

    val coroutineScope = rememberCoroutineScope()
    val roles = listOf("admin", "gesu", "personnel", "pic")
    val specializations = listOf("", "electrician", "plumber", "carpenter", "hvac_technician", "general_maintenance")

    // Load offices for the dropdown
    LaunchedEffect(token) {
        if (token == null) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            try {
                val conn = java.net.URL("$DefaultApiBaseUrl/offices").openConnection() as java.net.HttpURLConnection
                conn.setRequestProperty("Authorization", "Bearer $token")
                conn.setRequestProperty("Accept", "application/json")
                val response = conn.inputStream.bufferedReader().readText()
                conn.disconnect()
                val parsed = parseFormOfficesResponse(response)
                withContext(Dispatchers.Main) { offices = parsed }
            } catch (_: Exception) {}
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = if (isEditing) "Edit User" else "Create User",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )

        FormTextField("Full Name", name, { name = it }, required = true)
        FormTextField("Email", email, { email = it }, required = true)
        FormTextField("Employee ID", employeeId, { employeeId = it }, required = true)
        FormTextField("Username", username, { username = it }, required = true)

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(if (isEditing) "New Password (leave blank to keep)" else "Password *") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = MaterialTheme.shapes.medium,
        )

        FormTextField("Contact Number", contactNumber, { contactNumber = it })

        // Office selector (dropdown)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Office/Department *", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            var officeExpanded by rememberSaveable { mutableStateOf(false) }
            val selectedOfficeName = offices.firstOrNull { it.id == selectedOfficeId }?.name ?: "Select office"
            ExposedDropdownMenuBox(
                expanded = officeExpanded,
                onExpandedChange = { officeExpanded = it },
            ) {
                OutlinedTextField(
                    value = selectedOfficeName,
                    onValueChange = {},
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = officeExpanded) },
                    shape = MaterialTheme.shapes.medium,
                )
                ExposedDropdownMenu(
                    expanded = officeExpanded,
                    onDismissRequest = { officeExpanded = false },
                ) {
                    offices.forEach { office ->
                        DropdownMenuItem(
                            text = { Text(office.name) },
                            onClick = {
                                selectedOfficeId = office.id
                                officeExpanded = false
                            },
                        )
                    }
                }
            }
        }

        // Role selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Role *", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                roles.forEach { role ->
                    FilterChip(
                        selected = selectedRole == role,
                        onClick = { selectedRole = role },
                        label = { Text(roleDisplayLabel(role), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }
        }

        // Specialization (only for personnel)
        if (selectedRole == "personnel") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Specialization", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val specOptions = listOf(
                        "electrician" to "Electrician",
                        "plumber" to "Plumber",
                        "carpenter" to "Carpenter",
                        "hvac_technician" to "HVAC",
                        "general_maintenance" to "General",
                    )
                    specOptions.forEach { (value, label) ->
                        FilterChip(
                            selected = selectedSpecialization == value,
                            onClick = { selectedSpecialization = value },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }
        }

        // Status
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Status", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("active", "inactive").forEach { status ->
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status },
                        label = { Text(status.replaceFirstChar { it.titlecase() }, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }
        }

        if (errorMessage != null) {
            InfoBanner(errorMessage.orEmpty(), type = BannerType.Error)
        }

        // Action buttons
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = MaterialTheme.shapes.medium,
            ) { Text("Cancel") }
            Button(
                onClick = {
                    if (token == null) return@Button
                    isSaving = true
                    errorMessage = null
                    coroutineScope.launch {
                        withContext(Dispatchers.IO) {
                            try {
                                val isCreate = !isEditing
                                val apiUrl = if (isCreate) "$DefaultApiBaseUrl/admin/users"
                                else "$DefaultApiBaseUrl/admin/users/${existingUser!!.id}"

                                val conn = java.net.URL(apiUrl).openConnection() as java.net.HttpURLConnection
                                conn.requestMethod = if (isCreate) "POST" else "PATCH"
                                conn.doOutput = true
                                conn.setRequestProperty("Authorization", "Bearer $token")
                                conn.setRequestProperty("Content-Type", "application/json")
                                conn.setRequestProperty("Accept", "application/json")

                                val body = buildString {
                                    append("{")
                                    append(""""name":"${name.trim()}",""")
                                    append(""""email":"${email.trim()}",""")
                                    append(""""employee_id":"${employeeId.trim()}",""")
                                    append(""""username":"${username.trim()}",""")
                                    if (password.isNotBlank()) append(""""password":"$password",""")
                                    append(""""contact_number":"${contactNumber.trim()}",""")
                                    append(""""role_id":${roleIdFromName(selectedRole)},""")
                                    append(""""office_id":$selectedOfficeId,""")
                                    if (selectedRole == "personnel" && selectedSpecialization.isNotBlank()) {
                                        append(""""specialization":"$selectedSpecialization",""")
                                    }
                                    append(""""status":"$selectedStatus"""")
                                    append("}")
                                }

                                conn.outputStream.write(body.toByteArray())
                                conn.outputStream.flush()

                                if (conn.responseCode in 200..299) {
                                    withContext(Dispatchers.Main) {
                                        onSuccess(if (isCreate) "User created." else "User updated.")
                                    }
                                } else {
                                    val err = conn.errorStream?.bufferedReader()?.readText().orEmpty()
                                    val msg = Regex(""""message"\s*:\s*"([^"]+)"""").find(err)?.groupValues?.get(1) ?: "Failed to save user."
                                    withContext(Dispatchers.Main) { errorMessage = msg }
                                }
                                conn.disconnect()
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) { errorMessage = e.message ?: "Network error." }
                            }
                        }
                        isSaving = false
                    }
                },
                modifier = Modifier.weight(2f).height(48.dp),
                enabled = !isSaving && name.isNotBlank() && email.isNotBlank() && username.isNotBlank() && selectedRole.isNotBlank() && (isEditing || password.isNotBlank()),
                shape = MaterialTheme.shapes.medium,
            ) { Text(if (isSaving) "Saving…" else if (isEditing) "Update" else "Create") }
        }
    }
}

private fun roleIdFromName(role: String): Int {
    return when (role) {
        "admin" -> 1
        "gesu" -> 2
        "personnel" -> 3
        "pic" -> 4
        else -> 4
    }
}

private fun roleDisplayLabel(role: String): String {
    return when (role) {
        "gesu" -> "GESU"
        "pic" -> "PIC"
        "admin" -> "System Admin"
        "personnel" -> "Maintenance Personnel"
        else -> role.replaceFirstChar { it.titlecase() }
    }
}

private fun parseFormOfficesResponse(json: String): List<AdminOffice> {
    val dataBlock = json.substringAfter("\"data\"").substringAfter("[").substringBeforeLast("]")
    if (dataBlock.isBlank()) return emptyList()
    return dataBlock.split(Regex("\\},\\s*\\{")).map { raw ->
        val item = if (!raw.startsWith("{")) "{$raw" else raw
        val cleaned = if (!item.endsWith("}")) "$item}" else item
        AdminOffice(
            id = Regex(""""id"\s*:\s*(\d+)""").find(cleaned)?.groupValues?.get(1)?.toLong() ?: 0,
            name = Regex(""""name"\s*:\s*"([^"]*)" """.trimEnd()).find(cleaned)?.groupValues?.get(1).orEmpty(),
            building = null,
            contactPerson = null,
            contactNumber = null,
            status = "active",
        )
    }
}

// ─── JSON Parsing ────────────────────────────────────────────────────────────

private fun parseAdminUsersResponse(json: String): List<AdminUser> {
    val dataBlock = json.substringAfter("\"data\"").substringAfter("[").substringBeforeLast("]")
    if (dataBlock.isBlank()) return emptyList()

    return dataBlock.split(Regex("\\},\\s*\\{")).map { raw ->
        val item = if (!raw.startsWith("{")) "{$raw" else raw
        val cleaned = if (!item.endsWith("}")) "$item}" else item
        AdminUser(
            id = extractLong(cleaned, "id"),
            name = extractString(cleaned, "name"),
            email = extractString(cleaned, "email"),
            employeeId = extractStringOrNull(cleaned, "employee_id"),
            username = extractString(cleaned, "username"),
            role = extractStringOrNull(cleaned, "role"),
            roleId = extractLongOrNull(cleaned, "role_id"),
            office = extractStringOrNull(cleaned, "office"),
            officeId = extractLongOrNull(cleaned, "office_id"),
            contactNumber = extractStringOrNull(cleaned, "contact_number"),
            specialization = extractStringOrNull(cleaned, "specialization"),
            status = extractString(cleaned, "status"),
        )
    }
}

private fun extractString(json: String, key: String): String {
    val pattern = Regex(""""$key"\s*:\s*"((?:\\.|[^"\\])*)"""")
    return pattern.find(json)?.groupValues?.get(1).orEmpty()
}

private fun extractStringOrNull(json: String, key: String): String? {
    val pattern = Regex(""""$key"\s*:\s*(?:"((?:\\.|[^"\\])*)"|null)""")
    val match = pattern.find(json) ?: return null
    return match.groupValues.getOrNull(1)?.ifEmpty { null }
}

private fun extractLong(json: String, key: String): Long {
    val pattern = Regex(""""$key"\s*:\s*(\d+)""")
    return pattern.find(json)?.groupValues?.get(1)?.toLong() ?: 0
}

private fun extractLongOrNull(json: String, key: String): Long? {
    val pattern = Regex(""""$key"\s*:\s*(\d+)""")
    return pattern.find(json)?.groupValues?.get(1)?.toLongOrNull()
}
