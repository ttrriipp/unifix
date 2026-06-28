package com.example.unifix.ui.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.unifix.data.request.FeedbackDraft
import com.example.unifix.data.request.MaintenanceRequestSummary

@Composable
internal fun PicFeedbackPanel(
    request: MaintenanceRequestSummary,
    isSaving: Boolean,
    onSubmit: (FeedbackDraft) -> Unit,
) {
    var selectedRating by rememberSaveable(request.id) { mutableIntStateOf(5) }
    var remarks by rememberSaveable(request.id) { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Completion Feedback",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${request.requestNumber} / ${request.currentStatus.replaceFirstChar { it.titlecase() }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            RatingSelector(selectedRating = selectedRating, onSelected = { selectedRating = it })
            FormTextField(
                label = "Remarks",
                value = remarks,
                onValueChange = { remarks = it },
                singleLine = false,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                    modifier = Modifier.weight(1f),
                    enabled = !isSaving && request.currentStatus == "completed",
                    contentPadding = PaddingValues(vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Text(if (isSaving) "Saving..." else "Confirm")
                }
                TextButton(
                    onClick = {
                        onSubmit(
                            FeedbackDraft(
                                isSatisfactory = false,
                                rating = selectedRating,
                                remarks = remarks,
                            ),
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !isSaving && request.currentStatus == "completed",
                    contentPadding = PaddingValues(vertical = 12.dp),
                ) {
                    Text("Reopen")
                }
            }
        }
    }
}

@Composable
private fun RatingSelector(selectedRating: Int, onSelected: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Rating",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            (1..5).forEach { rating ->
                TextButton(
                    onClick = { onSelected(rating) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = if (selectedRating == rating) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                    ),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                ) {
                    Text(rating.toString())
                }
            }
        }
    }
}
