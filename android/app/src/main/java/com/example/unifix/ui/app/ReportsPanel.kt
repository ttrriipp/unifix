package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
    var reports by remember { mutableStateOf<List<ReportItem>>(emptyList()) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var hasLoaded by rememberSaveable { mutableStateOf(false) }
    var filters by remember { mutableStateOf(ReportFilters()) }

    fun loadReports() {
        if (token == null) {
            errorMessage = "Preview mode: sign in to load reports."
            return
        }

        isLoading = true
        errorMessage = null
        coroutineScope.launch {
            maintenanceRequestApiClient.loadReports(token, filters)
                .onSuccess {
                    reports = it
                    hasLoaded = true
                }
                .onFailure { errorMessage = it.message ?: "Unable to load reports." }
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
        ReportFilterPanel(
            filters = filters,
            isLoading = isLoading,
            onFiltersChange = { filters = it },
            onApply = { loadReports() },
        )

        if (errorMessage != null) {
            InfoBanner(errorMessage.orEmpty(), type = BannerType.Error)
        }

        if (isLoading) {
            LoadingContent("Loading reports…")
        } else if (hasLoaded) {
            // Results summary
            ResultsSummary(count = reports.size, filters = filters)

            if (reports.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.SearchOff,
                    title = "No results",
                    subtitle = "Try adjusting your filters or clearing them to see all requests.",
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
}

@Composable
private fun ResultsSummary(count: Int, filters: ReportFilters) {
    val activeFilterCount = listOf(
        filters.status,
        filters.priority,
        filters.dateFrom,
        filters.dateTo,
    ).count { it.isNotBlank() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$count result${if (count != 1) "s" else ""}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
        )
        if (activeFilterCount > 0) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    Icons.Outlined.FilterList,
                    contentDescription = null,
                    modifier = Modifier.padding(0.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "$activeFilterCount filter${if (activeFilterCount != 1) "s" else ""} active",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
