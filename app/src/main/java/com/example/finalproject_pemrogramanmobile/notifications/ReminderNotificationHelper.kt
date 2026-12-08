package com.example.finalproject_pemrogramanmobile.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.local.AppPreferences
import com.example.finalproject_pemrogramanmobile.data.local.LocaleHelper
import com.example.finalproject_pemrogramanmobile.data.model.MaintenanceReminder

object ReminderNotificationHelper {

    const val CHANNEL_ID = "relygo_reminders"
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_REMINDER_TITLE = "extra_reminder_title"
    const val EXTRA_REMINDER_NOTE = "extra_reminder_note"
    const val EXTRA_OPEN_REMINDERS = "extra_open_reminders"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val appCtx = context.applicationContext
        val localizedCtx = LocaleHelper.wrapContext(appCtx, AppPreferences(appCtx).language)
        val manager = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            CHANNEL_ID,
            localizedCtx.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = localizedCtx.getString(R.string.reminder_channel_desc)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.applicationContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    @SuppressLint("MissingPermission")
    fun scheduleReminder(context: Context, reminder: MaintenanceReminder) {
        val triggerAt = reminder.scheduledAtMillis
        if (triggerAt <= System.currentTimeMillis()) return

        val appCtx = context.applicationContext
        ensureChannel(appCtx)

        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildAlarmPendingIntent(
            appCtx,
            reminder.id,
            reminder.title,
            reminder.note
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAt,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAt,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        }
    }

    fun cancelReminder(context: Context, reminderId: String) {
        val appCtx = context.applicationContext
        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildAlarmPendingIntent(appCtx, reminderId, "", "")
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()

        val manager = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(requestCodeFor(reminderId))
    }

    fun rescheduleAll(context: Context) {
        val appCtx = context.applicationContext
        ensureChannel(appCtx)
        val prefs = AppPreferences(appCtx)
        if (!prefs.isLoggedIn) return
        val now = System.currentTimeMillis()
        val reminders = prefs.getReminders()
        reminders.filter { it.scheduledAtMillis > now }.forEach { reminder ->
            scheduleReminder(appCtx, reminder)
        }
    }

    fun cancelAllForCurrentUser(context: Context) {
        val appCtx = context.applicationContext
        val reminders = AppPreferences(appCtx).getReminders()
        reminders.forEach { reminder ->
            cancelReminder(appCtx, reminder.id)
        }
    }

    fun showReminderNotification(
        context: Context,
        reminderId: String,
        title: String,
        note: String
    ) {
        val appCtx = context.applicationContext
        val localizedCtx = LocaleHelper.wrapContext(appCtx, AppPreferences(appCtx).language)
        ensureChannel(appCtx)
        if (!hasNotificationPermission(appCtx)) return

        val bodyText = note.trim().ifEmpty {
            localizedCtx.getString(R.string.reminder_notif_default_body)
        }

        val tapIntent = Intent(appCtx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_REMINDERS, true)
        }
        val tapPending = PendingIntent.getActivity(
            appCtx,
            requestCodeFor(reminderId),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appCtx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle(title.ifBlank { localizedCtx.getString(R.string.profile_reminders_heading) })
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(tapPending)
            .build()

        val manager = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(requestCodeFor(reminderId), notification)
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        reminderId: String,
        title: String,
        note: String
    ): PendingIntent {
        val intent = Intent(context, ReminderNotificationReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_REMINDER_TITLE, title)
            putExtra(EXTRA_REMINDER_NOTE, note)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCodeFor(reminderId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun requestCodeFor(id: String): Int {
        return id.hashCode() and 0x7FFFFFFF
    }
}
