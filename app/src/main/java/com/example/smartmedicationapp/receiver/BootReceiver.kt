package com.example.smartmedicationapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

import androidx.work.*
import com.example.smartmedicationapp.data.repository.MedicationRepository
import com.example.smartmedicationapp.worker.MedicationWorker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var repository: MedicationRepository

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val workManager = WorkManager.getInstance(context)
            CoroutineScope(Dispatchers.IO).launch {
                repository.getAllMedications().first().forEach { medication ->
                    if (!medication.isTaken && medication.time > System.currentTimeMillis()) {
                        val delay = medication.time - System.currentTimeMillis()
                        
                        val constraints = Constraints.Builder()
                            .setRequiresBatteryNotLow(true)
                            .build()

                        val data = Data.Builder()
                            .putInt("medicationId", medication.id)
                            .build()

                        val workRequest = OneTimeWorkRequestBuilder<MedicationWorker>()
                            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                            .setConstraints(constraints)
                            .setInputData(data)
                            .build()

                        workManager.enqueueUniqueWork(
                            "medication_reminder_${medication.id}",
                            ExistingWorkPolicy.REPLACE,
                            workRequest
                        )
                    }
                }
            }
        }
    }
}
