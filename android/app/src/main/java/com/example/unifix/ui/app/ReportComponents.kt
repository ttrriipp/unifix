package com.example.unifix.ui.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.unifix.data.request.ReportFilters
import com.example.unifix.data.request.ReportItem

@Composable
internal fun ReportFilterPanel(
    filters: ReportFilters,
    isLoading: Boolean,
    onFiltersChange: (ReportFilters) -> Unit,
    onApply: () -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(true) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Filters",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) "Collapse" else "Expand")
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            FormTextField("Date From", filters.dateFrom, { onFiltersChange(filters.copy(dateFrom = it)) })
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            FormTextField("Date To", filters.dateTo, { onFiltersChange(filters.copy(dateTo = it)) })
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            FormTextField("Status", filters.status, { onFiltersChange(filters.copy(status = it)) })
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            FormTextField("Priority", filters.priority, { onFiltersChange(filters.copy(priority = it)) })
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            FormTextField("Office ID", filters.officeId, { onFiltersChange(filters.copy(officeId = it)) })
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            FormTextField("Category ID", filters.categoryId, { onFiltersChange(filters.copy(categoryId = it)) })
                        }
                    }
                    FormTextField("Personnel ID", filters.personnelId, { onFiltersChange(filters.copy(personnelId = it)) })
                }
            }
            Button(
                onClick = onApply,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(if (isLoading) "Loading…" else "Apply Filters")
            }
        }
    }
}

@Composable
internal fun ReportRow(report: ReportItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                    text = report.requestNumber,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!report.priority.isNullOrBlank()) {
                        PriorityBadge(priority = report.priority)
                    }
                    StatusChip(status = report.status)
                }
            }
            Text(
                text = report.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ReportDetails(report)
        }
    }
}

@Composable
private fun ReportDetails(report: ReportItem) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!report.office.isNullOrBlank() || !report.category.isNullOrBlank()) {
            Text(
                text = listOfNotNull(report.office, report.category).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (!report.assignedTo.isNullOrBlank()) {
            DetailField(label = "Personnel", value = report.assignedTo)
        }
        if (report.actionTaken.isNotBlank()) {
            DetailField(label = "Action Taken", value = report.actionTaken)
        }
        if (report.materials.isNotEmpty()) {
            DetailField(
                label = "Materials",
                value = report.materials.joinToString(", ") { "${it.materialName} ${it.quantity} ${it.unit}" },
            )
        }
        if (report.feedback != null) {
            DetailField(
                label = "Feedback",
                value = "Rating: ${report.feedback.rating ?: "—"} • ${report.feedback.remarks.orEmpty()}",
            )
        }
    }
}
