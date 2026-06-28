package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.unifix.data.auth.AuthSession
import com.example.unifix.data.request.MaintenanceRequestApiClient
import com.example.unifix.data.request.PersonnelTaskItem
import com.example.unifix.data.request.validationErrors
import kotlinx.coroutines.launch

/**
 * Technician task flow — handles TechnicianTasks (list) and TechnicianTaskDetail (work update)
 * screens with shared state.
 */
@Composable
fun TechnicianTaskFlow(
    screen: AppScreen,
    session: AuthSession?,
    maintenanceRequestApiClient: MaintenanceRequestApiClient,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val token = session?.token
    val coroutineScope = rememberCoroutineScope()
    var tasks by remember { mutableStateOf(previewPersonnelTasks()) }
    var selectedTaskId by rememberSaveable { mutableStateOf<Long?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var hasRecordedAction by rememberSaveable { mutableStateOf(false) }
    val selectedTask = tasks.firstOrNull { it.id == selectedTaskId }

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
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        when (screen) {
            AppScreen.TechnicianTasks -> {
                // Task list screen
                SectionHeader(
                    title = "Assigned Tasks",
                    subtitle = "Review scheduled work assigned to your account.",
                    icon = Icons.Outlined.Build,
                )

                if (isLoading) {
                    InfoBanner("Loading assigned tasks…", type = BannerType.Info)
                }

                if (message != null) {
                    InfoBanner(
                        message.orEmpty(),
                        type = if (message?.startsWith("Unable") == true) BannerType.Error else BannerType.Success,
                    )
                }

                if (tasks.isEmpty() && !isLoading) {
                    EmptyState(
                        icon = Icons.Outlined.Inbox,
                        title = "No tasks assigned",
                        subtitle = "Scheduled tasks assigned to your account will appear here.",
                    )
                } else {
                    PersonnelTaskList(
                        tasks = tasks,
                        selectedTask = selectedTask,
                        onSelect = { task ->
                            selectedTaskId = task.id
                            hasRecordedAction = false
                            onNavigate(AppScreen.TechnicianTaskDetail)
                        },
                    )
                }
            }

            AppScreen.TechnicianTaskDetail -> {
                // Work update screen for the selected task
                if (selectedTask == null) {
                    InfoBanner("Select a task from the list.", type = BannerType.Info)
                } else {
                    PersonnelWorkPanel(
                        task = selectedTask,
                        hasRecordedAction = hasRecordedAction,
                        isSaving = isSaving,
                        onStart = { remarks ->
                            if (token == null) {
                                message = "Preview mode: start action is available after login."
                                return@PersonnelWorkPanel
                            }
                            isSaving = true
                            coroutineScope.launch {
                                maintenanceRequestApiClient.startPersonnelTask(token, selectedTask.id, remarks)
                                    .onSuccess { updated ->
                                        tasks = tasks.replaceTask(updated)
                                        message = "Task ${updated.requestNumber} started."
                                    }
                                    .onFailure { message = it.message ?: "Unable to start task." }
                                isSaving = false
                            }
                        },
                        onRecordUpdate = { draft ->
                            val errors = draft.validationErrors()
                            if (errors.isNotEmpty()) {
                                message = errors.first()
                                return@PersonnelWorkPanel
                            }
                            if (token == null) {
                                message = "Preview mode: work update is available after login."
                                return@PersonnelWorkPanel
                            }
                            isSaving = true
                            coroutineScope.launch {
                                maintenanceRequestApiClient.submitWorkUpdate(token, selectedTask.id, draft)
                                    .onSuccess {
                                        hasRecordedAction = true
                                        message = "Work update recorded for ${selectedTask.requestNumber}."
                                    }
                                    .onFailure { message = it.message ?: "Unable to record work update." }
                                isSaving = false
                            }
                        },
                        onComplete = { remarks ->
                            if (token == null) {
                                message = "Preview mode: completion is available after login."
                                return@PersonnelWorkPanel
                            }
                            isSaving = true
                            coroutineScope.launch {
                                maintenanceRequestApiClient.completePersonnelTask(token, selectedTask.id, remarks)
                                    .onSuccess { updated ->
                                        tasks = tasks.replaceTask(updated)
                                        message = "Task ${updated.requestNumber} marked completed."
                                        onNavigate(AppScreen.TechnicianTasks)
                                    }
                                    .onFailure { message = it.message ?: "Unable to complete task." }
                                isSaving = false
                            }
                        },
                    )

                    if (message != null) {
                        InfoBanner(
                            message.orEmpty(),
                            type = if (message?.startsWith("Unable") == true) BannerType.Error else BannerType.Success,
                        )
                    }
                }
            }

            else -> Unit
        }
    }
}

private fun List<PersonnelTaskItem>.replaceTask(updated: PersonnelTaskItem): List<PersonnelTaskItem> {
    return map { if (it.id == updated.id) updated else it }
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
            completionDate = null,
        ),
    )
}
