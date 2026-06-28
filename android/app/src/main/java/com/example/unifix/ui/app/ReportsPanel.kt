package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.SearchOff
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
            message = "Preview mode: reports use sample data."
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
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionHeader(
            title = "Maintenance Reports",
            subtitle = "Filter request history for review, planning, and accountability.",
            icon = Icons.Outlined.Assessment,
        )

        ReportFilterPanel(
            filters = filters,
            isLoading = isLoading,
            onFiltersChange = { filters = it },
            onApply = { loadReports() },
        )

        if (message != null) {
            InfoBanner(
                message = message.orEmpty(),
                type = if (message?.startsWith("Unable") == true) BannerType.Error
                else if (message?.startsWith("Loaded") == true) BannerType.Success
                else BannerType.Info,
            )
        }

        if (reports.isEmpty() && !isLoading) {
            EmptyState(
                icon = Icons.Outlined.SearchOff,
                title = "No results",
                subtitle = "No report rows match the selected filters.",
            )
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
