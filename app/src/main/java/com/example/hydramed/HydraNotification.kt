package com.example.hydramed

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object HydraNotificationHelper {
    const val CHANNEL_ID = "hydramed_reminders_channel"
    const val CHANNEL_NAME = "HydraMed Reminders"
    const val WATER_NOTIFICATION_ID = 1001
    const val MED_NOTIFICATION_ID = 1002

    const val ACTION_HAD_WATER = "com.example.hydramed.ACTION_HAD_WATER"
    const val ACTION_SNOOZE = "com.example.hydramed.ACTION_SNOOZE"
    const val EXTRA_NOTIF_ID = "extra_notif_id"
    const val EXTRA_REQUEST_CODE = "extra_request_code"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_MESSAGE = "extra_message"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Water intake and medication reminders"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun ensureNotificationPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    2001
                )
            }
        }
    }

    fun showReminderNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String,
        isWaterReminder: Boolean = true
    ) {
        createNotificationChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent)

        if (isWaterReminder) {
            val hadWaterIntent = Intent(context, HydraNotificationReceiver::class.java).apply {
                action = ACTION_HAD_WATER
                putExtra(EXTRA_NOTIF_ID, notificationId)
            }
            val hadWaterPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId + 10,
                hadWaterIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "I've had my water", hadWaterPendingIntent)
        }

        val snoozeIntent = Intent(context, HydraNotificationReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_NOTIF_ID, notificationId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 20,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        builder.addAction(0, "Snooze", snoozePendingIntent)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }

    fun scheduleReminderAlarm(
        context: Context,
        requestCode: Int,
        triggerAtMillis: Long,
        title: String,
        message: String,
        isWaterReminder: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmTriggerReceiver::class.java).apply {
            putExtra(EXTRA_NOTIF_ID, if (isWaterReminder) WATER_NOTIFICATION_ID else MED_NOTIFICATION_ID)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra("is_water", isWaterReminder)
            putExtra(EXTRA_REQUEST_CODE, requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }
}

class HydraNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notifId = intent.getIntExtra(
            HydraNotificationHelper.EXTRA_NOTIF_ID,
            HydraNotificationHelper.WATER_NOTIFICATION_ID
        )

        when (intent.action) {
            HydraNotificationHelper.ACTION_HAD_WATER -> {
                NotificationManagerCompat.from(context).cancel(notifId)
                val prefs = context.getSharedPreferences("hydramed_water_prefs", Context.MODE_PRIVATE)
                val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val currentCount = prefs.getInt("water_$todayKey", 3)
                val updatedCount = (currentCount + 1).coerceAtMost(8)
                prefs.edit().putInt("water_$todayKey", updatedCount).apply()
            }

            HydraNotificationHelper.ACTION_SNOOZE -> {
                NotificationManagerCompat.from(context).cancel(notifId)
                val title = intent.getStringExtra(HydraNotificationHelper.EXTRA_TITLE) ?: "HydraMed Reminder"
                val message = intent.getStringExtra(HydraNotificationHelper.EXTRA_MESSAGE) ?: "Snoozed for 10 minutes"

                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                val triggerAtMillis = System.currentTimeMillis() + 10 * 60 * 1000L

                val retryIntent = Intent(context, AlarmTriggerReceiver::class.java).apply {
                    putExtra(HydraNotificationHelper.EXTRA_NOTIF_ID, notifId)
                    putExtra(HydraNotificationHelper.EXTRA_TITLE, title)
                    putExtra(HydraNotificationHelper.EXTRA_MESSAGE, "$message (Snoozed)")
                    putExtra("is_water", notifId == HydraNotificationHelper.WATER_NOTIFICATION_ID)
                }

                val retryPendingIntent = PendingIntent.getBroadcast(
                    context,
                    notifId + 30,
                    retryIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    retryPendingIntent
                )
            }
        }
    }
}

class AlarmTriggerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notifId = intent.getIntExtra(
            HydraNotificationHelper.EXTRA_NOTIF_ID,
            HydraNotificationHelper.WATER_NOTIFICATION_ID
        )
        val title = intent.getStringExtra(HydraNotificationHelper.EXTRA_TITLE) ?: "Time to Hydrate!"
        val message = intent.getStringExtra(HydraNotificationHelper.EXTRA_MESSAGE) ?: "Drink a glass of water"
        val isWater = intent.getBooleanExtra("is_water", true)

        HydraNotificationHelper.showReminderNotification(
            context = context,
            notificationId = notifId,
            title = title,
            message = message,
            isWaterReminder = isWater
        )
        val requestCode = intent.getIntExtra(HydraNotificationHelper.EXTRA_REQUEST_CODE, -1)
        if (requestCode >= 0) {
            rescheduleNextOccurrence(context, requestCode)
        }
    }
}
fun cancelReminderAlarm(context: Context, requestCode: Int) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, AlarmTriggerReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    alarmManager.cancel(pendingIntent)
    pendingIntent.cancel()
}
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        rescheduleAllReminderAlarms(context)
    }
}