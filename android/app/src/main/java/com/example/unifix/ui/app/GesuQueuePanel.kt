package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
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
import com.example.unifix.data.request.GesuQueueItem
import com.example.unifix.data.request.MaintenanceRequestApiClient
import com.example.unifix.data.request.PersonnelOption
import com.example.unifix.data.request.validationErrors
import kotlinx.coroutines.launch

@Composable
fun GesuQueuePanel(
    session: AuthSession?,
    maintenanceRequestApiClient: MaintenanceRequestApiClient,
    modifier: Modifier = Modifier,
) {
    val token = session?.token
    val coroutineScope = rememberCoroutineScope()
    var queue by remember { mutableStateOf(previewQueue()) }
    var selectedRequestId by rememberSaveable { mutableStateOf<Long?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var actionMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    var personnelOptions by remember { mutableStateOf(previewPersonnelOptions()) }
    val selectedRequest = queue.firstOrNull { it.id == selectedRequestId } ?: queue.firstOrNull()

    LaunchedEffect(token) {
        if (token == null) return@LaunchedEffect

        isLoading = true
        val queueResult = maintenanceRequestApiClient.loadGesuQueue(token)
        val personnelResult = maintenanceRequestApiClient.loadPersonnelOptions(token)

        queueResult
            .onSuccess { queue = it }
            .onFailure { actionMessage = it.message ?: "Unable to load request queue." }
        personnelResult
            .onSuccess { personnelOptions = it }
            .onFailure { actionMessage = it.message ?: "Unable to load personnel list." }
        isLoading = false
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionHeader(
            title = "Request Queue",
            subtitle = "Review submitted requests, assess priority, and schedule work.",
            icon = Icons.AutoMirrored.Outlined.Assignment,
        )

        if (isLoading) {
            InfoBanner("Loading request queue…", type = BannerType.Info)
        }

        if (actionMessage != null) {
            InfoBanner(
                actionMessage.orEmpty(),
                type = if (actionMessage?.startsWith("Unable") == true) BannerType.Error else BannerType.Success,
            )
        }

        GesuQueueList(
            queue = queue,
            selectedRequest = selectedRequest,
            onSelect = { selectedRequestId = it.id },
        )

        if (selectedRequest != null) {
            AssessmentPanel(
                item = selectedRequest,
                isSaving = isSaving,
                onReceive = {
                    if (token == null) {
                        actionMessage = "Preview mode: receive action is available after login."
                        return@AssessmentPanel
                    }

                    isSaving = true
                    coroutineScope.launch {
                        maintenanceRequestApiClient.receiveRequest(token, selectedRequest.id)
                            .onSuccess { updated ->
                                queue = queue.replaceItem(updated)
                                actionMessage = "Request ${updated.requestNumber} marked received."
                            }
                            .onFailure { actionMessage = it.message ?: "Unable to receive request." }
                        isSaving = false
                    }
                },
                onAssess = { draft ->
                    val errors = draft.validationErrors()
                    if (errors.isNotEmpty()) {
                        actionMessage = errors.first()
                        return@AssessmentPanel
                    }
                    if (token == null) {
                        actionMessage = "Preview mode: assessment is available after login."
                        return@AssessmentPanel
                    }

                    isSaving = true
                    coroutineScope.launch {
                        maintenanceRequestApiClient.assessRequest(token, selectedRequest.id, draft)
                            .onSuccess { updated ->
                                queue = queue.replaceItem(updated)
                                actionMessage = "Request ${updated.requestNumber} assessed."
                            }
                            .onFailure { actionMessage = it.message ?: "Unable to assess request." }
                        isSaving = false
                    }
                },
            )
        }

        if (selectedRequest != null) {
            SchedulePanel(
                item = selectedRequest,
                personnelOptions = personnelOptions,
                isSaving = isSaving,
                onSchedule = { draft ->
                    val errors = draft.validationErrors()
                    if (errors.isNotEmpty()) {
                        actionMessage = errors.first()
                        return@SchedulePanel
                    }
                    if (token == null) {
                        actionMessage = "Preview mode: scheduling is available after login."
                        return@SchedulePanel
                    }

                    isSaving = true
                    coroutineScope.launch {
                        maintenanceRequestApiClient.scheduleRequest(token, selectedRequest.id, draft)
                            .onSuccess { updated ->
                                queue = queue.replaceItem(updated)
                                actionMessage = "Request ${updated.requestNumber} scheduled."
                            }
                            .onFailure { actionMessage = it.message ?: "Unable to schedule request." }
                        isSaving = false
                    }
                },
            )
        }
    }
}

private fun List<GesuQueueItem>.replaceItem(updated: GesuQueueItem): List<GesuQueueItem> {
    return map { if (it.id == updated.id) updated else it }
        .sortedWith(
            compareBy<GesuQueueItem> { priorityRank(it.effectivePriority()) }
                .thenBy { it.createdAt.orEmpty() },
        )
}

private fun priorityRank(priority: String): Int {
    return when (priority) {
        "emergency" -> 0
        "high" -> 1
        "normal" -> 2
        else -> 3
    }
}
