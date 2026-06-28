package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.example.unifix.data.request.ReportFilters
import com.example.unifix.data.request.ReportItem
import kotlinx.coroutines.launch

@Composable
fun ReportsPanel(
    session: AuthSession?,
    maintenanceRequestApiClient: MaintenanceRequestApiClient,
    modifier: Modifier = Modifier,
) {
    val token = session?.token
    val coroutineScope = rememberCoroutineScope()
    var reports by remember { mutableStateOf(previewReports()) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var filters by remember { mutableStateOf(ReportFilters()) }

    fun loadReports() {
        if (token == null) {
            message = "Preview mode: reports use sample completed data."
            return
        }

        isLoading = true
        message = null
        coroutineScope.launch {
            maintenanceRequestApiClient.loadReports(token, filters)
                .onSuccess {
                    reports = it
                    message = "Loaded ${it.size} report row(s)."
                }
                .onFailure { message = it.message ?: "Unable to load reports." }
            isLoading = false
        }
    }

    LaunchedEffect(token) {
        loadReports()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        GesuSectionHeader(
            title = "Maintenance Reports",
            subtitle = "Filter request history for review, planning, and accountability.",
        )

        ReportFilterPanel(
            filters = filters,
            isLoading = isLoading,
            onFiltersChange = { filters = it },
            onApply = { loadReports() },
        )

        if (message != null) {
            StatusBand(message.orEmpty(), isError = message?.startsWith("Unable") == true)
        }

        if (reports.isEmpty()) {
            StatusBand("No report rows match the selected filters.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                reports.forEach { report ->
                    ReportRow(report)
                }
            }
        }
    }
}

private fun previewReports(): List<ReportItem> = emptyList()
