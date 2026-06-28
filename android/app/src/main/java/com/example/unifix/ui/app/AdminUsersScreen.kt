package com.example.unifix.ui.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.unifix.data.auth.AuthSession
import com.example.unifix.ui.app.DefaultApiBaseUrl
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

    LaunchedEffect(token) {
        if (token == null) return@LaunchedEffect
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

    val filteredUsers = users.filter { user ->
        val matchesSearch = searchQuery.isBlank() ||
            user.name.contains(searchQuery, ignoreCase = true) ||
            user.username.contains(searchQuery, ignoreCase = true) ||
            user.office.orEmpty().contains(searchQuery, ignoreCase = true)
        val matchesRole = selectedRoleFilter.isBlank() || user.role == selectedRoleFilter
        matchesSearch && matchesRole
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Role filter chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val roles = listOf("" to "All", "admin" to "Admin", "gesu" to "Coordinator", "personnel" to "Technician", "pic" to "Requester")
            roles.forEach { (value, label) ->
                androidx.compose.material3.FilterChip(
                    selected = selectedRoleFilter == value,
                    onClick = { selectedRoleFilter = value },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                )
            }
        }

        // Search
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search users") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
        )

        if (isLoading) {
            LoadingContent("Loading users…")
        }

        if (errorMessage != null) {
            InfoBanner(errorMessage.orEmpty(), type = BannerType.Error)
        }

        // Results count
        if (!isLoading && users.isNotEmpty()) {
            Text(
                text = "${filteredUsers.size} user${if (filteredUsers.size != 1) "s" else ""}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (!isLoading && filteredUsers.isEmpty() && users.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.Inbox,
                title = "No users",
                subtitle = "User accounts will appear here.",
            )
        }

        // User list
        filteredUsers.forEach { user ->
            UserCard(user = user)
        }
    }
}

@Composable
private fun UserCard(user: AdminUser) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = user.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                StatusChip(status = user.status)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                user.role?.let { role ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    ) {
                        Text(
                            text = role.replaceFirstChar { it.titlecase() },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                user.specialization?.let { spec ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    ) {
                        Text(
                            text = spec.replaceFirstChar { it.titlecase() },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
            Text(
                text = "${user.office.orEmpty()} • ${user.username}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!user.employeeId.isNullOrBlank()) {
                Text(
                    text = user.employeeId,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// Simple JSON parser for admin users list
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
