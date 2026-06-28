package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.unifix.data.request.FeedbackDraft
import com.example.unifix.data.request.MaintenanceRequestSummary
import com.example.unifix.ui.theme.BpsuGold

@Composable
internal fun RequesterFeedbackPanel(
    request: MaintenanceRequestSummary,
    isSaving: Boolean,
    onSubmit: (FeedbackDraft) -> Unit,
) {
    var selectedRating by rememberSaveable(request.id) { mutableIntStateOf(5) }
    var remarks by rememberSaveable(request.id) { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Completion Feedback",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = request.requestNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                )
                StatusChip(status = request.currentStatus)
            }

            // Star rating
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Rating",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    (1..5).forEach { rating ->
                        IconButton(
                            onClick = { selectedRating = rating },
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                imageVector = if (rating <= selectedRating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = "Rate $rating",
                                tint = if (rating <= selectedRating) BpsuGold else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }

            FormTextField(
                label = "Remarks",
                value = remarks,
                onValueChange = { remarks = it },
                singleLine = false,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        onSubmit(
                            FeedbackDraft(
                                isSatisfactory = true,
                                rating = selectedRating,
                                remarks = remarks,
                            ),
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    enabled = !isSaving && request.currentStatus == "completed",
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(if (isSaving) "Saving…" else "Confirm")
                }
                OutlinedButton(
                    onClick = {
                        onSubmit(
                            FeedbackDraft(
                                isSatisfactory = false,
                                rating = selectedRating,
                                remarks = remarks,
                            ),
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    enabled = !isSaving && request.currentStatus == "completed",
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("Reopen")
                }
            }
        }
    }
}
