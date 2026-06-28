package com.example.unifix.ui.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.unifix.data.request.CategoryOption
import com.example.unifix.data.request.MaintenanceRequestApiClient
import com.example.unifix.data.request.MaintenanceRequestDraft
import com.example.unifix.data.request.MaintenanceRequestSummary
import com.example.unifix.data.request.OfficeOption
import com.example.unifix.data.request.RequestMasterData
import com.example.unifix.data.request.validationErrors
import kotlinx.coroutines.launch

@Composable
fun RequesterRequestPanel(
    screen: AppScreen,
    session: AuthSession?,
    maintenanceRequestApiClient: MaintenanceRequestApiClient,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    val token = session?.token
    var masterData by remember { mutableStateOf<RequestMasterData?>(null) }
    var loadError by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var isSubmitting by rememberSaveable { mutableStateOf(false) }
    var isFeedbackSaving by rememberSaveable { mutableStateOf(false) }
    var formMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedRequestId by rememberSaveable { mutableStateOf<Long?>(null) }
    val recentRequests = remember { mutableStateListOf<MaintenanceRequestSummary>() }
    val selectedRequest = recentRequests.firstOrNull { it.id == selectedRequestId }

    LaunchedEffect(token) {
        if (token == null) {
            masterData = previewMasterData()
            return@LaunchedEffect
        }

        isLoading = true
        loadError = null
        maintenanceRequestApiClient.loadMasterData(token)
            .onSuccess { masterData = it }
            .onFailure { loadError = it.message ?: "Unable to load offices and categories." }
        maintenanceRequestApiClient.loadPicRequests(token)
            .onSuccess {
                recentRequests.clear()
                recentRequests.addAll(it)
            }
            .onFailure { loadError = it.message ?: "Unable to load your requests." }
        isLoading = false
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        when (screen) {
            AppScreen.RequesterHome -> {
                // Tabbed request list
                if (isLoading) {
                    LoadingContent("Loading your requests…")
                }

                if (loadError != null) {
                    InfoBanner(loadError.orEmpty(), type = BannerType.Error)
                }

                if (formMessage != null) {
                    InfoBanner(
                        formMessage.orEmpty(),
                        type = if (formMessage?.contains("submitted", ignoreCase = true) == true) BannerType.Success else BannerType.Info,
                    )
                }

                TabbedRequestList(
                    requests = recentRequests,
                    onRequestTap = { request ->
                        selectedRequestId = request.id
                        onNavigate(AppScreen.RequesterRequestDetail)
                    },
                )
            }

            AppScreen.RequesterNewRequest -> {
                val availableMasterData = masterData
                if (isLoading) {
                    LoadingContent("Loading form data…")
                } else if (availableMasterData != null) {
                    RequestForm(
                        masterData = availableMasterData,
                        initialContactPerson = session?.user?.name.orEmpty(),
                        isSubmitting = isSubmitting,
                        formMessage = formMessage,
                        onSubmit = { draft ->
                            val errors = draft.validationErrors()
                            if (errors.isNotEmpty()) {
                                formMessage = errors.first()
                                return@RequestForm
                            }

                            if (token == null) {
                                recentRequests.add(0, draft.toPreviewSummary())
                                formMessage = "Preview request added."
                                onNavigate(AppScreen.RequesterHome)
                                return@RequestForm
                            }

                            isSubmitting = true
                            formMessage = null
                            coroutineScope.launch {
                                maintenanceRequestApiClient.submitRequest(token, draft)
                                    .onSuccess {
                                        recentRequests.add(0, it)
                                        formMessage = "Request ${it.requestNumber} submitted."
                                        onNavigate(AppScreen.RequesterHome)
                                    }
                                    .onFailure {
                                        formMessage = it.message ?: "Unable to submit request."
                                    }
                                isSubmitting = false
                            }
                        },
                    )
                }
            }

            AppScreen.RequesterRequestDetail -> {
                if (selectedRequest == null) {
                    InfoBanner("Select a request to view details.", type = BannerType.Info)
                } else {
                    var showFeedbackDialog by rememberSaveable { mutableStateOf(false) }

                    // Feedback dialog
                    if (showFeedbackDialog && selectedRequest.currentStatus == "completed") {
                        androidx.compose.material3.AlertDialog(
                            onDismissRequest = { showFeedbackDialog = false },
                            title = {
                                Text(
                                    "Feedback for ${selectedRequest.requestNumber}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            },
                            text = {
                                RequesterFeedbackPanel(
                                    request = selectedRequest,
                                    isSaving = isFeedbackSaving,
                                    onSubmit = { draft ->
                                        val errors = draft.validationErrors()
                                        if (errors.isNotEmpty()) {
                                            formMessage = errors.first()
                                            return@RequesterFeedbackPanel
                                        }

                                        if (token == null) {
                                            formMessage = "Preview mode: feedback is available after login."
                                            return@RequesterFeedbackPanel
                                        }

                                        isFeedbackSaving = true
                                        formMessage = null
                                        coroutineScope.launch {
                                            val result = if (draft.isSatisfactory) {
                                                maintenanceRequestApiClient.confirmRequest(token, selectedRequest.id, draft)
                                            } else {
                                                maintenanceRequestApiClient.reopenRequest(token, selectedRequest.id, draft)
                                            }

                                            result
                                                .onSuccess { feedback ->
                                                    val index = recentRequests.indexOfFirst { it.id == feedback.requestId }
                                                    if (index >= 0) {
                                                        recentRequests[index] = recentRequests[index].copy(currentStatus = feedback.currentStatus)
                                                    }
                                                    formMessage = "Feedback saved for ${feedback.requestNumber}."
                                                    showFeedbackDialog = false
                                                }
                                                .onFailure {
                                                    formMessage = it.message ?: "Unable to save feedback."
                                                }
                                            isFeedbackSaving = false
                                        }
                                    },
                                )
                            },
                            confirmButton = {},
                        )
                    }

                    // Detail card
                    RequestDetailPanel(
                        request = selectedRequest,
                        onFeedback = { showFeedbackDialog = true },
                    )

                    if (formMessage != null) {
                        InfoBanner(
                            formMessage.orEmpty(),
                            type = if (formMessage?.contains("saved", ignoreCase = true) == true) BannerType.Success else BannerType.Error,
                        )
                    }
                }
            }

            else -> Unit
        }
    }
}

// ─── Tabbed Request List ─────────────────────────────────────────────────────

private val activeStatuses = setOf("submitted", "received", "assessed", "scheduled", "in_progress")
private val completedStatuses = setOf("completed")
private val historyStatuses = setOf("confirmed", "reopened")

@Composable
private fun TabbedRequestList(
    requests: List<MaintenanceRequestSummary>,
    onRequestTap: (MaintenanceRequestSummary) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Active", "Completed", "History")

    val filteredRequests = when (selectedTab) {
        0 -> requests.filter { it.currentStatus in activeStatuses }
        1 -> requests.filter { it.currentStatus in completedStatuses }
        2 -> requests.filter { it.currentStatus in historyStatuses }
        else -> requests
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    TabRowDefaults.PrimaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    )
                }
            },
        ) {
            tabs.forEachIndexed { index, title ->
                val count = when (index) {
                    0 -> requests.count { it.currentStatus in activeStatuses }
                    1 -> requests.count { it.currentStatus in completedStatuses }
                    2 -> requests.count { it.currentStatus in historyStatuses }
                    else -> 0
                }
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = if (count > 0) "$title ($count)" else title,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                )
            }
        }

        if (filteredRequests.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.Inbox,
                title = "No ${tabs[selectedTab].lowercase()} requests",
                subtitle = when (selectedTab) {
                    0 -> "Active requests will appear here after submission."
                    1 -> "Completed requests awaiting your feedback appear here."
                    else -> "Confirmed or reopened requests appear here."
                },
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredRequests.forEach { request ->
                    TappableRequestCard(
                        request = request,
                        onClick = { onRequestTap(request) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TappableRequestCard(
    request: MaintenanceRequestSummary,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = request.requestNumber,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                StatusChip(status = request.currentStatus)
            }
            Text(
                text = request.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${request.locationBuilding} • ${request.roomArea}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

private fun previewMasterData(): RequestMasterData {
    return RequestMasterData(
        offices = listOf(
            OfficeOption(1, "General Services Unit", "Administration Building"),
            OfficeOption(2, "College of Engineering and Architecture", "CEA Building"),
        ),
        categories = listOf(
            CategoryOption(1, "Electrical", null),
            CategoryOption(2, "Plumbing / Water / Sanitation", null),
            CategoryOption(3, "Building / Classroom / Structural", null),
        ),
    )
}

private fun MaintenanceRequestDraft.toPreviewSummary(): MaintenanceRequestSummary {
    return MaintenanceRequestSummary(
        id = System.currentTimeMillis(),
        requestNumber = "MR-PREVIEW",
        officeId = officeId ?: 0,
        categoryId = categoryId ?: 0,
        locationBuilding = locationBuilding,
        roomArea = roomArea,
        description = description,
        urgencyLevel = urgencyLevel,
        currentStatus = "submitted",
        contactPerson = contactPerson,
        contactNumber = contactNumber,
    )
}
