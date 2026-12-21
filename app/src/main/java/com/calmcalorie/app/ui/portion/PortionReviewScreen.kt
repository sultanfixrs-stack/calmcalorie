package com.calmcalorie.app.ui.portion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.calmcalorie.app.theme.CalmColors

@Composable
fun PortionReviewScreen(
    state: PortionReviewUiState,
    onGramsChange: (String, Double) -> Unit,
    onOilChange: (String, Double) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val totalKcal = state.items.sumOf { it.totalKcal }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Review Portions",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "Estimated total: $totalKcal kcal (verify grams and cooking oil before saving)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.items, key = { it.id }) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.englishName, style = MaterialTheme.typography.titleMedium)
                            Text("${item.totalKcal} kcal", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = if (item.isVerified) "Verified database" else "AI estimate - confirm portion",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (item.isVerified) MaterialTheme.colorScheme.primary else CalmColors.SoftWarn
                        )
                        Text("Weight: ${item.grams.toInt()} g", style = MaterialTheme.typography.bodySmall)
                        Slider(
                            value = item.grams.toFloat().coerceIn(5f, 1000f),
                            onValueChange = { onGramsChange(item.id, it.toDouble()) },
                            valueRange = 5f..1000f
                        )
                        Text("Added oil: ${item.oilGrams.toInt()} g", style = MaterialTheme.typography.bodySmall)
                        Slider(
                            value = item.oilGrams.toFloat().coerceIn(0f, 60f),
                            onValueChange = { onOilChange(item.id, it.toDouble()) },
                            valueRange = 0f..60f
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancelClick,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = onSaveClick,
                enabled = !state.isSaving && state.items.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                Text(if (state.isSaving) "Saving..." else "Save Meal")
            }
        }
    }
}