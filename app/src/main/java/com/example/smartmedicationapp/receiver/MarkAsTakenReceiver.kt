package com.example.smartmedicationapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.example.smartmedicationapp.data.repository.MedicationRepository
import com.example.smartmedicationapp.notification.NotificationConstants
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MarkAsTakenReceiver : BroadcastReceiver() {

    @Inject
    lateinit var repository: MedicationRepository

    override fun onReceive(context: Context, intent: Intent) {
        val medicationId = intent.getIntOfDefault("medicationId", -1)
        if (medicationId != -1) {
            CoroutineScope(Dispatchers.IO).launch {
                repository.getMedicationById(medicationId)?.let { medication ->
                    repository.updateMedication(medication.copy(isTaken = true))
                }
                NotificationManagerCompat.from(context).cancel(NotificationConstants.NOTIFICATION_ID)
            }
        }
    }

    private fun Intent.getIntOfDefault(key: String, defaultValue: Int): Int {
        return if (hasExtra(key)) getIntExtra(key, defaultValue) else defaultValue
    }
}
