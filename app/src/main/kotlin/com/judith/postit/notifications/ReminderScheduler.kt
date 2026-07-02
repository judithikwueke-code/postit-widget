package com.judith.postit.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object ReminderScheduler {

    fun schedule(
        context: Context,
        id: Long,
        title: String,
        triggerAtMillis: Long,
        isRecurring: Boolean,
        recurrenceIntervalDays: Int
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val pendingIntent = pendingIntentFor(context, id, title, isRecurring, recurrenceIntervalDays)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    }

    fun cancel(context: Context, id: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(pendingIntentFor(context, id, "", false, 0))
    }

    private fun pendingIntentFor(
        context: Context,
        id: Long,
        title: String,
        isRecurring: Boolean,
        recurrenceIntervalDays: Int
    ): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderAlarmReceiver.EXTRA_REMINDER_ID, id)
            putExtra(ReminderAlarmReceiver.EXTRA_TITLE, title)
            putExtra(ReminderAlarmReceiver.EXTRA_IS_RECURRING, isRecurring)
            putExtra(ReminderAlarmReceiver.EXTRA_RECURRENCE_DAYS, recurrenceIntervalDays)
        }
        return PendingIntent.getBroadcast(
            context,
            id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
