package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FormTextField("Date From", filters.dateFrom, { onFiltersChange(filters.copy(dateFrom = it)) })
            FormTextField("Date To", filters.dateTo, { onFiltersChange(filters.copy(dateTo = it)) })
            FormTextField("Status", filters.status, { onFiltersChange(filters.copy(status = it)) })
            FormTextField("Priority", filters.priority, { onFiltersChange(filters.copy(priority = it)) })
            FormTextField("Office ID", filters.officeId, { onFiltersChange(filters.copy(officeId = it)) })
            FormTextField("Category ID", filters.categoryId, { onFiltersChange(filters.copy(categoryId = it)) })
            FormTextField("Personnel ID", filters.personnelId, { onFiltersChange(filters.copy(personnelId = it)) })
            Button(
                onClick = onApply,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text(if (isLoading) "Loading..." else "Apply Filters")
            }
        }
    }
}

@Composable
internal fun ReportRow(report: ReportItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = report.requestNumber,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = report.status.replaceFirstChar { it.titlecase() },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = report.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            ReportDetails(report)
        }
    }
}

@Composable
private fun ReportDetails(report: ReportItem) {
    Text(
        text = "${report.office.orEmpty()} / ${report.category.orEmpty()} / ${report.priority.orEmpty()}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = "Personnel: ${report.assignedTo.orEmpty()}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (report.actionTaken.isNotBlank()) {
        Text("Action: ${report.actionTaken}", style = MaterialTheme.typography.bodySmall)
    }
    if (report.materials.isNotEmpty()) {
        Text(
            text = "Materials: ${report.materials.joinToString { "${it.materialName} ${it.quantity} ${it.unit}" }}",
            style = MaterialTheme.typography.bodySmall,
        )
    }
    if (report.feedback != null) {
        Text(
            text = "Feedback: ${report.feedback.rating ?: "-"} / ${report.feedback.remarks.orEmpty()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
