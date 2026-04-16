package com.example.smartmedicationapp.ui.screens.home

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.smartmedicationapp.ui.components.MedicationItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddMedicationClick: () -> Unit,
    onEditMedicationClick: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val medications by viewModel.medications.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Smart Medication") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddMedicationClick) {
                Icon(Icons.Default.Add, contentDescription = "Add Medication")
            }
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.padding(paddingValues)) {
            items(medications) { medication ->
                MedicationItem(
                    medication = medication,
                    onDeleteClick = { viewModel.deleteMedication(medication) },
                    onEditClick = { onEditMedicationClick(medication.id) },
                    onToggleTaken = { isTaken ->
                        viewModel.updateMedication(medication.copy(isTaken = isTaken))
                    }
                )
            }
        }
    }
}
