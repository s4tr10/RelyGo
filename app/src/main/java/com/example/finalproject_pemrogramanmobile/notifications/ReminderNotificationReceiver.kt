package com.example.finalproject_pemrogramanmobile.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.finalproject_pemrogramanmobile.data.local.AppPreferences

class ReminderNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prefs = AppPreferences(context.applicationContext)
        if (!prefs.isLoggedIn) return

        val id = intent.getStringExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID).orEmpty()
        val title = intent.getStringExtra(ReminderNotificationHelper.EXTRA_REMINDER_TITLE).orEmpty()
        val note = intent.getStringExtra(ReminderNotificationHelper.EXTRA_REMINDER_NOTE).orEmpty()
        if (title.isBlank() && id.isBlank()) return
        if (id.isNotBlank() && prefs.getReminders().none { it.id == id }) return

        ReminderNotificationHelper.showReminderNotification(context, id, title, note)
    }
}
