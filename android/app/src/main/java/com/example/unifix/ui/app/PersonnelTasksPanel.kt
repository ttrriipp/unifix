package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.unifix.data.auth.AuthSession
import com.example.unifix.data.request.MaintenanceRequestApiClient
import com.example.unifix.data.request.PersonnelTaskItem

@Composable
fun PersonnelTasksPanel(
    session: AuthSession?,
    maintenanceRequestApiClient: MaintenanceRequestApiClient,
    modifier: Modifier = Modifier,
) {
    val token = session?.token
    var tasks by remember { mutableStateOf(previewPersonnelTasks()) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(token) {
        if (token == null) return@LaunchedEffect

        isLoading = true
        maintenanceRequestApiClient.loadPersonnelTasks(token)
            .onSuccess { tasks = it }
            .onFailure { message = it.message ?: "Unable to load assigned tasks." }
        isLoading = false
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        GesuSectionHeader(
            title = "Assigned Maintenance Tasks",
            subtitle = "Review scheduled work assigned to your personnel account.",
        )

        if (isLoading) {
            StatusBand("Loading assigned tasks...")
        }

        if (message != null) {
            StatusBand(message.orEmpty(), isError = message?.startsWith("Unable") == true)
        }

        PersonnelTaskList(tasks)
    }
}

private fun previewPersonnelTasks(): List<PersonnelTaskItem> {
    return listOf(
        PersonnelTaskItem(
            id = 33,
            requestNumber = "MR-2026-SCHED-002",
            office = "General Services Unit",
            category = "Building / Classroom / Structural",
            locationBuilding = "Administration Building",
            roomArea = "Lobby",
            description = "Door hinge needs replacement.",
            priorityLevel = "high",
            currentStatus = "scheduled",
            scheduledAt = "2026-06-28T09:30:00.000000Z",
        ),
    )
}
