package com.example.smartmedicationapp.ui.screens.add_edit

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.example.smartmedicationapp.data.local.entity.Medication
import com.example.smartmedicationapp.data.repository.MedicationRepository
import com.example.smartmedicationapp.worker.MedicationWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class AddEditMedicationViewModel @Inject constructor(
    private val repository: MedicationRepository,
    private val workManager: WorkManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val medicationId: Int? = savedStateHandle["medicationId"]

    private val _name = mutableStateOf("")
    val name: State<String> = _name

    private val _dosage = mutableStateOf("")
    val dosage: State<String> = _dosage

    private val _frequency = mutableStateOf("Daily")
    val frequency: State<String> = _frequency

    private val _time = mutableStateOf(System.currentTimeMillis())
    val time: State<Long> = _time

    init {
        medicationId?.let { id ->
            if (id != -1) {
                viewModelScope.launch {
                    repository.getMedicationById(id)?.let { medication ->
                        _name.value = medication.name
                        _dosage.value = medication.dosage
                        _frequency.value = medication.frequency
                        _time.value = medication.time
                    }
                }
            }
        }
    }

    fun onNameChange(newName: String) {
        _name.value = newName
    }

    fun onDosageChange(newDosage: String) {
        _dosage.value = newDosage
    }

    fun onFrequencyChange(newFrequency: String) {
        _frequency.value = newFrequency
    }

    fun onTimeChange(newTime: Long) {
        _time.value = newTime
    }

    fun saveMedication(onComplete: () -> Unit) {
        if (_time.value <= System.currentTimeMillis()) {
            return
        }

        viewModelScope.launch {
            withContext(NonCancellable) {
                val medication = Medication(
                    id = if (medicationId == -1) 0 else medicationId ?: 0,
                    name = name.value,
                    dosage = dosage.value,
                    frequency = frequency.value,
                    time = time.value
                )
                
                val id = if (medication.id == 0) {
                    repository.insertMedication(medication).toInt()
                } else {
                    repository.updateMedication(medication)
                    medication.id
                }

                android.util.Log.d("AddEditViewModel", "Medication saved with ID: $id. Scheduling reminder...")
                scheduleReminder(id, medication.time)
            }
            onComplete()
        }
    }

    private fun scheduleReminder(medicationId: Int, timeInMillis: Long) {
        val delay = timeInMillis - System.currentTimeMillis()
        
        // Removed Battery constraint because it conflicts with Expedited work
        val constraints = Constraints.Builder()
            .build()

        val data = Data.Builder()
            .putInt("medicationId", medicationId)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<MedicationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setConstraints(constraints)
            .setInputData(data)
            .build()

        workManager.enqueueUniqueWork(
            "medication_reminder_$medicationId",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }
}
