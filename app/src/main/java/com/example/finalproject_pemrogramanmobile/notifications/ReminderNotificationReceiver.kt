package com.example.finalproject_pemrogramanmobile.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID).orEmpty()
        val title = intent.getStringExtra(ReminderNotificationHelper.EXTRA_REMINDER_TITLE).orEmpty()
        val note = intent.getStringExtra(ReminderNotificationHelper.EXTRA_REMINDER_NOTE).orEmpty()
        if (title.isBlank() && id.isBlank()) return
        ReminderNotificationHelper.showReminderNotification(context, id, title, note)
    }
}
