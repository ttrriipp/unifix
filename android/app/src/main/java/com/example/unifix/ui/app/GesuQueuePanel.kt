package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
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
import com.example.unifix.data.request.GesuQueueItem
import com.example.unifix.data.request.MaintenanceRequestApiClient
import com.example.unifix.data.request.PersonnelOption
import com.example.unifix.data.request.validationErrors
import kotlinx.coroutines.launch

/**
 * Coordinator queue flow — handles CoordinatorQueue, CoordinatorRequestDetail,
 * and CoordinatorSchedule screens with shared state.
 */
@Composable
fun CoordinatorQueueFlow(
    screen: AppScreen,
    session: AuthSession?,
    maintenanceRequestApiClient: MaintenanceRequestApiClient,
    onNavigate: (AppScreen) -> Unit,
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
    val selectedRequest = queue.firstOrNull { it.id == selectedRequestId }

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
        when (screen) {
            AppScreen.CoordinatorQueue -> {
                // Queue list screen
                SectionHeader(
                    title = "Request Queue",
                    subtitle = "Review submitted requests and drill into details.",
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

                if (queue.isEmpty() && !isLoading) {
                    EmptyState(
                        icon = Icons.Outlined.Inbox,
                        title = "Queue is empty",
                        subtitle = "No submitted or active requests are waiting.",
                    )
                } else {
                    GesuQueueList(
                        queue = queue,
                        selectedRequest = selectedRequest,
                        onSelect = { item ->
                            selectedRequestId = item.id
                            onNavigate(AppScreen.CoordinatorRequestDetail)
                        },
                    )
                }
            }

            AppScreen.CoordinatorRequestDetail -> {
                // Assessment / detail screen for the selected request
                if (selectedRequest == null) {
                    InfoBanner("Select a request from the queue.", type = BannerType.Info)
                } else {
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

                    if (actionMessage != null) {
                        InfoBanner(
                            actionMessage.orEmpty(),
                            type = if (actionMessage?.startsWith("Unable") == true) BannerType.Error else BannerType.Success,
                        )
                    }

                    // Navigate to scheduling if assessed
                    if (selectedRequest.currentStatus == "assessed") {
                        HomeActionCard(
                            icon = Icons.AutoMirrored.Outlined.Assignment,
                            title = "Schedule & Assign",
                            subtitle = "Set date/time and assign personnel to this request",
                            onClick = { onNavigate(AppScreen.CoordinatorSchedule) },
                        )
                    }
                }
            }

            AppScreen.CoordinatorSchedule -> {
                // Scheduling / assignment screen
                if (selectedRequest == null) {
                    InfoBanner("Select a request from the queue first.", type = BannerType.Info)
                } else {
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
                                        onNavigate(AppScreen.CoordinatorQueue)
                                    }
                                    .onFailure { actionMessage = it.message ?: "Unable to schedule request." }
                                isSaving = false
                            }
                        },
                    )

                    if (actionMessage != null) {
                        InfoBanner(
                            actionMessage.orEmpty(),
                            type = if (actionMessage?.startsWith("Unable") == true) BannerType.Error else BannerType.Success,
                        )
                    }
                }
            }

            else -> Unit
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
