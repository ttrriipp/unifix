package com.example.unifix.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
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
fun PicRequestPanel(
    session: AuthSession?,
    maintenanceRequestApiClient: MaintenanceRequestApiClient,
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
    val recentRequests = remember { mutableStateListOf<MaintenanceRequestSummary>() }
    val selectedFeedbackRequest = recentRequests.firstOrNull { it.id == selectedFeedbackRequestId }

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
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader(
            title = "Request Submission",
            subtitle = "Create an official maintenance request for your office.",
        )

        if (isLoading) {
            StatusBand("Loading offices and categories...")
        }

        if (loadError != null) {
            StatusBand(loadError.orEmpty(), isError = true)
        }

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
                        formMessage = "Preview request added to the tracking list."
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

        SectionHeader(
            title = "Recent Requests",
            subtitle = "New submissions from this app session appear here first.",
        )

        if (recentRequests.isEmpty()) {
            EmptyRequestList()
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recentRequests.forEach { request ->
                    RecentRequestRow(
                        request = request,
                        isSelected = request.id == selectedFeedbackRequestId,
                        onSelect = { selectedFeedbackRequestId = request.id },
                    )
                }
            }
        }

        if (selectedFeedbackRequest != null) {
            PicFeedbackPanel(
                request = selectedFeedbackRequest,
                isSaving = isFeedbackSaving,
                onSubmit = { draft ->
                    val errors = draft.validationErrors()
                    if (errors.isNotEmpty()) {
                        formMessage = errors.first()
                        return@PicFeedbackPanel
                    }

                    if (token == null) {
                        formMessage = "Preview mode: feedback is available after login."
                        return@PicFeedbackPanel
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
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary,
            )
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
