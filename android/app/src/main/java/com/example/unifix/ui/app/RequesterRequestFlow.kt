package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
    var selectedFeedbackRequestId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedDetailRequestId by rememberSaveable { mutableStateOf<Long?>(null) }
    val recentRequests = remember { mutableStateListOf<MaintenanceRequestSummary>() }
    val selectedFeedbackRequest = recentRequests.firstOrNull { it.id == selectedFeedbackRequestId }
    val selectedDetailRequest = recentRequests.firstOrNull { it.id == selectedDetailRequestId }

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
        if (isLoading) {
            LoadingContent("Loading offices and categories…")
        }

        if (loadError != null) {
            InfoBanner(loadError.orEmpty(), type = BannerType.Error)
        }

        when (screen) {
            AppScreen.RequesterNewRequest -> {
                SectionHeader(
                    title = "New Request",
                    subtitle = "Create an official maintenance request for your office.",
                    icon = Icons.Outlined.AddCircleOutline,
                )
                val availableMasterData = masterData
                if (availableMasterData != null) {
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
                                formMessage = "Preview request added to My Requests."
                                return@RequestForm
                            }

                            isSubmitting = true
                            formMessage = null
                            coroutineScope.launch {
                                maintenanceRequestApiClient.submitRequest(token, draft)
                                    .onSuccess {
                                        recentRequests.add(0, it)
                                        formMessage = "Request ${it.requestNumber} submitted."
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

            AppScreen.RequesterRequests -> {
                SectionHeader(
                    title = "My Requests",
                    subtitle = "Review submitted requests and open details.",
                    icon = Icons.AutoMirrored.Outlined.ListAlt,
                )
                RequesterRequestList(
                    requests = recentRequests,
                    emptyMessage = "No requests available yet.",
                    actionLabel = "View Details",
                    selectedRequestId = selectedDetailRequestId,
                    onSelect = { request ->
                        selectedDetailRequestId = request.id
                        onNavigate(AppScreen.RequesterRequestDetail)
                    },
                )
            }

            AppScreen.RequesterRequestDetail -> {
                if (selectedDetailRequest == null) {
                    InfoBanner("Select a request from My Requests to view details.", type = BannerType.Info)
                } else {
                    RequestDetailPanel(
                        request = selectedDetailRequest,
                        onFeedback = {
                            selectedFeedbackRequestId = selectedDetailRequest.id
                            onNavigate(AppScreen.RequesterFeedback)
                        },
                    )
                }
            }

            AppScreen.RequesterFeedback -> {
                SectionHeader(
                    title = "Feedback",
                    subtitle = "Confirm completed work or reopen requests with remarks.",
                    icon = Icons.Outlined.RateReview,
                )
                RequesterRequestList(
                    requests = recentRequests.filter { it.currentStatus == "completed" },
                    emptyMessage = "No completed requests are ready for feedback.",
                    actionLabel = "Give Feedback",
                    selectedRequestId = selectedFeedbackRequestId,
                    onSelect = { selectedFeedbackRequestId = it.id },
                )

                if (selectedFeedbackRequest != null) {
                    RequesterFeedbackPanel(
                        request = selectedFeedbackRequest,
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
                                    maintenanceRequestApiClient.confirmRequest(token, selectedFeedbackRequest.id, draft)
                                } else {
                                    maintenanceRequestApiClient.reopenRequest(token, selectedFeedbackRequest.id, draft)
                                }

                                result
                                    .onSuccess { feedback ->
                                        val index = recentRequests.indexOfFirst { it.id == feedback.requestId }
                                        if (index >= 0) {
                                            recentRequests[index] = recentRequests[index].copy(currentStatus = feedback.currentStatus)
                                        }
                                        formMessage = "Feedback saved for ${feedback.requestNumber}."
                                    }
                                    .onFailure {
                                        formMessage = it.message ?: "Unable to save feedback."
                                    }
                                isFeedbackSaving = false
                            }
                        },
                    )
                }
            }

            else -> Unit
        }
    }
}

@Composable
private fun RequesterRequestList(
    requests: List<MaintenanceRequestSummary>,
    emptyMessage: String,
    actionLabel: String,
    selectedRequestId: Long?,
    onSelect: (MaintenanceRequestSummary) -> Unit,
) {
    if (requests.isEmpty()) {
        EmptyState(
            icon = Icons.Outlined.Inbox,
            title = "Nothing here yet",
            subtitle = emptyMessage,
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            requests.forEach { request ->
                RecentRequestRow(
                    request = request,
                    isSelected = request.id == selectedRequestId,
                    actionLabel = actionLabel,
                    onSelect = { onSelect(request) },
                )
            }
        }
    }
}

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
