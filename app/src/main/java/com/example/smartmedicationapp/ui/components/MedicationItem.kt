package com.example.smartmedicationapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartmedicationapp.data.local.entity.Medication

@Composable
fun MedicationItem(
    medication: Medication,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit,
    onToggleTaken: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .height(100.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = medication.name, style = MaterialTheme.typography.titleLarge)
                Text(text = medication.dosage, style = MaterialTheme.typography.bodyMedium)
            }
            Checkbox(
                checked = medication.isTaken,
                onCheckedChange = onToggleTaken
            )
            Button(onClick = onEditClick) {
                Text("Edit")
            }
            Button(onClick = onDeleteClick) {
                Text("Delete")
            }
        }
    }
}
