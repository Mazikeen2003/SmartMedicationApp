package com.example.smartmedicationapp.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.smartmedicationapp.R
import com.example.smartmedicationapp.receiver.MarkAsTakenReceiver

class NotificationHelper(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NotificationConstants.CHANNEL_ID,
                NotificationConstants.CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Medication Reminders"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun getNotification(medicationId: Int, title: String, message: String): Notification {
        val intent = Intent(context, MarkAsTakenReceiver::class.java).apply {
            putExtra("medicationId", medicationId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, NotificationConstants.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(0, "Mark as Taken", pendingIntent)
            .build()
    }

    fun showNotification(medicationId: Int, title: String, message: String) {
        val notification = getNotification(medicationId, title, message)
        notificationManager.notify(medicationId, notification)
    }
}
