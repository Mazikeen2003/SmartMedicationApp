package com.example.smartmedicationapp.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.example.smartmedicationapp.data.repository.MedicationRepository
import com.example.smartmedicationapp.notification.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class MedicationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: MedicationRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): ListenableWorker.Result {
        Log.d("MedicationWorker", "Worker started")
        val medicationId = inputData.getInt("medicationId", -1)
        Log.d("MedicationWorker", "Medication ID: $medicationId")
        
        if (medicationId == -1) return ListenableWorker.Result.failure()

        val medication = repository.getMedicationById(medicationId)
        if (medication == null) {
            Log.d("MedicationWorker", "Medication not found in DB")
            return ListenableWorker.Result.failure()
        }

        Log.d("MedicationWorker", "Showing notification for: ${medication.name}")
        val notificationHelper = NotificationHelper(applicationContext)
        notificationHelper.createNotificationChannel() 
        notificationHelper.showNotification(
            medication.id,
            medication.name,
            "${medication.dosage} - Time to take your meds!"
        )

        if (medication.frequency == "Daily" || medication.frequency == "Weekly") {
            val interval = if (medication.frequency == "Daily") {
                24 * 60 * 60 * 1000L // 24 hours
            } else {
                7 * 24 * 60 * 60 * 1000L // 7 days
            }
            
            val nextTime = medication.time + interval
            repository.updateMedication(medication.copy(time = nextTime, isTaken = false))
            
            val nextData = Data.Builder()
                .putInt("medicationId", medication.id)
                .build()

            val nextWorkRequest = OneTimeWorkRequestBuilder<MedicationWorker>()
                .setInitialDelay(interval, TimeUnit.MILLISECONDS)
                .setInputData(nextData)
                .build()

            WorkManager.getInstance(applicationContext).enqueueUniqueWork(
                "medication_reminder_${medication.id}",
                ExistingWorkPolicy.REPLACE,
                nextWorkRequest
            )
            Log.d("MedicationWorker", "Rescheduled ${medication.name} for $nextTime")
        }

        return ListenableWorker.Result.success()
    }
}
